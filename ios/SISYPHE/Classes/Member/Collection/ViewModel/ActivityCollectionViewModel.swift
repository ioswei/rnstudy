//
//  ActivityCollectionViewModel.swift
//  SISYPHE
//
//  Created by Link on 2022/1/7.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import class SiSYPHEBase.BaseListResponseModel
import UIKit
import SiSYPHEUIKit

class ActivityCollectionViewModel: QViewModel {
    var myActivityList = [MyActivityModel]()
    var userCode: String?

    /// 获取报名成功信息
    func fetchMyActivityList(refresh: Bool = false, showsLoading: Bool = false) {
        let currentPage = refresh ? 0 : (self.myActivityList.count - 1) / 20 + 1
        var parameters: [String: Any] = ["pageNum": currentPage + 1, "pageSize": 20]
        if showsLoading {
            parameters.updateValue(showsLoading, forKey: "showsLoading")
        }
        parameters.updateValue(false, forKey: "onlyRelease")
        if let code = self.userCode, code != SiSYPHEAuth.userModel?.userCode {
            parameters.updateValue(code, forKey: "userCode")
            parameters.updateValue(true, forKey: "onlyRelease")
        }
        QNetworking.request(CulturalActivityApi.myCollectionActivities(params: parameters).mapi) { [weak self] response in
            guard let self = self else { return }
            
            if response.code == .success {
                let listModel = response.transform(type: BaseListResponseModel.self)
                let responseArray = [MyActivityModel].deserialize(from: listModel?.list)
                    as? [MyActivityModel] ?? [MyActivityModel]()
                if refresh {
                    self.myActivityList.removeAll()
                }
                self.myActivityList.append(contentsOf: responseArray)
                self.resultObject.onNext(.next(true))

                if refresh {
                    self.refreshStatus.accept(.endHeaderRefresh)
                }
                self.refreshStatus.accept(responseArray.count < 20 ? .noMoreData : .endFooterRefresh)
            } else if response.code == .personPageAuth {
                self.myActivityList.removeAll()
                self.resultObject.onNext(.next(false))
            } else {
                self.refreshStatus.accept(refresh ? .endHeaderRefresh : .endFooterRefresh)
                self.resultObject.onNext(.failed)
            }
        }
    }
    
    /// 取消收藏活动
    /// - Parameter activityId: 单场活动编号
    func cancelActivityCollection(at index: Int) {
        let activityId = self.myActivityList[index].activityId
        guard !activityId.isEmpty else { return }
        QNetworking.request(
            CulturalActivityApi.cancelCollection(params: ["activityId": activityId]).mapi
        ) { [weak self] model in
            guard let self = self else { return }
            if model.code == .success {
                self.refreshObject.onNext(index)
            } else {
                SIToast.makeToast(model.message ?? "取消收藏失败", .failure)
            }
        }
    }
}
