//
//  ActivitiesToolsVC.swift
//  SISYPHE
//
//  Created by sy.best on 2022/9/7.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import class HandyJSON.JSONDeserializer
import class SiSYPHEBase.SZHNavigationVC
import let SiSYPHEBase.QHeightStatus
import class SiSYPHEBase.DebugLogTool
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen
import class SiSYPHEBase.Bundle
import SiSYPHEUrlRoutes
import Alamofire
import EventKit
// import GrowingAutoTrackKit
import Kingfisher
import RxCocoa

import UIKit
import WebKit
import SiSJSBridge
import SiSYPHEUIKit
import Combine

enum ActivityToolsPageType {
    case tools, xiaowangzi_2022, newproduct, productRank, activity, seckill, blockbuster, blockbusterDetail, homeNewBookClassify, notes01Flow, saleCalendarMine
}

let activitiesToolsGoodsDetail = "toDetail"
let activitiesToolsLogin = "toLogin"
let activitiesToolsCart = "toShoppingCart"
let activitiesToolsBack = "toFinish"//✅
let activitiesToolsShare = "toShare"
let activitiesToolsCardShare = "toCardShare"
let onShareToWeixin = "onShareToWeixin" ///微信分享
let activitiesToolsRemind = "toReminder"
let activitiesToolsPreLoadImage = "preLoadImage"//✅
let activitiesToolsAddCardList = "addCartList"//✅
let articleToDetail = "articleToDetail"
let activitiesToolsToTntegral = "toTntegral"
let activitiesToolsToPay = "openPay"//✅
let H5_Action_payResult = "payResult"

/// 全局自定义跳转
let customJumpCommon = "linkWithType"

let toShareComment = "toShareComment" // h5新版重磅分享
let toPublishBookList = "toPublishBookList" // 跳转书单发布器
let toPublishRead = "toPublishRead" // 跳转阅读发布器
let toRead423Detail = "toRead423Detail" // 跳转内容详情页  - 参数 id
let toSingleShare = "toSingleShare" //  分享
let getFromPage = "getFromPage" // 来源✅
let showNavigation = "showNavigation" // 展示
let getVersion = "getVersion" // 获取版本号了✅
let getDeviceUUid = "getDeviceUUid" // 获取UUID了✅
let getCurrentPosition = "getCurrentPosition" // 获取当前定位✅
let openSelectCityModal = "openSelectCityModal" // 选择城市✅
let openSelectStoreModal = "openSelectStoreModal" // 选择门店✅
let openMapsActionSheet = "openMapsActionSheet" // 打开地图选择面板✅
let toShare = "toShare" // 右上角默认分享
let onGoodsShare = "onGoodsShare" // 周年积分任务 分享刷新
let toShareBookPark = "toShareBookPark" // 30周年 单个出版社分享
let getAppConfig = "getAppConfig" // 视频设置状态✅

let toShowMyMedal = "toShowMyMedal" // 显示某个勋章弹窗
let toShareMaterialMedal = "toShareMaterialMedal" // 周年实体勋章分享
let toMall = "toMall" // 跳转商城（购书首页）
let toIndex = "toIndex" // 跳转首页

let onUserCaptureScreen = "onUserCaptureScreen" // 开启禁止截屏✅
let offUserCaptureScreen = "offUserCaptureScreen" // 关闭禁止截屏✅
let openSystemSettings = "openSystemSettings" // 打开系统设置✅
let linkWithTypeClearTask = "linkWithTypeClearTask" // 移除当前页

let onNavigationBack = "onNavigationBack" // 监听并禁用返回✅
let offNavigationBack = "offNavigationBack" // 取消禁用返回和监听✅

let toScienceFiction = "toScienceFiction" // 科幻月分享
let toBlockbusterDetailShare = "toBlockbusterDetailShare" // 重磅分享

let shareDm01ReservationDetail = "shareDm01ReservationDetail" // 盗墓笔记活动预约详情
let shareDm01QA = "shareDm01QA" // 盗墓笔记问答

let buyNow = "buyNow" // 立即购买 ✅
let addCartWithNewUser = "addCartWithNewUser" // 新人，加购逻辑✅
let goodsActivities = "goodsActivities" // 商品活动列表弹框-商详活动列表弹框✅

let getUserBaseInfo = "getUserBaseInfo" // 传递用户个人信息✅

let authorDetails = "authorDetails" // 作者详情
let pressGoodsList = "pressGoodsList" // 出版社

let addPhoneCalendar = "addPhoneCalendar" // 系统日历添加事件✅
let cancelPhoneCalendar = "cancelPhoneCalendar" // 取消系统日历事件✅

let toCoupon = "toCoupon" // 跳转我的劵包

let onSaleCalendarWanted = "onSaleCalendarWanted" // 聚合页点击想要✅

let showPrivacyAgreementModal = "showPrivacyAgreementModal" //打开用户协议弹窗✅

let uploadPicture = "uploadPicture" // 上传图片✅

let getSign = "apiParamsSalt" // 获取签名✅

class ActivitiesToolsVCCache {
    private var cache: [String: (vc: ActivitiesToolsVC, timestamp: Date)] = [:]
    private var recentIds: [String] = []
    private let maxCacheSize = 5
    private let cacheDuration: TimeInterval = 1 * 60 // 1 minutes in seconds
    
    static let shared = ActivitiesToolsVCCache()
    
    func add(_ vc: ActivitiesToolsVC) {
        guard let id = vc.activityToolsId else {
            return
        }
        
        // 如果缓存中已经存在该id，先移除它
        if let index = recentIds.firstIndex(of: id) {
            recentIds.remove(at: index)
        }
        
        // 添加新的id到最近访问列表的开头
        recentIds.insert(id, at: 0)
        cache[id] = (vc, Date())
        
        // 如果缓存超过最大大小，移除最早的实例
        if recentIds.count > maxCacheSize {
            let oldestId = recentIds.removeLast()
            cache.removeValue(forKey: oldestId)
        }
    }
    
    func get(_ id: String) -> ActivitiesToolsVC? {
        guard let cachedItem = cache[id] else {
            return nil
        }
        
        let currentTime = Date()
        if currentTime.timeIntervalSince(cachedItem.timestamp) > cacheDuration {
            // 如果缓存项超过生命周期时间，移除它
            cache.removeValue(forKey: id)
            if let index = recentIds.firstIndex(of: id) {
                recentIds.remove(at: index)
            }
            return nil
        }
        
        return cachedItem.vc
    }
}

class ActivitiesToolsVC: SBaseViewController, SiSJSBridgeWebViewControllerProtocol {
    
    /// 重磅缓存
    static func blockbusterDetailVC(_ activityToolsId: String) -> ActivitiesToolsVC {
        if let vc = ActivitiesToolsVCCache.shared.get(activityToolsId) {
            vc.loadFromCache = true
            return vc
        } else {
            let toolsVC = ActivitiesToolsVC()
            toolsVC.pageType = .blockbusterDetail
            toolsVC.activityToolsId = activityToolsId
            ActivitiesToolsVCCache.shared.add(toolsVC)
            return toolsVC
        }
    }
    
    lazy var sis_JSBridge: SiSJSBridge = {
        return SiSJSBridge(webViewController: self)
    }()
    
    var sis_webView: UIView {
        return toolsWebView
    }
    
    var activityToolsId: String?
    var loadFromCache: Bool = false
    
    private var webDidFinish: Bool = false
    private var activityChannel: String = ""
    private var isLoadFailed: Bool = false
    private var canPop: Bool = true
    
    /// 重磅发售 - 评论ID
    var commentCode: String?
    
    /// 首页新书分类
    var classifyId: String?
    
    var pageFrom = ""
    /// -1 app内，推广渠道编码二      0 （微博）   1（贴吧）     2（豆瓣）     3（短信）     4（用户分享）
    var from: String = ""
    
    var pageType: ActivityToolsPageType = .tools
    
    /// 一键加购
    lazy var viewModel: ActivitiesToolsViewModel = ActivitiesToolsViewModel()
    
    override func viewWillDisappear(_ animated: Bool) {
        super.viewWillDisappear(animated)
        self.toolsWebView.si.removeAllScriptMessageHandlers()
        ///日志
        Tracker.track(event: QBuryPoint.SystemLog, properties: ["SystemLogType":"ActivitiesToolsVC", "SystemEventType":"removeScriptMessage", "SystemData":["url":getWebUrl()]])
    }
    
