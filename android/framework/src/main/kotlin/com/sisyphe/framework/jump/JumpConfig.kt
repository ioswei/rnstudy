package com.sisyphe.framework.jump

import com.sisyphe.framework.jump.impl.IJumpImpl
import com.sisyphe.gaea.entity.LinkEnums

/**
 * 使用方式：
 *  mStrategyMap[] = xxx()进行配置即可
 */
object JumpConfig {

    private val mStrategyMap = hashMapOf<String, IJumpImpl>()


    fun getConfigMap(): HashMap<String, IJumpImpl> {
        return mStrategyMap
    }


    /**
     * 添加策略
     */
    init {
        mStrategyMap[LinkEnums.EXTERNAL_LINK.name] = ExternalLink()
        mStrategyMap[LinkEnums.APP_INNER_GOOD_DETAIL.name] = AppInnerGoodDetail()
        mStrategyMap[LinkEnums.APP_INNER_BOOKLIST.name] = AppInnerBookList()
        mStrategyMap[LinkEnums.APP_INNER_GOOD_GROUP.name] = AppInnerGoodGroup()
        mStrategyMap[LinkEnums.APP_INNER_GOOD_CATEGORY.name] = AppInnerGoodCategory()
        mStrategyMap[LinkEnums.APP_CULTURAL_CLASSIFY.name] = AppCulturalClassify()
        mStrategyMap[LinkEnums.CORNER_GOOD_BOOK.name] = CornerGoodBook()
        mStrategyMap[LinkEnums.POPULAR_BOOK.name] = PopularBook()
        mStrategyMap[LinkEnums.THEME_TAG.name] = ThemeTag()
        mStrategyMap[LinkEnums.AUTHOR.name] = Author()
        mStrategyMap[LinkEnums.MARKETING_UTIL.name] = MarketingUtil()
        mStrategyMap[LinkEnums.SEARCH_RESULT.name] = SearchResult()
        mStrategyMap[LinkEnums.VIDEO_DETAIL.name] = VideoDetail()
        mStrategyMap[LinkEnums.SINGLE_ACTIVITY.name] = SingleActivity()
        mStrategyMap[LinkEnums.TOUR_ACTIVITY.name] = TourActivity()
        mStrategyMap[LinkEnums.APP_INNER_GET_COUPON.name] = AppInnerGetCoupon()
        mStrategyMap[LinkEnums.APP_INNER_TOPIC.name] = AppInnerTopic()
        mStrategyMap[LinkEnums.INTEGRAL_LOTTERY_ACTIVITY.name] = IntegralLotteryActivity()
        mStrategyMap[LinkEnums.PRODUCT_COLLECTION.name] = ProductCollection()
        mStrategyMap[LinkEnums.ACTIVITY.name] = Activity()
        mStrategyMap[LinkEnums.ORDER.name] = Order()
        mStrategyMap[LinkEnums.INTEGRAL_ORDER.name] = IntegralOrderDetail()
        mStrategyMap[LinkEnums.COMMENT.name] = Comment()
        mStrategyMap[LinkEnums.DELIVER_PENDING.name] = DeliverPending()
        mStrategyMap[LinkEnums.DELIVER_ALREADY.name] = DeliverAlready()
        mStrategyMap[LinkEnums.COMPLETE.name] = Complete()
        mStrategyMap[LinkEnums.COUPON.name] = Coupon()
        mStrategyMap[LinkEnums.ALL_THEME.name] = AllTheme()
        mStrategyMap[LinkEnums.AFTER_ORDER.name] = AfterOrder()
        mStrategyMap[LinkEnums.REPLENISH.name] = Replenish()
        mStrategyMap[LinkEnums.ACTIVITY_APPLY_SUCCESS.name] = ActivityApplySuccess()
        mStrategyMap[LinkEnums.INTEGRAL_MALL.name] = IntegralMall()
        mStrategyMap[LinkEnums.NONE.name] = None()
        mStrategyMap[LinkEnums.USER.name] = User()
        mStrategyMap[LinkEnums.CHILD_TOPIC_CATEGORY.name] = ChildTopicCategory()
        mStrategyMap[LinkEnums.CHILD_TOPIC_TAG.name] = ChildTopicTag()
        mStrategyMap[LinkEnums.BOOK_DIGEST.name] = BookDigest()
        mStrategyMap[LinkEnums.BOOK_COMMENT.name] = BookComment()
        mStrategyMap[LinkEnums.REVIEW_RESOURCES.name] = ReviewResources()
        mStrategyMap[LinkEnums.READING_REVIEW_RESOURCES.name] = ReadingReviewResources()
        mStrategyMap[LinkEnums.APP_CALENDAR.name] = AppCalendar()
        mStrategyMap[LinkEnums.APP_CHILD.name] = AppChild()
        mStrategyMap[LinkEnums.APP_ANIME.name] = AppAnime()
        mStrategyMap[LinkEnums.APP_ANIME_ACTIVITY_FLOOR_PAGE.name] = AppAnimeActivityFloorPage()
        mStrategyMap[LinkEnums.APP_CULTURAL_CREATIVITY.name] = AppCulturalCreativity()
        mStrategyMap[LinkEnums.APP_GENERAL_PAVILION.name] = AppGeneralPavilion()
        mStrategyMap[LinkEnums.APP_BOOK_DASH.name] = AppBookDash()
        mStrategyMap[LinkEnums.APP_SUBJECT_SEARCH.name] = AppSubjectSearchMyTheme()
        mStrategyMap[LinkEnums.APP_THEME_BOOK_SELECTION.name] = AppSubjectSearch()
        mStrategyMap[LinkEnums.APP_CUSTOMIZED.name] = AppCustomized()
        mStrategyMap[LinkEnums.APP_STORE_SEARCH_BOOK.name] = AppStoreSearchBook()
        mStrategyMap[LinkEnums.RANK.name] = Rank()
        mStrategyMap[LinkEnums.CATEGORY.name] = Category()
        mStrategyMap[LinkEnums.APP_YEAR_PRODUCT_COLLECTION.name] = AppYearProductCollection()
        mStrategyMap[LinkEnums.ACTIVITY_LINK.name] = ActivityLink()
        mStrategyMap[LinkEnums.APP_CONTENT_TOPIC.name] = AppContentTopic()
        mStrategyMap[LinkEnums.APP_MIRROR_STORE.name] = AppMirrorStore()
        mStrategyMap[LinkEnums.APP_PRESS.name] = AppPress()
        mStrategyMap[LinkEnums.APP_OFFLINE_ORDER.name] = AppOfflineOrder()
        mStrategyMap[LinkEnums.APP_SHOP_HOMEPAGE.name] = ShopHomePage()
        mStrategyMap[LinkEnums.FIXED_TYPE.name] = Fixed()
        mStrategyMap[LinkEnums.APP_HEAVYWEIGHT_RELEASE.name] = AppHeavyWeightRelease()
        mStrategyMap[LinkEnums.CHANNEL.name] = Channel()
        mStrategyMap[LinkEnums.APP_HEAVYWEIGHT_RELEASE_DETAIL.name] = HeavyWeightDetailPage()
        mStrategyMap[LinkEnums.CHILD_RANK.name] = ChildRank()
        mStrategyMap[LinkEnums.CHILD_TOPIC_CATEGORY_PAGE.name] = ChildTopicCategoryPage()
        mStrategyMap[LinkEnums.APP_ACTIVITY_LIST_PAGE.name] = GoodsPreferentialDetailPage()
        mStrategyMap[LinkEnums.APP_MY_CARD_BAG.name] = CardPackagePage()
        mStrategyMap[LinkEnums.APP_MAIN_CARD_DETAILS.name] = CardPackagePage()
        mStrategyMap[LinkEnums.APP_FAMILY_CARD_INVITATION_RECORD.name] = CardPackagePage()
        mStrategyMap[LinkEnums.APP_FAMILY_CARD_DETAILS.name] = CardPackagePage()
        mStrategyMap[LinkEnums.APP_LIST.name] = AppList()
        mStrategyMap[LinkEnums.APP_CLASSIFICATION.name] = AppClassification()
        mStrategyMap[LinkEnums.APP_NEW_USER_ZONE.name] = AppNewUserZone()
        mStrategyMap[LinkEnums.APP_CULTURAL_ACTIVITY_LIST.name] = AppCulturalActivityList()
        mStrategyMap[LinkEnums.APP_MY_DYNAMIC_QR_CODE.name] = AppMyDynamicQRCode()
        mStrategyMap[LinkEnums.APP_MY_POINTS.name] = AppMyPoints()
        mStrategyMap[LinkEnums.APP_MY_COLLECT.name] = AppMyCollect()
        mStrategyMap[LinkEnums.APP_AGG_PAGE.name] = AppAggPage()
//        mStrategyMap[LinkEnums.STORE_GOOD_DETAIL.name] = ShopDetailPage()
    }

}