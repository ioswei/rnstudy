package com.sisyphe.framework.utils

import android.content.Context
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.jump.JumpConfig
import com.sisyphe.gaea.entity.StoreInfoEntity
import com.sisyphe.gaea.pojo.request.BrandDetailFilterType
import com.sisyphe.gaea.pojo.response.BookDetailBrandResponse
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

/**
 * 整合后跳转方法
 *
 * @param linkType 跳转类型（通过block回调到外部处理）
 * @param skipValue 跳转值
 * @param subSkipValue 附加跳转值
 * @param subSkipType 附加跳转类型(判断商品是文创还是图书)
 * @param skipName 跳转后页面标题
 * @param sourceName
 * @param sourceNameComponent
 * @param context
 * @param block
 */
fun jumpNewAction(
    linkType: String,
    skipValue: String? = "",
    subSkipValue: String? = "",
    subSkipType: String? = "",
    skipName: String? = "",
    sourceName: String = "",
    sourceNameComponent: String = "",
    context: Context? = null,
    block: (linkType: String) -> Unit = {}
) {
    val iJumpImpl = JumpConfig.getConfigMap()[linkType]
    iJumpImpl?.jumpTarget(linkType, skipValue, subSkipValue, subSkipType, skipName, sourceName, sourceNameComponent, context, block)
}

/**
 * 跳转到镜像店详情
 *
 * @param storeType
 * @param stationCode
 * @param questionCode
 * @param mirrorType
 * @param mirrorFrom
 */
fun jumpToMirrorDetail(
    storeType: StoreInfoEntity.StationType,
    stationCode: String,
    questionCode: String,
    mirrorType: String = ShareObject.MirrorType.NormalMirror.type,
    mirrorFrom: StoreInfoEntity.MirrorFrom = StoreInfoEntity.MirrorFrom.NORMAL
) {
    when (mirrorType) {
        ShareObject.MirrorType.NormalMirror.type -> {
            ARouter.getInstance().build(Router.ActivityScope.mirrorStoreHome)
                .withString(CommonConstant.BundleKey.STATION_CODE, stationCode)
                .withSerializable(CommonConstant.BundleKey.STORE_CURRENT_TYPE, storeType)
                .withSerializable(CommonConstant.BundleKey.JUMP_MIRROR_FROM, mirrorFrom)
                .navigation()
        }

        ShareObject.MirrorType.SuperMirror.type -> {
            ARouter.getInstance().build(Router.ActivityScope.winWillStoreHome)
                .withString(CommonConstant.BundleKey.STATION_CODE, stationCode)
                .withString(CommonConstant.BundleKey.QUESTION_CODE, questionCode)
                .withSerializable(CommonConstant.BundleKey.JUMP_MIRROR_FROM, mirrorFrom)
                .navigation()
        }

        ShareObject.MirrorType.TravelMirror.type -> {
            ARouter.getInstance().build(Router.ActivityScope.travelStoreHome)
                .withString(CommonConstant.BundleKey.STATION_CODE, stationCode)
                .withSerializable(CommonConstant.BundleKey.JUMP_MIRROR_FROM, mirrorFrom)
                .navigation()
        }
    }
}

/**
 * 跳转榜单详情
 *
 * @param rankType
 * @param parentId
 * @param childId
 */
fun jumpToBrandDetail(
    rankType: BookDetailBrandResponse.BookDetailBrandEntity.RankType,
    parentId: String = "",
    childId: String = ""
) {
    when (rankType) {
        BookDetailBrandResponse.BookDetailBrandEntity.RankType.REAL -> {
            ARouter.getInstance().build(Router.ActivityScope.hotBrandDetailActivity)
                .withSerializable(CommonConstant.BundleKey.RANK_TYPE, rankType)
                .navigation()
        }

        BookDetailBrandResponse.BookDetailBrandEntity.RankType.WEEK -> {
            ARouter.getInstance().build(Router.ActivityScope.hotBrandDetailActivity)
                .withSerializable(CommonConstant.BundleKey.RANK_TYPE, rankType)
                .navigation()
        }

        BookDetailBrandResponse.BookDetailBrandEntity.RankType.NEW -> {
            ARouter.getInstance().build(Router.ActivityScope.newBookBrandDetailActivity)
                .withString(CommonConstant.BundleKey.CATEGORY_CODE, parentId)
                .navigation()
        }

        BookDetailBrandResponse.BookDetailBrandEntity.RankType.SUBJECT -> {
            val themeId = try {
                parentId.toInt()
            } catch (ignore: Exception) {
                0
            }
            ARouter.getInstance().build(Router.ActivityScope.themeBrandDetailActivity)
                .withInt(CommonConstant.BundleKey.THEME_ID, themeId)
                .navigation()
        }

        BookDetailBrandResponse.BookDetailBrandEntity.RankType.YEAR -> {
            val rankYearId = try {
                parentId.toInt()
            } catch (ignore: Exception) {
                0
            }
            val rankYearSubId = try {
                childId.toInt()
            } catch (ignore: Exception) {
                0
            }
            ARouter.getInstance().build(Router.ActivityScope.annualBrandDetailActivity)
                .withInt(CommonConstant.BundleKey.RANK_YEAR_ID, rankYearId)
                .withInt(CommonConstant.BundleKey.CHILD_RANK_YEAR_ID, rankYearSubId)
                .navigation()
        }

        BookDetailBrandResponse.BookDetailBrandEntity.RankType.CATEGORY -> {
            ARouter.getInstance().build(Router.ActivityScope.categoryBrandDetailActivity)
                .withString(CommonConstant.BundleKey.CATEGORY_CODE, parentId)
                .withString(CommonConstant.BundleKey.CHILD_CATEGORY_CODE, childId)
                .navigation()
        }

        BookDetailBrandResponse.BookDetailBrandEntity.RankType.CULTURAL -> {
            // 文创榜单分享跳转}
            ARouter.getInstance().build(Router.ActivityScope.culturalMuseumBrandDetailActivity)
                .withSerializable(CommonConstant.BundleKey.CATEGORY_CURRENT_FILTER, BrandDetailFilterType.DAY)
                .navigation()
        }
    }
}
