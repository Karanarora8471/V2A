package com.v2ademo.view.validatorFragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.v2ademo.R
import com.v2ademo.databinding.FragmentTermsConditionBinding
import com.v2ademo.databinding.FragmentValidatorTermsConditionBinding
import com.v2ademo.view.activity.UserActivity
import com.v2ademo.view.activity.ValidatorActivity


class ValidatorTermsConditionFragment : Fragment() {
    private var binding: FragmentValidatorTermsConditionBinding?=null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding =FragmentValidatorTermsConditionBinding.inflate(layoutInflater)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        (activity as ValidatorActivity).setBottomBarVisibility(false)
        binding?.ivBack?.setOnClickListener{
            activity?.onBackPressedDispatcher?.onBackPressed()
        }
    }


}