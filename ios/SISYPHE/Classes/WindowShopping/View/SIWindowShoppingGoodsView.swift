//
//  SIWindowShoppingGoodsView.swift
//  SISYPHE
//
//  Created by yh on 2025/4/3.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import SiSYPHEUIKit
import UIKit

class SIWindowShoppingGoodsView: UIView {

    /// 重磅推荐
    var model: SIWSRecommendModel? {
        didSet {
            guard let model = model else {
                titleLabel.isHidden = false
                bookImageView.isHidden = true
                nameLabel.isHidden = true
                desLabel.isHidden = true
                rankLabel.isHidden = true
                gradientLayer.colors = [
                  UIColor(red: 0.995, green: 0.911, blue: 0.845, alpha: 1).cgColor,
                  UIColor(red: 0.999, green: 0.978, blue: 0.961, alpha: 1).cgColor
                ]
                backgroundColor = .clear
                return
            }
            titleLabel.isHidden = false
            bookImageView.isHidden = false
            nameLabel.isHidden = false
            desLabel.isHidden = false
            rankLabel.isHidden = false
            bookImageView.si.setColorAbsorption(model.appImageUrl, model.spuType)
            nameLabel.text = model.title
            desLabel.text = model.author
            backgroundColor = .clear
            if model.author.isEmpty {
                rankLabel.snp.remakeConstraints { make in
                    make.top.equalTo(nameLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
                    make.left.equalTo(nameLabel.snp.left)
                    make.right.equalToSuperview().offset(-SpacingMacro.spacing_xs)
                    make.bottom.lessThanOrEqualTo(-SpacingMacro.spacing_xs)
                }
            } else {
                rankLabel.snp.remakeConstraints { make in
                    make.top.equalTo(desLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
                    make.left.equalTo(nameLabel.snp.left)
                    make.right.equalToSuperview().offset(-SpacingMacro.spacing_xs)
                    make.bottom.lessThanOrEqualTo(-SpacingMacro.spacing_xs)
                }
            }
            rankLabel.text = model.label
            gradientLayer.colors = [
              UIColor(red: 0.995, green: 0.911, blue: 0.845, alpha: 1).cgColor,
              UIColor(red: 0.999, green: 0.978, blue: 0.961, alpha: 1).cgColor
            ]
        }
    }
    
    private lazy var titleLabel: SILabel = {
        let label = SILabel()
        label.font = .font_title_03_500()
        label.textColor = .color_text_icon_black_1
        label.text = "重磅推荐"
        label.numberOfLines = 1
        label.isHidden = true
        return label
    }()
    
    private lazy var bookImageView = SIImageView(imageType: .book).then { view in
        view.clipsToBounds = true
        view.contentMode = .scaleAspectFill
        view.isHidden = true
//        view.si.boderColor(.color_line_gray_2, boderWidth: 1)
    }
    
    private lazy var nameLabel: SILabel = {
        let label = SILabel()
        label.font = .font_title_serif_05_600()
        label.numberOfLines = 2
        label.textColor = .color_text_icon_black_1
        label.isHidden = true
        return label
    }()
    
    private lazy var desLabel: SILabel = {
        let label = SILabel()
        label.font = .font_label_05_400()
        label.numberOfLines = 1
        label.textColor = .color_text_icon_black_3
        label.isHidden = true
        return label
    }()
    
    private lazy var rankLabel: SILabel = {
        let label = SILabel()
        label.font = .font_body_04_400()
        label.numberOfLines = 0
        label.textColor = .color_text_icon_brand_secondary
        label.isHidden = true
        return label
    }()
    
    private lazy var gradientLayer: CAGradientLayer = {
        let layer = CAGradientLayer()
        layer.locations = [0, 1]
        layer.startPoint = CGPoint(x: 0, y: 0)
        layer.endPoint = CGPoint(x: 1, y: 1)
        layer.frame = CGRect(x: 0, y: 0, width: SIWindowShoppingGoodsView.size().width, height: SIWindowShoppingGoodsView.size().height)
        return layer
    }()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        cornerRadius = .radius_m
        backgroundColor = UIColor(red: 1, green: 1, blue: 1, alpha: 0.56)
        self.frame = CGRect(x: 0, y: 0, width: SIWindowShoppingGoodsView.size().width, height: SIWindowShoppingGoodsView.size().height)
        self.layer.addSublayer(gradientLayer)
        
        addSubviews([titleLabel,
                     bookImageView,
                     nameLabel,
                     desLabel,
                     rankLabel])
        titleLabel.snp.makeConstraints { make in
            make.height.equalTo(UIFont.font_title_03_500().slineHeight)
            make.top.equalTo(SpacingMacro.spacing_xs)
            make.left.equalTo(SpacingMacro.spacing_s)
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_xs)
        }
        bookImageView.snp.makeConstraints { make in
            make.top.equalTo(titleLabel.snp.bottom).offset(6.sfit)
            make.left.equalTo(SpacingMacro.spacing_s)
            make.width.equalTo(80.sfit)
            make.height.equalTo(SIImageType.book.getHeight(80.sfit))
        }
        nameLabel.snp.makeConstraints { make in
            make.top.equalTo(bookImageView.snp.top)
            make.left.equalTo(bookImageView.snp.right).offset(SpacingMacro.spacing_xs)
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_xs)
        }
        desLabel.snp.makeConstraints { make in
            make.top.equalTo(nameLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
            make.left.equalTo(nameLabel.snp.left)
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_xs)
        }
        rankLabel.snp.makeConstraints { make in
            make.top.equalTo(desLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
            make.left.equalTo(nameLabel.snp.left)
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_xs)
            make.bottom.lessThanOrEqualTo(-SpacingMacro.spacing_xs)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    class func size() ->CGSize {
        return CGSize(width: (QWidthScreen - SpacingMacro.spacing_m*2 - SpacingMacro.spacing_s) / 2.0, height: 173.sfit)
    }
}
