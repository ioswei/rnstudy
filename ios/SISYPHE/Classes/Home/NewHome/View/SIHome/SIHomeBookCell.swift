//
//  SIHomeBookCell.swift
//  SISYPHE
//
//  Created by blank on 2024/4/26.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.BaseCollectionCell
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUIKit
import UIKit

class SIHomeBookCell: BaseCollectionCell {
    /// 列表右边的间距
    static let listRightSpacing = 26.sfit

    /// 一屏显示的宽度
    static let scrollPageWidth = QWidthScreen - SIHomeBookCell.listRightSpacing - SpacingMacro.spacing_m

    /// 商品宽度
//    static let goodsWidth = (QWidthScreen - 4 * SpacingMacro.spacing_m - SIHomeBookCell.listRightSpacing) / 3
    static let goodsWidth = ceil(100.sfit)

    /// 商品高度
    static let goodsHeight = ceil(SIHomeBookCell.goodsWidth * SIImageType.book.ration)
    
    let guideView = LongPressGuideView()
    
    override func prepareForReuse() {
        guideView.hide()
    }
    
    @discardableResult
    func showGuideIfNeeded() -> Bool {
        guideView.showIfNeeded()
    }

    override var model: Any? {
        didSet {
            if let model = model as? SIHomeBookModel {
                bookImageView.si.loadBookImagePath(path: model.coverUrl.resizeImage(SIHomeBookCell.goodsWidth, 60, 1.5))
                
                bookNameLabel.text = model.productName
                bookInfoLabel.text = model.description
                var topView:UIView
                if model.description.isEmpty || !model.label.isEmpty {
                    bookInfoLabel.isHidden = true
                    topView = bookNameLabel
                } else {
                    bookInfoLabel.isHidden = false
                    topView = bookInfoLabel
                }
                tagLabel.snp.remakeConstraints { make in
                    make.top.equalTo(topView.snp.bottom).offset(ceil(2.sfit))
                    make.left.equalToSuperview()
                    make.height.equalTo(UIFont.font_label_04_400().slineHeight)
                    make.right.lessThanOrEqualToSuperview()
                }
                tagLabel.text = model.label
                tagLabel.lineBreakMode = .byCharWrapping
                tagLabel.isHidden = model.label.isEmpty ? true : false
                switch model.labelType {
                case .NONE:
                    tagLabel.isHidden = true
                case .EXCLUSIVE_INFO, .POPULARITY_INFO:
                    tagLabel.isHidden = false
                    tagLabel.textColor = .adapterColor("#008A07")
                case .SELL_WELL_INFO:
                    tagLabel.isHidden = false
                    tagLabel.textColor = .adapterColor("#E59A37")
                }
            }
        }
    }

    override func viewLayout() {
        bookTagLabel.isHidden = true
        tagLabel.cornerRadius = 4.sfit
        bookTagLabel.backgroundColor = .adapterColor("#D81616")
        contentView.addSubviews([bookShadowView, bookBgView, bookTagLabel, bookNameLabel, bookInfoLabel, tagLabel])

        bookBgView.addSubview(bookImageView)
        bookBgView.enableFindSimilarBooksGesture(self)

        bookShadowView.snp.makeConstraints { make in
            make.center.size.equalTo(bookImageView)
        }

        bookBgView.snp.remakeConstraints { make in
            make.top.left.right.equalToSuperview()
            make.height.equalTo(SIHomeBookCell.goodsHeight)
        }

        bookImageView.snp.remakeConstraints { make in
            make.edges.equalToSuperview()
        }

        bookTagLabel.snp.makeConstraints { make in
            make.left.top.equalTo(bookImageView)
            make.height.equalTo(UIFont.font_label_04_400().slineHeight)
        }

        bookNameLabel.snp.makeConstraints { make in
            make.top.equalTo(bookImageView.snp.bottom).offset(ceil(8.sfit))
            make.left.right.equalToSuperview()
            make.height.equalTo(UIFont.font_title_serif_04_600().lineHeight)
        }

        bookInfoLabel.snp.makeConstraints { make in
            make.top.equalTo(bookNameLabel.snp.bottom).offset(ceil(2.sfit))
            make.left.right.equalToSuperview()
            make.height.equalTo(UIFont.font_label_04_400().lineHeight)
        }

        tagLabel.snp.makeConstraints { make in
            make.top.equalTo(bookInfoLabel.snp.bottom).offset(ceil(2.sfit))
            make.left.equalToSuperview()
            make.height.equalTo(UIFont.font_label_04_400().slineHeight)
            make.right.lessThanOrEqualToSuperview()
        }
        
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

    class func cellSize() -> CGSize {
        // 三行文字显示高度
        let contentHeight = UIFont.font_title_serif_04_600().lineHeight + UIFont.font_label_04_400().lineHeight
        return CGSize(width: SIHomeBookCell.goodsWidth, height: SIHomeBookCell.goodsHeight + ceil(8.sfit) + ceil(2.sfit) + ceil(contentHeight))
    }

    // MARK: - Lazy

    private lazy var bookImageView = SIImageView(imageType: .book).then { view in
        view.clipsToBounds = true
    }

    private lazy var bookBgView = UIView().then { view in
        view.backgroundColor = .white
    }

    private lazy var bookShadowView = UIView().then { view in
        view.backgroundColor = .white
        view.layer.shadowColor = UIColor(red: 0, green: 0, blue: 0, alpha: 0.35).cgColor
        view.layer.shadowOpacity = 1
        view.layer.shadowRadius = 2.5
        view.layer.shadowOffset = CGSize(width: 3.sfit, height: 3.sfit)
    }

    private let bookTagLabel = SILabel.siContentVerticalLabel(.font_label_04_400(), textColor: .color_text_icon_white_1, text: "限时优惠")

    private let bookNameLabel = SILabel.siContentVerticalLabel(.font_title_serif_04_600(), textColor: .color_text_icon_black_1, text: "风来自你的方向")

    private let bookInfoLabel = SILabel.siContentVerticalLabel(.font_label_04_400(), textColor: .color_text_icon_black_4, text: "风来自你的方向")

    private lazy var tagLabel = PaddingLabel().then { label in
        label.text = ""
        label.textColor = .color_background_brand_primary_7
        label.font = .font_label_04_400()
        label.textInsets = UIEdgeInsets(horizontal: 0, vertical: 0)
    }
}

extension SIHomeBookCell: FindSimilarBooksProvider {
    
    var coverURL: URL? {
        if let model = model as? SIHomeBookModel {
            return .init(string: model.coverUrl.resizeImage(SIHomeBookCell.goodsWidth, 60, 1.5))
        }
        return nil
    }
    
    var name: String {
        if let model = model as? SIHomeBookModel {
            return model.productName
        }
        return ""
    }
    
    var spuCode: String {
        if let model = model as? SIHomeBookModel {
            return model.spuCode
        }
        return ""
    }
    
    var spuType: Int {
        if let model = model as? SIHomeBookModel {
            return model.spuType
        }
        return 0
    }
    
    var bookViews: [UIView] {
        [
            bookBgView, bookShadowView
        ]
    }
    
}
