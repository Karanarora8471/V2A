package com.v2ademo.view.userfragment

import android.app.Dialog
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import androidx.core.graphics.drawable.toDrawable
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.app.v2a.MarketPlaceAdapterOne
import com.google.gson.Gson
import com.v2ademo.databinding.DialogEnquiryBinding
import com.v2ademo.databinding.FragmentMarketPlaceBinding
import com.v2ademo.models.model.Order
import com.v2ademo.models.utils.SharedPrefManager
import com.v2ademo.view.activity.UserActivity
import com.v2ademo.viewModel.AuthViewModel
import setPaginationListener


class MarketPlaceFragment : Fragment() {
    private var binding: FragmentMarketPlaceBinding? = null
    private var marketPlaceAdapter: MarketPlaceAdapterOne? = null
    private lateinit var dialog: Dialog
    private var marketPlaceViewModel: AuthViewModel? = null
    private val marketPlaceList = arrayListOf<Order>()
    private var totalPages = 0
    private var currentPage = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentMarketPlaceBinding.inflate(layoutInflater)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        (activity as UserActivity).setBottomBarVisibility(false)

        marketPlaceViewModel = ViewModelProvider(requireActivity())[AuthViewModel::class.java]
        setAdapter()
        clickListener()
        apiObserver()
       //displayList()

    }

    private fun clickListener() {
        binding?.ivBack?.setOnClickListener {
            requireActivity().onBackPressed()
        }
        binding?.ivMarketPlaceIcon?.setOnClickListener() {
            (activity as UserActivity).replaceFragment(MarketPlaceOnDemandFragment(), true)
        }
        binding?.ivFilterIcon?.setOnClickListener() {
            val bottomSheet = BottomSheetDialog()
            bottomSheet.show(parentFragmentManager, "ModalBottomSheet")
        }
//        binding?.llEmptyLayout?.btnSellerKnow?.setOnClickListener() {
//            showAddEnquiryDialog()
//        }
    }

    private fun showAddEnquiryDialog() {
        val dialogBinding = DialogEnquiryBinding.inflate(layoutInflater)
        dialog = Dialog(requireActivity())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setContentView(dialogBinding.root)
        dialog.window!!.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())

        dialogBinding.dialogCross.setOnClickListener {
            dialog.dismiss()
            (activity as UserActivity).replaceFragment(MarketPlaceFragment(), true)

        }
        dialogBinding.dialogSubmitButton.setOnClickListener {
            dialog.dismiss()

            (activity as UserActivity).replaceFragment(MarketPlaceFragment(), true)
        }

        dialog.show()
    }

    private fun callMarketPlaceApi(page: Int) {
        val params = HashMap<String, Any>()
        params["page"] = page
        params["size"] = 10
        params["latitude"] = com.v2ademo.models.utils.SharedPrefManager.getSaveLatitude().toString()
        params["longitude"] =
            com.v2ademo.models.utils.SharedPrefManager.getSaveLongitude().toString()
        params["productType"] = "All"
        marketPlaceViewModel?.loadMarketPlaceDetail(params)
    }

    private fun apiObserver() {
        marketPlaceViewModel?.marketPlaceData?.observe(viewLifecycleOwner) { result ->
            Log.e("Result____--->>>", result.body().toString())
            if (result.isSuccessful) {
                val response = result.body()
                Log.e("MarketPlaceFragmentApi", response.toString())

                response?.let { responseInternal ->

                    try {

                        val marketPlaceResponseData =
                            Gson().fromJson(
                                responseInternal,
                                com.v2ademo.models.model.MarketPlaceResponse::class.java
                            )
                        totalPages = marketPlaceResponseData.data.totalPages
                        if (currentPage == 0) {
                            marketPlaceList.clear()
                        }

                        marketPlaceList.addAll(marketPlaceResponseData.data.orders)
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
    }

    fun setAdapter() {
        marketPlaceAdapter = MarketPlaceAdapterOne(requireContext(), marketPlaceList, onSelectItem = { position->
            val selectedOrder = marketPlaceList[position]
            val selectedOrderId = selectedOrder._id
            SharedPrefManager.saveOrderId(selectedOrderId)
            (activity as UserActivity).replaceFragment(MarketPlaceDetailFragment(), true)
        }

        )
        binding?.rvMarketPlace?.adapter = marketPlaceAdapter

        binding?.rvMarketPlace?.setPaginationListener(
            totalItems = { totalPages },
            loadedItems = { currentPage },
            onPaginate = {
                currentPage++
                callMarketPlaceApi(currentPage)
            }
        )


    }

//    private fun displayList() {
//        if (marketPlaceList.isNotEmpty()) {
//            binding?.rvMarketPlace?.visibility = View.VISIBLE
//            binding?.llEmptyLayout?.llLayout?.visibility = View.GONE
//        } else {
//            binding?.rvMarketPlace?.visibility = View.GONE
//            binding?.llEmptyLayout?.llLayout?.visibility = View.VISIBLE
//        }
//    }

}