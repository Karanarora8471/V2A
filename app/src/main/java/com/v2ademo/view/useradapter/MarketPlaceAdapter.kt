package com.v2ademo.view.useradapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.AppCompatImageView
import androidx.appcompat.widget.AppCompatTextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.v2ademo.R
import com.v2ademo.models.model.Order

class MarketPlaceAdapter(
    private val mContext: Context,
    private val marketPlaceList: List<Order>,
    private var onSelectItem: (Int) -> Unit
) :
    RecyclerView.Adapter<MarketPlaceViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MarketPlaceViewHolder {
        val view = LayoutInflater.from(mContext).inflate(R.layout.marketplace_item, parent, false)
        return MarketPlaceViewHolder(view)
    }

    override fun onBindViewHolder(holder: MarketPlaceViewHolder, position: Int) {
        val item = marketPlaceList[holder.absoluteAdapterPosition]
        val screenWidth = holder.itemView.context.resources.displayMetrics.widthPixels - 80
        holder.itemView.layoutParams.width = screenWidth / 2

        if (item.product.images.isNotEmpty()) {
            Glide.with(mContext)
                .load("${com.v2ademo.models.utils.ApiConstants.IMAGE_BASE_URL}${item.product.images[0]}")
                .into(holder.ivImage)
        } else {
            holder.ivImage.setImageResource(R.drawable.laptop_img)
        }
        holder.tvItemDescription.text = item.name
        holder.tvProductDescription.text = item.description
        holder.tvPrice.text =
            String.format(mContext.getString(R.string.text_Price), item.price.toString())
        holder.itemView.setOnClickListener {
            onSelectItem.invoke(holder.absoluteAdapterPosition)
        }

    }

    override fun getItemCount() = marketPlaceList.size
}

class MarketPlaceViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    val ivImage: AppCompatImageView = itemView.findViewById(R.id.ivSofaIcon)
    val tvItemDescription: AppCompatTextView = itemView.findViewById(R.id.tvItemDescription)
    val tvProductDescription: AppCompatTextView = itemView.findViewById(R.id.tvProductDescription)
    val tvViewDetail: AppCompatTextView = itemView.findViewById(R.id.tvViewDetail)
    val tvPrice: AppCompatTextView = itemView.findViewById(R.id.tvPrice)
}
