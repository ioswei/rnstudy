package com.sisyphe.order.activity

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.BitmapTools
import com.sisyphe.framework.BitmapUtil

import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.dialog.PermissionDescriptionDialog
import com.sisyphe.framework.dialog.PermissionDescriptionDialogHelper
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.framework.utils.QRCodeCreate
import com.sisyphe.gaea.pojo.order.response.OfflineOrderDetailResponse
import com.sisyphe.gaea.pojo.order.response.OrderProductType
import com.sisyphe.order.activity.adapter.OfflineOrderDetailTicketPreviewDiscountAdapter
import com.sisyphe.order.activity.adapter.OfflineOrderDetailTicketPreviewPaymentAdapter
import com.sisyphe.order.activity.adapter.OfflineOrderDetailTicketPreviewProductExhibitionAdapter
import com.sisyphe.order.activity.view.adapter.OrderProductExhibitionEntity
import com.sisyphe.mobile.databinding.LibOrderLayoutOfflineOrderDetailTicketPreviewBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.px
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 线下订单电子小票预览
 *
 * 商品展示列表 @see [com.sisyphe.order.activity.adapter.OfflineOrderDetailTicketPreviewProductExhibitionAdapter]
 *
 * 优惠明细列表 @see [com.sisyphe.order.activity.adapter.OfflineOrderDetailTicketPreviewDiscountAdapter]
 *
 * 支付方式列表 @see [com.sisyphe.order.activity.adapter.OfflineOrderDetailTicketPreviewPaymentAdapter]
 */
@Route(path = Router.ActivityScope.offlineDetailTicketPreviewActivity, name = "线下订单电子小票预览")
@AndroidEntryPoint
class OfflineOrderDetailTicketPreviewActivity : AppCompatActivity() {

    private lateinit var binding: LibOrderLayoutOfflineOrderDetailTicketPreviewBinding

    @Inject
    lateinit var offlineOrderDetailTicketPreviewProductExhibitionAdapter: OfflineOrderDetailTicketPreviewProductExhibitionAdapter

    @Inject
    lateinit var offlineOrderDetailTicketPreviewDiscountAdapter: OfflineOrderDetailTicketPreviewDiscountAdapter

    @Inject
    lateinit var offlineOrderDetailTicketPreviewPaymentAdapter: OfflineOrderDetailTicketPreviewPaymentAdapter

    @Autowired(name = CommonConstant.BundleKey.DATA)
    lateinit var offlineOrderDetailEntity: OfflineOrderDetailResponse.OfflineOrderDetailEntity

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibOrderLayoutOfflineOrderDetailTicketPreviewBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setStatusBarColor(android.R.color.transparent)
        statusBarLightModeFullScreen()

        ARouter.getInstance().inject(this)

        binding.libOrderLayoutOfflineOrderDetailTicketPreviewNavBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.libOrderLayoutOfflineOrderDetailTicketPreviewActionBar.apply {
            layoutParams = ConstraintLayout.LayoutParams(0, 44.roundPx()).apply {
                leftToLeft = ConstraintLayout.LayoutParams.PARENT_ID
                rightToRight = ConstraintLayout.LayoutParams.PARENT_ID
                topToTop = ConstraintLayout.LayoutParams.PARENT_ID

                setMargins(0, 44.roundPx(), 0, 0)
            }
        }

        initRecyclerView()

