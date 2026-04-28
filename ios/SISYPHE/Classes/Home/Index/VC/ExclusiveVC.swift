//
//  ExclusiveVC.swift
//  SISYPHE
//
//  Created by sy.best on 2022/12/21.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QiPhoneX
import let SiSYPHEBase.QHeightScreen

import UIKit
import RxDataSources
import UIKit
// import GrowingAutoTrackKit
import SnapKit


class ExclusiveVC: SBaseViewController {
    let viewModel = ExclusiveViewModel()
    private var isContainsBanner: Bool = false {
        didSet {
            self.collectionView.reloadData()
        }
    }
    
    var bannerCell: ExclusiveBannerCell?
    
    private var goodsType = ""
    lazy var skeletonView = ExclusiveSkeletonView()
    lazy var topView = ExclusiveTopView()
    lazy var shareModel = ShareModel()
    lazy var actionTopView = ExclusiveScrollActionTopView().then { view in
        view.isHidden = true
    }
    lazy var collectionView: UICollectionView = {
        let layout = VerticalLeftAlignmentFlowLayout()
        layout.scrollDirection = .vertical
        layout.minimumLineSpacing = 8
        layout.minimumInteritemSpacing = 8
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.si.collectionViewDefault()
        collectionView.showsVerticalScrollIndicator = true
        collectionView.backgroundColor = .xFAFAFA
        collectionView.alwaysBounceVertical = true
        collectionView.contentInset = UIEdgeInsets(
            top: 10, left: 8, bottom: QiPhoneX ? 34 : 12, right: 8
        )
        collectionView.register(cellWithClass: ExclusiveBannerCell.self)
        collectionView.register(cellWithClass: ExclusiveGoodsCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.isSkeletonable = true
        return collectionView
    }()
    
    var allPageLoadCount = 0
    
    lazy var shareButton = QButton().then {
        $0.setImage(ImageFromViewManager.instance.shareBlack, for: .normal)
        $0.setImage(ImageFromViewManager.instance.shareIconColor(color: UIColor.white.withAlphaComponent(0.4)), for: .disabled)
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
     
        self.pageViewName = "西西弗独家"
        self.customTitle = "西西弗独家"
        self.customNavBarView.barRightStyle = .iconCart
        self.customNavBarView.tintColor = .black
        self.view.addSubview(self.collectionView)
        self.view.addSubview(self.topView)
        self.view.addSubview(self.actionTopView)
        self.view.addSubview(self.skeletonView)
        
        self.customNavBarView.addSubview(self.shareButton)
        self.shareButton.snp.makeConstraints { (maker) in
            maker.right.equalTo(self.customNavBarView.rightButton.snp.left).offset(-16)
            maker.centerY.equalTo(self.customNavBarView.titleLabel.snp.centerY)
            maker.width.height.equalTo(24)
        }
        self.shareButton.si.setEnlargeEdge(top: 10, bottom: 10, left: 4, right: 4)
        self.customNavBarView.rightButton.snp.remakeConstraints { (maker) in
            maker.right.equalTo(-16)
            maker.height.equalTo(44)
            maker.width.centerY.equalTo(self.shareButton)
        }
        self.customNavBarView.setCartCount(CartCountRefreshManager.instance.cartCountVariable.value)
        self.customNavBarView.rightButton.si.setEnlargeEdge(top: 10, bottom: 10, left: 4, right: 4)
        
        self.actionTopView.snp.makeConstraints { make in
            make.right.equalTo(-16)
            make.width.height.equalTo(42)
            make.bottom.equalTo(-(QHeightBottom+48.0))
        }
        self.skeletonView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.top.equalTo(self.topView.snp.top)
        }
        self.topView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(self.customNavBarView.snp.bottom)
            make.height.equalTo(50)
        }
        self.collectionView.snp.makeConstraints { make in
            make.top.equalTo(self.topView.snp.bottom).offset(0)
            make.left.right.bottom.equalToSuperview()
        }
        self.bind()
    }
    
    override func rightAction() {
        if QLink.hasJumpLogin() {
            self.navigationController?.pushViewController(CartVC(), animated: true)
        }
    }
    
    func bind() {
        self.shareButton.rx.tap
            .throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance)
            .subscribe(onNext: { [weak self] (_) in
                guard let self = self else { return }
                self.share()
            }).disposed(by: self.rx.disposeBag)
        
        self.actionTopView.rx.tapGesture().when(.recognized).throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            self?.collectionView.setContentOffset(CGPoint.init(x: -8, y: -10), animated: true)
        }).disposed(by: self.rx.disposeBag)
        
        self.topView.selectCategoryBlock = { [weak self] (category)in
            guard let self = self else { return }
            self.collectionView.setContentOffset(CGPoint.init(x: -8, y: -10), animated: true)
            self.goodsType = category.goodsType
            self.viewModel.categoryId = category.goodsType
//            self.viewModel.goodsList = []
            if self.goodsType.isEmpty {
                self.allPageLoadCount = 0
//                self.viewModel.fetchBannerList()
                QLoadActivity.share.loading()
                self.refreshData()
            } else {
                self.viewModel.bannerListRelay.accept([])
                self.viewModel.fetchGoodsList(refresh: true, showLoading: true)
            }
        }
        
