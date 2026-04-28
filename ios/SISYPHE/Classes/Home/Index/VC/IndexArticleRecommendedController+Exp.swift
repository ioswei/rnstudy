//
//  IndexArticleRecommendedController+Exp.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/5/24.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol SiSYPHEBase.BaseCellDelegate
import let SiSYPHEBase.QHeightTabbar
import let SiSYPHEBase.QHeightScreen
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QHeight
import SiSYPHEBase
import RxSwift
import SiSYPHEUrlRoutes
import Foundation
import RxDataSources
import UIKit
// import GrowingAutoTrackKit

enum RecommendSectionType: Int {
    case bannerFindStation = 0 // section 0 banner、找书、最近书店
    case todaySelection = 1 // section 1 今日精选
    case calendarBook = 2 // section 2 每日阅历书摘 聚焦模型中的日历数据
    case preSales = 3 // section 4 预售活动
    case goodsSelection = 4 // section 6 精选好物
    case selectionList = 5 // section 3 精选书单
    case mouthList = 6 // section 5 月度榜单
    case pastSelection = 7  // section 7 往日精选
}

extension IndexArticleRecommendedController: UITableViewDelegate, UITableViewDataSource {
    //MARK: - registerCell
    func tableViewRegisterCell() {
        self.tableView.register(cellWithClass: IndexEmptyCell.self)
        self.tableView.register(cellWithClass: IndexMoreBookCell.self)
        self.tableView.register(cellWithClass: IndexThemeCell.self)
        self.tableView.register(cellWithClass: IndexColumnCell.self)
        
        self.tableView.register(cellWithClass: BookListRecommdedCell.self)
        self.tableView.register(cellWithClass: ThemeRecommdedCell.self)
        self.tableView.register(cellWithClass: ColumnRecommdedCell.self)
        
        self.tableView.register(cellWithClass: IndexRankCell.self)
        self.tableView.register(cellWithClass: IndexBlockBusterCell.self)
        self.tableView.register(cellWithClass: IndexDateLineCell.self)
        self.tableView.register(cellWithClass: IndexNewCardCalendarCell.self)
        self.tableView.register(cellWithClass: IndexKingKongAreaCell.self)
        self.tableView.register(cellWithClass: BannerTopModuleCell.self)
        self.tableView.register(cellWithClass: IndexActivityCell.self)
        self.tableView.register(cellWithClass: IndexVideoCell.self)
        self.tableView.register(cellWithClass: IndexOtherTypeCell.self)
        self.tableView.register(cellWithClass: IndexVirtualStoreCell.self)
        self.tableView.register(cellWithClass: CalendarRecommendBookCell.self)
        self.tableView.register(cellWithClass: SelectionListCell.self)
        self.tableView.register(cellWithClass: PreSalesBannerCell.self)
        self.tableView.register(cellWithClass: RankListScrollCell.self)
        self.tableView.register(cellWithClass: GoodSelectionScrollCell.self)
        self.tableView.register(headerFooterViewClassWith: IndexRecommendHeaderView.self)
        self.tableView.register(headerFooterViewClassWith: IndexRecommendBygoneHeaderView.self)
    }
        
