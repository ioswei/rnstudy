//
//  LifeLibrarySubViewModel.swift
//  SISYPHE
//
//  Created by blank on 2023/4/18.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import UIKit


class LifeLibrarySubViewModel: QViewModel {
    
    var dataRelay = BehaviorRelay<[LifeLibrarySubModel]>(value:[LifeLibrarySubModel]())

    var index: Int = 1
    var pageSize = 10
    var type:LifeLibraryMoreRecommendTabType = LifeLibraryMoreRecommendTabType.CHOICENESS
    var tabValue = ""
    
    func getData(_ isLoadMore: Bool = false) {
        
        var parameters = [String: Any]()
        parameters["pageNum"] = index
        parameters["pageSize"] = pageSize
    
        var taget: QApiTarget?
        if type == .CHOICENESS {
            taget = LifeLibraryApi.moreRecommendList(params: parameters).mapi
        } else if type == .GOODS_GROUP {
            if !self.tabValue.isEmpty {
                parameters["goodsGroupId"] = self.tabValue
            }
            taget = MallAPI.groupGoodsList(parameters: parameters).mapi
        } else {
            if !self.tabValue.isEmpty {
                parameters["frontCategoryCode"] = [self.tabValue]
            }
            taget = MallAPI.subCategoryGoods(parameters: parameters).mapi
        }
        guard let taget = taget else { return }
        QNetworking.request(taget) { [weak self] (responseModel) in
            guard let self = self else { return }
            if responseModel.code == .success {
                var isScrollTop = false
                var items = self.dataRelay.value
                if (items.count > self.pageSize) && self.index == 1 {//当下拉刷新且大于10条
                    isScrollTop = true
                }
                if self.index == 1 {
                    items.removeAll()
                }

                if self.type == .CHOICENESS {
                    if let array = responseModel.transform(type: LifeLibrarySubModel.self, data: responseModel.data?["records"] as? [Any]) {
                        var modelArray = [LifeLibrarySubModel]()
                        array.forEach { model in
                            modelArray.append(model)
                            if model.advert.imgs.count != 0 {
                                let subModel = LifeLibrarySubModel()
                                subModel.advert = model.advert
                                modelArray.append(subModel)
                            }
                        }
                        items.append(contentsOf: modelArray)
                    }
                } else {
                    if let array = responseModel.transform(type: LifeLibrarySubGoodsModel.self, data: responseModel.data?["records"] as? [Any]) {
                        var modelArray = [LifeLibrarySubModel]()
                        array.forEach { model in
                            let subModel = LifeLibrarySubModel()
                            subModel.goodsInfo = model
                            modelArray.append(subModel)
                        }
                        items.append(contentsOf: modelArray)
                    }
                }
                
                self.dataRelay.accept(items)
                let pages = responseModel.data?["pages"] as? Int
                if self.index == pages || pages == 0 {
                    self.resultObject.onNext(.refresh(true))
                } else {
                    self.resultObject.onNext(.refresh(false))
                    self.index += 1
                }

                if isScrollTop {
                    self.resultObject.onNext(.next(nil))
                }

            } else {
                self.resultObject.onNext(.refresh(false))
                self.resultObject.onNext(.toast(responseModel.message ?? "订单获取失败"))
            }
        }
    }
}
