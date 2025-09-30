package com.v2ademo.view.validatorFragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.v2ademo.R
import com.v2ademo.databinding.FragmentValidatorNoProductBinding
import com.v2ademo.databinding.FragmentValidatorViewDetailBinding
import com.v2ademo.view.activity.ValidatorActivity


class ValidatorNoProductFragment : Fragment() {
    private var binding: FragmentValidatorNoProductBinding? = null
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding=FragmentValidatorNoProductBinding.inflate(layoutInflater)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        (activity as ValidatorActivity).setBottomBarVisibility(true)
        clickListener()
    }

    private fun clickListener() {
        binding?.btnBackToHome?.setOnClickListener{
            (activity as ValidatorActivity).replaceFragment(ValidatorHomeFragment(),false)
        }
    }


}