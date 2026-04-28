//
//  ArticleBookListCategoryVC.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/6/2.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QHeightBottom
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen

import UIKit
import JXSegmentedView
import RxDataSources
import SiSYPHEUrlRoutes

class ArticleBookListCategoryVC: SBaseViewController {
    var isSafeScrollToItem: Bool = true
    var isAll: Bool = false
    var maxLeftWidth: CGFloat = 92
    let viewModel = ArticleFullCategoryViewModel.instance
    private var isManuallyChoose: Bool = false
    var firstCategory: ArticleBookListCategoryDTO? {
        didSet {
            if !self.isManuallyChoose {
                self.safeScrollToItem()
            }
        }
    }
    var selectCategory: ArticleBookListCategoryDTO? {
        didSet {
            self.rightCollectionView.reloadData()
        }
    }
    override func viewDidDisappear(_ animated: Bool) {
        super.viewDidDisappear(animated)
        self.isManuallyChoose = false
    }
    override func viewDidLoad() {
        super.viewDidLoad()
        view.backgroundColor = .white
        self.customNavBarView.addSubview(navTitleView)
        navTitleView.snp.makeConstraints { make in
            make.bottom.equalToSuperview().offset(11)
            make.height.equalTo(55)
            make.width.equalTo(250)
            make.centerX.equalToSuperview()
        }
        
        for item in self.viewModel.categoryList.value {
            let count = UserDefaults.standard.integer(forKey: item.categoryId)
            if count <= 0 { /// 没记录过
                item.localBookTotal = item.rootArticleBookTotal
                UserDefaults.standard.set(item.rootArticleBookTotal, forKey: item.categoryId)
            }else{
                item.localBookTotal = count
            }
        }
        
//        self.customNavBarView.isHidden = true
        self.view.addSubview(self.leftCollectionView)
        self.leftCollectionView.snp.makeConstraints { (maker) in
            maker.top.equalToSuperview().offset(NavBarHeight+11)
            maker.left.bottom.equalToSuperview()
            maker.width.equalTo(maxLeftWidth)
        }
        self.view.addSubview(self.rightCollectionView)
        self.rightCollectionView.snp.makeConstraints { (maker) in
            maker.top.equalToSuperview().offset(NavBarHeight+11)
            maker.right.bottom.equalToSuperview()
            maker.left.equalTo(self.leftCollectionView.snp.right)
        }
        self.leftCollectionView.selectItem(at: IndexPath(item: 0, section: 0), animated: false,
                                           scrollPosition: UICollectionView.ScrollPosition(rawValue: 0))
        if self.firstCategory == nil {
            self.firstCategory = self.viewModel.categoryList.value.first
        }
    }
    
//    /// 第一次进入
//    func jugeFirst() -> Bool {
//        let flag = UserDefaults.standard.bool(forKey: "book_list_first")
//        if flag == false {
//            UserDefaults.standard.set(true, forKey: "book_list_first")
//            return true
//        }else{
//            return false
//        }
//    }

