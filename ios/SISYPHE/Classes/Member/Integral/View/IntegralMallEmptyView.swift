//
//  IntegralMallEmptyView.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/11/5.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QHeightNavigation
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QiPhoneX
import let SiSYPHEBase.QHeightScreen
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import UIKit
import Then
import SwifterSwift
import SnapKit

class IntegralMallEmptyView: UICollectionReusableView {
    
    static let size: CGSize = {
        let bottom: CGFloat = QiPhoneX ? 34 : 12
        let height = QHeightScreen - QHeightStatus - QHeightNavigation - 168 - bottom
        return CGSize(width: QWidthScreen, height: height)
    }()
    
    let imageView = UIImageView(image: R.image.no_integral())
    let descriptionLabel = UILabel().then { label in
        label.font = .xLight(14)
        label.textColor = .xBlack(0.25)
        label.text = "暂无积分兑换商品"
    }
    lazy var refreshButton = UIButton().then { button in
        button.setBackgroundImage(R.image.btn_empty_refresh(), for: .normal)
        button.addTarget(self, action: #selector(networkRefresh), for: .touchUpInside)
        button.isHidden = true
    }
    
    var refreshClosure: Function?
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.addSubviews([self.imageView, self.descriptionLabel, self.refreshButton])
        self.imageView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.centerY.equalToSuperview().offset(-88)
        }
        self.descriptionLabel.snp.makeConstraints { make in
            make.centerX.equalTo(self.imageView)
            make.top.equalTo(self.imageView.snp.bottom).offset(20)
        }
        self.refreshButton.snp.makeConstraints { make in
            make.centerX.equalTo(self.imageView)
            make.top.equalTo(self.imageView.snp.bottom).offset(20)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    @objc func networkRefresh() {
        self.refreshClosure?()
    }
}
