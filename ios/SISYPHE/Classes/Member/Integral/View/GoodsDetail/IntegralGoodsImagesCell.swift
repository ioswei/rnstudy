//
//  IntegralGoodsImagesCell.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/10/8.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//  礼品文字介绍下面多个图片cell

import UIKit


class IntegralGoodsImagesCell: UITableViewCell {
    
    let iconView = UIImageView()
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        contentView.backgroundColor = .clear
        backgroundColor = .clear

        iconView.contentMode = .scaleToFill
        contentView.addSubview(iconView)
        iconView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.right.equalToSuperview().offset(-16)
            make.top.bottom.equalToSuperview()
        }
    }
    
    func config(_ imgUrl: String) {
        iconView.si.loadImagePath(path: imgUrl, placeholder: R.image.store_goods_pld(), true)
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
