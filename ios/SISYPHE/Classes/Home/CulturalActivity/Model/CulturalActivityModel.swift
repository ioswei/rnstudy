//
//  CulturalActivityModal.swift
//  SISYPHE
//
//  Created by Link on 2021/9/3.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import UIKit


/// 文化活动section
enum CulturalDetailSectionType: Int {
    case title = 0 //
    case activitySession = 1 //  巡回活动场次模块（可能为空不显示）
    case baseInfo = 2  //   活动基本信息
    case reviewPics = 3 // 活动回顾 图片列表
    case advertise = 4 // 活动回顾
    case author = 5 //  作者/嘉宾
    case product = 6 //  相关作品/商品显示
    case web = 7 //  H5详细信息
    case notice = 8 //  活动须知
    case comment = 9 // 文化活动评论
}

/// 活动状态
enum ActivityStatus: String, HandyJSONEnum {
    case notStart = "NOT_START" // 活动未开始
    case start = "IN_PROGRESS" // 活动报名开始
    case applyFull = "PEOPLE_FULL" // 报名已满
    case end = "OVER" // 活动已结束
}
/// 活动列表渲染样式：SAME_CITY城市相同、DIFFERENT不相同,可用值:SAME_CITY,DIFFERENT
enum RenderingStyleStatus: String, HandyJSONEnum {
    case sameCity = "SAME_CITY" // 城市相同
    case diffCity = "DIFFERENT" // 不相同
}

/// 活动发布状态
enum ActivityPublishStatus: String, HandyJSONEnum {
    case notRelease = "NOT_RELEASE" // 活动未发布
    case release = "RELEASED" // 活动发布
    case cancelRelease = "CANCEL_RELEASE" // 已经取消 || 已经下架
    case delete = "DELETED" // 已删除
}

/// 作者或者嘉宾
enum AuthorStatus: Int, HandyJSONEnum {
    case author = 1 // 作者
    case guest = 2 // 嘉宾
}

/// 作者或者嘉宾
enum CulturalStatus: Int, HandyJSONEnum {
    case meet = 1 //签售见面会
    case share = 2 //分享交流会
    case interact = 3 //体验互动会
    case experience = 4 //书友体验会
    case publish = 5 //产品发布会
    
    var showTitle: String {
        switch self {
        case .meet:
            return "签售见面会"
        case .share:
            return "分享交流会"
        case .interact:
            return "体验互动会"
        case .experience:
            return "书友体验会"
        case .publish:
            return "产品发布会"
        }
    }
}

/// 作者或者嘉宾
enum GoodsStatus: String, HandyJSONEnum {
    case goods = "STATION_PRODUCT" // 站内作品
    case works = "CUSTOM_PRODUCT" // 自定义作品
}

/// 活动详情基本信息
class CulturalActivityModal: HandyJSON, Equatable {
    static func == (lhs: CulturalActivityModal, rhs: CulturalActivityModal) -> Bool {
        return lhs.activityId == rhs.activityId && lhs.headImg == rhs.headImg
    }
    
