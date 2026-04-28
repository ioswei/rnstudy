//
//  LifeLibrarySubVC.swift
//  SISYPHE
//
//  Created by blank on 2023/4/12.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin
import UIKit
import JXSegmentedView


class LifeLibrarySubVC: SBaseViewController {
    
    static let contentHieght = QHeightScreen - LifeLibraryVC.segmentedHeight - NavBarHeight
    
    var collectionCanScroll: Bool = false {
        didSet {
        }
    }
    
    ///tab类型,可用值:CHOICENESS,GOODS_GROUP,CULTURAL_CLASSIFY    string
    var tabType:LifeLibraryMoreRecommendTabType = LifeLibraryMoreRecommendTabType.GOODS_GROUP {
        didSet {
            self.viewModel.type = tabType
        }
    }
    
    /// tab值. 当tabType=GOODS_GROUP时，值为商品组ID。当tabType=CULTURAL_CLASSIFY时，值为分类编码    string
    var tabValue = "" {
        didSet {
            self.viewModel.tabValue = tabValue
        }
    }
    
    
    override func viewDidLoad() {
        super.viewDidLoad()
        
        setUpUI()
        bind()
    }
    
    // MARK: - setUpUI
    
    private func setUpUI() {
        
        self.view.addSubview(self.collectionView)
        self.view.addSubview(self.topShadowView)
        
        self.topShadowView.snp.makeConstraints { make in
            make.left.right.equalTo(self.view)
            make.bottom.equalTo(self.view.snp.top)
            make.height.equalTo(12)
        }
        
        self.collectionView.snp.makeConstraints { make in
            make.bottom.right.left.equalTo(self.view)
            make.top.equalTo(12)
        }
        
        //        self.collectionView.si.addPullToRefresh {[weak self] in
        //            guard let self = self else { return }
        //            self.viewModel.getData(self.tabValue)
        //        }
        self.collectionView.si.addInfiniteScrolling {[weak self] in
            guard let self = self else { return }
            self.viewModel.getData(true)
        }
    }
    
    // MARK: - bind
    
