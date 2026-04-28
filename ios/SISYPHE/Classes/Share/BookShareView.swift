//
//  BookShareView.swift
//  SISYPHE
//
//  Created by BANYAN on 2019/11/19.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import SnapKit
import SwifterSwift
import Then
import UIKit


class BookShareView: UIView {
    // (QWidthScreen - 40) * (520.0 / 335.0)
    static let height: CGFloat = 599
    
    // MARK: - Lifecycle
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .white
        
        self.addSubview(bookBottomImageView)
        self.addSubview(shadowView)
        shadowView.addSubview(bookImageView)
        self.addSubview(bookTitleLabel)
        self.addSubview(bookAuthorLabel)
        self.addSubview(bookDescriptionLabel)
        self.addSubview(qrCodeView)

        // Layout
        bookBottomImageView.snp.makeConstraints {
            $0.edges.equalToSuperview()
        }
        
        bookImageView.snp.makeConstraints {
            $0.edges.equalToSuperview()
        }
        
        shadowView.snp.makeConstraints {
            $0.top.equalTo(80)
            $0.width.equalTo(168)
            $0.height.equalTo(253)
            $0.centerX.equalToSuperview()
        }
        bookTitleLabel.setContentHuggingPriority(.required, for: .vertical)
        bookTitleLabel.snp.makeConstraints {
            $0.left.equalToSuperview().offset(20)
            $0.right.equalToSuperview().offset(-20)
            $0.top.equalTo(bookImageView.snp.bottom).offset(24)
        }
        bookAuthorLabel.setContentHuggingPriority(.required, for: .vertical)
        bookAuthorLabel.snp.makeConstraints {
            $0.left.equalToSuperview().offset(20)
            $0.right.equalToSuperview().offset(-20)
            $0.top.equalTo(bookTitleLabel.snp.bottom).offset(12)
        }
        
        bookDescriptionLabel.setContentHuggingPriority(.required, for: .vertical)
        bookDescriptionLabel.snp.makeConstraints {
            $0.left.equalToSuperview().offset(20)
            $0.right.equalToSuperview().offset(-20)
            $0.top.equalTo(bookAuthorLabel.snp.bottom).offset(8)
            
        }
        
        qrCodeView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(ShareKitQrCodeView.height)
        }
        
        shadowView.addShadow(
            ofColor: .xBlack(0.16), radius: 7.fit, offset: CGSize(width: 0, height: 6.fit), opacity: 1)
        shadowView.addShadow(
            ofColor: .xBlack(0.16), radius: 20.fit, offset: CGSize(width: 0, height: 4.fit), opacity: 1)
        shadowView.addShadow(
            ofColor: .xBlack(0.16), radius: 15.fit, offset: CGSize(width: 0, height: 11.fit), opacity: 1)
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        self.shadowView.layer.shadowPath = UIBezierPath(rect: self.shadowView.bounds).cgPath
    }
    
    required init?(coder aDecoder: NSCoder) {
        super.init(coder: aDecoder)
    }
    
    // MARK: - Setter
    var shareModel: ShareModel? {
        willSet {
            bookImageView.si.loadBookImagePath(path: newValue?.coverImage)
            
            var appShowName = newValue?.title ?? ""
            appShowName = appShowName.replacingOccurrences(of: "《", with: "")
            appShowName = appShowName.replacingOccurrences(of: "》", with: "")
            let title = appShowName
            let author = newValue?.authorNationalityStr ?? ""
            let afterTitleStr = title.trimmingCharacters(in: CharacterSet.whitespaces)
            let afterAuthoreStr = author.trimmingCharacters(in: CharacterSet.whitespaces)
            bookTitleLabel.text = afterTitleStr

            if afterAuthoreStr.count > 0 {
                bookAuthorLabel.text = afterAuthoreStr
            } else {
                bookAuthorLabel.text = newValue?.press ?? ""
            }
            
            
            if newValue?.spuType == 3 && newValue?.spuType != nil {
                bookBottomImageView.si.setOSSImage("bookShareImgLife")
                bookDescriptionLabel.isHidden = false
                shadowView.snp.remakeConstraints {
                    $0.top.equalTo(80+16)
                    $0.width.equalTo(220)
                    $0.height.equalTo(220)
                    $0.centerX.equalToSuperview()
                }
            } else {
                bookBottomImageView.si.setOSSImage("bookShareImg")
                bookDescriptionLabel.isHidden = true
                shadowView.snp.remakeConstraints {
                    $0.top.equalTo(80)
                    $0.width.equalTo(168)
                    $0.height.equalTo(253)
                    $0.centerX.equalToSuperview()
                }
            }

            bookDescriptionLabel.text = newValue?.shareDigest

            self.qrCodeView.shareDateStr = newValue?.shareUrl
            
            self.layoutIfNeeded()
            
        }
    }
    
    // MARK: - Getter
    lazy var bookBottomImageView = UIImageView(ossImageName: "bookShareImg").then {
        $0.contentMode = .scaleAspectFill
        $0.clipsToBounds = true
    }

    private lazy var bookImageView = ImageCommodityView().then {
        $0.si.viewRadius(4)
    }
    
    private lazy var shadowView = UIView()
    
    private lazy var bookTitleLabel = UILabel().then {
        $0.textAlignment = .center
        $0.textColor = .xBlack(0.85)
        $0.font = .sBold20
        $0.numberOfLines = 2
    }
    
    private lazy var bookAuthorLabel = UILabel().then {
        $0.textAlignment = .center
        $0.textColor = .x7A7A7A
        $0.font = .xRegular(12)
    }
    
    private lazy var bookDescriptionLabel = UILabel().then {
        $0.textColor = .x7A7A7A
        $0.font = .xLight(14)
        $0.numberOfLines = 2
        $0.si.lineHeight(22)
        $0.lineBreakMode = .byTruncatingTail
        $0.textAlignment = .center
    }
    
    lazy var qrCodeView = ShareKitQrCodeView().then { codeView in
        codeView.type = .goods
    }
    

    
}
