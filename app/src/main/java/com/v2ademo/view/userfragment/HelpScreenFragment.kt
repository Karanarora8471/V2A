package com.v2ademo.view.userfragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.v2ademo.databinding.FragmentHelpScreenBinding
import com.v2ademo.view.activity.UserActivity


class HelpScreenFragment : Fragment() {
    private var binding: FragmentHelpScreenBinding?=null


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        binding =FragmentHelpScreenBinding.inflate(layoutInflater)
        return binding?.root


    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        (activity as UserActivity).setBottomBarVisibility(false)
        //Click Handle
        binding?.ivBack?.setOnClickListener{
            activity?.onBackPressedDispatcher?.onBackPressed()
        }
        binding?.buttonSubmit?.setOnClickListener{
            (activity as UserActivity).replaceFragment(ProfileFragment(), true)

        }
    }


}