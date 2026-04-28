//
//  HorizontalScrollStoreCell.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/12/24.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin
import UIKit

class HorizontalScrollStoreCell: UICollectionViewCell {
    
    static var cellSize: CGSize = CGSize(width: QWidthScreen, height: QWidthScreen * 101 / 343)
    
    var isOpenLocate = true
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        
        setUI()
    }
    
    var modelTuple: (StoreInfoModel, Int) = (StoreInfoModel(), 0) {
        didSet {
            let model = modelTuple.0
            
            self.nameLabel.text = model.showName
            self.addressLabel.text = model.cityAddressName + model.areaAddressName + model.addressDetail
            self.storeLabelView.model = model
            
            if model.distance < 1 && model.distance >= 0.01 {
                self.distanceLabel.text =  "\(model.distance * 1000)" + "m"
            } else if model.distance < 0.01 && model.distance >= 0 {
                self.distanceLabel.text = "<10m"
            } else if model.distance >= 1 {
                self.distanceLabel.text = String(format: "%.1f", model.distance) + "km"
            }
            
            if model.distance < 0 || model.distance == 999999 || self.isOpenLocate == false {  //没有地址
                self.updateConsPrompt()
            } else {
                self.updateConsPromptAndDistance()
            }
        }
    }
    
    /// 进店看看
    func updateConsPrompt() {
        self.promptLabel.snp.remakeConstraints { (maker) in
            maker.centerX.equalTo(containerView.snp.right).offset(-38)
            maker.centerY.equalToSuperview()
        }
        self.distanceLabel.isHidden = true
        self.nearestLabel.isHidden = true
    }
    
    /// 进店看看 千米
    func updateConsPromptAndDistance() {
        self.promptLabel.snp.remakeConstraints { (maker) in
            maker.centerX.equalTo(containerView.snp.right).offset(-38)
            maker.centerY.equalToSuperview().offset(-10)
        }
        
        self.distanceLabel.snp.remakeConstraints { (maker) in
            maker.centerX.equalTo(promptLabel)
            maker.centerY.equalToSuperview().offset(10)
        }
        
        self.distanceLabel.isHidden = false
        self.nearestLabel.isHidden = true
    }
    
    ///进店看看 距离最近 -- 横滑不需要这个
    func updateConsNearest() {
        self.distanceLabel.snp.remakeConstraints { (maker) in
            maker.centerX.equalTo(containerView.snp.right).offset(-38)
            maker.centerY.equalToSuperview()
        }
        
        self.promptLabel.snp.remakeConstraints { (maker) in
            maker.bottom.equalTo(distanceLabel.snp.top).offset(-2)
            maker.centerX.equalTo(distanceLabel)
        }
        
        self.nearestLabel.snp.remakeConstraints { (maker) in
            maker.top.equalTo(distanceLabel.snp.bottom).offset(2)
            maker.centerX.equalTo(distanceLabel)
        }
        self.distanceLabel.isHidden = false
        self.nearestLabel.isHidden = false
    }
    
    func setUI() {
        contentView.addSubview(containerView)
        self.containerView.addSubviews([
            self.nameLabel, self.addressIMG, self.addressLabel,
            self.storeLabelView, self.lineView, self.promptLabel, self.distanceLabel, self.nearestLabel,
            self.navigationButton,
        ])
        
        self.containerView.snp.makeConstraints { (maker) in
            maker.left.equalTo(kMargin)
            maker.right.equalTo(-kMargin)
            maker.top.equalTo(8)
            maker.bottom.equalTo(-12)
        }
        
        self.nameLabel.snp.makeConstraints { (maker) in
            maker.left.top.equalToSuperview().offset(12)
            maker.right.equalTo(-75)
        }
        
        self.addressIMG.snp.makeConstraints { (maker) in
            maker.top.equalTo(nameLabel.snp.bottom).offset(8)
            maker.width.height.equalTo(14)
            maker.left.equalTo(nameLabel)
        }
        
        self.addressLabel.snp.makeConstraints { (maker) in
            maker.centerY.equalTo(addressIMG)
            maker.left.equalTo(addressIMG.snp.right).offset(4)
            maker.right.equalTo(nameLabel).offset(-12)
        }
        
        self.storeLabelView.snp.makeConstraints { (maker) in
            maker.top.equalTo(addressIMG.snp.bottom).offset(10)
            maker.left.equalTo(nameLabel)
            maker.height.equalTo(16)
            maker.width.equalTo(220)
            maker.bottom.equalTo(-kMargin)
        }
        
        self.lineView.snp.makeConstraints { (maker) in
            maker.right.equalTo(-76)
            maker.height.equalTo(66)
            maker.width.equalTo(0.5)
            maker.centerY.equalToSuperview()
        }
        
        self.distanceLabel.snp.makeConstraints { (maker) in
            maker.centerX.equalTo(containerView.snp.right).offset(-38)
            maker.centerY.equalToSuperview()
        }
        
        self.promptLabel.snp.makeConstraints { (maker) in
            maker.bottom.equalTo(distanceLabel.snp.top).offset(-2)
            maker.centerX.equalTo(distanceLabel)
        }
        
        self.nearestLabel.snp.makeConstraints { (maker) in
            maker.top.equalTo(distanceLabel.snp.bottom).offset(2)
            maker.centerX.equalTo(distanceLabel)
        }
        
        self.navigationButton.snp.makeConstraints { make in
            make.left.equalTo(lineView.snp.right)
            make.top.trailing.bottom.equalToSuperview()
        }
        containerView.addShadow(ofColor: .black, radius: 8, offset: CGSize(width: 0, height: 1), opacity: 0.07)
    }
    
    // MARK: Properties
    lazy var containerView = UIView().then { (view) in
        view.backgroundColor = .white
        view.cornerRadius = 8
    }
    
    lazy var nameLabel = UILabel().then { (label) in
        label.text = "西西弗全球概念店"
        label.textColor = .black
        label.font = .xSemibold(14)
    }
    
    lazy var addressIMG = UIImageView(
        image: EFIconFontSisypheTool.imageIconFont(EFIconFontSisyphe.iconLocate, 14, .x999999))
    
    lazy var addressLabel = UILabel().then { (label) in
        label.text = "瑞天路56号企业天地4号楼"
        label.textColor = .x999999
        label.textAlignment = .left
        label.font = .xRegular(12)
    }
    
    /// 店铺标签
    lazy var storeLabelView = StoreLabelView().then { (view) in
        view.type = .home
    }
    
    lazy var lineView = UIView().then { (view) in
        view.backgroundColor = .adapterColor("#ECECEC")
    }
    
    lazy var promptLabel = UILabel().then { (label) in
        label.text = "进店看看"
        label.textColor = .x046626
        label.textAlignment = .center
        label.font = .xMedium(12)
    }
    
    lazy var navigationButton = UIButton().then { button in
        button.setImage(R.image.storeButtonNavigation(), for: .normal)
        button.isUserInteractionEnabled = false
        button.isHidden = true
    }
    
    lazy var distanceLabel = UILabel().then { (label) in
        label.text = "100.0km"
        label.textColor = .x999999
        label.textAlignment = .center
        label.font = .xRegular(12)
    }
    
    lazy var nearestLabel = UILabel().then { (label) in
        label.text = "距离最近"
        label.textColor = .black
        label.textAlignment = .center
        label.font = .xRegular(10)
    }
    
}


