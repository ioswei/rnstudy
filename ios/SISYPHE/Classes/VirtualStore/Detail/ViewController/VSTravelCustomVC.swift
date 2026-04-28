//
//  VSTravelCustomVC.swift
//  SISYPHE
//
//  Created by AWL on 2021/10/29.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol SiSYPHEBase.BaseCellDelegate
import let SiSYPHEBase.QHeightZero
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import UIKit
import SiSYPHEUIKit

class VSTravelCustomVC: SBaseViewController {
    private var shareModel: ShareModel = ShareModel()
    private let storeInfoViewModel = StoreTravelCustomViewModel()
    var stationCode: String?
    var stationType: StoreLogoType = .green
    var toolBarStyle: StoreToolBarStyle = .conventional
    /// 打开VC的时候是否滚动到活动Banner
    var scrollerToActivityBanner = false
    deinit {
        self.storeTableView.removeObserver(self, forKeyPath: "contentOffset")
    }
    
    var isburied = false
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.viewLayout()
        self.bind()
        self.pageViewName = "店铺详情"
    }
    
    override func viewDidAppear(_ animated: Bool) {
        super.viewDidAppear(animated)
        
        if isburied == false {
            isburied = true
        }
    }
    
    func bind() {
        
        
        
        self.storeInfoViewModel.dataStoreInfo.asDriver().skip(1).drive(onNext: { [weak self](model) in
            guard let self = self else { return }
            
            self.shareModel = model.getShareModel()
            
            self.headerView.model = model
            ShareData.instance.stationName = model.showName
            
            self.storeTableView.si.reloadDataWithStyle()
            
        }).disposed(by: rx.disposeBag)
        
        self.storeInfoViewModel.dataStoreInfoLayout.asDriver().skip(1).drive(onNext: { [weak self](model) in
            guard let self = self , !model.stationCode.isEmpty else { return }
            
            self.headerView.kingKongModel = model.getWinWillLayoutModel()
            
            self.storeTableView.si.reloadDataWithStyle()
            
        }).disposed(by: rx.disposeBag)
        
        
        self.storeInfoViewModel.fetchStoreInfo(stationCode: self.stationCode)
        
        self.storeInfoViewModel.storeActivityBanners.skip(1).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            if self.scrollerToActivityBanner {
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.2) {
                    let indexPath = IndexPath(row: 0, section: 1)
                    if self.storeTableView.isValidIndexPath(indexPath) {
                        self.storeTableView.scrollToRow(at: indexPath, at: .middle, animated: true)
                    }
                }
            }
        }).disposed(by: rx.disposeBag)
        
    }
    
    func viewLayout() {
        self.view.backgroundColor = .white
        self.customNavBarView.isHidden = true
        self.view.addSubview(self.storeTableView)
        self.storeTableView.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
        }
        self.storeTableView.addObserver(self, forKeyPath: "contentOffset", options: [.new], context: nil)
    }
    
    func share() {
        ImageShareActionView.initWithStyle(viewStyle: .storeLinksShareChannal,
                                           show: true,
                                           actionEventBlock: { [weak self] (eventType, _) in
            if eventType == .makerPosterType {
                self?.shareModel = self?.storeInfoViewModel.dataStoreInfo.value.getShareModel() ?? ShareModel()
                self?.shareViewKit.shareModel = self?.shareModel
                self?.shareViewKit.showCardType(cardType: .travelCustom)
                self?.shareViewKit.shareSuccessBlock = { (eventType, _, flag) in
                    if flag && eventType != .savePhotos {
                        SIToast.makeToast("分享成功")
                    }
                }
            }
        }, shareModel: self.shareModel, shareSuccessBlock: { (eventType, _, flag) in
            if flag && eventType != .savePhotos {
                SIToast.makeToast("分享成功")
            }
        })
    }
    override func observeValue(forKeyPath keyPath: String?, of object: Any?,
                               change: [NSKeyValueChangeKey : Any]?,
                               context: UnsafeMutableRawPointer?) {
        if let object = object as? UITableView, object == self.storeTableView {
            if keyPath == "contentOffset", let contentOffset = change?[.newKey] as? CGPoint {
                self.headerView.contentOffsetY = contentOffset.y
            }
        }
    }
    // MARK: Properties
    lazy var storeTableView: UITableView = {
        let tableView = UITableView(frame: CGRect.zero, style: .grouped)
        tableView.register(cellWithClass: TravelCustomCaseExploreCell.self)
        tableView.register(cellWithClass: IndexEmptyCell.self)
        tableView.register(cellWithClass: TravelCustomBannerCell.self)
        tableView.register(cellWithClass: StoreActivityBannerCell.self)
        tableView.register(cellWithClass: TravelCustomAdvantagesAreaCell.self)
        tableView.register(cellWithClass: TravelCustomBlockbusterCell.self)
        tableView.register(cellWithClass: TravelCustomNewBookShelvesCell.self)
        tableView.register(cellWithClass: TravelCustomBestSalesCell.self)
        tableView.register(cellWithClass: TravelCustomTopicCell.self)
        tableView.register(cellWithClass: SSNotWillTableViewCell.self)
        tableView.delegate = self
        tableView.dataSource = self
        tableView.empty_verticalOffset = 100
        tableView.si.tableViewDefault()
        tableView.separatorStyle = .none
        tableView.accessibilityValue = kContentListValue
        tableView.tableHeaderView = self.headerView
        return tableView
    }()
    
    lazy var headerView: TravelCustomHeadView = {
        let headerView = TravelCustomHeadView()
        headerView.toolBarStyle = self.toolBarStyle
        headerView.frame = CGRect.init(x: 0, y: 0, width: QWidthScreen, height: TravelCustomHeadView.contentHeight)
        return headerView
    }()
    
    lazy var shareViewKit: ImageViewShareKit = {
        let shareViewKit = ImageViewShareKit()
        shareViewKit.shareViewStyle = .storeCardShareChannal
        return shareViewKit
    }()
}