    var activityId = ""
    /// 头部图
    var headImg: String = ""
    /// 海报图
    var placardImg: String = ""
    /// 举办城市
    var areaCity: String = ""
    /// 活动标题
    var activityName: String = ""
    /// 活动开始时间(yyyy-MM-dd HH:mm:ss)
    var activityStartTime: String = ""
    /// 活动结束时间(yyyy-MM-dd HH:mm:ss)
    var activityEndTime: String = ""
    /// 活动具体地址
    var addressDetail: String = ""
    /// 关联站点编码
    var relateStationCode: String = ""
    /// 活动详情Url
    var activityContentUrl: String = ""
    /// 活动详情
    var activityContent: String = ""
    /// 报名须知
    var applyInstructions: String = ""
    /// 收藏数量
    var collectCount: Int = 0
    /// 报名开始时间(yyyy-MM-dd HH:mm:ss)
    var applyStartTime: String = ""
    /// 报名结束时间(yyyy-MM-dd HH:mm:ss)
    var applyEndTime: String = ""
    /// 报名状态 NOT_START,IN_PROGRESS,PEOPLE_FULL,OVER
    var applyStatus: ActivityStatus = .notStart {
        didSet {
            applyStatus = .notStart
        }
    }
    /// 当前系统时间(yyyy-MM-dd HH:mm:ss)
    var currentSystemTime: String = ""
    /// 上架状态,可用值:NOT_RELEASE,RELEASED,CANCEL_RELEASE,DELETED
    var publishStatus: ActivityPublishStatus = .notRelease
    /// 站点名称
    var stationName = ""
    /// 站点编码
    var stationCode = ""
    // 活动回顾相关
    ///广告位图片
    var advertisementImgUrl = ""
    ///跳转枚举字符
    var linkType: QNewLinkType = .NONE
    ///跳转页面名称
    var skipName = ""
    ///跳转页面值（跳转值）
    var skipValue = ""
    ///跳转子类型（1：文创，3：商品）
    var subSkipType = 0
    ///跳转值子参数 如主题标签页的分类编码
    var subSkipValue = ""
    ///是否可以去报名
    var canApply = false
    ///类型属性：1-签售见面会/2-分享交流会/3-体验互动会/4-书友体验会/5-产品发布会
    var typeAttr = CulturalStatus.meet
    
    ///1009发现页直接跳转报名页
    /// 是否需要实名报名[true：需要；false：不需要]
    var isRealNameApply = false
    
    /// 活动状态标签
    var statusTag = ""
    /// 活动状态: 1-活动未开始/ 2- 活动进行中/ 3-活动结束
    var activityStatus = ActivityStatus.notStart
    
    var backgroundColor = ""
    /// 是否需要回答问题。240新增，前置流程。
    var enableNeedAnswer = false
    
    /// 活动举办时间段
    func getActivityTimeStirng() -> String {
        // 活动时间dateTimeIOS15_4
        if let startTime = activityStartTime.dateTimeIOS15_4?.si.stringIOS15_4(withFormat: "yyyy.MM.dd HH:mm")
            , let endTime = activityEndTime.dateTimeIOS15_4?.si.stringIOS15_4(withFormat: "HH:mm") {
            return startTime + " - " + endTime
        }
        return ""
    }
    
//    func getWeekActivityTimeStirng() -> String {
//        // 活动时间dateTimeIOS15_4
//        if let startTime = activityStartTime.dateTimeIOS15_4,let endTime = activityEndTime.dateTimeIOS15_4 {
//            let startYear = startTime.si.stringIOS15_4(withFormat: "yyyy.MM.dd")
//            let weekStr = String.getWeekDayStr(weekday: startTime.weekday)
//            let startHour = startTime.si.stringIOS15_4(withFormat: "HH:mm")
//            let endTimeStr = endTime.si.stringIOS15_4(withFormat: "HH:mm")
//            
//            return startYear + " \(weekStr) " + startHour + " - " + endTimeStr
//        }
//        return ""
//    }
    
    var code: Bool = false
    func getCollectionCountStr(number: Int = 0) -> String {
        if number == 0 {
            return ""
        }
        return number < 1000 ? "\(number)" : "999+"
    }
    
    required init() {
    }
}

/// 巡回活动
class TourActivityModel: HandyJSON {
    /// 巡回活动编号
    var tourActivityId: String = ""
    /// 关联活动信息列表
    var activityInfoList: [ActivitySessionModel] = []
    /// 活动列表渲染样式：SAME_CITY城市相同、DIFFERENT不相同,可用值:SAME_CITY,DIFFERENT
    var renderingStyleEnum: RenderingStyleStatus = .diffCity
    
    //--------获取巡回活动信息(/activities/tour-info)特有字段
    /// 巡回活动简介
    var description: String = ""
    /// 巡回活动标题
    var tourActivityName: String = ""
    /// 巡回活动封面图
    var imgUrl: String = ""
    /// 巡回活动分享Url
    var tourActivityShareUrl: String = ""
    
    var code: QResp = .success
    
    required init() {
    }
    
