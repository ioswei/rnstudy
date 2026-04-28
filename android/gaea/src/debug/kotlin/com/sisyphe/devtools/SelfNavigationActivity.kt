package com.sisyphe.devtools

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class SelfNavigationActivity : ComponentActivity() {

    private val selfNavigationViewModel: SelfNavigationViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.parseColor("#FFFF5722")

        setContent {
            Scaffold(topBar = { TapBar(onClick = { finish() }) }) {
                MainView(modifier = Modifier.padding(it))
                ModalDialog()
            }
        }
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        selfNavigationViewModel.initDatabase(this.application)
    }

}

private val json by lazy {
    Json {
        prettyPrint = false
        isLenient = true
        ignoreUnknownKeys = true
        encodeDefaults = true
        coerceInputValues = true
        useArrayPolymorphism = true
    }
}

private val prettyJson by lazy {
    Json {
        prettyPrint = true
        isLenient = true
        ignoreUnknownKeys = true
        encodeDefaults = true
        coerceInputValues = true
        useArrayPolymorphism = true
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TapBar(onClick: () -> Unit, selfNavigationViewModel: SelfNavigationViewModel = viewModel()) {
    val coroutineScope = rememberCoroutineScope()

    CenterAlignedTopAppBar(
        title = {
            Text(
                text = "自导航页面",
                fontSize = 20.sp,
            )
        },
        navigationIcon = {
            IconButton(
                onClick = { onClick() }
            ) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
            }
        },
        actions = {
            IconButton(
                onClick = {
                    coroutineScope.launch(Dispatchers.IO) {
                        selfNavigationViewModel.toggleModalDialogVisible()
                    }
                }
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
            }
        },
        modifier = Modifier.background(
            color = Color(0xFFFF5722)
        ),
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = Color(0xFFFF5722),
            navigationIconContentColor = Color.White,
            titleContentColor = Color.White,
            actionIconContentColor = Color.White
        )
    )
}

