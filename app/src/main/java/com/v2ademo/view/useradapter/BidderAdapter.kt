package com.v2ademo.view.useradapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.AppCompatImageView
import androidx.appcompat.widget.AppCompatTextView
import androidx.recyclerview.widget.RecyclerView
import com.v2ademo.R

class BidderAdapter(private var mContext: Context, private val bidderList:ArrayList<com.v2ademo.models.model.OwnerData> ) :RecyclerView.Adapter<BidderAdapter.BidderViewHolder>(){
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BidderViewHolder {
        val view = LayoutInflater.from(mContext).inflate(R.layout.item_bidder,parent,false)

        return BidderViewHolder(view)
    }

    override fun getItemCount(): Int = bidderList.size


    override fun onBindViewHolder(holder: BidderViewHolder, position: Int) {
        val item=bidderList[position]
        holder.bind(item)

    }
    inner class BidderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
         val ivProfileIcon: AppCompatImageView = itemView.findViewById(R.id.ivProfileIcon)
         val tvProfileName: AppCompatTextView = itemView.findViewById(R.id.tvProfileName)
         val tvPrice: AppCompatTextView = itemView.findViewById(R.id.tvPrice)

        fun bind(item: com.v2ademo.models.model.OwnerData) {
            ivProfileIcon.setImageResource(item.image)
            tvProfileName.text = item.name
            tvPrice.text = item.price
        }
    }
}
