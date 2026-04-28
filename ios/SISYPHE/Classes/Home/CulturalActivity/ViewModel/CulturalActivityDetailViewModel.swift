//
//  CulturalActivityDetailViewModel.swift
//  SISYPHE
//
//  Created by Link on 2021/9/3.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class RxRelay.BehaviorRelay
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen
import class RxSwift.Observable

import Kingfisher
import UIKit

class CulturalActivityDetailViewModel: QViewModel {
    
    /// 活动详情页数据
    let cultrualDetailRelay: BehaviorRelay<CulturalActivityDetailModel?> = BehaviorRelay(value: nil)
    
    /// 活动详情页相关动态信息
    let culturalActivityDynRelay: BehaviorRelay<CulturalActivityDynModel?> = BehaviorRelay(value: nil)
    
    /// 请求数据完成 （活动详情页数据 + 活动详情页相关动态信息）
    let loadAllDataRelay: BehaviorRelay<QResp?> = BehaviorRelay(value: nil)
    
    /// 活动分享所需数据
    let culturalShareRelay = BehaviorRelay<ShareModel?>(value: nil)
    
    var storeInfoRelay = BehaviorRelay(value: StoreInfoModel())
    
    /// 评论列表
    let commentVariable = BehaviorRelay<LifeCommentModel>(value: LifeCommentModel())
    
//    /// 活动是否收藏
//    let isCollection: BehaviorRelay = BehaviorRelay<Bool>(value: false)
    
    var lifeTempItem: LifeCommentModel = LifeCommentModel()
    
//    /// 活动是否报名
//    let isApplied: BehaviorRelay = BehaviorRelay<Bool>(value: false)
    
    var applyComfirmModal = ApplyComfirmModel()
    
    /// 查询活动回顾详情
    let culReviewDetail = BehaviorRelay<CulReviewDetailModel>(value: CulReviewDetailModel())
    
    func fetchAllData(activityId: String) {
        let zipOb = Observable.zip(
            fetchCulturalActivityDetail(activityId: activityId),
            getCulturalActivitiesDetailDynInfo(activityId: activityId)).share(replay: 1)
        zipOb.subscribe(onNext: { [weak self]
            a, b in
            guard let self = self else { return }
            if a.code == .success && b.code == .success {
                self.loadAllDataRelay.accept(.success)
            } else if a.code == .netLost && b.code == .netLost {
                self.loadAllDataRelay.accept(.netLost)
            } else {
                self.loadAllDataRelay.accept(.fail)
            }
        }).disposed(by: rx.disposeBag)
    }
    
    /// 活动详情
    /// - Parameter activityId: 单场活动编号
    @discardableResult
    func fetchCulturalActivityDetail(activityId: String) -> Observable<QModel> {
        return QNetworking.requestObserable(
            CulturalActivityApi.culturaActivityDetail(params: [
                "activityId": activityId,
            ]).mapi
        ) { [weak self] response in
            guard let self = self else { return }
            if response.code == .success {
                if let tempModel = response.transform(type: CulturalActivityDetailModel.self) {
                    tempModel.baseInfo.activityId = activityId
                    // 处理选中状态
                    tempModel.tourActivityInfo.activityInfoList.forEach { model in
                        model.isSelect = model.activityId == activityId
                    }
                    self.cultrualDetailRelay.accept(tempModel)
                }
            } else {
                self.resultObject.onNext(.failed)
            }
        }
    }
    
    /// 获取单场文化活动相关动态信息
    /// - Parameter activityId: 活动 id
    @discardableResult
    func getCulturalActivitiesDetailDynInfo(activityId: String) -> Observable<QModel> {
        return QNetworking.requestObserable(CulturalActivityApi.getCulturalActivitiesDetailDynInfo(params: ["activityId": activityId]).mapi) { response in
            if response.code == .success {
                if let model = response.transform(type: CulturalActivityDynModel.self) {
                    self.culturalActivityDynRelay.accept(model)
                }
            } else {
            }
        }
    }
    
