//
//  CherishDateContentShareView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/12/29.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import enum SiSYPHEBase.VerticalAlignment
import class SiSYPHEBase.SISLabel
import let SiSYPHEBase.QWidthScreen
import UIKit


class CherishDateContentShareView: UIView {

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }

    required init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func layoutSubviews() {
        super.layoutSubviews()
        self.shapeLayer.frame = CGRect.init(x: -12, y: 168.fit, width: self.frame.size.width, height: 0.5)
        let path: CGMutablePath = CGMutablePath()
        path.move(to: CGPoint(x: 0, y: 0))
        path.addLine(to: CGPoint(x: QWidthScreen-40, y: 0))
        self.shapeLayer.path = path
    }

    var model: FocusConfigCalendarModel? {
        didSet {
            self.coverImageView.exp_loadImagePath(path: model?.appImgUrl,
                                                  placeholder: R.image.store_goods_pld(), true)
            if let author = model?.author, author.count > 0 {
                self.authorLabel.text = author
            } else {
                self.authorLabel.text = ""
            }
            self.pressLabel.text = self.model?.press

            if let bookName = model?.bookName, bookName.count > 0 {
                self.titleLabel.text = "《\(model?.bookName ?? "")》"
            } else {
                self.titleLabel.text = ""
            }
            let excerpt = model?.excerpt
            self.briefLabel.text = excerpt
            self.briefLabel.si.lineHeight(18, .justified, lineBreakMode: .byTruncatingTail)
            
            let type = model?.calendarType ?? .norm
            var qrcodeUrl = "\(QWebUrl.cherishCalendarShareUrl)?calendarDate=\(model?.shareCalendarDate ?? "")"
            if type == .zodiac {
                qrcodeUrl = qrcodeUrl + "&type=dragon"
            }
            self.qrCodeView.shareDateStr = qrcodeUrl
        
            self.setNeedsLayout()
            self.layoutIfNeeded()
        }
    }

    // MARK: - viewLayout
    func viewLayout() {
        self.addSubview(self.backgoundImageView)
        self.backgoundImageView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }

        self.addSubview(self.contentChildView)
        self.contentChildView.snp.makeConstraints { make in
            make.top.equalTo(30)
            make.left.equalTo(12)
            make.right.equalTo(-12)
            make.bottom.equalTo(-10)
        }

        self.contentChildView.addSubview(self.coverImageView)
        self.coverImageView.snp.makeConstraints { make in
            make.left.top.equalToSuperview()
            make.size.equalTo(CGSize.init(width: 90.fit, height: 135.fit))
        }

        self.contentChildView.addSubview(self.coverImageMarkView)
        self.coverImageMarkView.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.left.equalTo(-13)
        }

        self.contentChildView.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { make in
            make.left.equalTo(self.coverImageView.snp.right).offset(12)
            make.right.equalToSuperview()
            make.top.equalTo(self.coverImageView.snp.top)
        }

        self.contentChildView.addSubview(self.briefLabel)
        self.briefLabel.snp.makeConstraints { make in
            make.left.right.equalTo(self.titleLabel)
            make.top.equalTo(self.titleLabel.snp.bottom).offset(2)
            make.bottom.equalTo(self.coverImageView.snp.bottom)
        }

        self.contentChildView.addSubview(self.pressLabel)
        self.pressLabel.snp.makeConstraints { make in
            make.top.equalTo(self.coverImageView.snp.bottom).offset(6)
            make.left.equalToSuperview()
            make.right.equalTo(-150)
        }

        self.contentChildView.addSubview(self.authorLabel)
        self.authorLabel.snp.makeConstraints { make in
            make.right.equalToSuperview()
            make.top.equalTo(self.coverImageView.snp.bottom).offset(6)
            make.left.equalTo(-110)
        }
        self.contentChildView.layer.addSublayer(self.shapeLayer)

        self.contentChildView.addSubview(self.qrCodeView)
        
        qrCodeView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.height.equalTo(ShareKitQrCodeView.height)
            make.top.equalTo(self.coverImageView.snp.bottom).offset(30)
        }
    
    }

    lazy var backgoundImageView: UIImageView = {
        let backgoundImageView = UIImageView()
        backgoundImageView.si.viewRadius(8)
        backgoundImageView.image = R.image.bottom_bg()
        backgoundImageView.clipsToBounds = true
        backgoundImageView.contentMode = .scaleAspectFill
        backgoundImageView.isUserInteractionEnabled = true
        return backgoundImageView
    }()

    lazy var contentChildView: UIView = {
        let childView = UIView()
        childView.backgroundColor = .clear
        return childView
    }()

    lazy var coverImageView: ImageShadowBaseView = {
        let coverImageView = ImageShadowBaseView()
        coverImageView.style = ImageShadowBaseViewStyle.high.shadowLayerType
        let subImageView = coverImageView.viewWithTag(19999)
        subImageView?.layer.borderColor = UIColor(hex: 0xCCCCCC)!.cgColor
        subImageView?.layer.borderWidth = 0.5
        return coverImageView
    }()

    lazy var coverImageMarkView: UIImageView = {
        let markView = UIImageView()
        markView.image = R.image.left_book_mark()
        return markView
    }()

    lazy var titleLabel: UILabel = {
        let titleLabel = UILabel()
        titleLabel.font = .sBold(14).fit
        titleLabel.textAlignment = .justified
        titleLabel.backgroundColor = .clear
        titleLabel.textColor = UIColor.black.withAlphaComponent(0.9)
        titleLabel.text = "《理商》"
        titleLabel.numberOfLines = 2
        titleLabel.setContentHuggingPriority(.required, for: .vertical)
        return titleLabel
    }()

    lazy var authorLabel: UILabel = {
        let authorLabel = UILabel()
        authorLabel.font = .xLight(11).fit
        authorLabel.textAlignment = .right
        authorLabel.backgroundColor = .clear
        authorLabel.textColor = UIColor(hex: 0xa6a6a6)!
        authorLabel.text = "斯坦诺维奇/理查德 韦斯特/玛吉 托普拉克"
        return authorLabel
    }()

    lazy var pressLabel: UILabel = {
        let pressLabel = UILabel()
        pressLabel.font = .xLight(11).fit
        pressLabel.textAlignment = .left
        pressLabel.backgroundColor = .clear
        pressLabel.textColor = UIColor(hex: 0xa6a6a6)!
        pressLabel.text = "机械工业出版社"
        return pressLabel
    }()

    lazy var briefLabel: SISLabel = {
        let briefLabel = SISLabel()
        briefLabel.font = .xRegular(11).fit
        briefLabel.verticalAlignment = .VerticalAlignmentTop
        briefLabel.textAlignment = .right
        briefLabel.lineBreakMode = .byTruncatingTail
        briefLabel.numberOfLines = 0
        briefLabel.backgroundColor = .clear
        briefLabel.text = "。"
        briefLabel.si.lineHeight(18.fit, .justified, lineBreakMode: .byTruncatingTail)
        briefLabel.textColor = .x7A7A7A
        return briefLabel
    }()

    lazy var  shapeLayer: CAShapeLayer = {
        let shapeLayer = CAShapeLayer()
        shapeLayer.position = CGPoint(x: 0, y: 0)
        shapeLayer.fillColor = UIColor.clear.cgColor
        shapeLayer.strokeColor = UIColor(hex: 0xa3a3a3)!.cgColor
        shapeLayer.lineWidth = 0.5
        shapeLayer.lineJoin = .round
        shapeLayer.lineDashPhase = 0
        shapeLayer.lineDashPattern = [NSNumber(value: 3), NSNumber(value: 3)]
        return shapeLayer
    }()

    lazy var qrCodeView = ShareKitQrCodeView().then { codeView in
        codeView.backgroundColor = UIColor.clear
        codeView.type = .cardCalendarDigest
        
        codeView.shopImageView.snp.updateConstraints { make in
            make.left.equalTo(2)
        }

        codeView.lineView.snp.updateConstraints { make in
            make.left.equalTo(codeView.shopImageView.snp.right).offset(12)
        }
        
        codeView.logoImageView.snp.updateConstraints { make in
            make.left.equalTo(codeView.lineView.snp.right).offset(12)
        }
        
        codeView.qrCodeImageView.snp.updateConstraints { make in
            make.right.equalTo(-2)

        }
    }
}
