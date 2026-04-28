package com.sisyphe.toolkit

object CommonConstant {

    /**
     * 图书类型常量
     */
    const val TYPE_BOOK = 1

    const val NOTIFICATION_CHANNEL = "Sisyphe"

    const val NOTIFICATION_CHANNEL_NAME = "西西弗"

    /**
     * 网页字体注入脚本
     */
    const val FONT_INJECT_SCRIPT =
        "javascript:!function(){s=document.createElement(\"style\");s.innerHTML=\"@font-face{font-family:'sisypheFont';src:url('**injection**/res/font/lego_internal_source_han_serif_cn_regular.otf');}.font-sisyphe{font-family:sisypheFont !important;}\";document.getElementsByTagName(\"head\")[0].appendChild(s)}();"

    const val WX_APP_ID = "wxe40ca4c5e31d20d8"

    const val WEIBO_APP_ID = "1714719419"

    /**
     * 在微博开放平台设置的授权回调页
     */
    const val REDIRECT_URL = "https://api.weibo.com/oauth2/default.html"

    /**
     * Sina scope
     */
    const val SCOPE = ("email,direct_messages_read,direct_messages_write,"
            + "friendships_groups_read,friendships_groups_write,statuses_to_me_read,"
            + "follow_app_official_microblog," + "invitation_write")

    /**
     * 软件版本号
     */
    const val EXTRA_VERSION_NAME = "MMKV_EXTRA_VERSION_NAME"

    /**
     * ANDROID_ID
     */
    const val ANDROID_ID = "MMKV_ANDROID_ID"

    /**
     * 是否有更新
     */
    const val EXTRA_HAVE_UPDATE = "MMKV_EXTRA_HAVE_UPDATE"

    /**
     * 用户协议版本
     */
    const val EXTRA_PROTOCOL_VERSION = "MMKV_EXTRA_PROTOCOL_VERSION"

    /**
     * 搜索商品点击 SpuCode记录
     */
    const val EXTRA_SEARCH_SPU_CODE = "EXTRA_SEARCH_SPU_CODE"

    /**
     * 综合搜索猜你喜欢页码记录
     */
    const val EXTRA_SEARCH_GUESS_WHAT_PAGE_NUM = "EXTRA_SEARCH_GUESS_WHAT_PAGE_NUM"

    /**
     * 平台
     */
    const val PLATFORM_ANDROID = 2

    /**
     * 客服电话
     */
    const val CALL_PHONE = "023-63256028"

    const val APP_USER_AGENT = "app_sisyphe"

    // 购买限制数量
    const val BUY_LIMIT_COUNT = 999

    //用户登录信息
    const val APP_LOGIN_USER_INFO = "APP_LOGIN_USER_INFO"

    enum class SourceFrom {
        /**
         * 阅读计划列表
         */
        READING_PLAN_LIST,

        /**
         * 少儿馆首页
         */
        CHILDREN_HALL_INDEX
    }

    enum class Scene {
        PRINCE,
        SEC_KILL,
        ACTIVITY_LINK,
        SCIENCE_FICTION,
        MARKETING_TOOL
    }

    object Config {
        /**
         * 聚焦图
         */
        const val FOCUS_IMAGE = "FOCUS_IMAGE"

        /**
         * 字体主题模式
         */
        const val FONT_COLOR = "GALLERY_FONT_COLOR"
    }

    object Permission {
        const val PERMISSION_REQUEST_CODE_CAMERA = 4000
        const val PERMISSION_REQUEST_CALENDAR_WRITE = 5000
        const val PERMISSIONS_REQUEST_READ_EXTERNAL_STORAGE = 6000
    }

    object SpKey {
        const val PROXY_IP = "PROXY_IP"
        const val PROXY_PORT = "PROXY_PORT"
        const val PROXY_OPEN = "PROXY_OPEN"
        const val ENVIRONMENT_CONFIG = "ENVIRONMENT_CONFIG"

        const val NotoSerifSC_Bold = "NotoSerifSC-Bold"
        const val NotoSerifSC_Medium = "NotoSerifSC_Medium"
        const val NotoSerifSC_Regular = "NotoSerifSC_Regular"

        const val STT_TOKEN = "stt_token"
        const val STT_EXPIRED_TIME = "stt_expired_time"
        const val AREA_CODE = "area_code"
        const val USER_CODE = "user_code"
        const val LOGIN_INTERCETOR_CODE = "login_interceptor_code"//Interceptor
        const val LOGIN_PHONE = "login_phone"
        const val LOGIN_AREA_CODE = "login_area_code"
        const val AUTHORIZATION = "AUTHORIZATION"
        const val DEVICE_TOKEN = "DEVICE_TOKEN"
        const val PHONE = "phone"
        const val ACTIVITY_CONFIG_ENTRANCE = "activity_config_entrance"

        //少儿馆宝贝code
        const val BABYCODE = "baby_code"

