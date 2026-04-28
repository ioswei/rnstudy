//
//  MallCategroyViewModel.swift
//  SISYPHE
//
//  Created by 王科茗 on 2023/11/21.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay

import UIKit

enum MallSortType: String {
    case normal = "normal"
    case recent = "LATEST"
    case sell = "SELL"
    
    func sortName() -> String {
        switch self {
        case .normal:
            return "默认"
        case .recent:
            return "最新"
        case .sell:
            return "畅销"
        }
    }
}

class MallCategroyViewModel: QViewModel {
    override init() {
        super.init()
    }
    /// 商城传入模型
    var mallCateModel: (floorModel: MallCategoryFloorModel, cateModel: CategoryFloorContentListModel?) = (MallCategoryFloorModel(),nil) {
        didSet {
            id = mallCateModel.floorModel.id
            contentCategoryId = mallCateModel.cateModel?.contentCategory.contentCategoryId ?? ""
        }
    }
    
    var id: Int = 0
    var contentCategoryId = ""
    
    /// 分类
    var categroyNamesVariable = BehaviorRelay<[MallCategroyModel]>(value: [MallCategroyModel]())
    let goodsListVariable = BehaviorRelay<SearchGoodsData>(value: SearchGoodsData())
    var goodsList: [GoodsResultModel] = []
    
    var sortType = BehaviorRelay<MallSortType>(value: .normal)
    // 更多筛选条件
    var minPrice = ""
    var maxPrice = ""
    var goodsFilterTypeEnums: [String] = [String]()
    
    func loadCategroyData() {
        self.fentchCategroyData()
        self.loadGoodsList()
    }
    
    /// 分类名称
    func fentchCategroyData() {
        QNetworking.request(NewMallApi.categoryContentNames(params: ["id":id]).mapi) { model in
            if model.code == .success {
                if let items = model.transform(type: MallCategroyModel.self, data: model.data as? [Any]) {
                    self.categroyNamesVariable.accept(items)
                }
            }
        }
    }
    
    func loadGoodsList(refresh: Bool = false) {
        let pageNum = refresh ? 1 : goodsListVariable.value.pageNum + 1
        let pageSize = 30
        var parameters: [String: Any] = ["id": id, "pageNum": pageNum, "pageSize": pageSize]
        /// 分类
        if !contentCategoryId.isEmpty {
            parameters.updateValue(contentCategoryId, forKey: "contentCategoryId")
        }
        /// 排序
        switch self.sortType.value {
        case .recent:
            parameters.updateValue("LATEST", forKey: "categoryFloorListSort")
        case .sell:
            parameters.updateValue("SELL", forKey: "categoryFloorListSort")
        default:
            break
        }
        
        // 修正价格数据
        if !self.minPrice.isEmpty && !self.maxPrice.isEmpty {
            if self.minPrice.float() ?? 0 > self.maxPrice.float() ?? 0{
                let min = self.minPrice
                self.minPrice = self.maxPrice
                self.maxPrice = min
            }
        }
        
        if !minPrice.isEmpty {
            parameters.updateValue(self.minPrice, forKey: "minPrice")
        }
        
        if !maxPrice.isEmpty {
            parameters.updateValue(self.maxPrice, forKey: "maxPrice")
        }
        
        if goodsFilterTypeEnums.count != 0 {
            parameters.updateValue(self.goodsFilterTypeEnums, forKey: "goodsFilterTypeEnums")
        }
        
        let taget: QApiTarget = NewMallApi.categoryFloorList(params: parameters).mapi
        QNetworking.request(taget) { (model) in
            if model.code == .success {
                if let tempModel = model.transform(type: SearchGoodsData.self) {
                    if !refresh {
                        let data = self.goodsListVariable.value
                        let responseArray = tempModel.list ?? [GoodsResultModel]()
                        data.list = (data.list ?? [GoodsResultModel]()) + responseArray
                        data.pageNum = tempModel.pageNum
                        self.goodsListVariable.accept(data)
                    } else {
                        self.goodsListVariable.accept(tempModel)
                    }
                    if refresh {
                        self.refreshStatus.accept(.endHeaderRefresh)
                    } else {
                        self.refreshStatus.accept(.endFooterRefresh)
                    }
                    if tempModel.isLastPage {
                        self.refreshStatus.accept(.noMoreData)
                    }
                }
                self.resultObject.onNext(.refresh(nil))
            } else {
                self.resultObject.onNext(model.code == .netLost ? .lost : .failed)
                if refresh {
                    self.refreshStatus.accept(.endHeaderRefresh)
                } else {
                    self.refreshStatus.accept(.endFooterRefresh)
                }
            }
        }
    }
}
