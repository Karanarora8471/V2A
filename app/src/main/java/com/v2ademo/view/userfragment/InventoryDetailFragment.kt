package com.v2ademo.view.userfragment

import android.app.Dialog
import android.graphics.Color
import android.os.Bundle
import android.os.CountDownTimer
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.SeekBar
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toDrawable
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.google.gson.Gson
import com.v2ademo.R
import com.v2ademo.databinding.DialogExtendBidTimepopupBinding
import com.v2ademo.databinding.DialogExtendPeriodBinding
import com.v2ademo.databinding.DialogInventoryBinding
import com.v2ademo.databinding.FragmentInventoryDetailBinding
import com.v2ademo.models.model.OrderDetail
import com.v2ademo.models.model.OrderDetailResponse
import com.v2ademo.models.utils.Constants
import com.v2ademo.models.utils.SharedPrefManager
import com.v2ademo.view.activity.UserActivity
import com.v2ademo.view.useradapter.ViewDetailAdapter
import com.v2ademo.view.useradapter.ImageListAdapter
import com.v2ademo.viewModel.AuthViewModel
import org.threeten.bp.Duration
import org.threeten.bp.ZoneOffset
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter
import java.util.Locale


class InventoryDetailFragment : Fragment() {
    private var binding: FragmentInventoryDetailBinding? = null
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
        binding = FragmentInventoryDetailBinding.inflate(layoutInflater)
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

    private fun callExtendBidDurationApi() {
        orderId = SharedPrefManager.getOrderId().toString()
        val editProductData = HashMap<String, Any>().apply {
            put("orderId", orderId!!)
            put("bidDurationDays",bidDuration.toString())

        }
        detailViewModel?.loadExtendBidDurationData(editProductData)
    }
    private fun callOrderDetailApi() {
         orderId = SharedPrefManager.getOrderId().toString()
        detailViewModel?.loadOrderDetailsData(orderId!!)
    }
    private fun callProductDeleteApi() {
         orderId = SharedPrefManager.getOrderId().toString()
        detailViewModel?.loadDeleteProductData(orderId!!)
    }
    private fun showDeleteProductDialog() {
        val dialogBinding = DialogInventoryBinding.inflate(layoutInflater)

        dialog = Dialog(requireActivity())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setContentView(dialogBinding.root)
        dialog.window!!.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())

        dialogBinding.dialogCross.setOnClickListener {
            dialog.dismiss()
        }

        dialogBinding.dialogOkButton.setOnClickListener() {
            dialog.dismiss()
            callProductDeleteApi()

        }

        dialog.show()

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
                        status = responseData.data.order.status
                        val validatorName=responseData.data.order.validatorId.fullName
                        val validatorOtp=responseData.data.order.validationOtp
                        val validatorProfileImage=responseData.data.order.validatorId.profileImage
                        val time =responseData.time

                        val bidCount =responseData.data.order.bidCount
                        binding?.tvViewBidsCount?.text=String.format(getString(R.string.text_view_bid_count),bidCount)
                        val expireTime =responseData.data.order.validationExpireTime
                        val result = formatDate(time)
                       // binding?.ivTimeLeft.
                        startValidationCountdown(
                            expireTime = responseData.data.order.validationExpireTime,
                            onTick = { timeLeft ->
                                binding?.ivTimeLeft?.text = timeLeft
                            },
                            onFinish = {
                                // Optional: show "Expired" or disable button
                            }
                        )