    //MARK: - UITableViewDelegate, UITableViewDataSource
    func numberOfSections(in tableView: UITableView) -> Int {
        return 8
    }
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        let type = RecommendSectionType(rawValue: section)
        switch type {
        case .bannerFindStation:
            return 5
        case .todaySelection:
            return self.viewModel.todaySelectionList.count
        case .pastSelection:
            return self.viewModel.pastSelectionList.count
        default:
            return 1
        }
    }
    
    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        let headerView = tableView.dequeueReusableHeaderFooterView(withClass: IndexRecommendHeaderView.self)
        headerView.moreButton.isHidden = true
        headerView.calendarButton.isHidden = true
        let type = RecommendSectionType(rawValue: section)
        switch type {
        case .todaySelection: // 今日精选
            headerView.titleLabel.text = "今日推荐"
            return headerView
        case .calendarBook: // 阅历书摘
            headerView.titleLabel.text = "阅历书摘"
            headerView.calendarButton.isHidden = true
            headerView.dayLabel.text = self.indexCalendarModel.dayStr
            headerView.mouthLabel.text = self.indexCalendarModel.monthStr
            headerView.dayLabel.isHidden = true
            headerView.mouthLabel.isHidden = true
            headerView.setupMoreButtonTitle(title: "更多", tintColor: .x999999)
            headerView.moreClickBlock = {
                routeToURL(URLPathMap.routeCherishCalendarVC)
            }
            return headerView
        case .selectionList: // 精选书单
            headerView.titleLabel.text = "精选书单"
            headerView.setupMoreButtonTitle(title: "更多", tintColor: .x999999)
            headerView.moreClickBlock = {
                let articleFullCategoryVC = ArticleBookListCategoryVC()
                QLink.link(articleFullCategoryVC)
            }
            return headerView
        case .preSales:
            headerView.titleLabel.text = "新品预售"
            headerView.setupMoreButtonTitle(title: "查看更多")
            headerView.moreClickBlock = {[weak self] in
                self?.tabBarController?.selectedIndex = 1
            }
            return headerView
        case .mouthList:
            return nil
        case .goodsSelection:
            headerView.titleLabel.text = "精选好物"
            headerView.setupMoreButtonTitle(title: "查看更多")
            
            headerView.moreClickBlock = {[weak self] in
                self?.tabBarController?.selectedIndex = 1
            }
            return headerView
        case .pastSelection:
            if !self.viewModel.pastSelectionList.isEmpty {
                let headerView = tableView.dequeueReusableHeaderFooterView(withClass: IndexRecommendBygoneHeaderView.self)
                return headerView
            }
            return nil
        default:
            return nil
        }
    }
    
    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        let type = RecommendSectionType(rawValue: section)
        switch type {
        case .bannerFindStation:
            return 0.01
        case .calendarBook:
            return IndexRecommendHeaderView.height - 10.fit
        case .todaySelection:
            if !self.viewModel.todaySelectionList.isEmpty {
                return IndexRecommendHeaderView.height - 10.fit
            }
        case .selectionList:
            if !self.viewModel.selectionListRelay.value.isEmpty {
                return IndexRecommendHeaderView.height - 5.fit
            }
        case .preSales:
            if !self.viewModel.preSalesListRelay.value.isEmpty {
                return IndexRecommendHeaderView.height - 16.fit
            }
        case .mouthList:
            return 0.01
        case .goodsSelection:
            if !self.viewModel.goodsSelectionListRelay.value.isEmpty {
                return IndexRecommendHeaderView.height - 6.fit
            }
        case .pastSelection:
            if !self.viewModel.pastSelectionList.isEmpty {
                return IndexRecommendBygoneHeaderView.height
            }
        case .none:
            return 0.01
        }
        return 0.01
    }
    
    func tableView(_ tableView: UITableView, viewForFooterInSection section: Int) -> UIView? {
        return nil
    }
    
    func tableView(_ tableView: UITableView, heightForFooterInSection section: Int) -> CGFloat {
        if section == 0 {
            return self.viewModel.indexCardBanners.isEmpty ? 4 : 2
        }else{
            return 0.01
        }
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        let type = RecommendSectionType(rawValue: indexPath.section)
        switch type {
        case .bannerFindStation:
            if indexPath.row == 0 {
                //v1.13.0 调整阅历高度
//                if IndexNewCardCalendarCell.cellHeight(ask: self.indexCalendarModel.ask ?? "") {
                    return UITableView.automaticDimension
//                }
//                //活动可用 且 配置了该位置
//                return (ReadMonthViewModel.instance.readMonthInfo.value.firstOperation != nil && ReadMonthViewModel.instance.readMonthInfo.value.indexOperationOpen == "1") ? (132.0 + 12.0 + 58.fit) : (132.0 + 12.0)
            } else if indexPath.row == 1 {
                return UITableView.automaticDimension
            } else if indexPath.row == 2 {
                return self.viewModel.indexCardBanners.isEmpty ? 0 : BannerTopModuleCell.height
            } else if indexPath.row == 3 {
                return 0.0
            } else if indexPath.row == 4 {
                return 0.0
            }
        case .selectionList:
            if !self.viewModel.selectionListRelay.value.isEmpty {
                return SelectionListCell.height
            }
        case .preSales:
            if !self.viewModel.preSalesListRelay.value.isEmpty {
                return PreSalesBannerCell.height
            }
        case .mouthList:
            return 0.0
        case .goodsSelection:
            if !self.viewModel.goodsSelectionListRelay.value.isEmpty {
                return GoodSelectionScrollCell.height
            }
        default:
            return UITableView.automaticDimension
        }
        return 0
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let type = RecommendSectionType(rawValue: indexPath.section)
        switch type {
        case .bannerFindStation:
            if indexPath.row == 0 {
                let cell = tableView.dequeueReusableCell(withClass: IndexNewCardCalendarCell.self)
                cell.model = self.indexCalendarModel
                return cell
            } else if indexPath.row == 1  {
                let model = self.viewModel.nearStationRelay.value
                let cell = tableView.dequeueReusableCell(withClass: IndexKingKongAreaCell.self)
//                cell.indexKingList = self.viewModel.indexKingList.value
//                cell.storeModel = model
//                cell.eventBlock = { [weak self] (type) in
//                    guard let self = self else { return }
//                    switch type {
//                    case .dayBook:
//                        let params = [
//                            "JumpToName": "首页",
//                            "JumpToCode": "跳转code"
//                        ]
////                        QTMobClick.event("HomePageDailyBook_Click", attributes: params)
////                        SensorsAnalyticsSDK.sharedInstance()?.track("HomePageDailyBook_Click", withProperties: ["click" : "每日荐书"])
////                        // 立即上报
////                        SensorsAnalyticsSDK.sharedInstance()?.flush()
//                        self.dailyBookView.query()
//                    case .newBook:
////                        let specialManagerVC = GoodsSpecialManagerVC()
////                        specialManagerVC.type = .latest
////                        self.navigationController?.pushViewController(specialManagerVC, animated: true)
//                        QLink.link(SSNewGoodsRootVC())
//                    case .rank:
//                        let rankVC = NewTotalRankListVC()
//                        self.navigationController?.pushViewController(rankVC, animated: true)
//                    case .theme:
//                        //主题找书
//                        let rankVC = NewIndexThemeVC()
//                        QLink.link(rankVC)
//                    case .category:
//                        let categoryVC = FullLoadCategoryVC()
//                        self.navigationController?.pushViewController(categoryVC, animated: true)
//                    case .exclusiveCustom:
//                        let exclusiveVC = ExclusiveVC()
//                        self.navigationController?.pushViewController(exclusiveVC, animated: true)
//                    case .nearStore:
//                        //MARK: - 门店找书-选择门店
//                        let json = QData.cache.string(forKey: QKeys.storeFindValue.rawValue)
//                        if let userChooseStoreInfoModel = StoreInfoModel.deserialize(from: json), LocationManager.instance.status.value != .unauthorized {
//                            let findVC = FindBookViewController()
//                            findVC.shopModel = userChooseStoreInfoModel
//                            findVC.useExchange = true
//                            QLink.link(findVC)
//                        } else {
//                            let bookVC = SSFBookSelectShopView()
//                            bookVC.linkPage = .takeSweep
//                            bookVC.show()
//                        }
//                    }
//                }
                return cell
            } else if indexPath.row == 2 { /// banner
                let banners = self.viewModel.indexCardBanners
                if  banners.count > 0 {
                    let cell = tableView.dequeueReusableCell(withClass: BannerTopModuleCell.self)
                    cell.model = banners
                    cell.didSelect = { [weak self] params in
                        if let index = params as? Int {
                            self?.skipBanner(at: banners[index], index: index)
                        }
                    }
                    return cell
                }else{
                    let cell = tableView.dequeueReusableCell(withClass: IndexEmptyCell.self)
                    return cell
                }
            }else if indexPath.row == 3{ /// find book
                let cell = tableView.dequeueReusableCell(withClass: IndexOtherTypeCell.self)
                return cell
            }else if indexPath.row == 5{ /// near station
                let model = self.viewModel.nearStationRelay.value
                if !model.isNull {
                    let cell = tableView.dequeueReusableCell(withClass: IndexVirtualStoreCell.self)
                    cell.model = model
                    return cell
                }else{
                    let cell = tableView.dequeueReusableCell(withClass: IndexEmptyCell.self)
                    return cell
                }
            }
        case .todaySelection,.pastSelection:
            var articeModel: ArticleListModel
            if type == .pastSelection {
                if indexPath.row >= self.viewModel.pastSelectionList.count {
                    let cell = tableView.dequeueReusableCell(withClass: IndexEmptyCell.self)
                    return cell
                }
                articeModel = self.viewModel.pastSelectionList[indexPath.row]
            }else{
                if indexPath.row >= self.viewModel.todaySelectionList.count {
                    let cell = tableView.dequeueReusableCell(withClass: IndexEmptyCell.self)
                    return cell
                }
                articeModel = self.viewModel.todaySelectionList[indexPath.row]
            }
            if  articeModel.type == 0 {
                let cell = tableView.dequeueReusableCell(withClass: IndexDateLineCell.self)
                cell.articleModel = articeModel
                return cell
            } else {
                switch articeModel.style {
                case .book:
                    ///  DETAIL("DETAIL", "主图样式"), LIST("LIST", "单封面"), HOME("HOME", "多种类型");
                    if articeModel.showImgTypeEnumV2 == .HOME {
                        let cell = tableView.dequeueReusableCell(withClass: BookListRecommdedCell.self)
                        cell.model = articeModel
                        cell.delegate = self
                        return cell
                    } else if articeModel.showImgTypeEnumV2 == .DETAIL {
                        let cell = tableView.dequeueReusableCell(withClass: ThemeRecommdedCell.self)
                        cell.model = articeModel
                        cell.delegate = self
                        return cell
                    } else {
                        let cell = tableView.dequeueReusableCell(withClass: ColumnRecommdedCell.self)
                        cell.model = articeModel
                        cell.delegate = self
                        return cell
                    }
                case .blockbuster:
                    let cell = tableView.dequeueReusableCell(withClass: IndexBlockBusterCell.self)
                    cell.didSelect = { [weak self] _ in
                        self?.tableView(tableView, didSelectRowAt: indexPath)
                    }
                    cell.isIndexHome = true
                    cell.model = articeModel
                    return cell
                    
                case .rank:
                    let cell = tableView.dequeueReusableCell(withClass: IndexRankCell.self)
                    cell.model = articeModel
                    cell.didSelect = {[weak self] param in
                        self?.tableView(tableView, didSelectRowAt: indexPath)
                    }
                    return cell
                case .activity:
                    let cell = tableView.dequeueReusableCell(withClass: IndexActivityCell.self)
                    cell.model = articeModel
                    return cell
                case .video:
                    let cell = tableView.dequeueReusableCell(withClass: IndexVideoCell.self)
                    cell.model = articeModel
                    return cell
                default:
                    let cell = tableView.dequeueReusableCell(withClass: IndexEmptyCell.self)
                    return cell
                }
            }
        case .calendarBook:
            let cell = tableView.dequeueReusableCell(withClass: CalendarRecommendBookCell.self)
            cell.model = self.indexCalendarModel
            return cell
        case .selectionList:
            if !self.viewModel.selectionListRelay.value.isEmpty {
                let cell = tableView.dequeueReusableCell(withClass: SelectionListCell.self)
                cell.model = self.viewModel.selectionListRelay.value
                cell.delegate = self
                return cell
            }else{
                let cell = tableView.dequeueReusableCell(withClass: IndexEmptyCell.self)
                return cell
            }
        case .preSales:
            let cell = tableView.dequeueReusableCell(withClass: PreSalesBannerCell.self)
            cell.model = self.viewModel.preSalesListRelay.value
            cell.didSelect = { [weak self] params in
                if let index = params as? Int, let goods = self?.viewModel.preSalesListRelay.value{
                    let activityModel = goods[index]
                    
                    let vcModel = GoodsLinkModel(spuType: activityModel.spuType, spuCode: activityModel.spuCode, originPage_Pvar: "首页聚焦tab")
                    QLink.linkGoodsVC(from: vcModel)
                    
                }
            }
            return cell
            
        case .mouthList:
            let cell = tableView.dequeueReusableCell(withClass: RankListScrollCell.self)
            cell.model = self.viewModel.mouthListRelay.value
            cell.didSelect = { [weak self] params in
                if let index = params as? Int, let articles = self?.viewModel.mouthListRelay.value{
                    let detailVC = ArticleDetailVC()
                    detailVC.OriginPage_Pvar = "首页聚焦tab"
                    detailVC.model = articles[index]
                    self?.navigationController?.pushViewController(detailVC)
                }
            }
            return cell
        case .goodsSelection:
            let cell = tableView.dequeueReusableCell(withClass: GoodSelectionScrollCell.self)
            cell.model = self.viewModel.goodsSelectionListRelay.value
            cell.didSelect = { [weak self] params in
                if let index = params as? Int, let banners = self?.viewModel.goodsSelectionListRelay.value{
                    
                    // GIO事件埋点 - 聚焦页精选好物卡片点击
                    let arr = ["JumpCode_Evar": banners[index].skipValue,
                               "JumpName_Evar": banners[index].skipName,
                               "JumpType_Evar": banners[index].linkType.rawValue,
                               "DisplaySortNo_Evar": index] as [String : Any]
                    // 1.16.3注释，暂时不删Growing.track("FocusPageSelectGoodsCard_Click", withVariable: arr)
                    
                    self?.skipBanner(at: banners[index], index: index)
                }
            }
            return cell
        default:
            let cell = tableView.dequeueReusableCell(withClass: IndexEmptyCell.self)
            return cell
        }
        let cell = tableView.dequeueReusableCell(withClass: IndexEmptyCell.self)
        return cell
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let type = RecommendSectionType(rawValue: indexPath.section)
        switch type {
        case .bannerFindStation:
            if indexPath.row == 0 {
                routeToURL(URLPathMap.routeCherishCalendarVC)
            } else if indexPath.row == 4 { /// 镜像店
                let model = self.viewModel.nearStationRelay.value
                if model.errStation {
                    let noOpenStoreVC = VirtualStoreNoOpenViewController()
                    self.navigationController?.pushViewController(noOpenStoreVC)
                } else {
                    if model.mirrorType == .winWill {
                        QLink.linkWinWill(from: self, stationCode: model.stationCode)
                    } else {
                        let storeDetailVC = VSStoreVC()
                        storeDetailVC.stationType = model.stationType
                        storeDetailVC.toolBarStyle = model.mirrorType == .travelCustom ? .travelCustom : .conventional
                        storeDetailVC.stationCode = model.stationCode
                        self.navigationController?.pushViewController(storeDetailVC)
                    }
                }
            }
        case .todaySelection,.pastSelection:
            var articeModel: ArticleListModel
            if type == .pastSelection {
                articeModel = self.viewModel.pastSelectionList[indexPath.row]
            }else{
                articeModel =  self.viewModel.todaySelectionList[indexPath.row]
            }
            
            if articeModel.style == .video {
                // 跳转视频详情页
                ArticleRefreshCountMgr.single.nextArticleDetail(cell: tableView.cellForRow(at: indexPath) as Any, model: articeModel, pageName: "首页聚焦tab")
            }else{
                if articeModel.type == 1 {
                    ArticleRefreshCountMgr.single.nextArticleDetail(cell: tableView.cellForRow(at: indexPath) as Any, model: articeModel, pageName: "首页聚焦tab")
                }
            }
        case .calendarBook:
            routeToURL(URLPathMap.routeCherishCalendarVC)
        default:
            break
        }
        
    }
}