extension VSTravelCustomVC: UITableViewDelegate, UITableViewDataSource {
    func numberOfSections(in tableView: UITableView) -> Int {
        self.headerView.isHidden = self.storeInfoViewModel.dataStoreInfoLayout.value.showUILayouts.count == 0
        return self.storeInfoViewModel.dataStoreInfoLayout.value.showUILayouts.count+1
    }
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        if section == 0 {
            return self.storeInfoViewModel.dataStoreInfo.value.mapIsRelease.boolValue ? 1 : 0
        } else {
            let layouts = self.storeInfoViewModel.dataStoreInfoLayout.value.showUILayouts
            let itemLayouts = layouts[section-1]
            return  itemLayouts.layoutNumberOfRowsInSection
        }
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        
        if indexPath.section == 0 {
            let baseCell = tableView.dequeueReusableCell(withClass: SSNotWillTableViewCell.self)
            baseCell.storeInfo = storeInfoViewModel.dataStoreInfo.value
            return baseCell
        } else {
            let viewModel = self.storeInfoViewModel.dataStoreInfoLayout.value.showUILayouts
            let itemLayouts = viewModel[indexPath.section-1]
            let baseCell = tableView.dequeueReusableCell(withIdentifier: itemLayouts.cellIdentifier, for: indexPath) as? BaseCell ?? BaseCell()
            baseCell.delegate = self
            if itemLayouts.layoutType == .advantage {
                if let itemModels = itemLayouts.model as? [StoreInfoLayoutItemModel] {
                    baseCell.model = itemModels[indexPath.row]
                }
            } else if itemLayouts.layoutType == .category {
                if let itemModels = itemLayouts.model as? [[StoreInfoLayoutItemModel]] {
                    baseCell.model = itemModels[indexPath.row] as AnyObject
                }
            } else  {
                baseCell.model = itemLayouts.model
            }
            return baseCell
        }
        
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        if indexPath.section == 0 {
            return QHeightZero
        }
        return UITableView.automaticDimension
        
    }
    
    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        if section == 0 {
            return nil
        } else {
            let viewModel = self.storeInfoViewModel.dataStoreInfoLayout.value.showUILayouts
            let itemLayouts = viewModel[section-1]
            return itemLayouts.layoutSectionHeaderView
        }
    }
    
    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        if section == 0 {
            return 0
        } else {
            let viewModel = self.storeInfoViewModel.dataStoreInfoLayout.value.showUILayouts
            let itemLayouts = viewModel[section-1]
            return itemLayouts.layoutSectionHeight
        }
    }
}

extension VSTravelCustomVC: BaseCellDelegate {
    
    func action(model: Any?) {
        if let banner = model as? Banner {
            self.skipBanner(banner: banner, pageName: "镜像店旅行店店铺页")
        }
        if let layoutItemModel = model as? StoreInfoLayoutItemModel {
            self.skipGoodsList(layoutItemModel: layoutItemModel)
        }
    }
    
    func skipGoodsList(layoutItemModel: StoreInfoLayoutItemModel) {
        if layoutItemModel.refCode == "X1" {
            let goodsListVC = VSBlockbusterGoodsListVC()
            goodsListVC.layoutItemModel = layoutItemModel
            self.navigationController?.pushViewController(goodsListVC)
        } else {
            if layoutItemModel.type == 1 {
                let goodsListVC = WinWillNewBookManagerVC()
                goodsListVC.stationCode = self.stationCode
                goodsListVC.currentZoneDetail = layoutItemModel.refCode
                goodsListVC.customTitle = layoutItemModel.title
                goodsListVC.toolBarStyle = .conventional
                self.navigationController?.pushViewController(goodsListVC)
            } else {
                let goodsListVC = VirtualStoreGoodsCategoryListViewController()
                goodsListVC.toolBarStyle = .travelCustom
                goodsListVC.layoutItemModel = layoutItemModel
                self.navigationController?.pushViewController(goodsListVC)
            }
        }
    }
}
