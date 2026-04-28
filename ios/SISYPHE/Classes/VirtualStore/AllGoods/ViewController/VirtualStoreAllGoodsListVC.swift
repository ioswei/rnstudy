//
//  VSAllGoodsListVC.swift
//  SISYPHE
//
//  Created by AWL on 2021/8/12.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//  镜像店全部商品


import class RxSwift.Observable
import protocol RxSwift.ReactiveCompatible
import UIKit


class VirtualStoreAllGoodsListVC: SBaseViewController {
    
    var toolBarStyle: StoreToolBarStyle = .conventional
    private let viewModel = StoreGoodsClassificationViewModel()
    ///站点编码 "HDQB01"
    var stationCode: String = ""
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.viewLayout()
        //测试数据
        //        self.stationCode = "HDQB01"
        //        self.currentZoneDetail = "A"
        self.bind()
        self.pageViewName = "镜像店全部商品"
    }
    
    lazy var headerView = UIView().then { (view) in
        view.backgroundColor = .xFAFAFA
    }
    
    // MARK: Properties
    lazy var sortView = ResultGoodsSortView()
    lazy var goodsCollectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.minimumLineSpacing = 16
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.si.collectionViewDefault()
        collectionView.alwaysBounceVertical = true
        if toolBarStyle == .conventional || toolBarStyle == .travelCustom {
            collectionView.backgroundColor = .xFAFAFA
            layout.sectionInset = UIEdgeInsets(top: 6, left: 16, bottom: 16, right: 16)
        } else {
            collectionView.backgroundColor = .xFAFAFA
            layout.sectionInset = UIEdgeInsets(top: 16, left: 16, bottom: 16, right: 16)
        }
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.register(cellWithClass: StoreGoodsListCell.self)
        collectionView.accessibilityValue = kContentListValue
        collectionView.empty_verticalOffset = -40
        collectionView.contentInset = UIEdgeInsets.zero
        return collectionView
    }()
    
    func refresh(firstPage: Bool = true) {
        
        self.viewModel.fetchAllGoodsList(firstPage: firstPage, showsLoading: false, stationCode: self.stationCode)
    }
    
    func viewLayout() {
        self.customNavBarView.isHidden = true
        
        if toolBarStyle == .conventional || toolBarStyle == .travelCustom {
            self.view.backgroundColor = .xFAFAFA
        } else {
            self.view.backgroundColor = .xCCCCCC
        }
        
        self.view.addSubview(self.headerView)
        self.headerView.snp.makeConstraints { (maker) in
            maker.top.left.right.equalToSuperview()
            maker.height.equalTo(46)
        }
        
        self.headerView.addSubview(self.sortView)
        self.sortView.snp.remakeConstraints { (maker) in
            maker.edges.equalToSuperview()
        }
        
        self.view.addSubview(self.goodsCollectionView)
        self.goodsCollectionView.snp.makeConstraints { (maker) in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(self.headerView.snp.bottom)
            maker.width.equalToSuperview()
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
            //埋点
            if self?.viewModel.sortGoodsType.value == .priceAsc ||
                self?.viewModel.sortGoodsType.value == .priceAsc {
                Tracker.track(event: SysAnalyticsVirtualStoreDetailsEventName.xxfallgoods_price.rawValue)
            } else if self?.viewModel.sortGoodsType.value == .volume {
                Tracker.track(event: SysAnalyticsVirtualStoreDetailsEventName.xxfallgoods_sales.rawValue)
            } else {
                Tracker.track(event: SysAnalyticsVirtualStoreDetailsEventName.xxfallgoods_default.rawValue)
            }
        }).disposed(by: self.rx.disposeBag)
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
        
        let params = ["goodsIndex": "\(indexPath.item)", "spuCode": model.spuCode]
        Tracker.track(event: SysAnalyticsVirtualStoreDetailsEventName.xxfallgoods_goods_cart.rawValue, properties: params)
    }
    
}

extension VirtualStoreAllGoodsListVC: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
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
        
        let model = GoodsLinkModel(spuType: item.spuType, spuCode: item.spuCode, sourcePage: "镜像店全部商品页",stationCode: ShareData.instance.stationCode)
        QLink.linkGoodsVC(from: model)
        
        //埋点
        let params = ["goodsIndex": "\(indexPath.item)", "spuCode": item.spuCode]
        Tracker.track(event: SysAnalyticsVirtualStoreDetailsEventName.xxfallgoods_goods.rawValue, properties: params)
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        let item = self.viewModel.dataGoodsListVariable.value.list?[indexPath.item]
        return StoreGoodsListCell.cellSize(goodsModel: item)
    }
}
