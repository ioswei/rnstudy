//
//  BookDetailInfoModule.swift
//  SISYPHE
//
//  Created by Link on 2023/1/16.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import UIKit
import SiSYPHEUrlRoutes

class BookDetailInfoModule: UIView {
    
    var displaySkuCode = ""
    var pressPopViewUseModel: LifeModel?
    
    // 作者专用model, list-author-info-by-spu接口获得
    var authorModel = [AuthorModel]()
    
    lazy var photoBrowserAnimator: PhotoBrowserAnimator = PhotoBrowserAnimator()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        setUI()
        let tapGes = UITapGestureRecognizer(target: self, action: #selector(imageViewClick))
        icon.addGestureRecognizer(tapGes)
        
        timeLabel.addGestureRecognizer(UITapGestureRecognizer.init(target: self, action: #selector(jumpPublishClick)))
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    var model: GoodsResultModel = GoodsResultModel() {
        didSet {
            self.bookTitleLabel.text = self.model.appShowName
            self.icon.exp_loadImagePath(path: model.appImgUrl, placeholder: R.image.store_goods_pld(), true)
            
            var desComtent = ""
            let pressName = model.pressDisplayText
            var publishDate = model.pressInfo?.publishDate ?? model.pressPublishDate
            publishDate = publishDate.replacingOccurrences(of: "/", with: "-")
            // 字符串拼接
            desComtent = newJoinedAuthorName(at: authorModel)
            desComtent = String(desComtent.dropLast(3))
            
            if !desComtent.isEmpty && !pressName.isEmpty {
                desComtent.append(contentsOf: " | \(pressName)")
            }
            if !desComtent.isEmpty && !publishDate.isEmpty {
                desComtent.append(contentsOf: " | \(publishDate)出版")
            }
            
            if !desComtent.isEmpty {
                var contentString = NSMutableAttributedString.init(string: desComtent)
                contentString.addAttribute(.font, value: UIFont.xRegular(12), range: NSRange(location: 0, length: desComtent.count))
                let width = QWidthScreen-(16+60+12+16)
                let lines = contentString.si.lines(width)
                if lines.count > 2 {
                    let length = lines.prefix(2).reduce(0, { $0 + CTLineGetStringRange($1).length })
                    let truncationTokenWidth: CGFloat = 13
                    var maxLength = 0
                    
                    maxLength = min(CTLineGetStringIndexForPosition(lines[1], CGPoint(x: width - truncationTokenWidth, y: 0)), length)-2
                    
                    contentString = {
                        let attributedText = NSMutableAttributedString(attributedString: contentString.attributedSubstring(from: NSRange(location: 0, length: maxLength)))
                        attributedText.append(NSMutableAttributedString.init(string: "..."))
                        return attributedText
                    }()
                }
                // 图片
                let attachment = NSTextAttachment()
                attachment.image = EFIconFontSisypheTool.imageArrowRight(color: .x999999, size: 12)
                attachment.bounds = CGRect(x: 0, y: -2, width: 12, height: 12)
                // 图文string
                let imageString = NSAttributedString(attachment: attachment)
                contentString.append(imageString)
                self.timeLabel.attributedText = contentString
            } else {
                self.timeLabel.text = ""
            }
        }
    }
    
    // 新的拼接方法
    func newJoinedAuthorName(at authors: [AuthorModel]) -> String {
        let arr1 = authors.filter({$0.authorType == 1})
        let arr2 = authors.filter({$0.authorType == 2})
        let arr3 = authors.filter({$0.authorType == 3})
        let arr4 = authors.filter({$0.authorType == 4})
        let arr7 = authors.filter({$0.authorType == 7})
        let arr8 = authors.filter({$0.authorType == 8})
        
        var contentString = ""
        if arr1.count > 0 {
            contentString += arr1.map({$0.showBookAuthorName}).joined(separator: " ") + " 著 | "
        }
        
        if arr2.count > 0 {
            contentString += arr2.map({$0.showBookAuthorName}).joined(separator: " ") + " 译 | "
        }
        
        if arr3.count > 0 {
            contentString += arr3.map({$0.showBookAuthorName}).joined(separator: " ") + " 编 | "
        }
        
        if arr4.count > 0 {
            contentString += arr4.map({$0.showBookAuthorName}).joined(separator: " ") + " 绘 | "
        }
        
        if arr7.count > 0 {
            contentString += arr7.map({$0.showBookAuthorName}).joined(separator: " ") + " 校注 | "
        }
        
        if arr8.count > 0 {
            contentString += arr8.map({$0.showBookAuthorName}).joined(separator: " ") + " 注 | "
        }
        
        return contentString
    }
    
    @objc func jumpPublishClick() {
        routeToURL(SiSYPHEURLPathMap.routePressInfo.rawValue, ["data": pressPopViewUseModel?.toJSONString(), "skuCode": displaySkuCode])
    }
    
    func setUI() {
        addSubview(icon)
        icon.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.width.equalTo(60)
            make.height.equalTo(91)
            make.centerY.equalToSuperview()
        }
        
        addSubview(mainView)
        mainView.snp.makeConstraints { make in
            make.left.equalTo(icon.snp.right).offset(12)
            make.right.equalToSuperview().inset(16)
            make.centerY.equalTo(icon)
        }
        
        mainView.addSubviews([bookTitleLabel,timeLabel])
        bookTitleLabel.snp.makeConstraints { make in
            make.left.top.right.equalToSuperview()
        }
        
        timeLabel.snp.makeConstraints { make in
            make.left.bottom.right.equalToSuperview()
            make.top.equalTo(bookTitleLabel.snp.bottom).offset(10)
        }
        
    }
    
    // MARK: - 事件
    @objc func imageViewClick() {
        let photoVC = PhotoBrowserController(index: 0, picURLs: [model.appImgUrl ?? ""], type: .single)
        photoVC.modalPresentationStyle = .custom
        photoVC.transitioningDelegate = photoBrowserAnimator
        photoVC.placeholderImage = R.image.store_goods_pld()
        si.getCurrentVC()?.present(photoVC, animated: true, completion: nil)
    }
    
    // MARK: - 控件
    let icon: ImageShadowBaseView = {
        let icon = ImageShadowBaseView()
        icon.style = ImageShadowConfig.bookLight
        icon.isUserInteractionEnabled = true
        return icon
    }()
    
    lazy var mainView: UIView = {
        let mainView = UIView()
        mainView.backgroundColor = .white
        mainView.isUserInteractionEnabled = true
        return mainView
    }()
    
    let bookTitleLabel: UILabel = {
        let label = UILabel()
        label.font = .sBold(14)
        label.textColor = .black
        label.numberOfLines = 2
        return label
    }()
    
    let timeLabel: UILabel = {
        let label = UILabel()
        label.text = ""
        label.font = .xRegular(12)
        label.textColor = .x7A7A7A
        label.numberOfLines = 2
        label.isUserInteractionEnabled = true
        return label
    }()
    
}
