//
//  SearchHotViewController.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/10/13.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.Observable
import protocol RxSwift.ReactiveCompatible
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen

import UIKit

class SearchHotViewController: SBaseViewController {
    override func viewDidLoad() {
        super.viewDidLoad()
        self.viewLayout()
        self.bind()
    }
    
    func viewLayout() {
        self.customTitle = "热门推荐"
        self.view.addSubview(self.goodsCollectionView)
        self.goodsCollectionView.snp.makeConstraints { maker in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(NavBarHeight)
        }
    }
    
    func bind() {
        self.searchViewModel.getHotSearch()
        self.searchViewModel.dataHotSearchList.asDriver().drive(onNext: { [weak self] _ in
            self?.goodsCollectionView.si.reloadDataWithStyle()
        }).disposed(by: rx.disposeBag)
        
        self.goodsCollectionView.si.addInfiniteScrolling { [weak self] in
            self?.searchViewModel.getHotSearch()
        }
        
        self.goodsCollectionView.si.addPullToRefresh { [weak self] in
            self?.searchViewModel.getHotSearch(true)
        }
        
        self.searchViewModel.refreshStatus.asObservable().subscribe(
            onNext: { [weak self] status in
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
            }).disposed(by: rx.disposeBag)
    }
    
    func showSKUSelectionView(at indexPath: IndexPath) {
        let model = self.searchViewModel.dataHotSearchList.value[indexPath.item]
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
    
    var sortView = ResultGoodsSortView()
    
    lazy var goodsCollectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.minimumLineSpacing = 16
        layout.headerReferenceSize = CGSize(width: QWidthScreen, height: 16)
        layout.itemSize = CGSize(width: QWidthScreen, height: 121 + 24)
        layout.sectionInset = UIEdgeInsets(top: 0, left: 0, bottom: QHeightBottom, right: 0)
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.si.collectionViewDefault()
        collectionView.backgroundColor = UIColor(hex: 0xFAFAFA)
        collectionView.alwaysBounceVertical = true
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.register(cellWithClass: HotSearchGoodsResultItemCell.self)
        collectionView.accessibilityValue = kContentListValue
        
        return collectionView
    }()
    
    let searchViewModel = SearchViewModel()
}

extension SearchHotViewController: UICollectionViewDataSource, UICollectionViewDelegate {
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return (self.searchViewModel.dataHotSearchList.value.count >= 99 ? 99 : self.searchViewModel.dataHotSearchList.value.count)
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: HotSearchGoodsResultItemCell.self, for: indexPath)
        let model = self.searchViewModel.dataHotSearchList.value[indexPath.item]
        cell.config(model: model, row: indexPath.row)
        cell.cartButton.rx.tap.subscribe(onNext: { _ in
            if !SiSYPHEAuth.isSignIn {
                QLink.linkLogin()
                return
            }
            self.showSKUSelectionView(at: indexPath)
        }).disposed(by: cell.disposeBag)
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        let item = self.searchViewModel.dataHotSearchList.value[indexPath.item]
        
        let vcModel = GoodsLinkModel(spuType: item.spuType, spuCode: item.spuCode, sourcePage: "搜索结果页")
        QLink.linkGoodsVC(from: vcModel)
    }
}
