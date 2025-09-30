package com.v2ademo.view.userfragment

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.text.SpannableString
import android.text.style.UnderlineSpan
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toDrawable
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.Gson
import com.v2ademo.R
import com.v2ademo.databinding.DialogBidAmountBinding
import com.v2ademo.databinding.FragmentResoldProductBinding
import com.v2ademo.models.model.OrderDetail
import com.v2ademo.models.model.OrderDetailResponse
import com.v2ademo.models.utils.SharedPrefManager
import com.v2ademo.view.activity.UserActivity
import com.v2ademo.view.useradapter.OwnerHistoryAdapter
import com.v2ademo.view.useradapter.ResoldProductAdapter
import com.v2ademo.view.useradapter.ResolveProductAdapterOne
import com.v2ademo.viewModel.AuthViewModel


class ResoldProductFragment : Fragment() {
    private var binding: FragmentResoldProductBinding? = null
    private var productList: OrderDetail? = null
    private var productAdapter: ResoldProductAdapter? = null
    private var productAdapterOne: ResolveProductAdapterOne? = null
    private var ownerHistoryAdapter: OwnerHistoryAdapter? = null
    private var activity: UserActivity? = null
    private var ownerList: ArrayList<com.v2ademo.models.model.OwnerData> = arrayListOf()
    private lateinit var dialog: Dialog
    private var orderViewDetailViewModel: AuthViewModel? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentResoldProductBinding.inflate(layoutInflater)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        orderViewDetailViewModel = ViewModelProvider(this)[AuthViewModel::class.java]
        activity?.setBottomBarVisibility(false)
        //callOrderDetailApi()
        clickListener()
       // apiObserver()
        setAdapter()
//        setAdapterOne()
        setOwnerHistoryAdapter()
        ownerList.clear()
        ownerList.add(
            com.v2ademo.models.model.OwnerData(
                R.drawable.profile_img,
                "Madeleine",
                "06-03-25",
                "₹ 30,200"
            )
        )
        ownerList.add(
            com.v2ademo.models.model.OwnerData(
                R.drawable.profile_img,
                "Berry",
                "03-03-25",
                "₹ 30,180"
            )
        )

        val data = "View All Bids"
        val content = SpannableString(data)
        content.setSpan(UnderlineSpan(), 0, data.length, 0)
        binding?.tvViewBids?.setText(content)

        binding?.tvAboutValidator?.setOnClickListener {
            if (binding?.layoutViewMore?.isVisible == true) {
                binding?.layoutViewMore?.visibility = View.GONE
                binding?.tvAboutValidator?.setCompoundDrawablesRelativeWithIntrinsicBounds(
                    null,
                    null,
                    ContextCompat.getDrawable(requireContext(), R.drawable.view_detail_icon),
                    null
                )

            } else {
                binding?.layoutViewMore?.visibility = View.VISIBLE
                binding?.tvAboutValidator?.setCompoundDrawablesRelativeWithIntrinsicBounds(
                    null,
                    null,
                    ContextCompat.getDrawable(requireContext(), R.drawable.ic_upward_arrow),
                    null
                )

            }

        }
        binding?.tvPreviousOwnerHistory?.setOnClickListener() {
            if (binding?.rvOwnerHistory?.isVisible == true) {
                binding?.rvOwnerHistory?.visibility = View.GONE
                binding?.tvPreviousOwnerHistory?.setCompoundDrawablesRelativeWithIntrinsicBounds(
                    null,
                    null,
                    ContextCompat.getDrawable(requireContext(), R.drawable.view_detail_icon),
                    null
                )
            } else {
                binding?.rvOwnerHistory?.visibility = View.VISIBLE
                binding?.tvPreviousOwnerHistory?.setCompoundDrawablesRelativeWithIntrinsicBounds(
                    null,
                    null,
                    ContextCompat.getDrawable(requireContext(), R.drawable.ic_upward_arrow),
                    null
                )
            }

        }

    }

    private fun callOrderDetailApi() {
        val params = HashMap<String, Any>()
        params["orderId"] = SharedPrefManager.getOrderId().toString()

       // orderViewDetailViewModel?.loadOrderDetailsData(params)
    }

    private fun apiObserver() {
        orderViewDetailViewModel?.orderDetailData?.observe(viewLifecycleOwner) { result ->
            Log.e("OrderDetail", result.body().toString())
            if (result.isSuccessful) {
                val response = result.body()
                response?.let { responseInternal ->

                    val responseData =
                        Gson().fromJson(responseInternal, OrderDetailResponse::class.java)

                    productList = responseData.data.order
                    productAdapter?.notifyDataSetChanged()

                    binding?.tvDescription?.text = responseData.data.order.name
                    binding?.tvPrice?.text = responseData.data.order.price.toString()

                }
            } else {
                val errorResponse = "Error"
                Log.e("OrderDetail", errorResponse)
            }
        }
    }

    private fun clickListener() {
        binding?.ivBack?.setOnClickListener() {
            activity?.onBackPressed()
        }
        binding?.btnBidNow?.setOnClickListener() {
            shoeBidAmountDialog()
        }
        binding?.tvViewBids?.setOnClickListener() {
            (activity as UserActivity).replaceFragment(BidderFragment(), true)

        }
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        activity = (context as UserActivity)
    }

    private fun setOwnerHistoryAdapter() {
        ownerHistoryAdapter = OwnerHistoryAdapter(requireContext(), ownerList)
        binding?.rvOwnerHistory?.adapter = ownerHistoryAdapter
    }

    private fun setAdapter() {
        activity?.runOnUiThread {
            productAdapter = ResoldProductAdapter(
                requireContext(),
                productList,
                onSelectItem = {}
            )
            binding?.rvResoledMain?.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            binding?.rvResoledMain?.adapter = productAdapter
        }
    }


    //    private fun setAdapterOne() {
//        productAdapterOne = ResolveProductAdapterOne(requireContext(), productList)
//        binding?.rvResoledOne?.adapter = productAdapterOne
//    }
    private fun shoeBidAmountDialog() {
        val dialogBinding = DialogBidAmountBinding.inflate(layoutInflater)

        dialog = Dialog(requireActivity())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setContentView(dialogBinding.root)
        dialog.window!!.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())

        dialogBinding.dialogCross.setOnClickListener {
            dialog.dismiss()
        }
        dialogBinding.dialogSubmitButton.setOnClickListener() {
            dialog.dismiss()
            (activity as UserActivity).replaceFragment(ResoldProductFragment(), true)
        }

        dialog.show()

    }


}