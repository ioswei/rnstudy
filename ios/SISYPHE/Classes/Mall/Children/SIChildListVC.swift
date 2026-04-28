//
//  SIChildListVC.swift
//  SISYPHE
//
//  Created by 张传海 on 2025/1/6.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin
import UIKit
import JXSegmentedView
import SiSYPHEUIKit

class SIChildListVC: SBaseViewController {
    
    fileprivate static let segmentedTop = ceil(SpacingMacro.spacing_xs)
    fileprivate static let segmentedBottom = ceil(SpacingMacro.spacing_s)
    fileprivate static let segmentedHeight = ceil(28.sfit)
    
    static let scrollViewContentHieght = QHeightScreen - SIChildListVC.segmentedHeight - NavBarHeight - SIChildrenListCell.segmentedHeight - SIChildListVC.segmentedTop - SIChildListVC.segmentedBottom
    
    static let contentHieght = QHeightScreen - NavBarHeight - SIChildrenListCell.segmentedHeight
    
    private var currentCategoryCode: String?
    
    var collectionCanScroll: Bool = false
    
    var itemModel: SIChildrenCategoryListModel? {
        didSet{
            let totalItem = SIChildrenCategoryListModel()
            totalItem.categoryName = "全部"
            totalItem.categoryCode = itemModel?.categoryCode ?? ""
            itemModel?.childList?.insert(totalItem, at: 0)
            topTitles.titles = itemTitleNames
        }
    }
    
    var itemTitleNames: [String] {
        get{
            itemModel?.childList?.map({ $0.categoryName }) ?? []
        }
    }
    
    // MARK: - lazy
    
    lazy var collectionView: LifeLibrarySubCollectionView = {
        
        let layout = WaterfallMutiSectionFlowLayout()
        layout.delegate = self
        layout.minConetntHeight = SIChildListVC.scrollViewContentHieght + 12
        
        let collectionView = LifeLibrarySubCollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.si.collectionViewDefault()
        collectionView.backgroundColor = .color_background_gray_2
        collectionView.register(cellWithClass: SIChildListItemCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.accessibilityValue = kContentListValue
        collectionView.showsVerticalScrollIndicator = false
        return collectionView
    }()
    
    var viewModel: SIChildrenViewModel = SIChildrenViewModel()
    
    // 顶部标题栏数据源
    fileprivate lazy var topTitles: JXSegmentedTitleDataSource = {
        let title = SISegmentTool.generateSegmentDataSource(type: .textBlock, titleArray: itemTitleNames)
        title.titleNormalColor = .color_text_icon_black_3
        title.backgroundNormalColor = UIColor.color_background_white
        title.titleSelectedColor = UIColor.color_text_icon_brand_primary
        title.backgroundSelectedColor = UIColor.color_background_brand_primary_2
        return title
    }()
    
    // 线上顶部标题栏View
    private lazy var segmentedView: JXSegmentedView = {
        let view = JXSegmentedView()
        view.backgroundColor = .color_background_gray_2
        view.contentEdgeInsetLeft = SpacingMacro.spacing_s
        view.contentEdgeInsetRight = SpacingMacro.spacing_s
        view.dataSource = self.topTitles
        view.delegate = self
        return view
    }()
    
    override func viewDidLoad() {
        super.viewDidLoad()
        
        customNavBarView.isHidden = true
        
        setUpUI()
        bind()
        
    }
    
    // MARK: - setUpUI
    
    private func setUpUI() {
        
        view.backgroundColor = .color_background_gray_2
        
        view.addSubviews([collectionView, segmentedView])
        
        segmentedView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(Self.segmentedTop)
            make.height.equalTo(Self.segmentedHeight)
        }
        
        collectionView.snp.makeConstraints { make in
            make.bottom.right.left.equalToSuperview()
            make.top.equalTo(segmentedView.snp.bottom).offset(Self.segmentedBottom)
        }
        
    }
    
    // MARK: - bind
    
