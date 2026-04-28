//
//  SIMessageCenterCell.swift
//  SISYPHE
//
//  Created by blank on 2024/9/24.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEUIKit
import SnapKit
import SwifterSwift
import Then
import UIKit

class SIMessageCenterCell: UITableViewCell {
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        backgroundColor = .xFAFAFA
        selectionStyle = .none
        contentView.addSubview(backView)
        backView.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.trailing.bottom.equalToSuperview().offset(-SpacingMacro.spacing_s)
            make.top.equalToSuperview()
        }
        backView.addSubviews([
            redView, dateLabel, coverImageView,
            titleLabel, contentLabel, lineView, detailLabel, detailImageView,
        ])

        dateLabel.snp.makeConstraints { make in
            make.left.top.equalTo(SpacingMacro.spacing_s)
        }

        redView.snp.makeConstraints { make in
            make.width.height.equalTo(8.sfit)
            make.centerY.equalTo(self.dateLabel)
            make.right.equalTo(-SpacingMacro.spacing_s)
        }

        coverImageView.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.trailing.equalToSuperview().offset(-SpacingMacro.spacing_s)
            make.top.equalTo(self.dateLabel.snp.bottom).offset(SpacingMacro.spacing_xs)
            make.height.equalTo(coverImageView.snp.width).multipliedBy(127.0 / 311.0)
        }

        titleLabel.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.trailing.equalToSuperview().offset(-SpacingMacro.spacing_s)
            make.top.equalTo(self.coverImageView.snp.bottom).offset(SpacingMacro.spacing_xs)
        }

        contentLabel.snp.makeConstraints { make in
            make.left.right.equalTo(self.titleLabel)
            make.top.equalTo(self.titleLabel.snp.bottom).offset(SpacingMacro.spacing_xs)
            make.bottom.equalToSuperview().offset(-(SpacingMacro.spacing_xs * 2 + SpacingMacro.spacing_s + UIFont.font_label_02_400().slineHeight + 0.5)).priority(.high)
        }

        lineView.snp.makeConstraints { make in
            make.left.right.equalTo(self.contentLabel)
            make.top.equalTo(self.contentLabel.snp.bottom).offset(SpacingMacro.spacing_xs)
            make.height.equalTo(0.5)
        }

        detailLabel.snp.makeConstraints { make in
            make.height.equalTo(UIFont.font_label_02_400().slineHeight)
            make.left.equalTo(self.titleLabel)
            make.top.equalTo(self.lineView.snp.bottom).offset(SpacingMacro.spacing_xs)
        }

        detailImageView.snp.makeConstraints { make in
            make.right.equalTo(self.titleLabel)
            make.size.equalTo(CGSize(width: 16, height: 16).sfit)
            make.centerY.equalTo(self.detailLabel)
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func configModel(model: MessageModel) {
        updateViewStyle(model: model)
        dateLabel.text = model.timeYMD
        contentLabel.text = model.content
        titleLabel.text = model.title
        if let urlString = model.imageUrl, !urlString.isEmpty {
            coverImageView.si.loadImagePath(path: urlString)
        }
    }

    func updateViewStyle(model: MessageModel) {
        if model.status == 1 {
            redView.isHidden = true
            contentLabel.textColor = .x999999
        } else {
            redView.isHidden = false
            contentLabel.textColor = .x333333
        }
        if let urlString = model.imageUrl, !urlString.isEmpty {
            coverImageView.snp.remakeConstraints { make in
                make.leading.equalToSuperview().offset(SpacingMacro.spacing_s)
                make.trailing.equalToSuperview().offset(-SpacingMacro.spacing_s)
                make.top.equalTo(self.dateLabel.snp.bottom).offset(SpacingMacro.spacing_xs)
                make.height.equalTo(coverImageView.snp.width).multipliedBy(127.0 / 311.0)
            }
            titleLabel.snp.updateConstraints { make in
                make.top.equalTo(self.coverImageView.snp.bottom).offset(SpacingMacro.spacing_xs)
            }
        } else {
            coverImageView.snp.remakeConstraints { make in
                make.leading.equalToSuperview().offset(SpacingMacro.spacing_s)
                make.trailing.equalToSuperview().offset(-SpacingMacro.spacing_s)
                make.top.equalTo(self.dateLabel.snp.bottom).offset(SpacingMacro.spacing_xs)
                make.height.equalTo(0)
            }
            titleLabel.snp.updateConstraints { make in
                make.top.equalTo(self.coverImageView.snp.bottom)
            }
        }
        if let title = model.title, !title.isEmpty {
            contentLabel.snp.updateConstraints { make in
                make.top.equalTo(self.titleLabel.snp.bottom).offset(SpacingMacro.spacing_xs)
            }
        } else {
            contentLabel.snp.updateConstraints { make in
                make.top.equalTo(self.titleLabel.snp.bottom)
            }
        }
        if model.linkType == .NONE {
            lineView.isHidden = true
            detailLabel.isHidden = true
            detailImageView.isHidden = true
            contentLabel.snp.updateConstraints { make in
                make.bottom.equalToSuperview().offset(-SpacingMacro.spacing_s).priority(.high)
            }
        } else {
            lineView.isHidden = false
            detailLabel.isHidden = false
            detailImageView.isHidden = false
            contentLabel.snp.updateConstraints { make in
                make.bottom.equalToSuperview().offset(-(SpacingMacro.spacing_xs * 2 + SpacingMacro.spacing_s + UIFont.font_label_02_400().slineHeight + 0.5)).priority(.high)
            }
        }
    }

    private lazy var backView = UIView().then { view in
        view.backgroundColor = .white
        view.cornerRadius = SpacingMacro.radius_s
    }

    private lazy var dateLabel = SILabel().then { label in
        label.font = .font_label_03_400()
        label.textColor = .color_text_icon_black_3
    }

    private lazy var redView = UIView().then { view in
        view.backgroundColor = .color_background_brand_tertiary_6
        view.cornerRadius = 8.sfit / 2.0
    }

    private lazy var titleLabel = SILabel().then { label in
        label.font = .font_title_04_500()
        label.textColor = .color_text_icon_black_1
        label.numberOfLines = 0
        label.lineBreakMode = .byCharWrapping
    }

    private lazy var contentLabel = SILabel().then { label in
        label.font = .font_body_02_400()
        label.numberOfLines = 0
        label.lineBreakMode = .byCharWrapping
        label.textColor = .color_text_icon_black_3
    }

    private lazy var lineView = UIView().then { view in
        view.backgroundColor = .color_line_gray_2
    }

    private lazy var detailLabel = UILabel().then { label in
        label.text = "查看详情"
        label.font = .font_label_02_400()
        label.textColor = .color_text_icon_black_4
    }

    private lazy var detailImageView = UIImageView().then { view in
        view.image = UIImage.kitIcon(.chevron_right).withTintColor(.color_text_icon_black_4)
    }

    private lazy var coverImageView = UIImageView().then { imageView in
        imageView.contentMode = .scaleAspectFill
        imageView.cornerRadius = SpacingMacro.radius_s
    }
}