    func getShareModel() -> ShareModel {
        let shareModel = ShareModel()
        shareModel.activityId = tourActivityId
        shareModel.shareUrl = tourActivityShareUrl
        shareModel.title = tourActivityName
        shareModel.desc = description
        shareModel.avatarUrl = imgUrl
        shareModel.activityType = 1
        return shareModel
    }
}

/// 活动详情用户行为数据
class CulturalActivityUserBehaviorInfoModel: HandyJSON {
    
    /// 是否已经报名    boolean
    var applied: Bool = false
    
    /// 是否订阅    boolean
    var subscribe: Bool = false
    
    /// 是否已收藏    boolean
    var collected: Bool = false
    
    /// 是否已经预填写报名人
    var existPreApplyInfo: Bool = false
    
    required init() {}
}

/// 活动详情相关动态信息
class CulturalActivityDynInfoModel: HandyJSON {
    
    /// 活动状态,可用值:NOT_START,IN_PROGRESS,OVER string
    var activityStatus: ActivityStatus = .notStart
    
    /// 报名状态 NOT_START,IN_PROGRESS,PEOPLE_FULL,OVER
    var applyStatus: ActivityStatus = .notStart
    
    required init() {}
}

/// 活动详情相关动态信息
class CulturalActivityDynModel: HandyJSON {
    
    /// 用户行为信息
    var userBehaviorInfo: CulturalActivityUserBehaviorInfoModel = CulturalActivityUserBehaviorInfoModel()
    
    /// 活动相关动态信息
    var activityDynInfo: CulturalActivityDynInfoModel = CulturalActivityDynInfoModel()
    
    required init() {}
}


/// 活动详情
class CulturalActivityDetailModel: HandyJSON {
    /// 活动详情基本信息
    var baseInfo = CulturalActivityModal()
    /// 站内作者信息列表
    var authorInfoList: [ActivityAuthorModel] = []
    /// 站内嘉宾信息列表
    var guestInfoList: [ActivityAuthorModel] = []
    /// 站内嘉宾作品信息  商品列表
    var guestWorksList: [ActivityProductModel] = []
    /// 作者、嘉宾排序
    var activityGuestSortList: [ActivityGuestSortModel] = []
    /// 作品商品排序
    var culturalActivityProductSorts: [ActivityGoodsSortModel] = []
    /// 活动回顾信息
    var activityReviewInfo = CulReviewDetailModel()
    /// 自定义作品信息列表
    var customWorkInfoList: [ActivityProductModel] = []
//    /// 是否订阅了报名开始提醒
//    var subscribe: Bool = false
//    /// 是否预填了报名信息
//    var existPreApplyInfo: Bool = false
    /// 巡回文化活动信息
    var tourActivityInfo = TourActivityModel()
    
    // 当前选中的作者
    var inner_selectedAuthorIndex = 0
    var inner_collectionOffset = CGPointMake(-16, 0)
    
    /// 否展示巡回活动查看更多 true:展示 false:不展示
    var isShowSeeMore = false
    
//    /// 是否需要实名报名[true：需要；false：不需要]
//    var isRealNameApply = false
    
    /// 嘉宾作者排序
    func sortList() -> [ActivityAuthorModel]{
        var sortList = [ActivityAuthorModel]()
        for sortItem in activityGuestSortList {
            switch sortItem.type {
            case .author:
                for authorItem in authorInfoList {
                    if sortItem.refId == authorItem.authorCode {
                        authorItem.type = .author
                        sortList.append(authorItem)
                        break
                    }
                }
                break
            case .guest:
                for guestItem in guestInfoList {
                    if sortItem.refId == guestItem.guestId {
                        guestItem.type = .guest
                        sortList.append(guestItem)
                        break
                    }
                }
                break
            }
        }
        return sortList
    }
    
    
    /// 作品排序
    func sortGoodsList() -> [ActivityProductModel]{
        var sortList = [ActivityProductModel]()
        for sortItem in culturalActivityProductSorts {
            switch sortItem.type {
            case .goods:
                for goodsItem in guestWorksList {
                    if sortItem.refId == goodsItem.id {
                        goodsItem.goodsStatus = .goods
                        sortList.append(goodsItem)
                        break
                    }
                }
                break
            case .works:
                for workItem in customWorkInfoList {
                    if sortItem.refId == workItem.id {
                        workItem.goodsStatus = .works
                        sortList.append(workItem)
                        break
                    }
                }
                break
            }
        }
        return sortList.isEmpty ? guestWorksList : sortList
    }
    
