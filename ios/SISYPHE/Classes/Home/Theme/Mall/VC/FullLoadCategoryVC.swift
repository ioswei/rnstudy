//
//  FullLoadCategoryVC.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/7/7.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.PublishSubject
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUrlRoutes

import UIKit


class FullLoadCategoryVC: SBaseViewController {

    var maxLeftWidth: CGFloat = 88
    var leftFirstCategory: Category? {
        didSet {
            if let category = leftFirstCategory, !category.categoryCode.isEmpty {
                self.viewModel.firstCategory = category
                self.leftCollectionView.si.reloadDataWithStyle()
            }
        }
    }
    override func viewDidLoad() {
        super.viewDidLoad()
      
        self.pageViewName = "商城-全部分类页"
        self.viewLayout()
    }

    override func willMove(toParent parent: UIViewController?) {
        super.willMove(toParent: parent)
        if parent == nil {
            Tracker.track(event: SysAnalyticsStoreEventName.clickStoreAllTypeBack.rawValue)
        }
    }

    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        let leftCategories = Category.root.childList
        if let leftCategory = self.leftFirstCategory,
           let leftIndex = leftCategories.firstIndex(where: { $0.categoryCode == leftCategory.categoryCode }),
           !self.leftCollectionView.indexPathsForVisibleItems.contains(where: { $0.item == leftIndex }) {
            DispatchQueue.main.async {
                self.leftCollectionView.safeScrollToItem(at: IndexPath(item: leftIndex, section: 0),
                                                         at: .centeredVertically, animated: false)
            }
            var item = 0
            if let selectedCategory = self.selectedCategory,
               let section = leftCategory.childList.firstIndex(where: { category in
                if category.categoryCode == selectedCategory.categoryCode {
                    return true
                } else {
                    if let index = category.childList
                        .firstIndex(where: { $0.categoryCode == selectedCategory.categoryCode }) {
                        item = index
                        return true
                    }
                    return false
                }
               }) {
                let indexPath = IndexPath(item: item, section: section + 1)
                if !self.rightCollectionView.indexPathsForVisibleItems.contains(indexPath) {
                    DispatchQueue.main.async {
                        self.rightCollectionView.safeScrollToItem(at: indexPath,
                                                                  at: .centeredVertically,
                                                                  animated: false)
                    }
                }
            }
            ///执行选中事件，为展示二级列表
            self.collectionView(self.leftCollectionView, didSelectItemAt: IndexPath(row: leftIndex, section: 0))
        }
    }

    func viewLayout() {
        self.customTitle = "全部分类"
        self.view.backgroundColor = .white
        self.maxLeftWidth = 92
        self.view.addSubview(self.leftCollectionView)
        self.leftCollectionView.snp.makeConstraints { (maker) in
            maker.top.equalTo(NavBarHeight)
            maker.leading.bottom.equalToSuperview()
            maker.width.equalTo(self.maxLeftWidth)
        }
        self.view.addSubview(self.rightCollectionView)
        self.rightCollectionView.snp.makeConstraints { (maker) in
            maker.top.equalTo(NavBarHeight)
            maker.trailing.bottom.equalToSuperview()
            maker.left.equalTo(self.leftCollectionView.snp.right)
        }
        self.leftCollectionView.safeScrollToItem(at: IndexPath(item: 0, section: 0), at: .top, animated: false)
    }

    // MARK: Properties
    lazy var leftCollectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.minimumLineSpacing = 0
        layout.minimumInteritemSpacing = 0
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .white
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
        layout.sectionInset = UIEdgeInsets(top: 0, left: 13, bottom: 0, right: 13)
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .xFAFAFA
        collectionView.showsVerticalScrollIndicator = false
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.register(cellWithClass: FullLoadCategoryRightCell.self)
        collectionView.register(supplementaryViewOfKind: UICollectionView.elementKindSectionHeader,
                                withClass: FullLoadCategoryHeaderView.self)
        collectionView.register(supplementaryViewOfKind: UICollectionView.elementKindSectionHeader,
                                withClass: ArticleFullLoadLevelOneCategoryHeaderView.self)
        collectionView.contentInset = UIEdgeInsets.init(top: 0, left: 0, bottom: 20, right: 0)
        return collectionView
    }()

    var viewModel = FullLoadCategoryViewModel()
    var selectSubject = PublishSubject<(Category, Category)>()

    var selectedCategory: Category? {
        didSet {
            self.rightCollectionView.reloadData()
        }
    }
    var leftCollectionSelectIndex: Int = 0
}

