//
//  SecondLevelGoodsListVC.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/7/7.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen
import UIKit


class SecondLevelGoodsListVC: SBaseViewController {
    // 排序数组
    var sortArray = [SortType.normal, SortType.priceAsc, SortType.priceDesc, SortType.volume]
    // 全部分类
    let allCategrayItem = Category.root.childList
    
    // 一级分类
    var selFirstCategory: Category = Category() {
        didSet {
            firstCategrayButton.setTitle(selFirstCategory.categoryName, for: .normal)
            self.customNavBarView.layoutIfNeeded()
            firstCategrayButton.layoutSubviews()
            firstCategrayButton.si.imagePosition(at: .right, space: 2)
        }
    }
    // 二级分类
    var selSecondCategory: Category?
    // 三级分类
    var selThirdCategory: Category?
    
    var category = Category() {
        didSet {
            self.viewModel.category = category
            switch category.level {
            case 1:
                selFirstCategory = Category.loadCategory(code: category.categoryCode)
            case 2:
                selFirstCategory = Category.loadCategory(code: category.categoryCodes.first ?? "")
                selSecondCategory = Category.loadCategory(code: category.categoryCode)
            case 3:
                let cateCodes = category.categoryCodes
                for (index, code) in cateCodes.enumerated() {
                    switch index {
                    case 0:
                        selFirstCategory = Category.loadCategory(code:code)
                    case 1:
                        selSecondCategory = Category.loadCategory(code:code)
                    case 2:
                        selThirdCategory = Category.loadCategory(code:code)
                    default:
                        break
                    }
                }
            default:
                selFirstCategory = allCategrayItem.first ?? Category()
            }
            
            // 初始化选中一级分类
            self.firstPop.configSelectedCategroy(categroy: selFirstCategory)
            
            // 初始化选中二级分类
            self.secondCategroyView.configSelectedCategroy(firstCategroy: selFirstCategory, secondCategroy: selSecondCategory)
            
            // 初始化选中三级分类
            self.sortView.configSelectedCategroy(secondCategroy: selSecondCategory, thirdCategroy: selThirdCategory)
            if let contentView = self.filterThridCategroyView.contentView as? FilterCurveDefaultSortView {
                contentView.preSetOutSelData = selThirdCategory
            }
            
            self.viewModel.loadGoodsList(refresh:true)
        }
    }
    var frontCategoryCode = ""
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.pageViewName = "商城-类目列表页"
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
        self.view.addSubview(secondCategroyView)
        self.view.addSubview(self.sortView)
        self.customNavBarView.barRightStyle = .iconCart
        self.customNavBarView.setCartCount(CartCountRefreshManager.instance.cartCountVariable.value)
        
        self.customNavBarView.addSubview(firstCategrayButton)
        firstCategrayButton.snp.makeConstraints { make in
            make.centerY.equalTo(self.customNavBarView.leftButton)
            make.centerX.equalToSuperview().offset(9)
            make.height.equalTo(44)
        }
        firstCategrayButton.si.imagePosition(at: .right, space: 2)
        
        secondCategroyView.snp.makeConstraints { (maker) in
            maker.top.equalTo(NavBarHeight)
            maker.leading.trailing.equalToSuperview()
            //            maker.height.equalTo(secondCategroyView.cellHeightRelay.value)
        }
        
