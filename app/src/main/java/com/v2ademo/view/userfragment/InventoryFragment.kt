package com.v2ademo.view.userfragment

import android.app.Dialog
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import androidx.core.graphics.drawable.toDrawable
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.google.gson.Gson
import com.v2ademo.databinding.DialogInventoryBinding
import com.v2ademo.databinding.FragmentInventoryBinding
import com.v2ademo.models.model.Order
import com.v2ademo.models.utils.SharedPrefManager
import com.v2ademo.view.activity.UserActivity
import com.v2ademo.viewModel.AuthViewModel
import setPaginationListener


class InventoryFragment : Fragment() {
    private var binding: FragmentInventoryBinding? = null
    private var inventoryAdapterOne: com.v2ademo.view.useradapter.InventoryAdapterOne? = null
    private var inventoryViewModel: AuthViewModel? = null
    private var inventorList= arrayListOf<Order>()
    private  var dialog: Dialog?=null
    private var totalPages = 0
    private var currentPage = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentInventoryBinding.inflate(layoutInflater)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        (activity as UserActivity).setBottomBarVisibility(false)
        inventoryViewModel = ViewModelProvider(requireActivity())[AuthViewModel::class.java]
       clickListener()
        setAdapter()
        apiObserver()
    }

    private fun clickListener() {
        binding?.ivBack?.setOnClickListener() {
            (activity as UserActivity).onBackPressedDispatcher.onBackPressed()
        }
    }
    private fun apiObserver() {
        inventoryViewModel?.inventoryData?.observe(viewLifecycleOwner) { result ->
            if (result.isSuccessful) {
                val response = result.body()
                Log.e("InventoryApi", response.toString())

                response?.let { responseInternal ->

                    try {

                        val responseData =
                            Gson().fromJson(
                                responseInternal,
                                com.v2ademo.models.model.MarketPlaceResponse::class.java
                            )
                        totalPages = responseData.data.totalPages
                        if (currentPage == 0) {
                            inventorList.clear()
                        }

                        inventorList.addAll(responseData.data.orders)
                        inventoryAdapterOne?.notifyDataSetChanged()

                    } catch (e: Exception) {
                        print(e.message)
                    }
                }
            } else {
                val errorResponse = "Error"
                Log.e("InventoryApi", errorResponse)
            }
        }
    }

    private fun setAdapter() {
        inventoryAdapterOne = com.v2ademo.view.useradapter.InventoryAdapterOne(
            requireContext(),
            inventorList,
            onDeleteClick = { position ->
                showResetPasswordDialog(position)

            },
            onEditClick = { position ->
                val fragment = com.v2ademo.view.userfragment.AddProductFragment()
                val bundle = Bundle()
                bundle.putBoolean("isEdit", true)
                bundle.putString("id",inventorList[position]._id)
                fragment.arguments = bundle

                (activity as UserActivity).replaceFragment(fragment, true)


            }, onSelectItem = {
                    position->
                val selectedOrder = inventorList[position]
                val selectedOrderId = selectedOrder._id

                SharedPrefManager.saveOrderId(selectedOrderId)

                (activity as UserActivity).replaceFragment(InventoryDetailFragment(),true)
            }
        )

        binding?.rvInventoryOne?.adapter = inventoryAdapterOne
        binding?.rvInventoryOne?.setPaginationListener(
            totalItems = { totalPages },
            loadedItems = { currentPage },
            onPaginate = {
                currentPage++
                callInventoryApi(currentPage)
            }
        )
    }
    private fun callInventoryApi(page: Int) {
        val params = HashMap<String, Any>()
        params["page"] = page
        params["size"] = 10
        params["latitude"] = com.v2ademo.models.utils.SharedPrefManager.getSaveLatitude().toString()
        params["longitude"] =
            com.v2ademo.models.utils.SharedPrefManager.getSaveLongitude().toString()
        params["productType"] = "Myproducts"
        inventoryViewModel?.loadInventoryDetail(params)
    }

    private fun showResetPasswordDialog(position: Int) {
        val dialogBinding = DialogInventoryBinding.inflate(layoutInflater)

        dialog = Dialog(requireActivity())
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setCancelable(false)
        dialog?.setContentView(dialogBinding.root)
        dialog?.window!!.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())

        dialogBinding.dialogCross.setOnClickListener {
            dialog?.dismiss()
        }

        dialogBinding.dialogOkButton.setOnClickListener() {
            inventorList.removeAt(position)
            inventoryAdapterOne?.notifyDataSetChanged()
            dialog?.dismiss()
        }

        dialog?.show()

    }


}