        // 订单搜索记录
        const val ORDER_SEARCH_HISTORY = "orderSearchHistory"

        const val USER_INFO = "user_info"

        //问闻书店是否显示引导
        const val WIN_WILL_GUIDE_SHOW = "win_will_guide_show_tag"

        // 网络请求延迟时间(毫秒)
        const val NETWORK_DELAY_TIME = "network_delay_time"

        // 网络请求延迟活动是否开启
        const val NETWORK_DELAY_ACTIVITY_IS_START = "network_delay_activity_is_start"

        // App是否进入前台
        const val APP_IS_FOREGROUND = "app_is_foreground"

        const val CALENDAR_CONFIG_TIMESTAMP = "calendar_config_timestamp"

        const val CALENDAR_DRAGON_ACHIEVEMENT_CLOSE_BUTTON_IS_SHOWN = "calendar_dragon_achievement_close_button_is_shown"

        //问闻书店是否点击找书
        const val WIN_WILL_FIND_BOOK = "win_will_find_book"

        // 问闻书店热门请求第一次获取数据有效值（每次重启app后有效，请求后失效）
        const val ALLOW_SWTICH_TEN_HOT_THEME = "hot_theme_ten"

        //循环取值下标
        const val ALLOW_SWTICH_TEN_HOT_THEME_INDEX = "hot_theme_ten_index"

        //镜像店-天地千问阅读锚点
        const val MIRROR_QUESTION_CODE = "mirror_question_code"

        //积分过期提示时间记录
        const val INTEGRAL_EXPIRE_TIME = "integral_expire_time"
        const val INTEGRAL_EXPIRE_NOTIFY_SHOW = "integral_expire_notify_show"

        /**
         * 手机与服务器时间差（单位：秒； 正：手机时间快， 负：手机时间慢；使用手机时间减该时间差即标准时间）
         */
        const val SYSTEM_TIME_DURING_LOCAL_TIME = "SYSTEM_TIME_DURING_LOCAL_TIME"

        /**
         * 当前位置信息
         */
        const val LOCATION_ENTITY = "LOCATION_ENTITY"

        /**
         * 是否开启置灰模式
         */
        const val SYSTEM_IS_GRAY_STYLE = "SYSTEM_IS_GRAY_STYLE"

        /**
         * 是否是灰度用户
         */
        const val IS_AI_BETA_USER = "IS_AI_BETA_USER"

        /**
         * 是否跳转新商品详情页 true 跳转 false 不跳转
         */
        const val COMMODITY_MATERIAL_ROUTE = "commodity_material_route"

        /**
         * 是否开启实名认证
         */
        const val SYSTEM_IS_ENABLEREALNAMEAUTHN = "SYSTEM_IS_ENABLEREALNAMEAUTHN"

        //卡包协议是否同意
        const val IS_VALUE_CARD_ALLOW = "IS_VALUE_CARD_ALLOW"

        /**
         * 积分抽奖动画点击时间
         */
        const val INTEGRAL_ANIM_CLICK_TIME = "integral_anim_click_time"

        /**
         * 支付宝沙箱
         */
        const val SAND_BOX = "SAND_BOX"

        /**
         * 小王子来源埋点数据本地缓存
         */
        const val PRINCE_GIO_FROM_KEY = "PRINCE_GIO_FROM_KEY"

        /**
         * 数据分析配置
         */
        const val DATA_ANALYSIS_CONFIG = "DATA_ANALYSIS_CONFIG"

        /**
         * 坐标拾取系统对象
         */
        const val GPS_PICK_OBJECT = "GPS_PICK_OBJECT"

        /**
         * 地址拾取系统对象
         */
        const val ADDRESS_PICK_OBJECT = "ADDRESS_PICK_OBJECT"

        /**
         * 新用户登录礼包显示次数
         */
        const val NEW_USER_AWARD_SHOW_COUNT = "NEW_USER_AWARD_SHOW_COUNT"

        /**
         * 搜索门店信息
         */
        const val SELECT_STORE_INFO = "select_store_info"

        /**
         * 用户是否领过券
         */
        const val NEW_USER_AWARD_RECEIVE_AWARD = "_NEW_USER_AWARD_RECEIVE_AWARD"

        /**
         * 是否是从特定入口进入的登录
         */
        const val NEW_USER_AWARD_SHOW_RECEIVE_SUCCESS = "NEW_USER_AWARD_SHOW_RECEIVE_SUCCESS"

        /**
         * 附近无门店提示
         */
        const val NEAREST_MIRROR_EMPTY_TIPS_SHOWS = "NEAREST_MIRROR_EMPTY_TIPS_SHOWS"

        /**
         * 记录版本号
         */
        const val RECORDS_VERSION_NO = "records_version_no"

        /**
         * 派送地址
         */
        const val SHIPPING_ADDRESS = "SHIPPING_ADDRESS"

