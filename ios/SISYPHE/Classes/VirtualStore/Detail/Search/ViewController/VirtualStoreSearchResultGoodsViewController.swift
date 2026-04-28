//
//  VirtualStoreSearchResultGoodsViewController.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/3/15.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import class RxSwift.Observable
import protocol RxSwift.ReactiveCompatible
import UIKit
import JXSegmentedView


class VirtualStoreSearchResultGoodsViewController: SBaseViewController {
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.viewLayout()
    }
    
    func viewLayout() {
        self.isHiddenCustomNavBarView = true
        self.view.addSubview(self.sortView)
        
        self.sortView.snp.remakeConstraints { (maker) in
            maker.leading.top.right.equalToSuperview()
            maker.height.equalTo(54).priority(.high)
        }
        
        self.view.addSubview(self.goodsCollectionView)
        self.goodsCollectionView.snp.makeConstraints { (maker) in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(self.sortView.snp.bottom)
        }
    }
    
    func bind() {
        self.goodsCollectionView.si.addInfiniteScrolling { [weak self] in
            guard let self = self else { return }
            self.viewModel?.searchStoreNewBook(firstPage: false,
                                               showsLoading: false,
                                               goodsSourceCategory: self.goodsSourceCategory)
        }
        
        self.goodsCollectionView.si.addPullToRefresh { [weak self] in
            guard let self = self else { return }
            self.viewModel?.searchStoreNewBook(firstPage: true,
                                               showsLoading: false,
                                               goodsSourceCategory: self.goodsSourceCategory)
        }
        
        self.goodsCollectionView.mj_footer?.isHidden = true
        self.viewModel?.refreshStatus.asObservable().subscribe(onNext: { [weak self] (status) in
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
            }
        }).disposed(by: self.rx.disposeBag)
        
        if let sortType = self.viewModel?.sortGoodsType {
            self.sortView.sortType.asObservable().bind(to: sortType).disposed(by: self.rx.disposeBag)
            self.viewModel?.sortGoodsType.asObservable().skip(1).subscribe(onNext: { [weak self](flag) in
                if flag == .normal {
                    Tracker.track(event: SysAnalyticsVirtualStoreEventName.xxfgoodssearch_result_good_default.rawValue)
                } else if flag == .priceAsc || flag == .priceDesc {
                    Tracker.track(event: SysAnalyticsVirtualStoreEventName.xxfgoodssearch_result_price.rawValue)
                } else {
                    Tracker.track(event: SysAnalyticsVirtualStoreEventName.xxfgoodssearch_result_sales.rawValue)
                }
                
                self?.viewModel?.searchStoreNewBook(firstPage: true,
                                                    showsLoading: true,
                                                    goodsSourceCategory: self?.goodsSourceCategory ?? .all)
                
            }).disposed(by: self.rx.disposeBag)
        }
        
        self.viewModel?.toastObject.subscribe(onNext: { (msg) in
            QToast(message: msg)
        }).disposed(by: self.rx.disposeBag)
        
        self.filterView.selectSubject.subscribe(onNext: { [weak self] (category) in
            self?.goodsSourceCategory = category
            self?.viewModel?.searchStoreNewBook(firstPage: true,
                                                showsLoading: true,
                                                goodsSourceCategory: self?.goodsSourceCategory ?? .all)
        }).disposed(by: self.rx.disposeBag)
    }
    
    func showSKUSelectionView(at indexPath: IndexPath) {
        guard let model = self.viewModel?.dataGoodsVariable.value.list?[indexPath.item] else { return }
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
        //埋点
        let params = ["index": indexPath.row, "spuCode": model.spuCode] as [String : Any]
        Tracker.track(event: SysAnalyticsVirtualStoreEventName.xxfgoodssearch_result_goods_cart.rawValue, properties: params)
    }
    
    // MARK: - Properties
    lazy var filterView = SearchResultGoodsCategoryFilterView()
    
    lazy var sortView: ResultGoodsSortView = {
        let sortView = ResultGoodsSortView()
        sortView.sortViewType =  SortViewType.goods
        return sortView
    }()
    
    lazy var filterButton: UIButton = {
        let button = UIButton()
        button.setTitle("筛选", for: .normal)
        button.adjustsImageWhenHighlighted = false
        button.setTitleColor(.x7A7A7A, for: .normal)
        button.setImage(R.image.icon_filter(), for: .normal)
        button.si.imagePosition(at: .right, space: 2)
        button.titleLabel?.font = .xRegular(14)
        button.rx.tap.subscribe(onNext: { (_) in
            self.filterView.show(in: self.view)
        }).disposed(by: self.rx.disposeBag)
        return button
    }()
    
    lazy var goodsCollectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.minimumLineSpacing = 16
        layout.sectionInset = UIEdgeInsets(top: 0, left: 16, bottom: 16, right: 16)
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.si.collectionViewDefault()
        collectionView.backgroundColor = UIColor(hex: 0xFAFAFA)
        collectionView.alwaysBounceVertical = true
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.register(cellWithClass: StoreGoodsListCell.self)
        collectionView.accessibilityValue = kContentListValue
        return collectionView
    }()
    // MARK: - Setter
    var goodsSourceCategory: GoodsSourceCategory = .all
    var searchKeywordsChanged: Bool = false
    var viewModel: StoreSearchViewModel? {
        didSet {
            self.bind()
        }
    }
    
}

extension VirtualStoreSearchResultGoodsViewController: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return self.viewModel?.dataGoodsVariable.value.list?.count ?? 0
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: StoreGoodsListCell.self, for: indexPath)
        if let goods = self.viewModel?.dataGoodsVariable.value.list {
            cell.config(model: goods[indexPath.row])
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
        guard let item = self.viewModel?.dataGoodsVariable.value.list?[indexPath.item] else { return }
        
        let vcModel = GoodsLinkModel(spuType: item.spuType, spuCode: item.spuCode, sourcePage: "搜索结果页", stationCode: ShareData.instance.stationCode)
        QLink.linkGoodsVC(from: vcModel)
        
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        let item = self.viewModel?.dataGoodsVariable.value.list?[indexPath.item]
        return StoreGoodsListCell.cellSize(goodsModel: item)
    }
}

extension VirtualStoreSearchResultGoodsViewController: JXSegmentedListContainerViewListDelegate {
    func listView() -> UIView {
        return self.view
    }
}
