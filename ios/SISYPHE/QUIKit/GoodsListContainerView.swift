//
//  GoodsListContainerView.swift
//  SISYPHE
//
//  Created by blank on 2023/6/6.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import enum SiSYPHEBase.PFFont
import UIKit
import Kingfisher

enum GoodsListContainerViewType: Int {
    /// 混排 121x121 80x80
    case combined
    /// 仅文创 121x121
    case cultural
    /// 搜索 66x99
    case search
    /// 少儿 88x104
    case childrenPlan
    /// 少儿 搜索88x104
    case children
    /// 自定义
    case custom
}

/// 商品列表view
class GoodsListContainerView: UIView {
    // *********混排*********
    /// 混排商品书本封面
    static let bookCoverSize: CGSize = .init(width: 80.0, height: 121.0)
    
    /// 混排商品文创封面
    static let culturalCoverSize: CGSize = .init(width: 80.0, height: 80.0)
    
    // *********单纯文创列表*********
    /// 单纯文创封面
    static let onlyCulturalCoverrSize: CGSize = .init(width: 121.0, height: 121.0)
    
    // *********搜索*********
    /// 混排搜索商品书本封面
    static let searchBookCoverSize: CGSize = .init(width: 66.0, height: 99.0)
    
    /// 混排搜索商品文创封面
    static let searchCulturalCoverSize: CGSize = .init(width: 66.0, height: 66.0)
    
    // *********单纯少儿列表*********
    /// 单纯少儿封面
    static let childrenSize: CGSize = .init(width: 88.0, height: 104.0)
    
    // MARK: Properties
    
    /// 类型，默认混排
    var type: GoodsListContainerViewType = .combined {
        didSet {
            if oldValue != type {
                if type == .childrenPlan || type == .children {
                    setUpChildrenLayout()
                } else if type == .cultural {
                    coverImageView.style = ImageShadowBaseViewStyle.high.shadowLayerType
                    coverImageView.coverImageView.si.viewRadius(8)
                    setUpNormalLayout()
                } else {
                    coverImageView.style = ImageShadowBaseViewStyle.high.shadowLayerType
                    coverImageView.coverImageView.commodityScene = .normal
                    setUpNormalLayout()
                }
            }
        }
    }
    
    /// 运营商广告
    var isOperatorAdvertise: Bool = false
    
    /// 是否隐藏活动标签
    var hiddenActivityDisplayLableView: Bool = false {
        didSet {
            if oldValue != hiddenActivityDisplayLableView {
                activityDisplayAndAdvanceLableView.isShowActivity = !hiddenActivityDisplayLableView
                updateActivityDisplayAndAdvanceLableViewLayout()
            }
        }
    }
    
    /// 是否包含运营标签
    var hasOperation = true
    /// 是否包含特色标签
    var hasFeature = true
    
    /// 自定义商品封面大小，type为custom有效
    var coverSize: CGSize = .zero
    
    private var goodModel: GoodsResultModel?
    
    /// 点击购物车
    var cartClosure: (() -> Void)?
    
    /// 标题显示行数
    var titleLines: Int = 0
    
    // MARK: Class Method
    
    /// 混排列表不使用自适应时，获取高度
    /// - Parameter spuType: 商品类型
    /// - Returns: 高度
    class func height(spuType: Int) -> CGFloat {
        if spuType == 1 || spuType == 4 {
            return GoodsListContainerView.bookCoverSize.height
        }
        return GoodsListContainerView.culturalCoverSize.height
    }
    
    /// 单纯文创列表不使用自适应时，获取高度
    /// - Returns: 高度
    class func culturalHeight() -> CGFloat {
        return GoodsListContainerView.onlyCulturalCoverrSize.height
    }
    
    /// 单纯少儿列表不使用自适应时，获取高度
    /// - Returns: 高度
    class func childrenHeight() -> CGFloat {
        return GoodsListContainerView.childrenSize.height
    }
    