                        binding?.tvProfileName?.text=validatorName
                        binding?.tvOtp?.text=String.format(getString(R.string.text_Otp),validatorOtp)
                        binding?.tvDateTime?.text=result
                        binding?.ivProfileImage?.let {
                            Glide.with(requireContext())
                                .load("${com.v2ademo.models.utils.ApiConstants.IMAGE_BASE_URL}${validatorProfileImage}")
                                .placeholder(R.drawable.laptop_img)
                                .error(R.drawable.laptop_img)
                                .into(it)
                        }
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
                                        responseData.data.order?.product?.images?.get(
                                            0
                                        )
                                    }"
                                )
                                .into(it)
                        }
                        handleUiBasedOnStatus()


                    } catch (e: Exception) {
                        print(e.message)
                    }

                }
            } else {
                val errorResponse = "Error"
                Log.e("OrderDetail", errorResponse)
            }
        }
        detailViewModel?.deleteProductData?.observe(viewLifecycleOwner) { result ->
            if (result.isSuccessful) {
                val response = result.body()
                Log.e("DeleteProductApi", response.toString())

                (activity as UserActivity).replaceFragment(HomeFragment(),false)
            } else {
                val errorResponse = "Error"
                Log.e("DeleteProductApi", errorResponse)
            }
        }
        detailViewModel?.extendBidDurationData?.observe(viewLifecycleOwner) { result ->
            if (result.isSuccessful) {
                val response = result.body()
                Log.e("ExtendBidDurationData", response.toString())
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

                Toast.makeText(requireContext(),"Bid duration days extended successfully!",Toast.LENGTH_SHORT).show()
            } else {
                val errorResponse = "Error"
                Log.e("ExtendBidDurationData", errorResponse)
            }
        }
    }
    private fun startValidationCountdown(
        expireTime: String,
        onTick: (String) -> Unit,
        onFinish: () -> Unit
    ) {
        val expireDateTime = ZonedDateTime.parse(expireTime)
        val now = ZonedDateTime.now(ZoneOffset.UTC)

        val duration = Duration.between(now, expireDateTime)
        val millisLeft = duration.toMillis()

        if (millisLeft <= 0) {
            onTick("00:00:00 left")
            onFinish()
            return
        }

        object : CountDownTimer(millisLeft, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val hours = millisUntilFinished / (1000 * 60 * 60)
                val minutes = (millisUntilFinished / (1000 * 60)) % 60
                val seconds = (millisUntilFinished / 1000) % 60

                val formatted = String.format("%02d:%02d:%02d left", hours, minutes, seconds)
                onTick(formatted)
            }

            override fun onFinish() {
                onTick("00:00:00 left")
                onFinish()
            }
        }.start()
    }


    private fun handleUiBasedOnStatus() {
        when (status) {
            Constants.NOT_COMPLETED -> {

                binding?.layoutViewMorePriceNotCompleted?.visibility = View.VISIBLE
                binding?.layoutViewMorePriceInProgress?.visibility = View.GONE
                binding?.layoutViewMoreValidated?.visibility = View.GONE
                binding?.btnDelete?.visibility = View.GONE

            }


            Constants.VALIDATION_PROGRESS -> {
                binding?.layoutViewMorePriceInProgress?.visibility = View.VISIBLE
                binding?.layoutViewMorePriceNotCompleted?.visibility = View.GONE
                binding?.layoutViewMoreValidated?.visibility = View.GONE
                binding?.btnDelete?.visibility = View.VISIBLE

            }
            Constants.VALIDATED->{
                binding?.btnExtendPeriod?.visibility = View.VISIBLE
                binding?.tvViewBidsCount?.visibility = View.VISIBLE
                binding?.layoutViewMoreValidated?.visibility = View.VISIBLE
                binding?.layoutViewMorePriceNotCompleted?.visibility = View.GONE
                binding?.layoutViewMorePriceInProgress?.visibility = View.GONE
                binding?.tvPriceValidation?.text = "About Validator"
                binding?.btnDelete?.visibility = View.VISIBLE

            }

            else -> {
                binding?.layoutPriceValidation?.visibility=View.GONE
                binding?.btnDelete?.visibility = View.GONE
                binding?.layoutProductDetail?.visibility=View.GONE

            }
        }
    }
    private fun showExtendPeriodDialog() {
        val dialogBinding = DialogExtendPeriodBinding.inflate(layoutInflater)
        dialog = Dialog(requireActivity())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setContentView(dialogBinding.root)
        dialog.window!!.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())


        dialogBinding.dialogCross.setOnClickListener {
            dialog.dismiss()
        }

        dialogBinding.dialogYesButton.setOnClickListener {
            dialog.dismiss()
            showExtendTimeDialog()
        }
        dialogBinding.dialogNoButton.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()

    }
    private fun showExtendTimeDialog() {
        val dialogBinding = DialogExtendBidTimepopupBinding.inflate(layoutInflater)
        dialog = Dialog(requireActivity())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setContentView(dialogBinding.root)
        dialog.window!!.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())


        dialogBinding.dialogCross.setOnClickListener {
            dialog.dismiss()
        }

        dialogBinding.dialogOkButton.setOnClickListener {
            dialog.dismiss()
            callExtendBidDurationApi()

        }
        dialogBinding.seekbar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                dialogBinding.tvTextSeekbar.text = "$progress "
                bidDuration =progress

                seekBar.post {
                    val seekBarWidth = seekBar.width - seekBar.paddingLeft - seekBar.paddingRight
                    val progressRatio = progress.toFloat() / seekBar.max
                    val thumbPosX = seekBar.paddingLeft + (seekBarWidth * progressRatio).toInt()
                    val indicatorWidth = dialogBinding.tvTextSeekbar?.width
                    if (indicatorWidth != null) {
                        dialogBinding.tvTextSeekbar.translationX = thumbPosX - indicatorWidth / 2f
                    }
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar) {}
            override fun onStopTrackingTouch(seekBar: SeekBar) {}
        })


        dialog.show()

    }


    private fun clickListener() {
        binding?.ivBack?.setOnClickListener() {
            activity?.onBackPressed()
        }
        binding?.tvViewBidsCount?.setOnClickListener{
            (activity as UserActivity).replaceFragment(AllBidFragment(),true)
        }
        binding?.btnExtendPeriod?.setOnClickListener{
            showExtendPeriodDialog()
        }
        binding?.btnDelete?.setOnClickListener{
            showDeleteProductDialog()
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
            if (binding?.layoutViewMorePriceNotCompleted?.isVisible == true ||
                binding?.layoutViewMoreValidated?.isVisible == true ||
                binding?.layoutViewMorePriceInProgress?.isVisible == true
            ) {
                binding?.layoutViewMorePriceNotCompleted?.visibility = View.GONE
                binding?.layoutViewMoreValidated?.visibility = View.GONE
                binding?.layoutViewMorePriceInProgress?.visibility = View.GONE
                binding?.tvPriceValidation?.setCompoundDrawablesRelativeWithIntrinsicBounds(
                    null,
                    null,
                    ContextCompat.getDrawable(requireContext(), R.drawable.view_detail_icon),
                    null
                )
            } else {
                binding?.tvPriceValidation?.setCompoundDrawablesRelativeWithIntrinsicBounds(
                    null,
                    null,
                    ContextCompat.getDrawable(requireContext(), R.drawable.ic_upward_arrow),
                    null
                )
                handleUiBasedOnStatus()
            }
        }
    }

}