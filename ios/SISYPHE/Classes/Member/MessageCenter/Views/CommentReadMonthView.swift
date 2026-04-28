//
//  CommentReadMonthView.swift
//  SISYPHE
//
//  Created by sy.best on 2023/3/28.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import let SiSYPHEBase.QWidthScreen
import Foundation
import Kingfisher


/// 评论与赞界面---阅读月活动view
class CommentReadMonthView: UIView {
    
    var titleLabel = UILabel().then {
        $0.textColor = .adapterColor("#7A7A7A")
        $0.font = .xMedium(12)
    }
    
    lazy var contentLabel = UILabel().then {
        $0.textColor = .adapterColor("#7A7A7A")
        $0.font = .xLight(12)
        $0.numberOfLines = 3
    }
    
    lazy var contentImgView = UIImageView().then { imgView in
        imgView.contentMode = .scaleAspectFill
        imgView.si.viewRadius(4)
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        initViews()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func initViews() {
        
        addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(12)
            make.top.equalTo(12)
        }
        
        addSubview(contentLabel)
        contentLabel.snp.makeConstraints { make in
            make.left.equalTo(12)
            make.right.equalTo(-12)
            make.top.equalTo(titleLabel.snp.bottom).offset(2)
        }
        
        addSubview(contentImgView)
        contentImgView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 200.fit, height: 200.fit))
            make.left.equalTo(12)
            make.top.equalTo(contentLabel.snp.bottom).offset(10)
            make.bottom.equalTo(-12)
        }
        
    }
    
    //填充数据
    func configData(messageModel: MessageModel?) {
        guard let messageModel = messageModel else { return  }
        guard let model = messageModel.review else { return }
        
        // 阅读月活动已经结束了
        if !messageModel.show {
            contentLabel.snp.removeConstraints()
            contentLabel.isHidden = true
            contentImgView.snp.removeConstraints()
            contentImgView.isHidden = true
            
            titleLabel.snp.remakeConstraints { make in
                make.edges.equalTo(UIEdgeInsets(top: 12, left: 12, bottom: 12, right: 12))
            }
            
            titleLabel.text = model.reviewType == .readList ? "我的阅读动态：\(messageModel.errorMessage)" : "我的阅读瞬间：\(messageModel.errorMessage)"
            return
        } else {
            contentLabel.snp.removeConstraints()
            contentLabel.isHidden = false
            contentImgView.snp.removeConstraints()
            contentImgView.isHidden = false
            
            titleLabel.snp.remakeConstraints { make in
                make.left.equalTo(12)
                make.top.equalTo(12)
            }
            
            contentLabel.snp.remakeConstraints { make in
                make.left.equalTo(12)
                make.right.equalTo(-12)
                make.top.equalTo(titleLabel.snp.bottom).offset(2)
            }
            
            contentImgView.snp.remakeConstraints { make in
                make.size.equalTo(CGSize(width: 200.fit, height: 200.fit))
                make.left.equalTo(12)
                make.top.equalTo(contentLabel.snp.bottom).offset(10)
                make.bottom.equalTo(-12)
            }
        }
        
        
        
        var urlString = ""
        var contentStr = ""
        if model.reviewType == .readList {
            // 阅读书单
            titleLabel.text = "我的阅读动态："
            contentStr = model.readBookInfo.remarks
            urlString = model.readBookInfo.bookListImage
        } else if model.reviewType == .readDynamic {
            titleLabel.text = "我的阅读瞬间："
            contentStr = model.readTrendsInfo.remarks
            urlString = model.readTrendsInfo.trendsImage
        }
        
        
        let attr = NSMutableAttributedString(string: "")
        attr.append(NSAttributedString.init(string: " \(contentStr) "))
        let p = NSMutableParagraphStyle.init()
        p.lineSpacing = (20 - UIFont.xLight(12).lineHeight)
        if model.commentDetailTop {
            p.lineBreakMode = .byTruncatingTail
        }
        
        attr.addAttribute(NSAttributedString.Key.paragraphStyle, value: p, range: NSMakeRange(0, attr.length))
        attr.addAttribute(.font, value: UIFont.xLight(12), range: NSMakeRange(0, attr.length))
        attr.addAttribute(.kern, value: 0.3, range: NSMakeRange(0, attr.length))
        contentLabel.attributedText = attr
        
        
        contentLabel.viewWithTag(1000)?.removeFromSuperview()
        contentLabel.showTruncatedText(font: .xLight(12), contentWidth: QWidthScreen-104)

        if urlString != "" {
            if urlString.containsChineseCharacters {
                urlString = urlString.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed) ?? ""
            }
            if let url = URL(string: urlString) {
                KingfisherManager.shared.retrieveImage(with: url) { result in
                    switch result {
                    case .success(let imageResult):
                        
                        let image = imageResult.image
                        if image.size.width > image.size.height {
                            //横 16:9
                            let scH = 9.0/16.0*image.size.width
                            let ratio = image.size.height/image.size.width
                            if scH > image.size.height {
                                //小于16:9
                                self.contentImgView.snp.updateConstraints { make in
                                    make.size.equalTo(CGSize(width: 200.fit, height: 9.0/16.0*200.fit))
                                }
                            } else {
                                self.contentImgView.snp.updateConstraints { make in
                                    make.size.equalTo(CGSize(width: 200.fit, height: ratio*200.fit))
                                }
                            }
                        } else {
                            //竖 9:16
                            let scW = 9.0/16.0*image.size.height
                            let ratio = image.size.width/image.size.height
                            if scW > image.size.width {
                                //小于9:16
                                self.contentImgView.snp.updateConstraints { make in
                                    make.size.equalTo(CGSize(width: 9.0/16.0*200.fit, height: 200.fit))
                                }
                            } else {
                                self.contentImgView.snp.updateConstraints { make in
                                    make.size.equalTo(CGSize(width: ratio*200.fit, height: 200.fit))
                                }
                            }
                        }
                        
                        self.contentImgView.image = image
                    default:
                        break
                    }
                }
            }
        }
        
    }
    
    
}
