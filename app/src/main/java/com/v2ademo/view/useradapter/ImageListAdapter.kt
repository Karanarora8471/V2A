package com.v2ademo.view.useradapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.v2ademo.R
import com.v2ademo.databinding.ResoldProductItemBinding

class ImageListAdapter(
    private var mContext: Context,
    private var validationImages: List<String>
) : RecyclerView.Adapter<ViewDetailViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewDetailViewHolder {
        val binding = ResoldProductItemBinding.inflate(LayoutInflater.from(mContext), parent, false)
        return ViewDetailViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return validationImages.size
    }

    override fun onBindViewHolder(holder: ViewDetailViewHolder, position: Int) {
        val item = validationImages[position]
        Glide.with(mContext)
            .load("${com.v2ademo.models.utils.ApiConstants.IMAGE_BASE_URL}${item}")
            .placeholder(R.drawable.laptop_img)
            .error(R.drawable.laptop_img)
            .into(holder.binding.ivMobileIcon)
    }
}

class ViewDetailViewHolder(val binding: ResoldProductItemBinding) :
    RecyclerView.ViewHolder(binding.root)