    var h5ShareWebType:String = ""
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        
        addScriptMessages()
        if loadFromCache {
            loadFromCache = false
            toolsWebView.scrollView.contentOffset = CGPoint(x: 0, y: 0)
        }
    }
    
    override func viewDidAppear(_ animated: Bool) {
        super.viewDidAppear(animated)
        
        // GRO曝光事件埋点 - 小王子活动页曝光
        if pageType == .xiaowangzi_2022 {
            //            let arr = ["ActivityCode_Pvar": "",
            //                       "CampaignCode_Pvar": activityChannel.count > 0 ? "0" : "",
            //                       "CampaignChannelCode_Pvar": activityChannel] as [String: NSObject]
            // 1.16.3注释，暂时不删Growing.setPageVariable(arr, to: self)
        }
        
    }
    
    override func baseLoginSucessDataRefresh() {
        getLoginSucessPersonInfo()
        loadWebView()
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        toolsWebView.navigationDelegate = self
        
        if pageType == .blockbuster || pageType == .blockbusterDetail {
            self.webContainerView.bounces = false
            self.toolsWebView.scrollView.bounces = false
        } else {
            if let urlString = activityToolsId, urlString.contains("sale-calendar/detail") || urlString.contains("sale-calendar") || urlString.contains("category-new-book") {
                self.webContainerView.bounces = false
                self.toolsWebView.scrollView.bounces = false
            }
        }
        
        
        // 取值
        let channel = UserDefaults.standard.string(forKey: "from")
        activityChannel = channel ?? ""
        
        customNavBarView.isHidden = true
        viewLayout()
        loadWebView()
        
        bind()
        QNotification.addObserver(self, selector: #selector(payStatusNotification(_:)), name: QNotificationKey.payStatus.name, object: nil)
        // 30周年庆 分享站内信 好友成功 回调通知 - 积分任务 分享文创
        QNotification.addObserver(self, selector: #selector(yearsShareGoodsTaskSucessToH5), name: QNotificationKey.YearsActivesShareGoodsTaskSucessNoti.name, object: nil)
        /// 加入购物车结果回调
        QNotification.addObserver(self, selector: #selector(addCartGroupResultNotification(_:)), name: QNotificationKey.activityAddCartHomeResultKey.name, object: nil)
    }
    
    /// 添加注入
    func addScriptMessages() {
        toolsWebView.si.removeAllScriptMessageHandlers()
        toolsWebView.si.addScriptMessageHandlers([activitiesToolsGoodsDetail,
                                                  activitiesToolsLogin,
                                                  activitiesToolsBack,//✅
                                                  activitiesToolsCart,
                                                  activitiesToolsShare,
                                                  activitiesToolsCardShare,
                                                  onShareToWeixin,
                                                  activitiesToolsRemind,
                                                  activitiesToolsPreLoadImage,//✅
                                                  h5ActionAddCart,//✅
                                                  activitiesToolsAddCardList,
                                                  articleToDetail,
                                                  activitiesToolsToTntegral,
                                                  activitiesToolsToPay,//✅
                                                  customJumpCommon,
                                                  toPublishBookList,
                                                  toPublishRead,
                                                  toRead423Detail,
                                                  toSingleShare,
                                                  getFromPage,//✅
                                                  showNavigation,
                                                  getVersion,//✅
                                                  getDeviceUUid,//✅
                                                  getCurrentPosition,//✅
                                                  openSelectCityModal,//✅
                                                  openMapsActionSheet,//✅
                                                  toShowMyMedal,
                                                  toShareMaterialMedal,
                                                  toMall,
                                                  toIndex,
                                                  onSaleCalendarWanted,//✅
                                                  onUserCaptureScreen,//✅
                                                  offUserCaptureScreen,//✅
                                                  openSystemSettings,//✅
                                                  linkWithTypeClearTask,
                                                  toShareBookPark,
                                                  onNavigationBack,//✅
                                                  offNavigationBack,//✅
                                                  openSelectStoreModal,//✅
                                                  toScienceFiction,
                                                  shareDm01ReservationDetail,
                                                  shareDm01QA,
                                                  toBlockbusterDetailShare,
                                                  getAppConfig,//✅
                                                  buyNow,//✅
                                                  goodsActivities,
                                                  getUserBaseInfo,//✅
                                                  toShareComment,
                                                  h5ActionAddCartWithGroup,//✅
                                                  authorDetails,
                                                  pressGoodsList,
                                                  addPhoneCalendar,//✅
                                                  cancelPhoneCalendar,//✅
                                                  toCoupon,
                                                  addCartWithNewUser,//✅
                                                  h5ActionToastMessage,//✅
                                                  showPrivacyAgreementModal,//✅
                                                  uploadPicture,//✅
                                                  getSign//✅
                                                 ], self)
        ///日志
        Tracker.track(event: QBuryPoint.SystemLog, properties: ["SystemLogType":"ActivitiesToolsVC", "SystemEventType":"addScriptMessage", "SystemData":["url":getWebUrl()]])
    }
    
    func bind() {
        // 一键加购 回调
        viewModel.bookList.asDriver().skip(1).drive(onNext: { [weak self] list in
            guard let self = self else { return }
            if QLink.hasJumpLogin() {
                self.buyView.show()
                self.buyView.list = list
            }
        }).disposed(by: rx.disposeBag)
        
        // 购物车
        buyView.cartReply.skip(1).subscribe(onNext: { _ in
            //            if SiSYPHEAuth.isSignIn {
            //                CartCountRefreshManager.instance.fetchShoppingCartSum()
            //            }
        }).disposed(by: rx.disposeBag)
        
        // 分享
        viewModel.mainInfoVariable.asDriver().skip(1).drive(onNext: { [weak self] model in
            guard let self = self else { return }
            // 提前加载图片
            var urlString = model.reviewType == .readDynamic ? model.readTrendsInfo.trendsImage : model.readBookInfo.bookListImage
            if urlString.containsChineseCharacters {
                urlString = urlString.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed) ?? ""
            }
            if let url = URL(string: urlString) {
                KingfisherManager.shared.retrieveImage(with: url) { _ in
                    let shareViewKit = ImageViewShareKit().then { kit in
                        kit.shareViewStyle = .readActivityCardShareChannal
                    }
                    self.shareActivityKit = shareViewKit
                    shareViewKit.shareModel = model.getReadAcitvityShareModel()
                    shareViewKit.showCardType(cardType: model.reviewType == .readDynamic ? .readActivitySingle : .readActivityMuti)
                }
            }
            
        }).disposed(by: rx.disposeBag)
        
        // 增加定位
        locationSub = LocationManager.instance.$status.sink(receiveValue: { [weak self] status in
            guard let self = self else { return }
            var params: [String: Any] = [String: Any]()
            switch status { // 未决定
            case .notDetermined:
                break
            case .unauthorized: // 用户取消授权
                params["code"] = 401
                self.postCurrentPosition(paramsData: params)
            case .failed: // 用户有授权,但定位失败
                params["code"] = 500
                self.postCurrentPosition(paramsData: params)
            case .located: // 定位成功
                params["code"] = 200
                params["data"] = ["lat": LocationManager.instance.gps84_To_Gcj02(lat: LocationManager.instance.latitude, lon: LocationManager.instance.longitude).latitude,
                                  "lng": LocationManager.instance.gps84_To_Gcj02(lat: LocationManager.instance.latitude,
                                                                                 lon: LocationManager.instance.longitude).longitude,
                                  "cityName": LocationManager.instance.currentCity]
                self.postCurrentPosition(paramsData: params)
            default:
                break
            }
            
        })
    }
    
    var locationSub: Cancellable?
    
    func viewLayout() {
        view.backgroundColor = .white
        view.insertSubview(webContainerView, belowSubview: customNavBarView)
        webContainerView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        webContainerView.emptyTapBlock = { [weak self] () in
            self?.loadWebView()
        }
    }
    
    // MARK: - NSNotification
    
    /// 支付是否成功
    /// - Parameter noti: noti
    @objc func payStatusNotification(_ noti: NSNotification) {
        let success = noti.object as? Bool ?? false
        let string = "\(H5_Action_payResult)('\(success)')"
        toolsWebView.evaluateJavaScript(string, completionHandler: { _, _ in
            //            guard let self = self else { return }
            //            guard let dict = params as? NSDictionary else { return }
            
        })
    }
    
    /// 加入购物车回调
    /// - Parameter noti: 通知
    @objc func addCartGroupResultNotification(_ noti: NSNotification) {
        let success = noti.object as? Bool ?? false
        returnAddCartWithGroupResult(result: success)
    }
    
    
    /// 30周年 分享成功 通知 调用h5代码 __register__native__api.
    @objc private func shareSucessToH5() {
        
        if self.h5ShareWebType == "notesMainShare" {
            return
        }
        ///只有30周年才回调
        self.toolsWebView.si.evaluateJavaScript("\(toShare)()")
    }
    
    /// 30周年 - 积分任务 分享文创商品  分享成功 通知 调用h5代码 __register__native__api.
    @objc private func yearsShareGoodsTaskSucessToH5() {
        self.toolsWebView.si.evaluateJavaScript("\(onGoodsShare)()")
    }
    
    /// 30周年 禁止截屏后 用户发生截屏行为
    @objc private func onUserCaptureScreenClick() {
        self.toolsWebView.si.evaluateJavaScript("\(onUserCaptureScreen)()")
    }
    
    /// 记录页面来源 调用h5代码 __register__native__api.
    private func pageFormInfo() {
        self.toolsWebView.si.evaluateJavaScript("\(getFromPage)('\(pageFrom)')")
    }
    
    /// 获取版本号
    private func postVersion() {
        let version = QInfo.version ?? ""
        self.toolsWebView.si.evaluateJavaScript("\(getVersion)('\(version)')")
    }
    
    /// 获取版本号
    private func postDeviceUUid() {
        let deviceUUid = QInfo.identifierNumber ?? ""
        self.toolsWebView.si.evaluateJavaScript("\(getDeviceUUid)('\(deviceUUid)')")
    }
    
    /// 定位
    private func postCurrentPosition(paramsData: [String: Any]) {
        self.toolsWebView.si.evaluateJavaScript("\(getCurrentPosition)", paramsData)
    }
    
    /// 选择城市
    private func openSelectCity(paramsData: [String: Any]) {
        self.toolsWebView.si.evaluateJavaScript("\(openSelectCityModal)", paramsData)
    }
    
    /// 选择门店
    private func openSelectStore(paramsData: [String: Any]) {
        self.toolsWebView.si.evaluateJavaScript("\(openSelectStoreModal)", paramsData)
    }
    
    /// 传递视频播放状态设置
    /// 视频自动播放类型  videoAutoPlayType: 'ALL' | 'WIFI' | 'CLOSE'     是否静音  isMute: boolean
    private func getAppConfigData(paramsData: [String: Any]) {
        self.toolsWebView.si.evaluateJavaScript("\(getAppConfig)", paramsData)
    }
    
    /// 传递用户个人信息
    private func getUserBaseInfoJs() {
        ///0524优化h5可能获取为空的情况
        var userModel: SiSYPHEAuth.UserModel? = nil
        
        if SiSYPHEAuth.userModel == nil {
            if let userData = SiSYPHEAuth.Cache.loadData(forKey: .user) {
                userModel = try? JSONDecoder().decode(SiSYPHEAuth.UserModel.self, from: userData)
            }
        } else {
            userModel = SiSYPHEAuth.userModel
        }
        
        if let data = try? JSONEncoder().encode(userModel) {
            /// 已登录
            let jsonString = String(data: data, encoding: String.Encoding.utf8) ?? ""
            self.toolsWebView.si.evaluateJavaScript("\(getUserBaseInfo)('\(jsonString)')")
        } else {
            /// 未登录
            self.toolsWebView.si.evaluateJavaScript("\(getUserBaseInfo)('null')")
        }
    }
    
    /// 返回日历提醒事件结果
    private func returnPhoneCalendar(status: Int) {
        self.toolsWebView.si.evaluateJavaScript("\(addPhoneCalendar)", ["code": status])
    }
    
    /// 返回参数签名
    private func returnH5Sign(paramsData: [String: Any]) {
        self.toolsWebView.si.evaluateJavaScript("\(getSign)", paramsData)
    }
    
    /// 加入购物车结果回调
    private func returnAddCartWithGroupResult(result: Bool) {
        self.toolsWebView.si.evaluateJavaScript("\(h5ActionAddCartWithGroup)('\(result ? "true" : "false")')")
    }
    
    // MARK: - private func
    
    private func loadWebView() {
        addScriptMessages()
        QLoadActivity.share.loading()
        self.toolsWebView.si.loadSisypheURLString(urlString: getWebUrl())
        //        self.toolsWebView.si.loadSisypheURLString(urlString: getWebUrl())
        //        if let url = URL(string: getWebUrl()) {
        //            self.toolsWebView.evaluateJavaScript("navigator.userAgent") { [weak self] result, _ in
        //                if var userAgent = result as? String, !userAgent.contains("app_sisyphe") {
        //                    userAgent.append(" app_sisyphe")
        //                    self?.toolsWebView.customUserAgent = userAgent
        //                    UserDefaults.standard.register(defaults: ["UserAgent": userAgent])
        //                    UserDefaults.standard.synchronize()
        //                }
        //                self?.toolsWebView.load(URLRequest(url: url))
        //            }
        //        }
    }
    
    private func getWebUrl(share: Bool = false) -> String {
        switch pageType {
        case .newproduct:
            updateWebViewLayout(QHeightStatus)
            return QWebUrl.activityToolsUrl + "?id=1&type=1"
        case .productRank:
            updateWebViewLayout(QHeightStatus)
            return QWebUrl.activityToolsUrl + "?id=2&type=2"
        case .tools:
            updateWebViewLayout()
            var urlString = QWebUrl.activityToolsUrl
            if let activityToolsId = activityToolsId {
                if !SiSYPHEAuth.isSignIn {
                    urlString += "?id=\(activityToolsId)"
                } else {
                    if share {
                        urlString += "?id=\(activityToolsId)"
                    } else {
                        urlString += "?id=\(activityToolsId)&token=\(SiSYPHEAuth.token)"
                    }
                }
            }
            let cut = "/\(QInfo.version!.replacingOccurrences(of: ".", with: "_"))"
            let resultUrl = urlString.replacingOccurrences(of: cut, with: "")
            return resultUrl
        case .xiaowangzi_2022:
            var urlString = QWebUrl.activity2022XiaoWangZiUrl
            if share {
                urlString += "?from=4"
                return urlString
            }
            updateWebViewLayout()
            if from != "-1" {
                if !SiSYPHEAuth.isSignIn {
                    urlString += "?from=\(activityChannel)"
                } else {
                    urlString += "?from=\(activityChannel)&token=\(SiSYPHEAuth.token)"
                }
            } else {
                if SiSYPHEAuth.isSignIn {
                    urlString += "?token=\(SiSYPHEAuth.token)"
                }
            }
            
            return urlString
        case .activity, .seckill:
            var urlString = activityToolsId ?? ""
            if share {
                return urlString
            }
            updateWebViewLayout()
            if SiSYPHEAuth.isSignIn && !share {
                if urlString.contains("?") {
                    urlString += "&token=\(SiSYPHEAuth.token)"
                } else {
                    urlString += "?token=\(SiSYPHEAuth.token)"
                }
            }
            return urlString
        case .blockbuster:
            updateWebViewLayout()
            var urlString = QWebUrl.blockbusterListUrl
            if SiSYPHEAuth.isSignIn && !share {
                urlString += "?token=\(SiSYPHEAuth.token)"
            }
            return urlString
            
        case .notes01Flow:
            updateWebViewLayout()
            var urlString = QWebUrl.notes01Activity
            if SiSYPHEAuth.isSignIn && !share {
                urlString += "?token=\(SiSYPHEAuth.token)"
            }
            return urlString
            
        case .blockbusterDetail:
            updateWebViewLayout()
            var urlString = QWebUrl.blockbusterDetailUrl
            if commentCode == nil {
                //不是评论点击跳转
                urlString = "\(urlString)?id=\(activityToolsId ?? "")"
            } else {
                urlString = "\(urlString)?id=\(activityToolsId ?? "")&commentCode=\(commentCode ?? "")"
            }
            if SiSYPHEAuth.isSignIn && !share {
                urlString += "&token=\(SiSYPHEAuth.token)"
            }
            return urlString
        case .homeNewBookClassify:
            updateWebViewLayout()
            var urlString = QWebUrl.homeNewBookClassify
            if let classifyId = classifyId {
                urlString = "\(urlString)?classifyId=\(classifyId)"
            }
            if SiSYPHEAuth.isSignIn && !share {
                urlString += "&token=\(SiSYPHEAuth.token)"
            }
            return urlString
        case .saleCalendarMine:
            updateWebViewLayout()
            var urlString = QWebUrl.saleCalendarMine
            if SiSYPHEAuth.isSignIn && !share {
                urlString += "?token=\(SiSYPHEAuth.token)"
            }
            return urlString
        }
    }
    
    private func updateWebViewLayout(_ top :CGFloat = 0) {
        toolsWebView.snp.remakeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: top, left: 0, bottom: 0, right: 0))
            make.width.equalTo(view)
            make.height.equalTo(view.snp.height).offset(-top)
        }
    }
    
    // MARK: - Action
    
    override func leftAction() {
        if !canPop {
            canPop = true
            return
        }
        super.leftAction()
    }
    
    @objc private func screenCaptureStatusChanged() {
        let screen = UIScreen.main
        if screen.isCaptured {
            // 屏幕正在被截屏或录制
            // 在这里可以执行禁止截屏的操作
            UIPasteboard.general.string = ""
        } else {
            // 屏幕截屏或录制已停止
            // 在这里可以执行允许截屏的操作
            onUserCaptureScreenClick()
        }
    }
    
    // MARK: - lazy properties
    
    lazy var webContainerView = UIScrollView().then { scrollView in
        scrollView.addEmptyDataSet(scrollView)
        scrollView.addSubview(self.toolsWebView)
        scrollView.isScrollEnabled = false
        scrollView.showsVerticalScrollIndicator = false
        scrollView.showsHorizontalScrollIndicator = false
        scrollView.bounces = false
        if #available(iOS 11, *) {
            scrollView.contentInsetAdjustmentBehavior = .never
        }
        scrollView.contentSize = CGSize(width: QWidthScreen, height: QHeightScreen)
        self.toolsWebView.snp.makeConstraints { maker in
            maker.width.equalTo(QWidthScreen)
            maker.left.equalTo(0)
            maker.height.equalTo(QHeightScreen - QHeightStatus)
            maker.top.equalTo(QHeightStatus)
        }
    }
    
    lazy var toolsWebView: WKWebView = {
        let view = QKitHelper.loadWebView()
        //        let view = WKWebView(frame: .zero, configuration: configuration)
        view.scrollView.showsVerticalScrollIndicator = false
        view.scrollView.showsHorizontalScrollIndicator = false
        // 8月2 前端要求去掉
        //        view.scrollView.bounces = false
        view.backgroundColor = .clear
        view.isOpaque = false
        // view.growingAttributesDonotTrack = true
        if #available(iOS 11.0, *) {
            view.scrollView.contentInsetAdjustmentBehavior = .never
        }
        view.keyboardDisplayRequiresUserAction = false
        view.si.removeInputAccessory()
        return view
    }()
    
    /// 一键加购弹窗
    lazy var buyView: ActivitiesToolBuyView = {
        let view = ActivitiesToolBuyView()
        return view
    }()
    
    /// 选择城市
    lazy var selectCityView: SSFBookSelectShopView = {
        let view = SSFBookSelectShopView()
        view.selectCityBlock = { [weak self] model in
            // 选择了城市
            guard let self = self else { return }
            self.openSelectCity(paramsData: ["code": 200,
                                             "data": ["cityName": model.cityAddressName,
                                                      "cityCode": model.cityAddress]])
        }
        return view
    }()
    
    /// 拍照或者相册选择图片
    private lazy var avatarView = QAvatarView().then { view in
        view.cancelClosure = { [weak self]  in
            guard let self = self else { return }
            self.selectAndUploadPicture(images: [])
        }
        view.deniedClosure = { [weak self]  in
            guard let self = self else { return }
            self.openCameraAndCameraPermissions()
        }
        view.resultClosure = { [weak self] images in
            guard let self = self else { return }
            if images.count > 0 {
                self.selectAndUploadPicture(images: images)
            }
        }
    }
    
    // MARK: - shareKit properties
    
    lazy var shareKit: ImageViewShareKit = {
        let shareViewKit = ImageViewShareKit()
        shareViewKit.shareViewStyle = .littleKingCardShareChannel
        return shareViewKit
    }()
    
    lazy var shareH5ActivityKit: ImageViewShareKit = {
        let shareViewKit = ImageViewShareKit()
        shareViewKit.shareViewStyle = .activityH5LinkShareChannal
        return shareViewKit
    }()
    
    var shareActivityKit: ImageViewShareKit?
    
    lazy var shareViewKit = ImageViewShareKit()
    
    // MARK: - other properties
    
    // MARK: - deinit
    
    deinit {
        sis_JSBridge.clearWebViewControllerAndCancel()
        QNotification.removeObserver(self)
        QKitHelper.removeWebView(self.toolsWebView)
    }
}

