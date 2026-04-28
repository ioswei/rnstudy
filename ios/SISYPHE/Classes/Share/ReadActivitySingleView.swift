//
//  ReadActivitySingleView.swift
//  SISYPHE
//
//  Created by awl on 2023/3/24.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import Kingfisher
import UIKit
import Then
import SnapKit
import let SiSYPHEBase.kMargin

class ReadActivitySingleView: UIView {

    var model: ReviewExcerptListModel = ReviewExcerptListModel() {
        didSet {
            let name = model.reviewUser.nickName
            let gender = model.reviewUser.genderType
            let avatarPlaceholder = gender == .female ? R.image.pld_avatar_female() : R.image.pld_avatar_male()
            avatarImageView.si.loadImagePath(path: model.reviewUser.avatarUrl, placeholder: avatarPlaceholder)
            nameLabel.text = name
            IdIconView.si.loadImagePath(path: model.reviewUser.officialIdentityImageUrl)
            IdIconView.isHidden = model.reviewUser.officialIdentityImageUrl.count == 0
            
            let addressName = model.readTrendsInfo.seat
           
            if addressName.count > 0 {
                self.locationView.isHidden = false
                self.addressLbl.text = "在 \(addressName) 读书"
                briefLabel.snp.remakeConstraints { make in
                    make.left.equalTo(kImageLeft)
                    make.right.equalTo(-kImageLeft)
                    make.top.equalTo(locationView.snp.bottom).offset(14)
                }
                
            } else {
                //无地址
                self.locationView.isHidden = true
                briefLabel.snp.remakeConstraints { make in
                    make.left.equalTo(kImageLeft)
                    make.right.equalTo(-kImageLeft)
                    make.top.equalTo(avatarImageView.snp.bottom).offset(14)
                }
            }

            
            let leftName = "#\(model.readTrendsInfo.activityTitle) "
            let rightName = model.readTrendsInfo.remarks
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
            
            var urlString = model.readTrendsInfo.trendsImage
            if urlString.containsChineseCharacters {
                urlString = urlString.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed) ?? ""
            }
            if let url = URL(string: urlString) {
                KingfisherManager.shared.retrieveImage(with: url) { result in
                    switch result {
                    case .success(let imageResult):
                        
                        let image = imageResult.image
                        //4月4 UI 晓宁更改，固定宽度
                        let realWidth = 254.0
                        let realHeight = image.size.height * realWidth / image.size.width
                        self.briefImageView.image = image
                        self.briefImageView.snp.updateConstraints { make in
                            make.height.equalTo(realHeight)
                        }
                        self.refreshLayout()
                    default:
                        break
                    }
                }
            }
            
            if model.readTrendsInfo.goodsInfo.spuCode.count == 0 {
                
                coverImageView.snp.updateConstraints { make in
                    make.top.equalTo(briefImageView.snp.bottom).offset(0)
                    make.height.equalTo(0)
                }
                
                self.coverImageView.isHidden = true
                self.authorLabel.isHidden = true
                self.pressLabel.isHidden = true
                self.titleLabel.isHidden = true
                
            } else {
                
                coverImageView.snp.updateConstraints { make in
                    make.top.equalTo(briefImageView.snp.bottom).offset(kMargin)
                    make.height.equalTo(60)
                }
                
                self.coverImageView.isHidden = false
                self.authorLabel.isHidden = false
                self.pressLabel.isHidden = false
                self.titleLabel.isHidden = false
                
                self.coverImageView.exp_loadImagePath(path: model.readTrendsInfo.goodsInfo.appImgUrl,placeholder: R.image.store_goods_pld(), true)
                let bookName = model.readTrendsInfo.goodsInfo.appShowName
                if bookName.count > 0 {
                    self.titleLabel.text = "《\(bookName)》"
                } else {
                    self.titleLabel.text = ""
                }
                
                self.authorLabel.text = model.readTrendsInfo.goodsInfo.authorName
                self.pressLabel.text = model.readTrendsInfo.goodsInfo.pressName
            }
            
            self.qrCodeView.shareDateStr = model.readTrendsInfo.shareUrl

            self.refreshLayout()
 
        }
    }
    
    var viewHight: CGFloat = 0.0
    
    func refreshLayout() {
        self.cardView.snp.updateConstraints { make in
            make.height.equalTo(self.coverImageView.frame.maxY + 24)
        }
        self.setNeedsLayout()
        self.layoutIfNeeded()

        self.viewHight = self.cardView.frame.maxY + 86

    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }

    required init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    let kImageLeft: CGFloat = 24.0
    
    func viewLayout() {
        backgroundColor = .white
        self.addSubviews([self.cardView, qrCodeView, topImageView, bottomImageView])
        self.cardView.addSubviews([avatarImageView, nameLabel, tipsLabel, locationView,briefLabel, briefImageView, titleLabel, authorLabel, pressLabel, coverImageView, IdIconView])
        topImageView.addSubviews([topTextImageView,bottomTextImageView])
        locationView.addSubviews([tipImgView,addressLbl])
        
        topImageView.snp.makeConstraints { make in
            make.left.right.top.equalToSuperview()
            make.height.equalTo(262)
        }

        topTextImageView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalToSuperview().offset(40)
        }
        
        bottomTextImageView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.bottom.equalToSuperview().inset(30)
        }
        
        cardView.snp.makeConstraints { make in
            make.top.equalTo(262)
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
        avatarImageView.snp.makeConstraints { make in
            make.left.equalTo(25)
            make.top.equalTo(24)
            make.width.height.equalTo(40)
        }
        //昵称
        nameLabel.snp.makeConstraints { make in
            make.left.equalTo(avatarImageView.snp.right).offset(8)
            make.top.equalTo(avatarImageView.snp.top)
            make.height.equalTo(22)
            make.right.lessThanOrEqualToSuperview().inset(42)
        }
        //认证图标
        IdIconView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 14, height: 14))
            make.left.equalTo(nameLabel.snp.right).offset(4)
            make.centerY.equalTo(nameLabel)
        }
        
        nameLabel.setContentHuggingPriority(.required, for: .horizontal)
        nameLabel.setContentCompressionResistancePriority(.required, for: .horizontal)
        
        //昵称底下的标识
        tipsLabel.snp.makeConstraints { make in
            make.left.equalTo(nameLabel)
            make.bottom.equalTo(avatarImageView.snp.bottom)
            make.height.equalTo(20)
        }
        
        locationView.snp.makeConstraints { make in
            make.left.equalTo(avatarImageView.snp.left)
            make.top.equalTo(avatarImageView.snp.bottom).offset(13)
            make.height.equalTo(24)
        }
        
        tipImgView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 16, height: 16))
            make.centerY.equalToSuperview()
            make.left.equalToSuperview().offset(8)
        }
        
        addressLbl.snp.makeConstraints { make in
            make.left.equalTo(tipImgView.snp.right).offset(2)
            make.centerY.equalToSuperview()
            make.right.equalToSuperview().inset(12)
        }
        
        briefLabel.snp.makeConstraints { make in
            make.left.equalTo(kImageLeft)
            make.right.equalTo(-kImageLeft)
            make.top.equalTo(locationView.snp.bottom).offset(14)
        }
        
        briefLabel.setContentHuggingPriority(.required, for: .vertical)
        briefLabel.setContentCompressionResistancePriority(.required, for: .vertical)
        
        briefImageView.snp.makeConstraints { make in
            make.left.equalTo(kImageLeft)
            make.top.equalTo(briefLabel.snp.bottom).offset(12)
            make.width.equalTo(254)
            make.height.equalTo(182)
        }
        
        coverImageView.snp.makeConstraints { make in
            make.top.equalTo(briefImageView.snp.bottom).offset(kMargin)
            make.width.equalTo(42)
            make.height.equalTo(60)
            make.left.equalTo(avatarImageView)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.top.equalTo(coverImageView).offset(1)
            make.left.equalTo(coverImageView.snp.right).offset(7)
            make.right.equalTo(-kImageLeft)
        }
        
        authorLabel.snp.makeConstraints { make in
            make.top.equalTo(titleLabel.snp.bottom).offset(6)
            make.right.equalTo(titleLabel)
            make.left.equalTo(coverImageView.snp.right).offset(12)
        }
        
        pressLabel.snp.makeConstraints { make in
            make.top.equalTo(authorLabel.snp.bottom).offset(4)
            make.left.right.equalTo(authorLabel)
        }
  
    }
    
    //头部第一个文字
    lazy var topTextImageView = UIImageView(image: R.image.readActivity_share_top_text_bg()).then { imageView in
        imageView.contentMode = .scaleAspectFit
    }
    //头部第二个文字
    lazy var bottomTextImageView = UIImageView(image: R.image.readActivity_share_top_text2_single_bg()).then { imageView in
        imageView.contentMode = .scaleAspectFit
    }
    
    //头部背景
    lazy var topImageView = UIImageView(ossImageName: "readActivity_share_top_bg").then { imageView in
        imageView.contentMode = .scaleAspectFill
        imageView.clipsToBounds = true
    }
    
    //底部阴影样式
    lazy var bottomImageView = UIImageView(image: R.image.readActivity_share_bottom_bg()).then { imageView in
//        imageView.contentMode = .scaleAspectFill
    }
    
    lazy var cardView = UIView().then { view in
        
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
    //昵称
    lazy var nameLabel = UILabel().then {
        $0.textAlignment = .left
        $0.textColor = UIColor.black
        $0.font = .xSemibold(14)
    }
    //标签
    lazy var tipsLabel = UILabel().then {
        $0.text = "发布了阅读瞬间"
        $0.textAlignment = .left
        $0.textColor = .x999999
        $0.font = .xRegular(12)
    }
    
    //定位view
    lazy var locationView = UIView().then { view in
        view.backgroundColor = .white
        view.si.viewRadius(12)
        view.si.boderColor(UIColor(0xB6A465), boderWidth: 1)
    }
    
    //定位标签图片
    lazy var tipImgView = UIImageView().then { imgView in
        imgView.image = R.image.mon_tip_map()
        imgView.contentMode = .scaleAspectFill
    }
    
    //定位文字
    lazy var addressLbl = UILabel().then { label in
        label.text = "在 阳台右手边的躺椅上面 读书"
        label.textColor = UIColor(0x674520)
        label.font = .xMedium(12)
    }
    
    lazy var briefLabel: UILabel = {
        let briefLabel = UILabel()
        briefLabel.font = .xRegular(14)
        briefLabel.numberOfLines = 0
        briefLabel.backgroundColor = .clear
        briefLabel.textColor = .black
        return briefLabel
    }()
    
    lazy var titleLabel: UILabel = {
        let titleLabel = UILabel()
        titleLabel.font = .xSemibold(14)
        titleLabel.textAlignment = .justified
        titleLabel.backgroundColor = .clear
        titleLabel.textColor = UIColor.black
        titleLabel.text = "《理商》"
        titleLabel.numberOfLines = 1
        titleLabel.setContentHuggingPriority(.required, for: .vertical)
        return titleLabel
    }()
    
    lazy var authorLabel: UILabel = {
        let authorLabel = UILabel()
        authorLabel.font = .xRegular(10)
        authorLabel.textAlignment = .left
        authorLabel.backgroundColor = .clear
        authorLabel.textColor = UIColor.black
        authorLabel.text = "斯坦诺维奇/理查德 韦斯特/玛吉 托普拉克"
        return authorLabel
    }()
    
    lazy var pressLabel: UILabel = {
        let pressLabel = UILabel()
        pressLabel.font = .xRegular(10)
        pressLabel.textAlignment = .left
        pressLabel.backgroundColor = .clear
        pressLabel.textColor = UIColor.black
        pressLabel.text = "机械工业出版社"
        return pressLabel
    }()
    
    
    lazy var coverImageView: ImageShadowBaseView = {
        let coverImageView = ImageShadowBaseView()
        coverImageView.style = ImageShadowBaseViewStyle.calendar.shadowLayerType
        let subImageView = coverImageView.viewWithTag(19999)
        subImageView?.layer.borderColor = UIColor(hex: 0xCCCCCC)!.cgColor
        subImageView?.layer.borderWidth = 0.5
        return coverImageView
    }()
    
    lazy var briefImageView: UIImageView = {
        let coverImageView = UIImageView()
        coverImageView.contentMode = .scaleAspectFill
        coverImageView.si.viewRadius(4.0)
        return coverImageView
    }()


}
