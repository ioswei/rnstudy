//
//  MyExcerptViewModel.swift
//  SISYPHE
//
//  Created by Somer.King on 2022/11/28.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import class SiSYPHEBase.BaseListResponseModel


import UIKit

class MyExcerptViewModel: QViewModel {
    
    //举报
    func tipOffReviewAndDigest(reviewId: String, tipoffCode: String, tipoffReason: String) {
        var params = [String: Any]()
        params["reviewId"] = reviewId
        params["tipoffCode"] = tipoffCode
        params["tipoffReason"] = tipoffReason

        QNetworking.request(UGCApi.tipOffReviewAndDigest(params: params).mapi) { (model) in
            if model.code == .netLost { return }
            if model.code == .success {
                QToast(message: model.message ?? "感谢您的举报")
            } else {
                QToast(message: model.message ?? "举报失败")
            }
        }
    }

    // 删除
    func deleteReviewAndDigest(reviewId: String,responseBlock: ((Bool) -> Void)? = nil) {
        var params = [String: Any]()
        params["reviewId"] = reviewId
        
        QNetworking.request(UserApi.deleteReview(parameters: params).mapi) {(model) in
//            guard let self = self else { return }
            if model.code == .netLost { return }
            if model.code == .success {
                //删除成功以后再去删除数据跟UI
                QToast(message: "删除成功")
                responseBlock?(true)
            } else {
                QToast(message: "删除失败")
            }
        }
    }
}
