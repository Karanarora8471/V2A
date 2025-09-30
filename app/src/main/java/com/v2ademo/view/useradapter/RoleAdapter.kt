package com.v2ademo.view.useradapter

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.AppCompatImageView
import androidx.appcompat.widget.AppCompatTextView
import androidx.recyclerview.widget.RecyclerView
import com.v2ademo.R

class RoleAdapter(
    private val mContext: Context,
    private val roleList: ArrayList<com.v2ademo.models.model.Role>,
    var listener: com.v2ademo.models.utils.OnClickListenerAdapter
) : RecyclerView.Adapter<RoleViewHolder>() {

    private var selectedPosition = -1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RoleViewHolder {
        val view = LayoutInflater.from(mContext).inflate(R.layout.role_item, parent, false)
        return RoleViewHolder(view)
    }

    override fun onBindViewHolder(holder: RoleViewHolder, position: Int) {
        val item = roleList[position]

        // Glide.with(mContext).load(item.img).into(holder.ivImage)
        holder.ivImage.setBackgroundResource(item.img)
        holder.tvHeading.text = item.buyerHeading
        holder.tvSubHeading.text = item.buyerSubheading


        // Change text color if selected
        if (position == selectedPosition) {
            holder.tvHeading.setTextColor(Color.BLUE)
            holder.cardView.setBackgroundResource(R.drawable.dr_focused_role_bg)
        } else {
            holder.tvHeading.setTextColor(Color.BLACK)
            holder.cardView.setBackgroundResource(R.drawable.dr_normal_role_bg)
        }
        holder.itemView.setOnClickListener {
            val previousPosition = selectedPosition
            selectedPosition = position

            notifyItemChanged(previousPosition)
            notifyItemChanged(selectedPosition)

            listener.onClick(position) // Notify external listener
        }


    }

    override fun getItemCount(): Int {
        return roleList.size
    }

}

class RoleViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    val ivImage: AppCompatImageView = itemView.findViewById(R.id.ivBuyerSellerIcon)
    val tvHeading: AppCompatTextView = itemView.findViewById(R.id.tvBuyerHeading)
    val tvSubHeading: AppCompatTextView = itemView.findViewById(R.id.tvBuyerSubHeading)
    val cardView: View = itemView.findViewById(R.id.buyerCard)


}