        /**
         * 派送区域
         */
        const val SHIPPING_AREA = "SHIPPING_AREA"

        /**
         * 用户显示开屏广告的日期
         */
        const val HAS_SHOW_AD_DAY = "HAS_SHOW_AD_DAY"

        /**
         * 用户是否显示过本地门店提示
         */
        const val HAS_SHOW_O2O_LOCAL_STORE_ALERT = "HAS_SHOW_O2O_LOCAL_STORE_ALERT"

        /**
         * 主题找书退出提醒
         */
        const val THEMESEARCHBOOKEXITALERT = "THEME_SEARCH_BOOK_EXIT_ALERT"

        /**
         * 记录首次登录协议内容
         */
        const val RECENT_PROTOCOL_DATA = "RECENT_PROTOCOL_DATA"

        /**
         * 记录首次使用新人券标识
         */
        const val RECENT_NEW_COUPON = "RECENT_NEW_COUPON"

        /**
         * 记录亲情卡提示
         */
        const val RECENT_NEW_FAMILY_CARD = "RECENT_NEW_FAMILY_CARD"

        /**
         * 是否同意协议
         */
        const val IS_AGREEMENT_PROTOCOL = "IS_AGREEMENT_PROTOCOL"

        /**
         * 当前阅历主页保存的主题
         */
        const val IS_CALENDAR_ANIM_THEME_NORM = "IS_CALENDAR_ANIM_THEME_NORM"

        /**
         * 阅历通知红点取消时间
         */
        const val CALENDAR_NOTICE_CANCEL_TIME = "CALENDAR_NOTICE_CANCEL_TIME"

        /**
         *阅历主页显示过有宝箱的时间
         */
        const val CALENDAR_OPEN_GUIDE_TIME = "CALENDAR_GUIDE_TIME"

        /**
         * 找相似，引导标记是否显示
         */
        const val GUIDE_SIMILARITY_OVER_SHOW = "GUIDE_SIMILARITY_OVER_SHOW"

        /**
         * 找相似，引导标记是否显示，长按后禁用引导提示
         */
        const val GUIDE_SIMILARITY_ENABLE = "GUIDE_SIMILARITY_ENABLE"

        /**
         * 购物袋选中记录
         */
        const val SHOPPING_BAG_RECORD_SELECT_STATE = "SHOPPING_BAG_RECORD_SELECT_STATE"

        /**
         * 记录会员码信息，方便下次打开快速显示
         */
        const val RECORD_USER_VIP_CODE = "RECORD_USER_VIP_CODE"

        /**
         * ai页面已经显示过定位弹窗
         */
        const val HAS_SHOW_LOCATION_ALERT = "HAS_SHOW_LOCATION_ALERT"

        /**
         * ai页面是否默认弹出键盘
         */
        const val AI_IS_SHOW_KEYBOARD = "AI_IS_SHOW_KEYBOARD"

        /**
         * 是否自动进入逛店详情
         */
        const val IS_AUTO_INTO_SHOP_AROUND_DETAIL = "IS_AUTO_INTO_SHOP_AROUND_DETAIL"

        /**
         * 自动进入逛店详情时间
         */
        const val AUTO_INTO_SHOP_AROUND_DETAIL_TIME = "AUTO_INTO_SHOP_AROUND_DETAIL_TIME"

        /**
         *是否显示自动进入逛店弹窗
         */
        const val IS_SHOW_AUTO_INTO_SHOP_AROUND_DETAIL_TIME_ALERT = "IS_SHOW_AUTO_INTO_SHOP_AROUND_DETAIL_TIME_ALERT"

    }

    object LoginType {
        const val OTHER: Int = -1//NORMAL
        const val OKY: Int = 0//一键登录
        const val SMS: Int = 1//短信验证码登录
        const val PWD: Int = 2//密码登录
        const val THIRD_WX: Int = 3//三方登录_微信
    }

    object GeettestValue {
        const val REQUEST_TYPE: String = "APP"
        const val DEVICE_TYPE: String = "ANDROID"
    }

    object LoginErrorCode {
        /**
         * 通用成功码
         */
        const val COMMON_SUCCESS: String = "200"

        /**
         * 已经授权
         */
        const val AUTHORIZATION_ERRO: String = "401"

        /**
         * 已经已登录
         */
        const val AUTHORIZATION_LOGINED_ERRO: String = "403"

        /**
         * 未绑定手机号
         */
        const val UN_BAND_PHONE_ERROR: String = "404"

        /**
         * 多次登录（3）失败，需要极体验
         */
        const val LOGIN_MORE_GEETTEST_ERROR = 200018

        /**
         * 已经绑定微信
         */
        const val BANDED_WX_ERROR: String = "200011"

        /**
         * 已经绑定手机号
         */
        const val BANDED_PHONE_ERROR: String = "200019"
    }

