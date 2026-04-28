//
//  WinWillNewBookVC.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/6/1.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import class RxSwift.Observable
import protocol RxSwift.ReactiveCompatible
import UIKit
import SnapKit
import Then


class WinWillNewBookVC: SBaseViewController {
    var toolBarStyle: StoreToolBarStyle = .concept
    override func viewDidLoad() {
        super.viewDidLoad()
        self.viewLayout()
        self.bind()
        self.pageViewName = "问闻书店新书列表页"
    }
    
    func refresh(firstPage: Bool = true) {
        self.viewModel.fetchStoreGoodsList(firstPage: firstPage,
                                           showsLoading: false,
                                           frontCategoryCode: self.frontCategoryCode,
                                           stationCode: self.stationCode,
                                           currentZoneDetail:self.currentZoneDetail,
                                           type: self.type)
    }
    
    func viewLayout() {
        if self.toolBarStyle == .concept {
            self.goodsCollectionView.backgroundColor = .xF5F5F5
            self.sortView.backgroundColor = .xF5F5F5
        } else {
            self.goodsCollectionView.backgroundColor = .xFAFAFA
            self.sortView.backgroundColor = .xFAFAFA
        }
        self.customNavBarView.isHidden = true
        self.view.backgroundColor = .xFAFAFA
        self.view.addSubview(self.headerView)
        self.headerView.snp.makeConstraints { (maker) in
            maker.top.leading.trailing.equalToSuperview()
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
    
    lazy var headerView = UIView().then { (view) in
        view.backgroundColor = .xF5F5F5
    }
    
    // MARK: Properties
    lazy var sortView = ResultGoodsSortView().then { view in
        view.backgroundColor = .xF5F5F5
    }
    lazy var goodsCollectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.minimumLineSpacing = 16
        layout.sectionInset = UIEdgeInsets(top: 6, left: 16, bottom: 16, right: 16)
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.si.collectionViewDefault()
        collectionView.alwaysBounceVertical = true
        collectionView.backgroundColor = .xF5F5F5
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.register(cellWithClass: StoreGoodsListCell.self)
        collectionView.accessibilityValue = kContentListValue
        
        return collectionView
    }()
    private let viewModel = StoreGoodsClassificationViewModel()
    ///站点编码
    var stationCode: String?
    ///类型 1区位 2前台类目 3标签
    private var type: Int = 1
    ///区位编号code ,
    var currentZoneDetail: String?
    ///前台类目code
    var frontCategoryCode: String?
}

extension WinWillNewBookVC: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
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
        guard let goodsModel = self.viewModel.dataGoodsListVariable.value.list?[indexPath.item] else { return }
        
        let model = GoodsLinkModel(spuType: goodsModel.spuType, spuCode: goodsModel.spuCode, sourcePage: "镜像店商品列表页",stationCode: ShareData.instance.stationCode)
        QLink.linkGoodsVC(from: model)
        
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        let item = self.viewModel.dataGoodsListVariable.value.list?[indexPath.item]
        return StoreGoodsListCell.cellSize(goodsModel: item)
    }
}

