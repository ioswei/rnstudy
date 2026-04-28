//
//  ApplierManagerListCell.swift
//  SISYPHE
//
//  Created by Link on 2021/9/7.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SiSYPHEUIKit
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QWidthScreen

class ApplierManagerListCell: BaseCell {
    
    /// 点击删除按钮
    public var deletedBlock: ((String) -> Void)?
    
    var applierModel: ApplierModel? {
        didSet {
            nameTitleLabel.text = applierModel?.name
            let desc = applierModel?.credentialsNo ?? ""
//            let desc = replaceMiddleWithAsterisk(applierModel?.credentialsNo ?? "")
            selectedCell(flag: applierModel?.selected ?? false)
            switch applierModel?.credentialsType {
            case .idcard:
                identityTitleLabel.text = "身份证: \(desc)"
                break
            case .hk_card:
                identityTitleLabel.text = "港澳居民往来内地通行证: \(desc)"
                break
            case .tw_card:
                identityTitleLabel.text = "台胞证: \(desc)"
                break
            case .passport:
                identityTitleLabel.text = "护照: \(desc)"
                break
            default:
                identityTitleLabel.text = "身份证: \(desc)"
            }
        }
    }

    func updateLayout(isFirst: Bool, isLast: Bool) {
        nameTitleLabel.snp.remakeConstraints { make in
            make.left.equalTo(contentView).offset(SpacingMacro.spacing_xl)
            make.top.equalTo(contentView).offset(isFirst ? SpacingMacro.spacing_s : 0)
            make.height.equalTo(nameTitleLabel.font.slineHeight)
        }
        identityTitleLabel.snp.remakeConstraints { make in
            make.left.equalTo(contentView).offset(SpacingMacro.spacing_xl)
            make.top.equalTo(nameTitleLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
            make.right.lessThanOrEqualToSuperview().offset(-56.sfit)
            make.height.equalTo(identityTitleLabel.font.slineHeight)
            if isLast && isFirst {
                make.bottom.equalTo(contentView).offset(-SpacingMacro.spacing_s)
            } else if isFirst && !isLast {
                make.bottom.equalTo(contentView).offset(-SpacingMacro.spacing_xl)
            } else if !isFirst && isLast {
                make.bottom.equalTo(contentView).offset(-SpacingMacro.spacing_s)
            } else if !isFirst && !isLast {
                make.bottom.equalTo(contentView).offset(-SpacingMacro.spacing_xl)
            }
        }
        layoutIfNeeded()
        var top = 0.0
        var bottom = 0.0
        var corners: UIRectCorner = .allCorners
        var radii = 4.0
        if isLast && isFirst {
            top = SpacingMacro.spacing_s
            bottom = SpacingMacro.spacing_s
        } else if isFirst && !isLast {
            top = SpacingMacro.spacing_s
            bottom = SpacingMacro.spacing_xl
            corners = [.topLeft, .topRight]
        } else if !isFirst && isLast {
            top = 0
            bottom = SpacingMacro.spacing_s
            corners = [.bottomLeft, .bottomRight]
        } else if !isFirst && !isLast {
            top = 0
            bottom = SpacingMacro.spacing_xl
            radii = 0
        }
        
        let height = nameTitleLabel.font.slineHeight + identityTitleLabel.font.slineHeight + SpacingMacro.spacing_xxs + top + bottom
        
        let maskPath = UIBezierPath(
            roundedRect: CGRect(x: 0, y: 0, width: QWidthScreen - SpacingMacro.spacing_s*2, height: height),
            byRoundingCorners: corners,
            cornerRadii: CGSize(width: radii, height: radii))

        let shape = CAShapeLayer()
        shape.path = maskPath.cgPath
        backContentView.layer.mask = shape
    }

    override func mounted() {
        backgroundColor = .clear
        selectionStyle = .none
        clipsToBounds = true
    }
   
    
    override func viewLayout() {
        contentView.addSubview(backContentView)
        backContentView.snp.makeConstraints { make in
            make.left.equalTo(contentView).offset(SpacingMacro.spacing_s)
            make.right.equalTo(contentView).offset(-SpacingMacro.spacing_s)
            make.top.bottom.equalToSuperview()
        }

        contentView.addSubview(nameTitleLabel)
        nameTitleLabel.snp.makeConstraints { make in
            make.left.equalTo(contentView).offset(SpacingMacro.spacing_xl)
            make.height.equalTo(nameTitleLabel.font.slineHeight)
            make.top.equalTo(contentView).offset(SpacingMacro.spacing_s)
        }

        contentView.addSubview(identityTitleLabel)
        identityTitleLabel.snp.makeConstraints { make in
            make.left.equalTo(contentView).offset(SpacingMacro.spacing_xl)
            make.top.equalTo(nameTitleLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
            make.right.lessThanOrEqualToSuperview().offset(-56.sfit)
            make.height.equalTo(identityTitleLabel.font.slineHeight)
            make.bottom.equalTo(contentView).offset(-13)
        }
        
        contentView.addSubview(selectImageView)
        selectImageView.snp.makeConstraints { make in
            make.right.equalTo(contentView).offset(-24.sfit)
            make.centerY.equalTo(contentView)
            make.width.height.equalTo(20)
        }

        contentView.addSubview(normalImageView)
        normalImageView.snp.makeConstraints { make in
            make.right.equalTo(contentView).offset(-24.sfit)
            make.centerY.equalTo(contentView)
            make.width.height.equalTo(20)
        }
        
        contentView.addSubview(deleteButton)
        deleteButton.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 32, height: 32).sfit)
            make.centerY.equalToSuperview()
            make.right.equalToSuperview().offset(-24.sfit)
        }
    }

    func replaceMiddleWithAsterisk(_ inputString: String) -> String {
        var result = inputString
        if inputString.count >= 3 {
            let firstIndex = inputString.index(after: inputString.startIndex)
            let lastIndex = inputString.index(before: inputString.endIndex)
            let middleRange = firstIndex ..< lastIndex
            let asteriskString = String(repeating: "*", count: inputString.distance(from: firstIndex, to: lastIndex))
            result.replaceSubrange(middleRange, with: asteriskString)
        }
        return result
    }

    /// 隐藏选中
    func selectedHidden(enable: Bool) {
        backContentView.backgroundColor = .white
        selectImageView.isHidden = true
        normalImageView.isHidden = true
        deleteButton.isHidden = false
    }

    func selectedCell(flag: Bool) {
        deleteButton.isHidden = true
        if flag == true {
            normalImageView.isHidden = true
            selectImageView.isHidden = false
        } else {
            normalImageView.isHidden = false
            selectImageView.isHidden = true
        }
    }

    /// 点击删除按钮
    @objc func touchDeleteButtonPressed() {
        deletedBlock?(applierModel?.applicantId ?? "")
    }

    //MARK: - lazy
    
    lazy var backContentView = UIView().then { view in
        view.backgroundColor = .white
    }

    lazy var nameTitleLabel = UILabel().then { label in
        label.qk.setProperty(font: .font_title_04_500(), title: "姓名", fontColor: .color_text_icon_black_1)
    }

    lazy var identityTitleLabel = UILabel().then { label in
        label.qk.setProperty(font: .font_label_02_400(), title: "身份证", fontColor: .color_text_icon_black_3)
        label.numberOfLines = 0
    }
    
    lazy var selectImageView = UIImageView().then { imageView in
        imageView.image = R.image.applyComfirm_header_question_sel()
    }

    lazy var normalImageView = UIImageView().then { imageView in
        imageView.image = R.image.applyComfirm_header_question_nor()
    }
    
    lazy var deleteButton: NoHighlightButton = {
        let button = NoHighlightButton(type: .custom)
        button.setImage(SIKitIcon(.trush_line).si.imageWithTintColor(color: .color_text_icon_black_4), for: .normal)
        button.addTarget(self, action: #selector(touchDeleteButtonPressed), for: .touchUpInside)
        return button
    }()

}
