//
//  VirtualStoreGoodsCategoryListViewController.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/3/15.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.Observable
import protocol RxSwift.ReactiveCompatible
import typealias SiSYPHEBase.FunctionParam
import var SiSYPHEBase.NavBarHeight
import typealias SiSYPHEBase.Function

import UIKit


class VirtualStoreGoodsCategoryListViewController: SBaseViewController {
    
    override var preferredStatusBarStyle: UIStatusBarStyle {
        return self.toolBarStyle == .concept ? .lightContent : .default
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.viewLayout()
        self.bind()
        self.pageViewName = "店铺商品列表页"
    }
    
    func refresh(firstPage: Bool = true) {
        
        if  self.toolBarStyle == .travelCustom && self.travelCustomModel != nil {
            if let travelModel = self.travelCustomModel {
                self.viewModel.fetchtTavelPageGoodsList(firstPage: firstPage, stationCode: ShareData.instance.stationCode, topicCode: travelModel.topicCode)
            }
            return
        }
        
        if self.winWillTagModel?.tagCode.count ?? 0 > 0 {
            self.type = 3
        }
        self.viewModel.fetchStoreGoodsList(firstPage: firstPage,
                                           showsLoading: false,
                                           frontCategoryCode: self.frontCategoryCode,
                                           stationCode: self.stationCode,
                                           currentZoneDetail:self.currentZoneDetail,
                                           type: self.type,
                                           tagCode: self.winWillTagModel?.tagCode ?? "")
    }
    
    override func rightAction() {
        //        if self.navigationController?.children.contains(where: { $0.isKind(of: VirtualStoreClassificationViewController.self) }) ?? false {
        //            self.leftAction()
        //        } else {
        let allClassVC = VirtualStoreClassificationViewController()
        allClassVC.stationCode = self.stationCode
        allClassVC.toolBarStyle = self.toolBarStyle
        if self.firstCategory != nil {
            allClassVC.firstCategory = self.firstCategory!
        }
        allClassVC.selectedCategory = self.selectedCategory
        allClassVC.selectSubject.subscribe(onNext: { [weak self](category) in
            if self?.frontCategoryCode != category.0.categoryCode {
                self?.selectedCategory =  category.0
                self?.firstCategory = category.1
                self?.frontCategoryCode = category.0.categoryCode
                //WW不二生活一级类目code
                if (self?.toolBarStyle == .concept && self?.firstCategory?.categoryCode == "WW") || self?.toolBarStyle == .conventional || self?.toolBarStyle == .travelCustom{
                    if category.0.categoryCode == self?.firstCategory?.categoryCode {
                        self?.customTitle = "\(self?.firstCategory?.categoryName ?? "")"
                    } else {
                        ///特殊区
                        self?.customTitle = "\(self?.firstCategory?.categoryName ?? "")·"+"\(self?.selectedCategory?.categoryName ?? "")"
                    }
                } else {
                    self?.customTitle = self?.selectedCategory?.categoryName
                }
            }
            self?.refresh()
        }).disposed(by: allClassVC.rx.disposeBag)
        self.navigationController?.pushViewController(allClassVC)
        // }
    }
    
    func viewLayout() {
        self.customNavBarView.rightTitle = "切换"
        self.view.backgroundColor = .xFAFAFA
        self.view.addSubview(headerView)
        
        self.headerView.snp.makeConstraints { (maker) in
            maker.top.equalTo(NavBarHeight)
            maker.leading.trailing.equalToSuperview()
            maker.height.equalTo(50)
        }
        
        self.view.addSubview(self.goodsCollectionView)
        self.goodsCollectionView.snp.makeConstraints { (maker) in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(self.headerView.snp.bottom)
            maker.width.equalToSuperview()
        }
        self.headerViewLayout()
    }
    
