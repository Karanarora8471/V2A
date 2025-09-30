package com.v2ademo.view.validatorFragment

import android.os.Bundle
import android.os.CountDownTimer
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.tabs.TabLayoutMediator
import com.google.gson.Gson
import com.v2ademo.R
import com.v2ademo.databinding.FragmentValidatorMyProductBinding
import com.v2ademo.databinding.FragmentValidatorViewDetailBinding
import com.v2ademo.models.model.ChooseValidateResponse
import com.v2ademo.models.model.ValidateMyProductResponse
import com.v2ademo.models.model.ValidatorMyProduct
import com.v2ademo.models.model.ValidatorMyProductOrder
import com.v2ademo.view.activity.ValidatorActivity
import com.v2ademo.view.validatoradapter.ViewPagerAdapter
import com.v2ademo.viewModel.ValidatorViewModel
import org.json.JSONObject
import org.threeten.bp.Duration
import org.threeten.bp.ZoneOffset
import org.threeten.bp.ZonedDateTime


class ValidatorMyProductFragment : Fragment() {
    private var binding: FragmentValidatorMyProductBinding?=null
    private  var viewPagerAdapter:ViewPagerAdapter? = null
    private var myProductViewModel:ValidatorViewModel?=null
    private var productList:List<String> = arrayListOf()
     var orderId:String?=null



    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding= FragmentValidatorMyProductBinding.inflate(layoutInflater)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        myProductViewModel = ViewModelProvider(this)[ValidatorViewModel::class.java]
        validatorOrderDetailApi()
        apiObserver()
        binding?.btnViewDetail?.setOnClickListener{
            (activity as ValidatorActivity).replaceFragment(ValidatorViewDetailFragment(0.0,orderId.toString()),true)
        }

    }

    private fun apiObserver() {
        myProductViewModel?.getValidatorData?.observe(viewLifecycleOwner) { result ->

            if (result.isSuccessful) {
                val response = result.body()
                Log.e("chooseValidatorDataApi",response.toString())
                response?.let { responseInternal ->
                    try {
                       val responseData =
                           Gson().fromJson(responseInternal, ValidateMyProductResponse::class.java)

                        binding?.tvProductDescription?.text =responseData.data.order.product.name
                        binding?.tvPriceData?.text= String.format(getString(R.string.text_Price),responseData.data.order.product.price.toString())
                        startValidationCountdown(
                            expireTime = responseData.data.order.validationExpireTime,
                            onTick = { timeLeft ->
                                binding?.tvTimeLeft?.text = timeLeft
                            },
                            onFinish = {
                                // Optional: show "Expired" or disable button
                            }
                        )

                        productList=responseData.data.order.product.images
                        binding?.apply {
                            viewPager.adapter = ViewPagerAdapter(requireContext(), productList)
                            TabLayoutMediator(tabLayout, viewPager) { tab, position ->
                            }.attach()
                        }
                        orderId=responseData.data.order._id


                    } catch (e: Exception) {
                        print(e.message)
                    }
                }

            } else {
                val message="Error"
                Log.e("chooseValidatorDataApi",message.toString())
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

    private fun validatorOrderDetailApi() {

        myProductViewModel?.loadValidatorData()
    }



}