//
//  SIHomeKeyNewBooksModuleView.swift
//  SISYPHE
//
//  Created by blank on 2024/4/28.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//


import class SiSYPHEBase.SISLabel
import SiSYPHEUIKit
import UIKit

class SIHomeKeyNewBooksModuleView: UIView {
    // 商品图片大小
    static let goodsSize: CGSize = CGSize(width: ceil(120.sfit), height: SIImageType.book.getHeight(ceil(120.sfit)))
    /// 推荐文本高度 2行
    static let recommendViewHeight: CGFloat = UIFont.font_body_03_400().lineHeight * 2
    /// 高度，只显示两行
    static let height: CGFloat = SpacingMacro.spacing_s * 3 + SIHomeKeyNewBooksModuleView.goodsSize.height + SIHomeKeyNewBooksModuleView.recommendViewHeight + 8 * 2

    var model: SIHomeSelectedBooksInfoModel = SIHomeSelectedBooksInfoModel() {
        didSet {
            if oldValue == model {
                return
            }
            self.superview?.layoutIfNeeded()
            layoutIfNeeded()
            self.backgroundColor = UIColor.adapterColor(model.themeColor)
            goodsImageView.si.loadBookImagePath(path: model.coverUrl.resizeImage(SIHomeKeyNewBooksModuleView.goodsSize.width, 60, 1.5))
            goodsNameLabel.text = model.bookName
            pressLabel.text = model.publishing
            let textColor: UIColor = model.textColor == 1 ? .color_text_icon_white_1 : .color_text_icon_black_3
            goodsNameLabel.textColor = model.textColor == 1 ? .color_text_icon_white_1 : .color_text_icon_black_1
            authorLabel.textColor = textColor
            pressLabel.textColor = textColor
            let color = model.textColor == 1 ? UIColor.color_line_white_2 : UIColor.color_text_icon_black_3
            let attributedString = model.authorName.si.stringToAttribute(UIFont.font_body_03_400())
            let rang = attributedString.string.nsString.range(of: "|")
            attributedString.addAttribute(.foregroundColor, value: color, range: rang)
            attributedString.addAttribute(.font, value: UIFont.font_body_03_400(), range: rang)
            authorLabel.attributedText = attributedString
            recommendLabel.text = model.recommendContent
            timeLabel.isHidden = model.pressDate.isEmpty
            timeLabel.text = "预计上市时间：\(model.pressDate)"
            timeLabel.textColor = textColor
            roladItmesView()
        }
    }

    private func roladItmesView() {
        var arr: [Any] = []
        if !model.publishCompany.isEmpty {
            arr.append(model.publishCompany)
        }
        arr.append(contentsOf: model.categoryFlagList)
        itmesView.reoladData(with: arr)
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        layoutUI()
    }

