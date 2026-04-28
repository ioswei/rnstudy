
//
//  StoreSearchViewModel.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/3/18.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import let SiSYPHEBase.QPageSize

import UIKit


class VSHomeSearchViewModel: QViewModel {
    var keyword: String?
    var dataStoreListVariable = BehaviorRelay<StoreListData>(value: StoreListData())
    /// 搜索门店
    /// - Parameter showsLoading: 加载活动指示器
    /// - Parameter firstPage: 是否是第一页
    /// - Parameter storeModel: 搜索包含的经纬度信息
    func searchStoreList(firstPage: Bool = true,
                         showsLoading: Bool = false,
                         storeModel: StoreInfoModel? = nil) {
        guard let searchKeywords = self.keyword, searchKeywords.count > 0 else { return }
        let pageNum = firstPage ? 1 : self.dataStoreListVariable.value.pageNum + 1
        let pageSize = QPageSize
        var parameters: [String: Any] = ["showName": searchKeywords,
                                         "pageNum": pageNum,
                                         "pageSize": pageSize,
                                         "showsLoading": showsLoading]
        
        parameters.updateValue(LocationManager.instance.latitude, forKey: "wlatitude")
        parameters.updateValue(LocationManager.instance.longitude, forKey: "wlongitude")
        
        let cityName = ShareData.instance.selectCityName
        if cityName.count > 0 && cityName != "选择城市" {
            parameters.updateValue(cityName, forKey: "cityAddressName")
        }
        
        let taget: QApiTarget =  VirtualStoreApi.searchStoreList(params: parameters).mapi
        QNetworking.request(taget) { (model) in
            if model.code == .success {
                if let tempModel = model.transform(type: StoreListData.self) {
                    if !firstPage {
                        let data = self.dataStoreListVariable.value
                        if let responseList = tempModel.list, data.list != nil {
                            data.list = data.list! + responseList
                        }
                        data.pageNum = tempModel.pageNum
                        self.dataStoreListVariable.accept(data)
                    } else {
                        self.dataStoreListVariable.accept(tempModel)
                        self.refreshStatus.accept(.endHeaderRefresh)
                    }
                    
                    if pageNum == model.pages || model.pages == 0 {
                        self.refreshStatus.accept(.noMoreData)
                    } else {
                        self.refreshStatus.accept(.endFooterRefresh)
                    }
                    
                }
            } else {
                if pageNum <= 1 {
                    self.refreshStatus.accept(.endHeaderRefresh)
                } else {
                    self.refreshStatus.accept(.endFooterRefresh)
                }
                self.refreshStatus.accept(.noMoreData)
            }
        }
    }
}
