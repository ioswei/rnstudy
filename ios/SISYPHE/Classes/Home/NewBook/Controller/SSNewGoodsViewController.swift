//
//  SSNewGoodsViewController.swift
//  SISYPHE
//
//  Created by 张传海 on 2023/1/31.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QiPhoneX
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import JXSegmentedView
import UIKit


class SSNewGoodsViewController: SBaseViewController {
    private let viewModel = SSNewGoodsViewModel()
    var categorys: [SSNBookModel] = []
    
    var type: SSNewGoodsRootVCType = SSNewGoodsRootVCType.book {
        didSet {
            if type != oldValue {
                headerView.type = type
                viewModel.categoryType = type
            }
        }
    }
    
    /// 当前选择的类型
    var selectCategoryCode: String = "  " {
        didSet {
            if selectCategoryCode != oldValue {
                viewModel.frontCategoryCode = selectCategoryCode
                viewModel.getQueryTopBanner()
                refresh()
            }
        }
    }
    
    var selectIndex = 0
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        initViews()
        bind()
    }
    
    // MARK: - initViews
    
    private func initViews() {
        view.backgroundColor = .xF0F0F0
        isHiddenCustomNavBarView = true
        
        view.addSubview(collectionView)
        collectionView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets.zero)
        }
        
        collectionView.addSubview(headerView)
        headerView.snp.makeConstraints { make in
            make.left.top.equalToSuperview()
            make.width.equalTo(QWidthScreen)
            make.height.equalTo(0)
        }
        view.layoutIfNeeded()
        
        // 刷新
        collectionView.si.addInfiniteScrolling { [weak self] in
            guard let self = self else { return }
            self.refresh(firstPage: false)
        }
        
        headerView.showTag = type == .book ? true : false
        // 点击商品
        headerView.selectionClosure = { [weak self] index in
            if let goods = self?.viewModel.bannerCategroys.value {
                let item = goods[index]
                let vcModel = GoodsLinkModel(spuType: item.spuType, spuCode: item.spuCode, sourcePage: "首页新品速递")
                QLink.linkGoodsVC(from: vcModel)
            }
        }
        // 点击全部
        headerView.selectAllBlock = { [weak self] in
            guard let self = self else { return }
            let vc = SSNewGoodsListVC()
            vc.categoryType = self.type
            vc.frontCategoryCode = self.selectCategoryCode
            vc.categorys = self.categorys
            vc.selectIndex = self.selectIndex
            QLink.link(vc)
        }
    }
    
    // MARK: - bind
    
    private func bind() {
        /// 获取头部banner
        viewModel.bannerCategroys.skip(1).subscribe(onNext: { [weak self] list in
            guard let self = self else { return }
            if list.count > 0 {
                self.layout.minConetntHeight = QHeightScreen - SSNewBookTableHeaderView.getHeight(type: self.type) - SSNewGoodsRootVC.newBookRootVCTopHeight - SSNewGoodsContentVC.newBookContentVCTopHeight
                self.headerView.snp.updateConstraints { make in
                    make.height.equalTo(SSNewBookTableHeaderView.getHeight(type: self.type))
                }
                self.view.layoutIfNeeded()
                self.headerView.isHidden = false
                self.headerView.type = self.type
                self.headerView.goodsList = list
                self.headerView.reloadData()
                self.collectionView.emptyDataSetView { emptyView in
                    emptyView.center = CGPoint(x: emptyView.centerX, y: SSNewBookTableHeaderView.getHeight(type: self.type))
                }
                if self.viewModel.dataGoodsVariable.value.list?.count ?? 0 > 0 {
                    self.collectionView.si.reloadDataWithStyle()
                }
            }
        }).disposed(by: rx.disposeBag)
        
        /// 商品列表获取
        viewModel.dataGoodsVariable.skip(1).subscribe(onNext: { [weak self] model in
            guard let self = self else { return }
            self.collectionView.si.reloadDataWithStyle()
            if model.pageNum == 1 {
                DispatchQueue.main.async {
                    self.collectionView.scrollsToTop = true
                }
            }
            
        }).disposed(by: rx.disposeBag)
        
        /// 上拉
        viewModel.refreshStatus.skip(1).subscribe(onNext: { [weak self] status in
            switch status {
            case .endFooterRefresh:
                self?.collectionView.si.closeLoading()
            case .noMoreData:
                self?.collectionView.si.closeLoading(true, false)
            default:
                break
            }
        }).disposed(by: rx.disposeBag)
    }
    
    // MARK: - Method
    
    private func refresh(firstPage: Bool = true) {
        viewModel.getQueryTypeBooksList(firstPage: firstPage)
    }
    
    /// 选择SKU
    fileprivate func showSKUSelectionView(at indexPath: IndexPath) {
        guard let model = viewModel.dataGoodsVariable.value.list?[indexPath.item] else { return }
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
    
    // MARK: - Lazy
    
    /// 大头部
    private lazy var headerView = SSNewBookTableHeaderView().then { view in
        view.isHidden = true
    }
    
    private lazy var layout: WaterfallMutiSectionFlowLayout = {
        let layout = WaterfallMutiSectionFlowLayout()
        layout.delegate = self
        layout.minConetntHeight = QHeightScreen - SSNewGoodsRootVC.newBookRootVCTopHeight - SSNewGoodsContentVC.newBookContentVCTopHeight
        return layout
    }()
    
    private lazy var collectionView: UICollectionView = {
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.si.collectionViewDefault()
        collectionView.contentInset = UIEdgeInsets(
            top: 0, left: 0, bottom: QiPhoneX ? 34 : 12, right: 0
        )
        collectionView.showsVerticalScrollIndicator = false
        collectionView.backgroundColor = .clear
        collectionView.alwaysBounceVertical = true
        collectionView.register(
            supplementaryViewOfKind: UICollectionView.elementKindSectionFooter,
            withClass: IntegralMallEmptyView.self)
        collectionView.register(
            supplementaryViewOfKind: UICollectionView.elementKindSectionHeader,
            withClass: UICollectionReusableView.self)
        collectionView.register(
            supplementaryViewOfKind: UICollectionView.elementKindSectionFooter,
            withClass: UICollectionReusableView.self)
        collectionView.register(cellWithClass: SSNewBookListItemCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.accessibilityValue = kContentListValue
        return collectionView
    }()
}

// MARK: - UICollectionViewDataSource, UICollectionViewDelegateFlowLayout

extension SSNewGoodsViewController: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return viewModel.dataGoodsVariable.value.list?.count ?? 0
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: SSNewBookListItemCell.self, for: indexPath)
        if let goods = viewModel.dataGoodsVariable.value.list {
            cell.config(model: goods[indexPath.row])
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
        }
        cell.coverLeftImageMarkView.isHidden = (self.type == .book && selectCategoryCode == "") ? false : true
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView,
                        layout collectionViewLayout: UICollectionViewLayout,
                        sizeForItemAt indexPath: IndexPath) -> CGSize {
        if let goods = viewModel.dataGoodsVariable.value.list {
            return CGSize(width: SSNewBookListItemCell.cellSize.width, height: goods[indexPath.row].cellHeight)
        } else {
            return SSNewBookListItemCell.cellSize
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        if let goods = viewModel.dataGoodsVariable.value.list {
            let item = goods[indexPath.row]
            let vcModel = GoodsLinkModel(spuType: item.spuType, spuCode: item.spuCode, sourcePage: "首页新品速递")
            QLink.linkGoodsVC(from: vcModel)
        }
    }
}