    /// 活动详情获取系统时间
    /// - Parameter activityId: 单场活动编号
    func fetchCulturalActivitySystemTimeDetail(activityId: String, actionBlock: ((String) -> Void)?) {
        QNetworking.request(
            CulturalActivityApi.culturaActivityDetail(params: [
                "activityId": activityId
            ]).mapi
        ) { model in
            if model.code == .success {
                if let tempModel = model.transform(type: CulturalActivityDetailModel.self) {
                    if actionBlock != nil {
                        actionBlock!(tempModel.baseInfo.currentSystemTime)
                    }
                }
            } else {
            }
        }
    }
    
    
    func commentNet(_ supCode: String) {
        /// 流控时不请求
        if SINetworkingConfig.isTracficControlEnabled {
            return
        }
        var params = [String: Any]()
        params["type"] = 1
        params["pageNum"] = 1
        params["pageSize"] = 3
        params["refId"] = supCode
        params["refType"] = CommentRefType.activity.rawValue
        QNetworking.request(QCommentApi.getAppAllComment(params: params).mapi) { (model) in
            if model.code == .success {
                guard let array = model.transform(type: CommentListModel.self, data: model.data?["records"] as? [Any]) else { return  }
                // 计算整个cell高度
                if array.count != 0 {
                    var cellHeight = 49.5// 49.5top高度   32.foot高度
                    for commentItem in array {
                        let contentWidth = QWidthScreen-(52+16)
                        
                        let p = NSMutableParagraphStyle.init()
                        p.lineSpacing = 3
                        p.lineBreakMode = .byTruncatingTail
                        p.alignment = .left
                        let attString = NSMutableAttributedString(string: commentItem.content)
                        attString.addAttribute(NSAttributedString.Key.paragraphStyle, value: p, range: NSMakeRange(0, commentItem.content.count))
                        attString.addAttribute(.font, value: UIFont.xLight(14), range: NSMakeRange(0, commentItem.content.count))
                        commentItem.contentAttributedString = attString
                        
                        let lines = attString.si.lines(contentWidth)
                        if lines.count >= 5 {
                            cellHeight = cellHeight + 194
                        }else{
                            cellHeight = cellHeight + commentItem.content.si.heightForComment(font: .xRegular(14), width: contentWidth) + 44+51.6 //  67cell除文字外高度
                        }
                    }
                    self.lifeTempItem.cellHeight = cellHeight
                }
                
                self.lifeTempItem.list = array
                if array.count != 0 {
                    self.getCommentTotalCount(refId: supCode)
                }else{
                    self.lifeTempItem.total = 0
                }
                self.commentVariable.accept(self.lifeTempItem)
            }
        }
    }
    
    // 评论数量更新
    func getCommentTotalCount(refId: String) {
        ///流控时不请求
        if SINetworkingConfig.isTracficControlEnabled {
            return
        }
        QNetworking.request(QCommentApi.getAppMainCommentCount(params: ["refId": refId, "refType": CommentRefType.activity.rawValue], isVerificationRule: false).mapi) { (model) in
            if model.code == .success {
                if let count = model.data as? Int {
                    self.lifeTempItem.total = count
                    self.commentVariable.accept(self.lifeTempItem)
                }
            }
        }
    }
    
//    /// 获取活动是否收藏
//    /// - Parameter activityId: 单场活动编号
//    func fetchIsCollectionActivity(activityId: String) {
//        QNetworking.request(
//            CulturalActivityApi.judgeUserCollection(params: ["activityId": activityId]).mapi
//        ) { [weak self] model in
//            guard let self = self else { return }
//            if model.code == .success {
//                let flag = model.data as! Bool
//                self.isCollection.accept(flag)
//            } else {
//                self.resultObject.onNext(.failed)
//            }
//        }
//    }
//    
//    /// 获取活动是否报名
//    /// - Parameter activityId: 单场活动编号
//    func fetchIsAppiedActivity(activityId: String) {
//        QNetworking.request(
//            CulturalActivityApi.judgeUserIsApplied(params: ["activityId": activityId]).mapi
//        ) { [weak self] model in
//            guard let self = self else { return }
//            if model.code == .success {
//                self.isApplied.accept(model.data as! Bool)
//            } else {
//                self.resultObject.onNext(.failed)
//            }
//        }
//    }
    
    /// 收藏活动
    /// - Parameter activityId: 单场活动编号
    func addActivityCollection(activityId: String, actionBlock: ((Bool) -> Void)?) {
        QNetworking.request(CulturalActivityApi.addCollection(params: ["activityId": activityId]).mapi)
        { [weak self] model in
            guard let self = self else { return }
            if model.code == .success {
                actionBlock!(true)
                NotificationCenter.default.post(name: QNotificationKey.collectionCultural.name, object:["activityId": activityId, "isCollection": true])
            } else {
                self.resultObject.onNext(.failed)
            }
        }
    }
    
    /// 取消收藏活动
    /// - Parameter activityId: 单场活动编号
    func cancelActivityCollection(activityId: String, actionBlock: ((Bool) -> Void)?) {
        QNetworking.request(
            CulturalActivityApi.cancelCollection(params: ["activityId": activityId]).mapi
        ) { [weak self] model in
            guard let self = self else { return }
            if model.code == .success {
                actionBlock!(true)
                NotificationCenter.default.post(name: QNotificationKey.collectionCultural.name, object:["activityId": activityId, "isCollection": false])
            } else {
                self.resultObject.onNext(.failed)
            }
        }
    }
    
