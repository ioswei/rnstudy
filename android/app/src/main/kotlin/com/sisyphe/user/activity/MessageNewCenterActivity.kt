package com.sisyphe.user.activity

import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.OnScrollListener
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.MessageViewModel
import com.gaea.viewModel.UserViewModel
import com.poseidon.Poseidon
import com.sisyphe.framework.Cache
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibMessageMainLayoutBinding
import com.sisyphe.framework.dialog.RealNameAuthorizationDialog
import com.sisyphe.framework.event.RealNameAuthorizationEvent
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.framework.utils.jumpNewAction

import com.sisyphe.framework.utils.showCenterToast
import com.sisyphe.framework.widget.SwipeItemLayout
import com.sisyphe.gaea.entity.LinkEnums
import com.sisyphe.gaea.pojo.request.AllMessageCountRequest
import com.sisyphe.gaea.pojo.request.NoticeMessageRequest
import com.sisyphe.gaea.pojo.response.AllMessageNumResponse
import com.sisyphe.gaea.pojo.response.NoticeMessageResponse
import com.sisyphe.im.adapter.MenuAdapter
import com.sisyphe.im.adapter.MessageAdapter
import com.sisyphe.im.adapter.MessageAdapterEnum
import com.sisyphe.im.bean.MessageCenterContentBean
import com.sisyphe.im.bean.MessageMenuBean
import com.sisyphe.im.bean.MessageOfficeNum
import com.sisyphe.im.widget.MessageDialog
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import com.sisyphe.user.fragment.ValueCardFirstDialogFragment
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@Route(path = Router.ActivityScope.messageNotify, name = "消息中心")
@AndroidEntryPoint
class MessageNewCenterActivity : AppCompatActivity() {

    /**
     * 顶部按钮适配器
     */
    @Inject
    lateinit var menuAdapter: MenuAdapter

    @Inject
    lateinit var messageAdapter: MessageAdapter

    //未读消息合计
    private var total = 0

    //消息数量统计接口
    private var messageCountList: MutableList<AllMessageNumResponse.TagBean> = mutableListOf()

    //列表数据接口
    private var mList: MutableList<MessageCenterContentBean> = mutableListOf()

    //顶部按钮数据集合
    private var menuNames = arrayOf<String>()

    private lateinit var binding: LibMessageMainLayoutBinding

    private val messageViewModel: MessageViewModel by viewModels()

    private val userViewModel: UserViewModel by viewModels()

    //分页数据请求接口
    private var nowChoosePage = 1

    //置顶-顶部按钮数据集合
    private var messageMenuBeanTopList = mutableListOf<MessageMenuBean>()

    private var menuIcons = arrayOf(
        R.mipmap.lib_message_notice_icon,
        R.mipmap.lib_message_order_icon,
        R.mipmap.lib_message_comment_icon,
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibMessageMainLayoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setStatusBarColor(android.R.color.white)
        statusBarLightMode()

        ARouter.getInstance().inject(this)
        binding.libMessageMainLayoutNavBack.setOnClickListener {
            finish()
        }
        binding.libMessageMainLayoutRead.setOnClickListener { setRead() }
        menuNames = resources.getStringArray(R.array.lib_message_head_menu_tag)
        bindView()
        requestMessageCount()
    }

    /**
     * 设置消息已读
     */
    private fun setRead() {
        if (total == 0) {
            toast(getString(R.string.lib_message_no_message))
        } else {
            val dialog = MessageDialog(this)
            with(dialog) {
                this.listener = object : MessageDialog.OnDialogClickListener {
                    override fun onClick() {
                        //分两种 1.西西弗服务器消息 2.私聊消息
                        if (total != 0) {
                            messageViewModel.getAllReadMessage(
                                AllMessageCountRequest(
                                    arrayListOf(
                                        1,
                                        2,
                                        5,
                                        7,
                                        8,
                                        9
                                    )
                                )
                            ).observe(this@MessageNewCenterActivity) {
                                if (it.response != null) {
                                    refreshData()
                                }
                            }
                        }
                    }
                }
                show()
            }
        }
    }


    private fun bindView() {
        initHeadData()
        with(binding.libMessageIncludeListView) {
            setBackgroundColor(Color.WHITE)
            this.layoutManager = LinearLayoutManager(this@MessageNewCenterActivity)
            this.adapter = messageAdapter.apply {
                setData(mList)
                setOnItemDeleteListener { i, noticeBean ->
                    requestDeleteMsg(noticeBean, i)
                }
                setOnItemClickListener { _, noticeBean ->
                    requestReadMsg(noticeBean)
                }
            }

            addOnScrollListener(object : OnScrollListener() {

                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(recyclerView, dx, dy)
                    (recyclerView.layoutManager as LinearLayoutManager).apply {
                        val offset = recyclerView.computeVerticalScrollOffset()
                        if (offset > 10) {
                            binding.libMessageMainLayoutTop.visibility = View.VISIBLE
                        } else {
                            binding.libMessageMainLayoutTop.visibility = View.GONE
                        }
                    }
                }
            })

            addOnItemTouchListener(SwipeItemLayout.OnSwipeItemTouchListener(this@MessageNewCenterActivity))
        }

