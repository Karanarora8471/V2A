package com.v2ademo.view.userfragment

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.ContactsContract
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.ViewModelProvider
import com.google.gson.Gson
import com.v2ademo.R

import com.v2ademo.databinding.FragmentContactBinding
import com.v2ademo.models.model.Contact
import com.v2ademo.models.model.ValidatorData
import com.v2ademo.models.model.VerifiedValidatorData
import com.v2ademo.models.model.VerifiedValidatorsListResponse
import com.v2ademo.view.activity.AuthActivity
import com.v2ademo.view.activity.ValidatorActivity
import com.v2ademo.view.useradapter.ContactAdapter
import com.v2ademo.view.validatorFragment.ValidatorHomeFragment
import com.v2ademo.viewModel.ValidatorViewModel


class ContactFragment : Fragment() {
    private  var binding: FragmentContactBinding?=null
    private  var adapter: ContactAdapter?=null
    private var phoneNumberList: MutableList<String> = mutableListOf()
    private var validatedContacts: List<ValidatorData> = listOf()
    private var contactViewModel:ValidatorViewModel?=null
    private var selectedValidatorId: String? = null


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding=FragmentContactBinding.inflate(layoutInflater)
        return binding?.root
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
            super.onViewCreated(view, savedInstanceState)
        contactViewModel=ViewModelProvider(this)[ValidatorViewModel::class.java]

        if (ContextCompat.checkSelfPermission(
                requireContext(), android.Manifest.permission.READ_CONTACTS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                requireActivity(),
                arrayOf(android.Manifest.permission.READ_CONTACTS),
                100
            )
        } else {
            readContacts()
        }
        clickListener()
        apiObserver()

    }
    private fun validationRequestApi() {
        val validationRequestMap=HashMap<String,Any>().apply{
            put("validatorId",selectedValidatorId.toString())
        }
        contactViewModel?.loadValidationRequestData(validationRequestMap)
    }
    private fun callVerifiedValidatorsApi() {
        val contactListMap=HashMap<String,Any>().apply{
            put("phone",phoneNumberList)
        }
        contactViewModel?.loadVerifiedValidatorsData(contactListMap)
    }

    private fun apiObserver() {
        contactViewModel?.verifiedValidatorsData?.observe(viewLifecycleOwner){ result->
            if(result.isSuccessful){

            val response = result.body()

                Log.e("VerifiedValidatorsList",response.toString())
            response?.let { responseInternal ->
                try {
                    val verifiedValidatorData =
                        Gson().fromJson(
                            responseInternal,
                           VerifiedValidatorsListResponse::class.java
                        )
                    validatedContacts=verifiedValidatorData.data.validators
                    Log.e("API_RESPONSE", validatedContacts.toString())

                    setAdapter()
                } catch (e: Exception) {
                    print(e.message)
                }
            }
                Toast.makeText(requireContext(),"Please Select Validator",Toast.LENGTH_SHORT).show()
        } else {
            val errorResponse = "Error"
            Log.e("VerifiedValidatorsList", errorResponse)
        }
        }
        contactViewModel?.validationRequestData?.observe(viewLifecycleOwner){ result->
            if(result.isSuccessful){

                val response = result.body()

                Log.e("validationRequestData",response.toString())
                response?.let { responseInternal ->
                    try {



                    } catch (e: Exception) {
                        print(e.message)
                    }
                }
                (activity as AuthActivity).startActivity(Intent(requireContext(),ValidatorActivity::class.java))
                (activity as AuthActivity).finish()
            } else {
                val errorResponse = "Error"
                Log.e("validationRequestData", errorResponse)
            }
        }

    }

    private fun setAdapter() {
        adapter = ContactAdapter(requireContext(), validatedContacts) {  position->

            val selectedContact = validatedContacts[position]
            val validatorId = selectedContact.id
            selectedValidatorId =validatorId

            binding?.btnSubmit?.isEnabled = true
            binding?.btnSubmit?.setTextColor(requireContext().getColor(R.color.white))


        }

        binding?.rvContact?.adapter = adapter

    }
    private fun clickListener() {
        binding?.ivBack?.setOnClickListener {
            activity?.onBackPressed()
        }

        binding?.btnSubmit?.setOnClickListener{
            validationRequestApi()

        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 100 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            readContacts()
        }
    }

    private fun readContacts() {
        phoneNumberList.clear()

        val resolver = requireContext().contentResolver
        val contactCursor = resolver.query(
            ContactsContract.Contacts.CONTENT_URI,
            null,
            null,
            null,
            "${ContactsContract.Contacts.DISPLAY_NAME} ASC"
        )

        contactCursor?.use { cursor ->
            val idIndex = cursor.getColumnIndexOrThrow(ContactsContract.Contacts._ID)
            val hasPhoneNumberIndex = cursor.getColumnIndexOrThrow(ContactsContract.Contacts.HAS_PHONE_NUMBER)

            while (cursor.moveToNext()) {
                val contactId = cursor.getLong(idIndex)
                val hasPhoneNumber = cursor.getInt(hasPhoneNumberIndex)

                if (hasPhoneNumber > 0) {
                    val phoneCursor = resolver.query(
                        ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                        null,
                        "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?",
                        arrayOf(contactId.toString()),
                        null
                    )

                    phoneCursor?.use { phones ->
                        val phoneIndex = phones.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER)
                        while (phones.moveToNext()) {
                            val phone = phones.getString(phoneIndex)
                            val normalized = phone.replace("[^\\d]".toRegex(), "").takeLast(10)
                            if (normalized.isNotEmpty() && !phoneNumberList.contains(normalized)) {
                                phoneNumberList.add(normalized)
                            }
                        }
                    }
                }
            }
        }

        callVerifiedValidatorsApi()
    }



}