package com.sisyphe.gaea.provider

import com.gaea.annotation.Cache
import com.gaea.annotation.CachePolicy
import com.gaea.annotation.ComposeSupport
import com.gaea.annotation.Provider
import com.gaea.annotation.ViewModel
import com.gaea.annotation.WithoutThreadSchedule
import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.entity.UserEntity
import com.sisyphe.gaea.pojo.read.request.VideoBrowseRequest
import com.sisyphe.gaea.pojo.read.request.VideoDetailCollectionThumbsRequest
import com.sisyphe.gaea.pojo.read.request.VideoDetailRequest
import com.sisyphe.gaea.pojo.read.response.VideoBrowseResponse
import com.sisyphe.gaea.pojo.read.response.VideoDetailResponse
import com.sisyphe.gaea.pojo.request.ActivityArticlePublisherRequest
import com.sisyphe.gaea.pojo.request.AddTrendsRequest
import com.sisyphe.gaea.pojo.request.ArticleCollectionListRequest
import com.sisyphe.gaea.pojo.request.ArticleFabulousListRequest
import com.sisyphe.gaea.pojo.request.CalendarEasterEggRecordRequest
import com.sisyphe.gaea.pojo.request.CalendarEasterEggRequest
import com.sisyphe.gaea.pojo.request.CheckHeavyWantedStatusRequest
import com.sisyphe.gaea.pojo.request.ClickReginRequest
import com.sisyphe.gaea.pojo.request.CollectionAndThumbRequest
import com.sisyphe.gaea.pojo.request.DragonWordExplainRequest
import com.sisyphe.gaea.pojo.request.FamilyCardRedPointCommitRequest
import com.sisyphe.gaea.pojo.request.GetVideoContentPushUserByIdRequest
import com.sisyphe.gaea.pojo.request.HeavyProductToggleWantedRequest
import com.sisyphe.gaea.pojo.request.OpenCheckInEasterEggRequest
import com.sisyphe.gaea.pojo.request.RateRequest
import com.sisyphe.gaea.pojo.request.RemoveReviewRequest
import com.sisyphe.gaea.pojo.request.ReviewInfoRequest
import com.sisyphe.gaea.pojo.request.TipOffReviewRequest
import com.sisyphe.gaea.pojo.request.VideoCollectionListRequest
import com.sisyphe.gaea.pojo.request.article.ArticleCollectionRequest
import com.sisyphe.gaea.pojo.request.article.ArticleThumbsRequest
import com.sisyphe.gaea.pojo.response.ActivityConfigResponse
import com.sisyphe.gaea.pojo.response.CalendarAchievementMainPosterResponse
import com.sisyphe.gaea.pojo.response.CalendarAnimActivityAllConfigResponse
import com.sisyphe.gaea.pojo.response.CalendarAnimActivityAnimResponse
import com.sisyphe.gaea.pojo.response.CalendarAnimActivityConfigResponse
import com.sisyphe.gaea.pojo.response.CalendarAnimGuideConfigResponse
import com.sisyphe.gaea.pojo.response.CalendarCheckRegionResponse
import com.sisyphe.gaea.pojo.response.CalendarDragonWordAchievementAccumulatedResponse
import com.sisyphe.gaea.pojo.response.CalendarDragonWordAchievementContinuousResponse
import com.sisyphe.gaea.pojo.response.CalendarDragonWordAchievementWallResponse
import com.sisyphe.gaea.pojo.response.CalendarEasterEggRecordResponse
import com.sisyphe.gaea.pojo.response.CalendarEasterEggResponse
import com.sisyphe.gaea.pojo.response.CheckHeavyWantedStatusResponse
import com.sisyphe.gaea.pojo.response.CheckUnlockDragonWordAchievementResponse
import com.sisyphe.gaea.pojo.response.CollectionArticleListResponse
import com.sisyphe.gaea.pojo.response.CollectionVideoListResponse
import com.sisyphe.gaea.pojo.response.CommonResponse
import com.sisyphe.gaea.pojo.response.CommonResponseX
import com.sisyphe.gaea.pojo.response.CommonResponseXX
import com.sisyphe.gaea.pojo.response.DragonWordExplainResponse
import com.sisyphe.gaea.pojo.response.FabulousArticleListResponse
import com.sisyphe.gaea.pojo.response.QueryFamilyCardGuideResponse
import com.sisyphe.gaea.pojo.response.QueryFamilyCardRedPointResponse
import com.sisyphe.gaea.pojo.response.ReviewInfoResponse
import com.sisyphe.gaea.pojo.response.ReviewOpenMenuResponse
import com.sisyphe.gaea.pojo.response.ReviewThumbCollectResponse
import com.sisyphe.gaea.pojo.response.SingleReviewResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

