package com.v2ademo.view.validatoradapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.v2ademo.R
import com.v2ademo.databinding.ItemViewpagerBinding


class ViewPagerAdapter( private var mContext:Context ,private var productList:List<String>) : RecyclerView.Adapter<ViewPagerAdapter.ViewHolder>() {
    class ViewHolder(val binding: ItemViewpagerBinding) : RecyclerView.ViewHolder(binding.root) {

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(
        ItemViewpagerBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val adapterPosition = holder.absoluteAdapterPosition
        val item = productList.get(adapterPosition)
        if (item.isNotEmpty()) {
            Glide.with(mContext)
                .load("${com.v2ademo.models.utils.ApiConstants.IMAGE_BASE_URL}${item}")
                .error(R.drawable.error_icon)
                .placeholder(R.drawable.laptop_img)
                .into(holder.binding.ivProductImages)
        } else {
            holder.binding.ivProductImages.setImageResource(R.drawable.laptop_img)
        }

    }

    override fun getItemCount(): Int {
        return productList.size
    }
}