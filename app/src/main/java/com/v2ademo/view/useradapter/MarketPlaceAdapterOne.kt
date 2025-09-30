package com.app.v2a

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
import java.util.ArrayList

class MarketPlaceAdapterOne(private val mContext: Context, private val marketPlaceList:List<Order>,private var onSelectItem:(Int)->Unit): RecyclerView.Adapter<MarketPlaceViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MarketPlaceViewHolder {
        val view= LayoutInflater.from(mContext).inflate(R.layout.marketplace_one_item,parent,false)
        return MarketPlaceViewHolder(view)
    }

    override fun getItemCount(): Int {
        return marketPlaceList.size
    }

    override fun onBindViewHolder(holder: MarketPlaceViewHolder, position: Int) {
        val item=marketPlaceList[position]
        if (item.product.images.isNotEmpty()) {
            Glide.with(mContext)
                .load("${com.v2ademo.models.utils.ApiConstants.IMAGE_BASE_URL}${item.product.images[0]}")
                .into(holder.ivMobileIcon)
        } else {
            holder.ivMobileIcon.setImageResource(R.drawable.laptop_img)
        }
        holder.tvDescription.text=marketPlaceList[position].name
        holder.tvContent.text=marketPlaceList[position].description
        holder.tvPrice.text=mContext.getString(R.string.text_Price,item.price.toString())
        holder.tvViewDetail.setOnClickListener{
            onSelectItem.invoke(position)
        }
    }
}

    class MarketPlaceViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView){
        val ivMobileIcon =itemView.findViewById<AppCompatImageView>(R.id.ivMobileIcon)
        var tvDescription =itemView.findViewById<AppCompatTextView>(R.id.tvDescription)
        var tvContent =itemView.findViewById<AppCompatTextView>(R.id.tvContent)
        var tvPrice =itemView.findViewById<AppCompatTextView>(R.id.tvPrice)
        var tvViewDetail =itemView.findViewById<AppCompatTextView>(R.id.tvViewDetail)





    }