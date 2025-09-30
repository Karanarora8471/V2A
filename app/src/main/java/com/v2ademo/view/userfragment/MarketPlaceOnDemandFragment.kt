package com.v2ademo.view.userfragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup

import com.v2ademo.databinding.FragmentMarketPlaceOnDemandBinding
import com.v2ademo.view.activity.UserActivity
import com.v2ademo.view.useradapter.MarketPlaceRequestAdapter

class MarketPlaceOnDemandFragment : Fragment() {
    private var binding:FragmentMarketPlaceOnDemandBinding?=null
    private var marketPlaceRequestAdapter: MarketPlaceRequestAdapter?=null
private var marketPlaceRequestList:ArrayList<com.v2ademo.models.model.MarketPlaceRequest> = arrayListOf()
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding = FragmentMarketPlaceOnDemandBinding.inflate(layoutInflater)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        (activity as UserActivity).setBottomBarVisibility(false)
        binding?.ivBack?.setOnClickListener(){
            activity?.onBackPressed()
        }

        marketPlaceRequestList.add(
            com.v2ademo.models.model.MarketPlaceRequest(
                "Jp Nagar - 78 Opp Sindhoor Conventional",
                "I am looking for a smartphone with a fast and efficient processor for smooth performance and at least [Specify GB] of RAM to handle multitasking seamlessly. A long-lasting battery with fast charging support is essential for uninterrupted usage.",
                "31-03-2025"
            )
        )
        marketPlaceRequestList.add(
            com.v2ademo.models.model.MarketPlaceRequest(
                "Jp Nagar - 78 Opp Sindhoor Conventional",
                "I am looking for a smartphone with a fast and efficient processor for smooth performance and at least [Specify GB] of RAM to handle multitasking seamlessly. A long-lasting battery with fast charging support is essential for uninterrupted usage.",
                "31-03-2025"
            )
        )
        marketPlaceRequestList.add(
            com.v2ademo.models.model.MarketPlaceRequest(
                "Jp Nagar - 78 Opp Sindhoor Conventional",
                "I am looking for a smartphone with a fast and efficient processor for smooth performance and at least [Specify GB] of RAM to handle multitasking seamlessly. A long-lasting battery with fast charging support is essential for uninterrupted usage.",
                "31-03-2025"
            )
        )
        marketPlaceRequestList.add(
            com.v2ademo.models.model.MarketPlaceRequest(
                "Jp Nagar - 78 Opp Sindhoor Conventional",
                "I am looking for a smartphone with a fast and efficient processor for smooth performance and at least [Specify GB] of RAM to handle multitasking seamlessly. A long-lasting battery with fast charging support is essential for uninterrupted usage.",
                "31-03-2025"
            )
        )
        marketPlaceRequestList.add(
            com.v2ademo.models.model.MarketPlaceRequest(
                "Jp Nagar - 78 Opp Sindhoor Conventional",
                "I am looking for a smartphone with a fast and efficient processor for smooth performance and at least [Specify GB] of RAM to handle multitasking seamlessly. A long-lasting battery with fast charging support is essential for uninterrupted usage.",
                "31-03-2025"
            )
        )

        setAdapter()
    }

    private fun setAdapter() {
marketPlaceRequestAdapter= MarketPlaceRequestAdapter(requireContext() , marketPlaceRequestList )
    binding?.rvMarketPlaceRequest?.adapter=marketPlaceRequestAdapter

    }
}