//
//  GoodCardShareView.swift
//  SISYPHE
//
//  Created by awl on 2023/3/1.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import Kingfisher
import UIKit
import SnapKit
import Then


class GoodCardShareView: UIView {

    static let height: CGFloat = 599
    
    // MARK: - Lifecycle
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .clear
        self.addSubviews([backgroundView, contentView, qrCodeView, avatarImageView, self.nameLabel])
        contentView.addSubviews([shadowView, bookTitleLabel, bookAuthorLabel, bookDescriptionLabel])

        shadowView.addSubview(bookImageView)
        self.addSubview(qrCodeView)

        // Layout
        backgroundView.snp.makeConstraints {
            $0.edges.equalToSuperview()
        }
        
        contentView.snp.makeConstraints { make in
            make.width.equalTo(contentSize.width)
            make.height.equalTo(contentSize.height)
            make.top.equalTo(52)
            make.centerX.equalToSuperview()
        }
        
        avatarImageView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.centerY.equalTo(contentView.snp.top)
            make.width.height.equalTo(40)
        }
        
        nameLabel.snp.makeConstraints { make in
            make.top.equalTo(avatarImageView.snp.bottom).offset(12)
            make.left.equalTo(contentView).offset(10)
            make.right.equalTo(contentView).offset(-10)
        }
        
        if SiSYPHEAuth.isSignIn {
            avatarImageView.isHidden = false
            nameLabel.isHidden = false
            
            let gender = PersonalInfo.instance.genderType
            let avatarPlaceholder = gender == .female ? R.image.pld_avatar_female() : R.image.pld_avatar_male()
            avatarImageView.si.loadImagePath(path: PersonalInfo.instance.avatarUrl, placeholder: avatarPlaceholder)
            
            
        } else {
            avatarImageView.isHidden = true
            nameLabel.isHidden = true
        }
        
        
        bookImageView.snp.makeConstraints {
            $0.edges.equalToSuperview()
        }
        
        shadowView.snp.makeConstraints {
            if SiSYPHEAuth.isSignIn {
                $0.top.equalTo(73)
            } else {
                $0.top.equalTo(76)
            }
            $0.size.equalTo(kShadowSize)
            $0.centerX.equalToSuperview()
        }
        bookTitleLabel.setContentHuggingPriority(.required, for: .vertical)
        bookTitleLabel.snp.makeConstraints {
            $0.left.equalToSuperview().offset(20)
            $0.right.equalToSuperview().offset(-20)
            $0.top.equalTo(bookImageView.snp.bottom).offset(22)
        }
        bookAuthorLabel.setContentHuggingPriority(.required, for: .vertical)
        bookAuthorLabel.snp.makeConstraints {
            $0.left.equalToSuperview().offset(20)
            $0.right.equalToSuperview().offset(-20)
            $0.top.equalTo(bookTitleLabel.snp.bottom).offset(12)
        }
        
        bookDescriptionLabel.setContentHuggingPriority(.required, for: .vertical)
        bookDescriptionLabel.snp.makeConstraints {
            $0.left.equalToSuperview().offset(20)
            $0.right.equalToSuperview().offset(-20)
            $0.top.equalTo(bookAuthorLabel.snp.bottom).offset(8)
            
        }
        
        qrCodeView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(ShareKitQrCodeView.height)
        }
        
        shadowView.addShadow(
            ofColor: UIColor.adapterColor("#7C7C7C", 0.8), radius: 4, offset: CGSize(width: 2, height: 2), opacity: 1)
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        self.shadowView.layer.shadowPath = UIBezierPath(rect: self.shadowView.bounds).cgPath
        self.gradientLayer.frame = CGRect(x: 0, y: 0, width: contentSize.width, height: contentSize.height)
    }
    
    lazy var contentSize = CGSize(width: 327, height: 437)
    
    required init?(coder aDecoder: NSCoder) {
        super.init(coder: aDecoder)
    }
    
    var spuOnlyPosterImageHeight = 599.0
    // MARK: - Setter
    var shareModel: ShareModel? {
        willSet {
            
            if let spuOnlyPosterImage = newValue?.spuOnlyPosterImage, spuOnlyPosterImage {
                
                if let url = URL(string: newValue?.posterImg) {
                    KingfisherManager.shared.retrieveImage(with: url) { result in
                        switch result {
                        case .success(let imageResult):
                            
                            let image = imageResult.image
                            
                            let realWidth = QWidthScreen

                            let realHeight = image.size.height * realWidth / image.size.width
                            self.spuOnlyPosterImageHeight = realHeight
                        default:
                            break
                        }
                    }
                }
                
                self.addSubview(spuOnlyPosterImageView)
                spuOnlyPosterImageView.si.loadImagePath(path: newValue?.posterImg)
                spuOnlyPosterImageView.snp.remakeConstraints { make in
                    make.left.right.top.equalTo(0)
                    make.bottom.equalTo(0)
                }
            }
            
            //默认值
            let type = QData.fetchProdctDetailbackColor(url: newValue?.coverImage)
            let colors = QTools.bookDetailTopColorsType(type: type)
            if colors.count >= 3 {
                if let startColor = colors.first as? UIColor, let endColor = colors[1] as? UIColor {
                    self.updateBackgoundColors(colors: [startColor.cgColor, endColor.cgColor])
                }
            }
            
            backgroundView.si.loadImagePath(path: newValue?.coverImage)
            bookImageView.si.loadBookImagePath(path: newValue?.coverImage)
            
            var appShowName = newValue?.title ?? ""
            appShowName = appShowName.replacingOccurrences(of: "《", with: "")
            appShowName = appShowName.replacingOccurrences(of: "》", with: "")
            let title = appShowName
            let author = newValue?.authorNationalityStr ?? ""
            let afterTitleStr = title.trimmingCharacters(in: CharacterSet.whitespaces)
            let afterAuthoreStr = author.trimmingCharacters(in: CharacterSet.whitespaces)
            bookTitleLabel.text = afterTitleStr
            if afterAuthoreStr.count > 0 {
                bookAuthorLabel.text = afterAuthoreStr
            } else {
                bookAuthorLabel.text = newValue?.press ?? ""
            }
            if newValue?.spuType == 3 && newValue?.spuType != nil {
                bookDescriptionLabel.isHidden = false
                rippleImageView.image = R.image.good_share_life_bg()
                nameLabel.text = "\(PersonalInfo.instance.name) 推荐了一件好物"
                shadowView.snp.remakeConstraints {
                    if SiSYPHEAuth.isSignIn {
                        $0.top.equalTo(73+16)
                    } else {
                        $0.top.equalTo(76+16)
                    }
                    $0.size.equalTo(kLifeShadowSize)
                    $0.centerX.equalToSuperview()
                }
            } else {
                bookDescriptionLabel.isHidden = true
                rippleImageView.image = R.image.good_share_book_bg()
                nameLabel.text = "\(PersonalInfo.instance.name) 推荐了一本好书"
                shadowView.snp.remakeConstraints {
                    if SiSYPHEAuth.isSignIn {
                        $0.top.equalTo(73)
                    } else {
                        $0.top.equalTo(76)
                    }
                    $0.size.equalTo(kShadowSize)
                    $0.centerX.equalToSuperview()
                }
            }

            bookDescriptionLabel.text = newValue?.shareDigest

            self.qrCodeView.shareDateStr = newValue?.shareUrl
            
            self.layoutIfNeeded()
            
        }
    }
    
    let kShadowSize = CGSize(width: 142, height: 213)
    let kLifeShadowSize = CGSize(width: 180, height: 180)
    // MARK: - Getter

    lazy var contentView = UIView().then { view in
        view.cornerRadius = 16.0
        view.layer.addSublayer(gradientLayer)
        
        view.addSubview(self.rippleImageView)
        rippleImageView.snp.makeConstraints { make in
            make.left.top.right.equalToSuperview()
        }
        
    }
    
    lazy var rippleImageView = UIImageView()
    
    lazy var gradientLayer = CAGradientLayer().then { (layer) in
        layer.startPoint = CGPoint(x: 0.72, y: 0)
        layer.endPoint = CGPoint(x: 0.58, y: 1)
    }
    
    func updateBackgoundColors(colors: [CGColor]?) {
        if colors != nil {
            self.gradientLayer.colors = colors
            self.setNeedsLayout()
        }
    }
    
    lazy var nameLabel = UILabel().then { (label) in
        label.font = .xRegular(12)
        label.textColor = .adapterColor("#3C4D57")
        label.isHidden = true
        label.textAlignment = .center
    }
    
    lazy var avatarImageView = UIImageView(image: R.image.pld_avatar_male()).then { (imageView) in
        imageView.backgroundColor = .white
        imageView.contentMode = .scaleAspectFill
        imageView.cornerRadius = 20
        imageView.borderColor = UIColor.adapterColor("#FFFFFF", 1)
        imageView.borderWidth = 0.5

    }
    
    private lazy var backgroundView = UIImageView().then { imageView in
        imageView.isUserInteractionEnabled = true
        let blurView = imageView.si.addCoverBlur()
        blurView.si.addGradientColor(colors: [UIColor(white: 0, alpha: 0.5).cgColor, UIColor.black.cgColor],
                                      locations: [0, 1], start: CGPoint(x: 0.5, y: 0.04),
                                      end: CGPoint(x: 1, y: 1))
        blurView.backgroundColor = .xBlack(0.4)
        
//        let coverView = UIView()
//        coverView.backgroundColor = .adapterColor("#000000", 0.3)
//        coverView.tag = 102
//        imageView.addSubview(coverView)
//        coverView.snp.makeConstraints { make in
//            make.edges.equalToSuperview()
//        }
    }

    private lazy var bookImageView = ImageCommodityView().then {
        $0.si.viewRadius(4)
    }
    
    private lazy var spuOnlyPosterImageView = UIImageView().then {
        $0.backgroundColor = UIColor.white
        $0.contentMode = .scaleAspectFill
    }
    
    private lazy var shadowView = UIView()
    
    private lazy var bookTitleLabel = UILabel().then {
        $0.textAlignment = .center
        $0.textColor = .xBlack(0.85)
        $0.font = .sBold20
        $0.numberOfLines = 2
    }
    
    private lazy var bookAuthorLabel = UILabel().then {
        $0.textAlignment = .center
        $0.textColor = .x7A7A7A
        $0.font = .xRegular(12)
    }
    
    private lazy var bookDescriptionLabel = UILabel().then {
        $0.textColor = .x7A7A7A
        $0.font = .xLight(14)
        $0.numberOfLines = 2
        $0.si.lineHeight(22)
        $0.lineBreakMode = .byTruncatingTail
        $0.textAlignment = .center
    }
    
    lazy var qrCodeView = ShareKitQrCodeView().then { codeView in
        codeView.type = .goods
    }

}
