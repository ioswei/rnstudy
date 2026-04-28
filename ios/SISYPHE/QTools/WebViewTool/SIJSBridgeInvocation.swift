//
//  SIJSBridgeInvocation.swift
//  SISYPHE
//
//  Created by 张传海 on 2024/6/21.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
// JSBridge

import Alamofire
import EventKit
import class HandyJSON.JSONDeserializer
import SiSJSBridge
import SiSYPHEBase
import SiSYPHEUIKit
import SiSYPHEUrlRoutes
import UIKit
import WechatOpenSDK

// MARK: - 跳转 路由

class SIJSBridgePageInvocation: SiSJSBridgeInvocation {
    override init() {
        super.init()
        /// 分享结果回调
        QNotification.addObserver(self, selector: #selector(shareClickResultNotification(_:)), name: QNotificationKey.shareClickResultKey.name, object: nil)
        QNotification.addObserver(self, selector: #selector(shareCloseResultNotification(_:)), name: QNotificationKey.shareCloseResultKey.name, object: nil)
    }
    
    override func invoke(withParameters parameters: [AnyHashable: Any]?) {
        let model = SIConversionTool<SIJSBridgePageModel>().parseGenericDic(parameters)
        if let url = model?.url {
            routeToURL(url, model?.params)
            
            if url == SiSYPHEURLPathMap.routeShare.rawValue.route { // 分享暂时不走finish,不然SIJSBridgePageInvocation立马释放
                return
            }
        }
        finish(withValues: nil, completed: true)
    }
    
    /// 加入购物车回调
    /// - Parameter noti: 通知
    @objc private func shareClickResultNotification(_ noti: NSNotification) {
        let eventType = noti.object as? ImageShareActionEventType ?? .wxType
        
        if eventType == .wxType {
            finish(withValues: ["channel": "WECHAT"], completed: true)
        } else if eventType == .wxFriendsType {
            finish(withValues: ["channel": "MOMENT"], completed: true)
        } else if eventType == .sinaType {
            finish(withValues: ["channel": "SINA"], completed: true)
        } else if eventType == .makerPosterType {
            callback(withIdentifier: "POSTER", values: ["channel": "POSTER"])
        } else if eventType == .savePhotos {
            finish(withValues: ["channel": "DOWNLOAD"], completed: true)
        }
    }
    
    @objc private func shareCloseResultNotification(_ noti: NSNotification) {
        finish(withValues: nil, completed: true)
    }
    
    deinit {
        QNotification.removeObserver(self)
    }
}

// MARK: - 分享

class SIJSBridgeShareInvocation: SiSJSBridgeInvocation {
    override func invoke(withParameters parameters: [AnyHashable: Any]?) {
        //        let model = SIConversionTool<SIJSBridgePageModel>.parseDic(parameters)
        //        print("parameters:\(model)")
        finish(withValues: nil, completed: true)
    }
}

// MARK: - 基础

// MARK: 返回上页

class SIJSBridgeFinishInvocation: SiSJSBridgeInvocation {
    override func invoke(withParameters parameters: [AnyHashable: Any]?) {
        webViewController().leftAction()
        finish(withValues: nil, completed: true)
    }
}

// MARK: 微信分享

// MARK: 调起支付

class SIJSBridgeOpenPayInvocation: SiSJSBridgeInvocation {
    override func invoke(withParameters parameters: [AnyHashable: Any]?) {
        if !SiSYPHEAuth.isSignIn {
            QLink.linkLogin()
            fail(withValues: nil, completed: true)
            return
        }
        
        if let dict = parameters {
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
                if (webViewController() as? SIWebviewToolVC)?.pushNewController(cashierVC) ?? false {
                    finish(withValues: nil, completed: true)
                } else {
                    fail(withValues: nil, completed: true)
                }
            } else {
                QLink.link(cashierVC)
                finish(withValues: nil, completed: true)
            }
            QNotification.post(name: QNotificationKey.orderFresh.name, object: nil)
        } else {
            fail(withValues: nil, completed: true)
        }
    }
}

// MARK: 通用跳转

// MARK: 获取页面来源

class SIJSBridgeFromPageInvocation: SiSJSBridgeInvocation {
    override func invoke(withParameters parameters: [AnyHashable: Any]?) {
        if let vc = webViewController() as? SIWebviewToolVC {
            finish(withValues: ["data": vc.pageFrom], completed: true)
        }
    }
}

// MARK: 显示状态栏 导航栏

class SIJSBridgeCustomNavInvocation: SiSJSBridgeInvocation {
    override func invoke(withParameters parameters: [AnyHashable: Any]?) {
        if let model = SIConversionTool<SIJSBridgeShowNavModel>().parseGenericDic(parameters) {
            if let vc = webViewController() as? SIWebviewToolVC {
                vc.showNavModel = model
            }
            finish(withValues: nil, completed: true)
        } else {
            fail(withValues: nil, completed: true)
        }
    }
}

// MARK: 获取版本号 //获取UUID

class SIJSBridgeSystemInfoInvocation: SiSJSBridgeInvocation {
    override func invoke(withParameters parameters: [AnyHashable: Any]?) {
        let version = QInfo.version ?? ""
        let deviceUUid = QInfo.identifierNumber ?? ""
        finish(withValues: ["data": ["version": version, "uuid": deviceUUid]], completed: true)
    }
}

// MARK: 视频设置状态

class SIJSBridgeAppConfigInvocation: SiSJSBridgeInvocation {
    override func invoke(withParameters parameters: [AnyHashable: Any]?) {
        getDevicesAndAudioConfig()
    }
    
