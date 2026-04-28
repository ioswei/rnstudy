package com.sisyphe.user.activity.card

import com.sisyphe.gaea.entity.StoredValueCardEntity

interface CardOnItemClickListener {
    fun onItemClick(cardEntity: StoredValueCardEntity)
}