//
//  LuanchAdvertisementViewModel.swift
//  SISYPHE
//
//  Created by sy.best on 2023/7/11.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import class RxRelay.BehaviorRelay
import class RxSwift.Observable
import class RxSwift.MainScheduler
import struct RxSwift.Disposables
import enum RxSwift.RxError
import Combine

import Kingfisher
import UIKit

/// 启动广告ViewModel
class LuanchAdvertisementViewModel: QViewModel {
    static var instance = LuanchAdvertisementViewModel()
    
    static let KTodyShowAdKey = "KTodyShowAdKey"
    
    /// 是否为第一次安装
    private static let KHaveInstallAPPKey = "KHaveInstallAPPKey"
    
    /// 获取到广告
    let currentAdvertismentRelay = BehaviorRelay<AdvertisementModel?>(value: nil)
    
    /// 是否已经检查有启动广告 Bool是否需要展示广告 Bool 是否需要处理启动动画
    private let checkAdvertisementRelay = BehaviorRelay<(Bool, Bool)>(value: (false, false))
    
    /// 定位成功并且获取门店已经操作过
    private let locateAndHandleStoresComRelay = BehaviorRelay<SIWindowShoppingMode?>(value: nil)
    
    /// 是否是冷启动
    private var isColdLuanch = true
    
    /// 是否已经执行过checkAdvertisement方法
    private var haveDeal = false
    
    /// 是否由3D快捷操作进入
    var haveShortcutAction = false
    
    override init() {
        super.init()
        Observable.combineLatest(
            self.currentAdvertismentRelay.asObservable(),
            self.checkAdvertisementRelay.asObservable(),
            self.locateAndHandleStoresComRelay.asObservable()
        )
        .skip(1) // 跳过第一个触发
        .bind { [weak self] _, _, _ in
            guard let self = self , self.locateAndHandleStoresComRelay.value != nil else { return }
            if let currentAdvertisment =  self.currentAdvertismentRelay.value, self.checkAdvertisementRelay.value.0 == true {
                if self.isDateExpired(currentAdvertisment.displayEndTime) || !self.hasDateStarted(currentAdvertisment.displayStartTime) {
                    TabBarViewController.instance.hideLaunchScreen(animation: true)
                } else {
                    // 保存今天已经展示广告
                    let currentDate = String.getCurrentDateString()
                    UserDefaults.standard.setValue(currentDate, forKey: Self.KTodyShowAdKey)
                    TabBarViewController.instance.showAdvertisement()
                }
            } else {
                if self.checkAdvertisementRelay.value.1 {
                    TabBarViewController.instance.hideLaunchScreen(animation: true)
                }
            }
        }.disposed(by: rx.disposeBag)
        locateAndHandleStores()
    }
    
    /// 定位并且处理门店
    private func locateAndHandleStores() {
        let locationManager = LocationManager()
        /// 判断是否开启定位（必须为每次都开启定位
        if (locationManager.locationManager.authorizationStatus == .authorizedAlways || locationManager.locationManager.authorizationStatus == .authorizedWhenInUse) {
            let observable = Observable<SIWindowShoppingMode?>.create { observer in
                /// 定位监听
                let cancellable = locationManager.$status.sink(receiveValue: { status in
                    if status == .located { // 定位成功
                        SIWindowShoppingManager.getLocationMode(locationManager.latitude,
                                                                locationManager.longitude,
                                                                "LuanchAdvertisementViewModel.locateAndHandleStores")
                        { response in
                            observer.on(.next(response))
                            observer.onCompleted()
                        }
                    } else if status != .locating {
                        observer.on(.next(.OPTIONAL))
                        observer.onCompleted()
                    }
                })
                return Disposables.create {
                    cancellable.cancel() // 确保取消订阅
                }
            }
            
            /// 始终授权，才会开始定位
            observable
                .timeout(.seconds(3), scheduler: MainScheduler.instance)  // 设置超时时间为3秒
                .take(1)  // 只接收第一个有效信号，之后自动取消订阅
                .subscribe(
                    onNext: { value in
                        if self.locateAndHandleStoresComRelay.value == nil {
                            SIWindowShoppingManager.instance.locationManager.latitude = locationManager.latitude
                            SIWindowShoppingManager.instance.locationManager.longitude = locationManager.longitude
                            if !UserConfigurationData.instance.isOpenShopAround && value == .ENTER {
                                SIWindowShoppingManager.instance.modeRelay.accept(.OPTIONAL)
                            } else {
                                SIWindowShoppingManager.instance.modeRelay.accept(value)
                            }
                            self.locateAndHandleStoresComRelay.accept(value)
                        }
                    },
                    onError: { _ in
                        self.locateAndHandleStoresComRelay.accept(.OPTIONAL)
                    }
                )
                .disposed(by: rx.disposeBag)  // 自动管理订阅生命周期
            locationManager.start()
        } else {
            SIWindowShoppingManager.instance.modeRelay.accept(.OPTIONAL)
            self.locateAndHandleStoresComRelay.accept(.OPTIONAL)
        }
    }
    
