//
//  SIChildListItemCell.swift
//  SISYPHE
//
//  Created by 张传海 on 2025/1/8.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import enum SiSYPHEBase.ActivityTaggingStyle
import let SiSYPHEBase.QWidthScreen
import UIKit
import class SiSYPHEBase.BaseCollectionCell
import SiSYPHEUIKit


class SIChildListItemCell: BaseCollectionCell {
    
    var addCartBlock: ((SIChildListItemModel) -> Void)?

    static let cellWidth: CGFloat = 179.sfit

    static let imgaeHeight: CGFloat = SIChildListItemCell.cellWidth

    static let titleTop: CGFloat = SpacingMacro.spacing_xs

    static let titleMargin: CGFloat = SpacingMacro.spacing_xs

    static let activityDisplayTop: CGFloat = SpacingMacro.spacing_xxxs

    static let priceTop: CGFloat = SpacingMacro.spacing_xxxs

    static let priceBottom: CGFloat = SpacingMacro.spacing_xxxs

    static let cellSize = CGSize(width: LifeLibrarySubCell.imgaeHeight, height: LifeLibrarySubCell.cellWidth + 98)

    // MARK: - Lazy

    private var queue = OperationQueue().then { queue in
        // 设置最大并行操作为1
        queue.maxConcurrentOperationCount = 1
    }
    
    private lazy var goodImageView = UIImageView().then { imageView in
        imageView.contentMode = .scaleAspectFit
        imageView.backgroundColor = .white
        imageView.clipsToBounds = true
    }
    
    private lazy var bookLineView: UIView = {
        let lineView = UIView()
        lineView.backgroundColor = .color_line_gray_2
        return lineView
    }()
    
    /// 书封
    private lazy var bookImageView = UIImageView().then { imageView in
        imageView.contentMode = .scaleAspectFit
        imageView.backgroundColor = .white
        imageView.clipsToBounds = true
        imageView.isHidden = true
    }

    lazy var titleLabel = UILabel().then { label in
        label.text = "图书名称"
        label.textColor = .color_text_icon_black_1
        label.font = .font_label_02_500()
    }
    
    lazy var descLabel = UILabel().then { label in
        label.text = "推荐语推荐语推荐语"
        label.textColor = .color_text_icon_black_3
        label.font = .font_label_02_400()
    }

    /// 活动
    private lazy var activityDisplayAndAdvanceLableView = SIChildItemActivitysView().then { _ in
        
    }

    private lazy var priceLabel = UILabel().then { label in
        label.text = "￥23.00"
        label.textColor = .color_text_icon_brand_tertiary
        label.font = .font_price_04_600()
    }

