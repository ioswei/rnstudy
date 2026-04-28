//
//  ChildrenFullCategoryChildVC.swift
//  SISYPHE
//
//  Created by sy.best on 2022/11/7.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.PublishSubject
import let SiSYPHEBase.QWidthScreen

import UIKit
import SnapKit
// import GrowingAutoTrackKit


class ChildrenFullCategoryChildVC: SBaseViewController {
    private var leftCategoryList = [ChildrenCategoryModel]()
    var ageTagCode: String = "" {
        didSet {
            let tempFirstCategory = self.leftFirstCategory
            self.leftFirstCategory = tempFirstCategory
        }
    }
    var maxLeftWidth: CGFloat = 98
    var leftFirstCategory: ChildrenCategoryModel? {
        didSet {
            if let category = leftFirstCategory, !category.categoryCode.isEmpty {
                self.leftCollectionView.si.reloadDataWithStyle()
                self.viewModel.firstCategory = category
                self.viewModel.queryChildrenTopicTag(ageTagCode: self.ageTagCode,
                                                     childTopicCategoryCode: category.categoryCode) { [weak self] (list) in
                    self?.leftFirstCategory?.childList = list
                    self?.viewModel.firstCategory = self?.leftFirstCategory
                    self?.rightCollectionView.si.reloadDataWithStyle()
                }
            }
        }
    }
    override func viewDidLoad() {
        super.viewDidLoad()
        self.viewLayout()
        self.bind()
    }
    
    func bind() {
        self.viewModel.queryChildrenCategory { [weak self] (list) in
            self?.leftCategoryList = list
            self?.leftFirstCategory = list.first
        }
    }
    
    func viewLayout() {
        self.customNavBarView.isHidden = true
        self.view.backgroundColor = .white
        self.view.addSubview(self.leftCollectionView)
        self.leftCollectionView.snp.makeConstraints { (maker) in
            maker.top.equalTo(0)
            maker.leading.bottom.equalToSuperview()
            maker.width.equalTo(self.maxLeftWidth)
        }
        self.view.addSubview(self.rightCollectionView)
        self.rightCollectionView.snp.makeConstraints { (maker) in
            maker.top.equalTo(0)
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
        collectionView.backgroundColor = UIColor(hex: 0xFFE8C4)
        collectionView.showsVerticalScrollIndicator = false
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.register(cellWithClass: ChildrenFullCategoryLeftCell.self)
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
        collectionView.accessibilityValue = kContentListValue
        collectionView.register(cellWithClass: ChildrenFullCategoryRightCell.self)
        collectionView.register(supplementaryViewOfKind: UICollectionView.elementKindSectionHeader,
                                withClass: FullLoadCategoryHeaderView.self)
        collectionView.register(supplementaryViewOfKind: UICollectionView.elementKindSectionHeader,
                                withClass: ArticleFullLoadLevelOneCategoryHeaderView.self)
        collectionView.contentInset = UIEdgeInsets.init(top: 0, left: 0, bottom: 20, right: 0)
        return collectionView
    }()
    
    var viewModel = ChildrenViewModel()
    var selectSubject = PublishSubject<(Category, Category)>()
    
    var selectedCategory: Category? {
        didSet {
            self.rightCollectionView.si.reloadDataWithStyle()
        }
    }
    var leftCollectionSelectIndex: Int = 0
}

extension ChildrenFullCategoryChildVC: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    func numberOfSections(in collectionView: UICollectionView) -> Int {
        if collectionView == self.leftCollectionView {
            return 1
        } else {
            return (self.viewModel.firstCategory?.childList.count ?? 0) + 1
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        if collectionView == self.leftCollectionView {
            return leftCategoryList.count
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
            let cell = collectionView.dequeueReusableCell(withClass: ChildrenFullCategoryLeftCell.self, for: indexPath)
            let category = leftCategoryList[indexPath.item]
            cell.categoryName = category.categoryName
            if indexPath.item == self.leftCollectionSelectIndex {
                if indexPath.item == 0 {
                    cell.style = .top
                    if leftCategoryList.count == 1 {
                        cell.rightBottomView.isHidden = false
                    }
                } else if indexPath.item == self.leftCategoryList.count - 1 {
                    cell.rightBottomView.isHidden = false
                    cell.rightTopView.isHidden = false
                    cell.style = .bottom
                } else {
                    cell.style = .middle
                    cell.rightTopView.isHidden = false
                }
            }
            if cell.style == .top || cell.style == .middle {
                if indexPath.item == self.leftCollectionSelectIndex + 1 {
                    cell.rightOtherView.isHidden = false
                }
            } else if leftCategoryList.count == 2 &&
                        self.leftCollectionSelectIndex == 0 &&
                        indexPath.item == 1 {
                cell.rightOtherView.isHidden = false
            }
            return cell
        } else {
            let cell = collectionView.dequeueReusableCell(withClass: ChildrenFullCategoryRightCell.self, for: indexPath)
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
                header.headerType = .children
                header.childrenCategory = category
                header.clickBolck = { [weak self] (tempCategory) in
                    if let category = tempCategory as? ChildrenCategoryModel {
                        let goodsListVC = ChildrenGoodsListVC()
                        goodsListVC.ageTagCode = self?.ageTagCode ?? ""
                        goodsListVC.categoryCode = category.categoryCode
                        self?.navigationController?.pushViewController(goodsListVC, animated: true)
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
            let category = leftCategoryList[indexPath.item]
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
            self.leftCollectionSelectIndex = indexPath.item
            self.leftFirstCategory = leftCategoryList[indexPath.item]
            
            self.leftCollectionView.si.reloadDataWithStyle()
            self.rightCollectionView.si.reloadDataWithStyle()
        } else {
            if indexPath.section > 0 {
                var selectedCategory = self.viewModel.firstCategory?.childList[indexPath.section-1]
                if indexPath.item > 0 {
                    let category = selectedCategory?.childList[indexPath.item-1]
                    selectedCategory = category
                }
                if let selectedCategory = selectedCategory {
                    let goodsListVC = ChildrenGoodsListVC()
                    goodsListVC.ageTagCode = self.ageTagCode
                    goodsListVC.categoryCode = selectedCategory.categoryCode
                    
                 
                    self.navigationController?.pushViewController(goodsListVC, animated: true)
                }
            }
        }
    }
}
