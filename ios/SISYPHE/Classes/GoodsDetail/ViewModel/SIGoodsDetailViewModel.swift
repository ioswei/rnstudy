//
//  SIGoodsDetailViewModel.swift
//  SISYPHE
//
//  Created by blank on 2024/10/17.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//
import CoreLocation
import class RxRelay.BehaviorRelay
import typealias SiSYPHEBase.FunctionParam
import UIKit

/// 类型
public enum SIGoodsDetailCellEnum: Int, CaseIterable, SICardModelProtocol {
    case header = 40001
    case price = 40002
    case promise = 40003 /// 服务保障
    case title = 40004
    case rank = 40005
    case info = 40006 /// sku 作者 出版社等
    case store = 40007 /// 附近门店占位，info固定=null，返回card表示要展示该模块信息
    case bnanner = 40008 /// 广告
    case web = 40009 /// 商品长图、商品描述与目录
    case recommend = 40010 /// 相关推荐，info固定=null，返回card表示要展示该模块信息
    case classification = 40011 /// 本书所属分类，info固定=null，返回card表示要展示该模块信息
    
    public var modelClass: SICardInfoModel.Type {
        switch self {
        case .header:
            return SIGoodsDetailHeaderModel.self
        case .price:
            return SIGoodsDetailPriceModel.self
        case .promise:
            return SIGoodsDetailPromiseModel.self
        case .title:
            return SIGoodsDetailTitleModel.self
        case .rank:
            return SIGoodsDetailRankModel.self
        case .info:
            return SIGoodsDetailInfoModel.self
        case .store:
            return SICardBaseModel.self
        case .bnanner:
            return SIGoodsDetailBannerModel.self
        case .web:
            return SIGoodsDetailWebModel.self
        case .classification:
            return SIGoodsDetailCategoryTreeModel.self
        default:
            return SICardBaseModel.self
        }
    }
    
    var cellClass: SIGoodsDetailBaseCell.Type {
        switch self {
        case .header:
            return SIGoodsDetailHeaderCell.self
        case .price:
            return SIGoodsDetailPriceCell.self
        case .promise:
            return SIGoodsDetailOtherCell.self
        case .title:
            return SIGoodsDetailInfoCell.self
        case .rank:
            return SIGoodsDetailRankCell.self
        case .info:
            return SIGoodsDetailSkuCell.self
        case .store:
            return SIGoodsDetailLocationCell.self
        case .bnanner:
            return SIGoodsDetailBannerCell.self
        case .web:
            return SIGoodsDetailWebCell.self
        case .recommend:
            return SIGoodsDetailRecommendCell.self
        case .classification:
            return SIGoodsDetailClassCell.self
        }
    }
    
    func getCellHeight(_ data: Any?)->CGFloat {
        switch self {
        case .header:
            return UITableView.automaticDimension
        case .price:
            return UITableView.automaticDimension
        case .promise:
            return SIGoodsDetailOtherCell.cellHeight()
        case .title:
            return UITableView.automaticDimension
        case .rank:
            return SIGoodsDetailRankCell.cellHeight()
        case .info:
            return UITableView.automaticDimension
        case .store:
            return UITableView.automaticDimension
        case .bnanner:
            return SIGoodsDetailBannerCell.cellHeight()
        case .web:
            return UITableView.automaticDimension
        case .recommend:
            return SIGoodsDetailRecommendCell.cellHeight(data as? Int ?? 1)
        case .classification:
            return SIGoodsDetailClassCell.cellHeight(data as? Int ?? 1)
        }
    }
}

class SIGoodsDetailViewModel: QViewModel {
    var goodsModel: SIGoodsDetailModel?
    
    var spuCode: String = ""
    
    /// 从门店里面进入商品详情需要传
    var stationCode: String = ""
    
    var skuCode: String = ""
    
    /// 商品名称
    var goodsName: String = ""
    
    /// 作者
    var author: String = ""
    
    /// 出版社
    var press: String = ""
    
    /// 封面图
    var appImageUrl: String = ""
    
    /// 价格
    var salePrice: Double = 0.00
    
    /// 最小价格
    var minSalePrice: Double = 0.00
    /// 最大价格
    var maxSalePrice: Double = 0.00
    
    /// 推荐语
    var recommendText: String = ""
    
