package com.example.android.memarket

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.android.memarket.models.Product
import com.example.android.memarket.models.Sale
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.storage.FirebaseStorage
import java.text.NumberFormat

class SalesAdapter(private val sales: List<Sale>) : RecyclerView.Adapter<SalesAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.on_sale_recyclerview_layout, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val sale = sales[position]
        holder.bind(sale)
    }

    override fun getItemCount() = sales.size

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val nameTextView: TextView = itemView.findViewById(R.id.on_sale_product_name)
        private val typeTextView: TextView = itemView.findViewById(R.id.on_sale_product_type)
        private val priceTextView: TextView = itemView.findViewById(R.id.on_sale_product_price)
        private val imageView: ImageView = itemView.findViewById(R.id.on_sale_product_image)

        fun bind(sale: Sale) {
            priceTextView.text = NumberFormat.getCurrencyInstance().format(sale.onSalePrice)

            val productRef = FirebaseDatabase.getInstance().getReference("products").child(sale.productId)
            productRef.get().addOnSuccessListener { dataSnapshot ->
                val product = dataSnapshot.getValue(Product::class.java)
                if (product != null) {
                    nameTextView.text = product.Name
                    typeTextView.text = product.Type

                    val storageRef = FirebaseStorage.getInstance().getReference("images").child(sale.productId)
                    Glide.with(itemView.context)
                        .load(storageRef)
                        .into(imageView)
                }
            }
        }
    }
}