    func headerViewLayout() {
        if let layoutItemMode = self.layoutItemModel, layoutItemMode.type == 1  {
            self.customTitle = layoutItemMode.title
            self.customNavBarView.rightButtonHidden = true
            
            self.headerView.addSubview(self.sortView)
            self.headerView.addSubview(self.filterButton)
            self.sortView.snp.remakeConstraints { (maker) in
                maker.leading.top.bottom.equalToSuperview()
                maker.right.equalTo(self.filterButton.snp.left)
                maker.width.equalTo(self.filterButton).multipliedBy(3)
            }
            self.filterButton.snp.remakeConstraints { (maker) in
                maker.top.trailing.bottom.equalToSuperview()
            }
        } else {
            
            if self.toolBarStyle  == .travelCustom && self.travelCustomModel != nil{
                
                if let travelModel = self.travelCustomModel {
                    self.customTitle = travelModel.topicName
                    self.customNavBarView.rightButtonHidden = true
                }
                
                
            } else if self.type == 3 {
                self.customTitle = self.winWillTagModel?.tagName ?? ""
                self.customNavBarView.rightButtonHidden = true
            } else {
                self.customNavBarView.rightButtonHidden = false
                if self.selectedCategory != nil && self.selectedCategory?.categoryCode != self.firstCategory?.categoryCode {
                    if self.toolBarStyle == .conventional || self.toolBarStyle == .travelCustom || self.firstCategory?.categoryCode == "WW" {
                        self.customTitle = "\(self.firstCategory?.categoryName ?? "")·"+"\(self.selectedCategory?.categoryName ?? "")"
                    } else {
                        self.customTitle = self.selectedCategory?.categoryName ?? ""
                    }
                } else {
                    self.customTitle = "\(self.firstCategory?.categoryName ?? "")"
                }
            }
            self.headerView.addSubview(self.sortView)
            self.sortView.snp.remakeConstraints { (maker) in
                maker.edges.equalToSuperview()
            }
        }
        
        if self.toolBarStyle == .concept {
            self.customNavBarView.backgroundColor = UIColor(hex: 0x050B1B)
            self.customNavBarView.tintColor = UIColor(hex: 0xFFF8DD)
        }
    }
    func bind() {
        NetwrokMonitor.shared.status.bind { [weak self] (status) in
            guard let self = self else { return }
            let goodsListCount  = self.viewModel.dataGoodsListVariable.value.list?.count ?? 0
            if status == .reachable && goodsListCount <= 0 {
                self.refresh()
            }
        }.disposed(by: self.rx.disposeBag)
        
        self.goodsCollectionView.si.addInfiniteScrolling { [weak self] in
            self?.refresh(firstPage: false)
        }
        
        self.goodsCollectionView.si.addPullToRefresh { [weak self] in
            self?.refresh()
        }
        
        self.viewModel.refreshStatus.asObservable().subscribe(
            onNext: {
                [weak self] (status) in
                self?.goodsCollectionView.si.reloadDataWithStyle()
                switch status {
                case .endHeaderRefresh:
                    self?.goodsCollectionView.si.closeLoading()
                    self?.goodsCollectionView.si.closeLoading(false, false)
                    self?.goodsCollectionView.setContentOffset(CGPoint.init(x: 0, y: 0), animated: false)
                case .endFooterRefresh:
                    self?.goodsCollectionView.si.closeLoading()
                case .noMoreData:
                    self?.goodsCollectionView.si.closeLoading(true, false)
                default:
                    break
                }}).disposed(by: self.rx.disposeBag)
        
        self.sortView.sortType.asObservable().bind(to: self.viewModel.sortGoodsType).disposed(by: self.rx.disposeBag)
        self.viewModel.sortGoodsType.asObservable().skip(1).subscribe(onNext: { [weak self](_) in
            self?.refresh()
        }).disposed(by: self.rx.disposeBag)
    }
    
    override func willMove(toParent parent: UIViewController?) {
        super.willMove(toParent: parent)
        if parent == nil {
            self.leftBackBlock?((self.firstCategory ?? Category(),self.selectedCategory))
        }
    }
    
    func showSKUSelectionView(at indexPath: IndexPath) {
        guard let model = self.viewModel.dataGoodsListVariable.value.list?[indexPath.item] else {
            return
        }
        //        if let lifeModel = model.lifeModel {
        //            SKUComponent.show(from: nil, lifeModel: lifeModel, actionStyle: .cart)
        //        } else {
        //            SKUComponent.show(from: nil, spuCode: model.spuCode, actionStyle: .cart, lifeModelLoaded: { loadLifeModel in
        //                model.lifeModel = loadLifeModel
        //            })
        //        }
        let snapshotModel = SKUInfoModel()
        snapshotModel.spuName = model.appShowName
        snapshotModel.imgUrl = model.appImgUrl ?? ""
        snapshotModel.salePrice = "\(model.salePrice)"
        snapshotModel.authorName = model.authorDisplayText
        snapshotModel.pressName = model.pressDisplayText
        snapshotModel.spuType = model.spuType
        SKUSheet.show(spuCode: model.spuCode,
                      usageChannel: .CART,
                      snapshotModel: snapshotModel)
    }
    
    var leftBackBlock: FunctionParam?
    
    lazy var headerView = UIView().then { (view) in
        view.backgroundColor = .xFAFAFA
    }
    
    // MARK: Properties
    lazy var sortView = ResultGoodsSortView()
    
