package com.v2ademo.view.useradapter

import android.content.ContentUris
import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.ContactsContract
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioButton
import androidx.appcompat.widget.AppCompatImageView
import androidx.appcompat.widget.AppCompatTextView
import androidx.recyclerview.widget.RecyclerView
import com.v2ademo.R
import com.v2ademo.models.model.ValidatorData
import de.hdodenhof.circleimageview.CircleImageView

class ContactAdapter(
    private val mContext: Context,
    private val contactList: List<ValidatorData>,private var onItemSelect:(Int)->Unit
) : RecyclerView.Adapter<ContactViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContactViewHolder {
        val view = LayoutInflater.from(mContext).inflate(R.layout.contact_item, parent, false)
        return ContactViewHolder(view)
    }
    private var selectedIndex = -1
    override fun getItemCount(): Int {
        return contactList.size
    }

    override fun onBindViewHolder(holder: ContactViewHolder, position: Int) {
        val item = contactList[position]


        val contactUri = getContactUriByPhone(item.phone)
        val inputStream = contactUri?.let {
            ContactsContract.Contacts.openContactPhotoInputStream(mContext.contentResolver, it)
        }

        if (inputStream != null) {
            val bitmap = BitmapFactory.decodeStream(inputStream)
            holder.ivProfileImg.setImageBitmap(bitmap)
        } else {
            holder.ivProfileImg.setImageResource(R.drawable.amanda_icon)
        }

        holder.tvContactName.text = item.name
        holder.tvContactNumber.text = item.phone
        holder.radio.isChecked = (selectedIndex == position)

        holder.radio.setOnClickListener {
            selectedIndex = position
            notifyDataSetChanged()
            onItemSelect.invoke(position)
        }
    }
    private fun getContactUriByPhone(phoneNumber: String): Uri? {
        val uri = Uri.withAppendedPath(
            ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
            Uri.encode(phoneNumber)
        )
        val cursor = mContext.contentResolver.query(
            uri,
            arrayOf(ContactsContract.PhoneLookup._ID),
            null,
            null,
            null
        )

        cursor?.use {
            if (it.moveToFirst()) {
                val idIndex = it.getColumnIndex(ContactsContract.PhoneLookup._ID)
                val contactId = it.getLong(idIndex)
                return ContentUris.withAppendedId(
                    ContactsContract.Contacts.CONTENT_URI,
                    contactId
                )
            }
        }

        return null
    }

}
class ContactViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    val ivProfileImg: CircleImageView = itemView.findViewById(R.id.ivProfileIcon)
    val ivVipImg: AppCompatImageView = itemView.findViewById(R.id.ivVip)
    val tvContactName: AppCompatTextView = itemView.findViewById(R.id.tvContactName)
    val tvContactNumber: AppCompatTextView = itemView.findViewById(R.id.tvContactNumber)
    val radio: RadioButton = itemView.findViewById(R.id.btnRadio)
}