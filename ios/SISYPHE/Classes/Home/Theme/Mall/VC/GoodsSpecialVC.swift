//
//  GoodsSpecialVC.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/4/29.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import class RxSwift.Observable
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightBottom
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen

import UIKit


/// 接口请求 1结果查询queryAppLabelList 2结果查询listbycategory
enum GoodsSpecialQueryAppType: Int, HandyJSONEnum {
    case normal = 1 //queryAppLabelList
    case sub = 2 // listbycategory
}

class GoodsSpecialVC: SBaseViewController {
    private let viewModel: GoodsSpecialViewModel = GoodsSpecialViewModel()
    override func viewDidLoad() {
        super.viewDidLoad()
        self.isHiddenCustomNavBarView = true
        self.viewLayout()
        self.bind()
    }
    
    ///前台类目code
    var frontCategoryCode: String?
    ///标签类型 1结果查询queryAppLabelList 2结果查询listbycategory
    var tagType: GoodsSpecialQueryAppType = .normal
    
    var type: GoodsSpecialType = .recommended
    func viewLayout() {
        self.view.addSubview(self.sortView)
        self.sortView.snp.remakeConstraints { (maker) in
            //            maker.top.equalTo(NavBarHeight)
            maker.top.leading.right.equalToSuperview()
            maker.height.equalTo(54)
        }
        self.view.addSubview(self.goodsCollectionView)
        self.goodsCollectionView.snp.makeConstraints { (maker) in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(self.sortView.snp.bottom)
        }
        
        switch self.type {
        case .goodBook:
            Tracker.track(event: SysAnalyticsWinWillEventName.xxfstorebook_corner.rawValue)
        case .latest:
            Tracker.track(event: SysAnalyticsWinWillEventName.xxfstorebook_new.rawValue)
        case .timeLimit:
            Tracker.track(event: SysAnalyticsWinWillEventName.xxfstorebook_sale.rawValue)
        default:
            break
        }
    }
    
    func refresh(firstPage: Bool = true) {
        self.viewModel.searchGoodsList(firstPage: true, type: self.type, queryType: self.tagType, cateTypeCode: self.frontCategoryCode ?? "")
    }
    
