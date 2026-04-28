//
//  BookDigestAssembleView.swift
//  SISYPHE
//
//  Created by awl on 2022/12/5.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin
import UIKit
import SnapKit
import Then
import Kingfisher
import class SiSYPHEOCLegacy.CCColorCube

class BookAssembleShareView: UIView {

    var viewHight: CGFloat = (QWidthScreen - 40) * (520.0 / 335.0)
    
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
        self.logoView.addSubviews([self.logo, self.qrCodeImageView, self.qrNameLabel])
        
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
            make.height.equalTo(89)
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
            make.right.equalTo(-5)
            make.bottom.equalTo(bookIconContent.snp.bottom).offset(-7)
        }
        authorLabel.snp.makeConstraints { make in
            make.left.right.equalTo(pressLabel)
            make.bottom.equalTo(pressLabel.snp.top)
        }
        bookTitleLabel.snp.makeConstraints { make in
            make.left.right.equalTo(pressLabel)
            make.bottom.equalTo(authorLabel.snp.top).offset(-4)
        }
        
        self.logo.snp.makeConstraints { make in
            make.leading.equalTo(kMargin)
            make.top.equalToSuperview().offset(25)
            make.size.equalTo(CGSize(width: 76, height: 42))
        }
        self.qrCodeImageView.snp.makeConstraints { make in
            make.trailing.equalToSuperview().offset(-kMargin)
            make.top.equalTo(kMargin)
            make.width.height.equalTo(48)
        }
        self.qrNameLabel.snp.makeConstraints { make in
            make.top.equalTo(qrCodeImageView.snp.bottom).offset(4)
            make.centerX.equalTo(qrCodeImageView)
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
            let bookTitleStr = ugcModel.spuName
            let authorStr = ugcModel.authorName
            let pressStr = ugcModel.pressName
            let desStrArray = ugcModel.digestList
            
            // 处理吸色
            self.handleColor(iconStr: iconStr)
            // 添加子view
            self.handlySubView(desStrArray: desStrArray)

            let shareUrl = (model.shareUrl ?? "").removingPercentEncoding ?? ""
            self.qrCodeImageView.image = UIImage.createClearQRCodeImage(text: shareUrl)
            
            let avatarPlaceholder = ugcModel.genderType == .female ? R.image.pld_avatar_female() : R.image.pld_avatar_male()
            self.userHeadView.si.loadImagePath(path:ugcModel.avatarUrl, placeholder: avatarPlaceholder)
            self.nikeNameLabel.text = ugcModel.userName
            
            
            self.timeLabel.text = timeStr
            self.bookIcon.si.loadBookImagePath(path: iconStr, placeholder: R.image.store_goods_pld(), true)
            self.bookTitleLabel.text = bookTitleStr
            self.authorLabel.text = authorStr
            self.pressLabel.text = pressStr
            
            self.setNeedsLayout()
            self.layoutIfNeeded()
            
            if let subView = self.bottomSchemeView.subviews.last {
                let diffHeight = self.bottomSchemeView.frame.height
                if diffHeight > (BookCommentShareView.minHeight + 1.0) {

                    subView.snp.updateConstraints { make in
                        make.bottom.equalTo(-BookCommentShareView.bottomMargin)
                    }
                } else {
                    subView.snp.remakeConstraints { make in
                        make.left.right.equalToSuperview()
                        
                        if let secondView = self.lastSecondView {
                            make.top.equalTo(secondView.snp.bottom).offset(marginHeight)
                        } else {
                            make.top.equalTo(topHeight)
                        }
                    }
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
    
    func handlySubView(desStrArray: [String]) {
        for (_, subView) in bottomSchemeView.subviews.enumerated(){
            if subView is BookAssembleSubView {
                subView.removeFromSuperview()
            }
        }

       
        var tempSubView = BookAssembleSubView()
        
        for (index, str) in desStrArray.enumerated(){
            
            let subView = BookAssembleSubView()
            subView.desLabel.text = str
            bottomSchemeView.addSubview(subView)
            
            subView.snp.makeConstraints { make in
                make.left.right.equalToSuperview()
                if index == 0 {
                    make.top.equalTo(topHeight)
                } else {
                    make.top.equalTo(tempSubView.snp.bottom).offset(marginHeight)
                }
                if index == desStrArray.count - 1 {
                    make.bottom.equalTo(-BookCommentShareView.bottomMargin)
                }
            }
            if index != desStrArray.count - 1 {
                tempSubView = subView
                lastSecondView = tempSubView
            }
            
        }
    }
    
    var lastSecondView: BookAssembleSubView?
    
    let topHeight: CGFloat = 16
    let marginHeight: CGFloat = 14
    
    let topSchemeView = UIView().then { view in
        view.backgroundColor = UIColor.adapterColor("#757575", 0.6)
    }
    
    let bottomSchemeView = UIView().then { view in
        view.backgroundColor = UIColor.adapterColor("#424242")
    }
    
    let logoView = UIView().then { view in
        view.backgroundColor = UIColor.white
    }
    
    let logo = UIImageView(image: R.image.ic_share_logo())
    
    let qrCodeImageView = UIImageView().then { imageView in
        imageView.backgroundColor = .white
    }
    
    let qrNameLabel = UILabel().then { label in
        label.font = .xRegular(9)
        label.textColor = .x7A7A7A
        label.textAlignment = .center
        label.numberOfLines = 0
        label.text = "查看更多书摘"
    }
    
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
        label.text = "分享了自己的书摘"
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

class BookAssembleSubView: UIView {
    
    lazy var circleRadius: CGFloat = 2.5
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.addSubviews([circleView, desLabel])
        desLabel.snp.makeConstraints { make in
            make.top.bottom.equalToSuperview()
            make.left.equalTo(27)
            make.right.equalTo(-kMargin)
        }
        
        circleView.snp.makeConstraints { make in
            make.width.height.equalTo(2 * circleRadius)
            make.top.equalTo(7)
            make.left.equalTo(14)
        }
        
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    lazy var desLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = UIColor.adapterColor("#FFFFFF")
        label.numberOfLines = 0
        label.textAlignment = .left
        label.text = "邀你参与《小王子》MINI纪念版订阅活动， \n和我一起守护小王子的童心宇宙吧！"
        label.si.lineHeight(22, .left, lineBreakMode: .byTruncatingTail)
    }
    
    lazy var circleView = UIView().then { view in
        view.backgroundColor = UIColor.adapterColor("#FFFFFF", 0.4)
        view.cornerRadius = circleRadius
    }
    
}
