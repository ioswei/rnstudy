//
//  MallCategroyListVC.swift
//  SISYPHE
//
//  Created by 王科茗 on 2023/11/21.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QWidthScreen
import UIKit


class MallCategroyListVC: SBaseViewController {
    /// 商城传入模型
    var mallCateModel: (floorModel: MallCategoryFloorModel, cateModel: CategoryFloorContentListModel?) = (MallCategoryFloorModel(),nil) {
        didSet {
            switch mallCateModel.floorModel.selectTab {
            case .ALL:
                break
            case .SELL:
                self.viewModel.sortType.accept(.sell)
                self.sortView.selSortArray(type: .sell)
            case .DISCOUNT:
                self.viewModel.goodsFilterTypeEnums = ["ONSALE"]
                self.moreFilterView.isSelDiscout = true
                self.sortView.moreButton.isSelected = true
            case .NEW_GOODS:
                self.viewModel.goodsFilterTypeEnums = ["NEW_GOODS"]
                self.moreFilterView.isNewGoods = true
                self.sortView.moreButton.isSelected = true
            }
            self.customTitle = mallCateModel.floorModel.categoryFloorStyleConfig.name
            self.viewModel.mallCateModel = mallCateModel
            // 加载数据
            self.viewModel.loadCategroyData()
        }
    }
    
    let viewModel: MallCategroyViewModel = MallCategroyViewModel()
    
