package com.example.android.memarket.models

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.android.memarket.models.Sale
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.Calendar
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class MainViewModel : ViewModel() {

    private val _sales = MutableLiveData<List<Sale>>()
    val sales: LiveData<List<Sale>> = _sales

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    private val database = FirebaseDatabase.getInstance()

    fun fetchSales() {
        viewModelScope.launch {
            try {
                val salesList = getSalesFromFirebase()
                _sales.postValue(salesList)
            } catch (e: Exception) {
                _error.postValue(e.message)
            }
        }
    }

    private suspend fun getSalesFromFirebase(): List<Sale> {
        return suspendCancellableCoroutine { continuation ->
            val dateToday = Calendar.getInstance().apply {
                add(Calendar.DATE, -1) // Yesterday
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
            }
            val dateStart = dateToday.timeInMillis

            val myOfferRef = database.getReference("sales_history")
            val myOfferQuery = myOfferRef.orderByKey().startAt(dateStart.toString())

            val listener = object : ValueEventListener {
                override fun onDataChange(dataSnapshot: DataSnapshot) {
                    val salesList = mutableListOf<Sale>()
                    if (dataSnapshot.exists()) {
                        for (offerSnapshot in dataSnapshot.children) {
                            offerSnapshot.getValue(Sale::class.java)?.let {
                                salesList.add(it)
                            }
                        }
                    }
                    if (continuation.isActive) {
                        continuation.resume(salesList)
                    }
                }

                override fun onCancelled(databaseError: DatabaseError) {
                    if (continuation.isActive) {
                        continuation.resumeWithException(databaseError.toException())
                    }
                }
            }

            myOfferQuery.addListenerForSingleValueEvent(listener)

            continuation.invokeOnCancellation {
                myOfferQuery.removeEventListener(listener)
            }
        }
    }
}
