package com.v2ademo.view.userfragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.v2ademo.databinding.FragmentEmptyBankDetailBinding
import com.v2ademo.view.activity.UserActivity

class EmptyBankDetailFragment : Fragment() {
    private var binding: FragmentEmptyBankDetailBinding?=null


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding =FragmentEmptyBankDetailBinding.inflate(layoutInflater)
        return binding?.root
    }



    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        (activity as UserActivity).setBottomBarVisibility(false)
        //Click Handle
        binding?.ivBack?.setOnClickListener{
            activity?.onBackPressedDispatcher?.onBackPressed()
        }
        binding?.btnAddBank?.setOnClickListener{
            (activity as UserActivity)?.replaceFragment(AddBankFragment(),true)
        }
    }


}