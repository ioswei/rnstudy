//
//  SIHomeViewModel.swift
//  SISYPHE
//
//  Created by blank on 2024/4/28.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//
import Differentiator
import SiSYPHEUIKit
import SiSYPHEUrlRoutes
import UIKit

import class RxRelay.BehaviorRelay
import class RxSwift.Observable
import class SiSYPHEBase.BaseCell

public enum SIHomeRowType: Int, Codable, CaseIterable {
    case banner = 10001
    case kingkong = 10002
    case blockbuster = 10003 // 1重磅发售
    case large = 10004 // 大卡片广告图
    case short = 10005 // 一行图书集合
    case sapceBanner = 10006 // 小广告
    case newArrivalBook = 10007 // 新书
    case category = 10008 // 分类+两行图书集合
    case recommend = 10009 // 畅销推荐
    case twoLinesOfBooks = 10010 // 两行图书
    case header = 1 // 头部
    case blockHeader = 2 // 重磅发售 头部
    case smallHeder = 3 // 小标题头部
    case interval = 4 // 分割线
    case none = -1 // 其他

    var modelClass: CardModel.Type {
        switch self {
        case .banner:
            return SIHomeBannerModel.self
        case .kingkong:
            return SIHomeKingKongModel.self
        case .blockbuster:
            return SIHomeHeavyModel.self
        case .large:
            return SIHomeSpecialLargeModel.self
        case .short:
            return SIHomeSpecialShortModel.self
        case .newArrivalBook:
            return SIHomeSelectedBooksModel.self
        case .category:
            return SIHomeCategoryModel.self
        case .recommend:
            return SIHomeRecommendModel.self
        case .sapceBanner:
            return SIHomeBannerModel.self
        case .header, .smallHeder:
            return SIHomeHeaderModel.self
        case .blockHeader:
            return SIHomeHeaderModel.self
        case .twoLinesOfBooks:
            return SIHomeSpecialShortModel.self
        default:
            return CardBaseModel.self
        }
    }

    var cellClass: UITableViewCell.Type {
        switch self {
        case .banner:
            return SIHomeTopBannerCell.self
        case .kingkong:
            return SIHomeKingKongCell.self
        case .blockbuster:
            return BlockbusterCell.self
        case .large:
            return SIHomeSpaceBannerCell.self
        case .short:
            return SIHomeBooksSingleCell.self
        case .newArrivalBook:
            return SIHomeKeyNewBooksCell.self
        case .category:
            return SIHomeBooksCell.self
        case .recommend:
            return SIHomeBestsellingCell.self
        case .sapceBanner:
            return SIHomeBannerCell.self
        case .header:
            return SIHomeHeaderCell.self
        case .blockHeader:
            return SIHomeBlockHeaderCell.self
        case .smallHeder:
            return SIHomeHeaderSmallCell.self
        case .twoLinesOfBooks:
            return SIHomeTwoLinesOfBooksCell.self
        default:
            return SIHomeBaseCell.self
        }
    }

    var cellHeight: CGFloat {
        switch self {
        case .banner:
            return SIHomeTopBannerCell.cellHeight
        case .kingkong:
            return SIHomeKingKongCell.cellHeight()
        case .blockbuster:
            return UITableView.automaticDimension
        case .large:
            return SIHomeSpaceBannerCell.cellHeight()
        case .short:
            return SIHomeBooksSingleCell.cellHeight()
        case .newArrivalBook:
            return SIHomeKeyNewBooksCell.cellHeight()
        case .category:
            return SIHomeBooksCell.cellHeight()
        case .recommend:
            return SIHomeBestsellingCell.cellHeight()
        case .sapceBanner:
            return SIHomeBannerCell.cellHeight()
        case .header:
            return SIHomeHeaderCell.headerHeight
        case .blockHeader:
            return SIHomeBlockHeaderCell.headerBlockHeight
        case .smallHeder:
            return SIHomeHeaderSmallCell.headerHeight
        case .interval:
            return SpacingMacro.spacing_l
        case .twoLinesOfBooks:
            return SIHomeTwoLinesOfBooksCell.cellHeight()
        default:
            return CGFloat.leastNonzeroMagnitude
        }
    }
}

class SIHomeViewModel: QViewModel {
    private var sectionArray = [SITransform]()
    /// 预加载大接口
    var sectionArrayRelay = BehaviorRelay<[SITransform]>(value: [SITransform]())

    /// 书单集合刷新 IndexPath（需要刷新的indexPath, 书本数组，是否为数据重置）
    var reloadRowRelay = BehaviorRelay<(IndexPath?, [SIHomeBookModel]?, Bool)>(
        value: (nil, nil, false))

    ///  重磅书本数据
    var blockbusterList = [SIHomeHeavyGoodsModel]()

    /// 书单当前页码
    private var articleListPageNum: Int = 1

    /// 重磅发售 瓦片区
    var blockBusterTilesRelay = BehaviorRelay<[SIHomeBlockTiles]>(value: [SIHomeBlockTiles]())

