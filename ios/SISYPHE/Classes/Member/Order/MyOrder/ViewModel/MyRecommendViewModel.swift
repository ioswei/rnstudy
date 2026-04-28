//
//  MyRecommendViewModel.swift
//  SISYPHE
//
//  Created by AWL on 2020/11/16.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//  推荐数据模型


import class RxRelay.BehaviorRelay

import UIKit

class MyRecommendViewModel: QViewModel {

    var recommendListVariable = BehaviorRelay<[LifeModel]?>(value: nil)
    var index: Int = Int.random(in: 1...30)
    var countNumber: Int = 1 //计数页码
    var pageSize: Int = 12
    var tempArray = [LifeModel]()

    override init() {
        super.init()
    }

    // 1, "购物车"   2,"订单"
    func recommendSelectSeatListNet(_ type: Int) {
        QNetworking.request(ChoicenessAPI.recommendSelectSeatList(["id": type]).mapi) { (model) in

            self.tempArray.removeAll()

            if model.code == .success {
                if let tempModels = model.transform(type: LifeModel.self, data: model.data?["records"] as? [Any]) {
                    self.tempArray.append(contentsOf: tempModels)
                    self.recommendUserGoodsNet()
                }
            } else {
                self.recommendUserGoodsNet()
            }
        }
    }

    func recommendUserGoodsNet(_ isLoadMore: Bool = false) {

        if !isLoadMore {
            index = Int.random(in: 1...30)
            countNumber = 1
        }
        var params = [String: Any]()
        params["pageNum"] = index
        params["pageSize"] = pageSize

        QNetworking.request(ChoicenessAPI.recommendUserGoods(params).mapi) { (model) in
            if model.code == .success {

                if let tempModels = model.transform(type: LifeModel.self, data: model.data?["records"] as? [Any]) {
                    self.index += 1
                    self.countNumber += 1
                    self.tempArray.append(contentsOf: tempModels)
                    self.recommendListVariable.accept(self.tempArray)
                    if self.countNumber > model.pages {
                        self.resultObject.onNext(.refresh(true))
                    } else {
                        self.resultObject.onNext(.refresh(false))
                    }
                } else {
                    self.recommendListVariable.accept(self.tempArray)
                    self.resultObject.onNext(.refresh(true))
                }
            } else {
                self.recommendListVariable.accept(self.tempArray)
                self.resultObject.onNext(.refresh(nil))//网络数据出错
            }

        }
    }
}

extension MyRecommendViewModel {

    /*
     1 判断购物车的数据,如果数据请求失败,通过isCartNetScuccess == false, 返回无网络
     2 返回购物车数据 isCartNetScuccess == true 并且 count == 0 返回空数据
     3 在购物车API中请求推荐API(推荐+27个数据).
     */

    /*
     1 判断订单的数据,如果数据请求失败,通过isOrderNetScuccess == false ,返回无网络
     2 返回购物车数据 isCartNetScuccess == true 并且 count == 0 返回空数据
     3 在购物车API中请求推荐API(推荐+27个数据).
     */

    /*
     页面逻辑
     购物车:直接在cartShopVC中切换
     订单:在 isCartNetScuccess == true 并且 count == 0 返回定制一个推荐VC
     */

}
