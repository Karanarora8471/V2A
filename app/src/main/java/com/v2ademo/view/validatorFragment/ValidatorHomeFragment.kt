package com.v2ademo.view.validatorFragment

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.LocationManager
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.lifecycle.ViewModelProvider
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.gson.Gson
import com.v2ademo.R
import com.v2ademo.databinding.FragmentValidatorHomeBinding
import com.v2ademo.databinding.FragmentValidatorProfileBinding
import com.v2ademo.models.model.HomeItem
import com.v2ademo.models.model.Order
import com.v2ademo.models.utils.LocationPermissionHelper
import com.v2ademo.models.utils.SharedPrefManager
import com.v2ademo.view.activity.UserActivity
import com.v2ademo.view.activity.ValidatorActivity
import com.v2ademo.view.userfragment.HomeFragment
import com.v2ademo.view.validatoradapter.HomeValidatorAdapter
import com.v2ademo.viewModel.ValidatorViewModel
import java.util.Locale


class ValidatorHomeFragment : Fragment() {
    private var binding: FragmentValidatorHomeBinding?=null
    private var productList:ArrayList<Order> = arrayListOf()
    private var productAdapter:HomeValidatorAdapter?=null
    private var validatorOrderViewModel:ValidatorViewModel?=null
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var latitude:Double?=null
    private var longitude:Double?=null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding=FragmentValidatorHomeBinding.inflate(layoutInflater)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        (activity as ValidatorActivity).setBottomSelection(this)
        (activity as ValidatorActivity).setBottomBarVisibility(true)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireContext())
        validatorOrderViewModel=ViewModelProvider(this)[ValidatorViewModel::class.java]
        binding?.refreshLayout?.setOnRefreshListener {
            binding?.refreshLayout?.isRefreshing = false
            callValidatorOrderApi()
        }
        binding?.ivNotification?.setOnClickListener{
            Toast.makeText(requireContext(), "Notification Clicked", Toast.LENGTH_SHORT).show()
        }
        val userName = SharedPrefManager.getFullName()
        binding?.tvWelcome?.text = String.format(getString(R.string.text_UserName), userName)

        getLocation()
        setAdapter()
        apiObserver()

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
    private fun fetchCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(
                requireContext(),
                android.Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            LocationPermissionHelper.requestFineLocationPermission(this@ValidatorHomeFragment)
            return
        }

        fusedLocationClient.lastLocation
            .addOnSuccessListener { location ->
                if (location != null) {
                    latitude = location.latitude
                    longitude = location.longitude
                    callValidatorOrderApi()

                    if (latitude != null && longitude != null) {
                        val geocoder = Geocoder(requireContext(), Locale.getDefault())
                        val addresses = geocoder.getFromLocation(latitude!!, longitude!!, 1)
                        if (!addresses.isNullOrEmpty()) {
                            val address = addresses[0].getAddressLine(0)
                            binding?.tvAddress?.text = address
                        } else {
                            binding?.tvAddress?.text = "Address not found"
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

    private fun apiObserver() {
        validatorOrderViewModel?.validatorMarketPlaceData?.observe(viewLifecycleOwner) { result ->
            if (result.isSuccessful) {
                val response = result.body()

                response?.let { responseInternal ->

                    try {
                        val marketPlaceResponseData =
                            Gson().fromJson(
                                responseInternal,
                                com.v2ademo.models.model.MarketPlaceResponse::class.java
                            )
                        productList.clear()
                        productList.addAll(marketPlaceResponseData.data.orders)
                        productAdapter?.notifyDataSetChanged()



                    } catch (e: Exception) {
                        print(e.message)
                    }
                }
            } else {
                val errorResponse = "Error"
                Log.e("ValidatorMarketPlaceDataApi", errorResponse)
            }
        }
    }

    private fun setAdapter() {
        productAdapter= HomeValidatorAdapter(requireContext(),productList, onItemClick = { position->
            val selectedOrderId = productList[position]._id
            val distance=productList[position].distance
            (activity as ValidatorActivity).replaceFragment(ValidatorViewDetailFragment(distance,selectedOrderId),true)
        })
        binding?.rvHome?.adapter=productAdapter

    }
    private fun callValidatorOrderApi() {
        val params = HashMap<String, Any>()
        params["page"] = 0
        params["size"] = 10
        params["latitude"] = latitude.toString()
        params["longitude"] =longitude.toString()
        validatorOrderViewModel?.loadValidatorMarketPlaceData(params)

    }


}