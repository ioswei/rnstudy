//
//  BookDigestShareView.swift
//  SISYPHE
//
//  Created by awl on 2022/12/5.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//
import let SiSYPHEBase.kMargin
import let SiSYPHEBase.QWidthScreen
import UIKit
import SnapKit
import Then
import Kingfisher
import class SiSYPHEOCLegacy.CCColorCube


class BookDigestShareView: UIView {

    var viewHight: CGFloat = 0.0
    
    lazy var qrCodeView = ShareKitQrCodeView().then { codeView in
        codeView.type = .bookDigest
    }
    
    let colorCube: CCColorCube =  CCColorCube()
    override func layoutSubviews() {
        super.layoutSubviews()
        bookIconContent.addShadow(ofColor: UIColor.adapterColor("#000000", 0.2),
                               radius: 3,
                               offset: CGSize.init(width: 0, height: 5),
                               opacity: 1)
        
    }
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.addSubviews([topSchemeView, bottomSchemeView, logoView])
        self.topSchemeView.addSubviews([self.userHeadView, self.userNameView, dashLineView, bookIconContent, bookTitleLabel, authorLabel, pressLabel])
        self.bottomSchemeView.addSubviews([quoteImageView, commentTitleLabel, fromLineImageview, fromTitleLabel, notesTipLabel, notesLabel, notesLineView])
        self.logoView.addSubviews([qrCodeView])
        
        self.topSchemeView.snp.makeConstraints { make in
            make.top.left.right.equalToSuperview()
            make.height.equalTo(278)
            make.width.equalTo(QWidthScreen - 40)
        }
        self.bottomSchemeView.snp.makeConstraints { make in
            make.top.equalTo(topSchemeView.snp.bottom)
            make.left.right.equalToSuperview()
            make.height.greaterThanOrEqualTo(BookCommentShareView.minHeight).priority(.high)
        }
        self.logoView.snp.makeConstraints { make in
            make.top.equalTo(bottomSchemeView.snp.bottom)
            make.left.right.equalToSuperview()
            make.height.equalTo(ShareKitQrCodeView.height)
        }
        
