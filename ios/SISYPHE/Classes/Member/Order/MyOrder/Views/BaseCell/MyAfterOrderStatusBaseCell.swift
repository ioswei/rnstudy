//
//  MyAfterOrderStatusBaseCell.swift
//  SISYPHE
//
//  Created by blank on 2023/2/24.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.BaseCell
import UIKit


class MyAfterOrderStatusBaseCell: UITableViewCell {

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

    func afterState(status: String, statueDes: String) {
        self.statueLabel.text = status
        self.statueDesLbl.text = statueDes
    }
    
    // MARK: - viewLayout
    private func viewLayout() {
        contentView.addSubview(statueBGView)
        statueBGView.snp.makeConstraints { (make) in
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.top.equalTo(0)
            make.height.equalTo(36)
            make.bottom.equalTo(-16)
        }

        // 售后中
        let arrowImageView = UIImageView(image: EFIconFontSisypheTool.imageArrowRight(size: 12).si.imageWithTintColor(color: .x7A7A7A))
        statueBGView.addSubview(arrowImageView)
        arrowImageView.snp.makeConstraints { (make) in
            make.right.equalTo(-14)
            make.centerY.equalToSuperview()
            make.width.height.equalTo(12)
        }

        statueBGView.addSubview(statueDesLbl)
        statueDesLbl.snp.makeConstraints { (make) in
            make.right.equalTo(arrowImageView.snp.left).offset(-16)
            make.centerY.equalToSuperview()
        }

        statueBGView.addSubview(statueLabel)
        statueLabel.snp.makeConstraints { (make) in
            make.left.equalTo(12)
            make.centerY.equalToSuperview()
            make.right.equalTo(statueDesLbl.snp.left).offset(-12)
        }
        //抗压缩和抗拉伸
        statueLabel.setContentHuggingPriority(.required, for: .horizontal)
        statueLabel.setContentCompressionResistancePriority(.required, for: .horizontal)
    }

    // MARK: - lazy properties
    
    lazy var titleLabel: UILabel = {
        let view = UILabel()
        view.font = .sBold14
        view.textColor = .xBlack(0.9)
        view.numberOfLines  = 2

        return view
    }()

    lazy var statueBGView: UIView = {
        let view = UIView()
        view.backgroundColor = UIColor.adapterColor("#F0F0F0")
        view.layer.cornerRadius = 4
        view.clipsToBounds = true
        return view
    }()

    lazy var statueLabel: UILabel = {
        let view = UILabel()
        view.font = .xSemibold(12)
        view.textColor = UIColor.black
        view.numberOfLines  = 1
        view.textAlignment = .left
        view.isHidden = false

        return view
    }()

    lazy var statueDesLbl: UILabel = {
        let view = UILabel()
        view.font = .xMedium(12)
        view.textColor = UIColor.x7A7A7A
        view.numberOfLines  = 1
        view.textAlignment = .left
        return view
    }()

    lazy var lifeSpuLbl: PaddingLabel = {
        let lable = PaddingLabel()
        lable.textColor = .x7A7A7A
        lable.font = .xMedium(12)
        lable.backgroundColor = .xFAFAFA
        lable.textInsets = UIEdgeInsets(top: 5, left: 5, bottom: 5, right: 5)
        lable.isHidden = true
        return lable
    }()

}
