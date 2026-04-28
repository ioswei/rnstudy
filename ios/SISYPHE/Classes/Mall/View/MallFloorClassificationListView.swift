//
//  MallFloorClassificationListView.swift
//  SISYPHE
//
//  Created by blank on 2023/11/13.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import func SiSYPHEBase.feedBackAweak
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen
import UIKit

// MARK: - 头部分类Itme

class MallFloorClassificationListItmeView: UIView {
    var selectedClassificationClosure: ((UIView) -> Void)?
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
        viewLayout()
    }
    
    func viewLayout() {
        addSubviews([titleLabel, arowImaegView, categorytButton])
        titleLabel.snp.makeConstraints { make in
            make.left.centerY.equalToSuperview()
        }
        arowImaegView.snp.makeConstraints { make in
            make.centerY.right.equalToSuperview()
            make.left.equalTo(titleLabel.snp.right).offset(2)
            make.size.equalTo(CGSize(width: 12.fit, height: 12.fit))
        }
        categorytButton.snp.makeConstraints { make in
            make.left.top.bottom.right.equalToSuperview()
        }
    }
    
    class func getWidth(title: String) -> CGFloat {
        return title.si.widthForComment(font: .xMedium(14.fit)) + 2 + 12.fit
    }
    
    @objc private func categorytButtonClicked(button: NoHighlightButton) {
        selectedClassificationClosure?(self)
    }
    
    lazy var arowImaegView: UIImageView = {
        let view = UIImageView()
        view.image = UIImage(named: "mall_floor_classificati_sub_arow")
        return view
    }()
    
    lazy var titleLabel: UILabel = {
        let label = UILabel()
        label.font = .xMedium(14.fit)
        label.textColor = .x046626
        return label
    }()
    
    lazy var categorytButton = NoHighlightButton().then { button in
        button.backgroundColor = .clear
        button.addTarget(self, action: #selector(categorytButtonClicked(button:)), for: .touchUpInside)
    }
}

// MARK: - 头部分类集合

class MallFloorClassificationListTitleScrollViewView: UIView {
    var scrollViewDidScrollClosure: ((CGFloat) -> Void)?
    var calculateOffsetColosure: ((CGFloat) -> Void)? // 计算卡顿位置回调
    var selectClassClosure: ((Int) -> Void)?
    static let height: CGFloat = 33
    private let screemW = QWidthScreen
    // 左右两边间距
    private let margin: CGFloat = 16.0
    // 标题与标题最小间距
    private let miniMargin: CGFloat = 14.0
    
    var preOffsetX: CGFloat = 0
    
    private let scrollTitleView = UIScrollView().then { view in
        view.isScrollEnabled = false
    }
    
    private var itmesViewArray: [UIView] = []
    
