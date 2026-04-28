//
//  LifeLibraryViewModel.swift
//  SISYPHE
//
//  Created by blank on 2023/4/17.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class RxRelay.BehaviorRelay
import class RxSwift.PublishSubject
import Differentiator


import UIKit

class LifeLibraryViewModel: QViewModel {
    enum LifeLibrarySectionType: String {
        //        case seacrch = "搜索"
        case classification = "金刚区"
        case adver = "广告"
        case floor = "营销营销楼层区"
        case recommend = "重点推荐"
        case moreRecommendTitle = "更多推荐标题"
        case moreRecommend = "更多推荐"
    }
    
    var searchString = ""
    var searchRelay = BehaviorRelay<[ShadingWordModel]>(value: [ShadingWordModel]())
    var classificationListRelay = BehaviorRelay<[LifeLibraryClassificationModel]>(value: [LifeLibraryClassificationModel]())
    var bannerListARelay = BehaviorRelay<[LifeLibraryAdverModel]>(value: [LifeLibraryAdverModel]())
    var bannerListBRelay = BehaviorRelay<[LifeLibraryAdverModel]>(value: [LifeLibraryAdverModel]())
    var adverRelay = BehaviorRelay<[LifeLibraryAdverModel]>(value: [LifeLibraryAdverModel]())
    var culturalCreativeRankImageRelay = BehaviorRelay<String>(value: "")
    var culturalRrankGoodsRelay = BehaviorRelay<[GoodsResultModel]>(value: [GoodsResultModel]())
    var floorListRelay = BehaviorRelay<[LifeLibraryFloorModel]>(value: [LifeLibraryFloorModel]())
    var recommendRelay = BehaviorRelay<[LifeModel]>(value: [LifeModel]())
    var recommendMaxHeightRelay = BehaviorRelay<CGFloat>(value: 0.0)
    var moreRecommendRelay = BehaviorRelay<[LifeLibraryMoreRecommendTabModel]>(value: [LifeLibraryMoreRecommendTabModel]())
    var rcommendTitleTopRelay = BehaviorRelay<CGFloat>(value: 14.0)
    let moreRecommendObject = PublishSubject<Any?>()
    
    let uploadGroup = DispatchGroup()
    private var loadErrorCount: Int = 0
    
    /// 界面显示使用
    var sectionModel: [SectionModel<LifeLibrarySectionType, Any>] = [SectionModel<LifeLibrarySectionType, Any>]()
    
    func getAllData() {
        loadErrorCount = 0
        getSearchShading() //
        getClassification() //
        getBnaner(type: "A")
        getBnaner(type: "B")
        getAdver() //
        getCulturalCreativeRankImage() //
        getCulturalCreativeRankGoods() //
        getCulturalCreativeFloorList()
        getRecommendList()
        getMoreRecommendTab()
        uploadGroup.notify(queue: .main) {
            self.setUpSectionModel()
            self.refreshObject.onNext(self.loadErrorCount == 10 ? true : false)
        }
    }
    
    private func setUpSectionModel() {
        var array = [SectionModel<LifeLibrarySectionType, Any>]()
        //        if searchRelay.value.count != 0 {
        //            array.append(SectionModel(model: LifeLibrarySectionType.seacrch, items: [searchRelay.value]))
        //        }
        if classificationListRelay.value.count != 0 {
            array.append(SectionModel(model: LifeLibrarySectionType.classification, items: [classificationListRelay.value]))
        }
        if bannerListARelay.value.count != 0 || bannerListBRelay.value.count != 0 || !culturalCreativeRankImageRelay.value.isEmpty || culturalRrankGoodsRelay.value.count != 0 || adverRelay.value.count != 0 {
            array.append(SectionModel(model: LifeLibrarySectionType.adver, items: [bannerListARelay.value]))
        }
        if floorListRelay.value.count != 0 {
            array.append(SectionModel(model: LifeLibrarySectionType.floor, items: floorListRelay.value))
        }
        if recommendRelay.value.count != 0 {
            array.append(SectionModel(model: LifeLibrarySectionType.recommend, items: [recommendRelay.value]))
        } else {
            self.rcommendTitleTopRelay.accept(30.0)
        }
        if moreRecommendRelay.value.count != 0 {
            array.append(SectionModel(model: LifeLibrarySectionType.moreRecommendTitle, items: ["更多推荐"]))
            array.append(SectionModel(model: LifeLibrarySectionType.moreRecommend, items: [moreRecommendRelay.value]))
        }
        sectionModel = array
    }
    