    var code: QResp = .success
    
    /// 第一个是否展开
    var inner_firstUnForld = false
    /// 第二个是否展开
    var inner_secondUnForld = false
    /// 第三个是否展开
    var inner_thirdUnForld = false
    
    required init() {}
}

/// 巡回活动场次
class ActivitySessionModel: HandyJSON {
    
    /// 活动结束时间(yyyy-MM-dd HH:mm:ss) string(date-time)
    var activityEndTime:String = ""
    /// 活动编号 integer(int64)
    var activityId:String = ""
    /// 活动名称 string
    var activityName:String = ""
    /// 活动副标题 string
    var activitySecondaryTitle:String = ""
    /// 活动开始时间(yyyy-MM-dd HH:mm:ss) string(date-time)
    var activityStartTime:String = ""
    /// 活动状态,可用值:NOT_START,IN_PROGRESS,OVER string
    var activityStatus:ActivityStatus = .notStart
    /// 举办城市 string
    var areaCity:String = ""
    /// 站点编码 string
    var stationCode:String = ""
    /// 站点名称 string
    var stationName:String = ""
    /// 关联站点名称 string
    var relateStationName:String = ""
    /// 活动详细地址
    var addressDetail:String = ""
    
    //--------本地字段
    /// 是否选中
    var isSelect = false
    
    required init() {
    }
    
    var dateTimeString: String {
        if let startTime = activityStartTime.dateTimeIOS15_4?.si.stringIOS15_4(withFormat: "MM/dd · HH:mm")
            , let endTime = activityEndTime.dateTimeIOS15_4?.si.stringIOS15_4(withFormat: "HH:mm") {
            return startTime + " ~ " + endTime
        }
        return ""
    }
    
    var timeString: String {
        if let startTime = activityStartTime.dateTimeIOS15_4?.si.stringIOS15_4(withFormat: "HH:mm")
            , let endTime = activityEndTime.dateTimeIOS15_4?.si.stringIOS15_4(withFormat: "HH:mm") {
            return startTime + " - " + endTime
        }
        return ""
    }
}

/// 活动相关作者 或者 嘉宾（嘉宾没有code）
class ActivityAuthorModel: HandyJSON {
    /// 作者编码
    var authorCode: String = ""
    /// 嘉宾id
    var guestId: String = ""
    /// 作者名称
    var authorName: String = ""
    /// 嘉宾名称
    var guestName: String = ""
    /// 简介
    var description: String = ""
    /// 图片
    var imgUrl: String = ""
    /// 类型：1=作者、2=嘉宾
    var type: AuthorStatus = .author
    
    var unfold = false
    
    
    /// 简介
    var briefString: String {
        if type == .guest { // 嘉宾
            return "\(guestName)-\(description)"
        } else { // 作者
            return "\(self.authorDisplayText)-\(description)"
        }
    }
    
    var authorAdapter: [AuthorModel]?
    var authorDisplayText: String {
        if let authorArray = self.authorAdapter {
            return AuthorModel.joinedAuthorName(at: authorArray)
        }
        return self.authorName
    }
    
    
    required init() {
    }
}


/// 活动相关嘉宾排序
class ActivityGuestSortModel: HandyJSON {
    /// 活动id
    var activityId: String = ""
    var createTime: String = ""
    /// 关联id
    var refId: String = ""
    /// 序号
    var sort: String = ""
    /// 类型：1=作者、2=嘉宾
    var type: AuthorStatus = .author
    /// 更新时间
    var updateTime: String = ""
    required init() {
    }
}

/// 活动相关作品排序
class ActivityGoodsSortModel: HandyJSON {
    /// 活动id
    var activityId: String = ""
    /// 关联id
    var refId: Int64 = -1
    /// 序号
    var sort: String = ""
    /// 类型：1=作者、2=嘉宾
    var type: GoodsStatus = .goods
    required init() {
    }
}

