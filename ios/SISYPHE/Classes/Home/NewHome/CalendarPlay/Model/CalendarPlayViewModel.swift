//
//  CalendarPlayViewModel.swift
//  SISYPHE
//
//  Created by awl on 2023/12/5.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import let SiSYPHEBase.QNotification

import UIKit

import SwifterSwift

class CalendarPlayViewModel: QViewModel {
    
    /// 当前活动ID
    lazy var activityId = BehaviorRelay<String>(value: "")
    
    lazy var couponModelRealy = BehaviorRelay<NCCouponModel>(value: NCCouponModel())
    lazy var findDragonRealy = BehaviorRelay<CalendarFindDragonModel>(value: CalendarFindDragonModel())//未点亮 已点亮 查询
//    lazy var litUpDragonRealy = BehaviorRelay<CalendarFindDragonModel>(value: CalendarFindDragonModel())//
    lazy var findHeadRealy = BehaviorRelay<CalendarFindHeadModel>(value: CalendarFindHeadModel())
    lazy var findRecordsRealy = BehaviorRelay<[CalendarHandlyRecordsModel]>(value: [CalendarHandlyRecordsModel]())
    
    lazy var continuLightRealy = BehaviorRelay<CalendarLightModel>(value: CalendarLightModel())
    lazy var totalLightRealy = BehaviorRelay<CalendarTotalModel>(value: CalendarTotalModel())
    
    ///当前福利版本
    lazy var currentCalendarRealy = BehaviorRelay<Int>(value: 1)
    
    ///开箱动画 - 完成
    lazy var openChestRealy = BehaviorRelay<Bool>(value: false)
    
    /// 开启福利-返回当前活动下配置的福利 + 系统内部自动领取
    /// //1-标准版,2-生肖版,可用值:1,2
    func fetchActivateBenefits(activityId: String, calendarType:Int, sucess:(() -> Swift.Void)? = nil, fail:(() -> Swift.Void)? = nil, compete:(() -> Swift.Void)? = nil) {
        
        QNetworking.request(IndexApi.activateBenefits(params: ["activityId": activityId, "calendarType":calendarType]).mapi) { (model) in
            compete?()
            if model.code == .success {
                if let dataModel = model.transform(type: NCCouponModel.self) {
                    self.couponModelRealy.accept(dataModel)
                }
                sucess?()
            } else {
                if model.code == .calendarAready {
                    //领取过
                    CalendarCurrentAlertView().show(type: .already) {
                        fail?()
                    }
                } else if model.code == .benefitDrawal {
                    //领完
                    CalendarCurrentAlertView().show(type: .stockout) {
                        fail?()
                    }
                }
            }
        }
    }
    
    ///龙字玩法首页-累计点亮-宝箱领取和查询
    func dragIsLitUp(calendarDate: String, sucess:((DargIsLightModel) -> Swift.Void)? = nil) {
        QNetworking.request(IndexApi.findIsLitUp(params: ["calendarDate": calendarDate]).mapi) { (model) in
            if model.code == .success {
                if let dataModel = model.transform(type: DargIsLightModel.self) {
                    sucess?(dataModel)
                }
                
            }
        }
    }
    
    
    ///龙字玩法首页-累计点亮-宝箱领取和查询
    func gamesFetchActivateBenefits(activityId: String, ruleId:String, sucess:((NCCouponModel) -> Swift.Void)? = nil) {
        QNetworking.request(IndexApi.gamesActivateBenefits(params: ["id": activityId, "ruleId":ruleId]).mapi) { (model) in
            if model.code == .success {
                if let dataModel = model.transform(type: NCCouponModel.self) {
                    self.couponModelRealy.accept(dataModel)
                    sucess?(dataModel)
                }
               
            } else {
                QToast(message: model.message ?? "")
            }
        }
    }
    
    
    
    //龙字玩法首页-连续点亮-神秘大礼领取和查询
    func continuGamesFetchActivateBenefits(activityId: String, ruleId:String, sucess:((NCCouponModel) -> Swift.Void)? = nil) {
        QNetworking.request(IndexApi.continuGamesActivateBenefits(params: ["id": activityId, "ruleId":ruleId]).mapi) { (model) in
            if model.code == .success {
                if let dataModel = model.transform(type: NCCouponModel.self) {
                    self.couponModelRealy.accept(dataModel)
                    sucess?(dataModel)
                }  
            }
        }
    }
    
