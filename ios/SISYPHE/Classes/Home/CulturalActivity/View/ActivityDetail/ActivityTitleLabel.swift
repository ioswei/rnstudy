//
//  ActivityTitleLabel.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/11/1.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import typealias SiSYPHEBase.Function
import enum SiSYPHEBase.VerticalAlignment

import RxCocoa
import UIKit

import SiSYPHEUIKit
import SnapKit
import SwifterSwift
import Then

class ActivityTitleLabel: UIView {
    /// 标题字体
    var titleFont: UIFont = UIFont.xRegular(14)
    /// 标题行高
    var titleLineHeight: CGFloat = 24.0

//    var cityOffsetY: CGFloat = 5.5
    /// 城市位置  值越小，位置越靠下， 越大，位置越靠上
    var cityCenterRatio: CGFloat = 0

    var selectCityBlock: Function?
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }

    override func layoutSubviews() {
        super.layoutSubviews()
        displayTitle()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func viewLayout() {
        backgroundColor = .clear
        addSubview(activeityTitleLabel)
        addSubview(cityNameButton)
        activeityTitleLabel.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
    }

    var cityName: String? {
        didSet {
            if let cityName = cityName, cityName.count > 0 {
                var tempCityName = cityName
                if cityName.count > 4 {
                    tempCityName = cityName.prefix(3) + "..."
                }
                cityNameLabel.text = tempCityName
                displayTitle()
            }
        }
    }

    var activeityTitle: String? {
        didSet {
            displayTitle()
        }
    }

    var activeityTitleLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .black
        label.numberOfLines = 2
//        label.si.lineHeight(24)
        label.lineBreakMode = .byCharWrapping
    }

    let cityIcon = UIImageView(image: .kitIcon(.local_line).kf.resize(to: .init(width: 16.sfit, height: 16.sfit)).withRenderingMode(.alwaysTemplate))

    lazy var cityNameLabel = UILabel().then { label in
        label.font = .font_label_03_400()
        label.textColor = .white
        label.textAlignment = .left
        label.numberOfLines = 1
    }

    lazy var cityNameButton = UIButton().then { button in
        button.titleLabel?.font = .xRegular(12)
        button.contentVerticalAlignment = .center
        button.contentHorizontalAlignment = .center
        button.layer.borderColor = UIColor(hex: 0x004F23)!.cgColor
        button.layer.borderWidth = 1
        button.si.viewRadius(4)

        button.addSubview(cityIcon)
        button.addSubview(cityNameLabel)

        cityIcon.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_xxs)
            make.centerY.equalToSuperview()
            make.size.equalTo(16.sfit)
        }

        cityNameLabel.snp.makeConstraints { make in
            make.left.equalTo(cityIcon.snp.right).offset(4)
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_xs)
            make.height.equalTo(18)
            make.centerY.equalToSuperview()
        }

        button.addTarget(self, action: #selector(selectCity), for: .touchUpInside)
    }

    /// 设置城市的颜色
    func setupCityThemeColor(color: UIColor) {
        cityNameButton.layer.borderColor = color.cgColor
        cityIcon.tintColor = color
        cityNameLabel.textColor = color
    }

    /// 设置城市主题
    func setupCityThemeActivityDetail() {
        cityNameButton.layer.borderWidth = 0
        cityNameButton.backgroundColor = .x046626
        cityIcon.tintColor = .white
        cityNameLabel.textColor = .white
    }

    /// iOS13系统会有细微差距
    func displayTitle() {
        activeityTitleLabel.font = titleFont
        let cityName = self.cityNameLabel.text ?? ""
        let cityNameAttributes = [
            NSAttributedString.Key.font: UIFont.xMedium(11.fit),
            NSAttributedString.Key.foregroundColor: UIColor(hex: 0x004F23)!,
            NSAttributedString.Key.kern: 1.2.fit] as [NSAttributedString.Key: Any]
//         let cityNameAttrStr = NSMutableAttributedString.init(string: cityName, attributes: cityNameAttributes)
//         self.cityNameLabel.attributedText = cityNameAttrStr

        if let activeityTitle = activeityTitle {
            let cityNameWidth = cityName.boundingRect(with: CGSize(width: CGFloat(MAXFLOAT), height: 21.fit), options: .usesLineFragmentOrigin, attributes: cityNameAttributes, context: nil).width
            let cityNameMaxWidth = max(36 + cityNameWidth, 60)
            let paraStyle01 = NSMutableParagraphStyle()
            paraStyle01.alignment = .left
            paraStyle01.headIndent = 0.0
            let lineMargin = (titleLineHeight - self.activeityTitleLabel.font.lineHeight)
            paraStyle01.lineSpacing = lineMargin
            paraStyle01.firstLineHeadIndent = cityNameMaxWidth + 8 // iOS13记一下系统计算宽度会不参与计算
            paraStyle01.tailIndent = 0.0
            let attrText = NSAttributedString(string: activeityTitle,
                                              attributes: [.paragraphStyle: paraStyle01,
                                                           .font: titleFont,
                                                           .foregroundColor: UIColor.black])
            self.activeityTitleLabel.attributedText = attrText
            self.activeityTitleLabel.lineBreakMode = .byTruncatingTail
            if self.bounds.width > 0 {
                let activityTitleSizeWidth = attrText.boundingRect(with: CGSize(width: CGFloat.greatestFiniteMagnitude, height: 500),
                                                                   options: [.usesLineFragmentOrigin, .usesFontLeading],
                                                                   context: nil).width
                self.cityNameButton.snp.remakeConstraints { make in
                    make.left.top.equalToSuperview()
                    make.width.equalTo(cityNameMaxWidth)
                    make.height.equalTo(21.fit)
                }
//                if activityTitleSizeWidth + 5 + cityNameMaxWidth > self.bounds.width && activeityTitleLabel.numberOfLines != 1 {
//                    self.cityNameButton.snp.remakeConstraints { make in
//                        make.left.equalToSuperview()
//                        make.width.equalTo(cityNameMaxWidth)
//                        make.height.equalTo(21.fit)
//                        make.centerY.equalToSuperview().multipliedBy(0.5).offset(-lineMargin * cityCenterRatio)
//                    }
//                } else {
//                    self.cityNameButton.snp.remakeConstraints { make in
//                        make.left.equalToSuperview()
//                        make.width.equalTo(cityNameMaxWidth)
//                        make.height.equalTo(21.fit)
//                        make.centerY.equalToSuperview()
//                    }
//                }
            }
        }
    }

    @objc func selectCity() {
        selectCityBlock?()
    }
}
