//
//  NewTotalRankViewModel.swift
//  SISYPHE
//
//  Created by Link on 2023/3/15.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import enum SiSYPHEBase.SEmptyState
import UIKit
import Kingfisher

class NewTotalRankViewModel: QViewModel {
    lazy var bannersRelay = BehaviorRelay<Banner>(value: Banner())
    /// 热门关注
    lazy var rankHotsRelay = BehaviorRelay<[RankHotEumeModel]>(value: [RankHotEumeModel]())
    /// 新书畅销
    lazy var rankNewsRelay = BehaviorRelay<[RankNewBookModel]>(value: [RankNewBookModel]())
    /// 分类畅销
    lazy var rankCategoryRelay = BehaviorRelay<[RankNewBookModel]>(value: [RankNewBookModel]())
    /// 主题畅销
    lazy var rankThemeRelay = BehaviorRelay<[RankThemeBookModel]>(value: [RankThemeBookModel]())
    
    /// 分享模型
    lazy var shareModel = ShareModel()
    
    var eptyState: SEmptyState = .empty
    
    /// 拉去榜单首页数据
    func fetchRankAllData(isLoading:Bool = true, loadDataDoneBlock: (() -> Void)?) {
        if isLoading {
            QLoadActivity.share.loading()
        }
        
        let group = DispatchGroup()
        group.enter()
        fetchBanner {
            group.leave()
        }
        group.enter()
        fetchHotCategroy {
            group.leave()
        }
        group.enter()
        fetchNewBookCategroy(isLoading: false) {
            group.leave()
        }
        group.enter()
        fetchCategoryBookCategroy {
            group.leave()
        }
        group.enter()
        fetchThemeBookCategroy {
            group.leave()
        }
        // 完成请求回调
        group.notify(queue: DispatchQueue.main, execute: {
            QLoadActivity.share.dismiss()
            loadDataDoneBlock?()
        })
    }
    
    /// 分享数据处理
    func fetchShareInfo(responseBlock: (() -> Void)? = nil) {
        QNetworking.request(MallAPI.queryHomerankShareconfig.mapi) { response in
            if response.code == .success {
                if let shareModel = response.transform(type: ShareModel.self) {
                    let group = DispatchGroup()
                    if let url = URL(string: shareModel.coverImage) {
                        group.enter()
                        KingfisherManager.shared.retrieveImage(with: url) { result in
                            switch result {
                            case .success(let imageResult):
                                shareModel.thumbImage = imageResult.image
                            default:
                                break
                            }
                            group.leave()
                        }
                    }
                    
                    if let url = URL(string: shareModel.rectangleImgUrl) {
                        group.enter()
                        KingfisherManager.shared.retrieveImage(with: url) { result in
                            switch result {
                            case .success(let imageResult):
                                shareModel.thumbInAppImage = imageResult.image
                            default:
                                break
                            }
                            group.leave()
                        }
                        
                    }
                    group.notify(queue: DispatchQueue.main, execute: {
                        self.shareModel = shareModel
                        responseBlock?()
                    })
                }
            }
        }
    }
    
    func fetchBanner(responseBlock: (() -> Void)? = nil) {
        QNetworking.request(MallAPI.rankBanner.mapi) { response in
            if response.code == .success {
                if let banner = response.transform(type: Banner.self) {
                    self.bannersRelay.accept(banner)
                }else {
                    self.bannersRelay.accept(Banner())
                }
            } else {
                self.eptyState = response.code ==  .netLost ? .lost: .faild
            }
            responseBlock?()
        }
    }
    
    /// 热门关注分类
    func fetchHotCategroy(responseBlock: (() -> Void)? = nil) {
        QNetworking.request(MallAPI.queryHotFocusGoodsEnums.mapi) { response in
            if response.code == .success {
                let responseData = response.data as? [Any]
                if let categroys = response.transform(type: RankHotEumeModel.self, data: responseData) {
                    let floorGroup = DispatchGroup()
                    categroys.forEach {[weak self] floor in
                        self?.fetchHotRankGoods(for: floor, in: floorGroup)
                    }
                    floorGroup.notify(queue: .main) {[weak self] in
                        let validFloors = categroys.filter({ !$0.goodsList.isEmpty })
                        self?.rankHotsRelay.accept(validFloors)
                        responseBlock?()
                    }
                }else{
                    responseBlock?()
                }
            }else{
                self.eptyState = response.code ==  .netLost ? .lost: .faild
                responseBlock?()
            }
        }
    }
    
    /// 热门关注商品列表
    func fetchHotRankGoods(`for` floor: RankHotEumeModel,`in` group: DispatchGroup) {
        group.enter()
        let parmar = ["rankTypeEnum":floor.code.rawValue]
        QNetworking.request(MallAPI.queryHotFocusGoods(parameters: parmar).mapi) { response in
            if response.code == .success {
                let responseData = response.data as? [Any]
                if let goods = response.transform(type: GoodsResultModel.self, data: responseData) {
                    floor.goodsList = goods
                }
            }
            group.leave()
        }
    }
    