    private func bind() {
        
        collectionView.si.addInfiniteScrolling {[weak self] in
            guard let self = self else { return }
            if let code = self.currentCategoryCode {
                viewModel.fetchChildItemListPage(isRefrsh: false, categoryCode: code)
            } else {
                collectionView.si.closeLoading()
            }
        }
        
        self.viewModel.childItems.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.collectionView.si.reloadDataWithStyle()
        }).disposed(by: rx.disposeBag)
        
        viewModel.resultObject.subscribe(onNext: {[weak self] (action) in
            guard let self = self else { return }
            self.collectionView.si.reloadDataWithStyle()
            self.collectionView.mj_header?.endRefreshing()
            switch action {
            case .toast(let message):
                QToast(message: message)
            case .refresh(_):
                self.collectionView.si.reloadDataWithStyle()
                break
            case .next:
                self.scrollToTop()
            default:
                break
            }
        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: rx.disposeBag)
        
        viewModel.refreshStatus.asDriver().drive(onNext: { [weak self] (status) in
            guard let self = self else { return }
            switch status {
            case .endHeaderRefresh:
                self.collectionView.mj_header?.endRefreshing()
            case .endFooterRefresh:
                self.collectionView.mj_footer?.endRefreshing()
            case .noMoreData:
                self.collectionView.si.closeLoading(true)
                self.collectionView.si.resetNoMoreData(true)
            default:
                break
            }
        }).disposed(by: rx.disposeBag)
        
        refresh()
        
    }
    
    // MARK: - Action
    
    private func showSKUSelectionView(model: SIChildListItemModel) {
        //        SKUComponent.show(from: self.si.getCurrentVC(), spuCode: model.spuCode, actionStyle: .cart, lifeModelLoaded: { loadLifeModel in
        //            
        //        })
        let snapshotModel = SKUInfoModel()
        snapshotModel.spuName = model.title
        snapshotModel.imgUrl = model.appImage
        snapshotModel.salePrice = "\(model.price)"
        snapshotModel.spuType = model.spuType
        SKUSheet.show(spuCode: model.spuCode,
                      usageChannel: .CART,
                      snapshotModel: snapshotModel)
    }
    
    private func refresh() {
        if let code = itemModel?.categoryCode {
            currentCategoryCode = code
            viewModel.fetchChildItemListPage(isRefrsh: true, categoryCode: code)
        }
    }
    
    private func scrollToTop() {
        let indexPath = IndexPath(row: 0, section: 0)
        guard indexPath.section < self.collectionView.numberOfSections else { return }
        guard indexPath.row < self.collectionView.numberOfItems(inSection: indexPath.section) else { return }
        self.collectionView.scrollToItem(at: IndexPath(row: 0, section: 0), at: .top, animated: false)
    }
    
    
}

// MARK: - UICollectionViewDataSource, UICollectionViewDelegateFlowLayout

extension SIChildListVC: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return self.viewModel.childItems.value.count
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        
        let cell = collectionView.dequeueReusableCell(withClass: SIChildListItemCell.self, for: indexPath)
        if let data = viewModel.childItems.value[safe: indexPath.row] {
            cell.data = data
        }
        cell.addCartBlock = {[weak self] (model) in
            guard let self = self else { return }
            self.showSKUSelectionView(model: model)
        }
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView,
                        layout collectionViewLayout: UICollectionViewLayout,
                        sizeForItemAt indexPath: IndexPath) -> CGSize {
        if let model = viewModel.childItems.value[safe: indexPath.row] {
            return CGSize(width: SIChildListItemCell.cellWidth, height: SIChildListItemCell.cellHeight(model: model))
        }
        return CGSize(width: SIChildListItemCell.cellWidth, height: 281.sfit)
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        if let data = viewModel.childItems.value[safe: indexPath.row] {
            let vcModel = GoodsLinkModel(spuType: data.spuType, spuCode: data.spuCode, sourcePage: "童书馆", sourceComponent: "童书馆_分类卡片瀑布流")
            QLink.linkGoodsVC(from: vcModel)
            Tracker.track(properties: ["EventType": "Click", "Page": "童书馆", "Component": "童书馆_商品卡片瀑布流", "SortNo": indexPath.row + 1, "EntityType": "商品SPU", "EntityName": data.title, "EntityCode": data.spuCode, "JumpType": "商品SPU", "JumpName": data.title, "JumpCode": data.spuCode])
        }
    }
    
}