    object GeneralConfig {
        const val CONFIG_VIDEO = "config_video"
        const val SIMILARITY_SYSTEM_TIME = "similarity_system_time"
        const val SIMILARITY_SHOW_COUNT = "similarity_show_count"
        const val SIMILARITY_LONG_CLICK = "similarity_long_click"
    }

    object Args {
        const val TOKEN = "token"
        const val ARTICLE_ID = "articleId"
        const val BOOK_TITLE = "BOOK_TITLE"
        const val BOOK_SUB_TITLE = "BOOK_SUB_TITLE"
        const val BOOK_IMAGE = "BOOK_IMAGE"
        const val PAY_TYPE_ALIPAY = "C030"
        const val PAY_TYPE_WECHAT = "C031"
        const val PAY_TYPE_UNIFY_ALIPAY = "C042"
        const val PAY_TYPE_UNIFY_WECHAT = "C043"
        const val PAY_TYPE_YIBAO_ALIPAY = "C050"
        const val PAY_TYPE_YIBAO_WECHAT = "C049"
    }

    object BundleKey {
        const val IS_LIT_UP = "IS_LIT_UP"
        const val CONVERSATION_ID = "CONVERSATION_ID"
        const val SHOW_AI_HISTORY = "SHOW_AI_HISTORY"
        const val AI_HISTORY_DATA = "AI_HISTORY_DATA"
        const val UUID = "UUID"
        const val AI_CONVERSATION_ID = "AI_CONVERSATION_ID"
        const val SCENE = "scene"
        const val LOGIN_AREA_CODE = "login_area_code"
        const val LOGIN_PHONE_NUMBER = "login_phone_number"
        const val SMS_CODE = "sms_code"
        const val SMS_CODE_TOKEN = "sms_code_token"
        const val READING_PLAN_CODE = "readingPlanCode"
        const val READING_PLAN_NAME = "readingPlanName"
        const val BABY_CODE = "babyCode"
        const val PRODUCT_UUID = "PRODUCT_UUID"
        const val SHOW_SEARCH_BAR = "SHOW_SEARCH_BAR"
        const val SESSION_ID = "sessionId"
        const val ACTIVITY_ID = "activityId"
        const val DATA = "data"
        const val IS_REAL_NAME_APPLY = "is_real_name_apply"
        const val DISTANCE_CONTENT = "distance_content"
        const val CULTURE_INFO_SCENE = "culture_info_scene"
        const val OTHER_DATA = "otherData"
        const val CALENDAR_DATE = "calendarData"
        const val CALENDAR_TYPE = "calendarType"
        const val CALENDAR_IS_FROM_SCANNER = "calendarIsFromScanner"
        const val NEWAADDRESS = "newAddress"

        /**
         * 是否有收货地址
         */
        const val HAVE_ADDRESS = "haveAddress"
        const val ADDRESSMODEL = "addressModel"
        const val STYLE = "style"
        const val SHOPPINGCOUNT = "shoppingCount"
        const val CODE = "code"
        const val TURN_URL = "url"
        const val LOCAL_IMAGE_ID = "local_image_id"
        const val NEED_LOCATION = "NEED_LOCATION"
        const val IS_ONLY_SHOW = "isOnlyShow"
        const val NOTIFICATION_TYPE = "notification_type"
        const val NOTIFICATION_URL = "notification_url"
        const val ADDRESS_MODEL = "addressModel"
        const val ADDRESSID = "addressId"
        const val MEMBERCODE = "memberCode"
        const val ORDERNO = "orderNo"
        const val ORDER_DETAIL_ENTITY = "orderDetailEntity"
        const val LOGISTICS_TYPE = "logisticsType"
        const val IS_FIRST_SHOW_NEW_THEME_BOOK = "IS_FIRST_SHOW_NEW_THEME_BOOK"

