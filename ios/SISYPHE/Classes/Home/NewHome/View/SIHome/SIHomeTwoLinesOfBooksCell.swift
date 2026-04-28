//
//  SIHomeTwoLinesOfBooksCell.swift
//  SISYPHE
//
//  Created by blank on 2024/9/20.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEUIKit
import UIKit

public class SIHomeTwoLinesOfBooksCell: CardCell<SIHomeSpecialShortModel> {

    override var model: SIHomeSpecialShortModel? {
        didSet {
            guard let model = model else {
                layout.lastOffset = .zero
                collectionView.contentOffset.x = 0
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
            bookList = model.specialShortEntityList
        }
    }

    weak var delegate: SIHomeBookCellDelegate? {
        baseDelegate as? SIHomeBookCellDelegate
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
        contentView.addSubviews([collectionView])
        collectionView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.top.equalTo(SpacingMacro.spacing_s)
            make.height.equalTo(SIHomeBookCell.cellSize().height * 2 + ceil(SpacingMacro.spacing_xl))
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

    /// 曝光书本
    /// - Parameters:
    ///   - model: 书本
    ///   - index: 索引
    fileprivate func exposureBooks(_ keyItem: SIHomeBookModel, _ index: Int) {
        guard let model = model, let cardType = model.cardType else { return }
        //            商品SPU编码    GoodsSpuCode
        //            商品SPU名称    GoodsSpuName
        //            展示序号    DisplaySortNo
        Tracker.track(event: QBuryPoint.MainPagePopularAreaSmallerGoodsCardView, properties: ["GoodsSpuName": keyItem.productName, "GoodsSpuCode": keyItem.spuCode,
                                                "DisplaySortNo": index + 1])
    }

    class func cellHeight() -> CGFloat {
        return SIHomeBookCell.cellSize().height * 2 + ceil(SpacingMacro.spacing_xl) + ceil(SpacingMacro.spacing_s)
    }

    private lazy var layout: HomePageFlowLayout = {
        let layout = HomePageFlowLayout()
        layout.scrollPageWidth = SIHomeBookCell.cellSize().width * 3 + SpacingMacro.spacing_m * 3
        layout.sectionInset = UIEdgeInsets(top: 0, left: SpacingMacro.spacing_m, bottom: 0, right: SpacingMacro.spacing_m)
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

extension SIHomeTwoLinesOfBooksCell: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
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
        
        
        if let model = model, let cardType = model.cardType, cardType == .HIGH_POPULARITY_SMALL_CARD {
            //            商品SPU编码    GoodsSpuCode
            //            商品SPU名称    GoodsSpuName
            //            展示序号    DisplaySortNo
            Tracker.track(
                event: QBuryPoint.MainPagePopularAreaSmallerGoodsCardClick,
                properties: ["GoodsSpuCode":keyItem.spuCode,
                             "GoodsSpuName": keyItem.productName,
                             "DisplaySortNo": indexPath.item + 1]
            )
        }
    }

    public func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        return SIHomeBookCell.cellSize()
    }
}