    /// 周边是否有库存
    let goodsNearStoreRelay = BehaviorRelay<[LifeNearStoreModel]>(value: [])
    /// 商品相关推荐
    let spuRelatedRecommendVariable: BehaviorRelay = BehaviorRelay<[SimilarBook]>(value: [])
    /// 商品详情页-发现-所属分类区域
    let categoryRelay = BehaviorRelay<[LifeModel]>(value: [LifeModel]())
    /// 收藏、取消收藏回调
    let collectRelay = BehaviorRelay<Bool>(value: false)
    /// 请求门店库存
    let requestStoreInventoryRelay = BehaviorRelay<Any?>(value: nil)
    /// 领券
    let getCouponRelay = BehaviorRelay<Any?>(value: nil)
    /// 已失效
    let invalidRelay = BehaviorRelay<Bool>(value: false)
    
    var latitude: CLLocationDegrees?
    var longitude: CLLocationDegrees?
    
    func getInfoData() {
        self.latitude = nil
        self.longitude = nil
        QNetworking.request(SIGoodsDetailApi.info(params: ["spuCode": spuCode, "skuCode": skuCode, "stationCode": stationCode]).mapi) { response in
            self.invalidRelay.accept(response.code == .goodsInvalid ? true : false)
            if response.code == .success {
                if let responseModel = SIConversionTool<SIGoodsDetailModel>().parseDic(response.data as? [String: Any]) {
                    self.goodsModel = responseModel
                    if let model = responseModel.cardList.filter({ $0.cardID == .header }).first?.info as? SIGoodsDetailHeaderModel {
                        self.appImageUrl = model.appImageUrl
                    }
                    if let model = responseModel.cardList.filter({ $0.cardID == .title }).first?.info as? SIGoodsDetailTitleModel {
                        self.goodsName = model.title
                        self.recommendText = model.recommendText
                    }
                    if let model = responseModel.cardList.filter({ $0.cardID == .price }).first?.info as? SIGoodsDetailPriceModel {
                        self.salePrice = Double(model.productPrice.minSalePrice) ?? 0.00
                        self.minSalePrice = Double(model.productPrice.minSalePrice) ?? 0.00
                        self.maxSalePrice = Double(model.productPrice.maxSalePrice) ?? 0.00
                        self.queryLabelList()
                    }
                    if let model = responseModel.cardList.filter({ $0.cardID == .info }).first?.info as? SIGoodsDetailInfoModel {
                        let authorNameArray = model.authorList.map({ $0.name })
                        self.author = authorNameArray.joined(separator: "，")
                        self.press = model.pressInfo.name
                        self.skuCode = model.skuInfo.checkedSkuCode
                    }
                    self.resultObject.onNext(.refresh(responseModel))
                    if responseModel.cardList.filter({ $0.cardID == .recommend }).first != nil {
                        // 推荐
                        self.getSpuRelatedRecommendNet()
                    }
                    if let model = responseModel.cardList.filter({ $0.cardID == .classification }).first?.info as? SIGoodsDetailCategoryTreeModel {
                        // 分类
                        self.queryBelongToCategory(categoryCode: model.frontCategoryTree.last?.categoryCode ?? "")
                    }
                    if responseModel.cardList.filter({ $0.cardID == .store }).first != nil {
                        // 门店库存
                        self.requestStoreInventoryRelay.accept(nil)
                    }
                }
            } else if response.code == .netLost {
                self.goodsModel = nil
                self.toastStateObject.onNext((response.message ?? "请求商品详情失败", .failure))
                self.resultObject.onNext(.lost)
            } else {
                self.goodsModel = nil
                self.toastStateObject.onNext((response.message ?? "请求商品详情失败", .failure))
                self.resultObject.onNext(.failed)
            }
        }
    }
    
    /// 获取周边是否有库存
    /// - Parameters:
    ///   - skuCode: skuCode
    func queryNearStore(skuCode: String, latitude: CLLocationDegrees, longitude: CLLocationDegrees) {
        if self.latitude == latitude && self.longitude == longitude {
            return
        }
        self.latitude = latitude
        self.longitude = longitude
        let parameters: [String: Any] = ["skuCode": skuCode,
                                         "glatitude": latitude,
                                         "glongitude": longitude]
        QNetworking.request(BookDetailApi.nearStation(parameters: parameters).mapi) { response in
            if response.code == .success {
                if let storeModels = response.transform(type: LifeNearStoreModel.self, data: response.data as? [Any]) {
                    self.goodsNearStoreRelay.accept(storeModels)
                }
            } else {
                self.toastStateObject.onNext((response.message ?? "获取周边是否有库存失败", .failure))
            }
        }
    }
    