        const val AFTER_SALE_ORDERNO = "afterSaleOrderNo"
        const val AFTER_SALE_ORDER_STATE = "afterSaleOrderState"
        const val COUPON_NUM = "couponNum"
        const val USEEDCOUPON_NUM = "usedCouponNum"
        const val OVERDEUCOUPON_NUM = "overdueCouponNum"
        const val POSITION = "position"
        const val CATEGORY_ID = "categoryId"
        const val IS_KEYBOARD = "isKeyboard"
        const val RANK_TYPE = "RANK_TYPE"
        const val RANK_YEAR_ID = "rank_year_id"
        const val CHILD_RANK_YEAR_ID = "child_rank_year_id"
        const val LEVEL = "level"
        const val TITLE = "title"
        const val SELECT_TAB = "select_tab"
        const val SELECT_TAB_SECOND = "select_tab_second"
        const val SOURCE_FROM_ROUTER = "sourceFromRouter"
        const val SOURCE_FROM = "sourceFrom"
        const val isIntoShopAround = "isIntoShopAround"
        const val SOURCE_FROM_COMPONENT = "sourceFromComponent"
        const val SOURCE_NAME = "sourceName"
        const val PRODUCT_SOURCE_FROM = "productSourceFrom"
        const val PRODUCT_CAMPAIGN_CODE = "campaignCode"
        const val IS_CHILDREN_HALL = "is_children_hall"
        const val PRODUCT_CAMPAIGN_FROM = "from"
        const val PRODUCT_WITH_SPU_CODE = "product_with_spu_code"
        const val PRODUCT_WITH_SPU_NAME = "product_with_spu_name"
        const val SPU_CODE = "spuCode"
        const val SPU_TYPE = "spuType"
        const val PRODUCT_WITH_SKU_CODE = "productWithSkuCode"
        const val PRODUCT_WITH_SHARE_NAVIGATOR = "productWithShareNavigator"
        const val PRODUCT_WITH_IMAGE_URL = "product_with_image_url"
        const val SHOP_AROUND_HEAVY_FROM = "shop_around_heavy_from"
        const val SHOP_AROUND_HEAVY_FROM_STATION_CODE = "SHOP_AROUND_HEAVY_FROM_STATION_CODE"
        const val SHOP_AROUND_DETAIL_FROM = "SHOP_AROUND_DETAIL_FROM"
        const val SHOP_AROUND_IS_NEED_SHOW_SETTING_PAGE = "SHOP_AROUND_IS_NEED_SHOW_SETTING_PAGE"
        const val SHOP_AROUND_HEAVY_FROM_SPU_CODE = "SHOP_AROUND_HEAVY_FROM_SPU_CODE"
        const val SHOP_AROUND_HEAVY_FROM_STATION_NAME = "SHOP_AROUND_HEAVY_FROM_STATION_NAME"
        const val SHOP_AROUND_DETAIL_FROM_PAGE = "SHOP_AROUND_DETAIL_FROM_PAGE"
        const val SHOP_AROUND_DETAIL_FROM_SOURCE_COMPONENT = "SHOP_AROUND_DETAIL_FROM_SOURCE_COMPONENT"
        const val SHOP_AROUND_DETAIL_FROM_BOOK_NAME = "SHOP_AROUND_DETAIL_FROM_BOOK_NAME"
        const val SHOP_AROUND_SPU_CODE = "shop_around_spu_code"
        const val IS_FIRST_ENTER_SCAN_LOOK_BOOK = "is_first_enter_scan_look_book"
        const val IS_FROM_TOURIST = "IS_FROM_TOURIST"
        const val IS_TODAY = "isToday"
        const val IS_THIS_YEAR = "isThisYear"
        const val HAS_EASTER_EGG = "hasEasterEgg"
        const val IS_OPEN_COMMENT = "isOpenComment"

        const val SHOW_PIC_LIST = "show_pic_list" // 展示图片界面->图片列表
        const val MEDIA_URL = "mediaUrl"
        const val IMG_LIST = "imgList"
        const val PIC_DISPLAY_MODE = "pic_display_mode" // 展示图片界面->图片展示方式
        const val PIC_INDICATOR_SHOW = "pic_indicator_show" // 展示图片界面->图片角标是否展示
        const val MEDIA_INDEX = "mediaIndex"
        const val MEDID_ENABLE_CLICKE = "MEDID_ENABLE_CLICKE"
        const val KEY_FRAME = "key_frame"
        const val KEY_WORD = "key_word"
        const val KEYWORDS = "keywords"
        const val PARCELABLE_OBJECT = "parcelableObject"
        const val PARCELABLE_OBJECT_1 = "parcelableObject1"
        const val SERIALIZABLE_OBJECT = "serializableObject"
        const val PARCELABLE_JSON = "parcelableJson"
        const val CHILD_CREATE_ORDER_INFO = "childCreateOrderInfo"
        const val CHILD_READING_PLAN_CODE = "childReadingPlanCode"
        const val PRESALE_ID = "presaleId"
        const val ADDRESS_ID = "addressId"
        const val NUM = "num"
        const val WINDOW_HEIGHT = "windowHeight"
        const val SIMPLE_SELECT = "simple_select"
        const val VIP_INTEGRAL = "VIP_INTEGRAL"
        const val FILTER_TIME = "filter_time"
        const val INTEGRAL_ORDER_CODE = "integralOrderCode"
        const val INTEGRAL_PRODUCT_CODE = "productCode"
        const val INTEGRAL_PRODUCT_NAME = "productName"
        const val INTEGRAL_PRODUCT_TYPE = "productType"
        const val INTEGRAL_PRODUCT_RULEID = "ruleId"
        const val INTEGRAL_MY_VAL = "validAmount"
        const val IS_BOOK = "isBook"
        const val IS_COMMOM_GOOD_DETAIL = "isCommonGoodDetail"
        const val SEARCH_SHADING = "searchShading"
        const val VIDEO_ID = "videoId"
        const val INJECT_TYPE = "Inject_Type"
        const val FRAGMENT_SCOPE = "fragment_scope"
        const val IS_GET_BACKGROUD_COLOR = "isGetBackgroudColor"
        const val PRODUCT_BANNER_VIEW_ID = "productBannerViewId"

