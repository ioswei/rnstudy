package com.sisyphe.config

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jakewharton.processphoenix.ProcessPhoenix
import com.poseidon.Poseidon
import com.sisyphe.toolkit.CommonConstant

internal class SwitchEnvironmentActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(
                colorScheme = MaterialTheme.colorScheme
                    .copy(
                        surface = Color(0xFF00BCD4),
                        primary = Color(0xFF00BCD4),
                    )
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    SwitchEnvironmentActionComponent { finish() }

                    SwitchEnvironmentComponent()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwitchEnvironmentActionComponent(navigation: () -> Unit) {
    CenterAlignedTopAppBar(
        title = {
            Text(
                text = "切换环境",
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
private fun SwitchEnvironmentComponent() {
    var checkedIndex by remember { mutableIntStateOf(0) }

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 20.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Checkbox(
                checked = 0 == checkedIndex,
                onCheckedChange = {
                    if (it) {
                        checkedIndex = 0
                    }
                },
                modifier = Modifier
            )

            Text(
                text = "开发",
                color = Color.Black,
                fontSize = 16.sp
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Checkbox(
                checked = 1 == checkedIndex,
                onCheckedChange = {
                    if (it) {
                        checkedIndex = 1
                    }
                },
                modifier = Modifier
            )

            Text(
                text = "测试",
                color = Color.Black,
                fontSize = 16.sp
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Checkbox(
                checked = 2 == checkedIndex,
                onCheckedChange = {
                    if (it) {
                        checkedIndex = 2
                    }
                },
                modifier = Modifier
            )

            Text(
                text = "预发",
                color = Color.Black,
                fontSize = 16.sp
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Checkbox(
                checked = 3 == checkedIndex,
                onCheckedChange = {
                    if (it) {
                        checkedIndex = 3
                    }
                },
                modifier = Modifier
            )

            Text(
                text = "线上",
                color = Color.Black,
                fontSize = 16.sp
            )
        }

        val context = LocalContext.current
        TextButton(
            onClick = {
                when (checkedIndex) {
                    0 -> {
                        setConfig(appendConfig(Env.DEV))
                    }

                    1 -> {
                        setConfig(appendConfig(Env.TEST))
                    }

                    2 -> {
                        setConfig(appendConfig(Env.PRE_PROD))
                    }

                    3 -> {
                        setConfig(appendConfig(Env.PRD))
                    }
                }
                ProcessPhoenix.triggerRebirth(context.applicationContext)
            },
            modifier = Modifier
                .padding(top = 20.dp)
                .fillMaxWidth()
                .shadow(elevation = 4.dp, spotColor = Color(0xFF00BCD4), ambientColor = Color(0xFF00BCD4), shape = RoundedCornerShape(8.dp))
                .background(
                    color = Color(0xFF00BCD4),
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

    LaunchedEffect(Unit) {
        when (getConfig().env) {
            Env.DEV -> {
                checkedIndex = 0
            }

            Env.TEST -> {
                checkedIndex = 1
            }

            Env.PRE_PROD -> {
                checkedIndex = 2
            }

            Env.PRD -> {
                checkedIndex = 3
            }
        }
    }
}

private fun setConfig(config: Config) {
    Poseidon.putObject(CommonConstant.SpKey.ENVIRONMENT_CONFIG, config)
}

private fun getConfig(): Config {
    return Poseidon.getObject(CommonConstant.SpKey.ENVIRONMENT_CONFIG, Config::class.java) ?: Config()
}

private fun appendConfig(env: Env): Config {
    return when (env) {
        Env.DEV -> {
            Config(
                h5Url = "https://mobile.dev.sisyphe.tech",
                userCenterTrafficId = "101",
                env = Env.DEV
            )
        }

        Env.TEST -> {
            Config(
                h5Url = "https://mobile.test.sisyphe.tech",
                userCenterTrafficId = "101",
                env = Env.TEST
            )
        }

        Env.PRE_PROD -> {
            Config(
                h5Url = "https://mobile.preprod.sisyphe.tech",
                userCenterTrafficId = "101",
                env = Env.PRE_PROD
            )
        }

        Env.PRD -> {
            Config(
                h5Url = "https://mobile.sisyphe.cn",
                userCenterTrafficId = "101",
                env = Env.PRD
            )
        }
    }
}

@Preview
@Composable
private fun SwitchEnvironmentPreview() {
    SwitchEnvironmentComponent()
}