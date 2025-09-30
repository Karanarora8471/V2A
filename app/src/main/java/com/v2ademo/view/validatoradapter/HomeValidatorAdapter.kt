package com.v2ademo.view.validatoradapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.v2ademo.R
import com.v2ademo.databinding.ValidatorItemHomeBinding
import com.v2ademo.models.model.HomeItem
import com.v2ademo.models.model.Order
import com.v2ademo.view.useradapter.ProductViewHolder

class HomeValidatorAdapter(private var mContext: Context, private var productList:List<Order>,private var onItemClick :(Int)-> Unit):RecyclerView.Adapter<HomeValidatorViewHolder> (){
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HomeValidatorViewHolder {
        val view=ValidatorItemHomeBinding.inflate(LayoutInflater.from(mContext),parent,false)
        return HomeValidatorViewHolder(view)
    }

    override fun getItemCount(): Int {
        return productList.size
    }

    override fun onBindViewHolder(holder: HomeValidatorViewHolder, position: Int) {
val item=productList[position]

        if (item.product.images.isNotEmpty()) {
            Glide.with(mContext)
                .load("${com.v2ademo.models.utils.ApiConstants.IMAGE_BASE_URL}${item.product.images[0]}")
                .into(holder.binding.ivHomeImage)
        } else {
            holder.binding.ivHomeImage.setImageResource(R.drawable.laptop_img)
        }
        holder.binding.tvItemPrice.text= String.format(mContext.getString(R.string.text_Price),item.price.toString())
        holder.binding.tvProductItem.text=item.name
        holder.binding.tvDistance.text=String.format(mContext.getString(R.string.text_km),item.distance.toInt().toString())
        holder.itemView.setOnClickListener{
            onItemClick.invoke(position)
        }
    }
}
class HomeValidatorViewHolder(val binding:ValidatorItemHomeBinding):RecyclerView.ViewHolder(binding.root)