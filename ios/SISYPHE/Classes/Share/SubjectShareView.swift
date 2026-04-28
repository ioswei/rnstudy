//
//  SubjectShareView.swift
//  SISYPHE
//
//  Created by BANYAN on 2019/11/25.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import UIKit


/// 文章分享卡片
class SubjectShareView: UIView {
    lazy var viewHight: CGFloat = 0.0
    /// 是否需要模糊图片
    var needBlur = true
    
    /// 底部footer
    lazy var footerCodeView = ShareKitQrCodeView().then { footer in
        footer.type = .article
    }
    
    /// 固定头部
    lazy var headerView = ShareKitHeaderView().then { header in
        header.typeLabel.text = "书单"
    }
    // 主图的情况需要固定高度的渐变蒙层
    let gradientLayer = CAGradientLayer().then{
        $0.isHidden = true
        $0.gradientLayer(startColor: UIColor.black.withAlphaComponent(0), endColor: UIColor.black.withAlphaComponent(1), direction: .topToBottom)
    }
    // 多书的情况需要%30的整个透明度蒙层
    var coverMaskView = UIView().then {
        $0.isHidden = true
        $0.backgroundColor = .black.withAlphaComponent(0.3)
    }
    
    // MARK: - Lifecycle
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.addSubview(self.topImageView)
        
        // 渐变底色
        self.addSubview(self.coverMaskView)
        gradientLayer.frame = CGRect(x: 0, y: 0, width: 0, height: 375)
        layer.addSublayer(gradientLayer)
        
        self.addSubviews([footerCodeView,headerView])
        self.addSubview(self.titleLabel)
        self.addSubview(self.subtitleLabel)
        self.addSubview(self.catergoyLabel)

        self.addSubview(self.bookImageView1)
        self.insertSubview(self.bookImageView2, belowSubview: self.bookImageView1)
        self.insertSubview(self.bookImageView3, belowSubview: self.bookImageView2)
        self.insertSubview(self.bookImageView4, belowSubview: self.bookImageView3)
        self.insertSubview(self.bookImageView5, belowSubview: self.bookImageView4)
        self.insertSubview(self.bookImageView6, belowSubview: self.bookImageView5)
        self.insertSubview(self.bookImageView7, belowSubview: self.bookImageView6)
        
