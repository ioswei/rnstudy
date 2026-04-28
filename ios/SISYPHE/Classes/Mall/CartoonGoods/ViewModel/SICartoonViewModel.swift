//
//  SICartoonViewModel.swift
//  SISYPHE
//
//  Created by blank on 2024/5/30.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//
import class RxRelay.BehaviorRelay
import class RxSwift.Observable
import UIKit

/// 类型
public enum CartoonCellEnum: Int, CaseIterable, SICardModelProtocol {
    case search = 0
    case enums = 30001
    case banner = 30002
    case ip = 30003
    case activity = 30004

    public var modelClass: SICardInfoModel.Type {
        switch self {
        case .enums:
            return SICartoonCategoryListModel.self
        case .banner:
            return SICartoonBannerListModel.self
        case .ip:
            return SICartoonIPListModel.self
        case .activity:
            return SICartoonActivityFloorListModel.self
        default:
            break
        }
        return SICardBaseModel.self
    }

    var cellClass: SICGBaseCollectionCell.Type {
        switch self {
        case .search:
            return SICGSearchCCell.self
        case .enums:
            return SICGEnumListCCell.self
        case .banner:
            return SICGTopBannerCCell.self
        case .ip:
            return SICGIPBannerCCell.self
        case .activity:
            return SICartoonActivityBanerCell.self
        }
    }

    var cellSize: CGSize {
        switch self {
        case .search:
            return SICGSearchCCell.cellSize()
        case .enums:
            return SICGEnumListCCell.cellSize()
        case .banner:
            return SICGTopBannerCCell.cellSize()
        case .ip:
            return SICGIPBannerCCell.cellSize()
        case .activity:
            return SICartoonActivityBanerCell.cellSize()
        }
    }

    public var cellHeight: CGFloat {
        return CGFloat.leastNonzeroMagnitude
    }
}


class SICartoonViewModel: QViewModel {
    /// 瀑布流页面
    var goodsFeedsPage = 1

    /// 瀑布流数据
    var feedsList: [SICartoonRecordsModel] = [SICartoonRecordsModel]()

    /// 骨架屏
    var skeletonRelay = BehaviorRelay<QResp>(value: .none)

    var dataModel: SICartoonGoodsModel = SICartoonGoodsModel()
    
    /// 是否有下一页
    var hasNextPage = BehaviorRelay<Bool>(value: false)
    
    var ipCount: Int = 0

    func loadAll() {
        let zipOb = Observable.zip(
            fetchHome(),
            fetchGoodsFeeds(true)).share(replay: 1)

        zipOb.subscribe(onNext: { [weak self]
            a, b in
                guard let self = self else { return }
                if a.code != .success && b.code != .success {
                    if a.code == .netLost && b.code == .netLost {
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
    /// 获取数据
    /// - Parameter isReset: 是否重置
    /// - Returns: 返回信号量
    func fetchHome() -> Observable<QModel> {
        return QNetworking.requestObserable(SICartoonApi.animeHome.mapi) { response in
            if response.code == .success {
                if let responseModel = SIConversionTool<SICartoonGoodsModel>().parseDic(response.data as? [String: Any]) {
                    if let model = responseModel.cardList.filter({ $0.cardID ?? .none == .ip }).first, let ipModel = model.info as? SICartoonIPListModel {
                        self.ipCount = ipModel.ipFloorList.count
                    }
                    responseModel.cardList = responseModel.cardList.filter({
                        if  let info = $0.info {
                            return info.isEffective
                        }
                        return false
                    })
                    self.dataModel = responseModel
                }
            }
            self.skeletonRelay.accept(response.code)
        }
    }

    @discardableResult
    /// 获取底部瀑布流
    /// - Parameter isReset: 是否重置
    /// - Returns: 返回信号量
    func fetchGoodsFeeds(_ isReset: Bool = false) -> Observable<QModel> {
        if isReset {
            goodsFeedsPage = 1
        }
        let parameters: [String: Any] = [
            "pageNum": goodsFeedsPage,
        ]
        return QNetworking.requestObserable(SICartoonApi.goodsFeeds(params: parameters).mapi) { response in
            if response.code == .success {
                if let responseList = SIConversionTool<SIResponseList<SICartoonRecordsModel>>().parseDic(response.data as? [String: Any]), let list = responseList.list {
                    if isReset {
                        self.feedsList = list
                    } else {
                        self.feedsList.append(contentsOf: list)
                    }
                    self.hasNextPage.accept(response.hasNextPage)
                    self.goodsFeedsPage = self.goodsFeedsPage + 1
                    self.resultObject.onNext(.refresh(nil))
                    self.refreshStatus.accept(responseList.hasNextPage ? .endFooterRefresh : .noMoreData)
                }
            } else {
                self.refreshStatus.accept(.endFooterRefresh)
                self.resultObject.onNext(.toast(response.message ?? "获取数据失败"))
            }
        }
    }
}
