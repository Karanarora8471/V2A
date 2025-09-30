package com.v2ademo.view.userfragment

import android.os.Bundle
import android.text.SpannableString
import android.text.style.UnderlineSpan
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.v2ademo.databinding.FragmentPaymentInformationBinding


class PaymentInformationFragment : Fragment() {
    private var binding: FragmentPaymentInformationBinding?=null


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding =FragmentPaymentInformationBinding.inflate(layoutInflater)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding?.ivBack?.setOnClickListener{
            activity?.onBackPressedDispatcher?.onBackPressed()
        }
       val price = arguments?.getString("key_one","")
        binding?.tvAmountShow?.text =price

        val data = "View All Bids"
        val content = SpannableString(data)
        content.setSpan(UnderlineSpan(), 0, data.length, 0)
        binding?.tvViewBids?.setText(content)
    }
    }