        qrCodeView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }

        self.userHeadView.snp.makeConstraints { make in
            make.top.equalTo(16)
            make.left.equalTo(kMargin)
            make.height.width.equalTo(36)
        }
        self.userNameView.snp.makeConstraints { make in
            make.height.top.equalTo(userHeadView)
            make.left.equalTo(self.userHeadView.snp.right).offset(8)
        }
        self.dashLineView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(userNameView.snp.bottom).offset(16)
            make.height.equalTo(0.5)
        }
        bookIconContent.snp.makeConstraints { make in
            make.width.equalTo(112)
            make.height.equalTo(169)
            make.top.equalTo(dashLineView.snp.bottom).offset(23)
            make.left.equalTo(kMargin)
        }
        pressLabel.snp.makeConstraints { make in
            make.left.equalTo(bookIconContent.snp.right).offset(8)
            make.right.equalTo(-10)
            make.bottom.equalTo(bookIconContent.snp.bottom).offset(-7)
        }
        authorLabel.snp.makeConstraints { make in
            make.left.right.equalTo(pressLabel)
            make.bottom.equalTo(pressLabel.snp.top).offset(-2)
        }
        bookTitleLabel.snp.makeConstraints { make in
            make.left.right.equalTo(pressLabel)
            make.bottom.equalTo(authorLabel.snp.top).offset(-4)
        }
        
        quoteImageView.snp.makeConstraints { make in
            make.left.equalTo(kMargin)
            make.top.equalTo(kMargin)
            make.width.equalTo(14)
            make.height.equalTo(10)
        }
        
        commentTitleLabel.snp.makeConstraints { make in
            make.top.equalTo(quoteImageView.snp.bottom).offset(6)
            make.left.equalTo(kMargin)
            make.right.equalTo(-kMargin)
        }
        
        fromTitleLabel.snp.makeConstraints { make in
            make.right.equalTo(-kMargin)
            make.top.equalTo(commentTitleLabel.snp.bottom).offset(2)
        }
        
        fromLineImageview.snp.makeConstraints { make in
            make.right.equalTo(fromTitleLabel.snp.left).offset(-6)
            make.centerY.equalTo(fromTitleLabel)
            make.height.equalTo(1)
        }
        
        notesLineView.snp.makeConstraints { make in
            make.top.equalTo(fromTitleLabel.snp.bottom).offset(8)
            make.left.right.equalTo(commentTitleLabel)
            make.height.equalTo(0.5)
        }
        
        notesTipLabel.snp.makeConstraints { make in
            make.left.right.equalTo(commentTitleLabel)
            make.top.equalTo(notesLineView.snp.bottom).offset(8)
        }
        
        notesLabel.snp.makeConstraints { make in
            make.left.right.equalTo(commentTitleLabel)
            make.top.equalTo(notesTipLabel.snp.bottom).offset(5)
            make.bottom.equalTo(-BookCommentShareView.bottomMargin)
        }
        
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    // MARK: - Setter
    var shareModel: ShareModel? {
        didSet {
            guard let model = shareModel else { return }
            let ugcModel = model.ugcModel
            
            
            let timeStr = ugcModel.shareTime
            let iconStr = ugcModel.coverImageUrl
            var appShowName = ugcModel.spuName
            let authorStr = ugcModel.authorName
            let pressStr = ugcModel.pressName

            let reviewTitle = ugcModel.digestTitle
            let pageNum = ugcModel.pageNum
            let reviewContext = ugcModel.digestNote
            
            if appShowName.count > 10 {
                appShowName = appShowName.prefix(10) + "..."
            }
            
            // 处理吸色
            self.handleColor(iconStr: iconStr)
            
            
            self.qrCodeView.shareDateStr = model.shareUrl
            
            
            let avatarPlaceholder = ugcModel.genderType == .female ? R.image.pld_avatar_female() : R.image.pld_avatar_male()
            self.userHeadView.si.loadImagePath(path:ugcModel.avatarUrl, placeholder: avatarPlaceholder)
            self.nikeNameLabel.text = ugcModel.userName
            
            
            self.timeLabel.text = timeStr
            self.bookIcon.si.loadBookImagePath(path: iconStr, placeholder: R.image.store_goods_pld(), true)
            self.bookTitleLabel.text = appShowName
            self.authorLabel.text = authorStr
            self.pressLabel.text = pressStr
            // 添加间距
            self.commentTitleLabel.text = reviewTitle
            self.commentTitleLabel.si.lineHeight(24, kern: 0.3)
            
            if pageNum.count > 0 {
                self.fromTitleLabel.text = "摘自《\(appShowName)》第\(pageNum)页"
            } else {
                self.fromTitleLabel.text = "摘自《\(appShowName)》"
            }
            
            
            if reviewContext.count == 0 {
                self.notesLabel.isHidden = true
                self.notesLineView.isHidden = true
                self.notesTipLabel.isHidden = true
            } else {
                self.notesLabel.isHidden = false
                self.notesLineView.isHidden = false
                self.notesTipLabel.isHidden = false
                
                self.notesLabel.text = reviewContext
                self.notesLabel.si.lineHeight(22,kern: 0.3)
            }
            
            
            self.setNeedsLayout()
            self.layoutIfNeeded()
            
            let bottomHeight = self.bottomSchemeView.frame.height
            if bottomHeight > (BookCommentShareView.minHeight + 1.0) {
                notesLabel.snp.remakeConstraints { make in
                    make.left.right.equalTo(commentTitleLabel)
                    make.top.equalTo(notesTipLabel.snp.bottom).offset(5)
                    make.bottom.equalTo(-BookCommentShareView.bottomMargin)
                }
                
            } else {
                notesLabel.snp.remakeConstraints { make in
                    make.left.right.equalTo(commentTitleLabel)
                    make.top.equalTo(notesTipLabel.snp.bottom).offset(5)
                }

            }
            
        }
    }
    
    func refreshLayout() {
        self.setNeedsLayout()
        self.layoutIfNeeded()
        if logoView.frame.maxY > 0.0 {
            
            if logoView.frame.maxY <= BookCommentShareView.fixHight {
                self.viewHight = BookCommentShareView.fixHight
            } else {
                self.viewHight = logoView.frame.maxY
            }
            
        }
       
    }
    
    var backBorderColor: CGColor?
    
    // 处理吸色
    func handleColor(iconStr: String) {
        let type = QData.fetchThemebackColor(url: iconStr)
        let colors = QTools.shareColorsType(type: type)
        if colors.count >= 3 {
            if let startColor = colors.first as? UIColor, let endColor = colors[1] as? UIColor {
                self.bottomSchemeView.backgroundColor = startColor
                self.topSchemeView.backgroundColor = endColor
                self.backBorderColor = startColor.cgColor
            }
        }
        
        // 处理分享信息
        if let url = URL(string: iconStr) {
            KingfisherManager.shared.retrieveImage(with: url) { result in
                switch result {
                case .success(let imageResult):

                    if QData.isFindThemebackColor(url: iconStr) == false {
                        if let tintColor = self.colorCube.extractColors(
                            from: imageResult.image, flags: .init(rawValue: 5), count: 4
                        )?.first {
                            let colors = QTools.shareColors(tintColor: tintColor)
                            if colors.count >= 3 {
                                if let startColor = colors.first as? UIColor,
                                   let endColor = colors[1] as? UIColor,
                                   let type = colors.last as? BookDetailColorType {
                                    self.bottomSchemeView.backgroundColor = startColor
                                    self.topSchemeView.backgroundColor = endColor
                                    self.backBorderColor = startColor.cgColor
                                    QData.insertThemebackColor(url: iconStr, type: type)
                                }
                            }
                        }
                    }
                default:
                    break
                }
            }
        }
    }
    
    let topSchemeView = UIView().then { view in
        view.backgroundColor = UIColor.adapterColor("#757575", 0.6)
    }
    
    let bottomSchemeView = UIView().then { view in
        view.backgroundColor = UIColor.adapterColor("#424242")
    }
    
    let logoView = UIView().then { view in
        view.backgroundColor = UIColor.white
    }
    
    let quoteImageView = UIImageView(image: R.image.digest_quote_share()).then { imageView in
        imageView.alpha = 0.5
    }
    
    let commentTitleLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(16)
        label.text = "抑郁症在现代社会越来越常见，了解抑郁症的真相，才能航过抑郁的最大限制。抑郁症在现代社会越来越常见，了解抑郁症的真相，才能航过了解抑郁症的真相，才能航过。了"
        label.si.lineHeight(24)
        label.textColor = UIColor.white
        label.numberOfLines = 0
        return label
    }()
    
    let fromLineImageview = UIImageView(image: R.image.digest_line_share())
    
    let fromTitleLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(14)
        label.text = "摘自《世纪敦煌》第120页"
        label.textColor = UIColor.white
        label.numberOfLines = 1
        label.lineBreakMode = .byTruncatingTail
        return label
    }()
    
    let notesTipLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(14)
        label.text = "书摘随记："
        label.textColor = UIColor.white
        return label
    }()
    
    let notesLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(14)
        label.text = "书摘随记：很喜欢《鲁迅箴言》中的这三句话，改变了我许多。很喜欢这本书中。"
        label.si.lineHeight(22)
        label.textColor = UIColor.white
        label.lineBreakMode = .byTruncatingTail
        label.numberOfLines = 0
        return label
    }()
    
    let notesLineView: UIView = {
        let view = UIView()
        view.backgroundColor = UIColor.adapterColor("#FFFFFF", 0.4)
        return view
    }()
    
    
    lazy var userHeadView = UIImageView(image: R.image.pld_avatar_female()).then { view in
        view.cornerRadius = (36)/2.0
        view.layer.borderColor = UIColor.xC1C1C1.cgColor
        view.layer.borderWidth = 0.5
    }
    
    lazy var userNameView = UIView().then { view in
        view.addSubviews([self.nikeNameLabel, self.nikeNameRightDesLabel, self.timeLabel])
        self.nikeNameLabel.snp.makeConstraints { make in
            make.left.equalToSuperview()
            make.top.equalToSuperview().offset(2)
        }
        self.nikeNameRightDesLabel.snp.makeConstraints { make in
            make.centerY.equalTo(nikeNameLabel)
            make.left.equalTo(self.nikeNameLabel.snp.right).offset(4)
        }
        self.timeLabel.snp.makeConstraints { make in
            make.bottom.equalToSuperview()
            make.left.equalToSuperview()
        }
        
    }
    
    let dashLineView: UIImageView = UIImageView.initDashLine(lineWith: QWidthScreen-40, dashColor: .adapterColor("#FFFFFF", 0.5))
    
    lazy var bookIcon: ImageCommodityView = {
        let imgView = ImageCommodityView()
        imgView.cornerRadius = 3.0
        return imgView
    }()
    
    lazy var bookIconContent: UIView = {
        let view = UIView()
        view.addSubview(self.bookIcon)
        self.bookIcon.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        return view
    }()
    
    let nikeNameLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = UIColor.white
        label.text = "nolenolenz"
    }
    
    let nikeNameRightDesLabel = UILabel().then { label in
        label.font = .xRegular(12).fit
        label.textColor = UIColor.white
        label.text = "发布了书摘"
    }
    
    let timeLabel = UILabel().then { label in
        label.font = .xRegular(10)
        label.textColor = UIColor.adapterColor("#FFFFFF", 0.6)
        label.text = "2022-11-12"
    }
    
    private let bookTitleLabel : UILabel = {
        let label = UILabel()
        label.font = .sBold(19)
        label.text = "盗墓笔记"
        label.textColor = UIColor.white
        label.textAlignment = .left
        label.lineBreakMode = .byCharWrapping
        label.numberOfLines = 2
        return label
    }()

    private let authorLabel : UILabel = {
        let label = UILabel()
        label.font = .sRegular(11)
        label.text = "[中]南派三叔"
        label.textColor = UIColor.adapterColor("#F0F0F0")
        label.numberOfLines = 1
        label.textAlignment = .left
        label.lineBreakMode = .byTruncatingTail
        label.setContentHuggingPriority(.required, for: .horizontal)
        return label
    }()
    
    private let pressLabel : UILabel = {
        let label = UILabel()
        label.font = .sRegular(11)
        label.text = "人民教育出版社"
        label.textColor = UIColor.adapterColor("#F0F0F0")
        label.numberOfLines = 1
        label.textAlignment = .left
        label.lineBreakMode = .byTruncatingTail
        return label
    }()

}
