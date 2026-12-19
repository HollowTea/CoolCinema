package com.example.mycinemapetproject

import android.content.res.ColorStateList
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.navigation.NavOptions
import androidx.navigation.fragment.NavHostFragment
import com.example.mycinemapetproject.databinding.ActivityMainBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var topInsetPx: Int = 0

    private val activeTint: ColorStateList by lazy {
        ContextCompat.getColorStateList(this, R.color.bottom_nav_item_color)!!
    }

    private val inactiveTint: ColorStateList by lazy {
        ColorStateList.valueOf(ContextCompat.getColor(this, R.color.main_black))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        applyTopInsetToNavHost()
        applyHalfBottomInsetToBottomNav()

        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

        binding.bottomNav.setOnItemSelectedListener { item ->
            if (navController.currentDestination?.id == item.itemId) {
                return@setOnItemSelectedListener true
            }

            val navOptions = NavOptions.Builder()
                .setEnterAnim(R.anim.fade_in)
                .setExitAnim(R.anim.fade_out)
                .setPopEnterAnim(R.anim.fade_in)
                .setPopExitAnim(R.anim.fade_out)
                .setLaunchSingleTop(true)
                .setRestoreState(true)
                .build()

            navController.navigate(item.itemId, null, navOptions)
            true
        }

        navController.addOnDestinationChangedListener { _, destination, _ ->
            binding.bottomNav.isVisible = when (destination.id) {
                R.id.routerFragment,
                R.id.onboardingFragment,
                R.id.imageViewerFragment,
                R.id.loadingFragment,
                R.id.searchSettingsFragment,
                R.id.countrySelectionFragment,
                R.id.genreSelectionFragment,
                R.id.yearSelectionFragment -> false
                else -> true
            }

            val menuItemId = when (destination.id) {
                R.id.homepageFragment -> R.id.homepageFragment
                R.id.searchFragment -> R.id.searchFragment
                R.id.profileFragment -> R.id.profileFragment
                else -> null
            }

            if (menuItemId != null) {
                binding.bottomNav.itemIconTintList = activeTint
                binding.bottomNav.itemTextColor = activeTint
                if (binding.bottomNav.selectedItemId != menuItemId) {
                    binding.bottomNav.selectedItemId = menuItemId
                }
            } else {
                binding.bottomNav.itemIconTintList = inactiveTint
                binding.bottomNav.itemTextColor = inactiveTint
            }
        }
    }

    private fun applyTopInsetToNavHost() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.navHostFragment) { view, insets ->
            topInsetPx = insets.getInsets(WindowInsetsCompat.Type.systemBars()).top
            view.updatePadding(top = topInsetPx)
            insets
        }
    }

    private fun applyHalfBottomInsetToBottomNav() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.bottomNav) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val halfInset = systemBars.bottom / 2
            view.updatePadding(bottom = halfInset)
            insets
        }
    }
}