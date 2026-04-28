//
//  MessageCell.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/8.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SnapKit
import SwifterSwift
import Then


class MessageCell: UITableViewCell {

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.backgroundColor = .xFAFAFA
        self.selectionStyle = .none
        self.contentView.addSubview(self.backView)
        self.backView.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(16)
            make.trailing.bottom.equalToSuperview().offset(-16)
            make.top.equalToSuperview()
        }
        self.backView.addSubviews([
            self.iconView, self.redView, self.typeLabel, self.dateLabel, self.coverImageView,
            self.titleLabel, self.contentLabel, self.lineView, self.detailButton
        ])
        self.iconView.snp.makeConstraints { make in
            make.width.height.equalTo(36)
            make.leading.top.equalToSuperview().offset(16)
        }
        self.redView.snp.makeConstraints { make in
            make.width.height.equalTo(8)
            make.top.equalTo(self.iconView).offset(2)
            make.right.equalTo(self.iconView)
        }
        self.typeLabel.snp.makeConstraints { make in
            make.top.equalTo(self.iconView)
            make.trailing.equalToSuperview().offset(-16)
            make.left.equalTo(self.iconView.snp.right).offset(12)
        }
        self.dateLabel.snp.makeConstraints { make in
            make.left.equalTo(self.typeLabel)
            make.top.equalTo(self.typeLabel.snp.bottom).offset(2)
        }
        self.coverImageView.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(16)
            make.trailing.equalToSuperview().offset(-16)
            make.top.equalTo(self.iconView.snp.bottom).offset(12)
            make.height.equalTo(127.fit)
        }
        self.titleLabel.snp.makeConstraints { make in
            make.left.right.equalTo(self.coverImageView)
            make.top.equalTo(self.coverImageView.snp.bottom).offset(12)
        }
        self.contentLabel.snp.makeConstraints { make in
            make.left.right.equalTo(self.titleLabel)
            make.top.equalTo(self.titleLabel.snp.bottom).offset(8)
            make.bottom.equalToSuperview().offset(-56).priority(.high)
        }
        self.lineView.snp.makeConstraints { make in
            make.left.right.equalTo(self.contentLabel)
            make.top.equalTo(self.contentLabel.snp.bottom).offset(12)
            make.height.equalTo(0.5)
        }
        self.detailButton.snp.makeConstraints { make in
            make.leading.equalToSuperview()
            make.top.equalTo(self.lineView.snp.bottom)
            make.trailing.equalToSuperview().offset(-16)
            make.height.equalTo(44)
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func configModel(model: MessageModel) {
        self.updateViewStyle(model: model)
        self.iconView.image = model.icon
        self.typeLabel.text = model.localLitle
        self.dateLabel.text = model.timeYMD
        self.contentLabel.text = model.content
        self.titleLabel.text = model.title
        self.detailButton.si.imagePosition(at: .right, space: 4)
        if let urlString = model.imageUrl, !urlString.isEmpty {
            self.coverImageView.si.loadImagePath(path: urlString)
        }
    }

    func updateViewStyle(model: MessageModel) {
        if model.status == 1 {
            self.redView.isHidden = true
            self.contentLabel.textColor = .x999999
        } else {
            self.redView.isHidden = false
            self.contentLabel.textColor = .x333333
        }
        if let urlString = model.imageUrl, !urlString.isEmpty {
            self.coverImageView.snp.updateConstraints { make in
                make.height.equalTo(127.fit)
            }
            self.titleLabel.snp.updateConstraints { make in
                make.top.equalTo(self.coverImageView.snp.bottom).offset(12)
            }
        } else {
            self.coverImageView.snp.updateConstraints { make in
                make.height.equalTo(0)
            }
            self.titleLabel.snp.updateConstraints { make in
                make.top.equalTo(self.coverImageView.snp.bottom)
            }
        }
        if let title = model.title, !title.isEmpty {
            self.contentLabel.snp.updateConstraints { make in
                make.top.equalTo(self.titleLabel.snp.bottom).offset(8)
            }
        } else {
            self.contentLabel.snp.updateConstraints { make in
                make.top.equalTo(self.titleLabel.snp.bottom)
            }
        }
        if model.linkType == .NONE {
            self.lineView.isHidden = true
            self.detailButton.isHidden = true
            self.contentLabel.snp.updateConstraints { make in
                make.bottom.equalToSuperview().offset(-12).priority(.high)
            }
        } else {
            self.lineView.isHidden = false
            self.detailButton.isHidden = false
            self.contentLabel.snp.updateConstraints { make in
                make.bottom.equalToSuperview().offset(-56).priority(.high)
            }
        }
    }

    let backView = UIView().then { view in
        view.backgroundColor = .white
        view.cornerRadius = 8
    }

    let iconView = UIImageView().then { imageView in
        imageView.contentMode = .scaleAspectFill
        imageView.cornerRadius = 18
    }

    let typeLabel = UILabel().then { label in
        label.font = .xRegular(16)
        label.textColor = .black
    }

    let dateLabel = UILabel().then { label in
        label.font = .xRegular(10)
        label.textColor = .xBlack(0.3)
    }

    let redView = UIView().then { view in
        view.backgroundColor = .xE91331
        view.cornerRadius = 4
        view.borderWidth = 0.5
        view.borderColor = .white
    }
    
    let titleLabel = UILabel().then { label in
        label.font = .xMedium(16)
        label.textColor = .black
        label.numberOfLines = 0
        label.lineBreakMode = .byCharWrapping
    }
    
    let contentLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.numberOfLines = 0
        label.lineBreakMode = .byCharWrapping
        label.textColor = .x999999
    }

    let lineView = UIView().then { view in
        view.backgroundColor = .xF0F0F0
    }

    let detailButton = UIButton().then { button in
        button.titleLabel?.font = .xRegular(12)
        button.setTitleColor(UIColor(hex: 0xD7A462), for: .normal)
        button.setImage(R.image.ic_detail_arrow_yellow()!.si.imageWithTintColor(color: UIColor(hex: 0xD7A462)!), for: .normal)
        button.contentHorizontalAlignment = .right
        button.setTitle("查看详情", for: .normal)
        button.isUserInteractionEnabled = false
    }
    
    lazy var coverImageView = UIImageView().then { imageView in
        imageView.contentMode = .scaleAspectFill
        imageView.cornerRadius = 4
    }
}