@Composable
private fun MainView(modifier: Modifier = Modifier, selfNavigationViewModel: SelfNavigationViewModel = viewModel()) {
    val moduleName = remember { selfNavigationViewModel.moduleName }
    val props = remember { selfNavigationViewModel.props }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        item {
            Row {
                TextField(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    value = moduleName.value,
                    singleLine = true,
                    keyboardActions = KeyboardActions(
                        onGo = {

                        },
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                    onValueChange = {
                        selfNavigationViewModel.updateModuleName(it)
                    },
                    suffix = {
                        AnimatedVisibility(
                            visible = moduleName.value.isNotEmpty(),
                            enter = scaleIn(),
                            exit = scaleOut()
                        ) {
                            IconButton(
                                modifier = Modifier.size(24.dp),
                                onClick = {
                                    coroutineScope.launch(Dispatchers.IO) {
                                        selfNavigationViewModel.saveHistory()

                                        withContext(Dispatchers.Main) {
                                            context.startActivity(Intent().apply {
                                                setClassName(context, "com.sisyphe.app.view.ReactContainerActivityForRN")
                                                putExtra("moduleName", moduleName.value)
                                            })
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    },
                    label = {
                        Text(
                            text = "请输入ReactNative页面模块名",
                            style = TextStyle(
                                fontSize = 14.sp
                            )
                        )
                    },
                    colors = TextFieldDefaults.colors().copy(focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent)
                )
            }

            Text(
                text = "请添加参数（optional）",
                color = Color.Black.copy(alpha = .6f),
                fontSize = 16.sp,
                modifier = Modifier.padding(top = 20.dp, start = 16.dp, end = 16.dp)
            )
        }

        itemsIndexed(props) { index, item ->
            Row(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
            ) {
                MyTextField(
                    value = item.key,
                    onValueChange = {
                        selfNavigationViewModel.updateProps(index = index, key = it)
                    },
                    placeHolder = "key"
                )

                Text(
                    text = " - ",
                    color = Color.Gray.copy(alpha = .6f),
                    fontSize = 20.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.align(Alignment.CenterVertically)
                )

                MyTextField(
                    value = item.value,
                    onValueChange = {
                        selfNavigationViewModel.updateProps(index = index, value = it)
                    },
                    placeHolder = "value"
                )

                IconButton(
                    modifier = Modifier
                        .align(Alignment.CenterVertically)
                        .padding(start = 8.dp),
                    onClick = {
                        selfNavigationViewModel.removeProps(index)
                    }
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = null,
                        tint = Color(0xFFC50000),
                    )
                }
            }
        }

        item {
            Icon(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .border(width = .5.dp, color = Color.Black.copy(alpha = .6f), shape = RoundedCornerShape(4.dp))
                    .padding(vertical = 6.dp)
                    .clickable {
                        selfNavigationViewModel.insertProps(Props())
                    },
                imageVector = Icons.Filled.Add,
                contentDescription = null,
                tint = Color.Black.copy(alpha = .6f)
            )
        }

        item {
            Text(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(top = 10.dp)
                    .scrollable(state = rememberScrollState(), orientation = Orientation.Vertical)
                    .fillMaxWidth()
                    .background(color = Color.Gray.copy(alpha = .2f), shape = RoundedCornerShape(8.dp))
                    .padding(20.dp),
                color = Color.Black,
                fontSize = 14.sp,
                text = prettyJson.encodeToString(props.toList()),
            )
        }
    }
}

@Composable
internal fun MyTextField(
    modifier: Modifier = Modifier,
    value: String,
    onValueChange: (String) -> Unit,
    placeHolder: String = ""
) {

    var valueMonitor by remember { mutableStateOf(value) }

    BasicTextField(
        modifier = modifier
            .width(128.dp)
            .padding(top = 0.dp, bottom = 0.dp),
        value = value.trim(),
        singleLine = true,
        onValueChange = {
            valueMonitor = it.trim()
            onValueChange(it.trim())
        },
        decorationBox = { innerTextField ->
            Box(
                modifier = Modifier
                    .height(42.dp)
                    .border(width = .5.dp, color = Color.Gray.copy(alpha = .6f), shape = RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (valueMonitor.trim().isEmpty() && placeHolder.trim().isNotEmpty()) {
                    Text(
                        text = placeHolder,
                        color = Color.Gray.copy(alpha = .6f),
                        fontSize = 14.sp,
                    )
                }
                innerTextField()
            }
        }
    )
}

@Composable
private fun ModalDialog(modifier: Modifier = Modifier, selfNavigationViewModel: SelfNavigationViewModel = viewModel()) {
    val modalDialogVisible = remember { selfNavigationViewModel.modalDialogVisible }
    val configuration = LocalConfiguration.current
    val coroutineScope = rememberCoroutineScope()
    val historyList = remember { selfNavigationViewModel.historyList }

    AnimatedVisibility(
        visible = modalDialogVisible.value,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Dialog(
            onDismissRequest = { },
            properties = DialogProperties(
                dismissOnBackPress = false,
                dismissOnClickOutside = false
            )
        ) {
            LazyColumn(
                modifier = modifier
                    .width((configuration.screenWidthDp * .9).dp)
                    .height((configuration.screenHeightDp * .9).dp)
                    .background(color = Color.White, shape = RoundedCornerShape(8.dp)),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "历史记录",
                            color = Color.Black.copy(alpha = .8f),
                            textAlign = TextAlign.Center,
                            fontSize = 22.sp,
                            fontWeight = FontWeight(700),
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.Center),
                        )
                        IconButton(
                            modifier = Modifier
                                .align(Alignment.TopEnd),
                            onClick = {
                                coroutineScope.launch(Dispatchers.IO) {
                                    selfNavigationViewModel.toggleModalDialogVisible()
                                }
                            }
                        ) {
                            Icon(imageVector = Icons.Filled.Close, contentDescription = null)
                        }
                    }
                }

                if (historyList.isNotEmpty()) {
                    itemsIndexed(historyList) { _, item ->
                        HistoryItem(item = item)
                    }
                } else {
                    item {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "暂无历史记录",
                                color = Color.LightGray,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }

    LaunchedEffect(modalDialogVisible.value) {
        if (modalDialogVisible.value) {
            launch(Dispatchers.IO) {
                selfNavigationViewModel.getAllHistoryList()
            }
        }
    }
}

@Composable
private fun HistoryItem(modifier: Modifier = Modifier, item: SelfNavigationHistoryItem, selfNavigationViewModel: SelfNavigationViewModel = viewModel()) {
    val coroutineScope = rememberCoroutineScope()

    Row(modifier = modifier.padding(top = 16.dp)) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "模块名：${item.moduleName}",
                fontSize = 16.sp,
                fontWeight = FontWeight(700),
                color = Color.Black.copy(alpha = .8f)
            )

            if (true == item.props?.isNotEmpty()) {
                Text(
                    text = "Props：${item.props}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight(400),
                    color = Color.Black.copy(alpha = .6f),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        IconButton(
            modifier = Modifier.align(Alignment.CenterVertically),
            onClick = {
                coroutineScope.launch(Dispatchers.IO) {
                    selfNavigationViewModel.deleteHistory(item.uid)
                }
            }
        ) {
            Icon(
                imageVector = Icons.Filled.Delete,
                contentDescription = null,
                tint = Color(0xFFC50000)
            )
        }
    }
}

class SelfNavigationViewModel : ViewModel() {

    private val selfNavigationHistoryDao = mutableStateOf<SelfNavigationHistoryDao?>(null)

    fun initDatabase(context: Context) {
        this.selfNavigationHistoryDao.value = selfNavigationHistoryDB(context).selfNavigationHistoryDao()
    }

    val historyList = mutableStateListOf<SelfNavigationHistoryItem>()

    fun getAllHistoryList() {
        this.historyList.clear()
        this.historyList.addAll(selfNavigationHistoryDao.value?.getAll() ?: arrayListOf())
    }

    private fun removeHistoryById(id: Int) {
        this.historyList.removeIf { it.uid == id }
    }

    fun saveHistory() {
        if (moduleName.value.isNotEmpty()) {
            selfNavigationHistoryDao.value?.insert(
                SelfNavigationHistoryItem(
                    moduleName = moduleName.value,
                    props = json.encodeToString(props.toList())
                )
            )
        }
    }

    fun deleteHistory(id: Int) {
        val count = selfNavigationHistoryDao.value?.delete(id)
        if ((count ?: 0) > 1) {
//            removeHistoryById(id)
            getAllHistoryList()
        }
    }

    val moduleName = mutableStateOf("")

    fun updateModuleName(moduleName: String) {
        this.moduleName.value = moduleName
    }

    val props = mutableStateListOf<Props>()

    fun insertProps(props: Props) {
        this.props.add(props)
    }

    fun updateProps(index: Int, key: String = "", value: String = "") {
        val props = this.props[index]
        if (key == "") {
            this.props[index] = Props(key = props.key, value = value)
        } else if (value == "") {
            this.props[index] = Props(key = key, value = props.value)
        }
    }

    fun removeProps(index: Int) {
        if (index in 0 until this.props.size) {
            this.props.removeAt(index)
        }
    }

    val modalDialogVisible = mutableStateOf(false)

    fun toggleModalDialogVisible() {
        this.modalDialogVisible.value = !this.modalDialogVisible.value
    }
}

@Serializable
data class Props(
    var key: String = "",
    var value: String = ""
)