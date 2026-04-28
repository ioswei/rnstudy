package com.sisyphe.comments.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.comments.holder.CommentAllOneContentFirstHolder
import com.sisyphe.comments.holder.CommentAllOneContentOtherHolder
import com.sisyphe.comments.holder.CommentBookCommentViewHolder
import com.sisyphe.comments.holder.CommentBookExtractViewHolder
import com.sisyphe.comments.holder.CommentDynamicBookListViewHolder
import com.sisyphe.comments.holder.CommentDynamicReadViewHolder
import com.sisyphe.comments.holder.CommentObjectViewHolder
import com.sisyphe.comments.holder.CommentSingleOneContentHolder
import com.sisyphe.comments.holder.CommentSingleTwoContentFirstHolder
import com.sisyphe.comments.holder.CommentSingleTwoContentMoreHolder
import com.sisyphe.comments.holder.CommentSingleTwoContentOtherHolder
import com.sisyphe.comments.holder.CommentSingleTwoNoDataHolder
import com.sisyphe.comments.holder.CommentStyleTwoViewHolder
import com.sisyphe.framework.databinding.LibCommentsItemCommentBookCommentBinding
import com.sisyphe.framework.databinding.LibCommentsItemCommentBookExtractBinding
import com.sisyphe.framework.databinding.LibCommentsItemCommentDynamicBookListBinding
import com.sisyphe.framework.databinding.LibCommentsItemCommentDynamicReadBinding
import com.sisyphe.framework.databinding.LibCommentsItemCommentObjectBinding
import com.sisyphe.framework.databinding.LibCommentsItemCommentStyleOneBinding
import com.sisyphe.framework.databinding.LibCommentsItemCommentStyleTwoBinding
import com.sisyphe.framework.databinding.LibCommentsItemNoDataBinding
import com.sisyphe.gaea.entity.BookExtractCommentEntity
import com.sisyphe.gaea.entity.CommentEntity
import com.sisyphe.gaea.entity.CommentObjEntity
import com.sisyphe.gaea.entity.CommentRefType

/**
 *
 * @param styleType 在哪里使用 0全部评论 1评论详情
 * @param themeType 主题样式 0白色主题 1黑色主题
 * @param objectType 关联类型 1文章2阅历3商品4天地千问5文化活动6作家详情7视频详情8书评9书摘
 */