    /// 获取活动举办地址扩展信息
    /// - Parameter activityId: 单场活动编号
    func fetchActivityLocationInfo(activityId: String) {
        QNetworking.request(
            CulturalActivityApi.activityLocationInfo(params: [
                "activityId": activityId, "showsLoading": true,
            ]).mapi
        ) { [weak self] model in
            guard let self = self else { return }
            if model.code == .success {
                if let addressModel = model.transform(type: ActivityAddressInfo.self) {
                    if addressModel.relateStationCode.isEmpty {
                        let storeInfo = StoreInfoModel()
                        self.resetCoordinate(storeInfo: storeInfo, addressModel: addressModel)
                        self.storeInfoRelay.accept(storeInfo)
                        return
                    }
                    if addressModel.relateStationCode.isEmpty {
                        QToast(message: "站点信息异常")
                        return
                    }
                    let parameters = ["stationCode": addressModel.relateStationCode]
                    QNetworking.request(VirtualStoreApi.storeInfo(params: parameters).mapi) { response in
                        if response.code == .success {
                            if let storeInfo = response.transform(type: StoreInfoModel.self) {
                                self.resetCoordinate(storeInfo: storeInfo, addressModel: addressModel)
                                self.storeInfoRelay.accept(storeInfo)
                            } else {
                                let storeInfo = StoreInfoModel()
                                self.resetCoordinate(storeInfo: storeInfo, addressModel: addressModel)
                                self.storeInfoRelay.accept(storeInfo)
                            }
                        } else {
                            QToast(message: response.message ?? "获取店铺信息失败")
                        }
                    }
                } else {
                    QToast(message: "活动地址信息解析错误")
                }
            } else {
                QToast(message: model.message ?? "获取活动地址信息失败")
            }
        }
    }
    
    private func resetCoordinate(storeInfo: StoreInfoModel, addressModel: ActivityAddressInfo) {
        storeInfo.wlatitude = addressModel.appleAddress.latitude
        storeInfo.wlongitude = addressModel.appleAddress.longitude
        storeInfo.glatitude = addressModel.gaoDeAddress.latitude
        storeInfo.glongitude = addressModel.gaoDeAddress.longitude
        storeInfo.blatitude = addressModel.baiDuAddress.latitude
        storeInfo.blongitude = addressModel.baiDuAddress.longitude
        if let activityBaseInfo = cultrualDetailRelay.value?.baseInfo {
            storeInfo.showName = activityBaseInfo.addressDetail
        }
    }
    
    /// 获取活动分享信息
    /// - Parameter activityId: 活动Id
    func fetchActivityShareInfo(activityId: String) -> Observable<QModel> {
        return QNetworking.requestObserable(
            CulturalActivityApi.activityShareInfo(params: ["activityId": activityId]).mapi
        ) { [weak self] response in
            guard let self = self else { return }
            if response.code == .success {
                if let shareInfo = response.transform(type: CulturalShareInfo.self),
                   let imageUrl = URL(string: shareInfo.placardImg) {
                    KingfisherManager.shared.retrieveImage(with: imageUrl) { result in
                        switch result {
                        case .success(let imageResult):
                            let shareModel = shareInfo.shareModel()
                            shareModel.thumbImage = imageResult.image
                            shareModel.activityImage = imageResult.image
                            self.culturalShareRelay.accept(shareModel)
                        default:
                            self.culturalShareRelay.accept(nil)
                            break
                        }
                    }
                } else {
                    self.culturalShareRelay.accept(nil)
                    QToast(message: "活动分享信息解析失败")
                }
            } else {
                self.culturalShareRelay.accept(nil)
                QToast(message: response.message ?? "获取活动分享信息失败")
            }
        }
    }
    
    /// 报名确认信息用户判断当前活动是否介绍或者已经满了
    /// - Parameter activityId: 活动编号
    func fetchApplyComfirmDetail(activityId: String,
                                 actionBlock: ((Bool) -> Void)?,
                                 culturalActivityApplyBlock: (() -> Void)?) {
        QNetworking.request(CulturalActivityApi.applyComfirmInfo(params: ["activityId": activityId, "showsLoading": true]).mapi) { [weak self] model in
            guard let self = self else { return }
            if model.code == .success {
                if let tempModel = model.transform(type: ApplyComfirmModel.self) {
                    self.applyComfirmModal = tempModel
                    actionBlock?(true)
                }
            } else {
                /// 文化活动报名人数已满
                if model.codeRaw == "400106" {
                    culturalActivityApplyBlock?()
                }
                actionBlock?(false)
                QToast(message: model.message ?? "网络异常，请稍后再试")
            }
        }
    }
    
