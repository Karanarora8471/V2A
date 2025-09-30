package com.v2ademo.models.utils

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.Window
import androidx.core.graphics.drawable.toDrawable
import com.v2ademo.databinding.DialogKycVerificationBinding

object CustomDialog{
    fun showCustomKycDialog(context: Context,
                            title: String,
                            message: String,
                            onConfirm: (() -> Unit)? = null,
                            onDismiss: (() -> Unit)? = null) {
        val dialogBinding = DialogKycVerificationBinding.inflate(LayoutInflater.from(context))
        val dialog = Dialog(context)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setContentView(dialogBinding.root)
        dialog.window!!.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())

        dialogBinding.tvTitle.text = title
        dialogBinding.tvMessage.text = message
        dialogBinding.dialogCross.setOnClickListener {
            dialog.dismiss()
            onDismiss?.invoke()
        }


        dialogBinding.dialogOkButton.setOnClickListener {
            dialog.dismiss()
            onConfirm?.invoke()
        }
        dialog.show()

    }
}

