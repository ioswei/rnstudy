//
//  VSMapViewModel.swift
//  SISYPHE
//
//  Created by AWL on 2021/9/29.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import UIKit


class VSMapViewModel: QViewModel {
    
    /// 门店地图坐标信息集合
    var mapModelListVariable = BehaviorRelay(value: [VSMapModel]())
    
    /// 扫一扫门店找书获取商品信息
    var findGoodsInfo = BehaviorRelay(value: GoodsResultModel())
    
    /// 门店站点编码
    var stationCode = ""
    
    /// 获取门店地图坐标信息
    /// - Parameter isMapBlock: 是否有门店地图集合（false 无， true，有）
    func loadMapNet(_ isMapBlock: ((Bool) -> Void)? = nil) {
        let parameters: [String: Any] = ["stationCode": stationCode]
        QNetworking.request(VirtualStoreApi.getStationMap(params: parameters).mapi) { response in
            if response.code == .success {
                if let responseList = response.transform(type: VSMapModel.self, data: response.data as? [Any]) {
                    self.mapModelListVariable.accept(responseList)
                    isMapBlock?(responseList.count > 0)
                } else {
                    if isMapBlock == nil {
                        QToast(message: "暂无地图信息")
                    } else {
                        isMapBlock?(false)
                    }
                }
            } else {
                if isMapBlock == nil {
                    QToast(message: response.message ?? "获取地图信息出错")
                }
            }
        }
    }
    
    static func getMapPointNet(spuCode: String, stationCode: String, isMapBlock: ((MapPositionDTO) -> Void)? = nil) {
        let parameters: [String: Any] = ["stationCode":stationCode, "spuCode":spuCode]
        QNetworking.request(VirtualStoreApi.getGoodsStationZone(params: parameters).mapi) { response in
            if response.code == .success, let responseModel = response.transform(type: MapPositionDTO.self) {
                responseModel.spuCode = spuCode
                responseModel.stationCode = stationCode
                isMapBlock?(responseModel)
            } else {
                let responseModel = MapPositionDTO()
                responseModel.spuCode = spuCode
                responseModel.stationCode = stationCode
                isMapBlock?(responseModel)
            }
        }
    }
    
    
    /// 查询镜像店店内单个商品详情
    /// - Parameters:
    ///   - spuCode: spu
    ///   - skuCode: sku
    ///   - code: 站点code
    func queryMapGoodsInfo(skuCode: String, code: String) {
        let parameters: [String: Any] = ["skuCode": skuCode,
                                         "stationCode": code,
                                         "pageNum": "1",
                                         "pageSize": "10"]
        QNetworking.request(VirtualStoreApi.queryStoreGoodsInfo(params: parameters).mapi) { model in
            QLoadActivity.share.dismiss()
            if model.code == .success {
                if let responseModel = model.transform(type: GoodsResultModel.self) {
                    self.findGoodsInfo.accept(responseModel)
                } else {
                    QToast(message: "暂无商品信息")
                }
            } else {
                QToast(message: model.message ?? "暂无商品信息")
            }
        }
    }
    
}
