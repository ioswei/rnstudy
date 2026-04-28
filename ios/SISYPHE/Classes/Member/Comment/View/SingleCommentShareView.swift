//
//  SingleCommentShareView.swift
//  SISYPHE
//
//  Created by 我心永恒 on 2020/9/21.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.SISLabel
import let SiSYPHEBase.QWidthScreen
import UIKit


class SingleCommentShareView: UIView, WriteOffLblProtocol {
    // MARK: - Lifecycle
    override init(frame: CGRect) {
        super.init(frame: frame)
        addSubview(backgroundView)
        self.layer.addSublayer(bgMaskLayer)
        addSubview(winWillTopIMG)
//        addSubview(shadowView)
        addSubview(avatarImageView)
        addSubview(nameLabel)
        addSubview(subTitleLabel)
        addSubview(ipAddressLabel)
        addSubview(doubleQuoteImageView)
        addSubview(commentContentLabel)
        addSubview(bottomWillBackView)
        addSubview(subjectView)
        addSubview(qrCodeView)
        addSubview(writeOffLbl)
        viewLayout()
    }
    override func layoutSubviews() {
        super.layoutSubviews()
        bgMaskLayer.frame.origin.x = self.bounds.origin.x
        bgMaskLayer.frame.origin.y = self.bounds.size.height - 100
        bgMaskLayer.frame.size.height = 100
        bgMaskLayer.frame.size.width = self.bounds.size.width
    }
    
    var contentTextHeight:CGFloat = QWidthScreen*520.0/335.0
    
    required init?(coder aDecoder: NSCoder) {
        super.init(coder: aDecoder)
    }
    // MARK: - model
    var mainInfo: CommentSubjectModel? {
        didSet {

            if let mainInfo = mainInfo {
                //mainInfo.refType = .shareWinWill测试数
                if mainInfo.refType == .winWill {
                    mainInfo.refType = .shareWinWill
                }

                subjectView.model = mainInfo
                self.qrCodeView.shareDateStr = mainInfo.shareUrl

                if mainInfo.refType == .shareWinWill {
                    winWillTopIMG.isHidden = false
                    bgMaskLayer.isHidden = false
                    self.bottomWillBackView.isHidden = false
                }
            }
        }
    }
    var shareModel: CommentListModel? {
        willSet {
            nameLabel.text = newValue?.name
            nameLabel.si.nikeNameOfficialLogo(isAdd: newValue?.isOfficialAccount ?? false, logoUrlString: newValue?.officialIdentityImageUrl ?? "")
            ipAddressLabel.text = newValue?.showIpAddress
            if newValue?.status == .writeOff {
                self.avatarImageView.image = R.image.ic_writeoff()
                self.nameLabel.text = newValue?.userCode
                self.nameLabel.textColor = .x7A7A7A
                self.writeOffLbl.isHidden = false
            } else {
                avatarImageView.si.loadImagePath(path: newValue?.avatarUrl, placeholder: newValue?.deaultImage, true)
                self.nameLabel.textColor = .black
                self.writeOffLbl.isHidden = true
            }
            if let desc = newValue?.content {
                let contentStr = NSString.init(format: "\(desc)" as NSString)
                
                let attributedString = NSMutableAttributedString(string: desc)
                let paragraphStyle = NSMutableParagraphStyle()
                paragraphStyle.lineSpacing = 5.fit
                
                if contentStr.length > 64 {
                    let length = contentStr.length
                    attributedString.addAttributes([NSAttributedString.Key.font: UIFont.sMedium15,
                                                    NSAttributedString.Key.paragraphStyle : paragraphStyle,
                                                    NSAttributedString.Key.kern             : 0.7.fit], range: NSRange(location: 0, length: length))
                    commentContentLabel.attributedText = attributedString
                    doubleQuoteImageView.snp.remakeConstraints {
                        $0.leading.equalTo(avatarImageView.snp.leading)
                        $0.top.equalTo(avatarImageView.snp.bottom).offset(32.fit)
                    }
                }else{
                    let length = contentStr.length
                    attributedString.addAttributes([NSAttributedString.Key.font: UIFont.sMedium19,
                                                    NSAttributedString.Key.paragraphStyle : paragraphStyle,
                                                    NSAttributedString.Key.kern             : 1.3.fit], range: NSRange(location: 0, length: length))
                    commentContentLabel.attributedText = attributedString
                    doubleQuoteImageView.snp.remakeConstraints {
                        $0.leading.equalTo(avatarImageView.snp.leading)
                        $0.top.equalTo(avatarImageView.snp.bottom).offset(59.fit)
                    }
                }
                
                let height = attributedString.boundingRect(
                    with: CGSize(width: QWidthScreen - 26.fit, height: 10000),
                    options: [.usesFontLeading, .usesLineFragmentOrigin],
                    context: nil
                ).height
                var addition: CGFloat = 365
                if contentStr.length <= 64 {
                    addition = 400
                }
                if height+addition > QWidthScreen*520.0/335.0{
                    contentTextHeight = height+addition
                }else{
                    contentTextHeight = QWidthScreen*520.0/335.0
                }
            }
        }
    }
    lazy var writeOffLbl = self.getWriteOffLbl()
    // MARK: - Getter
    
