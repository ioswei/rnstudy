//
//  ElectronicCardViewModel.swift
//  SISYPHE
//
//  Created by sy.best on 2022/6/28.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import UIKit
import RxCocoa

class ElectronicCardViewModel: QViewModel {
    private static let size = 15
    /// 已购电子卡列表
    var electronicCardListModel: [ElectronicCardModel] = [ElectronicCardModel]()
    /// 查询已购电子卡列表
    func queryCardList(refresh: Bool = false) {
        let page = refresh ? 0 : (self.electronicCardListModel.count - 1) / Self.size + 1
        let paramters = ["pageNum": page + 1, "pageSize": Self.size]
        QNetworking.request(CardsApi.queryElectronicsCardList(parameters: paramters).mapi) { response in
            if response.code == .success {
                if let responseList = response.transform(
                    type: ElectronicCardModel.self,
                    data: response.data?["records"] as? [Any]),
                   let total = response.data?["total"] as? Int {
                    if refresh {
                        self.electronicCardListModel.removeAll()
                    }
                    self.electronicCardListModel.append(contentsOf: responseList)
                    self.resultObject.onNext(.refresh(nil))
                    if refresh {
                        self.refreshStatus.accept(.endHeaderRefresh)
                        if self.electronicCardListModel.count >= total {
                            self.refreshStatus.accept(.noMoreData)
                        }
                    } else {
                        self.refreshStatus.accept(self.electronicCardListModel.count < total ?
                            .endFooterRefresh : .noMoreData)
                    }
                    return
                }
            }
            self.resultObject.onNext(.refresh(nil))
            if refresh {
                self.refreshStatus.accept(.endHeaderRefresh)
            } else {
                self.refreshStatus.accept(.endFooterRefresh)
            }
        }
    }
    
    
    /// 查询电子卡兑换码
    /// - Parameter certificateCode: 电子卡凭证
    func queryElectronicsCardCode(certificateCode: String) {
        let paramters = ["certificateCode": certificateCode]
        QNetworking.request(CardsApi.queryElectronicsExchangeCode(parameters: paramters).mapi) { response in
            if response.code == .netLost { return }
            if response.code == .success {
                if let message = response.data?["content"] as? String {
                    if let isSuccess = response.data?["isSuccess"] as? Bool,
                       isSuccess == true  {
                        let pastboard = UIPasteboard.general
                        pastboard.string = message
                        QToast(message: "兑换码已成功复制，可分享给好友进行兑换")
                    } else {
                        QToast(message: message)
                    }
                }
            } else {
                QToast(message: response.message ?? "查询兑换码失败")
            }
        }
    }
}
