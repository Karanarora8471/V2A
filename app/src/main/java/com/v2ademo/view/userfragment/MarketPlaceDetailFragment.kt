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
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toDrawable
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.google.gson.Gson
import com.v2ademo.R
import com.v2ademo.databinding.DialogBidAmountBinding
import com.v2ademo.databinding.FragmentMarketPlaceDetailBinding
import com.v2ademo.models.model.OrderDetail
import com.v2ademo.models.model.OrderDetailResponse
import com.v2ademo.models.utils.SharedPrefManager
import com.v2ademo.view.activity.UserActivity
import com.v2ademo.view.useradapter.ImageListAdapter
import com.v2ademo.view.useradapter.ViewDetailAdapter
import com.v2ademo.viewModel.AuthViewModel
import org.threeten.bp.Duration
import org.threeten.bp.ZoneOffset
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter
import java.util.Locale


class MarketPlaceDetailFragment : Fragment() {
    private var binding: FragmentMarketPlaceDetailBinding? = null
    private var orderDetails: OrderDetail? = null
    private var productAdapter: ViewDetailAdapter? = null
    private var validatorAdapter: ImageListAdapter? = null
    private var detailViewModel: AuthViewModel? = null
    private var productListImage:ArrayList<String>?=null
    private var validatorListImage :ArrayList<String>?=null
    private  lateinit var dialog : Dialog
    var otp:String?=null
    var status: String? = null
    var orderId:String ?=null
    var bidDuration:Int?=0
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentMarketPlaceDetailBinding.inflate(layoutInflater)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        detailViewModel = ViewModelProvider(this)[AuthViewModel::class.java]
        (activity as UserActivity).setBottomBarVisibility(false)
        callOrderDetailApi()
        clickListener()
        apiObserver()
    }
    private fun setValidatorAdapter() {
        validatorAdapter = ImageListAdapter(requireContext(), validatorListImage?: listOf())
        binding?.rvValidator?.adapter = validatorAdapter

    }
    private fun setProductAdapter() {
        productAdapter = ViewDetailAdapter(
            requireContext(),
            productListImage?: listOf(),
            onSelectItem = { position ->
                val imageUrl = orderDetails?.product?.images!![position]
                Glide.with(requireContext())
                    .load("${com.v2ademo.models.utils.ApiConstants.IMAGE_BASE_URL}$imageUrl")
                    .into(binding?.ivPhoneImage!!)
            }
        )
        binding?.rvDetail?.adapter = productAdapter

    }

    private fun callOrderDetailApi() {
        orderId = SharedPrefManager.getOrderId().toString()
        detailViewModel?.loadOrderDetailsData(orderId!!)
    }