    private lazy var bottomWillBackView = UIImageView().then {
        $0.image = R.image.will_bot_grad()
        $0.isHidden = true
    }
    
    lazy var qrCodeView = ShareKitQrCodeView().then { codeView in
        codeView.type = .comment
    }
    
    private lazy var subjectView = CommentTopSubjectView().then {
        $0.isUseShare = true
    }
    lazy var shotView = UIImageView().then { _ in
    }
    lazy var doubleQuoteImageView = UIImageView().then {
        $0.image = R.image.single_comment_share()
        $0.clipsToBounds = true
        $0.contentMode = .scaleAspectFit
    }
    lazy var avatarImageView = UIImageView().then {
        $0.image = R.image.pld_avatar_female()
        $0.cornerRadius = 20
        $0.si.addHeaderBorder()
        $0.clipsToBounds = true
        $0.contentMode = .scaleAspectFill
    }
    
    private lazy var backgroundView = UIImageView(ossImageName: "readCalendarShareImg")

    lazy var nameLabel = UILabel().then {
        $0.textColor = .black
        $0.font = .xRegular(18)
        $0.text = ""
    }
    lazy var subTitleLabel = UILabel().then {
        $0.textColor = .black
        $0.alpha = 0.6
        $0.font = .xRegular(10)
        $0.text = "发表了一条评论"
    }
    
    lazy var ipAddressLabel = UILabel().then {
        $0.textColor = .x7A7A7A
        $0.font = .xRegular(12)
        $0.text = ""
    }
    
    lazy var commentContentLabel = SISLabel().then {
        $0.textColor = .black
        $0.font = .sMedium18
        $0.numberOfLines = 0
        $0.text = ""
    }
    lazy var winWillTopIMG = UIImageView(image: R.image.share_winwill_top()).then {
        $0.isHidden = true
    }
    lazy var bgMaskLayer = CAGradientLayer().then {
        $0.colors = [UIColor.adapterColor("#F0E0CB", 0.6).cgColor,
                     UIColor.adapterColor("#F4F0E6", 0.0).cgColor]
        $0.startPoint = CGPoint(x: 0.5, y: 1)
        $0.endPoint = CGPoint(x: 0.5, y: 0)
        $0.isHidden = true
    }
    var captureLongImage: UIImage?
    // MARK: - viewLayout
    func viewLayout() {
        backgroundView.snp.makeConstraints {
            $0.edges.equalToSuperview()
        }

        winWillTopIMG.snp.makeConstraints { (make) in
            make.width.equalTo(168*1.2)
            make.height.equalTo(123*1.2)
            make.right.top.equalToSuperview()
        }

        avatarImageView.snp.makeConstraints {
            $0.top.equalTo(32.fit)
            $0.left.equalTo(16.fit)
            $0.height.width.equalTo(40)
        }
        nameLabel.snp.makeConstraints {
            $0.top.equalTo(avatarImageView.snp.top)
            $0.left.equalTo(avatarImageView.snp.right).offset(12.fit)
        }
        writeOffLbl.snp.makeConstraints { (maker) in
            maker.left.equalTo(nameLabel.snp.right).offset(5)
            maker.centerY.equalTo(nameLabel)
        }
        subTitleLabel.snp.makeConstraints {
            $0.top.equalTo(nameLabel.snp.bottom).offset(2.fit)
            $0.left.equalTo(nameLabel.snp.left)
        }
        ipAddressLabel.snp.makeConstraints { make in
            make.left.equalTo(subTitleLabel)
            make.top.equalTo(subTitleLabel.snp.bottom).offset(3)
        }
        doubleQuoteImageView.setContentHuggingPriority(.required, for: .vertical)
        doubleQuoteImageView.snp.makeConstraints {
            $0.leading.equalTo(avatarImageView.snp.leading)
            $0.top.equalTo(avatarImageView.snp.bottom).offset(59)
            $0.height.equalTo(20)
            $0.width.equalTo(28)
        }
        bottomWillBackView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
        }

        commentContentLabel.snp.makeConstraints {
            $0.trailing.equalTo(-10.fit)
            $0.leading.equalTo(avatarImageView.snp.leading)
            $0.top.equalTo(doubleQuoteImageView.snp.bottom).offset(10.fit)
//            $0.bottom.greaterThanOrEqualTo(subjectView.snp.bottom).offset(-104.fit).priority(998)
        }
        subjectView.snp.makeConstraints {
            $0.bottom.equalTo(qrCodeView.snp.top).offset(-20.fit)
            $0.left.equalTo(16.fit)
            $0.right.equalTo(-16.fit)
            $0.height.equalTo(90)
        }

        qrCodeView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(ShareKitQrCodeView.height)
        }

    }
}
