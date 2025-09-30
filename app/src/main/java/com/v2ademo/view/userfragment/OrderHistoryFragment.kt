package com.v2ademo.view.userfragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.app.v2a.MarketPlace
import com.v2ademo.R
import com.v2ademo.databinding.FragmentOrderHistoryBinding
import com.v2ademo.models.model.Order
import com.v2ademo.view.activity.UserActivity
import com.v2ademo.view.useradapter.MarketPlaceAdapter


class OrderHistoryFragment : Fragment() {
    private var binding:FragmentOrderHistoryBinding?=null
    private val orderHistoryList = ArrayList<MarketPlace>()
    private lateinit var adapter: MarketPlaceAdapter
    private val orderList = arrayListOf<Order>()


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding=FragmentOrderHistoryBinding.inflate(layoutInflater)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        (activity as UserActivity).setBottomBarVisibility(false)

        binding?.ivBack?.setOnClickListener{
            activity?.onBackPressedDispatcher?.onBackPressed()
        }
        setAdapter()
        orderHistoryList.clear()
        orderHistoryList.add(
            MarketPlace(
                R.drawable.sofa_icon,
                "Galaxy A06 5G \n" +
                        "(6 GB Memory)",
                "Solid wood, may or may not be shaped to contours. Set height, 18 inches.", "₹ 35,200"
            )
        )
        orderHistoryList.add(
            MarketPlace(
                R.drawable.sofa_icon,
                "Galaxy A06 5G \n" +
                        "(6 GB Memory)",
                "Solid wood, may or may not be shaped to contours. Set height, 18 inches.", "₹ 35,200"
            )
        )
        orderHistoryList.add(
            MarketPlace(
                R.drawable.sofa_icon,
                "Galaxy A06 5G \n" +
                        "(6 GB Memory)",
                "Solid wood, may or may not be shaped to contours. Set height, 18 inches.", "₹ 35,200"
            )
        )
        orderHistoryList.add(
            MarketPlace(
                R.drawable.sofa_icon,
                "Galaxy A06 5G \n" +
                        "(6 GB Memory)",
                "Solid wood, may or may not be shaped to contours. Set height, 18 inches.", "₹ 35,200"
            )
        )
        orderHistoryList.add(
            MarketPlace(
                R.drawable.sofa_icon,
                "Galaxy A06 5G \n" +
                        "(6 GB Memory)",
                "Solid wood, may or may not be shaped to contours. Set height, 18 inches.", "₹ 35,200"
            )
        )





    }
    fun setAdapter() {
        adapter = MarketPlaceAdapter(requireContext(), orderList, onSelectItem = {
            Toast.makeText(requireContext(),"OrderHistory Clicked", Toast.LENGTH_SHORT).show()

    })
        binding?.rvOrderHistory?.adapter = adapter
    }


}