    // MARK: init
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    // MARK: viewLayout
    
    func viewLayout() {
        backgroundColor = .white
        
        addSubview(coverImageView)
        addSubview(describeView)
        addSubview(noticeLabel)
        addSubview(titleLabel)
        addSubview(authorLabel)
        addSubview(pressLabel)
        addSubview(priceLabel)
        addSubview(originPriceLabel)
        addSubview(cartButton)
        addSubview(activityDisplayAndAdvanceLableView)
        
        coverImageView.snp.makeConstraints { maker in
            maker.leading.equalToSuperview()
            maker.top.equalToSuperview()
            maker.size.equalTo(GoodsListContainerView.bookCoverSize)
            maker.bottom.equalToSuperview()
        }
        coverImageView.enableFindSimilarBooksGesture(self)
        
        describeView.snp.makeConstraints { maker in
            maker.left.equalTo(self.coverImageView).offset(4)
            maker.right.bottom.equalTo(self.coverImageView).offset(-4)
            maker.height.equalTo(22)
        }
        
        noticeLabel.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(4)
            maker.bottom.equalToSuperview().offset(-4)
            maker.height.equalTo(16)
        }
        
        titleLabel.snp.makeConstraints { maker in
            maker.left.equalTo(self.coverImageView.snp.right).offset(12)
            maker.trailing.equalToSuperview()
            maker.top.equalTo(self.coverImageView.snp.top)
        }
        
        authorLabel.snp.makeConstraints { maker in
            maker.left.right.equalTo(self.titleLabel)
            maker.top.equalTo(self.titleLabel.snp.bottom).offset(4)
        }
        
        pressLabel.snp.makeConstraints { maker in
            maker.left.right.equalTo(self.authorLabel)
            maker.top.equalTo(self.authorLabel.snp.bottom)
        }
        
        priceLabel.snp.makeConstraints { maker in
            maker.left.equalTo(self.authorLabel.snp.left)
            maker.bottom.equalTo(self.activityDisplayAndAdvanceLableView.snp.top).offset(-5)
            maker.right.lessThanOrEqualTo(self.cartButton.snp.left).offset(-4).priority(.high)
        }
        
        originPriceLabel.snp.makeConstraints { maker in
            maker.left.equalTo(self.priceLabel.snp.right).offset(6)
            maker.right.lessThanOrEqualTo(self.cartButton.snp.left).offset(-4).priority(.high)
            maker.firstBaseline.equalTo(self.priceLabel.snp.firstBaseline)
        }
        
        cartButton.snp.makeConstraints { maker in
            maker.width.height.equalTo(24)
            maker.trailing.equalToSuperview()
            maker.bottom.equalTo(self.priceLabel.snp.bottom)
        }
        
        activityDisplayAndAdvanceLableView.snp.makeConstraints { make in
            make.bottom.equalTo(self.coverImageView.coverImageView.snp.bottom)
            make.left.equalTo(self.authorLabel)
            make.right.equalTo(self.authorLabel)
        }
        
