//
//  WinWillFeatureVC.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/8/18.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.Observable
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen

import UIKit
import RxCocoa
import SnapKit
import Then


class WinWillFeatureVC: SBaseViewController {
    
    lazy var sortView = ResultGoodsSortView().then { view in
        view.appearance = .dark
        view.backgroundColor = UIColor(hex: 0x050B1B)
        view.sortType.skip(1).subscribe(onNext: { [weak self] type in
            guard let self = self else { return }
            self.viewModel.loadGoodsList(refresh: true, showsLoading: true, sortType: type)
        }).disposed(by: self.rx.disposeBag)
    }
    
    lazy var collectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.minimumLineSpacing = 16
        layout.sectionInset = UIEdgeInsets(top: 16, left: 16, bottom: QHeightBottom + 16, right: 16)
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.si.collectionViewDefault()
        collectionView.accessibilityValue = kContentListValue
        collectionView.alwaysBounceVertical = true
        collectionView.backgroundColor = .xFAFAFA
        collectionView.register(cellWithClass: StoreGoodsListCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.emptyDataSetView { _ in }
        return collectionView
    }()
    
    let viewModel = WinWillFeatureViewModel()
    
    override var preferredStatusBarStyle: UIStatusBarStyle {
        return .lightContent
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.customNavBarView.backgroundColor = UIColor(hex: 0x050B1B)
        self.customNavBarView.tintColor = UIColor(hex: 0xFFF8DD)
        self.customTitle = self.viewModel.type.description
        self.view.addSubview(self.sortView)
        self.sortView.snp.makeConstraints { maker in
            maker.leading.trailing.equalToSuperview()
            maker.top.equalTo(self.customNavBarView.snp.bottom)
            maker.height.equalTo(46)
        }
        self.view.addSubview(self.collectionView)
        self.collectionView.snp.makeConstraints { maker in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(self.sortView.snp.bottom)
        }
        
        self.bind()
    }
    
    func bind() {
        self.collectionView.si.addPullToRefresh { [weak self] in
            guard let self = self else { return }
            self.viewModel.loadGoodsList(refresh: true, sortType: self.sortView.sortType.value)
        }
        self.collectionView.si.addInfiniteScrolling { [weak self] in
            guard let self = self else { return }
            self.viewModel.loadGoodsList(sortType: self.sortView.sortType.value)
        }
        self.viewModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            switch action {
            case .refresh(let sender):
                self.collectionView.si.reloadDataWithStyle()
                if let scrollToTop = sender as? Bool, scrollToTop {
                    DispatchQueue.main.async {
                        self.collectionView.contentOffset = .zero
                    }
                }
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)
        
        self.viewModel.refreshStatus.asObservable().subscribe(onNext: { [weak self] status in
            guard let self = self else { return }
            switch status {
            case .endHeaderRefresh:
                self.collectionView.mj_header?.endRefreshing()
            case .endFooterRefresh:
                self.collectionView.mj_footer?.endRefreshing()
            case .noMoreData:
                self.collectionView.mj_footer?.endRefreshingWithNoMoreData()
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)
        
        self.viewModel.loadGoodsList(refresh: true, showsLoading: false,
                                     sortType: self.sortView.sortType.value)
    }
    
    func showSKUSelectionView(at indexPath: IndexPath) {
        let model = self.viewModel.goodsList[indexPath.item]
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

extension WinWillFeatureVC: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return self.viewModel.goodsList.count
    }
    
    func collectionView(_ collectionView: UICollectionView,
                        cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: StoreGoodsListCell.self, for: indexPath)
        let goods = self.viewModel.goodsList[indexPath.item]
        cell.config(model: goods)
        cell.addToCartClosure = { [weak self] actionCell in
            guard let self = self,
                  let actionIndexPath = self.collectionView.indexPath(for: actionCell)
            else { return }
            if QLink.hasJumpLogin() {
                self.showSKUSelectionView(at: actionIndexPath)
            }
        }
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView,
                        layout collectionViewLayout: UICollectionViewLayout,
                        sizeForItemAt indexPath: IndexPath) -> CGSize {
        let goods = self.viewModel.goodsList[indexPath.item]
        return StoreGoodsListCell.cellSize(goodsModel: goods)
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        let goods = self.viewModel.goodsList[indexPath.item]
        
        let model = GoodsLinkModel(spuType: goods.spuType, spuCode: goods.spuCode, sourcePage: "镜像店商品列表页",stationCode: ShareData.instance.stationCode)
        QLink.linkGoodsVC(from: model)
        
    }
}
