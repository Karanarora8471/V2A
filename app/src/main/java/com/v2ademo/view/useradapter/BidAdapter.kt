package com.v2ademo.view.useradapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.v2ademo.R
import com.v2ademo.databinding.ItemBidBinding

class BidAdapter (private var mContext: Context, private var bidList:ArrayList<com.v2ademo.models.model.Inventory>):RecyclerView.Adapter<BidViewHolder>(){
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BidViewHolder {
        val binding = ItemBidBinding.inflate(LayoutInflater.from(mContext), parent, false)
        return BidViewHolder(binding )
    }

    override fun onBindViewHolder(holder: BidViewHolder, position: Int) {
        val item=bidList[position]
        holder.binding.ivImage.setImageResource(item.img)
        holder.binding.tvBidDescriptions.text = item.inventoryDescription
        holder.binding.tvBidPrices.text = item.inventoryPrice
        holder.binding.tvBidStatus.text = mContext.getString(R.string.text_Status,item.inventoryStatus)
    }

    override fun getItemCount(): Int {
        return bidList.size
    }
}
class BidViewHolder( val binding: ItemBidBinding):RecyclerView.ViewHolder(binding.root)