    func layoutUI() {
        si.viewRadius(4)
        backgroundColor = .adapterColor("#494C4E")
        addSubviews([goodsShadowView, goodsImageView, goodsNameLabel, authorLabel, pressLabel, timeLabel, itmesView, recommendView])
        recommendView.addSubviews([recommendLabel])

        goodsShadowView.snp.makeConstraints { make in
            make.center.size.equalTo(goodsImageView)
        }

        goodsImageView.snp.makeConstraints { make in
            make.size.equalTo(SIHomeKeyNewBooksModuleView.goodsSize)
            make.top.left.equalTo(SpacingMacro.spacing_s)
        }
        goodsImageView.enableFindSimilarBooksGesture(self)

        goodsNameLabel.snp.makeConstraints { make in
            make.left.equalTo(goodsImageView.snp.right).offset(SpacingMacro.spacing_s)
            make.top.equalTo(goodsImageView)
            make.right.equalTo(-SpacingMacro.spacing_s)
        }

        authorLabel.snp.makeConstraints { make in
            make.left.equalTo(goodsImageView.snp.right).offset(SpacingMacro.spacing_s)
            make.top.equalTo(goodsNameLabel.snp.bottom).offset(SpacingMacro.spacing_xs)
            make.right.equalTo(-SpacingMacro.spacing_s)
        }

        pressLabel.snp.makeConstraints { make in
            make.left.equalTo(goodsImageView.snp.right).offset(SpacingMacro.spacing_s)
            make.top.equalTo(authorLabel.snp.bottom).offset(SpacingMacro.spacing_xxxs)
            make.right.equalTo(-SpacingMacro.spacing_s)
        }
        
        itmesView.snp.makeConstraints { make in
            make.left.equalTo(goodsImageView.snp.right).offset(SpacingMacro.spacing_s)
            make.right.equalTo(-SpacingMacro.spacing_s)
            make.top.equalTo(pressLabel.snp.bottom).offset(SpacingMacro.spacing_xs)
        }

        timeLabel.isHidden = true
        
        timeLabel.snp.remakeConstraints { make in
            make.left.equalTo(pressLabel.snp.left)
            make.top.equalTo(itmesView.snp.bottom).offset(SpacingMacro.spacing_xs)
        }
        
        recommendView.snp.makeConstraints { make in
            make.left.equalTo(goodsImageView.snp.left)
            make.right.equalTo(-SpacingMacro.spacing_s)
            make.bottom.equalTo(-SpacingMacro.spacing_s)
            make.top.equalTo(goodsImageView.snp.bottom).offset(SpacingMacro.spacing_s)
        }

        recommendLabel.snp.makeConstraints { make in
            make.top.equalTo(8)
            make.left.equalToSuperview().offset(8)
            make.right.equalToSuperview().offset(-8)
        }
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func updateItmesViewShowSize(isShowTime: Bool, width: CGFloat, infoModel: SIHomeSelectedBooksInfoModel) {
        let showWidth = width - SIHomeKeyNewBooksModuleView.goodsSize.width - SpacingMacro.spacing_s*3
        var showHeight = SIHomeKeyNewBooksModuleView.goodsSize.height
        if isShowTime && !infoModel.pressDate.isEmpty {
            showHeight = showHeight - UIFont.font_body_03_400().lineHeight - SpacingMacro.spacing_xs
        }
        let nameLines = min(stringToAttribute(.font_title_serif_02_600(), infoModel.bookName).si.calculateLines(showWidth), 2)
        let nameHeight = CGFloat(nameLines)*UIFont.font_title_serif_02_600().lineHeight
        let publishingHeight = UIFont.font_body_03_400().lineHeight
        let authorNameHeight = UIFont.font_body_03_400().lineHeight
        itmesView.showWidth = width - SIHomeKeyNewBooksModuleView.goodsSize.width - SpacingMacro.spacing_s*3
        itmesView.showHeight = showHeight - SpacingMacro.spacing_xs - SpacingMacro.spacing_xxxs - SpacingMacro.spacing_xs - nameHeight - publishingHeight - authorNameHeight
        model = infoModel
        if isShowTime && model.pressDate.isEmpty == false {
            timeLabel.isHidden = false
        } else {
            timeLabel.isHidden = true
        }
    }
    
    func stringToAttribute(_ font: UIFont, _ string : String) -> NSMutableAttributedString {
        let paragraphStyle = NSMutableParagraphStyle()
        return NSMutableAttributedString(string: string, attributes: [NSAttributedString.Key.paragraphStyle: paragraphStyle])
    }
    
    private lazy var goodsShadowView = UIView().then { view in
        view.backgroundColor = .white
        view.layer.shadowColor = UIColor(red: 0, green: 0, blue: 0, alpha: 0.35).cgColor
        view.layer.shadowOpacity = 1
        view.layer.shadowRadius = 2.5
        view.layer.shadowOffset = CGSize(width: 3.sfit, height: 3.sfit)
    }

    private lazy var goodsImageView = UIImageView().then { _ in
    }

    private lazy var goodsNameLabel: SISLabel = {
        let label = SISLabel.sisLabel(.font_title_serif_02_600(), textColor: .color_text_icon_white_1, text: "涉过愤怒的")
        label.numberOfLines = 2
        return label
    }()

    private lazy var authorLabel: SISLabel = {
        let label = SISLabel.sisLabel(.font_body_03_400(), textColor: .color_text_icon_white_1, text: "涉过愤怒的")
        return label
    }()

    private lazy var pressLabel: SISLabel = {
        let label = SISLabel.sisLabel(.font_body_03_400(), textColor: .color_text_icon_white_1 , text: "涉过愤怒的")
        return label
    }()

    private lazy var recommendLabel: SISLabel = {
        let label = SISLabel.sisLabel(.font_body_03_400(), textColor: .color_text_icon_black_2, text: "《海上钢琴师》作者巴里科的经典作品，关于书和人如何在时间中以几乎难以察觉的方式改变、打动。")
        label.numberOfLines = 2
        return label
    }()
    
    private lazy var timeLabel: SISLabel = {
        let label = SISLabel.sisLabel(.font_body_03_400(), textColor: .color_text_icon_white_1, text: "预计上市时间:")
        return label
    }()

    private lazy var recommendView: UIView = {
        let view = UIView()
        view.backgroundColor = .white.withAlphaComponent(0.7)
        view.si.viewRadius(4)
        return view
    }()

    private lazy var itmesView: SIHomeNewBookItmesView = {
        let view = SIHomeNewBookItmesView(frame: .zero)
        return view
    }()
}


extension SIHomeKeyNewBooksModuleView: FindSimilarBooksProvider {
    var coverURL: URL? {
        .init(string: model.coverUrl.resizeImage(SIHomeKeyNewBooksModuleView.goodsSize.width, 60, 1.5))
    }
    
    var name: String {
        model.bookName
    }
    
    var spuCode: String {
        model.spuCode
    }
    
    var spuType: Int {
        model.spuType
    }
    
    var bookViews: [UIView] {
        [goodsShadowView]
    }
}
