//
//  GoodsGroupVC.swift
//  SISYPHE
//
//  Created by trimaximus on 2022/5/17.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen

import UIKit
import RxCocoa
import SnapKit
import SwifterSwift
import Then
import MJRefresh


class GoodsGroupVC: SBaseViewController {
    // 排序数组
    var sortArray = [SortType.normal, SortType.priceAsc, SortType.priceDesc, SortType.volume]
    
    enum ListType {
        /// 商品组
        case group
        /// 品管推荐
        case recommend
    }
    
    //    lazy var headerView = UIView().then { (view) in
    //        view.backgroundColor = .xFAFAFA
    //        view.addSubview(self.sortView)
    //        self.sortView.snp.makeConstraints { make in
    //            make.edges.equalToSuperview()
    //        }
    //    }
    
    //    lazy var sortView = ResultGoodsSortView()
    // MARK: Properties
    lazy var sortView:GoodsSortHeader = GoodsSortHeader().then { sortView in
        sortView.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: 50)
        //        sortView.thirdCategroyButton.isHidden = true
        sortView.hiddenAllTitle(isHidden: true)
    }
    
    lazy var collectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.minimumLineSpacing = 0
        //        layout.estimatedItemSize = GoodsResultItemCell.cellSize()
        //        layout.itemSize = GoodsResultItemCell.cellSize()
        //        layout.sectionInset = UIEdgeInsets(top: 2, left: 16, bottom: 0, right: 16)
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.si.collectionViewDefault()
        collectionView.alwaysBounceVertical = true
        collectionView.backgroundColor = UIColor(hex: 0xFAFAFA)
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.register(cellWithClass: GoodsResultItemCell.self)
        collectionView.register(supplementaryViewOfKind: UICollectionView.elementKindSectionHeader, withClass: UICollectionReusableView.self)
        return collectionView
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
    
    /// 多条件筛选
    lazy var moreFilterView: FilterGoodsRightView = {
        let view = FilterGoodsRightView()
        return view
    }()
    
    private var filterSortSelectIndex = 0
    
    var groupId = "" {
        didSet {
            self.viewModel.groupId = self.groupId
        }
    }
    var listType = ListType.group {
        didSet {
            self.viewModel.listType = self.listType
        }
    }
    
    let viewModel = GoodsGroupViewModel()
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.customNavBarView.setCartCount(CartCountRefreshManager.instance.cartCountVariable.value)
        self.view.addSubviews([ self.collectionView])
        self.view.addSubview(self.sortView)
        self.sortView.snp.makeConstraints { make in
            make.leading.trailing.equalToSuperview()
            make.top.equalTo(self.customNavBarView.snp.bottom)
            make.height.equalTo(50)
        }
        self.collectionView.snp.makeConstraints { make in
            make.leading.trailing.bottom.equalToSuperview()
            make.top.equalTo(self.sortView.snp.bottom)
        }
        
        self.bind()
        self.customNavBarView.barRightStyle = .iconCart
    }
    
    func bind() {
        self.collectionView.si.addPullToRefresh { [weak self] in
            self?.viewModel.queryGoodsList(refresh: true)
        }
        self.collectionView.si.addInfiniteScrolling { [weak self] in
            self?.viewModel.queryGoodsList()
        }
        self.collectionView.emptyTapBlock = { [weak self] in
            self?.viewModel.queryGoodsList(refresh: true)
        }
        self.viewModel.resultObject.subscribe(onNext: { [weak self] action in
            switch action {
            case .refresh(_):
                self?.collectionView.si.reloadData(.empty, nil, "暂无内容，先看看别的吧")
            case .failed:
                self?.collectionView.si.reloadData(.faild, nil, "页面找不到了 商品列表已失效")
            case .lost:
                self?.collectionView.si.reloadData(.lost)
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)
        
        CartCountRefreshManager.instance.cartCountVariable.subscribe(onNext: { [weak self] count in
            guard let self = self else { return }
            self.customNavBarView.setCartCount(count)
        }).disposed(by: self.rx.disposeBag)
        
        self.viewModel.groupRelay.subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            self.collectionView.si.reloadDataWithStyle()
        }).disposed(by: self.rx.disposeBag)
        self.viewModel.refreshStatus.skip(1).subscribe(onNext: { [weak self] status in
            switch status {
            case .endHeaderRefresh:
                self?.collectionView.mj_header?.endRefreshing()
            case .endFooterRefresh:
                self?.collectionView.mj_footer?.endRefreshing()
            case .noMoreData:
                self?.collectionView.mj_footer?.endRefreshingWithNoMoreData()
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)
        self.viewModel.queryGoodsList(refresh: true)
        
        
        // 赛选条件
        /// 排序
        self.sortView.sortAction = {[weak self] (sender) in
            guard let self = self else { return }
            let rect = sender.superview?.convert(sender.frame, to: self.view) ?? .zero
            self.filterSortView.ponit = CGPoint(x: rect.minX + rect.width/2, y: rect.minY + rect.height)
            if let contentView = self.filterSortView.contentView as? FilterCurveDefaultSortView {
                contentView.selectIndex = self.filterSortSelectIndex
            }
            self.filterSortView.show()
        }
        
        /// 更多条件
        self.sortView.filterAction = {[weak self] in
            guard let self = self else { return }
            self.moreFilterView.show()
        }
        
        /// 排序弹窗
        if let contentView = self.filterSortView.contentView as? FilterCurveDefaultSortView {
            contentView.selectAccomplishBlock = {[weak self] (index) in
                guard let self = self else { return }
                self.filterSortSelectIndex = index
                self.viewModel.sortType.accept(self.sortArray[index])
                // 更新数据
                self.sortView.selSortBySortType(type: self.sortArray[index])
                self.viewModel.queryGoodsList(refresh: true)
                self.filterSortView.dismiss()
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
                self.viewModel.queryGoodsList(refresh: true)
            }
            
            if goodsFilterTypeEnums.count == 0 && lowPrice.isEmpty && highPrice.isEmpty {
                self.sortView.moreButton.isSelected = false
            } else {
                self.sortView.moreButton.isSelected = true
            }
        }
    }
    
    override func rightAction() {
        if QLink.hasJumpLogin() {
            self.navigationController?.pushViewController(CartVC(), animated: true)
        }
    }
    
    func showSKUSelectionView(at indexPath: IndexPath) {
        guard let model = self.viewModel.groupRelay.value.list?[indexPath.item] else { return }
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
    
}

extension GoodsGroupVC: UICollectionViewDataSource, UICollectionViewDelegate, UICollectionViewDelegateFlowLayout {
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return self.viewModel.groupRelay.value.list?.count ?? 0
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: GoodsResultItemCell.self, for: indexPath)
        cell.containerView.isOperatorAdvertise = true
        cell.containerView.type = self.viewModel.styleTypeRelay.value == 1 ? .combined : .cultural
        if let model = self.viewModel.groupRelay.value.list?[indexPath.item] {
            cell.config(model: model)
            cell.cartClosure = { [weak self] actionCell in
                if QLink.hasJumpLogin() {
                    guard let `self` = self,
                          let actionIndexPath = self.collectionView.indexPath(for: actionCell)
                    else { return }
                    self.showSKUSelectionView(at: actionIndexPath)
                }
            }
        } else {
            cell.cartClosure = nil
        }
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        guard let model = self.viewModel.groupRelay.value.list?[indexPath.item] else { return }
        
        
        let vcModel = GoodsLinkModel(spuType: model.spuType, spuCode: model.spuCode, sourcePage: "商品组商品列表页")
        QLink.linkGoodsVC(from: vcModel)
        
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        if self.viewModel.styleTypeRelay.value == 1 {
            //混排
            if let model = self.viewModel.groupRelay.value.list?[indexPath.item] {
                return GoodsResultItemCell.cellCombinedSize(spuType: model.spuType)
            } else {
                return GoodsResultItemCell.cellSize()
            }
        } else {
            //仅仅文创
            return GoodsResultItemCell.cellOnlyCulturalSize()
        }
    }
    
    //    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, referenceSizeForHeaderInSection section: Int) -> CGSize {
    //        return self.sortView.frame.size
    //    }
    //
    //    func collectionView(_ collectionView: UICollectionView, viewForSupplementaryElementOfKind kind: String, at indexPath: IndexPath) -> UICollectionReusableView {
    //        if kind == UICollectionView.elementKindSectionHeader {
    //            let header = collectionView.dequeueReusableSupplementaryView(ofKind: kind, withClass: UICollectionReusableView.self, for: indexPath)
    //            return header
    //        }
    //        return UICollectionReusableView()
    //    }
}
