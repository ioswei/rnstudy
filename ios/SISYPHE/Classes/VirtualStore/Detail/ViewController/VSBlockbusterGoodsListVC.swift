//
//  VSBlockbusterGoodsListVC.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/8/18.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.Observable
import protocol RxSwift.ReactiveCompatible
import var SiSYPHEBase.NavBarHeight

import UIKit


class VSBlockbusterGoodsListVC: SBaseViewController {
    var layoutItemModel: StoreInfoLayoutItemModel = StoreInfoLayoutItemModel()
    override func viewDidLoad() {
        super.viewDidLoad()
        self.viewLayout()
        self.customTitle = "重磅单品"
        self.pageViewName = "重磅单品列表页面"
        self.bind()
    }
    
    func viewLayout() {
        self.view.addSubview(self.sortView)
        self.sortView.snp.remakeConstraints { (maker) in
            maker.top.equalTo(NavBarHeight)
            maker.leading.right.equalToSuperview()
            maker.height.equalTo(54).priority(.high)
        }
        self.view.addSubview(self.goodsCollectionView)
        self.goodsCollectionView.snp.makeConstraints { (maker) in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(self.sortView.snp.bottom)
        }
        self.loadData(firstPage: true)
    }
    
    func loadData(firstPage: Bool = false) {
        self.viewModel.fetchStoreGoodsList(firstPage: firstPage,
                                           showsLoading: false,
                                           frontCategoryCode: "",
                                           stationCode: self.layoutItemModel.stationCode,
                                           currentZoneDetail: self.layoutItemModel.refCode,
                                           type: self.layoutItemModel.type,
                                           tagCode: "")
    }
    
    func bind() {
        self.goodsCollectionView.si.addInfiniteScrolling { [weak self] in
            guard let self = self else { return }
            self.loadData()
        }
        
        self.goodsCollectionView.si.addPullToRefresh { [weak self] in
            guard let self = self else { return }
            self.loadData(firstPage: true)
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
            self?.loadData(firstPage: true)
        }).disposed(by: self.rx.disposeBag)
    }
    
    func showSKUSelectionView(at indexPath: IndexPath) {
        guard let model = self.viewModel.dataGoodsListVariable.value.list?[indexPath.item] else { return }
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
    let viewModel = StoreGoodsClassificationViewModel()
}

extension VSBlockbusterGoodsListVC: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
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
        
        let vcModel = GoodsLinkModel(spuType: item.spuType, spuCode: item.spuCode, sourcePage: "镜像店商品列表页")
        QLink.linkGoodsVC(from: vcModel)
        
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        let item = self.viewModel.dataGoodsListVariable.value.list?[indexPath.item]
        return StoreGoodsListCell.cellSize(goodsModel: item)
    }
}
