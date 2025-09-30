package com.v2ademo.view.userfragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.v2ademo.R

import com.v2ademo.databinding.FragmentMyBidBinding
import com.v2ademo.view.activity.UserActivity
import com.v2ademo.view.useradapter.BidAdapter


class MyBidFragment : Fragment() {
    private var binding: FragmentMyBidBinding? = null
    private var bidList: ArrayList<com.v2ademo.models.model.Inventory> = arrayListOf()
    private var bidAdapter: BidAdapter? = null
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding = FragmentMyBidBinding.inflate(layoutInflater)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        (activity as UserActivity).setBottomBarVisibility(false)
        bidList.clear()
        bidList.add(
            com.v2ademo.models.model.Inventory(
                R.drawable.mobile_icon, "Galaxy A06 5G \n" +
                        "(6 GB Memory)", "₹ 35,200", "Bid In Progress"
            )
        )
        bidList.add(
            com.v2ademo.models.model.Inventory(
                R.drawable.mobile_icon, "Galaxy A06 5G \n" +
                        "(6 GB Memory)", "₹ 35,200", "Bid In Progress"
            )
        )
        bidList.add(
            com.v2ademo.models.model.Inventory(
                R.drawable.mobile_icon, "Galaxy A06 5G \n" +
                        "(6 GB Memory)", "₹ 35,200", "Bid In Progress"
            )
        )
        bidList.add(
            com.v2ademo.models.model.Inventory(
                R.drawable.mobile_icon, "Galaxy A06 5G \n" +
                        "(6 GB Memory)", "₹ 35,200", "Bid In Progress"
            )
        )
        setBidAdapter()
        binding?.ivBack?.setOnClickListener{
            activity?.onBackPressedDispatcher?.onBackPressed()

        }
    }

    private fun setBidAdapter() {
        bidAdapter = BidAdapter(requireContext(), bidList)
        binding?.rvBidRecycler?.adapter = bidAdapter

    }
}