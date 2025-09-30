package com.v2ademo.view.validatoradapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.v2ademo.R
import com.v2ademo.databinding.ItemValidatorPastWorkspaceBinding
import com.v2ademo.models.model.ValidatorWorkspaceOrder
import com.v2ademo.models.utils.ApiConstants
import com.v2ademo.models.utils.Constants.VALIDATION_PROGRESS

class ValidatorWorkspaceAdapter(
    private var mContext: Context,
    private var validatorList: List<ValidatorWorkspaceOrder>?,
) : RecyclerView.Adapter<ValidatorWorkspaceViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ValidatorWorkspaceViewHolder {
        val view =
            ItemValidatorPastWorkspaceBinding.inflate(LayoutInflater.from(mContext), parent, false)
        return ValidatorWorkspaceViewHolder(view)
    }

    override fun getItemCount(): Int {
        return validatorList?.size ?:  0
    }

    override fun onBindViewHolder(holder: ValidatorWorkspaceViewHolder, position: Int) {
        val item = validatorList?.get(position)?.order?.product
        val status = validatorList?.get(position)?.order?.status

        if (status == VALIDATION_PROGRESS) {
            holder.binding.tvViewDetails.visibility = View.VISIBLE
            holder.binding.tvProductStatus.visibility = View.GONE
            holder.binding.tvProductMeets.visibility = View.GONE
        } else {
            holder.binding.tvViewDetails.visibility = View.GONE
            holder.binding.tvProductStatus.visibility = View.VISIBLE
            holder.binding.tvProductMeets.visibility = View.VISIBLE
        }
        holder.binding.apply {
            tvProductName.text = item?.name
            tvProductPrice.text =
                String.format(mContext.getString(R.string.text_Price), item?.price.toString())
            tvProductStatus.text =
                String.format(mContext.getString(R.string.text_Status), status)
        }
        if (item?.images?.isNotEmpty() == true){
            Glide.with(mContext)
                .load("${ApiConstants.IMAGE_BASE_URL}${item.images.get(0)}")
                .error(R.drawable.laptop_img)
                .into(holder.binding.ivProductImage)
        }

    }
}

class ValidatorWorkspaceViewHolder(val binding: ItemValidatorPastWorkspaceBinding) :
    RecyclerView.ViewHolder(binding.root)