//
//  QLoadUserConfiguration.swift
//  SISYPHE
//
//  Created by blank on 2023/9/26.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import class RxRelay.BehaviorRelay
import let SiSYPHEBase.QHeightTabbar
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen
import Alamofire
import SiSYPHEUIKit
import UIKit

/// 获取用户配置信息 登录成功之后，获取配置数据。统一处理
class QLoadUserConfiguration: NSObject {
    class func loadConfiguration() {
        
        /// 登录成功通知
        QNotification.post(name: SiSYPHEAuth.UserCenterNotificationKey.userLogin.name, object: nil)
        
        /// 获取个人信息
        PersonalCenterViewModel().loadBasicUserInfo()
        
        /// 通知我的RN刷新
        QNotification.post(name: SiSYPHEAuth.UserCenterNotificationKey.userLoginInfo.name, object: nil)

        /// 获取个推
        QViewModel().fetchClientId()
        
        /// 新人券包相关
        TabBarViewController.instance.loginRemoveRedLoginGiftTip()

        /// 登录成功后 刷新亲情卡状态
        SIHomeLoadConfig.sharedInstance.viewModel.fetchFamilyCardInfo()
        
        /// 用户发布状态管控、查询用户行为
        QLoadUserConfiguration.fetchUserBehaviorAuthShield()
        
        ///刷新系统时间配置 - 在第一次安装时 需要获取实名认证配置
        if TimeUnit.sharedInstance.time?.isEmpty ?? true {
            TimeUnit.sharedInstance.resetServerTime()
        }
        
        /// 上传搜索记录
        let searchViewModel = NewSearchViewModel()
        
        /// 上传搜索历史
        searchViewModel.uploadLocalSearchRecord(searchHistory: SearchHistoryKit.shared.uploadHistoryArr)

        // 上传少儿馆本地搜索历史记录 - 1.8.0
        searchViewModel.uploadLocalSearchRecord(searchHistory: SearchHistoryKit.sharedChildrenList.uploadHistoryArr)

        // 上传门店找书搜索历史 - 1.9.0
        searchViewModel.uploadLocalSearchRecord(searchHistory: SearchHistoryKit.sharedFindBookList.uploadHistoryArr)

        // 上传主题找书搜索历史 - 1.14.0
        searchViewModel.uploadLocalSearchRecord(searchHistory: SearchHistoryKit.sharedThemeList.uploadHistoryArr)
    }
    
    //MARK: - 用户发布状态管控
    /// 用户发布状态管控、查询用户行为
    /// - Parameter resultBlock: 是否管控
    class func fetchUserBehaviorAuthShield(_ resultBlock:((Bool) -> Void)? = nil) {
        if SiSYPHEAuth.isSignIn {
            QNetworking.request(UserApi.authShield.mapi) { (response) in
                if response.code == .success, let array = response.data as? [String] {
                    var behaviors = [UserBehavior]()
                    array.forEach { rawValue in
                        if let behavior = UserBehavior(rawValue: rawValue) {
                            behaviors.append(behavior)
                        }
                    }
                    AuthShield.setBehaviors(behaviors)
                    //判断是否有TRENDS TRENDS(10,"发布书单功能","发布动态功能")
                    //返的有这个就需要点击弹框：当前账号已被禁用发布动态功能
                    //v1.12.0 3月30 邬松告知-企微群
                    resultBlock?(array.contains(["TRENDS"]))
                }
            }
        }
    }
}

/// 视频自动播放类型
let kVideoAutoPlayType = "videoAutoPlayType"
/// 是否静音
let kIsMute = "isMute"
/// 阅历版本
let kCalendarType = "kCalendarType"
/// 是否自动打开逛店
let kIsOpenShopAround = "isOpenShopAround"

class UserConfigurationData: HandyJSON {
    private static let kUserSettingFindAll = "kUserSettingFindAll"

    private static var configurationData: UserConfigurationData?

    var data: [UserSettingFindAllInfoModel] = [UserSettingFindAllInfoModel]()

    /// 视频播放类型
    var videoAutoPlayType: PlayType {
        let string = UserConfigurationData.instance.data.filter { $0.keyK == kVideoAutoPlayType }.first?.valueV ?? ""
        if string == PlayType.WIFI.rawValue {
            return PlayType.WIFI
        } else if string == PlayType.CLOSE.rawValue {
            return PlayType.CLOSE
        }
        return PlayType.ALL
    }

