//
//  PredetermineSuccViewModel.swift
//  SISYPHE
//
//  Created by blank on 2023/7/26.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class PredetermineSuccViewModel: QViewModel {
    var orderCode: String?

    /// 门店预售预定成功页
    func storePresale() {
        guard let orderCode = orderCode else { return }
        QNetworking.request(QOrderApi.storePresale(parameters: ["orderCode": orderCode]).mapi) { [weak self] response in
            guard let self = self else { return }
            if response.code == .success {
                if let model = response.transform(type: PredetermineSuccModel.self) {
                    self.fetchMirrorStoreInfo(stationCode: model.stationCode)
                    self.resultObject.onNext(.next(model))
                } else {
                    self.resultObject.onNext(.refresh(nil))
                    self.resultObject.onNext(.toast("获取数据失败"))
                }
            } else {
                self.resultObject.onNext(.refresh(nil))
                self.resultObject.onNext(.toast(response.message ?? ""))
            }
        }
    }

    /// 获取镜像店信息
    func fetchMirrorStoreInfo(stationCode: String) {
        let parameter = ["stationCode": stationCode]
        QNetworking.request(QOrderApi.fentchMirrorStore(parameters: parameter).mapi) { [weak self] response in
            guard let self = self else { return }
            if response.code == .success {
                if let storeModel = response.transform(type: StoreInfoModel.self) {
                    self.resultObject.onNext(.refresh(nil))
                    self.resultObject.onNext(.next(storeModel))
                } else {
                    self.resultObject.onNext(.refresh(nil))
                    self.resultObject.onNext(.toast("暂无店铺信息"))
                }
            } else {
                self.resultObject.onNext(.refresh(nil))
                self.resultObject.onNext(.toast(response.message ?? ""))
            }
        }
    }
}
