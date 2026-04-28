//
//  ChildrenSubRankListVC.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/11/7.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.Observable
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen

import UIKit
import JXSegmentedView


class ChildrenSubRankListVC: UIViewController {
    
    // VM
    var viewModel = ChildrenViewModel()
    
    var dataSource = [GoodsResultModel]()
    
    override func viewDidLoad() {
        super.viewDidLoad()
        
        view.addSubview(collectionView)
        collectionView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        bind()
    }
    
    lazy var collectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.minimumLineSpacing = 12
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.contentInset = UIEdgeInsets.init(top: 12, left: 0, bottom: QHeightBottom, right: 0)
        collectionView.si.collectionViewDefault()
        collectionView.backgroundColor = .xF7F7F7
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.alwaysBounceVertical = true
        collectionView.register(cellWithClass: ChildrenSubRankListCell.self)
        collectionView.accessibilityValue = kContentListValue
        return collectionView
    }()
    
    func showSKUSelectionView(at indexPath: IndexPath) {
        let model = dataSource[indexPath.item]
        //        if let lifeModel = model.lifeModel {
        //            SKUComponent.show(from: self.si.getCurrentVC(), lifeModel: lifeModel, actionStyle: .cart)
        //        } else {
        //            SKUComponent.show(from: self.si.getCurrentVC(), spuCode: model.spuCode, actionStyle: .cart, lifeModelLoaded: { loadLifeModel in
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
    
    func refresh(isRefresh: Bool = true) {
        self.viewModel.queryChildrenSubRankDetail(refresh: isRefresh)
    }
    
    func bind() {
        
        self.viewModel.childrenSubRankDetailRelay.subscribe(onNext: { [weak self] result in
            guard let self = self else { return }
            
            if let list = result.list {
                self.dataSource = list
            }
            self.collectionView.si.reloadDataWithStyle()
            
        }).disposed(by: self.rx.disposeBag)
        
        // 刷新
        self.collectionView.si.addInfiniteScrolling { [weak self] in
            guard let self = self else { return }
            self.refresh(isRefresh: false)
        }
        
        self.collectionView.si.addPullToRefresh { [weak self] in
            guard let self = self else { return }
            self.refresh()
        }
        
        self.viewModel.refreshStatus.asObservable().subscribe(onNext: { [weak self] (status) in
            self?.collectionView.si.reloadDataWithStyle()
            switch status {
            case .endHeaderRefresh:
                self?.collectionView.si.closeLoading()
                self?.collectionView.si.closeLoading(false, false)
                DispatchQueue.main.async {
                    self?.collectionView.setContentOffset(CGPoint.init(x: 0, y: -16), animated: false)
                }
            case .endFooterRefresh:
                self?.collectionView.si.closeLoading()
            case .noMoreData:
                self?.collectionView.si.closeLoading(true, false)
            default:
                break
            }
            
        }).disposed(by: self.rx.disposeBag)
        
        self.viewModel.toastObject.subscribe(onNext: { (msg) in
            QToast(message: msg)
        }).disposed(by: self.rx.disposeBag)
        
    }
}

extension ChildrenSubRankListVC: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return dataSource.count
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: ChildrenSubRankListCell.self, for: indexPath)
        cell.config(model: dataSource[indexPath.item])
        // 购物车加购
        cell.cartClosure = { [weak self] actionCell in
            if QLink.hasJumpLogin() {
                guard let `self` = self,
                      let actionIndexPath = self.collectionView.indexPath(
                        for: actionCell
                      )
                else { return }
                self.showSKUSelectionView(at: actionIndexPath)
            }
        }
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        return CGSize(width: QWidthScreen - 32, height: 130)
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        
        let goods = dataSource[indexPath.item]
        
        // 跳转
        QNewLinkType.APP_INNER_GOOD_DETAIL.linkJump(name: goods.appShowName, skipValue: goods.spuCode, subSkipType: goods.spuType, pageName: "少儿馆页")
    }
}

extension ChildrenSubRankListVC: JXSegmentedListContainerViewListDelegate {
    func listView() -> UIView {
        return self.view
    }
}
