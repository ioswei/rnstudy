//
//  StoreInfoLayoutModel.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/3/17.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import class RxRelay.BehaviorRelay
import class SiSYPHEBase.BaseViewModel

import UIKit



enum  StoreDetailHomeLayout: Int {
    case  none = -3
    case  search = -1
    case  locationArea = -2 //普通区
    case  storeActivityBanner = 0      //店铺-活动Banner
    case  bestSales  = 1    //热门畅销
    case  travelCustom = 2   //旅游定制店
    case  blockbuster = 3   //重磅单品
    case  banner = 4       //banner
    case  newbook = 5       //新书上架
    case  advantage = 6     //特色专区
    case  category = 7      //类目
}

///布局LayoutModel
class StoreInfoLayoutModel: HandyJSON {
    required init() {}
    ///商品分类区模块
    var categoryItems: [StoreInfoLayoutItemModel]?
    ///区位商品分类展示区
    var locationItems: [StoreInfoLayoutItemModel]?
    ///概念店金刚区,1.13.0之前用
    var kingKongItems: [StoreInfoLayoutItemModel]?
    ///运营文案
    var operationText: String = ""
    ///站点编号
    var stationCode: String = ""
    /// 1.13.0之后用
    ///金刚区展示区V2 大图标
    var kingKongItemsV2 = [WinWillLayoutItemModel]()
    ///金刚区展示区V2 普通店小图标
    var kingKongItemsCommon = [WinWillLayoutItemModel]()
    ///金刚区展示区V2 问闻店小图标
    var kingKongItemsWenWen = [WinWillLayoutItemModel]()
    ///UI展示分类信息
    var showUILayouts: [StoreInfoHomeLayoutViewModel] = [StoreInfoHomeLayoutViewModel]()
    func didFinishMapping() {
        var layouts = [StoreInfoHomeLayoutViewModel]()
        
        ///location
        if let locationItems = self.locationItems?.filter({$0.refCode != "BR" && $0.refCode != "A1"}), locationItems.count > 0 {
            locationItems.forEach { layoutItemModel in
                let  locationLayoutViewModel = StoreInfoHomeLayoutViewModel()
                if layoutItemModel.refCode == "B" {
                    locationLayoutViewModel.layoutType = .bestSales
                } else if layoutItemModel.refCode == "A" {
                    locationLayoutViewModel.layoutType = .newbook
                } else {
                    locationLayoutViewModel.layoutType = .blockbuster
                }
                locationLayoutViewModel.model = layoutItemModel as AnyObject
                layouts.append(locationLayoutViewModel)
            }
        }
        ///特色专区
        var showItems = [StoreInfoLayoutItemModel]()
        if let layoutModel = self.locationItems?.first(where: {$0.refCode == "A1"}) {
            layoutModel.cellStyle = .children
            showItems.append(layoutModel)
        }
        if let layoutModel = self.locationItems?.first(where: {$0.refCode == "BR"}) {
            layoutModel.cellStyle = .creative
            showItems.append(layoutModel)
        }
        if showItems.count > 0 {
            let  locationLayoutViewModel = StoreInfoHomeLayoutViewModel()
            locationLayoutViewModel.layoutType = .advantage
            locationLayoutViewModel.model = showItems as AnyObject
            layouts.append(locationLayoutViewModel)
        }
        
        /// 店铺-活动banner
        let  activityBannerViewModel = StoreInfoHomeLayoutViewModel()
        activityBannerViewModel.layoutType = .storeActivityBanner
        layouts.append(activityBannerViewModel)
        
        ///banner
        let  locationLayoutViewModel = StoreInfoHomeLayoutViewModel()
        locationLayoutViewModel.layoutType = .banner
        layouts.append(locationLayoutViewModel)
        layouts = layouts.sorted(by: { leftLayoutModel, rightLayoutModel in
            return leftLayoutModel.layoutType.rawValue < rightLayoutModel.layoutType.rawValue
        })
        ///category
        if let categoryItems = self.categoryItems, categoryItems.count > 0 {
            var showItems = [[StoreInfoLayoutItemModel]]()
            categoryItems.forEach(slice: 2) { showSubItems in
                showItems.append(showSubItems)
            }
            let  categoryLayoutViewModel = StoreInfoHomeLayoutViewModel()
            categoryLayoutViewModel.layoutType = .category
            categoryLayoutViewModel.model = showItems as AnyObject
            layouts.append(categoryLayoutViewModel)
        }
        ///result
        self.showUILayouts = layouts
    }
    
