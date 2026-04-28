//
//  SingleUGCCommendShareView.swift
//  SISYPHE
//
//  Created by alw on 2022/12/2.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.SISLabel
import let SiSYPHEBase.QWidthScreen
import UIKit
import Then
import SnapKit


class UGCCommendShareView: UIView, WriteOffLblProtocol {
    // MARK: - Lifecycle
    override init(frame: CGRect) {
        super.init(frame: frame)
        addSubview(backgroundView)
        addSubview(avatarImageView)
        addSubview(nameLabel)
        addSubview(subTitleLabel)
        addSubview(doubleQuoteImageView)
        addSubview(commentContentLabel)
        addSubview(subjectView)
        addSubview(readMonthView)
        addSubview(qrCodeView)
        addSubview(writeOffLbl)
        viewLayout()
    }

    var contentTextHeight:CGFloat = QWidthScreen*570.0/343.0

    required init?(coder aDecoder: NSCoder) {
        super.init(coder: aDecoder)
    }
    // MARK: - model
    var mainInfo: CommentSubjectModel? {
        didSet {

            if let mainInfo = mainInfo {
                self.qrCodeView.shareDateStr = mainInfo.shareUrl
                
                if mainInfo.review?.reviewType == .readList || mainInfo.review?.reviewType == .readDynamic {
                    //阅读月 书单 动态活动
                    readMonthView.model = mainInfo.review
                    readMonthView.snp.updateConstraints { maker in
                        maker.height.equalTo(readMonthView.viewHeight)
                    }
                    subjectView.viewHeight = readMonthView.viewHeight
                    subjectView.isHidden = true
                } else {
                    subjectView.model = mainInfo.review
                    self.subjectView.snp.updateConstraints { maker in
                        maker.height.equalTo(self.subjectView.viewHeight)
                    }
                    readMonthView.isHidden = true
                }
                
            }
        }
    }
    var shareModel: CommentListModel? {
        willSet {
            nameLabel.text = newValue?.name
            nameLabel.si.nikeNameOfficialLogo(isAdd: newValue?.isOfficialAccount ?? false, logoUrlString: newValue?.officialIdentityImageUrl ?? "")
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
                if height+addition > QWidthScreen*(570-139+subjectView.viewHeight)/343.0{
                    contentTextHeight = height+addition+50
                }else{
                    contentTextHeight = QWidthScreen*(570-139+subjectView.viewHeight)/343.0
                }
            }
        }
    }
    lazy var writeOffLbl = self.getWriteOffLbl()
    // MARK: - Getter


    lazy var qrCodeView = ShareKitQrCodeView().then { codeView in
        codeView.type = .comment
    }
    
    /// 书评 书摘
    private lazy var subjectView = UGCCommendShareBookView()
    /// 阅读月
    private lazy var readMonthView = ReadMonthContentView()
    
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

    lazy var commentContentLabel = SISLabel().then {
        $0.textColor = .black
        $0.font = .sMedium18
        $0.numberOfLines = 0
        $0.text = ""
    }

    var captureLongImage: UIImage?
    // MARK: - viewLayout
    func viewLayout() {
        backgroundView.snp.makeConstraints {
            $0.edges.equalToSuperview()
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
        doubleQuoteImageView.setContentHuggingPriority(.required, for: .vertical)
        doubleQuoteImageView.snp.makeConstraints {
            $0.leading.equalTo(avatarImageView.snp.leading)
            $0.top.equalTo(avatarImageView.snp.bottom).offset(59)
            $0.height.equalTo(20)
            $0.width.equalTo(28)
        }

        commentContentLabel.snp.makeConstraints {
            $0.trailing.equalTo(-10.fit)
            $0.leading.equalTo(avatarImageView.snp.leading)
            $0.top.equalTo(doubleQuoteImageView.snp.bottom).offset(10.fit)
        }
        
        subjectView.snp.makeConstraints {
            $0.bottom.equalTo(qrCodeView.snp.top).offset(-20.fit)
            $0.left.equalTo(16.fit)
            $0.right.equalTo(-16.fit)
            $0.height.equalTo(subjectView.viewHeight)
        }
        
        readMonthView.snp.makeConstraints {
            $0.bottom.equalTo(qrCodeView.snp.top).offset(-20.fit)
            $0.left.equalTo(16.fit)
            $0.right.equalTo(-16.fit)
            $0.height.equalTo(readMonthView.viewHeight)
        }
        
        qrCodeView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(ShareKitQrCodeView.height)
        }


    }

}
