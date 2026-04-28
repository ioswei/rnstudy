//
//  RegionLimitedView.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/12/6.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QWidthScreen
import UIKit
import MarqueeLabel
import SnapKit
import Then

class RegionLimitedView: UIView {
    
    static let height: CGFloat = 28

    let noticeLabel = MarqueeLabel().then { label in
        label.textColor = .xE91331
        label.font = .xMedium(12)
        label.trailingBuffer = QWidthScreen / 3
        label.speed = .rate(40)
        label.text = "由于疫情影响，收货地址为高风险地区，无法正常下单，请更改收货地址"
    }

    var icon = UIImageView(image: R.image.orderConfirmLimited())
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .white
        let background = UIView()
        background.backgroundColor = .xDFA450.withAlphaComponent(0.1)
        self.addSubview(background)
        background.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        self.addSubview(self.icon)
        self.icon.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(12)
            make.width.height.equalTo(16)
            make.centerY.equalToSuperview()
        }
        self.addSubview(self.noticeLabel)
        self.noticeLabel.snp.makeConstraints { make in
            make.left.equalTo(icon.snp.right).offset(8)
            make.centerY.equalToSuperview()
            make.trailing.equalToSuperview().offset(-16)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
