package com.sisyphe.indoormap.view

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.mobile.databinding.LibIndoorLayoutIndoorFloorSwitchBinding

class IndoorFloorSwitchView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibIndoorLayoutIndoorFloorSwitchBinding.inflate(LayoutInflater.from(context), this, true)

    private var onItemClickListener: (Floor) -> Unit = {}

    fun setOnItemClickListener(onItemClickListener: (Floor) -> Unit) {
        this.onItemClickListener = onItemClickListener
    }

    enum class Floor {
        FLOOR_FIRST,
        FLOOR_SECOND,
    }

    fun toggleFloor(floor: Floor) {
        when (floor) {
            Floor.FLOOR_FIRST -> {
                binding.libIndoorLayoutIndoorFloorSwitchViewOne.performClick()
            }

            Floor.FLOOR_SECOND -> {
                binding.libIndoorLayoutIndoorFloorSwitchViewTwo.performClick()
            }
        }
    }

    init {
        visibility = View.GONE

        binding.libIndoorLayoutIndoorFloorSwitchViewOne.setOnClickListener {
            binding.libIndoorLayoutIndoorFloorSwitchViewOne.setTextColor(Color.BLACK)
            binding.libIndoorLayoutIndoorFloorSwitchViewTwo.setTextColor(Color.parseColor("#7A7A7A"))
            onItemClickListener(Floor.FLOOR_FIRST)
        }

        binding.libIndoorLayoutIndoorFloorSwitchViewTwo.setOnClickListener {
            binding.libIndoorLayoutIndoorFloorSwitchViewOne.setTextColor(Color.parseColor("#7A7A7A"))
            binding.libIndoorLayoutIndoorFloorSwitchViewTwo.setTextColor(Color.BLACK)
            onItemClickListener(Floor.FLOOR_SECOND)
        }
    }

    fun setCurrentFloor(floor: Floor) {
        when (floor) {
            Floor.FLOOR_FIRST -> {
                binding.libIndoorLayoutIndoorFloorSwitchViewOne.setTextColor(Color.BLACK)
                binding.libIndoorLayoutIndoorFloorSwitchViewTwo.setTextColor(Color.parseColor("#7A7A7A"))
            }

            Floor.FLOOR_SECOND -> {
                binding.libIndoorLayoutIndoorFloorSwitchViewOne.setTextColor(Color.parseColor("#7A7A7A"))
                binding.libIndoorLayoutIndoorFloorSwitchViewTwo.setTextColor(Color.BLACK)
            }
        }
    }
}