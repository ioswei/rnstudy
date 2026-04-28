//
//  SIGoodsDetailClassCell.swift
//  SISYPHE
//
//  Created by blank on 2024/10/15.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.BaseCollectionCell
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUIKit
import SiSYPHEUrlRoutes
import UIKit

class SIGoodsDetailClassCell: SIGoodsDetailBaseCell {
    class func cellHeight(_ spuType: Int) -> CGFloat {
        return ceil(UIFont.font_title_04_500().slineHeight + UIFont.font_label_02_400().slineHeight + SpacingMacro.spacing_s * 4 + SpacingMacro.spacing_xxxs) + SIGoodsDetailBookCell.cellSize(spuType).height
    }
    
    var infoModel: [LifeModel] = [] {
        didSet {
            DispatchQueue.main.async {[weak self] in
                self?.collectionView.reloadData()
            }
        }
    }
    
    override var model: Any? {
        didSet {
            if let model = model as? SIGoodsDetailCategoryTreeModel {
                let array = model.frontCategoryTree.map { $0.categoryName }
                if array.count > 0 {
                    typeButton.setTitle(array.joined(separator: " / "), .normal, .leading)
                }
            }
        }
    }
    
    override var spuType: Int {
        didSet {
            if oldValue != spuType {
                layout.itemSize = SIGoodsDetailBookCell.cellSize(spuType)
                collectionView.snp.updateConstraints { make in
                    make.height.equalTo(SIGoodsDetailBookCell.cellSize(spuType).height)
                }
                titleLabel.text = spuType == 3 ? "商品所属分类" : "本书所属分类"
            }
        }
    }
    
    override func viewLayout() {
        super.viewLayout()
        containerView.addSubviews([titleLabel, typeButton, collectionView])
        titleLabel.snp.makeConstraints { make in
            make.left.top.equalTo(SpacingMacro.spacing_s)
        }
        typeButton.snp.makeConstraints { make in
            make.left.equalTo(titleLabel)
            make.top.equalTo(titleLabel.snp.bottom).offset(SpacingMacro.spacing_xxxs)
        }
        collectionView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.bottom.equalTo(-SpacingMacro.spacing_s)
            make.top.equalTo(typeButton.snp.bottom).offset(SpacingMacro.spacing_s)
            make.height.equalTo(SIGoodsDetailBookCell.cellSize(1).height)
        }
    }
    
    @objc private func typeAction() {
        if let model = model as? SIGoodsDetailCategoryTreeModel, let infoModel = model.frontCategoryTree.last {
            let code = infoModel.categoryCode
            let category = Category.loadCategory(code: code)
            if category.categoryCode.count == 0 {
                category.categoryCode = infoModel.categoryCode
                category.categoryName = infoModel.categoryName
            }
            routeToURL(URLPathMap.routeSecondLevelGoodsListVC, context: category)
        }
    }
    
    private lazy var titleLabel: SILabel = {
        let label = SILabel.siLabel(.font_title_04_500(), textColor: .color_text_icon_black_1, text: "本书所属分类")
        return label
    }()
    
    private lazy var typeButton: SITextButton = {
        let button = SITextButton(size: .L)
        button.setTitle("", .normal, .leading)
        button.setImage(UIImage.kitIcon(.arrow_right).scaled(toWidth: 16.sfit)?.withTintColor(.color_text_icon_black_4) ?? UIImage.kitIcon(.arrow_right).withTintColor(.color_text_icon_black_4), .normal, .center)
        button.update(UIFont.font_label_02_400(), 0, .normal)
        button.addTarget(self, action: #selector(typeAction), for: .touchUpInside)
        return button
    }()
    
    private lazy var layout: HomePageFlowLayout = {
        let layout = HomePageFlowLayout()
        layout.scrollPageWidth = SIGoodsDetailBookCell.cellSize(1).width * 3 + SpacingMacro.spacing_s * 3
        layout.scrollDirection = .horizontal
        layout.minimumInteritemSpacing = SpacingMacro.spacing_s
        layout.minimumLineSpacing = SpacingMacro.spacing_s
        layout.sectionInset = UIEdgeInsets(top: 0, left: SpacingMacro.spacing_s, bottom: 0, right: SpacingMacro.spacing_s)
        layout.itemSize = SIGoodsDetailBookCell.cellSize(1)
        return layout
    }()
    
    lazy var collectionView: UICollectionView = {
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .white
        collectionView.showsHorizontalScrollIndicator = false
        collectionView.register(cellWithClass: SIGoodsDetailBookCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        return collectionView
    }()
}

extension SIGoodsDetailClassCell: UICollectionViewDataSource, UICollectionViewDelegate {
    public func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return infoModel.count
    }
    
    public func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: SIGoodsDetailBookCell.self, for: indexPath)
        cell.showSpuType = spuType
        cell.model = infoModel[indexPath.row]
        return cell
    }
    
    public func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        let keyItem = infoModel[indexPath.row]
        let goodModel = GoodsLinkModel()
        goodModel.spuCode = keyItem.spuCode
        goodModel.spuType = keyItem.spuType
        QLink.linkGoodsVC(from: goodModel)
    }
}