extension SSNewGoodsViewController: WaterfallMutiSectionDelegate {
    func columnNumber(collectionView collection: UICollectionView,
                      layout: WaterfallMutiSectionFlowLayout,
                      section: Int) -> Int {
        return 2
    }
    
    func insetForSection(collectionView collection: UICollectionView,
                         layout: WaterfallMutiSectionFlowLayout,
                         section: Int) -> UIEdgeInsets {
        return UIEdgeInsets(top: viewModel.bannerCategroys.value.count > 0 ? SSNewBookTableHeaderView.getHeight(type: type) + 8 : 8, left: 8, bottom: 0, right: 8)
    }
    
    func lineSpacing(collectionView collection: UICollectionView,
                     layout: WaterfallMutiSectionFlowLayout,
                     section: Int) -> CGFloat {
        return 7
    }
    
    func interitemSpacing(collectionView collection: UICollectionView,
                          layout: WaterfallMutiSectionFlowLayout,
                          section: Int) -> CGFloat {
        return 7
    }
    
    func heightForRowAtIndexPath(collectionView collection: UICollectionView,
                                 layout: WaterfallMutiSectionFlowLayout,
                                 indexPath: IndexPath,
                                 itemWidth: CGFloat) -> CGFloat {
        if let goods = viewModel.dataGoodsVariable.value.list {
            return goods[indexPath.row].cellHeight
        } else {
            return 260
        }
    }
}

extension SSNewGoodsViewController: JXSegmentedListContainerViewListDelegate {
    func listView() -> UIView {
        return view
    }
}