        sortView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(secondCategroyView.snp.bottom)
            make.height.equalTo(sortView.height)
        }
        
        self.view.addSubview(self.goodsCollectionView)
        self.goodsCollectionView.snp.makeConstraints { (maker) in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(sortView.snp.bottom)
            maker.width.equalToSuperview()
        }
        self.goodsCollectionView.emptyTapBlock = { [weak self] in
            guard let self = self else { return }
            self.viewModel.loadGoodsList(refresh: true)
        }
    }
    
    func bind() {
        
        self.viewModel.resultObject.subscribe(onNext: { [weak self] (action) in
            guard let self = self else { return }
            switch action {
            case .lost:
                self.goodsCollectionView.si.reloadData(.lost)
            case .failed:
                self.goodsCollectionView.si.reloadData(.faild)
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)
        
        self.viewModel.goodsListVariable.asDriver().drive(onNext: { [weak self](model) in
            guard let self = self else { return }
            DispatchQueue.main.async {
                self.goodsCollectionView.si.reloadData()
                DispatchQueue.main.async {
                    self.scrollViewDidEndDecelerating(self.goodsCollectionView)
                    if model.pageNum == 1 {
                        self.goodsCollectionView.contentOffset.y = 0
                    }
                }
            }
        }).disposed(by: rx.disposeBag)
        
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
        
        //        self.viewModel.resultObject.subscribe(onNext: { [weak self] (action) in
        //            guard let self = self else { return }
        //            switch action {
        //            case .refresh(let sender):
        //                if let count = sender as? Int {
        //                    self.customNavBarView.setCartCount(count)
        //                }
        //            default:
        //                break
        //            }
        //            
        //        }).disposed(by: self.rx.disposeBag)
        
        CartCountRefreshManager.instance.cartCountVariable.subscribe(onNext: { [weak self] count in
            guard let self = self else { return }
            self.customNavBarView.setCartCount(count)
        }).disposed(by: self.rx.disposeBag)
        
        self.viewModel.toastObject.subscribe(onNext: { (msg) in
            QToast(message: msg)
        }).disposed(by: self.rx.disposeBag)
        
        //        QNotification.addObserver(forName: QNotificationKey.cartFresh.name, object: nil,queue: OperationQueue.main) { [weak self] _ in
        //            self?.viewModel.fetchShoppingCartSum()
        //        }
        
        // 一级分类回调
        self.firstPop.choseCateAction = {[weak self] cateItem in
            guard let self = self else { return }
            self.selFirstCategory = cateItem
            // 更新二级\三级分类
            self.selSecondCategory = nil
            self.selThirdCategory = nil
            self.secondCategroyView.configSelectedCategroy(firstCategroy: cateItem, secondCategroy: self.selSecondCategory)
            self.sortView.configSelectedCategroy(secondCategroy: self.selSecondCategory, thirdCategroy: self.selThirdCategory)
            
            // 重置数据
            self.filterThridCategorySelectIndex = 0
            self.filterSortSelectIndex = 0
            self.viewModel.minPrice = ""
            self.viewModel.maxPrice = ""
            self.viewModel.goodsFilterTypeEnums.removeAll()
            self.viewModel.sortType.accept(.normal)
            self.sortView.resetSortFilter()
            self.moreFilterView.resettingAction(UIButton())
            
            // 更新数据
            self.viewModel.category = cateItem
            self.viewModel.loadGoodsList(refresh:true)
        }
        
        //        // 二级分类
        //        self.secondCategroyView.cellHeightRelay.subscribe(onNext: { [weak self] height in
        //            guard let self = self else { return }
        //            self.secondCategroyView.snp.updateConstraints { make in
        //                make.height.equalTo(height)
        //            }
        //        }).disposed(by: self.rx.disposeBag)
        
        self.secondCategroyView.choseCateAction = {[weak self] cateItem in
            guard let self = self else { return }
            // 更新二级\三级分类
            self.selSecondCategory = cateItem
            self.selThirdCategory = nil
            self.sortView.configSelectedCategroy(secondCategroy: self.selSecondCategory, thirdCategroy: self.selThirdCategory)
            
            // 更新数据
            self.viewModel.category = cateItem
            self.viewModel.loadGoodsList(refresh:true)
        }
        
        // 三级分类 & 赛选条件
        /// 三级分类
        self.sortView.thirdCategroyAction = {[weak self] (sender) in
            guard let self = self else { return }
            let rect = sender.superview?.convert(sender.frame, to: self.view) ?? .zero
            self.filterThridCategroyView.contentSize = CGSize(width: FilterCurveEaseInView.width, height: FilterCurveDefaultSortView.getHeight(dataArray:self.sortView.dataArray))
            self.filterThridCategroyView.ponit = CGPoint(x: rect.minX + rect.width/2, y: rect.minY + rect.height)
            if let contentView = self.filterThridCategroyView.contentView as? FilterCurveDefaultSortView {
                contentView.selectIndex = self.filterThridCategorySelectIndex
                contentView.outDataArray = self.sortView.dataArray
                // 回写当前选中cell，第一次进入选中3级分类时需要定位一次
                self.filterThridCategorySelectIndex =  contentView.selectIndex
            }
            
            self.filterThridCategroyView.show()
        }
        
        /// 排序
        self.sortView.sortAction = {[weak self] (sender) in
            guard let self = self else { return }
            let rect = sender.superview?.convert(sender.frame, to: self.view) ?? .zero
            self.filterSortView.ponit = CGPoint(x: rect.minX + rect.width/2, y: rect.minY + rect.height)
            if let contentView = self.filterSortView.contentView as? FilterCurveDefaultSortView {
                contentView.selectIndex = self.filterSortSelectIndex
                contentView.reloadTableView()
            }
            self.filterSortView.show()
        }
        
        /// 更多条件
        self.sortView.filterAction = {[weak self] in
            guard let self = self else { return }
            self.moreFilterView.show()
        }
        
        /// 三级目录弹窗
        if let contentView = self.filterThridCategroyView.contentView as? FilterCurveDefaultSortView {
            contentView.selectAccomplishBlock = {[weak self] (index) in
                guard let self = self else { return }
                self.filterThridCategorySelectIndex = index
                self.sortView.selThridCategroyByIndex(index: index)
                self.filterThridCategroyView.dismiss()
                // 更新数据
                self.viewModel.category = self.sortView.selThirdCategroy
                self.viewModel.loadGoodsList(refresh:true)
            }
        }
        
        /// 排序弹窗
        if let contentView = self.filterSortView.contentView as? FilterCurveDefaultSortView {
            contentView.selectAccomplishBlock = {[weak self] (index) in
                guard let self = self else { return }
                self.filterSortSelectIndex = index
                self.viewModel.sortType.accept(self.sortArray[index])
                self.filterSortView.dismiss()
                self.sortView.selSortBySortType(type: self.sortArray[index])
                self.viewModel.loadGoodsList(refresh: true)
            }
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
        
        let clickParams = ["index": indexPath.row,
                           "spuCode": model.spuCode,
                           "typeId": self.viewModel.category.categoryCode] as [String : Any]
        Tracker.track(event: SysAnalyticsStoreEventName.clickStoreTypeListGoodsCart.rawValue, properties: clickParams)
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
    
    // MARK: Properties
    lazy var sortView:GoodsSortHeader = GoodsSortHeader().then { sortView in
        sortView.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: 50)
    }
    
    /// 一级分类
    lazy var firstPop = FirstCategroyPopView.init(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: QHeightScreen)).then { view in
        
    }
    /// 二级分类
    lazy var secondCategroyView = SecondCategroyView()
    /// 多条件筛选
    lazy var moreFilterView: FilterGoodsRightView = {
        let view = FilterGoodsRightView()
        return view
    }()
    
    lazy var firstCategrayButton: UIButton = {
        let button = UIButton()
        button.qk.setProperty(font: .xRegular(16), title: "", fontColor: .black)
        button.setImage(R.image.arrow_sort(), for: .normal)
        button.rx.tap.subscribe(onNext: { [weak self] in
            self?.firstPop.show()
        }).disposed(by: self.rx.disposeBag)
        return button
    }()
    
    lazy var goodsCollectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.minimumLineSpacing = 0
        //        layout.estimatedItemSize = UICollectionViewFlowLayout.automaticSize
        
        //        layout.itemSize = GoodsResultItemCell.cellSize()
        //        layout.sectionInset = UIEdgeInsets(top: 2, left: 16, bottom: 16, right: 16)
        layout.sectionInset = UIEdgeInsets(top: 2, left: 0, bottom: 0, right: 0)
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.si.collectionViewDefault()
        collectionView.alwaysBounceVertical = true
        collectionView.backgroundColor = UIColor(hex: 0xFAFAFA)
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.register(cellWithClass: GoodsResultItemCell.self)
        collectionView.register(cellWithClass: GoodsResultItemCreativeCell.self)
        collectionView.register(supplementaryViewOfKind: UICollectionView.elementKindSectionHeader, withClass: UICollectionReusableView.self)
        return collectionView
    }()
    
    lazy var filterThridCategroyView: FilterCurveEaseInView = {
        let filterView = FilterCurveEaseInView()
        let contentView = FilterCurveDefaultSortView(frame: .zero)
        filterView.contentView = contentView
        return filterView
    }()
    
    lazy var filterSortView: FilterCurveEaseInView = {
        let filterView = FilterCurveEaseInView()
        let contentView = FilterCurveDefaultSortView(frame: .zero)
        filterView.contentView = contentView
        func showStrig(type: Any) -> String {
            guard let type = type as? SortType else { return "" }
            return type.sortName()
        }
        contentView.model(from: self.sortArray,
                          getContentString: showStrig)
        filterView.contentSize = CGSize(width: FilterCurveEaseInView.width, height: CGFloat(self.sortArray.count*29+20))
        return filterView
    }()
    
    var viewModel = SecondLevelGoodsViewModel()
    private var filterThridCategorySelectIndex = 0
    private var filterSortSelectIndex = 0
}