    var cellWidthArray: [CGFloat] = []
    var titleArray: [String] = []
    var titleColors: [String] = []
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
        viewLayout()
    }
    
    deinit {
        QNotification.removeObserver(self)
        self.scrollTitleView.removeObserver(self, forKeyPath: "contentOffset")
    }
    
    func viewLayout() {
        backgroundColor = .clear
        addSubview(scrollTitleView)
        scrollTitleView.frame = CGRect(x: 0, y: 0, width: screemW, height: height)
        scrollTitleView.showsHorizontalScrollIndicator = false
        scrollTitleView.addObserver(self, forKeyPath: "contentOffset", options: [.old, .new], context: nil)
    }
    
    func reloadData() {
        scrollTitleView.removeSubviews()
        itmesViewArray.removeAll()
        for (index, title) in titleArray.enumerated() {
            let itmesView = MallFloorClassificationListItmeView()
            itmesView.titleLabel.text = title
            let titleW = MallFloorClassificationListItmeView.getWidth(title: title)
            var currentX: CGFloat = 0
            if index >= cellWidthArray.count {
                break
            }
            for widthIndex in 0 ..< index {
                currentX += cellWidthArray[widthIndex]
            }
            if index == 0 { // 第一个cell 距离边缘16
                currentX = margin
            }
            itmesView.frame = CGRect(x: currentX, y: 0, width: titleW, height: Self.height)
            itmesView.tag = 100 + index
            itmesView.titleLabel.textColor = .adapterColor(titleColors[index])
            if !title.isEmpty {
                itmesView.arowImaegView.image = UIImage(named: "mall_floor_classificati_sub_arow")?.si.imageWithTintColor(color: .adapterColor(titleColors[index]))
            } else {
                itmesView.isHidden = true
            }
            itmesView.selectedClassificationClosure = { [weak self] itmesView in
                guard let self = self else { return }
                self.selectClassClosure?(itmesView.tag - 100)
            }
            
            scrollTitleView.addSubview(itmesView)
            if index == titleArray.count - 1 {
                scrollTitleView.contentSize = CGSize(width: currentX + titleW + margin + 1000, height: 0)
            }
            itmesViewArray.append(itmesView)
        }
    }
    
    func move(offsetX: CGFloat) {
        /// 只有一个的时候不滑动
        if itmesViewArray.count == 1 {
            return
        }
        scrollTitleView.contentOffset.x = offsetX
    }
    
    override func observeValue(forKeyPath keyPath: String?, of object: Any?, change: [NSKeyValueChangeKey: Any]?, context: UnsafeMutableRawPointer?) {
        guard let currentScrollView = object as? UIScrollView else { return }
        let offsetX = currentScrollView.contentOffset.x
        /// 只有一个的时候不滑动
        if itmesViewArray.count == 1 {
            return
        }
        let index = getCurrentIndex(offsetX: offsetX)
        if itmesViewArray.count <= index || index < 0 {
            return
        }
        /// 定位卡顿位置
        scrollEndSccrollOperation(offsetX: offsetX)
        
        preOffsetX = offsetX
    }
    
    /// 滚动到标题位置
    func scrollTitleCurrentAction(offsetX: CGFloat) {
        let index = getCurrentIndex(offsetX: offsetX)
        let itmesView = itmesViewArray[index]
        debugPrint("index:\(index)")
        var maxPan: CGFloat = margin
        for i in 0 ... index {
            maxPan += cellWidthArray[i]
        }
        
        var x = offsetX + margin
        if x >= maxPan - itmesView.frame.size.width - miniMargin - margin {
            x = maxPan - itmesView.frame.size.width - miniMargin - margin
            /// 左滑，解决对齐问题
            if offsetX - preOffsetX < 0 {
                if index + 1 < itmesViewArray.count {
                    let lastItmesView = itmesViewArray[index + 1]
                    lastItmesView.frame = CGRect(x: maxPan - margin, y: 0, width: lastItmesView.frame.size.width, height: Self.height)
                }
            }
        }
        
        itmesView.frame = CGRect(x: x, y: 0, width: itmesView.frame.size.width, height: Self.height)
    }
    
    /// 滚动卡顿到某个位置
    func scrollEndSccrollOperation(offsetX: CGFloat) {
        let index = getCurrentIndex(offsetX: offsetX)
        let preIndex = getCurrentIndex(offsetX: preOffsetX)
        
        var currentOffX = offsetX
        var maxPan: CGFloat = 0
        var minPan: CGFloat = 0
        for i in 0 ... index {
            maxPan += cellWidthArray[i]
            if i != index {
                minPan += cellWidthArray[i]
            }
        }
        
        /// 左滑←
        if offsetX - preOffsetX > 0 {
            if preIndex < index {
                currentOffX = minPan - margin
                preOffsetX = currentOffX
                calculateOffsetColosure?(currentOffX)
            }
        } else if offsetX - preOffsetX < 0 { /// 右滑→
        }
        scrollTitleCurrentAction(offsetX: currentOffX)
    }
    
    /// 获取当前index
    func getCurrentIndex(offsetX: CGFloat) -> NSInteger {
        var maxPan: CGFloat = 0 - margin
        for index in 0 ..< cellWidthArray.count {
            if offsetX >= maxPan {
                if offsetX < maxPan + cellWidthArray[index] {
                    return index
                } else {
                    maxPan += cellWidthArray[index]
                    continue
                }
            } else {
                return index
            }
        }
        return cellWidthArray.count - 1
    }
}

// MARK: - 书本集合+头部分类集合（滚动连锁）

class MallFloorClassificationListScrollViewView: UIView {
    /// 获取总高度
    class func getAllHeight(type: MallCategoryFloorType) -> CGFloat {
        return MallFloorClassificationListTitleScrollViewView.height + ceil(MallFloorClassificationListView.getAllHeight(type: type))
    }
    /// 选择分类
    var selectClassClosure: ((MallCategoryFloorModel, CategoryFloorContentListModel) -> Void)?
    /// 选择广告
    var selectAdverClosure: ((ContentAdvertModel) -> Void)?
    /// 选择商品
    var selectGoodsClosure: ((ProductInfoListModel, Int) -> Void)?
    
    var jumpMoreClosure: (() -> Void)? {
        didSet {
            listView.jumpMoreClosure = jumpMoreClosure
        }
    }
    
