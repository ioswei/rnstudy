package com.sisyphe.mobile.activity

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.alibaba.android.arouter.facade.annotation.Route
import com.lego.component.LegoActionBar
import com.lego.design.Lego
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.systemBarAppearance
import com.sisyphe.mobile.component.AnimeDoingsBodyComponent
import com.sisyphe.mobile.component.AnimeDoingsViewModel
import com.sisyphe.toolkit.Router

/**
 * 动漫馆全部活动
 */
@Route(path = Router.ActivityScope.animeDoingsActivity, name = "动漫馆全部活动页")
class AnimeDoingsActivity : ComponentActivity() {

    private val animeDoingsViewModel: AnimeDoingsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        systemBarAppearance {
            statusBarColor(Color.WHITE)
            navigationBarColor(Color.WHITE)
            statusBarIconAppearance(SystemBarIconAppearance.BLACK)
        }
        setContent {
            MaterialTheme {
                Scaffold(
                    topBar = {
                        LegoActionBar(
                            title = "全部活动",
                            navigationScope = {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .aspectRatio(1f)
                                        .clickable {
                                            finish()
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Lego.Default.ArrowLeft(),
                                        contentDescription = null,
                                    )
                                }
                            },
                            fontWeight = FontWeight(500),
                            titleSize = 18.sp
                        )
                    }
                ) {
                    AnimeDoingsBodyComponent(
                        modifier = Modifier
                            .padding(it)
                            .background(
                                androidx.compose.ui.graphics.Color.White
                            ),
                        animeDoingsViewModel,
                    )
                }
            }
        }
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        animeDoingsViewModel.refreshRequest()
    }
}