    func getWinWillLayoutModel() -> WinWillLayoutModel {
        let layoutItem = WinWillLayoutModel()
        layoutItem.stationCode = self.stationCode
        layoutItem.kingKongItemsV2 = self.kingKongItemsV2
        layoutItem.kingKongItemsCommon = self.kingKongItemsCommon
        layoutItem.kingKongItemsWenWen = self.kingKongItemsWenWen
        return layoutItem
    }
}


/// 布局ItemModel
class StoreInfoLayoutItemModel: HandyJSON {
    required init() {}
    ///关联code 区位code/前台类目code 根据type而定
    var refCode: String = ""
    ///副标题
    var subTitle: String = ""
    ///标题
    var title: String = ""
    ///类型 1区位 2前台类目
    var type: Int = 1
    ///站点编码
    var stationCode: String?
    ///商品数据
    var goodsList: [GoodsResultModel]?
    ///1 滚动列表区域 2 方形固定区域
    var layoutType: Int = 1
    var toolBarStyle: StoreToolBarStyle = .conventional
    ///数据模型
    private let goodsListViewModel: StoreGoodsClassificationViewModel = StoreGoodsClassificationViewModel()
    ///特色专区使用
    var cellStyle: AdvantagesAreaCellStyle = .children
    ///是否需要刷新
    let isUIRefresh: BehaviorRelay =   BehaviorRelay<Bool>(value: false)
    func didFinishMapping() {
        if self.type == 1 {
            if self.refCode == "A" {//新书上架
                self.goodsListViewModel.fetchStoreFaceGoodsList(stationCode: self.stationCode) { [weak self] (lists) in
                    self?.goodsList = lists
                    self?.isUIRefresh.accept(true)
                }
            } else if self.refCode == "B" {//热门畅销
                self.goodsListViewModel.fetchStoreFaceGoodsList(stationCode: self.stationCode, type: 1) { [weak self] (lists) in
                    self?.goodsList = lists
                    self?.isUIRefresh.accept(true)
                }
            }
        } else if self.type == 2  {
            self.goodsListViewModel.fetchStoreGoodsList(firstPage: true,
                                                        showsLoading: false,
                                                        frontCategoryCode: self.refCode,
                                                        stationCode: self.stationCode,
                                                        currentZoneDetail: nil,
                                                        type: self.type,
                                                        pageSize: 3,
                                                        dataListBlock: {  [weak self] (goodsListData) in
                self?.goodsList = goodsListData.list
                self?.isUIRefresh.accept(true)
            })
        }
    }
}



class StoreInfoHomeLayoutViewModel: BaseViewModel {
    ///关联code 区位code/前台类目code 根据type而定
    required init() {}
    var layoutType: StoreDetailHomeLayout = .locationArea
    var layoutSectionHeight: CGFloat = 0.01
    var layoutSectionHeaderView: UIView?
    var layoutNumberOfRowsInSection: Int = 0
    override var model: Any? {
        didSet {
            self.needLayout()
        }
    }
    private func layoutHeaderView() -> UIView? {
        let headerView = StoreDetailSectionHeaderView()
        headerView.layoutType = self.layoutType
        if self.layoutType != .advantage {
            headerView.sectionTitle = (self.model as? StoreInfoLayoutItemModel)?.title
        }
        return headerView
    }
    