extension ActivitiesToolsVC: WKNavigationDelegate, WKScriptMessageHandler {
    func webView(_ webView: WKWebView, didFinish navigation: WKNavigation!) {
        sis_JSBridge.inject { (success) in
            ///注入
            DebugLogTool.sprint("[H5 Container]: inject jsbridge \(success ? "success" : "failed").")
        }
        if NetwrokMonitor.shared.status.value == .notReachable {
            isLoadFailed = true
            webContainerView.si.reloadEmptyView(.lost)
            webView.isHidden = true
            customNavBarView.isHidden = false
            ///日志
            Tracker.track(event: QBuryPoint.SystemLog, properties: ["SystemLogType":"ActivitiesToolsVC", "SystemEventType":"loaded", "SystemData":["url":getWebUrl(), "state":"notReachable"]])
        } else {
            /* 等待强更版本时 上线，需要与前端配合，目前测试如何前端开启JS下载字体加载，则该方法无效果
             setupSCFamily()
             */
            customNavBarView.isHidden = true
            webContainerView.si.removeEmptyView()
            webView.isHidden = false
            isLoadFailed = false
            if webDidFinish == false {
                webDidFinish = true
            }
            ///日志
            Tracker.track(event: QBuryPoint.SystemLog, properties: ["SystemLogType":"ActivitiesToolsVC", "SystemEventType":"loaded", "SystemData":["url":getWebUrl(), "state":"success"]])
        }
        QLoadActivity.share.dismiss()
    }
    
    func webView(_ webView: WKWebView, didFail navigation: WKNavigation!, withError error: Error) {
        isLoadFailed = true
        webContainerView.si.reloadEmptyView(.faild)
        //        webContainerView.emptyState = (.faild, { [weak self] () in
        //            self?.loadWebView()
        //        })
        webView.isHidden = true
        customNavBarView.isHidden = false
        QLoadActivity.share.dismiss()
        ///日志
        Tracker.track(event: QBuryPoint.SystemLog, properties: ["SystemLogType":"ActivitiesToolsVC", "SystemEventType":"loaded", "SystemData":["url":getWebUrl(), "state":"faild", "error":error.localizedDescription]])
    }
    
    func webView(_ webView: WKWebView, didFailProvisionalNavigation navigation: WKNavigation!, withError error: Error) {
        isLoadFailed = true
        webContainerView.si.reloadEmptyView(.faild)
        webView.isHidden = true
        customNavBarView.isHidden = false
        QLoadActivity.share.dismiss()
        ///日志
        Tracker.track(event: QBuryPoint.SystemLog, properties: ["SystemLogType":"ActivitiesToolsVC", "SystemEventType":"loaded", "SystemData":["url":getWebUrl(), "state":"lost", "error":error.localizedDescription]])
    }
    
    func webView(_ webView: WKWebView, decidePolicyFor navigationAction: WKNavigationAction, decisionHandler: @escaping (WKNavigationActionPolicy) -> Void) {
        // 获取请求的 URL
        if let url = navigationAction.request.url {
            if sis_JSBridge.canHandle(url) {
                sis_JSBridge.handle(url)
                decisionHandler(.cancel)
                return
            }
            if !url.absoluteString.contains("http") {
                decisionHandler(.cancel)
                return
            }
            if url.absoluteString.contains("//itunes.apple.com") {
                UIApplication.shared.open(url, options: [:], completionHandler: nil)
                decisionHandler(.cancel)
                return
            }
        }
        decisionHandler(.allow)
    }
    
