package com.sisyphe.devtools

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.accompanist.systemuicontroller.rememberSystemUiController

class DebugToolBoxActivity : AppCompatActivity() {

    private val menuList = arrayListOf(
//        "新版购物车" to "com.sisyphe.order.NewShoppingCartActivity",
//        "Ai助手" to "com.sisyphe.mobile.activity.ai.AiConversationActivity",

        "切换环境" to "com.sisyphe.config.SwitchEnvironmentActivity",
        "配置代理" to "com.sisyphe.config.ProxyConfigActivity",
//        "构建信息" to "com.sisyphe.config.BuildInfoActivity",
//        "ReactNative入口" to "com.sisyphe.app.view.ReactEntranceActivity",
//        "JsBridge调试入口" to "com.sisyphe.framework.web.WebContainerActivity",
    )

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val systemUiController = rememberSystemUiController()
            systemUiController.setStatusBarColor(
                color = Color.White,
                darkIcons = !isSystemInDarkTheme()
            )

            MaterialTheme {
                Scaffold(
                    modifier = Modifier.background(color = Color.White),
                    topBar = {
                        TopAppBar(
                            title = {
                                Text(
                                    text = "开发工具箱",
                                    modifier = Modifier,
                                    fontSize = 20.sp
                                )
                            },
                            navigationIcon = {
                                IconButton(onClick = { onBackPressedDispatcher.onBackPressed() }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = null
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors().copy(containerColor = Color.White),
                            modifier = Modifier.background(color = Color.White)
                        )
                    }
                ) {
                    MenuListComponent(modifier = Modifier.padding(it), menuList = menuList)
                }
            }
        }
    }
}

@Composable
private fun DefaultButton(color: Color, title: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth(),
        colors = ButtonDefaults.buttonColors().copy(containerColor = color, contentColor = Color.White)
    ) {
        Text(text = title)
    }
}

@Composable
private fun MenuListComponent(modifier: Modifier = Modifier, menuList: List<Pair<String, String>>) {
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 20.dp)
    ) {
        itemsIndexed(menuList) { _, (title, destination) ->
            DefaultButton(color = Color(0xFF3F51B5), title = title) {
                try {
                    context.startActivity(Intent().apply {
                        setClassName(context, destination)
                    })
                } catch (e: Exception) {
                    Toast.makeText(context, e.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}