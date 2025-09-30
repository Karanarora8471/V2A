package com.v2ademo.view.userfragment

import android.app.Dialog
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.Toast
import androidx.core.graphics.drawable.toDrawable
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.v2ademo.databinding.DialogEditEnquiryBinding
import com.v2ademo.databinding.DialogEnquiryBinding
import com.v2ademo.databinding.DialogPopupDeleteEnquiryBinding
import com.v2ademo.databinding.FragmentMyEnquiryBinding
import com.v2ademo.view.activity.UserActivity
import com.v2ademo.view.useradapter.MyEnquiryAdapter
import com.v2ademo.viewModel.AuthViewModel

class MyEnquiryFragment : Fragment() {
    private var binding: FragmentMyEnquiryBinding? = null
    private var myEnquiryAdapter: MyEnquiryAdapter? = null
    private var myEnquiryList: ArrayList<com.v2ademo.models.model.MyEnquiry> = arrayListOf()
    private lateinit var dialog: Dialog
    private var enquiryViewModel:AuthViewModel?=null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentMyEnquiryBinding.inflate(layoutInflater)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        (activity as UserActivity).setBottomBarVisibility(false)
        enquiryViewModel=ViewModelProvider(this)[AuthViewModel::class.java]
        clickListener()
        callEnquiryApi()
        apiObserver()
        myEnquiryList.add(
            com.v2ademo.models.model.MyEnquiry(
                "Jp Nagar - 78 Opp Sindhoor Conventional",
                "I am looking for a smartphone with a fast and efficient processor \n" +
                        "for smooth performance and at least [Specify GB] of RAM to \n" +
                        "handle multitasking seamlessly. A long-lasting battery with fast charging support is essential for uninterrupted usage.",
                "31-03-2025",
                " Pending"
            )
        )
        myEnquiryList.add(
            com.v2ademo.models.model.MyEnquiry(
                "Jp Nagar - 78 Opp Sindhoor Conventional",
                "I am looking for a smartphone with a fast and efficient processor \n" +
                        "for smooth performance and at least [Specify GB] of RAM to \n" +
                        "handle multitasking seamlessly. A long-lasting battery with fast charging support is essential for uninterrupted usage.",
                "31-03-2025",
                " Admin Rejected"
            )
        )
        myEnquiryList.add(
            com.v2ademo.models.model.MyEnquiry(
                "Jp Nagar - 78 Opp Sindhoor Conventional",
                "I am looking for a smartphone with a fast and efficient processor \n" +
                        "for smooth performance and at least [Specify GB] of RAM to \n" +
                        "handle multitasking seamlessly. A long-lasting battery with fast charging support is essential for uninterrupted usage.",
                "31-03-2025",
                " Live "
            )
        )
        myEnquiryList.add(
            com.v2ademo.models.model.MyEnquiry(
                "Jp Nagar - 78 Opp Sindhoor Conventional",
                "I am looking for a smartphone with a fast and efficient processor \n" +
                        "for smooth performance and at least [Specify GB] of RAM to \n" +
                        "handle multitasking seamlessly. A long-lasting battery with fast charging support is essential for uninterrupted usage.",
                "31-03-2025",
                " Admin Rejected"
            )
        )
        setAdapter()
    }
    private fun clickListener(){
        binding?.ivBack?.setOnClickListener() {
            activity?.onBackPressed()
        }
        binding?.ivAdd?.setOnClickListener() {
            showAddEnquiryDialog()
        }
    }
    private fun apiObserver(){
        enquiryViewModel?.enquiryData?.observe(viewLifecycleOwner) { result ->
            Log.e("EnquiryInformation", result.body().toString())
            if (result.isSuccessful) {
                val response = result.body()
                response?.let { responseInternal ->
                    try {
//                        val responseData =
//                            Gson().fromJson(
//                                responseInternal,
//                                ProfileInformationResponse::class.java
//
//                            )


                    } catch (e: Exception) {
                        print(e.message)
                    }

                }
            } else {
                val errorResponse = "Error"
                Log.e("EnquiryInformation", errorResponse)
            }
        }
    }
    private fun callEnquiryApi() {
        val params = HashMap<String, Any>()
        params["page"] = 0
        params["size"] = 10
        params["enquiryType"] = "All"
        enquiryViewModel?.loadEnquiryData(params)
    }


    private fun setAdapter() {
        myEnquiryAdapter =
            MyEnquiryAdapter(requireContext(), myEnquiryList, onDeleteClick = { position ->
                showDialogDeleteEnquiry(position)
            }, onEditClick = { position ->
                showDialogEditEnquiry(position)
            }
            )
        binding?.rvMyEnquiry?.adapter = myEnquiryAdapter

    }

    private fun showAddEnquiryDialog() {
        val dialogBinding = DialogEnquiryBinding.inflate(layoutInflater)
        dialog = Dialog(requireActivity())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setContentView(dialogBinding.root)
        dialog.window!!.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())


        //dialog.setContentView(dialogMainBinding.getRoot())

        dialogBinding.dialogCross.setOnClickListener {
            dialog.dismiss()
            (activity as UserActivity).replaceFragment(MyEnquiryFragment(), true)

        }
        dialogBinding.dialogSubmitButton.setOnClickListener {
            dialog.dismiss()
            Toast.makeText(requireContext(), "Enquiry Added Successfully", Toast.LENGTH_SHORT)
                .show()
            (activity as UserActivity).replaceFragment(MyEnquiryFragment(), true)
        }

        dialog.show()
    }

    private fun showDialogEditEnquiry(position: Int) {
        val dialogBinding = DialogEditEnquiryBinding.inflate(layoutInflater)

        dialog = Dialog(requireActivity())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setContentView(dialogBinding.root)
        dialog.window!!.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())


        //dialog.setContentView(dialogMainBinding.getRoot())
        dialogBinding.dialogCross.setOnClickListener {
            dialog.dismiss()
        }

        dialogBinding.dialogSaveButton.setOnClickListener() {


            dialog.dismiss()
            // (activity as MainActivity).replaceFragment(MyEnquiryFragment(),true)

        }


        dialog.show()

    }

    private fun showDialogDeleteEnquiry(position: Int) {
        val dialogBinding = DialogPopupDeleteEnquiryBinding.inflate(layoutInflater)

        dialog = Dialog(requireActivity())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setContentView(dialogBinding.root)
        dialog.window!!.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())


        //dialog.setContentView(dialogMainBinding.getRoot())
        dialogBinding.dialogCross.setOnClickListener {
            dialog.dismiss()
        }

        dialogBinding.dialogYesButton.setOnClickListener() {

            myEnquiryList.removeAt(position)
            myEnquiryAdapter?.notifyDataSetChanged()
            dialog.dismiss()

        }
        dialogBinding.dialogNoButton.setOnClickListener() {

            dialog.dismiss()
            //( activity as MainActivity).replaceFragment(MyEnquiryFragment(),true)

        }


        dialog.show()

    }


}