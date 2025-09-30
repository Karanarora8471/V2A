package com.v2ademo.view.useradapter

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.AppCompatImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.v2ademo.R
import com.v2ademo.models.model.OrderDetail

class ResoldProductAdapter(
    private var mContext: Context,
    private var productList: OrderDetail?,
    private val onSelectItem: (Int) -> Unit
) : RecyclerView.Adapter<ResoldViewHolder>() {
    private var selectedPosition = 0
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ResoldViewHolder {
        val view =
            LayoutInflater.from(mContext).inflate(R.layout.resold_product_item, parent, false)
        return ResoldViewHolder(view)
    }

    override fun getItemCount(): Int{
        return productList?.product?.images!!.size
    }

    @SuppressLint("SuspiciousIndentation")
    override fun onBindViewHolder(holder: ResoldViewHolder, position: Int) {
        val adapterPosition = holder.absoluteAdapterPosition
        val item = productList?.images?.get(adapterPosition)

            Glide.with(mContext)
                .load("${com.v2ademo.models.utils.ApiConstants.IMAGE_BASE_URL}${item}")
                .placeholder(R.drawable.laptop_img)
                .error(R.drawable.laptop_img)
                .into(holder.ivMobileIcon)

        if (adapterPosition == selectedPosition) {
            holder.cardview.setBackgroundResource(R.drawable.dr_card_focused_bg)
            // holder.ivSetImage.setImageResource(item.image)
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

class ResoldViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    val ivMobileIcon: AppCompatImageView = itemView.findViewById(R.id.ivMobileIcon)
    val cardview: View = itemView.findViewById(R.id.cardView_Product)
    //val ivSetImage :AppCompatImageView=itemView.findViewById(R.id.ivPhoneImage)


}