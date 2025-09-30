package com.v2ademo.view.userfragment

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.LocationManager
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.gson.Gson
import com.v2ademo.R
import com.v2ademo.databinding.FragmentHomeBinding
import com.v2ademo.models.model.Order
import com.v2ademo.models.utils.LocationPermissionHelper
import com.v2ademo.models.utils.SharedPrefManager
import com.v2ademo.view.activity.UserActivity
import com.v2ademo.view.useradapter.InventoryAdapter
import com.v2ademo.view.useradapter.MarketPlaceAdapter
import com.v2ademo.viewModel.AuthViewModel
import java.util.Locale


class HomeFragment : Fragment() {
    private var binding: FragmentHomeBinding? = null
    private var marketPlaceAdapter: MarketPlaceAdapter? = null
    private var inventoryAdapter: InventoryAdapter? = null
    private var marketPlaceViewModel: AuthViewModel? = null
    private val inventoryList = arrayListOf<Order>()
    private val marketplaceList = arrayListOf<Order>()
    var shouldObserve = false
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var latitude:Double?=null
    private var longitude:Double?=null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentHomeBinding.inflate(layoutInflater)
        return binding?.root
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        (activity as UserActivity).setBottomBarVisibility(true)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireContext())
        marketPlaceViewModel = ViewModelProvider(requireActivity())[AuthViewModel::class.java]
        getLocation()
        setAdapter()
        (activity as UserActivity).setBottomSelection(this)
        binding?.refreshLayout?.setOnRefreshListener {
            binding?.refreshLayout?.isRefreshing = false
            callMarketPlaceApi()
            callInventoryApi()
        }
        var userName = SharedPrefManager.getFullName()
        userName?.let { Log.d("UseName", it) }

        if (userName == "" || userName == null) {
            userName = "DemoUser"
        }
        binding?.tvWelcome?.text = String.format(getString(R.string.text_UserName), userName)
        // binding?.tvWelcome?.text = getString(R.string.text_UserName, SharedPrefManager.getFullName())

        clickListener()
        apiObservers()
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
            LocationPermissionHelper.requestFineLocationPermission(this@HomeFragment)
            return
        }

        fusedLocationClient.lastLocation
            .addOnSuccessListener { location ->
                if (location != null) {
                     latitude = location.latitude
                     longitude = location.longitude
                    SharedPrefManager.saveLatitude(latitude)
                    SharedPrefManager.saveLongitude(longitude)
                    callMarketPlaceApi()
                    callInventoryApi()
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

    private fun apiObservers() {
        marketPlaceViewModel?.marketPlaceData?.observe(viewLifecycleOwner) { result ->
            if (result.isSuccessful) {
                val response = result.body()
                Log.e("MarketPlaceApi", response.toString())

                response?.let { responseInternal ->

                    try {
                        val marketPlaceResponseData =
                            Gson().fromJson(
                                responseInternal,
                                com.v2ademo.models.model.MarketPlaceResponse::class.java
                            )

                        marketplaceList.clear()
                        marketplaceList.addAll(marketPlaceResponseData.data.orders)
                        marketPlaceAdapter?.notifyDataSetChanged()


                    } catch (e: Exception) {
                        print(e.message)
                    }
                }
            } else {
                val errorResponse = "Error"
                Log.e("MarketPlaceApi", errorResponse)
            }
        }
        marketPlaceViewModel?.inventoryData?.observe(viewLifecycleOwner) { result ->
            Log.e("ResultInventory", result.body().toString())
            if (result.isSuccessful) {
                val response = result.body()
                Log.e("InventoryApi", response.toString())

                response?.let { responseInternal ->
                    try {
                        val marketPlaceResponseData =
                            Gson().fromJson(
                                responseInternal,
                                com.v2ademo.models.model.MarketPlaceResponse::class.java
                            )

                        inventoryList.clear()
                        inventoryList.addAll(marketPlaceResponseData.data.orders)
                        inventoryAdapter?.notifyDataSetChanged()

                    } catch (e: Exception) {
                        print(e.message)
                    }
                }
            } else {
                val errorResponse = "Error"
                Log.e("MarketPlaceApi", errorResponse)
            }
        }
    }


    private fun clickListener() {
        binding?.tvSeeMore?.setOnClickListener {
            (activity as UserActivity).replaceFragment(MarketPlaceFragment(), true)
        }
        binding?.tvSeeMoreInv?.setOnClickListener {
            (activity as UserActivity).replaceFragment(
                com.v2ademo.view.userfragment.InventoryFragment(),
                true
            )
        }
        binding?.ivNotification?.setOnClickListener {
            Toast.makeText(requireContext(), "Notification Clicked", Toast.LENGTH_SHORT).show()
        }
    }

    private fun callMarketPlaceApi() {
        val params = HashMap<String, Any>()
        params["page"] = 0
        params["size"] = 10
        params["latitude"] = latitude.toString()
        params["longitude"] =longitude.toString()
        params["productType"] = "All"
        marketPlaceViewModel?.loadMarketPlaceDetail(params)
        shouldObserve = true
    }

    private fun callInventoryApi() {
        val params = HashMap<String, Any>()
        params["page"] = 0
        params["size"] = 10
        params["latitude"] = latitude.toString()
        params["longitude"] = longitude.toString()
        params["productType"] = "Myproduct"
        marketPlaceViewModel?.loadInventoryDetail(params)
    }


    private fun setAdapter() {
        marketPlaceAdapter =
            MarketPlaceAdapter(requireContext(), marketplaceList, onSelectItem = { position ->
                val selectedOrder = marketplaceList[position]
                val selectedOrderId = selectedOrder._id
                val productId=selectedOrder.product._id
                SharedPrefManager.saveOrderId(selectedOrderId)

                if (shouldObserve == true) {
                    shouldObserve = false
                    (activity as UserActivity).replaceFragment(MarketPlaceDetailFragment(), true)
                } else {
                    shouldObserve = false
                }

            })
        binding?.rvMarketPlace?.adapter = marketPlaceAdapter

        inventoryAdapter =
            InventoryAdapter(requireContext(), inventoryList, onSelectItem = { position ->
                val selectedOrder = inventoryList[position]
                val selectedOrderId = selectedOrder._id


                SharedPrefManager.saveOrderId(selectedOrderId)
                (activity as UserActivity).replaceFragment(InventoryDetailFragment(), true)
            })
        binding?.rvInventory?.adapter = inventoryAdapter
    }
}