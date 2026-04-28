//
//  VirtualStoreClassificationViewController.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/3/15.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.PublishSubject
import protocol RxSwift.ReactiveCompatible
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QWidthScreen

import UIKit


/// 虚拟店分类列表
class VirtualStoreClassificationViewController: SBaseViewController {
    ///是否是问闻书店
    var toolBarStyle: StoreToolBarStyle = .conventional
    ///类型 1区位 2前台类目
    var type: Int = 2
    var stationCode: String?
    var firstCategoryCode: String?
    var currentZoneDetail: String?
    var maxLeftWidth: CGFloat = 88
    ///每个一级分类下的数据
    var selectedCategory: Category?{
        didSet {
            self.rightCollectionView.reloadData()
        }
    }
    var firstCategory: Category = Category() {
        didSet {
            self.leftCollectionView.si.reloadDataWithStyle()
        }
    }
    var selectSubject = PublishSubject<(Category, Category)>()
    private var leftSelectIndex: Int = 0
    private var viewModel = StoreGoodsClassificationViewModel()
    
    override var preferredStatusBarStyle: UIStatusBarStyle {
        return self.toolBarStyle == .concept ? .lightContent : .default
    }
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        self.leftCollectionView.si.reloadDataWithStyle()
        self.rightCollectionView.reloadData()
        if let firstIndex = self.viewModel.goodsClassificationList.value.firstIndex(where: {$0.categoryCode == self.firstCategory.categoryCode}) {
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.1) {
                self.leftCollectionView.safeScrollToItem(at: IndexPath(item: firstIndex, section: 0), at: .centeredVertically, animated: false)
            }
        }
        var itemIndex = 0
        if let index = self.firstCategory.childList.firstIndex(where: {
            if $0.categoryCode == self.selectedCategory?.categoryCode {
                return true
            } else {
                if let childIndex = $0.childList.firstIndex(where: {$0.categoryCode == self.selectedCategory?.categoryCode ?? ""}) {
                    itemIndex = childIndex
                    return true
                }
            }
            return false
        }) {
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.1) {
                self.rightCollectionView.safeScrollToItem(at: IndexPath(item: itemIndex, section: index + 1), at: .centeredVertically, animated: false)
            }
        }
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        if self.toolBarStyle == .concept {
            self.maxLeftWidth = 102
        }
        self.viewLayout()
        self.bind()
        self.pageViewName = "店铺全部分类页"
    }
    
    override func willMove(toParent parent: UIViewController?) {
        super.willMove(toParent: parent)
        if parent == nil {
            if self.type == 2 {
                Tracker.track(event: SysAnalyticsVirtualStoreEventName.xxfmirrorstore_alltype_back.rawValue)
            }
        }
    }
    
    func refresh() {
        let fetchType = (self.type == 1 ? FetchStoreGoodsClassificationListType.area : FetchStoreGoodsClassificationListType.all)
        self.viewModel.fetchStoreGoodsClassificationList(fetchType: fetchType,
                                                         currentZoneDetail: self.currentZoneDetail,
                                                         stationCode: self.stationCode,
                                                         firstCategoryCode: self.firstCategoryCode)
    }
    
    func bind() {
        
        self.coverView.emptyTapBlock = { [weak self] () in
            guard let self = self else { return }
            self.refresh()
        }
        
        self.viewModel.goodsClassificationList.skip(1).bind { [weak self] (_) in
            guard let self = self else { return }
            if let firstModel = self.viewModel.goodsClassificationList.value.first(where: {$0.categoryCode == self.firstCategory.categoryCode}) {
                self.firstCategory = firstModel
            } else {
                if let firstModel = self.viewModel.goodsClassificationList.value.first {
                    self.firstCategory = firstModel
                }
            }
            self.leftCollectionView.si.reloadDataWithStyle()
            self.rightCollectionView.reloadData()
        }.disposed(by: rx.disposeBag)
        
        NetwrokMonitor.shared.status.bind { [weak self] (status) in
            guard let self = self else { return }
            if status == .notReachable {
                self.coverView.emptyState = .lost
            } else {
                self.refresh()
            }
            self.coverView.isHidden = (status == .reachable)
        }.disposed(by: self.rx.disposeBag)
    }
    
    func viewLayout() {
        self.customTitle = "全部分类"
        self.view.backgroundColor = .white
        self.view.addSubview(self.leftCollectionView)
        self.leftCollectionView.snp.makeConstraints { (maker) in
            maker.top.equalTo(NavBarHeight)
            maker.leading.bottom.equalToSuperview()
            maker.width.equalTo(maxLeftWidth)
        }
        self.view.addSubview(self.rightCollectionView)
        self.rightCollectionView.snp.makeConstraints { (maker) in
            maker.top.equalTo(NavBarHeight)
            maker.trailing.bottom.equalToSuperview()
            maker.left.equalTo(self.leftCollectionView.snp.right)
        }
        
        self.view.addSubview(self.coverView)
        self.coverView.snp.makeConstraints { (maker) in
            maker.top.equalTo(NavBarHeight)
            maker.left.right.bottom.equalToSuperview()
        }
        
        if self.toolBarStyle == .concept {
            self.customNavBarView.backgroundColor = .black
            self.customNavBarView.tintColor = UIColor(hex: 0xFFF8DD)
            self.customNavBarView.rightButtonHidden = true
        }
    }
    
    // MARK: Properties
    lazy var leftCollectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.minimumLineSpacing = 0
        layout.minimumInteritemSpacing = 0
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        if self.toolBarStyle == .conventional || self.toolBarStyle == .travelCustom {
            collectionView.backgroundColor = UIColor.adapterColor("#FFFFFF", 0.8)
        } else {
            collectionView.backgroundColor = .white
        }
        collectionView.showsVerticalScrollIndicator = false
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.register(cellWithClass: FullLoadCategoryLeftCell.self)
        collectionView.accessibilityValue = kContentListValue
        return collectionView
    }()
    
    lazy var rightCollectionView: UICollectionView = {
        let layout = VerticalLeftAlignmentFlowLayout()
        layout.minimumLineSpacing = 12
        layout.minimumInteritemSpacing = 12
        layout.sectionInset = UIEdgeInsets(top: 0, left: 16, bottom: 0, right: 16)
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .xFAFAFA
        collectionView.showsVerticalScrollIndicator = false
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.register(cellWithClass: FullLoadCategoryRightCell.self)
        collectionView.register(supplementaryViewOfKind: UICollectionView.elementKindSectionHeader, withClass: FullLoadCategoryHeaderView.self)
        collectionView.register(supplementaryViewOfKind: UICollectionView.elementKindSectionHeader, withClass: ArticleFullLoadLevelOneCategoryHeaderView.self)
        collectionView.contentInset = UIEdgeInsets.init(top: 0, left: 0, bottom: 20, right: 0)
        return collectionView
    }()
    
    lazy var coverView = UIScrollView().then { (scrollView) in
        scrollView.backgroundColor = .white
        scrollView.isHidden = true
        scrollView.addEmptyDataSet(scrollView)
    }
}