        renderTicket()
    }

    private fun initRecyclerView() {
        with(binding.libOrderLayoutOfflineOrderDetailTicketPreviewProductList) {
            layoutManager = LinearLayoutManager(context)
            adapter = offlineOrderDetailTicketPreviewProductExhibitionAdapter
        }

        with(binding.libOrderLayoutOfflineOrderDetailTicketPreviewDiscountList) {
            layoutManager = LinearLayoutManager(context)
            adapter = offlineOrderDetailTicketPreviewDiscountAdapter
        }

        with(binding.libOrderLayoutOfflineOrderDetailTicketPreviewPaymentList) {
            layoutManager = LinearLayoutManager(context)
            adapter = offlineOrderDetailTicketPreviewPaymentAdapter
        }
    }

    private fun renderTicket() {
        val orderCode = offlineOrderDetailEntity.orderCode
        if (orderCode.isNotEmpty()) {
            with(binding.libOrderLayoutOfflineOrderDetailTicketPreviewCodeBar) {
                setImageBitmap(QRCodeCreate.createBarCode(orderCode))
                binding.libOrderLayoutOfflineOrderDetailTicketPreviewCodeBar.visibility = View.VISIBLE
            }

            binding.libOrderLayoutOfflineOrderDetailTicketPreviewOrderCode.text = String.format("%s", orderCode)
            binding.libOrderLayoutOfflineOrderDetailTicketPreviewOrderCode.visibility = View.VISIBLE
        } else {
            binding.libOrderLayoutOfflineOrderDetailTicketPreviewCodeBar.visibility = View.INVISIBLE
            binding.libOrderLayoutOfflineOrderDetailTicketPreviewOrderCode.visibility = View.INVISIBLE
        }

        binding.libOrderLayoutOfflineOrderDetailTicketPreviewStationName.text = String.format("%s", offlineOrderDetailEntity.storeInfoEntity?.showName)

        binding.libOrderLayoutOfflineOrderDetailTicketPreviewCreateOrderTime.text = String.format("%s", offlineOrderDetailEntity.createTime)

        setProductExhibitionData()

        /* 合计 */
        binding.libOrderLayoutOfflineOrderDetailTicketPreviewTotalAmount.text = String.format("%.2f", offlineOrderDetailEntity.tradeAmountSum)

        /* 应付 */
        binding.libOrderLayoutOfflineOrderDetailTicketPreviewPayableAmount.text = String.format("%.2f", offlineOrderDetailEntity.totalAmount)

        /* 实付 */
        binding.libOrderLayoutOfflineOrderDetailTicketPreviewActualAmount.text = String.format("%.2f", offlineOrderDetailEntity.tradeAmount)

        /* 优惠 */
        binding.libOrderLayoutOfflineOrderDetailTicketPreviewDiscountAmount.text = String.format("%.2f", offlineOrderDetailEntity.preferentialAmount)

        val preferentialDetailList = offlineOrderDetailEntity.preferentialDetailList

        /* 本次将优惠券加入到优惠活动中展示 */
        val couponDiscountAmount = offlineOrderDetailEntity.preferentialCouponAmount
        if (0.0 != couponDiscountAmount) {
            preferentialDetailList.add(
                OfflineOrderDetailResponse.OfflineOrderDetailEntity.PreferentialDetailEntity(
                    amount = couponDiscountAmount,
                    discountType = OfflineOrderDetailResponse.OfflineOrderDetailEntity.PreferentialDetailEntity.DiscountType.MARKETING_ACTIVITY,
                    name = "优惠券"
                )
            )
        }
        if (preferentialDetailList.isNotEmpty()) {
            offlineOrderDetailTicketPreviewDiscountAdapter.insert(preferentialDetailList)

            binding.libOrderLayoutOfflineOrderDetailTicketPreviewDashLineSix.visibility = View.VISIBLE
            binding.libOrderLayoutOfflineOrderDetailTicketPreviewDiscountTitle.visibility = View.VISIBLE
            binding.libOrderLayoutOfflineOrderDetailTicketPreviewDiscountList.visibility = View.VISIBLE
        } else {
            binding.libOrderLayoutOfflineOrderDetailTicketPreviewDashLineSix.visibility = View.GONE
            binding.libOrderLayoutOfflineOrderDetailTicketPreviewDiscountTitle.visibility = View.GONE
            binding.libOrderLayoutOfflineOrderDetailTicketPreviewDiscountList.visibility = View.GONE
        }

        if (offlineOrderDetailEntity.giftList.isNotEmpty()) {
            binding.libOrderLayoutOfflineOrderDetailTicketPreviewDashLineFour.visibility = View.VISIBLE
        } else if (offlineOrderDetailEntity.askCardList.isNotEmpty()) {
            binding.libOrderLayoutOfflineOrderDetailTicketPreviewDashLineFour.visibility = View.GONE
        } else if (offlineOrderDetailEntity.firstCategoryList.any { OrderProductType.CP == it }) {
            binding.libOrderLayoutOfflineOrderDetailTicketPreviewDashLineFour.visibility = View.VISIBLE
        } else if (offlineOrderDetailEntity.additionalList.isNotEmpty()) {
            binding.libOrderLayoutOfflineOrderDetailTicketPreviewDashLineFour.visibility = View.VISIBLE
        } else {
            binding.libOrderLayoutOfflineOrderDetailTicketPreviewDashLineFour.visibility = View.VISIBLE
        }

        val payInfoList = offlineOrderDetailEntity.payInfoList
        if (payInfoList.isNotEmpty()) {
            offlineOrderDetailTicketPreviewPaymentAdapter.insert(payInfoList)

            binding.libOrderLayoutOfflineOrderDetailTicketPreviewDashLineSeven.visibility = View.VISIBLE
            binding.libOrderLayoutOfflineOrderDetailTicketPreviewPaymentTitle.visibility = View.VISIBLE
            binding.libOrderLayoutOfflineOrderDetailTicketPreviewPaymentList.visibility = View.VISIBLE
        } else {
            binding.libOrderLayoutOfflineOrderDetailTicketPreviewDashLineSeven.visibility = View.GONE
            binding.libOrderLayoutOfflineOrderDetailTicketPreviewPaymentTitle.visibility = View.GONE
            binding.libOrderLayoutOfflineOrderDetailTicketPreviewPaymentList.visibility = View.GONE
        }

        binding.libOrderLayoutOfflineOrderDetailTicketPreviewIntegral.text = String.format("%.2f", offlineOrderDetailEntity.predictIntegral)
        binding.libOrderLayoutOfflineOrderDetailTicketPreviewIntegralExplain.text = String.format("（%s）", offlineOrderDetailEntity.integralShowMark)

        /* 储值卡订单不显示抹零和积分 */
        if (offlineOrderDetailEntity.firstCategoryList.any { OrderProductType.VC == it }) {
            binding.libOrderLayoutOfflineOrderDetailTicketPreviewIntegralContainer.visibility = View.GONE
            binding.libOrderLayoutOfflineOrderDetailTicketPreviewEraseAmountContainer.visibility = View.GONE
        } else {
            binding.libOrderLayoutOfflineOrderDetailTicketPreviewIntegralContainer.visibility = View.VISIBLE
            /* 抹零 */
            val eraseAmount = offlineOrderDetailEntity.smallChangeAmount
            if (0.0 == eraseAmount) {
                binding.libOrderLayoutOfflineOrderDetailTicketPreviewEraseAmountContainer.visibility = View.GONE
            } else {
                binding.libOrderLayoutOfflineOrderDetailTicketPreviewEraseAmount.text = String.format("%.2f", eraseAmount)
                binding.libOrderLayoutOfflineOrderDetailTicketPreviewEraseAmountContainer.visibility = View.VISIBLE
            }
        }
        /* 找零 */
        val changeAmount = offlineOrderDetailEntity.changeAmount
        if (0.0 == changeAmount) {
            binding.libOrderLayoutOfflineOrderDetailTicketPreviewChangeAmountContainer.visibility = View.GONE
        } else {
            binding.libOrderLayoutOfflineOrderDetailTicketPreviewChangeAmount.text = String.format("%.2f", changeAmount)
            binding.libOrderLayoutOfflineOrderDetailTicketPreviewChangeAmountContainer.visibility = View.VISIBLE
        }


        binding.libOrderLayoutOfflineOrderDetailTicketPreviewSaveButton.setRepeatClickListener {
            if (Build.VERSION_CODES.TIRAMISU <= Build.VERSION.SDK_INT) {
                drawBitmap()
            } else {
                if (PackageManager.PERMISSION_GRANTED == ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
                    drawBitmap()
                } else {
                    PermissionDescriptionDialogHelper.showPermissionDescription(
                        fragmentManager = supportFragmentManager,
                        permissionType = PermissionDescriptionDialog.PHOTO_TYPE,
                    ) { type ->
                        if (type == 1) {
                            requestPermissions(arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE), 1000)
                        } else {
                            onRequestPermissionsResult(
                                1000,
                                arrayOf(""),
                                IntArray(1).apply {
                                    set(0, -1)
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    private fun drawBitmap() {
        val bitmap = BitmapUtil.loadBitmapFromView(binding.libOrderLayoutOfflineOrderDetailTicketPreviewScrollViewContainer)

        val paint = Paint().apply {
            color = Color.WHITE
        }

        val dstBitmap = Bitmap.createBitmap(bitmap.width, bitmap.height, bitmap.config!!)
        val canvas = Canvas(dstBitmap)
        canvas.drawRect(0f, 0f, bitmap.width.toFloat(), bitmap.height.toFloat(), paint)
        canvas.drawBitmap(bitmap, 0f, 0f, paint)

        canvas.drawRect(0f, 0f, bitmap.width.toFloat(), bitmap.height.toFloat(), Paint().apply {
            color = Color.parseColor("#DCDCDC")
            strokeWidth = 1.px()
            style = Paint.Style.STROKE
        })

        BitmapTools.savePhotoAlbum(context = this, src = dstBitmap) {
            bitmap.recycle()
            dstBitmap.recycle()

            toast("保存成功")
        }
    }

    private fun setProductExhibitionData() {
        val goodsList = offlineOrderDetailEntity.goodsList
        val askCardList = offlineOrderDetailEntity.askCardList
        val additionalList = offlineOrderDetailEntity.additionalList
        val giftList = offlineOrderDetailEntity.giftList

        val productExhibitionList = arrayListOf<OrderProductExhibitionEntity>()

        if (goodsList.isNotEmpty()) {
            goodsList.forEach {
                productExhibitionList.add(
                    OrderProductExhibitionEntity(
                        productType = OrderProductExhibitionEntity.ProductType.GOODS,
                        offlineOrderProductEntity = it
                    )
                )
            }
            /* 非储值卡类型订单显示头部 */
            binding.libOrderLayoutOfflineOrderDetailTicketPreviewProductHeader.visibility = View.VISIBLE
            binding.libOrderLayoutOfflineOrderDetailTicketPreviewDiscountAmountContainer.visibility = View.GONE
        } else if (askCardList.isNotEmpty()) {
            if (1 == askCardList.size) {
                askCardList.forEach {
                    productExhibitionList.add(
                        OrderProductExhibitionEntity(
                            productType = OrderProductExhibitionEntity.ProductType.ASK_CARD_SINGLE,
                            askCardEntity = it,
                        )
                    )
                }
            } else {
                askCardList.forEach {
                    productExhibitionList.add(
                        OrderProductExhibitionEntity(
                            productType = OrderProductExhibitionEntity.ProductType.ASK_CARD_BATCH,
                            askCardEntity = it,
                        )
                    )
                }
            }
            /* 储值卡类型订单不显示头部 */
            binding.libOrderLayoutOfflineOrderDetailTicketPreviewProductHeader.visibility = View.GONE
            binding.libOrderLayoutOfflineOrderDetailTicketPreviewDiscountAmountContainer.visibility = View.VISIBLE
        }

        if (additionalList.isNotEmpty()) {
            additionalList.forEach {
                productExhibitionList.add(
                    OrderProductExhibitionEntity(
                        productType = OrderProductExhibitionEntity.ProductType.ADDITIONAL,
                        additionalEntity = it
                    )
                )
            }
        }

        if (giftList.isNotEmpty()) {
            productExhibitionList.add(
                OrderProductExhibitionEntity(
                    productType = OrderProductExhibitionEntity.ProductType.TITLE,
                    title = "赠品"
                )
            )
            giftList.forEachIndexed { index, giftEntity ->
                productExhibitionList.add(
                    OrderProductExhibitionEntity(
                        serialNumber = index,
                        productType = OrderProductExhibitionEntity.ProductType.GIFT,
                        giftEntity = giftEntity
                    )
                )
            }
        }

        offlineOrderDetailTicketPreviewProductExhibitionAdapter.insert(productExhibitionList)
    }
}