    let scrollTitleView = MallFloorClassificationListTitleScrollViewView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: MallFloorClassificationListTitleScrollViewView.height))
    
    private var scrollTitleArray: [String] = []
    
    /// 楼层数据
    var floorModel: MallCategoryFloorModel = MallCategoryFloorModel() {
        didSet {
            scrollTitleView.titleColors = floorModel.categoryFloorStyleConfig.categoryFloorContentList.map {
                if $0.type == .CATEGORY_TYPE {
                    return $0.contentCategory.color
                } else {
                    return $0.contentAdvert.color
                }
            }
            scrollTitleArray = floorModel.categoryFloorStyleConfig.categoryFloorContentList.map {
                if $0.type == .CATEGORY_TYPE {
                    return $0.contentCategory.title
                } else {
                    return $0.contentAdvert.title
                }
            }
            listView.collectionView.setContentOffset(CGPoint(x: 0, y: 0), animated: false)
            listView.floorModel = floorModel
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
        viewLayout()
    }
    
    func viewLayout() {
        backgroundColor = .clear
        addSubview(scrollTitleView)
        
        addSubviews([listView])
        listView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.top.equalToSuperview().offset(MallFloorClassificationListTitleScrollViewView.height)
        }
        layoutIfNeeded()
        
        listView.scrollViewDidScrollClosure = { [weak self] offsetX in
            self?.scrollTitleView.move(offsetX: offsetX)
        }
        listView.selectAdverClosure = { [weak self] model in
            guard let self = self else { return }
            /// 跳转广告
            self.selectAdverClosure?(model)
        }
        listView.selectGoodsClosure = { [weak self] model, index in
            guard let self = self else { return }
            /// 跳转商品详情
            self.selectGoodsClosure?(model, index)
        }
        listView.selectClassClosure = { [weak self] floorModel, model in
            guard let self = self else { return }
            /// 跳转分类详情页
            self.selectClassClosure?(floorModel, model)
        }
        
        scrollTitleView.selectClassClosure = { [weak self] index in
            guard let self = self else { return }
            let contentModel = self.floorModel.categoryFloorStyleConfig.categoryFloorContentList[index]
            if contentModel.type == .ADVERT_TYPE {
                /// 跳转广告
                self.selectAdverClosure?(contentModel.contentAdvert)
            } else {
                /// 跳转分类详情页
                self.selectClassClosure?(self.floorModel, contentModel)
            }
        }
        
        scrollTitleView.calculateOffsetColosure = { [weak self] offsetX in
            guard let self = self else { return }
            self.listView.collectionView.setContentOffset(CGPoint(x: offsetX, y: 0), animated: false)
        }
        
        if let layout = listView.collectionView.collectionViewLayout as? MallWaterFlowLayout {
            layout.getAllWidthClosure = { [weak self] sectionWidthArray in
                guard let self = self else { return }
                // 当标题数据一致并且只有一个的时候可以不重置
                if self.scrollTitleView.titleArray == self.scrollTitleArray && self.scrollTitleArray.count == 1 && self.scrollTitleView.cellWidthArray.count > 0 {
                    return
                }
                // 避免相同数据 多次重置顶部的标题滚动视图
                if self.scrollTitleView.cellWidthArray != sectionWidthArray || self.scrollTitleView.titleArray != self.scrollTitleArray {
                    self.scrollTitleView.titleArray = self.scrollTitleArray
                    self.scrollTitleView.cellWidthArray = sectionWidthArray
                    self.scrollTitleView.reloadData()
                }
            }
        }
    }
    
    func addDataReloadData() {
        listView.collectionView.reloadData()
    }
    
    lazy var listView: MallFloorClassificationListView = {
        let view = MallFloorClassificationListView(frame: .zero)
        return view
    }()
}

// MARK: - 书本集合

class MallFloorClassificationListView: UIView {
    var scrollViewDidScrollClosure: ((CGFloat) -> Void)?
    /// 更多
    var jumpMoreClosure: (() -> Void)?
    /// 商品详情点击
    var selectGoodsClosure: ((ProductInfoListModel, Int) -> Void)?
    /// 广告点击
    var selectAdverClosure: ((ContentAdvertModel) -> Void)?
    /// 分类详情跳转
    var selectClassClosure: ((MallCategoryFloorModel, CategoryFloorContentListModel) -> Void)?
    /// 书本行间距
    static let bookRowMargin: CGFloat = 6.0
    /// 行间距
    static let culturalRowMargin: CGFloat = 12.0
    /// 列间距
    static let columnMargin: CGFloat = ceil(10.0.fit)
    /// 广告间距
    static let adverMargin: CGFloat = ceil(12.0.fit)
    /// 广告 高度 （广告和第一本书）
    static let bookAdverHeight: CGFloat = MallFloorClassificationListSubCell.bookHieght * 2 + MallFloorClassificationListSubCell.priceTop + MallFloorClassificationListSubCell.priceHieght + MallFloorClassificationListView.bookRowMargin
    /// 广告 高度 （文创）
    static let culturalAdverHeight: CGFloat = MallFloorClassificationCulturalListSubCell.bookHieght * 2 + MallFloorClassificationCulturalListSubCell.nameTop + MallFloorClassificationCulturalListSubCell.nameHieght + MallFloorClassificationListView.culturalRowMargin
    
    /// 获取总高度
    class func getAllHeight(type: MallCategoryFloorType) -> CGFloat {
        if type == .STYLE_FOUR {
            return MallFloorClassificationCulturalListSubCell.height * 2.0 + ceil(MallFloorClassificationListView.culturalRowMargin)
        } else {
            return MallFloorClassificationListSubCell.height * 2.0 + ceil(MallFloorClassificationListView.bookRowMargin)
        }
    }
    
    var isFeedBack = false
    
