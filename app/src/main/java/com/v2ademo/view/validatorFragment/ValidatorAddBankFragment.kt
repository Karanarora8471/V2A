package com.v2ademo.view.validatorFragment

import android.app.Dialog
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.core.graphics.drawable.toDrawable
import androidx.lifecycle.ViewModelProvider
import com.google.gson.Gson
import com.v2ademo.R
import com.v2ademo.databinding.DialogBankAddedBinding
import com.v2ademo.databinding.FragmentAddBankBinding
import com.v2ademo.databinding.FragmentValidatorAddBankBinding
import com.v2ademo.models.model.AddBankResponse
import com.v2ademo.view.activity.UserActivity
import com.v2ademo.view.activity.ValidatorActivity
import com.v2ademo.view.userfragment.BankDetailFragment
import com.v2ademo.viewModel.AuthViewModel
import com.v2ademo.viewModel.ValidatorViewModel


class ValidatorAddBankFragment : Fragment() {
    private var binding: FragmentValidatorAddBankBinding?=null
    val bankList = arrayOf("Hdfc Bank ", "Pnb Bank", "Sbi Bank")
    private var addBankViewModel: ValidatorViewModel?=null
    private lateinit var dialog: Dialog
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding =FragmentValidatorAddBankBinding.inflate(layoutInflater)
        return binding?.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        (activity as ValidatorActivity).setBottomBarVisibility(false)
        addBankViewModel= ViewModelProvider(this)[ValidatorViewModel::class.java]

        val adapter =
            ArrayAdapter(requireContext(), R.layout.item_simple_layout, bankList)

        binding?.edtBankCategory?.setAdapter(adapter)
        // Optional: Show dropdown immediately when clicked
        binding?.edtBankCategory?.threshold = 0
        val icon = binding?.imgDropdownIcon
        val dropdown = binding?.edtBankCategory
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
        clickListener()
        apiObserver()
    }
    private fun showAddBankDialog() {
        val dialogBinding = DialogBankAddedBinding.inflate(layoutInflater)

        dialog = Dialog(requireActivity())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setContentView(dialogBinding.root)
        dialog.window!!.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())


        //dialog.setContentView(dialogMainBinding.getRoot())
        dialogBinding.dialogCross.setOnClickListener {
            dialog.dismiss()
        }

        dialogBinding.dialogOkButton.setOnClickListener() {


            dialog.dismiss()
           (activity as ValidatorActivity).replaceFragment(ValidatorViewDetailFragment(0.0,"null"),false)
        }


        dialog.show()

    }
    private fun apiObserver() {
        addBankViewModel?.validatorAddBankData?.observe(viewLifecycleOwner) { result ->
            Log.e("AddBank_Detail", result.errorBody().toString())
            if(result.isSuccessful){
                val response=result.body()
                Log.e("AddBank_Detail", response.toString())
                response.let{responseInternal->
                    try {

                        val responseData =
                            Gson().fromJson(responseInternal, AddBankResponse::class.java)

//                        val message=responseData.message
//                        Toast.makeText(requireContext(),message, Toast.LENGTH_SHORT).show()


                    } catch (e: Exception) {
                        print(e.message)
                    }
                }
                showAddBankDialog()
            }
            else{
                val errorResponse = "Error"
                Log.e("AddBank_Detail", errorResponse)

            }

        }
    }
    private fun clickListener() {
        binding?.ivBack?.setOnClickListener{
            activity?.onBackPressedDispatcher?.onBackPressed()
        }
        binding?.btnSubmit?.setOnClickListener{
            val name=binding?.edtBeneficiaryName?.text.toString().trim()
            val ifscCode=binding?.edtEnterIfsc?.text.toString()
            val accountNumber=binding?.edtBeneficiaryAccount?.text.toString()
            val addBankData =HashMap<String,Any>().apply{
                put("name",name)
                put("ifscCode",ifscCode)
                put("accountNumber",accountNumber)

            }

            addBankViewModel?.loadValidatorAddBankData(addBankData)


        }
    }


}