package com.sisyphe.mirror

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.PagerSnapHelper
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.leochuan.ScaleLayoutManager
import com.poseidon.Poseidon
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.entity.QuestionEntity
import com.sisyphe.mirror.adapter.WinWillQuestionAdapter
import com.sisyphe.mirror.event.RefreshQuestion
import com.sisyphe.mirror.viewModel.MirrorDetailViewModel
import com.sisyphe.mobile.databinding.LibMirrorActivityWinWillQuestionBinding
import com.sisyphe.share.ShareWinWillQuestionDialog
import com.sisyphe.share.bean.ShareEnum
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundDp
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import javax.inject.Inject

@Route(path = Router.ActivityScope.winWillQuestion, name = "问闻书店-天地千问")
@AndroidEntryPoint
class WinWillQuestionActivity : AppCompatActivity() {
    @Autowired(name = CommonConstant.BundleKey.STATION_CODE)
    @JvmField
    var stationCode: String? = null

    @Autowired(name = CommonConstant.BundleKey.QUESTION_ID)
    @JvmField
    var questionId: String? = null

    @Autowired(name = CommonConstant.BundleKey.QUESTION_CODE)
    @JvmField
    var questionCode: String? = null

    private lateinit var binding: LibMirrorActivityWinWillQuestionBinding
    private lateinit var snapHelper: PagerSnapHelper

    private lateinit var mAdapter: WinWillQuestionAdapter

    @Inject
    lateinit var viewModel: MirrorDetailViewModel

    private var currentIndex: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibMirrorActivityWinWillQuestionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        enableEdgeToEdge(statusBarStyle = SystemBarStyle.auto(darkScrim = Color.TRANSPARENT, lightScrim = Color.TRANSPARENT, detectDarkMode = { true }))
        ARouter.getInstance().inject(this)

        initView()
    }

    override fun onResume() {
        super.onResume()
        if (mAdapter.itemCount > currentIndex) {
            getCommentCount(mAdapter.getDataList()[currentIndex].id, currentIndex)
        }
    }

    override fun onPause() {
        super.onPause()
        if (currentIndex >= mAdapter.getDataList().size) return
        val question = mAdapter.getDataList()[currentIndex]
        Poseidon.putString(CommonConstant.SpKey.MIRROR_QUESTION_CODE, question.code)
        EventBus.getDefault().post(RefreshQuestion(question))
    }

    private fun initView() {
        binding.libMirrorActivityQuestionNaviBarBack.setRepeatClickListener { finish() }
        binding.libMirrorActivityQuestionNaviBarShare.setRepeatClickListener { shareQuestion(mAdapter.getDataList()[currentIndex]) }

        // 初始化recyclerview
        snapHelper = object : PagerSnapHelper() {
            override fun findTargetSnapPosition(layoutManager: RecyclerView.LayoutManager, velocityX: Int, velocityY: Int): Int {
                val position = super.findTargetSnapPosition(layoutManager, velocityX, velocityY)
                currentIndex = position
                val question = mAdapter.getDataList()[position]
                getCommentCount(question.id, position)
                return position
            }
        }
        val manager = ScaleLayoutManager(this, 20f.roundDp())
        manager.minScale = 0.8913f
        manager.infinite = true
        mAdapter = WinWillQuestionAdapter()
        mAdapter.setClickBlock { _, questionEntity ->
            ARouter.getInstance().build(Router.ActivityScope.allCommentsX)
                .withString(CommonConstant.BundleKey.CATEGORY_ID, questionEntity.id)
                .withInt(CommonConstant.BundleKey.COMMENT_REFTYPE, 4)
                .navigation()
        }

        binding.libMirrorWinWillQuestionRecycler.layoutManager = manager
        snapHelper.attachToRecyclerView(binding.libMirrorWinWillQuestionRecycler)
        binding.libMirrorWinWillQuestionRecycler.itemAnimator = null
        binding.libMirrorWinWillQuestionRecycler.adapter = mAdapter
        getQuestionList()
    }

    private fun getQuestionList() {
        viewModel.getQuestionList().observe(this) {
            it.response?.data?.let { it1 ->
                setDataList(it1)
            }
        }
    }

    private fun setDataList(arrayList: MutableList<QuestionEntity>) {
        if (binding.libMirrorWinWillQuestionRecycler.isComputingLayout) {
            binding.libMirrorWinWillQuestionRecycler.postDelayed({
                setDataList(arrayList)
            }, 50)
        } else {
            currentIndex = 0
            if (questionId == null && questionCode == null) {
                // 没有传入值,取本地浏览记录阀点
                val localQuestionCode = Poseidon.getString(CommonConstant.SpKey.MIRROR_QUESTION_CODE)
                for (i in 0 until arrayList.size) {
                    if (arrayList[i].code == localQuestionCode) {
                        currentIndex = i
                        break
                    }
                }
            } else if (questionId != null) {
                for (i in 0 until arrayList.size) {
                    if (arrayList[i].id == questionId) {
                        currentIndex = i
                        break
                    }
                }
            } else if (questionCode != null) {
                for (i in 0 until arrayList.size) {
                    if (arrayList[i].code == questionCode) {
                        currentIndex = i
                        break
                    }
                }
            }
            mAdapter.insertData(arrayList)
            binding.libMirrorWinWillQuestionRecycler.postDelayed({
                binding.libMirrorWinWillQuestionRecycler.scrollToPosition(currentIndex)
                getCommentCount(arrayList[currentIndex].id, currentIndex)
            }, 50)
        }
    }

    private fun getCommentCount(refId: String, position: Int) {
        viewModel.getAppMainCommentCount(4, refId).observe(this) {
            it.response?.data?.let { it1 ->
                mAdapter.getDataList()[position].commentNum = it1.toInt()
                mAdapter.notifyItemChanged(position)
            }
        }
    }

    private fun shareQuestion(question: QuestionEntity) {
        val normalObject = ShareObject.NormalObject(
            question.code,
            question.content,
            question.image,
            null,
            null,
            null,
            ShareEnum.PosterType.WINWILL
        )

        ShareWinWillQuestionDialog(
            ShareObject(
                ShareEnum.SourceType.MIRROR,
                question.shareUrl,
                question.shareUrl,
                normalObject,
                null,
                null,
                null,
                null
            ),
            null,
            this
        ) {}.open(supportFragmentManager)
    }
}