    private func needLayout() {
        self.cellIdentifier = String(describing: IndexEmptyCell.self)
        self.layoutSectionHeaderView = nil
        self.layoutSectionHeight = 0.01
        
        if self.layoutType == .category {
            self.layoutSectionHeight =  116.0
            self.cellIdentifier =  String(describing: StoreBookCaseExploreCell.self)
            
        } else if self.layoutType == .advantage {
            //62.0 - 20
            self.layoutSectionHeight =  42 + StoreDetailSectionHeaderView.kAdvantageSectionH
            self.cellIdentifier =  String(describing: StoreAdvantagesAreaCell.self)
            
        } else if self.layoutType == .newbook {
            self.layoutSectionHeight = 50.0 - 12
            self.cellIdentifier =  String(describing: StoreNewBookShelvesCell.self)
            
        } else if self.layoutType == .blockbuster {
            if let goodsList = (self.model as? StoreInfoLayoutItemModel)?.goodsList {
                if goodsList.count > 0 {
                    self.layoutSectionHeaderView = self.layoutHeaderView()
                    self.layoutSectionHeight =  56.0
                }
                
                if  goodsList.count >= 3 {
                    self.cellIdentifier =  String(describing: StoreBlockbusterMoreCell.self)
                    self.layoutSectionHeight =  36 + 6
                } else if goodsList.count > 1 {
                    self.cellIdentifier =  String(describing: StoreBlockbusterMoreCell.self)
                    self.layoutSectionHeight =  56.0 + 30.0 - 20
                } else if goodsList.count == 1 {
                    self.cellIdentifier =  String(describing: StoreBlockbusterOneCell.self)
                    self.layoutSectionHeight =  56.0 + 16.0 - 20
                }
            }
        } else if self.layoutType == .bestSales {
            self.layoutSectionHeight = 44.0
            self.cellIdentifier =  String(describing: StoreBestSalesCell.self)
            
        } else if self.layoutType == .banner {
            if let banners = self.model as? [Banner] {
                if banners.count > 0 {
                    self.cellIdentifier = String(describing: StoreDetailBannerCell.self)
                }
            }
        } else if self.layoutType == .storeActivityBanner {
            if let banners = self.model as? [Banner] {
                if banners.count > 0 {
                    self.cellIdentifier = String(describing: StoreActivityBannerCell.self)
                }
            }
        }
        //headerView
        if self.layoutType == .category {
            self.layoutSectionHeaderView = StoreBookCaseExploreHeaderView()
        } else {
            if self.layoutType != .blockbuster &&
                self.layoutType != .banner &&
                self.layoutType != .storeActivityBanner &&
                self.layoutType != .locationArea {
                self.layoutSectionHeaderView = self.layoutHeaderView()
            }
        }
        
        //layoutNumberOfRowsInSection
        if  self.layoutType == .advantage {
            if let itemModels = self.model as? [StoreInfoLayoutItemModel] {
                self.layoutNumberOfRowsInSection = itemModels.count
            }
        } else if self.layoutType == .category {
            if let itemModels = self.model as? [[StoreInfoLayoutItemModel]] {
                self.layoutNumberOfRowsInSection = itemModels.count
            }
        } else {
            self.layoutNumberOfRowsInSection = 1
        }
    }
}