extension VirtualStoreClassificationViewController: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    func numberOfSections(in collectionView: UICollectionView) -> Int {
        if collectionView == self.leftCollectionView {
            return 1
        } else {
            return self.firstCategory.childList.count + 1
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        if collectionView == self.leftCollectionView {
            return self.viewModel.goodsClassificationList.value.count
        } else {
            if section > 0 {
                let category = self.firstCategory.childList[section-1]
                return category.childList.count + 1 //全部
            }
            return 0
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        if collectionView == self.leftCollectionView {
            let cell = collectionView.dequeueReusableCell(withClass: FullLoadCategoryLeftCell.self, for: indexPath)
            cell.toolBarStyle = self.toolBarStyle
            let category = self.viewModel.goodsClassificationList.value[indexPath.item]
            cell.categoryName = category.categoryName
            return cell
        } else {
            let cell = collectionView.dequeueReusableCell(withClass: FullLoadCategoryRightCell.self, for: indexPath)
            if indexPath.section > 0 {
                let secondCategory = self.firstCategory.childList[indexPath.section-1]
                cell.toolBarStyle = self.toolBarStyle
                if indexPath.item > 0 {
                    let category = secondCategory.childList[indexPath.item-1]
                    cell.titleLabel.text = category.categoryName
                } else {
                    cell.titleLabel.text = "全部"
                }
            }
            return cell
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        if collectionView == self.leftCollectionView {
            return CGSize(width: self.maxLeftWidth, height: 64)
        } else {
            if indexPath.section > 0 {
                let secondCategory = self.firstCategory.childList[indexPath.section-1]
                var categoryName = "全部"
                if indexPath.item > 0 {
                    let category = secondCategory.childList[indexPath.item-1]
                    categoryName = category.categoryName
                }
                let nameWidth = categoryName.si.widthForComment(font: .xRegular(14))
                let minWidth = (QWidthScreen - self.maxLeftWidth - 32 - 24) / 3
                return CGSize(width: max(minWidth, nameWidth + 16), height: 32)
            } else {
                return CGSize.zero
            }
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, viewForSupplementaryElementOfKind kind: String,
                        at indexPath: IndexPath) -> UICollectionReusableView {
        if collectionView == self.rightCollectionView && kind == UICollectionView.elementKindSectionHeader {
            if indexPath.section > 0 {
                let header = collectionView.dequeueReusableSupplementaryView(ofKind: kind,
                                                                             withClass: FullLoadCategoryHeaderView.self,
                                                                             for: indexPath)
                let secondCategory = self.firstCategory.childList[indexPath.section-1]
                header.titleLabel.text = secondCategory.categoryName
                return header
            } else {
                let header = collectionView.dequeueReusableSupplementaryView(ofKind: kind,
                                                                             withClass: ArticleFullLoadLevelOneCategoryHeaderView.self,
                                                                             for: indexPath)
                header.headerType = .mirrorStore
                header.category = self.firstCategory
                header.clickBolck = { [weak self] (tempCategory) in
                    guard let self = self else { return }
                    if let tempCategory = tempCategory as? Category, tempCategory.categoryCode.count > 0 {
                        self.selectedCategory = tempCategory
                        self.rightCollectionView.reloadData()
                        if let godsListVC = self.navigationController?.children.first(where: { $0.isKind(of: VirtualStoreGoodsCategoryListViewController.self) }),
                           let storeGoodsListVC = godsListVC as? VirtualStoreGoodsCategoryListViewController {
                            self.selectSubject.onNext((tempCategory, self.firstCategory))
                            self.navigationController?.popToViewController(storeGoodsListVC, animated: true)
                        } else {
                            // 分类商品列表
                            let storeGoodsListVC = VirtualStoreGoodsCategoryListViewController()
                            storeGoodsListVC.firstCategory = self.firstCategory
                            storeGoodsListVC.stationCode = self.stationCode
                            storeGoodsListVC.selectedCategory = tempCategory
                            storeGoodsListVC.toolBarStyle = self.toolBarStyle
                            self.navigationController?.pushViewController(storeGoodsListVC)
                        }
                    }
                }
                return header
            }
        }
        return UICollectionReusableView()
    }
    
    func collectionView(_ collectionView: UICollectionView, willDisplay cell: UICollectionViewCell, forItemAt indexPath: IndexPath) {
        if collectionView == self.rightCollectionView {
            let secondCategory = self.firstCategory.childList[indexPath.section-1]
            if indexPath.item > 0 {
                let category = secondCategory.childList[indexPath.item-1]
                cell.isSelected = (self.selectedCategory?.categoryCode == category.categoryCode)
            } else {
                cell.isSelected = (self.selectedCategory?.categoryCode == secondCategory.categoryCode)
            }
        } else {
            let category = self.viewModel.goodsClassificationList.value[indexPath.item]
            cell.isSelected = (category.categoryCode == self.firstCategory.categoryCode)
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, referenceSizeForHeaderInSection section: Int) -> CGSize {
        if collectionView == self.rightCollectionView {
            if section <= 0 {
                return CGSize(width: QWidthScreen - self.maxLeftWidth, height: 70)
            }
            return FullLoadCategoryHeaderView.size
        }
        return .zero
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        if collectionView == self.leftCollectionView {
            self.firstCategory = self.viewModel.goodsClassificationList.value[indexPath.item]
            self.leftCollectionView.si.reloadDataWithStyle()
            self.rightCollectionView.reloadData()
            
            if self.type == 2 {
                self.leftSelectIndex = indexPath.item
                let params = ["index":  self.leftSelectIndex]
                Tracker.track(event: SysAnalyticsVirtualStoreEventName.xxfmirrorstore_alltype_type.rawValue, properties: params)
            }
        } else {
            if self.type == 2 {
                let params = ["index": self.leftSelectIndex, "levelIndex": indexPath.item]
                Tracker.track(event: SysAnalyticsVirtualStoreEventName.xxfmirrorstore_alltype_type_tag.rawValue, properties: params)
            }
            if indexPath.section > 0 {
                let tempSelectedCategory = self.firstCategory.childList[indexPath.section-1]
                if indexPath.item > 0 {
                    self.selectedCategory = tempSelectedCategory.childList[indexPath.item-1]
                } else {
                    self.selectedCategory = tempSelectedCategory
                }
                if let godsListVC = self.navigationController?.children.first(where: { $0.isKind(of: VirtualStoreGoodsCategoryListViewController.self) }),
                   let storeGoodsListVC = godsListVC as? VirtualStoreGoodsCategoryListViewController {
                    self.selectSubject.onNext((self.selectedCategory!, self.firstCategory))
                    self.navigationController?.popToViewController(storeGoodsListVC, animated: true)
                } else {
                    // 分类商品列表
                    let storeGoodsListVC = VirtualStoreGoodsCategoryListViewController()
                    storeGoodsListVC.firstCategory = self.firstCategory
                    storeGoodsListVC.stationCode = self.stationCode
                    storeGoodsListVC.selectedCategory = self.selectedCategory
                    storeGoodsListVC.toolBarStyle = self.toolBarStyle
                    self.navigationController?.pushViewController(storeGoodsListVC)
                }
            }
        }
    }
}
