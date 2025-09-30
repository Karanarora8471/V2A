package com.v2ademo.view.userfragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.v2ademo.R
import com.v2ademo.databinding.FragmentBidderFragmnetBinding
import com.v2ademo.view.useradapter.BidderAdapter


class BidderFragment : Fragment() {
   private var binding:FragmentBidderFragmnetBinding? =null
    private var bidderList:ArrayList<com.v2ademo.models.model.OwnerData> = arrayListOf()
   private var bidderAdapter: BidderAdapter?=null
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding =FragmentBidderFragmnetBinding.inflate(layoutInflater)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        bidderList.clear()
        bidderList.add(
            com.v2ademo.models.model.OwnerData(
                R.drawable.profile_img,
                "Madeleine",
                " ",
                "₹ 30,200"
            )
        )
        bidderList.add(
            com.v2ademo.models.model.OwnerData(
                R.drawable.profile_img,
                "Madeleine",
                " ",
                "₹ 30,200"
            )
        )
        bidderList.add(
            com.v2ademo.models.model.OwnerData(
                R.drawable.profile_img,
                "Madeleine",
                " ",
                "₹ 30,200"
            )
        )
        bidderList.add(
            com.v2ademo.models.model.OwnerData(
                R.drawable.profile_img,
                "Madeleine",
                " ",
                "₹ 30,200"
            )
        )
        bidderList.add(
            com.v2ademo.models.model.OwnerData(
                R.drawable.profile_img,
                "Madeleine",
                " ",
                "₹ 30,200"
            )
        )

        setBidderAdapter()
        binding?.ivBack?.setOnClickListener{
            activity?.onBackPressedDispatcher?.onBackPressed()
        }
    }
    private fun setBidderAdapter() {
        bidderAdapter = BidderAdapter(requireContext(), bidderList)
        binding?.rvOwnerHistory?.adapter = bidderAdapter
    }


}