class SIGoodsDetailBookCell: BaseCollectionCell {
    /// 商品宽度
    static let goodsWidth = ceil(100.sfit)
    
    /// 商品高度
    static let goodsHeight = ceil(SIGoodsDetailBookCell.goodsWidth * SIImageType.book.ration)
    
    let guideView = LongPressGuideView()
    
    override func prepareForReuse() {
        guideView.hide()
    }
    
    @discardableResult
    func showGuideIfNeeded() -> Bool {
        guideView.showIfNeeded()
    }
    
    var showSpuType: Int = 1 {
        didSet {
            updateLayout()
        }
    }
    
    override var model: Any? {
        didSet {
            if let model = model as? LifeModel {
                bookNameLabel.text = model.appShowName
                bookImageView.si.loadGoodsImagePath(path: (model.appImgUrl ?? "").resizeImage(SIGoodsDetailBookCell.goodsWidth, 60, 1.5), type: showSpuType == 3 ? .cultural : .book)
                let salePrice = String(format: "%.2f", model.salePrice)
                let attributedString = NSMutableAttributedString(string: salePrice)
                attributedString.addAttribute(.font, value: UIFont.font_price_05_600(), range: NSRange(location: 0, length: salePrice.count - 3))
                attributedString.addAttribute(.font, value: UIFont.sBold(8.sfit), range: NSRange(location: salePrice.count - 3, length: 3))
                bookPriceLabel.attributedText = attributedString
                
                bookPriceMarkLabel.isHidden = false
                bookPriceLabel.isHidden = false
                originalPriceLabel.isHidden = true
                
                if model.standardPrice <= model.salePrice {
                    originalPriceLabel.isHidden = true
                } else {
                    let originalAttr: [NSAttributedString.Key: Any] = [
                        .foregroundColor: UIColor.color_text_icon_black_4,
                        .font: UIFont.sRegular(8.sfit),
                        .strikethroughStyle: NSUnderlineStyle.single.rawValue,
                        .strikethroughColor: UIColor.color_text_icon_black_4,
                        .baselineOffset: 0,
                    ]
                    let originalPrice = String(format: "¥%.2f", model.standardPrice)
                    let originalAttributedString = NSAttributedString(string: originalPrice, attributes: originalAttr)
                    originalPriceLabel.attributedText = originalAttributedString
                    originalPriceLabel.isHidden = false
                }
                
            } else if let model = model as? SimilarBook {
                bookNameLabel.text = model.name
                bookImageView.image = SIImageType.book.placeholderImage
                bookImageView.contentMode = .scaleAspectFill
                let urlString = model.coverURL?.absoluteString ?? ""
                bookImageView.si.loadGoodsImagePath(path: urlString.resizeImage(SIGoodsDetailBookCell.goodsWidth, 60, 1.5), type: showSpuType == 3 ? .cultural : .book)
                bookPriceMarkLabel.isHidden = true
                bookPriceLabel.isHidden = true
                originalPriceLabel.isHidden = true
            }
        }
    }
    
    override func viewLayout() {
        contentView.addSubviews([bookBgView, bookPriceLabel, bookPriceMarkLabel, bookNameLabel, originalPriceLabel])
        
        bookBgView.addSubview(bookImageView)
        bookBgView.enableFindSimilarBooksGesture(self)
        
        bookBgView.snp.makeConstraints { make in
            make.top.left.right.equalToSuperview()
            make.height.equalTo(SIGoodsDetailBookCell.goodsHeight)
        }
        
        bookImageView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        bookNameLabel.snp.makeConstraints { make in
            make.top.equalTo(bookImageView.snp.bottom).offset(SpacingMacro.spacing_xs)
            make.left.right.equalToSuperview()
            make.height.equalTo(UIFont.font_title_serif_04_600().lineHeight)
        }
        
        bookPriceMarkLabel.snp.makeConstraints { make in
            make.bottom.equalTo(bookPriceLabel.snp.bottom).offset(1)
            make.left.equalTo(bookImageView)
            make.height.equalTo(UIFont.font_price_05_600().slineHeight)
        }
        
        bookPriceLabel.snp.makeConstraints { make in
            make.top.equalTo(bookNameLabel.snp.bottom)
            make.left.equalTo(bookPriceMarkLabel.snp.right)
            make.height.equalTo(UIFont.font_price_05_600().slineHeight)
        }
        
        originalPriceLabel.snp.makeConstraints { make in
            make.bottom.equalTo(bookPriceLabel.snp.bottom)
            make.left.equalTo(bookPriceLabel.snp.right).offset(SpacingMacro.spacing_xxs)
            make.right.equalToSuperview()
            make.height.equalTo(14.sfit)
        }
        
        bookPriceMarkLabel.setContentHuggingPriority(.defaultHigh, for: .horizontal)
        bookPriceLabel.setContentHuggingPriority(.defaultHigh, for: .horizontal)
        
        addSubview(guideView)
        guideView.snp.makeConstraints { make in
            make.left.equalToSuperview()
            make.top.equalToSuperview()
            make.width.equalTo(218.sfit)
            make.bottom.equalToSuperview()
        }
        guideView.longPressHandler = { [weak self] in
            self?.bookBgView.findSimilarBooks(self!)
        }
    }
    
