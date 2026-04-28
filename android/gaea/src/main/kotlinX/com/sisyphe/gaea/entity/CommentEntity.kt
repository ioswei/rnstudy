package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 评论实体
 */
@Serializable
@Parcelize
data class CommentEntity(
        /**
         * 主键id
         */
        var id: String? = "",
        /**
         * 全部回复数
         */
        var allReply: Int? = 0,

        /**
         * 审核状态 （1 待审核； 2 审核通过； 3 审核拒绝）
         */
        var auditStatus: Int = 2,
        /**
         * 头像
         */
        var avatarUrl: String? = "",
        /**
         * 性别 UNKNOWN 未知| MALE 男| FEMALE女",
         */
        var gender: String? = "UNKNOWN",
        /**
         * 评论ID
         */
        var commentCode: String? = "",
        /**
         * 评价内容
         */
        var content: String? = "",
        /**
         * 创建时间
         */
        var createTime: String? = "",
        /**
         * 创建时间
         */
        var createTimeLong: Long? = 0,
        /**
         * 点赞时间
         */
        var thumbUpTime: String? = "",
        /**
         * 是否点赞 0点赞 1未点赞
         */
        var hasThumbsUp: Int? = 0,
        /**
         * 不显示原因
         */
        var hideReason: String? = "",
        /**
         * 昵称
         */
        var name: String? = "",
        /**
         * 用户身份认证信息
         */
        var userIdentityInfoResponses: MutableList<UserIdentityInfoEntity>? = null,
        /**
         * 父级评论
         */
        var parentDTO: CommentEntity? = null,
        /**
         * 一级评论评论
         */
        var oneLevelDTO: CommentEntity? = null,
        /**
         * 父级评论id 顶级评论父级id为0
         */
        var parentCode: String? = "0",
        /**
         * 手机号
         */
        var phone: String? = "",
        /**
         * 区号
         */
        var phoneAreaCode: String? = "",
        /**
         * 关联ID
         */
        var refId: String? = "",
        /**
         * 关联类型 1文章2阅历3商品4天地千问5文化活动6作家详情8书摘9书评15重磅
         */
        var refType: Int? = CommentRefType.REF_EMPTY.type,
        /**
         * 显示状态（前台） 1不显示 2显示 3仅对自己显示
         */
        var showStatus: Int? = 0,
        /**
         * 点赞数
         */
        var thumbsUp: Int? = 0,
        /**
         * 会员code
         */
        var userCode: String? = "",
        /**
         * 评价主体
         */
        var appCommentMainDTO: CommentObjEntity? = null,
        /**
         * 状态：1-正常（NORMAL）,2-冻结（DISABLE）， 0-注销（WRITE_OFF）
         */
        var status: String? = "NORMAL",
        /**
         * 评论等级
         */
        var commentLevel: String? = "1",
        /**
         * 二级评论列表
         */
        var childComments: MutableList<CommentEntity>? = null,
        /**
         * 列表中位置
         */
        var position: Int? = 0,

        /**
         * ip地址
         */
        var ipAddress: String = "",

        /**
         * 是否置顶（1：置顶 不传或者0为不置顶）
         */
        var top: Int = 0,

        /**
         * 是否加精（1：加精 不传或者0为不加精）
         */
        var adds: Int = 0,

        ) : Parcelable {

    /**
     * 是否是新增的
     */
    var isNewAdd: Boolean? = false

    /**
     * 是否展示更多按钮
     */
    var isShowMore: Boolean? = false

    /**
     * 是否官方认证账号
     */
    var isAttestation: Boolean? = false
        get() {
            return (((userIdentityInfoResponses?.filter { it.identityCode == "SF001" })?.size
                    ?: 0) > 0)
        }

    /**
     * 官方认证图标地址
     */
    var attestationIconUrl: String? = null
        get() {
            return userIdentityInfoResponses?.find { info -> info.identityCode == "SF001" }?.identityIconUrl
//            return "https://img1.baidu.com/it/u=2054686713,3247561317&fm=253&fmt=auto&app=120&f=JPEG?w=300&h=300"
        }
}

/**
 * 评论关联类型
 */
enum class CommentRefType(val type: Int, val describe: String) {
    // 1-文章;2-阅历;3-商品;4-天地千问;5-文化活动;6-作家详情;7-视频;8-书摘;9-书评;10-动态书单;11-阅读瞬间;15-重磅;
    REF_EMPTY(0, ""),
    REF_ARTICLE(1, "文章"),
    REF_EXPERIENCE(2, "阅历"),
    REF_COMMODITY(3, "商品"),
    REF_ASKED(4, "天地千问"),
    REF_CULTURAL(5, "文化活动"),
    REF_WRITER(6, "作家详情"),
    REF_VIDEO(7, "视频"),
    REF_BOOK_EXCERPTS(8, "书摘"),
    REF_REVIEW(9, "书评"),
    REF_DYNAMIC_BOOK_LISTS(10, "动态书单"),
    REF_READ_MOMENT(11, "阅读瞬间"),
    REF_HEAVY(15, "重磅"),
}

/**
 * 获取评论关联类型
 */
fun Int.getCommentRefType(): CommentRefType? {
    return CommentRefType.values().find { it.type == this }
}