    func userContentController(_ userContentController: WKUserContentController, didReceive message: WKScriptMessage) {
        ///日志
        Tracker.track(event: QBuryPoint.SystemLog, properties: ["SystemLogType":"ActivitiesToolsVC", "SystemEventType":"PostMessage", "SystemData":["url":getWebUrl(), "name":message.name]])
        switch message.name {
        case activitiesToolsBack:
            leftAction()
            
        case toCoupon:
            routeToURL(SiSYPHEURLPathMap.routeUserCouponList.rawValue)
            
        case activitiesToolsCart:
            if QLink.hasJumpLogin() {
                let cartVC = CartVC()
                QLink.link(cartVC)
            }
            
        case activitiesToolsLogin:
            if !SiSYPHEAuth.isSignIn {
                QLink.linkLogin()
            }
        case h5ActionAddCart,h5ActionAddCartWithGroup:
            if !SiSYPHEAuth.isSignIn {
                QLink.linkLogin()
                returnAddCartWithGroupResult(result: false)
                return
            }
            let param = (message.body as? String) ?? ""
            let paramString = param.removingPercentEncoding
            guard let jsonString = paramString else { return }
            let dict = String.getDictionaryFromJSONString(jsonString: jsonString)
            if let spuCode = dict["spuCode"] as? String {
                //                if message.name == h5ActionAddCart {
                //                    SKUComponent.show(from: nil, spuCode: spuCode, actionStyle: .cart, lifeModelLoaded: { _ in
                //                    })
                //                } else {
                //                    SKUComponent.show(from: nil, spuCode: spuCode, actionStyle: .cart, skuPageChannel: .h5goodsDetail)
                //                }
                SKUSheet.show(spuCode: spuCode,
                              usageChannel: .CART)
            } else {
                SIToast.makeToast("该商品不存在", .warning)
            }
        case activitiesToolsGoodsDetail:
            let param = (message.body as? String) ?? ""
            let paramString = param.removingPercentEncoding
            guard paramString != nil else {
                return QToast(message: "参数异常")
            }
            let dict = String.getDictionaryFromJSONString(jsonString: paramString!)
            
            var campaignCode_Pvar = ""
            if let spuCode = (dict["spuCode"] as? String), let spuType = (dict["spuType"] as? Int) {
                if let campaignCode = (dict["campaignCode"] as? String), campaignCode.count > 0 {
                    campaignCode_Pvar = campaignCode
                }
                
                let vcModel = GoodsLinkModel(spuType: spuType, spuCode: spuCode, sourcePage: "自定义页")
                if dict["isShowShare"] as? Bool ?? false {
                    vcModel.showShareCoverTip = true
                }
                vcModel.campaignCode_Pvar = activityChannel.count > 0 ? campaignCode_Pvar : ""
                vcModel.campaignChannelCode_Pvar = activityChannel
                QLink.linkGoodsVC(from: vcModel)
            }
            
        case activitiesToolsShare:
            let param = (message.body as? String) ?? ""
            let paramString = param.removingPercentEncoding
            guard paramString != nil else {
                return QToast(message: "参数异常")
            }
            let dict = String.getDictionaryFromJSONString(jsonString: paramString!)
            if let shareTitle = dict["shareTitle"] as? String,
               let shareDescribe = dict["shareDescribe"] as? String,
               let shareImg = dict["shareImg"] as? String {
                let shareSquareImg = dict["shareSquareImg"] as? String
                /// 海报链接
                let posterImg = dict["posterImg"] as? String
                /// H5类型 - 目前可判断是否为30周年活动
                let webType = dict["pageType"] as? String
                let pageName = dict["pageName"] as? String
                /// 1008陈娜添加公用shareUrl
                let h5ShareUrl = dict["shareUrl"] as? String ?? ""
                
                /// 是否隐藏bottom的二维码
                let noBottomCode = dict["noBottom"] as? Bool ?? false
                
                var urlImg = URL(string: shareImg)
                
                self.h5ShareWebType = webType ?? ""
                
                if pageType == .activity && shareSquareImg != nil {
                    if !shareSquareImg!.isEmpty {
                        urlImg = URL(string: shareSquareImg)
                    }
                }
                if let url = urlImg {
                    //                    QLoadActivity.share.loading()
                    KingfisherManager.shared.retrieveImage(with: url) { result in
                        QLoadActivity.share.dismiss()
                        switch result {
                        case let .success(imageResult):
                            let shareModel = ShareModel()
                            shareModel.thumbImage = imageResult.image.compressed(quality: 0.02)
                            shareModel.title = shareTitle
                            shareModel.desc = shareDescribe
                            shareModel.coverImage = shareImg
                            shareModel.posterImg = posterImg
                            shareModel.shareChannel = pageName
                            shareModel.noBottomCode = noBottomCode
                            
                            let shareUrl = self.getWebUrl(share: true)
                            let cut = "/\(QInfo.version!.replacingOccurrences(of: ".", with: "_"))"
                            // 30周年分享 去除蒙层 isShare=1
                            let resultUrl = shareUrl.replacingOccurrences(of: cut, with: "").replacingOccurrences(of: "isShare=1", with: "isShare=0")
                            debugPrint("resultUrl:\(resultUrl)   cut:\(cut)")
                            /// 1008陈娜添加公用shareUrl
                            if h5ShareUrl.count > 0 {
                                shareModel.shareUrl = h5ShareUrl
                            } else {
                                shareModel.shareUrl = resultUrl
                            }
                            shareModel.simShareUrl = resultUrl
                            
                            var viewStyle = ImageShareViewStyle.activityListLinksShareChannal
                            if self.pageType == .seckill {
                                shareModel.shareType = 2
                            } else if self.pageType == .activity {
                                shareModel.shareType = 3
                                shareModel.squareImgUrl = shareSquareImg ?? ""
                                // 判断是否是海报分享
                                if let posterImg = posterImg {
                                    if !posterImg.isEmpty {
                                        viewStyle = ImageShareViewStyle.activityH5ShareChannal
                                    }
                                }
                            } else if self.pageType == .blockbuster || self.pageType == .notes01Flow {
                                shareModel.shareType = 3
                                shareModel.squareImgUrl = shareSquareImg ?? ""
                            }
                            // 判断是否为30周年活动
                            if webType == "thirtyYears" {
                                viewStyle = ImageShareViewStyle.yearsActivityH5LinkShareChannal
                            } else if webType == "notesMainShare" {
                                viewStyle = ImageShareViewStyle.yearsActivityH5LinkShareChannal
                            }
                            
                            ImageShareActionView.initWithStyle(viewStyle: viewStyle, show: true,
                                                               actionEventBlock: { [weak self] eventType, _ in
                                if eventType == .makerPosterType {
                                    // 提前加载图片
                                    var urlString = posterImg ?? ""
                                    if urlString.containsChineseCharacters {
                                        urlString = urlString.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed) ?? ""
                                    }
                                    if let url = URL(string: urlString) {
                                        KingfisherManager.shared.retrieveImage(with: url) { _ in
                                            self?.shareH5ActivityKit.shareModel = shareModel
                                            self?.shareH5ActivityKit.showCardType(cardType: .h5ReadActivity)
                                            self?.shareH5ActivityKit.actionEventBlock = { [weak self] eventType, _ in
                                                if eventType != .makerPosterType && eventType != .savePhotos {
                                                    // 30周年分享获取勋章
                                                    self?.shareSucessToH5()
                                                }
                                            }
                                            self?.shareH5ActivityKit.shareSuccessBlock = { [weak self] eventType, _, flag in
                                                if flag && eventType != .savePhotos {
                                                    SIToast.makeToast("分享成功")
                                                } else if flag {
                                                    // 30周年分享获取勋章
                                                    self?.shareSucessToH5()
                                                }
                                            }
                                        }
                                    }
                                } else if eventType != .savePhotos {
                                    // 30周年分享获取勋章
                                    self?.shareSucessToH5()
                                }
                            },
                                                               shareModel: shareModel,
                                                               shareSuccessBlock: { [weak self] eventType, _, flag in
                                if flag && eventType != .savePhotos {
                                    SIToast.makeToast("分享成功")
                                } else if flag {
                                    // 30周年分享获取勋章
                                    self?.shareSucessToH5()
                                }
                            })
                        default:
                            break
                        }
                    }
                }
            }
        case activitiesToolsCardShare:
            let param = (message.body as? String) ?? ""
            let paramString = param.removingPercentEncoding
            guard paramString != nil else {
                return QToast(message: "参数异常")
            }
            let dict = String.getDictionaryFromJSONString(jsonString: paramString!)
            if let rank = dict["rank"] as? Int,
               let shareBackgroundImage = dict["shareBackgroundImage"] as? String {
                let shareModel = ShareModel()
                shareModel.coverImage = shareBackgroundImage
                shareModel.orderRank = rank.string
                shareModel.shareUrl = getWebUrl(share: true)
                shareKit.shareModel = shareModel
                shareKit.showCardType(cardType: .littleKingBook)
                shareKit.shareSuccessBlock = { [weak self] eventType, _, flag in
                    if flag && eventType != .savePhotos {
                        SIToast.makeToast("分享成功")
                    }
                }
            }
            
        case onShareToWeixin:
            let param = (message.body as? String) ?? ""
            let paramString = param.removingPercentEncoding
            guard paramString != nil else {
                return QToast(message: "参数异常")
            }
            let dict = String.getDictionaryFromJSONString(jsonString: paramString!)
            
            let shareTitle = dict["shareTitle"] as? String ?? ""
            let shareDescribe = dict["shareDescribe"] as? String ?? ""
            let imageUrl = dict["shareImg"] as? String ?? ""
            let shareUrl = dict["shareUrl"] as? String ?? ""
            
            uploadShareImg(urlString: imageUrl) { [weak self] thumbImage in
                
                self?.weixinShare(shareTitle: shareTitle, shareDescribe: shareDescribe, shareUrl: shareUrl, thumbImage: thumbImage)
                
            } failBlock: { [weak self] in
                self?.weixinShare(shareTitle: shareTitle, shareDescribe: shareDescribe, shareUrl: shareUrl, thumbImage: UIImage())
            }
            
        case activitiesToolsRemind: /// 小王子 系统日历订阅
            let param = (message.body as? String) ?? ""
            let paramString = param.removingPercentEncoding
            guard paramString != nil else {
                return QToast(message: "参数异常")
            }
            let dict = String.getDictionaryFromJSONString(jsonString: paramString!)
            if let time = dict["date"] as? Int, time > 0 {
                let date = Date(timeIntervalSince1970: TimeInterval(time))
                // 日历提醒
                let eventStore = EKEventStore()
                eventStore.requestAccess(to: .event) { granted, error in
                    
                    if error != nil {
                        DebugLogTool.sprint(error ?? "错误")
                    } else if !granted {
                        QToast(message: "日历无访问权限,无法添加日历提醒哦！")
                    } else {
                        let event = EKEvent(eventStore: eventStore)
                        event.title = "西西弗新品订阅提醒：《小王子》诞生80周年限定MINI纪念版开售"
                        event.notes = "《小王子》诞生80周年限定MINI纪念版将于2022-11-04 10:00:00开始抢购，敬请关注"
                        // 开始时间
                        event.startDate = date
                        // 结束时间
                        event.endDate = date
                        // 设置提醒
                        event.addAlarm(EKAlarm(relativeOffset: -60 * 1))
                        // 必须设置：系统的日历
                        event.calendar = eventStore.defaultCalendarForNewEvents
                        do {
                            QToast(message: "添加日历提醒成功！")
                            _ = try eventStore.save(event, span: .thisEvent)
                        } catch {
                            DebugLogTool.sprint(error)
                        }
                    }
                }
            }
        case activitiesToolsPreLoadImage:
            let param = (message.body as? String) ?? ""
            let paramString = param.removingPercentEncoding
            guard paramString != nil else {
                return QToast(message: "参数异常")
            }
            let dict = String.getDictionaryFromJSONString(jsonString: paramString!)
            if let preLoadImageUrl = dict["url"] as? String {
                UIImageView().si.loadImagePath(path: preLoadImageUrl)
            }
            // 一键加购
        case activitiesToolsAddCardList:
            if !SiSYPHEAuth.isSignIn {
                QLink.linkLogin()
                return
            }
            let param = (message.body as? String) ?? ""
            let paramString = param.removingPercentEncoding
            let dict = String.getDictionaryFromJSONString(jsonString: paramString!)
            if let spuCodeList = dict["spuCodeList"] as? [String] {
                viewModel.getBookList(ids: spuCodeList)
            }
            // 跳转文章
        case articleToDetail:
            let param = (message.body as? String) ?? ""
            let paramString = param.removingPercentEncoding
            if let model = JSONDeserializer<ArticleH5PushModel>.deserializeFrom(json: paramString) {
                // >0 跳转文章, = 0 商品或文创
                if model.style == .none {
                    let vcModel = GoodsLinkModel(spuType: model.spuType, spuCode: model.spuCode, sourcePage: "文章页")
                    QLink.linkGoodsVC(from: vcModel)
                } else {
                    if model.status == .delete {
                        QToast(message: "此内容已被删除")
                    } else if model.status == .release {
                        let articleModel = model.articleListModel()
                        let articleVC = ArticleDetailVC()
                        articleVC.OriginPage_Pvar = "文章页"
                        articleVC.model = articleModel
                        QLink.link(articleVC)
                    } else {
                        QToast(message: "此内容已被作者撤回")
                    }
                }
            }
            // 积分
        case activitiesToolsToTntegral:
            routeToURL(SiSYPHEURLPathMap.routeMyIntergralVC.rawValue)
            // 支付
        case activitiesToolsToPay:
            if !SiSYPHEAuth.isSignIn {
                QLink.linkLogin()
                return
            }
            
            let param = (message.body as? String) ?? ""
            let paramString = param.removingPercentEncoding
            let dict = String.getDictionaryFromJSONString(jsonString: paramString!)
            
            let orderInfo = QOrderInfoModel()
            orderInfo.orderCode = dict["orderCode"] as? String ?? ""
            orderInfo.payRemainingTime = dict["payTime"] as? Int ?? 0
            orderInfo.tradeAmount = dict["payMoney"] as? Double ?? 0
            orderInfo.integral = dict["payIntegral"] as? Double ?? 0
            orderInfo.tradeModel = dict["tradeModel"] as? String ?? ""
            if dict["orderType"] as? String ?? "" == "PRE_SALE_SELF_PICKUP" {
                orderInfo.orderType = OrderTypeEnum.PRE_SALE_SELF_PICKUP
            } else if dict["orderType"] as? String ?? "" == "ONLINE_RETAIL" {
                orderInfo.orderType = OrderTypeEnum.ONLINE_RETAIL
            } else if dict["orderType"] as? String ?? "" == "ONLINE_PRE_SALES" {
                orderInfo.orderType = OrderTypeEnum.ONLINE_PRE_SALES
            } else if dict["orderType"] as? String ?? "" == "PAY_DIFFERENCE" {
                orderInfo.orderType = OrderTypeEnum.PAY_DIFFERENCE
            } else if dict["orderType"] as? String ?? "" == "OFFLINE_RETAIL" {
                orderInfo.orderType = OrderTypeEnum.OFFLINE_RETAIL
            }
            
            let cashierVC = CashierVC()
            cashierVC.viewModel = CashierViewModel(orderInfo: orderInfo)
            cashierVC.entranceType = .cart
            if orderInfo.tradeModel == "SECKILL" {
                cashierVC.payType = .noChose
            }
            
            if orderInfo.orderType == .PRE_SALE_SELF_PICKUP {
                canPop = false
                if var viewControllers = navigationController?.viewControllers {
                    viewControllers.removeLast()
                    viewControllers.append(cashierVC)
                    navigationController?.setViewControllers(viewControllers, animated: true)
                }
            } else {
                QLink.link(cashierVC)
            }
            
            QNotification.post(name: QNotificationKey.orderFresh.name, object: nil)
        case customJumpCommon:
            linkTypeJsMessage(message: message)
        case toPublishBookList:
            // 跳转书单发布器
            routeToURL(SiSYPHEURLPathMap.routeReadArticlePublisher.rawValue)
        case toPublishRead:
            // 跳转阅读发布器
            routeToURL(SiSYPHEURLPathMap.routePublishDynamicRead.rawValue)
        case toRead423Detail:
            // 跳转内容详情页  - 参数 id， reviewType
            let param = (message.body as? String) ?? ""
            let paramString = param.removingPercentEncoding
            guard paramString != nil else {
                return QToast(message: "参数异常")
            }
            let dict = String.getDictionaryFromJSONString(jsonString: paramString!)
            guard let reviewID = dict["id"] as? String, let reviewType = dict["reviewType"] as? Int else {
                return QToast(message: "参数异常")
            }
            
            if reviewType == 4 {
                routeToURL(SiSYPHEURLPathMap.routeReadBookExtract.rawValue, ["categoryId": reviewID, "refType": CommentRefType.bookList.rawValue, "commentSourceFrom": pageFrom])
            } else if reviewType == 5 {
                routeToURL(SiSYPHEURLPathMap.routeReadBookExtract.rawValue, ["categoryId": reviewID, "refType": CommentRefType.readMonth.rawValue, "commentSourceFrom": pageFrom])
            }
            
            //
            //            let vc = ReviewDetailVC()
            //            vc.firstSourcePage_Evar = pageFrom
            //            if reviewType == 4 {
            //                vc.refTuple = (reviewID, CommentRefType.bookList.rawValue)
            //            } else if reviewType == 5 {
            //                vc.refTuple = (reviewID, CommentRefType.readMonth.rawValue)
            //            }
            //            QLink.link(vc)
            
        case onSaleCalendarWanted:
            // 跳转内容详情页  - 参数 id， reviewType
            let param = (message.body as? String) ?? ""
            let paramString = param.removingPercentEncoding
            guard paramString != nil else {
                return QToast(message: "参数异常")
            }
            let dict = String.getDictionaryFromJSONString(jsonString: paramString!)
            guard let busterID = dict["id"] as? Int, let wantedNum = dict["wantedNum"] as? Int, let wanted = dict["wanted"] as? Bool else {
                return QToast(message: "参数异常")
            }
            
            let model = HomeWantedModel()
            model.busterID = "\(busterID)"
            model.wantedNum = wantedNum
            model.wanted = wanted
            
            var arrayModels = ShareData.instance.homeActionModel.wantArray
            
            if let index = arrayModels.firstIndex(where: { $0.busterID == model.busterID }) {
                // 旧模型存在，替换
                arrayModels[index] = model
            } else {
                // 旧模型不存在，追加新模型
                arrayModels.append(model)
            }
            ShareData.instance.homeActionModel.wantArray = arrayModels
            
        case toSingleShare:
            let param = (message.body as? String) ?? ""
            let paramString = param.removingPercentEncoding
            let dict = String.getDictionaryFromJSONString(jsonString: paramString!)
            let reviewId = dict["reviewId"] as? String ?? ""
            viewModel.fetchReadMonthDetailInfo(reviewId: reviewId, showHud: true)
        case getFromPage:
            pageFormInfo()
        case showNavigation:
            toolsWebView.snp.remakeConstraints { maker in
                maker.width.equalTo(QWidthScreen)
                maker.left.equalTo(0)
                maker.height.equalTo(QHeightScreen - QHeightStatus)
                maker.top.equalTo(QHeightStatus)
            }
        case getVersion:
            postVersion()
        case getDeviceUUid:
            postDeviceUUid()
        case getCurrentPosition:
            // 定位
            LocationManager.instance.start()
        case openSelectStoreModal:
            // 选择门店
            let param = (message.body as? String) ?? ""
            let paramString = param.removingPercentEncoding
            guard paramString != nil else {
                return QToast(message: "参数异常")
            }
            
            let dict = String.getDictionaryFromJSONString(jsonString: paramString!)
            guard let preSaleId = dict["preSaleId"] as? String, let preSaleSkuCode = dict["preSaleSkuCode"] as? String, let located = dict["located"] as? Bool else {
                return QToast(message: "参数异常")
            }
            let selecShopView = SSFBookSelectShopView(pageType: ModalViewType.pickedUpSelectStore, preSaleId: preSaleId, preSaleSkuCode: preSaleSkuCode, located: located)
            selecShopView.selectShopBlock = { [weak self] model in
                // 选择了门店
                guard let self = self else { return }
                var params: [String: Any] = [String: Any]()
                params["code"] = 200
                params["data"] = ["stationCode": model.stationCode]
                self.openSelectStore(paramsData: params)
            }
            selecShopView.showType(type: .pickedUpSelectStore)
        case openSelectCityModal:
            // 选择城市
            let param = (message.body as? String) ?? ""
            let paramString = param.removingPercentEncoding
            guard paramString != nil else {
                return QToast(message: "参数异常")
            }
            
            let dict = String.getDictionaryFromJSONString(jsonString: paramString!)
            guard let preSaleId = dict["preSaleId"] as? String, let preSaleSkuCode = dict["preSaleSkuCode"] as? String else {
                return QToast(message: "参数异常")
            }
            
            selectCityView.showType(type: .pickedUpOnlySelectCity, preSaleId: preSaleId, preSaleSkuCode: preSaleSkuCode)
        case openMapsActionSheet:
            // 打开地图选择面板
            let param = (message.body as? String) ?? ""
            let paramString = param.removingPercentEncoding
            guard paramString != nil else {
                return QToast(message: "参数异常")
            }
            
            let dict = String.getDictionaryFromJSONString(jsonString: paramString!)
            guard let showName = dict["showName"] as? String, let lat = dict["latitude"] as? Double, let lng = dict["longitude"] as? Double, let blat = dict["blatitude"] as? Double, let blng = dict["blongitude"] as? Double else {
                return QToast(message: "参数异常")
            }
            
            let navigationModalView = NavigationModalView()
            let model: StoreInfoModel = StoreInfoModel()
            model.showName = showName
            model.glatitude = lat
            model.glongitude = lng
            model.blatitude = blat
            model.blongitude = blng
            navigationModalView.show(with: model)
        case toShowMyMedal:
            let param = (message.body as? String) ?? ""
            let paramString = param.removingPercentEncoding
            guard paramString != nil else {
                return QToast(message: "参数异常")
            }
            
            let dict = String.getDictionaryFromJSONString(jsonString: paramString!)
            if let shareModel = AwardDetailModel.deserialize(from: dict) {
                var type = AwardShareAlertType.get
                if let isFirst = dict["isFirst"] as? Bool, isFirst {
                    type = AwardShareAlertType.shareSuccessGet
                }
                AwardShareAlertView(type: type, model: shareModel).show { [weak self] in // 分享回调
                    guard let self = self else { return }
                    let shareViewKit = ImageViewShareKit().then { kit in
                        kit.shareViewStyle = .activityH5LinkShareChannal
                    }
                    self.shareActivityKit = shareViewKit
                    shareViewKit.shareModel = shareModel.getShareModel()
                    shareViewKit.showCardType(cardType: shareModel.is30Year() ? .yearsAward : .award)
                }
            }
        case toShareMaterialMedal: // 分享实体勋章
            let param = (message.body as? String) ?? ""
            let paramString = param.removingPercentEncoding
            guard paramString != nil else {
                return QToast(message: "参数异常")
            }
            let dict = String.getDictionaryFromJSONString(jsonString: paramString!)
            if let shareModel = YearsEntityShareModel.deserialize(from: dict) {
                QLoadActivity.share.loading()
                let group = DispatchGroup()
                for item in shareModel.medalList {
                    group.enter()
                    uploadShareImg(urlString: item.medalUrl) { img in
                        item.medalImg = img
                        group.leave()
                    }
                }
                // current
                group.enter()
                uploadShareImg(urlString: shareModel.currentMedal.medalUrl) { img in
                    shareModel.currentMedal.medalImg = img
                    group.leave()
                }
                group.notify(queue: .main) {
                    self.yearsEntityShare(model: shareModel)
                }
            }
            break
        case toMall: // 跳转购书首页
            if let currentVC = NSObject.getCurrentVC(), let _ = TabBarViewController.instance.viewControllers?[2] as? MallVC {
                if let firstVC = currentVC.navigationController?.viewControllers.first, firstVC.isKind(of: TabBarViewController.self) {
                    currentVC.navigationController?.popToRootViewController(animated: true)
                } else {
                    // 从搜索进入时
                    currentVC.dismiss(animated: true)
                }
                TabBarViewController.instance.selectedIndex = 1
                //                mallVC.selectType = SiSYPHEMallRootVC.MallMenuType.mall
            }
            break
            
        case toIndex: // 跳转购书首页
            /// 0511 冷启动时外部链接跳转
            if si.dealColdLuach() {
                return
            }
            QLink.linkHome(index: 0, 0.8)
            break
        case onUserCaptureScreen: // 开启禁止截屏
            QNotification.addObserver(self, selector: #selector(screenCaptureStatusChanged), name: UIScreen.capturedDidChangeNotification, object: nil)
            QNotification.addObserver(self, selector: #selector(screenCaptureStatusChanged), name: UIApplication.userDidTakeScreenshotNotification, object: nil)
            break
        case offUserCaptureScreen: // 关闭禁止截屏
            QNotification.removeObserver(self, name: UIScreen.capturedDidChangeNotification, object: nil)
            QNotification.removeObserver(self, name: UIApplication.userDidTakeScreenshotNotification, object: nil)
            break
        case openSystemSettings: // 打开系统设置
            UIApplication.shared.open(URL(string: UIApplication.openSettingsURLString)!)
            break
        case linkWithTypeClearTask: // 移除当前 - 跳转后
            // 目前只移除push
            linkTypeJsMessage(message: message)
            // 动画完成后 移除
            DispatchQueue.main.asyncAfter(deadline: .now() + 1) {
                guard var viewControllers = self.si.getCurrentVC()?.navigationController?.viewControllers, viewControllers.count > 2 else { return }
                viewControllers.remove(at: viewControllers.count - 2)
                self.navigationController?.viewControllers = viewControllers
            }
            break
        case toShareBookPark: // 30周年单个出版社分享
            let param = (message.body as? String) ?? ""
            let paramString = param.removingPercentEncoding
            guard paramString != nil else {
                return QToast(message: "参数异常")
            }
            let dict = String.getDictionaryFromJSONString(jsonString: paramString!)
            let pageName = dict["pageName"] as? String ?? ""
            let shareUrl = getWebUrl(share: true)
            let cut = "/\(QInfo.version!.replacingOccurrences(of: ".", with: "_"))"
            // 30周年分享 去除蒙层 isShare=1
            let resultUrl = shareUrl.replacingOccurrences(of: cut, with: "").replacingOccurrences(of: "isShare=1", with: "isShare=0")
            debugPrint("resultUrl:\(resultUrl)   cut:\(cut)")
            // 当前为 30周年单出版社分享
            if let bookPark = YearsPressShareModel.deserialize(from: dict["bookPark"] as? [String: Any]) {
                yearsOnePosterShare(bookPark: bookPark, pageName: pageName, shareUrl: resultUrl)
            }
            break
        case onNavigationBack: // 监听并禁用返回
            // 禁用滑动返回上一页的手势
            if let nav = navigationController as? SZHNavigationVC {
                nav.popGestureRecognizerEnabled = false
            }
            break
        case offNavigationBack: // 取消禁用返回和监听
            if let nav = navigationController as? SZHNavigationVC {
                nav.popGestureRecognizerEnabled = true
            }
            break
        case toScienceFiction: //科幻月分享
            let param = (message.body as? String) ?? ""
            let paramString = param.removingPercentEncoding
            guard paramString != nil else {
                return QToast(message: "参数异常")
            }
            let dict = String.getDictionaryFromJSONString(jsonString: paramString!)
            if let scienceFictionModel = ScienceFictionShareModel.deserialize(from: dict as? [String: Any]) {
                let urlImg = URL(string: scienceFictionModel.shareThumbnailsUrl)
                if let url = urlImg {
                    KingfisherManager.shared.retrieveImage(with: url) { result in
                        QLoadActivity.share.dismiss()
                        switch result {
                        case let .success(imageResult):
                            let shareModel = ShareModel()
                            shareModel.thumbImage = imageResult.image.compressed(quality: 0.02)
                            shareModel.title = scienceFictionModel.title
                            shareModel.desc = scienceFictionModel.briefIntroduction
                            shareModel.coverImage = scienceFictionModel.shareThumbnailsUrl
                            shareModel.shareType = 3
                            
                            let shareUrl = self.getWebUrl(share: true)
                            let cut = "/\(QInfo.version!.replacingOccurrences(of: ".", with: "_"))"
                            let resultUrl = shareUrl.replacingOccurrences(of: cut, with: "")
                            shareModel.shareUrl = resultUrl
                            let viewStyle = ImageShareViewStyle.scienceFictionShareChannal
                            let imgView = ImageShareActionView.initWithStyle(viewStyle: viewStyle, show: true,
                                                                             actionEventBlock: { [weak self] eventType, _ in
                                if eventType == .makerPosterType {
                                    // 提前加载图片
                                    self?.scienceFictionPosterShare(scienceModel: scienceFictionModel)
                                    
                                }
                            },
                                                                             shareModel: shareModel,
                                                                             shareSuccessBlock: { [weak self] eventType, _, flag in
                                if flag && eventType != .savePhotos{
                                    SIToast.makeToast("分享成功")
                                }
                            })
                            imgView.actionEvents = []
                        default:
                            break
                        }
                    }
                }
            }
            break
            
        case shareDm01QA: //盗墓笔记分数分享 海报分享
            
            let param = (message.body as? String) ?? ""
            let paramString = param.removingPercentEncoding
            guard paramString != nil else {
                return QToast(message: "参数异常")
            }
            let dict = String.getDictionaryFromJSONString(jsonString: paramString!)
            if let model = Note01ScoreShareModel.deserialize(from: dict as? [String: Any]) {
                
                let shareViewKit = ImageViewShareKit().then { kit in
                    kit.shareViewStyle = .readActivityCardShareChannal
                }
                self.shareViewKit = shareViewKit
                
                let shareModel = ShareModel()
                shareModel.score = model.score
                shareModel.shareUrl = QWebUrl.notes01Activity
                
                self.shareViewKit.shareModel = shareModel
                self.shareViewKit.showCardType(cardType: .notesScore)
            }
            
            break
            
            
        case shareDm01ReservationDetail: //盗墓笔记预约详情分享 链接海报分享
            let param = (message.body as? String) ?? ""
            let paramString = param.removingPercentEncoding
            guard paramString != nil else {
                return QToast(message: "参数异常")
            }
            let dict = String.getDictionaryFromJSONString(jsonString: paramString!)
            if let model = Note01FlowShareModel.deserialize(from: dict as? [String: Any]) {
                let urlImg = URL(string: model.thumbUrl)
                if let url = urlImg {
                    KingfisherManager.shared.retrieveImage(with: url) { result in
                        QLoadActivity.share.dismiss()
                        switch result {
                        case let .success(imageResult):
                            let shareModel = ShareModel()
                            shareModel.thumbImage = imageResult.image.compressed(quality: 0.02)
                            shareModel.title = model.title
                            shareModel.desc = model.subtitle
                            shareModel.coverImage = model.thumbUrl
                            shareModel.shareType = 3
                            shareModel.note01FlowModel = model
                            //不在getWebUrl方法处理,统一在此处处理
                            shareModel.simShareUrl = QWebUrl.notes01Activity
                            shareModel.shareUrl = QWebUrl.notes01Activity
                            let viewStyle = ImageShareViewStyle.blockbusterDetailShareChannal
                            ImageShareActionView.initWithStyle(viewStyle: viewStyle, show: true,
                                                               actionEventBlock: { [weak self] eventType, _ in
                                if eventType == .makerPosterType {
                                    // 提前加载图片
                                    self?.note01FlowPosterShare(shareModel: shareModel)
                                    
                                }
                            },
                                                               shareModel: shareModel,
                                                               shareSuccessBlock: { [weak self] eventType, _, flag in
                                if flag && eventType != .savePhotos{
                                    SIToast.makeToast("分享成功")
                                }
                            })
                        default:
                            break
                        }
                    }
                }
            }
            
            break
            
        case toBlockbusterDetailShare: //重磅详情分享
            let param = (message.body as? String) ?? ""
            let paramString = param.removingPercentEncoding
            guard paramString != nil else {
                return QToast(message: "参数异常")
            }
            let dict = String.getDictionaryFromJSONString(jsonString: paramString!)
            if let model = BlockbusterDetailShareModel.deserialize(from: dict as? [String: Any]) {
                let urlImg = URL(string: model.thumbUrl)
                if let url = urlImg {
                    KingfisherManager.shared.retrieveImage(with: url) { result in
                        QLoadActivity.share.dismiss()
                        switch result {
                        case let .success(imageResult):
                            let shareModel = ShareModel()
                            shareModel.thumbImage = imageResult.image.compressed(quality: 0.02)
                            shareModel.title = model.title
                            shareModel.desc = model.subtitle
                            shareModel.coverImage = model.thumbUrl
                            shareModel.shareType = 3
                            shareModel.blockbusterDetailShareModel = model
                            //不在getWebUrl方法处理,统一在此处处理
                            shareModel.simShareUrl = self.getWebUrl(share: true)
                            shareModel.shareUrl = self.getWebUrl(share: true) + "&isShare=1"
                            let viewStyle = ImageShareViewStyle.blockbusterDetailShareChannal
                            ImageShareActionView.initWithStyle(viewStyle: viewStyle, show: true,
                                                               actionEventBlock: { [weak self] eventType, _ in
                                if eventType == .makerPosterType {
                                    // 提前加载图片
                                    self?.blockbusterDetailPosterShare(shareModel: shareModel)
                                    
                                }
                            },
                                                               shareModel: shareModel,
                                                               shareSuccessBlock: { [weak self] eventType, _, flag in
                                if flag && eventType != .savePhotos{
                                    SIToast.makeToast("分享成功")
                                }
                            })
                        default:
                            break
                        }
                    }
                }
            }
            break
        case getAppConfig: // 获取系统配置
            //            debugPrint("哈哈哈哈哈哈哈哈哈哈")
            self.getDevicesAndAudioConfig()
            break
        case buyNow: // 立即购买
            if !SiSYPHEAuth.isSignIn {
                QLink.linkLogin()
                return
            }
            let param = (message.body as? String) ?? ""
            let paramString = param.removingPercentEncoding
            guard let jsonString = paramString else { return }
            let dict = String.getDictionaryFromJSONString(jsonString: jsonString)
            if let spuCode = dict["spuCode"] as? String {
                //                /// 重磅需要单独埋点
                //                if let sourcePage = dict["sourcePage"] as? String , sourcePage == "sale-calendar" {
                //                    let dataDict = dict["bigDataParams"] as? [String:String]
                //                    let blockbusterID = dataDict?["id"] ?? ""
                //                    SKUComponent.show(from: nil, spuCode: spuCode, actionStyle: .buy, skuPageChannel: .h5blockbuster, blockbusterID: blockbusterID)
                //                } else {
                //                    SKUComponent.show(from: nil, spuCode: spuCode, actionStyle: .buy, skuPageChannel: .h5goodsDetail)
                //                }
                SKUSheet.show(spuCode: spuCode,
                              usageChannel: .BUY_NOW)
            } else {
                SIToast.makeToast("该商品不存在", .warning)
            }
            
            break
        case goodsActivities: // H5商品详情调取商品活动列表
            let param = (message.body as? String) ?? ""
            let paramString = param.removingPercentEncoding
            guard paramString != nil else {
                return QToast(message: "参数异常")
            }
            let dict = String.getDictionaryFromJSONString(jsonString: paramString!)
            
            let lifeModel = LifeModel()
            if let skusParam = dict["skus"] as? [Any], let object = JSONDeserializer<LifeSkuModel>.deserializeModelArrayFrom(array: skusParam) as? [LifeSkuModel] {
                lifeModel.skus = object
            }
            if let spuCode = dict["spuCode"] {
                lifeModel.spuCode = spuCode as? String ?? ""
            }
            if let goodsAggListParam = dict["goodsAggList"] as? [Any], let object = JSONDeserializer<LifeSkuModel>.deserializeModelArrayFrom(array: goodsAggListParam) as? [LifeSkuModel] {
                lifeModel.goodsAggList = object
            }
            if let goodsActivityDTOSParam = dict["goodsActivityDTOS"] as? [Any], let object = JSONDeserializer<ProductActivityModel>.deserializeModelArrayFrom(array: goodsActivityDTOSParam) as? [ProductActivityModel]  {
                lifeModel.goodsActivityDTOS = object
                lifeModel.dealWithActivityDisplayStyle()
            }
            if lifeModel.activityGoodsDetailDisplayStyle == .onlySingleConditions {
                if let goodsActivityDTOS = lifeModel.goodsActivityDTOS {
                    self.jumpGoodsActivityDetail(by: goodsActivityDTOS.first!)
                }
            } else {
                if lifeModel.activityGoodsDetailDisplayStyle != .onlyConditions {
                    if !SiSYPHEAuth.isSignIn {
                        QLink.linkLogin(from: self)
                        return
                    }
                }
                let activityReceiveView = LifeDetailActivityReceiveView()
                activityReceiveView.linkPage = .dailyTopic
                if let goodsActivityDTOS = lifeModel.goodsActivityDTOS {
                    activityReceiveView.conditions = goodsActivityDTOS.filter({$0.activityType == .CONDITION})
                }
                activityReceiveView.dateModel = lifeModel
                activityReceiveView.isFetchVouchers = lifeModel.activityGoodsDetailDisplayStyle != .onlyConditions
                activityReceiveView.titleString = "优惠活动"
                activityReceiveView.show()
                activityReceiveView.selectActivityBlock = { [weak self] activityModel in
                    self?.jumpGoodsActivityDetail(by: activityModel)
                }
            }
            break
        case getUserBaseInfo: /// 传递用户信息
            getUserBaseInfoJs()
            break
        case toShareComment: /// 新版首页重磅商品详情 评论分享
            let param = (message.body as? String) ?? ""
            let paramString = param.removingPercentEncoding
            guard paramString != nil else {
                return QToast(message: "参数异常")
            }
            let dict = String.getDictionaryFromJSONString(jsonString: paramString!)
            if let model = ShareCommentHeavyModel.deserialize(from: dict as? [String: Any]) {
                
                let mainInfo = CommentSubjectModel()
                mainInfo.resourceUrl = model.goodsImg
                mainInfo.title = model.goodsName
                mainInfo.shareUrl = model.shareUrl
                mainInfo.refId = model.comment.refId
                mainInfo.tag = model.tag
                mainInfo.refType = .blockbuster
                
                let shareView = SingleCommentShareKit()
                shareView.singleShareViewLayout()
                shareView.appCommentMainDTO = mainInfo
                shareView.shareModel = model.comment
                DispatchQueue.main.asyncAfter(deadline: 0.2) {
                    shareView.shotImageView.image = shareView.contentView.screenshot
                }
                UIWindow.key?.addSubview(shareView)
                shareView.show()
            }
            break
        case authorDetails: // 作者详情
            let param =  (message.body as? String) ?? ""
            let paramString = param.removingPercentEncoding
            guard let paramDict = paramString else { return }
            let authorDict = String.getDictionaryFromJSONString(jsonString: paramDict)
            guard let authorCode = authorDict["authorCode"] as? String else { return }
            routeToURL(SiSYPHEURLPathMap.routeAuthorDetail.rawValue, ["authorCode": authorCode])
        case pressGoodsList: // 出版社
            let param =  (message.body as? String) ?? ""
            let paramString = param.removingPercentEncoding
            guard paramString != nil else {
                return QToast(message: "参数异常")
            }
            let dict = String.getDictionaryFromJSONString(jsonString: paramString!)
            if let pressName =  dict["pressName"] as? String {
                routeToURL(SiSYPHEURLPathMap.routeSearchPressProduct.rawValue, ["searchPressSearchName":pressName, "searchPressSearchType": "出版社"])
            } else {
                return QToast(message: "参数异常")
            }
        case addPhoneCalendar: // 添加日历事件
            addPhoneCalendarFunc(message: message)
        case cancelPhoneCalendar: // 移除日历事件
            removePhoneCalendarFunc(message: message)
        case addCartWithNewUser: // 新人立即购买
            if !SiSYPHEAuth.isSignIn {
                QLink.linkLogin()
                return
            }
            let param = (message.body as? String) ?? ""
            let paramString = param.removingPercentEncoding
            guard let jsonString = paramString else { return }
            let dict = String.getDictionaryFromJSONString(jsonString: jsonString)
            if let spuCode = dict["spuCode"] as? String {
                SKUSheet.show(spuCode: spuCode,
                              usageChannel: .BUY_NOW)
                //                SKUComponent.show(from: nil, spuCode: spuCode, actionStyle: .buy, skuPageChannel: .newUser)
            } else {
                SIToast.makeToast("该商品不存在", .warning)
            }
        case h5ActionToastMessage:
            let param = (message.body as? String) ?? ""
            let paramString = param.removingPercentEncoding
            guard let toastString = paramString else { return }
            SIToast.makeToast(toastString, .prompt)
        case showPrivacyAgreementModal: //弹出用户协议弹窗
            routeToURL(URLPathMap.routeShowUserProtocolAlert)
        case uploadPicture: //上传图片
            javaScriptOpenCameraAndCameraPermissions(message)
        case getSign: // 获取签名
            let param = (message.body as? String) ?? ""
            let paramString = param.removingPercentEncoding
            guard paramString != nil else {
                return QToast(message: "参数异常")
            }
            
            if let h5SignModel = H5SignModel.deserialize(from: paramString) {
                let headers = [
                    "salt": QSign.shared.signWithParmar(paramsString: h5SignModel.params),
                    "appId": QSign.shared.getAppId(),
                    "nonce": QSign.shared.nonce,
                    "timestamp": QSign.shared.timestamp
                ]
                returnH5Sign(paramsData: headers)
            }
            
        default:
            break
        }
    }
    
    // linkType 通用跳转
    private func linkTypeJsMessage(message: WKScriptMessage) {
        let param = (message.body as? String) ?? ""
        let paramString = param.removingPercentEncoding
        let dict = String.getDictionaryFromJSONString(jsonString: paramString!)
        
        let skipName = dict["skipName"] as? String ?? ""
        let skipValue = dict["skipValue"] as? String ?? ""
        let subSkipValue = dict["subSkipValue"] as? String ?? ""
        let subSkipType = dict["subSkipType"] as? Int ?? 0
        let linkTypeString = dict["linkType"] as? String ?? ""
        let linkType = QNewLinkType(rawValue: linkTypeString) ?? .NONE
        linkType.linkJump(name: skipName, skipValue: skipValue, subSkipValue: subSkipValue, subSkipType: subSkipType, pageName: "活动h5")
    }
    
    /// 下载图片
    func uploadShareImg(urlString: String, sucessBlock: ((UIImage) -> Void)?, failBlock: (() -> Void)? = nil) {
        if let url = URL(string: urlString) {
            KingfisherManager.shared.retrieveImage(with: url) { result in
                switch result {
                case let .success(imageResult):
                    sucessBlock?(imageResult.image)
                    break
                default:
                    failBlock?()
                    break
                }
            }
        } else {
            failBlock?()
        }
    }
    
    /// 添加系统日历事件
    private func addPhoneCalendarFunc(message: WKScriptMessage){
        let param = (message.body as? String) ?? ""
        let paramString = param.removingPercentEncoding
        guard paramString != nil else {
            return QToast(message: "参数异常")
        }
        let dict = String.getDictionaryFromJSONString(jsonString: paramString!)
        if let model = PhoneCalendarModel.deserialize(from: dict as? [String: Any]) {
            let startDate = Date(timeIntervalSince1970: TimeInterval(model.startTime))
            let endDate = Date(timeIntervalSince1970: TimeInterval(model.endTime))
            // 日历提醒
            
            let eventStore = EKEventStore()
            
            if #available(iOS 17.0, *) {
                eventStore.requestFullAccessToEvents { [weak self] granted, error in
                    guard let self = self else { return }
                    DispatchQueue.main.async {
                        self.subCalendarFunc(granted: granted, error: error, eventStore: eventStore, model: model, startDate: startDate, endDate: endDate )
                    }
                }
            } else {
                eventStore.requestAccess(to: .event) { [weak self] granted, error in
                    guard let self = self else { return }
                    self.subCalendarFunc(granted: granted, error: error, eventStore: eventStore, model: model, startDate: startDate, endDate: endDate)
                }
            }
            
        }
    }
    
