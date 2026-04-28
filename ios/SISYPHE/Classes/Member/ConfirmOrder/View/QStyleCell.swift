//
//  QStyleCell.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/12.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//


import class RxSwift.DisposeBag
import UIKit

enum QStyleCellType {
    case none
    ///title-detail
    case normal
    ///title-detail-arrow
    case arrow
    ///icon-title-check
    case check
    ///title-icon-detail
    case icon
    ///title-check
    case access
}

class QStyleCell: UITableViewCell {

    var disposeBag = DisposeBag()
    var topSpace: CGFloat = 0.0
    var bottomSpace: CGFloat = 0.0
    var style: QStyleCellType = .none {
        didSet {
            if self.style != oldValue {
                self.viewLayout(style: self.style)
            }
        }
    }

    override func prepareForReuse() {
        super.prepareForReuse()
        self.disposeBag = DisposeBag()
    }

    func viewLayout(style: QStyleCellType) {
        self.clipsToBounds = true
        self.contentView.subviews.forEach({ $0.removeFromSuperview() })
        self.selectionStyle = .none
        self.contentView.addSubviews([self.titleLabel, self.iconView, self.detailLabel,
                                      self.arrowView, self.checkButton, self.lineView])
        self.config(style)
        self.titleLabel.snp.remakeConstraints { maker in
            maker.top.equalToSuperview().offset(self.topSpace)
            maker.bottom.equalToSuperview().offset(-self.bottomSpace)
            if style == .check {
                maker.left.equalTo(self.iconView.snp.right).offset(10)
            } else {
                maker.leading.equalToSuperview().offset(style == .access ? 12 : 16)
            }
        }
        self.iconView.snp.remakeConstraints { maker in
            maker.centerY.equalTo(self.titleLabel)
            if style == .icon {
                maker.width.height.equalTo(15)
                maker.left.equalTo(self.titleLabel.snp.right).offset(7)
            } else {
                maker.leading.equalToSuperview().offset(16)
                maker.width.height.equalTo(25)
            }
        }
        self.detailLabel.snp.remakeConstraints { maker in
            maker.left.equalTo(self.titleLabel.snp.right).offset(10)
            maker.centerY.equalTo(self.titleLabel)
            if style == .arrow {
                maker.right.equalTo(self.arrowView.snp.left).offset(5)
            } else {
                maker.trailing.equalToSuperview().offset(-16)
            }
        }
        self.arrowView.snp.remakeConstraints { maker in
            maker.trailing.equalToSuperview().offset(-16)
            maker.centerY.equalToSuperview()
            maker.width.height.equalTo(15)
        }
        self.checkButton.snp.remakeConstraints { maker in
            maker.width.height.equalTo(20)
            maker.centerY.equalToSuperview()
            maker.trailing.equalToSuperview().offset(style == .access ? 0 : -16)
        }

        self.lineView.snp.remakeConstraints { maker in
            maker.leading.equalToSuperview().offset(16)
            maker.trailing.equalToSuperview().offset(-16)
            maker.bottom.equalToSuperview()
            maker.height.equalTo(0.5)
        }
    }

    func config(_ style: QStyleCellType) {
        self.titleLabel.isHidden = false
        self.detailLabel.isHidden = false
        self.checkButton.isHidden = false
        self.iconView.isHidden = false
        self.arrowView.isHidden = false
        switch style {
        case .normal:
            self.iconView.isHidden = true
            self.checkButton.isHidden = true
            self.arrowView.isHidden = true
        case .arrow:
            self.iconView.isHidden = true
            self.checkButton.isHidden = true
        case .check:
            self.arrowView.isHidden = true
            self.detailLabel.isHidden = true
        case .icon:
            self.arrowView.isHidden = true
            self.checkButton.isHidden = true
        case .access:
            self.arrowView.isHidden = true
            self.detailLabel.isHidden = true
            self.checkButton.isSelected = false
        default:
            self.contentView.isHidden = true
        }
    }

    let titleLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .black
        label.setContentHuggingPriority(.defaultHigh, for: .horizontal)
    }

    let iconView = UIImageView().then { imageView in
        imageView.contentMode = .scaleAspectFill
    }

    let detailLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .xBlack(0.65)
        label.textAlignment = .right
    }

    let checkButton = UIButton().then { button in
        button.isUserInteractionEnabled = false
        button.contentHorizontalAlignment = .right
        button.setImage(R.image.ic_selected_n(), for: .normal)
        button.setImage(R.image.ic_selected_s(), for: .highlighted)
        button.setImage(R.image.ic_selected_s(), for: .selected)
        button.setImage(R.image.ic_selected_d(), for: .disabled)
    }

    let arrowView = UIImageView(image: R.image.ic_more_gray()).then { imageView in
        imageView.contentMode = .scaleAspectFill
    }

    let lineView = UIView().then { view in
        view.backgroundColor = .xF0F0F0
        view.isHidden = true
    }

}