        /**
         * 长按桌面 app logo
         */
        const val LONG_CLICK_APP_LOGO = "long_click_app_logo"

        /**
         * 长按app后，点击操作类型
         */
        const val LONG_CLICK_APP_LOGO_TYPE = "long_click_app_logo_type"

        const val SEARCH_PRESS_NAME = "searchPressName"
        const val SEARCH_PRESS_SEARCH_NAME = "searchPressSearchName"
        const val SEARCH_PRESS_SEARCH_TYPE = "searchPressSearchType"
        const val SCAN_ISBN = "scanISBN"

        /**
         *抽奖
         */
        const val IS_LUCKY_DRAW = "isLuckyDraw"

        /**
         *积分兑换
         */
        const val IS_INTEGRAL_EXCHANGE = "isIntegralExchange"

        //是否已经注销账号
        const val IS_LOGOUTED = "isLogouted"

        //是否驳回注销申请
        const val IS_REJECTED = "isRejected"

        // 评论-关联类型 1文章2阅历3商品4天地千问5文化活动6作家详情,7视频
        const val COMMENT_REFTYPE = "refType"
        const val COMMENT_SOURCE_FROM = "commentSourceFrom"
        const val COMMENT_ID = "commentCode"
        const val CATEGORY_INFO = "categoryInfo"
        const val CATEGORY_CODE = "categoryCode"
        const val CHILD_CATEGORY_CODE = "child_category_code"
        const val CATEGORY_RANK_FROM_STORE_DETAIL = "category_rank_from_store_detail"
        const val THEME_ID = "theme_id"
        const val CATEGORY_NAME = "categoryName"
        const val HOT_WORD_INFO = "hot_word_info"

        //主题找书动画一圈内数据
        const val THEME_BOOK_ONE_ROUND_DATA = "themeBookOneRoundData"

        //进入主题找书来源
        const val THEME_BOOK_ORIGIN = "themeBookOrigin"

        // 一级分类code
        const val FIRST_CATEGORY_CURRENT_CODE = "firstCategoryCurrentCode"

        // 一级分类名称
        const val FIRST_CATEGORY_CURRENT_NAME = "firstCategoryCurrentName"

        // 店铺类型（标准店/问闻店）
        const val STORE_CURRENT_TYPE = "storeCurrentType"

        // 店铺code
        const val STORE_CURRENT_CODE = "storeCurrentCode"

        // 店铺信息
        const val STORE_INFO_ENTITY = "storeInfoEntity"

        // 店铺区位code
        const val STORE_AREA_CURRENT_CODE = "storeAreaCurrentCode"

        // 当前分类code
        const val CATEGORY_CURRENT_CODE = "categoryCurrentCode"

        // 当前分类名称
        const val CATEGORY_CURRENT_NAME = "categoryCurrentName"

        // 当前分类筛选
        const val CATEGORY_CURRENT_FILTER = "categoryCurrentFilter"

        // 当前分类筛选(是否展示分类)
        const val CATEGORY_SHOW = "categoryShow"

        /**
         * 是否实名认证
         */
        const val REAL_NAME_AUTHORIZATION = "realNameAuthorization"

        // 当前产品code
        const val PRODUCT_CURRENT_CODE = "productCurrentCode"

        // 当前产品名称
        const val PRODUCT_CURRENT_NAME = "productCurrentName"

        // 商品列表
        const val PRODUCT_LIST = "product_list"

        // 当前商品分组code
        const val GROUP_CURRENT_CODE = "groupCurrentCode"

        // 当前商品分组名称
        const val GROUP_CURRENT_NAME = "groupCurrentName"

        // 当前位置经度
        const val CURRENT_LOCATION_LATITUDE = "currentLocationLatitude"

        // 当前位置纬度
        const val CURRENT_LOCATION_LONGITUDE = "currentLocationLongitude"

        // 店铺首页区域名称
        const val STORE_DETAILS_AREA_NAME = "storeDetailsAreaName"

        // 分类类型 1区位 2前台类目 3标签
        const val CATEGORY_TYPE = "categoryType"
        const val STATION_CODE = "stationCode"
        const val STATION_NAME = "stationName"
        const val CAN_SWITCH_STORE = "canSwitchStore"
        const val ISFROMSHOPAROUND = "isFromShopAround"
        const val QUESTION_CODE = "questionCode"
        const val QUESTION_ID = "questionId"
        const val PRE_PAY_DATA = "prePayData"
        const val JUMP_MIRROR_FROM = "jumpMirrorFrom"

