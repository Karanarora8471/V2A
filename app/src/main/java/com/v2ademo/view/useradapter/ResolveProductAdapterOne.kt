package com.v2ademo.view.useradapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.AppCompatImageView
import androidx.recyclerview.widget.RecyclerView
import com.v2ademo.R
import com.v2ademo.models.model.OrderDetail

class ResolveProductAdapterOne(private var mContext: Context, private  var productList:List<OrderDetail>) :RecyclerView.Adapter<ResoldViewHolderOne>(){
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ResoldViewHolderOne {
        val view = LayoutInflater.from(mContext).inflate(R.layout.resolved_product_item_one,parent,false)
        return ResoldViewHolderOne(view)
    }

    override fun getItemCount(): Int {
        return productList.size
    }

    override fun onBindViewHolder(holder: ResoldViewHolderOne, position: Int) {
        val item =productList[position]
       // holder.ivMobileIcons.setImageResource(item.image)
//        if (item.images.isNotEmpty()) {
//            Glide.with(mContext)
//                .load("${com.v2ademo.models.utils.ApiConstants.IMAGE_BASE_URL}${item.images[0]}")
//                .into(holder.ivMobileIcons)
//        } else {
//            holder.ivMobileIcons.setImageResource(R.drawable.laptop_img)
//        }

    }
}
class ResoldViewHolderOne(itemView:View):RecyclerView.ViewHolder(itemView){
val ivMobileIcons :AppCompatImageView=itemView.findViewById(R.id.ivMobileIcon)
}