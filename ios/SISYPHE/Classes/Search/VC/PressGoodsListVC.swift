//
//  PressGoodsListVC.swift
//  SISYPHE
//
//  Created by Somer.King on 2022/12/14.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import MJRefresh
import RxCocoa
import protocol RxSwift.ReactiveCompatible
import SnapKit
import SwifterSwift
import Then
import UIKit

class PressGoodsListVC: SBaseViewController {
    lazy var headerView = UIView().then { view in
        view.backgroundColor = .xFAFAFA
    }
    
    lazy var sortView = ResultGoodsSortView()
    lazy var pressLabel = UILabel().then { label in
        label.qk.setProperty(font: .sBold22, title: "人民文学出版社", fontColor: .black)
        label.textAlignment = .center
        label.numberOfLines = 2
    }
    
    lazy var pressTagLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(15.fit), title: "出版社", fontColor: .black)
        label.textAlignment = .center
    }
    
    lazy var collectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.minimumLineSpacing = 0
        layout.sectionInset = UIEdgeInsets(top: 2, left: 0, bottom: 0, right: 0)
        
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.si.collectionViewDefault()
        collectionView.alwaysBounceVertical = true
        collectionView.backgroundColor = UIColor(hex: 0xFAFAFA)
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.register(cellWithClass: GoodsResultItemCell.self)
        collectionView.accessibilityValue = kContentListValue
        return collectionView
    }()
    
    var pressName = "" {
        didSet {
            pressLabel.text = pressName
            self.viewModel.pressName = self.pressName
        }
    }
    
    var pressType = "" {
        didSet {
            pressTagLabel.text = pressType
            self.viewModel.pressType = self.pressType
        }
    }
    
    let viewModel = PressViewModel()
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.customNavBarView.backgroundColor = .clear
        setupUI()
        self.bind()
    }
    
    func setupUI() {
        self.view.insertSubview(self.headerView, at: 0)
        
        headerView.addSubview(self.sortView)
        self.sortView.snp.makeConstraints { make in
            make.bottom.left.right.equalToSuperview()
            make.height.equalTo(50)
        }
        
        let backImageView = UIImageView(image: UIImage(named: "press_topbackInfo"))
        headerView.addSubview(backImageView)
        backImageView.snp.makeConstraints { make in
            make.left.top.right.equalToSuperview()
            make.bottom.equalTo(self.sortView.snp.top)
        }
        
        headerView.addSubviews([pressLabel, pressTagLabel])
        
        pressLabel.snp.makeConstraints { make in
            make.left.equalTo(20)
            make.right.equalTo(-20)
            make.top.equalTo(74)
        }
        
        pressTagLabel.snp.makeConstraints { make in
            make.left.equalTo(20)
            make.right.equalTo(-20)
            make.top.equalTo(pressLabel.snp.bottom).offset(8)
            make.bottom.equalTo(self.sortView.snp.top).offset(-30)
        }
        
        self.view.addSubviews([self.collectionView])
        self.headerView.snp.makeConstraints { make in
            make.leading.trailing.top.equalToSuperview()
        }
        self.collectionView.snp.makeConstraints { make in
            make.leading.trailing.bottom.equalToSuperview()
            make.top.equalTo(self.headerView.snp.bottom)
        }
    }
    
    func bind() {
        self.collectionView.si.addPullToRefresh { [weak self] in
            self?.viewModel.queryGoodsList(refresh: true)
        }
        self.collectionView.si.addInfiniteScrolling { [weak self] in
            self?.viewModel.queryGoodsList()
        }
        self.sortView.sortType.skip(1).subscribe(onNext: { [weak self] type in
            self?.viewModel.sortType.accept(type)
            self?.viewModel.queryGoodsList(refresh: true)
        }).disposed(by: self.rx.disposeBag)
        self.viewModel.resultObject.subscribe(onNext: { [weak self] action in
            switch action {
            case let .refresh(sender):
                if let count = sender as? Int {
                    self?.customNavBarView.setCartCount(count)
                } else {
                    self?.collectionView.si.reloadDataWithStyle(.empty, "暂无内容，先看看别的吧")
                }
            case .failed:
                self?.collectionView.si.reloadDataWithStyle(.empty, "页面找不到了 商品列表已失效")
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)
        self.viewModel.groupRelay.subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            self.collectionView.si.reloadDataWithStyle()
            self.sortView.isHidden = self.viewModel.groupRelay.value.list?.isEmpty ?? true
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

extension PressGoodsListVC: UICollectionViewDataSource, UICollectionViewDelegate, UICollectionViewDelegateFlowLayout {
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return viewModel.groupRelay.value.list?.count ?? 0
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: GoodsResultItemCell.self, for: indexPath)
        cell.containerView.isOperatorAdvertise = true
        if let model = viewModel.groupRelay.value.list?[indexPath.item] {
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
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        if let model = viewModel.groupRelay.value.list?[indexPath.item] {
            return GoodsResultItemCell.cellCombinedSize(spuType: model.spuType)
        } else {
            return GoodsResultItemCell.cellSize()
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        guard let model = viewModel.groupRelay.value.list?[indexPath.item] else { return }
        let vcModel = GoodsLinkModel(spuType: model.spuType, spuCode: model.spuCode, sourcePage: "")
        QLink.linkGoodsVC(from: vcModel)
    }
}