@Provider
@ViewModel
interface ReadApi {

    /**
     * 主客态-获取收藏的文章(无权限查看返回200019状态码)
     */
    @POST("/app-application-common-api-v2/anonymous/interaction/query-collection-article-list")
    fun getCollectionArticle(@Body params: ArticleCollectionListRequest): Call<CollectionArticleListResponse>

    /**
     * 主客态-获取点赞的文章(无权限查看返回200019状态码)
     */
    @POST("/app-application-common-api-v2/anonymous/interaction/query-thumbs-article-list")
    fun getFabulousArticle(@Body params: ArticleFabulousListRequest): Call<FabulousArticleListResponse>

    /**
     * 文章收藏（取消、收藏）
     */
    @POST("/app-application-content-api-v2/content/article/article-collection")
    fun articleCollection(@Body request: ArticleCollectionRequest): Call<CommonResponse>

    /**
     * 文章点赞（取消、点赞）
     */
    @POST("/app-application-content-api-v2/content/article/article-thumb-up")
    fun articleFabulous(@Body request: ArticleThumbsRequest): Call<CommonResponse>

    /**
     * 增加统计
     */
    @POST("/app-application-common-api-v2/anonymous/common/rate/add-rate")
    fun addRate(@Body params: RateRequest): Call<SuperResponse>

    /**
     * 视频详情
     */
    @POST("/app-application-content-api-v2/anonymous/video/get-video-content-detail-by-id")
    @WithoutThreadSchedule
    fun videoDetail(@Body request: VideoDetailRequest): Call<VideoDetailResponse>

    /**
     * 获取视频热数据
     */
    @POST("/app-application-content-api-v2/anonymous/video/get-video-content-view-hot-by-id")
    @WithoutThreadSchedule
    fun videoBrowse(@Body request: VideoBrowseRequest): Call<VideoBrowseResponse>

    /**
     * 视频收藏
     */
    @POST("/app-application-content-api-v2/video/collect")
    @WithoutThreadSchedule
    fun videoDetailCollection(@Body request: VideoDetailCollectionThumbsRequest): Call<SuperResponse>

    /**
     * 视频点赞
     */
    @POST("/app-application-content-api-v2/video/thumbup")
    @WithoutThreadSchedule
    fun videoDetailThumbs(@Body request: VideoDetailCollectionThumbsRequest): Call<SuperResponse>

    /**
     * 视频收藏列表
     */
    @POST("/app-application-common-api-v2/anonymous/interaction/query-collection-video-content-list")
    @WithoutThreadSchedule
    fun myCollectionVideoList(@Body request: VideoCollectionListRequest): Call<CollectionVideoListResponse>

    /**
     * 新增阅读动态
     */
    @POST("/app-application-content-api-v2/anonymous/review/publisher/addTrends")
    fun addTrends(@Body request: AddTrendsRequest): Call<CommonResponseXX>

    /**
     * 收藏、取消收藏书评书摘
     */
    @POST("/app-application-content-api-v2/anonymous/review/tool/collectReviewTool")
    fun collectReviewTool(@Body request: CollectionAndThumbRequest): Call<ReviewThumbCollectResponse>

    /**
     * 点赞、取消点赞书评书摘
     */
    @POST("/app-application-content-api-v2/anonymous/review/tool/thumbsReviewTool")
    fun thumbsReviewTool(@Body request: CollectionAndThumbRequest): Call<ReviewThumbCollectResponse>