    var isAutoPlayVideo: Bool {
        switch videoAutoPlayType {
        case .ALL:
            return true
        case .WIFI:
            return NetwrokMonitor.shared.currentConnectionType != .cellular
        case .CLOSE:
            return false
        }
    }

    /// 是否静音
    var isMute: Bool {
        let string: String = UserConfigurationData.instance.data.filter { $0.keyK == kIsMute }.first?.valueV ?? ""
        return string == "true" || string == "0" || string == "" ? true : false
    }

    /// 阅历版本
    var calendarType: NCCalendarType {
        let type: String = UserConfigurationData.instance.data.filter { $0.keyK == kCalendarType }.first?.valueV ?? NCCalendarType.norm.rawValue
        return NCCalendarType(rawValue: type) ?? .norm
    }

    /// 是否自动打开逛店
    var isOpenShopAround: Bool {
        let string: String = UserConfigurationData.instance.data.filter { $0.keyK == kIsOpenShopAround }.first?.valueV ?? "true"
        return string == "true" || string == "0" || string == "" ? true : false
    }
    
    class var instance: UserConfigurationData {
        get {
            if let singleton = configurationData {
                return singleton
            } else {
                let json = QData.cache.string(forKey: kUserSettingFindAll)
                configurationData = UserConfigurationData.deserialize(from: json)
                return configurationData ?? UserConfigurationData()
            }
        }
        set {
            configurationData = newValue
            QData.cache.set(string: newValue.toJSONString() ?? "", forKey: kUserSettingFindAll)
        }
    }
    
    /// 更新保存配置信息
    class func updteConfig(_ key: String, _ value: String, isCalendar: Bool = false, responseBlock: ((UserConfigurationData) -> Void)? = nil) {
        saveLoacl(key, value)
        responseBlock?(UserConfigurationData.instance)
    }

    /// 将配置保存在本地
    class func saveLoacl(_ key: String, _ value: String) {
        let model = UserSettingFindAllInfoModel(value: value, key: key)
        model.settingTime = String.getCurrentTimeString()

        let config = UserConfigurationData.instance
        var data = config.data.filter { $0.keyK != key }
        data.append(model)
        config.data = data
        UserConfigurationData.instance = config
    }

    required init() {}
}

enum PlayType: String, HandyJSONEnum {
    case ALL
    case WIFI
    case CLOSE
    var showTitle: String {
        switch self {
        case .ALL:
            return "移动网络和Wi-Fi下都自动播放"
        case .WIFI:
            return "仅Wi-Fi下自动播放"
        case .CLOSE:
            return "关闭"
        }
    }
}

class UserSettingFindAllInfoModel: HandyJSON {
    /// 视频自动播放类型:videoAutoPlayType 是否静音:isMute string
    var keyK: String = " "
    /// 设置时间 string(date-time)
    var settingTime: String = " "
    /// /** 视频自动播放类型
    var valueV: String = " "

    init(value: String, key: String) {
        valueV = value
        keyK = key
    }

    required init() {}
}

// MARK: - 首页的一些默认配置

class SIHomeLoadConfig: NSObject {
    static let sharedInstance = SIHomeLoadConfig()

    let viewModel = SILoadUserConfigurationViewModel()
    /// 接收亲情卡
    lazy var receiveFamilyView = ReceiveFamilyCardTipView().then { view in
        view.isHidden = true
    }

    /// 首页重磅刷新
    var blockbusterCell: BlockbusterCardCell?
    lazy var jumpBlockbusterModel: SIHomeHeavyGoodsModel = SIHomeHeavyGoodsModel()

    /// 需要刷新调用
    func updateConfig() {
        /// 获取服务器最新时间
        TimeUnit.sharedInstance.resetServerTime()
    }

    func setupConfig() {
        // 亲情卡
        viewModel.receiveFamilyRelay.skip(1).subscribe(onNext: { [weak self] model in
            guard let self = self else { return }
            self.toggleReceiveCard(item: model)
        }).disposed(by: rx.disposeBag)

        /// 获取服务器最新时间
        TimeUnit.sharedInstance.resetServerTime()
        /// 拉取埋点数据
        viewModel.querySAConfig()
        /// 获取是否或得亲情卡
        if SiSYPHEAuth.isSignIn {
            viewModel.fetchFamilyCardInfo()
        }

        /// 最新时间更新
        TimeUnit.sharedInstance.configModelVariable.asDriver().drive(onNext: { _ in
            SIHomeLoadConfig.handlyThemeGray()
        }).disposed(by: rx.disposeBag)
        
    }