    var layoutType: CategroyListLayout = .list
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.viewLayout()
        self.bind()
    }
    
    override func rightAction() {
        if QLink.hasJumpLogin() {
            self.navigationController?.pushViewController(CartVC(), animated: true)
        }
    }
    
    func viewLayout() {
        self.view.backgroundColor = .xFAFAFA
        self.view.addSubview(categroyView)
        self.view.addSubview(self.sortView)
        self.customNavBarView.barRightStyle = .iconCart
        self.customNavBarView.setCartCount(CartCountRefreshManager.instance.cartCountVariable.value)
        
        if mallCateModel.floorModel.type == .STYLE_ONE || mallCateModel.floorModel.type == .STYLE_TWO || mallCateModel.floorModel.type == .STYLE_FOUR {
            categroyView.snp.makeConstraints { (maker) in
                maker.top.equalTo(NavBarHeight)
                maker.leading.trailing.equalToSuperview()
            }
            
            sortView.snp.makeConstraints { make in
                make.left.right.equalToSuperview()
                make.top.equalTo(categroyView.snp.bottom)
                make.height.equalTo(sortView.height)
            }
        } else {
            categroyView.isHidden = true
            sortView.snp.makeConstraints { make in
                make.left.right.equalToSuperview()
                make.top.equalTo(NavBarHeight)
                make.height.equalTo(sortView.height)
            }
        }
        
        self.view.addSubview(self.goodsCollectionView)
        self.goodsCollectionView.snp.makeConstraints { (maker) in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(sortView.snp.bottom)
            maker.width.equalToSuperview()
        }
        
        self.goodsCollectionView.emptyTapBlock = {[weak self] in
            guard let self = self else { return }
            self.viewModel.loadCategroyData()
        }
    }
    
    func bind() {
        self.viewModel.goodsListVariable.asDriver().drive(onNext: { [weak self](model) in
            guard let self = self else { return }
            DispatchQueue.main.async {
                self.goodsCollectionView.si.reloadData()
                DispatchQueue.main.async {
                    //                    self.scrollViewDidEndDecelerating(self.goodsCollectionView)
                    if model.pageNum == 1 {
                        self.goodsCollectionView.contentOffset.y = 0
                    }
                }
            }
        }).disposed(by: rx.disposeBag)
        
        self.viewModel.categroyNamesVariable.subscribe(onNext: { [weak self] categroys in
            guard let self = self else { return }
            /// 传入二级标题
            if let selCate = self.mallCateModel.cateModel {
                let item = MallCategroyModel()
                item.categoryContentId = selCate.contentCategory.contentCategoryId
                item.categoryContentName = selCate.contentCategory.title
                self.categroyView.configSelectedCategroy(categroys: categroys, selCategroy: item)
            }else{
                self.categroyView.configSelectedCategroy(categroys: categroys, selCategroy: nil)
            }
            
        }).disposed(by: self.rx.disposeBag)
        
        self.goodsCollectionView.si.addInfiniteScrolling { [weak self] in
            self?.viewModel.loadGoodsList(refresh: false)
        }
        
        self.goodsCollectionView.si.addPullToRefresh { [weak self] in
            self?.viewModel.loadGoodsList(refresh: true)
        }
        
        self.viewModel.refreshStatus.asDriver().drive(onNext: { [weak self] status in
            switch status {
            case .endHeaderRefresh:
                self?.goodsCollectionView.mj_header?.endRefreshing()
                self?.goodsCollectionView.mj_footer?.resetNoMoreData()
            case .endFooterRefresh:
                DispatchQueue.main.asyncAfter(deadline: .now()+0.04) {
                    self?.goodsCollectionView.mj_footer?.endRefreshing()
                }
            case .noMoreData:
                self?.goodsCollectionView.mj_footer?.endRefreshingWithNoMoreData()
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)
        
        viewModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            switch action {
            case .refresh :
                self.goodsCollectionView.si.reloadData(.empty)
            case .failed:
                self.goodsCollectionView.si.reloadData(.faild)
            case .lost:
                self.goodsCollectionView.si.reloadData(.lost)
            default:
                break
            }
        }).disposed(by: rx.disposeBag)
        
        CartCountRefreshManager.instance.cartCountVariable.subscribe(onNext: { [weak self] count in
            guard let self = self else { return }
            self.customNavBarView.setCartCount(count)
        }).disposed(by: self.rx.disposeBag)
        
        self.categroyView.choseCateAction = {[weak self] cateItem in
            guard let self = self else { return }
            // 更新数据
            self.viewModel.contentCategoryId = cateItem.categoryContentId
            self.viewModel.loadGoodsList(refresh:true)
        }
        
        /// 排序
        self.sortView.sortAction = {[weak self] (sortType) in
            guard let self = self else { return }
            self.viewModel.sortType.accept(sortType)
            self.viewModel.loadGoodsList(refresh:true)
        }
        
        /// 更多条件
        self.sortView.filterAction = {[weak self] in
            guard let self = self else { return }
            self.moreFilterView.show()
        }
        
        /// 布局切换
        self.sortView.layoutUIAction = {[weak self] layoutType in
            guard let self = self else { return }
            self.layoutType = layoutType
            self.goodsCollectionView.si.reloadData()
        }
        
        /// 更多筛选条件
        self.moreFilterView.selectAccomplishBlock = {[weak self] (filterGoods, lowPrice, highPrice) in
            guard let self = self else { return }
            var goodsFilterTypeEnums = [String]()
            for item in filterGoods {
                goodsFilterTypeEnums.append(item.code)
            }
            
            if self.viewModel.goodsFilterTypeEnums != goodsFilterTypeEnums || self.viewModel.minPrice != lowPrice || self.viewModel.maxPrice != highPrice {
                self.viewModel.goodsFilterTypeEnums = goodsFilterTypeEnums
                self.viewModel.minPrice = lowPrice
                self.viewModel.maxPrice = highPrice
                
                // 更新数据
                self.viewModel.loadGoodsList(refresh:true)
            }
            
            if goodsFilterTypeEnums.count == 0 && lowPrice.isEmpty && highPrice.isEmpty {
                self.sortView.moreButton.isSelected = false
            } else {
                self.sortView.moreButton.isSelected = true
            }
        }
    }
    
    func showSKUSelectionView(at indexPath: IndexPath) {
        guard let model = self.viewModel.goodsListVariable.value.list?[indexPath.item] else {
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
        snapshotModel.pressName = model.pressInfo?.pressName ?? (model.pressName ?? "")
        snapshotModel.spuType = model.spuType
        SKUSheet.show(spuCode: model.spuCode,
                      usageChannel: .CART,
                      snapshotModel: snapshotModel)
    }
    
    // MARK: Properties
    lazy var sortView:MallCateGoodsSortHeader = MallCateGoodsSortHeader().then { sortView in
        sortView.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: 50)
    }
    
    /// 分类
    lazy var categroyView = MallCategroyView()
    /// 多条件筛选
    lazy var moreFilterView: FilterGoodsRightView = {
        let view = FilterGoodsRightView()
        return view
    }()
    
    lazy var goodsCollectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        //        layout.minimumLineSpacing = 0
        //        layout.sectionInset = /*UIEdgeInsets(top: 2, left: 0, bottom: 0, right: 0)*/
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.si.collectionViewDefault()
        collectionView.alwaysBounceVertical = true
        collectionView.backgroundColor = UIColor(hex: 0xFAFAFA)
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.register(cellWithClass: GoodsResultItemCell.self)
        collectionView.register(cellWithClass: GoodsResultItemCreativeCell.self)
        collectionView.register(cellWithClass: GoodsResultCubeItemCell.self)
        collectionView.register(supplementaryViewOfKind: UICollectionView.elementKindSectionHeader, withClass: UICollectionReusableView.self)
        collectionView.accessibilityValue = kContentListValue
        return collectionView
    }()
    
    private var filterThridCategorySelectIndex = 0
}

