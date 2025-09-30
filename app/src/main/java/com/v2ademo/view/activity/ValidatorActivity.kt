package com.v2ademo.view.activity

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.v2ademo.R
import com.v2ademo.databinding.ActivityValidatorBinding
import com.v2ademo.view.userfragment.AddProductFragment
import com.v2ademo.view.userfragment.ContactFragment
import com.v2ademo.view.userfragment.HomeFragment
import com.v2ademo.view.userfragment.ProfileFragment
import com.v2ademo.view.validatorFragment.ValidatorHomeFragment
import com.v2ademo.view.validatorFragment.ValidatorMyProductFragment
import com.v2ademo.view.validatorFragment.ValidatorNoProductFragment
import com.v2ademo.view.validatorFragment.ValidatorProfileFragment

class ValidatorActivity : AppCompatActivity() {
    private var binding:ActivityValidatorBinding?=null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding=ActivityValidatorBinding.inflate(layoutInflater)
        setContentView(binding?.root)
        setBottomBarVisibility()
        clearBackStack()
        replaceFragment(ValidatorHomeFragment(),false)
        binding?.ivValidatorMyProduct?.setOnClickListener() {
            replaceFragment(ValidatorMyProductFragment(), true)
        }
        binding?.bottomNavView?.setOnItemSelectedListener { item ->
            val currentFragment = supportFragmentManager.findFragmentById(R.id.fragment_validator)
            when (item.itemId) {
                R.id.home -> {
                    if (currentFragment !is ValidatorHomeFragment) {
                        replaceFragment(ValidatorHomeFragment(), false)
                    }
                    true
                }

                R.id.profile -> {
                    if (currentFragment !is ValidatorProfileFragment) {
                        replaceFragment(ValidatorProfileFragment(), true)
                    }
                    true
                }
                else -> false
            }
        }



    }
    fun setBottomSelection(setSelection: Fragment) {
        when(setSelection){
            is ValidatorHomeFragment -> {
                binding?.bottomNavView?.selectedItemId = R.id.home
            }
            is ValidatorProfileFragment ->{
                binding?.bottomNavView?.selectedItemId = R.id.profile
            }
        }
    }


    fun replaceFragment(fragment: Fragment, addToStack: Boolean) {
        val fragmentManager = supportFragmentManager
        val transaction = fragmentManager.beginTransaction()
        transaction.replace(R.id.fragment_validator, fragment)
        if (addToStack) {
            transaction.addToBackStack(fragment.tag)
        }
        transaction.commit()
    }
    fun clearBackStack() {
        val fragmentManager: FragmentManager = supportFragmentManager
        if (fragmentManager.getBackStackEntryCount() > 0) {
            val entry: FragmentManager.BackStackEntry = fragmentManager.getBackStackEntryAt(0)
            fragmentManager.popBackStack(entry.getId(), FragmentManager.POP_BACK_STACK_INCLUSIVE)
        }
    }
    fun setBottomBarVisibility(isVisible:Boolean =false){
        binding?.bottomNavView?.visibility=if(isVisible) View.VISIBLE else View.GONE
        binding?.ivValidatorMyProduct?.visibility=if(isVisible) View.VISIBLE else View.GONE
    }
}