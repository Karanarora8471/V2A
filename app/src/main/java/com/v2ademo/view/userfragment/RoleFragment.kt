package com.v2ademo.view.userfragment

import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Shader
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.preference.PreferenceManager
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
import com.v2ademo.databinding.DialogChooseValidatePopupBinding
import com.v2ademo.databinding.DialogKycVerificationBinding

import com.v2ademo.databinding.FragmentRoleBinding
import com.v2ademo.models.model.RoleResponse
import com.v2ademo.models.utils.Constants
import com.v2ademo.models.utils.Constants.KYC_LINK_GENERATED
import com.v2ademo.models.utils.Constants.KYC_LINK_PENDING
import com.v2ademo.models.utils.Constants.KYC_REQUEST_ACCEPTED
import com.v2ademo.models.utils.Constants.VALIDATOR_APPROVAL_PENDING
import com.v2ademo.models.utils.CustomDialog
import com.v2ademo.models.utils.SharedPrefManager
import com.v2ademo.view.activity.AuthActivity
import com.v2ademo.view.activity.UserActivity
import com.v2ademo.view.activity.ValidatorActivity
import com.v2ademo.view.useradapter.RoleAdapter
import com.v2ademo.viewModel.AuthViewModel


class RoleFragment(private val data: HashMap<String,Any>) : Fragment() {
    private  var binding: FragmentRoleBinding?=null
    private  var adapter: RoleAdapter?=null
    private  var roleList: ArrayList<com.v2ademo.models.model.Role> = arrayListOf()
    private var loginViewModel: AuthViewModel? = null
    private var selectedRole: String? = null
    private lateinit var dialog:Dialog

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentRoleBinding.inflate(layoutInflater)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        applyGradientToTextView()
        roleList = ArrayList()
        setAdapter()
        loginViewModel = ViewModelProvider(this)[AuthViewModel::class.java]
        clickListener()
        apiObserverRole()
    }

    private fun populateData() {
        roleList.clear()
        roleList.add(
            com.v2ademo.models.model.Role(
                R.drawable.buyer_seller_icon,
                "BUYER / SELLER",
                "Find it. Sell it. Love it."
            )
        )
        roleList.add(
            com.v2ademo.models.model.Role(
                R.drawable.validator_icon,
                "VALIDATOR",
                "Choose Your Role, Lead the Way"
            )
        )

    }

    private fun clickListener() {
        binding?.ivBack?.setOnClickListener {
            activity?.onBackPressed()
        }

        binding?.btnSubmit?.setOnClickListener() {
           // loginId = arguments?.getString("login_id")
            if (selectedRole.isNullOrEmpty()){

                return@setOnClickListener
            }
            val signupData=data.apply {
                selectedRole?.let { it1 -> put("role", it1) }
            }

            if (data.get("id")!=null) {
                loginViewModel?.loadUserRole(signupData)
            }

        }
    }

    private fun apiObserverRole() {
        loginViewModel?.userRoleData?.observe(viewLifecycleOwner) { result ->
            if (result.isSuccessful) {
                val response = result.body()
                Log.e("UserRoleResponse", response.toString())
                response.let { responseInternal->
                    val responseData=Gson().fromJson(responseInternal,
                        RoleResponse::class.java)
                    val tokenId= responseData.data.token
                    val name=responseData.data.user.fullName
                    when (selectedRole) {
                        Constants.ROLE_TYPE_USER -> {
                            SharedPrefManager.saveUserToken(tokenId)
                            val intent = Intent(requireContext(), UserActivity::class.java)
                            startActivity(intent)
                        }
                        Constants.ROLE_TYPE_VALIDATOR -> {
                            when (responseData.data.user.kycStatus) {
                                KYC_LINK_PENDING -> {
                                    Handler(Looper.getMainLooper()).postDelayed({
                                        SharedPrefManager.saveUserToken(tokenId)
                                        (activity as AuthActivity).replaceFragment(ContactFragment(),false)
                                    }, 1000)
                                }

                                VALIDATOR_APPROVAL_PENDING -> {
                                    CustomDialog.showCustomKycDialog(
                                        context = requireContext(),
                                        title = "Approval Pending",
                                        message = "Waiting for approval by trusted validator",
                                        onConfirm = {
                                        },
                                        onDismiss = {

                                        }
                                    )
                                }

                                KYC_LINK_GENERATED, KYC_REQUEST_ACCEPTED -> {
                                    CustomDialog.showCustomKycDialog(
                                        context = requireContext(),
                                        title = "KYC Pending",
                                        message = "Please complete your KYC using the link.",

                                        onConfirm = {

                                        },
                                        onDismiss = {

                                        }
                                    )
                                }

                                Constants.KYC_COMPLETE -> {
                                    SharedPrefManager.saveUserToken(tokenId)
                                    SharedPrefManager.saveFullName(name)
                                    SharedPrefManager.setUserRole(selectedRole.toString())
                                    val intent = Intent(requireContext(), ValidatorActivity::class.java)
                                    startActivity(intent)

                                }
                                else -> {

                                }
                            } }
                        else->{

                        }

                    }

                }
            } else {
                val errorResponse = " Enter correct Role"
                Log.e("UserRoleError", errorResponse)

                Toast.makeText(requireContext(), errorResponse, Toast.LENGTH_SHORT).show()
            }
        }
    }



    private fun setAdapter() {
        populateData()
        adapter = RoleAdapter(requireContext(), roleList, object :
            com.v2ademo.models.utils.OnClickListenerAdapter {
            override fun onClick(pos: Int) {
                if(pos == 0){
                   selectedRole = Constants.ROLE_TYPE_USER

                }else{
                     selectedRole = Constants.ROLE_TYPE_VALIDATOR
                }
            }

        })
        binding?.rvRole?.adapter = adapter
    }

    // Function for text gradient
    private fun applyGradientToTextView() {
        val textView = binding?.tvYou

        val text = "You're in!"
        textView?.text = text
        textView?.viewTreeObserver?.addOnGlobalLayoutListener {
            val width = textView.paint.measureText(text)

            val textShader = LinearGradient(
                0f, 0f, width, textView.textSize,
                intArrayOf(
                    Color.parseColor("#02BD16"),
                    Color.parseColor("#007B00")
                ),
                null,
                Shader.TileMode.CLAMP
            )

            textView.paint.shader = textShader
            textView.invalidate()
        }
    }

}