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
import com.v2ademo.databinding.FragmentTransactionBinding
import com.v2ademo.databinding.FragmentValidatorTransactionBinding
import com.v2ademo.models.model.Transaction
import com.v2ademo.models.model.TransactionResponse
import com.v2ademo.models.model.TransactionResponseData
import com.v2ademo.models.model.TransactionXX
import com.v2ademo.view.activity.UserActivity
import com.v2ademo.view.activity.ValidatorActivity
import com.v2ademo.view.useradapter.TransactionAdapter
import com.v2ademo.view.validatoradapter.ValidationTransactionAdapter
import com.v2ademo.viewModel.ValidatorViewModel


class ValidatorTransactionFragment : Fragment() {
    private var binding: FragmentValidatorTransactionBinding?=null
    private var transactionList:List<TransactionXX> = arrayListOf()
    private var transactionAdapter: ValidationTransactionAdapter? = null
    private var transactionViewModel:ValidatorViewModel?=null


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding =FragmentValidatorTransactionBinding.inflate(layoutInflater)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        (activity as ValidatorActivity).setBottomBarVisibility(false)
        transactionViewModel=ViewModelProvider(this)[ValidatorViewModel::class.java]

        val transactionParams = HashMap<String,Any>()
            transactionParams["page"] =0
            transactionParams["size"]= 10
        transactionViewModel?.loadTransactionData(transactionParams)

        clickListener()
        apiObserver()
    }

    private fun apiObserver() {
        transactionViewModel?.transactionData?.observe(viewLifecycleOwner){result->
            Log.e("transactionData", result.body().toString())
            val response = result.body()
            if (result.isSuccessful){
                response?.let {
                    responseInternal->
                    try {
                        val responseData=Gson().fromJson(responseInternal,TransactionResponse::class.java)
                        transactionList= responseData.data.transaction.transactions
                        if (transactionList.isNotEmpty()){
                            setAdapter()
                        }
                        else{
                            binding?.ivTransactionEmptyIcon?.visibility=View.VISIBLE
                        }
                    }
                    catch (e:Exception){
                        print(e.message)
                    } }
            }
            else{
                val errorResponse = "Error"
                Log.e("transactionData", errorResponse)
            } }
    }

    private fun clickListener() {
        binding?.ivBack?.setOnClickListener{
            activity?.onBackPressedDispatcher?.onBackPressed()
        }
        binding?.ivFilterIcon?.setOnClickListener{

        }
    }
    private fun setAdapter() {
        transactionAdapter= ValidationTransactionAdapter(requireContext(),transactionList,)
        binding?.rvTransaction?.adapter=transactionAdapter
    }


}