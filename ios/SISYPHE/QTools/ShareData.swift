//
//  ShareData.swift
//  SISYPHE
//
//  Created by AWL on 2021/3/23.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEUrlRoutes
import UIKit


/**
 HSShareData 是全局数据共享类，实现NSCoding协议。作用于：
 保存临时属性，重启App失效
 持久化用户偏好配置
 当登出当前用户时
    默认临时变量不变,如需要请,请把变量写在resetData
    持久化配置会清空
 */
class ShareData: NSObject {

    static let instance = ShareData()
    private var mapViewModel: VSMapViewModel = VSMapViewModel()
    /// 镜像首页是否跳转选择城市
    var hasJumpSwitchCity:  Bool = false
    var hasCloseLocateView: Bool = false
    var selectCityName: String = "选择城市"
    /// 评论详情第一次返回为上个页面,然后会调整堆栈的顶部
    var commentListPopCount:    Int = 1
    /// 镜像店是否包含有地图坐标信息
    var isContainsMap: Bool = false
    /// 镜像店名称
    var stationName: String = ""
    /// 镜像店站点编码
    var stationCode: String = "" {
        didSet {
            if stationCode != oldValue {
                self.isContainsMap = false
                self.stationName = ""
                if self.toolBarStyle != .concept, stationCode.count > 0 {
                    self.mapViewModel.stationCode = self.stationCode
                    self.mapViewModel.loadMapNet { [weak self] (status) in
                        guard let self = self else { return }
                        self.isContainsMap = status
                    }
                }
            }
        }
    }
    var toolBarStyle: StoreToolBarStyle = .conventional
    /// 首次登录礼包
    var loginActivityModel: LoginActivityInfoModel?
    /// 记录登录是否来源于弹首次登录弹窗
    var loginFromAlert = false
    /// 记录跨页面的订单状态
    var orderStatus: QOrderReposeState = .unpay //订单状态1:待付款;2:待发货;3:已部分发货;4:待收货;5:交易成功;6:交易取消;7:退款中 ,
    
    /// 首页第一次动画
    var homeLoadAnimation = false
        
    var homeActionModel = HomeActionModel()
    
    var dragLottieImage: UIImage?
    /// 搜索埋点SessionID, 拦截5个场景
    var searchSessionID: String = ""
    
    ///购物车模型
    var cartModel: CartModel?
    
    func afterLoginHandly() {

        // 重置数据
        ShareData.instance.loginActivityModel = nil
        
        // 首次登录礼包
        let requestAPI = QOrderApi.loginActivityInfo.mapi
        QNetworking.request(requestAPI) { response in

            if response.code == .success {
                if let model = response.transform(type: LoginActivityInfoModel.self) {
                    ShareData.instance.loginActivityModel = model
                    self.handlyReceiveLoginActivity(model: model)
                }
            } else {
                QToast(message: response.message ?? "网络错误")
            }

        }
 
    }
    
    func handlyReceiveLoginActivity(model: LoginActivityInfoModel) {
        
        if SiSYPHEAuth.isSignIn == false {
            return
        }
        
        if (model.betweenActivityTime && model.userCanGet && !model.hadGet) || ShareData.instance.loginFromAlert {//是否可以领取优惠劵
            
            let receiveAPI = QOrderApi.receiveLoginActivity.mapi //领劵接口
            QNetworking.request(receiveAPI) { response in
                if response.code == .success {
                    let isFocusVC = self.si.getCurrentVC()?.isKind(of: SIHomeVC.self)
                    if ShareData.instance.loginFromAlert && isFocusVC == true {
                        ActivitySuccessAlertView().show() {
                            routeToURL(SiSYPHEURLPathMap.routeUserCouponList.rawValue)
                        }
                    }
                } else {
                    if ShareData.instance.loginFromAlert {
                        QToast(message: response.message ?? "网络错误")
                    }
                }
                
                ShareData.instance.loginFromAlert = false //重置数据
    
            }
            
        } else {
            ShareData.instance.loginFromAlert = false //重置数据
        }
    }

    //MARK: - 主题找书
    /// 当前创建了的view 位置列表
    lazy var themeitems = [String]()
    
    
    /// 当前是否正在执行点击事件
    lazy var isTouchThemeNow = false
    
    /// 移除一个记录位置
    /// - Parameter loc: 坐标
    func removeThemeItemLocation(loc: String) {
        self.themeitems = self.themeitems.filter { location in
          return loc != location
        }
        self.isTouchThemeNow = false
    }
    
    
    //MARK: - 搜索框底纹
    /// 是否当前启动第一次进入首页
    var isFirstFocus = true
    /// 是否当前启动第一次进入买书
    var isFirstPayBook = true
    /// 是否当前启动第一次进入少儿馆
    var isFirstChildren = true
    /// 是否当前启动第一次进入文创馆
    var isFirstLife = true
    /// 是否当前启动第一次进入动漫馆
    var isFirstCartoon = true
    //MARK: - 当前是否为 不同意协议时 进入的H5
    var isCurrentNoProticolWeb = false
    
}

enum HomeActionType: Int {
    case item = 0 //重磅cell单个点击
    case list = 1 //list  发售日历点击
    case none = -1
}

/// 重磅二级页面操作 记录
class HomeActionModel: NSObject {
    var type = HomeActionType.none
    var wantArray = [HomeWantedModel]()
}

/// 首页重磅想要模型
class HomeWantedModel: NSObject {
    var busterID = ""
    var wanted:Bool = false
    var wantedNum = 0
    
}
