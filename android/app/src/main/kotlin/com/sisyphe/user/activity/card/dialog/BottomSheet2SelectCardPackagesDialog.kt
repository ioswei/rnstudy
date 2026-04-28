package com.sisyphe.user.activity.card.dialog

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.FrameLayout
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibFrameworkDialogSelectMediaBottomSheetBinding
import com.sisyphe.toolkit.onFilterShakeClick
import com.sisyphe.mobile.databinding.LibUserDialogBottomSheetSelectFamilyCardBinding

/**
 * 选择储值卡绑定兑换还是新卡绑定
 */
class BottomSheet2SelectCardPackagesDialog(private val block: (Int) -> Unit) : BottomSheetDialogFragment() {

    private var behavior: BottomSheetBehavior<FrameLayout>? = null
    private lateinit var binding: LibUserDialogBottomSheetSelectFamilyCardBinding

    override fun onStart() {
        super.onStart()
        dialog?.window?.let {
            it.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN)
            it.findViewById<FrameLayout?>(R.id.design_bottom_sheet)
        }?.apply {
            setBackgroundColor(Color.TRANSPARENT)
            behavior = BottomSheetBehavior.from(this).apply {
                addBottomSheetCallback(object : BottomSheetBehavior.BottomSheetCallback() {
                    override fun onSlide(bottomSheet: View, slideOffset: Float) = Unit

                    override fun onStateChanged(bottomSheet: View, newState: Int) {
                        if (BottomSheetBehavior.STATE_DRAGGING == newState) {
                            behavior?.state = BottomSheetBehavior.STATE_COLLAPSED
                        }
                    }
                })
            }

            behavior?.state = BottomSheetBehavior.STATE_COLLAPSED
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibUserDialogBottomSheetSelectFamilyCardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        binding.libUserDialogBottomSheetSelectFamilyCardNew.onFilterShakeClick {
            dismiss()
            block(1)
        }
        binding.libUserDialogBottomSheetSelectFamilyCardExchange.onFilterShakeClick {
            dismiss()
            block(2)
        }
    }

}