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
 * 个人首页-评论点赞
 */
class PersonalHomepageFabulousCommentViewModel @Inject constructor() : ViewModel() {

    @Inject
    lateinit var mProvider: CommentsProvider

    @Inject
    lateinit var mExecutor: IExecutor

    val mDataMutableLiveData = MutableLiveData<MutableList<CommentEntity>?>()
    private var mData = mutableListOf<CommentEntity>()
    var requestErrorLD = MutableLiveData<MutableList<Any>>()
    val mToastLD = MutableLiveData<String>()
    val mAdapterLD = MutableLiveData<Int>()

    // 界面显示条数
    val showNum = 5

    // 数据总数
    var totalNum = 0

    private var userCode: String? = null

    // 当前操作评论的角标
    private var editEntityPosition = 0

    fun initData(userCode: String?) {
        this.userCode = userCode
        mDataMutableLiveData.value = mData
    }


    fun getData() {
//        if (mData.size <= showNum) {
        var mUserCode = if (userCode == Cache.userInfo?.userCode) {
            null
        } else {
            userCode
        }
        val params = PersonalHomepageGetCommentsRequest(type = "2", userCode, beginNum = "0", pageSize = "${showNum * 2}")
        viewModelScope.launch {
            val data = mExecutor.run(PersonalHomepageCommentsResponse.serializer(), mProvider.getPersonalHomepageComment(params))
            data.errorResponse?.let {
                val value = mutableListOf<Any>()
                value.add(0)
                value.add(it)
                requestErrorLD.value = value
            }
            data.response?.let {
                mData.clear()
                mData.addAll(it.data.records)
                totalNum = it.data.total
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
                mData[editEntityPosition].hasThumbsUp = if (mData[editEntityPosition].hasThumbsUp == 0) 1 else 0
                if (mData[editEntityPosition].hasThumbsUp == 0) {
                    mData[editEntityPosition].thumbsUp?.let {
                        mData[editEntityPosition].thumbsUp = it + 1
                    }
//                    mToastLD.value = "点赞成功"
                } else {
                    mData[editEntityPosition].thumbsUp?.let {
                        mData[editEntityPosition].thumbsUp = it - 1
                    }
                }
                mAdapterLD.value = editEntityPosition
//                mDataMutableLiveData.value = mData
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