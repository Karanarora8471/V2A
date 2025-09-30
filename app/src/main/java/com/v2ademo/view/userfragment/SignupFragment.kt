package com.v2ademo.view.userfragment

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.location.Geocoder
import android.location.LocationManager
import android.os.Bundle
import android.provider.Settings
import android.text.Spannable
import android.text.SpannableString
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.text.style.StyleSpan
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.widget.AppCompatEditText
import androidx.core.app.ActivityCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.hbb20.CountryCodePicker
import com.v2ademo.R
import com.v2ademo.databinding.ActivitySignUpBinding
import com.v2ademo.models.utils.LocationPermissionHelper
import com.v2ademo.models.utils.SharedPrefManager
import com.v2ademo.view.activity.AuthActivity
import com.v2ademo.viewModel.AuthViewModel
import java.util.Locale

class SignupFragment : Fragment() {
    private var longitude: Double? = null
    private lateinit var binding: ActivitySignUpBinding
    private var loginViewModel: AuthViewModel? = null
    var shouldObserve = false
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var mainActivity: Context? = null
    private var latitude : Double?= null
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = ActivitySignUpBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val ccp: CountryCodePicker = binding.ccp
        val PhoneNumber: AppCompatEditText = binding.etPhoneNumber
        ccp.registerCarrierNumberEditText(PhoneNumber)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireContext())
        setBoldSpan()
        setFocusedColor()
        setForegroundSpan()
        getLocation()
        loginViewModel = ViewModelProvider(this)[AuthViewModel::class.java]
        apiObservers()
        clickListeners()
    }

    private fun fetchCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(
                requireContext(),
                android.Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            LocationPermissionHelper.requestFineLocationPermission(this@SignupFragment)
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
                            val address = addresses[0].getAddressLine(0)
                            binding.edtLocation.setText(address)
                        } else {
                            binding.edtLocation.setText("Address not found")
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



    private fun isLocationEnabled(): Boolean {
        val locationManager =
            requireContext().getSystemService(Context.LOCATION_SERVICE) as LocationManager
        return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) || locationManager.isProviderEnabled(
            LocationManager.NETWORK_PROVIDER
        )
    }


    private fun clickListeners() {
        binding.ivBack.setOnClickListener() {
            activity?.onBackPressed()
        }
        binding.edtLocation.setOnClickListener {
            getLocation()
        }

        binding.btnSignUp.setOnClickListener {
            val phone = binding.ccp.fullNumberWithPlus

            val name = binding.edtFullName.text?.toString()?.trim()
            val email = binding.edtEmail.text?.toString()
            val location = binding.edtLocation.text?.toString()

            if (name.isNullOrEmpty()) {
                Toast.makeText(requireContext(), "Name is required", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

//            if (phone.isNullOrEmpty() || !isValidPhoneNumber(phone)) {
//                Toast.makeText(requireContext(), "Enter Phone Number", Toast.LENGTH_SHORT).show()
//                return@setOnClickListener
//            }

            if (email.isNullOrEmpty() || !isValidEmail(email)) {
                Toast.makeText(requireContext(), "Enter Email", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

//            if (location.isNullOrEmpty()) {
//                Toast.makeText(requireContext(), "Location is required", Toast.LENGTH_SHORT).show()
//                return@setOnClickListener
//            }
            callLoginApi()
            shouldObserve = true

        }
    }

    private fun getLocation(){
        when {
            !isLocationEnabled() -> {
                startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
            }
            !LocationPermissionHelper.hasAccessFinePermission(requireContext()) -> {
                LocationPermissionHelper.requestFineLocationPermission(this)
            }

            else -> {
                fetchCurrentLocation()
            }
        }
    }
    var signupData = hashMapOf<String, Any>()
    private fun callLoginApi() {
        binding.apply {
            val phone = ccp.fullNumberWithPlus
           val maskPhone= maskPhoneNumber(phone)
            SharedPrefManager.saveMaskPhoneNumber(maskPhone)
            SharedPrefManager.savePhoneNumber(phone)
            val fullName = edtFullName.text.toString().trim()

            signupData = HashMap<String, Any>().apply {
                put("fullName", fullName)
                put("phone", phone)

                latitude?.let { put("latitude", it) }
                longitude?.let { put("longitude", it) }
                put("email", edtEmail.text.toString())
                put("isoCode", ccp.selectedCountryNameCode)
                put("countryCode", ccp.selectedCountryCode)
                put("address", edtLocation.text.toString())
            }
            loginViewModel?.loadUserSignUpOtp(signupData)
        }


    }
    private fun maskPhoneNumber(phone: String): String {
        return if (phone.length >= 4) {
            "****" + phone.takeLast(4)
        } else {
            phone
        }
    }

    private fun apiObservers() {
        loginViewModel?.signUpDataOtp?.observe(viewLifecycleOwner) { result ->
            if (result.isSuccessful) {
                if (shouldObserve) {
                    shouldObserve = false
                    val verificationFragment = VerificationFragment(signupData)
                    (activity as AuthActivity).replaceFragment(verificationFragment, true)

                }

            } else {
                shouldObserve = false
                val errorResponse = result.message()
                Log.e("SignupResponse", errorResponse)

            }
        }
    }

    private fun isValidPhoneNumber(phone: String): Boolean {
        return phone.length == 11 // Example check for phone number length
    }

    private fun isValidEmail(email: String): Boolean {
        return email.matches(Regex("^[A-Za-z0-9+_.-]+@(.+)$"))
    }


    private fun setForegroundSpan() {
        val text = "By proceeding, I agree to the Terms & Conditions and Privacy Policy."
        val spannableText = SpannableString(text)

        val termsText = "Terms & Conditions"
        val privacyText = "Privacy Policy"

        val termsClickableSpan = object : ClickableSpan() {
            override fun onClick(widget: View) {
                Toast.makeText(widget.context, "Terms & Conditions clicked", Toast.LENGTH_SHORT)
                    .show()
            }

            override fun updateDrawState(ds: TextPaint) {
                super.updateDrawState(ds)
                ds.color = Color.BLUE
                ds.isUnderlineText = false
            }
        }

        val privacyClickableSpan = object : ClickableSpan() {
            override fun onClick(widget: View) {
                Toast.makeText(widget.context, "Privacy Policy clicked", Toast.LENGTH_SHORT).show()
            }

            override fun updateDrawState(ds: TextPaint) {
                super.updateDrawState(ds)
                ds.color = Color.BLUE
                ds.isUnderlineText = false
            }
        }

        var startIndex = text.indexOf(termsText)
        var endIndex = startIndex + termsText.length

        spannableText.setSpan(
            termsClickableSpan,
            startIndex,
            endIndex,
            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        spannableText.setSpan(
            StyleSpan(Typeface.BOLD),
            startIndex,
            endIndex,
            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        startIndex = text.indexOf(privacyText)
        endIndex = startIndex + privacyText.length

        spannableText.setSpan(
            privacyClickableSpan,
            startIndex,
            endIndex,
            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        spannableText.setSpan(
            StyleSpan(Typeface.BOLD),
            startIndex,
            endIndex,
            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        binding.tvTerms.text = spannableText
        binding.tvTerms.movementMethod = LinkMovementMethod.getInstance()
        binding.tvTerms.highlightColor = Color.TRANSPARENT
    }


    private fun setFocusedColor() {
        binding.etPhoneNumber.setOnFocusChangeListener { view, hasFocus ->
            if (hasFocus) {
                binding.llNumber.setBackgroundResource(R.drawable.dr_focused)
            } else {
                binding.llNumber.setBackgroundResource(R.drawable.dr_normal)
            }
        }

    }

    private fun setBoldSpan() {
        val text = "By proceeding, I agree to the Terms & Conditions and Privacy Policy."
        val boldSpannableText = SpannableString(text)

        val boldText = "Terms & Conditions"
        val startIndex = text.indexOf(boldText)

        if (startIndex >= 0) {
            boldSpannableText.setSpan(
                StyleSpan(Typeface.BOLD),
                startIndex,
                startIndex + boldText.length,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }

        binding.tvTerms.text = boldSpannableText
    }
}