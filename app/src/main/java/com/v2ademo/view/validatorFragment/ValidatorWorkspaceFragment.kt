package com.v2ademo.view.validatorFragment

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import com.google.gson.Gson
import com.v2ademo.R
import com.v2ademo.databinding.FragmentValidatorWorkspaceBinding
import com.v2ademo.models.model.ValidatorWorkspaceOrder
import com.v2ademo.models.model.ValidatorWorkspaceResponse
import com.v2ademo.models.utils.Constants.VALIDATION_PROGRESS
import com.v2ademo.view.activity.ValidatorActivity
import com.v2ademo.view.validatoradapter.ValidatorWorkspaceAdapter
import com.v2ademo.viewModel.ValidatorViewModel


class ValidatorWorkspaceFragment : Fragment() {
    private var binding: FragmentValidatorWorkspaceBinding?=null
    private var validatorWorkspaceAdapter:ValidatorWorkspaceAdapter?=null

    private var validatorWorkspaceViewModel: ValidatorViewModel? = null
    private var mainList: MutableList<ValidatorWorkspaceOrder> = mutableListOf()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding=FragmentValidatorWorkspaceBinding.inflate(layoutInflater)
        return binding?.root
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        (activity as ValidatorActivity).setBottomBarVisibility(false)
        validatorWorkspaceViewModel = ViewModelProvider(this)[ValidatorViewModel::class.java]
        buttonUiUpdation()
        clickListener()
        validatorWorkspaceApi(VALIDATION_PROGRESS)
        apiObserver()
    }
    private fun buttonUiUpdation(){
        val selectedBackground=R.drawable.dr_btn_login
        val defaultBackground=R.drawable.dr_normal
        val selectedTextColor = ContextCompat.getColor(requireContext(), R.color.white)
        val defaultTextColor = ContextCompat.getColor(requireContext(), R.color.subheading_color)
        val buttons = listOf(binding?.btnOngoing, binding?.btnPast)
        buttons.forEach{ button ->
            button?.setOnClickListener{
                buttons.forEach {
                    it?.background = ContextCompat.getDrawable(requireContext(), defaultBackground)
                    it?.setTextColor(defaultTextColor)
                }
                button.background = ContextCompat.getDrawable(requireContext(), selectedBackground)
                button.setTextColor(selectedTextColor)

                when (button.id) {
                    R.id.btnOngoing -> {
                        validatorWorkspaceApi(VALIDATION_PROGRESS)
                    }
                    R.id.btnPast -> {
                        validatorWorkspaceApi("")

                    }
                }

            }
        }
    }
        private fun apiObserver() {
            validatorWorkspaceViewModel?.validatorWorkspaceData?.observe(viewLifecycleOwner) { result ->
                Log.e("validatorWorkspaceApi", result.toString())
                if (result.isSuccessful) {
                    val response = result.body()

                    response?.let { responseInternal ->
                        try {
                            val responseData =
                                Gson().fromJson(responseInternal, ValidatorWorkspaceResponse::class.java)
                            mainList.clear()
                            mainList.addAll(responseData.data.orders)
                            setAdapter()


                        } catch (e: Exception) {
                            print(e.message)
                        }
                    }

                } else {
                   val error="Error"
                    Log.e("validatorWorkspaceApi", error.toString())
                }
            }
        }

    private fun validatorWorkspaceApi(status:String) {
        val params=HashMap<String,Any>()
        params["page"]=0
        params["size"]=10
        if (status.isNotEmpty()){
            params["status"]=status

        }
        validatorWorkspaceViewModel?.loadValidatorWorkspaceData(params)
    }
    private fun setAdapter() {
        validatorWorkspaceAdapter = ValidatorWorkspaceAdapter(requireContext(), mainList)
        binding?.rvValidatorWorkspace?.adapter = validatorWorkspaceAdapter
    }
    private fun clickListener() {
        binding?.ivBack?.setOnClickListener{
            activity?.onBackPressedDispatcher?.onBackPressed()
        }
        binding?.ivFilterIcon?.setOnClickListener{
            val bottomSheet = MyProductFilterSheet()
            bottomSheet.show(parentFragmentManager, "ModalBottomSheet")
        }
    }
}