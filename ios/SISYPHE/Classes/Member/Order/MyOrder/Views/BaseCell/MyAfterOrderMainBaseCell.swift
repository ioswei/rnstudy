//
//  MyAfterOrderMainBaseCell.swift
//  SISYPHE
//
//  Created by blank on 2023/2/24.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import class SiSYPHEBase.BaseCell
import UIKit

class MyAfterOrderMainBaseCell: UITableViewCell {

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        viewLayout()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func prepareForReuse() {
        super.prepareForReuse()
    }

    // MARK: - viewLayout
    
    private func viewLayout() {
        //图片IMG
        contentView.addSubview(iconView)
        iconView.snp.makeConstraints { (make) in
            make.top.equalTo(12)
            make.left.equalTo(16)
            make.width.equalTo(80)
            make.height.equalTo(121)
            make.bottom.equalTo(-12)
        }
        iconView.addSubview(self.advanceBuyLabel)

        contentView.addSubview(titleLabel)
        titleLabel.snp.remakeConstraints { (make) in
            make.top.equalTo(iconView)
            make.left.equalTo(iconView.snp.right).offset(12)
            make.right.equalTo(-16)
        }

        contentView.addSubview(authorLabel)
        authorLabel.snp.makeConstraints { (make) in
            make.top.equalTo(titleLabel.snp.bottom).offset(8)
            make.left.right.equalTo(titleLabel)

        }

        contentView.addSubview(publisherLabel)
        publisherLabel.snp.makeConstraints { (make) in
            make.top.equalTo(authorLabel.snp.bottom).offset(2)
            make.left.right.equalTo(titleLabel)
        }

        contentView.addSubview(numberLabel)
        numberLabel.snp.makeConstraints { (make) in
            make.bottom.equalTo(iconView.snp.bottom).offset(4)
            make.right.equalTo(-16)
        }

        contentView.addSubview(priceLabel)
        priceLabel.snp.makeConstraints { (make) in
            make.left.equalTo(titleLabel)
            make.bottom.equalTo(iconView.snp.bottom).offset(4)
        }

        // 非书lable
        contentView.addSubview(lifeSpuLbl)
        lifeSpuLbl.snp.makeConstraints { (make) in
            make.top.equalTo(titleLabel.snp.bottom).offset(10)
            make.left.equalTo(titleLabel)
        }
    }

    // MARK: - lazy properties
    
    lazy var iconView = ImageShadowBaseView().then { shadowBaseView in
        shadowBaseView.style = ImageShadowBaseViewStyle.high.shadowLayerType
    }

    lazy var titleLabel: UILabel = {
        let view = UILabel()
        view.font = .sBold14
        view.textColor = .xBlack(0.9)
        view.numberOfLines  = 2

        return view
    }()

    lazy var authorLabel: UILabel = {
        let view = UILabel()
        view.font = .sRegular12
        view.textColor = .x7A7A7A
        view.numberOfLines  = 1

        return view
    }()

    lazy var publisherLabel: UILabel = {
        let view = UILabel()
        view.font = .sRegular12
        view.textColor = .x7A7A7A
        view.numberOfLines  = 1

        return view
    }()

    lazy var priceLabel: UILabel = {
        let view = UILabel()
        view.font = .sBold(14)
        view.textColor = .xC50000
        view.numberOfLines  = 1

        return view
    }()

    lazy var numberLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(12)
        view.textColor = .x7A7A7A
        view.textAlignment = .right
        return view
    }()

    lazy var lifeSpuLbl: PaddingLabel = {
        let lable = PaddingLabel()
        lable.textColor = .x7A7A7A
        lable.font = .sRegular12
        lable.backgroundColor = .xFAFAFA
        lable.textInsets = UIEdgeInsets(top: 5, left: 5, bottom: 5, right: 5)
        lable.isHidden = true
        return lable
    }()

    //预售标识
    lazy var advanceBuyLabel = UILabel.advanceBuyLabel()

}