/// 活动商品
class ActivityProductModel: HandyJSON {
    /// id主键
    var id : Int64 = 0
    /// 商品编码(spu编码)
    var spuCode: String = ""
    /// 商品名称
    var spuName: String = ""
    /// 作者名称
    var authorName: String = ""
    /// 图片
    var imgUrl: String = ""
    /// 出版社
    var press: String = ""
    /// 价格
    var price: CGFloat = 0.00
    
    /// 商品类型：1.书籍；3.文创；4 少儿馆
    var spuType = 1
    
    
    /// 活动作品
    /// 作品名
    var name: String = ""
    /// 简介
    var description: String = ""
    /// 商品状态
    var goodsStatus: GoodsStatus = .goods
    
    /// 商品状态2.4 新
    var type: GoodsStatus = .goods
    
    var authorAdapter: [AuthorModel]?
    var authorDisplayText: String {
        if let authorArray = self.authorAdapter {
            return AuthorModel.joinedAuthorName(at: authorArray, false)
        }
        //        return ""
        return self.authorName
    }
    
    /// 是否展开
    var isUnfold = false
    
    required init() {
    }
}

class ActivityAddressInfo: HandyJSON {
    struct ActivityCoordinate: HandyJSON {
        var latitude = 0.double
        var longitude = 0.double
    }
    
    var relateStationCode = ""
    var appleAddress = ActivityCoordinate()
    var baiDuAddress = ActivityCoordinate()
    var gaoDeAddress = ActivityCoordinate()
    
    required init() {}
}


/// 活动详情
class CulturalActivityListModel: HandyJSON {
    /// 头部图    string
    var headImg = ""
    /// 活动名称    string
    var activityName = ""
    /// 报名须知    string
    var applyInstructions = ""
    /// 活动开始时间    string
    var activityStartTime = ""
    /// 类型属性：1-签售见面会/2-分享交流会/3-体验互动会/4-书友体验会/5-产品发布会    integer
    var typeAttr: Int = 1
    /// 举办城市    string
    var areaCity = ""
    /// 举办省份   string
    var areaProvince = ""
    /// 活动ID   string
    var activityId = ""
    /// 活动结束时间    string
    var activityEndTime = ""
    /// 活动详细地址    string
    var addressDetail = ""
    /// 活动状态标签    string
    var statusTag = ""
    /// 地域属性：1-门店/2-商场中庭/3-商场其它位置/4-商场外    integer
    var areaAttr: Int = 1
    /// 活动状态 1-活动未开始/ 2- 活动进行中/ 3-活动结束    integer
    var activityStatus: Int = 1
    /// 海报图    string
    var placardImg = " "
    /// 站点名称    string
    var stationName = ""
    /// 是否需要实名报名[true：需要；false：不需要]    boolean
    var isRealNameApply: Bool = true
    /// 站点code
    var stationCode: String?
    
    func getWeekActivityTimeStirng() -> String {
        // 活动时间dateTimeIOS15_4
        if let startTime = activityStartTime.dateTimeIOS15_4,let endTime = activityEndTime.dateTimeIOS15_4 {
            let startYear = startTime.si.stringIOS15_4(withFormat: "yyyy.MM.dd")
            let weekStr = String.getWeekDayStr(weekday: startTime.weekday)
            let startHour = startTime.si.stringIOS15_4(withFormat: "HH:mm")
            let endTimeStr = endTime.si.stringIOS15_4(withFormat: "HH:mm")
            
            return startYear + " \(weekStr) " + startHour + " - " + endTimeStr
        }
        return ""
    }
    
    /// 活动举办时间段
    func getActivityTimeStirng() -> String {
        // 活动时间dateTimeIOS15_4
        if let startTime = activityStartTime.dateTimeIOS15_4?.si.stringIOS15_4(withFormat: "yyyy.MM.dd HH:mm")
            , let endTime = activityEndTime.dateTimeIOS15_4?.si.stringIOS15_4(withFormat: "HH:mm") {
            return startTime + " - " + endTime
        }
        return ""
    }
    
    required init() {}

}
