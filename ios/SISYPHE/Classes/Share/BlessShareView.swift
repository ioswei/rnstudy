//
//  BlessShareView.swift
//  SISYPHE
//
//  Created by awl on 2022/7/21.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin
import SwifterSwift
import Then
import UIKit


class BlessShareView: UIView {
    static let shareMargin: CGFloat = 24.0
    
    static let topMargin: CGFloat = 28.fit
//    static let goodsBgViewHeight: CGFloat = 279.fit
    static let goodsImageViewTop: CGFloat = 32.fit
    static let goodsImageViewBottom: CGFloat = 32.fit
    static let goodsMarkLabelHeight: CGFloat = 20.fit
    static let goodsMarkLabelBottom: CGFloat = 20.fit
    static let topImageViewHeight: CGFloat = 75.fit
    static let qrCodeViewHeight: CGFloat = ShareKitQrCodeView.height
    static let qrCodeViewTop: CGFloat = 20.fit
    static let blessTop: CGFloat = 16.fit
    static let blessBottom: CGFloat = 16.fit
    
    /// 商品显示的高度（不计算图片高度）
    static let goodsBgViewOtherHeight: CGFloat = BlessShareView.goodsImageViewTop + BlessShareView.goodsImageViewBottom + BlessShareView.goodsMarkLabelHeight  + BlessShareView.goodsMarkLabelBottom
    
    /// 排除中间商品显示的高度
    static let height: CGFloat = BlessShareView.topMargin + BlessShareView.topImageViewHeight + BlessShareView.blessTop +  BlessShareView.blessBottom + BlessShareView.qrCodeViewTop + BlessShareView.qrCodeViewHeight

    var viewHight: CGFloat = 0.0

    // MARK: - Lifecycle

    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .clear

        addSubview(bgView)
        addSubview(qrCodeView)

        bgView.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.left.equalToSuperview().offset(kMargin)
            make.right.equalToSuperview().offset(-kMargin)
        }

        qrCodeView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.top.equalTo(bgView.snp.bottom).offset(BlessShareView.qrCodeViewTop)
            make.height.equalTo(BlessShareView.qrCodeViewHeight)
        }

        bgView.addSubview(backgoundTopImageView)
        bgView.addSubview(backgoundBottomImageView)
        bgView.addSubview(dashLineImageView)

        backgoundTopImageView.snp.makeConstraints { make in
            make.top.equalTo(bgView).offset(BlessShareView.topMargin)
            make.left.right.equalTo(bgView)
            make.height.equalTo(BlessShareView.topImageViewHeight)
        }
        
        backgoundBottomImageView.snp.makeConstraints { make in
            make.top.equalTo(backgoundTopImageView.snp.bottom)
            make.left.right.bottom.equalTo(bgView)
        }

        dashLineImageView.snp.makeConstraints { make in
            make.left.equalTo(bgView).offset(8)
            make.right.equalTo(bgView).offset(-8)
            make.top.equalTo(backgoundTopImageView.snp.bottom)
            make.height.equalTo(1)
        }

        bgView.addSubview(userImageView)
        bgView.addSubview(userNameLabel)
        bgView.addSubview(markLabel)
//        bgView.addSubview(quotationMarkImageView)
        bgView.addSubview(blessingWordsLabel)
        bgView.addSubview(goodsBgView)

        userImageView.snp.makeConstraints { make in
            make.centerY.equalTo(backgoundTopImageView)
            make.left.equalTo(28)
            make.size.equalTo(CGSize(width: 36, height: 36).fit)
        }

        userNameLabel.snp.makeConstraints { make in
            make.top.equalTo(userImageView).offset(-1)
            make.left.equalTo(userImageView.snp.right).offset(8)
        }

        markLabel.snp.makeConstraints { make in
            make.bottom.equalTo(userImageView).offset(1)
            make.left.equalTo(userImageView.snp.right).offset(8)
        }
//
//        quotationMarkImageView.snp.makeConstraints { make in
//            make.top.equalTo(backgoundBottomImageView.snp.top).offset(16.fit)
//            make.left.equalToSuperview().offset(16)
//        }
        
