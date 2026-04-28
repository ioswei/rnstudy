//
//  TravelCustomTopicScaleCell.swift
//  SISYPHE
//
//  Created by AWL on 2021/11/2.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEUIKit.FSPagerViewCell
import UIKit
import class SiSYPHEUIKit.FSPagerView

class TravelCustomTopicScaleCell: FSPagerViewCell {
    
    public override init(frame: CGRect) {
        super.init(frame: frame)
        commonInit()
    }
    
    public required init?(coder aDecoder: NSCoder) {
        super.init(coder: aDecoder)
        commonInit()
    }
    
    open override var isHighlighted: Bool {
        get {
            return false
        }
        set {// swiftlint:disable:this unused_setter_value
            return
        }
    }
    
    open override var isSelected: Bool {
        get {
            return false
        }
        set {// swiftlint:disable:this unused_setter_value
            return
        }
        
    }
    
    lazy var nameLbl: UILabel = {
        let view = UILabel()
        view.font = UIFont.systemFont(ofSize: 15)
        view.textColor = UIColor.black
        view.textAlignment = .center
        return view
    }()
    
    lazy var bottomMaskView = UIView().then { view in
        view.backgroundColor  = UIColor.adapterColor("#939393",0.44)
    }
    
    lazy var topIMGView = UIImageView.init(image: R.image.store_travel_topic_line())
    
    func commonInit() {
        contentView.layer.shadowOffset = CGSize.zero
        contentView.layer.shadowColor = UIColor.clear.cgColor
        contentView.layer.cornerRadius = 0.0
        contentView.layer.shadowRadius = 0.0
        contentView.layer.shadowOpacity = 0.00
        
        textLabel?.isHidden = true
        textLabel?.superview?.isHidden = true
        contentView.addSubview(nameLbl)
        nameLbl.snp.makeConstraints { make in
            make.centerY.centerX.equalToSuperview()
        }
        
        
        contentView.addSubview(topIMGView)
        topIMGView.snp.makeConstraints { make in
            make.top.left.right.equalToSuperview()
            make.height.equalTo(7)
        }
        
        
        contentView.addSubview(bottomMaskView)
        bottomMaskView.snp.makeConstraints { make in
            make.width.equalTo(0.5)
            make.height.equalTo(8)
            make.centerX.equalToSuperview()
            make.bottom.equalToSuperview()
        }
        
        
    }
}
