package com.v2ademo.view.userfragment

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.Spannable
import android.text.SpannableString
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.annotation.ColorRes
import androidx.appcompat.widget.AppCompatEditText
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.hbb20.CountryCodePicker
import com.v2ademo.R
import com.v2ademo.databinding.ActivityLoginBinding
import com.v2ademo.models.utils.SharedPrefManager
import com.v2ademo.view.activity.AuthActivity
import com.v2ademo.viewModel.AuthViewModel

class LoginFragment : Fragment() {

    private lateinit var binding: ActivityLoginBinding
    private var loginViewModel: AuthViewModel? = null
    var shouldObserve = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = ActivityLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onResume() {
        super.onResume()
        setStatusBarColor(R.color.status_bar_color)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val ccp: CountryCodePicker = binding.ccp
        val etPhoneNumber: AppCompatEditText = binding.edtPhoneNumber
        // Connecting editTextPhoneNumber with country code picker
        ccp.registerCarrierNumberEditText(etPhoneNumber)
        setBoldSpan()
        setFocusedColor()
        loginViewModel = ViewModelProvider(this)[AuthViewModel::class.java]
        apiObservers()
        clickListeners()

    }

    private fun clickListeners() {
        binding.btnLogin.setOnClickListener {
            val phone = binding.edtPhoneNumber.text?.trim()
            if (isValidPhoneNumber(phone.toString())) {
                callLoginApi()
                shouldObserve = true
            } else {
                Toast.makeText(
                    requireContext(),
                    "Enter Your Phone Number Correctly",
                    Toast.LENGTH_SHORT
                ).show()
            }


        }
    }

    private fun callLoginApi() {
        val phone = binding.ccp.fullNumberWithPlus
       val maskPhone= maskPhoneNumber(phone)
        SharedPrefManager.saveMaskPhoneNumber(maskPhone)
        SharedPrefManager.savePhoneNumber(phone)
        loginViewModel?.loadUserLogin(phone)

    }
    private fun maskPhoneNumber(phone: String): String {
        return if (phone.length >= 4) {
            "****" + phone.takeLast(4)
        } else {
            phone
        }
    }


    private fun apiObservers() {
        loginViewModel?.loginData?.observe(viewLifecycleOwner) { result ->
            val response = result.message()
            if (result.isSuccessful) {
                val phone = binding.ccp.fullNumberWithPlus
                val response = result.body()

                if (shouldObserve) {
                    shouldObserve = false
                    val jsonData = HashMap<String, Any>().apply {
                        put("phone", phone)
                    }
                    val verificationFragment = VerificationFragment(jsonData)
                    (activity as AuthActivity).replaceFragment(verificationFragment, true)
                }


            } else {
                shouldObserve = false
                val response = result.message()

                Toast.makeText(requireContext(), response, Toast.LENGTH_SHORT).show()
            }
        }
    }


    //Validation of Phone Number
    private fun isValidPhoneNumber(phone: String): Boolean {
        return phone.length == 11
    }

    //set statusbar color
    private fun setStatusBarColor(@ColorRes colorResId: Int) {
        activity?.window?.statusBarColor = ContextCompat.getColor(requireContext(), colorResId)
    }

    private fun setFocusedColor() {
        binding.edtPhoneNumber.setOnFocusChangeListener { view, hasFocus ->
            if (hasFocus) {
                binding.llNumber.setBackgroundResource(R.drawable.dr_focused)
            } else {
                binding.llNumber.setBackgroundResource(R.drawable.dr_normal)
            }
        }

    }

    private fun setBoldSpan() {
        val text = "Don’t have an account? Sign up"
        val spannableText = SpannableString(text)

        val clickableText = "Sign up"
        val startIndex = text.indexOf(clickableText)

        if (startIndex >= 0) {
            spannableText.setSpan(
                StyleSpan(Typeface.BOLD),
                startIndex,
                startIndex + clickableText.length,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )

            spannableText.setSpan(
                ForegroundColorSpan(Color.parseColor("#222222")),
                startIndex,
                startIndex + clickableText.length,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )

            val clickableSpan = object : ClickableSpan() {
                override fun onClick(widget: View) {
                    (activity as AuthActivity).replaceFragment(SignupFragment(), true)
                }

                override fun updateDrawState(ds: TextPaint) {
                    super.updateDrawState(ds)
                    ds.isUnderlineText = false
                    ds.color = Color.parseColor("#222222")
                }
            }

            spannableText.setSpan(
                clickableSpan,
                startIndex,
                startIndex + clickableText.length,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }

        binding.tvSignup.text = spannableText
        binding.tvSignup.movementMethod = LinkMovementMethod.getInstance()
        binding.tvSignup.highlightColor =
            Color.TRANSPARENT // Optional: removes highlight when clicked
    }

}