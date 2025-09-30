package com.v2ademo.view.validatorFragment

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.v2ademo.databinding.FragmentValidatorHelpScreenBinding
import com.v2ademo.models.utils.SharedPrefManager
import com.v2ademo.view.activity.ValidatorActivity
import com.v2ademo.viewModel.ValidatorViewModel


class ValidatorHelpScreenFragment : Fragment() {
    private var binding: FragmentValidatorHelpScreenBinding?=null
    private var contactUsViewModel: ValidatorViewModel?=null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding =FragmentValidatorHelpScreenBinding.inflate(layoutInflater)
        return binding?.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        (activity as ValidatorActivity).setBottomBarVisibility(false)
        contactUsViewModel= ViewModelProvider(this)[ValidatorViewModel::class.java]

        clickListener()
        apiObserver()

    }

    private fun clickListener() {
        binding?.ivBack?.setOnClickListener {
            activity?.onBackPressedDispatcher?.onBackPressed()
        }
        binding?.ivCall?.setOnClickListener {
            val phoneNumber = SharedPrefManager.getPhoneNumber()
            val intent = Intent(Intent.ACTION_DIAL)
            intent.data = Uri.parse("tel:$phoneNumber")
            startActivity(intent)
        }
        binding?.ivEmail?.setOnClickListener {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "message/rfc822"
                putExtra(Intent.EXTRA_EMAIL, arrayOf("Karanarora8471@gmail.com"))
                putExtra(Intent.EXTRA_SUBJECT, "Your Subject Here")
                putExtra(Intent.EXTRA_TEXT, "Hello,")
            }

            try {
                startActivity(Intent.createChooser(intent, "Choose an Email app"))
            } catch (e: ActivityNotFoundException) {
                Toast.makeText(requireContext(), "No email app found", Toast.LENGTH_SHORT).show()
            }
        }
        binding?.buttonSubmit?.setOnClickListener {

                val contactUsMap = HashMap<String, Any>().apply {
                    put("transactionId", binding?.edtTransactionId?.text.toString())
                    put("message", binding?.edtMessage?.text.toString())
                }
                contactUsViewModel?.loadContactUsData(contactUsMap)
            }


    }

    private fun apiObserver() {
        contactUsViewModel?.contactUsData?.observe(viewLifecycleOwner){result->
            Log.e("contactUsData", result.body().toString())
            val response = result.body()
            if (result.isSuccessful){
                response?.let {
                        responseInternal->
                    try {
                        //val responseData= Gson().fromJson(responseInternal, TransactionResponse::class.java)

                    }
                    catch (e:Exception){
                        print(e.message)
                    } }
                (activity as ValidatorActivity).replaceFragment(ValidatorProfileFragment(), true)
            }
            else{
                val errorResponse = "Error"
                Log.e("contactUsData", errorResponse)
            } }
    }


}