        // 零元订单是否需要支付
        const val PRE_PAY_NEED_PAY = "prePayNeedPay"
        const val PRE_PAY_CODE = "payCode"
        const val PRE_PAY_TYPE = "payType"
        const val PRE_PAY_MONEY = "payMoney"
        const val PRE_PAY_TIME = "payTime"

        // 原始支付时长
        const val SYSTEM_CANCEL_DURATION = "systemCancelDuration"
        const val PRE_PAY_INTEGRAL = "payIntegral"

        //订单类型
        const val PRE_PAY_ORDER_TYPE = "payOrderType"

        // 订单交易模式
        const val ORDER_TRADE_MODEL = "orderTradeModel"

        const val IS_CALLBACK = "isCallback"

        // 订单确认页上级来源 0直接支付 1购物车 2满赠商品
        const val CONFIRM_FROM = "confirm_from"
        const val HYBRID_TITLE = "hybrid_title"
        const val HYBRID_URL = "url"
        const val ADDRESS_REQUEST_CODE = 1010//页，另外选择地址请求
        const val ADDRESS_BACK_EMPTY = 1011//地址管理，没有数据返回
        const val ADDRESS_BACK_NORMAL = 1012//地址管理，正常返回

        // 跳转商品列表/文章列表，是否显示切换
        const val SWITCH_SHOW = "isSwitchShow"

        // 我的卡包，是否点击绑定新卡按钮
        const val IS_CLICK_NEW_CARD_BUTTON = "isClickNewCardButton"

        // 跳转商品列表/文章列表 专题code
        const val TOPIC_CODE = "storeTopicCode"

        // 是否处理锚点
        const val DEAL_POINT = "isDealPoint"

        // 个人主页用户code
        const val PERSONAL_HOMEPAGE_USER_CODE = "personalHomepageUserCode"

        // 是否包含国家
        const val IS_INCLUDE_COUNTRY = "is_include_country"

        // 个人主页用户名称
        const val PERSONAL_HOMEPAGE_USER_NAME = "personalHomepageUserName"

        // 我的关注 1关注 2被关注
        const val PERSONAL_FOLLOW_INDEX = "personal_follow_index"

        // 设置当前选择的fragment 角标从0开始
        const val SET_CURRENT_ITEM_INDEX = "setCurrentItemIndex"

        // 从哪个activity/fragment进入的信息
        const val COME_FROM_INFO = "comeFromInfo"

        // 是否显示店铺信息
        const val SHOW_STORE_INFO = "showStoreInfo"

        // 镜像店（问闻书店）商品列表 TAGCODE
        const val MIRROR_TAG_CODE = "mirrorTagCode"

        // 商品活动code
        const val GOODS_ACTIVITY_CODE = "goodsActivityCode"

        // 商品数量
        const val GOODS_QUANTITY = "goodsQuantity"

        // 商品skuCode
        const val GOODS_SKU_CODE = "goodsSkuCode"

        // 商品是否是组合
        const val GOODS_IS_COMBO = "goodsIsCombo"

        // 商品活动
        const val GOODS_ACTIVITY = "goodsActivity"

        // 商品code列表
        const val GOODS_CODES = "goodsCodes"

        // 是否来自规格选择器顶部选择赠品
        const val IS_FROM_SPEC_TOP = "isFromSpecActivityTop"

        // 是否来自规格选择器,是否可以领取
        const val SPEC_TOP_UNABLE_SELECT = "SPEC_TOP_UNABLE_SELECT"

        // 商品规则活动code
        const val GOODS_ACTIVITY_RULE_CODE = "goodsActivityRuleCode"

        // 活动赠送商品数量限制 MutableList(角标 0:sku种类数量最大限制 1:sku种类数量最小限制 2:singleCategoryAmountMaxLimit 3:singleCategoryAmountMinLimit)
        const val ACTIVITY_GIFT_GOODS_NUM_AMOUNT = "activity_gift_goods_num_amount"

        // 活动的SKU列表
        const val ACTION_SKUS = "action_skus"

        // 商品规则活动statusType
        const val GOODS_ACTIVITY_STATUS_TYPE = "goodsActivityStatusType"

        const val INDEX = "index"

        // 作者信息
        const val AUTHOR_INFO = "authorInfo"

        // 作者ID
        const val AUTHOR_CODE = "authorCode"

        // 文化活动城市
        const val CULTURE_ACTIVITY_CITY = "culture_activity_city"

        // 修改用户昵称
        const val NICK_NAME_KEY = "nickName"

        //RN 模块名
        const val MODULE_NAME = "moduleName"

        const val INITIAL_PROPERTIES = "initialProperties"

        //RN 模块参数
        const val MODULE_PARAMS = "moduleParams"

        const val USER_EXT_INFO = "userExtInfo"

