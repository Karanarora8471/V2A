package com.v2ademo.view.useradapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.AppCompatTextView
import androidx.recyclerview.widget.RecyclerView
import com.v2ademo.R

class MarketPlaceRequestAdapter(private var mContext: Context,private var marketPlaceRequestList:ArrayList<com.v2ademo.models.model.MarketPlaceRequest>) :RecyclerView.Adapter<MarketPlaceRequestViewHolder>(){
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): MarketPlaceRequestViewHolder {

        val view = LayoutInflater.from(mContext).inflate(R.layout.item_marketplace_request,parent,false)

        return MarketPlaceRequestViewHolder(view)
    }

    override fun onBindViewHolder(holder: MarketPlaceRequestViewHolder, position: Int) {
       val item =marketPlaceRequestList[position]
        holder.tvLocationName.text=item.locationName
        holder.tvMarketPlaceDescription.text=item.marketPlaceDescription
        holder.tvDate.text=item.date


    }

    override fun getItemCount(): Int {
        return  marketPlaceRequestList.size
    }
}
class MarketPlaceRequestViewHolder(itemView:View):RecyclerView.ViewHolder(itemView){
    val tvLocationName: AppCompatTextView =itemView.findViewById(R.id.tvLocationName)
    val tvMarketPlaceDescription: AppCompatTextView =itemView.findViewById(R.id.tvMarketPlaceRequestDescription)
    val tvDate: AppCompatTextView =itemView.findViewById(R.id.tvDate)

}