    /// 相关推荐
    private func getSpuRelatedRecommendNet() {
        QNetworking.request(.api(SimilarBookAPI.find(spuCode: spuCode)), responseHandler: { response in
            if response.code == .success {
                if let books = SIConversionTool<SimilarBook>().parseArray(response.data as? [Any]) {
                    self.spuRelatedRecommendVariable.accept(books)
                }
            } else {
                self.toastStateObject.onNext((response.message ?? "获取推荐商品失败", .failure))
            }
        })
    }
    
    /// 所属分类
    /// - Parameter categoryCode: 分类
    private func queryBelongToCategory(categoryCode: String) {
        let parameters: [String: Any] = [
            "pageNum": 1,
            "pageSize": 21,
            "frontCategoryCode": [categoryCode],
        ]
        QNetworking.request(SIGoodsDetailApi.belongToCategory(params: parameters).mapi) { response in
            if response.code == .success {
                if let dataList = response.transform(type: LifeModel.self, data: response.data?["records"] as? [Any]) {
                    self.categoryRelay.accept(dataList)
                }
            } else {
                self.toastStateObject.onNext((response.message ?? "获取所属分类区域失败", .failure))
            }
        }
    }
    
    // 商品取消收藏
    func fetchBookCancelCollect(_ productId: String?) {
        guard productId != nil else {
            return
        }
        QNetworking.request(BookDetailApi.bookCancelCollect(params: ["spuCode": productId!]).mapi) { response in
            if response.code == .success {
                self.goodsModel?.bottomInfo.collected = false
                self.collectRelay.accept(false)
            } else {
                self.goodsModel?.bottomInfo.collected = true
                self.collectRelay.accept(true)
                self.toastStateObject.onNext((response.message ?? "商品取消收藏失败", .failure))
            }
        }
    }
    
    // 商品收藏
    func fetchBookCollect(_ productId: String?) {
        guard productId != nil else { return }
        QNetworking.request(BookDetailApi.bookCollect(params: ["spuCode": productId!]).mapi) { response in
            if response.code == .success {
                self.goodsModel?.bottomInfo.collected = true
                self.collectRelay.accept(true)
                // 增加活动榜单pv数据
                self.uploadRankingListPv(type: 2, spuCode: productId!, orderCode: "")
            } else {
                self.goodsModel?.bottomInfo.collected = false
                self.collectRelay.accept(false)
                self.toastStateObject.onNext((response.message ?? "商品收藏失败", .failure))
            }
        }
    }
    
    /// 订阅
    /// - Parameters:
    ///   - spuCode: spuCode
    ///   - skuCode: skuCode
    func fetchRemindToggle(spuCode: String?, skuCode: String?) {
        guard let spuCode = spuCode, let skuCode = skuCode else { return }
        QNetworking.request(BookDetailApi.remindToggle(params: ["spuCode": spuCode, "skuCode": skuCode]).mapi) { response in
            if response.code == .success {
                guard let isRemind = response.data as? Bool else { return }
                if isRemind {
                    self.toastStateObject.onNext(("已订阅到货提醒", .success))
                } else {
                    self.toastStateObject.onNext(("已取消订阅到货提醒", .success))
                }
            }
        }
    }
    
    /// 预售订阅/取消订阅
    /// - Parameter preSalesId: 预售ID
    /// - Parameter isRemind: true 取消订阅 false订阅
    /// - Parameter preSalesEndBlock: 预售活动结束
    func preSalesRemind(isRemind: Bool, spuCode: String?, successBlock: ((Bool) -> Void)?, preSalesEndBlock: ((Bool) -> Void)? = nil) {
        guard let spuCode = spuCode, !spuCode.isEmpty else { return }
        QNetworking.request(BookDetailApi.presaleRemind(parameters: ["spuCode": spuCode]).mapi) { response in
            if response.code == .success {
                if let status = response.data as? Bool {
                    successBlock?(status)
                    self.toastStateObject.onNext((isRemind ? "已取消订阅" : "订阅消息成功", .success))
                }
            } else if response.code == .preSalesSalesEnd ||
                        response.code == .preSalesSubscribeFailure {
                preSalesEndBlock?(true)
                self.toastStateObject.onNext((response.message ?? "", .failure))
            } else {
                self.toastStateObject.onNext((response.message ?? (isRemind ? "已取消订阅失败" : "订阅消息失败"), .failure))
            }
        }
    }
    
    /// 领券
    func getCoupon(_ model: SIGoodsDetailLableModel) {
        QNetworking.request(BookDetailApi.receiveActivitycoupon(parameters: ["activityCode": [model.code]]).mapi) { [weak self] response in
            guard let self = self else { return }
            if response.code == .success {
                model.receive = true
                self.getCouponRelay.accept((model, "领券成功，快去下单吧"))
            } else {
                self.toastStateObject.onNext(("领取优惠券失败", .failure))
            }
        }
    }
    