        with(binding.libMessageIncludeSmartRefresh) {
            setEnableLoadMore(true)
            setOnRefreshListener {
                refreshData()
            }

            setOnLoadMoreListener {
                nowChoosePage += 1
                requestNoticeMessage()
            }
        }
    }


    private fun initHeadData() {
        //顶部栏设置
        val messageMenuBeanList = mutableListOf<MessageMenuBean>()
        //初始化顶部栏数据
        for (index in menuNames.indices) {
            messageMenuBeanList.add(MessageMenuBean(menuNames[index], menuIcons[index]))
        }
        messageMenuBeanTopList.addAll(messageMenuBeanList)
        showTopData()
        mList.add(MessageCenterContentBean(MessageAdapterEnum.TYPE_MENU, messageMenuBeanList))
        mList.add(MessageCenterContentBean(MessageAdapterEnum.TITLE, MessageOfficeNum()))
    }


    private fun refreshData() {
        if (LoginJumpUtils.isLoginJump(this, false)) {
            binding.libMessageIncludeSmartRefresh.setEnableLoadMore(true)
            mList.clear()
            initHeadData()
            nowChoosePage = 1
            requestMessageCount()
        }
    }


    private fun requestReadMsg(bean: NoticeMessageResponse.NoticeBean) {
        if (LinkEnums.APP_MY_CARD_BAG.name == bean.linkType) {
            jumpMyCardPackages()
        } else {
            jumpNewAction(
                linkType = bean.linkType,
                skipValue = bean.url,
                skipName = bean.title,
                sourceName = "站内信页"
            )
        }
        messageViewModel.getReadMessage(bean.id)
    }

    private fun jumpMyCardPackages() {
        if (LoginJumpUtils.isLoginJump(this, false)) {
            allowJumpValueCard()
        }
    }

    /**
     * 判断是否允许跳转储值卡
     */
    private fun allowJumpValueCard() {
        userViewModel.getValueCardRecordInfo().observe(this) {
            if (it.errorResponse?.errorType == 401 || it.errorResponse?.errorType == 403) {
                //不处理
            } else if (it.response == null) {
                val isAllow = Poseidon.getBoolean(CommonConstant.SpKey.IS_VALUE_CARD_ALLOW)
                if (isAllow) {
                    valueCardAuthorization()
                } else {
                    showValueCardDialog()
                }
            } else {
                if (it.response?.data == false) {
                    showValueCardDialog()
                } else {
                    valueCardAuthorization()
                }
            }
        }
    }

    private fun showValueCardDialog() {
        val dialog = ValueCardFirstDialogFragment.instance()
        dialog.show(supportFragmentManager, object : ValueCardFirstDialogFragment.OnDialogListener {
            override fun onSure() {
                userViewModel.getValueCardReport().observe(this@MessageNewCenterActivity) {
                    it.response?.let {
                        Poseidon.putBoolean(CommonConstant.SpKey.IS_VALUE_CARD_ALLOW, true)
                    }
                }
                valueCardAuthorization()
            }

            override fun onCancel() {
//                finish()
            }

        })
    }

    /***
     * 储值卡实名认证
     */
    private fun valueCardAuthorization() {
        if (!Poseidon.getBoolean(CommonConstant.SpKey.SYSTEM_IS_ENABLEREALNAMEAUTHN)) {
            jumpValueCard()
            return
        }

        if (Cache.userInfo?.realNameAuth == true) {
            jumpValueCard()
        } else {
            //当前页面处于前台是才能调用
            RealNameAuthorizationDialog(
                RealNameAuthorizationDialog.RealNameAuthorizationShowType.CREATE,
                block = {
                    if (it == RealNameAuthorizationEvent.RealNameAuthorizationEventType.CREATE) {
                        valueCardAuthorization()
                    }
                },
                dissmissBlock = {
                    finish()
                }
            ).open(supportFragmentManager)
        }
    }

    /**
     * 跳转储值卡
     */
    private fun jumpValueCard() {
        userViewModel.getValueCardSwitch().observeForever {
            ARouter.getInstance()
                .build(Router.ActivityScope.cardPackages)
                .withFlags(1)
                .withBoolean(CommonConstant.BundleKey.SWITCH_SHOW, it.response?.data == true)
                .navigation()
        }
    }

    private fun requestDeleteMsg(bean: NoticeMessageResponse.NoticeBean, psotion: Int) {
        messageViewModel.deleteMessage(bean.id).observe(this) {
            if (it.response != null) {
                showCenterToast(this, getString(R.string.lib_message_delete_success))
                messageAdapter.deleteItem(psotion)
                if (messageAdapter.itemCount < 1) {
                    refreshData()
                }
            }
        }
    }


    /**
     * 请求消息数量，同步更新到我的列表页面和我的置顶页面
     */
    private fun requestMessageCount() {
        //1 官方消息  2 会员消息 5 订单消息  7 系统消息 8 评论我的 9点赞我的  10  关注
        messageViewModel.getAllMessageCount(AllMessageCountRequest(arrayListOf(1, 2, 5, 7, 8, 9)))
            .observe(this) {
                binding.libMessageIncludeSmartRefresh.finishRefresh()
                if (it.response != null) {
                    total = it.response?.data?.total ?: 0
                    messageCountList = it?.response?.data?.tagCounts ?: arrayListOf()
                    val menuList = mList[0].data as MutableList<MessageMenuBean>
                    for (index in 0 until menuList.size) {
                        menuList[index].count = 0
                    }
                    for (j in 0 until messageCountList.size) {
                        when (messageCountList[j].tag) {
                            2, 7 -> {
                                menuList[0].count += messageCountList[j].num
                            }

                            5 -> {
                                menuList[1].count = messageCountList[j].num
                            }

                            8, 9 -> {
                                menuList[2].count += messageCountList[j].num
                            }
                        }
                    }
                    val officeCount = mList[1].data as MessageOfficeNum
                    officeCount.conut = it?.response?.data?.tagCounts?.get(0)?.num ?: 0

                    //更新置顶数据
                    messageMenuBeanTopList.clear()
                    messageMenuBeanTopList.addAll(menuList)
                    menuAdapter.notifyDataSetChanged()

                    if (officeCount.conut != 0) {
                        binding.libMessageMenuHeadTopOfficeView.libMessageItemOfficialTitleLayoutCount.text =
                            String.format("%s", officeCount.conut)
                        binding.libMessageMenuHeadTopOfficeView.libMessageItemOfficialTitleLayoutCount.visibility =
                            View.VISIBLE
                        binding.libMessageMenuHeadTopOfficeView.libMessageItemOfficialTitleLayoutPoint.visibility =
                            View.VISIBLE
                    } else {
                        binding.libMessageMenuHeadTopOfficeView.libMessageItemOfficialTitleLayoutCount.visibility =
                            View.INVISIBLE
                        binding.libMessageMenuHeadTopOfficeView.libMessageItemOfficialTitleLayoutPoint.visibility =
                            View.INVISIBLE
                    }

                    initMessageData()
                } else {
                    toast(it.errorResponse?.errorMessage)
                }
            }
        requestNoticeMessage()
    }


    private fun requestNoticeMessage() {
        messageViewModel.getNoticeMessage(NoticeMessageRequest(nowChoosePage, 10, arrayListOf(1)))
            .observe(this) {
                finishSmartRefreshAnim()
                if (it.response != null) {
                    val officialList = it?.response?.data?.records
                    if (nowChoosePage == 1) {
                        if (officialList == null || officialList.size == 0) {
                            mList.add(MessageCenterContentBean(MessageAdapterEnum.TYPE_EMPTY, null))
                            binding.libMessageIncludeSmartRefresh.setEnableLoadMore(false)
                            return@observe
                        }
                    }

                    if (officialList != null) {
                        if (officialList.size < 10) {
                            binding.libMessageIncludeSmartRefresh.setEnableLoadMore(false)
                        }
                        officialList.forEach {
                            mList.add(
                                MessageCenterContentBean(
                                    MessageAdapterEnum.TYPE_OFFICIAL,
                                    it
                                )
                            )
                        }
                    }
                } else if (it.errorResponse != null) {
                    it.errorResponse?.let {
                        toast(it.errorMessage)
                    }
                }
                initMessageData()
            }
    }

    private fun finishSmartRefreshAnim() {
        binding.libMessageIncludeSmartRefresh.finishLoadMore()
        binding.libMessageIncludeSmartRefresh.finishRefresh()
    }


    /**
     * 显示置顶数据
     */
    private fun showTopData() {
        with(binding.libMessageMenuHeadTopListView) {
            layoutManager = GridLayoutManager(context, 3)
            adapter = menuAdapter.apply {
                setData(messageMenuBeanTopList)
            }
        }
    }

    private fun initMessageData() {
        messageAdapter.setData(mList)
    }
}

