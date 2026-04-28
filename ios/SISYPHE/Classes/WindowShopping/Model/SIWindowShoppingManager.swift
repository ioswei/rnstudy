//
//  SIWindowShoppingManager.swift
//  SISYPHE
//
//  Created by yh on 2025/4/18.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import Combine
import UIKit
import class RxRelay.BehaviorRelay
import class RxSwift.Observable
import struct RxSwift.Disposables
import func SiSYPHEBase.feedBackAweak
import SiSYPHEUIKit

enum SIWindowShoppingMode: String, Codable {
    /// 进入逛店模式
    case ENTER
    /// AI
    case NONE
    /// AI  逛店可选
    case OPTIONAL
}

class SIWindowShoppingModeModel: Codable {

    /// 逛店模式,可用值:ENTER,NONE,OPTIONAL
    var storeVisitMode: SIWindowShoppingMode = .NONE

    init() {}
    
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let storeVisitMode = try? container.decode(SIWindowShoppingMode.self, forKey: .storeVisitMode) {
            self.storeVisitMode = storeVisitMode
        }
  
    }
}

class SIWindowShoppingManager: NSObject {
    
    static let instance = SIWindowShoppingManager()

    let locationManager = LocationManager()
    var locationSub: Cancellable?
    var locationStatus: LocationManager.Status?
    private var cancellables: Set<AnyCancellable> = []

    ///  站点
    var station: Station?
    
    /// 逛店模式
    var modeRelay = BehaviorRelay<SIWindowShoppingMode?>(value: nil)
    
    /// 收藏、取消收藏信号量 0 spuCode staionCode
    var collectRelay = BehaviorRelay<(spuCode: String, staionCode: String, collect: Bool)?>(value: nil)
    
    /// 是否已经显示了逛店
    var showWindowShoppingVC: Bool = false
    
    /// 是否可以请求定位，保证定位和请求逛店模式只有一次
    private var canStartLocation: Bool = true
    
    var transitioningDelegate = SIWSBottomToTopTransitioningDelegate()
    
    /// 强制关闭自动跳转
    var forceOffAutomaticJump: Bool = false
    
    override init() {
        super.init()
        bind()
    }
    
    private func bind() {
        /// 定位监听
        locationSub = locationManager.$status.sink(receiveValue: { [weak self] status in
            guard let self = self else { return }
            switch status {
            case .notDetermined:
                /// 清空赋值
                self.canStartLocation = true
                break
            case .unauthorized: // 用户取消授权
                self.canStartLocation = true
                break
            case .failed: // 用户有授权,但定位失败
                self.canStartLocation = true
                break
            case .located: // 定位成功
                SIWindowShoppingManager.getLocationMode(locationManager.latitude, locationManager.longitude) { response in
                    if !UserConfigurationData.instance.isOpenShopAround && response == .ENTER {
                        self.modeRelay.accept(.OPTIONAL)
                    } else {
                        self.modeRelay.accept(response)
                    }
                    self.canStartLocation = true
                }
            default:
                break
            }
            self.locationStatus = status
        })
    }
    
    /// 开始定位
    func startLocation() {
        if canStartLocation == false {
            return
        }
        canStartLocation = false
        locationManager.start()
    }
    
    /// 收藏或者取消收藏
    /// - Parameters:
    ///   - spuCode: spuCode
    ///   - collect: 收藏状态
    ///   - stationCode: 站点信息
    ///   - responseHandler: 完成回调
    class func collect(_ spuCode: String,
                       _ collect: Bool,
                       _ stationCode : String,
                       _ responseHandler: @escaping (_ response: QModel) -> Void) {
        var parameters: [String:Any] = [:]
        parameters["spuCode"] = spuCode
        parameters["stationCode"] = stationCode
        parameters["stationCode"] = stationCode
        if collect {
            feedBackAweak()
        }
        let api = collect ? SIWSApi.goodsCollectFromStore(parameters: parameters) : SIWSApi.goodsCancelCollectFromStore(parameters: parameters)
        QNetworking.request(api.mapi) { response in
            let string = collect ? "收藏" : "取消收藏"
            if response.code == .success {
                SIToast.makeToast("\(string)成功" , .success, false, .window)
//                SIToast.makeToast(response.message ?? "\(string)成功", .success, false, .window)
                SIWindowShoppingManager.instance.collectRelay.accept((spuCode, stationCode, collect))
            } else {
                SIToast.makeToast(response.message ?? "\(string)失败", .failure, false, .window)
            }
            responseHandler(response)
        }
    }

    /// 获取逛店模式
    /// - Parameters:
    ///   - latitude: latitude
    ///   - longitude: longitude
    ///   - verificationCustom: 网络请求自定义校验
    ///   - responseHandler: 返回逛店模式
    class func getLocationMode(_ latitude: Double,
                               _ longitude: Double,
                               _ verificationCustom: String? = nil,
                               responseHandler: @escaping (_ response: SIWindowShoppingMode) -> Void) {
        let api = SIWSApi.locationMode(parameters: ["glatitude": latitude,
                                                    "glongitude": longitude],
                                       verificationCustom: verificationCustom)
        func getData() {
            QNetworking.request(api.mapi) { response in
                if let responseModel = SIConversionTool<SIWindowShoppingModeModel>().parseDic(response.data as? [String: Any]) {
                    debugPrint("定位成功并且获取模式\(responseModel.storeVisitMode.rawValue)")
                    responseHandler(responseModel.storeVisitMode)
                } else {
                    responseHandler(.OPTIONAL)
                }
            }
        }
        if verificationCustom == nil {
            QNetworking.verificationRequest(token: api.mapi) { request in
                if request != nil {
                    debugPrint("获取逛店模式================已经包含请求")
                } else {
                    getData()
                }
            }
        } else {
            getData()
        }
    }
}
