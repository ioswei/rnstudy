//
//  SILuanchGetConfiguration.swift
//  SISYPHE
//
//  Created by blank on 2024/9/4.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import class RxRelay.BehaviorRelay
import let SiSYPHEBase.QNotification
import UIKit

/// 启动获取配置信息
class SILuanchGetConfiguration: NSObject {
    static var instance = SILuanchGetConfiguration()
    
    /// 活动榜单入口参数
    var activityRank: Bool = false
    
    /// 活动榜单入口分享参数
    var activityShareId: String = ""
    
    var restrictRotation: Bool = false
    
    /// 首页自动播放条件
    var isAutoPlayFlag = true
    
    /// 推送通知启动信息
    var launchOptions: [UIApplication.LaunchOptionsKey: Any]?
    
    /// 423活动
    var readMonthInfo = BehaviorRelay<ReadMonthModel>(value: ReadMonthModel())
    
    /// 初音
    var chuYinInfo = BehaviorRelay<ChuYinShopActitiveModel>(value: ChuYinShopActitiveModel())
    
    private var addressRetryTimes = 3
    
    /// 是否请求成功
    private var haveRequestSuccess = false
    
    class func loadAllData() {
        // 获取APP配置信息
        SILuanchGetConfiguration.instance.getChuYinConfig()
        // 查询用户行为
        QLoadUserConfiguration.fetchUserBehaviorAuthShield()
        // 拉取文章分类
        ArticleFullCategoryViewModel.instance.fetchArticleCategory()
        refresh()
    }
    
    /// 网络情况变更需要刷新的接口（逻辑延用之前）
    class func refresh() {
        DispatchQueue.global().async {
            // 阅读月活动配置
            SILuanchGetConfiguration.instance.getReadMonthConfig()
            // 所有地址
            SILuanchGetConfiguration.instance.allAddress(true)
            // 所有商品分类
            Category.loadAllCategory()
            // 所有商品分类(榜单)
            Category.loadRankListAllCategory()
            TimeUnit.sharedInstance.resetServerTime()
        }
    }
    
    override init() {
        super.init()
        // 423活动
        readMonthInfo.subscribe(onNext: { resultModel in
            
        }).disposed(by: rx.disposeBag)
        // 初音未来活动配置
        chuYinInfo.subscribe(onNext: { resultModel in
            // 活动进行中
            // 底部
            let chuId = QData.cache.string(forKey: QKeys.shopNextActitiveId.rawValue)
            TabBarViewController.instance.animationTabBar.updateRedPoint(2, !(chuId != resultModel.id && !resultModel.id.isEmpty))
        }).disposed(by: rx.disposeBag)
    }
    
    /// 获取423活动配置信息
    func getReadMonthConfig() {
        if haveRequestSuccess { return }
        
        QNetworking.request(UserApi.getReadMonthConfig.mapi) { [weak self] model in
            guard let self = self else { return }
            if model.code == .success {
                if let readModel = model.transform(type: ReadMonthModel.self) {
                    self.readMonthInfo.accept(readModel)
                }
                self.haveRequestSuccess = true
            }
        }
    }
    
    /// 获取初音未来配置 逛店
    func getChuYinConfig() {
        QNetworking.request(UserApi.getChuYinConfig.mapi) { model in
            if model.code == .success {
                if let chuModel = model.transform(type: ChuYinShopActitiveModel.self) {
                    self.chuYinInfo.accept(chuModel)
                }
            }
        }
    }
    
    /// 加载省、市、区
    /// - Parameter firstLunch: 是否去启动时调用
    func allAddress(_ firstLunch: Bool) {
        let json = QData.cache.string(forKey: QKeys.area.rawValue)
        if !json.isEmpty && !firstLunch {
            return
        }
        QNetworking.request(QOrderApi.addressAll.mapi) { response in
            if response.code == .success {
                if let array = response.transform(type: QAreaModel.self, data: response.data as? [Any]) {
                    QData.cache.set(string: array.toJSONString() ?? "", forKey: QKeys.area.rawValue)
                    return
                }
            }
            /// 获取失败3秒后再获取一次
            DispatchQueue.global(qos: .background).asyncAfter(deadline: .now() + .milliseconds(300)) {
                if self.addressRetryTimes > 0 {
                    self.addressRetryTimes -= 1
                    self.allAddress(false)
                } else {
                    self.addressRetryTimes = 3
                }
            }
        }
    }
}