    var floorModel: MallCategoryFloorModel = MallCategoryFloorModel() {
        didSet {
            dataModel = floorModel.categoryFloorStyleConfig
            collectionView.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: ceil(MallFloorClassificationListView.getAllHeight(type: floorModel.type)))
            collectionView.snp.remakeConstraints { maker in
                maker.edges.equalTo(UIEdgeInsets.zero)
                maker.height.equalTo(ceil(MallFloorClassificationListView.getAllHeight(type: floorModel.type)))
            }
            layoutIfNeeded()
            rightPanImageView.frame = CGRect(x: QWidthScreen, y: 0, width: (151 / 277) * ceil(MallFloorClassificationListView.getAllHeight(type: floorModel.type)), height: ceil(MallFloorClassificationListView.getAllHeight(type: floorModel.type)))
        }
    }
    
    private var dataModel: CategoryFloorStyleConfigModel = CategoryFloorStyleConfigModel() {
        didSet {
            collectionView.reloadData()
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
        viewLayout()
    }
    
    func viewLayout() {
        collectionView.dataSource = self
        collectionView.delegate = self
        if let layout = collectionView.collectionViewLayout as? MallWaterFlowLayout {
            layout.delegate = self
        }
        addSubview(collectionView)
        collectionView.snp.remakeConstraints { maker in
            maker.edges.equalTo(UIEdgeInsets.zero)
            maker.height.equalTo(ceil(MallFloorClassificationListView.getAllHeight(type: .STYLE_ONE)))
        }
        layoutIfNeeded()
        collectionView.addSubview(rightPanImageView)
        rightPanImageView.isHidden = true
        // 151 277
        rightPanImageView.frame = CGRect(x: 0, y: 0, width: (151 / 277) * ceil(MallFloorClassificationListView.getAllHeight(type: .STYLE_ONE)), height: ceil(MallFloorClassificationListView.getAllHeight(type: .STYLE_ONE)))
    }
    
    var collectionView: UICollectionView = {
        let layout = MallWaterFlowLayout()
        layout.scrollDirection = .horizontal
        let collectionView = UICollectionView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: ceil(MallFloorClassificationListView.getAllHeight(type: .STYLE_ONE))), collectionViewLayout: layout)
        collectionView.si.collectionViewDefault()
        collectionView.backgroundColor = .clear
        collectionView.register(cellWithClass: MallFloorClassificationListSubCell.self)
        collectionView.register(cellWithClass: MallFloorClassificationListHeaderCell.self)
        collectionView.register(cellWithClass: MallFloorClassificationListAdverCell.self)
        collectionView.register(cellWithClass: MallFloorClassificationCulturalListSubCell.self)
        collectionView.showsVerticalScrollIndicator = false
        collectionView.showsHorizontalScrollIndicator = false
        collectionView.bounces = true
        return collectionView
    }()
    
    /// 侧拉加载更多
    lazy var rightPanImageView = UIImageView(image: UIImage(named: "mall_right_more"))
}

// MARK: - UICollectionViewDataSource, UICollectionViewDelegateFlowLayout