class AllCommentAdapterX(
    var styleType: ShowStyle = ShowStyle.ALL_COMMENT,
    var themeType: ShowTheme = ShowTheme.THEME_WHITE,
    var objectType: CommentRefType = CommentRefType.REF_EMPTY,
    var sourceName: String = "",
    var refId: String? = null,
    var usePage: UsePage = UsePage.OTHER_PAGE
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    /**
     * 显示的内容集合
     */
    private var allList = mutableListOf<Any?>()

    /**
     * 评论对象（关联类型 1文章2阅历3商品4天地千问5文化活动6作家详情7视频详情）
     */
    var commentObject: MutableList<Any?> = mutableListOf()

    /**
     * 全部评论-评论列表
     */
    var allCommentItems: MutableList<CommentEntity> = mutableListOf()

    /**
     * 单条评论详情-一级评论
     */
    var singleCommentOneItems: MutableList<CommentEntity> = mutableListOf()

    /**
     * 单条评论详情-全部评论（折叠顶部）
     */
    var singleCommentTwoFoldTopItems: MutableList<CommentEntity> = mutableListOf()

    /**
     * 单条评论详情-全部评论（折叠底部）
     */
    var singleCommentTwoFoldBottomItems: MutableList<CommentEntity> = mutableListOf()

    /**
     * 单条评论详情-展开更多
     */
    var singleCommentFoldItems: MutableList<CommentEntity> = mutableListOf()

    /**
     * 高亮的位置
     */
    private var lightPosition: Int? = null

    private var mContext: Context? = null

    private var clickBlock: ((Int, Any, Int) -> Unit)? = null

    override fun getItemViewType(position: Int): Int {
        return when (val item = allList[position]) {
            is CommentEntity -> {
                if (styleType == ShowStyle.ALL_COMMENT) {
                    if (allCommentItems.isEmpty()) {
                        SINGLE_TWO_COMMENT_NO_DATA
                    } else {
                        when (item.commentLevel ?: "1") {
                            "1" -> {
                                if (allCommentItems[0].commentCode == item.commentCode) {
                                    ALL_ONE_COMMENT_CONTENT_FIRST
                                } else {
                                    ALL_ONE_COMMENT_CONTENT_OTHER
                                }
                            }

                            "2" -> ALL_TWO_COMMENT_CONTENT
                            else -> ALL_ONE_COMMENT_CONTENT_OTHER
                        }
                    }
                } else {
                    when {
                        (singleCommentOneItems.filter { comment -> comment.commentCode == item.commentCode }).isNotEmpty() -> SINGLE_ONE_COMMENT_CONTENT

                        (singleCommentTwoFoldTopItems.isNotEmpty() && singleCommentTwoFoldTopItems[0].commentCode == item.commentCode) ||
                                (singleCommentTwoFoldTopItems.isEmpty() && singleCommentFoldItems.isEmpty() &&
                                        singleCommentTwoFoldBottomItems.isNotEmpty() &&
                                        singleCommentTwoFoldBottomItems[0].commentCode == item.commentCode) -> SINGLE_TWO_COMMENT_CONTENT_FIRST

                        (singleCommentFoldItems.filter { comment -> comment.commentCode == item.commentCode }).isNotEmpty() -> SINGLE_TWO_COMMENT_CONTENT_MORE

                        (singleCommentTwoFoldTopItems.isEmpty() && singleCommentFoldItems.isEmpty() && singleCommentTwoFoldBottomItems.isEmpty()) -> SINGLE_TWO_COMMENT_NO_DATA

                        else -> SINGLE_TWO_COMMENT_CONTENT_OTHER
                    }
                }
            }

            is CommentObjEntity -> {
                COMMENT_OBJECT
            }

            is BookExtractCommentEntity -> {
                /* 0-全部,1-书评,2-书摘,3-视频,4-书单,5-阅读动态,可用值:1,2,3,4,5 */
                when (item.reviewType) {
                    1 -> {
                        COMMENT_OBJECT_BOOK_COMMENT
                    }

                    4 -> {
                        COMMENT_OBJECT_DYNAMIC_BOOK_LIST
                    }

                    5 -> {
                        COMMENT_OBJECT_DYNAMIC_READ
                    }

                    else -> {
                        COMMENT_OBJECT_BOOK_EXTRACT
                    }
                }
            }

            else -> {
                COMMENT_OBJECT
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        mContext = parent.context
        return when (viewType) {
            COMMENT_OBJECT -> {
                CommentObjectViewHolder(
                    mContext = parent.context,
                    styleType = styleType,
                    themeType = themeType,
                    objectType = objectType,
                    sourceName = sourceName,
                    binding = LibCommentsItemCommentObjectBinding.inflate(
                        LayoutInflater.from(
                            parent.context
                        ), parent, false
                    )
                )
            }

            COMMENT_OBJECT_BOOK_EXTRACT -> {
                CommentBookExtractViewHolder(
                    mContext = parent.context,
                    styleType = styleType,
                    themeType = themeType,
                    objectType = objectType,
                    sourceName = sourceName,
                    binding = LibCommentsItemCommentBookExtractBinding.inflate(
                        LayoutInflater.from(
                            parent.context
                        ), parent, false
                    )
                )
            }

            COMMENT_OBJECT_BOOK_COMMENT -> {
                CommentBookCommentViewHolder(
                    mContext = parent.context,
                    binding = LibCommentsItemCommentBookCommentBinding.inflate(
                        LayoutInflater.from(
                            parent.context
                        ), parent, false
                    )
                )
            }

            COMMENT_OBJECT_DYNAMIC_BOOK_LIST -> {
                CommentDynamicBookListViewHolder(
                    mContext = parent.context,
                    binding = LibCommentsItemCommentDynamicBookListBinding.inflate(
                        LayoutInflater.from(
                            parent.context
                        ), parent, false
                    )
                )
            }

            COMMENT_OBJECT_DYNAMIC_READ -> {
                CommentDynamicReadViewHolder(
                    mContext = parent.context,
                    binding = LibCommentsItemCommentDynamicReadBinding.inflate(
                        LayoutInflater.from(
                            parent.context
                        ), parent, false
                    )
                )
            }

            ALL_ONE_COMMENT_CONTENT_FIRST -> {
                CommentAllOneContentFirstHolder(
                    mContext = parent.context,
                    styleType = styleType,
                    themeType = themeType,
                    objectType = objectType,
                    binding = LibCommentsItemCommentStyleOneBinding.inflate(
                        LayoutInflater.from(parent.context),
                        parent,
                        false
                    ),
                    usePage = usePage
                )
            }

            ALL_TWO_COMMENT_CONTENT -> {
                CommentStyleTwoViewHolder(
                    mContext = parent.context,
                    styleType = styleType,
                    themeType = themeType,
                    objectType = objectType,
                    binding = LibCommentsItemCommentStyleTwoBinding.inflate(
                        LayoutInflater.from(parent.context),
                        parent,
                        false
                    )
                )
            }

            ALL_ONE_COMMENT_CONTENT_OTHER -> {
                CommentAllOneContentOtherHolder(
                    mContext = parent.context,
                    styleType = styleType,
                    themeType = themeType,
                    objectType = objectType,
                    binding = LibCommentsItemCommentStyleOneBinding.inflate(
                        LayoutInflater.from(parent.context),
                        parent,
                        false
                    )
                )
            }

            SINGLE_ONE_COMMENT_CONTENT -> {
                CommentSingleOneContentHolder(
                    mContext = parent.context,
                    styleType = styleType,
                    themeType = themeType,
                    objectType = objectType,
                    binding = LibCommentsItemCommentStyleOneBinding.inflate(
                        LayoutInflater.from(parent.context),
                        parent,
                        false
                    )
                )
            }

            SINGLE_TWO_COMMENT_CONTENT_FIRST -> {
                CommentSingleTwoContentFirstHolder(
                    mContext = parent.context,
                    styleType = styleType,
                    themeType = themeType,
                    objectType = objectType,
                    binding = LibCommentsItemCommentStyleOneBinding.inflate(
                        LayoutInflater.from(parent.context),
                        parent,
                        false
                    )
                )
            }

            SINGLE_TWO_COMMENT_CONTENT_MORE -> {
                CommentSingleTwoContentMoreHolder(
                    mContext = parent.context,
                    styleType = styleType,
                    themeType = themeType,
                    objectType = objectType,
                    binding = LibCommentsItemCommentStyleOneBinding.inflate(
                        LayoutInflater.from(parent.context),
                        parent,
                        false
                    )
                )
            }

            SINGLE_TWO_COMMENT_NO_DATA -> {
                CommentSingleTwoNoDataHolder(
                    mContext = parent.context,
                    styleType = styleType,
                    themeType = themeType,
                    objectType = objectType,
                    binding = LibCommentsItemNoDataBinding.inflate(
                        LayoutInflater.from(parent.context),
                        parent,
                        false
                    ),
                    usePage = usePage
                )
            }

            SINGLE_TWO_COMMENT_CONTENT_OTHER -> {
                CommentSingleTwoContentOtherHolder(
                    mContext = parent.context,
                    styleType = styleType,
                    themeType = themeType,
                    objectType = objectType,
                    binding = LibCommentsItemCommentStyleOneBinding.inflate(
                        LayoutInflater.from(parent.context),
                        parent,
                        false
                    )
                )
            }

            else -> {
                CommentSingleTwoContentOtherHolder(
                    mContext = parent.context,
                    styleType = styleType,
                    themeType = themeType,
                    objectType = objectType,
                    binding = LibCommentsItemCommentStyleOneBinding.inflate(
                        LayoutInflater.from(parent.context),
                        parent,
                        false
                    )
                )
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        themeType = if (objectType == CommentRefType.REF_ASKED) {
            ShowTheme.THEME_BLACK
        } else {
            ShowTheme.THEME_WHITE
        }
        val item = allList[position]
        when (holder) {
            is CommentObjectViewHolder -> {
                holder.bindingData(
                    entity = item as CommentObjEntity?,
                    commentObjectType = objectType
                )
            }

            is CommentBookExtractViewHolder -> {
                holder.bindData(entity = item as BookExtractCommentEntity) { type, entity ->
                    when (type) {
                        CommentBookExtractViewHolder.ClickType.TYPE_FALLOW -> {
                        }
                    }
                }

                holder.binding.libFrameworkItemCommentBookExtractRelatedContainer.setReviewEntity(item.bookCommentAndBookExtractRelatedResponse)
            }

            is CommentBookCommentViewHolder -> {
                holder.bindData(entity = item as BookExtractCommentEntity) { type, entity ->
                    when (type) {
                        CommentBookExtractViewHolder.ClickType.TYPE_FALLOW -> {
                        }
                    }
                }
                holder.binding.libFrameworkItemCommentBookCommentRelatedContainer.setReviewEntity(item.bookCommentAndBookExtractRelatedResponse)
            }

            is CommentDynamicBookListViewHolder -> {
                holder.bindData(entity = item as BookExtractCommentEntity) { type, entity ->
                    when (type) {
                        CommentBookExtractViewHolder.ClickType.TYPE_FALLOW -> {
                        }
                    }
                }
            }

            is CommentDynamicReadViewHolder -> {
                holder.bindData(entity = item as BookExtractCommentEntity) { type, entity ->
                    when (type) {
                        CommentBookExtractViewHolder.ClickType.TYPE_FALLOW -> {
                        }
                    }
                }
            }

            is CommentAllOneContentFirstHolder -> {
                holder.bindData(
                    entity = item as CommentEntity,
                    position = position,
                    commentObjectType = objectType
                )
                holder.setClickBlock(clickBlock)
            }

            is CommentStyleTwoViewHolder -> {
                holder.bindData(
                    entity = item as CommentEntity,
                    position = position,
                    allList = allList,
                    commentObjectType = objectType
                )
                holder.setClickBlock(clickBlock)
            }

            is CommentAllOneContentOtherHolder -> {
                holder.bindData(
                    entity = item as CommentEntity,
                    position = position,
                    commentObjectType = objectType
                )
                holder.setClickBlock(clickBlock)
            }

            is CommentSingleOneContentHolder -> {
                holder.bindData(
                    entity = item as CommentEntity,
                    position = position,
                    commentObjectType = objectType
                )
                holder.setClickBlock(clickBlock)
            }

            is CommentSingleTwoContentFirstHolder -> {
                holder.bindData(
                    entity = item as CommentEntity,
                    position = position,
                    lightPosition = lightPosition,
                    singleCommentOneItems = singleCommentOneItems,
                    commentObjectType = objectType
                )
                lightPosition = null
                holder.setClickBlock(clickBlock)
            }

            is CommentSingleTwoContentMoreHolder -> {
                holder.bindData(
                    entity = item as CommentEntity,
                    position = position,
                    singleCommentTwoFoldTopItems = singleCommentTwoFoldTopItems,
                    singleCommentOneItems = singleCommentOneItems,
                    commentObjectType = objectType
                )
                holder.setClickBlock(clickBlock)
            }

            is CommentSingleTwoContentOtherHolder -> {
                holder.bindData(
                    entity = item as CommentEntity,
                    position = position,
                    lightPosition = lightPosition,
                    commentObjectType = objectType
                )
                lightPosition = null
                holder.setClickBlock(clickBlock)
            }

            is CommentSingleTwoNoDataHolder -> {
                holder.bindData(
                    commentObjectType = objectType
                )
            }

        }
    }

    override fun getItemCount(): Int {
        allList.clear()
        commentObject.let { allList.addAll(it) }
        allCommentItems.let { allList.addAll(it) }
        singleCommentOneItems.let { allList.addAll(it) }
        singleCommentTwoFoldTopItems.let { allList.addAll(it) }
        if (singleCommentFoldItems.size > 0) {
            singleCommentFoldItems.let { allList.addAll(it) }
        }
        singleCommentTwoFoldBottomItems.let { allList.addAll(it) }
        if (styleType == ShowStyle.ALL_COMMENT) {
            // 添加全部评论无数据时展示的空对象
            if (allCommentItems.isEmpty()) {
                allList.add(CommentEntity())
            }
        } else if (styleType == ShowStyle.COMMENT_DETAILS) {
            // 添加评论详情二级评论无数据时展示的空对象
            if (singleCommentTwoFoldTopItems.isEmpty() && singleCommentFoldItems.isEmpty() && singleCommentTwoFoldBottomItems.isEmpty()) {
                allList.add(CommentEntity())
            }
        }

        return allList.size
    }

    fun setClickBlock(clickBlock: ((Int, Any, Int) -> Unit)) {
        this.clickBlock = clickBlock
    }

    /**
     * 全部评论整理评论数据
     */
    fun organizeCommentData(allComments: MutableList<CommentEntity>, oneLevelNum: Int = 0) {
        allCommentItems.clear()
        // 计算需要展示的二级评论的数量
        val showTwoLevelNum = if (oneLevelNum <= 5) {
            var num = allComments.size
            allComments.forEach { oneComment ->
                num += oneComment.childComments?.size ?: 0
            }
            if (num > 10) {
                5
            } else {
                10
            }
        } else if (oneLevelNum <= 10) {
            2
        } else {
            0
        }
        allComments.forEach { oneComment ->
            // 当前一级评论下展示二级评论的数量
            var nowShowTwoLevelNum = showTwoLevelNum
            oneComment.isShowMore = false
            allCommentItems.add(oneComment)
            if (!oneComment.childComments.isNullOrEmpty()) {
                // 计算当前一级评论下二级评论展示数量
                nowShowTwoLevelNum = if ((oneComment.childComments?.size ?: 0) > nowShowTwoLevelNum) {
                    // 计算本地新增评论数
                    nowShowTwoLevelNum + (oneComment.childComments?.filter { childComment -> childComment.isNewAdd == true }?.size
                        ?: 0)
                } else {
                    oneComment.childComments?.size ?: 0
                }
                if (nowShowTwoLevelNum > 0) {
                    val mIterator = oneComment.childComments?.iterator()
                    var index = 0
                    while (mIterator?.hasNext() == true) {
                        val twoComment = mIterator.next()
                        // 如果评论数量大于展示数量，就将多余的数据清除。否则加入展示列表
                        if (index >= nowShowTwoLevelNum) {
                            // 删除不需要展示的多余的二级评论
                            mIterator.remove()
                        } else {
                            twoComment.oneLevelDTO = oneComment
                            twoComment.isShowMore =
                                (index == (nowShowTwoLevelNum - 1) && nowShowTwoLevelNum < (oneComment.allReply
                                    ?: 0))
                            allCommentItems.add(twoComment)
                        }
                        index++
                    }
                } else {
                    // 如果不需要显示二级评论，且二级评论数大于0，则展示“查看更多按钮”
                    oneComment.isShowMore = (oneComment.allReply ?: 0) > 0
                }
            } else {
                // 如果不需要显示二级评论，且二级评论数大于0，则展示“查看更多按钮”
                oneComment.isShowMore = (oneComment.allReply ?: 0) > 0
            }
        }
    }

    /**
     * 评论详情计算高亮位置
     */
    fun calculationLightLocation(isLight: Boolean, lightCommentCode: String): Int? {
        if (isLight) {
            allList.forEach {
                if (it is CommentEntity) {
                    if (it.commentCode == lightCommentCode) {
                        lightPosition = allList.indexOf(it)
                    }
                }
            }
        }
        return lightPosition
    }

    companion object {
        /**
         * 评论对象
         */
        const val COMMENT_OBJECT = 1

        /**
         * 评论
         */
        const val COMMENT_CONTENT = 2

        /**
         * 点赞
         */
        const val COMMENT_ADD_FABULOUS = 3

        /**
         * 取消点赞
         */
        const val COMMENT_DEL_FABULOUS = 4

        /**
         * 回复
         */
        const val COMMENT_REPLY = 5

        /**
         * 显示更多弹框
         */
        const val COMMENT_SHOW_MORE = 6

        /**
         * 查看更多
         */
        const val COMMENT_LOAD_MORE = 7

        /**
         * 全部评论-一级评论-第一条
         */
        const val ALL_ONE_COMMENT_CONTENT_FIRST = 8

        /**
         * 全部评论-一级评论-非第一条
         */
        const val ALL_ONE_COMMENT_CONTENT_OTHER = 9

        /**
         * 全部评论-二级评论
         */
        const val ALL_TWO_COMMENT_CONTENT = 10

        /**
         * 评论详情-一级评论
         */
        const val SINGLE_ONE_COMMENT_CONTENT = 11

        /**
         * 评论详情-二级评论-第一条
         */
        const val SINGLE_TWO_COMMENT_CONTENT_FIRST = 12

        /**
         * 评论详情-二级评论-非第一条
         */
        const val SINGLE_TWO_COMMENT_CONTENT_OTHER = 13

        /**
         * 评论详情-二级评论-展开更多
         */
        const val SINGLE_TWO_COMMENT_CONTENT_MORE = 14

        /**
         * 全部评论-点击排序
         */
        const val COMMENT_SORT_ORDER = 15

        /**
         * 评论详情-二级评论-无数据
         */
        const val SINGLE_TWO_COMMENT_NO_DATA = 16

        /**
         * 评论对象-书摘
         */
        const val COMMENT_OBJECT_BOOK_EXTRACT = 17

        /**
         * 评论对象-书评
         */
        const val COMMENT_OBJECT_BOOK_COMMENT = 19

        /**
         * 评论对象-动态书单
         */
        const val COMMENT_OBJECT_DYNAMIC_BOOK_LIST = 20

        /**
         * 评论对象-阅读瞬间
         */
        const val COMMENT_OBJECT_DYNAMIC_READ = 21

    }

    /**
     * 展示主题
     */
    enum class ShowTheme(val value: Int, val describe: String) {
        THEME_WHITE(0, "白色主题"),
        THEME_BLACK(1, "黑色主题")
    }

    /**
     * 展示样式
     */
    enum class ShowStyle(val value: Int, val describe: String) {
        ALL_COMMENT(0, "全部评论"),
        COMMENT_DETAILS(1, "评论详情"),
    }

    /**
     * 使用页面
     */
    enum class UsePage(val value: Int, val describe: String) {
        OTHER_PAGE(0, "其他页面"),
        CALENDAR_ANIM(1, "动画阅历页"),
    }


}