    /// 阅历是否显示红点
    var calendarRedPiontRelay = BehaviorRelay<Bool>(value: false)

    /// 骨架屏
    var skeletonRelay = BehaviorRelay<QResp>(value: .success)

    /// 是否可以曝光 S级广告
    var canBuryPointRelay = BehaviorRelay<Bool>(value: false)

    /// 加载全部数据
    func loadAllData() {
        loadData().subscribe(onNext: {
            [weak self]
            response in
            guard let self = self else { return }
            if response.code != .success {
                if response.code == .netLost {
                    self.resultObject.onNext(.lost)
                } else {
                    self.resultObject.onNext(.failed)
                }
            } else {
                self.resultObject.onNext(.refresh(nil))
            }
            self.refreshStatus.accept(.endHeaderRefresh)
        }).disposed(by: rx.disposeBag)
    }

    @discardableResult
    /// 预加载数据
    private func loadData() -> Observable<QModel> {
        return QNetworking.requestObserable(SIHomeApi.home.mapi) { response in
            if response.code == .success {
                self.decodeSectionArray(response.data as? [Any]) {
                    /// 缓存
                    //                QData.cache.set(response.data, forKey: QKeys.homeSectionArray.rawValue)
                    UserDefaults.standard.set(response.data, forKey: QKeys.homeSectionArray.rawValue)
                    UserDefaults.standard.synchronize()
                    self.skeletonRelay.accept(.success)
                }
            } else {
                self.resultObject.onNext(.toast(response.message ?? "获取数据失败"))
                self.skeletonRelay.accept(response.code)
            }
        }
    }

    func decodeSectionArray(_ datas: [Any]?, _ responseBlock: (() -> Void)? = nil) {
        if let responseList = SIConversionTool<SITransform>().parseArray(datas) {
            var array = [SITransform]()
            // 是否插入间隔
            var isInsert = false
            for model in responseList {
                /// 列表数据
                var headerModel: SITransform?
                if let title = model.info?.title {
                    if !title.isEmpty {
                        if let cardType = model.info?.cardType, cardType == .CATEGORY_SELL_WELL {
                            // 畅销分类
                            headerModel = SITransform(cardID: .smallHeder)
                            let infoModel = SIHomeHeaderModel(title: title)
                            headerModel?.info = infoModel
                        } else {
                            // 重磅发售
                            headerModel = SITransform(
                                cardID: model.cardID == .blockbuster ? .blockHeader : .header)
                            let infoModel = SIHomeHeaderModel(title: title)
                            infoModel.sectionType = model.cardID
                            // 重磅发售 header
                            if model.cardID == .blockbuster {
                                infoModel.hasMore = true
                            }
                            headerModel?.info = infoModel
                            var filterArray: [SITransform] = []
                            if let cardType = model.info?.cardType {
                                // 避免重复插入标签
                                infoModel.cardType = cardType
                                infoModel.hasMore = cardType.isExquisite || cardType.isSoonUp || cardType.isSellWell || cardType.isHightPopularity || cardType.isExclusive
                                if cardType.isHightPopularity {
                                    // 超高人气
                                    filterArray = array.filter {
                                        $0.info?.cardType?.isHightPopularity ?? false
                                    }
                                } else if cardType.isExclusive {
                                    // 独家专享
                                    filterArray = array.filter {
                                        $0.info?.cardType?.isExclusive ?? false
                                    }
                                } else if cardType.isExquisite {
                                    // 精选新书
                                    filterArray = array.filter {
                                        $0.info?.cardType?.isExquisite ?? false
                                    }
                                } else if cardType.isSellWell {
                                    // 畅销
                                    filterArray = array.filter {
                                        $0.info?.cardType?.isSellWell ?? false
                                    }
                                } else if cardType.isSoonUp {
                                    // 即将上架
                                    filterArray = array.filter {
                                        $0.info?.cardType?.isSoonUp ?? false
                                    }
                                } else if cardType == .RELEASE_CALENDAR_BANNER {
                                    // 重磅banner
                                    filterArray = array.filter {
                                        $0.cardID == .blockHeader
                                    }
                                }
                            }
                            if filterArray.count > 0 {
                                headerModel = nil
                            }
                        }
                    }
                }

                if let info = model.info {
                    // 标题要确定 数据有效才会插入
                    if headerModel != nil && info.isEffective {
                        array.append(headerModel ?? SITransform(cardID: .header))
                    }
                    // 数据有效
                    if info.isEffective {
                        if isInsert {
                            // 精选新书 畅销 即将上架 大卡片没数据 插入间隔
                            let intervalModel = SITransform(cardID: .interval)
                            let infoModel = SIHomeHeaderModel(title: "")
                            infoModel.isEffective = true
                            intervalModel.info = infoModel
                            array.append(intervalModel)
                            isInsert = false
                        }
                        array.append(model)
                    } else {
                        if let cardType = model.info?.cardType {
                            if cardType == .EXQUISITE_BIG_CARD || cardType == .SELL_WELL_RECOMMEND
                                || cardType == .SOON_UP_BIG_CARD
                            {
                                // 精选新书 畅销 即将上架 大卡片没数据 插入间隔
                                isInsert = true
                            }
                        }
                    }
                }
            }
            sectionArray = array
            sectionArrayRelay.accept(sectionArray)
            responseBlock?()
        }
    }

