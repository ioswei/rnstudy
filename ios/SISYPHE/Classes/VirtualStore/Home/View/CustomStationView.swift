//
//  CustomStationView.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/12/22.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import enum SiSYPHEBase.VerticalAlignment
import class SiSYPHEBase.SISLabel
import UIKit


class CustomStationView: UIView {
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        
        addSubview(icon)
        icon.addSubview(countLabel)
        addSubview(label)
        setUI()
        // 必须设置为false,否则点击无效
        self.isUserInteractionEnabled = false
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func setUI() {
        icon.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalToSuperview()
        }
        countLabel.cornerRadius = 3
        countLabel.snp.makeConstraints { make in
            make.left.equalTo(5)
            make.top.equalTo(5)
            make.width.height.equalTo(16)
        }
        
        label.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.left.right.equalToSuperview()
            make.top.equalTo(icon.snp.bottom)
        }
        
    }
    
    public func setupActitive() {
        insertSubview(actitiveIcon, belowSubview: icon)
        actitiveIcon.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 36, height: 36))
            make.left.equalTo(icon.snp.right).offset(-6)
            make.top.equalTo(icon.snp.top).offset(-10)
        }
    }
    
    public func updateActitive(big: Bool = false) {
        actitiveIcon.snp.remakeConstraints { make in
            make.size.equalTo(CGSize(width: 36*(big ? 1.2 : 1), height: 36*(big ? 1.2 : 1)))
            make.left.equalTo(icon.snp.right).offset(-6*(big ? 1.2 : 1))
            make.top.equalTo(icon.snp.top).offset(-10*(big ? 1.2 : 1))
        }
    }
    
    let icon: UIImageView = {
        let icon = UIImageView()
        icon.image = R.image.mirror_locationPoint()
        icon.contentMode = .scaleAspectFit
        icon.isUserInteractionEnabled = true
        return icon
    }()
    
    let label: SISLabel = {
        let label = SISLabel()
        label.font = .xMedium(12)
        label.verticalAlignment = .VerticalAlignmentTop
        label.textColor = .black
        label.textAlignment = .center
        label.numberOfLines = 2
        return label
    }()
    
    let countLabel: UILabel = {
        let label = UILabel()
        label.text = "9"
        label.backgroundColor = .white
        label.font = .xMedium(12)
        label.textColor = .x046626
        label.textAlignment = .center
        label.isHidden = true
        return label
    }()
    
    ///活动图片
    lazy var actitiveIcon: UIImageView = {
        let icon = UIImageView()
        icon.backgroundColor = .clear
        icon.image = R.image.store_travel_share_logo()
        icon.contentMode = .scaleAspectFit
        return icon
    }()
    
}