    private func getDevicesAndAudioConfig() {
        // 网络状态实时监听
        NetworkReachabilityManager.default?.startListening(onUpdatePerforming: { [weak self] status in
            guard let self = self else { return }
            var networkType = "no"
            if status == .reachable(.ethernetOrWiFi) {
                networkType = "wifi"
            } else if status == .reachable(.cellular) {
                networkType = "cellular"
            }
            var params = [String: Any]()
            // 是否静音
            params["isMute"] = UserConfigurationData.instance.isMute
            // 视频播放模式
            params["videoAutoPlayType"] = UserConfigurationData.instance.videoAutoPlayType.rawValue
            // 网络状态
            params["networkType"] = networkType
            // 通知状态
            UNUserNotificationCenter.current().getNotificationSettings { [weak self] settings in
                params["notificationRole"] = settings.authorizationStatus == .authorized
                self?.finish(withValues: ["data": params], completed: true)
            }
        })
    }
}

// MARK: 获取当前定位
import Combine

class SIJSBridgeGetlocationInvocation: SiSJSBridgeInvocation {
    
    var locationSub: Cancellable?
    
    override func invoke(withParameters parameters: [AnyHashable: Any]?) {
        /// 定位
        locationSub = LocationManager.instance.$status.sink(receiveValue: { [weak self] status in
            guard let self = self else { return }
            var params = [String: Any]()
            switch status { // 未决定
            case .notDetermined:
                break
            case .unauthorized: // 用户取消授权
                params["code"] = 401
                self.finish(withValues: ["data": params], completed: true)
            case .failed: // 用户有授权,但定位失败
                params["code"] = 500
                self.finish(withValues: ["data": params], completed: true)
            case .located: // 定位成功
                params["code"] = 200
                params["data"] = ["lat": LocationManager.instance.gps84_To_Gcj02(lat: LocationManager.instance.latitude, lon: LocationManager.instance.longitude).latitude,
                                  "lng": LocationManager.instance.gps84_To_Gcj02(lat: LocationManager.instance.latitude,
                                                                                 lon: LocationManager.instance.longitude).longitude,
                                  "cityName": LocationManager.instance.currentCity]
                self.finish(withValues: ["data": params], completed: true)
            default:
                self.fail(withValues: nil, completed: true)
            }
        })
        
        LocationManager.instance.start()
    }
}

// MARK: 打开地图选择面板

class SIJSBridgeMapNavInvocation: SiSJSBridgeInvocation {
    override func invoke(withParameters parameters: [AnyHashable: Any]?) {
        if let jsmodel = SIConversionTool<SIJSBridgeMapNavModel>().parseGenericDic(parameters) {
            let navigationModalView = NavigationModalView()
            let model = StoreInfoModel()
            model.showName = jsmodel.showName ?? ""
            model.glatitude = jsmodel.latitude ?? 0.0
            model.glongitude = jsmodel.longitude ?? 0.0
            model.blatitude = jsmodel.blatitude ?? 0.0
            model.blongitude = jsmodel.blongitude ?? 0.0
            navigationModalView.show(with: model)
            finish(withValues: nil, completed: true)
        } else {
            fail(withValues: nil, completed: true)
        }
    }
}

// MARK: 开启关闭禁止截屏

class SIJSBridgeOnOffSnapInvocation: SiSJSBridgeInvocation {
    override func invoke(withParameters parameters: [AnyHashable: Any]?) {
        if let open = parameters?["data"] as? String, open == "on" {
            QNotification.addObserver(self, selector: #selector(screenCaptureStatusChanged), name: UIScreen.capturedDidChangeNotification, object: nil)
            QNotification.addObserver(self, selector: #selector(screenCaptureStatusChanged), name: UIApplication.userDidTakeScreenshotNotification, object: nil)
            finish(withValues: nil, completed: true)
            return
        }
        
        // 关闭禁止截屏
        QNotification.removeObserver(self, name: UIScreen.capturedDidChangeNotification, object: nil)
        QNotification.removeObserver(self, name: UIApplication.userDidTakeScreenshotNotification, object: nil)
        finish(withValues: nil, completed: true)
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
            callback(withIdentifier: "onUserCaptureScreen", values: nil)
        }
    }
}

// MARK: 打开系统设置

class SIJSBridgeOpenSystemSettingsInvocation: SiSJSBridgeInvocation {
    override func invoke(withParameters parameters: [AnyHashable: Any]?) {
        UIApplication.shared.open(URL(string: UIApplication.openSettingsURLString)!)
    }
}

// MARK: 跳转页面-跳转完成后移除当前页

// MARK: 禁用/启用侧滑返回

class SIJSBridgeNavigationBackInvocation: SiSJSBridgeInvocation {
    override func invoke(withParameters parameters: [AnyHashable: Any]?) {
        if let nav = NSObject.getCurrentVC()?.navigationController as? SZHNavigationVC, let off = parameters?["status"] as? String {
            nav.popGestureRecognizerEnabled = off != "off"
            finish(withValues: nil, completed: true)
        } else {
            fail(withValues: nil, completed: true)
        }
    }
}

// MARK: 添加系统日历事件

class SIJSBridgeAddPhoneCalendarInvocation: SiSJSBridgeInvocation {
    override func invoke(withParameters parameters: [AnyHashable: Any]?) {
        if let h5SignModel = SIConversionTool<SIJSBridgeAppSignModel>().parseGenericDic(parameters) {
            addPhoneCalendarFunc(h5SignModel)
            finish(withValues: nil, completed: true)
        } else {
            fail(withValues: nil, completed: true)
        }
    }
    
