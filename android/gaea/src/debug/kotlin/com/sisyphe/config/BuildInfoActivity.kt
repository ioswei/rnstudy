package com.sisyphe.config

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.IOException
import java.util.Properties

class BuildInfoActivity : ComponentActivity() {

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    background = Color.White,
                    surface = Color.White,
                    primary = Color.White,
                )
            ) {
                Scaffold(
                    topBar = {
                        CenterAlignedTopAppBar(
                            title = {
                                Text(
                                    text = "构建信息",
                                    color = Color.Black,
                                    fontSize = 20.sp
                                )
                            },
                            navigationIcon = {
                                IconButton(
                                    onClick = { finish() }
                                ) {
                                    Icon(imageVector = Icons.AutoMirrored.Default.ArrowBack, contentDescription = null, tint = Color.Black)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(elevation = 4.dp, spotColor = Color.LightGray, ambientColor = Color.LightGray)
                        )
                    }
                ) {
                    MainBody(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(it),
                    )
                }
            }
        }
    }
}

@Composable
private fun MainBody(modifier: Modifier) {
    val context = LocalContext.current
    readBuildInfoProperties(context)?.let {
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 16.dp),
            modifier = modifier
        ) {
            item {
                //Build Time
                PropertyRow("Build Time", it.getProperty("buildTime").toString())
            }
            item {
                //Branch Name
                PropertyRow("Branch Name", it.getProperty("branchName").toString())
            }
            item {
                //Android Studio Version
                PropertyRow("Android Studio Version", it.getProperty("androidStudioVersion").toString())
            }
            item {
                //Gradle Version
                PropertyRow("Gradle Version", it.getProperty("gradleVersion").toString())
            }
            item {
                //jvm version
                PropertyRow("JVM Version", it.getProperty("jvmVersion").toString())
            }
            item {
                //os name
                PropertyRow("OS Name", it.getProperty("osName").toString())
            }
            item {
                //os version
                PropertyRow("OS Version", it.getProperty("osVersion").toString())
            }
            item {
                //computer name
                PropertyRow("Computer Name", it.getProperty("computerName").toString())
            }
            item {
                val commitLogs = it.getProperty("commitLogs").toString().split("\n")
                if (commitLogs.isNotEmpty()) {
                    Row {
                        Text(
                            text = "Commit Logs",
                            fontSize = 18.sp,
                            lineHeight = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    }
                    commitLogs.forEachIndexed { index, content ->
                        Text(
                            text = "${index + 1}.\u0020${content.trim()}",
                            fontSize = 16.sp,
                            color = Color.Black.copy(alpha = .6f),
                            modifier = Modifier
                                .padding(vertical = 4.dp)
                                .padding(start = 12.dp)
                        )
                    }
                }
            }
            item {
                val uncommittedChangesText = it.getProperty("uncommittedChanges").toString()
                if (uncommittedChangesText.isNotEmpty()) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    Row {
                        Text(
                            text = "Uncommitted Changes",
                            fontSize = 18.sp,
                            lineHeight = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    }

                    val uncommittedChanges = uncommittedChangesText.split("\n")
                    uncommittedChanges.forEachIndexed { index, content ->
                        Row {
                            Text(
                                text = "${index + 1}.\u0020${content.trim()}",
                                fontSize = 16.sp,
                                color = Color.Black.copy(alpha = .6f),
                                modifier = Modifier
                                    .padding(vertical = 4.dp)
                                    .padding(start = 12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PropertyRow(title: String, content: String) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = title,
            fontSize = 18.sp,
            lineHeight = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )

        Text(
            text = content,
            fontSize = 16.sp,
            color = Color.Black.copy(alpha = .6f),
            modifier = Modifier
        )
    }
    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
}

private fun readBuildInfoProperties(context: Context): Properties? {
    val properties = Properties()
    try {
        context.assets.open("build_info.properties").use { inputStream ->
            properties.load(inputStream.reader(charset = Charsets.UTF_8))
        }
    } catch (e: IOException) {
        e.printStackTrace()
        return null
    }
    return properties
}