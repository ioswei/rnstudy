//
//  CashierItemCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/9/1.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class CashierItemCell: UITableViewCell {

    lazy var containerView = UIView()
    lazy var iconImageView = UIImageView()
    lazy var titleLabel = UILabel().then {
        $0.font = .xRegular(14)
        $0.textColor = .black
    }
    lazy var selectionButton = UIButton().then {
        $0.isUserInteractionEnabled = false
        $0.setImage(R.image.ic_selected_n(), for: .normal)
        $0.setImage(R.image.ic_selected_s(), for: .selected)
    }

    var topMargin: CGFloat = 0 {
        didSet {
            self.containerView.snp.updateConstraints { (maker) in
                maker.top.equalToSuperview().offset(self.topMargin)
            }
        }
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.viewLayout()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func setSelected(_ selected: Bool, animated: Bool) {
        super.setSelected(selected, animated: animated)
    }

    func viewLayout() {
        self.selectionStyle = .none

        self.contentView.addSubview(self.containerView)
        self.containerView.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
        }

        self.containerView.addSubview(self.iconImageView)
        self.iconImageView.snp.makeConstraints { (maker) in
            maker.size.equalTo(CGSize(width: 25, height: 25))
            maker.centerY.equalToSuperview()
            maker.leading.equalToSuperview().offset(16)
        }

        self.containerView.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.iconImageView.snp.right).offset(12)
            maker.centerY.equalTo(self.iconImageView)
        }

        self.containerView.addSubview(self.selectionButton)
        self.selectionButton.snp.makeConstraints { (maker) in
            maker.size.equalTo(CGSize(width: 20, height: 20))
            maker.trailing.equalToSuperview().offset(-16)
            maker.centerY.equalToSuperview()
        }
    }

}