extension MallFloorClassificationListView: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    func numberOfSections(in collectionView: UICollectionView) -> Int {
        return dataModel.categoryFloorContentList.count
    }
    
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        let model = dataModel.categoryFloorContentList[section]
        if model.type == .CATEGORY_TYPE {
            return model.contentCategory.productInfoList.count
        } else {
            return 1
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let model = dataModel.categoryFloorContentList[indexPath.section]
        /// 文创
        if floorModel.type == .STYLE_FOUR {
            if model.type == .CATEGORY_TYPE {
                let cell = collectionView.dequeueReusableCell(withClass: MallFloorClassificationCulturalListSubCell.self, for: indexPath)
                let goodsModel = model.contentCategory.productInfoList[indexPath.row]
                cell.model = goodsModel
                cell.nameColor = floorModel.categoryFloorStyleConfig.priceColor
                return cell
            } else {
                /// 广告
                let cell = collectionView.dequeueReusableCell(withClass: MallFloorClassificationListAdverCell.self, for: indexPath)
                cell.model = model.contentAdvert
                return cell
            }
        }
        
        /// 非文创
        if model.type == .CATEGORY_TYPE {
            let goodsModel = model.contentCategory.productInfoList[indexPath.row]
            if indexPath.row == 0 {
                let cell = collectionView.dequeueReusableCell(withClass: MallFloorClassificationListHeaderCell.self, for: indexPath)
                cell.model = goodsModel
                if floorModel.selectTab != .ALL {
                    cell.showBooksName = model.contentCategory.productNameList
                }
                cell.priceColor = floorModel.categoryFloorStyleConfig.priceColor
                cell.descriptioCcolor = floorModel.categoryFloorStyleConfig.categoryDescColor
                cell.floorContentModel = model
                cell.bgView.rx.tap().subscribe(onNext: { [weak self] in
                    guard let self = self else { return }
                    // 跳转到分类详情
                    self.selectClassClosure?(self.floorModel, cell.floorContentModel)
                }).disposed(by: rx.disposeBag)
                return cell
            }
            let cell = collectionView.dequeueReusableCell(withClass: MallFloorClassificationListSubCell.self, for: indexPath)
            cell.model = goodsModel
            cell.priceColor = floorModel.categoryFloorStyleConfig.priceColor
            return cell
        } else {
            /// 广告
            let cell = collectionView.dequeueReusableCell(withClass: MallFloorClassificationListAdverCell.self, for: indexPath)
            cell.model = model.contentAdvert
            return cell
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        let model = dataModel.categoryFloorContentList[indexPath.section]
        if model.type == .CATEGORY_TYPE {
            let goodsModel = model.contentCategory.productInfoList[indexPath.row]
            selectGoodsClosure?(goodsModel, indexPath.row)
        } else {
            selectAdverClosure?(model.contentAdvert)
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        let model = dataModel.categoryFloorContentList[indexPath.section]
        if floorModel.type == .STYLE_FOUR {
            if model.type == .CATEGORY_TYPE {
                return CGSize(width: MallFloorClassificationCulturalListSubCell.bookHieght, height: MallFloorClassificationCulturalListSubCell.height)
            } else {
                let width: CGFloat = MallFloorClassificationListView.culturalAdverHeight * MallFloorClassificationListAdverCell.ratio
                return CGSize(width: width, height: MallFloorClassificationListView.culturalAdverHeight)
            }
        }
        if model.type == .CATEGORY_TYPE {
            if indexPath.row == 0 {
                // 第一本书
                return CGSize(width: MallFloorClassificationListHeaderCell.width, height: MallFloorClassificationListHeaderCell.height)
            }
            return CGSize(width: MallFloorClassificationListSubCell.bookWidth, height: MallFloorClassificationListSubCell.height)
        } else {
            // 广告
            return CGSize(width: MallFloorClassificationListAdverCell.width, height: MallFloorClassificationListView.bookAdverHeight)
        }
    }
    
    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        let offsetX = scrollView.contentOffset.x
        // 最大滚动区域
        let maxPanX = scrollView.contentSize.width - scrollView.width + rightPanImageView.width - 40
        if offsetX > maxPanX {
            scrollView.contentOffset = CGPoint(x: maxPanX, y: 0)
        }
        scrollViewDidScrollClosure?(scrollView.contentOffset.x)
        
        if !isFeedBack {
            if abs(offsetX - maxPanX) < 70 {
                isFeedBack = true
                feedBackAweak()
            }
        }
        rightPanImageView.isHidden = false
        if rightPanImageView.x < scrollView.contentSize.width {
            rightPanImageView.x = scrollView.contentSize.width
        }
    }
    
    func scrollViewDidEndDragging(_ scrollView: UIScrollView, willDecelerate decelerate: Bool) {
        let maxPanX = scrollView.contentSize.width - scrollView.width + rightPanImageView.width - 40
        isFeedBack = false
        if abs(scrollView.contentOffset.x - maxPanX) < 70 {
            jumpMoreClosure?()
        }
    }
}

// MARK: - MallWaterFlowLayoutDelegate

extension MallFloorClassificationListView: MallWaterFlowLayoutDelegate {
    /// 每个section 边距（默认为0）
    func insetForSection(collectionView collection: UICollectionView, layout: MallWaterFlowLayout, section: Int) -> UIEdgeInsets {
        var left = 0.0
        if section == 0 {
            left = 10
        }
        /// 文创
        if floorModel.type == .STYLE_FOUR {
            return UIEdgeInsets(top: 0, left: left, bottom: 0, right: 16.0)
        }
        return UIEdgeInsets(top: 0, left: left, bottom: 0, right: 14.0)
    }
    
    /// 每个section 列间距（默认为0）
    func lineSpacing(collectionView collection: UICollectionView, layout: MallWaterFlowLayout, section: Int) -> CGFloat {
        return MallFloorClassificationListView.columnMargin
    }
    
    /// 每个section item之间间距（默认为0）
    func interitemSpacing(collectionView collection: UICollectionView, layout: MallWaterFlowLayout, section: Int) -> CGFloat {
        /// 文创
        if floorModel.type == .STYLE_FOUR {
            return MallFloorClassificationListView.culturalRowMargin
        }
        return MallFloorClassificationListView.bookRowMargin
    }
}

// MARK: - 头部

class MallFloorClassificationListHeaderCell: UICollectionViewCell {
    static let height: CGFloat = MallFloorClassificationListView.bookAdverHeight
    static let width: CGFloat = ceil(122.fit)
    
    var model: ProductInfoListModel = ProductInfoListModel() {
        didSet {
            goodsImageView.exp_loadImagePath(path: model.appImgUrl)
            priceLabel.si.setPrice(price: model.price, symbolFont: UIFont.xMedium(9.fit), priceFont: .xMedium(12.fit))
            goodsImageView.showTag(marketingTag: model.marketingTag, operationType: model.operationType)
            bookOneLable.isHidden = true
            bookTowLable.isHidden = true
            bookThreeLable.isHidden = true
        }
    }
    