    /// 缓存大接口结构列表
    /// - Parameter arrary: 结构列表
    //    func cacheSectionArrayData(_ arrary: [Any]) {
    //        do {
    //            let jsonData = try JSONEncoder().encode(arrary)
    //            QData.cache.set(data: jsonData, forKey: QKeys.homeSectionArray.rawValue)
    //        } catch {
    //            debugPrint("Error encoding/decoding JSON: \(error)")
    //        }
    //    }

    /// 获取大接口缓存
    func fetchSectionArrayCache() {
        if let dataArray = UserDefaults.standard.object(forKey: QKeys.homeSectionArray.rawValue)
            as AnyObject?
        {
            decodeSectionArray(dataArray as? [Any])
        }
    }

    /// 获取书本信息
    /// - Parameters:
    ///   - isReset: 是否重置
    ///   - sectionModel: section信息
    ///   - categoryCode: 选择的code
    ///   - indexPath: 显示索引
    func fetchNextPageBooks(
        _ isReset: Bool = false, sectionModel: SITransform, categoryCode: String?, indexPath: IndexPath)
    {
        var requestParams: [String: Any] = [:]
        requestParams["cardType"] = "\(sectionModel.info?.cardType ?? .EXQUISITE_SMALL_CARD)"
        requestParams["pageSize"] = 10
        if let categoryCode = categoryCode {
            requestParams["cardTypeId"] = categoryCode
        }
        var path = ""
        guard let info = sectionModel.info else { return }
        if let value = info as? SIHomeSpecialShortModel {
            // 超高人气&独家专享小卡片
            requestParams["pageNum"] = value.pageNumber
            path = "10005"
        } else if let value = info as? SIHomeCategoryModel {
            // 即将上架&精选新书小卡片、分类畅销
            requestParams["pageNum"] = value.pageNumber
            path = "10008/1"
        } else if let _ = info as? SIHomeRecommendModel {
            // 畅销推荐
            requestParams["pageNum"] = 1
            path = "10009"
        }
        if isReset {
            requestParams["pageNum"] = 1
        }
        QNetworking.request(SIHomeApi.cardId(params: requestParams, path: path).mapi) { response in
            if response.code == .success {
                if let responseList = SIConversionTool<SIResponseList<SIHomeBookModel>>().parseDic(
                    response.data as? [String: Any]), let list = responseList.list
                {
                    if let value = info as? SIHomeSpecialShortModel {
                        // 超高人气&独家专享小卡片
                        if isReset {
                            value.specialShortEntityList = list
                            value.collectionViewOffsets = .zero
                            value.layoutOffsets = .zero
                        } else {
                            value.specialShortEntityList.append(contentsOf: list)
                        }
                        self.reloadRowRelay.accept((indexPath, value.specialShortEntityList, isReset))
                        value.pageNumber = value.pageNumber + 1
                    } else if let value = info as? SIHomeCategoryModel {
                        // 即将上架&精选新书小卡片、分类畅销
                        if isReset {
                            value.categoryFirstPageList = list
                            value.collectionViewOffsets = .zero
                            value.layoutOffsets = .zero
                        } else {
                            value.categoryFirstPageList.append(contentsOf: list)
                        }
                        value.pageNumber = value.pageNumber + 1
                        self.reloadRowRelay.accept((indexPath, value.categoryFirstPageList, isReset))
                    } else if let value = info as? SIHomeRecommendModel {
                        // 畅销推荐
                        value.collectionViewOffsets = .zero
                        value.recommendFirstPageList = list
                        self.reloadRowRelay.accept((indexPath, value.recommendFirstPageList, isReset))
                    }
                }
            } else {
                self.resultObject.onNext(.toast(response.message ?? "获取数据失败"))
            }
        }
    }

    /// 首页重磅发售贴片
    func fetchHeavySellingPatch() {
        QNetworking.request(SIHomeApi.heavyPatch.mapi) { response in
            if let jsonDic = response.data as? [[String: Any]], response.code == .success {
                if let responseList = SIConversionTool<SIHomeBlockTiles>().parseArray(jsonDic) {
                    self.blockBusterTilesRelay.accept(responseList)
                }
            }
        }
    }

    /// 获取是否显示阅历红点
    func fetchCalendarRedPoint() {
        QNetworking.request(SIHomeApi.calendarRed.mapi) { response in
            if let flag = response.data as? Bool, response.code == .success {
                self.calendarRedPiontRelay.accept(flag)
            }
        }
    }
}
