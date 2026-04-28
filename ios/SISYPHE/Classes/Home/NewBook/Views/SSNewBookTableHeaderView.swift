//
//  SSNewBookTableHeaderView.swift
//  SISYPHE
//
//  Created by 张传海 on 2023/1/31.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin
import UIKit


class SSNewBookTableHeaderView: UIView {
//    static let height:CGFloat = 269.fit

    private var dataSource = [Int]()
    private let cycleCount = 20
    private var currentItem = 0

    private static let itemSpacing: CGFloat = 12.fit

    private static let sectionInsetLeftSpace: CGFloat = 16.fit

    var selectionClosure: ((Int) -> Void)?
    var selectAllBlock: Function?

    var goodsList = [GoodsResultModel]()

    var type: SSNewGoodsRootVCType = SSNewGoodsRootVCType.book {
        didSet {
            if type != oldValue {
                return
            }
            let width = SSNewBookTableHeaderView.getItemWidth(type: type)
            layout.sectionInset = UIEdgeInsets(
                top: SSNewBookTableHeaderView.getItemTopOffset(type: type), left: SSNewBookTableHeaderView.sectionInsetLeftSpace,
                bottom: 0, right: width * type.ratio
            )
            layout.itemSize = CGSize(width: width, height: width * type.aspectRatio)
            layout.threshold = width * type.ratio + SSNewBookTableHeaderView.itemSpacing * 2
            layout.ratio = type.ratio

            collectionView.snp.updateConstraints { make in
                make.top.equalTo(self.tipView.snp.bottom).offset(SSNewBookTableHeaderView.getItemTopSpace(type: type))
            }
        }
    }

    var showTag: Bool = true

//    var scrollClosure: ((CGPoint) -> Void)?
//    var displayClousre: ((Int) -> Void)?

    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .clear
        initViews()
    }

    // MARK: - initViews

    private func initViews() {
        addSubview(headBgImgView)
        headBgImgView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets.zero)
        }

        addSubview(tipView)
        tipView.snp.makeConstraints { make in
            make.left.equalToSuperview()
            make.top.equalToSuperview().offset(12)
            make.size.equalTo(CGSize(width: 72, height: 24))
        }

        tipView.addSubview(tipLbl)
        tipLbl.snp.makeConstraints { make in
            make.center.equalToSuperview()
        }

        addSubview(lookMoreView)
        lookMoreView.snp.makeConstraints { make in
            make.centerY.equalTo(tipView.snp.centerY)
            make.right.equalToSuperview().offset(-kMargin)
        }

        addSubview(collectionView)
        collectionView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.top.equalTo(tipView.snp.bottom).offset(SSNewBookTableHeaderView.getItemTopSpace(type: self.type))
        }
        self.layoutIfNeeded()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    // MARK: - Method

    private func setContentOffset(_ offset: CGPoint) {
        collectionView.contentOffset = offset
    }

    private func restoreToCenter() {
//        if self.goodsList.count < 4 {
//            return
//        }
        let cycleStartIndex = cycleCount / 2 * goodsList.count + currentItem
        let originX: CGFloat = CGFloat(cycleStartIndex) * (layout.itemSize.width + SSNewBookTableHeaderView.itemSpacing) - SSNewBookTableHeaderView.sectionInsetLeftSpace - SSNewBookTableHeaderView.itemSpacing * (type.ratio - 1)
        collectionView.contentOffset = CGPoint(x: originX, y: 0)
    }

    func reloadData() {
        DispatchQueue.global(qos: .userInteractive).async {
            self.dataSource.removeAll()
//            if self.goodsList.count < 4 {
//                self.dataSource.append(contentsOf: self.goodsList.enumerated().map({ $0.0 }))
//            } else {
            for _ in 0 ..< self.cycleCount {
                self.dataSource.append(contentsOf: self.goodsList.enumerated().map({ $0.0 }))
            }
//            }
            DispatchQueue.main.async {
                UIView.performWithoutAnimation {
                    self.collectionView.reloadData()
                }
                self.restoreToCenter()
                if self.goodsList.first?.appImgUrl?.count ?? 0 > 1 {
                    self.headBgImgView.si.loadImagePath(
                        path: self.goodsList.first?.appImgUrl, placeholder: R.image.store_goods_pld(), true)
                }
            }
        }
    }

    // MARK: - Action

    @objc func allAction() {
        selectAllBlock?()
//        let specialManagerVC = GoodsSpecialManagerVC()
//        specialManagerVC.type = .latest
//        QLink.link(specialManagerVC)
    }

    // MARK: - Lazy

    /// 头部背景
    private lazy var headBgImgView = UIImageView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: SSNewBookTableHeaderView.getItemWidth(type: self.type))).then { imageView in
        imageView.contentMode = .scaleAspectFill
        imageView.clipsToBounds = true
        let blurView = imageView.si.addCoverBlur(.light, 0.95)
    }

    private lazy var tipView = UIView().then { view in
        view.frame = CGRect(x: 0, y: 0, width: 72, height: 24)
        view.layer.cornerRadius = 0
        view.alpha = 1
        // fillCode
        let bgLayer = CAGradientLayer()
        bgLayer.colors = [UIColor(red: 1, green: 0.83, blue: 0.56, alpha: 1.00).cgColor, UIColor(red: 0.77, green: 0.56, blue: 0.28, alpha: 1.00).cgColor]
        bgLayer.locations = [0, 1]
        bgLayer.frame = view.bounds
        view.layer.addSublayer(bgLayer)
        bgLayer.startPoint = CGPoint(x: 1.19, y: 0.73)
        bgLayer.endPoint = CGPoint(x: 0.25, y: 0.73)
        view.si.roundCorners([UIRectCorner.topRight, UIRectCorner.bottomRight], radius: 12)
    }