    private func updateLayout() {
        if showSpuType == 3 {
            bookBgView.snp.updateConstraints { make in
                make.height.equalTo(ceil(SIGoodsDetailBookCell.goodsWidth * SIImageType.cultural.ration))
            }
        } else {
            bookBgView.snp.updateConstraints { make in
                make.height.equalTo(SIGoodsDetailBookCell.goodsHeight)
            }
        }
    }
    
    class func cellSize(_ spuType: Int) -> CGSize {
        let contentHeight = UIFont.font_title_serif_04_600().lineHeight + UIFont.font_price_05_600().lineHeight
        if spuType == 3 {
            return CGSize(width: SIGoodsDetailBookCell.goodsWidth, height: SIGoodsDetailBookCell.goodsWidth + ceil(SpacingMacro.spacing_xs) + ceil(contentHeight))
        } else {
            return CGSize(width: SIGoodsDetailBookCell.goodsWidth, height: SIGoodsDetailBookCell.goodsHeight + ceil(SpacingMacro.spacing_xs) + ceil(contentHeight))
        }
    }
    
    class func recommendCellSize(_ spuType: Int) -> CGSize {
        let contentHeight = UIFont.font_title_serif_04_600().lineHeight
        if spuType == 3 {
            return CGSize(width: SIGoodsDetailBookCell.goodsWidth, height: SIGoodsDetailBookCell.goodsWidth + ceil(SpacingMacro.spacing_xs) + ceil(contentHeight))
        } else {
            return CGSize(width: SIGoodsDetailBookCell.goodsWidth, height: SIGoodsDetailBookCell.goodsHeight + ceil(SpacingMacro.spacing_xs) + ceil(contentHeight))
        }
    }
    
    // MARK: - Lazy
    
    private lazy var bookImageView = SIImageView(imageType: .book).then { view in
        view.clipsToBounds = true
        view.contentMode = .scaleAspectFill
        view.si.boderColor(.color_line_gray_2, boderWidth: 1)
    }
    
    private lazy var bookBgView = UIView().then { view in
        view.backgroundColor = .white
    }
    
    private let bookNameLabel = SILabel.siContentVerticalLabel(.font_title_serif_04_600(), textColor: .color_text_icon_black_1, text: "风来自你的方向")
    
    private let bookPriceMarkLabel = SILabel.siContentVerticalLabel(UIFont.sRegular(8.sfit), textColor: .color_text_icon_brand_tertiary, text: "￥")
    private let bookPriceLabel = SILabel.siContentVerticalLabel(.font_price_05_600(), textColor: .color_text_icon_brand_tertiary, text: "风来自你的方向")
    private let originalPriceLabel = SILabel.siContentVerticalLabel(UIFont.sRegular(8.sfit), textColor: .color_text_icon_black_4, text: "风来自你的方向")
}

extension SIGoodsDetailBookCell: FindSimilarBooksProvider {
    var coverURL: URL? {
        if let model = model as? LifeModel {
            return model.appImgUrl?.resizeImage(SIHomeBookCell.goodsWidth, 60, 1.5).url
        } else if let model = model as? SimilarBook {
            return model.coverURL
        }
        return nil
    }
    
    var name: String {
        if let model = model as? LifeModel {
            return model.appShowName ?? ""
        } else if let model = model as? SimilarBook {
            return model.name
        }
        return ""
    }
    
    var spuCode: String {
        if let model = model as? LifeModel {
            return model.spuCode
        } else if let model = model as? SimilarBook {
            return model.spuCode
        }
        return ""
    }
    
    var spuType: Int {
        if let model = model as? LifeModel {
            return model.spuType
        } else if model is SimilarBook {
            return 1
        }
        return 0
    }
    
    var bookViews: [UIView] {
        [
            bookBgView,
        ]
    }
}
