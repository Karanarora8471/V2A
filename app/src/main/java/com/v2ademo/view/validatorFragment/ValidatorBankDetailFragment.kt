package com.v2ademo.view.validatorFragment

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import com.google.gson.Gson
import com.v2ademo.R
import com.v2ademo.databinding.FragmentBankDetailBinding
import com.v2ademo.databinding.FragmentValidatorBankDetailBinding
import com.v2ademo.models.model.BankDetailResponse
import com.v2ademo.models.model.Transaction
import com.v2ademo.models.utils.SharedPrefManager
import com.v2ademo.view.activity.UserActivity
import com.v2ademo.view.activity.ValidatorActivity
import com.v2ademo.view.useradapter.TransactionAdapter
import com.v2ademo.view.validatoradapter.ValidationTransactionAdapter
import com.v2ademo.viewModel.ValidatorViewModel


class ValidatorBankDetailFragment : Fragment() {
    private var binding: FragmentValidatorBankDetailBinding?=null
    private var transactionList:List<Transaction> = arrayListOf()
    private var transactionAdapter: ValidationTransactionAdapter? = null
    private var bankDetailViewModel:ValidatorViewModel?=null
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding =FragmentValidatorBankDetailBinding.inflate(layoutInflater)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        (activity as ValidatorActivity).setBottomBarVisibility(false)
        bankDetailViewModel=ViewModelProvider(this)[ValidatorViewModel::class.java]
        bankDetailViewModel?.loadValidatorBankDetailData()
//        transactionList.clear()
//        transactionList.add(
//            Transaction(
//                R.drawable.transaction_item_icon,
//                "Julian",
//                " *******26478",
//                "₹ 35,200",
//                "Received"
//            )
//        )
//        transactionList.add(
//            com.v2ademo.models.model.Transaction(
//                R.drawable.transaction_item_icon,
//                "Lyman",
//                " *******45679",
//                "₹ 35,200",
//                "Received"
//            )
//        )
//        transactionList.add(
//            com.v2ademo.models.model.Transaction(
//                R.drawable.transaction_item_icon,
//                "Julian",
//                " *******26478",
//                "₹ 35,200",
//                "Received"
//            )
//        )
        clickListener()
       // setAdapter()
        apiObserver()
    }

    private fun clickListener() {
        binding?.ivBack?.setOnClickListener{
            activity?.onBackPressedDispatcher?.onBackPressed()
        }
        binding?.tvSeeMore?.setOnClickListener{

        }
    }
    private fun apiObserver() {
        bankDetailViewModel?.validatorBankDetailData?.observe(viewLifecycleOwner) { result ->
            Log.e("BankDetail", result.body().toString())
            if (result.isSuccessful) {
                val response = result.body()
                response?.let { responseInternal ->
                    try {
                        val responseData =
                            Gson().fromJson(responseInternal, BankDetailResponse::class.java)
                        binding?.tvPersonName?.text=responseData.data.bank_account.name
                        binding?.tvIfscNumber?.text=responseData.data.bank_account.ifsc
                        binding?.tvAccountNumber?.text=responseData.data.bank_account.account_number

                    } catch (e: Exception) {
                        print(e.message)
                    }

                }
            } else {
                val errorResponse = "Error"
                Log.e("BankDetail", errorResponse)
            }
        }
    }
//    private fun setAdapter() {
//        transactionAdapter= ValidationTransactionAdapter(requireContext(),transactionList,)
//        binding?.rvTransaction?.adapter=transactionAdapter
//    }
}