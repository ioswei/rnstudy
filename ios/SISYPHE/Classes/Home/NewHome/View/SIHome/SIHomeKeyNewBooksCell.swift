//
//  SIHomeKeyNewBooksCell.swift
//  SISYPHE
//
//  Created by blank on 2024/4/28.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.BaseCell
import class SiSYPHEBase.BaseCollectionCell
import let SiSYPHEBase.QWidthScreen

import SiSYPHEUIKit
import SiSYPHEUrlRoutes
import UIKit

public class SIHomeKeyNewBooksCell: CardCell<SIHomeSelectedBooksModel> {
    override var model: SIHomeSelectedBooksModel? {
        didSet {
            guard let model = model else {
                layout.lastOffset = .zero
                collectionView.contentOffset.x = 0
                return
            }
            if model == oldValue {
                layout.lastOffset = model.layoutOffsets
                collectionView.contentOffset = model.collectionViewOffsets
                exposureBuryPoint()
                return
            }
            collectionView.reloadData { [weak self] in
                self?.layout.lastOffset = model.layoutOffsets
                self?.collectionView.contentOffset = model.collectionViewOffsets
                self?.exposureBuryPoint()
            }
        }
    }

    override public func viewLayout() {
        contentView.addSubview(collectionView)
        collectionView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: floor(SpacingMacro.spacing_s), left: 0, bottom: floor(SpacingMacro.spacing_xl), right: 0))
        }
        layoutIfNeeded()
    }

    class func cellHeight() -> CGFloat {
        return SIHomeKeyNewBooksItmeCell.size.height + SpacingMacro.spacing_s + SpacingMacro.spacing_xl
    }

    private lazy var layout: SIPageFlowLayout = {
        let layout = SIPageFlowLayout()
        layout.threshold = SIHomeKeyNewBooksItmeCell.size.width
        layout.scrollDirection = .horizontal
        layout.minimumInteritemSpacing = ceil(14.sfit)
        layout.minimumLineSpacing = ceil(14.sfit)
        layout.transformX = SpacingMacro.spacing_m - ceil(14.sfit)
        layout.sectionInset = UIEdgeInsets(top: 0, left: ceil(SpacingMacro.spacing_m), bottom: 0, right: ceil(SpacingMacro.spacing_m))
        layout.itemSize = SIHomeKeyNewBooksItmeCell.size
        return layout
    }()

    private lazy var collectionView: UICollectionView = {
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .white
        collectionView.showsHorizontalScrollIndicator = false
        collectionView.register(cellWithClass: SIHomeKeyNewBooksItmeCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        return collectionView
    }()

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

extension SIHomeKeyNewBooksCell: UICollectionViewDataSource, UICollectionViewDelegate {
    public func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        guard let infoModel = model else { return 0 }
        return infoModel.newArrivalBookEntity.count
    }

    public func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: SIHomeKeyNewBooksItmeCell.self, for: indexPath)
        if let infoModel = model {
            cell.model = infoModel.newArrivalBookEntity[indexPath.row]
        }
        return cell
    }

    public func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        if let infoModel = model, let cardType = infoModel.cardType {
            let keyItem = infoModel.newArrivalBookEntity[indexPath.row]
            let model = GoodsLinkModel()
            model.spuCode = keyItem.spuCode
            model.spuType = keyItem.spuType
            QLink.linkGoodsVC(from: model)
            let type: String = cardType == .EXQUISITE_BIG_CARD ? QBuryPoint.MainPageSelectAreaGreaterGoodsCardClick : QBuryPoint.MainPageComingSoonAreaGreaterGoodsCardClick
            Tracker.track(
                event: type,
                properties: [
                    "GoodsSpuName": keyItem.bookName,
                    "GoodsSpuCode": keyItem.spuCode,
                    "DisplaySortNo": indexPath.item + 1
                ]
            )
        }
    }

    public func scrollViewDidScroll(_ scrollView: UIScrollView) {
        guard let model = model else { return }
        model.collectionViewOffsets = scrollView.contentOffset
        model.layoutOffsets = layout.lastOffset
    }

    public func scrollViewDidEndDecelerating(_ scrollView: UIScrollView) {
        // 滚动停止时的处理
        exposureBuryPoint()
    }

    /// 曝光埋点
    fileprivate func exposureBuryPoint() {
        if let model = model, let cardType = model.cardType, let cell = collectionView.visibleCells.first {
            if model.newArrivalBookEntity.count == 0 {
                return
            }
            var index = 0
            if collectionView.contentOffset.x > 0 {
                index = Int((collectionView.contentOffset.x + 14.sfit - SpacingMacro.spacing_m) / (cell.frame.size.width + 14.sfit)) + 1
                if Int(collectionView.contentOffset.x + ceil(14.sfit) + SpacingMacro.spacing_m + cell.frame.size.width) >= Int(collectionView.contentSize.width) {
                    index = model.newArrivalBookEntity.count - 1
                }
            }
            if index >= model.newArrivalBookEntity.count {
                return
            }
            let area = model.newArrivalBookEntity[index]
            let type: String = cardType == .EXQUISITE_BIG_CARD ? QBuryPoint.MainPageSelectAreaGreaterGoodsCardView : QBuryPoint.MainPageComingSoonAreaGreaterGoodsCardView
            Tracker.track(
                event: type,
                properties: [
                    "GoodsSpuName": area.bookName,
                    "GoodsSpuCode": area.spuCode,
                    "DisplaySortNo": index + 1
                ]
            )
        }
    }
}

class SIHomeKeyNewBooksItmeCell: BaseCollectionCell {
    // 320 264
    static let width = floor(SIHomeKeyNewBooksModuleView.height * (334.0 / 268.0))

    static let size = CGSize(width: SIHomeKeyNewBooksItmeCell.width, height: SIHomeKeyNewBooksModuleView.height)

    override var model: Any? {
        didSet {
            if let infoModel = model as? SIHomeSelectedBooksInfoModel {
                moduleView.updateItmesViewShowSize(isShowTime: false, width: width, infoModel: infoModel)
            }
        }
    }

    override func viewLayout() {
        contentView.addSubview(moduleView)
        moduleView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets.zero)
        }
    }

    private lazy var moduleView: SIHomeKeyNewBooksModuleView = {
        let view = SIHomeKeyNewBooksModuleView()
        return view
    }()
}

class SIHomeKeyNewBooksItmeTableViewCell: BaseCell {
    override var model: Any? {
        didSet {
            if let infoModel = model as? (SIHomeSelectedBooksInfoModel, Bool) {
                let showWidth = QWidthScreen - SpacingMacro.spacing_m * 2
                if infoModel.1 && !infoModel.0.pressDate.isEmpty {
                    moduleView.updateItmesViewShowSize(isShowTime: true, width: showWidth, infoModel: infoModel.0)
                } else {
                    moduleView.updateItmesViewShowSize(isShowTime: false, width: showWidth, infoModel: infoModel.0)
                }
            }
        }
    }

    override func viewLayout() {
        contentView.addSubview(moduleView)
        moduleView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: SpacingMacro.spacing_m, bottom: SpacingMacro.spacing_m, right: SpacingMacro.spacing_m))
        }
    }

    class func cellHeight() -> CGFloat {
        return SIHomeKeyNewBooksModuleView.height + SpacingMacro.spacing_m
    }

    lazy var moduleView: SIHomeKeyNewBooksModuleView = {
        let view = SIHomeKeyNewBooksModuleView()
        return view
    }()
}