    func safeScrollToItem() {
        if let firstCategory = self.firstCategory {
            self.leftCollectionView.si.reloadDataWithStyle()
            self.rightCollectionView.reloadData()
            if let firstIndex = self.viewModel.categoryList.value.firstIndex(where: {$0.categoryId == firstCategory.categoryId}) {
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.1) {
                    self.leftCollectionView.safeScrollToItem(at: IndexPath(item: firstIndex, section: 0), at: .centeredVertically, animated: false)
                }
            }
            var itemIndex = 0
            if let index = self.firstCategory?.childNodes?.firstIndex(where: {
                if $0.categoryId == self.selectCategory?.categoryId {
                    return true
                } else {
                    if let childIndex = $0.childNodes?.firstIndex(where: {$0.categoryId == self.selectCategory?.categoryId ?? ""}) {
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
    }
    lazy var navTitleView = BookListTitleView()
    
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
        collectionView.alwaysBounceVertical = true
        collectionView.accessibilityValue = kContentListValue
        collectionView.contentInset = UIEdgeInsets.init(top: 0, left: 0, bottom: QHeightBottom, right: 0)
        return collectionView
    }()

    lazy var flowLayout: VerticalLeftAlignmentFlowLayout = {
        let layout = VerticalLeftAlignmentFlowLayout()
        layout.minimumLineSpacing = 12
        layout.minimumInteritemSpacing = 12
        layout.sectionInset = UIEdgeInsets(top: 0, left: 16, bottom: 0, right: 16)
        return layout
    }()

    lazy var rightCollectionView: UICollectionView = {
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: self.flowLayout)
        collectionView.backgroundColor = .xFAFAFA
        collectionView.showsVerticalScrollIndicator = false
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.alwaysBounceVertical = true
        collectionView.register(cellWithClass: FullLoadCategoryRightCell.self)
        collectionView.register(supplementaryViewOfKind: UICollectionView.elementKindSectionHeader, withClass: ArticleFullLoadCategoryHeaderView.self)
        collectionView.register(supplementaryViewOfKind: UICollectionView.elementKindSectionHeader, withClass: ArticleFullLoadLevelOneCategoryHeaderView.self)
        collectionView.contentInset = UIEdgeInsets.init(top: 0, left: 0, bottom: QHeightBottom, right: 0)
        return collectionView
    }()
}

extension ArticleBookListCategoryVC: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    func numberOfSections(in collectionView: UICollectionView) -> Int {
        if collectionView == self.leftCollectionView {
            return 1
        } else {
            return  ((self.firstCategory?.childNodes?.count ?? 0) + 1)
        }
    }

    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        if collectionView == self.leftCollectionView {
            return self.viewModel.categoryList.value.count
        } else {
            if section > 0 {
                if let tempCategory = self.firstCategory?.childNodes?[section-1] {
                    if let childNodesCount = tempCategory.childNodes?.count {
                        return childNodesCount + 1 //+1全部分类
                    }
                    return 1//+1全部分类
                }
                return 0
            }
            return 0
        }
    }

    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        if collectionView == self.leftCollectionView {
            let cell = collectionView.dequeueReusableCell(withClass: FullLoadCategoryLeftCell.self, for: indexPath)
            let item = self.viewModel.categoryList.value[indexPath.item]
            cell.categoryName = item.categoryName
            cell.count = item.rootArticleBookTotal - item.localBookTotal
            return cell
        } else {
            let cell = collectionView.dequeueReusableCell(withClass: FullLoadCategoryRightCell.self, for: indexPath)
            if indexPath.section > 0 {
                if let tempCategorys = self.firstCategory?.childNodes?[indexPath.section-1] {
                    if indexPath.item > 0 {
                        if let tempChildCategorys =  tempCategorys.childNodes {
                            cell.titleLabel.text = tempChildCategorys[indexPath.item-1].categoryName
                        }
                    } else {
                        cell.titleLabel.text = "全部"
                    }
                }
            }
            return cell
        }
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        if collectionView == self.leftCollectionView {
            // 2行需要改变高度才能装得下
            if self.viewModel.categoryList.value[indexPath.item].lineWidth > 60 {
                return CGSize(width: self.maxLeftWidth, height: 87)
            }else{
                return CGSize(width: self.maxLeftWidth, height: 64)
            }
        } else {
            if indexPath.section > 0 {
                if let tempCategorys = self.firstCategory?.childNodes?[indexPath.section-1] {
                    var categoryName = ""
                    if indexPath.item == 0 {
                        categoryName = "全部"
                    } else {
                        if let tempChildCategorys =  tempCategorys.childNodes {
                            categoryName = tempChildCategorys[indexPath.item-1].categoryName
                        }
                    }
                    let nameWidth = categoryName.si.widthForComment(font: .xRegular(14))
                    let minWidth = (QWidthScreen - self.maxLeftWidth - 32 - 24) / 3
                    return CGSize(width: max(minWidth, nameWidth + 16), height: 32)
                }
            }
            return CGSize(width: 0 , height: 0)
        }
    }

    func collectionView(_ collectionView: UICollectionView, viewForSupplementaryElementOfKind kind: String, at indexPath: IndexPath) -> UICollectionReusableView {
        if collectionView == self.rightCollectionView && kind == UICollectionView.elementKindSectionHeader {
            if indexPath.section > 0 {
                let header = collectionView.dequeueReusableSupplementaryView(ofKind: kind, withClass: ArticleFullLoadCategoryHeaderView.self, for: indexPath)
                if let tempCategory = self.firstCategory?.childNodes?[indexPath.section-1] {
                    header.tempCategory = tempCategory
                }
                return header
            } else {
                let header = collectionView.dequeueReusableSupplementaryView(ofKind: kind, withClass: ArticleFullLoadLevelOneCategoryHeaderView.self, for: indexPath)
                header.bookListCategory = self.firstCategory
                header.clickBolck = { (tempCategory) in
                    if let tempCategory = tempCategory as? ArticleBookListCategoryDTO {
                        routeToURL(SiSYPHEURLPathMap.routeReadBookSelectionList.rawValue, ["categoryId": tempCategory.categoryId, "categoryPath": tempCategory.categoryPath])
                    }
                }
                return header
            }
        }
        return UICollectionReusableView()
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, referenceSizeForHeaderInSection section: Int) -> CGSize {
        if collectionView == self.rightCollectionView {
            if section > 0 {
                return FullLoadCategoryHeaderView.size
            } else {
                return CGSize.init(width: QWidthScreen-self.maxLeftWidth, height: 70.fit)
            }
        }
        return .zero
    }
    func collectionView(_ collectionView: UICollectionView, willDisplay cell: UICollectionViewCell, forItemAt indexPath: IndexPath) {
        if collectionView == self.rightCollectionView {
            if indexPath.section > 0 {
                guard let selected = self.selectCategory else { return }
                if let tempCategory = self.firstCategory?.childNodes?[indexPath.section-1] {
                    if indexPath.item > 0 {
                        if let tempChildCategorys =  tempCategory.childNodes {
                            cell.isSelected = (selected.categoryId == tempChildCategorys[indexPath.item-1].categoryId)
                        }
                    } else {
                        cell.isSelected = (selected.categoryId == tempCategory.categoryId)
                    }
                }
            }
        } else {
            let category = self.viewModel.categoryList.value[indexPath.item]
            if let firstCategory = self.firstCategory {
                cell.isSelected = (category.categoryId == firstCategory.categoryId)
            }
        }
    }

    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        self.isManuallyChoose = true
        if collectionView == self.leftCollectionView {
            /// 处理本地消息
            let item = self.viewModel.categoryList.value[indexPath.item]
            let totalCount = item.rootArticleBookTotal
            item.localBookTotal = totalCount
            UserDefaults.standard.set(totalCount, forKey: item.categoryId)
            self.firstCategory = item
            
            self.leftCollectionView.si.reloadDataWithStyle()
            self.rightCollectionView.reloadData()
            self.rightCollectionView.safeScrollToItem(at: IndexPath.init(row: 0, section: 0), at: .top, animated: false)
        } else {
            if indexPath.section > 0 {
                if let tempCategory = self.firstCategory?.childNodes?[indexPath.section-1] {
                    if indexPath.item == 0 {
                        self.selectCategory = tempCategory
                    } else {
                        if let tempChildCategorys =  tempCategory.childNodes {
                            self.selectCategory = tempChildCategorys[indexPath.item-1]
                        }
                    }
                    self.selectCategory?.type = 2
                    self.rightCollectionView.reloadData()
                }
            }
            routeToURL(SiSYPHEURLPathMap.routeReadBookSelectionList.rawValue, ["categoryId": self.selectCategory?.categoryId ?? "", "categoryPath": self.selectCategory?.categoryPath ?? ""])
        }
    }
}

extension ArticleBookListCategoryVC: JXSegmentedListContainerViewListDelegate {
    func listView() -> UIView {
        return self.view
    }
}
