//
//  VirtualStoreMoreNewsVC.swift
//  SISYPHE
//
//  Created by AWL on 2021/8/17.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import UIKit
import SnapKit


class VirtualStoreMoreNewsVC: SBaseViewController {
    
    var viewModel = VirtualStoreNewsViewModel()
    override func viewDidLoad() {
        super.viewDidLoad()
        self.view.backgroundColor = .white
        //        self.view.addSubview(self.titleView)
        //        self.titleView.snp.makeConstraints { (maker) in
        //            maker.leading.trailing.equalToSuperview()
        //            maker.height.equalTo(66)
        //            maker.top.equalTo(QHeightStatus)
        //        }
        
        self.title = "\(viewModel.arrivalDate.replacingOccurrences(of: "-", with: ".")) 上新"
        
        self.view.addSubview(self.goodsCollectionView)
        self.goodsCollectionView.snp.makeConstraints { (maker) in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(self.customNavBarView.snp.bottom)
        }
        
        self.bind()
        self.viewModel.loadNewsDetail()
    }
    
    lazy var goodsCollectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.minimumLineSpacing = 0
        //        layout.estimatedItemSize = GoodsResultItemCell.cellSize()
        //        layout.itemSize = GoodsResultItemCell.cellSize()
        layout.sectionInset = UIEdgeInsets(top: 0, left: 0, bottom: QHeightBottom, right: 0)
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.si.collectionViewDefault()
        collectionView.alwaysBounceVertical = true
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.empty_verticalOffset = -40
        collectionView.register(cellWithClass: StoreGoodsListCell.self)
        collectionView.accessibilityValue = kContentListValue
        collectionView.contentInset = UIEdgeInsets.zero
        return collectionView
    }()
    
    //    lazy var titleView = UIView().then { (view) in
    //        let cancelButton = UIButton()
    //        cancelButton.titleLabel?.font = .xRegular(14)
    //        cancelButton.setTitleColor(.black, for: .normal)
    //        cancelButton.setTitle("取消", for: .normal)
    //        cancelButton.titleEdgeInsets = UIEdgeInsets(top: 3.5, left: 0, bottom: -3.5, right: 0)
    //        cancelButton.rx.tap.subscribe(onNext: { [weak self] (_) in
    //            guard let self = self else { return }
    //            self.leftAction()
    //        }).disposed(by: self.rx.disposeBag)
    //        view.addSubview(cancelButton)
    //        cancelButton.snp.makeConstraints { (maker) in
    //            maker.top.bottom.equalToSuperview()
    //            maker.left.equalTo(8)
    //            maker.width.equalTo(68)
    //        }
    //
    //        let titleLabel = UILabel()
    //        titleLabel.font = .xRegular(16)
    //        titleLabel.textColor = .black
    //        titleLabel.text = "\(viewModel.arrivalDate.replacingOccurrences(of: "-", with: ".")) 上新"
    //        view.addSubview(titleLabel)
    //        titleLabel.snp.makeConstraints { (maker) in
    //            maker.centerY.equalTo(cancelButton).offset(3.5)
    //            maker.centerX.equalToSuperview()
    //        }
    //    }
    
    lazy var navStatusView = UIView().then { view in
        view.backgroundColor = UIColor.white
    }
    
    override var preferredStatusBarStyle: UIStatusBarStyle {
        return .default
    }
    
    func bind() {
        self.viewModel.newsDetailVariable.asDriver().skip(1).drive(onNext: { [weak self](_) in
            guard let self = self else { return }
            self.goodsCollectionView.si.reloadDataWithStyle()
        }).disposed(by: rx.disposeBag)
        goodsCollectionView.si.addInfiniteScrolling { [weak self] in
            guard let self = self else { return }
            self.viewModel.loadNewsDetail()
        }
        
        self.viewModel.refreshStatus.asDriver().skip(1).drive(onNext: { [weak self] staus in
            guard let self = self else { return }
            switch staus {
            case .noMoreData:
                self.goodsCollectionView.si.closeLoading(true, false)
            default:
                self.goodsCollectionView.si.closeLoading(false, false)
            }
        }).disposed(by: rx.disposeBag)
    }
    
    func showSKUSelectionView(at indexPath: IndexPath) {
        let model = self.viewModel.newsDetailVariable.value[indexPath.item]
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
        Tracker.track(event: SysAnalyticsVirtualStoreDetailsEventName.xxfmorenews_goods_cart.rawValue, properties: params)
    }
    
}

extension VirtualStoreMoreNewsVC: UICollectionViewDataSource, UICollectionViewDelegate, UICollectionViewDelegateFlowLayout {
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return self.viewModel.newsDetailVariable.value.count
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        //        let cell = collectionView.dequeueReusableCell(withClass: GoodsResultItemCell.self, for: indexPath)
        //        cell.containerView.isOperatorAdvertise = true
        //        let goods = self.viewModel.newsDetailVariable.value
        //        cell.containerView.activityDisplayAndAdvanceLableView.isShowAdvanceBuy = false //镜像店不展示预售标签
        //        cell.config(model: goods[indexPath.row])
        //        cell.cartClosure = { [weak self] actionCell in
        //            if QLink.hasJumpLogin() {
        //                guard let `self` = self,
        //                      let actionIndexPath = self.goodsCollectionView.indexPath(
        //                        for: actionCell
        //                      )
        //                else { return }
        //                self.showSKUSelectionView(at: actionIndexPath)
        //            }
        //        }
        //        return cell
        
        let cell = collectionView.dequeueReusableCell(withClass: StoreGoodsListCell.self, for: indexPath)
        let model = self.viewModel.newsDetailVariable.value[indexPath.item]
        cell.config(model: model)
        cell.addToCartClosure = { [weak self] actionCell in
            guard let self = self,
                  let actionIndexPath = self.goodsCollectionView.indexPath(for: actionCell)
            else { return }
            if QLink.hasJumpLogin() {
                self.showSKUSelectionView(at: actionIndexPath)
            }
        }
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        //        let model = self.viewModel.newsDetailVariable.value[indexPath.row]
        //        if model.spuType == 1 || model.spuType == 4 {
        //            return GoodsResultItemCell.cellSize()
        //        } else {
        //            return CGSize(width: GoodsResultItemCell.cellSize().width, height: 80 + 20)
        //        }
        
        let item = self.viewModel.newsDetailVariable.value[indexPath.item]
        return StoreGoodsListCell.cellSize(goodsModel: item)
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        let item = self.viewModel.newsDetailVariable.value[indexPath.row]
        
        let model = GoodsLinkModel(spuType: item.spuType, spuCode: item.spuCode, sourcePage: "镜像店动态页弹窗",stationCode: ShareData.instance.stationCode)
        model.isInstanceFrame = true
        
        
        
        QLink.linkGoodsVC(from: model)
        //        self.dismiss(animated: false) {
        //            QLink.linkGoodsVC(from: model)
        //        }
        
        
        
        //埋点
        let params = ["spuCode": item.spuCode, "goodsIndex": "\(indexPath.item)"]
        Tracker.track(event: SysAnalyticsVirtualStoreDetailsEventName.xxfmorenews_goods.rawValue, properties: params)
    }
    
}