    /**
     * 书评书摘动态详情
     */
    @POST("/app-application-content-api-v2/anonymous/review/data/publicReviewInfo")
    @WithoutThreadSchedule
    fun getReviewInfo(@Body request: ReviewInfoRequest): Call<ReviewInfoResponse>

    /**
     * 书单阅读动态详情
     */
    @POST("/app-application-content-api-v2/anonymous/review/data/v2/publicReviewActivityInfo")
    fun getReviewActivityInfo(@Body request: ReviewInfoRequest): Call<ReviewInfoResponse>

    /**
     * 书评书摘动态详情
     */
    @POST("/app-application-content-api-v2/anonymous/review/tool/selectOpenMenu")
    @Cache(maxAge = 60 * 60 * 12, cachePolicy = CachePolicy.CACHE_ONLY)
    fun getOpenMenu(): Call<ReviewOpenMenuResponse>

    /**
     * 举报-书评/书摘
     */
    @POST("/app-application-content-api-v2/anonymous/review/tool/tipoff-review")
    fun tipOffReview(@Body param: TipOffReviewRequest): Call<SingleReviewResponse>

    /**
     * 删除书摘
     */
    @POST("/app-application-content-api-v2/anonymous/review/publisher/removeReview")
    fun removeReview(@Body param: RemoveReviewRequest): Call<SingleReviewResponse>

    /**
     * 获取视频详情作者信息
     */
    @POST("/app-application-content-api-v2/anonymous/video/get-video-content-push-user-by-id")
    fun getVideoContentPushUserById(@Body request: GetVideoContentPushUserByIdRequest): Call<CommonResponseX<UserEntity>>

    /**
     * 获取423活动配置信息
     */
    @POST("/app-application-content-api-v2/anonymous/read/book/getActivityConfig")
    @WithoutThreadSchedule
    fun getActivityConfig(): Call<ActivityConfigResponse>

    /**
     * 书单发布（423活动）
     */
    @POST("/app-application-content-api-v2/anonymous/review/publisher/addBookList")
    fun doAcivityArticlePublisher(@Body request: ActivityArticlePublisherRequest): Call<CommonResponseXX>

    /**
     * 首页重磅商品想要、取消想要
     *
     * @From 2.0.0
     */
    @POST("/app-application-mall-api-v2/anonymous/release-calendar/agg/wanted")
    fun doToggleHeavyProductWanted(@Body request: HeavyProductToggleWantedRequest): Call<SuperResponse>

    /**
     * 检查重磅商品想要状态
     *
     * @From 2.0.0
     */
    @POST("/app-application-mall-api-v2/anonymous/release-calendar/agg/wanted/info")
    fun checkWantedStatus(@Body request: CheckHeavyWantedStatusRequest): Call<CheckHeavyWantedStatusResponse>

    /**
     * 查询亲情卡飘红
     */
    @GET("/app-application-common-api-v2/floating/guide/query")
    fun queryFamilyCardRedPoint(): Call<QueryFamilyCardRedPointResponse>

    /**
     * 查询亲情卡引导
     */
    @GET("/app-application-common-api-v2/familyCard/queryPickUpGuide")
    fun queryFamilyCardGuide(): Call<QueryFamilyCardGuideResponse>

    /**
     *  开通亲情卡飘红引导确认
     */
    @POST("/app-application-common-api-v2/floating/guide/confirm")
    fun requestFamilyCardClickPoint(@Body request: FamilyCardRedPointCommitRequest): Call<SuperResponse>

    /**
     * 获取彩蛋内容
     */
    @POST("/app-application-content-api-v2/anonymous/calendar/play/method/activateBenefits")
    fun requestEasterEggContent(@Body request: CalendarEasterEggRequest): Call<CalendarEasterEggResponse>

    /**
     * 请求阅历配置
     */
    @POST("/app-application-content-api-v2/anonymous/calendar/play/method/queryGuideConfig")
    fun requestGuideConfig(): Call<CalendarAnimGuideConfigResponse>

    /**
     * 请求阅历龙字成就墙数据
     */
    @POST("/app-application-content-api-v2/anonymous/calendar/dragon/character/findLightingUpRecords")
    @ComposeSupport
    fun requestCalendarDragonWordAchievementWall(): Call<CalendarDragonWordAchievementWallResponse>