    func subCalendarFunc(granted: Bool, error:Error?, eventStore: EKEventStore, model: PhoneCalendarModel, startDate: Date, endDate: Date) {
        if error != nil {
            DebugLogTool.sprint(error ?? "错误")
            self.returnPhoneCalendar(status: 500)
        } else if !granted {
            self.returnPhoneCalendar(status: 401)
        } else {
            let event = EKEvent(eventStore: eventStore)
            event.title = model.title
            event.notes = model.description
            // 开始时间
            event.startDate = startDate
            // 结束时间
            event.endDate = endDate
            // 是否全天
            event.isAllDay = model.allDay
            // 设置提醒
            if model.alarm {
                event.addAlarm(EKAlarm(relativeOffset: -model.alarmOffset.double))
            }
            // 必须设置：系统的日历
            event.calendar = eventStore.defaultCalendarForNewEvents
            do {
                _ = try eventStore.save(event, span: .thisEvent)
                self.saveCalendarIds(key: model.id, value: event.eventIdentifier)
                self.returnPhoneCalendar(status: 200)
            } catch {
                DebugLogTool.sprint(error)
                self.returnPhoneCalendar(status: 500)
            }
        }
    }
    
    func weixinShare(shareTitle: String, shareDescribe: String, shareUrl: String, thumbImage: UIImage) {
        
        QWeixin.share.exp_shareUrl(title: shareTitle,
                                   content: shareDescribe,
                                   url: shareUrl,
                                   thumImage: thumbImage,
                                   isTimeline: false)
        { (flag, _) in
            if flag {
                QToast(message: "分享成功")
                QViewModel().uploadRankingListPv(type: 4, spuCode: "", orderCode: "", 1)
            }
        }
    }
    
