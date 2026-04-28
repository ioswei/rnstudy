//
//  BlockbusterDetailShareView.swift
//  SISYPHE
//
//  Created by awl on 2023/10/7.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin
import UIKit
import Then
import SnapKit


class BlockbusterDetailShareView: UIView {

    // 577 - 335 + QWidthScreen - 40
    var viewHight: CGFloat = 0
    
    // MARK: - Lifecycle
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .white
        
        self.addSubview(bookImageView)
        self.addSubviews([nameLabel, avatarImageView, tipLabel, bookDescriptionLabel, qrCodeView])

        
        bookImageView.snp.makeConstraints { make in

            make.left.right.equalToSuperview()
            make.height.equalTo(QWidthScreen)
            make.top.equalToSuperview()
        }
        
        // Layout
        avatarImageView.snp.makeConstraints { make in
            make.width.height.equalTo(40)
            make.top.equalTo(bookImageView.snp.bottom).offset(16)
            make.left.equalTo(kMargin)
        }
        
        nameLabel.snp.makeConstraints { make in
            make.left.equalTo(avatarImageView.snp.right).offset(8)
            make.top.equalTo(avatarImageView).offset(2)
        }
        
        tipLabel.snp.makeConstraints { make in
            make.left.equalTo(nameLabel)
            make.top.equalTo(nameLabel.snp.bottom).offset(1)
        }
         

        qrCodeView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(ShareKitQrCodeView.height)
        }
        
        
        bookDescriptionLabel.snp.makeConstraints {
            $0.left.equalTo(16)
            $0.right.equalTo(-16)
            
            if SiSYPHEAuth.isSignIn {
                $0.top.equalTo(avatarImageView.snp.bottom).offset(18)
            } else {
                $0.top.equalTo(bookImageView.snp.bottom).offset(18)
            }
            
        }
        
        if SiSYPHEAuth.isSignIn {
            avatarImageView.isHidden = false
            nameLabel.isHidden = false
            tipLabel.isHidden = false
            
            let gender = PersonalInfo.instance.genderType
            let avatarPlaceholder = gender == .female ? R.image.pld_avatar_female() : R.image.pld_avatar_male()
            avatarImageView.si.loadImagePath(path: PersonalInfo.instance.avatarUrl, placeholder: avatarPlaceholder)
            nameLabel.text = PersonalInfo.instance.name
            
        } else {
            avatarImageView.isHidden = true
            nameLabel.isHidden = true
            tipLabel.isHidden = true
        }

    }
    

    func refreshLayout() {
        self.setNeedsLayout()
        self.layoutIfNeeded()
        self.viewHight = self.bookDescriptionLabel.frame.maxY + ShareKitQrCodeView.height + 18
        debugPrint(":::::::::\(self.viewHight)")
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
    }
    
    required init?(coder aDecoder: NSCoder) {
        super.init(coder: aDecoder)
    }
    
    // MARK: - Setter
    var shareModel: ShareModel? {
        willSet {
            
            self.qrCodeView.shareDateStr = newValue?.shareUrl
            if let model = newValue?.blockbusterDetailShareModel {
                bookImageView.si.sLoadImageUrlString(path: model.posterImageUrl)
                bookDescriptionLabel.text = model.posterDesc
            }
            
            self.layoutIfNeeded()
            
        }
    }
    
    // MARK: - Getter

    private lazy var bookImageView = UIImageView()

    private lazy var tipLabel = UILabel().then {
        $0.isHidden = true
        $0.text = "推荐了一件好物"
        $0.textAlignment = .left
        $0.textColor = .x999999
        $0.font = .xMedium(12)
    }
    
    private lazy var bookDescriptionLabel = UILabel().then {
        $0.textColor = UIColor.black
        $0.font = .xMedium(18)
        $0.numberOfLines = 2
        $0.si.lineHeight(24)
        $0.lineBreakMode = .byTruncatingTail
        $0.textAlignment = .left
    }
    
    lazy var qrCodeView = ShareKitQrCodeView().then { codeView in
        codeView.type = .blockbusterDetail
    }
    
    lazy var avatarImageView = UIImageView(image: R.image.pld_avatar_male()).then { (imageView) in
        imageView.backgroundColor = .white
        imageView.contentMode = .scaleAspectFill
        imageView.cornerRadius = 20
        imageView.borderColor = UIColor.adapterColor("#FFFFFF", 1)
        imageView.borderWidth = 0.5
        imageView.isHidden = true
    }
    
    lazy var nameLabel = UILabel().then { (label) in
        label.font = .xMedium(13)
        label.textColor =  UIColor.black
        label.isHidden = true
        label.textAlignment = .left
    }

}
