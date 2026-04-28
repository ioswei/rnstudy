package com.sisyphe.comments.viewModel

import android.content.Context
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.Cache
import com.sisyphe.framework.utils.jumpPersonal
import com.sisyphe.gaea.entity.CommentEntity
import com.sisyphe.gaea.exec.IExecutor
import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.pojo.request.CommentThumbUpRequest
import com.sisyphe.gaea.pojo.request.PersonalHomepageGetCommentsRequest
import com.sisyphe.gaea.pojo.response.PersonalHomepageCommentsResponse
import com.sisyphe.gaea.provider.CommentsProvider
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 我的点赞-评论点赞
 */
class PersonalFabulousCommentViewModel @Inject constructor() : ViewModel() {

    @Inject
    lateinit var mProvider: CommentsProvider

    @Inject
    lateinit var mExecutor: IExecutor

    val mDataMutableLiveData = MutableLiveData<MutableList<CommentEntity>?>()
    private var mData = mutableListOf<CommentEntity>()
    var requestErrorLD = MutableLiveData<MutableList<Any>>()
    val mToastLD = MutableLiveData<String>()
    val mAdapterLD = MutableLiveData<Int>()

    private var userCode: String? = null

    // 当前操作评论的角标
    private var editEntityPosition = 0
    private var pageIndex = 0
    private var pageSize = 20

    fun initData(userCode: String?) {
        this.userCode = userCode
        mDataMutableLiveData.value = mData
    }


    fun getData(type: Int) {
        pageIndex = if (type == 0) {
            0
        } else {
            mData.size
        }
        var mUserCode = if (userCode == Cache.userInfo?.userCode) {
            null
        } else {
            userCode
        }
        val params = PersonalHomepageGetCommentsRequest(type = "2", userCode, beginNum = "$pageIndex", pageSize = "$pageSize")
        viewModelScope.launch {
            val data = mExecutor.run(PersonalHomepageCommentsResponse.serializer(), mProvider.getPersonalHomepageComment(params))
            data.errorResponse?.let {
                val value = mutableListOf<Any>()
                value.add(0)
                value.add(it)
                requestErrorLD.value = value
            }
            data.response?.let {
                if (pageIndex == 0) {
                    mData.clear()
                }
                if (it.data.records.size > 0) {
                    mData.addAll(it.data.records)
                }
                mDataMutableLiveData.value = mData
            }
        }
    }

    /**
     * 点赞评论
     */
    fun fabulousComment(position: Int, entity: CommentEntity) {
        editEntityPosition = position
        val params = CommentThumbUpRequest(
            entity.commentCode
                ?: "", if (entity.hasThumbsUp == 0) "2" else "1"
        )
        viewModelScope.launch {
            val data = mExecutor.run(SuperResponse.serializer(), mProvider.delOrAddFabulousComment(params))
            data.errorResponse?.let {
                val value = mutableListOf<Any>()
                value.add(1)
                value.add(it)
                requestErrorLD.value = value
            }
            data.response?.let {
            }
        }
    }

    /**
     * 点击三个点
     */
    fun moreComment(position: Int, entity: CommentEntity) {
        editEntityPosition = position
    }

    fun delCommentSuccess() {
        mData.removeAt(editEntityPosition)
        mDataMutableLiveData.value = mData
    }

    /**
     * 进入评论详情
     */
    fun goCommentDetail(entity: CommentEntity) {
        ARouter.getInstance().build(Router.ActivityScope.oneCommentX)
            .withString(CommonConstant.BundleKey.COMMENT_ID, entity.commentCode)
            .withString(CommonConstant.BundleKey.CATEGORY_ID, entity.refId)
            .withInt(CommonConstant.BundleKey.COMMENT_REFTYPE, entity.refType ?: 1)
            .navigation()
    }

    /**
     * 进入用户主页
     */
    fun goPersonalHomepage(entity: CommentEntity, context: Context) {
        entity.userCode?.let { jumpPersonal(it, context) }
    }

}