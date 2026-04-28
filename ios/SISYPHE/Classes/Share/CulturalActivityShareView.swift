//
//  CulturalActivityShareView.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/9/1.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QWidthScreen
import UIKit
import Then
import SnapKit

internal class CulturalActivityShareView: UIView {
    lazy var viewHight: CGFloat = 0.0
    
    let titleLabel = UILabel().then { label in
        label.numberOfLines = 0
        label.font = .sBold(20)
    }
    
    let briefLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .x666666
    }
    
    let timeLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .x333333
    }
    
    let addressLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .x333333
        label.numberOfLines = 2
    }
    
    lazy var posterImageView = UIImageView().then { imageView in
        imageView.clipsToBounds = true
        imageView.contentMode = .scaleAspectFill
    }
    
    lazy var lineView = UIView().then { lineView in
        lineView.backgroundColor = .adapterColor("#F0F0F0")
    }
    
    /// 底部footer
    lazy var footerView = ShareKitQrCodeView().then { footer in
        footer.type = .culturalActivity
    }
    
    /// 固定头部
    lazy var headerView = ShareKitHeaderView().then { header in
        header.typeLabel.text = "文化活动"
    }
   
    var shareModel: ShareModel? {
        didSet {
            guard let shareModel = self.shareModel else { return }
//            let size = CGSize(width: QWidthScreen - 72.fit, height: .greatestFiniteMagnitude)
            self.titleLabel.text = shareModel.activityName
            self.briefLabel.text = shareModel.activityContent
            let timeString = "\(shareModel.activityStartTime) - \(shareModel.activityEndTime)"
            let attributedTime = getMaxTextImageAttributedString(
                image: R.image.shareCulturalTime() ?? UIImage(),
                text: timeString)
            self.timeLabel.attributedText = attributedTime
         
            let attributedAddress = getMaxTextImageAttributedString(
                image: R.image.shareCulturalAddress() ?? UIImage(),
                text: shareModel.activityAddress)
            self.addressLabel.attributedText = attributedAddress
            self.posterImageView.image = shareModel.activityImage
            DispatchQueue.main.async {
                self.footerView.shareDateStr = shareModel.activityContentUrl
            }
            self.titleLabel.lineBreakMode = .byCharWrapping
            self.briefLabel.lineBreakMode = .byCharWrapping
            self.addressLabel.lineBreakMode = .byCharWrapping
            
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .white
        
        initViews()
        
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    //创建
    func initViews() {
        addSubviews([posterImageView, titleLabel, briefLabel, timeLabel,addressLabel,lineView,footerView,headerView])
        
        headerView.snp.makeConstraints { make in
            make.left.top.right.equalToSuperview()
            make.height.equalTo(ShareKitHeaderView.height)
        }
        
        self.posterImageView.snp.makeConstraints { maker in
            maker.top.equalToSuperview().offset(ShareKitHeaderView.height)
            maker.left.right.equalToSuperview()
//            v1.11.0 3月13 黄晓涵告知 图片固定比例400*305
            maker.height.equalTo((400.0/305.0)*(QWidthScreen))
        }
        
        self.titleLabel.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(24)
            maker.trailing.equalToSuperview().offset(-24)
            maker.top.equalTo(posterImageView.snp.bottom).offset(24)
        }
        
        self.briefLabel.snp.makeConstraints { maker in
            maker.left.right.equalTo(self.titleLabel)
            maker.top.equalTo(self.titleLabel.snp.bottom).offset(12)
        }
        self.timeLabel.snp.makeConstraints { maker in
            maker.left.equalToSuperview().offset(24)
            maker.top.equalTo(self.briefLabel.snp.bottom).offset(24)
            maker.trailing.lessThanOrEqualToSuperview().offset(-24)
        }
        
        self.addressLabel.snp.makeConstraints { maker in
            maker.left.equalToSuperview().offset(24)
            maker.top.equalTo(self.timeLabel.snp.bottom).offset(10)
            maker.trailing.lessThanOrEqualToSuperview().offset(-24)
        }
        
        footerView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(ShareKitQrCodeView.height)
        }
        
        lineView.snp.makeConstraints { make in
            make.left.right.equalTo(self.titleLabel)
            make.bottom.equalTo(footerView.snp.top)
            make.height.equalTo(1)
        }
        
    }
    
    //计算高度
    func refreshLayout() {
        self.setNeedsLayout()
        self.layoutIfNeeded()
        if addressLabel.frame.maxY > 0.0 {
            if addressLabel.frame.maxY + ShareKitQrCodeView.height + 40 <= 383.fit {
                self.viewHight = 383.fit
            } else {
                self.viewHight = addressLabel.frame.maxY + ShareKitQrCodeView.height + 50
            }
        }
    }
    
    func getMaxTextImageAttributedString(image:UIImage, text: String) -> NSMutableAttributedString {
        // 图片
        let attachment = NSTextAttachment()
        attachment.image = image
        attachment.bounds = CGRect(x: 0, y: -3, width: 14, height: 14)
        // 图文string
        let imageString = NSAttributedString(attachment: attachment)
        let attributeString = NSMutableAttributedString()
        let spacing = NSMutableAttributedString(string: " ")
        attributeString.append(imageString)
        attributeString.append(spacing)
        attributeString.append(NSMutableAttributedString(string: text))
        return attributeString
    }
}
