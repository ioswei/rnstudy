//
//  MessageCenterSectionitemsView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/12/22.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEUIKit
import UIKit


class MessageCenterSectionHeaderView: UITableViewHeaderFooterView {
    static let height: CGFloat = 20.sfit + SpacingMacro.spacing_s * 2 + MessageCenterHeaderView.height
    
    override init(reuseIdentifier: String?) {
        super.init(reuseIdentifier: reuseIdentifier)
        viewLayout()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func layoutSubviews() {
        super.layoutSubviews()
        maskContentView.si.roundCorners([.topLeft, .topRight], radius: SpacingMacro.radius_m)
    }

    // MARK: - model
    
    func configModel(unReadNumber: Int = 0) {
        self.titleLabel.text = unReadNumber == 0 ? "官方消息" : "官方消息 · \(unReadNumber)"
    }
    
    // MARK: - lazy

    lazy var itemsView = MessageCenterHeaderView().then { _ in
    }

    private lazy var maskContentView = UIView().then {
        $0.backgroundColor = .xFAFAFA
    }

    private lazy var iconImageView = UIImageView().then {
        $0.image = R.image.icon()
        $0.contentMode = .scaleAspectFill
        $0.si.viewRadius(20.sfit/2.0)
    }

    private lazy var titleLabel = UILabel().then {
        $0.textAlignment = .left
        $0.font = .font_label_02_400()
        $0.textColor = .color_text_icon_black_1
        $0.text = "官方消息"
    }

    // MARK: - viewLayout

    func viewLayout() {
        contentView.backgroundColor = .white
        backgroundColor = .white
        contentView.addSubview(itemsView)
        contentView.addSubview(maskContentView)
        contentView.addSubview(iconImageView)
        contentView.addSubview(titleLabel)

        itemsView.snp.makeConstraints { make in
            make.top.left.right.equalToSuperview()
            make.height.equalTo(MessageCenterHeaderView.height)
        }

        maskContentView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(itemsView.snp.bottom)
            make.bottom.equalTo(iconImageView.snp.bottom).offset(SpacingMacro.spacing_s)
        }

        iconImageView.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_s)
            make.top.equalTo(itemsView.snp.bottom).offset(SpacingMacro.spacing_s)
            make.size.equalTo(CGSize(width: 20, height: 20).sfit)
        }

        titleLabel.snp.makeConstraints { maker in
            maker.centerY.equalTo(iconImageView.snp.centerY)
            maker.left.equalTo(iconImageView.snp.right).offset(SpacingMacro.spacing_xs)
            maker.width.equalToSuperview().offset(-32)
        }
    }
}