    /// 设置显示书本名称
    var showBooksName: [String] = [] {
        didSet {
            if showBooksName.count > 0 {
                bookOneLable.text = "No.1 \(showBooksName[0])"
                bookOneLable.isHidden = false
            }
            if showBooksName.count > 1 {
                bookTowLable.text = "No.2 \(showBooksName[1])"
                bookTowLable.isHidden = false
            }
            if showBooksName.count > 3 {
                bookThreeLable.text = "No.3 \(showBooksName[3])"
                bookThreeLable.isHidden = false
            }
            titleLable.isHidden = true
        }
    }
    
    /// 设置显示楼层描述
    var floorContentModel: CategoryFloorContentListModel = CategoryFloorContentListModel() {
        didSet {
            titleLable.text = floorContentModel.contentCategory.description
            titleLable.isHidden = false
        }
    }
    
    /// 设置显示楼层描述文字颜色
    var descriptioCcolor: String = "" {
        didSet {
            if descriptioCcolor.isEmpty {
                descriptioCcolor = "#000000"
            }
            titleLable.textColor = .adapterColor(descriptioCcolor)
            bookOneLable.textColor = .adapterColor(descriptioCcolor)
            bookTowLable.textColor = .adapterColor(descriptioCcolor)
            bookThreeLable.textColor = .adapterColor(descriptioCcolor)
        }
    }
    
    /// 设置显示价格颜色
    var priceColor: String = "" {
        didSet {
            if priceColor.isEmpty {
                priceColor = "#000000"
            }
            priceLabel.textColor = .adapterColor(priceColor)
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .clear
        addSubviews([goodsImageView, priceLabel, bgView, titleLable, bookOneLable, bookTowLable, bookThreeLable])
        goodsImageView.snp.makeConstraints { make in
            make.top.left.right.equalToSuperview()
            make.height.equalTo(185.fit)
        }
        
        goodsImageView.enableFindSimilarBooksGesture(self)
        
        priceLabel.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(goodsImageView.snp.bottom).offset(1)
            make.height.equalTo(17.fit)
        }
        
        bgView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(priceLabel.snp.bottom).offset(2)
            make.height.equalTo(58.fit + 1)
        }
        
        titleLable.snp.makeConstraints { make in
            make.left.equalTo(bgView.snp.left).offset(5)
            make.right.equalTo(bgView.snp.right).offset(-5)
            make.top.equalTo(bgView.snp.top).offset(6)
            make.bottom.lessThanOrEqualTo(bgView.snp.bottom).offset(-6)
        }
        
        bookOneLable.snp.makeConstraints { make in
            make.left.equalTo(bgView.snp.left).offset(5)
            make.right.equalTo(bgView.snp.right).offset(-5)
            make.top.equalTo(bgView.snp.top).offset(6)
        }
        
        bookTowLable.snp.makeConstraints { make in
            make.left.equalTo(bgView.snp.left).offset(5)
            make.right.equalTo(bgView.snp.right).offset(-5)
            make.top.equalTo(bookOneLable.snp.bottom)
            make.bottom.lessThanOrEqualTo(bgView.snp.bottom).offset(-6)
        }
        
        bookThreeLable.snp.makeConstraints { make in
            make.left.equalTo(bgView.snp.left).offset(5)
            make.right.equalTo(bgView.snp.right).offset(-5)
            make.top.equalTo(bookTowLable.snp.bottom)
            make.bottom.equalTo(bgView.snp.bottom).offset(-6)
        }
        
        priceLabel.si.setPrice(price: 0.00, symbolFont: UIFont.xMedium(9.fit), priceFont: .xMedium(12.fit))
    }
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
    }
    
    lazy var goodsImageView = MallGooodsImageView().then {
        $0.enableFindSimilarBooksGesture(self)
    }
    
    lazy var priceLabel = UILabel().then { label in
        label.font = .xMedium(12.fit)
        label.textColor = .adapterColor("#C50000")
        label.textAlignment = .left
        label.text = "￥0.00"
    }
    
    lazy var bgView = UIView().then { view in
        view.addShadow(ofColor: .adapterColor("#000000", 0.4),
                       radius: 2,
                       offset: CGSize(width: 2, height: 2),
                       opacity: 1)
        view.backgroundColor = .adapterColor("#FFFFFF", 0.85)
        view.si.addCoverBlur(.light, 0.8)
    }
    
    lazy var titleLable = UILabel().then { label in
        label.font = .xMedium(11.fit)
        label.textColor = .adapterColor("#046626")
        label.textAlignment = .left
        label.numberOfLines = 3
        label.text = "这是一个了解中国历史的好机会，这是一个了解中国历史的。"
    }
    
    lazy var bookOneLable = UILabel().then { label in
        label.font = .xMedium(11.fit)
        label.textColor = .adapterColor("#046626")
        label.textAlignment = .left
        label.numberOfLines = 1
        label.text = "第一本书"
    }
    
    lazy var bookTowLable = UILabel().then { label in
        label.font = .xMedium(11.fit)
        label.textColor = .adapterColor("#046626")
        label.textAlignment = .left
        label.numberOfLines = 1
        label.text = "第二本书"
    }
    
    lazy var bookThreeLable = UILabel().then { label in
        label.font = .xMedium(11.fit)
        label.textColor = .adapterColor("#046626")
        label.textAlignment = .left
        label.numberOfLines = 1
        label.text = "第三本书"
    }
}