    //查看当前阅历龙字（已点亮才可查看）
    //calendarDate阅历日期(yyyy-mm-dd 2024-01-01)
    func findCalendarDragon(calendarDate: String, sucess:(() -> Swift.Void)? = nil) {
        QNetworking.request(IndexApi.findCalendarDragon(params: ["calendarDate": calendarDate]).mapi) { (model) in
            if model.code == .success {
                if let dataModel = model.transform(type: CalendarFindDragonModel.self) {
                    self.findDragonRealy.accept(dataModel)
                }
                sucess?()
            }
        }
    }
    //查看当前阅历龙字（未点亮也可查看）
    //calendarDate阅历日期(yyyy-mm-dd 2024-01-01)
    func noLightFindCalendarDragon(calendarDate: String, sucess:(() -> Swift.Void)? = nil) {
        QNetworking.request(IndexApi.findNoLitUpCalendarDragon(params: ["calendarDate": calendarDate]).mapi) { (model) in
            if model.code == .success {
                if let dataModel = model.transform(type: CalendarFindDragonModel.self) {
                    self.findDragonRealy.accept(dataModel)
                }
                sucess?()
            }
        }
    }
    
    //点亮当前阅历龙字
    func litUpDragon(sucess:(() -> Swift.Void)? = nil) {
        QNetworking.request(IndexApi.litUpDragon.mapi) { (model) in
            if model.code == .success {
                if let dataModel = model.transform(type: CalendarFindDragonModel.self) {
                    self.findDragonRealy.accept(dataModel)
                    if Date.shouldExecuteNewLogic() {
                        if dataModel.litUp {
                            QNotification.post(name: QNotificationKey.CalendarDragLightNoti.name, object: nil)
                        }
                    } else {
                        QNotification.post(name: QNotificationKey.CalendarDragLightNoti.name, object: nil)
                    }
                    
                }
                sucess?()
            }
        }
    }
    
    func findDragonHead(sucess:(() -> Swift.Void)? = nil) {
        QNetworking.request(IndexApi.findCalendarHead.mapi) { (model) in
            if model.code == .success {
                if let dataModel = model.transform(type: CalendarFindHeadModel.self) {
                    self.findHeadRealy.accept(dataModel)
                }
                sucess?()
            }
        }
    }
    
    func findRecords(sucess:(() -> Swift.Void)? = nil) {
        QNetworking.request(IndexApi.findLightingUpRecords.mapi) { (model) in
            if model.code == .success {

                let findRecordsModels = model.transform(
                    type: CalendarFindRecordsModel.self, data: model.data as? [Any]
                ) ?? [CalendarFindRecordsModel]()
                
//                // 先按照 sort 字段排序
//                let sortedModels = findRecordsModels.sorted { $0.sort > $1.sort }

                // 创建 CalendarHandlyRecordsModel 数组
                var handlyRecordsModels: [CalendarHandlyRecordsModel] = []

                // 遍历排序后的数组，将相同 sort 的记录放到同一个 CalendarHandlyRecordsModel 中
                for model in findRecordsModels {
                    if let lastHandlyModel = handlyRecordsModels.last, lastHandlyModel.litUpTimeFormat == model.litUpTimeFormat {
                        // 如果已有相同 sort 的 CalendarHandlyRecordsModel，将记录添加到该模型的 goods 中
                        lastHandlyModel.goods.insert(model, at: 0)
                    } else {
                        // 如果没有相同 sort 的 CalendarHandlyRecordsModel，创建一个新的模型
                        let newHandlyModel = CalendarHandlyRecordsModel()
                        newHandlyModel.litUpTimeFormat = model.litUpTimeFormat
                        newHandlyModel.goods = [model]
                        handlyRecordsModels.append(newHandlyModel)
                    }
                }
                
                self.findRecordsRealy.accept(handlyRecordsModels)
                sucess?()
            }
        }
    }
    
    func findContinuousLighting(sucess:(() -> Swift.Void)? = nil) {
        QNetworking.request(IndexApi.findContinuousLighting.mapi) { (model) in
            if model.code == .success {
                if let dataModel = model.transform(type: CalendarLightModel.self) {
                    self.continuLightRealy.accept(dataModel)
                }
                sucess?()
            }
        }
    }
    
    func findTotalLighting(sucess:(() -> Swift.Void)? = nil) {
        QNetworking.request(IndexApi.findTotalLighting.mapi) { (model) in
            if model.code == .success {
                if let dataModel = model.transform(type: CalendarTotalModel.self) {
                    self.totalLightRealy.accept(dataModel)
                }
                sucess?()
            }
        }
    }


}
