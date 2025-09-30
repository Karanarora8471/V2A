package com.v2ademo.view.useradapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.v2ademo.R
import com.v2ademo.databinding.ItemAllBidBinding
import com.v2ademo.models.model.Bid

class AllBidsAdapter(private var mContext: Context,
                     private var bidList: List<Bid>,
    private var onAcceptItem:(Int)-> Unit
,private var onRejectItem:(Int)-> Unit):RecyclerView.Adapter<BidsViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BidsViewHolder {
        val binding = ItemAllBidBinding.inflate(LayoutInflater.from(mContext), parent, false)
        return BidsViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BidsViewHolder, position: Int) {

        val item = bidList[position]
        val profileImageUrl = if (!item.bidder.profileImage.isNullOrEmpty()) {
            "${com.v2ademo.models.utils.ApiConstants.IMAGE_BASE_URL}${item.bidder.profileImage[0]}"
        } else {
            null
        }

        Glide.with(mContext)
            .load(profileImageUrl)
            .placeholder(R.drawable.laptop_img)
            .error(R.drawable.laptop_img)
            .into(holder.binding.ivProfilePicture)

        holder.binding.tvProfileName.text=item.bidder.fullName
        holder.binding.tvProfileNumber.text=item.bidder.phone
        holder.binding.tvPrice.text= String.format(mContext.getString(R.string.text_Price),item.amount.toString())

        holder.binding.btnAccept.setOnClickListener{
            onAcceptItem.invoke(position)
        }
        holder.binding.btnReject.setOnClickListener{
            onRejectItem.invoke(position)
        }

    }

    override fun getItemCount(): Int {
        return bidList.size
    }
}
class BidsViewHolder(val binding: ItemAllBidBinding) :
RecyclerView.ViewHolder(binding.root)