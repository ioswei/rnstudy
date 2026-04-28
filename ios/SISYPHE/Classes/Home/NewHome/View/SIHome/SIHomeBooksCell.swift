//
//  SIHomeBooksCell.swift
//  SISYPHE
//
//  Created by blank on 2024/4/28.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import Combine
import JXSegmentedView
import SiSYPHEUIKit
import SiSYPHEUrlRoutes
import UIKit

public protocol SIHomeBookCellDelegate: CardCellDelegate {
    /// 加载更多
    func cell(_ cell: SIHomeBooksCell, reloadMoreWith model: SIHomeCategoryModel)

    /// 点击分类更多
    func cell(_ cell: SIHomeBooksCell, categoryMoreWith model: SIHomeCategoryModel)

    /// 点击分类标签重置数据
    func cell(_ cell: SIHomeBooksCell, resetWith model: SIHomeCategoryModel, categoryCode: String)
}

public class SIHomeBooksCell: CardCell<SIHomeCategoryModel> {
    static let topViewHeight = ceil(28.sfit)

    override var model: SIHomeCategoryModel? {
        didSet {
            guard let model = model else {
                layout.lastOffset = .zero
                collectionView.contentOffset.x = 0
                topTitles.titles = []
                topView.reloadData()
                collectionView.reloadData()
                return
            }
            if model == oldValue {
                for cell in collectionView.visibleCells {
                    if let cell = cell as? SIHomeBookCell, let indexPath = collectionView.indexPath(for: cell) {
                        let keyItem = bookList[indexPath.row]
                        exposureBooks(keyItem, indexPath.row)
                    }
                }
                layout.lastOffset = model.layoutOffsets
                collectionView.contentOffset = model.collectionViewOffsets
                return
            }
            categoryLabelList = model.categoryLabelList
            bookList = model.categoryFirstPageList
            if model.selectCategoryLabelModel == nil {
                model.selectCategoryLabelModel = categoryLabelList.first
            }
            moreButton.isHidden = model.cardType == .CATEGORY_SELL_WELL || model.cardType == .SOON_UP_SMALL_CARD || model.cardType == .EXQUISITE_SMALL_CARD
            topView.snp.remakeConstraints { make in
                make.top.left.equalToSuperview()
                if moreButton.isHidden {
                    make.right.equalToSuperview()
                } else {
                    make.right.equalTo(moreButton.snp.left).offset(-SpacingMacro.spacing_xs)
                }
                make.height.equalTo(SIHomeBooksCell.topViewHeight)
            }
        }
    }

    weak var delegate: SIHomeBookCellDelegate? {
        baseDelegate as? SIHomeBookCellDelegate
    }

    private var categoryLabelList: [SIHomeCategoryLabelModel] = [] {
        didSet {
            if oldValue == categoryLabelList {
                return
            }
            var array: [String] = []
            var selectIndex: Int?
            for (index, indexModel) in categoryLabelList.enumerated() {
                if let model = model, let selectCategoryLabelModel = model.selectCategoryLabelModel {
                    if indexModel.categoryCode == selectCategoryLabelModel.categoryCode {
                        selectIndex = index
                    }
                }
                array.append(indexModel.categoryName)
            }
            topTitles.titles = array
            topView.reloadData()
            topView.selectItemAt(index: selectIndex ?? 0)
        }
    }

    private var bookList: [SIHomeBookModel] = [] {
        didSet {
            guard let model = model else { return }
            if oldValue == bookList {
                layout.lastOffset = model.layoutOffsets
                collectionView.contentOffset = model.collectionViewOffsets
                return
            }
            collectionView.reloadData { [weak self] in
                self?.layout.lastOffset = model.layoutOffsets
                self?.collectionView.contentOffset = model.collectionViewOffsets
            }
        }
    }

