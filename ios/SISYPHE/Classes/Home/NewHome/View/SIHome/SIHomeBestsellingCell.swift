//
//  SIHomeBestsellingCell.swift
//  SISYPHE
//
//  Created by blank on 2024/4/28.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//
import JXSegmentedView
import protocol RxSwift.ReactiveCompatible
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QWidthScreen

import SiSYPHEUIKit
import SiSYPHEUrlRoutes
import UIKit

public protocol SIHomeBestsellingCellDelegate: CardCellDelegate {
    func cell(_ cell: SIHomeBestsellingCell, resetWith model: SIHomeRecommendModel, categoryCode: String)
}

public class SIHomeBestsellingCell: CardCell<SIHomeRecommendModel> {
    override var model: SIHomeRecommendModel? {
        didSet {
            guard let model = model else { return }
            if oldValue == model {
                /// 页面滚动重用时，清空记录
                scrollView.oldVisibleSubviews.removeAll()
                scrollView.exposureBooks()
                return
            }
            categoryLabelList = model.recommendLabelList
            bookList = model.recommendFirstPageList
            if model.selectCategoryLabelModel == nil {
                model.selectCategoryLabelModel = categoryLabelList.first
            }
        }
    }

    weak var delegate: SIHomeBestsellingCellDelegate? {
        baseDelegate as? SIHomeBestsellingCellDelegate
    }

    var categoryLabelList: [SIHomeCategoryLabelModel] = [] {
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
            scrollView.contentOffset = model?.collectionViewOffsets ?? .zero
            topTitles.titles = array
            topView.reloadData()
            topView.selectItemAt(index: selectIndex ?? 0)
        }
    }

    private var bookList: [SIHomeBookModel] = [] {
        didSet {
            if oldValue == bookList {
                return
            }
            scrollView.contentOffset.x = 0
            scrollView.selectCategoryLabelModel = model?.selectCategoryLabelModel
            scrollView.bookList = bookList
        }
    }

    public func reload(_ bookList: [SIHomeBookModel]?) {
        scrollView.contentOffset.x = 0
        scrollView.bookList = bookList ?? []
    }

    override public func resetView() {
        scrollView.contentOffset.x = 0
    }

    override public func viewLayout() {
        contentView.addSubview(topView)
        contentView.addSubview(scrollView)
        topView.snp.makeConstraints { make in
            make.top.equalTo(ceil(SpacingMacro.spacing_m))
            make.right.left.equalToSuperview()
            make.height.equalTo(ceil(28.sfit))
        }
        scrollView.snp.makeConstraints { make in
            make.top.equalTo(topView.snp.bottom)
            make.right.bottom.equalToSuperview()
            make.left.equalToSuperview().offset(-(ceil(SpacingMacro.spacing_xl) - ceil(SpacingMacro.spacing_m)))
            make.height.equalTo(SIHomeBestsellingScrollView.height())
        }
        scrollView.scrollViewOffsets = { [weak self] offset in
            self?.model?.collectionViewOffsets = offset
        }
    }

    private func generateTextImageDataSource(titleArray: [String]) -> SITextImageSegmentedDataSource {
        let title = SITextImageSegmentedDataSource()
        title.isItemSpacingAverageEnabled = false
        title.isTitleZoomEnabled = false
        title.titleNormalColor = UIColor.color_text_icon_black_3
        title.backgroundNormalColor = UIColor.color_background_gray_2

        title.titleSelectedColor = UIColor.color_text_icon_brand_secondary
        title.backgroundSelectedColor = UIColor.color_background_brand_secondary_1

        title.titleNormalFont = UIFont.font_label_02_400()
        title.titleSelectedFont = UIFont.font_label_02_500()
        title.itemWidthIncrement = 2 * SITextImageSegmentedCell.contentMargin
        title.itemSpacing = SpacingMacro.spacing_s
        title.titles = titleArray

        return title
    }

    class func cellHeight() -> CGFloat {
        return ceil(SpacingMacro.spacing_m) + ceil(28.sfit) + SIHomeBestsellingScrollView.height()
    }

    private lazy var topView: JXSegmentedView = { // 线上顶部标题栏View
        let view = JXSegmentedView()
        view.backgroundColor = .white
        view.contentEdgeInsetLeft = SISegmentTool.edgeMargin
        view.contentEdgeInsetRight = SISegmentTool.edgeMargin
        view.dataSource = self.topTitles
        view.delegate = self
        return view
    }()

    private lazy var topTitles: JXSegmentedTitleDataSource = { // 顶部标题栏数据源
        let title = self.generateTextImageDataSource(titleArray: [])
        return title
    }()

    private lazy var scrollView: SIHomeBestsellingScrollView = {
        let view = SIHomeBestsellingScrollView(frame: .zero)
        return view
    }()
}