    lazy var cartButton = QButton().then { button in
        let image = ImageFromViewManager.instance.cartMediumGreen
        button.setImage(image, for: .normal)
        button.addTarget(self, action: #selector(addCartAction), for: .touchUpInside)
    }
    
    var data: SIChildListItemModel = SIChildListItemModel() {
        didSet {
            loadData(oldValue: data)
        }
    }
    
    /// 播放图片
    private lazy var playImageView: UIImageView = {
        let imageView = UIImageView(image: R.image.pub_video_play())
        imageView.isHidden = true
        return imageView
    }()
    
    override func mounted() {
        contentView.cornerRadius = SpacingMacro.radius_l
        contentView.backgroundColor = .white
    }

    override func viewLayout() {
        contentView.addSubviews([goodImageView, bookLineView, bookImageView, titleLabel, descLabel, activityDisplayAndAdvanceLableView, priceLabel, cartButton])
        contentView.addSubview(playImageView)
        
        goodImageView.snp.makeConstraints { make in
            make.height.equalTo(SIChildListItemCell.imgaeHeight)
            make.top.left.right.equalToSuperview()
        }
        
        bookLineView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(goodImageView.snp.bottom)
            make.height.equalTo(1)
        }
        
        bookImageView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 100.sfit, height: 150.sfit))
            make.center.equalTo(goodImageView)
        }
        
        playImageView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 40, height: 40).sfit)
            make.center.equalTo(goodImageView)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(SpacingMacro.spacing_xs)
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_xs)
            make.top.equalTo(goodImageView.snp.bottom).offset(SpacingMacro.spacing_xs)
            make.height.equalTo(UIFont.font_label_02_500().slineHeight)
        }

        descLabel.snp.makeConstraints { make in
            make.left.right.equalTo(titleLabel)
            make.top.equalTo(titleLabel.snp.bottom).offset(SpacingMacro.spacing_xxxs)
            make.height.equalTo(UIFont.font_label_02_400().slineHeight)
        }
        
        activityDisplayAndAdvanceLableView.snp.makeConstraints { make in
            make.left.right.equalTo(titleLabel)
            make.top.equalTo(descLabel.snp.bottom).offset(SpacingMacro.spacing_xxxs)
            make.height.equalTo(14.sfit)
        }
        
        cartButton.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_xs)
            make.size.equalTo(CGSize(width: 32, height: 32).sfit)
            make.bottom.equalToSuperview().offset(-SpacingMacro.spacing_xxs)
        }

        priceLabel.snp.makeConstraints { make in
            make.left.equalTo(titleLabel)
            make.right.lessThanOrEqualTo(cartButton.snp.left).offset(-4)
            make.centerY.equalTo(cartButton)
        }
        
        cartButton.setContentHuggingPriority(.defaultHigh, for: .horizontal)
    }
    
    private func loadData(oldValue: SIChildListItemModel) {
        if !data.appDetailFirstImage.isEmpty  {
            bookImageView.isHidden = true
            goodImageView.isHidden = false
//            goodImageView.si.loadGoodsImagePath(path: data.appDetailFirstImage.resizeImage(Self.cellWidth), type: .ad_1_1)
            goodImageView.si.loadImagePath(path: data.appDetailFirstImage.resizeImage(Self.cellWidth), placeholder: UIImage(named: "cartoon_goods_empty_image"))
            goodImageView.backgroundColor = data.hasVideo ? .black : .white
        } else {
            bookImageView.isHidden = false
            goodImageView.isHidden = true
            bookImageView.si.loadGoodsImagePath(path: data.appImage, type: .book)
        }
        
        playImageView.isHidden = !data.hasVideo
        
        
        titleLabel.text = data.title
        descLabel.text = data.recommendInfo
        priceLabel.attributedText = "¥\(String(format: "%.2f", data.price))".formatCurrency()
        // 活动标签
        if data.presale {
            activityDisplayAndAdvanceLableView.setupItemActivityModel(tag: "预售", modelDTOs: data.marketingTagList)
        } else {
            activityDisplayAndAdvanceLableView.setupItemActivityModel(tag: nil, modelDTOs: data.marketingTagList)
        }
    }

    // MARK: - Action

    @objc func addCartAction() {
        if QLink.hasJumpLogin() {
            addCartBlock?(data)
        }
    }

    class func cellHeight(model: SIChildListItemModel) -> CGFloat {
        var height = SIChildListItemCell.imgaeHeight
        height  = height + SpacingMacro.spacing_xs
        height  += 20.sfit
        
        height += SpacingMacro.spacing_xxs
        height += 32.sfit
        
        if model.presale || model.marketingTagList?.count ?? 0 > 0 {
            height += 16.sfit
        }
        
        /// 推荐语
        if model.recommendInfo.count > 0 {
            height += 22.sfit
        }
        
        return height
    }
    
}

class SIChildItemActivitysView: UIView {
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
        bind()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func layoutSubviews() {
        super.layoutSubviews()
        subviews.forEach({
            $0.isHidden = $0.frame.maxX > self.frame.maxX
        })
    }
    
    func viewLayout() {
        
    }
    
    func bind() {
        
    }
    
    func setupItemActivityModel(tag: String? = nil, modelDTOs: [String]?) {
        removeSubviews()
        var lastView: UIView?
        if !(tag?.isEmpty ?? true) {
            let tagView = createItem(isTag: true, text: tag ?? "")
            lastView = tagView
            addSubview(tagView)
            tagView.snp.makeConstraints { make in
                make.left.top.equalToSuperview()
                make.height.equalTo(14.sfit)
            }
        }
        
        if let models = modelDTOs {
            for model in models {
                let itemView = createItem(isTag: false, text: model)
                addSubview(itemView)
                itemView.snp.makeConstraints { make in
                    if let last = lastView {
                        make.left.equalTo(last.snp.right).offset(SpacingMacro.spacing_xxs)
                    } else {
                        make.left.equalToSuperview()
                    }
                    make.height.equalTo(14.sfit)
                    make.top.equalToSuperview()
                }
                lastView = itemView
            }
        }
        
    }
    
    func createItem(isTag: Bool, text: String) -> UIView {
        let itemView = UIView()
        itemView.cornerRadius = SpacingMacro.radius_xs
        itemView.si.boderColor(.adapterColor("#D90000"), boderWidth: 0.5)
        if isTag {
            itemView.backgroundColor = .adapterColor("#D90000")
        } else {
            itemView.backgroundColor = .white
        }
        
        let titleLabel = UILabel(text: text)
        titleLabel.font = .font_label_05_400()
        titleLabel.textAlignment = .center
        itemView.addSubview(titleLabel)
        if isTag {
            titleLabel.textColor = .white
            titleLabel.snp.makeConstraints { make in
                make.edges.equalTo(UIEdgeInsets(top: 0, left: SpacingMacro.spacing_xxs, bottom: 0, right: SpacingMacro.spacing_xxs))
            }
        } else {
            titleLabel.textColor = .adapterColor("#D90000")
            titleLabel.snp.makeConstraints { make in
                make.edges.equalTo(UIEdgeInsets(top: 0, left: SpacingMacro.spacing_xxxs, bottom: 0, right: SpacingMacro.spacing_xxxs))
            }
        }
        
        return itemView
    }
    
}