extension IndexArticleRecommendedController {
    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        self.sub_scrollViewDidScroll(scrollView)
        let banners = self.viewModel.indexCardBanners
        if  banners.count > 0 {
            let rect = tableView.rectForRow(at: IndexPath(row: 2, section: 0))
            let cell = tableView.cellForRow(at: IndexPath(row: 2, section: 0)) as? BannerTopModuleCell
            if rect.maxY - scrollView.contentOffset.y < QHeightScreen - QHeightTabbar - 70 {
                //v1.13.0 当banner出现超过一半时。开始滚动
                if !isBannerScroll {
                    cell?.bannerView.automaticSlidingInterval = 5
                    isBannerScroll = true
                }
            }
        }
    }
    
    func skipBanner(at banner: Banner?, index: Int = 1) {
        if let banner = banner {
            self.skipBanner(banner: banner, pageName: "首页聚焦tab")
        }
    }
}

// 精选书单，点击回调
extension IndexArticleRecommendedController: BaseCellDelegate {
    func action(cell: Any?, model: Any?, additionalModel: Any?) {
        if let eventTypeValue = model as? Int,
           let eventType = FocusBookListPageEventType.init(rawValue: eventTypeValue) {
            switch eventType {
            case .detail:
                if let articleModel = additionalModel as? ArticleListModel {
                    ArticleRefreshCountMgr.single.nextArticleDetail(cell: cell ?? UITableViewCell(), model: articleModel, pageName: "首页聚焦tab")
                }
            case .categoryList:
                if let articleListModel = additionalModel as? ArticleListModel{
                    self.nextArticleList("" ,articleListModel.showCategoryId)
                }
            default:
                break
            }
        }
    }
    func nextArticleList(_ categoryId: String, _ categoryPath: String) {
        let articleListVC = ArticleCategoryListVC()
        articleListVC.categoryItem = (categoryId, categoryPath)
        self.navigationController?.pushViewController(articleListVC)
    }
}


extension IndexArticleRecommendedController: SkeletonTableViewDataSource, SkeletonTableViewDelegate {
    func tableView(_ tableView: UITableView, estimatedHeightForRowAt indexPath: IndexPath) -> CGFloat {
        if indexPath.row == 0 {
            return 194
        } else {
            return 332.0
        }
    }
    
    func collectionSkeletonView(_ skeletonView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return 8
    }
    
    func collectionSkeletonView(_ skeletonView: UITableView, cellIdentifierForRowAt indexPath: IndexPath) -> ReusableCellIdentifier {
        return  String(describing: IndexMoreBookCell.self)
    }
    
    func collectionSkeletonView(_ skeletonView: UITableView, skeletonCellForRowAt indexPath: IndexPath) -> UITableViewCell? {
        if indexPath.row == 0 {
            return IndexCardCalendarSkeletionCell()
        } else {
            let cell = IndexMoreBookCell()
            cell.isSkeletonableLayoutConstraints()
            return cell
        }
    }
}