extension MallFloorClassificationListHeaderCell: FindSimilarBooksProvider {
    var coverURL: URL? {
        .init(string: model.appImgUrl)
    }
    
    var name: String {
        model.spuName
    }
    
    var spuCode: String {
        model.spuCode
    }
    
    var spuType: Int {
        model.spuType
    }
}

// MARK: - 书

class MallFloorClassificationListSubCell: UICollectionViewCell {
    static let bookHieght: CGFloat = ceil(120.fit)
    static let bookWidth: CGFloat = ceil(80.fit)
    static let priceHieght: CGFloat = ceil(14.fit)
    static let priceTop: CGFloat = ceil(3.fit)
    static let height: CGFloat = MallFloorClassificationListSubCell.bookHieght + MallFloorClassificationListSubCell.priceTop + MallFloorClassificationListSubCell.priceHieght
    
    var model: ProductInfoListModel = ProductInfoListModel() {
        didSet {
            if oldValue == model {
                return
            }
            
            goodsImageView.exp_loadImagePath(path: model.appImgUrl.resizeImage(Self.bookWidth, 60, 1.5))
            priceLabel.si.setPrice(price: model.price, symbolFont: UIFont.xMedium(8.fit), priceFont: .xMedium(10.fit))
            goodsImageView.showTag(marketingTag: model.marketingTag, operationType: model.operationType)
        }
    }
    
    var priceColor: String = "" {
        didSet {
            priceLabel.textColor = .adapterColor(priceColor)
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        layoutUI()
    }
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
        layoutUI()
    }
    
    private func layoutUI() {
        backgroundColor = .clear
        contentView.backgroundColor = .clear
        contentView.addSubviews([goodsImageView, priceLabel, originalPriceLabel])
        goodsImageView.snp.makeConstraints { make in
            make.left.right.top.equalToSuperview()
            make.height.equalTo(Self.bookHieght)
        }
        goodsImageView.enableFindSimilarBooksGesture(self)
        
        priceLabel.snp.makeConstraints { make in
            make.left.equalToSuperview()
            make.height.equalTo(Self.priceHieght)
            make.top.equalTo(goodsImageView.snp.bottom).offset(Self.priceTop - 1)
        }
        priceLabel.setContentHuggingPriority(.defaultHigh, for: .horizontal)
        
        originalPriceLabel.snp.makeConstraints { make in
            make.left.equalTo(priceLabel.snp.right).offset(3)
            make.right.lessThanOrEqualToSuperview().offset(-3)
            make.centerY.equalTo(priceLabel.snp.centerY)
        }
        priceLabel.si.setPrice(price: 0.00, symbolFont: UIFont.xMedium(8.fit), priceFont: .xMedium(10.fit))
        // 产品需求本次版本不需要展示
        originalPriceLabel.isHidden = true
    }
    
    lazy var goodsImageView = MallGooodsImageView().then { _ in
    }
    
    lazy var priceLabel = UILabel().then { label in
        label.font = .xMedium(10.fit)
        label.textColor = .adapterColor("#C50000")
        label.textAlignment = .left
        label.text = "￥0.00"
    }
    
    lazy var originalPriceLabel = DeleteLabel().then { label in
        label.font = .xRegular(8.fit)
        label.textColor = .adapterColor("#979797")
        label.textAlignment = .left
        label.text = "￥0.00"
    }
}

extension MallFloorClassificationListSubCell: FindSimilarBooksProvider {
    var coverURL: URL? {
        .init(string: model.appImgUrl)
    }
    
    var name: String {
        model.spuName
    }
    
    var spuCode: String {
        model.spuCode
    }
    
    var spuType: Int {
        model.spuType
    }
}

// MARK: - 文创

class MallFloorClassificationCulturalListSubCell: UICollectionViewCell {
    static let bookHieght: CGFloat = ceil(106.fit)
    static let nameHieght: CGFloat = ceil(16.fit)
    static let nameTop: CGFloat = ceil(4.fit)
    static let height: CGFloat = MallFloorClassificationCulturalListSubCell.bookHieght + MallFloorClassificationCulturalListSubCell.nameHieght + MallFloorClassificationCulturalListSubCell.nameTop
    
    var model: ProductInfoListModel = ProductInfoListModel() {
        didSet {
            if oldValue == model {
                return
            }
            goodsImageView.exp_loadImagePath(path: model.appImgUrl.resizeImage(Self.bookHieght, 60, 1.5))
            nameLabel.text = model.spuName
            goodsImageView.showTag(marketingTag: model.marketingTag, operationType: model.operationType)
        }
    }
    
    var nameColor: String = "" {
        didSet {
            nameLabel.textColor = .adapterColor(nameColor)
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        layoutUI()
    }
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
        layoutUI()
    }
    
