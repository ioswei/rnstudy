//
//  StoreInLocationView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/3/17.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import enum SiSYPHEBase.VerticalAlignment
import class SiSYPHEBase.SISLabel
import typealias SiSYPHEBase.Function
import UIKit


class StoreInLocationView: UIView {
    
    /// 点击回调
    var didTapBlock: Function?
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
        
        addGestureRecognizer(UITapGestureRecognizer(target: self, action: #selector(didTapGesture)))
        
    }
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
        self.viewLayout()
    }
    override func layoutSubviews() {
        super.layoutSubviews()
        if self.desLabel.height > 30 {
            self.desLabel.snp.updateConstraints({ (maker) in
                maker.top.equalTo(titleLabel.snp.top).offset(-2)
            })
            locationTextIMG.snp.remakeConstraints { (maker) in
                maker.right.equalTo(desLabel)
                maker.bottom.equalTo(desLabel).offset(2)
                maker.width.equalTo(63)
                maker.height.equalTo(23)
            }
        } else {
            self.desLabel.snp.updateConstraints({ (maker) in
                maker.top.equalTo(titleLabel.snp.top)
            })
            locationTextIMG.snp.remakeConstraints { (maker) in
                maker.right.equalTo(desLabel)
                maker.centerY.equalTo(desLabel).offset(-1)
                maker.width.equalTo(63)
                maker.height.equalTo(23)
            }
        }
    }
    func viewLayout() {
        self.backgroundColor = .xF5F5F5
        self.si.viewRadius(4)
        
        self.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(12)
            maker.height.equalTo(12)
            maker.top.equalTo(12)
        }
        
        self.addSubview(self.desLabel)
        self.desLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(titleLabel.snp.right).offset(2)
            maker.top.equalTo(titleLabel.snp.top)
            maker.bottom.right.equalTo(-12)
        }
        
        self.addSubview(locationTextIMG)
        locationTextIMG.snp.makeConstraints { (maker) in
            maker.right.bottom.equalTo(desLabel)
            maker.width.equalTo(63)
            maker.height.equalTo(23)
        }
    }
    
    lazy var titleLabel = SISLabel().then { (maker) in
        maker.textColor = UIColor.black
        maker.font = .xSemibold(12)
        maker.numberOfLines = 1
        maker.textAlignment = .left
        maker.verticalAlignment = .VerticalAlignmentTop
        maker.text = "店内位置："
    }
    
    lazy var desLabel = SISLabel().then { (maker) in
        maker.textColor = .x999999
        maker.font = .xRegular(12)
        maker.numberOfLines = 2
        maker.verticalAlignment = .VerticalAlignmentTop
        maker.text = "新品畅销区.A.2.0"
    }
    
    lazy var locationTextIMG = UIImageView(image: R.image.virtualStore_map_click()).then { maker in
        maker.isHidden = true
    }
    
    ///点击事件
    @objc func didTapGesture() {
        didTapBlock?()
    }
    
}

