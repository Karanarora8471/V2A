package com.v2ademo.view.validatorFragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.v2ademo.R
import com.v2ademo.databinding.FragmentBottomSheetDialogBinding
import com.v2ademo.databinding.FragmentMyProductFilterSheetBinding


class MyProductFilterSheet : BottomSheetDialogFragment() {
   private var binding:FragmentMyProductFilterSheetBinding?=null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentMyProductFilterSheetBinding.inflate(layoutInflater)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        clickListener()

    }

    private fun clickListener() {
        binding?.btnCompleted?.setOnClickListener {
            binding?.btnCompleted?.isSelected = !binding?.btnCompleted?.isSelected!!
        }
        binding?.dialogAllButton?.isSelected = true

        binding?.dialogAllButton?.setOnClickListener {

            binding?.dialogAllButton?.isSelected = !binding?.dialogAllButton?.isSelected!!
        }
        binding?.btnNotCompleted?.setOnClickListener {
            binding?.btnNotCompleted?.isSelected = !binding?.btnNotCompleted?.isSelected!!
        }
        binding?.btnApply?.setOnClickListener {
            dismiss()
        }
        binding?.btnCancel?.setOnClickListener {
            dismiss()
        }
    }


}