    /// 添加系统日历事件
    private func addPhoneCalendarFunc(_ model: SIJSBridgeAppSignModel) {
        let dict = String.getDictionaryFromJSONString(jsonString: model.params)
        if let model = PhoneCalendarModel.deserialize(from: dict as? [String: Any]) {
            let startDate = Date(timeIntervalSince1970: TimeInterval(model.startTime))
            let endDate = Date(timeIntervalSince1970: TimeInterval(model.endTime))
            // 日历提醒
            
            let eventStore = EKEventStore()
            
            if #available(iOS 17.0, *) {
                eventStore.requestFullAccessToEvents { [weak self] granted, error in
                    guard let self = self else { return }
                    DispatchQueue.main.async {
                        self.subCalendarFunc(granted: granted, error: error, eventStore: eventStore, model: model, startDate: startDate, endDate: endDate)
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
    
    func subCalendarFunc(granted: Bool, error: Error?, eventStore: EKEventStore, model: PhoneCalendarModel, startDate: Date, endDate: Date) {
        if error != nil {
            finish(withValues: ["data": ["code": 500]], completed: true)
        } else if !granted {
            finish(withValues: ["data": ["code": 401]], completed: true)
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
                saveCalendarIds(key: model.id, value: event.eventIdentifier)
                finish(withValues: ["data": ["code": 200]], completed: true)
            } catch {
                finish(withValues: ["data": ["code": 500]], completed: true)
            }
        }
    }
    
    // 存储日历事件对应ID
    private func saveCalendarIds(key: String, value: String) {
        QData.cache.set(string: value, forKey: key)
    }
}

// MARK: 移除系统日历事件

class SIJSBridgeRemovePhoneCalendarInvocation: SiSJSBridgeInvocation {
    override func invoke(withParameters parameters: [AnyHashable: Any]?) {
        if let h5SignModel = SIConversionTool<SIJSBridgeAppSignModel>().parseGenericDic(parameters) {
            removePhoneCalendarFunc(h5SignModel)
            finish(withValues: nil, completed: true)
        } else {
            fail(withValues: nil, completed: true)
        }
    }
    
    // 取消日历事件
    private func removePhoneCalendarFunc(_ model: SIJSBridgeAppSignModel) {
        let dict = String.getDictionaryFromJSONString(jsonString: model.params)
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
}

// MARK: 获取APP签名

class SIJSBridgeAppSignInvocation: SiSJSBridgeInvocation {
    override func invoke(withParameters parameters: [AnyHashable: Any]?) {
        if let h5SignModel = SIConversionTool<SIJSBridgeAppSignModel>().parseGenericDic(parameters) {
            let headers = [
                "salt": QSign.shared.signWithParmar(paramsString: h5SignModel.params),
                "appId": QSign.shared.getAppId(),
                "nonce": QSign.shared.nonce,
                "timestamp": QSign.shared.timestamp,
            ]
            finish(withValues: ["data": headers], completed: true)
        } else {
            fail(withValues: nil, completed: true)
        }
    }
}

// MARK: 弹出吐司

class SIJSBridgeToastInvocation: SiSJSBridgeInvocation {
    override func invoke(withParameters parameters: [AnyHashable: Any]?) {
        if let mesModel = SIConversionTool<SIJSBridgeToastModel>().parseGenericDic(parameters) {
            webViewController().view.si.makeToast(mesModel.message) { _ in
                if let finish = parameters?["finish"] {
                    self.callback(withIdentifier: finish, values: nil)
                }
                self.finish(withValues: nil, completed: true)
            }
        } else {
            fail(withValues: nil, completed: true)
        }
    }
}

// MARK: 限流注入

class SIActivitiesJSBridgeInvocation: SiSJSBridgeInvocation {
    override func invoke(withParameters parameters: [AnyHashable: Any]?) {
        var dic = [String: CGFloat]()
        dic.updateValue(SINetworkingConfig.getApiInvokeDegradationTimeUsing(), forKey: "data")
        finish(withValues: dic, completed: true)
    }
}

// MARK: 传递容器高度

class SIJSBridgePageHeightInvocation: SiSJSBridgeInvocation {
    override func invoke(withParameters parameters: [AnyHashable: Any]?) {
        if let webviewVC = webViewController() as? SIWebviewToolVC {
            if let pageHeight = parameters?["height"] as? CGFloat {
                webviewVC.delegate?.webviewPageHeight(pageHeight)
            } else {
                webviewVC.delegate?.webviewPageHeight(0)
            }
            finish(withValues: nil, completed: true)
        } else {
            fail(withValues: nil, completed: true)
        }
    }
}

// MARK: 振动 - 震动强度类型，有效值为：heavy、medium、light

class SIJSBridgeShakeInvocation: SiSJSBridgeInvocation {
    override func invoke(withParameters parameters: [AnyHashable: Any]?) {
        if let type = parameters?["type"] as? String {
            switch type {
            case "heavy":
                feedBackAweak(.heavy)
            case "medium":
                feedBackAweak(.medium)
            default:
                feedBackAweak(.light)
            }
        } else {
            feedBackAweak(.light)
        }
    }
    
    /// 震动反馈
    public func feedBackAweak(_ style: UIImpactFeedbackGenerator.FeedbackStyle = .light) {
        if NSClassFromString("UIFeedbackGenerator") != nil {
            let generator = UIImpactFeedbackGenerator(style: style)
            generator.prepare()
            generator.impactOccurred()
        }
    }
}

// MARK: 立即购买

class SIJSBridgeBuyNowInvocation: SiSJSBridgeInvocation {
    override func invoke(withParameters parameters: [AnyHashable: Any]?) {
        if !SiSYPHEAuth.isSignIn {
            QLink.linkLogin()
            finish(withValues: nil, completed: true)
            return
        }
        if let model = SIConversionTool<SIJSBridgeBuyNowModel>().parseGenericDic(parameters) {
            //            if model.sourcePage == "sale-calendar" {
            //                // 重磅
            //                SKUComponent.show(from: webViewController(), spuCode: model.spuCode, actionStyle: .buy, skuPageChannel: .h5blockbuster, blockbusterID: model.bigDataParams?.id ?? "")
            //            } else if model.sourcePage == "newUser" {
            //                // 新人购买
            //                SKUComponent.show(from: webViewController(), spuCode: model.spuCode, actionStyle: .buy, skuPageChannel: .newUser)
            //            }
            SKUSheet.show(from: webViewController(),
                          spuCode: model.spuCode,
                          usageChannel: .BUY_NOW)
        } else {
            webViewController().view.si.makeToast("该商品不存在", .warning)
        }
        finish(withValues: nil, completed: true)
    }
}

// MARK: 加入购物车

class SIJSBridgeAddCartInvocation: SiSJSBridgeInvocation {
    override init() {
        super.init()
        /// 加入购物车结果回调
        QNotification.addObserver(self, selector: #selector(addCartGroupResultNotification(_:)), name: QNotificationKey.activityAddCartHomeResultKey.name, object: nil)
    }
    
    override func invoke(withParameters parameters: [AnyHashable: Any]?) {
        if !SiSYPHEAuth.isSignIn {
            QLink.linkLogin()
            returnAddCartWithGroupResult(result: false)
            finish(withValues: nil, completed: true)
            return
        }
        guard let vc = Self.getCurrentVC() else {
            finish(withValues: nil, completed: true)
            return
        }
        if let model = SIConversionTool<SIJSBridgeAddCartModel>().parseGenericDic(parameters) {
            //            if model.channel == "h5ActionAddCart" {
            //                // 默认商品加购
            //                SKUComponent.show(from: vc, spuCode: model.spuCode, actionStyle: .cart, lifeModelLoaded: { _ in
            //                })
            //            } else if model.channel == "addCartWithGroup" {
            //                // 组合商品加购
            //                SKUComponent.show(from: vc, spuCode: model.spuCode, actionStyle: .cart, skuPageChannel: .h5goodsDetail)
            //            }
            SKUSheet.show(from: vc,
                          spuCode: model.spuCode,
                          usageChannel: .CART)
        } else {
            webViewController().view.si.makeToast("该商品不存在", .warning)
            finish(withValues: nil, completed: true)
        }
    }
    
    /// 加入购物车回调
    /// - Parameter noti: 通知
    @objc private func addCartGroupResultNotification(_ noti: NSNotification) {
        let success = noti.object as? Bool ?? false
        returnAddCartWithGroupResult(result: success)
        finish(withValues: nil, completed: true)
    }
    
    /// 加入购物车结果回调
    public func returnAddCartWithGroupResult(result: Bool) {
        finish(withValues: ["data": ["result": result ? "true" : "false"]] as [String: Any], completed: true)
    }
    
    deinit {
        QNotification.removeObserver(self)
    }
}

// MARK: H5商品详情调取商品活动列表

class SIJSBridgeGoodsActivitiesInvocation: SiSJSBridgeInvocation {
    override func invoke(withParameters parameters: [AnyHashable: Any]?) {
        let lifeModel = LifeModel()
        if let skusParam = parameters?["skus"] as? [Any], let object = JSONDeserializer<LifeSkuModel>.deserializeModelArrayFrom(array: skusParam) as? [LifeSkuModel] {
            lifeModel.skus = object
        }
        if let spuCode = parameters?["spuCode"] {
            lifeModel.spuCode = spuCode as? String ?? ""
        }
        if let goodsAggListParam = parameters?["goodsAggList"] as? [Any], let object = JSONDeserializer<LifeSkuModel>.deserializeModelArrayFrom(array: goodsAggListParam) as? [LifeSkuModel] {
            lifeModel.goodsAggList = object
        }
        if let goodsActivityDTOSParam = parameters?["goodsActivityDTOS"] as? [Any], let object = JSONDeserializer<ProductActivityModel>.deserializeModelArrayFrom(array: goodsActivityDTOSParam) as? [ProductActivityModel] {
            lifeModel.goodsActivityDTOS = object
            lifeModel.dealWithActivityDisplayStyle()
        }
        if lifeModel.activityGoodsDetailDisplayStyle == .onlySingleConditions {
            if let goodsActivityDTOS = lifeModel.goodsActivityDTOS {
                jumpGoodsActivityDetail(by: goodsActivityDTOS.first!)
            }
        } else {
            if lifeModel.activityGoodsDetailDisplayStyle != .onlyConditions {
                if !SiSYPHEAuth.isSignIn, let vc = Self.getCurrentVC() {
                    QLink.linkLogin(from: vc)
                    return
                }
            }
            let activityReceiveView = LifeDetailActivityReceiveView()
            activityReceiveView.linkPage = .dailyTopic
            if let goodsActivityDTOS = lifeModel.goodsActivityDTOS {
                activityReceiveView.conditions = goodsActivityDTOS.filter { $0.activityType == .CONDITION }
            }
            activityReceiveView.dateModel = lifeModel
            activityReceiveView.isFetchVouchers = lifeModel.activityGoodsDetailDisplayStyle != .onlyConditions
            activityReceiveView.titleString = "优惠活动"
            activityReceiveView.show()
            activityReceiveView.selectActivityBlock = { [weak self] activityModel in
                self?.jumpGoodsActivityDetail(by: activityModel)
            }
        }
    }
    
    /// 跳转到活动详情
    /// - Parameter activityModel: ProductActivityModel
    public func jumpGoodsActivityDetail(by activityModel: ProductActivityModel?) {
        LifeViewModel().fetchGoodsActivityInfo(activityCode: activityModel?.activityCode ?? "",
                                               couponCode: activityModel?.couponInfoCode)
        { activityModel in
            if activityModel.activityStatus == .VALID {
                let activityDetailVC = GoodsActivityDetailVC()
                activityDetailVC.activityModel = activityModel
                Self.getCurrentVC()?.navigationController?.pushViewController(activityDetailVC)
            } else {
                self.webViewController().view.si.makeToast("活动已失效", .warning)
            }
        }
    }
}

// MARK: 打开相册/相机 上传图片

class SIJSBridgeUploadPictureInvocation: SiSJSBridgeInvocation {
    override func invoke(withParameters parameters: [AnyHashable: Any]?) {
        if !SiSYPHEAuth.isSignIn {
            QLink.linkLogin()
            finish(withValues: nil, completed: true)
            return
        }
        if let parametersModel = SIConversionTool<SIJSBridgeUploadPictureModel>().parseGenericDic(parameters) {
            avatarView.show(maxPhotoCount: parametersModel.maxCount, useFrontCamera: false, allowsEdit: true)
        } else {
            webViewController().view.si.makeToast("参数异常", .failure)
            fail(withValues: nil, completed: true)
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
            finish(withValues: ["data": ["urlStrings": urlStrings, "code": 200]] as [String: Any], completed: true)
        }
    }
    
    /// 拍照或者相册权限限制
    private func openCameraAndCameraPermissions() {
        finish(withValues: ["data": ["code": 401]] as [String: Any], completed: true)
    }
    
    /// 拍照或者相册选择图片
    private lazy var avatarView = QAvatarView().then { view in
        view.cancelClosure = { [weak self] in
            guard let self = self else { return }
            self.selectAndUploadPicture(images: [])
        }
        view.deniedClosure = { [weak self] in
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
}

// MARK: 弹出用户协议弹窗

class SIJSBridgeShowPrivacyAgreementInvocation: SiSJSBridgeInvocation {
    override func invoke(withParameters parameters: [AnyHashable: Any]?) {
        routeToURL(URLPathMap.routeShowUserProtocolAlert)
        finish(withValues: nil, completed: true)
    }
}

// MARK: 聚合页点击想要

class SIJSBridgeOnSaleCalendarWantedInvocation: SiSJSBridgeInvocation {
    override func invoke(withParameters parameters: [AnyHashable: Any]?) {
        if let parametersModel = SIConversionTool<SIJSBridgeOnSaleCalendarWantedModel>().parseGenericDic(parameters) {
            let model = HomeWantedModel()
            model.busterID = "\(parametersModel.id)"
            model.wantedNum = parametersModel.wantedNum
            model.wanted = parametersModel.wanted
            
            var arrayModels = ShareData.instance.homeActionModel.wantArray
            
            if let index = arrayModels.firstIndex(where: { $0.busterID == model.busterID }) {
                // 旧模型存在，替换
                arrayModels[index] = model
            } else {
                // 旧模型不存在，追加新模型
                arrayModels.append(model)
            }
            ShareData.instance.homeActionModel.wantArray = arrayModels
            finish(withValues: nil, completed: true)
        } else {
            webViewController().view.si.makeToast("参数异常", .failure)
            fail(withValues: nil, completed: true)
        }
    }
}

// MARK: 获取用户个人信息

class SIJSBridgeGetUserBaseInfoInvocation: SiSJSBridgeInvocation {
    override func invoke(withParameters parameters: [AnyHashable: Any]?) {
        getUserBaseInfoJs()
    }
    
    /// 传递用户个人信息
    private func getUserBaseInfoJs() {
        var userModel: SiSYPHEAuth.UserModel?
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
            finish(withValues: ["data": ["user": jsonString]], completed: true)
        } else {
            /// 未登录
            finish(withValues: nil, completed: true)
        }
    }
}

// MARK: 选择门店

class SIJSBridgeOpenSelectStoreModalInvocation: SiSJSBridgeInvocation {
    override func invoke(withParameters parameters: [AnyHashable: Any]?) {
        if let parametersModel = SIConversionTool<SIJSBridgeOpenSelectStoreModel>().parseGenericDic(parameters) {
            let selecShopView = SSFBookSelectShopView(pageType: ModalViewType.pickedUpSelectStore, preSaleId: parametersModel.preSaleId, preSaleSkuCode: parametersModel.preSaleSkuCode, located: parametersModel.located)
            selecShopView.selectShopBlock = { [weak self] model in
                guard let self = self else { return }
                self.finish(withValues: ["data": ["stationCode": model.stationCode, "code": 200]], completed: true)
            }
            selecShopView.showType(type: .pickedUpSelectStore)
        } else {
            webViewController().view.si.makeToast("参数异常", .failure)
            fail(withValues: nil, completed: true)
        }
    }
}

// MARK: 选择城市

class SIJSBridgeOpenSelectCityModalInvocation: SiSJSBridgeInvocation {
    override func invoke(withParameters parameters: [AnyHashable: Any]?) {
        if let parametersModel = SIConversionTool<SIJSBridgeOpenSelectCityModel>().parseGenericDic(parameters) {
            selectCityView.showType(type: .pickedUpOnlySelectCity, preSaleId: parametersModel.preSaleId, preSaleSkuCode: parametersModel.preSaleSkuCode)
        } else {
            webViewController().view.si.makeToast("参数异常", .failure)
            fail(withValues: nil, completed: true)
        }
    }
    
    /// 选择城市
    private lazy var selectCityView: SSFBookSelectShopView = {
        let view = SSFBookSelectShopView()
        view.selectCityBlock = { [weak self] model in
            // 选择了城市
            guard let self = self else { return }
            self.finish(withValues: ["data": ["cityName": model.cityAddressName,
                                              "cityCode": model.cityAddress], "code": 200], completed: true)
        }
        return view
    }()
}

// MARK: 预加载图片

class SIJSBridgePreLoadImagesInvocation: SiSJSBridgeInvocation {
    override func invoke(withParameters parameters: [AnyHashable: Any]?) {
        guard let parameters = parameters else {
            fail(withValues: nil, completed: true)
            return webViewController().view.si.makeToast("参数异常", .failure)
        }
        if let preLoadImageUrls = parameters["urls"] as? [String] {
            for preLoadImageUrl in preLoadImageUrls {
                UIImageView().si.loadImagePath(path: preLoadImageUrl)
            }
            finish(withValues: nil, completed: false)
        }
    }
}

// MARK: 一键加购

class SIJSBridgeAddCartListInvocation: SiSJSBridgeInvocation {
    override init() {
        super.init()
        // 购物车
        buyView.cartReply.skip(1).subscribe(onNext: { _ in
            //            if SiSYPHEAuth.isSignIn {
            //                CartCountRefreshManager.instance.fetchShoppingCartSum()
            //            }
        }).disposed(by: rx.disposeBag)
        // 一键加购 回调
        viewModel.bookList.asDriver().skip(1).drive(onNext: { [weak self] list in
            guard let self = self else { return }
            if QLink.hasJumpLogin() {
                self.buyView.show()
                self.buyView.list = list
            }
        }).disposed(by: rx.disposeBag)
    }
    
    override func invoke(withParameters parameters: [AnyHashable: Any]?) {
        if !SiSYPHEAuth.isSignIn {
            QLink.linkLogin()
            return
        }
        guard let parameters = parameters else {
            return webViewController().view.si.makeToast("参数异常", .failure)
        }
        if let spuCodeList = parameters["spuCodeList"] as? [String] {
            viewModel.getBookList(ids: spuCodeList)
        }
    }
    
    private lazy var viewModel: ActivitiesToolsViewModel = {
        let viewModel = ActivitiesToolsViewModel()
        return viewModel
    }()
    
    /// 一键加购弹窗
    private lazy var buyView: ActivitiesToolBuyView = {
        let view = ActivitiesToolBuyView()
        return view
    }()
}

class SIJSBridgeNavigateToMiniProgramInvocation: SiSJSBridgeInvocation {
    override func invoke(withParameters parameters: [AnyHashable: Any]?) {
        guard let userName = parameters?["userName"] as? String else {
            fail(withValues: nil, completed: true)
            return
        }
        let miniProgram = WXLaunchMiniProgramReq.object()
        miniProgram.userName = userName
        miniProgram.path = parameters?["path"] as? String ?? ""
        if let type = parameters?["miniProgramType"] as? Int {
            miniProgram.miniProgramType = WXMiniProgramType(rawValue: UInt(type)) ?? .release
        }
        WXApi.send(miniProgram)
        finish(withValues: nil, completed: true)
    }
}

class SIJSBridgeOpenURLInvocation: SiSJSBridgeInvocation {
    override func invoke(withParameters parameters: [AnyHashable: Any]?) {
        guard let urlString = parameters?["url"] as? String, let url = URL(string: urlString) else {
            fail(withValues: nil, completed: true)
            return
        }
        UIApplication.shared.open(url)
        finish(withValues: nil, completed: true)
    }
}
