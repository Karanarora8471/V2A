package com.v2ademo.view.userfragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.SeekBar
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.v2ademo.databinding.FragmentBottomSheetDialogBinding


class BottomSheetDialog : BottomSheetDialogFragment() {
   private var binding :FragmentBottomSheetDialogBinding? = null
    val productCategoryList = arrayOf("Car Transport", "Bus Transport", "Bike Transport", "Train Transport")

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding =FragmentBottomSheetDialogBinding.inflate(layoutInflater)
        return binding?.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        // dropdown Menu List
        val adapter =
            ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, productCategoryList)

        binding?.edtProductCategory?.setAdapter(adapter)

        binding?.edtProductCategory?.threshold = 0
        val icon = binding?.imgDropdownIcon
        val dropdown = binding?.edtProductCategory
        dropdown?.setOnClickListener {
            dropdown.showDropDown()
            icon?.animate()?.rotation(180f)?.setDuration(200)?.start()
        }

        dropdown?.setOnDismissListener {
            icon?.animate()?.rotation(0f)?.setDuration(200)?.start()
        }

        dropdown?.setOnItemClickListener { _, _, _, _ ->
            icon?.animate()?.rotation(0f)?.setDuration(200)?.start()
        }
        //sekkbar code
                binding?.seekbar?.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                        binding?.tvTrickleIndicator?.text = "$progress "

                        seekBar.post {
                            val seekBarWidth = seekBar.width - seekBar.paddingLeft - seekBar.paddingRight
                            val progressRatio = progress.toFloat() / seekBar.max
                            val thumbPosX = seekBar.paddingLeft + (seekBarWidth * progressRatio).toInt()
                            val indicatorWidth = binding?.tvTrickleIndicator?.width
                            if (indicatorWidth != null) {
                                binding?.tvTrickleIndicator?.translationX = thumbPosX - indicatorWidth / 2f
                            }
                        }
                    }

                    override fun onStartTrackingTouch(seekBar: SeekBar) {}
                    override fun onStopTrackingTouch(seekBar: SeekBar) {}
                })



//        binding?.option1?.setOnClickListener {
//            Toast.makeText(requireContext(), "Option 1 clicked", Toast.LENGTH_SHORT).show()
//            dismiss() // close the bottom sheet
//        }
//
//        binding?.option2?.setOnClickListener {
//            Toast.makeText(requireContext(), "Option 2 clicked", Toast.LENGTH_SHORT).show()
//            dismiss()
//        }
    }


}