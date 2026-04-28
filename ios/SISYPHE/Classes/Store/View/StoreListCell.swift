//
//  StoreListCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/11/23.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import SnapKit
import SwifterSwift
import Then
import UIKit


class StoreListCell: UICollectionViewCell {
    
    lazy var nameLabel = UILabel().then { (label) in
        label.font = .xMedium(14)
        label.textColor = .black
        label.text = "重庆三峡广场店"
        label.setContentHuggingPriority(.defaultLow, for: .horizontal)
    }
    
    lazy var nearestLabel = UILabel().then { (label) in
        label.font = .xRegular(9)
        label.textColor = .x046626
        label.text = "距离最近"
        label.textAlignment = .center
    }
    
    lazy var addressLabel = UILabel().then { (label) in
        label.font = .xLight(12)
        label.textColor = .x666666
        label.numberOfLines = 0
        label.lineBreakMode = .byCharWrapping
    }
    
    lazy var phoneLabel = UILabel().then { (label) in
        label.font = .xLight(12)
        label.textColor = .x666666
    }
    
    lazy var navigationButton = UIButton().then { (button) in
        button.setImage(R.image.storeButtonNavigation(), for: .normal)
        button.isUserInteractionEnabled = false
        button.imageEdgeInsets = UIEdgeInsets(top: -5, left: 0, bottom: 5, right: 0)
    }
    
    let addressIcon = UIImageView(
        image: EFIconFontSisypheTool.imageIconFont(EFIconFontSisyphe.iconLocate, 14, .x666666))
    let phoneIcon = UIImageView(
        image: EFIconFontSisypheTool.imageIconFont(EFIconFontSisyphe.iconPhone, 14, .x666666))
    
    let seperator = UIView().then { (view) in
        view.backgroundColor = .xF0F0F0
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        self.contentView.backgroundColor = .white
        self.contentView.cornerRadius = 8
        self.contentView.addSubviews([
            self.nameLabel, self.addressLabel, self.phoneLabel,
            self.navigationButton, self.nearestLabel, self.seperator,
            self.phoneIcon, self.addressIcon,
        ])
        
        self.navigationButton.snp.makeConstraints { (maker) in
            maker.top.trailing.bottom.equalToSuperview()
            maker.width.equalTo(56)
        }
        
        self.seperator.snp.makeConstraints { (maker) in
            maker.top.equalToSuperview().offset(16)
            maker.bottom.equalToSuperview().offset(-16)
            maker.width.equalTo(0.5)
            maker.right.equalTo(self.navigationButton.snp.left)
        }
        
        self.nameLabel.snp.makeConstraints { (maker) in
            maker.leading.top.equalToSuperview().offset(12)
        }
        
        self.nearestLabel.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(self.navigationButton)
            maker.centerY.equalTo(self.navigationButton).offset(18)
        }
        
        self.phoneIcon.snp.makeConstraints { maker in
            maker.width.height.equalTo(14)
            maker.left.equalTo(self.nameLabel)
            maker.top.equalTo(self.nameLabel.snp.bottom).offset(6)
        }
        
        self.phoneLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.phoneIcon.snp.right).offset(4)
            maker.right.equalTo(self.seperator.snp.left).offset(-12)
            maker.top.equalTo(self.phoneIcon).offset(-1.5)
        }
        
        self.addressIcon.snp.makeConstraints { maker in
            maker.width.height.equalTo(14)
            maker.left.equalTo(self.nameLabel)
            maker.top.equalTo(self.nameLabel.snp.bottom).offset(26)
        }
        
        self.addressLabel.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(self.phoneLabel)
            maker.top.equalTo(self.addressIcon).offset(-1.5)
        }
    }
    
    func config(keywords: String, currentCity: String, model: StoreInfoModel, indexPath: IndexPath) {
        if LocationManager.instance.status == .located &&
            currentCity == LocationManager.instance.currentCity {
            self.nearestLabel.isHidden = false
            if indexPath.item == 0 {
                self.nearestLabel.font = .xMedium(9)
                self.nearestLabel.textColor = .x046626
                self.nearestLabel.text = "距离最近"
            } else {
                self.nearestLabel.font = .xRegular(9)
                self.nearestLabel.textColor = .x999999
                self.nearestLabel.text = model.displayDistance
            }
        } else {
            self.nearestLabel.isHidden = true
        }
        
        if model.showPhone.isEmpty {
            self.phoneIcon.isHidden = true
            self.phoneLabel.isHidden = true
            self.addressIcon.snp.updateConstraints { maker in
                maker.top.equalTo(self.nameLabel.snp.bottom).offset(6)
            }
        } else {
            self.phoneIcon.isHidden = false
            self.phoneLabel.isHidden = false
            self.addressIcon.snp.updateConstraints { maker in
                maker.top.equalTo(self.nameLabel.snp.bottom).offset(26)
            }
        }
        
        if keywords.count > 0, let range = model.showName.range(of: keywords) {
            let nsRange = model.showName.si.nsRange(from: range)
            let attributedContent = NSMutableAttributedString(string: model.showName)
            attributedContent.addAttribute(.foregroundColor, value: UIColor.xC50000, range: nsRange)
            self.nameLabel.attributedText = attributedContent
        } else {
            self.nameLabel.text = model.showName
        }
        self.addressLabel.text =
        "\(model.cityAddressName)\(model.areaAddressName)\(model.addressDetail)"
        self.phoneLabel.text = "\(model.showPhone)"
    }
    
    class func cellSize(_ storeInfo: StoreInfoModel) -> CGSize {
        var height: CGFloat = 40
        let address =
        "\(storeInfo.cityAddressName)\(storeInfo.areaAddressName)\(storeInfo.addressDetail)"
        let addressHeight = NSString(string: address).boundingRect(
            with: CGSize(width: QWidthScreen - 154, height: .greatestFiniteMagnitude),
            options: [.usesFontLeading, .usesLineFragmentOrigin],
            attributes: [.font: UIFont.xLight(12)],
            context: nil
        ).height
        height += addressHeight
        if !storeInfo.showPhone.isEmpty {
            height += (6 + 17)
        }
        height += 12
        return CGSize(width: QWidthScreen - 56, height: height)
    }
}
