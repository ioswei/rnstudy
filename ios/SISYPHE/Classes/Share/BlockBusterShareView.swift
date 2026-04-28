//
//  BlockBusterShareView.swift
//  SISYPHE
//
//  Created by sy.best on 2023/4/17.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//



import let SiSYPHEBase.QWidthScreen
import UIKit

/// 重磅分享卡片
class BlockBusterShareView: UIView {
    lazy var viewHight: CGFloat = 0.0
    
    /// 底部footer
    lazy var footerCodeView = ShareKitQrCodeView().then { footer in
        footer.type = .blockbuster
    }
    
    /// 固定头部
    lazy var headerView = ShareKitHeaderView().then { header in
        header.typeLabel.text = "重磅推荐"
    }
    
    // MARK: - Lifecycle
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .white
        self.addSubview(self.topImageView)
        
        self.addSubview(self.titleLabel)
        self.addSubview(self.subtitleLabel)
        self.addSubviews([footerCodeView,headerView])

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
            titleLabel.text = shareModel?.title ?? ""
            subtitleLabel.text = shareModel?.desc ?? ""
            let attributedString = NSMutableAttributedString(string: (subtitleLabel.text ?? ""))
            let paragraphStyle = NSMutableParagraphStyle()
            paragraphStyle.lineSpacing = (subtitleLabel.font.lineHeight-subtitleLabel.font.pointSize)/2
            let contentStr = NSString.init(format: "\((subtitleLabel.text ?? ""))" as NSString)
            let length = contentStr.length
            attributedString.addAttribute(NSAttributedString.Key.paragraphStyle, value: paragraphStyle, range: NSRange(location: 0, length: length))
            self.subtitleLabel.attributedText = attributedString
            self.subtitleLabel.lineBreakMode = .byTruncatingTail
            self.footerCodeView.shareDateStr = self.shareModel?.shareUrl
            
            var coverImageStr = self.shareModel?.coverImage
            if coverImageStr == nil {
                coverImageStr = shareModel?.bookImages?.first
            }
            self.topImageView.kf.setImage(with: URL(string: coverImageStr), placeholder: UIImage(named: "pld_share"), options: nil, progressBlock: nil, completionHandler:nil)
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
    

    lazy var titleLabel = UILabel().then {
        $0.textColor = .black
        $0.font = .sBold(22)
        $0.numberOfLines = 0
    }

    lazy var subtitleLabel = UILabel().then {
        $0.textColor = .adapterColor("#7A7A7A")
        $0.font = .xRegular(13)
        $0.numberOfLines = 0
        $0.alpha = 0.8
    }
   
}
extension BlockBusterShareView {
  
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
            maker.height.lessThanOrEqualTo(393)
        }
        
        self.subtitleLabel.snp.makeConstraints { (maker) in
            maker.left.equalToSuperview().offset(24)
            maker.right.equalToSuperview().offset(-24)
            maker.bottom.equalTo(footerCodeView.snp.top).offset(-24)
        }

        self.titleLabel.snp.makeConstraints {
            $0.left.equalToSuperview().offset(24)
            $0.right.equalToSuperview().offset(-24)
            $0.bottom.equalTo(subtitleLabel.snp.top).offset(-12)
            $0.top.equalTo(topImageView.snp.bottom).offset(24)
        }
        
        let lineView = UIView()
        lineView.backgroundColor = kLineColor
        addSubview(lineView)
        lineView.snp.makeConstraints { maker in
            maker.bottom.equalTo(footerCodeView.snp.top)
            maker.left.equalToSuperview().offset(24)
            maker.right.equalToSuperview().offset(-24)
            maker.height.equalTo(kLineWith)
        }

    }
    
    func refreshLayout() {
        self.setNeedsLayout()
        self.layoutIfNeeded()
        let titleHeight = titleLabel.text?.si.labelHeightForComment(font: titleLabel.font, width: QWidthScreen-48) ?? 0
        let subHeight = subtitleLabel.text?.si.labelHeightForComment(font: subtitleLabel.font, width: QWidthScreen-48) ?? 0
        self.viewHight = titleHeight + subHeight + 493 + 110 + 16
    }
}