//    private  fun callBidNowApi(){
//        val bidNowMap=HashMap<String,Any>().apply {
//            put("orderId",SharedPrefManager.getOrderId().toString())
//            put("amount",binding.edt
//        }
//        detailViewModel?.loadBidNowData(bidNowMap)
//    }



    fun getTimeLeft(expireTime: String): String {
        val expireDateTime = ZonedDateTime.parse(expireTime, DateTimeFormatter.ISO_DATE_TIME)
        val now = ZonedDateTime.now(ZoneOffset.UTC)
        val duration = Duration.between(now, expireDateTime)

        return if (duration.isNegative) {
            "Expired"
        } else {
            val hours = duration.toHours()
            "$hours hours left"
        }
    }


    private fun formatDate(input: String): String {
        val zonedDateTime = ZonedDateTime.parse(input)
        val formatter = DateTimeFormatter.ofPattern("MM-dd-yy 'at' hh:mma", Locale.ENGLISH)
        return zonedDateTime.format(formatter)
    }
    private fun apiObserver() {

        detailViewModel?.orderDetailData?.observe(viewLifecycleOwner) { result ->
            Log.e("OrderDetail", result.body().toString())
            if (result.isSuccessful) {
                val response = result.body()
                response?.let { responseInternal ->
                    try {
                        val responseData =
                            Gson().fromJson(responseInternal, OrderDetailResponse::class.java)
                        orderDetails=responseData?.data?.order
                        validatorListImage=orderDetails?.validationImages
                        productListImage=orderDetails?.product?.images
                        setValidatorAdapter()
                        setProductAdapter()

                        binding?.tvDescription?.text = responseData.data.order.name
                        binding?.tvPrice?.text = String.format(
                            getString(R.string.text_Price),
                            responseData.data.order.price.toString()
                        )
                        binding?.tvProductDescription?.text = responseData.data.order.description

                        val validatorName=responseData.data.order.validatorId.fullName
                        val validatorOtp=responseData.data.order.validationOtp
                        val validatorProfileImage=responseData.data.order.validatorId.profileImage
                        val time =responseData.time
                        val bidTimeLeft =responseData.data.order.bidExpireTime.toString()
                        val timeLeft = getTimeLeft(bidTimeLeft)
                        binding?.tvHoursLeft?.text=timeLeft
                        val result = formatDate(time)

                        binding?.tvProfileNames?.text=validatorName

                        //Validated side
                        binding?.ivProfileIcon?.let {
                            Glide.with(requireContext())
                                .load("${com.v2ademo.models.utils.ApiConstants.IMAGE_BASE_URL}${validatorProfileImage}")
                                .placeholder(R.drawable.laptop_img)
                                .error(R.drawable.laptop_img)
                                .into(it)
                        }

                        binding?.tvProfileNames?.text=validatorName
                        binding?.tvDate?.text=result

                        binding?.ivPhoneImage?.let {
                            Glide.with(requireContext())
                                .load(
                                    "${com.v2ademo.models.utils.ApiConstants.IMAGE_BASE_URL}${
                                        responseData.data.order?.product?.images?.get(0)
                                    }"
                                )
                                .into(it)
                        }

                    } catch (e: Exception) {
                        print(e.message)
                    }
                }
            } else {
                val errorResponse = "Error"
                Log.e("OrderDetail", errorResponse)
            }
        }
        detailViewModel?.bidNowOrderData?.observe(viewLifecycleOwner) { result ->
            if (result.isSuccessful) {
                val response = result.body()
                Log.e("bidNowOrderData", response.toString())
                response?.let { responseInternal ->
                    try {
                        val message=result.message()
                        //Toast.makeText(requireContext(),message,Toast.LENGTH_SHORT).show()
                        //val responseData=Gson().fromJson(responseInternal,EditProfileInfoResponse::class.java)
                    }
                    catch (e:Exception){
                        print(e.message)
                    }

                }

            } else {
                val errorResponse = "Error"
                Log.e("bidNowOrderData", errorResponse)
            }
        }

    }
    private fun dialogBidNowAmount() {
        val dialogBinding = DialogBidAmountBinding.inflate(layoutInflater)
        dialog = Dialog(requireActivity())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setContentView(dialogBinding.root)
        dialog.window!!.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())


        dialogBinding.dialogCross.setOnClickListener {
            dialog.dismiss()
        }

        dialogBinding.dialogSubmitButton.setOnClickListener {
            dialog.dismiss()
            val bidNowMap=HashMap<String,Any>().apply {
                put("orderId",SharedPrefManager.getOrderId().toString())
                put("amount",dialogBinding.edtBidAmount.text.toString())
            }
            detailViewModel?.loadBidNowData(bidNowMap)
        }

        dialog.show()

    }
    private fun clickListener() {
        binding?.ivBack?.setOnClickListener() {
            activity?.onBackPressed()
        }
        binding?.tvViewAllBids?.setOnClickListener{
            (activity as UserActivity).replaceFragment(BidderFragment(),true)
        }
        binding?.btnBidNow?.setOnClickListener{
            dialogBidNowAmount()
          //Toast.makeText(requireContext(),"Bid Now Clicked",Toast.LENGTH_SHORT).show()
        }


        binding?.tvProductDetails?.setOnClickListener {
            if (binding?.layoutViewMoreDetail?.isVisible == true) {
                binding?.layoutViewMoreDetail?.visibility = View.GONE
                binding?.tvProductDetails?.setCompoundDrawablesRelativeWithIntrinsicBounds(
                    null,
                    null,
                    ContextCompat.getDrawable(requireContext(), R.drawable.view_detail_icon),
                    null
                )
            } else {
                binding?.layoutViewMoreDetail?.visibility = View.VISIBLE
                binding?.tvProductDetails?.setCompoundDrawablesRelativeWithIntrinsicBounds(
                    null,
                    null,
                    ContextCompat.getDrawable(requireContext(), R.drawable.ic_upward_arrow),
                    null
                )
            }
        }
        binding?.tvPriceValidation?.setOnClickListener {
            if (binding?.layoutViewMoreValidated?.isVisible == true) {
                binding?.layoutViewMoreValidated?.visibility = View.GONE
                binding?.tvPriceValidation?.setCompoundDrawablesRelativeWithIntrinsicBounds(
                    null,
                    null,
                    ContextCompat.getDrawable(requireContext(), R.drawable.view_detail_icon),
                    null
                )
            } else {
                binding?.layoutViewMoreValidated?.visibility = View.VISIBLE
                binding?.tvPriceValidation?.setCompoundDrawablesRelativeWithIntrinsicBounds(
                    null,
                    null,
                    ContextCompat.getDrawable(requireContext(), R.drawable.ic_upward_arrow),
                    null
                )
            }
        }
    }



}