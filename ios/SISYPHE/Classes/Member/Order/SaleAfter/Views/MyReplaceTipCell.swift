//
//  QAfterDetailTipCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/7/28.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SnapKit
import Then


class MyReplaceTipCell: UITableViewCell {

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.viewLayout()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    var isMutiGiftExctitionDisplay = false {
        didSet {
            if isMutiGiftExctitionDisplay == true {
                self.bgView.snp.remakeConstraints { make in
                    make.top.bottom.equalToSuperview()
                    make.left.equalTo(16)
                    make.right.equalTo(-16)
                    make.height.equalTo(32)
                }
            } else {
                self.bgView.snp.remakeConstraints { make in
                    make.top.equalToSuperview()
                    make.left.equalTo(16)
                    make.right.equalTo(-16)
                    make.height.equalTo(32)
                    make.bottom.equalTo(-8)
                }
            }
        }
    }

    // MARK: - viewLayout
    func viewLayout() {
        self.selectionStyle = .none
        self.contentView.addSubview(self.bgView)
        self.bgView.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.height.equalTo(32)
            make.bottom.equalTo(-8)
        }

        self.bgView.addSubview(tipsLabel)
        self.tipsLabel.snp.makeConstraints { (make) in
            make.left.equalTo(32)
            make.right.equalTo(-16)
            make.centerY.equalToSuperview()
        }

        self.bgView.addSubview(iconView)
        self.iconView.snp.makeConstraints { (make) in
            make.left.equalTo(12)
            make.centerY.equalTo(tipsLabel.snp.centerY)
            make.width.height.equalTo(12)
        }
    }

    // MARK: - lazy properties
    lazy var bgView: UIView = {
        let view = UIView()
        view.si.viewRadius(4)
        view.backgroundColor = UIColor(hex: 0xFEF4F4)!
        return view
    }()

    lazy var iconView: UIImageView = {
        let view = UIImageView()
        view.contentMode = .scaleAspectFill
        view.image = R.image.after_tips_icon()?.si.imageWithTintColor(color: .xC50000)

        return view
    }()

    lazy var tipsLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(12)
        view.textColor = .xC50000
        view.text = "为保证售后流程正常进行，请寄回以上商品！"

        return view
    }()
}