        isSkeletonable = true
        for subview in subviews {
            subview.isSkeletonable = true
        }
    }
    
    // MARK: Method
    
    /// 针对少儿计划刷新整体的间距和字体大小和颜色
    private func setUpChildrenLayout() {
        coverImageView.style = ImageShadowBaseViewStyle.high.shadowLayerType
        coverImageView.coverImageView.commodityScene = .children
        coverImageView.coverImageView.si.viewRadius(8)
        titleLabel.textColor = .black
        titleLabel.font = UIFont.sBold(16)
        authorLabel.textColor = .x666666
        authorLabel.font = .sRegular(12)
        pressLabel.textColor = .x666666
        pressLabel.font = .sRegular(12)
        authorLabel.snp.remakeConstraints { maker in
            maker.left.right.equalTo(self.titleLabel)
            maker.top.equalTo(self.titleLabel.snp.bottom)
        }
    }
    
    private func setUpNormalLayout() {
        titleLabel.textColor = .xBlack(0.9)
        titleLabel.font = .sBold(14).fit
        authorLabel.textColor = .x7A7A7A
        authorLabel.font = .sRegular(12)
        pressLabel.textColor = .x666666
        pressLabel.textColor = .x7A7A7A
        pressLabel.font = .sRegular(12)
        authorLabel.snp.remakeConstraints { maker in
            maker.left.right.equalTo(self.titleLabel)
            maker.top.equalTo(self.titleLabel.snp.bottom).offset(4)
        }
    }
    
    func updateComboLayout() {
        pressLabel.snp.remakeConstraints { maker in
            maker.left.right.equalTo(self.authorLabel)
            maker.centerY.equalTo(coverImageView)
        }
    }
    
    ///  根据商品类型刷新封面布局
    /// - Parameter spuType: 商品类型
    private func updateCoverLayout(spuType: Int) {
        var size = CGSize.zero
        switch type {
        case .combined:
            size = (spuType == 1 || spuType == 4) ? GoodsListContainerView.bookCoverSize : GoodsListContainerView.culturalCoverSize
        case .cultural:
            size = GoodsListContainerView.onlyCulturalCoverrSize
        case .search:
            size = (spuType == 1 || spuType == 4) ? GoodsListContainerView.searchBookCoverSize : GoodsListContainerView.searchCulturalCoverSize
        case .childrenPlan,
                .children:
            size = GoodsListContainerView.childrenSize
        case .custom:
            size = coverSize
        }
        if coverImageView.size == size && type != .search {
            return
        }
        // 搜索文创
        if type == .search {
            // （标题大于一行，并且显示活动营销标签段度布局，顺延）
            if titleLines > 1 && activityDisplayAndAdvanceLableView.isShowTag {
                coverImageView.snp.remakeConstraints { maker in
                    maker.leading.equalToSuperview()
                    maker.top.equalToSuperview()
                    maker.size.equalTo(size)
                }
            } else {
                updateCoverLayoutWithNormal(size: size)
            }
        } else {
            updateCoverLayoutWithNormal(size: size)
        }
    }
    
    /// 根据商品类型刷新封面布局 正常布局
    /// - Parameter size: 书封大小
    private func updateCoverLayoutWithNormal(size: CGSize) {
        coverImageView.snp.remakeConstraints { maker in
            maker.leading.equalToSuperview()
            maker.top.equalToSuperview()
            maker.size.equalTo(size)
            maker.bottom.equalToSuperview()
        }
    }
    
    /// 刷新底部活动营销标签和预售导致的布局，赋值数据之后调用即可刷新
    func updateActivityDisplayAndAdvanceLableViewLayout() {
        guard goodModel != nil else { return }
        // 搜索文创
        if type == .search {
            // （标题大于一行，并且显示活动营销标签段度布局，顺延）
            if titleLines > 1 && activityDisplayAndAdvanceLableView.isShowTag {
                activityDisplayAndAdvanceLableView.snp.remakeConstraints { make in
                    make.bottom.equalToSuperview()
                    make.left.equalTo(self.authorLabel)
                    make.right.equalTo(self.authorLabel)
                }
                priceLabel.snp.remakeConstraints { make in
                    make.left.equalTo(self.authorLabel.snp.left)
                    make.bottom.equalTo(self.activityDisplayAndAdvanceLableView.snp.top).offset(-5)
                    make.right.lessThanOrEqualTo(self.cartButton.snp.left).offset(-4).priority(.high)
                    if self.authorLabel.text?.isEmpty ?? true {
                        make.top.equalTo(self.titleLabel.snp.bottom).offset(12)
                    } else {
                        make.top.equalTo(self.authorLabel.snp.bottom).offset(12)
                    }
                }
            } else {
                updateActivityDisplayAndAdvanceLableViewLayoutWithNormal()
            }
        } else {
            updateActivityDisplayAndAdvanceLableViewLayoutWithNormal()
        }
    }
    
    private func updateActivityDisplayAndAdvanceLableViewLayoutWithNormal() {
        if activityDisplayAndAdvanceLableView.isShowTag {
            activityDisplayAndAdvanceLableView.snp.remakeConstraints { make in
                make.bottom.equalTo(self.coverImageView.coverImageView.snp.bottom)
                make.left.equalTo(self.authorLabel)
                make.right.equalTo(self.authorLabel)
            }
            priceLabel.snp.remakeConstraints { make in
                make.left.equalTo(self.authorLabel.snp.left)
                make.bottom.equalTo(self.activityDisplayAndAdvanceLableView.snp.top).offset(-5)
                make.right.lessThanOrEqualTo(self.cartButton.snp.left).offset(-4).priority(.high)
            }
        } else {
            activityDisplayAndAdvanceLableView.snp.removeConstraints()
            priceLabel.snp.remakeConstraints { make in
                make.left.equalTo(self.authorLabel.snp.left)
                make.bottom.equalTo(self.coverImageView.coverImageView.snp.bottom)
                make.right.lessThanOrEqualTo(self.cartButton.snp.left).offset(-4).priority(.high)
            }
        }
    }
    
    // MARK: Action
    
    /// 购物车
    @objc func cartButtonClicked() {
        cartClosure?()
    }
    
    // MARK: lazy
    
    /// 描述视图
    lazy var describeView = UIView().then { view in
        view.backgroundColor = UIColor.x666666.withAlphaComponent(0.4)
        view.si.viewRadius(4)
        let blurView = view.si.addCoverBlur(.light, 1)
        view.addSubview(self.describeLabel)
        self.describeLabel.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }
        view.isHidden = true
    }
    
    lazy var describeLabel = UILabel().then { label in
        label.textColor = UIColor.white.withAlphaComponent(0.9)
        label.font = .xRegular(10)
        label.textAlignment = .center
        label.text = "励志强国精选好书"
    }
    
    lazy var coverImageView = ImageShadowBaseView().then { shadowBaseView in
        shadowBaseView.style = ImageShadowBaseViewStyle.messageComment.shadowLayerType
    }
    
    lazy var noticeLabel = UILabel().then { label in
        label.text = " 补货中 "
        label.backgroundColor = .xBlack(0.5)
        label.textColor = .xWhite(0.85)
        label.font = PFFont.pingFangSCRegular.of(size: 10)
        label.isHidden = true
        label.cornerRadius = 2
    }
    
    lazy var titleLabel = UILabel().then { label in
        label.text = "欧洲音乐文化"
        label.textColor = .xBlack(0.9)
        label.font = .sBold(14).fit
        label.numberOfLines = 2
        label.lastLineFillPercent = 0
    }
    
    lazy var authorLabel = UILabel().then { label in
        label.text = "[英]柯律格"
        label.textColor = .x7A7A7A
        label.font = .sRegular(12)
        label.lastLineFillPercent = 80
    }
    
    lazy var pressLabel = UILabel().then { label in
        label.text = "机械工业出版社"
        label.textColor = .x7A7A7A
        label.font = .sRegular(12)
        label.lastLineFillPercent = 60
    }
    
    lazy var priceLabel = UILabel().then { label in
        label.text = "¥ 23.00"
        label.textColor = .xC50000
        label.font = .sBold(14)
    }
    
    lazy var originPriceLabel = UILabel().then { label in
        label.textColor = .xBlack(0.25)
        label.font = .sRegular(12)
        label.isHidden = true
    }
    
    lazy var cartImage = ImageFromViewManager.instance.cartMediumGreen
    
    lazy var cartButton = QButton().then { button in
        button.addTarget(self, action: #selector(cartButtonClicked), for: .touchUpInside)
    }
    
    lazy var activityDisplayAndAdvanceLableView: ActivityDisplayAndAdvanceLableView = {
        let view = ActivityDisplayAndAdvanceLableView(frame: .zero)
        return view
    }()
}