    // 取消日历事件
    private func removePhoneCalendarFunc(message: WKScriptMessage) {
        let param = (message.body as? String) ?? ""
        let paramString = param.removingPercentEncoding
        guard paramString != nil else {
            return QToast(message: "参数异常")
        }
        let dict = String.getDictionaryFromJSONString(jsonString: paramString!)
        if let Id = dict["id"] as? String {
            let eventStore = EKEventStore()
            let identifier = QData.cache.string(forKey: Id)
            
            guard let event = eventStore.event(withIdentifier: identifier) else { return }
            do {
                _ = try eventStore.remove(event, span: .thisEvent)
            } catch {
                DebugLogTool.sprint(error)
            }
        }
    }
    
    // 存储日历事件对应ID
    private func saveCalendarIds(key: String, value: String) {
        QData.cache.set(string: value, forKey: key)
    }
    
    // 实体勋章分享
    func yearsEntityShare(model: YearsEntityShareModel) {
        QLoadActivity.share.dismiss()
        let currentItem = model.currentMedal
        let shareModel = ShareModel()
        shareModel.thumbImage = currentItem.medalImg
        shareModel.title = currentItem.medalName
        shareModel.desc = model.stationName
        shareModel.yearsShareModels = model.medalList
        shareModel.shareUrl = model.shareUrl
        shareModel.shareChannel = model.pageName
        
        let shareViewKit = ImageViewShareKit().then { kit in
            kit.shareViewStyle = .yearsActivityH5PosterShareChannal
        }
        self.shareViewKit = shareViewKit
        self.shareViewKit.shareModel = shareModel
        self.shareViewKit.showCardType(cardType: .yearsEntityAward)
    }
    
