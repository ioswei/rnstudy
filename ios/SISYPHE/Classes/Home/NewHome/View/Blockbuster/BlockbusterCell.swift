//
//  BlockbusterCell.swift
//  SISYPHE
//
//  Created by 王科茗 on 2023/9/21.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import func SiSYPHEBase.feedBackAweak
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUrlRoutes
import UIKit

import SiSYPHEUIKit

public class BlockbusterCell: CardCell<SIHomeHeavyModel> {
    static let height: CGFloat = BlockbusterCardCell.cardHeight + 34.fit + SpacingMacro.spacing_xs * 2.0
    /// 行间距
    private let cardMargin: CGFloat = SpacingMacro.spacing_s
    /// 边距
    private let cardPading: CGFloat = SpacingMacro.spacing_m

    /// 当前选中
    private var currentIndex: Int = 0

    /// 是否可以上报曝光埋点
    public var isBuryPoint: Bool = false

    /// 第一次加载动画
    private var isFirstAnimation = true

    private var endDrag = true

    private var isFeedBack = false

    /// 拉更多调整聚合页
    private var bounceJump: CGFloat = 0

    override var model: SIHomeHeavyModel? {
        didSet {
            if oldValue == model {
                return
            }
            created()
        }
    }

    /// 重磅卡片列表数据
    private var models: [SIHomeHeavyGoodsModel] = [] {
        didSet {
            if cateDates.count == 0 {
                return
            }
            setup()
        }
    }

    /// 日历列表
    var cateDates: [SIHomeHeavyInfoModel] = []

    /// 重磅卡片列表
    lazy var collectionView: UICollectionView = {
        let collectionView = UICollectionView(frame: CGRect.zero, collectionViewLayout: collectionViewLayout)
        collectionView.register(cellWithClass: BlockbusterCardCell.self)
        collectionView.delegate = self
        collectionView.dataSource = self
        collectionView.bounces = true
        collectionView.backgroundColor = .clear
        collectionView.showsHorizontalScrollIndicator = false
        return collectionView
    }()

    private lazy var rightPanImageView = UIImageView(image: UIImage(named: "home_blockbuster_rightMore"))
    
    private lazy var collectionViewLayout: SIPageFlowLayout = {
        let layout = SIPageFlowLayout()
        layout.scrollDirection = .horizontal
        layout.padding = cardMargin
        /// 偏移量
        layout.transformX = 0
        layout.threshold = BlockbusterCardCell.cardWitdh
        layout.itemSize = CGSize(width: BlockbusterCardCell.cardWitdh, height: BlockbusterCardCell.cardHeight)
        layout.minimumLineSpacing = cardMargin
        layout.sectionInset = UIEdgeInsets(top: 0, left: cardPading, bottom: 0, right: cardPading)
        return layout
    }()

    // MARK: - funcs

    override public func resetView() {
        created()
    }

    override public func viewLayout() {
        contentView.backgroundColor = .clear
        backgroundColor = .clear
        contentView.addSubviews([collectionView])
        collectionView.snp.makeConstraints { make in
            make.left.right.top.equalToSuperview()
            make.height.equalTo(BlockbusterCardCell.cardHeight)
                .priority(.high)
            make.bottom.equalToSuperview()
        }
        let height = BlockbusterCardCell.bottomHeight
        var width = 0.0
        if let image = rightPanImageView.image {
            width = image.size.width / image.size.height * height
            bounceJump = width - cardPading
        }
        rightPanImageView.frame = CGRect(x: QWidthScreen, y: BlockbusterCardCell.topHeight, width: width, height: height)
        rightPanImageView.isHidden = true
        collectionView.addSubview(rightPanImageView)
    }

    /// 设置模型
    func created() {
        guard let model = model else { return }
        var blockbusterList = [SIHomeHeavyGoodsModel]()
        for (index, item) in model.heavyList.enumerated() {
            blockbusterList.append(contentsOf: item.goods)
            if item.highlight ?? false {
                currentIndex = index
            }
        }

        for (index, item) in model.heavyList.enumerated() {
            item.pointIndex = index - currentIndex
        }

        cateDates = model.heavyList
        models = blockbusterList
    }

