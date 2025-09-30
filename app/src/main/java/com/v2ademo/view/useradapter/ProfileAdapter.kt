package com.v2ademo.view.useradapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.AppCompatImageView
import androidx.appcompat.widget.AppCompatTextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import com.v2ademo.R

class ProfileAdapter(
    private var mContext: Context,
    private var profileList: ArrayList<com.v2ademo.models.model.Profile>,
    var onItemClick: (String) -> Unit
) :
    RecyclerView.Adapter<ProfileViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProfileViewHolder {

        val view = LayoutInflater.from(mContext).inflate(R.layout.profile_item, parent, false)
        return ProfileViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProfileViewHolder, position: Int) {
        holder.ivProfileIcon.setImageResource(profileList[position].img)
        holder.tvProfileInfo.text = profileList[position].description
        holder.clMain.setOnClickListener() {
            onItemClick.invoke(profileList[position].action ?: "")

        }
    }

    override fun getItemCount(): Int {
        return profileList.size
    }
}

class ProfileViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    val ivProfileIcon = itemView.findViewById<AppCompatImageView>(R.id.ivProfileIcon)
    val tvProfileInfo = itemView.findViewById<AppCompatTextView>(R.id.tvProfileInfo)
    val clMain = itemView.findViewById<ConstraintLayout>(R.id.clMain)
}