    /// 显示亲情卡
    /// - Parameter item: 数据model
    private func toggleReceiveCard(item: ReceiveFamilyCardModel) {
        if item.num <= 0 {
            return
        }
        
        SIHomeLoadConfig.sharedInstance.receiveFamilyView.item = item
        TabBarViewController.instance.view.addSubview(SIHomeLoadConfig.sharedInstance.receiveFamilyView)
        SIHomeLoadConfig.sharedInstance.receiveFamilyView.isHidden = false
        SIHomeLoadConfig.sharedInstance.receiveFamilyView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 342.sfit, height: 52.sfit))
            make.right.equalToSuperview().offset(-(QWidthScreen / 5.0 / 2.0 - 22.sfit))
            make.bottom.equalToSuperview().inset(QHeightBottom + QHeightTabbar - 8.sfit)
        }
    }

    /// 移除亲情卡弹窗
    @objc func dismissReceiveCard() {
        SIHomeLoadConfig.sharedInstance.receiveFamilyView.closeViewAction()
    }

    /// 刷新灰色主题状态
    class func handlyThemeGray() {
        if TimeUnit.sharedInstance.enabledGreyStyle {
            FullMaskView.shareInterface.isHidden = false
            #if DEBUG
                if DebugSettings.shared.environment == .development {
                    FullMaskView.shareInterface.isHidden = true
                }
            #endif
        } else {
            FullMaskView.shareInterface.isHidden = true
        }
    }

    // MARK: - 重磅操作相关

    /// 记录点击的重磅
    func nextBlockbusterDetail(cell: BlockbusterCardCell, model: SIHomeHeavyGoodsModel, pageName: String) {
        jumpBlockbusterModel = model
        blockbusterCell = cell
    }

    #warning("目前格式不支持")
    /// 刷新单个重磅 信息
    func blockbusterDataRefreshData() {
        if jumpBlockbusterModel.releaseCalendarId > 0 {
            let _ = IndexApi.singleBlockbuster(params: ["releaseCalendarIds": [jumpBlockbusterModel.releaseCalendarId]]).mapi
//            QNetworking.request(apiRequset) { model in
//                if model.code == .success {
//                    if let array = model.transform(type: SIHomeHeavyGoodsModel.self, data: model.data as? [Any]) {
//                        let hotModel = array.first ?? SIHomeHeavyGoodsModel()
//                        if hotModel.releaseCalendarId == self.jumpBlockbusterModel.releaseCalendarId {
//                            self.jumpBlockbusterModel.wanted = hotModel.wanted
//                            self.jumpBlockbusterModel.wantedAvatarUrl = hotModel.wantedAvatarUrl
//                            self.jumpBlockbusterModel.wantedAvatarString = hotModel.wantedAvatarString
//                            self.jumpBlockbusterModel.wantedNum = hotModel.wantedNum
//                            self.blockbusterCell?.refreshModel = self.jumpBlockbusterModel
//                            self.jumpBlockbusterModel = SIHomeHeavyGoodsModel()
//                        }
//                    }
//                }
//            }
        }
    }

    deinit {
        QNotification.removeObserver(self)
    }
}

class SILoadUserConfigurationViewModel: QViewModel {
    /// 收到亲情卡
    lazy var receiveFamilyRelay = BehaviorRelay<ReceiveFamilyCardModel>(value: ReceiveFamilyCardModel())
    /// 神策控制参数
    func querySAConfig() {
        QNetworking.request(IndexApi.saConfig.mapi) { response in
            if response.code == .success {
                if let item = response.transform(type: SAConfigModel.self) {
                    let jsonString = item.toJSONString() ?? ""
                    QData.cache.set(string: jsonString, forKey: QKeys.saConfig.rawValue)
                }
            }
        }
    }

    /// 获取是否或得亲情卡 - 2.2.0在使用
    func fetchFamilyCardInfo() {
        QNetworking.request(IndexApi.queryPickUpGuide.mapi) { response in
            if response.code == .success {
                if let item = response.transform(type: ReceiveFamilyCardModel.self) {
                    self.receiveFamilyRelay.accept(item)
                }
            }
        }
    }
}
