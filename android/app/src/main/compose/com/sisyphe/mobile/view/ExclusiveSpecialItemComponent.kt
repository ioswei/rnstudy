package com.sisyphe.mobile.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sisyphe.gaea.pojo.response.IndexPagerEntityResponse.IndexPagerEntity

/**
 * 独家专享item
 */
@Composable
fun ExclusiveSpecialItemComponent(indexPagerEntity: IndexPagerEntity) {

    Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp)) {

        Spacer(modifier = Modifier.height(12.dp))

        AggregateItemComponent(
            indexPagerEntity = indexPagerEntity
        )

    }
}