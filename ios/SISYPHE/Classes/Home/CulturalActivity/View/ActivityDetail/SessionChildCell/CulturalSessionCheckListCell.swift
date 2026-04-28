//
//  CulturalSessionCheckListCell.swift
//  SISYPHE
//
//  Created by Link on 2021/9/2.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class CulturalSessionCheckListCell: UICollectionViewCell {
    override init(frame: CGRect) {
        super.init(frame: frame)
        layoutView()
    }

    func layoutView() {
        // 创建边框View
        let customView = UIView()
        customView.backgroundColor = .adapterColor("#F5F5F5")
        contentView.addSubview(customView)
        customView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        customView.cornerRadius = 4

        let titleLabel = UILabel()
        customView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.centerX.centerY.equalTo(customView)
        }
        titleLabel.textAlignment = .center
        titleLabel.numberOfLines = 2
        titleLabel.font = .xRegular(12)
        titleLabel.textColor = .adapterColor("#7A7A7A")
        titleLabel.text = "查看\n全部场次"
        titleLabel.si.lineHeight(18, .center)
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