    /**
     * 请求活动配置
     */
    @POST("/app-application-content-api-v2/anonymous/calendar/play/method/checkActivity")
    fun requestActivityConfig(): Call<CalendarAnimActivityConfigResponse>

    /**
     * 请求阅历动画配置
     */
    @POST("/app-application-content-api-v2/anonymous/calendar/play/method/queryClickConfig")
    fun requestCalenderAnimConfig(): Call<CalendarAnimActivityAnimResponse>

    /**
     * 请求阅历签到成就页头部海报
     */
    @POST("/app-application-content-api-v2/anonymous/calendar/dragon/character/findHeadInfo")
    fun requestCalendarAchievementMainPoster(): Call<CalendarAchievementMainPosterResponse>

    /**
     * 请求阅历龙字连续成就数据
     */
    @POST("/app-application-content-api-v2/anonymous/calendar/dragon/character/findContinuousLighting")
    fun requestCalendarDragonWordAchievementContinuous(): Call<CalendarDragonWordAchievementContinuousResponse>

    /**
     * 请求阅历龙字累计成就数据
     */
    @POST("/app-application-content-api-v2/anonymous/calendar/dragon/character/findAccumulatedIllumination")
    fun requestCalendarDragonWordAchievementAccumulated(): Call<CalendarDragonWordAchievementAccumulatedResponse>

    /**
     * 打开连续签到神秘彩蛋
     */
    @POST("/app-application-content-api-v2/anonymous/calendar/dragon/character/receiveContinuousLightingMysteriousPrize")
    fun openContinuousCheckInEasterEgg(@Body request: OpenCheckInEasterEggRequest): Call<CalendarEasterEggResponse>

    /**
     * 打开累计签到神秘彩蛋
     */
    @POST("/app-application-content-api-v2/anonymous/calendar/dragon/character/receiveAccumulatedIlluminationPrize")
    fun openAccumulatedCheckInEasterEgg(@Body request: OpenCheckInEasterEggRequest): Call<CalendarEasterEggResponse>

    /**
     * 校验点击区域-点击时判断该区域是否能够获取福利
     */
    @POST("/app-application-content-api-v2/anonymous/calendar/play/method/checkRegion")
    fun requestCheckRegion(@Body param: ClickReginRequest): Call<CalendarCheckRegionResponse>

    /**
     * 请求活动配置
     */
    @POST("/app-application-content-api-v2/anonymous/calendar/play/method/preCheckAndQueryConfig")
    fun requestActivityAllConfig(): Call<CalendarAnimActivityAllConfigResponse>

    /**
     * 查询龙字解释文案（已解锁）
     */
    @POST("/app-application-content-api-v2/anonymous/calendar/dragon/character/findCalendarDragon")
    fun requestDragonWordExplainUnlocked(@Body request: DragonWordExplainRequest): Call<DragonWordExplainResponse>

    /**
     * 查询龙字解释文案（未点亮）
     */
    @POST("/app-application-content-api-v2/anonymous/calendar/dragon/character/findNoLitUpCalendarDragon")
    fun requestDragonWordExplainNoLitUp(@Body request: DragonWordExplainRequest): Call<DragonWordExplainResponse>

    /**
     * 解锁龙字成就
     */
    @POST("/app-application-content-api-v2/anonymous/calendar/dragon/character/litUp")
    fun unlockDragonWordAchievement(): Call<DragonWordExplainResponse>

    /**
     * 阅历彩蛋福利领取记录
     */
    @POST("/app-application-content-api-v2/calendar/claim/findClaimPage")
    @ComposeSupport
    fun calendarEasterEggRecordList(@Body request: CalendarEasterEggRecordRequest): Call<CalendarEasterEggRecordResponse>

    /**
     * 检测是否解锁龙字成就
     */
    @POST("/app-application-content-api-v2/anonymous/calendar/dragon/character/findIsLitUp")
    fun checkUnlockDragonWordAchievement(@Body request: DragonWordExplainRequest): Call<CheckUnlockDragonWordAchievementResponse>
}