//
//  IntegralActivityViewModel.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/7/26.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//  积分活动主页vm


import class RxRelay.BehaviorRelay
import let SiSYPHEBase.QPageSize
import class SiSYPHEBase.BaseListResponseModel


import Foundation
import RxCocoa

class IntegralActivityViewModel: QViewModel {
    
    let statisticsRelay = BehaviorRelay<IntegralStatisticsModel>(value: IntegralStatisticsModel())
    // 积分抽奖活动列表
    let integralActivityListRelay = BehaviorRelay<[IntegralActivityModel]>(value: [IntegralActivityModel]())
    // 查询已上架的积分抽奖活动列表
    func queryPublishedIntegralActivityList() {
        QNetworking.request(IntegralApi.queryGroundedActivityList.mapi) { response in
            if response.code == .success {
                if let activityList = response.transform(type: IntegralActivityModel.self, data: response.data as? [Any])  {
                    self.integralActivityListRelay.accept(activityList)
                }
            }
        }
    }
    
    // 查询积分抽奖活动详细信息
    var bannerListCount = 0
    var prizeListCount = 0
    var pageNum = 1
    
    let integralActivityMainRelay = BehaviorRelay<IntegralActivityMainModel>(value: IntegralActivityMainModel())
    
    func fetchIntegralStatistics() {
        QNetworking.request(UserApi.integralStatistics.mapi) { [weak self] response in
            guard let self = self else { return }
            if response.code == .success {
                if let model = response.transform(type: IntegralStatisticsModel.self) {
                    IntegralStatisticsModel.instance = model
                    self.statisticsRelay.accept(model)
                } else {
                    QToast(message: "用户积分统计解析失败")
                }
            } else {
                if response.code != .netLost {
                    QToast(message: response.message ?? "获取用户积分统计失败")
                }
            }
        }
    }

    func queryIntegralActivityDetailInfo(activityId: String) {
        let parameters = ["activityId": activityId]
        QNetworking.request(IntegralApi.queryIntegralActivityInfo(parameters: parameters).mapi) { response in
            if response.code == .success {
                if let activityList = response.transform(type: IntegralActivityMainModel.self) {
                    self.bannerListCount = activityList.bannerList?.count ?? 0
                    self.prizeListCount = activityList.prizeList?.count ?? 0
                    self.integralActivityMainRelay.accept(activityList)
                }
            } else {
                QToast(message: response.message ?? "获取积分抽奖活动详细信息失败")
            }
        }
    }
    
    // 查询当前积分抽奖活动的中奖记录轮播列表
    let queryWinRecordCarouselRelay = BehaviorRelay<[WinListModel]>(value: [WinListModel]())
    
    func queryWinRecordCarouselList(activityId: String) {
        let parameters = ["activityId": activityId]
        QNetworking.request(IntegralApi.queryWinRecordCarouselList(parameters: parameters).mapi) { response in
            if response.code == .success {
                if let recordList = response.transform(type: WinListModel.self, data: response.data as? [Any])  {
                    self.queryWinRecordCarouselRelay.accept(recordList)
                }
            } else {
                QToast(message: response.message ?? "获取积分抽奖活动中奖记录轮播列表失败")
            }
        }
    }
    
    // 查询当前积分抽奖活动的我的中奖记录列表
    let queryMyWinRecordRelay = BehaviorRelay<[WinListModel]>(value: [WinListModel]())
    
    func queryMyWinRecordList(firstPage: Bool = true) {
        pageNum = firstPage ? 1 : (pageNum + 1)
        let parameters = ["pageNum": self.pageNum, "pageSize": QPageSize] as [String : Any]
        QNetworking.request(IntegralApi.queryMyWinRecordList(parameters: parameters).mapi) { model in
            if model.code == .success {
                let responseModel = model.transform(type: BaseListResponseModel.self)
                if let responseList = [WinListModel].deserialize(from: responseModel?.list) as? [WinListModel] {
                    if self.pageNum == 1 {
                        self.queryMyWinRecordRelay.accept(responseList)
                    } else {
                        var list = self.queryMyWinRecordRelay.value
                        list.append(contentsOf: responseList)
                        self.queryMyWinRecordRelay.accept(list)
                    }
                    self.pageNum = model.pageNum
                }
                
                if firstPage {
                    self.refreshStatus.accept(.endHeaderRefresh)
                }
                let isLastPage = responseModel?.isLastPage ?? false
                self.refreshStatus.accept(isLastPage ? .noMoreData : .endFooterRefresh)
            } else {
                self.refreshStatus.accept(firstPage ? .endHeaderRefresh : .endFooterRefresh)
                QToast(message: model.message ?? "获取数据失败")
            }
        }
    }
    let recordModelRelay = BehaviorRelay<WinListModel>(value: WinListModel())
    func findRecord(activityID: String) {
        let parameters = ["id": activityID]
        
        QNetworking.request(IntegralApi.findRecord(parameters: parameters).mapi) { response in
            
            if response.code == .success {
                if let lotteryList = response.transform(type: WinListModel.self) {
                    self.recordModelRelay.accept(lotteryList)
                }
            } else {
                QToast(message: response.message ?? "获取结果失败")
            }
        }
        
    }
    