    lazy var filterButton: UIButton = {
        let button = UIButton()
        button.setTitle("筛选", for: .normal)
        button.adjustsImageWhenHighlighted = false
        button.setTitleColor(.x7A7A7A, for: .normal)
        button.setTitleColor(UIColor.adapterColor("#C89839"), for: .selected)
        button.setImage(R.image.icon_filter(), for: .normal)
        button.setImage(R.image.icon_filter()?.si.imageWithTintColor(color: UIColor.adapterColor("#C89839")), for: .selected)
        button.si.imagePosition(at: .right, space: 2)
        button.titleLabel?.font = .xLight(14)
        button.rx.tap.subscribe(onNext: { [weak self](_) in
            guard let self = self else { return }
            if self.type == 1 {
                let allClassVC = VirtualStoreClassificationViewController()
                if self.firstCategory != nil {
                    allClassVC.firstCategory = self.firstCategory!
                }
                allClassVC.selectedCategory = self.selectedCategory
                allClassVC.stationCode = self.stationCode
                allClassVC.type = self.type
                allClassVC.toolBarStyle = self.toolBarStyle
                allClassVC.currentZoneDetail = self.layoutItemModel?.refCode
                allClassVC.selectSubject.subscribe(onNext: { [weak self](category) in
                    if self?.frontCategoryCode == category.0.categoryCode {
                        self?.selectedCategory = nil
                        self?.firstCategory = nil
                        ///特殊区
                        self?.customTitle = self?.layoutItemModel?.title ?? ""
                        self?.filterButton.isSelected = false
                    } else {
                        self?.selectedCategory =  category.0
                        self?.firstCategory = category.1
                        self?.frontCategoryCode = category.0.categoryCode
                        ///特殊区
                        self?.customTitle = "\(self?.layoutItemModel?.title ?? "")·"+"\(self?.firstCategory?.categoryName ?? "")"
                        self?.filterButton.isSelected = true
                    }
                    self?.refresh()
                }).disposed(by: allClassVC.rx.disposeBag)
                self.navigationController?.pushViewController(allClassVC)
            }
        }).disposed(by: self.rx.disposeBag)
        return button
    }()
    
    lazy var goodsCollectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.minimumLineSpacing = 16
        layout.sectionInset = UIEdgeInsets(top: 2, left: 16, bottom: 16, right: 16)
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.si.collectionViewDefault()
        collectionView.alwaysBounceVertical = true
        collectionView.backgroundColor = UIColor(hex: 0xFAFAFA)
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.register(cellWithClass: StoreGoodsListCell.self)
        collectionView.accessibilityValue = kContentListValue
        
        return collectionView
    }()
    private let viewModel = StoreGoodsClassificationViewModel()
    /// 一级分类
    var firstCategory: Category?
    /// 选中分类
    var selectedCategory: Category? {
        didSet {
            self.frontCategoryCode = selectedCategory?.categoryCode
        }
    }
    ///站点编码
    var stationCode: String?
    ///店铺布局model
    var layoutItemModel: StoreInfoLayoutItemModel? {
        didSet {
            if let itemModel = self.layoutItemModel {
                self.stationCode = itemModel.stationCode
                self.type = itemModel.type
                if self.type == 1 {
                    self.currentZoneDetail = itemModel.refCode
                } else {
                    self.frontCategoryCode = itemModel.refCode
                    ///获取类别数据
                    self.viewModel.fetchStoreGoodsClassificationList(fetchType: .first,
                                                                     currentZoneDetail: nil,
                                                                     stationCode: self.stationCode,
                                                                     firstCategoryCode: self.frontCategoryCode)
                    self.viewModel.goodsClassificationList.bind { [weak self] (_) in
                        guard let self = self else { return }
                        ///重构一级类目
                        let tempfirstCategory = Category()
                        tempfirstCategory.categoryCode = self.frontCategoryCode ?? ""
                        tempfirstCategory.childList = self.viewModel.goodsClassificationList.value
                        tempfirstCategory.categoryName = itemModel.title
                        
                        self.firstCategory = tempfirstCategory
                    }.disposed(by: rx.disposeBag)
                }
            }
        }
    }
    var travelCustomModel: TravelGoodsListData?
    
    ///是否是问闻书店进入
    var toolBarStyle: StoreToolBarStyle = .conventional
    //热门主题标签
    var winWillTagModel: WinWillTagModel? {
        didSet {
            self.type = 3
        }
    }
    ///类型 1区位 2前台类目 3标签
    private var type: Int = 2
    ///区位编号code ,
    private var currentZoneDetail: String?
    ///前台类目code
    private var frontCategoryCode: String?
}

extension VirtualStoreGoodsCategoryListViewController: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return self.viewModel.dataGoodsListVariable.value.list?.count ?? 0
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: StoreGoodsListCell.self, for: indexPath)
        if let model = self.viewModel.dataGoodsListVariable.value.list?[indexPath.item] {
            cell.config(model: model)
            cell.addToCartClosure = { [weak self] actionCell in
                guard let self = self,
                      let actionIndexPath = self.goodsCollectionView.indexPath(for: actionCell)
                else { return }
                if QLink.hasJumpLogin() {
                    self.showSKUSelectionView(at: actionIndexPath)
                }
            }
        }
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        guard let item = self.viewModel.dataGoodsListVariable.value.list?[indexPath.item] else { return }
        
        let vcModel = GoodsLinkModel(spuType: item.spuType, spuCode: item.spuCode, sourcePage: "镜像店商品列表页",stationCode: ShareData.instance.stationCode)
        QLink.linkGoodsVC(from: vcModel)
        
        
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        let item = self.viewModel.dataGoodsListVariable.value.list?[indexPath.item]
        return StoreGoodsListCell.cellSize(goodsModel: item)
    }
}