    /// 周年 单个出版社 直接海报分享
    func yearsOnePosterShare(bookPark: YearsPressShareModel, pageName: String, shareUrl: String) {
        let shareModel = ShareModel()
        shareModel.yearsPressShareModel = bookPark
        shareModel.shareChannel = pageName
        shareModel.shareUrl = shareUrl
        let shareViewKit = ImageViewShareKit().then { kit in
            kit.shareViewStyle = .yearsActivityH5PosterShareChannal
        }
        self.shareViewKit = shareViewKit
        self.shareViewKit.shareModel = shareModel
        
        QLoadActivity.share.loading()
        let group = DispatchGroup()
        for item in bookPark.recommendBookCover ?? [] {
            group.enter()
            uploadShareImg(urlString: item) { _ in
                group.leave()
            } failBlock: {
                QLoadActivity.share.dismiss()
                SIToast.makeToast("生成海报失败！", .failure)
            }
        }
        group.notify(queue: .main) {
            QLoadActivity.share.dismiss()
            self.shareViewKit.showCardType(cardType: .yearsOnePress)
        }
    }
    
    // 登陆成功刷新个人信息
    private func getLoginSucessPersonInfo() {
        QNetworking.request(UserApi.basicInfo.mapi) { response in
            if response.code == .success {
                if let model = response.transform(type: PersonalInfo.self) {
                    PersonalInfo.instance = model
                }
            }
        }
    }
    // 重磅详情分享
    func blockbusterDetailPosterShare(shareModel: ShareModel) {
        self.shareViewKit.shareModel = shareModel
        self.shareViewKit.showCardType(cardType: .blockbusterDetail)
        self.shareViewKit.shareSuccessBlock = { [weak self] eventType, _, flag in
            if flag && eventType != .savePhotos {
                SIToast.makeToast("分享成功")
            }
        }
    }
    
