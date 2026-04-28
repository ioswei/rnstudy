//
//  SIHomeBooksSingleCell.swift
//  SISYPHE
//
//  Created by blank on 2024/4/28.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import Combine
import SiSYPHEUIKit
import SiSYPHEUrlRoutes
import UIKit

public protocol SIHomeBooksSingleCellDelegate: CardCellDelegate {
    func cell(_ cell: SIHomeBooksSingleCell, reloadMoreWith model: SIHomeSpecialShortModel)
}

public class SIHomeBooksSingleCell: CardCell<SIHomeSpecialShortModel> {
    override var model: SIHomeSpecialShortModel? {
        didSet {
            guard let model = model else {
                collectionView.reloadData()
                layout.lastOffset = .zero
                collectionView.contentOffset.x = 0
                return
            }
            if oldValue == model {
                for cell in collectionView.visibleCells {
                    if let cell = cell as? SIHomeBookCell, let indexPath = collectionView.indexPath(for: cell) {
                        let keyItem = model.specialShortEntityList[indexPath.row]
                        exposureBooks(keyItem, indexPath.row)
                    }
                }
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
        contentView.addSubview(collectionView)
        collectionView.snp.makeConstraints { make in
            make.left.right.bottom.top.equalToSuperview()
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

    func reloadData(_ array: [SIHomeBookModel]?, _ isReset: Bool) {
        guard let model = model else { return }
        if isReset {
            layout.lastOffset = .zero
            collectionView.contentOffset.x = 0
        }
        model.specialShortEntityList = array ?? []
        collectionView.reloadData { [weak self] in
            self?.layout.lastOffset = model.layoutOffsets
            self?.collectionView.contentOffset = model.collectionViewOffsets
        }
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
        let type: String = cardType == .HIGH_POPULARITY_SMALL_CARD ? QBuryPoint.MainPagePopularAreaSmallerGoodsCardView : QBuryPoint.MainPageExclusiveAreaSmallerGoodsCardView
        Tracker.track(event: type, properties: ["GoodsSpuName": keyItem.productName, "GoodsSpuCode": keyItem.spuCode,
                                                "DisplaySortNo": index + 1])
    }

    private lazy var layout: HomePageFlowLayout = {
        let layout = HomePageFlowLayout()
        layout.scrollPageWidth = SIHomeBookCell.cellSize().width * 3 + SpacingMacro.spacing_m * 3
//        let layout = UICollectionViewFlowLayout()
        layout.scrollDirection = .horizontal
        layout.minimumInteritemSpacing = SpacingMacro.spacing_m
        layout.minimumLineSpacing = SpacingMacro.spacing_m
        layout.sectionInset = UIEdgeInsets(top: SpacingMacro.spacing_l, left: SpacingMacro.spacing_m, bottom: 0, right: SpacingMacro.spacing_m)
        layout.itemSize = SIHomeBookCell.cellSize()
        return layout
    }()

    lazy var collectionView: UICollectionView = {
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .white
        collectionView.showsHorizontalScrollIndicator = false
        collectionView.register(cellWithClass: SIHomeBookCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        return collectionView
    }()

    class func cellHeight() -> CGFloat {
        return SIHomeBookCell.cellSize().height + SpacingMacro.spacing_l
    }
}

extension SIHomeBooksSingleCell: UICollectionViewDataSource, UICollectionViewDelegate {
    weak var delegate: SIHomeBooksSingleCellDelegate? {
        baseDelegate as? SIHomeBooksSingleCellDelegate
    }

    public func scrollViewDidScroll(_ scrollView: UIScrollView) {
        guard let model = model else { return }
        let offsetX = scrollView.contentOffset.x
        model.collectionViewOffsets = scrollView.contentOffset
        model.layoutOffsets = layout.lastOffset
        if offsetX > collectionView.contentSize.width - 40 {
            if model.hasNextPage {
                delegate?.cell(self, reloadMoreWith: model)
            }
        }
    }

    public func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        guard let model = model else { return 0 }
        return model.specialShortEntityList.count
    }

    public func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: SIHomeBookCell.self, for: indexPath)
        if let model = model {
            let keyItem = model.specialShortEntityList[indexPath.row]
            cell.model = keyItem
            exposureBooks(keyItem, indexPath.row)
        }

        return cell
    }

    public func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        if let model = model, let cardType = model.cardType {
            let keyItem = model.specialShortEntityList[indexPath.row]
            keyItem.hasClicked = true
            let bookModel = GoodsLinkModel()
            bookModel.spuCode = keyItem.spuCode
            bookModel.spuType = keyItem.spuType
            QLink.linkGoodsVC(from: bookModel)
            //            商品SPU编码    GoodsSpuCode
            //            商品SPU名称    GoodsSpuName
            //            展示序号    DisplaySortNo
            let type: String = cardType == .HIGH_POPULARITY_SMALL_CARD ? QBuryPoint.MainPagePopularAreaSmallerGoodsCardClick : QBuryPoint.MainPageExclusiveAreaSmallerGoodsCardClick
            Tracker.track(
                event: type,
                properties: [
                    "GoodsSpuName": keyItem.productName,
                    "GoodsSpuCode": keyItem.spuCode,
                    "DisplaySortNo": indexPath.item + 1
                ]
            )
        }
    }
}
