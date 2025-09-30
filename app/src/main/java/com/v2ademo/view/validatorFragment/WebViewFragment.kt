package com.v2ademo.view.validatorFragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.WebViewClient
import com.v2ademo.R
import com.v2ademo.databinding.FragmentTermsConditionBinding
import com.v2ademo.databinding.FragmentWebViewBinding
import com.v2ademo.view.activity.UserActivity
import com.v2ademo.view.activity.ValidatorActivity


class WebViewFragment : Fragment() {
    private var binding: FragmentWebViewBinding?=null
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding =FragmentWebViewBinding.inflate(layoutInflater)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        (activity as ValidatorActivity).setBottomBarVisibility(false)

        binding?.webView?.loadUrl("https://write.geeksforgeeks.org")
        binding?.webView?.settings?.javaScriptEnabled = true
        binding?.webView?.webViewClient = WebViewClient()

    }


}