    override public func viewLayout() {
        contentView.addSubviews([topView, collectionView, moreButton])
        topView.snp.makeConstraints { make in
            make.left.top.right.equalToSuperview()
            make.height.equalTo(SIHomeBooksCell.topViewHeight)
        }
        moreButton.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.height.equalTo(SIHomeBooksCell.topViewHeight)
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_m)
        }
        collectionView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(topView.snp.bottom)
            make.height.equalTo(SIHomeBookCell.cellSize().height * 2 + ceil(SpacingMacro.spacing_xl) + ceil(SpacingMacro.spacing_m))
        }
    }

    @discardableResult
    func showFindSimilarBooksGuideIfNeeded() -> Bool {
        for index in 0 ..< collectionView.numberOfItems(inSection: 0) {
            if let cell = collectionView.cellForItem(at: IndexPath(row: index, section: 0)) as? SIHomeBookCell,
               cell.isValid
            {
                if !cell.frame.intersects(collectionView.bounds) {
                    continue
                }
                if cell.showGuideIfNeeded() {
                    return true
                }
            }
        }
        return false
    }

    public func reloadData(_ array: [SIHomeBookModel]?, _ isReset: Bool) {
        if isReset {
            layout.lastOffset = .zero
            collectionView.contentOffset.x = 0
        }
        model?.categoryFirstPageList = array ?? []
        bookList = array ?? []
        collectionView.reloadData()
    }

    /// 曝光书本
    /// - Parameters:
    ///   - model: 书本
    ///   - index: 索引
    fileprivate func exposureBooks(_ keyItem: SIHomeBookModel, _ index: Int) {
        if let model = model {
            var type = ""
            if model.cardType == .SOON_UP_SMALL_CARD {
                type = QBuryPoint.MainPageComingSoonAreaSmallerGoodsCardView
            } else if model.cardType == .CATEGORY_SELL_WELL {
                type = QBuryPoint.MainPageRecommendAreaCategoryFloorGoodsCardView
            } else if model.cardType == .EXQUISITE_SMALL_CARD {
                type = QBuryPoint.MainPageSelectAreaSmallerGoodsCardView
            }

            Tracker.track(
                event: type,
                properties: [
                    "CurrentTab": model.selectCategoryLabelModel?.categoryName ?? "",
                    "GoodsSpuName": keyItem.productName,
                    "GoodsSpuCode": keyItem.spuCode,
                    "DisplaySortNo": index + 1,
                ]
            )
        }
    }

    @objc private func moreAction() {
        guard let model = model else { return }
        delegate?.cell(self, categoryMoreWith: model)
    }

    class func cellHeight() -> CGFloat {
        return SIHomeBooksCell.topViewHeight + SIHomeBookCell.cellSize().height * 2 + ceil(SpacingMacro.spacing_xl) + ceil(SpacingMacro.spacing_m)
    }

    private lazy var topTitles: JXSegmentedTitleDataSource = { // 顶部标题栏数据源
        let title = SISegmentTool.generateSegmentDataSource(type: .textBlock, titleArray: [
        ])
        return title
    }()

    private lazy var topView: JXSegmentedView = { // 线上顶部标题栏View
        let view = JXSegmentedView()
        view.backgroundColor = .white
        view.contentEdgeInsetLeft = SISegmentTool.edgeMargin
        view.contentEdgeInsetRight = SISegmentTool.edgeMargin
        view.dataSource = self.topTitles
        view.delegate = self
        return view
    }()

    private lazy var layout: HomePageFlowLayout = {
        let layout = HomePageFlowLayout()
        layout.scrollPageWidth = SIHomeBookCell.cellSize().width * 3 + SpacingMacro.spacing_m * 3
        //        let layout = UICollectionViewFlowLayout()
        layout.sectionInset = UIEdgeInsets(top: ceil(SpacingMacro.spacing_m), left: SpacingMacro.spacing_m, bottom: 0, right: SpacingMacro.spacing_m)
        layout.minimumLineSpacing = SpacingMacro.spacing_m
        layout.minimumInteritemSpacing = ceil(SpacingMacro.spacing_xl)
        layout.scrollDirection = .horizontal
        return layout
    }()

    private lazy var collectionView: UICollectionView = {
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .white
        collectionView.showsHorizontalScrollIndicator = false
        collectionView.register(cellWithClass: SIHomeBookCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        return collectionView
    }()

    private lazy var moreButton: SITextButton = {
        let textNoraml = SITextButton(size: .M)
        textNoraml.setColor(UIColor.color_text_icon_black_3, .normal)
        textNoraml.setTitle("更多", .normal)
        textNoraml.setImage(SIKitIcon(.chevron_right).si.imageWithTintColor(color: UIColor.color_text_icon_black_3), .normal, .center)
        textNoraml.addTarget(self, action: #selector(moreAction), for: .touchUpInside)
        return textNoraml
    }()

    // MARK: - super

    // 保存滚动位置
    override public func saveScrollPosition(indexPath: IndexPath) -> (CGPoint, CGPoint) {
        return (collectionView.contentOffset, layout.lastOffset)
    }

    // 恢复滚动位置
    override public func restoreScrollPosition(offsets: (CGPoint, CGPoint)) {
        collectionView.contentOffset = offsets.0
        layout.lastOffset = offsets.1
    }
}

// MARK: - UICollectionViewDataSource, UICollectionViewDelegateFlowLayout

extension SIHomeBooksCell: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    public func numberOfSections(in collectionView: UICollectionView) -> Int {
        return 1
    }

    public func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return bookList.count
    }

    public func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: SIHomeBookCell.self, for: indexPath)
        let keyItem = bookList[indexPath.row]
        cell.model = keyItem
        exposureBooks(keyItem, indexPath.row)
        return cell
    }

    public func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        let keyItem = bookList[indexPath.row]
        keyItem.hasClicked = true
        let goodModel = GoodsLinkModel()
        goodModel.spuCode = keyItem.spuCode
        goodModel.spuType = keyItem.spuType
        QLink.linkGoodsVC(from: goodModel)
        if let model = model {
            var type = ""
            if model.cardType == .SOON_UP_SMALL_CARD {
                type = QBuryPoint.MainPageComingSoonAreaSmallerGoodsCardClick
            } else if model.cardType == .CATEGORY_SELL_WELL {
                type = QBuryPoint.MainPageRecommendAreaCategoryFloorGoodsCardClick
            } else if model.cardType == .EXQUISITE_SMALL_CARD {
                type = QBuryPoint.MainPageSelectAreaSmallerGoodsCardClick
            }
            Tracker.track(
                event: type,
                properties: [
                    "CurrentTab": model.selectCategoryLabelModel?.categoryName ?? "",
                    "GoodsSpuName": keyItem.productName,
                    "GoodsSpuCode": keyItem.spuCode,
                    "DisplaySortNo": indexPath.item + 1,
                ]
            )
        }
    }

    public func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        return SIHomeBookCell.cellSize()
    }

    public func scrollViewDidScroll(_ scrollView: UIScrollView) {
        guard let model = model else { return }
        model.collectionViewOffsets = scrollView.contentOffset
        model.layoutOffsets = layout.lastOffset
        let offsetX = scrollView.contentOffset.x
        if offsetX > collectionView.contentSize.width - 40 {
            if model.hasNextPage {
                delegate?.cell(self, reloadMoreWith: model)
            }
        }
    }
}

extension SIHomeBooksCell: JXSegmentedViewDelegate {
    public func segmentedView(_ segmentedView: JXSegmentedView, canClickItemAt index: Int) -> Bool {
        if index == topView.selectedIndex {
            return false
        }
        return true
    }

    public func segmentedView(_ segmentedView: JXSegmentedView, didSelectedItemAt index: Int) {
        if let model = model, model.selectCategoryLabelModel != categoryLabelList[index] {
            model.selectCategoryLabelModel = categoryLabelList[index]
            delegate?.cell(self, resetWith: model, categoryCode: categoryLabelList[index].categoryCode)
        }
    }
}