///布局LayoutModel
class TravelCustomLayoutModel: HandyJSON {
    required init() {}
    ///商品分类区模块
    var categoryItems: [StoreInfoLayoutItemModel]?
    ///区位商品分类展示区
    var locationItems: [StoreInfoLayoutItemModel]?
    ///概念店金刚区 1.13.0之前用
    var kingKongItems: [StoreInfoLayoutItemModel]?
    /// 1.13.0之后用
    ///金刚区展示区V2 大图标
    var kingKongItemsV2 = [WinWillLayoutItemModel]()
    ///金刚区展示区V2 普通店小图标
    var kingKongItemsCommon = [WinWillLayoutItemModel]()
    ///金刚区展示区V2 问闻店小图标
    var kingKongItemsWenWen = [WinWillLayoutItemModel]()
    ///运营文案
    var operationText: String = ""
    ///站点编号
    var stationCode: String = ""
    ///刷新选中section
    var selectSection: StoreDetailHomeLayout = .none
    ///UI展示分类信息
    var showUILayouts: [TravelCustomLayoutViewModel] = [TravelCustomLayoutViewModel]()
    func didFinishMapping() {
        var layouts = [TravelCustomLayoutViewModel]()
        
        ///location
        if let locationItems = self.locationItems?.filter({$0.refCode != "BR" && $0.refCode != "A1"}), locationItems.count > 0 {
            locationItems.forEach { layoutItemModel in
                let  locationLayoutViewModel = TravelCustomLayoutViewModel()
                if layoutItemModel.refCode == "B" {
                    locationLayoutViewModel.layoutType = .bestSales
                } else if layoutItemModel.refCode == "A" {
                    locationLayoutViewModel.layoutType = .newbook
                } else {
                    locationLayoutViewModel.layoutType = .blockbuster
                }
                locationLayoutViewModel.model = layoutItemModel as AnyObject
                layouts.append(locationLayoutViewModel)
            }
        }
        ///特色专区
        var showItems = [StoreInfoLayoutItemModel]()
        if let layoutModel = self.locationItems?.first(where: {$0.refCode == "A1"}) {
            layoutModel.cellStyle = .children
            showItems.append(layoutModel)
        }
        if let layoutModel = self.locationItems?.first(where: {$0.refCode == "BR"}) {
            layoutModel.cellStyle = .creative
            showItems.append(layoutModel)
        }
        if showItems.count > 0 {
            let  locationLayoutViewModel = TravelCustomLayoutViewModel()
            locationLayoutViewModel.layoutType = .advantage
            locationLayoutViewModel.model = showItems as AnyObject
            layouts.append(locationLayoutViewModel)
        }
        
        /// 旅行专题
        let  travelLayoutViewModel = TravelCustomLayoutViewModel()
        travelLayoutViewModel.layoutType = .travelCustom
        layouts.append(travelLayoutViewModel)
        
        /// 店铺-活动banner
        let  activityBannerViewModel = TravelCustomLayoutViewModel()
        activityBannerViewModel.layoutType = .storeActivityBanner
        layouts.append(activityBannerViewModel)
        
        ///banner
        let  locationLayoutViewModel = TravelCustomLayoutViewModel()
        locationLayoutViewModel.layoutType = .banner
        layouts.append(locationLayoutViewModel)
        layouts = layouts.sorted(by: { leftLayoutModel, rightLayoutModel in
            return leftLayoutModel.layoutType.rawValue < rightLayoutModel.layoutType.rawValue
        })
        ///category
        if let categoryItems = self.categoryItems, categoryItems.count > 0 {
            var showItems = [[StoreInfoLayoutItemModel]]()
            categoryItems.forEach(slice: 2) { showSubItems in
                showItems.append(showSubItems)
            }
            let  categoryLayoutViewModel = TravelCustomLayoutViewModel()
            categoryLayoutViewModel.layoutType = .category
            categoryLayoutViewModel.model = showItems as AnyObject
            layouts.append(categoryLayoutViewModel)
        }
        ///result
        self.showUILayouts = layouts
    }
    
    func getWinWillLayoutModel() -> WinWillLayoutModel {
        let layoutItem = WinWillLayoutModel()
        layoutItem.stationCode = self.stationCode
        layoutItem.kingKongItemsV2 = self.kingKongItemsV2
        layoutItem.kingKongItemsCommon = self.kingKongItemsCommon
        layoutItem.kingKongItemsWenWen = self.kingKongItemsWenWen
        return layoutItem
    }
}

