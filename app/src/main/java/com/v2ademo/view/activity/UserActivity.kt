package com.v2ademo.view.activity

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.v2ademo.R
import com.v2ademo.databinding.ActivityMainBinding
import com.v2ademo.view.userfragment.AddProductFragment
import com.v2ademo.view.userfragment.HomeFragment
import com.v2ademo.view.userfragment.ProfileFragment


class UserActivity : AppCompatActivity(), com.v2ademo.models.utils.AppNavigation {
    private var binding: ActivityMainBinding? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding?.root)
        setBottomBarVisibility()

         replaceFragment(HomeFragment(),false)
        binding?.ivAddProduct?.setOnClickListener() {
            replaceFragment(AddProductFragment(), true)
        }
        binding?.bottomNavView?.setOnItemSelectedListener { item ->
            val currentFragment = supportFragmentManager.findFragmentById(R.id.fragment_user)
            when (item.itemId) {
                R.id.home -> {
                    if (currentFragment !is HomeFragment) {
                        replaceFragment(HomeFragment(), false)
                    }
                    true
                }

                R.id.profile -> {
                    if (currentFragment !is ProfileFragment) {
                        replaceFragment(ProfileFragment(), true)
                    }
                    true
                }
                else -> false
            }
        }

    }

    fun setBottomSelection(setSelection: Fragment) {
        when(setSelection){
            is HomeFragment -> {
                binding?.bottomNavView?.selectedItemId = R.id.home
            }
            is ProfileFragment ->{
                binding?.bottomNavView?.selectedItemId = R.id.profile
            }
        }
    }

    fun clearBackStack() {
        val fragmentManager: FragmentManager = supportFragmentManager
        if (fragmentManager.getBackStackEntryCount() > 0) {
            val entry: FragmentManager.BackStackEntry = fragmentManager.getBackStackEntryAt(0)
            fragmentManager.popBackStack(entry.getId(), FragmentManager.POP_BACK_STACK_INCLUSIVE)
        }
    }

    fun updateStatusBarColor(color: String?) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            val window = window
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
            window.statusBarColor = Color.parseColor(color)
        }
    }

    fun setBottomBarVisibility(isVisible: Boolean = false) {
        binding?.bottomNavView?.visibility = if (isVisible) View.VISIBLE else View.GONE
        binding?.ivAddProduct?.visibility = if (isVisible) View.VISIBLE else View.GONE
    }

    override fun replaceFragment(fragment: Fragment, addToStack: Boolean) {
        val fragmentManager = supportFragmentManager
        val transaction = fragmentManager.beginTransaction()
        transaction.replace(R.id.fragment_user, fragment)
        if (addToStack) {
            transaction.addToBackStack(fragment.tag)
        }
        transaction.commit()
    }

}