        self.viewLayout()
    }

    override func layoutSubviews() {
        super.layoutSubviews()
    }

    required init?(coder aDecoder: NSCoder) {
        super.init(coder: aDecoder)
    }

    // MARK: - Setter
    var shareModel: ShareModel? {
        didSet {
            guard shareModel != nil else {
                return
            }
            
            if self.shareModel?.showImgTypeEnum == .HOME {
                self.coverMaskView.isHidden = false
                self.gradientLayer.isHidden = true
            } else {
                self.coverMaskView.isHidden = true
                self.gradientLayer.isHidden = false
            }
            if self.shareModel?.style == .activity {
                self.headerView.typeLabel.text = "文化活动"
            }
            titleLabel.text = shareModel?.title ?? ""
            subtitleLabel.text = shareModel?.desc ?? ""
            catergoyLabel.text = shareModel?.bookCategoryDTOS.first?.bookCategoryPathName ?? ""
            let attributedString = NSMutableAttributedString(string: (subtitleLabel.text ?? ""))
            let paragraphStyle = NSMutableParagraphStyle()
            paragraphStyle.lineSpacing = (subtitleLabel.font.lineHeight-subtitleLabel.font.pointSize)/2
            let contentStr = NSString.init(format: "\((subtitleLabel.text ?? ""))" as NSString)
            let length = contentStr.length
            attributedString.addAttribute(NSAttributedString.Key.paragraphStyle, value: paragraphStyle, range: NSRange(location: 0, length: length))
            self.subtitleLabel.attributedText = attributedString
            self.subtitleLabel.lineBreakMode = .byTruncatingTail
            self.footerCodeView.shareDateStr = self.shareModel?.shareUrl
            if (shareModel?.bookImages?.count) == 0 || shareModel?.bookImages == nil {
                self.catergoyLabel.snp.remakeConstraints { (maker) in
                    maker.left.equalToSuperview().offset(24)
                    maker.right.equalToSuperview().offset(-24)
                    maker.bottom.equalTo(footerCodeView.snp.top).offset(-40)
                }
                
            } else {
                self.catergoyLabel.snp.remakeConstraints { (maker) in
                    maker.left.equalToSuperview().offset(24)
                    maker.right.equalToSuperview().offset(-24)
                    maker.bottom.equalTo(bookImageView1.snp.top).offset(-40)
                }
                
            }
            var coverImageStr = self.shareModel?.coverImage
            if let bookImages = shareModel?.bookImages {
                var index = 0
                for imageUrl in bookImages {
                    switch index {
                    case 0:
                        self.bookImageView1.imageUrl = imageUrl
                        if coverImageStr == nil {
                            coverImageStr = imageUrl
                        }
                    case 1:
                        self.bookImageView2.imageUrl = imageUrl
                    case 2:
                        self.bookImageView3.imageUrl = imageUrl
                    case 3:
                        self.bookImageView4.imageUrl = imageUrl
                    case 4:
                        self.bookImageView5.imageUrl = imageUrl
                    case 5:
                        self.bookImageView6.imageUrl = imageUrl
                    case 6:
                        self.bookImageView7.imageUrl = imageUrl
                    default:
                        break
                    }
                    index += 1
                }
            }
            
            self.topImageView.kf.setImage(with: URL(string: coverImageStr), placeholder: UIImage(named: "pld_share"), options: nil, progressBlock: nil, completionHandler: { result in
                switch result {
                case .success(let imageResult):
                    if self.needBlur {                    
                        self.imageBlur(originalImage: imageResult.image)
                    }
                default:
                    break
                }
            })
        }
    }

    // MARK: - Getter
    lazy var topImageView = UIImageView().then {
        $0.contentMode = .scaleAspectFill
        $0.backgroundColor = .clear
        $0.clipsToBounds = true
    }
    lazy var context: CIContext  = {
        return  CIContext(options: nil )
    }()
    
    ///模糊图片
    func  imageBlur(originalImage: UIImage) {
        let  inputImage = CIImage(image: originalImage)
        let  filter = CIFilter(name: "CIGaussianBlur" )!
        filter.setValue(inputImage, forKey: kCIInputImageKey)
        filter.setValue(15, forKey: kCIInputRadiusKey)
        let  outputCIImage = filter.outputImage ?? CIImage()
        let  rect =  CGRect(origin: CGPoint .zero, size: originalImage.size)
        let  cgImage = context.createCGImage(outputCIImage, from: inputImage?.extent ?? rect)
        self.topImageView.image =  UIImage(cgImage: cgImage!)
    }

    lazy var bookImageView1 = BookShadowImageView()
    lazy var bookImageView2 = BookShadowImageView()
    lazy var bookImageView3 = BookShadowImageView()
    lazy var bookImageView4 = BookShadowImageView()
    lazy var bookImageView5 = BookShadowImageView()
    lazy var bookImageView6 = BookShadowImageView()
    lazy var bookImageView7 = BookShadowImageView()
    

    lazy var titleLabel = UILabel().then {
        $0.textColor = .white
        $0.font = .sBold(22)
        $0.numberOfLines = 0
    }

    lazy var subtitleLabel = UILabel().then {
        $0.textColor = .white
        $0.font = .xRegular(13)
        $0.numberOfLines = 0
        $0.alpha = 0.8
    }

    lazy var catergoyLabel = UILabel().then {
        $0.textColor = .white
        $0.font = .xRegular(13)
        $0.alpha = 0.8
        $0.numberOfLines = 0
    }
   
}
extension SubjectShareView {
  
    // MARK: - Layout
    func viewLayout() {
        
        headerView.snp.makeConstraints { make in
            make.left.top.right.equalToSuperview()
            make.height.equalTo(ShareKitHeaderView.height)
        }
        
        footerCodeView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(ShareKitQrCodeView.height)
        }
        
        self.topImageView.snp.makeConstraints { (maker) in
            maker.left.right.equalToSuperview()
            maker.top.equalTo(headerView.snp.bottom)
            maker.height.equalTo(200)
        }
        
        self.coverMaskView.snp.makeConstraints { (maker) in
            maker.left.right.equalToSuperview()
            maker.top.equalTo(headerView.snp.bottom)
            maker.height.equalTo(200)
        }
        
        
        // DETAIL("DETAIL", "主图样式"), HOME("HOME", "多种类型");
        if self.shareModel?.showImgTypeEnum == .DETAIL {
            self.bookImageView1.snp.makeConstraints { (maker) in
                maker.left.equalToSuperview().offset(24)
                maker.width.equalTo(70.fit)
                maker.height.equalTo(105.fit)
                maker.bottom.equalTo(footerCodeView.snp.top).offset(-24)
            }

            self.titleLabel.snp.makeConstraints {
                $0.left.equalToSuperview().offset(24)
                $0.right.equalToSuperview().offset(-24)
                $0.bottom.equalTo(subtitleLabel.snp.top).offset(-12)
            }

        } else {
            self.bookImageView1.snp.makeConstraints { (maker) in
                maker.left.equalToSuperview().offset(24)
                maker.width.equalTo(70.fit)
                maker.height.equalTo(105.fit)
                maker.bottom.equalTo(footerCodeView.snp.top).offset(-40)
            }

            self.titleLabel.snp.makeConstraints {
                $0.left.equalToSuperview().offset(24)
                $0.right.equalToSuperview().offset(-24)
                $0.bottom.equalTo(subtitleLabel.snp.top).offset(-12)
            }

        }
        
