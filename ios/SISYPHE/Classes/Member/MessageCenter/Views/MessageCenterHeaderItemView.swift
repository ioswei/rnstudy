//
//  MessageCenterHeaderItemView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/12/22.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEUIKit
import UIKit
class MessageCenterHeaderItemView: UIButton {
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    let iconImageView = UIImageView().then { imageView in
        imageView.contentMode = .scaleAspectFill
    }

    let nameLabel = UILabel().then {
        $0.textAlignment = .center
        $0.font = .font_label_02_400()
        $0.textColor = .color_text_icon_black_1
    }

    let countLabel = UILabel().then { label in
        label.font = .font_label_04_400()
        label.textColor = .color_text_icon_white_1
        label.cornerRadius = 18.sfit / 2.0
        label.backgroundColor = .color_background_brand_tertiary_6
        label.layer.borderWidth = 1
        label.layer.borderColor = UIColor.color_line_white.cgColor
        label.textAlignment = .center
        label.isHidden = true
    }

    func viewLayout() {
        backgroundColor = .clear
        addSubview(iconImageView)
        iconImageView.snp.makeConstraints { maker in
            maker.width.height.equalTo(48.sfit)
            maker.top.equalToSuperview().offset(SpacingMacro.spacing_m)
            maker.centerX.equalToSuperview()
        }

        addSubview(nameLabel)
        nameLabel.snp.makeConstraints { maker in
            maker.top.equalTo(self.iconImageView.snp.bottom).offset(SpacingMacro.spacing_xs)
            maker.leading.trailing.equalToSuperview()
            maker.height.equalTo(UIFont.font_label_02_400().slineHeight)
            maker.bottom.equalToSuperview().offset(-SpacingMacro.spacing_m)
        }

        addSubview(countLabel)
        countLabel.snp.makeConstraints { maker in
            maker.centerY.equalTo(self.iconImageView.snp.top)
            maker.left.equalTo(self.iconImageView.snp.right).offset(-18.sfit).priority(.high)
            maker.trailing.lessThanOrEqualToSuperview().offset(-4)
            maker.width.height.equalTo(18.sfit)
        }
    }

    /// item类型
    var messageCenterHeaderType: MessageCenterHeaderType = .unknown {
        didSet {
            tag = messageCenterHeaderType.rawValue
            switch messageCenterHeaderType {
            case .notification:
                iconImageView.image = R.image.messageCenter_notification()
                nameLabel.text = "通知"

            case .orderInfo:
                iconImageView.image = R.image.messageCenter_order()
                nameLabel.text = "订单消息"

            case .comment:
                iconImageView.image = R.image.messageCenter_comment()
                nameLabel.text = "评论与赞"

            default:
                break
            }
        }
    }

    func setCount(_ count: Int) {
        if count > 0 {
            countLabel.isHidden = false
            let countString = count > 99 ? "99+" : count.string
            countLabel.text = countString
            let labelWidth = countString.si.widthForComment(font: .font_label_04_400())
            countLabel.snp.updateConstraints { maker in
                maker.width.equalTo(max(18.sfit, labelWidth + 8))
            }
        } else {
            countLabel.isHidden = true
        }
    }

    class func getHeight() -> CGFloat {
        return 48.sfit + SpacingMacro.spacing_xs + UIFont.font_label_04_400().slineHeight + SpacingMacro.spacing_m * 2
    }
}
