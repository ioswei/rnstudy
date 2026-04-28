package com.sisyphe.read.activities.view

import android.content.Context
import android.util.AttributeSet
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.widget.fonts.enumetation.ConstantEnum
import com.sisyphe.gaea.pojo.response.CalendarEasterEggResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibReadLayoutCalendarCouponBinding
import com.sisyphe.toolkit.roundPx

class CalendarCouponView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibReadLayoutCalendarCouponBinding.inflate(LayoutInflater.from(context), this, true)

    fun insert(couponEntity: CalendarEasterEggResponse.CouponEntity?) {
        if (null != couponEntity) {
            when (couponEntity.couponType) {
                CalendarEasterEggResponse.CouponEntity.CouponType.NORMAL_DISCOUNT,
                CalendarEasterEggResponse.CouponEntity.CouponType.FULL_QUANTITY_DISCOUNT,
                CalendarEasterEggResponse.CouponEntity.CouponType.FIXED_QUANTITY_DISCOUNT -> {
                    if (2 < couponEntity.discountStr.length) {
                        binding.libReadLayoutCalendarCouponMoney.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 24f)
                    } else {
                        binding.libReadLayoutCalendarCouponMoney.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 32f)
                    }

                    binding.libReadLayoutCalendarCouponMoney.text = String.format("%s", couponEntity.discountStr)

                    binding.libReadLayoutCalendarCouponMoneySymbol.text = String.format("%s", "折")
                    binding.libReadLayoutCalendarCouponMoneySymbol.visibility = View.VISIBLE
                    binding.libReadLayoutCalendarCouponMoneySymbol.setTypeFace(ConstantEnum.TextTypeFaceEnum.REGULAR)
                    binding.libReadLayoutCalendarCouponMoneySymbol.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 10f)

                    binding.libReadLayoutCalendarCouponMoney.apply {
                        layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                            leftToLeft = LayoutParams.PARENT_ID
                            topToTop = LayoutParams.PARENT_ID
                            bottomToBottom = LayoutParams.PARENT_ID
                            rightToLeft = R.id.lib_read_layout_calendar_coupon_money_symbol
                            horizontalChainStyle = LayoutParams.CHAIN_PACKED

                            setMargins(0, 0, 1.roundPx(), 0)
                        }
                    }
                    binding.libReadLayoutCalendarCouponMoney.setTypeFace(ConstantEnum.TextTypeFaceEnum.BOLD_ITALIC)

                    binding.libReadLayoutCalendarCouponMoneySymbol.apply {
                        layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                            leftToRight = R.id.lib_read_layout_calendar_coupon_money
                            bottomToBottom = R.id.lib_read_layout_calendar_coupon_money
                            rightToRight = LayoutParams.PARENT_ID

                            setMargins(1.roundPx(), 0, 0, 5.roundPx())
                            setPadding(0, 0, 4.roundPx(), 0)
                        }
                    }
                }

                CalendarEasterEggResponse.CouponEntity.CouponType.FULL_PRICE_MINUS_CASH,
                CalendarEasterEggResponse.CouponEntity.CouponType.CASH_VOUCHER -> {
                    if (2 < couponEntity.discountStr.length) {
                        binding.libReadLayoutCalendarCouponMoney.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 24f)
                    } else {
                        binding.libReadLayoutCalendarCouponMoney.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 32f)
                    }

                    binding.libReadLayoutCalendarCouponMoney.text = String.format("%s", couponEntity.discountStr)

                    binding.libReadLayoutCalendarCouponMoneySymbol.text = String.format("%s", "¥")
                    binding.libReadLayoutCalendarCouponMoneySymbol.visibility = View.VISIBLE
                    binding.libReadLayoutCalendarCouponMoneySymbol.setTypeFace(ConstantEnum.TextTypeFaceEnum.BOLD)
                    binding.libReadLayoutCalendarCouponMoneySymbol.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f)

                    binding.libReadLayoutCalendarCouponMoneySymbol.apply {
                        layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                            leftToLeft = LayoutParams.PARENT_ID
                            bottomToBottom = R.id.lib_read_layout_calendar_coupon_money
                            rightToLeft = R.id.lib_read_layout_calendar_coupon_money
                            horizontalChainStyle = LayoutParams.CHAIN_PACKED

                            setMargins(0, 0, 1.roundPx(), 5.roundPx())
                        }
                    }
                    binding.libReadLayoutCalendarCouponMoney.apply {
                        layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                            leftToRight = R.id.lib_read_layout_calendar_coupon_money_symbol
                            topToTop = LayoutParams.PARENT_ID
                            bottomToBottom = LayoutParams.PARENT_ID
                            rightToRight = LayoutParams.PARENT_ID

                            setMargins(1.roundPx(), 0, 0, 0)
                        }
                    }
                    binding.libReadLayoutCalendarCouponMoney.setTypeFace(ConstantEnum.TextTypeFaceEnum.BOLD_ITALIC)
                }

                CalendarEasterEggResponse.CouponEntity.CouponType.EXCHANGE,
                CalendarEasterEggResponse.CouponEntity.CouponType.FULL_QUANTITY_FREE -> {
                    binding.libReadLayoutCalendarCouponMoney.text = String.format("%s", "免费")
                    binding.libReadLayoutCalendarCouponMoney.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 20f)
                    binding.libReadLayoutCalendarCouponMoney.apply {
                        layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                            leftToLeft = LayoutParams.PARENT_ID
                            topToTop = LayoutParams.PARENT_ID
                            bottomToBottom = LayoutParams.PARENT_ID
                            rightToRight = LayoutParams.PARENT_ID

                            setPadding(4.roundPx(), 4.roundPx(), 4.roundPx(), 4.roundPx())
                        }
                    }
                    binding.libReadLayoutCalendarCouponMoney.setTypeFace(ConstantEnum.TextTypeFaceEnum.REGULAR)

                    binding.libReadLayoutCalendarCouponMoneySymbol.visibility = View.GONE
                }

                /**
                 * 运费券
                 */
                CalendarEasterEggResponse.CouponEntity.CouponType.FREIGHT_COUPON -> {}
            }
            binding.libReadLayoutCalendarCouponTitle.text = String.format("%s", couponEntity.visibleName)
            binding.libReadLayoutCalendarCouponStartTime.text = String.format("有效期：%s至", couponEntity.startDate)
            binding.libReadLayoutCalendarCouponEndTime.text = String.format("%s", couponEntity.endDate)

            binding.libReadLayoutCalendarCouponMaskView.setImageResource(R.mipmap.lib_read_ic_dragon_coupon_bg)
        }
    }

}