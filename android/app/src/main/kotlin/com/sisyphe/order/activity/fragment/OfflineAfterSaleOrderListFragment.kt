package com.sisyphe.order.activity.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.facade.annotation.Route
import com.gaea.viewModel.AfterSaleViewModel
import com.sisyphe.order.activity.adapter.OfflineAfterSaleOrderRecordListAdapter
import com.sisyphe.mobile.databinding.LibOrderFragmentOfflineAfterSaleOrderListBinding
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@Route(path = Router.FragmentScope.offlineAfterSaleOrderListFragment, name = "线下售后订单列表")
@AndroidEntryPoint
class OfflineAfterSaleOrderListFragment : Fragment() {

    private var binding: LibOrderFragmentOfflineAfterSaleOrderListBinding? = null

    private val afterSaleViewModel: AfterSaleViewModel by viewModels()


    private var pageNum = 1
    @Inject
    lateinit var offlineAfterSaleOrderRecordListAdapter: OfflineAfterSaleOrderRecordListAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibOrderFragmentOfflineAfterSaleOrderListBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initRefreshView()
        initRecyclerView()

        requestOfflineAfterSaleList()
    }

    private fun initRefreshView() {
        binding?.libOrderFragmentOfflineAfterSaleOrderListRefreshView?.apply {
            setOnRefreshListener {
                pageNum = 1
                requestOfflineAfterSaleList()
            }

            setOnLoadMoreListener {
                requestOfflineAfterSaleList()
            }
        }
    }

    private fun initRecyclerView() {
        binding?.libOrderFragmentOfflineAfterSaleOrderListRecyclerView?.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = offlineAfterSaleOrderRecordListAdapter
        }
    }

    private fun requestOfflineAfterSaleList() {
        afterSaleViewModel.getOfflineAfterSaleOrderList(pageNum, 10).observe(viewLifecycleOwner) { response ->
            response?.response?.let {
                val afterSaleList = it.data.records

                if (1 == pageNum) {
                    if (afterSaleList.isNotEmpty()) {
                        binding?.libOrderFragmentOfflineAfterSaleOrderListEmptyView?.visibility = View.GONE
                    } else {
                        binding?.libOrderFragmentOfflineAfterSaleOrderListEmptyView?.visibility = View.VISIBLE
                    }

                    offlineAfterSaleOrderRecordListAdapter.insert(afterSaleList)
                } else {
                    offlineAfterSaleOrderRecordListAdapter.append(afterSaleList)
                }

                binding?.libOrderFragmentOfflineAfterSaleOrderListRefreshView?.finishRefresh()
                binding?.libOrderFragmentOfflineAfterSaleOrderListRefreshView?.finishLoadMore()

                if (it.data.hasNextPage) {
                    pageNum++
                    binding?.libOrderFragmentOfflineAfterSaleOrderListRefreshView?.setEnableLoadMore(true)
                } else {
                    pageNum = 1
                    binding?.libOrderFragmentOfflineAfterSaleOrderListRefreshView?.setEnableLoadMore(false)
                }
            } ?: response?.errorResponse?.let {

            }
        }
    }
}