extension SIHomeBestsellingCell: JXSegmentedViewDelegate {
    public func segmentedView(_ segmentedView: JXSegmentedView, canClickItemAt index: Int) -> Bool {
        if index == topView.selectedIndex {
            return false
        }
        return true
    }

    public func segmentedView(_ segmentedView: JXSegmentedView, didSelectedItemAt index: Int) {
        if let model = model {
            model.selectCategoryLabelModel = categoryLabelList[index]
            delegate?.cell(self, resetWith: model, categoryCode: categoryLabelList[index].categoryCode)
        }
    }
}

class SIHomeBestsellingScrollView: UIScrollView, UIScrollViewDelegate {
    var selectCategoryLabelModel: SIHomeCategoryLabelModel?
    var oldVisibleSubviews: [UIView] = []
    var scrollViewOffsets: ((CGPoint) -> Void)?

    var bookList: [SIHomeBookModel] = [] {
        didSet {
            if oldValue == bookList {
                return
            }
            removeSubviews()
            if bookList.count == 0 {
                return
            }
            viewLayout()
        }
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        showsHorizontalScrollIndicator = false
        showsVerticalScrollIndicator = false
        alwaysBounceVertical = false
        alwaysBounceHorizontal = true
        delegate = self
        decelerationRate = .fast
    }

    required init?(coder: NSCoder) {
        super.init(coder: coder)
    }

    class func height() -> CGFloat {
        return SIHomeBestsellingItmeView.size().height + ceil(SpacingMacro.spacing_xxl) + ceil(SpacingMacro.spacing_m)
    }

    private func viewLayout() {
        oldVisibleSubviews.removeAll()
        var lastView: SIHomeBestsellingItmeView?
        for index in 0 ..< bookList.count {
            let itmeView = SIHomeBestsellingItmeView(frame: .zero)
            itmeView.model = bookList[index]
            itmeView.rankImageView.image = UIImage(named: "home_\(index + 1)")
            itmeView.bookImageView.si.loadBookImagePath(path: bookList[index].coverUrl.resizeImage(SIHomeBestsellingItmeView.goodsWidth, 60, 1.5))
            itmeView.tag = 100 + index
            itmeView.rx.tapGesture(configuration: { _, delegate in
                delegate.otherFailureRequirementPolicy = .custom { _, otherGestureRecognizer in
                    otherGestureRecognizer is UILongPressGestureRecognizer
                }
            }).when(.recognized).mapToVoid().subscribe(onNext: { [weak self] _ in
                guard let self = self else { return }
                let keyItem = bookList[index]
                let bookModel = GoodsLinkModel()
                bookModel.spuCode = keyItem.spuCode
                bookModel.spuType = keyItem.spuType
                QLink.linkGoodsVC(from: bookModel)
                Tracker.track(
                    event: QBuryPoint.MainPageRecommendAreaGoodsCardClick,
                    properties: [
                        "CurrentTab": self.selectCategoryLabelModel?.categoryName ?? "",
                        "GoodsSpuName": keyItem.productName,
                        "GoodsSpuCode": keyItem.spuCode,
                        "DisplaySortNo": index + 1
                    ]
                )
            }).disposed(by: rx.disposeBag)
            insertSubview(itmeView, at: 0)
            if let lastView = lastView {
                if index == bookList.count - 1 {
                    itmeView.snp.makeConstraints { make in
                        make.top.equalTo(ceil(SpacingMacro.spacing_m))
                        make.right.equalToSuperview().offset(-SpacingMacro.spacing_m)
                        make.left.equalTo(lastView.snp.right)
                        make.size.equalTo(SIHomeBestsellingItmeView.size())
                        make.bottom.equalTo(-ceil(SpacingMacro.spacing_xxl))
                    }
                } else {
                    itmeView.snp.makeConstraints { make in
                        make.top.equalTo(ceil(SpacingMacro.spacing_m))
                        make.left.equalTo(lastView.snp.right)
                        make.size.equalTo(SIHomeBestsellingItmeView.size())
                        make.bottom.equalTo(-ceil(SpacingMacro.spacing_xxl))
                    }
                }
            } else {
                itmeView.snp.makeConstraints { make in
                    make.top.equalTo(ceil(SpacingMacro.spacing_m))
                    make.left.equalToSuperview()
                    make.size.equalTo(SIHomeBestsellingItmeView.size())
                    make.bottom.equalTo(-ceil(SpacingMacro.spacing_xxl))
                }
            }
            if SIHomeBestsellingItmeView.size().width * CGFloat(index) < QWidthScreen {
                postData(index: index)
            }
            lastView = itmeView
        }
        exposureBooks()
    }

    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        scrollViewOffsets?(scrollView.contentOffset)
        exposureBooks()
    }

    fileprivate func exposureBooks() {
        // 获取当前显示在屏幕内的子视图
        let visibleSubviews = self.visibleSubviews()
        var array = [UIView]()
        if oldVisibleSubviews.count == 0 {
            array = visibleSubviews
        } else {
            for view in visibleSubviews {
                var isEquatable = false
                for oldView in oldVisibleSubviews {
                    if oldView.tag == view.tag {
                        isEquatable = true
                    }
                }
                if isEquatable == false {
                    array.append(view)
                }
            }
        }
        for view in array {
            postData(index: view.tag - 100)
        }
        oldVisibleSubviews = visibleSubviews
    }

    fileprivate func postData(index: Int) {
        let keyItem = bookList[index]
        Tracker.track(
            event: QBuryPoint.MainPageRecommendAreaGoodsCardView,
            properties: [
                "CurrentTab": selectCategoryLabelModel?.categoryCode ?? "",
                "GoodsSpuName": keyItem.productName,
                "GoodsSpuCode": keyItem.spuCode,
                "DisplaySortNo": index + 1
            ]
        )
    }

    /// 势能回收
    func scrollViewWillEndDragging(_ scrollView: UIScrollView, withVelocity velocity: CGPoint, targetContentOffset: UnsafeMutablePointer<CGPoint>) {
        let pageWidth = SIHomeBestsellingItmeView.size().width * 3.0
        let currentOffset = scrollView.contentOffset.x
        let targetOffset = targetContentOffset.pointee.x

        var newTargetOffset: CGFloat

        if velocity.x == 0 {
            // 没有滑动速度时，判断滑动方向
            newTargetOffset = round(targetOffset / pageWidth) * pageWidth
        } else {
            // 有滑动速度时，根据滑动方向设置新的目标偏移
            if velocity.x > 0 {
                newTargetOffset = ceil(currentOffset / pageWidth) * pageWidth
            } else {
                newTargetOffset = floor(currentOffset / pageWidth) * pageWidth
            }
        }

        // 确保目标偏移不超出内容范围
        newTargetOffset = max(0, min(newTargetOffset, scrollView.contentSize.width - scrollView.frame.size.width))

        targetContentOffset.pointee.x = newTargetOffset
    }
}

