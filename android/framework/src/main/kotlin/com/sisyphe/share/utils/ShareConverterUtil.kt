package com.sisyphe.share.utils

import android.content.Context
import android.text.SpannedString
import androidx.core.text.buildSpannedString
import com.sisyphe.framework.appendAuthorName
import com.sisyphe.framework.appendShareAuthorName
import com.sisyphe.gaea.entity.BookExtractCommentEntity
import com.sisyphe.gaea.entity.CommentEntity
import com.sisyphe.gaea.entity.CommentRefType
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.share.bean.ShareEnum
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.toolkit.covertStandPlayTime
import com.sisyphe.toolkit.urlDecode
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ShareConverterUtil {

    /**
     * 书摘分享数据转换器
     */
    fun bookDigestDataConverter(dataEntity: BookExtractCommentEntity): ShareObject {
        /****站内信（私信）、微信、朋友圈以及微博*****/
        //主标题：用户昵称（微信、朋友圈） 为你推荐了一篇书摘
        //副标题：书摘内容
        //书籍封面图
        /*+++++++++微博+++++++++*/
        //用户昵称为你推荐了一篇书摘
        //书籍封面图

        //用户信息
        val userName = dataEntity.reviewUser?.nickName
        val avatarUrl = dataEntity.reviewUser?.avatarUrl
        //评论信息
        val bookDigestBean = dataEntity.reviewAbstract
        val bookDigestId = bookDigestBean?.reviewId

        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA)
        val createTime = sdf.format(Date(bookDigestBean?.createTime ?: 0L))
        val bookDigestNote = bookDigestBean?.reviewContext
        val spuName = bookDigestBean?.reviewGoodsInfo?.appShowName
        val coverImageUrl = bookDigestBean?.reviewGoodsInfo?.appImgUrl
        val authorName = bookDigestBean?.reviewGoodsInfo?.authorName
        val pressName = bookDigestBean?.reviewGoodsInfo?.pressName

        val digestContent = bookDigestBean?.reviewTitle
        val sourceName = if ((bookDigestBean?.reviewGoodsInfo?.appShowName?.length ?: 0) > 12) {
            "${bookDigestBean?.reviewGoodsInfo?.appShowName?.subSequence(0, 10).toString()}..."
        } else {
            bookDigestBean?.reviewGoodsInfo?.appShowName
        }
        val digestSource = if (bookDigestBean?.pageNum.isNullOrEmpty()) {
            "摘自《${sourceName}》"
        } else {
            "摘自《${sourceName}》第${bookDigestBean?.pageNum}页"
        }

        // 分享链接(注意：该字段缺失或为空会导致无法调起微信)
        val shareUrl = bookDigestBean?.codePath

        val linkObject = ShareObject.LinkObject(
            linkUrl = shareUrl,//书摘分享链接"
            wechatTitle = "$userName 为你推荐了一篇书摘",
            momentsTitle = "$userName 为你推荐了一篇书摘",
            weiboTitle = "$userName 为你推荐了一篇书摘",
            desc = digestContent,
            coverUrl = coverImageUrl//书摘，书籍封面图
        )
        val personalLetterObject = ShareObject.PersonalLetterObject(
            type = ShareObject.MessageType.BookDigest,
            bookDigestObject = ShareObject.BookDigestObject(
                title = "为你推荐了一篇书摘",
                desc = digestContent,
                coverImageUrl = coverImageUrl,//书摘，书籍封面图
                codeId = bookDigestId,
            )
        )

        /**************生成海报**************/
        //设计给到分享海报图生成规则
        val normalObject = ShareObject.NormalObject(
            title = "$userName 为你推荐了一篇书摘",
            desc = digestContent,
            coverUrl = coverImageUrl,//书摘，书籍封面图
            posterType = ShareEnum.PosterType.BOOK_DIGEST
        )
        //用于海报的数据（仅用于海报，私信请处理PersonalLetterObject.bookDigestObject）
        val bookDigestObject = ShareObject.BookDigestObject(
            //公共部分
            title = "$userName 为你推荐了一篇书摘",
            desc = digestContent,
            coverImageUrl = coverImageUrl,//"书摘，书籍封面图",
            avatarUrl = avatarUrl,
            userName = userName,
            shareTime = createTime,
            spuName = spuName,
            authorName = authorName,
            pressName = pressName,
            //书摘部分
            digestContent = digestContent,
            digestSource = digestSource,
            digestNote = bookDigestNote,
            codeId = bookDigestId,//书评ID
            qrUrl = shareUrl
        )

        return ShareObject(
            qrUrl = shareUrl,
            linkUrl = shareUrl,
            stype = ShareEnum.SourceType.BOOK_DIGEST,
            normalObject = normalObject,
            linkObject = linkObject,
            personalLetterObject = personalLetterObject,
            bookDigestObject = bookDigestObject,
        )
    }

    /**
     * 视频分享数据转换器
     */
    fun videoDataConverter(dataEntity: BookExtractCommentEntity): ShareObject {
        // 数据转换
        val normalObject = ShareObject.NormalObject(
            title = dataEntity.reviewVideo?.videoTitle,
            desc = dataEntity.reviewVideo?.videoDescribe,
            coverUrl = dataEntity.reviewVideo?.videoImgUrl,
            posterType = ShareEnum.PosterType.VIDEO
        )

        val linkObject = ShareObject.LinkObject(
            wechatTitle = dataEntity.reviewVideo?.videoTitle,
            momentsTitle = dataEntity.reviewVideo?.videoTitle,
            weiboTitle = dataEntity.reviewVideo?.videoTitle,
            desc = dataEntity.reviewVideo?.videoDescribe,
            linkUrl = dataEntity.reviewVideo?.shareUrl,
            coverUrl = dataEntity.reviewVideo?.videoImgUrl,
            coverBt = null
        )

        val duration =
            covertStandPlayTime(dataEntity.reviewVideo?.videoDuration ?: 0L)
        val videoObject = ShareObject.VideoObject(
            videoId = dataEntity.reviewVideo?.videoId,
            coverImageUrl = dataEntity.reviewVideo?.videoImgUrl,
            title = dataEntity.reviewVideo?.videoTitle,
            desc = dataEntity.reviewVideo?.videoDescribe,
            duration = duration
        )

        val personalLetterObject =
            ShareObject.PersonalLetterObject(
                type = ShareObject.MessageType.Video,
                videoObject = videoObject
            )

        return ShareObject(
            stype = ShareEnum.SourceType.VIDEO,
            qrUrl = dataEntity.reviewVideo?.shareUrl,
            linkUrl = null,
            normalObject = normalObject,
            calendarObject = null,
            marketingObject = null,
            commentObject = null,
            userObject = null,
            linkObject = linkObject,
            personalLetterObject = personalLetterObject
        )
    }

    /**
     * 4.23阅读动态 分享数据
     */
    fun activityReadDynamicDataConverter(dataEntity: BookExtractCommentEntity): ShareObject {
        val user = ShareObject.UserObject(
            userName = dataEntity.reviewUser?.nickName,
            avatarUrl = dataEntity.reviewUser?.avatarUrl,
            gender = dataEntity.reviewUser?.gender,
            status = dataEntity.reviewUser?.status,
            userIdentityInfoResponses = dataEntity.reviewUser?.userIdentityInfoResponses
        )
        val isShowBook = dataEntity.readTrendsInfo?.goodsInfo != null
        val digest = ShareObject.BookDigestObject(
            isShowBook = isShowBook,
            coverImageUrl = dataEntity.readTrendsInfo?.goodsInfo?.appImgUrl,
            title = dataEntity.readTrendsInfo?.goodsInfo?.appShowName,
            pressName = dataEntity.readTrendsInfo?.goodsInfo?.pressName,
            authorName = dataEntity.readTrendsInfo?.goodsInfo?.authorName,
            commentTitle = dataEntity.readTrendsInfo?.activityTitle,
            commentContent = dataEntity.readTrendsInfo?.remarks,
            digestNote = dataEntity.readTrendsInfo?.seat,   //阅读动态 位置显示
            avatarUrl = dataEntity.readTrendsInfo?.trendsImage
        )
        return ShareObject(
            userObject = user,
            qrUrl = dataEntity.readTrendsInfo?.shareUrl,
            stype = ShareEnum.SourceType.ACTIVITY_READ_DYNAMIC,
            bookDigestObject = digest,
        )
    }

    /**
     * 4.23活动 书单分享数据
     */
    fun activityBooksDataConverter(dataEntity: BookExtractCommentEntity): ShareObject {
        val user = ShareObject.UserObject(
            userName = dataEntity.reviewUser?.nickName,
            avatarUrl = dataEntity.reviewUser?.avatarUrl,
            gender = dataEntity.reviewUser?.gender,
            status = dataEntity.reviewUser?.status,
            userIdentityInfoResponses = dataEntity.reviewUser?.userIdentityInfoResponses
        )
        val digest = ShareObject.BookDigestObject(
            coverImageUrl = dataEntity.readBookInfo?.bookListImage,
            title = dataEntity.readBookInfo?.activityTitle,
            commentContent = dataEntity.readBookInfo?.remarks,
        )
        return ShareObject(
            userObject = user,
            qrUrl = dataEntity.readBookInfo?.shareUrl,
            stype = ShareEnum.SourceType.ACTIVITY_BOOKS,
            bookDigestObject = digest,
            goodsInfoSize = dataEntity.readBookInfo?.goodsInfos!!.size,
        )
    }

    /**
     * 书评分享数据转换器
     */
    fun bookCommentDataConverter(dataEntity: BookExtractCommentEntity): ShareObject {
        /****站内信（私信）、微信、朋友圈以及微博*****/
        //主标题：用户昵称（微信、朋友圈） 为你推荐了一篇书评
        //副标题：书评内容
        //书籍封面图
        /*+++++++++微博+++++++++*/
        //用户昵称为你推荐了一篇书评 书评标题
        //书籍封面图

        //用户信息
        val userName = dataEntity.reviewUser?.nickName
        val avatarUrl = dataEntity.reviewUser?.avatarUrl
        //评论信息
        val bookCommentBean = dataEntity.reviewComment
        val bookCommentId = bookCommentBean?.reviewId
        val commentTitle = bookCommentBean?.reviewTitle
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA)
        val createTime = sdf.format(Date(bookCommentBean?.createTime ?: 0L))
        val bookCommentContext = bookCommentBean?.reviewContext
        val spuName = bookCommentBean?.reviewGoodsInfo?.appShowName
        val coverImageUrl = bookCommentBean?.reviewGoodsInfo?.appImgUrl
        val authorName = bookCommentBean?.reviewGoodsInfo?.authorName
        val pressName = bookCommentBean?.reviewGoodsInfo?.pressName

        // 分享链接(注意：该字段缺失或为空会导致无法调起微信)
        val shareUrl = bookCommentBean?.codePath

        val linkObject = ShareObject.LinkObject(
            linkUrl = shareUrl,// 书评分享链接
            wechatTitle = "$userName 为你推荐了一篇书评",
            momentsTitle = "$userName 为你推荐了一篇书评",
            weiboTitle = "$userName 为你推荐了一篇书评 $commentTitle",
            desc = commentTitle,//书评标题
            coverUrl = coverImageUrl//书评，书籍封面图
        )
        val personalLetterObject = ShareObject.PersonalLetterObject(
            type = ShareObject.MessageType.BookComment,
            bookDigestObject = ShareObject.BookDigestObject(
                title = "为你推荐了一篇书评",
                desc = commentTitle,//书评标题
                coverImageUrl = coverImageUrl,//书评，书籍封面图
                codeId = bookCommentId
            )
        )

        /**************生成海报**************/
        //设计给到分享海报图生成规则
        val normalObject = ShareObject.NormalObject(
            title = "$userName 为你推荐了一篇书评",
            desc = commentTitle,
            coverUrl = coverImageUrl,//书评，书籍封面图
            posterType = ShareEnum.PosterType.BOOK_COMMENT
        )
        //用于海报的数据（仅用于海报，私信请处理PersonalLetterObject.bookDigestObject）
        val bookDigestObject = ShareObject.BookDigestObject(
            //公共部分
            title = "$userName 为你推荐了一篇书评",
            desc = commentTitle,
            coverImageUrl = coverImageUrl,//"书评，书籍封面图",
            avatarUrl = avatarUrl,
            userName = userName,
            shareTime = createTime,
            spuName = spuName,
            authorName = authorName,
            pressName = pressName,
            //书评部分
            commentTitle = commentTitle,
            commentContent = bookCommentContext,
            codeId = bookCommentId,//书评ID
            qrUrl = shareUrl
        )


        return ShareObject(
            qrUrl = shareUrl,
            linkUrl = shareUrl,
            stype = ShareEnum.SourceType.BOOK_COMMENT,
            normalObject = normalObject,
            linkObject = linkObject,
            personalLetterObject = personalLetterObject,
            bookDigestObject = bookDigestObject,
        )
    }

    /**
     * 书评评论分享数据转换器(只有海报分享)
     */
    fun bookCommentSingleCommentDataConverter(dataEntity: CommentEntity): ShareObject {
        val avatarUrl = dataEntity.avatarUrl
        val userName = dataEntity.name
        val commentContent = dataEntity.content

        //分享链接
        val shareUrl = dataEntity.appCommentMainDTO?.shareUrl
        //书摘书评内容
        val commentObj = dataEntity.appCommentMainDTO

        //设计给到分享海报图生成规则
        val normalObject = ShareObject.NormalObject(
            posterType = ShareEnum.PosterType.BOOK_COMMENT_SINGLE_COMMENT
        )
        //用于海报的数据
        val singleCommentObject = ShareObject.SingleCommentObject(
            // 书摘和书评单条评论海报分享数据
            avatarUrl = avatarUrl,
            userName = userName,
            commentContent = commentContent,
            qrUrl = shareUrl,
            commentObj = commentObj
        )


        return ShareObject(
            qrUrl = shareUrl,
            linkUrl = shareUrl,
            stype = ShareEnum.SourceType.BOOK_COMMENT_SINGLE_COMMENT,
            normalObject = normalObject,
            singleCommentObject = singleCommentObject,
        )
    }

    /**
     * 书摘评论分享数据转换器(只有海报分享)
     */
    fun bookDigestSingleCommentDataConverter(dataEntity: CommentEntity): ShareObject {
        val avatarUrl = dataEntity.avatarUrl
        val userName = dataEntity.name
        val commentContent = dataEntity.content

        //分享链接
        val shareUrl = dataEntity.appCommentMainDTO?.shareUrl
        //书摘书评内容
        val commentObj = dataEntity.appCommentMainDTO

        //设计给到分享海报图生成规则
        val normalObject = ShareObject.NormalObject(
            posterType = ShareEnum.PosterType.BOOK_DIGEST_SINGLE_COMMENT
        )
        //用于海报的数据
        val singleCommentObject = ShareObject.SingleCommentObject(
            // 书摘和书评单条评论海报分享数据
            avatarUrl = avatarUrl,
            userName = userName,
            commentContent = commentContent,
            qrUrl = shareUrl,
            commentObj = commentObj
        )

        var url = ""
        when (dataEntity.appCommentMainDTO?.refType) {
            7 -> {
                url = dataEntity.appCommentMainDTO?.articleShowImgDTO?.homeImg ?: ""
            }

            2, 3, 5, 6 -> {
                url = dataEntity.appCommentMainDTO?.goodsImg ?: url
            }

            else -> {
                dataEntity.appCommentMainDTO?.articleShowImgDTO?.listImg?.let { img ->
                    val imgList = img.split(",")
                    if (imgList.isNotEmpty()) {
                        url = imgList[0]
                    }
                }
            }
        }

        val commentedObject = ShareObject.CommentObject.CommentedObject(
            dataEntity.appCommentMainDTO?.calendarDate ?: 0,
            dataEntity.appCommentMainDTO?.refType ?: 0,
            dataEntity.appCommentMainDTO?.title ?: "",
            url,
            dataEntity.appCommentMainDTO?.refId ?: ""
        )
        val commentorObject = ShareObject.CommentObject.CommentorObject(
            id = dataEntity.commentCode,
            avatarUrl = dataEntity.avatarUrl,
            gender = dataEntity.gender,
            userName = dataEntity.name,
            content = dataEntity.content,
            userCode = dataEntity.userCode,
            status = dataEntity.status,
            isAttestation = dataEntity.isAttestation,
            ipAddress = dataEntity.ipAddress,
            userIdentityInfoResponses = dataEntity.userIdentityInfoResponses
        )
        val commentObject = ShareObject.CommentObject(commentedObject, commentorObject)

        return ShareObject(
            qrUrl = shareUrl,
            linkUrl = shareUrl,
            stype = ShareEnum.SourceType.BOOK_DIGEST_SINGLE_COMMENT,
            normalObject = normalObject,
            singleCommentObject = singleCommentObject,
            commentObject = commentObject
        )
    }

    /**
     * 书摘评论分享数据转换器(只有海报分享)
     */
    fun normalSingleCommentDataConverter(dataEntity: CommentEntity): ShareObject {
        //用于海报的数据
        var singleCommentObject: ShareObject.SingleCommentObject? = null
        var url = ""
        when (dataEntity.appCommentMainDTO?.refType) {
            CommentRefType.REF_VIDEO.type -> {
                url = dataEntity.appCommentMainDTO?.review?.reviewVideo?.videoImgUrl ?: ""
            }

            CommentRefType.REF_EXPERIENCE.type,
            CommentRefType.REF_COMMODITY.type,
            CommentRefType.REF_CULTURAL.type,
            CommentRefType.REF_WRITER.type -> {
                url = dataEntity.appCommentMainDTO?.goodsImg ?: url
            }

            10, 11 -> {
                //用于海报的数据
                singleCommentObject = ShareObject.SingleCommentObject(
                    // 书摘和书评单条评论海报分享数据
                    commentObj = dataEntity.appCommentMainDTO
                )
            }

            CommentRefType.REF_HEAVY.type -> {
                url = dataEntity.appCommentMainDTO?.resourceUrl ?: url
            }

            else -> {
                dataEntity.appCommentMainDTO?.articleShowImgDTO?.listImg?.let { img ->
                    val imgList = img.split(",")
                    if (imgList.isNotEmpty()) {
                        url = imgList[0]
                    }
                }
            }
        }
        val commentedObject = ShareObject.CommentObject.CommentedObject(
            dataEntity.appCommentMainDTO?.calendarDate ?: 0,
            dataEntity.appCommentMainDTO?.refType ?: 0,
            dataEntity.appCommentMainDTO?.title ?: "",
            url,
            dataEntity.appCommentMainDTO?.refId ?: "",
            tag = dataEntity.appCommentMainDTO?.tag
        )
        val commentorObject = ShareObject.CommentObject.CommentorObject(
            id = dataEntity.commentCode,
            avatarUrl = dataEntity.avatarUrl,
            gender = dataEntity.gender,
            userName = dataEntity.name,
            content = dataEntity.content,
            userCode = dataEntity.userCode,
            status = dataEntity.status,
            isAttestation = dataEntity.isAttestation,
            ipAddress = dataEntity.ipAddress,
            userIdentityInfoResponses = dataEntity.userIdentityInfoResponses
        )
        val commentObject = ShareObject.CommentObject(commentedObject, commentorObject)
        return ShareObject(
            stype = ShareEnum.SourceType.COMMENT,
            qrUrl = dataEntity.appCommentMainDTO?.shareUrl ?: "",
            normalObject = null,
            singleCommentObject = singleCommentObject,
            commentObject = commentObject
        )
    }

    /**
     * 分享数据转换器
     *
     * @param isNew 是否是新商详
     */
    fun productDetailDataConverter(context: Context, goodsEntity: GoodsEntity, isNew: Boolean = false): ShareObject {
        val title = goodsEntity.spuShareTitle.ifEmpty { "${goodsEntity.appShowName}" }

        val description = goodsEntity.spuShareSubTitle.ifEmpty {
            var subTitle = goodsEntity.operatorRecommend
            if (subTitle == null || "" == subTitle) {
                subTitle = goodsEntity.editorRecommend
            }
            if (subTitle == null || "" == subTitle) {
                subTitle = goodsEntity.editorRecommend
            }
            if (subTitle == null || "" == subTitle) {
                subTitle = if (3 == goodsEntity.spuType) {
                    "我在西西弗发现了一件好物，快来看看吧！"
                } else {
                    "我在西西弗发现了一本好书，快来看看吧！"
                }
            }

            subTitle
        }

        val coverUrl = goodsEntity.spuShareImage.ifEmpty { goodsEntity.appImgUrl }
        val sharePosterImage = goodsEntity.spuPosterImage.ifEmpty { goodsEntity.appImgUrl }

        val posterType = if (3 == goodsEntity.spuType) {
            if (goodsEntity.spuPosterImage.isNotEmpty()) {
                ShareEnum.PosterType.STATIONERY_SINGLE
            } else {
                ShareEnum.PosterType.STATIONERY
            }
        } else {
            if (goodsEntity.spuPosterImage.isNotEmpty()) {
                ShareEnum.PosterType.BOOK_SINGLE
            } else {
                ShareEnum.PosterType.BOOK
            }
        }

        var shareUrl = goodsEntity.h5ShareSkuCodeUrl
        if (shareUrl != null) {
            shareUrl = shareUrl.urlDecode()
        }
        val linkObject = ShareObject.LinkObject(
            title,
            title,
            title,
            description,
            shareUrl,
            coverUrl
        )

        val normalObject = ShareObject.NormalObject(
            title = title,
            desc = goodsEntity.shareDigest,
            coverUrl = sharePosterImage,
            bitmaps = null,
            imageUrls = null,
            authorPress = createAuthorPress(goodsEntity),
            posterType = posterType,
            authorSpan = if (isNew) SpannedString(goodsEntity.authorSpan) else createShareAuthorPress(context, goodsEntity),
        )

        val goodObject = ShareObject.GoodObject(
            spuCode = goodsEntity.spuCode,
            spuType = goodsEntity.spuType,
            coverImageUrl = coverUrl,
            title = title,
            desc = description,
            price = "¥ " + goodsEntity.salePrice,
            author = goodsEntity.authorAdapter.appendAuthorName(),
            publish = goodsEntity.pressInfo.pressName
        )
        val personalLetterObject = ShareObject.PersonalLetterObject(
            type = ShareObject.MessageType.Product,
            goodObject = goodObject
        )

        return ShareObject(
            stype = ShareEnum.SourceType.PRODUCT,
            qrUrl = goodsEntity.h5ShareSkuCodeUrl,
            normalObject = normalObject,
            linkObject = linkObject,
            personalLetterObject = personalLetterObject
        )
    }

    /**
     * 生成作者和出版社字段
     */
    private fun createAuthorPress(goodsEntity: GoodsEntity): String {
        var authorPressVal = ""
        val pressVal = goodsEntity.pressInfo.pressName
        val authorVal = goodsEntity.authorAdapter.appendAuthorName()
        if (("" != authorVal && !"null".equals(authorVal, ignoreCase = true)) && ("" != pressVal) && !"null".equals(pressVal, ignoreCase = true)) {
            authorPressVal = "$authorVal·$pressVal"
        } else if ("" == authorVal || "null".equals(authorVal, ignoreCase = true)) {
            authorPressVal = pressVal
        } else if ("" == pressVal || "null".equals(pressVal, ignoreCase = true)) {
            authorPressVal = authorVal
        }
        if ("null".equals(authorPressVal, ignoreCase = true)) {
            authorPressVal = ""
        }
        return authorPressVal
    }

    /**
     * 商品分享海报时作者展示
     * 作者和发版社之间用"."隔开
     */
    private fun createShareAuthorPress(context: Context, goodsEntity: GoodsEntity): SpannedString {
        var authorPressVal = SpannedString("")
        val pressVal: String
        val pressInfo = goodsEntity.pressInfo
        pressVal = pressInfo.pressName
        val authorVal = goodsEntity.authorAdapter.appendShareAuthorName(context)
        if (("" != authorVal.toString() && !"null".equals(authorVal.toString(), ignoreCase = true)) && ("" != pressVal) && !"null".equals(pressVal, ignoreCase = true)) {
            authorPressVal = buildSpannedString {
                append(authorVal)
            }
        } else if ("" == authorVal.toString() || "null".equals(authorVal.toString(), ignoreCase = true)) {
            authorPressVal = buildSpannedString {
                append(pressVal)
            }
        } else if ("" == pressVal || "null".equals(pressVal, ignoreCase = true)) {
            authorPressVal = buildSpannedString {
                append(authorVal)
            }
        }
        return authorPressVal
    }
}