extension FullLoadCategoryVC: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    func numberOfSections(in collectionView: UICollectionView) -> Int {
        if collectionView == self.leftCollectionView {
            return 1
        } else {
            return (self.viewModel.firstCategory?.childList.count ?? 0) + 1
        }
    }

    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        if collectionView == self.leftCollectionView {
            return Category.root.childList.count
        } else {
            if section > 0 {
                if let category = self.viewModel.firstCategory?.childList[section-1] {
                    return category.childList.count + 1
                }
            }
            return 0
        }
    }

    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        if collectionView == self.leftCollectionView {
            let cell = collectionView.dequeueReusableCell(withClass: FullLoadCategoryLeftCell.self, for: indexPath)
            let category = Category.root.childList[indexPath.item]
            cell.categoryName = category.categoryName
            return cell
        } else {
            let cell = collectionView.dequeueReusableCell(withClass: FullLoadCategoryRightCell.self, for: indexPath)
            if indexPath.section > 0 {
                if indexPath.item > 0 {
                    let secondCategory = self.viewModel.firstCategory?.childList[indexPath.section-1]
                    let category = secondCategory?.childList[indexPath.item-1]
                    cell.titleLabel.text = category?.categoryName ?? ""
                } else {
                    cell.titleLabel.text = "全部"
                }
            }
            return cell
        }
    }

    func collectionView(_ collectionView: UICollectionView, layout
                            collectionViewLayout: UICollectionViewLayout,
                        sizeForItemAt indexPath: IndexPath) -> CGSize {
        if collectionView == self.leftCollectionView {
            return CGSize(width: self.maxLeftWidth, height: 64)
        } else {
            if indexPath.section > 0 {
                var categoryName = "全部"
                if indexPath.item > 0 {
                    let secondCategory = self.viewModel.firstCategory?.childList[indexPath.section-1]
                    guard let category = secondCategory?.childList[indexPath.item-1] else { return .zero }
                    categoryName = category.categoryName
                }
                let nameWidth = categoryName.si.widthForComment(font: .xLight(14))
                let minWidth = (QWidthScreen - self.maxLeftWidth - 26 - 24) / 3
                return CGSize(width: max(minWidth, nameWidth + 16), height: 30)
            } else {
                return .zero
            }
        }
    }

    func collectionView(_ collectionView: UICollectionView,
                        viewForSupplementaryElementOfKind kind: String,
                        at indexPath: IndexPath) -> UICollectionReusableView {
        if collectionView == self.rightCollectionView && kind == UICollectionView.elementKindSectionHeader {
            if indexPath.section > 0 {
                let header = collectionView.dequeueReusableSupplementaryView(ofKind: kind, withClass: FullLoadCategoryHeaderView.self, for: indexPath)
                let category = self.viewModel.firstCategory?.childList[indexPath.section-1]
                header.titleLabel.text = category?.categoryName ?? ""
                return header
            } else {
                let header = collectionView.dequeueReusableSupplementaryView(ofKind: kind, withClass: ArticleFullLoadLevelOneCategoryHeaderView.self, for: indexPath)
                let category = self.viewModel.firstCategory
                header.headerType = .mall
                header.category = category
                header.clickBolck = { [weak self] (tempCategory) in
                    guard let self = self else { return }
                    if  let tempCategory = tempCategory as? Category {
                        self.selectedCategory = tempCategory
                        self.rightCollectionView.reloadData()
                        let fullFirstCategory = self.viewModel.firstCategory ?? Category()
                        if let goodsListVC = self.navigationController?.children.first(where: { $0.isKind(of: SecondLevelGoodsListVC.self) }) {
                            self.selectSubject.onNext((tempCategory, fullFirstCategory))
                            self.navigationController?.popToViewController(goodsListVC, animated: true)
                        } else {
                            // 分类商品列表
                            routeToURL(URLPathMap.routeSecondLevelGoodsListVC, context: tempCategory)
                        }
                    }
                }
                return header
            }
        }
        return UICollectionReusableView()
    }

    func collectionView(_ collectionView: UICollectionView,
                        willDisplay cell: UICollectionViewCell,
                        forItemAt indexPath: IndexPath) {
        if collectionView == self.rightCollectionView {
            guard let selected = self.selectedCategory else { return }
            if indexPath.section > 0 {
                let secondCategory = self.viewModel.firstCategory?.childList[indexPath.section-1]
                if indexPath.item > 0 {
                    let category = secondCategory?.childList[indexPath.item - 1]
                    cell.isSelected = (selected.categoryCode == category?.categoryCode)
                } else {
                    cell.isSelected = (selected.categoryCode == secondCategory?.categoryCode)
                }
            }
        } else {
            let category = Category.root.childList[indexPath.item]
            if let firstCategory = self.viewModel.firstCategory {
                cell.isSelected = (category.categoryCode == firstCategory.categoryCode)
            }
        }
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, referenceSizeForHeaderInSection section: Int) -> CGSize {
        if collectionView == self.rightCollectionView {
            if section <= 0 {
                return CGSize.init(width: QWidthScreen - self.maxLeftWidth, height: 70)
            }
            return FullLoadCategoryHeaderView.size
        }
        return .zero
    }

    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        if collectionView == self.leftCollectionView {
            self.viewModel.firstCategory = Category.root.childList[indexPath.item]
            self.leftCollectionView.si.reloadDataWithStyle()
            self.rightCollectionView.reloadData()

            self.leftCollectionSelectIndex = indexPath.row
            let clickParams = ["index": self.leftCollectionSelectIndex, "typeId": self.viewModel.firstCategory?.categoryCode ?? ""] as [String : Any]
            Tracker.track(event: SysAnalyticsStoreEventName.clickStoreAllType.rawValue, properties: clickParams)
        } else {
            if indexPath.section > 0 {
                var selectedCategory = self.viewModel.firstCategory?.childList[indexPath.section-1]
                if indexPath.item > 0 {
                    let category = selectedCategory?.childList[indexPath.item-1]
                    selectedCategory = category
                }
                if let selectedCategory = selectedCategory {
                    let clickParams = ["index": self.leftCollectionSelectIndex, "index2": indexPath.row, "typeId": selectedCategory.categoryCode] as [String : Any]
                    Tracker.track(event: SysAnalyticsStoreEventName.clickStoreAllTypeTag.rawValue, properties: clickParams)
                    let fullFirstCategory = self.viewModel.firstCategory ?? Category()
                    if let goodsListVC = self.navigationController?.children.first(where: { $0.isKind(of: SecondLevelGoodsListVC.self) }) {
                        self.selectSubject.onNext((selectedCategory, fullFirstCategory))
                        self.navigationController?.popToViewController(goodsListVC, animated: true)
                    } else {
                        // 分类商品列表
                        routeToURL(URLPathMap.routeSecondLevelGoodsListVC, context: selectedCategory)
                    }
                }

            }
        }
    }
}
