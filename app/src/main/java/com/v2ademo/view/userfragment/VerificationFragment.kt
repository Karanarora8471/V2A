package com.v2ademo.view.userfragment

import android.app.Dialog
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.Editable
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.TextPaint
import android.text.TextWatcher
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.text.style.UnderlineSpan
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.Toast
import androidx.core.graphics.drawable.toDrawable
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.google.gson.Gson
import com.v2ademo.R
import com.v2ademo.databinding.FragmentVerificationBinding
import com.v2ademo.databinding.OtpDialogBinding
import com.v2ademo.models.model.LoginResponse
import com.v2ademo.models.utils.SharedPrefManager
import com.v2ademo.view.activity.AuthActivity
import com.v2ademo.viewModel.AuthViewModel


class VerificationFragment(private val data: HashMap<String, Any>) : Fragment() {
    private lateinit var binding: FragmentVerificationBinding
    private var loginViewModel: AuthViewModel? = null
    private lateinit var dialog: Dialog
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentVerificationBinding.inflate(layoutInflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setUnderLineText()
        loginViewModel = ViewModelProvider(this)[AuthViewModel::class.java]
        apiObservers()
        clickListeners()
        binding.btnSubmit.isEnabled = false
        binding.pinview.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            }
            override fun afterTextChanged(s: Editable?) {
                binding.btnSubmit.isEnabled = s?.length == 4
                if (s?.length == 4) {
                    binding.btnSubmit.setTextColor(requireContext().getColor(R.color.white))

                } else {
                    binding.btnSubmit.setTextColor(requireContext().getColor(R.color.button_color))
                }
            }
        })
        binding.tvOtpInstruction.text=String.format(getString(R.string.text_Code_Sent),SharedPrefManager.getMaskPhoneNumber())

    }

    private fun clickListeners() {
        binding.ivBackArrow.setOnClickListener() {
            activity?.onBackPressedDispatcher?.onBackPressed()
        }
        binding.btnSubmit.setOnClickListener {
            val pin = binding.pinview.text.toString()

            if (pin.isNotEmpty()) {
                val signupData = data.apply {
                    put("otp", binding.pinview.text.toString())
                }
                if (data.get("fullName") == null) {
                    loginViewModel?.loadUserVerifyLogin(signupData)

                } else {
                    loginViewModel?.loadUserSignUpOtp(signupData)

                }
            }
        }
    }

    var loginIdData = hashMapOf<String, Any>()
    private fun apiObservers() {
        loginViewModel?.loginVerifyData?.observe(viewLifecycleOwner) { result ->
            if (result.isSuccessful) {
                val response = result.body()
                Log.e("LoginApiResponse", response.toString())
                response?.let { responseInternal ->

                    try {

                        val responseData = Gson().fromJson(
                            responseInternal,
                            LoginResponse::class.java
                        )
                        val loginId = responseData.data.user._id
                        SharedPrefManager.saveUserId(loginId)

                        SharedPrefManager.saveEmail(responseData.data.user.email)
                        val name = responseData.data.user.fullName
                        SharedPrefManager.saveFullName(name.toString())
                        loginIdData = HashMap<String, Any>().apply {
                            put("id", loginId)
                        }
                    } catch (e: Exception) {
                        print(e.message)
                    }
                }
                SharedPrefManager.setUserLoggedInStatus(true)
                showLoggedInSuccessfully()
            } else {
                val errorResponse = " Enter correct login otp"

                Toast.makeText(requireContext(), errorResponse, Toast.LENGTH_SHORT).show()
            }
        }
        loginViewModel?.signUpDataOtp?.observe(viewLifecycleOwner) { result ->
            if (result.isSuccessful) {
                val response = result.body()
                Log.e("SignupApiResponse", response.toString())
                response?.let { responseInternal ->
                    try {

                        val responseData = Gson().fromJson(
                            responseInternal,
                            com.v2ademo.models.model.SignupResponse::class.java
                        )
                        val loginId = responseData.data.user._id
                        val name = responseData.data.user.fullName
                        //val phone=responseData.data.user.phone
                        val createdDate=responseData.data.user.createdAt
                        SharedPrefManager.saveCreatedDate(createdDate)

                        SharedPrefManager.saveFullName(name)
                        //Log.e("SignupName", fullname)
                        loginIdData = HashMap<String, Any>().apply {
                            put("id", loginId)
                        }

                    } catch (e: Exception) {
                        print(e.message)
                    }

                }
                SharedPrefManager.setUserLoggedInStatus(true)
                showLoggedInSuccessfully()
            } else {
                val errorResponse = "Enter correct signup otp"
                Log.e("SignupApiError", errorResponse)
                Toast.makeText(requireContext(), errorResponse, Toast.LENGTH_SHORT).show()
            }
        }
    }



    private fun showLoggedInSuccessfully() {
        val dialogBinding = OtpDialogBinding.inflate(layoutInflater)
        dialog = Dialog(requireActivity())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setContentView(dialogBinding.root)
        dialog.window!!.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())

        dialogBinding.dialogCross.setOnClickListener {
            dialog.dismiss()
            (activity as AuthActivity).clearBackStack()
            (activity as AuthActivity).replaceFragment(RoleFragment(loginIdData), false)

        }
        dialogBinding.dialogOkButton.setOnClickListener {
            dialog.dismiss()
            (activity as AuthActivity).clearBackStack()
            (activity as AuthActivity).replaceFragment(RoleFragment(loginIdData), false)
        }
        dialog.show()
    }

    private fun setUnderLineText() {
        val text = "Didn’t receive code?  Resend"
        val spannable = SpannableStringBuilder(text)

        val targetText = "Resend"
        val startIndex = text.indexOf(targetText)
        val endIndex = startIndex + targetText.length

        if (startIndex >= 0) {
            spannable.setSpan(
                StyleSpan(Typeface.BOLD),
                startIndex,
                endIndex,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )

            spannable.setSpan(
                UnderlineSpan(),
                startIndex,
                endIndex,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )

            spannable.setSpan(
                ForegroundColorSpan(Color.parseColor("#222222")),
                startIndex,
                endIndex,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )

            val clickableSpan = object : ClickableSpan() {
                override fun onClick(widget: View) {
                    Toast.makeText(widget.context, "Resend clicked", Toast.LENGTH_SHORT).show()
                }

                override fun updateDrawState(ds: TextPaint) {
                    super.updateDrawState(ds)
                    ds.isUnderlineText = true
                    ds.color = Color.parseColor("#222222")
                }
            }

            spannable.setSpan(
                clickableSpan,
                startIndex,
                endIndex,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }

        binding.tvDoNotReceive.text = spannable
        binding.tvDoNotReceive.movementMethod = LinkMovementMethod.getInstance()
        binding.tvDoNotReceive.highlightColor = Color.TRANSPARENT
    }


}