// MARK: - JXSegmentedViewDelegate

extension SIChildListVC: JXSegmentedViewDelegate {
    func segmentedView(_ segmentedView: JXSegmentedView, canClickItemAt index: Int) -> Bool {
        if index == segmentedView.selectedIndex {
            return false
        }
        return true
    }
    
    func segmentedView(_ segmentedView: JXSegmentedView, didSelectedItemAt index: Int) {
        if let code = itemModel?.childList?[safe: index]?.categoryCode {
            currentCategoryCode = code
            viewModel.fetchChildItemListPage(isRefrsh: true, categoryCode: code)
            
            Tracker.track(properties: ["EventType": "Click", "Page": "童书馆", "Component": "童书馆_分类栏", "SortNo": "\(index + 1)", "EntityName": itemModel?.childList?[safe: index]?.categoryName ?? ""])
        }
    }
}


// MARK: - JXSegmentedListContainerViewListDelegate

extension SIChildListVC: JXSegmentedListContainerViewListDelegate {
    
    func listView() -> UIView {
        return self.view
    }
    
}

// MARK: - WaterfallMutiSectionDelegate

extension SIChildListVC: WaterfallMutiSectionDelegate {
    
    func columnNumber(collectionView collection: UICollectionView,
                      layout: WaterfallMutiSectionFlowLayout,
                      section: Int) -> Int {
        return 2
    }
    
    func insetForSection(collectionView collection: UICollectionView,
                         layout: WaterfallMutiSectionFlowLayout,
                         section: Int) -> UIEdgeInsets {
        return UIEdgeInsets(top: 0, left: SpacingMacro.spacing_s, bottom: SpacingMacro.spacing_xxl, right: SpacingMacro.spacing_s)
    }
    
    func lineSpacing(collectionView collection: UICollectionView,
                     layout: WaterfallMutiSectionFlowLayout,
                     section: Int) -> CGFloat {
        return SpacingMacro.spacing_xs
    }
    
    func interitemSpacing(collectionView collection: UICollectionView,
                          layout: WaterfallMutiSectionFlowLayout,
                          section: Int) -> CGFloat {
        return SpacingMacro.spacing_xs
    }
    
    func heightForRowAtIndexPath(collectionView collection: UICollectionView,
                                 layout: WaterfallMutiSectionFlowLayout,
                                 indexPath: IndexPath,
                                 itemWidth: CGFloat) -> CGFloat {
        if let data = viewModel.childItems.value[safe: indexPath.row] {
            return SIChildListItemCell.cellHeight(model: data)
        } else {
            return 0.0
        }
    }
    
}

// MARK: - UIScrollViewDelegate

extension SIChildListVC: UIScrollViewDelegate {
    
    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        if collectionCanScroll == false {
            scrollView.contentOffset = CGPoint.zero
        } else {
            if self.collectionView.contentSize.height <= SIChildListVC.scrollViewContentHieght {
                collectionCanScroll = false
                // 通知ScrollView改变CanScroll的状态
                NotificationCenter.default.post(name: NSNotification.Name("childrenScrollViewCanScroll"), object: nil, userInfo: nil)
            }
            if (scrollView.contentOffset.y <= 0) {
                collectionCanScroll = false
                // 通知ScrollView改变CanScroll的状态
                NotificationCenter.default.post(name: NSNotification.Name("childrenScrollViewCanScroll"), object: nil, userInfo: nil)
            }
        }
        
    }
}