//    private lazy var tipImgView = UIImageView().then { view in
//        view.image = R.image.ic_newh_tip()
//    }

    private lazy var tipLbl = UILabel().then { label in
        label.text = "人气新品"
        label.textColor = .white
        label.font = .xMedium(14)
    }

    private lazy var lookMoreView = UIView().then { view in
        let label = UILabel()
        label.font = .xRegular(12)
        label.textColor = .black
        label.text = "全部"
        let arrow = UIImageView()
        let image = EFIconFontSisypheTool.imageArrowRight(color: UIColor.black, size: 12)
        arrow.image = image
        let button = UIButton()
        button.addTarget(self, action: #selector(allAction), for: .touchUpInside)
        view.addSubviews([label, arrow, button])
        arrow.snp.makeConstraints { maker in
            maker.centerY.equalToSuperview()
            maker.right.equalToSuperview()
        }
        label.snp.makeConstraints { maker in
            maker.left.top.bottom.equalToSuperview()
            maker.right.equalTo(arrow.snp.left).offset(-3)
            maker.centerY.equalToSuperview()
        }
        button.snp.makeConstraints { maker in
            maker.left.right.top.bottom.equalToSuperview()
        }
    }

    fileprivate lazy var layout: SSBookshelfLayout = {
        let layout = SSBookshelfLayout()
        let width = SSNewBookTableHeaderView.getItemWidth(type: self.type)
        layout.itemSize = CGSize(width: width, height: width * self.type.aspectRatio)
        layout.minimumInteritemSpacing = SSNewBookTableHeaderView.itemSpacing
        layout.minimumLineSpacing = 12.fit
        layout.sectionInset = UIEdgeInsets(
            top: SSNewBookTableHeaderView.getItemTopOffset(type: type), left: SSNewBookTableHeaderView.sectionInsetLeftSpace,
            bottom: 0, right: width * self.type.ratio
        )
        layout.threshold = width * self.type.ratio + SSNewBookTableHeaderView.itemSpacing * 2
        layout.ratio = self.type.ratio
        return layout
    }()

    fileprivate lazy var collectionView: UICollectionView = {
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: self.layout)
        collectionView.backgroundColor = .clear
        collectionView.showsHorizontalScrollIndicator = false
        if #available(iOS 11.0, *) {
            collectionView.contentInsetAdjustmentBehavior = .never
        }
        collectionView.bounces = false
        collectionView.register(cellWithClass: SSCoverItemCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        return collectionView
    }()

    // MARK: - Class Method

    /// 获取SSNewBookTableHeaderView高度
    /// - Parameter type: 类型  图书 文创 少儿
    /// - Returns: 高度
    class func getHeight(type: SSNewGoodsRootVCType) -> CGFloat {
        let width = SSNewBookTableHeaderView.getItemWidth(type: type) * type.ratio
        let top: CGFloat = 12.0 + 24.0
        var bottom: CGFloat = 36.0 + 6.0 + 21
        if type == .book {
            bottom = 16.0 + 6.0 + 21
        }
        return width * type.aspectRatio + top + bottom + SSNewBookTableHeaderView.getItemTopSpace(type: type)
    }

    /// 获取内部Item顶部间距
    /// - Parameter type: 类型  图书 文创 少儿
    /// - Returns: 高度
    class func getItemTopSpace(type: SSNewGoodsRootVCType) -> CGFloat {
        switch type {
        case .book:
            return 12.fit
        case .lifeGoods:
            return 30.fit
        case .children:
            return 30.fit
        }
    }

    /// 获取内部Item宽度
    /// - Parameter type: 类型  图书 文创 少儿
    /// - Returns: 宽度
    class func getItemWidth(type: SSNewGoodsRootVCType) -> CGFloat {
        switch type {
        case .book:
            return (QWidthScreen - SSNewBookTableHeaderView.itemSpacing * 3.0 - SSNewBookTableHeaderView.sectionInsetLeftSpace - 7.fit) / (2.0 + type.ratio)
        case .lifeGoods:
            return (QWidthScreen + 29.fit - SSNewBookTableHeaderView.itemSpacing * 2.0 - SSNewBookTableHeaderView.sectionInsetLeftSpace) / (2.0 + type.ratio)
        case .children:
            return (QWidthScreen - 3.fit - SSNewBookTableHeaderView.itemSpacing * 3.0 - SSNewBookTableHeaderView.sectionInsetLeftSpace) / (2.0 + type.ratio)
        }
    }

    /// 获取内部Item 顶部偏差
    /// - Parameter type: 类型  图书 文创 少儿
    /// - Returns: 偏移量
    class func getItemTopOffset(type: SSNewGoodsRootVCType) -> CGFloat {
        switch type {
        case .book:
            return 18.fit
        case .lifeGoods:
            return 17.fit
        case .children:
            return 14.fit
        }
    }
}

