//
//  StoreLabelView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/3/16.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit


enum StoreLabelViewType:Int {
    case home, detail, travelCustom
}

class StoreLabelView: UIView {
    var model = StoreInfoModel() {
        didSet {
            //"绿标店"
            self.storeLable.text = model.stationTypeText
            self.storeLable.borderWidth = 0.5
            //"3年老店"
            self.stationLable.text = model.stationLvText
            self.stationLable.borderWidth = 0.5
            self.stationType = model.stationType
            if model.stationTypeText.count <= 0 {
                self.storeLable.isHidden = true
            } else {
                self.storeLable.isHidden = false
            }
            
            if model.stationLvText.count <= 0 {
                self.stationLable.isHidden = true
            } else {
                self.stationLable.isHidden = false
            }
            
            //本期移除
            self.activeLable.isHidden = !model.isActivity
            
            if self.type == .home {
                self.storeLable.snp.remakeConstraints { (make) in
                    make.left.top.bottom.equalToSuperview()
                }
                
                self.stationLable.snp.remakeConstraints { (make) in
                    make.left.equalTo(storeLable.snp.right).offset(5)
                    make.top.bottom.equalToSuperview()
                }
                
                self.activeLable.snp.makeConstraints { make in
                    make.left.equalTo(stationLable.snp.right).offset(5)
                    make.top.bottom.equalToSuperview()
                }
                
                if model.stationTypeText.count <= 0 {
                    self.stationLable.snp.remakeConstraints { (make) in
                        make.left.top.bottom.equalToSuperview()
                    }
                    
                    self.activeLable.snp.remakeConstraints { make in
                        make.left.equalTo(storeLable.snp.right).offset(5)
                        make.top.bottom.equalToSuperview()
                    }
                    
                }
                
                
            } else if self.type == .travelCustom {
                self.storeLable.snp.remakeConstraints { (make) in
                    make.left.top.bottom.equalToSuperview()
                }
                self.stationLable.snp.remakeConstraints { (make) in
                    make.left.equalTo(storeLable.snp.right).offset(8)
                    make.top.bottom.equalToSuperview()
                }
                if model.stationTypeText.count <= 0 {
                    self.stationLable.snp.remakeConstraints { (make) in
                        make.left.top.bottom.equalToSuperview()
                    }
                }
                
            }
            
            
            self.setNeedsLayout()
        }
    }
    
    var stationType: StoreLogoType = .green {
        didSet {
            let color = self.model.stationTypeColor
            self.storeLable.textColor = color
            self.storeLable.borderColor = color
            if self.type == .travelCustom {
                self.storeLable.textColor = UIColor.adapterColor("#4873B1")
                self.storeLable.borderColor = UIColor.adapterColor("#4873B1")
            }
        }
    }
    
    var type: StoreLabelViewType = .home {
        didSet {
            switch type {
            case .home:
                storeLable.font = .xRegular(10)
                stationLable.font = .xRegular(10)
                
            case .detail, .travelCustom:
                storeLable.font = .xRegular(12)
                stationLable.font = .xRegular(12)
                storeLable.backgroundColor = .clear
                stationLable.backgroundColor = .clear
                stationLable.textInsets = UIEdgeInsets(top: 3, left: 12, bottom: 3, right: 12)
            }
            self.setNeedsLayout()
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
        self.viewLayout()
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        self.storeLable.si.viewRadius(self.storeLable.height/2.0)
        self.stationLable.si.viewRadius(self.stationLable.height/2.0)
        self.activeLable.si.viewRadius(self.activeLable.height/2.0)
        if self.type == .detail {
            let stationLableWidth = max(80,  self.stationLable.frame.width)
            
            if model.stationLvText.count <= 0 {
                self.storeLable.snp.remakeConstraints { (make) in
                    make.centerX.equalToSuperview()
                    make.width.equalTo(80)
                    make.top.bottom.equalToSuperview()
                }
            } else if model.stationTypeText.count <= 0 {
                self.stationLable.snp.remakeConstraints { (make) in
                    make.centerX.equalToSuperview()
                    make.width.equalTo(stationLableWidth)
                    make.top.bottom.equalToSuperview()
                }
            } else {
                self.storeLable.snp.remakeConstraints { (make) in
                    make.top.bottom.equalToSuperview()
                    make.width.equalTo(80)
                    make.right.equalTo(self.snp.centerX).offset(-4)
                }
                self.stationLable.snp.remakeConstraints { (make) in
                    make.width.equalTo(stationLableWidth)
                    make.top.bottom.equalToSuperview()
                    make.left.equalTo(self.snp.centerX).offset(4)
                }
            }
        }
    }
    
    func viewLayout() {
        self.backgroundColor = .clear
        self.addSubview(self.storeLable)
        self.addSubview(self.stationLable)
        self.addSubview(self.activeLable)
        self.storeLable.snp.makeConstraints { (make) in
            make.left.top.bottom.equalToSuperview()
        }
        
        self.stationLable.snp.makeConstraints { (make) in
            make.left.equalTo(storeLable.snp.right).offset(10)
            make.top.bottom.equalToSuperview()
        }
        
        self.activeLable.snp.makeConstraints { (make) in
            make.left.equalTo(stationLable.snp.right).offset(10)
            make.top.bottom.equalToSuperview()
        }
    }
    
    lazy var storeLable = PaddingLabel().then { (label) in
        label.text = ""
        label.textColor = UIColor.adapterColor("#C9A063")
        label.backgroundColor = UIColor.white
        label.font = .xRegular(12)
        label.layer.borderColor = UIColor.adapterColor("#C9A063").cgColor
        label.layer.borderWidth = 0
        label.textAlignment = .center
        label.textInsets = UIEdgeInsets(top: 3, left: 6, bottom: 3, right: 6)
    }
    
    lazy var stationLable = PaddingLabel().then { (label) in
        label.text = ""
        label.textColor = UIColor.xD7A462
        label.backgroundColor = UIColor.white
        label.font = .xRegular(12)
        label.layer.borderColor = UIColor.xD7A462.cgColor
        label.layer.borderWidth = 0
        label.textAlignment = .center
        label.textInsets = UIEdgeInsets(top: 3, left: 6, bottom: 3, right: 6)
    }
    
    lazy var activeLable = PaddingLabel().then { (label) in
        label.text = "活动进行中"
        label.textColor = .x046626
        label.backgroundColor = UIColor.adapterColor("#E5EFE9")
        label.font = .xRegular(10)
        label.layer.borderColor = UIColor.xD7A462.cgColor
        label.layer.borderWidth = 0
        label.textAlignment = .center
        label.textInsets = UIEdgeInsets(top: 3, left: 6, bottom: 3, right: 6)
    }
}

