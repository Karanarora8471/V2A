package com.v2ademo.view.useradapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.widget.AppCompatImageView
import androidx.appcompat.widget.AppCompatTextView
import androidx.recyclerview.widget.RecyclerView
import com.v2ademo.R
import me.thanel.swipeactionview.SwipeActionView
import me.thanel.swipeactionview.SwipeGestureListener

class MyEnquiryAdapter(private var mContext: Context, private var enquiryList:ArrayList<com.v2ademo.models.model.MyEnquiry>, private  var onDeleteClick:(Int)->Unit, private var onEditClick:(Int)->Unit):RecyclerView.Adapter<MyEnquiryViewHolder>() {

    private var currentOpenSwipeView: SwipeActionView? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyEnquiryViewHolder {
        val view = LayoutInflater.from(mContext).inflate(R.layout.item_my_enquiry,parent,false)
        return MyEnquiryViewHolder(view)
    }

    override fun onBindViewHolder(holder: MyEnquiryViewHolder, position: Int) {
        val item =enquiryList[position]
        holder.tvLocationName.text=item.locationName
        holder.tvEnquiryDescription.text=item.enquiryDescription
        holder.tvDate.text=item.date
        holder.tvStatus.text=item.status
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

    }

    override fun getItemCount(): Int {
        return enquiryList.size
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
class MyEnquiryViewHolder(itemView:View):RecyclerView.ViewHolder(itemView){
    val tvLocationName: AppCompatTextView =itemView.findViewById(R.id.tvLocationName)
    val tvEnquiryDescription: AppCompatTextView =itemView.findViewById(R.id.tvEnquiryDescription)
    val tvDate: AppCompatTextView =itemView.findViewById(R.id.tvDate)
    val tvStatus: AppCompatTextView =itemView.findViewById(R.id.tvStatus)
    val swipeView: SwipeActionView = itemView.findViewById(R.id.swipe_view)
    val deleteImage: AppCompatImageView = itemView.findViewById(R.id.ivDeleteImg)
    val editImage: AppCompatImageView = itemView.findViewById(R.id.ivEditImg)

}