class TravelCustomLayoutViewModel: BaseViewModel {
    ///关联code 区位code/前台类目code 根据type而定
    required init() {}
    var layoutType: StoreDetailHomeLayout = .locationArea
    var layoutSectionHeight: CGFloat = 0.01
    var layoutSectionHeaderView: UIView?
    var layoutNumberOfRowsInSection: Int = 0
    override var model: Any? {
        didSet {
            self.needLayout()
        }
    }
    private func layoutHeaderView() -> UIView? {
        let headerView = TravelCustomSectionHeaderView()
        headerView.layoutType = self.layoutType
        if self.layoutType != .advantage && self.layoutType != .travelCustom{
            headerView.sectionTitle = (self.model as? StoreInfoLayoutItemModel)?.title
        }
        return headerView
    }
    
    private func needLayout() {
        self.cellIdentifier = String(describing: IndexEmptyCell.self)
        self.layoutSectionHeaderView = nil
        self.layoutSectionHeight = 0.01
        
        if self.layoutType == .category {
            self.layoutSectionHeight =  116.0 - 16
            self.cellIdentifier =  String(describing: TravelCustomCaseExploreCell.self)
            
        } else if self.layoutType == .advantage {
            self.layoutSectionHeight =  62.0
            self.cellIdentifier =  String(describing: TravelCustomAdvantagesAreaCell.self)
            
        } else if self.layoutType == .newbook {
            self.layoutSectionHeight = 50.0
            self.cellIdentifier =  String(describing: TravelCustomNewBookShelvesCell.self)
            
        } else if self.layoutType == .blockbuster {
            if let goodsList = (self.model as? StoreInfoLayoutItemModel)?.goodsList {
                if goodsList.count > 0 {
                    self.layoutSectionHeaderView = self.layoutHeaderView()
                    self.layoutSectionHeight =  62 + 12
                    self.cellIdentifier =  String(describing: TravelCustomBlockbusterCell.self)
                }
            }
        } else if self.layoutType == .bestSales {
            self.layoutSectionHeight = 44.0
            self.cellIdentifier =  String(describing: TravelCustomBestSalesCell.self)
            
        } else if self.layoutType == .travelCustom {
            if let travels = self.model as? [TravelGoodsListData] {
                if travels.count > 0 {
                    self.layoutSectionHeaderView = self.layoutHeaderView()
                    self.layoutSectionHeight =  56.0
                    self.cellIdentifier = String(describing: TravelCustomTopicCell.self)
                }
            }
        } else if self.layoutType == .banner {
            if let banners = self.model as? [Banner] {
                if banners.count > 0 {
                    self.cellIdentifier = String(describing: TravelCustomBannerCell.self)
                }
            }
        } else if self.layoutType == .storeActivityBanner {
            if let banners = self.model as? [Banner] {
                if banners.count > 0 {
                    self.cellIdentifier = String(describing: StoreActivityBannerCell.self)
                }
            }
        }
        //headerView
        if self.layoutType == .category {
            self.layoutSectionHeaderView = TravelCustomCaseExploreHeaderView()
        } else {
            if self.layoutType != .blockbuster &&
                self.layoutType != .banner &&
                self.layoutType != .travelCustom &&
                self.layoutType != .locationArea {
                self.layoutSectionHeaderView = self.layoutHeaderView()
            }
        }
        
        //layoutNumberOfRowsInSection
        if  self.layoutType == .advantage {
            if let itemModels = self.model as? [StoreInfoLayoutItemModel] {
                self.layoutNumberOfRowsInSection = itemModels.count
            }
        } else if self.layoutType == .category {
            if let itemModels = self.model as? [[StoreInfoLayoutItemModel]] {
                self.layoutNumberOfRowsInSection = itemModels.count
            }
        } else {
            self.layoutNumberOfRowsInSection = 1
        }
    }
}