extension UIScrollView {
    func visibleSubviews() -> [UIView] {
        var visibleSubviews: [UIView] = []
        let visibleBounds = convert(bounds, to: self)

        for subview in subviews {
            let subviewFrame = subview.convert(subview.bounds, to: self)
            if subviewFrame.intersects(visibleBounds) {
                visibleSubviews.append(subview)
            }
        }

        return visibleSubviews
    }
}

class SIHomeBestsellingItmeView: UIView {
    var model: SIHomeBookModel?

    static let goodsWidth: CGFloat = ceil(100.sfit)
//    static let goodsWidth: CGFloat = (QWidthScreen - ceil(SpacingMacro.spacing_m) - ceil(SpacingMacro.spacing_xl) * 3) / 3
    static let goodsHeight: CGFloat = ceil(SIImageType.book.getHeight(SIHomeBestsellingItmeView.goodsWidth))
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }

    required init?(coder: NSCoder) {
        super.init(coder: coder)
        viewLayout()
    }

    private func viewLayout() {
        addSubviews([bookShadowView, bookBgView, rankImageView])
        bookBgView.addSubview(bookImageView)

        bookBgView.snp.makeConstraints { make in
            make.left.equalTo(ceil(SpacingMacro.spacing_xl))
            make.width.equalTo(SIHomeBestsellingItmeView.goodsWidth)
            make.height.equalTo(SIHomeBestsellingItmeView.goodsHeight)
            make.right.bottom.top.equalToSuperview()
        }
        bookImageView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        bookShadowView.snp.makeConstraints { make in
            make.center.size.equalTo(bookImageView)
        }
        rankImageView.snp.makeConstraints { make in
            make.right.equalTo(ceil(-32.sfit))
            make.bottom.equalToSuperview()
            make.size.equalTo(CGSize(width: 100.sfit, height: 90.sfit))
        }
        bookImageView.enableFindSimilarBooksGesture(self)
    }

    class func size() -> CGSize {
        return CGSize(width: ceil(SpacingMacro.spacing_xl) + SIHomeBestsellingItmeView.goodsWidth, height: SIHomeBestsellingItmeView.goodsHeight)
    }

    // MARK: - Lazy

    private lazy var bookShadowView = UIView().then { view in
        view.backgroundColor = .white
        view.layer.shadowColor = UIColor(red: 0, green: 0, blue: 0, alpha: 0.35).cgColor
        view.layer.shadowOpacity = 1
        view.layer.shadowRadius = 2.5
        view.layer.shadowOffset = CGSize(width: 3.sfit, height: 3.sfit)
    }

    private lazy var bookBgView = UIView().then { view in
        view.backgroundColor = .white
    }

    fileprivate lazy var bookImageView = SIImageView(imageType: .book).then { view in
        view.clipsToBounds = true
    }

    fileprivate lazy var rankImageView = UIImageView().then { _ in
    }
}

