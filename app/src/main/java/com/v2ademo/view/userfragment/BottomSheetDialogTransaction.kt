package com.v2ademo.view.userfragment

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.v2ademo.databinding.FragmentBottomSheetDialogTransactionBinding
import java.util.Calendar

class BottomSheetDialogTransaction : BottomSheetDialogFragment() {
    private var binding: FragmentBottomSheetDialogTransactionBinding? = null


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentBottomSheetDialogTransactionBinding.inflate(layoutInflater)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val c = Calendar.getInstance()
        val year = c.get(Calendar.YEAR)
        val month = c.get(Calendar.MONTH)
        val day = c.get(Calendar.DAY_OF_MONTH)
        binding?.edtDateFrom?.setOnClickListener {

            val datePickerDialog = DatePickerDialog(
                requireContext(),
                { view, year, monthOfYear, dayOfMonth ->
                    val dateFrom = (dayOfMonth.toString() + "-" + (monthOfYear + 1) + "-" + year)
                    binding?.edtDateFrom?.setText(dateFrom)
                },
                year,
                month,
                day
            )

            datePickerDialog.show()
        }
        binding?.edtDateTo?.setOnClickListener {

            val datePickerDialog = DatePickerDialog(
                requireContext(),
                { view, year, monthOfYear, dayOfMonth ->
                    val dateTo = (dayOfMonth.toString() + "-" + (monthOfYear + 1) + "-" + year)
                    binding?.edtDateTo?.setText(dateTo)
                },
                year,
                month,
                day
            )
            datePickerDialog.show()
        }


        binding?.dialogReceivedButton?.setOnClickListener {
            binding?.dialogReceivedButton?.isSelected = !binding?.dialogReceivedButton?.isSelected!!
        }
        binding?.dialogAllButton?.isSelected = true

        binding?.dialogAllButton?.setOnClickListener {

            binding?.dialogAllButton?.isSelected = !binding?.dialogAllButton?.isSelected!!
        }
        binding?.dialogFailedButton?.setOnClickListener {
            binding?.dialogFailedButton?.isSelected = !binding?.dialogFailedButton?.isSelected!!
        }
        binding?.btnApply?.setOnClickListener {
            dismiss()
        }
        binding?.btnCancel?.setOnClickListener {
            dismiss()
        }


    }

}