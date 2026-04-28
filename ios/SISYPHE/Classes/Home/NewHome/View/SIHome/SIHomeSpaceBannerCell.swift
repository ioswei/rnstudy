//
//  SIHomeSpaceBannerCell.swift
//  SISYPHE
//
//  Created by blank on 2024/4/28.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import SiSYPHEUIKit
import SiSYPHEUrlRoutes
import UIKit

private let kScrollPageRatio: CGFloat = 0.4 // 翻页滚动距离比例
private let kVelocityMin: CGFloat = 0.3 // 翻页滚动速度

public class SIHomeSpaceBannerCell: CardCell<SIHomeSpecialLargeModel> {
    override var model: SIHomeSpecialLargeModel? {
        didSet {
            guard let model = model else {
                layout.lastOffset = .zero
                collectionView.contentOffset.x = 0
                return
            }
            if model == oldValue {
                layout.lastOffset = model.layoutOffsets
                collectionView.contentOffset = model.collectionViewOffsets
//                layout.targetContentOffset(forProposedContentOffset: collectionView.contentOffset, withScrollingVelocity: 0)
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
            make.edges.equalTo(UIEdgeInsets(top: ceil(SpacingMacro.spacing_s), left: 0, bottom: 0, right: 0))
        }
        layoutIfNeeded()
    }

    private lazy var layout: SIPageFlowLayout = {
        let layout = SIPageFlowLayout()
        layout.scrollDirection = .horizontal
        layout.threshold = SIHomeSpaceBannerItmeCell.size.width
        /// 左边固定间距
        layout.padding = ceil(SpacingMacro.spacing_m)
        /// 偏移量
        layout.minimumLineSpacing = ceil(14.sfit)
        layout.transformX = SpacingMacro.spacing_m - ceil(14.sfit)
        layout.itemSize = SIHomeSpaceBannerItmeCell.size
        layout.sectionInset = UIEdgeInsets(top: 0, left: SpacingMacro.spacing_m, bottom: 0, right: SpacingMacro.spacing_m)
        return layout
    }()

    private lazy var collectionView: UICollectionView = {
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .white
        collectionView.showsHorizontalScrollIndicator = false
        collectionView.register(cellWithClass: SIHomeSpaceBannerItmeCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.decelerationRate = .fast
        return collectionView
    }()

    class func cellHeight() -> CGFloat {
        return SIHomeSpaceBannerItmeCell.size.height + ceil(SpacingMacro.spacing_s)
    }
}

extension SIHomeSpaceBannerCell: UICollectionViewDataSource, UICollectionViewDelegate {
    public func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        guard let model = model else { return 0 }
        return model.specialLargeEntityList.count
    }

    public func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: SIHomeSpaceBannerItmeCell.self, for: indexPath)
        if let model = model {
            cell.model = model.specialLargeEntityList[indexPath.row]
        }
        cell.index = indexPath.row
        return cell
    }

    public func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        if let model = model, let cardType = model.cardType {
            let area = model.specialLargeEntityList[indexPath.item]
            area.linkType.linkJump(name: area.skipName, skipValue: area.skipValue, subSkipType: area.subSkipType, pageName: "首页")
            //            商品SPU编码    GoodsSpuCode
            //            商品SPU名称    GoodsSpuName
            //            展示序号    DisplaySortNo
            let type: String = cardType == .HIGH_POPULARITY_BIG_CARD ? QBuryPoint.MainPagePopularAreaGreaterGoodsCardClick : QBuryPoint.MainPageExclusiveAreaGreaterGoodsCardClick
            Tracker.track(
                event: type,
                properties: ["JumpType": area.linkType.rawValue,
                             "JumpName": area.skipName,
                             "JumpCode": area.skipValue,
                             "DisplaySortNo": indexPath.item + 1]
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
            if model.specialLargeEntityList.count == 0 {
                return
            }
            var index = 0
            if collectionView.contentOffset.x > 0 {
                index = Int((collectionView.contentOffset.x + 14.sfit - SpacingMacro.spacing_m) / (cell.frame.size.width + 14.sfit)) + 1
                if Int(collectionView.contentOffset.x + ceil(14.sfit) + SpacingMacro.spacing_m + cell.frame.size.width) >= Int(collectionView.contentSize.width) {
                    index = model.specialLargeEntityList.count - 1
                }
            }
            if index >= model.specialLargeEntityList.count {
                return
            }
            let area = model.specialLargeEntityList[index]
            let type: String = cardType == .HIGH_POPULARITY_BIG_CARD ? QBuryPoint.MainPagePopularAreaGreaterGoodsCardView : QBuryPoint.MainPageExclusiveAreaGreaterGoodsCardView
            Tracker.track(
                event: type,
                properties: [
                    "JumpType": area.linkType.rawValue,
                    "JumpName": area.skipName,
                    "JumpCode": area.skipValue,
                    "DisplaySortNo": index + 1
                ]
            )
        }
    }
}

class SIHomeSpaceBannerItmeCell: UICollectionViewCell {
    static let width = ceil(334.sfit)

    static let size = CGSize(width: SIHomeSpaceBannerItmeCell.width, height: SIHomeSpaceBannerItmeCell.width * (167.0 / 334.0))

    var index: Int = 0
    var model: SIHomeImageLinkModel = .init() {
        didSet {
            coverImageView.si.loadImagePath(path: model.imgUrl)
        }
    }

    let coverImageView = UIImageView().then { imageView in
        imageView.contentMode = .scaleAspectFill
        imageView.cornerRadius = 4.sfit
        imageView.backgroundColor = .xFAFAFA
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        contentView.addSubview(coverImageView)
        coverImageView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
