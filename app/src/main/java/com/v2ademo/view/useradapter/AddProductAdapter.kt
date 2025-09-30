package com.v2ademo.view.useradapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.AppCompatImageView
import androidx.recyclerview.widget.RecyclerView
import com.v2ademo.R

class AddProductAdapter(private var mContext: Context, private var productList:ArrayList<com.v2ademo.models.model.Product>, private var onItemRemove: (com.v2ademo.models.model.Product)->Unit):RecyclerView.Adapter<ProductViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(mContext).inflate(R.layout.product_item,parent,false)

        return ProductViewHolder(view)
    }

    override fun getItemCount(): Int {
      return productList.size
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val item = productList[position]
//        Glide.with(mContext)
//            .load("${com.v2ademo.models.utils.ApiConstants.IMAGE_BASE_URL}${item.img}")
//                .into(holder.ivUploadImage)
        holder.ivUploadImage.setImageURI(item.img)

        holder.ivDeleteIcon.setOnClickListener(){
            onItemRemove.invoke(item)
        }

    }
}
class ProductViewHolder(itemView:View):RecyclerView.ViewHolder(itemView){
    val ivUploadImage:AppCompatImageView=itemView.findViewById(R.id.ivUploadImage)
    val ivDeleteIcon:AppCompatImageView=itemView.findViewById(R.id.ivDeleteImage)
}