package com.sisyphe.config

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jakewharton.processphoenix.ProcessPhoenix
import com.poseidon.Poseidon
import com.sisyphe.toolkit.CommonConstant

/**
 * 代理配置页面
 */
class ProxyConfigActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT) { true }
        )
        setContent {
            MaterialTheme(
                colorScheme = MaterialTheme.colorScheme
                    .copy(
                        surface = Color(0xFFFF5722),
                        primary = Color(0xFFFF5722),
                    )
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    ProxyConfigActionComponent { finish() }

                    ProxyConfigComponent()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProxyConfigActionComponent(navigation: () -> Unit) {
    CenterAlignedTopAppBar(
        title = {
            Text(
                text = "配置代理",
                color = Color.White,
                fontSize = 20.sp
            )
        },
        navigationIcon = {
            IconButton(
                onClick = { navigation() }
            ) {
                Icon(imageVector = Icons.AutoMirrored.Default.ArrowBack, contentDescription = null, tint = Color.White)
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 4.dp, spotColor = Color.LightGray, ambientColor = Color.LightGray)
    )
}

@Composable
private fun ProxyConfigComponent() {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.End,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        var ip by remember { mutableStateOf(Poseidon.getString(CommonConstant.SpKey.PROXY_IP, "172.16.")) }

        TextField(
            value = ip,
            onValueChange = {
                ip = it
                Poseidon.putString(CommonConstant.SpKey.PROXY_IP, it)
            },
            label = {
                Text(text = "请输入代理地址")
            },
            maxLines = 1,
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Next,
                keyboardType = KeyboardType.Decimal
            ),
            shape = RoundedCornerShape(8.dp),
            colors = TextFieldDefaults.colors().copy(
                cursorColor = Color(0xFFFF5722),
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                focusedPlaceholderColor = Color.Gray,
                unfocusedPlaceholderColor = Color.LightGray,
                focusedLabelColor = Color(0xFFFF5722),
                unfocusedLabelColor = Color.LightGray,
            ),
            suffix = {
                AnimatedVisibility(ip.isNotEmpty()) {
                    IconButton(
                        onClick = {
                            ip = ""
                        },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(imageVector = Icons.Outlined.Clear, contentDescription = null, tint = Color.Black)
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .shadow(elevation = 4.dp, spotColor = Color.LightGray, ambientColor = Color.LightGray, shape = RoundedCornerShape(8.dp))
        )

        var port by remember { mutableStateOf(Poseidon.getString(CommonConstant.SpKey.PROXY_PORT, "8888")) }
        TextField(
            value = port,
            onValueChange = {
                port = it
            },
            label = {
                Text(text = "请输入代理端口")
            },
            maxLines = 1,
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Done,
                keyboardType = KeyboardType.Number
            ),
            keyboardActions = KeyboardActions(),
            shape = RoundedCornerShape(8.dp),
            colors = TextFieldDefaults.colors().copy(
                cursorColor = Color(0xFFFF5722),
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                focusedPlaceholderColor = Color.Gray,
                unfocusedPlaceholderColor = Color.LightGray,
                focusedLabelColor = Color(0xFFFF5722),
                unfocusedLabelColor = Color.LightGray,
            ),
            suffix = {
                AnimatedVisibility(port.isNotEmpty()) {
                    IconButton(
                        onClick = {
                            port = ""
                        },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(imageVector = Icons.Outlined.Clear, contentDescription = null, tint = Color.Black)
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .shadow(elevation = 4.dp, spotColor = Color.LightGray, ambientColor = Color.LightGray, shape = RoundedCornerShape(8.dp))
        )

        var open by remember { mutableStateOf(Poseidon.getBoolean(CommonConstant.SpKey.PROXY_OPEN, false)) }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = open,
                onCheckedChange = {
                    open = it
                    Poseidon.putBoolean(CommonConstant.SpKey.PROXY_OPEN, it)
                },
                modifier = Modifier
            )

            Text(
                text = if (open) "开启" else "关闭",
                color = if (open) Color.Black else Color.Gray,
                fontSize = 16.sp
            )
        }

        val context = LocalContext.current
        TextButton(
            enabled = ip.isNotEmpty() && port.isNotEmpty(),
            onClick = {
                Poseidon.putString(CommonConstant.SpKey.PROXY_IP, ip)
                Poseidon.putString(CommonConstant.SpKey.PROXY_PORT, port)
                Poseidon.putBoolean(CommonConstant.SpKey.PROXY_OPEN, open)

                ProcessPhoenix.triggerRebirth(context.applicationContext)
            },
            modifier = Modifier
                .fillMaxWidth()
                .shadow(elevation = 4.dp, spotColor = Color(0xFFFF5722), ambientColor = Color(0xFFFF5722), shape = RoundedCornerShape(8.dp))
                .background(
                    color = if (ip.isNotEmpty() && port.isNotEmpty()) Color(0xFFFF5722) else Color.LightGray,
                    shape = RoundedCornerShape(8.dp)
                )
        ) {
            Text(
                text = "应用并重启",
                color = Color.White,
                fontSize = 16.sp
            )
        }
    }
}

@Preview
@Composable
private fun ProxyConfigComponentPreview() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(color = Color.White)
    ) {
        ProxyConfigActionComponent {}
        ProxyConfigComponent()
    }
}