    /// 搜索-底纹框词
    private func getSearchShading() {
        uploadGroup.enter()
        let parameters: [String: Any] = ["searchShadingChannel": "5"]
        
        QNetworking.request(LifeLibraryApi.searchShadingApi(params: parameters).mapi) { [weak self] response in
            guard let self = self else { return }
            if response.code == .success {
                if let array = response.transform(type: ShadingWordModel.self, data: response.data as? [Any]) {
                    self.searchRelay.accept(array)
                } else if response.data != nil {
                    //                    QToast(message: "搜索-底纹框词数据解析失败")
                }
            } else {
                self.loadErrorCount += 1
                //                QToast(message: response.message ?? "获取搜索-底纹框词数据失败")
            }
            self.uploadGroup.leave()
        }
    }
    
    /// 获取金刚区 分类数据
    private func getClassification() {
        uploadGroup.enter()
        QNetworking.request(LifeLibraryApi.classificationApi.mapi) { [weak self] response in
            guard let self = self else { return }
            if response.code == .success {
                if let array = response.transform(type: LifeLibraryClassificationModel.self, data: response.data as? [Any]) {
                    self.classificationListRelay.accept(array)
                } else if response.data != nil {
                    //                    QToast(message: "金刚区数据解析失败")
                }
            } else {
                self.loadErrorCount += 1
                //                QToast(message: response.message ?? "获取金刚区数据失败")
            }
            self.uploadGroup.leave()
        }
    }
    
    /// 获取banner
    private func getBnaner(type: String) {
        uploadGroup.enter()
        let parameters: [String: Any] = ["type": type]
        
        QNetworking.request(LifeLibraryApi.bannerApi(params: parameters).mapi) { [weak self] response in
            guard let self = self else { return }
            if response.code == .success {
                if let array = response.transform(type: LifeLibraryAdverModel.self, data: response.data as? [Any]) {
                    if type == "A" {
                        self.bannerListARelay.accept(array)
                    } else {
                        self.bannerListBRelay.accept(array)
                    }
                } else if response.data != nil {
                    //                    QToast(message: "banner数据解析失败")
                }
            } else {
                self.loadErrorCount += 1
                //                QToast(message: response.message ?? "获取banner数据失败")
            }
            self.uploadGroup.leave()
        }
    }
    
    /// 获取广告
    private func getAdver() {
        uploadGroup.enter()
        QNetworking.request(LifeLibraryApi.adverApi.mapi) { [weak self] response in
            guard let self = self else { return }
            if response.code == .success {
                if let array = response.transform(type: LifeLibraryAdverModel.self, data: response.data as? [Any]) {
                    self.adverRelay.accept(array)
                } else if response.data != nil {
                    //                    QToast(message: "广告数据解析失败")
                }
            } else {
                self.loadErrorCount += 1
                //                QToast(message: response.message ?? "获取广告数据失败")
            }
            self.uploadGroup.leave()
        }
    }
    
    /// 文创畅销榜 底图片
    private func getCulturalCreativeRankImage() {
        uploadGroup.enter()
        QNetworking.request(LifeLibraryApi.culturalCreativeRankImage.mapi) { [weak self] response in
            guard let self = self else { return }
            if response.code == .success {
                if let data = response.data {
                    self.culturalCreativeRankImageRelay.accept(data["imgUrl"] as? String ?? "")
                } else {
                    //                    QToast(message: "文创畅销榜底图数据解析失败")
                }
            } else {
                self.loadErrorCount += 1
                //                QToast(message: response.message ?? "获取文创畅销榜底图数据失败")
            }
            self.uploadGroup.leave()
        }
    }
    
    ///  文创畅销榜 商品
    private func getCulturalCreativeRankGoods() {
        uploadGroup.enter()
        var params = [String: Any]()
        params["pageNum"] = 1
        params["pageSize"] = 3
        params["rankType"] = "BA_TOTAL_RANKING"
        params["rankTimeType"] = RankDetailTimeType.day.rawValue
        QNetworking.request(LifeLibraryApi.lifeRankList(params: params).mapi) { [weak self] response in
            guard let self = self else { return }
            if response.code == .success {
                if let array = response.transform(type: GoodsResultModel.self, data: response.data?["records"] as? [Any]) {
                    self.culturalRrankGoodsRelay.accept(array)
                } else if response.data != nil {
                    //                    QToast(message: "文创畅销榜商品据解析失败")
                }
            } else {
                self.loadErrorCount += 1
                //                QToast(message: response.message ?? "获取文创畅销榜商品数据失败")
            }
            self.uploadGroup.leave()
        }
    }
    
