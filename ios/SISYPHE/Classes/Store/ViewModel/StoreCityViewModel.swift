//
//  StoreCityViewModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/11/23.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

enum SourcePageType {
    case findBook
    case other
    /// 预售活动，可销售的城市列表
    case saleableCityList
}

class StoreCityViewModel: QViewModel {

    ///产品要求城市列表数据实时，每次进来获取，去掉静态修饰
    var groupedCities = [String: [StoreCityModel]]()
    var allCities = [StoreCityModel]()
    var pageType: SourcePageType = .other
    
    /// 预售活动Id
    var preSaleId = ""
    /// 预售活动skuCode
    var preSaleSkuCode = ""
    
    func loadAllCities() {
        //门店找书 使用新接口
        var api = pageType == .other ? StoreAPI.cityList.mapi : StoreAPI.newCityList.mapi
        
        if pageType == .saleableCityList {
            api = StoreAPI.saleableCityList(params: ["preSaleId": preSaleId, "preSaleSkuCode": preSaleSkuCode]).mapi
        }
        
        QNetworking.request(api) { (model) in
            if model.code == .success {
                if let responseList = model.transform(type: StoreCityModel.self, data: model.data as? [Any]) {
                    let sortCityArray = responseList.sorted { (beforeCity, afterCity) -> Bool in
                        return beforeCity.latin < afterCity.latin
                    }
                    self.allCities.removeAll()
                    self.groupedCities.removeAll()
                    self.allCities.append(contentsOf: sortCityArray)
                    sortCityArray.forEach { (model) in
                        if let key = model.latin.first?.uppercased() {
                            var cities = self.groupedCities[key] ?? [StoreCityModel]()
                            cities.append(model)
                            self.groupedCities.updateValue(cities, forKey: key)
                        }
                    }
                    self.resultObject.onNext(.next(nil))
                    return
                }
            } else if model.code != .netLost {
                self.resultObject.onNext(.failed)
            } else if model.code == .netLost {
                self.resultObject.onNext(.lost)
            }
        }
    }

}