extension GoodsListContainerView {
    /// 数据处理
    /// - Parameters:
    ///   - model: 数据
    ///   - isSearch: 搜索页面 作者与出版社 UI样式不同，需要判断
    func config(model: GoodsResultModel) {
        self.goodModel = model
        
        // 标题
        titleLabel.text = model.appShowName
        if hasOperation {
            coverImageView.setupTagInfo(operationType: model.operationType)
        } else {
            coverImageView.setupTagInfo(operationType: .none)
        }
        if hasFeature {
            titleLabel.addTagText(featureType: model.featureType)
        }
        
        // 搜索列表需要计算标题展示行数便于布局，搜索列表文创显示和其他地方不一致，显示两行标题时，底部信息展示不完整，则需要展示顺延，不再以封面布局定view高度，而且展示信息底部定view高度
        if type == .search {
            if titleLabel.width == 0 {
                setNeedsLayout()
                layoutIfNeeded()
            }
            if hasOperation {
                // 文创打标富文本需要重新结算行数
                let label = UILabel()
                label.font = titleLabel.font
                label.frame = CGRect(x: 0, y: 0, width: titleLabel.width, height: CGFloat(MAXFLOAT))
                label.attributedText = titleLabel.attributedText
                label.lineBreakMode = .byTruncatingTail
                label.numberOfLines = 0
                label.sizeToFit()
                titleLines = label.height > 23 ? 2 : 1
                //                titleLines = titleLabel.attributedText?.si.calculateLines(titleLabel.width) ?? 1
            } else {
                let attr = NSMutableAttributedString(string: model.appShowName)
                attr.addAttributes([.font: titleLabel.font ?? .sBold(14).fit], range: NSRange(location: 0, length: model.appShowName.count))
                titleLines = attr.si.calculateLines(titleLabel.width)
            }
        }
        
        // 活动标签
        activityDisplayAndAdvanceLableView.setAdvanceBuy(isAdvanceBuy: !(model.spuAdvanceSale == 0), goodsActivityDTOS: model.goodsActivityDTOS ?? [ProductActivityModel]())
        // 描述
        if isOperatorAdvertise && type != .childrenPlan {
            describeView.isHidden = (model.operatorAdvertise ?? "").count == 0
            describeLabel.text = model.operatorAdvertise ?? ""
        } else {
            describeView.isHidden = true
        }
        // 购物车
        cartButton.setImage(cartImage, for: .normal)
        cartButton.displayAdvanceBuyButton(advanceSale: model.spuAdvanceSale, isOnSaleStatus: model.onSaleStatus == 0)
        
        if model.spuType == 1 || model.spuType == 4 { // 书类商品
            // 作者出版社
            if type == .search {
                let pressStr = model.pressInfo?.pressName ?? (model.pressName ?? "")
                let authorStr = AuthorModel.joinedAuthorName(at: model.showAuthor, false)
                authorLabel.text = authorStr
                if pressStr.count > 0, authorStr.count > 0 {
                    authorLabel.text = "\(authorStr) | \(pressStr)"
                } else {
                    if authorStr.count > 0 {
                        authorLabel.text = authorStr
                    }
                    if pressStr.count > 0 {
                        authorLabel.text = pressStr
                    }
                }
                pressLabel.text = ""
            } else if type == .children {
                let authorStr = model.authorDisplayText
                let pressStr = model.pressInfo?.pressName ?? (model.pressName ?? "")
                if pressStr.count > 0, authorStr.count > 0 {
                    let attrStr = NSMutableAttributedString()
                    let authorAttr = NSAttributedString(
                        string: authorStr,
                        attributes: [NSAttributedString.Key.foregroundColor: UIColor.x666666,
                                     NSAttributedString.Key.font: UIFont.sRegular(12)])
                    attrStr.append(authorAttr)
                    let lineAttr = NSAttributedString(
                        string: " | ",
                        attributes: [NSAttributedString.Key.foregroundColor: UIColor.xC1C1C1,
                                     NSAttributedString.Key.font: UIFont.sRegular(12)])
                    attrStr.append(lineAttr)
                    let pressAttr = NSAttributedString(
                        string: pressStr,
                        attributes: [NSAttributedString.Key.foregroundColor: UIColor.x666666,
                                     NSAttributedString.Key.font: UIFont.sRegular(12)])
                    attrStr.append(pressAttr)
                    authorLabel.attributedText = attrStr
                } else {
                    authorLabel.text = authorStr
                }
                pressLabel.text = ""
            } else {
                authorLabel.text = model.authorDisplayText
                pressLabel.text = model.pressDisplayText
            }
            
            // 价格
            let attributedPrice = NSMutableAttributedString(
                string: String(format: "¥ %.2f", model.salePrice))
            attributedPrice.addAttribute(
                .font, value: UIFont.sBold(12), range: NSRange(location: 0, length: 1))
            priceLabel.attributedText = attributedPrice
            if model.salePrice < model.standardPrice {
                originPriceLabel.isHidden = false
                let attributedOriginPrice = NSAttributedString(
                    string: String(format: "¥ %.2f", model.standardPrice),
                    attributes: [.strikethroughStyle: NSUnderlineStyle.single.rawValue])
                originPriceLabel.attributedText = attributedOriginPrice
            } else {
                originPriceLabel.isHidden = true
            }
        } else {
            // 非书商品
            pressLabel.text = ""
            authorLabel.text = ""
            if model.minSalePrice < model.maxSalePrice {
                let attributedPrice = NSMutableAttributedString(
                    string: String(format: "¥ %.2f-%.2f", model.minSalePrice, model.maxSalePrice))
                attributedPrice.addAttribute(
                    .font, value: UIFont.sBold(12), range: NSRange(location: 0, length: 1))
                priceLabel.attributedText = attributedPrice
            } else {
                let attributedPrice = NSMutableAttributedString(
                    string: String(format: "¥ %.2f", model.minSalePrice))
                attributedPrice.addAttribute(
                    .font, value: UIFont.sBold(12), range: NSRange(location: 0, length: 1))
                priceLabel.attributedText = attributedPrice
            }
            originPriceLabel.isHidden = true
        }
        guard let goodModel = goodModel else { return }
        updateCoverLayout(spuType: goodModel.spuType)
        updateActivityDisplayAndAdvanceLableViewLayout()
        layoutIfNeeded()
        var placeholderImage: UIImage!
        if model.spuType == 1 || model.spuType == 4 { // 书类商品
            placeholderImage = (type == .childrenPlan || type == .children) ? R.image.children_goods_pld() : R.image.store_goods_pld()
        } else {
            placeholderImage = R.image.children_rankDetail_life()
        }
        coverImageView.coverImageView.image = placeholderImage
        coverImageView.coverImageView.contentMode = .scaleAspectFill
        guard let urlString = model.appImgUrl?.resizeImage(coverImageView.width).addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed) else {
            return
        }
        coverImageView.coverImageView.si.loadImagePath(path: urlString) { [weak self] image in
            guard let `self` = self else { return }
            if let size = image?.size {
                if size.width >= size.height {
                    self.coverImageView.coverImageView.contentMode = .scaleAspectFit
                } else {
                    self.coverImageView.coverImageView.contentMode = .scaleAspectFill
                }
            }
        }
    }
}

extension GoodsListContainerView: FindSimilarBooksProvider {
    var coverURL: URL? {
        goodModel?.appImgUrl?.url
    }
    
    var name: String {
        goodModel?.appShowName ?? ""
    }
    
    var spuCode: String {
        goodModel?.spuCode ?? ""
    }
    
    var spuType: Int {
        goodModel?.spuType ?? 0
    }
}