    /// 设置数据 重磅卡片
    private func setup() {
        collectionView.reloadData()
        /// 解决首页初次刷新2次 - 先设置卡片列表偏移
        if !ShareData.instance.homeLoadAnimation {
            updateOffsetX(currentIndex)
            return
        }

        if isFirstAnimation {
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.25) {
                /// 首次加载滚动动画
                self.isFirstAnimation = false
                let index = max(self.currentIndex - 5, 0)
                self.updateOffsetX(index)
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.1) {
                    self.collectionView.setValue(1.5, forKey: "contentOffsetAnimationDuration")
                    let offsetX = self.calculateAnimatinOffSet(index: self.currentIndex)
                    let currentOffset = CGPoint(x: offsetX, y: 0)
                    self.collectionView.setContentOffset(currentOffset, animated: true)
                }
            }
        } else {
            updateOffsetX(currentIndex)
        }
    }

    /// 记录跳转类型
    private func handlyRequset() {
        ShareData.instance.homeActionModel.type = .list
    }

    private func updateOffsetX(_ index: Int) {
        let offsetX = calculateAnimatinOffSet(index: index)
        let currentOffset = CGPoint(x: offsetX, y: 0)
        collectionView.contentOffset = currentOffset
    }

    /// 根据卡片下标 获取滚动offsetX
    /// - Parameter index: 卡片下标
    /// - Returns: x
    private func calculateAnimatinOffSet(index: Int) -> CGFloat {
        var offsetX = (BlockbusterCardCell.cardWitdh + cardMargin) * CGFloat(index)
        self.collectionViewLayout.lastOffset = CGPoint(x: offsetX, y: 0)
        if offsetX > collectionView.contentSize.width - QWidthScreen - cardPading*2 {
            offsetX = collectionView.contentSize.width - QWidthScreen
        }
        return offsetX
    }

    /// 埋点
    public func fetchBuryPoint() {
        if isBuryPoint {
            guard let model = model else { return }

            for (index, item) in model.heavyList.enumerated() {
                if index == currentIndex {
                    /// 曝光
                    Tracker.track(event: QBuryPoint.MainPageMajorReleaseAreaGoodsCardView, properties: ["MajorReleaseId": item.goods.first?.releaseCalendarId ?? 0, "DisplaySortNo": item.pointIndex])
                    isBuryPoint = false
                }
            }
        }
    }
}

extension BlockbusterCell: UICollectionViewDataSource, UICollectionViewDelegate {
    public func scrollViewDidScroll(_ scrollView: UIScrollView) {
        let offsetX = scrollView.contentOffset.x
        let maxOffsetX = scrollView.contentSize.width - QWidthScreen + cardPading + bounceJump
        let minOffsetX = -cardPading - bounceJump
        // 最大滚动区域
        if !endDrag {
            if offsetX > maxOffsetX {
                scrollView.setContentOffset(CGPoint(x: maxOffsetX, y: 0), animated: false)
            } else if offsetX < minOffsetX && maxOffsetX > cardPading {
                scrollView.setContentOffset(CGPoint(x: minOffsetX, y: 0), animated: false)
            }
        }

        rightPanImageView.isHidden = false
        if rightPanImageView.x < scrollView.contentSize.width {
            rightPanImageView.x = scrollView.contentSize.width
        }

        if !isFeedBack {
            if abs(offsetX - maxOffsetX) < 0.5 || abs(offsetX - minOffsetX) < 0.5 {
                isFeedBack = true
                feedBackAweak()
            }
        }
    }

    public func scrollViewWillBeginDragging(_ scrollView: UIScrollView) {
        endDrag = false
    }

    public func scrollViewDidEndDragging(_ scrollView: UIScrollView, willDecelerate decelerate: Bool) {
        endDrag = true
        let maxJumpOffsetX = scrollView.contentSize.width - QWidthScreen + cardPading + bounceJump
        isFeedBack = false
        if abs(scrollView.contentOffset.x - maxJumpOffsetX) < 0.5 {
            routeToURL(URLPathMap.routeHeavyweightAggVC)
        }
    }

    public func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return models.count
    }

    public func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: BlockbusterCardCell.self, for: indexPath)
        cell.model = models[indexPath.row]
        return cell
    }

    public func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        let cell = collectionView.cellForItem(at: indexPath) as? BlockbusterCardCell ?? BlockbusterCardCell()
        let model = models[indexPath.row]
        SIHomeLoadConfig.sharedInstance.nextBlockbusterDetail(cell: cell, model: model, pageName: "")
        let nowTime = QSign.shared.getSystemTimestamp() + QSign.shared.offsetTimestamp
        if model.cardLinkType == 2 && nowTime >= model.cardLinkStartTimeStamp && nowTime <= model.cardLinkEndTimeStamp {
            /// 规定时间范围内 按照link跳转
            model.linkType.linkJump(name: model.skipName, skipValue: model.skipValue, subSkipValue: model.subSkipValue, subSkipType: model.subSkipType, pageName: "首页")
        } else {
            let id = "\(models[indexPath.item].releaseCalendarId)"
            let toolsVC = ActivitiesToolsVC.blockbusterDetailVC(id)
            QLink.link(toolsVC)
        }
        /// 用户点击首页重磅发售区任一商品卡片（不包含心形图标）时上报
        var displaySortNo = 0
        if let model = self.model, model.heavyList.count > indexPath.row {
            let currendModel = model.heavyList[indexPath.row]
            displaySortNo = currendModel.pointIndex
        }
        /// 埋点
        Tracker.track(event: QBuryPoint.MainPageMajorReleaseAreaGoodsCardClick, properties: ["MajorReleaseId": models[indexPath.item].releaseCalendarId, "DisplaySortNo": displaySortNo])
    }
}