    private func bind() {
        
        self.viewModel.dataRelay.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.collectionView.si.reloadDataWithStyle()
        }).disposed(by: self.rx.disposeBag)
        
        self.viewModel.resultObject.subscribe(onNext: {[weak self] (action) in
            guard let self = self else { return }
            self.collectionView.si.reloadDataWithStyle()
            self.collectionView.mj_header?.endRefreshing()
            switch action {
            case .toast(let message):
                QToast(message: message)
            case .refresh(let result):
                
                if let more = result as? Bool {
                    self.collectionView.si.closeLoading(more)
                } else {
                    self.refresh()
                }
                
            case .next:
                self.scrollToTop()
            default:
                break
            }
        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: rx.disposeBag)
        
        self.viewModel.refreshStatus.asDriver().drive(onNext: { [weak self] (status) in
            guard let self = self else { return }
            switch status {
            case .endHeaderRefresh:
                self.collectionView.mj_header?.endRefreshing()
            case .endFooterRefresh:
                self.collectionView.mj_footer?.endRefreshing()
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)
        self.viewModel.getData(true)
    }
    
    // MARK: - Action
    
    private func showSKUSelectionView(model: GoodsResultModel) {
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
    
    private func refresh() {
        self.viewModel.getData()
    }
    
    private func scrollToTop() {
        let indexPath = IndexPath(row: 0, section: 0)
        guard indexPath.section < self.collectionView.numberOfSections else { return }
        guard indexPath.row < self.collectionView.numberOfItems(inSection: indexPath.section) else { return }
        self.collectionView.scrollToItem(at: IndexPath(row: 0, section: 0), at: .top, animated: false)
    }
    
    // MARK: - Action
    
    /// 广告
    /// - Parameters:
    ///   - linkType: 跳转类型
    ///   - name: 跳转页面名称
    ///   - skipValue: 跳转页面名称
    ///   - subSkipType: 跳转页面类型
    private func linkJump(linkType: QNewLinkType, name: String, skipValue: String, subSkipType: Int) {
        linkType.linkJump(name: name, skipValue: skipValue, subSkipType: subSkipType, pageName: "文创首页")
    }
    
    // MARK: - lazy
    
    private lazy var topShadowView: UIView = {
        let view = UIView()
        view.backgroundColor = .white
        view.layer.shadowOffset = CGSize(width: 0, height: 2)
        view.layer.shadowOpacity = 0.5
        view.layer.shadowColor = UIColor.adapterColor("#C0C0C0").withAlphaComponent(0.5).cgColor
        view.layer.shadowRadius = 5
        //        view.backgroundColor = .clear
        //        view.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: 12)
        //        let bglayer = CAGradientLayer()
        //        bglayer.colors = [UIColor.adapterColor("#C0C0C0", 0.1).cgColor, UIColor.clear.cgColor]
        //        bglayer.locations = [0, 1]
        //        bglayer.frame = view.bounds
        //        view.layer.addSublayer(bglayer)
        //        bglayer.startPoint = CGPoint(x: 0, y: 0)
        //        bglayer.endPoint = CGPoint(x: 0, y: 1)
        view.isHidden = true
        return view
    }()
    
    lazy var collectionView: LifeLibrarySubCollectionView = {
        
        //        let layout = UICollectionViewFlowLayout()
        //        layout.estimatedItemSize = LifeLibrarySubCell.cellSize
        
        let layout = WaterfallMutiSectionFlowLayout()
        layout.delegate = self
        layout.minConetntHeight = LifeLibrarySubVC.contentHieght + 12
        
        let collectionView = LifeLibrarySubCollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.si.collectionViewDefault()
        collectionView.backgroundColor = .white
        collectionView.register(cellWithClass: LifeLibrarySubCell.self)
        collectionView.register(cellWithClass: LifeLibrarySubAdverCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.accessibilityValue = kContentListValue
        collectionView.showsVerticalScrollIndicator = false
        return collectionView
    }()
    
    lazy var viewModel:LifeLibrarySubViewModel = LifeLibrarySubViewModel().then { viewModel in
        
    }
}

// MARK: - UICollectionViewDataSource, UICollectionViewDelegateFlowLayout

extension LifeLibrarySubVC: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return self.viewModel.dataRelay.value.count
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        
        if let data = self.viewModel.dataRelay.value[indexPath.row].goodsInfo {
            let cell = collectionView.dequeueReusableCell(withClass: LifeLibrarySubCell.self, for: indexPath)
            cell.data = data
            cell.addCartBlock = {[weak self] (model) in
                guard let self = self else { return }
                self.showSKUSelectionView(model: model)
            }
            return cell
        } else {
            let cell = collectionView.dequeueReusableCell(withClass: LifeLibrarySubAdverCell.self, for: indexPath)
            cell.bannerModel = self.viewModel.dataRelay.value[indexPath.row].advert.imgs
            cell.selectBanerItmeBlock = { [weak self] (model) in
                guard let self = self else { return }
                self.linkJump(linkType: model.linkType, name: model.skipName, skipValue: model.skipValue, subSkipType: model.subSkipType)
            }
            return cell
        }
        
    }
    
    func collectionView(_ collectionView: UICollectionView,
                        layout collectionViewLayout: UICollectionViewLayout,
                        sizeForItemAt indexPath: IndexPath) -> CGSize {
        if let data = self.viewModel.dataRelay.value[indexPath.row].goodsInfo {
            return CGSize(width: LifeLibrarySubCell.cellWidth, height: data.height)
        } else {
            return CGSize(width: LifeLibrarySubCell.cellWidth, height: LifeLibrarySubAdverCell.height)
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        if let data = self.viewModel.dataRelay.value[indexPath.row].goodsInfo {
            let vcModel = GoodsLinkModel(spuType: data.spuType, spuCode: data.spuCode, sourcePage: "文创")
            QLink.linkGoodsVC(from: vcModel)
        }
    }
    
}

// MARK: - JXSegmentedListContainerViewListDelegate

extension LifeLibrarySubVC: JXSegmentedListContainerViewListDelegate {
    
    func listView() -> UIView {
        return self.view
    }
    
}

// MARK: - WaterfallMutiSectionDelegate

extension LifeLibrarySubVC: WaterfallMutiSectionDelegate {
    
    func columnNumber(collectionView collection: UICollectionView,
                      layout: WaterfallMutiSectionFlowLayout,
                      section: Int) -> Int {
        return 2
    }
    
    func insetForSection(collectionView collection: UICollectionView,
                         layout: WaterfallMutiSectionFlowLayout,
                         section: Int) -> UIEdgeInsets {
        return UIEdgeInsets(top: 0, left: kMargin, bottom: kMargin, right: kMargin)
    }
    
    func lineSpacing(collectionView collection: UICollectionView,
                     layout: WaterfallMutiSectionFlowLayout,
                     section: Int) -> CGFloat {
        return 13
    }
    
    func interitemSpacing(collectionView collection: UICollectionView,
                          layout: WaterfallMutiSectionFlowLayout,
                          section: Int) -> CGFloat {
        return 8
    }
    
    func heightForRowAtIndexPath(collectionView collection: UICollectionView,
                                 layout: WaterfallMutiSectionFlowLayout,
                                 indexPath: IndexPath,
                                 itemWidth: CGFloat) -> CGFloat {
        if let data = self.viewModel.dataRelay.value[indexPath.row].goodsInfo {
            return data.height
        } else {
            return LifeLibrarySubAdverCell.height
        }
    }
    
}

// MARK: - UIScrollViewDelegate

extension LifeLibrarySubVC: UIScrollViewDelegate {
    
    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        if collectionCanScroll == false {
            scrollView.contentOffset = CGPoint.zero
        } else {
            if self.collectionView.contentSize.height <= LifeLibrarySubVC.contentHieght {
                collectionCanScroll = false
                // 通知ScrollView改变CanScroll的状态
                NotificationCenter.default.post(name: NSNotification.Name("scrollViewCanScroll"), object: nil, userInfo: nil)
            }
            if (scrollView.contentOffset.y <= 0) {
                collectionCanScroll = false
                // 通知ScrollView改变CanScroll的状态
                NotificationCenter.default.post(name: NSNotification.Name("scrollViewCanScroll"), object: nil, userInfo: nil)
            }
        }
        self.topShadowView.isHidden = scrollView.contentOffset.y > 0 ? false : true
        
    }
}

class LifeLibrarySubCollectionView: UICollectionView {
    
}
