package com.v2ademo.view.useradapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.AppCompatImageView
import androidx.appcompat.widget.AppCompatTextView
import androidx.recyclerview.widget.RecyclerView
import com.v2ademo.R

class OwnerHistoryAdapter(private var mContext:Context,private val ownerLst:ArrayList<com.v2ademo.models.model.OwnerData> ):RecyclerView.Adapter<OwnerViewHolder> (){
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OwnerViewHolder {
        val view = LayoutInflater.from(mContext).inflate(R.layout.item_history,parent,false)

        return OwnerViewHolder(view)

    }

    override fun getItemCount(): Int {
        return ownerLst.size
    }

    override fun onBindViewHolder(holder: OwnerViewHolder, position: Int) {
        val item =ownerLst[position]
        holder.ivProfileIcon.setImageResource(item.image)
        holder.tvProfileName.text=item.name
        holder.tvPurchase.text= mContext.getString(R.string.text_purchased_value,item.date)
       // holder.tvPrice.text=item.price


    }
}
class OwnerViewHolder(itemView:View):RecyclerView.ViewHolder(itemView){
    val ivProfileIcon:AppCompatImageView=itemView.findViewById(R.id.ivProfileIcon)
    val tvProfileName: AppCompatTextView =itemView.findViewById(R.id.tvProfileName)
    //val tvPrice: AppCompatTextView =itemView.findViewById(R.id.tvPrice)
    val tvPurchase: AppCompatTextView =itemView.findViewById(R.id.tvPurchase)

}