extension MallCategroyListVC: UICollectionViewDataSource, UICollectionViewDelegate, UICollectionViewDelegateFlowLayout {
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return self.viewModel.goodsListVariable.value.list?.count ?? 0
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let list = self.viewModel.goodsListVariable.value.list
        if (list?.count ?? 0) <= indexPath.item {
            return UICollectionViewCell()
        } else {
            if self.layoutType == .list {
                let cell = collectionView.dequeueReusableCell(withClass: GoodsResultItemCell.self, for: indexPath)
                cell.isOnlyCultural = mallCateModel.floorModel.type == .STYLE_FOUR
                cell.containerView.isOperatorAdvertise = true
                if let model = list?[indexPath.item] {
                    cell.config(model: model)
                    cell.cartClosure = { [weak self] actionCell in
                        guard let self = self else { return }
                        if QLink.hasJumpLogin() {
                            self.showSKUSelectionView(at: indexPath)
                        }
                    }
                }
                return cell
            } else {
                let cell = collectionView.dequeueReusableCell(withClass: GoodsResultCubeItemCell.self, for: indexPath)
                if let model = list?[indexPath.item] {
                    cell.goodsCollectionView.goodsImageType = mallCateModel.floorModel.type == .STYLE_FOUR ? .life : .book
                    cell.config(model: model)
                    cell.cartClosure = { [weak self] in
                        guard let self = self else { return }
                        if QLink.hasJumpLogin() {
                            self.showSKUSelectionView(at: indexPath)
                        }
                    }
                }
                return cell
            }
        }
    }
    
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        if mallCateModel.floorModel.type == .STYLE_FOUR {//self.selFirstCategory.categoryCode.starts(with: "BR") {
            if self.layoutType == .list {
                return GoodsResultItemCell.cellOnlyCulturalSize()
            } else {
                var height: CGFloat = GoodsCollectionContainerView.getHeight(width: 106.fit, type: .life, spuAdvanceSale: 0, goodsActivityDTOS: nil)
                height = height + 3.fit + 14
                return CGSize(width: 106.fit, height: height)
            }
        } else {
            if self.layoutType == .list {
                let list = self.viewModel.goodsListVariable.value.list
                if (list?.count ?? 0) <= indexPath.item {
                    return GoodsResultItemCell.cellSize()
                }else {
                    if let model = list?[indexPath.item] {
                        return GoodsResultItemCell.cellCombinedSize(spuType: model.spuType)
                    } else {
                        return GoodsResultItemCell.cellSize()
                    }
                }
            } else {
                var height: CGFloat = GoodsCollectionContainerView.getHeight(width: 106.fit, type: .book, spuAdvanceSale: 0, goodsActivityDTOS: nil)
                height = height + 3.fit + 14
                return CGSize(width: 106.fit, height: height)
            }
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, minimumLineSpacingForSectionAt section: Int) -> CGFloat {
        if self.layoutType == .list {
            return 0
        } else {
            return 12.fit
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, minimumInteritemSpacingForSectionAt section: Int) -> CGFloat {
        if self.layoutType == .list {
            return 0
        } else {
            return 0
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, insetForSectionAt section: Int) -> UIEdgeInsets {
        if self.layoutType == .list {
            return UIEdgeInsets(top: 2, left: 0, bottom: 0, right: 0)
        } else {
            return UIEdgeInsets(top: 2, left: 16.fit, bottom: 0, right: 16.fit)
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        guard let item = self.viewModel.goodsListVariable.value.list?[indexPath.item] else { return }
        
        //        let clickParams = ["index": indexPath.row, "spuCode": item.spuCode, "typeId": self.viewModel.category.categoryCode] as [String : Any]
        //        Tracker.track(event: SysAnalyticsStoreEventName.clickStoreTypeListGoods, clickParams)
        
        
        let vcModel = GoodsLinkModel(spuType: item.spuType, spuCode: item.spuCode, sourcePage: "分类商品列表页")
        QLink.linkGoodsVC(from: vcModel)
        
    }
}
