package com.v2ademo.view.useradapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.AppCompatImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.v2ademo.R

class ViewDetailAdapter(
    private var mContext: Context,
    private var productList: List<String>,
    private val onSelectItem: (Int) -> Unit
) : RecyclerView.Adapter<ViewDetailHolder>() {
    private var selectedPosition = 0

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewDetailHolder {
        val view =
            LayoutInflater.from(mContext).inflate(R.layout.resold_product_item, parent, false)
        return ViewDetailHolder(view)
    }

    override fun getItemCount(): Int {
        return productList.size
    }

    override fun onBindViewHolder(holder: ViewDetailHolder, position: Int) {
        val adapterPosition = holder.absoluteAdapterPosition
        val item = productList.get(adapterPosition)

        Glide.with(mContext)
            .load("${com.v2ademo.models.utils.ApiConstants.IMAGE_BASE_URL}${item}")
            .placeholder(R.drawable.laptop_img)
            .error(R.drawable.laptop_img)
            .into(holder.ivMobileIcon)

        if (adapterPosition == selectedPosition) {
            holder.cardview.setBackgroundResource(R.drawable.dr_card_focused_bg)

        } else {
            holder.cardview.setBackgroundResource(R.drawable.dr_card_bg)
        }
        holder.itemView.setOnClickListener {
            val previousPosition = selectedPosition
            selectedPosition = adapterPosition

            notifyItemChanged(previousPosition)
            notifyItemChanged(selectedPosition)

            onSelectItem.invoke(adapterPosition)
        }
    }

}

class ViewDetailHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    val ivMobileIcon: AppCompatImageView = itemView.findViewById(R.id.ivMobileIcon)
    val cardview: View = itemView.findViewById(R.id.cardView_Product)
}