    // 盗墓笔记01流程分享
    func note01FlowPosterShare(shareModel: ShareModel) {
        
        let urlStr = shareModel.note01FlowModel?.productImg ?? ""
        if urlStr.count == 0 {
            self.subNote01FlowPosterShare(shareModel: shareModel)
            return
        }
        
        let urlImg = URL(string: shareModel.note01FlowModel?.productImg ?? "")
        if let url = urlImg {
            KingfisherManager.shared.retrieveImage(with: url) { result in
                switch result {
                case .success:
                    self.subNote01FlowPosterShare(shareModel: shareModel)
                default:
                    break
                }
            }
        }
    }
    
    func subNote01FlowPosterShare(shareModel: ShareModel) {
        self.shareViewKit.shareModel = shareModel
        self.shareViewKit.showCardType(cardType: .notesFlow)
        self.shareViewKit.shareSuccessBlock = { [weak self] eventType, _, flag in
            if flag && eventType != .savePhotos {
                SIToast.makeToast("分享成功")
            }
        }
    }
    
    //MARK: - 科幻月分享
    func scienceFictionPosterShare(scienceModel: ScienceFictionShareModel) {
        
        let shareModel = ShareModel()
        shareModel.title = scienceModel.title
        shareModel.desc = scienceModel.briefIntroduction
        shareModel.scienceFictionShareModel = scienceModel
        let shareUrl = self.getWebUrl(share: true)
        let cut = "/\(QInfo.version!.replacingOccurrences(of: ".", with: "_"))"
        let resultUrl = shareUrl.replacingOccurrences(of: cut, with: "")
        shareModel.shareUrl = resultUrl
        
        self.shareViewKit.shareModel = shareModel
        QLoadActivity.share.loading()
        let group = DispatchGroup()
        //背景
        group.enter()
        uploadShareImg(urlString: scienceModel.sharePosterIllustrationsUrl ?? "") { _ in
            group.leave()
        } failBlock: {
            group.leave()
        }
        //书本列表
        for item in scienceModel.spuCoverList {
            group.enter()
            uploadShareImg(urlString: item.appImgUrl ?? "") { _ in
                group.leave()
            } failBlock: {
                group.leave()
            }
        }
        
        group.notify(queue: .main) {
            QLoadActivity.share.dismiss()
            self.shareViewKit.showCardType(cardType: .scienceFiction)
        }
        
        self.shareViewKit.shareSuccessBlock = { [weak self] eventType, _, flag in
            if flag && eventType != .savePhotos {
                SIToast.makeToast("分享成功")
            }
        }
        
    }
    
    /// 跳转到活动详情
    /// - Parameter activityModel: ProductActivityModel
    func jumpGoodsActivityDetail(by activityModel: ProductActivityModel?) {
        LifeViewModel().fetchGoodsActivityInfo(activityCode: activityModel?.activityCode ?? "",
                                               couponCode: activityModel?.couponInfoCode) { [weak self] activityModel in
            if activityModel.activityStatus == .VALID {
                let activityDetailVC = GoodsActivityDetailVC()
                activityDetailVC.activityModel = activityModel
                self?.navigationController?.pushViewController(activityDetailVC)
            } else {
                SIToast.makeToast("活动已失效", .failure)
            }
        }
    }
    
    /// 获取设置配置和音频配置
    private func getDevicesAndAudioConfig() {
        //网络状态实时监听
        NetworkReachabilityManager.default?.startListening(onUpdatePerforming: {[weak self] status in
            guard let self = self else { return }
            var networkType = "no"
            if status == .reachable(.ethernetOrWiFi) {
                networkType = "wifi"
            } else if status == .reachable(.cellular) {
                networkType = "cellular"
            }
            var params: [String: Any] = [String: Any]()
            //是否静音
            params["isMute"] = UserConfigurationData.instance.isMute
            //视频播放模式
            params["videoAutoPlayType"] = UserConfigurationData.instance.videoAutoPlayType.rawValue
            //网络状态
            params["networkType"] = networkType
            //通知状态
            if #available(iOS 10.0, *) {
                UNUserNotificationCenter.current().getNotificationSettings { settings in
                    params["notificationRole"] = settings.authorizationStatus == .authorized
                    self.getAppConfigData(paramsData: params)
                }
            } else {
                params["notificationRole"] = UIApplication.shared.isRegisteredForRemoteNotifications
                self.getAppConfigData(paramsData: params)
            }
        })
    }
    
    /// 强制添加思源字体
    fileprivate func setupSCFamily() {
        let regularFamily = "SourceHanSerifCN_Regular"
        let boldFamily = "SourceHanSerifCN_Bold"
        if let bundle = Bundle.getBaseLib("SiSYPHEBase", "SiSYPHEBaseFont"), let regularUrl = bundle.url(forResource: "NotoSerifSC-Regular", withExtension: "otf"),
           let boldUrl = bundle.url(forResource: "NotoSerifSC-Bold", withExtension: "otf") {
            do {
                let regularData = try Data(contentsOf: regularUrl, options: .mappedIfSafe)
                let boldData = try Data(contentsOf: boldUrl, options: .mappedIfSafe)
                let regularEncoding = regularData.base64EncodedString()
                let boldEncoding = boldData.base64EncodedString()
                let fontFormat = """
                var regularCss = '@font-face { font-family: \"%@\"; src: url(data:font/ttf;base64,%@) format(\"truetype\");} .font-sisyphe{font-family: \"%@\";}';
                var boldCss = '@font-face { font-family: \"%@\"; src: url(data:font/ttf;base64,%@) format(\"truetype\");} .font-sisyphe-bold{font-family: \"%@\";}';
                var head = document.getElementsByTagName('head')[0],
                regularStyle = document.createElement('style');
                boldStyle = document.createElement('style');
                regularStyle.innerHTML = regularCss;
                boldStyle.innerHTML = boldCss;
                head.appendChild(regularStyle);
                head.appendChild(boldStyle);
                """
                let fontScript = String(format: fontFormat, regularFamily, regularEncoding, regularFamily, boldFamily, boldEncoding, boldFamily)
                toolsWebView.evaluateJavaScript(fontScript, completionHandler: nil)
            } catch {
                DebugLogTool.sprint("\(self.debugDescription) ===> 获取字体文件出错")
            }
        } else {
            DebugLogTool.sprint("\(self.debugDescription) ===> 字体文件不存在")
        }
    }
    
}

// MARK: - 打开相册、相机
extension ActivitiesToolsVC {
    
    /// h5需要打开相册、相机
    private func javaScriptOpenCameraAndCameraPermissions(_ message: WKScriptMessage) {
        if !SiSYPHEAuth.isSignIn {
            QLink.linkLogin()
            return
        }
        if let dict = WKWebView.handleScriptMessageToDic(message), let maxCount = dict["maxCount"] as? Int {
            avatarView.show(maxPhotoCount: maxCount, useFrontCamera: false, allowsEdit: true)
        }
    }
    
    /// 选择并上传图片
    private func selectAndUploadPicture(images: [UIImage]) {
        if images.count == 0 {
            post(urlStrings: [])
            return
        }
        QLoadActivity.share.loading()
        QObsObject.uploadImage(images: images, isCompletionError: true) { urlStrings in
            post(urlStrings: urlStrings)
            QLoadActivity.share.dismiss()
        }
        func post(urlStrings: [String]) {
            self.toolsWebView.si.evaluateJavaScript(uploadPicture, ["data": urlStrings, "code": 200] as [String: Any])
        }
    }
    
    /// 拍照或者相册权限限制
    private func openCameraAndCameraPermissions() {
        self.toolsWebView.si.evaluateJavaScript(uploadPicture, ["code": 401] as [String : Any])
    }
}
