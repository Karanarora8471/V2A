package com.v2ademo.view.validatoradapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.v2ademo.R
import com.v2ademo.databinding.ItemTransactionBinding
import com.v2ademo.models.model.Transaction
import com.v2ademo.models.model.TransactionResponseData
import com.v2ademo.models.model.TransactionXX

class ValidationTransactionAdapter(private var mContext: Context, private var transactionList:List<TransactionXX>) :RecyclerView.Adapter<ValidatorTransactionViewHolder>(){
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ValidatorTransactionViewHolder {
        val binding =ItemTransactionBinding.inflate(LayoutInflater.from(mContext),parent,false)
        return ValidatorTransactionViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return transactionList.size
    }

    override fun onBindViewHolder(holder: ValidatorTransactionViewHolder, position: Int) {
        val item=transactionList[position]

        val transactionLastDigits=item.transactionId.replaceRange(0, item.transactionId.length - 5, "*".repeat(item.transactionId.length - 5))
        holder.binding.tvProfileName.text=item.name
        holder.binding.tvProfileId.text= mContext.getString(R.string.text_ReferId,transactionLastDigits)
        holder.binding.tvPrice.text=String.format(mContext.getString(R.string.text_Price),item.amount.toString())
        holder.binding.tvStatus.text=item.status
    }
}
class ValidatorTransactionViewHolder(val binding: ItemTransactionBinding): RecyclerView.ViewHolder(binding.root)