    /// 登录之后刷新
    func loginSucessDataRefresh() {
        QNetworking.request(SIGoodsDetailApi.loginSucessDataRefresh(params: ["spuCode": self.spuCode]).mapi) { [weak self] response in
            guard let self = self else { return }
            if response.code == .success {
                if let responseModel = SIConversionTool<SIGoodsDetailRefreshModel>().parseDic(response.data as? [String: Any]), let goodsModel = goodsModel {
                    if let model = goodsModel.cardList.filter({ $0.cardID == .price }).first?.info as? SIGoodsDetailPriceModel {
                        _ = zip(model.labelList, responseModel.marketingLabelList)
                            .map {
                                if $0.code == $1.code {
                                    $0.receive = $1.receive
                                }
                            }
                    }
                    if let model = goodsModel.cardList.filter({ $0.cardID == .info }).first?.info as? SIGoodsDetailInfoModel {
                        model.giftProductInfo = responseModel.giftProductInfo
                        self.resultObject.onNext(.refresh(SIGoodsDetailCellEnum.info))
                    }
                    goodsModel.bottomInfo.collected = responseModel.userBehaviorInfo.collected
                    //                    SUBSCRIBE_PRESALE = 预售未开始&用户未订阅预售 SUBSCRIBED_PRESALE = 预售未开始&用户已订阅预售
                    if responseModel.userBehaviorInfo.presaleSubscribed, let index = goodsModel.bottomInfo.buttonList.firstIndex(of: .SUBSCRIBE_PRESALE) {
                        goodsModel.bottomInfo.buttonList[index] = .SUBSCRIBED_PRESALE
                    } else if responseModel.userBehaviorInfo.presaleSubscribed == false, let index = goodsModel.bottomInfo.buttonList.firstIndex(of: .SUBSCRIBED_PRESALE) {
                        goodsModel.bottomInfo.buttonList[index] = .SUBSCRIBE_PRESALE
                    }
                    self.resultObject.onNext(.refresh(goodsModel))
                }
            } else {
                self.toastStateObject.onNext((response.message ?? "刷新商品详情失败", .failure))
                self.resultObject.onNext(.failed)
            }
        }
    }
    
    /// 获取营销标签
    func queryLabelList() {
        QNetworking.request(SIGoodsDetailApi.labelList(params: ["spuCode": self.spuCode]).mapi) { [weak self] response in
            guard let self = self else { return }
            if response.code == .success {
                if let responseModel = SIConversionTool<SIGoodsDetailActivityModel>().parseDic(response.data as? [String: Any]) {
                    if let model = self.goodsModel?.cardList.filter({ $0.cardID == .price }).first?.info as? SIGoodsDetailPriceModel {
                        model.labelList.append(contentsOf: responseModel.labelList)
                        self.resultObject.onNext(.refresh(SIGoodsDetailCellEnum.price))
                    }
                    if let model = self.goodsModel?.cardList.filter({ $0.cardID == .info }).first?.info as? SIGoodsDetailInfoModel {
                        model.giftProductInfo = responseModel.giftProductInfo
                        self.resultObject.onNext(.refresh(SIGoodsDetailCellEnum.info))
                    }
                }
            } else {
                self.resultObject.onNext(.failed)
            }
        }
    }
    
    /// 处理主商品和赠品数据 转换为加购所需模型
    /// - Parameters:
    ///   - mainProduct: 主商品信息
    ///   - giftModels: 赠品信息
    ///   - giftProductInfo: 接口返回的券活动信息
    /// - Returns: 购所需模型
    func handleMainProductAndGift(_ mainProduct: SIGoodsDetailInfoModel, _ giftModels: [CartAddModel]) ->CartAddModel? {
        guard let giftProductInfo = mainProduct.giftProductInfo else { return nil }
        let model = CartAddModel()
        model.quantity = "\(giftProductInfo.mainProductMinQuantity)"
        model.spuCode = self.spuCode
        model.skuCode = self.skuCode
        
        var giftArray: [CartAddGiftListInfoModel] = []
        giftModels.forEach { model in
            let giftInfoModel = CartAddGiftListInfoModel()
            giftInfoModel.quantity = model.quantity
            giftInfoModel.skuCode = model.skuCode
            giftArray.append(giftInfoModel)
        }
        
        let giftModel = CartAddGiftModel()
        giftModel.activityCode = giftProductInfo.activityCode
        giftModel.giftProductInfoList = giftArray
        
        model.giftInfo = giftModel
        return model
    }
}
