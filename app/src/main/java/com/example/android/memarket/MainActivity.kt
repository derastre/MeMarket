package com.example.android.memarket

import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.example.android.memarket.models.MainViewModel
import com.example.android.memarket.models.Sale
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.navigation.NavigationView
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity(), View.OnClickListener, NavigationView.OnNavigationItemSelectedListener {

    private lateinit var mainDrawerLayout: DrawerLayout
    private lateinit var mainFab: FloatingActionButton
    private lateinit var mainNavigationView: NavigationView
    private lateinit var mainToolbar: androidx.appcompat.widget.Toolbar
    private lateinit var mainActionBarDrawerToggle: ActionBarDrawerToggle

    private val viewModel: MainViewModel by viewModels()

    private var mUserId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        setupViews()
        setupViewModel()
        getUserFirebaseData()

        viewModel.fetchSales()
    }

    private fun setupViews() {
        mainToolbar = findViewById(R.id.main_toolbar)
        setSupportActionBar(mainToolbar)

        mainDrawerLayout = findViewById(R.id.main_drawer_layout)
        mainActionBarDrawerToggle = ActionBarDrawerToggle(this, mainDrawerLayout, mainToolbar, R.string.open, R.string.close)
        mainDrawerLayout.addDrawerListener(mainActionBarDrawerToggle)
        mainActionBarDrawerToggle.syncState()

        mainNavigationView = findViewById(R.id.main_navigation)
        mainNavigationView.setNavigationItemSelectedListener(this)

        mainFab = findViewById(R.id.main_floating_button)
        mainFab.setOnClickListener(this)
        mainFab.show()

        findViewById<View>(R.id.got_it_button).setOnClickListener(this)
    }

    private fun setupViewModel() {
        viewModel.sales.observe(this) { sales ->
            setupRecyclerView(sales)
        }

        viewModel.error.observe(this) { error ->
            Snackbar.make(mainDrawerLayout, error, Snackbar.LENGTH_LONG).show()
        }
    }

    private fun setupRecyclerView(sales: List<Sale>) {
        val recyclerView = findViewById<RecyclerView>(R.id.on_sale_recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = SalesAdapter(sales)
        recyclerView.addItemDecoration(DividerItemDecoration(this, DividerItemDecoration.VERTICAL))
    }

    private fun getUserFirebaseData() {
        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser != null) {
            mUserId = currentUser.uid
            val header = mainNavigationView.getHeaderView(0)
            val userNameTextView = header.findViewById<TextView>(R.id.userName)
            val profileImageView = header.findViewById<ImageView>(R.id.profilePicture)

            userNameTextView.text = currentUser.displayName ?: currentUser.email

            currentUser.photoUrl?.let {
                Glide.with(this)
                    .load(it)
                    .placeholder(R.drawable.default_avatar)
                    .error(R.drawable.error)
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .transition(DrawableTransitionOptions.withCrossFade())
                    .centerCrop()
                    .circleCrop()
                    .into(profileImageView)
            } ?: profileImageView.setVisibility(View.GONE)

        } else {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    override fun onClick(v: View) {
        when (v.id) {
            R.id.main_floating_button -> startActivity(Intent(this, BarcodeReader::class.java).putExtra("USER_ID", mUserId))
            R.id.got_it_button -> findViewById<View>(R.id.welcome_card).visibility = View.GONE
        }
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.my_profile_button -> startActivity(Intent(this, MyProfileActivity::class.java))
            R.id.select_stores_button -> startActivity(Intent(this, CompaniesActivity::class.java))
        }
        mainDrawerLayout.closeDrawer(GravityCompat.START)
        return true
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_toolbar_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_settings -> {
                Toast.makeText(this, "Settings clicked!", Toast.LENGTH_LONG).show()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        mainActionBarDrawerToggle.onConfigurationChanged(newConfig)
    }

    override fun onResume() {
        super.onResume()
        mainFab.show()
    }

    override fun onPause() {
        super.onPause()
        mainFab.hide()
    }
}