    /// 获取预填报名信息。数据结构和实际报名一样的
    /// - Parameter activityId: 活动编号
    func fetchPreApplyComfirmDetail(activityId: String, actionBlock: ((Bool) -> Void)?) {
        QNetworking.request(CulturalActivityApi.preApplyComfirmInfo(params: ["activityId": activityId, "showsLoading": true]).mapi) { [weak self] model in
            guard let self = self else { return }
            if model.code == .success {
                if let tempModel = model.transform(type: ApplyComfirmModel.self) {
                    self.applyComfirmModal = tempModel
                    actionBlock?(true)
                }
            } else {
                if model.code != .success {
                    if model.code != .netLost {
                        self.getCulturalActivitiesDetailDynInfo(activityId: activityId).subscribe(onNext: { _ in
                        }).disposed(by: self.rx.disposeBag)
                    }
                }
                actionBlock?(false)
                QToast(message: model.message ?? "网络异常，请稍后再试")
            }
        }
    }
    
    /// 获取报名前的答题信息。
    /// - Parameter activityId: 活动编号
    func fetchPreApplyQuestions(activityId: String, actionBlock: (([ActivityRegistrationVerificationQuestion]) -> Void)?) {
        QNetworking.request(CulturalActivityApi.preApplyQuestions(params: ["activityId": activityId, "showsLoading": true]).mapi) { model in
            if model.code == .success {
                if let questions = SIConversionTool<ActivityRegistrationVerificationQuestion>().parseArray(model.data as? [Any]) {
                    actionBlock?(questions)
                } else {
                    actionBlock?([])
                    QToast(message: model.message ?? "网络异常，请稍后再试")
                }
            } else {
                actionBlock?([])
                QToast(message: model.message ?? "网络异常，请稍后再试")
            }
            
        }
    }
    
    /// 提交报名前的答案。
    /// - Parameter activityId: 活动编号
    func submitPreApplyQuestions(activityId: String, answers: [[String: Any]], actionBlock: ((Bool) -> Void)? = nil) {
        QNetworking.request(CulturalActivityApi.submitPreApplyQuestions(params: [
            "activityId": activityId,
            "showsLoading": true,
            "answerList": answers
        ]).mapi) { model in
            if model.code == .success {
                actionBlock?(true)
            } else {
                actionBlock?(false)
                QToast(message: model.message ?? "网络异常，请稍后再试")
            }
            
        }
    }
    
    /// 查询活动回顾详情
    /// - Parameter activityId: 单场文化活动编号
    func getReviewRecordDetail(activityId: String) {
        QNetworking.request(CulturalActivityApi.getrReviewRecordDetail(params: ["activityId": activityId]).mapi) { [weak self] model in
            guard let self = self else { return }
            if model.code == .success {
                if let tempModel = model.transform(type: CulReviewDetailModel.self) {
                    self.culReviewDetail.accept(tempModel)
                }
            }
        }
    }
    
    
    /// 订阅和取消文化活动通知
    func subscribeActivityNotification(activityId: String, isSubscribe: Bool = true, actionBlock: ((Bool) -> Void)?) {
        QNetworking.request(CulturalActivityApi.subscribeActivityNotification(params: ["activityId": activityId, "isSubscribe": isSubscribe]).mapi) {[weak self] model in
            guard let self = self else { return }
            if model.code == .success {
                if self.culturalShareRelay.value != nil {
                    actionBlock?(true)
                } else {
                    self.fetchActivityShareInfo(activityId: activityId).subscribe(onNext: { resp in
                        actionBlock?(true)
                    }).disposed(by: rx.disposeBag)
                }
            } else {
                actionBlock?(false)
                QToast(message: model.message ?? "网络异常，请稍后再试")
            }
        }
    }
    
//    /// 获取嘉宾相关作品列表
//    func fetchGuestWorksList(activityId: String, actionBlock: (([ActivityProductModel]) -> Void)?) {
//        if SINetworkingConfig.isTracficControlEnabled {
//            return
//        }
//        QNetworking.request(CulturalActivityApi.culturalActivityGuestWorks(params: ["activityId": activityId]).mapi) { model in
//            if model.code == .success {
//                if let worksList = model.transform(type:ActivityProductModel.self, data: model.data as? [Any]) {
//                    actionBlock?(worksList)
//                } else {
//                    actionBlock?([])
//                    QToast(message: model.message ?? "网络异常，请稍后再试")
//                }
//            } else {
//                actionBlock?([])
//                QToast(message: model.message ?? "网络异常，请稍后再试")
//            }
//        }
//    }
    
}
