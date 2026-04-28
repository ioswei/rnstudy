//
//  SIIntegralCOrderPaymentMethodCell.swift
//  SISYPHE
//
//  Created by blank on 2024/7/24.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//
import SiSYPHEUIKit
import UIKit

class SIIntegralPaymentMethodCell: UITableViewCell {

    lazy var containerView = UIView()
    lazy var iconImageView = UIImageView()
    lazy var titleLabel = UILabel().then {
        $0.font = .font_label_02_300()
        $0.textColor = .color_text_icon_black_1
    }
    lazy var selectionButton = UIButton().then {
        $0.isUserInteractionEnabled = false
        $0.setImage(R.image.ic_selected_n(), for: .normal)
        $0.setImage(R.image.ic_selected_s(), for: .selected)
    }

    var edges: UIEdgeInsets = UIEdgeInsets.zero {
        didSet {
            self.containerView.snp.updateConstraints { (maker) in
                maker.edges.equalTo(edges)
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
            maker.size.equalTo(CGSize(width: 22.sfit, height: 22.sfit))
            maker.top.bottom.equalToSuperview()
            maker.leading.equalToSuperview().offset(SpacingMacro.spacing_m)
        }

        self.containerView.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.iconImageView.snp.right).offset(SpacingMacro.spacing_s)
            maker.centerY.equalTo(self.iconImageView)
        }

        self.containerView.addSubview(self.selectionButton)
        self.selectionButton.snp.makeConstraints { (maker) in
            maker.size.equalTo(CGSize(width: 16.sfit, height: 16.sfit))
            maker.trailing.equalToSuperview().offset(-SpacingMacro.spacing_m)
            maker.centerY.equalToSuperview()
        }
    }
}