extension SecondLevelGoodsListVC: UICollectionViewDataSource, UICollectionViewDelegate, UICollectionViewDelegateFlowLayout {
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return self.viewModel.goodsListVariable.value.list?.count ?? 0
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        
        let list = self.viewModel.goodsListVariable.value.list
        if (list?.count ?? 0) <= indexPath.item {
            return UICollectionViewCell()
        } else {
            let cell = collectionView.dequeueReusableCell(withClass: GoodsResultItemCell.self, for: indexPath)
            cell.isOnlyCultural = self.selFirstCategory.categoryCode.starts(with: "BR") ? true : false
            cell.containerView.isOperatorAdvertise = true
            if let model = list?[indexPath.item] {
                cell.config(model: model)
                cell.cartClosure = { [weak self] actionCell in
                    if QLink.hasJumpLogin() {
                        guard let `self` = self,
                              let actionIndexPath = self.goodsCollectionView.indexPath(
                                for: actionCell
                              )
                        else { return }
                        self.showSKUSelectionView(at: actionIndexPath)
                    }
                }
            }
            return cell
        }
    }
    
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        if self.selFirstCategory.categoryCode.starts(with: "BR") {
            return GoodsResultItemCell.cellOnlyCulturalSize()
        } else {
            //            debugPrint("cout: \(self.viewModel.goodsListVariable.value.list?.count ?? 0)  indexPath:\(indexPath.item)")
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
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        guard let item = self.viewModel.goodsListVariable.value.list?[indexPath.item] else { return }
        
        let clickParams = ["index": indexPath.row, "spuCode": item.spuCode, "typeId": self.viewModel.category.categoryCode] as [String : Any]
        Tracker.track(event: SysAnalyticsStoreEventName.clickStoreTypeListGoods.rawValue, properties: clickParams)
        
        
        let vcModel = GoodsLinkModel(spuType: item.spuType, spuCode: item.spuCode, sourcePage: "分类商品列表页")
        QLink.linkGoodsVC(from: vcModel)
        
    }
}

// MARK: - 曝光埋点
extension SecondLevelGoodsListVC: UIScrollViewDelegate {
    func scrollViewDidEndDragging(_ scrollView: UIScrollView, willDecelerate decelerate: Bool) {
        if decelerate == false {
            self.scrollViewDidEndDecelerating(scrollView)
        }
    }
    func scrollViewDidEndDecelerating(_ scrollView: UIScrollView) {
        let visibleCells = self.goodsCollectionView.visibleCells
        for subCell in visibleCells {
            if let count = self.viewModel.goodsListVariable.value.list?.count, count > 0 {
                if let indexPath = self.goodsCollectionView.indexPath(for: subCell), indexPath.row <= count - 1 {
                    let model = self.viewModel.goodsListVariable.value.list![indexPath.row]
                    let exposureParams = ["index": indexPath.row, "spuCode": model.spuCode] as [String: Any]
                    Tracker.track(event: SysAnalyticsExposureName.explodTypeGoodsList.rawValue, properties: exposureParams)
                }
            }
        }
    }
}