    ///  获取展示中的文创馆营销楼层配置列表
    private func getCulturalCreativeFloorList() {
        uploadGroup.enter()
        QNetworking.request(LifeLibraryApi.culturalCreativeFloorList.mapi) { [weak self] response in
            guard let self = self else { return }
            if response.code == .success {
                if let array = response.transform(type: LifeLibraryFloorModel.self, data: response.data as? [Any]) {
                    self.floorListRelay.accept(array)
                    if array.count == 0 {
                        self.uploadGroup.leave()
                        return
                    }
                    let group = DispatchGroup()
                    for (index, model) in self.floorListRelay.value.enumerated(){
                        if model.floorType == .STANDARD && model.linkType == .APP_INNER_GOOD_GROUP {
                            group.enter()
                            self.fetchGroupGoodsFloorList(floor: model, responseBlock: {
                                group.leave()
                            })
                        }
                        if index == self.floorListRelay.value.count - 1 {
                            group.notify(queue: .main) {
                                self.floorListRelay.accept(self.floorListRelay.value.filter({ ($0.goods.count != 0 && $0.floorType == .STANDARD && $0.linkType == .APP_INNER_GOOD_GROUP) || $0.floorType == .CUSTOM}))
                                self.uploadGroup.leave()
                            }
                        }
                    }
                } else {
                    self.uploadGroup.leave()
                    //                    QToast(message: "营销楼层配置列表数据解析失败")
                }
            } else {
                self.uploadGroup.leave()
                self.loadErrorCount += 1
                //                QToast(message: response.message ?? "获取营销楼层配置列表数据失败")
            }
        }
    }
    
    ///  获取展示中的文创馆营销楼层配置 商品组
    private func fetchGroupGoodsFloorList(floor: LifeLibraryFloorModel, responseBlock: (() -> Void)? = nil) {
        if floor.skipValue.isEmpty {
            responseBlock?()
            return
        }
        let parameters: [String: Any] = [
            "goodsGroupId": floor.skipValue, "pageNum": 1, "pageSize": 20,
        ]
        QNetworking.request(MallAPI.groupGoodsList(parameters: parameters).mapi) { response in
            if response.code == .success {
                if let responseGroup = response.transform(type: SearchGoodsData.self) {
                    floor.goods = responseGroup.list ?? [GoodsResultModel]()
                } else {
                    //                    QToast(message: "商品组数据解析失败")
                }
            } else {
                //                QToast(message: response.message ?? "获取商品组商品列表失败")
            }
            responseBlock?()
        }
    }
    
    ///  获取展示中的文创馆重点推荐
    private func getRecommendList() {
        uploadGroup.enter()
        QNetworking.request(LifeLibraryApi.featrecApi.mapi) { [weak self] response in
            guard let self = self else { return }
            if response.code == .success {
                if let array = response.transform(type: LifeModel.self, data: response.data as? [Any]) {
                    var maxHeight:CGFloat = 0
                    array.forEach { model in
                        let width = LifeLibraryRecommendMainCell.cardViewItmeWidth
                        var cellHeight:CGFloat = width
                        if model.goodsActivityDTOS?.count ?? 0 > 0 || model.spuAdvanceSale != 0 {
                            //显示顶部标签
                            cellHeight = cellHeight + LifeLibraryRecommendSubView.activityHeight + LifeLibraryRecommendSubView.activityTop
                        }
                        //价格
                        cellHeight = cellHeight + (String(format: "¥%.2f", model.salePrice).si.heightForComment(font: LifeLibraryRecommendSubView.priceFont, width: width-LifeLibraryRecommendSubView.titleSapce))
                        //标题
                        let titleHieght = cellHeight + (model.appShowName?.si.heightForComment(font: LifeLibraryRecommendSubView.titleFont, width: width-LifeLibraryRecommendSubView.titleSapce) ?? 0)
                        cellHeight = cellHeight + LifeLibraryRecommendSubView.sapce + (titleHieght > 40 ? 40 : titleHieght)
                        maxHeight = max(maxHeight, cellHeight)
                    }
                    self.recommendMaxHeightRelay.accept(maxHeight)
                    self.recommendRelay.accept(array)
                } else if response.data != nil {
                    //                    QToast(message: "重点推荐数据解析失败")
                }
            } else {
                self.loadErrorCount += 1
                //                QToast(message: response.message ?? "获取重点推荐数据失败")
            }
            self.uploadGroup.leave()
        }
    }
    
    /// 获取更多推荐配置tab
    private func getMoreRecommendTab() {
        uploadGroup.enter()
        QNetworking.request(LifeLibraryApi.moreRecommendTab.mapi) { [weak self] response in
            guard let self = self else { return }
            if response.code == .success {
                if let array = response.transform(type: LifeLibraryMoreRecommendTabModel.self, data: response.data as? [Any]) {
                    self.moreRecommendRelay.accept(array)
                    self.moreRecommendObject.onNext(nil)
                } else if response.data != nil {
                    //                    QToast(message: "营销楼层配置列表数据解析失败")
                }
            } else {
                self.loadErrorCount += 1
                //                QToast(message: response.message ?? "获取营销楼层配置列表数据失败")
            }
            self.uploadGroup.leave()
        }
    }
}