// MARK: - UICollectionViewDataSource, UICollectionViewDelegate

extension SSNewBookTableHeaderView: UICollectionViewDataSource, UICollectionViewDelegate {
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return dataSource.count
    }

    func collectionView(
        _ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath
    ) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: SSCoverItemCell.self, for: indexPath)
        cell.config(model: goodsList[indexPath.row % goodsList.count], type: self.type)
//        cell.coverLeftImageMarkView.isHidden = showTag ? false : true
        cell.coverLeftImageMarkView.isHidden = true
        return cell
    }

    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        let item = indexPath.item % goodsList.count
        selectionClosure?(item)
    }

//    func scrollViewDidScroll(_ scrollView: UIScrollView) {
//        if scrollView.isDragging || scrollView.isTracking || scrollView.isDecelerating {
//            scrollClosure?(scrollView.contentOffset)
//        }
//    }

    func scrollViewDidEndDecelerating(_ scrollView: UIScrollView) {
        let indexPaths = collectionView.indexPathsForVisibleItems.sorted()
        if let leftIndexPath = indexPaths.first(where: { indexPath in
            if let cell = self.collectionView.cellForItem(at: indexPath) {
                return self.collectionView.convert(cell.frame, to: self).minX > 0
            }
            return false
        }) {
            currentItem = leftIndexPath.item % goodsList.count
            restoreToCenter()
            let model: GoodsResultModel = goodsList[currentItem]
            if model.spuType == 1 || model.spuType == 4 {
                // 书类商品
                headBgImgView.si.loadImagePath(
                    path: model.appImgUrl, placeholder: R.image.store_goods_pld(), true)
            } else {
                // 非书商品
                headBgImgView.si.loadImagePath(path: model.appImgUrl)
            }
        }
    }
}

internal class SSCoverItemCell: UICollectionViewCell {
    /// 类型
    fileprivate lazy var coverLeftImageMarkView = UIImageView()

    /// 封面
    private lazy var imageView = ImageShadowBaseView().then { imageView in
    }

    /// 标题
    private lazy var titleLbl = UILabel().then { label in
        label.text = "如果历史真的是一群喵"
        label.textColor = .black
        label.font = .xRegular(12)
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        contentView.backgroundColor = .clear
        contentView.addSubview(imageView)
        contentView.clipsToBounds = false
        clipsToBounds = false
        contentView.layer.masksToBounds = false
        layer.masksToBounds = false

        imageView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }

        contentView.addSubview(titleLbl)
        titleLbl.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(imageView.snp.bottom).offset(6)
        }

        contentView.addSubview(coverLeftImageMarkView)
        coverLeftImageMarkView.snp.makeConstraints { maker in
            maker.top.equalTo(2)
            maker.left.equalTo(-3)
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    /// 设置数据
    /// - Parameter model: model
    func config(model: GoodsResultModel, type: SSNewGoodsRootVCType) {
        switch type {
        case .book:
            imageView.style = ImageShadowBaseViewStyle.newMall.shadowLayerType
        case .lifeGoods:
            imageView.style = ImageShadowBaseViewStyle.newLife.shadowLayerType
        case .children:
            imageView.style = ImageShadowBaseViewStyle.newChildren.shadowLayerType
        }

//        coverLeftImageMarkView.image = SSNewBookListItemCell.newBookfilterCategoryCodeImage(categoryCode: model.showCategoryCode ?? "")
        titleLbl.text = model.appShowName
        if model.spuType == 1 || model.spuType == 4 {
            // 书类商品
            imageView.coverImageView.si.loadBookImagePath(
                path: model.appImgUrl, placeholder: R.image.store_goods_pld(), true)
        } else {
            // 非书商品
            imageView.coverImageView.si.loadImagePath(path: model.appImgUrl)
        }
    }
}

