package com.v2ademo.view.userfragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.v2ademo.R

import com.v2ademo.databinding.FragmentTransactionBinding
import com.v2ademo.view.activity.UserActivity
import com.v2ademo.view.useradapter.TransactionAdapter

class TransactionFragment : Fragment() {
    private var binding: FragmentTransactionBinding?=null
private var transactionList:ArrayList<com.v2ademo.models.model.Transaction> = arrayListOf()
    private var transactionAdapter: TransactionAdapter? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding =FragmentTransactionBinding.inflate(layoutInflater)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        (activity as UserActivity).setBottomBarVisibility(false)
        binding?.ivBack?.setOnClickListener {
            activity?.onBackPressedDispatcher?.onBackPressed()
        }
        binding?.ivFilterIcon?.setOnClickListener{


            val bottomSheet = BottomSheetDialogTransaction()
            bottomSheet.show(parentFragmentManager, "ModalBottomSheet")

        }


        transactionList.clear()
            transactionList.add(
                com.v2ademo.models.model.Transaction(
                    R.drawable.transaction_item_icon,
                    "Julian",
                    "*******26478",
                    "₹ 35,100",
                    "Received"
                )
            )
            transactionList.add(
                com.v2ademo.models.model.Transaction(
                    R.drawable.transaction_item_icon,
                    "Lyman",
                    "*******45679",
                    "₹ 35,200",
                    "Received"
                )
            )
        transactionList.add(
            com.v2ademo.models.model.Transaction(
                R.drawable.transaction_item_icon,
                "Julian",
                "*******26478",
                "₹ 35,300",
                "Received"
            )
        )
        transactionList.add(
            com.v2ademo.models.model.Transaction(
                R.drawable.transaction_item_icon,
                "Lyman",
                "*******45679",
                "₹ 35,400",
                "Received"
            )
        )
        transactionList.add(
            com.v2ademo.models.model.Transaction(
                R.drawable.transaction_item_icon,
                "Julian",
                "*******26478",
                "₹ 35,500",
                "Received"
            )
        )
        transactionList.add(
            com.v2ademo.models.model.Transaction(
                R.drawable.transaction_item_icon,
                "Lyman",
                "*******45679",
                "₹ 35,600",
                "Received"
            )
        )
        setAdapter()


    }

    private fun setAdapter() {
        transactionAdapter= TransactionAdapter(requireContext(),transactionList, onSelectItem ={
            position->
            val fragment = PaymentInformationFragment()
            val bundle = Bundle()

            bundle.putString("key_one",transactionList[position].price)
            fragment.arguments =bundle
            (activity as UserActivity)?.replaceFragment(PaymentInformationFragment(), true)

        })
        binding?.rvTransaction?.adapter=transactionAdapter
    }
}