package com.sisyphe.user.activity.integral.view

import android.content.DialogInterface
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Parcelable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.exec.entity.SuperResponse
import com.poseidon.Poseidon
import com.sisyphe.framework.click.click
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.utils.toMoneyFormattedString
import com.sisyphe.framework.view.SisypheFragmentDialog
import com.sisyphe.framework.viewModel.UserViewModel
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.gaea.pojo.user.request.CheckIntegralProductPageRequest
import com.sisyphe.gaea.pojo.user.request.CheckIntegralProductPageRequest.IntegralProductInfoListItem
import com.sisyphe.gaea.pojo.user.request.DelIntegralProductRequest
import com.sisyphe.gaea.pojo.user.request.FindIntegralProductPageRequest
import com.sisyphe.gaea.pojo.user.request.SetIntegralProductPageRequest
import com.sisyphe.gaea.pojo.user.response.UserIntegralShoppingBagListResponse
import com.sisyphe.gaea.pojo.user.response.UserIntegralShoppingBagWarnListResponse
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.mobile.R
import com.sisyphe.user.activity.integral.adapter.ShoppingBagAdapter
import com.sisyphe.user.activity.integral.view.ShoppingBagDialogFragment.IntegralCheckList.IntegralCheckStatus
import com.sisyphe.user.activity.integral.view.ShoppingBagWarnDialog.OnModifyListener
import com.sisyphe.mobile.databinding.LibUserViewShoppingBagBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable
import javax.inject.Inject


/**
 * 积分兑换袋弹窗
 */
@AndroidEntryPoint
class ShoppingBagDialogFragment : BaseDialogFragment() {
    private lateinit var mBinding: LibUserViewShoppingBagBinding
    private lateinit var adapter: ShoppingBagAdapter

    /**
     * 弹窗关闭事件回调
     */
    private var onHideListener: OnHideListener? = null

    /**
     * 弹窗位于屏幕高度
     */
    private var percentHeight = 0.6f

