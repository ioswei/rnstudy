//
//  SearchResultGoodsCategoryFilterView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/2/25.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import protocol HandyJSON.HandyJSON
import class RxSwift.PublishSubject
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen

import UIKit

let RIGHT_WIDTH: CGFloat = QWidthScreen * (300.0 / 375.0)

enum GoodsSourceCategory {
    case all
    case book
    case culturalCreation
}

class SearchResultGoodsCategoryFilterView: UIView {
    
    var isFromNewSearch = false // 1.7.1 新版搜索接口 - 商品的筛选
    var newSearchViewModel = NewSearchViewModel()

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }

    required init?(coder: NSCoder) {
        super.init(coder: coder)
        self.viewLayout()
    }

    func viewLayout() {
        self.backgroundColor = .clear

        self.addSubview(self.dismissButton)
        self.dismissButton.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
        }

        self.addSubview(self.contentView)
        self.contentView.snp.makeConstraints { (maker) in
            maker.top.equalToSuperview()
            maker.bottom.trailing.equalToSuperview()
            maker.width.equalTo(RIGHT_WIDTH)
        }

        self.contentView.addSubview(self.categoryCollectionView)
        self.categoryCollectionView.snp.makeConstraints { (maker) in
            maker.top.equalToSuperview().offset(QHeightStatus)
            maker.leading.bottom.trailing.equalToSuperview()
        }

        self.contentView.transform.tx = RIGHT_WIDTH
    }

    func show(in view: UIView) {
        view.window?.addSubview(self)
        self.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
        }

        UIView.animate(withDuration: 0.25) {
            self.backgroundColor = .xBlack(0.4)
            self.contentView.transform = .identity
        }
    }

    func dismiss() {
        UIView.animate(withDuration: 0.25, animations: {
            self.backgroundColor = .clear
            self.contentView.transform.tx = RIGHT_WIDTH
        }) { (_) in
            self.removeFromSuperview()
        }
    }

    private lazy var dismissButton = UIButton().then { (button) in
        button.rx.tap.subscribe(onNext: { (_) in
            self.dismiss()
        }).disposed(by: self.rx.disposeBag)
    }

    private lazy var contentView = UIView().then { (view) in
        view.backgroundColor = .white
    }

    private lazy var categoryCollectionView: UICollectionView = {
        let layout = VerticalLeftAlignmentFlowLayout()
        layout.minimumLineSpacing = 12
        layout.minimumInteritemSpacing = 26
        layout.sectionInset = UIEdgeInsets(top: 0, left: 16, bottom: 8, right: 16)
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .white
        collectionView.showsVerticalScrollIndicator = false
        collectionView.contentInset = UIEdgeInsets(top: 0, left: 0, bottom: 12, right: 0)
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.register(cellWithClass: FullLoadCategoryRightCell.self)
        collectionView.register(supplementaryViewOfKind: UICollectionView.elementKindSectionHeader, withClass: FullLoadCategoryHeaderView.self)
        return collectionView
    }()

    lazy var selectSubject = PublishSubject<GoodsSourceCategory>()
    var goodsSourceCategory: GoodsSourceCategory = .all {
        didSet {
            if let filterModel = self.categoryArays.first {
                for subModel in filterModel.childList {
                    subModel.isSelected = (goodsSourceCategory == subModel.category)
                }
                self.categoryCollectionView.reloadData()
            }
        }
    }

    lazy var categoryArays: [GoodsSearchFilterModel] = {
        var arrays = [GoodsSearchFilterModel]()
        let filterModel = GoodsSearchFilterModel()
        filterModel.title = "筛选内容"

        let filterSubAllModel = GoodsSearchFilterSubModel()
        filterSubAllModel.category = .all
        filterSubAllModel.isSelected = true

        let filterSubBookModel = GoodsSearchFilterSubModel()
        filterSubBookModel.category = .book

        let filterSubWCModel = GoodsSearchFilterSubModel()
        filterSubWCModel.category = .culturalCreation

        filterModel.childList = [filterSubAllModel, filterSubBookModel, filterSubWCModel]

        arrays.append(filterModel)

        return arrays
    }()
}

extension SearchResultGoodsCategoryFilterView: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    func numberOfSections(in collectionView: UICollectionView) -> Int {
        return self.categoryArays.count
    }

    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        let child = self.categoryArays[section]
        return child.childList.count
    }

    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: FullLoadCategoryRightCell.self, for: indexPath)
        let child = self.categoryArays[indexPath.section]
        let grandChild = child.childList[indexPath.item]
        cell.titleLabel.text = grandChild.categoryName
        cell.titleLabel.font = .xLight(14)
//        cell.isSelected = grandChild.isSelected
        cell.configSelected(selected: grandChild.isSelected)
        
        return cell
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        let minWidth = (RIGHT_WIDTH - 32 - 52) / 3
        return CGSize(width: minWidth, height: 30)
    }

    func collectionView(_ collectionView: UICollectionView, viewForSupplementaryElementOfKind kind: String, at indexPath: IndexPath) -> UICollectionReusableView {
        if kind == UICollectionView.elementKindSectionHeader {
            let header = collectionView.dequeueReusableSupplementaryView(ofKind: kind, withClass: FullLoadCategoryHeaderView.self, for: indexPath)
            header.insetsLeft = 16
            let child = self.categoryArays[indexPath.section]
            header.titleLabel.text = child.title

            return header
        }

        return UICollectionReusableView()
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, referenceSizeForHeaderInSection section: Int) -> CGSize {
        CGSize(width: RIGHT_WIDTH, height: 46)
    }

    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        let child = self.categoryArays[indexPath.section]
        let grandChild = child.childList[indexPath.item]
        self.goodsSourceCategory = grandChild.category
        
        if isFromNewSearch {
            switch grandChild.category {
            case .all: // 全部
                self.newSearchViewModel.searchType = "6"
            case .book: // 图书商品
                self.newSearchViewModel.searchType = "2"
            case .culturalCreation: //文创
                self.newSearchViewModel.searchType = "5"
            }
            self.newSearchViewModel.getSearchResult(firstPage: true)
        } else {
            self.selectSubject.onNext(grandChild.category)
        }
        
        self.dismiss()
    }
}

// MARK: - 模型
class GoodsSearchFilterModel: HandyJSON {
    var title: String = ""
    var childList: [GoodsSearchFilterSubModel] = []
    required init() {

    }
}

class GoodsSearchFilterSubModel: HandyJSON {
    var isSelected: Bool = false
    var category: GoodsSourceCategory = .all
    var categoryName: String? {
        get {
            switch self.category {
            case .all:
                return "全部"
            case .book:
                return "图书"
            case .culturalCreation:
                return "文创"
            }
        }
    }
    required init() {

    }
}