    /// 新书畅销分类
    func fetchNewBookCategroy(isLoading: Bool = true, responseBlock: (() -> Void)? = nil) {
        QNetworking.request(MallAPI.queryCategoryByNewbook.mapi) { response in
            if response.code == .success {
                let responseData = response.data as? [Any]
                if var categroys = response.transform(type: RankNewBookModel.self, data: responseData) {
                    if categroys.count > 0 {
                        let all = RankNewBookModel()
                        all.categoryCode = ""
                        all.categoryName = "全部"
                        categroys.insert(all, at: 0)
                        
                        self.fetchNewBookRankGoods(for: categroys[0], showsLoading: isLoading) {[weak self] goods in
                            self?.rankNewsRelay.accept(categroys)
                            responseBlock?()
                        }
                    }else{
                        self.rankNewsRelay.accept(categroys)
                        responseBlock?()
                    }
                }
            }else{
                self.eptyState = response.code ==  .netLost ? .lost: .faild
                responseBlock?()
            }
        }
    }
    
    /// 新书畅销商品列表
    func fetchNewBookRankGoods(`for` floor: RankNewBookModel, showsLoading: Bool = true, responseBlock: (([GoodsResultModel]) -> Void)? = nil) {
        let parmar = ["categoryCode":floor.categoryCode,"showsLoading": showsLoading] as [String : Any]
        QNetworking.request(MallAPI.queryNewbookGoods(parameters: parmar).mapi) { response in
            if response.code == .success {
                let responseData = response.data as? [Any]
                if let goods = response.transform(type: GoodsResultModel.self, data: responseData) {
                    floor.goodsList = goods
                    responseBlock?(goods)
                }
            }
        }
    }
    
//    /// 新书畅销商品列表
//    func fetchNewBookRankGoods(`for` floor: RankNewBookModel,`in` group: DispatchGroup, responseBlock: (([GoodsResultModel]) -> Void)? = nil) {
//        group.enter()
//        let parmar = ["categoryCode":floor.categoryCode,"showsLoading": true] as [String : Any]
//        QNetworking.request(MallAPI.queryNewbookGoods(parameters: parmar).mapi) { response in
//            if response.code == .success {
//                let responseData = response.data as? [Any]
//                if let goods = response.transform(type: GoodsResultModel.self, data: responseData) {
//                    floor.goodsList = goods
//                    responseBlock?(goods)
//                }
//            }
//            group.leave()
//        }
//    }
    
    /// 分类畅销分类
    func fetchCategoryBookCategroy(responseBlock: (() -> Void)? = nil) {
        QNetworking.request(MallAPI.queryCategoryByCategory.mapi) { response in
            if response.code == .success {
                let responseData = response.data as? [Any]
                if let categroys = response.transform(type: RankNewBookModel.self, data: responseData) {
                    let floorGroup = DispatchGroup()
                    categroys.forEach {[weak self] floor in
                        self?.fetchCategoryBookRankGoods(for: floor, in: floorGroup)
                    }
                    floorGroup.notify(queue: .main) {[weak self] in
                        let validFloors = categroys.filter({ !$0.goodsList.isEmpty })
                        self?.rankCategoryRelay.accept(validFloors)
                        responseBlock?()
                    }
                }else{
                    responseBlock?()
                }
            }else{
                self.eptyState = response.code ==  .netLost ? .lost: .faild
                responseBlock?()
            }
        }
    }

    /// 分类畅销商品列表
    func fetchCategoryBookRankGoods(`for` floor: RankNewBookModel,`in` group: DispatchGroup) {
        group.enter()
        let parmar = ["categoryCode":floor.categoryCode]
        QNetworking.request(MallAPI.queryCategoryGoods(parameters: parmar).mapi) { response in
            if response.code == .success {
                let responseData = response.data as? [Any]
                if let goods = response.transform(type: GoodsResultModel.self, data: responseData) {
                    floor.goodsList = goods
                }
            }
            group.leave()
        }
    }
    
    /// 主题畅销分类
    func fetchThemeBookCategroy(responseBlock: (() -> Void)? = nil) {
        QNetworking.request(MallAPI.querySubjectBySubject.mapi) { response in
            if response.code == .success {
                let responseData = response.data as? [Any]
                if let categroys = response.transform(type: RankThemeBookModel.self, data: responseData) {
                    let floorGroup = DispatchGroup()
                    categroys.forEach {[weak self] floor in
                        self?.fetchThemeBookRankGoods(for: floor, in: floorGroup)
                    }
                    floorGroup.notify(queue: .main) {[weak self] in
                        let validFloors = categroys.filter({ !$0.goodsList.isEmpty })
                        self?.rankThemeRelay.accept(validFloors)
                        responseBlock?()
                    }
                }else{
                    responseBlock?()
                }
            }else{
                self.eptyState = response.code ==  .netLost ? .lost: .faild
                responseBlock?()
            }
        }
    }

    /// 主题畅销商品列表
    func fetchThemeBookRankGoods(`for` floor: RankThemeBookModel,`in` group: DispatchGroup) {
        group.enter()
        let parmar = ["subjectCode":floor.subjectCode]
        QNetworking.request(MallAPI.querySubjectGoods(parameters: parmar).mapi) { response in
            if response.code == .success {
                let responseData = response.data as? [Any]
                if let goods = response.transform(type: GoodsResultModel.self, data: responseData) {
                    floor.goodsList = goods
                }
            }
            group.leave()
        }
    }
}