        self.bookImageView2.snp.makeConstraints { (maker) in
            maker.left.equalTo(bookImageView1.snp.right).offset(-9.fit)
            maker.width.equalTo(64.fit)
            maker.height.equalTo(96.fit)
            maker.bottom.equalTo(bookImageView1.snp.bottom)
        }

        self.bookImageView3.snp.makeConstraints { (maker) in
            maker.left.equalTo(bookImageView2.snp.right).offset(-15.fit)
            maker.width.equalTo(70.fit)
            maker.height.equalTo(105.fit)
            maker.bottom.equalTo(bookImageView1.snp.bottom)
        }

        self.bookImageView4.snp.makeConstraints { (maker) in
            maker.left.equalTo(bookImageView3.snp.right).offset(-19.fit)
            maker.width.equalTo(64.fit)
            maker.height.equalTo(96.fit)
            maker.bottom.equalTo(bookImageView1.snp.bottom)
        }

        self.bookImageView5.snp.makeConstraints { (maker) in
            maker.left.equalTo(bookImageView4.snp.right).offset(-25.fit)
            maker.width.equalTo(70.fit)
            maker.height.equalTo(105.fit)
            maker.bottom.equalTo(bookImageView1.snp.bottom)
        }

        self.bookImageView6.snp.makeConstraints { (maker) in
            maker.left.equalTo(bookImageView5.snp.right).offset(-29.fit)
            maker.width.equalTo(64.fit)
            maker.height.equalTo(96.fit)
            maker.bottom.equalTo(bookImageView1.snp.bottom)
        }
        
        self.bookImageView7.snp.makeConstraints { (maker) in
            maker.left.equalTo(bookImageView6.snp.right).offset(-48.fit)
            maker.width.equalTo(70.fit)
            maker.height.equalTo(105.fit)
            maker.bottom.equalTo(bookImageView1.snp.bottom)
        }
        
        self.catergoyLabel.snp.makeConstraints { (maker) in
            maker.left.equalToSuperview().offset(24)
            maker.right.equalToSuperview().offset(-24)
            maker.bottom.equalTo(bookImageView1.snp.top).offset(-24)
        }
        
        self.subtitleLabel.snp.makeConstraints { (maker) in
            maker.left.equalToSuperview().offset(24)
            maker.right.equalToSuperview().offset(-24)
            maker.bottom.equalTo(catergoyLabel.snp.top).offset(-12)
        }
    }
    
    func refreshLayout() {
        self.setNeedsLayout()
        self.layoutIfNeeded()
        let titleHeight = titleLabel.text?.si.labelHeightForComment(font: titleLabel.font, width: QWidthScreen-48) ?? 0
        let subHeight = subtitleLabel.text?.si.labelHeightForComment(font: subtitleLabel.font, width: QWidthScreen-48) ?? 0
        let caHeight = catergoyLabel.text?.si.labelHeightForComment(font: catergoyLabel.font, width: QWidthScreen-48) ?? 0
        var totalH = 84 + titleHeight + 12 + subHeight + 12 + caHeight + 169
        
        if self.shareModel?.showImgTypeEnum == .DETAIL {
            totalH = 179 + titleHeight + 12 + subHeight + 12 + caHeight + 153
        }
        
        self.viewHight = totalH + headerView.height + footerCodeView.height
        
        self.topImageView.snp.updateConstraints { (maker) in
            maker.height.equalTo(totalH)
        }
        
        self.coverMaskView.snp.updateConstraints { (maker) in
            maker.height.equalTo(totalH)
        }
        
        self.gradientLayer.frame = CGRectMake(0, headerView.height + 107, self.headerView.width, totalH - 107)
    }
}

/// 黑体字体标签
class DateLable: UILabel {
    func textInsets() -> UIEdgeInsets {
        if #available(iOS 15.0, *) {
            return .init(top: 1, left: 0, bottom: 0, right: 0)
        }
        return .init(top: -1, left: 0, bottom: 0, right: 0)
    }
    override func drawText(in rect: CGRect) {
        super.drawText(in: rect.inset(by: self.textInsets()))
    }
}

///
class BookShadowImageView: UIView {
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.isHidden = true
        self.si.add(cornerRadius: 0,
                 shadowColor: UIColor(red: 0, green: 0, blue: 0, alpha: 0.26),
                 shadowOffset: CGSize(width: 10, height: 0),
                 shadowRadius: 6)
        self.addSubview(self.bookImageView)
        self.bookImageView.snp.makeConstraints {
            $0.edges.equalToSuperview()
        }
    }

    override func layoutSubviews() {
        super.layoutSubviews()
    }

    required init?(coder aDecoder: NSCoder) {
        super.init(coder: aDecoder)
    }

    // MARK: - Setter
    var  imageUrl: String? {
        didSet {
            self.isHidden = false
            self.bookImageView.si.loadBookImagePath(path: self.imageUrl ?? "", placeholder: R.image.store_goods_pld())
        }
    }
    // MARK: - Getter
    lazy var bookImageView = ImageCommodityView().then {
        $0.si.viewRadius(0)
    }
}
