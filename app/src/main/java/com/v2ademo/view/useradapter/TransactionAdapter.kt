package com.v2ademo.view.useradapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.v2ademo.R
import com.v2ademo.databinding.ItemTransactionBinding
import com.v2ademo.models.model.Transaction

class TransactionAdapter(private var mContext: Context, private var transactionList:ArrayList<Transaction>,private var onSelectItem:(Int) -> Unit) :
    RecyclerView.Adapter<TransactionViewHolder>(){
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val binding =ItemTransactionBinding.inflate(LayoutInflater.from(mContext),parent,false)
        return TransactionViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return transactionList.size
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        val item=transactionList[position]




        holder.binding.ivProfileIcon.setImageResource(item.img)
          holder.binding.tvProfileName.text=item.name
        holder.binding.tvProfileId.text= mContext.getString(R.string.text_ReferId,item.id)
        holder.binding.tvPrice.text=item.price
        holder.binding.tvStatus.text=item.status
            holder.itemView.setOnClickListener{
                onSelectItem.invoke(position)
            }

    }
}
class TransactionViewHolder(val binding: ItemTransactionBinding): RecyclerView.ViewHolder(binding.root)