//        blessingWordsLabel.setContentHuggingPriority(.required, for: .vertical)
        blessingWordsLabel.snp.makeConstraints { make in
            make.top.equalTo(backgoundBottomImageView.snp.top).offset(BlessShareView.blessTop)
            make.left.equalTo(bgView).offset(16)
            make.right.equalTo(bgView).offset(-16)
//            make.bottom.lessThanOrEqualTo(goodsBgView.snp.top).offset(-12.fit)
        }

        goodsBgView.snp.makeConstraints { make in
            make.top.equalTo(blessingWordsLabel.snp.bottom).offset(BlessShareView.blessBottom)
            make.left.right.equalTo(bgView)
            make.height.equalTo(BlessShareView.goodsBgViewOtherHeight)
            make.bottom.equalTo(bgView.snp.bottom)
        }
        
        goodsBgView.addSubviews([shadowView, detailLabel])

        // 120 174
        shadowView.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(BlessShareView.goodsImageViewTop)
            make.size.equalTo(CGSize(width: 174.fit, height: 174.fit))
            make.centerX.equalToSuperview()
        }

        detailLabel.snp.makeConstraints { make in
            make.top.equalTo(shadowView.snp.bottom).offset(BlessShareView.goodsImageViewBottom)
            make.bottom.equalToSuperview().offset(-BlessShareView.goodsMarkLabelBottom)
            make.height.equalTo(BlessShareView.goodsMarkLabelHeight)
            make.centerX.equalToSuperview()
        }

        shadowView.addSubview(bookImageView)
        bookImageView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }

        shadowView.addShadow(
            ofColor: .xBlack(0.87), radius: 6.fit, offset: CGSize(width: 0, height: 3.fit), opacity: 1)
        self.setNeedsLayout()
    }

    override func layoutSubviews() {
        super.layoutSubviews()
        shadowView.layer.shadowPath = UIBezierPath(rect: shadowView.bounds).cgPath
    }

    required init?(coder aDecoder: NSCoder) {
        super.init(coder: aDecoder)
    }

    // MARK: - Function

    private func setBlessLabel() {
        guard let string = blessingWordsLabel.text else { return }

        let attributed = NSMutableAttributedString()

        let leftAttachment = NSTextAttachment()
        let leftImage = UIImage(named: "bless_mark_left")
        leftAttachment.image = leftImage
        leftAttachment.bounds = CGRect(x: 0, y: 0 , width: 17, height: 17)
        let leftImgAttrString = NSAttributedString(attachment: leftAttachment)
        attributed.append(leftImgAttrString)

        let textArt = NSAttributedString(string: "\n\(string)")
        attributed.append(textArt)

        let p = NSMutableParagraphStyle()
        p.lineSpacing = 5.5.fit
        p.lineBreakMode = .byWordWrapping
        attributed.addAttribute(NSAttributedString.Key.paragraphStyle, value: p, range: NSMakeRange(0, string.count))
        
//        let rightAttachment = NSTextAttachment()
//        let rightImage = UIImage(named: "bless_mark_right")
//        rightAttachment.image = rightImage
//        rightAttachment.bounds = CGRect(x: 0, y: -4, width: 14, height: 24)
//        let rightImgAttrString = NSAttributedString(attachment: rightAttachment)
//        attributed.append(rightImgAttrString)

        blessingWordsLabel.attributedText = attributed
    }

    // MARK: - Setter

    var shareModel: ShareModel? {

        willSet {
            if let _ = SiSYPHEAuth.userModel?.nickName {
                userNameLabel.text = "\(SiSYPHEAuth.userModel?.nickName ?? "")"
//                let attributed = NSMutableAttributedString(string: userNameLabel.text!)
//                let range = NSRange(location: 0, length: userNameLabel.text!.count - 6)
//                attributed.addAttribute(.font, value: UIFont.xMedium(14).fit, range: range)
//                attributed.addAttribute(.foregroundColor, value: UIColor.adapterColor("#2F210D"), range: range)
//                userNameLabel.attributedText = attributed
            }

            guard let newValue = newValue else { return }
            if newValue.giftPictureShareUrlType == 2 {
                shadowView.addShadow(
                    ofColor: .xBlack(0.87), radius: 6, offset: CGSize(width: 0, height: 3), opacity: 1)
                bookImageView.si.viewRadius(0)
                shadowView.snp.updateConstraints { make in
                    make.size.equalTo(CGSize(width: 120.fit, height: 180.fit))
                }
            } else {
                shadowView.addShadow(
                    ofColor: .adapterColor("#7E7E7E", 0.88), radius: 6, offset: CGSize(width: 1, height: 1), opacity: 1)
                bookImageView.si.viewRadius(8)
                shadowView.snp.updateConstraints { make in
                    make.size.equalTo(CGSize(width: 174.fit, height: 174.fit))
                }
            }

            bookImageView.si.loadImagePath(path: newValue.giftPictureShareUrl)
            blessingWordsLabel.text = newValue.blessGreetings
            setBlessLabel()

            qrCodeView.shareDateStr = newValue.shareUrl

//            qrCodeView.snp.makeConstraints { make in
//                make.left.right.bottom.equalToSuperview()
//                make.height.equalTo(ShareKitQrCodeView.height)
//            }
//            if var appShowName = newValue?.blessGreetings {
//                appShowName = "“\(appShowName)”"
//                bookTitleLabel.text = appShowName
//            }
//
//            if newValue?.shareUrl?.isEmpty == true {
//                let url = QData.cache.string(forKey: QKeys.downurl.rawValue)
//                qrCodeImageView.image = UIImage.createQRCodeImage(url, image: R.image.icon())
//            } else {
//                let shareUrl = (newValue?.shareUrl ?? "").removingPercentEncoding ?? ""
//                qrCodeImageView.image = UIImage.createQRCodeImage(shareUrl, image: R.image.icon())
//            }
        }
    }

    func refreshLayout() {
        var goodsImageViewHeight = 0.0
        if shareModel?.giftPictureShareUrlType == 2 {
            goodsImageViewHeight = 180.fit
        } else {
            goodsImageViewHeight = 174.fit
        }
        goodsBgView.snp.updateConstraints { make in
            make.height.equalTo(BlessShareView.goodsBgViewOtherHeight + goodsImageViewHeight)
        }
        self.setNeedsLayout()
        self.layoutIfNeeded()
        self.blessingWordsLabel.sizeToFit()
       
        viewHight = BlessShareView.height + self.blessingWordsLabel.frame.size.height + BlessShareView.goodsBgViewOtherHeight + goodsImageViewHeight
        si.addGradientColor(
            to: CGRect(x: 0, y: 0, width: QWidthScreen, height: viewHight),
            colors: [UIColor.adapterColor("#7A654A", 1).cgColor, UIColor.adapterColor("#A88C6A").cgColor],
            locations: [0, 1],
            start: CGPoint(x: 0.5, y: 1),
            end: CGPoint(x: 0.5, y: 0)
        )
    }
    
    // MARK: - Getter

    private lazy var bgView: UIView = {
        let view = UIView()
        return view
    }()

    private lazy var backgoundTopImageView: UIImageView = {
        let imageView = UIImageView(ossImageName: "moon_cake_share_top")
        return imageView
    }()

    private lazy var backgoundBottomImageView: UIImageView = {
        let imageView = UIImageView(ossImageName: "moon_cake_share_bottom")
        return imageView
    }()

    /// 虚线
    private lazy var dashLineImageView: UIImageView = {
        let imageView = UIImageView.initDashLine(lineWith: QWidthScreen - 25 * 2, dashColor: UIColor.adapterColor("#8A6D3F"), lengths: [5, 5])
        return imageView
    }()

    private lazy var userImageView = UIImageView().then { imageView in
        imageView.cornerRadius = 36.fit/2
        imageView.contentMode = .scaleAspectFill
        imageView.borderColor = UIColor.adapterColor("#C1C1C1")
        imageView.borderWidth = 0.5
        let gender = SiSYPHEAuth.userModel?.accountResponse?.gender
        let placeholder = gender == .female ? R.image.pld_avatar_female() : R.image.pld_avatar_male()
        imageView.si.loadImagePath(path: SiSYPHEAuth.userModel?.avatarUrl, placeholder: placeholder)
    }

    private lazy var userNameLabel = UILabel.label(.xMedium(14).fit, textColor: UIColor.adapterColor("#2F210D", 1), text: "\(SiSYPHEAuth.userModel?.nickName ?? "")").then { label in
        label.numberOfLines = 2
        label.textAlignment = .left
    }

    private lazy var markLabel = UILabel.label(.xMedium(14).fit, textColor: UIColor.adapterColor("#2F210D", 0.6), text: "送您一份中秋好礼").then { label in
        label.textAlignment = .left
    }
    
    private lazy var goodsBgView = UIImageView(ossImageName: "bless_bottom_bg")
    
    private lazy var blessingWordsLabel: UILabel = {
        let label = UILabel()
        label.font = .xMedium(17.fit)
        label.textAlignment = .left
        label.textColor = UIColor.adapterColor("#4B391F")
        label.text = "清风明月，人间良辰，常安常乐，月圆人圆中秋快乐！"
        label.numberOfLines = 0
        return label
    }()

    private lazy var bookImageView = UIImageView().then {
        $0.contentMode = .scaleAspectFill
        $0.si.viewRadius(8)
    }

    private lazy var shadowView = UIView().then { _ in
    }

    private lazy var detailLabel = UILabel.label(.xRegular(12).fit, textColor: UIColor.adapterColor("#93846A"), text: "您的礼盒正在向您飞奔而来～")

    private lazy var qrCodeView = ShareKitQrCodeView().then { codeView in
        codeView.type = .bless
    }
}
