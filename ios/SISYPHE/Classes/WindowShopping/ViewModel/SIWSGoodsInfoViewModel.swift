//
//  SIWSGoodsInfoViewModel.swift
//  SISYPHE
//
//  Created by yh on 2025/4/10.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import class RxRelay.BehaviorRelay
import class RxSwift.Observable
import class RxSwift.PublishSubject
import UIKit

enum SIWSGoodsInfoType: Int, CaseIterable {
    case info = 0
    case ai = 1
    case introduce = 2
    case discounts = 3
    case recommended = 4
}

/// 优惠类型
public enum SIWSStronglyGoodsInfoDiscountsType: Int {
    /// 活动
    case activity
    /// 优惠券
    case coupon
}

class SIWSGoodsInfoViewModel: QViewModel {
    
    var spuCode: String = ""
    
    var stationCode: String = ""

    /// 当前选中的优惠类型
    var selectDiscountsType: SIWSStronglyGoodsInfoDiscountsType = .activity
    
    /// 优惠是否为展开状态
    var discountsIsOpen: Bool = false
    
    /// 商品介绍是否为展开状态
    var introduceIsOpen: Bool = false
    
    var dataRelay = BehaviorRelay<SIWSGoodsInfoModel?>(value: nil)
    
    /// 骨架屏
    var skeletonRelay = BehaviorRelay<QResp>(value: .none)
    
    /// hud
    let hudSubject = PublishSubject<Any?>()
    
    /// Ai点赞
    let aiRecommendTextReviewSubject = PublishSubject<Any?>()
    
    /// 获取数据
    /// - Parameter isReset: 是否重置
    func fetchData() {
        var parameters: [String:Any] = [:]
        parameters["spuCode"] = spuCode
        parameters["stationCode"] = stationCode
        let api = SIWSApi.productDetail(parameters: parameters)
        QNetworking.request(api.mapi) { response in
            self.skeletonRelay.accept(response.code)
            if response.code == .success {
                if let responseModel = SIConversionTool<SIWSGoodsInfoModel>().parseDic(response.data as? [String: Any]) {
                    self.dataRelay.accept(responseModel)
                }
            }
            self.hudSubject.onNext(nil)
        }
    }
    
    /// 收藏或者取消收藏
    /// - Parameter collect: 收藏状态
    func collect(_ collect: Bool) {
        SIWindowShoppingManager.collect(spuCode, collect, stationCode) { response in
            self.dataRelay.value?.collected = collect
            self.hudSubject.onNext(nil)
        }
    }

    func aiRecommendTextReview(_ type: SIWSGoodsInfoAIRecommendTextReviewType) {
        guard let data = dataRelay.value else {
            self.hudSubject.onNext(nil)
            return
        }
        var parameters: [String:Any] = [:]
        parameters["aiRecommendTextReviewType"] = type.rawValue
        parameters["spuCode"] = spuCode
        parameters["aiRecommendTextVersionId"] = data.productIntro.aiRecommendTextVersionId
        let api = SIWSApi.aiRecommendTextReview(parameters: parameters)
        QNetworking.request(api.mapi) { response in
//            var string = ""
//            switch type {
//            case .DISLIKE:
//                string = "倒赞"
//            case .LIKE:
//                string = "点赞"
//            case .NONE:
//                string = "取消"
//            }
            if response.code == .success {
                data.productIntro.aiRecommendTextReviewType = type
                self.aiRecommendTextReviewSubject.onNext(type)
                // self.toastStateObject.onNext((response.message ?? "\(string)成功", .success))
            } else {
                // self.toastStateObject.onNext((response.message ?? "\(string)失败", .failure))
            }
            self.hudSubject.onNext(nil)
        }
    }
}
