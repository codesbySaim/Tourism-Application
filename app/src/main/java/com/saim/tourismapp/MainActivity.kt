package com.saim.tourismapp


import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.navigation.NavigationView
import com.google.firebase.auth.FirebaseAuth
import com.saim.tourismapp.databinding.ActivityMainBinding
import com.saim.tourismapp.ui.activities.AdminControlActivity
import com.saim.tourismapp.ui.auth.LoginActivity
import com.saim.tourismapp.ui.fragments.BookingsFragment
import com.saim.tourismapp.ui.fragments.BookmarkedFragment
import com.saim.tourismapp.ui.fragments.ProfileFragment
import com.saim.tourismapp.ui.fragments.ToursFragment
import com.saim.tourismapp.viewmodel.AuthViewModel
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener {
    val viewModel = AuthViewModel()
    lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        val drawer = findViewById<DrawerLayout>(R.id.drawer_layout)
        val navigationView = findViewById<NavigationView>(R.id.nav_view)
        navigationView.setNavigationItemSelectedListener(this)

        val imageView = findViewById<ImageView>(R.id.drawer_icon)
        imageView.setOnClickListener { view: View? ->
            if (drawer.isDrawerOpen(GravityCompat.START)) {
                drawer.closeDrawer(GravityCompat.START)
            } else {
                drawer.openDrawer(GravityCompat.START)
            }
        }

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val bottomNavigationView = findViewById<BottomNavigationView>(
            R.id.bottomNavigation
        )
        bottomNavigationView.setupWithNavController(navHostFragment.navController)

        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        } else {
            if (user.email == "saim@gmail.com") {
                binding.adminControlBtn.visibility = View.VISIBLE
                binding.adminControlBtn.setOnClickListener {
                    startActivity(Intent(this, AdminControlActivity::class.java))
                }
            }
        }

        lifecycleScope.launch {
            viewModel.failureMessage.collect { error ->
                error?.let {
                    Toast.makeText(this@MainActivity, it, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.item_tours -> {
                supportFragmentManager.beginTransaction()
                    .replace(R.id.nav_host_fragment, ToursFragment())
                    .addToBackStack(null)
                    .commit()
                return true
            }

            R.id.item_bookings -> {
                supportFragmentManager.beginTransaction()
                    .replace(R.id.nav_host_fragment, BookingsFragment())
                    .addToBackStack(null)
                    .commit()
                return true
            }

            R.id.item_bookmarked -> {
                supportFragmentManager.beginTransaction()
                    .replace(R.id.nav_host_fragment, BookmarkedFragment())
                    .addToBackStack(null)
                    .commit()
                return true
            }

            R.id.item_profile -> {
                supportFragmentManager.beginTransaction()
                    .replace(R.id.nav_host_fragment, ProfileFragment())
                    .addToBackStack(null)
                    .commit()
                return true
            }

            else -> return false
        }
    }


}