    func bind() {
        self.viewModel.dataGoodsVariable.asDriver().drive(onNext: { [weak self](model) in
            guard let self = self else { return }
            self.goodsCollectionView.si.reloadDataWithStyle()
            DispatchQueue.main.async {
                if model.pageNum == 1 {
                    self.goodsCollectionView.contentOffset.y = 0
                }
            }
            self.scrollViewDidEndDecelerating(self.goodsCollectionView)
        }).disposed(by: rx.disposeBag)
        
        self.sortView.sortType.asDriver().drive(onNext: { [weak self](model) in
            guard let self = self else { return }
            self.viewModel.sortGoodsType.accept(model)
            self.viewModel.searchGoodsList(firstPage: true, type: self.type, queryType: self.tagType, cateTypeCode: self.frontCategoryCode ?? "")
        }).disposed(by: self.rx.disposeBag)
        
        /// collection about
        self.goodsCollectionView.si.addInfiniteScrolling { [weak self] in
            guard let self = self else { return }
            self.viewModel.searchGoodsList(firstPage: false, type: self.type, queryType: self.tagType, cateTypeCode: self.frontCategoryCode ?? "")
        }
        
        self.goodsCollectionView.si.addPullToRefresh { [weak self] in
            guard let self = self else { return }
            self.viewModel.searchGoodsList(firstPage: true, type: self.type, queryType: self.tagType, cateTypeCode: self.frontCategoryCode ?? "")
        }
        
        self.viewModel.refreshStatus.asObservable().subscribe(onNext: { [weak self] (status) in
            switch status {
            case .endHeaderRefresh:
                self?.goodsCollectionView.si.closeLoading()
                self?.goodsCollectionView.si.closeLoading(false, false)
            case .endFooterRefresh:
                self?.goodsCollectionView.si.closeLoading()
            case .noMoreData:
                self?.goodsCollectionView.si.closeLoading(true, false)
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)
    }
    
    func showSKUSelectionView(at indexPath: IndexPath) {
        guard let model = self.viewModel.dataGoodsVariable.value.list?[indexPath.item] else { return }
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
    
    // MARK: - Properties
    lazy var sortView: ResultGoodsSortView = {
        let sortView = ResultGoodsSortView()
        sortView.sortViewType =  SortViewType.goods
        return sortView
    }()
    
    lazy var goodsCollectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.minimumLineSpacing = 0
        //        layout.estimatedItemSize = GoodsResultItemCell.cellSize()
        //        layout.itemSize = GoodsResultItemCell.cellSize()
        layout.sectionInset = UIEdgeInsets(top: 0, left: 0, bottom: QHeightBottom, right: 0)
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.si.collectionViewDefault()
        collectionView.backgroundColor = UIColor(hex: 0xFAFAFA)
        collectionView.alwaysBounceVertical = true
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.empty_verticalOffset = -40
        collectionView.register(cellWithClass: GoodsResultItemCell.self)
        collectionView.accessibilityValue = kContentListValue
        return collectionView
    }()
}

extension GoodsSpecialVC: UICollectionViewDataSource, UICollectionViewDelegate, UICollectionViewDelegateFlowLayout {
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return self.viewModel.dataGoodsVariable.value.list?.count ?? 0
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: GoodsResultItemCell.self, for: indexPath)
        cell.containerView.isOperatorAdvertise = true
        if let goods = self.viewModel.dataGoodsVariable.value.list {
            cell.config(model: goods[indexPath.row])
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
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize { 
        if let goods = self.viewModel.dataGoodsVariable.value.list {
            let model = goods[indexPath.row]
            return GoodsResultItemCell.cellCombinedSize(spuType: model.spuType)
        }
        return GoodsResultItemCell.cellSize()
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        guard let item = self.viewModel.dataGoodsVariable.value.list?[indexPath.item] else { return }
        
        let vcModel = GoodsLinkModel(spuType: item.spuType, spuCode: item.spuCode, sourcePage: "运营推荐商品列表页")
        QLink.linkGoodsVC(from: vcModel)
        
        let clickParams = ["spuCode": item.spuCode, "index": indexPath.item] as [String: Any]
        switch self.type {
        case .goodBook:
            Tracker.track(event: SysAnalyticsWinWillEventName.xxfcornergood_goods.rawValue, properties: clickParams)
        case .latest:
            Tracker.track(event: SysAnalyticsWinWillEventName.xxfnewgood_goods.rawValue, properties: clickParams)
        case .timeLimit:
            Tracker.track(event: SysAnalyticsWinWillEventName.xxfsale_goods.rawValue, properties: clickParams)
        default:
            break
        }
    }
    
    func scrollViewDidEndDragging(_ scrollView: UIScrollView, willDecelerate decelerate: Bool) {
        if decelerate == false {
            self.scrollViewDidEndDecelerating(scrollView)
        }
    }
    
    func scrollViewDidEndDecelerating(_ scrollView: UIScrollView) {
        let visibleCells = self.goodsCollectionView.visibleCells
        for subCell in visibleCells where object_getClass(subCell) == GoodsResultItemCell.self {
            let count = self.viewModel.dataGoodsVariable.value.list?.count ?? 0
            if let indexPath = self.goodsCollectionView.indexPath(for: subCell), indexPath.item <= count - 1 {
                let model = self.viewModel.dataGoodsVariable.value.list?[indexPath.item]
                let exposureParams = ["index": indexPath.row, "spuCode": model?.spuCode ?? ""] as [String: Any]
                switch self.type {
                case .goodBook:
                    Tracker.track(event: SysAnalyticsWinWillEventName.xxfcornergood_explod_goods.rawValue, properties: exposureParams)
                case .latest:
                    Tracker.track(event: SysAnalyticsWinWillEventName.xxfnewgood_explod_goods.rawValue, properties: exposureParams)
                case .timeLimit:
                    Tracker.track(event: SysAnalyticsWinWillEventName.xxfsale_explod_goods.rawValue, properties: exposureParams)
                default:
                    break
                }
            }
        }
    }
}

