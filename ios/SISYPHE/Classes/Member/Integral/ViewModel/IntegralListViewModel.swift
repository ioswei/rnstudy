//
//  IntegralListViewModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/9/28.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import Foundation
import RxCocoa

/// 积分获取状态
enum IntegralGainStatus: Int {
    /// 已生效
    case already = 1
    /// 待生效
    case waiting = 0
}

class IntegralListViewModel: QViewModel {
    
    private static let size = 15
    
    var year: Int?
    
    var listType = IntegralListType.all
    var gainStatus = IntegralGainStatus.already {
        didSet {
            self.fetchIntegralDynamicList(refresh: true, showsLoading: true)
        }
    }
    
    var integralList = [IntegralDynamicModel]()
    
    func fetchIntegralDynamicList(refresh: Bool = false, showsLoading: Bool = false) {
        let page = refresh ? 0 : (self.integralList.count - 1) / Self.size + 1
        var parameters: [String: Any] = [
            "pageNum": page + 1, "pageSize": Self.size,
            "integralDetailType": self.listType.rawValue,
            "showsLoading": showsLoading
        ]
        if self.listType == .gain {
            parameters["integralDetailStatus"] = self.gainStatus.rawValue
        }
        
        if let year = year {
            parameters["startTime"] = "\(year)-01-01 00:00:00"
            parameters["endTime"] = "\(year)-12-31 23:59:59"
        } else {
            let currentYear = Calendar.current.component(.year, from: Date())
            parameters["startTime"] = "\(currentYear)-01-01 00:00:00"
            parameters["endTime"] = "\(currentYear)-12-31 23:59:59"
        }
        
        QNetworking.request(UserApi.integralDynamic(parameters: parameters).mapi) { response in
            if response.code == .success {
                if let responseList = response.transform(
                    type: IntegralDynamicModel.self,
                    data: response.data?["records"] as? [Any]),
                   let total = response.data?["total"] as? Int {
                    if refresh {
                        self.integralList.removeAll()
                    }
                    self.integralList.append(contentsOf: responseList)
                    self.resultObject.onNext(.refresh(nil))
                    if refresh {
                        self.refreshStatus.accept(.endHeaderRefresh)
                        if self.integralList.count >= total {
                            self.refreshStatus.accept(.noMoreData)
                        }
                    } else {
                        self.refreshStatus.accept(self.integralList.count < total ?
                            .endFooterRefresh : .noMoreData)
                    }
                } else {
                    QToast(message: "积分明细列表解析失败")
                    self.refreshStatus.accept(.endFooterRefresh)
                }
            } else {
                if response.code != .netLost {
                    QToast(message: response.message ?? "获取积分明细列表失败")
                }
                self.resultObject.onNext(response.code == .netLost ? .lost : .failed)
                self.refreshStatus.accept(.endFooterRefresh)
            }
        }
    }
}