    @Inject
    lateinit var userViewModel: UserViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        mBinding = LibUserViewShoppingBagBinding.inflate(layoutInflater, container, false)
        initView()
        initAction()
        return mBinding.root
    }

    private fun initView() {
        adapter = ShoppingBagAdapter(changeGoodsListener, deleteGoods, goodsCountChange) {
            dismiss()
        }
        adapter.setContext(requireContext())
        mBinding.libUserViewShoppingBagList.layoutManager = LinearLayoutManager(activity)
        mBinding.libUserViewShoppingBagList.adapter = adapter
        requestShopBagList()
    }

    private fun initAction() {
        //优惠券兑换
        mBinding.libUserViewShoppingBagRedemption.click {
            val productInfoList = ArrayList<IntegralProductInfoListItem>()
            val copyOriginData = ArrayList<UserIntegralShoppingBagListResponse.ShoppingBagListInfo>()
            //整理选中的数据
            val shoppingBagListInfoData = adapter.getShoppingBagData()
            copyOriginData.addAll(shoppingBagListInfoData)
            copyOriginData.removeIf {
                !it.isChooseCheckbox
            }.let {
                copyOriginData.forEach {
                    val integralProductInfoListItem = IntegralProductInfoListItem(
                        number = it.number,
                        productCode = it.productCode,
                        productType = it.productType,
                        ruleId = it.stateInfoDTO?.ruleId ?: 0
                    )
                    productInfoList.add(integralProductInfoListItem)
                }
            }
            val checkIntegralProductPageRequest = CheckIntegralProductPageRequest(productInfoList)
            userViewModel.checkIntegralBagProduct(checkIntegralProductPageRequest).observe(this) {
                //走正常逻辑
                val response = it.response
                if (null != response) {
                    val data = response.data
                    if (data.size > 0) {
                        //需要走异常，显示提示用户检查弹窗
                        ShoppingBagWarnDialog(object : OnModifyListener {
                            override fun onModify(list: ArrayList<UserIntegralShoppingBagWarnListResponse.ShoppingBagListInfo>) {
                                modifyShoppingBagCount(list)
                            }
                        }, data).open(childFragmentManager)
                    } else {
                        //走正常逻辑
                        ARouter.getInstance()
                            .build(Router.ActivityScope.integralOrderConfirm)
                            .withParcelableArrayList(
                                CommonConstant.BundleKey.PARCELABLE_JSON,
                                copyOriginData
                            )
                            .navigation()
                        dismiss()
                    }
                } else if (it.errorResponse != null) {
                    Toast.makeText(requireActivity(), it.errorResponse?.errorMessage, Toast.LENGTH_SHORT).show()
                }
            }
        }

        //点击清空
        mBinding.libUserViewShoppingBagClean.setOnClickListener {
            SisypheFragmentDialog(
                null,
                layoutRes = R.layout.lib_user_dialog_integral_clean_shopping_bag,
                isCanceledOnTouchOutside = true
            ) { _, view, dialog ->

                view.findViewById<TextView>(R.id.lib_user_dialog_integral_clean_shopping_bag_btn_cancel)
                    .setRepeatClickListener {
                        dialog.dismiss()
                    }
                view.findViewById<TextView>(R.id.lib_user_dialog_integral_clean_shopping_bag_btn_commit)
                    .setRepeatClickListener {
                        dialog.dismiss()
                        requestCleanData()
                    }
            }.open(childFragmentManager)
        }

        //点击关闭弹窗
        mBinding.libUserViewShoppingBagClose.setOnClickListener {
            dismiss()
        }

        //全选按钮
        mBinding.libUserViewShoppingBagCheckAll.setOnCheckedChangeListener { compoundButton, b ->
            //用户主动点击才会执行
            if (compoundButton.isPressed) {
                if (b) {
                    //默认全部选择
                    adapter.chooseAllShoppingBag()
                    val integral = sumIntegral()
                    mBinding.libUserViewShoppingBagTotalIntegral.text = String.format("%s积分", integral.toMoneyFormattedString())
                } else {
                    // 手动时候可以去做全部取消操作，如果是被动，则不需要取消
                    adapter.cleanChooseAllShoppingBag()
                    mBinding.libUserViewShoppingBagTotalIntegral.text = String.format("%s积分", 0)
                    mBinding.libUserViewShoppingBagRedemption.isEnabled = false
                    mBinding.libUserViewShoppingBagRedemption.setBackgroundResource(R.drawable.lib_user_shape_unable_to_convert)
                }
            }
        }
    }


    /**
     * 修改购物车数量
     */
    private fun modifyShoppingBagCount(list: ArrayList<UserIntegralShoppingBagWarnListResponse.ShoppingBagListInfo>) {
        val allData = adapter.getShoppingBagData()
        for (itemA in allData) {
            for (itemB in list) {
                if (itemA.stateInfoDTO?.ruleId == itemB.stateInfoDTO?.ruleId) {
                    itemA.number = itemB.number
                }
            }
        }
        adapter.adapterNotify()
    }


    /**
     * 弹窗显示高度位于屏幕的百分比
     */
    override fun getHeight(): Int {
        activity?.let {
            val screenHeight = it.resources
                .displayMetrics.heightPixels
            val dialogHeight = screenHeight * percentHeight
            return dialogHeight.toInt()
        }
        return 0
    }


    /**
     * 设置选购商品数量
     */
    private fun setIntegralProductCount(
        setIntegralProductPageRequest: SetIntegralProductPageRequest,
        position: Int
    ) {
        val shoppingBagListInfo = adapter.getShoppingBagData()
        userViewModel.exchangeIntegralProductPage(setIntegralProductPageRequest).observe(this) {
            val response = it.response
            if (null != response) {
                if (shoppingBagListInfo.size > position) {
                    shoppingBagListInfo[position].number =
                        setIntegralProductPageRequest.number
                    changeGoodsListener.invoke()
                }
            }
        }
    }

    /**
     * 按钮选中未选中事件变化回调
     * 移除单个item事件回调
     * 主要用于更新ui
     */
    private val changeGoodsListener: () -> Unit = {
        val integral = sumIntegral()
        mBinding.libUserViewShoppingBagTotalIntegral.text = String.format("%s积分", integral.toMoneyFormattedString())
        val data = adapter.getShoppingBagData()
        if (data.size == 0) {
            mBinding.libUserViewShoppingBagNoData.visibility = View.VISIBLE
            mBinding.libUserViewShoppingBagList.visibility = View.INVISIBLE
        }


    }


    /**
     * 商品数量加减回调
     * 用来通知后端商品数量变化
     */
    private val goodsCountChange: (setIntegralProductPageRequest: SetIntegralProductPageRequest, position: Int) -> Unit =
        { setIntegralProductPageRequest, position ->
            val data = adapter.getShoppingBagData()
            if (data[position].number != setIntegralProductPageRequest.number) {
                setIntegralProductCount(setIntegralProductPageRequest, position)
            }
        }

    /**
     * 删除商品事件回调
     * 用来通知后端事件删除
     */
    private val deleteGoods: (ruleId: Long, productCode: String, productType: String, position: Int) -> Unit =
        { ruleId, productCode, productType, position ->
            userViewModel.delIntegralIntegralProduct(
                DelIntegralProductRequest(
                    ruleId = ruleId,
                    productCode = productCode,
                    productType = productType
                )
            ).observe(this) {
                val response = it.response
                if (null != response) {
                    //删除数据成功后本地删除
                    adapter.removeSingleData(position)
                    if (adapter.getShoppingBagData().size == 0) {
                        noData()
                    }
                }
                isCanAvailable()
            }
        }


    /**
     * 合计积分计算
     * 显示隐藏全选的勾选状态
     * 每次请求数据会执行
     * 首次进入会执行
     */
    private fun sumIntegral(): Double {
        val shoppingBagListInfo = adapter.getShoppingBagData()
        var integral = 0.0
        var isAllIsChoose = true
        var hasChoose = false
        shoppingBagListInfo.let {
            it.forEach { data ->
                if (data.isChooseCheckbox) {
                    val singleIntegral = data.stateInfoDTO?.needValue ?: 0.0
                    val count = data.number.toDouble()
                    val result = singleIntegral * count
                    integral += result
                    hasChoose = true
                } else {
                    //存在未选中的情况，判断是否是特殊
                    val shelfStatus = data.stateInfoDTO?.shelfStatus ?: ""
                    val isSellOut = data.stateInfoDTO?.isSellOut ?: false
                    if (!isSellOut && shelfStatus == "UP") {
                        isAllIsChoose = false
                    }
                }
            }
        }
        mBinding.libUserViewShoppingBagTitle.text = String.format("积分兑换袋(%s)", shoppingBagListInfo.size)
        //全选状态动态显示隐藏
        mBinding.libUserViewShoppingBagCheckAll.isChecked = isAllIsChoose
        if (hasChoose) {
            mBinding.libUserViewShoppingBagRedemption.setBackgroundResource(R.drawable.lib_user_shape_to_convert)
            mBinding.libUserViewShoppingBagRedemption.isEnabled = true
        } else {
            mBinding.libUserViewShoppingBagRedemption.isEnabled = false
            mBinding.libUserViewShoppingBagRedemption.setBackgroundResource(R.drawable.lib_user_shape_unable_to_convert)
        }
        return integral
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //设置背景透明，才能显示出layout中诸如圆角的布局，否则会有白色底（框）
        setStyle(STYLE_NORMAL, com.sisyphe.framework.R.style.lib_framework_theme_dialog)
        dialog?.window?.requestFeature(Window.FEATURE_NO_TITLE)
    }


    /**
     * 全部清空购物袋
     */
    private fun requestCleanData() {
        userViewModel.delAllIntegralProduct().observe(this) {
            val response = it.response
            if (null != response) {
                adapter.deleteAllData()
                noData()
            }
        }
    }


    /**
     * 请求兑换袋信息
     */
    private fun requestShopBagList() {
        val findIntegralProductPageRequest =
            FindIntegralProductPageRequest(pageNum = 1, pageSize = 100)
        userViewModel.findIntegralIntegralProductPage(findIntegralProductPageRequest)
            .observe(this) {
                val response = it.response
                if (null != response) {
                    val data = response.data.page.records

                    //没有数据
                    if (data.size == 0) {
                        //显示没有数据
                        noData()

                        //显示可用积分
                        mBinding.libUserViewShoppingBagAvailable.text = String.format("当前可用积分:%s", response.data.userIntegralAmountStatistics.validAmount.toMoneyFormattedString())
                        return@observe
                    }

                    adapter.insertData(data, true)
                    adapter.setMyIntegralNum(response.data.userIntegralAmountStatistics.validAmount)

                    restoreSelectShoppingBagData()

                    Handler(Looper.getMainLooper()).postDelayed({
                        //显示合计积分
                        val integral = sumIntegral()
                        isCanAvailable()
                        mBinding.libUserViewShoppingBagTotalIntegral.text =
                            String.format("%s积分", integral.toMoneyFormattedString())
                        //显示可用积分
                        mBinding.libUserViewShoppingBagAvailable.text = String.format("当前可用积分:%s", response.data.userIntegralAmountStatistics.validAmount.toMoneyFormattedString())
                    }, 200)

                } else {
                    Toast.makeText(activity, it.errorResponse?.errorMessage, Toast.LENGTH_SHORT)
                        .show()
                }
            }
    }


    /**
     * 如果全部数据都是已下架或者已抢光
     * 这不能勾选全部选中和去下一步
     */
    private fun isCanAvailable() {
        val shoppingBagListInfo = adapter.getShoppingBagData()
        var hasAvailable = false
        shoppingBagListInfo.let {
            it.forEach { data ->
                val shelfStatus = data.stateInfoDTO?.shelfStatus ?: ""
                val isSellOut = data.stateInfoDTO?.isSellOut ?: false
                if (shelfStatus != "UP" || isSellOut) {
                    //不可用
                } else {
                    hasAvailable = true
                }

            }
        }
        if (!hasAvailable && shoppingBagListInfo.size > 0) {
            mBinding.libUserViewShoppingBagCheckAll.isChecked = false
            mBinding.libUserViewShoppingBagCheckAll.isEnabled = false
            mBinding.libUserViewShoppingBagRedemption.isEnabled = false
            mBinding.libUserViewShoppingBagRedemption.setBackgroundResource(R.drawable.lib_user_shape_unable_to_convert)
        }
    }


    private fun noData() {
        mBinding.libUserViewShoppingBagNoData.visibility = View.VISIBLE
        mBinding.libUserViewShoppingBagList.visibility = View.INVISIBLE
        mBinding.libUserViewShoppingBagTotalIntegral.text = String.format("%s积分", 0)
        mBinding.libUserViewShoppingBagRedemption.isEnabled = false
        mBinding.libUserViewShoppingBagRedemption.setBackgroundResource(R.drawable.lib_user_shape_unable_to_convert)
        mBinding.libUserViewShoppingBagTitle.text = String.format("积分兑换袋")
        mBinding.libUserViewShoppingBagCheckAll.isChecked = false
        mBinding.libUserViewShoppingBagCheckAll.isEnabled = false
    }


    /**
     * 隐藏时间监听
     */
    interface OnHideListener {
        fun onHide()
    }

    /**
     * 保存选中状态
     */
    private fun saveCheckState() {
        val data = adapter.getShoppingBagData()
        val isCheckList = arrayListOf<IntegralCheckStatus>()
        data.forEach {
            val id = it.productCode
            val isCheck = it.isChooseCheckbox
            val number = it.number
            val integralCheckStatus = IntegralCheckStatus(id = id, isChecked = isCheck, number = number)
            isCheckList.add(integralCheckStatus)
        }
        val saveData = IntegralCheckList(isCheckList)
        Poseidon.putObject(CommonConstant.SpKey.SHOPPING_BAG_RECORD_SELECT_STATE, saveData)
    }


    /**
     * 恢复购物袋数据
     */
    private fun restoreSelectShoppingBagData() {
        //显示购物车数据
        val integralCheckList = Poseidon.getObject(CommonConstant.SpKey.SHOPPING_BAG_RECORD_SELECT_STATE, IntegralCheckList::class.java)
        val integralCheckListData = integralCheckList?.data
        val remoteData = adapter.getShoppingBagData()
        integralCheckListData?.let {
            for (itemA in integralCheckListData) {
                for (itemB in remoteData) {
                    if (itemA.id == itemB.productCode) {
                        //数量不相等，一般是再次增加了购物车，则选中
                        if (itemA.number == itemB.number) {
                            itemB.isChooseCheckbox = itemA.isChecked
                        } else {
                            itemB.isChooseCheckbox = true
                        }
                        break // 如果找到了匹配项，可以提前退出内层循环
                    }
                }
            }
        }
        adapter.adapterNotify()
    }

    /**
     * 数据保存样式记录
     */
    @Parcelize
    @Serializable
    data class IntegralCheckList(var data: ArrayList<IntegralCheckStatus>) : SuperResponse(), Parcelable {
        @Parcelize
        @Serializable
        data class IntegralCheckStatus(
            var id: String = "",
            var isChecked: Boolean = false,
            var number: Int = 0,
        ) : Parcelable
    }


    fun open(fragmentManager: FragmentManager, onHideListener: OnHideListener) {
        show(fragmentManager, SisypheFragmentDialog::class.java.simpleName)
        this.onHideListener = onHideListener
    }


    /**
     * dialog隐藏事件
     */
    override fun onDismiss(dialog: DialogInterface) {
        onHideListener?.onHide()
        saveCheckState()
        super.onDismiss(dialog)
    }

}