extension SIHomeBestsellingItmeView: FindSimilarBooksProvider {
    var coverURL: URL? {
        .init(string: model?.coverUrl.resizeImage(SIHomeBestsellingItmeView.goodsWidth, 60, 1.5) ?? "")
    }

    var name: String {
        model?.productName ?? ""
    }

    var spuCode: String {
        model?.spuCode ?? ""
    }

    var spuType: Int {
        model?.spuType ?? 0
    }

    var bookViews: [UIView] {
        [bookShadowView, bookBgView]
    }
}

// MARK: - JXSegmentedViewDataSource

public class SITextImageSegmentedDataSource: JXSegmentedTitleDataSource {
    override open func registerCellClass(in segmentedView: JXSegmentedView) {
        segmentedView.collectionView.register(SITextImageSegmentedCell.self, forCellWithReuseIdentifier: "cell")
    }

    override open func preferredRefreshItemModel(_ itemModel: JXSegmentedBaseItemModel, at index: Int, selectedIndex: Int) {
        super.preferredRefreshItemModel(itemModel, at: index, selectedIndex: selectedIndex)

        guard let myItemModel = itemModel as? JXSegmentedTitleItemModel else {
            return
        }

        myItemModel.backgroundNormalColor = backgroundNormalColor
        myItemModel.backgroundSelectedColor = backgroundSelectedColor
    }
}

class SITextImageSegmentedCell: JXSegmentedBaseCell {
    public let titleLabel = UILabel()
    public let bgView = UIView()
    public let leftImageView = UIImageView()
    public let rightImageView = UIImageView()

    public static let contentMargin: CGFloat = SpacingMacro.spacing_xxs + 20

    override open func commonInit() {
        super.commonInit()

        contentView.addSubviews([bgView, titleLabel, leftImageView, rightImageView])

        bgView.backgroundColor = UIColor.color_background_brand_secondary_1
        bgView.layer.cornerRadius = SpacingMacro.radius_s

        titleLabel.textAlignment = .center
        titleLabel.textColor = UIColor.color_text_icon_brand_secondary
    }

    override open func layoutSubviews() {
        super.layoutSubviews()
        bgView.snp.remakeConstraints { make in
            make.left.right.top.bottom.equalToSuperview()
        }

        titleLabel.snp.remakeConstraints { make in
            make.center.equalToSuperview()
            make.left.equalTo(SITextImageSegmentedCell.contentMargin)
            make.right.equalTo(-SITextImageSegmentedCell.contentMargin)
        }

        leftImageView.snp.remakeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_xxs)
            make.width.height.equalTo(16)
            make.centerY.equalToSuperview()
        }

        rightImageView.snp.remakeConstraints { make in
            make.right.equalTo(-SpacingMacro.spacing_xxs)
            make.width.height.centerY.equalTo(leftImageView)
        }
    }

    override open func reloadData(itemModel: JXSegmentedBaseItemModel, selectedType: JXSegmentedViewItemSelectedType) {
        super.reloadData(itemModel: itemModel, selectedType: selectedType)

        guard let myItemModel = itemModel as? JXSegmentedTitleItemModel else {
            return
        }
        titleLabel.text = myItemModel.title
        if myItemModel.isSelected {
            titleLabel.font = myItemModel.titleSelectedFont
            titleLabel.textColor = myItemModel.titleSelectedColor
            bgView.backgroundColor = myItemModel.backgroundSelectedColor
            leftImageView.image = UIImage(named: "home_nomal_left")?.si.imageWithTintColor(color: UIColor.color_text_icon_brand_secondary)
            rightImageView.image = UIImage(named: "home_nomal_right")?.si.imageWithTintColor(color: UIColor.color_text_icon_brand_secondary)
        } else {
            titleLabel.font = myItemModel.titleNormalFont
            titleLabel.textColor = myItemModel.titleNormalColor
            bgView.backgroundColor = myItemModel.backgroundNormalColor
            leftImageView.image = UIImage(named: "home_nomal_left")
            rightImageView.image = UIImage(named: "home_nomal_right")
        }
    }
}