internal class SSBookshelfLayout: UICollectionViewFlowLayout {
    var threshold: CGFloat = 148.fit
    var leftPadding: CGFloat = 40.fit
//    var transformY = 18.fit
    var transformX = 12.fit
    var ratio: CGFloat = 120 / 96

    /// 限制滑动方向-横向
    override var scrollDirection: UICollectionView.ScrollDirection {
        get { return .horizontal }
        set { super.scrollDirection = .horizontal }
    }

    override init() {
        super.init()
        scrollDirection = .horizontal
    }

    override func shouldInvalidateLayout(forBoundsChange newBounds: CGRect) -> Bool {
        return true
    }

    override func layoutAttributesForElements(in rect: CGRect) -> [UICollectionViewLayoutAttributes]? {
        guard let collectionView = collectionView,
              let array = super.layoutAttributesForElements(in: rect)
        else { return nil }
        let visibleRect = CGRect(origin: collectionView.contentOffset, size: collectionView.bounds.size)
        array.forEach({ attributes in
            attributes.frame.origin.y = self.sectionInset.top
            let distance = attributes.frame.minX - visibleRect.minX
            if distance >= self.threshold {
                attributes.transform = .identity
            } else {
                if distance > self.leftPadding {
                    let percent = (self.threshold - distance) / (self.threshold - self.leftPadding)
                    let distanceRatio = 1 + (self.ratio - 1) * percent
                    let distanceX = self.transformX * percent
//                    let distanceY = self.transformY * percent
//                    let transform = CGAffineTransform(
//                        a: distanceRatio, b: 0, c: 0, d: distanceRatio,
//                        tx: -distanceX, ty: 0
//                    )
//                    attributes.transform = transform
                    attributes.bounds = CGRect(x: 0, y: 0, width: attributes.size.width * distanceRatio, height: attributes.size.height * distanceRatio)
                    let transformX = CGAffineTransform(
                        a: 1, b: 0, c: 0, d: 1,
                        tx: -distanceX, ty: 0
                    )
                    attributes.transform = transformX
                } else {
                    let fromLeftPadding = self.leftPadding - distance
                    let percent = min(1, fromLeftPadding / (self.threshold - self.leftPadding))
//                    let transform = CGAffineTransform(
//                        a: self.ratio, b: 0, c: 0, d: self.ratio,
//                        tx: -transformX - percent * (self.leftPadding - self.minimumInteritemSpacing),
//                        ty: 0
//                    )
                    attributes.bounds = CGRect(x: 0, y: 0, width: attributes.size.width * self.ratio, height: attributes.size.height * self.ratio)
                    let transformX = CGAffineTransform(
                        a: 1, b: 0, c: 0, d: 1,
                        tx: -transformX - percent * (self.leftPadding - self.minimumInteritemSpacing), ty: 0
                    )
                    attributes.transform = transformX
//                    attributes.transform = transform
                }
            }
        })
        return array
    }

    override func targetContentOffset(
        forProposedContentOffset proposedContentOffset: CGPoint, withScrollingVelocity velocity: CGPoint
    ) -> CGPoint {
        guard let collectionView = collectionView else { return proposedContentOffset }
        var contentOffset = collectionView.contentOffset
        if contentOffset.x < proposedContentOffset.x {
            contentOffset.x += itemSize.width + minimumLineSpacing
        } else if contentOffset.x > proposedContentOffset.x {
            contentOffset.x -= itemSize.width + minimumLineSpacing
        }
        let rect = CGRect(origin: contentOffset, size: collectionView.bounds.size)
        guard let array = super.layoutAttributesForElements(in: rect) else { return proposedContentOffset }
        var adjustmentX = CGFloat.greatestFiniteMagnitude
        array.forEach { attributes in
            let minX = attributes.frame.minX
            let distance = minX - (contentOffset.x + self.leftPadding)
            if abs(distance) < abs(adjustmentX) {
                adjustmentX = distance
            }
        }
        let maxContentOffsetX = collectionView.contentSize.width - collectionView.bounds.width
        return CGPoint(x: max(0, min(ceil(contentOffset.x + adjustmentX), maxContentOffsetX)), y: 0)
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