//        self.viewModel.resultObject.subscribe(onNext: { [weak self] (action) in
//            guard let self = self else { return }
//            switch action {
//            case .refresh(let sender):
//                if let count = sender as? Int {
//                    self.customNavBarView.setCartCount(count)
//                }
//            default:
//                break
//            }
//        }).disposed(by: self.rx.disposeBag)
        
        CartCountRefreshManager.instance.cartCountVariable.subscribe(onNext: { [weak self] count in
            guard let self = self else { return }
            self.customNavBarView.setCartCount(count)
        }).disposed(by: self.rx.disposeBag)
        
        self.collectionView.si.addPullToRefresh { [weak self] in
            guard let self = self else { return }
            if self.goodsType.isEmpty {
                self.allPageLoadCount = 0
//                self.viewModel.fetchBannerList()
                self.refreshData()
            }else{
                self.viewModel.fetchGoodsList(refresh: true)
            }
        }
        
        self.collectionView.si.addInfiniteScrolling { [weak self] in
            guard let self = self else { return }
            self.viewModel.fetchGoodsList(refresh: false)
        }
        
        self.viewModel.bannerListRelay.skip(1).subscribe(onNext: { [weak self] model in
            guard let self = self else { return }
            self.isContainsBanner = model.count > 0
            if let banner = self.bannerCell {
                banner.banners = model
            }else{
                self.collectionView.reloadData()
            }
            
        }).disposed(by: self.rx.disposeBag)
        self.viewModel.refreshObject.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.skeletonView.isHidden = true
            self.collectionView.reloadData()
//            self.allPageLoadCount = self.allPageLoadCount + 1
//            if self.allPageLoadCount >= 2 {
//                self.collectionView.reloadData()
//            }
        }).disposed(by: self.rx.disposeBag)
        self.viewModel.refreshStatus.asDriver().drive(onNext: { [weak self] status in
            guard let self = self else { return }
            switch status {
            case .endHeaderRefresh:
                self.collectionView.mj_header?.endRefreshing()
                self.collectionView.mj_footer?.resetNoMoreData()
            case .endFooterRefresh:
                self.collectionView.mj_footer?.endRefreshing()
            case .noMoreData:
                self.collectionView.mj_footer?.endRefreshingWithNoMoreData()
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)
        
//        self.viewModel.fetchBannerList()
        self.viewModel.fetchGoodsCategoryList(refreshBlock: { [weak self] in
            guard let self = self else { return }
            self.topView.categorys = self.viewModel.goodsCategoryList
        })
//        self.viewModel.fetchGoodsList(refresh: true)
        QLoadActivity.share.loading()
        self.refreshData()
    }
    
    func refreshData() {
        self.viewModel.loadAllData { [weak self] in
            guard let self = self else { return }
            QLoadActivity.share.dismiss()
            self.isContainsBanner = self.viewModel.bannerListRelay.value.count > 0
            self.collectionView.reloadData()
        }
    }
    
    func share() {
        self.shareModel.title = "西西弗独家定制"
        self.shareModel.desc = "西西弗全网独家产品尽在此处"
        self.shareModel.thumbImage = R.image.sim_alert_exclusive()
        self.shareModel.shareUrl = QWebUrl.exclusiveShareUrl
        ImageShareActionView.initWithStyle(viewStyle: .activityListLinksShareChannal,
                                           show: true, actionEventBlock: nil,
                                           shareModel: self.shareModel,
                                           shareSuccessBlock: { [weak self] (eventType, _, flag) in
                                            if flag && eventType != .savePhotos {
                                                self?.view.makeToast("分享成功")
                                            }
                                           })
    }
}

extension ExclusiveVC: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    func numberOfSections(in collectionView: UICollectionView) -> Int {
        return 1
    }
    
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        if self.isContainsBanner {
            if self.viewModel.goodsList.count == 0 {
                return 0
            }
            return self.viewModel.goodsList.count + 1
        } else {
            return self.viewModel.goodsList.count
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        if self.isContainsBanner {
            if indexPath.row == 0 {
                let cell = collectionView.dequeueReusableCell(withClass: ExclusiveBannerCell.self, for: indexPath)
                self.bannerCell = cell
                cell.banners = self.viewModel.bannerListRelay.value
                return cell
            } else {
                let cell = collectionView.dequeueReusableCell(withClass: ExclusiveGoodsCell.self, for: indexPath)
                cell.config(self.viewModel.goodsList[indexPath.item-1])
                return cell
            }
        } else {
            let cell = collectionView.dequeueReusableCell(withClass: ExclusiveGoodsCell.self, for: indexPath)
            cell.config(self.viewModel.goodsList[indexPath.item])
            return cell
        }
    }
    
    func collectionView(_ collectionView: UICollectionView,
                        layout collectionViewLayout: UICollectionViewLayout,
                        sizeForItemAt indexPath: IndexPath) -> CGSize {
        if self.isContainsBanner {
            if indexPath.row == 0 {
                return ExclusiveBannerCell.size
            } else {
                return ExclusiveGoodsCell.cellSize(self.viewModel.goodsList[indexPath.item-1])
            }
        } else {
            return ExclusiveGoodsCell.cellSize(self.viewModel.goodsList[indexPath.item])
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        if self.isContainsBanner {
            if indexPath.row > 0 {
                let goodsModel = self.viewModel.goodsList[indexPath.item-1]
                goodsModel.linkType.linkJump(name: goodsModel.skipName, skipValue: goodsModel.skipValue, subSkipType: goodsModel.subSkipType, pageName: self.customTitle ?? "独家定制")
            }
        } else {
            let goodsModel = self.viewModel.goodsList[indexPath.item]
            goodsModel.linkType.linkJump(name: goodsModel.skipName, skipValue: goodsModel.skipValue, subSkipType: goodsModel.subSkipType, pageName: self.customTitle ?? "独家定制")
        }
    }
    
    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        self.actionTopView.isHidden = !(scrollView.contentOffset.y * 3 >= QHeightScreen)
    }
}
