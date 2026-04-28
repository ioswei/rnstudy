//
//  ReadActivityMutiView.swift
//  SISYPHE
//
//  Created by awl on 2023/3/27.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import Kingfisher
import UIKit


class ReadActivityMutiView: UIView {

    var model: ReviewExcerptListModel = ReviewExcerptListModel() {
        didSet {
            
            let name = model.reviewUser.nickName
            let gender = model.reviewUser.genderType
            let avatarPlaceholder = gender == .female ? R.image.pld_avatar_female() : R.image.pld_avatar_male()
            avatarImageView.si.loadImagePath(path: model.reviewUser.avatarUrl, placeholder: avatarPlaceholder)
            nameLabel.text = name
            IdIconView.si.loadImagePath(path: model.reviewUser.officialIdentityImageUrl)
            IdIconView.isHidden = model.reviewUser.officialIdentityImageUrl.count == 0
            
            let leftName = "#\(model.readBookInfo.activityTitle) "
            let rightName = model.readBookInfo.remarks
            let attributedName = NSMutableAttributedString(string: "\(leftName)\(rightName)")
            let paragraphStyle = NSMutableParagraphStyle()
            paragraphStyle.lineSpacing = 4
            let attributes: [NSAttributedString.Key: Any] = [.font: UIFont.xSemibold(15), .foregroundColor: UIColor.adapterColor("#C5B378"),.paragraphStyle: paragraphStyle]
            
            let attributesParagraph: [NSAttributedString.Key: Any] = [.paragraphStyle: paragraphStyle]
            
            attributedName.addAttributes(attributes, range: NSRange(location: 0,
                                                                    length: leftName.count))
            attributedName.addAttributes(attributesParagraph, range:  NSRange(location: 0,
                                                                      length: leftName.count + rightName.count))
            self.briefLabel.attributedText = attributedName
            
            
            var urlString = model.readBookInfo.bookListImage
            if urlString.containsChineseCharacters {
                urlString = urlString.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed) ?? ""
            }
            if let url = URL(string: urlString) {
                KingfisherManager.shared.retrieveImage(with: url) { result in
                    switch result {
                    case .success(let imageResult):
                        
                        let image = imageResult.image
                        
                        var realWidth = self.kImageWidth
                        if self.model.readBookInfo.goodsInfos.count <= 1 {
                            realWidth = 112.0
                        }

                        let realHeight = image.size.height * realWidth / image.size.width
                        self.briefImageView.image = image
                        self.briefImageView.snp.updateConstraints { make in
                            make.height.equalTo(realHeight)
                            make.width.equalTo(realWidth)
                        }
                        self.refreshLayout()
                    default:
                        break
                    }
                }
            }
            
            self.qrCodeView.shareDateStr = model.readBookInfo.shareUrl

            self.refreshLayout()
            
        }
    }
    
    var viewHight: CGFloat = 0.0
    
    func refreshLayout() {
        
        self.cardView.snp.updateConstraints { make in
            make.height.equalTo(self.briefImageView.frame.maxY + 24)
        }
        self.setNeedsLayout()
        self.layoutIfNeeded()
        self.viewHight = self.cardView.frame.maxY + ShareKitQrCodeView.height

    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }

    required init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        self.addSubviews([self.backImageView, self.cardView, qrCodeView, bottomImageView])
        
        self.backImageView.addSubviews([topImageView, secondTopImageView])
        
        self.cardView.addSubviews([avatarImageView, nameLabel, tipLabel, briefLabel, briefImageView, IdIconView])
        
        self.backImageView.snp.makeConstraints { make in
            make.left.right.top.equalToSuperview()
            make.height.equalTo(262)
        }
        

        cardView.snp.makeConstraints { make in
            make.top.equalTo(backImageView.snp.bottom)
            make.left.right.equalToSuperview()
            make.height.equalTo(506)
        }

        qrCodeView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(ShareKitQrCodeView.height)
        }
        
        bottomImageView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.bottom.equalTo(qrCodeView.snp.top)
            make.height.equalTo(24)
        }
        
        //==============================self.backImageView
        topImageView.snp.makeConstraints { make in
            make.top.equalTo(40)
            make.centerX.equalToSuperview()
            make.width.equalTo(299)
            make.height.equalTo(102)
        }
        
        secondTopImageView.snp.makeConstraints { make in
            make.top.equalTo(topImageView.snp.bottom).offset(16)
            make.centerX.equalToSuperview()
            make.width.equalTo(299)
            make.height.equalTo(73)
        }
        
        //==============================self.cardView
        avatarImageView.snp.makeConstraints { make in
            make.left.equalTo(25)
            make.top.equalTo(25)
            make.width.height.equalTo(40)
        }
        
        nameLabel.snp.makeConstraints { make in
            make.left.equalTo(avatarImageView.snp.right).offset(8)
            make.right.lessThanOrEqualTo(-23-14)
            make.bottom.equalTo(avatarImageView.snp.centerY).offset(0)
        }
        nameLabel.setContentHuggingPriority(.required, for: .vertical)
        nameLabel.setContentCompressionResistancePriority(.required, for: .vertical)
        
        tipLabel.snp.makeConstraints { make in
            make.left.equalTo(nameLabel)
            make.top.equalTo(nameLabel.snp.bottom).offset(1)
        }
        
        IdIconView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 14, height: 14))
            make.centerY.equalTo(nameLabel)
            make.left.equalTo(nameLabel.snp.right).offset(4)
        }

        briefLabel.snp.makeConstraints { make in
            make.left.equalTo(28)
            make.right.equalTo(-23)
            make.top.equalTo(avatarImageView.snp.bottom).offset(16)
        }
        
        briefLabel.setContentHuggingPriority(.required, for: .vertical)
        briefLabel.setContentCompressionResistancePriority(.required, for: .vertical)
        
        briefImageView.snp.makeConstraints { make in
            make.left.equalTo(kImageLeft)
            make.width.equalTo(kImageWidth)
            make.top.equalTo(briefLabel.snp.bottom).offset(13)
            make.height.equalTo(182)
        }

    }
    
    let kImageLeft: CGFloat = 24.0
    let kImageWidth: CGFloat = 254.0

    lazy var backImageView: UIImageView = {
        let backImageView = UIImageView(ossImageName: "readActivity_share_top_bg")
        backImageView.contentMode = .scaleAspectFill
        return backImageView
    }()

    
    lazy var topImageView = UIImageView(image: R.image.readActivity_share_top_text_bg()).then { imageView in
        imageView.contentMode = .scaleAspectFit
    }
    
    lazy var secondTopImageView = UIImageView(image: R.image.readActivity_share_top_text2_muti_bg()).then { imageView in
        imageView.contentMode = .scaleAspectFit
    }
    
    lazy var bottomImageView = UIImageView(image: R.image.readActivity_share_bottom_bg()).then { imageView in
//        imageView.contentMode = .scaleAspectFill
    }
    
    lazy var cardView = UIImageView().then { imageView in
        imageView.backgroundColor = UIColor.white
    }
    
    lazy var qrCodeView = ShareKitQrCodeView().then { codeView in
        codeView.type = .readActivitySingle
    }
    
    lazy var avatarImageView = UIImageView().then {
        $0.cornerRadius = 20.0
        $0.contentMode = .scaleAspectFill
        
    }
    /// 官方认证图标
    lazy var IdIconView = UIImageView().then { icon in
        icon.backgroundColor = UIColor.clear
        icon.isHidden = true
    }
    
    lazy var nameLabel = UILabel().then {
        $0.textAlignment = .left
        $0.textColor = UIColor.black
        $0.font = .xSemibold(14)
    }

    lazy var briefLabel: UILabel = {
        let briefLabel = UILabel()
        briefLabel.font = .xRegular(14)
        briefLabel.numberOfLines = 0
        briefLabel.backgroundColor = .clear
        briefLabel.textColor = .black
        return briefLabel
    }()
    
    lazy var tipLabel: UILabel = {
        let tipLabel = UILabel()
        tipLabel.font = .xRegular(12)
        tipLabel.textColor = .x999999
        tipLabel.text = "发布了阅读瞬间"
        return tipLabel
    }()
    

    lazy var briefImageView: UIImageView = {
        let coverImageView = UIImageView()
        coverImageView.contentMode = .scaleAspectFill
        coverImageView.si.viewRadius(4.0)
        return coverImageView
    }()

}
