package com.v2ademo.view.useradapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.widget.AppCompatImageView
import androidx.appcompat.widget.AppCompatTextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.v2ademo.R
import com.v2ademo.models.model.Order
import me.thanel.swipeactionview.SwipeActionView
import me.thanel.swipeactionview.SwipeGestureListener


class InventoryAdapterOne(
    private val mContext: Context,
    private val inventoryList: List<Order>,
    private val onDeleteClick: (Int) -> Unit,
    private val onEditClick: (Int) -> Unit,
    private var onSelectItem:(Int)->Unit
) : RecyclerView.Adapter<com.v2ademo.view.useradapter.InventoryViewHolders>() {
    private var currentOpenSwipeView: SwipeActionView? = null


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): com.v2ademo.view.useradapter.InventoryViewHolders {
        val view = LayoutInflater.from(mContext).inflate(R.layout.inventory_one_item, parent, false)
        return InventoryViewHolders(view)

    }

    override fun getItemCount(): Int {
        return inventoryList.size
    }

    override fun onBindViewHolder(holder: com.v2ademo.view.useradapter.InventoryViewHolders, position: Int) {
        val item = inventoryList[position]
        if (item.product.images.isNotEmpty()) {
            Glide.with(mContext)
                .load("${com.v2ademo.models.utils.ApiConstants.IMAGE_BASE_URL}${item.product.images[0]}")
                .into(holder.ivInventoryImage)
        } else {
            holder.ivInventoryImage.setImageResource(R.drawable.laptop_img)
        }
        holder.tvInvPrices.text=mContext.getString(R.string.text_Price,item.price.toString())
        holder.tvInvDescriptions.text = item.name

      holder.tvStatusProgress.text = item.status

        holder.swipeView.swipeGestureListener = object : SwipeGestureListener {
            override fun onSwipedLeft(swipeActionView: SwipeActionView): Boolean {
                Toast.makeText(mContext, "Are You want to Edit or Delete", Toast.LENGTH_SHORT).show()
                // Close the previous one if it's not the same
                if (currentOpenSwipeView != null && currentOpenSwipeView != swipeActionView) {
                    resetSwipeView(currentOpenSwipeView!!)
                }

                currentOpenSwipeView = swipeActionView

                return false

            }

            override fun onSwipedRight(swipeActionView: SwipeActionView): Boolean {
                Toast.makeText(mContext, "SwipeRight", Toast.LENGTH_SHORT).show()
                if (currentOpenSwipeView != null && currentOpenSwipeView != swipeActionView) {

                    resetSwipeView(currentOpenSwipeView!!)
                }

                currentOpenSwipeView = swipeActionView
                return false

            }


        }

        holder.deleteImage.setOnClickListener() {
            resetSwipeView(currentOpenSwipeView!!)
            currentOpenSwipeView = null
            onDeleteClick.invoke(holder.adapterPosition)
        }
        holder.editImage.setOnClickListener() {
            onEditClick.invoke(position)
        }
        holder.tvViewDetail.setOnClickListener{
            onSelectItem.invoke(position)
        }

    }

    fun resetSwipeView(swipeActionView: SwipeActionView) {
        try {
            val field = SwipeActionView::class.java.getDeclaredField("swipeLayout")
            field.isAccessible = true
            val swipeLayout = field.get(swipeActionView) as? ViewGroup
            val method = swipeLayout?.javaClass?.getMethod("animateReset")
            method?.invoke(swipeLayout)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

}

class InventoryViewHolders(iteView: View) : RecyclerView.ViewHolder(iteView) {
    val ivInventoryImage: AppCompatImageView = itemView.findViewById(R.id.ivInventoryImage)
    val tvInvDescriptions: AppCompatTextView = itemView.findViewById(R.id.tvInvDescriptions)
    val tvViewDetail: AppCompatTextView = itemView.findViewById(R.id.tvViewDetails)
    val tvInvPrices: AppCompatTextView = itemView.findViewById(R.id.tvInvPrices)
    val tvStatusProgress: AppCompatTextView = itemView.findViewById(R.id.tvStatusProgress)
    val swipeView: SwipeActionView = iteView.findViewById(R.id.swipe_view)
    val deleteImage: AppCompatImageView = iteView.findViewById(R.id.ivDeleteImg)
    val editImage: AppCompatImageView = iteView.findViewById(R.id.ivEditImg)
}


