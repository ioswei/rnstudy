//
//  CancellationChecklistItemCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/12/27.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SnapKit
import SwifterSwift
import Then

class CancellationChecklistItemCell: UITableViewCell {
    
    let container = UIView().then { view in
        view.backgroundColor = .white
    }
    
    let checkbox = UIImageView(image: R.image.cancellationDenied())
    let titleLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .black
        label.numberOfLines = 0
        label.text = "确认账号的身份、会员权益、订单、内容等信息将被删除"
    }
    let descriptionLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .x7A7A7A
        label.numberOfLines = 0
        label.text = "需手动确认该账户在西西弗内的身份以及会员权益、虚拟资产、订单记录、内容、关注关系等信息注销后将被删除"
    }
    let manualLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .xDFA450
        label.text = "了解详情并手动确认>"
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.backgroundColor = .clear
        self.selectionStyle = .none
        self.contentView.addSubview(self.container)
        self.container.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(16)
            make.trailing.equalToSuperview().offset(-16)
            make.top.bottom.equalToSuperview()
        }
        self.container.addSubviews([self.checkbox, self.titleLabel, self.descriptionLabel, self.manualLabel])
        self.checkbox.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(18)
            make.top.equalToSuperview().offset(12)
            make.width.height.equalTo(18)
        }
        self.titleLabel.snp.makeConstraints { make in
            make.left.equalTo(self.checkbox.snp.right).offset(8)
            make.top.equalTo(self.checkbox).offset(-2)
            make.trailing.equalToSuperview().offset(-18)
        }
        self.descriptionLabel.snp.makeConstraints { make in
            make.left.right.equalTo(self.titleLabel)
            make.top.equalTo(self.titleLabel.snp.bottom).offset(2)
            make.bottom.equalToSuperview().offset(-4)
        }
        self.manualLabel.snp.makeConstraints { make in
            make.left.equalTo(self.descriptionLabel)
            make.top.equalTo(self.descriptionLabel.snp.bottom).offset(4)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func config(title: String, description: String, passed: Bool, enableManualConfirm: Bool) {
        let titleStyle = NSMutableParagraphStyle()
        titleStyle.minimumLineHeight = 22
        let attributedTitle = NSAttributedString(string: title, attributes: [.paragraphStyle: titleStyle])
        self.titleLabel.attributedText = attributedTitle
        let descriptionStyle = NSMutableParagraphStyle()
        descriptionStyle.minimumLineHeight = 20
        let attributedDescription = NSAttributedString(string: description, attributes: [.paragraphStyle: descriptionStyle])
        self.descriptionLabel.attributedText = attributedDescription
        self.manualLabel.isHidden = !enableManualConfirm
        self.descriptionLabel.snp.updateConstraints { make in
            make.bottom.equalToSuperview().offset(enableManualConfirm ? -32 : -4)
        }
        self.checkbox.image = passed ? R.image.cancellationAccepted() : R.image.cancellationDenied()
    }
}
