//
//  IntegralAfterOrderStateCell.swift
//  SISYPHE
//
//  Created by blank on 2024/7/29.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

import let SiSYPHEBase.QWidthScreen
import SiSYPHEUIKit

class IntegralAfterOrderStateCell: UITableViewCell {
    var model: IntegralAfterOrderModel = IntegralAfterOrderModel() {
        didSet {
            titleLabel.text = "售后状态：\(model.orderStatusMark)"
        }
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        viewLayout()
    }

    required init?(coder: NSCoder) {
        super.init(coder: coder)
        viewLayout()
    }

    private func viewLayout() {
        selectionStyle = .none
        contentView.addSubview(containerView)
        contentView.backgroundColor = .color_line_gray_2
        containerView.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_s)
            make.right.equalTo(-SpacingMacro.spacing_s)
            make.top.bottom.equalToSuperview()
        }

        containerView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { maker in
            maker.left.equalTo(SpacingMacro.spacing_s)
            maker.top.equalTo(0)
            maker.bottom.equalTo(0)
            maker.height.equalTo(36.sfit)
        }

        contentView.addSubview(separatorLine)
        separatorLine.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_s * 2)
            make.right.equalTo(-SpacingMacro.spacing_s * 2)
            make.height.equalTo(0.5)
            make.bottom.equalToSuperview()
        }

        containerView.frame = CGRect(x: SpacingMacro.spacing_s, y: 0, width: QWidthScreen - SpacingMacro.spacing_s * 2, height: ceil(36.sfit))
        containerView.si.roundCorners([.topLeft, .topRight], radius: 4.sfit)
    }

    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }

    override func setSelected(_ selected: Bool, animated: Bool) {
        super.setSelected(selected, animated: animated)

        // Configure the view for the selected state
    }

    private lazy var titleLabel = UILabel().then { label in
        label.textColor = .color_text_icon_black_2
        label.font = .font_label_03_400()
    }

    private lazy var separatorLine = UIView().then { view in
        view.backgroundColor = .color_line_gray_2
    }

    private lazy var containerView = UIView().then { view in
        view.backgroundColor = .white
        view.si.roundCorners([.topLeft, .topRight], radius: 4.sfit)
    }
}
