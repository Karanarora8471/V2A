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

class InventoryAdapter(private val mContext: Context, private val inventoryList: List<Order>,private var onSelectItem: (Int) -> Unit):RecyclerView.Adapter<InventoryViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InventoryViewHolder {
        val view = LayoutInflater.from(mContext).inflate(R.layout.inventory_item,parent,false)
        return InventoryViewHolder(view)
    }

    override fun getItemCount(): Int {
        return inventoryList.size
    }

    override fun onBindViewHolder(holder: InventoryViewHolder, position: Int) {
        val item = inventoryList[position]
        if (item.product.images.isNotEmpty()) {
            Glide.with(mContext)
                .load("${com.v2ademo.models.utils.ApiConstants.IMAGE_BASE_URL}${item.product.images[0]}")
                .into(holder.ivSofaIconInv)
        } else {
            holder.ivSofaIconInv.setImageResource(R.drawable.laptop_img)
        }
        holder.tvInventoryDescription.text = item.name
        holder.tvInventoryPrice.text = String.format(mContext.getString(R.string.text_Price),item.price.toString())

        holder.tvInventoryStatus.text = item.status

        holder.itemView.setOnClickListener {
            onSelectItem.invoke(position)
        }
    }
}
class InventoryViewHolder(itemView:View):RecyclerView.ViewHolder(itemView){
    val ivSofaIconInv: AppCompatImageView =itemView.findViewById(R.id.ivSofaIconInv)
    val tvInventoryDescription: AppCompatTextView =itemView.findViewById(R.id.tvInvDescription)
    val tvInventoryPrice: AppCompatTextView =itemView.findViewById(R.id.tvInvPrice)
    val tvInventoryStatus: AppCompatTextView =itemView.findViewById(R.id.tvInvStatus)
}
