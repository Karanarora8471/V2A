package com.v2ademo.view.validatorFragment

import android.content.pm.PackageManager
import android.location.Geocoder
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.gson.Gson
import com.v2ademo.R
import com.v2ademo.databinding.FragmentProfileInfoBinding
import com.v2ademo.databinding.FragmentValidatorProfileInfoBinding
import com.v2ademo.models.model.EditProfileInfoResponse
import com.v2ademo.models.model.ProfileInformationResponse
import com.v2ademo.models.utils.LocationPermissionHelper
import com.v2ademo.models.utils.SharedPrefManager
import com.v2ademo.view.activity.UserActivity
import com.v2ademo.view.activity.ValidatorActivity
import com.v2ademo.view.userfragment.ProfileFragment
import com.v2ademo.viewModel.AuthViewModel
import com.v2ademo.viewModel.ValidatorViewModel
import java.util.Locale


class ValidatorProfileInfoFragment : Fragment() {
    private var binding: FragmentValidatorProfileInfoBinding? = null
    private var isFrom: Boolean = false
    private var profileInfoViewModel: ValidatorViewModel? = null
    private var latitude : Double?= null
    private var longitude : Double?= null
    private var address : String?= null
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentValidatorProfileInfoBinding.inflate(layoutInflater)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        (activity as ValidatorActivity).setBottomBarVisibility(false)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireContext())
        profileInfoViewModel = ViewModelProvider(this)[ValidatorViewModel::class.java]
        profileInfoViewModel?.loadValidatorProfileInfoData()
        clickListener()
        setFocusedColor()
        apiObserver()
        fetchCurrentLocation()
    }
    private fun fetchCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(
                requireContext(),
                android.Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            LocationPermissionHelper.requestFineLocationPermission(this@ValidatorProfileInfoFragment)
            return
        }

        fusedLocationClient.lastLocation
            .addOnSuccessListener { location ->
                if (location != null) {
                    latitude = location.latitude
                    longitude = location.longitude
                    if (latitude != null && longitude != null) {
                        val geocoder = Geocoder(requireContext(), Locale.getDefault())
                        val addresses = geocoder.getFromLocation(latitude!!, longitude!!, 1)
                        if (!addresses.isNullOrEmpty()) {
                            address = addresses[0].getAddressLine(0)
                            binding?.edtLocation?.setText(address)
                        } else {
                            binding?.edtLocation?.setText("Address not found")
                        }
                    }


                }
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "Failed to get location", Toast.LENGTH_SHORT)
                    .show()
            }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == LocationPermissionHelper.BASIC_PERMISSION_REQUESTCODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                fetchCurrentLocation()
            } else {
                Toast.makeText(requireContext(), "Location permission denied", Toast.LENGTH_SHORT).show()
            }
        }
    }
    private fun clickListener() {

        binding?.ivBack?.setOnClickListener {
            activity?.onBackPressedDispatcher?.onBackPressed()
        }
        binding?.ivProfileEdit?.setOnClickListener {
            binding?.tvProfileInfo?.text = "Edit your Info"
            binding?.edtLocation?.setCompoundDrawablesRelativeWithIntrinsicBounds(
                null,
                null,
                ContextCompat.getDrawable(requireContext(), R.drawable.gps),
                null
            )
            binding?.btnSubmit?.visibility = View.GONE
            binding?.ivProfileEdit?.visibility = View.GONE
            binding?.btnSave?.visibility = View.VISIBLE
        }
        binding?.btnSubmit?.setOnClickListener {
            (activity as ValidatorActivity).replaceFragment(ValidatorProfileFragment(), false)

        }
        binding?.btnSave?.setOnClickListener {
            callEditProductApi()

        }
    }
    private fun apiObserver() {
        profileInfoViewModel?.validatorProfileInfoData?.observe(viewLifecycleOwner) { result ->
            Log.e("ProfileInformation", result.body().toString())
            if (result.isSuccessful) {
                val response = result.body()
                response?.let { responseInternal ->
                    try {
                        val responseData =
                            Gson().fromJson(
                                responseInternal,
                                ProfileInformationResponse::class.java

                            )
                        binding?.edtName?.setText(responseData.data.user.fullName)
                        binding?.etPhoneNumber?.setText(responseData.data.user.phone)
                        binding?.edtEmail?.setText(responseData.data.user.email)
                        binding?.edtLocation?.setText(responseData.data.user.address)


                    } catch (e: Exception) {
                        print(e.message)
                    }

                }
            } else {
                val errorResponse = "Error"
                Log.e("ProfileInformation", errorResponse)
            }
        }
        profileInfoViewModel?.validatorEditProfileInfoData?.observe(viewLifecycleOwner) { result ->
            Log.e("EditProfileInformation", result.body().toString())
            if (result.isSuccessful) {
                val response = result.body()
                response?.let { responseInternal ->
                    try {
                        val responseData =
                            Gson().fromJson(
                                responseInternal,
                                EditProfileInfoResponse::class.java)
                        val name=responseData.data.fullName
                        SharedPrefManager.saveFullName(name)


                    } catch (e: Exception) {
                        print(e.message)
                    }

                }
                (activity as ValidatorActivity).replaceFragment(ValidatorProfileFragment(), false)
            } else {
                val errorResponse = "Error"
                Log.e("EditProfileInformation", errorResponse)
            }
        }
    }

    private fun callEditProductApi() {
        val editProductData = HashMap<String, Any>().apply {
            put("name",binding?.edtName?.text.toString() )
            put("email", binding?.edtEmail?.text.toString())
            put("address", address.toString())
            put("latitude",latitude.toString())
            put("longitude", longitude.toString())
        }
        profileInfoViewModel?.loadValidatorEditProfileInfoData(editProductData)
    }

    private fun setFocusedColor() {
        binding?.etPhoneNumber?.setOnFocusChangeListener { view, hasFocus ->
            if (hasFocus) {
                binding?.llNumber?.setBackgroundResource(R.drawable.dr_focused)
            } else {
                binding?.llNumber?.setBackgroundResource(R.drawable.dr_normal)
            }
        }

    }


}