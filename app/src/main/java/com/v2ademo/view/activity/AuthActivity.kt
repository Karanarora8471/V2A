package com.v2ademo.view.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.v2ademo.R
import com.v2ademo.databinding.ActivityAuthBinding
import com.v2ademo.models.utils.Constants.ROLE_TYPE_USER
import com.v2ademo.models.utils.Constants.ROLE_TYPE_VALIDATOR

import com.v2ademo.models.utils.SharedPrefManager
import com.v2ademo.view.userfragment.LoginFragment

class AuthActivity : AppCompatActivity() {
    private var binding:ActivityAuthBinding?=null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding=ActivityAuthBinding.inflate(layoutInflater)
        setContentView(binding?.root)

        if (SharedPrefManager.getUserLoggedInStatus() == true) {
            if (SharedPrefManager.getUserRole() ==ROLE_TYPE_USER) {
                val intent = Intent(this, UserActivity::class.java)
                startActivity(intent)
            } else if (SharedPrefManager.getUserRole()==ROLE_TYPE_VALIDATOR) {
                val intent = Intent(this, ValidatorActivity::class.java)
                startActivity(intent)
            }else{
                replaceFragment(LoginFragment(),false)

            }
        } else {
            replaceFragment(LoginFragment(),false)

        }


    }
     fun replaceFragment(fragment: Fragment, addToStack: Boolean) {
        val fragmentManager = supportFragmentManager
        val transaction = fragmentManager.beginTransaction()
        transaction.replace(R.id.fragment_auth, fragment)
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

}