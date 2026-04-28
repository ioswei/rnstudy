//
//  IntegralOrderDetailNoteCell.swift
//  SISYPHE
//
//  Created by blank on 2024/7/29.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import SiSYPHEUIKit
import UIKit

class IntegralOrderDetailNoteCell: UITableViewCell {
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        viewLayout()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    var model: MyOrderModel = MyOrderModel() {
        didSet {
            desLabel.text = model.orderMainInfoDTO.memo
            updateLayout()
        }
    }

    func updateLayout() {
        let textStr = desLabel.text ?? ""
        let width = textStr.si.widthForComment(font: .font_body_02_400(), height: UIFont.font_body_02_400().slineHeight)
        let titleWidth = 56.0 // 方案1： "备注".si.widthForComment(font: .xRegular(14), height: 14) //方案2：  56
        if width > QWidthScreen - 32 - SpacingMacro.spacing_m - titleWidth {
            desLabel.si.lineHeight(UIFont.font_body_02_400().slineHeight, .justified, lineBreakMode: .byTruncatingTail)
            titleLabel.snp.remakeConstraints { make in
                make.top.left.equalTo(SpacingMacro.spacing_m)
                make.width.equalTo(titleWidth)
                make.right.equalTo(-SpacingMacro.spacing_m)
            }
            desLabel.snp.remakeConstraints { make in
                make.left.right.equalTo(self.titleLabel)
                make.top.equalTo(self.titleLabel.snp.bottom).offset(4)
                make.bottom.equalTo(-SpacingMacro.spacing_m)
            }
        } else {
            titleLabel.snp.remakeConstraints { make in
                make.top.left.equalTo(SpacingMacro.spacing_m)
                make.width.equalTo(titleWidth)
                make.bottom.equalTo(-SpacingMacro.spacing_m)
            }
            desLabel.snp.remakeConstraints { make in
                make.right.equalTo(-SpacingMacro.spacing_m)
                make.left.equalTo(self.titleLabel.snp.right).offset(SpacingMacro.spacing_m)
                make.centerY.equalTo(self.titleLabel)
            }
        }
    }

    // MARK: - viewLayout

    func viewLayout() {
        selectionStyle = .none
        addSubview(titleLabel)
        addSubview(desLabel)
        addSubview(lineView)
        lineView.snp.makeConstraints { make in
            make.right.equalTo(-SpacingMacro.spacing_m)
            make.left.equalTo(SpacingMacro.spacing_m)
            make.height.equalTo(0.5)
            make.top.equalToSuperview()
        }
        titleLabel.snp.makeConstraints { make in
            make.top.left.equalTo(SpacingMacro.spacing_m)
            make.bottom.equalTo(-SpacingMacro.spacing_m)
        }
        desLabel.snp.makeConstraints { make in
            make.right.equalTo(-SpacingMacro.spacing_m)
            make.left.equalTo(self.titleLabel.snp.right).offset(SpacingMacro.spacing_m)
            make.centerY.equalTo(self.titleLabel)
        }
    }

    lazy var lineView: UIView = {
        let view = UIView()
        view.backgroundColor = .xF0F0F0
        return view
    }()

    lazy var titleLabel: UILabel = {
        let view = UILabel()
        view.font = .font_body_02_400()
        view.textColor = .color_text_icon_black_1
        view.textAlignment = .left
        view.numberOfLines = 0
        view.text = "备注"
        return view
    }()

    lazy var desLabel: UILabel = {
        let view = UILabel()
        view.font = .font_body_02_400()
        view.textColor = .color_text_icon_black_1
        view.numberOfLines = 0
        view.textAlignment = .right
        return view
    }()
}
