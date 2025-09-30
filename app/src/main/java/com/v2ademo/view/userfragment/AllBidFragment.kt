package com.v2ademo.view.userfragment

import android.app.Dialog
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.Toast
import androidx.core.graphics.drawable.toDrawable
import androidx.lifecycle.ViewModelProvider
import com.google.gson.Gson
import com.v2ademo.databinding.DialogBidderSelectedBinding
import com.v2ademo.databinding.FragmentAllBidBinding
import com.v2ademo.models.model.Bid
import com.v2ademo.models.model.BidListResponse
import com.v2ademo.models.utils.Constants
import com.v2ademo.models.utils.SharedPrefManager
import com.v2ademo.view.activity.UserActivity
import com.v2ademo.view.useradapter.AllBidsAdapter
import com.v2ademo.viewModel.AuthViewModel

class AllBidFragment : Fragment() {
   private var binding:FragmentAllBidBinding?=null
    private var bidList:List<Bid> = arrayListOf()
    private var bidAdapter:AllBidsAdapter?=null
    private var bidListViewModel:AuthViewModel?=null
    private var selectedItemOrderId:String?=null
    private var dialog:Dialog ?=null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        binding=FragmentAllBidBinding.inflate(layoutInflater)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        (activity as UserActivity).setBottomBarVisibility(false)
       bidListViewModel=ViewModelProvider(this)[AuthViewModel::class.java]

        clickListener()
        apiObserver()
        callBIdListApi()
        setBidAdapter()
    }

    private fun callBIdListApi() {
        val params = HashMap<String, Any>()
        params["orderId"] = SharedPrefManager.getOrderId().toString()
        params["page"] = 0
        params["size"] = 10

        bidListViewModel?.loadBidListData(params)
    }
    private fun acceptBidLIstApi() {
        val bidAcceptedMap = HashMap<String, Any>().apply {
            put("orderBidId",selectedItemOrderId.toString())
            put("status",Constants.STATUS_BID_ACCEPTED)
        }
        bidListViewModel?.loadAcceptedBidListData(bidAcceptedMap)
    }
    private fun rejectBidListData() {
        val bidRejectedMap = HashMap<String, Any>().apply {
            put("orderBidId",selectedItemOrderId.toString())
            put("status",Constants.STATUS_BID_ACCEPTED)
        }
        bidListViewModel?.loadRejectedBidListData(bidRejectedMap)
    }



    private fun apiObserver() {
        bidListViewModel?.bidListData?.observe(viewLifecycleOwner) { result ->
            if (result.isSuccessful) {
                val response = result.body()
                Log.e("BidListData", response.toString())
                response?.let { responseInternal ->
                    try {

                        val responseData= Gson().fromJson(responseInternal,BidListResponse::class.java)
                        val time=responseData.time

                        bidList =responseData.data.orderBids.bids
                        setBidAdapter()

                    }
                    catch (e:Exception){
                        print(e.message)
                    }

                }


            } else {
                val errorResponse = "Error"
                Log.e("BidListData", errorResponse)
            }
        }
        bidListViewModel?.acceptBidListData?.observe(viewLifecycleOwner) { result ->
            if (result.isSuccessful) {
                val response = result.body()
                Log.e("StatusAcceptBidListData", response.toString())
                response?.let { responseInternal ->
                    try {
                    // val responseData= Gson().fromJson(responseInternal,BidListResponse::class.java)

                                       }
                    catch (e:Exception){
                        print(e.message)
                    }

                }
                showBidderSelectedDialog()

            } else {
                val errorResponse = "Error"
                Log.e("StatusAcceptBidListData", errorResponse)
            }
        }
        bidListViewModel?.rejectBidListData?.observe(viewLifecycleOwner) { result ->
            if (result.isSuccessful) {
                val response = result.body()
                Log.e("StatusRejectedBidListData", response.toString())
                response?.let { responseInternal ->
                    try {



                    }
                    catch (e:Exception){
                        print(e.message)
                    }

                }
                Toast.makeText(requireContext(),"Bid Rejected Successfully",Toast.LENGTH_SHORT).show()

            } else {
                val errorResponse = "Error"
                Log.e("StatusRejectedBidListData", errorResponse)
            }
        }
    }

    private fun showBidderSelectedDialog() {
        val dialogBinding = DialogBidderSelectedBinding.inflate(layoutInflater)
        dialog = Dialog(requireActivity())
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setCancelable(false)
        dialog?.setContentView(dialogBinding.root)
        dialog?.window!!.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())


        dialogBinding.dialogCross.setOnClickListener {
            dialog?.dismiss()
        }

        dialogBinding.dialogOkButton.setOnClickListener {
            dialog?.dismiss()

        }
        dialog?.show()

    }

    private fun clickListener() {
        binding?.ivBack?.setOnClickListener{
            activity?.onBackPressedDispatcher?.onBackPressed()
        }
    }

    private fun setBidAdapter() {
bidAdapter= AllBidsAdapter(requireContext(),bidList, onAcceptItem = {

     selectedItemOrderId=bidList[it]._id
    acceptBidLIstApi()

}, onRejectItem ={
    selectedItemOrderId=bidList[it]._id
    rejectBidListData()

    } )
        binding?.rvAllBid?.adapter=bidAdapter

    }



}