    // 抽奖
    let lotteryDrawRelay = BehaviorRelay<LotteryDrawListModel>(value: LotteryDrawListModel())
    
    func lotteryDraw(activityId: String, againToken:String?, tag: Int) {
        var parameters = ["activityId": activityId]
        if againToken?.count ?? 0 > 0 {
            parameters["againToken"] = againToken
        }
        
        if tag == 3 {
            parameters["lotteryDrawAction"] = "THREE"
        } else if tag == 10 {
            parameters["lotteryDrawAction"] = "TEN"
        } else {
            parameters["lotteryDrawAction"] = "ONE"
        }
        
        
        QNetworking.request(IntegralApi.lotteryDraw(parameters: parameters).mapi) {[weak self] response in
            guard let self = self else { return }
            if response.code == .success {
                // 抽奖成功后，上报积分任务成功
                self.fetchYearsShareTaskSucess()
                
                if let lotteryList = response.transform(type: LotteryDrawListModel.self) {
                    lotteryList.clickTag = tag
                    self.lotteryDrawRelay.accept(lotteryList)
                    self.fetchIntegralStatistics()
                }
            } else {
                QToast(message: response.message ?? "获取抽奖结果失败")
            }
        }
    }
    
    //30周年积分抽奖任务-只上报抽奖动作
    func fetchYearsShareTaskSucess() {
        QNetworking.request(BookDetailApi.yearsActivityShareTaskSucess(parameters: ["integralTaskType": "5"])
                                .mapi) { (model) in
            if model.code == .success {
                
            }
        }
    }
    
    // 确认收货地址信息
    let sureAddressRelay = BehaviorRelay<Bool>(value: false)
    
    /// 确认收货信息
    /// - Parameters:
    ///   - addressModel: 收货地址
    ///   - recordId: 活动id
    func integralActivitySureAddress(addressModel: QAddressModel, recordId: String) {
        let tel = addressModel.newAreaCode.displayText + " " + (addressModel.telephone ?? "")
        let parameters = ["cityCode": addressModel.cityId ?? "",
                          "cityName": addressModel.cityName ?? "",
                          "consigneeAddress": addressModel.allAddress,
                          "consigneeName": addressModel.addressee ?? "",
                          "consigneePhoneAreaCode": addressModel.areaCode ?? "",
                          "consigneeTel": tel,
                          "districtCode": addressModel.areaId ?? "",
                          "districtName": addressModel.areaName ?? "",
                          "provinceCode": addressModel.provinceId ?? "",
                          "provinceName": addressModel.provinceName ?? "",
                          "receiptLatitude": addressModel.lat,
                          "receiptLongitude": addressModel.lng,
                          "recordId": recordId] as [String: Any]
//        let parameters = ["contactInfoDTO" : parametersInfo] as [String : Any]
        QNetworking.request(IntegralApi.integralActivitySureAddress(parameters: parameters).mapi) { response in
            if response.code == .success {
                self.sureAddressRelay.accept(true)
            } else {
                QToast(message: response.message ?? "上传确认收货地址信息失败")
            }
        }
    }
    
//    func integralActivitySureAddress(consigneeAddress: String, consigneeName: String, consigneeTel: String, recordId: String) {
//        let parameters = ["consigneeAddress" : consigneeAddress,
//                              "consigneeName" : consigneeName,
//                              "consigneeTel" : consigneeTel,
//                              "recordId" : recordId] as [String : Any]
//        QNetworking.request(IntegralApi.integralActivitySureAddress(parameters: parameters).mapi) { response in
//            if response.code == .success {
//                self.sureAddressRelay.accept(true)
//            } else {
//                QToast(message: response.message ?? "上传确认收货地址信息失败")
//            }
//        }
//    }
    
    // 放弃再抽一次
    let abandonLuckDrawAgainRelay = BehaviorRelay<Bool>(value: false)
    
    func abandonLuckDrawAgain(againToken: String) {
        let parameters = ["againToken" : againToken] as [String : Any]
        QNetworking.request(IntegralApi.integralActivityAbandonLuckDrawAgain(parameters: parameters).mapi) { response in
            if response.code == .success {
                self.abandonLuckDrawAgainRelay.accept(true)
            } else {
                QToast(message: response.message ?? "放弃再抽一次失败")
            }
        }
    }
}