    private func layoutUI() {
        backgroundColor = .clear
        contentView.backgroundColor = .clear
        contentView.addSubviews([goodsImageView, nameLabel])
        goodsImageView.snp.makeConstraints { make in
            make.left.right.top.equalToSuperview()
            make.height.equalTo(Self.bookHieght)
        }
        
        nameLabel.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.height.equalTo(Self.nameHieght)
            make.top.equalTo(goodsImageView.snp.bottom).offset(Self.nameTop - 1)
        }
    }
    
    lazy var goodsImageView = MallGooodsImageView().then { view in
        view.style = ShadowLayerType(radius: 4, shadowColor: .adapterColor("#000000", 0.4), offsetSize: CGSize(width: 2, height: 2), shadowRadius: 2, opacity: 1)
    }
    
    lazy var nameLabel = UILabel().then { label in
        label.font = .xRegular(11.fit)
        label.textColor = .adapterColor("#C50000")
        label.textAlignment = .left
        label.text = "￥0.00"
    }
}

// MARK: - 广告

class MallFloorClassificationListAdverCell: UICollectionViewCell {
    static let ratio: CGFloat = 170.0 / 264.0
    static let width: CGFloat = MallFloorClassificationListView.bookAdverHeight * MallFloorClassificationListAdverCell.ratio
    
    var model: ContentAdvertModel = ContentAdvertModel() {
        didSet {
            if oldValue == model {
                return
            }
            goodsImageView.si.loadImagePath(path: model.advertImg.resizeImage(Self.width, 60, 1.5))
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .clear
        layoutUI()
    }
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
        layoutUI()
    }
    
    private func layoutUI() {
        contentView.backgroundColor = .clear
        contentView.addSubviews([goodsImageView])
        goodsImageView.snp.makeConstraints { make in
            make.left.bottom.top.right.equalToSuperview()
        }
    }
    
    lazy var goodsImageView = UIImageView().then { view in
        view.si.viewRadius(4)
        view.contentMode = .scaleAspectFill
    }
}

// MARK: - 书封（商城首页打标和其他地方不一致）

class MallGooodsImageView: ImageShadowBaseView {
    override func viewLayout() {
        super.viewLayout()
        style = ShadowLayerType(radius: 0, shadowColor: .adapterColor("#000000", 0.6), offsetSize: CGSize(width: 2, height: 2), shadowRadius: 2, opacity: 1)
        coverImageView.addSubviews([marketingTagView, newTagLabel])
        marketingTagView.isHidden = true
        newTagLabel.isHidden = true
        
        marketingTagView.snp.makeConstraints { make in
            make.top.left.equalTo(-19)
            make.size.equalTo(CGSize(width: 19 * 2, height: 19 * 2))
        }
        marketingTagView.si.viewRadius(19)
        
        marketingTagView.addSubviews([marketingTagLabel])
        marketingTagLabel.snp.makeConstraints { make in
            make.left.equalTo(self.marketingTagView.snp.left).offset(23)
            make.right.equalTo(self.marketingTagView.snp.right).offset(-6)
            make.bottom.equalTo(self.marketingTagView.snp.bottom).offset(-5)
        }
        
        newTagLabel.snp.makeConstraints { make in
            make.top.left.equalToSuperview()
            make.size.equalTo(CGSize(width: 28, height: 13))
        }
        
        tagLabel.snp.remakeConstraints { make in
            make.left.top.equalToSuperview()
            make.size.equalTo(CGSize(width: 28, height: 13).fit)
        }
    }
    
    func showTag(marketingTag: String, operationType: GoodsOperationType) {
        if marketingTag.isEmpty {
            marketingTagView.isHidden = true
            if operationType == .hot {
                tagLabel.isHidden = false
                newTagLabel.isHidden = true
                setupTagInfo(operationType: operationType)
            } else if operationType == .new {
                newTagLabel.isHidden = false
                tagLabel.isHidden = true
            } else {
                tagLabel.isHidden = true
                newTagLabel.isHidden = true
            }
        } else {
            tagLabel.isHidden = true
            marketingTagView.isHidden = false
            marketingTagLabel.text = marketingTag
        }
    }
    
    lazy var marketingTagLabel = UILabel().then { label in
        label.font = .xMedium(9)
        label.textColor = .white
        label.text = "惠"
    }
    
    lazy var marketingTagView = UIView().then { view in
        view.backgroundColor = .adapterColor("#D81616")
    }
    
    lazy var newTagLabel = UILabel().then { label in
        let attrString = NSMutableAttributedString(string: "NEW")
        // attr1
        let strSubAttr1: [NSAttributedString.Key: Any] = [.font: UIFont.xRegular(10),
                                                          .foregroundColor: UIColor.white]
        attrString.addAttributes(strSubAttr1, range: NSRange(location: 0, length: 1))
        // attr2
        let strSubAttr2: [NSAttributedString.Key: Any] = [.font: UIFont.xMedium(7),
                                                          .foregroundColor: UIColor.white]
        attrString.addAttributes(strSubAttr2, range: NSRange(location: 1, length: 2))
        label.attributedText = attrString
        label.textAlignment = .center
        label.backgroundColor = .adapterColor("#008A07")
    }
}
