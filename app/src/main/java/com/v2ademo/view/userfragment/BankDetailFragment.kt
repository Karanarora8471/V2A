package com.v2ademo.view.userfragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.v2ademo.R

import com.v2ademo.databinding.FragmentBankDetailBinding
import com.v2ademo.models.utils.SharedPrefManager
import com.v2ademo.view.activity.UserActivity
import com.v2ademo.view.useradapter.TransactionAdapter


class BankDetailFragment : Fragment() {
    private var binding: FragmentBankDetailBinding?=null
    private var transactionList:ArrayList<com.v2ademo.models.model.Transaction> = arrayListOf()
    private var transactionAdapter: TransactionAdapter? = null


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding =FragmentBankDetailBinding.inflate(layoutInflater)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        (activity as UserActivity).setBottomBarVisibility(false)
        transactionList.clear()
        transactionList.add(
            com.v2ademo.models.model.Transaction(
                R.drawable.transaction_item_icon,
                "Julian",
                " *******26478",
                "₹ 35,200",
                "Received"
            )
        )
        transactionList.add(
            com.v2ademo.models.model.Transaction(
                R.drawable.transaction_item_icon,
                "Lyman",
                " *******45679",
                "₹ 35,200",
                "Received"
            )
        )
        transactionList.add(
            com.v2ademo.models.model.Transaction(
                R.drawable.transaction_item_icon,
                "Julian",
                " *******26478",
                "₹ 35,200",
                "Received"
            )
        )
clickListener()
        setAdapter()
        val name =SharedPrefManager.getBeneficiaryName()

        binding?.tvPersonName?.text=name
            binding?.tvIfscNumber?.text=SharedPrefManager.getIfscCode()
        binding?.tvAccountNumber?.text=SharedPrefManager.getAccountNumber()
    }

    private fun clickListener() {
        //Click Handle
        binding?.ivBack?.setOnClickListener{
            activity?.onBackPressedDispatcher?.onBackPressed()
        }
        binding?.tvSeeMore?.setOnClickListener{

        }
    }

    private fun setAdapter() {
        transactionAdapter= TransactionAdapter(requireContext(),transactionList, onSelectItem = {
            Toast.makeText(requireContext(),"ItemSelected",Toast.LENGTH_SHORT).show()
        })
        binding?.rvTransaction?.adapter=transactionAdapter
    }
}