        // 编辑用户昵称类型（来源）
        const val NICK_NAME_SOURCE_KEY = "nickNameSourceKey"

        // 储值卡id
        const val STORED_VALUE_CARD_ID = "storedValueCardId"

        // 向前阅读-年龄
        const val FORWARD_READ_AGE = "forwardReadAge"

        // 向前阅读-标签code
        const val FORWARD_READ_TAG_CODE = "forward_read_tag_code"

        /**************************************少儿馆-分类-筛选***********/
        //是否展开筛选
        const val CHILDREN_CATEGORY_IS_COLLAPSING = "childrenCategoryIsCollapsing"

        //年龄
        const val CHILDREN_CATEGORY_AGE_CODE = "childrenCategoryAgeCode"

        //主题分类（一级）
        const val CHILDREN_CATEGORY_THEME_CODE = "childrenCategoryThemeCode"

        //主题子分类（二级）
        const val CHILDREN_CATEGORY_THEME_SUB_CODE = "childrenCategoryThemeSubCode"

        //主题子分类标签（三级）
        const val CHILDREN_CATEGORY_THEME_SUB_TAG_CODE = "childrenCategoryThemeSubTagCode"

        //主题分类无法确认的分类CODE（通用）
        const val CHILDREN_CATEGORY_COMMON_CODE = "childrenCategoryCommonCode"

        //主题分类无法确认的分类名称（通用）
        const val CHILDREN_CATEGORY_COMMON_NAME = "childrenCategoryCommonName"

        //主题分类商品列表自定义标题
        const val CHILDREN_CATEGORY_PRODUCT_LIST_CUSTOM_TITLE = "childrenCategoryProductListCustomTitle"

        // 是否锚点
        const val IS_ANCHOR_POINT = "isAnchorPoint"

        //新品（书）速递类型position
        const val NEW_BOOK_POSITION = "newBookPosition"

        // 锚点位置
        const val ANCHOR_POINT_POSITION = "anchorPointPosition"

        //是否触发了订阅主题提示
        const val IS_FIRST_USE_SUBSCRIPTION_THEME_BOOK = "IS_FIRST_USE_SUBSCRIPTION_THEME_BOOK"

        //是否已经订阅过主题
        const val IS_USED_SUBSCRIPTION_THEME_BOOK = "IS_USED_SUBSCRIPTION_THEME_BOOK"

        //主题列表页面是否提示过需要通知权限
        const val IS_FIRST_ALERT_PERMISSION_THEME_BOOK = "IS_FIRST_ALERT_PERMISSION_THEME_BOOK"

        //通用tab key
        const val TAB_KEY = "tab_key"

        //广告页面，广告实体
        const val AD_BEAN = "AD_BEAN"

        //逛店页面定位信息
        const val SHOP_AROUND_LOCATION_DATA = "SHOP_AROUND_LOCATION_DATA"

        //是否是自动进入的逛店页面
        const val SHOP_AROUND_IS_AUTO_INTO = "SHOP_AROUND_IS_AUTO_INTO"

        //逛店范围搜索页面
        const val SHOP_AROUND_SEARCH_DATA = "SHOP_AROUND_SEARCH_DATA"

        //镜像点广告ID
        const val AD_MIRROR_ID = "AD_MIRROR_ID"

        //楼层ID
        const val FLOOR_ID = "floorId"

        //楼层名称
        const val FLOOR_NAME = "floorName"

        //要求唤起跳转我的卡包
        const val JUMP_MY_CARD_PACKAGES = "JUMP_MY_CARD_PACKAGES"

        //新用户注册来源
        const val NEW_USER_REGISTER_SOURCE = "newUserRegisterSource"

        //购物车动画x
        const val SHOPPING_CARD_POSITION_X = "shopping_card_position_x"
        const val SHOPPING_CARD_POSITION_Y = "shopping_card_position_y"
        const val SHOPPING_CARD_TARGET_POSITION_X = "shopping_card_target_position_x"
        const val SHOPPING_CARD_TARGET_POSITION_Y = "shopping_card_target_position_y"
        const val SHOPPING_CARD_TARGET_IAMGE_URL = "shopping_card_target_iamge_url"
    }

    object ResultCode {
        const val CODE_USER_INFO_DESC_EDITOR_REQUEST = 1111//请求编辑用户简介
    }

    object FragmentKey {
        const val IS_IN_ACTIVITY = "is_in_activity"
        const val INDEX_FRAGMENT = "index_fragment" // fragment角标
    }

    object MessageFlag {
        const val SEND_URL_TO_WX_SUCCESS = 1000
        const val SEND_URL_TO_WX_LOGIN = 1004
        const val SEND_URL_TO_WX_RSGISTER = 1003
        const val SEND_URL_TO_WX_BIND = 1005
    }

    object ProductType {
        const val BOOK = 0x01
        const val COFFEE = 0x02
        const val STATIONERY = 0x03
    }
}