    /// 获取当前广告配置信息
    func getConfig() {
        if self.judgeTodyHaveShowAd() {
            // 今天已经显示了广告，不需要请求配置信息。
            let model = currentAdvertismentRelay.value
            currentAdvertismentRelay.accept(model)
            return
        }
        
        let advJson = QData.advCache.string(forKey: QKeys.actionAdv.rawValue)
        if advJson.isEmpty {
            currentAdvertismentRelay.accept(nil)
        } else {
            let adModel = AdvertisementModel.deserialize(from: advJson)
            currentAdvertismentRelay.accept(adModel)
        }
        
        QNetworking.request(IndexApi.getCurrentAdvertisement.mapi) { model in
            if model.code == .success {
                if let adModel = model.transform(type: AdvertisementModel.self) {
                    //                    self.currentAdvertismentRelay.accept(adModel)
                    // 本地保存下次使用
                    QData.advCache.set(string: adModel.toJSONString() ?? "", forKey: QKeys.actionAdv.rawValue)
                    
                    // 下载广告图
                    if let url = URL(string: adModel.operationPositionPatternUrl) {
                        ImageDownloader.default.downloadImage(with: url)
                    }
                }
            } else {
                //                self.currentAdvertismentRelay.accept(nil)
            }
        }
    }
    
    // 今天是否展示了广告
    private func judgeTodyHaveShowAd() -> Bool {
        let currentDate = String.getCurrentDateString()
        if let preCurrentDate = UserDefaults.standard.string(forKey: Self.KTodyShowAdKey) {
            if currentDate == preCurrentDate {
                return true
            }
        }
        return false
    }
    
    /// 检查是否有启动广告
    func checkAdvertisement() {
        /// 已经处理过，不展示广告
        if haveDeal {
            self.checkAdvertisementRelay.accept((false, false))
            return
        }
        haveDeal = true
        
        let haveInstallAPP = UserDefaults.standard.bool(forKey: Self.KHaveInstallAPPKey)
        /// 第一次安装APP，不展示广告
        if !haveInstallAPP {
            UserDefaults.standard.set(true, forKey: Self.KHaveInstallAPPKey)
            self.checkAdvertisementRelay.accept((false, true))
            return
        }
        
        // 不是冷启动，不展示广告
        if !isColdLuanch {
            self.checkAdvertisementRelay.accept((false, true))
            return
        }
        
        isColdLuanch = false
        
        // 通过快捷操作唤起APP，不展示广告
        if haveShortcutAction {
            haveShortcutAction = false
            self.checkAdvertisementRelay.accept((false, true))
            return
        }
        
        // 今天已经展示过广告了，直接进入主页
        if self.judgeTodyHaveShowAd() {
            self.checkAdvertisementRelay.accept((false, true))
            return
        }
        self.checkAdvertisementRelay.accept((true, true))
    }
    
    // 时间格式器，用于解析时间字符串
    private let dateFormatter: DateFormatter = {
        let formatter = DateFormatter()
        formatter.dateFormat = "yyyy-MM-dd HH:mm:ss"
        formatter.timeZone = TimeZone(abbreviation: "GMT+8")
        formatter.dateFormat = "yyyy-MM-dd HH:mm:ss"
        formatter.locale = Locale(identifier: "zh_Hans_CN")
        formatter.calendar = Calendar(identifier: .iso8601)
        return formatter
    }()
    
    // 判断给定的时间字符串是否已过期
    private func isDateExpired(_ dateString: String) -> Bool {
        guard let date = dateFormatter.date(from: dateString) else {
            // 无法解析时间字符串，默认返回已过期
            print("警告: 无法解析时间字符串 \(dateString)")
            return true
        }
        
        // 获取当前时间
        let currentDate = Date()
        
        // 比较两个时间
        return date < currentDate
    }
    
    // 判断给定的时间字符串是否已经开始(即是否已经到达或超过该时间点)
    private func hasDateStarted(_ dateString: String) -> Bool {
        guard let date = dateFormatter.date(from: dateString) else {
            // 无法解析时间字符串，默认返回已开始
            print("警告: 无法解析时间字符串 \(dateString)")
            return true
        }
        
        // 获取当前时间
        let currentDate = Date()
        
        // 比较两个时间：当前时间 >= 目标时间 时视为已开始
        return currentDate >= date
    }
}

class AdvertisementModel: HandyJSON {
    /// 按钮文案 string
    var buttonCopy: String = ""
    /// 跳转枚举字符 string
    var linkType: String = ""
    /// 运营位名称 string
    var operationPositionName: String = ""
    /// 运营位样式 string
    var operationPositionPatternUrl: String = ""
    /// 跳转页面名称 string
    var skipName: String = ""
    /// 跳转页面值（跳转值） string
    var skipValue: String = ""
    /// 跳转子类型（1：文创，3：商品） integer(int32)
    var subSkipType: Int = 0
    /// 跳转值子参数 如主题标签页的分类编码 string
    var subSkipValue: String = ""
    var displayStartTime: String = " "
    var displayEndTime: String = " "
    required init() {}
}
