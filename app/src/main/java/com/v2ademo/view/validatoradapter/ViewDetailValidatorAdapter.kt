package com.v2ademo.view.validatoradapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.v2ademo.R
import com.v2ademo.databinding.ItemAllBidBinding
import com.v2ademo.databinding.ResoldProductItemBinding
import com.v2ademo.models.model.Bid
import com.v2ademo.models.model.OrderDetail
import com.v2ademo.models.model.ProductData
import com.v2ademo.models.utils.ApiConstants
import com.v2ademo.view.useradapter.BidsViewHolder

class ViewDetailValidatorAdapter(private var mContext: Context,
                                 private var imageList: List<String>,private var onSelectItem:(Int)->Unit) :RecyclerView.Adapter<ViewDetailValidatorViewHolder>(){
            private var selectedPosition=0
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewDetailValidatorViewHolder {
        val binding = ResoldProductItemBinding.inflate(LayoutInflater.from(mContext), parent, false)
        return ViewDetailValidatorViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return imageList.size
    }

    override fun onBindViewHolder(holder: ViewDetailValidatorViewHolder, position: Int) {
        val adapterPosition = holder.absoluteAdapterPosition
        val item = imageList.get(adapterPosition)

        if (item.isNotEmpty()) {
            Glide.with(mContext)
                .load("${ApiConstants.IMAGE_BASE_URL}${item}")
                .into(holder.binding.ivMobileIcon)
        } else {
            holder.binding.ivMobileIcon.setImageResource(R.drawable.laptop_img)
        }
        if (position == selectedPosition) {
            holder.binding.cardViewProduct.setBackgroundResource(R.drawable.dr_card_focused_bg)

        } else {
            holder.binding.cardViewProduct.setBackgroundResource(R.drawable.dr_card_bg)
        }
        holder.itemView.setOnClickListener {
            val previousPosition = selectedPosition
            selectedPosition = position
            notifyItemChanged(previousPosition)
            notifyItemChanged(selectedPosition)

            onSelectItem.invoke(position)
        }

    }
}
class ViewDetailValidatorViewHolder(val binding:ResoldProductItemBinding):RecyclerView.ViewHolder(binding.root)