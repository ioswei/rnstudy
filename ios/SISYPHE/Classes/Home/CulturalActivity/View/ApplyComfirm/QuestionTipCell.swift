//
//  QuestionTipCell.swift
//  SISYPHE
//
//  Created by awl on 2023/8/30.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import struct SiSYPHEUIKit.SpacingMacro
import UIKit

class QuestionTipCell: UITableViewCell {
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        viewLayout()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func viewLayout() {
        backgroundColor = .color_background_gray_1
        contentView.clipsToBounds = true
        contentView.addSubview(cellTopBackView)
        contentView.addSubview(questionTitleLabel)
        // 填写问卷
        questionTitleLabel.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_s)
            make.top.equalTo(SpacingMacro.spacing_xl)
            make.bottom.equalTo(-SpacingMacro.spacing_xs)
        }

        cellTopBackView.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_s)
            make.left.equalTo(-SpacingMacro.spacing_s)
            make.height.equalTo(5)
            make.bottom.equalToSuperview()
        }
    }

    lazy var questionTitleLabel = UILabel().then { label in
        label.font = .xMedium(18)
        label.textColor = .color_text_icon_black_1
        label.text = "问题征集"
    }

    /// cell顶部背景View
    lazy var cellTopBackView = UIView().then { view in
        view.frame = CGRect(x: 16, y: 450, width: QWidthScreen - 32, height: 5)
        view.backgroundColor = .white
        view.si.roundCorners([.topLeft, .topRight], radius: 5)
    }
}
