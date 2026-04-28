//
//  FindBookInfoView.swift
//  SISYPHE
//
//  Created by sy.best on 2023/4/27.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import Foundation


/// 店内找书 -- 书本信息View
class FindBookInfoView: UIView {
    
    var model: GoodsResultModel?
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        setUI()
    }
    
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    
    func configModel(model: GoodsResultModel) {
        self.model = model
        
        if (ShareData.instance.stationCode.count > 0 && ShareData.instance.toolBarStyle == .concept) || ShareData.instance.isContainsMap {
            self.locationLabel.isHidden = false
            self.locationTitleLabel.isHidden = false
        } else {
            self.locationLabel.isHidden = true
            self.locationTitleLabel.isHidden = true
        }
        
        self.model = model
        if model.spuType == 1 || model.spuType == 4{
            self.coverImageView.exp_loadImagePath(path: model.appImgUrl, placeholder: R.image.store_goods_pld())
        } else {
            self.coverImageView.exp_loadImagePath(path: model.appImgUrl)
        }
        
        if model.spuType == 3 {
            // 文创
            titleView.snp.remakeConstraints { make in
                make.left.right.equalTo(0)
                make.top.equalTo(0)
                make.height.equalTo(72 + 23)
            }
            coverImageView.snp.remakeConstraints { make in
                make.left.equalTo(16)
                make.top.equalTo(23)
                make.width.equalTo(72)
                make.height.equalTo(72)
            }
        } else {
            titleView.snp.remakeConstraints { make in
                make.left.right.equalTo(0)
                make.top.equalTo(0)
                make.height.equalTo(108 + 23)
            }
            coverImageView.snp.remakeConstraints { make in
                make.left.equalTo(16)
                make.top.equalTo(23)
                make.width.equalTo(72)
                make.height.equalTo(108)
            }
        }
        
        self.topTitleLabel.text = model.appShowName
        self.titleLabel.text = model.appShowName
        
        if let stationsModel = model.stationsDTO {
            if stationsModel.displayProps.count > 0 && !stationsModel.zoneName.hasPrefix("暂无") {
                if stationsModel.zoneName.count > 0 {
                    self.locationLabel.text = "\(stationsModel.zoneName)\(".")\(stationsModel.displayProps.joined(separator: ","))"
                } else {
                    self.locationLabel.text = "\(stationsModel.displayProps.joined(separator: ","))"
                }

            } else {
                if stationsModel.zoneName.isEmpty {
                    self.locationLabel.text = "暂无落位信息，请咨询店内工作人员"
                } else {
                    self.locationLabel.text = stationsModel.zoneName
                }
            }
        } else {
            self.locationLabel.text = "暂无落位信息，请咨询店内工作人员"
        }
        if model.spuType == 1 || model.spuType == 4{
            // 书类商品
            self.authorLabel.text = "\(model.authorDisplayText) | \(model.pressInfo?.pressName ?? "")"
        } else {
            // 非书商品
            self.authorLabel.text = ""
        }
        
        let attributedPrice = NSMutableAttributedString(string: "¥ \(model.salePrice.priceString)")
        attributedPrice.addAttribute(.font, value:  UIFont.sBold12, range: NSRange(location: 0, length: 1))
        self.priceLabel.attributedText = attributedPrice
        
        if model.spuType == 3 {
            /// 文创
            var attributedPrice = NSMutableAttributedString(
                string: String(format: "¥ %.2f", model.minSalePrice))
            if model.minSalePrice < model.maxSalePrice {
                attributedPrice = NSMutableAttributedString(
                    string: String(format: "¥ %.2f-%.2f", model.minSalePrice, model.maxSalePrice))
            }
            
            attributedPrice.addAttribute(.font, value:  UIFont.sBold12, range: NSRange(location: 0, length: 1))
            self.priceLabel.attributedText = attributedPrice
        } else {
            let attributedPrice = NSMutableAttributedString(string: "¥ \(model.salePrice.priceString)")
            attributedPrice.addAttribute(.font, value:  UIFont.sBold12, range: NSRange(location: 0, length: 1))
            self.priceLabel.attributedText = attributedPrice
        }
        
        
//        model.operatorRecommend = "用持续精确的努力不断实现。"
//        model.contentBrief = "《月亮和六便士》是毛姆三大长篇力作之一，取材于法国后期印象派画家保罗高更的生平。 证券交易所经纪人斯特里克兰，内心燃烧着对于艺术无法停息的渴望，他抛弃稳于法国后期印象派画家保罗高更的生平。 证券交易所经纪人斯特里克兰，内心燃烧着对于艺术无法停息的渴望，他抛弃稳于法国后期印象派画家保罗高更的生平。 证券交易所经纪人斯特里克兰，内心燃烧着对于艺术无法停息的渴望，他抛弃稳定的家庭生活、富裕的经济环境，独自一人离开伦敦，去往巴黎与塔希堤岛追求绘画的理想。历经一番不可思议的波折之后，他终得其所，火与房屋成为终场，理想与现实于最后达成合奏。生命与欲望的存在，理想与毁灭的虚无，通过一位艺术天才的灵魂受难经历，淋漓尽致展现。"
        var haveRecommend = false
        if model.operatorRecommend != nil && model.operatorRecommend?.count ?? 0 > 0 {
            haveRecommend = true
            recommandView.isHidden = false
            
            if model.contentBrief.count > 0 {
                recommandView.snp.remakeConstraints { make in
                    make.width.equalTo(QWidthScreen - 32)
                    make.left.equalTo(16)
                    make.right.equalTo(-16)
                    make.top.equalTo(titleView.snp.bottom).offset(16)
                }
            } else {
                recommandView.snp.remakeConstraints { make in
                    make.width.equalTo(QWidthScreen - 32)
                    make.left.equalTo(16)
                    make.right.equalTo(-16)
                    make.top.equalTo(titleView.snp.bottom).offset(16)
                }
                
                detailBtn.snp.remakeConstraints { make in
                    make.top.equalTo(recommandView.snp.bottom).offset(16)
                    make.left.equalTo(16)
                    make.right.equalTo(-16)
                    make.height.equalTo(52)
                    make.bottom.equalTo(-16)
                }
            }
            
            let leftIcon = NSTextAttachment()
            leftIcon.image = R.image.findBook_icon_recommad()
            leftIcon.bounds = CGRect(x: 0.0,
                                   y: recommandLabel.font.descender,
                                   width: 18,
                                   height: 18)
            let leftImageString = NSAttributedString(attachment: leftIcon)
            
            let attributed = NSMutableAttributedString(string: " 品管推荐: \(model.operatorRecommend ?? "")")
            attributed.addAttribute(.font, value: UIFont.xSemibold(14), range: NSRange(location: 0, length: 6))
            attributed.addAttribute(.foregroundColor, value: UIColor.black, range: NSRange(location: 0, length: 6))
            
            let mutAttributed = NSMutableAttributedString(string: "")
            mutAttributed.append(leftImageString)
            mutAttributed.append(attributed)
            recommandLabel.attributedText = mutAttributed
        } else {
            recommandView.snp.removeConstraints()
            recommandView.isHidden = true
        }
        
        if model.contentBrief.count > 0 {
            contentBriefView.isHidden = false
            
            if haveRecommend {
                contentBriefView.snp.remakeConstraints { make in
                    make.width.equalTo(QWidthScreen - 32)
                    make.left.equalTo(16)
                    make.right.equalTo(-16)
                    make.top.equalTo(recommandView.snp.bottom).offset(16)
                }
                
                detailBtn.snp.remakeConstraints { make in
                    make.top.equalTo(contentBriefView.snp.bottom).offset(16)
                    make.left.equalTo(16)
                    make.right.equalTo(-16)
                    make.height.equalTo(52)
                    make.bottom.equalTo(-16)
                }
            } else {
                contentBriefView.snp.remakeConstraints { make in
                    make.width.equalTo(QWidthScreen - 32)
                    make.left.equalTo(16)
                    make.right.equalTo(-16)
                    make.top.equalTo(titleView.snp.bottom).offset(16)
                }
                
                detailBtn.snp.remakeConstraints { make in
                    make.top.equalTo(contentBriefView.snp.bottom).offset(16)
                    make.left.equalTo(16)
                    make.right.equalTo(-16)
                    make.height.equalTo(52)
                    make.bottom.equalTo(-16)
                }
                
            }
            
            let leftIcon = NSTextAttachment()
            leftIcon.image = R.image.findBook_icon_brief()
            leftIcon.bounds = CGRect(x: 0.0,
                                   y: contentBriefLabel.font.descender,
                                   width: 18,
                                   height: 18)
            let leftImageString = NSAttributedString(attachment: leftIcon)
            
            
            let attributed = NSMutableAttributedString(string: " 内容简介: \(model.contentBrief)")
            attributed.addAttribute(.font, value: UIFont.xSemibold(14), range: NSRange(location: 0, length: 6))
            attributed.addAttribute(.foregroundColor, value: UIColor.black, range: NSRange(location: 0, length: 6))
            
            let mutAttributed = NSMutableAttributedString(string: "")
            mutAttributed.append(leftImageString)
            mutAttributed.append(attributed)
            contentBriefLabel.attributedText = mutAttributed
        } else {
            contentBriefView.snp.removeConstraints()
            contentBriefView.isHidden = true
        }
        
        if !haveRecommend && model.contentBrief.count == 0 {
            detailBtn.snp.remakeConstraints { make in
                make.top.equalTo(titleView.snp.bottom).offset(16)
                make.left.equalTo(16)
                make.right.equalTo(-16)
                make.height.equalTo(52)
                make.bottom.equalTo(-16)
            }
        }
        
        self.setNeedsLayout()
        self.layoutIfNeeded()
    }
    
    
    func setUI() {
        addSubviews([topTitleLabel, closeView, locationTitleLabel, locationLabel, scrollView])
        
        topTitleLabel.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.top.equalTo(12)
            make.height.equalTo(28)
            make.right.equalTo(closeView.snp.left).offset(-6)
        }
        
        closeView.snp.makeConstraints { make in
            make.right.equalTo(-12)
            make.top.equalTo(6)
            make.width.height.equalTo(36)
        }
        
        locationTitleLabel.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.top.equalTo(topTitleLabel.snp.bottom).offset(8)
            make.height.equalTo(20)
        }
        
        locationLabel.snp.makeConstraints { make in
            make.left.equalTo(locationTitleLabel.snp.right).offset(4)
            make.top.equalTo(topTitleLabel.snp.bottom).offset(8)
            make.right.equalTo(-16)
        }
        
        
        lineView.backgroundColor = .adapterColor("#C4C4C4")
        addSubview(lineView)
        lineView.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.height.equalTo(0.5)
            make.top.equalTo(locationTitleLabel.snp.bottom).offset(16)
        }
        
        scrollView.snp.makeConstraints { make in
            make.top.equalTo(lineView.snp.bottom)
            make.left.right.bottom.equalTo(0)
            make.width.equalToSuperview()
        }
        
        scrollView.addSubview(scrollContentView)
        scrollContentView.snp.makeConstraints { make in
            make.left.right.top.bottom.equalTo(0)
            make.width.equalToSuperview()
        }

        scrollContentView.addSubviews([titleView, recommandView, contentBriefView, detailBtn])
        
        titleView.addSubviews([coverImageView, titleLabel, authorLabel, priceLabel])
        titleView.snp.makeConstraints { make in
            make.left.right.equalTo(0)
            make.top.equalTo(0)
            make.height.equalTo(108 + 23)
        }
        
        coverImageView.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.top.equalTo(23)
            make.width.equalTo(72)
            make.height.equalTo(108)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(coverImageView.snp.right).offset(12)
            make.top.equalTo(coverImageView.snp.top)
            make.right.equalTo(-16)
        }
        
        authorLabel.snp.makeConstraints { make in
            make.left.equalTo(titleLabel.snp.left)
            make.top.equalTo(titleLabel.snp.bottom).offset(4)
            make.right.equalTo(titleLabel.snp.right)
        }
        
        priceLabel.snp.makeConstraints { make in
            make.left.equalTo(titleLabel.snp.left)
            make.bottom.equalTo(coverImageView.snp.bottom)
        }
        
        recommandView.snp.makeConstraints { make in
            make.width.equalTo(QWidthScreen - 32)
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.top.equalTo(titleView.snp.bottom).offset(16)
        }
        
        recommandView.addSubview(recommandLabel)
        recommandLabel.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 12, left: 12, bottom: 12, right: 12))
        }
        
        
        contentBriefView.snp.makeConstraints { make in
            make.width.equalTo(QWidthScreen - 32)
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.top.equalTo(recommandView.snp.bottom).offset(16)
        }
        contentBriefView.addSubview(contentBriefLabel)
        contentBriefLabel.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 12, left: 12, bottom: 12, right: 12))
        }
        
        detailBtn.snp.makeConstraints { make in
            make.top.equalTo(contentBriefView.snp.bottom).offset(16)
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.height.equalTo(52)
            make.bottom.equalTo(-16)
        }
    }
    
    /// 关闭按钮
    lazy var closeView = UIView().then { view in
        let imageView = UIImageView(image: R.image.findBook_bookinfo_icon_close())
        view.addSubview(imageView)
        imageView.snp.makeConstraints { make in
            make.width.height.equalTo(16)
            make.left.equalTo(10)
            make.top.equalTo(14)
        }
    }
    
    
    lazy var topTitleLabel = UILabel().then { (label) in
        label.textColor = .black
        label.font = .sBold(20).fit
        label.numberOfLines = 1
        label.setContentCompressionResistancePriority(.defaultLow, for: .horizontal)
    }
    lazy var lineView = UIView()
    
    lazy var titleView = UIView()
    
    lazy var coverImageView = ImageShadowBaseView().then { shadowBaseView in
        shadowBaseView.style = ImageShadowBaseViewStyle.high.shadowLayerType
    }
    
    lazy var titleLabel = UILabel().then { (label) in
        label.textColor = .adapterColor("#333333")
        label.font = .sBold(15).fit
        label.numberOfLines = 2
    }

    lazy var authorLabel = UILabel().then { (label) in
        label.textColor = .x7A7A7A
        label.font = .sRegular(12)
    }
    
    lazy var priceLabel = UILabel().then { (label) in
        label.textColor = .adapterColor("#C50000")
        label.font = UIFont.sBold17
    }
    

    lazy var locationTitleLabel = UILabel().then { (label) in
        label.text = "店内位置："
        label.textColor = .adapterColor("#046626")
        label.font = .xMedium(14)
    }
    
    lazy var locationLabel = UILabel().then { (label) in
        label.textColor = .x333333
        label.font = .xSemibold(14)
        label.setContentCompressionResistancePriority(.defaultLow, for: .horizontal)
    }
    
    lazy var detailBtn = UIButton().then { (button) in
        button.backgroundColor = .adapterColor("#F5F5F5")
        button.setTitle("查看更多详情", for: .normal)
        button.setImage(EFIconFontSisypheTool.imageArrowRight(color: .black, size: 16), for: .normal)
        button.si.imagePosition(at: .right, space: 4)
        button.titleLabel?.font = UIFont.xMedium(16)
        button.setTitleColor(UIColor.black, for: .normal)
        button.si.viewRadius(4)
    }
    
    
    lazy var scrollView: UIScrollView = {
        let scroll = UIScrollView()
        return scroll
    }()
    var scrollViewHeight = QHeightScreen - 90 - 52 - 16 - 215 - 30
    let scrollViewHeightStandard = QHeightScreen - 90 - 52 - 16 - 215 - 30
    
    lazy var scrollContentView = UIView()
    
    lazy var recommandView = UIView().then { (view) in
        view.layer.cornerRadius = 4
        view.backgroundColor = .adapterColor("#F5F5F5")
        
        let bgImage = UIImageView(image: R.image.findBook_icon_recommad_bg())
        view.addSubview(bgImage)
        bgImage.snp.makeConstraints { make in
            make.right.equalTo(-10)
            make.top.equalTo(0)
            make.width.equalTo(31)
            make.height.equalTo(41)
        }
    }
    
    lazy var recommandLabel = UILabel().then { (label) in
        label.textColor = .x7A7A7A
        label.font = .xRegular(14)
        label.numberOfLines = 0
    }
    
    lazy var contentBriefView = UIView().then { (view) in
        view.layer.cornerRadius = 4
        view.backgroundColor = .adapterColor("#F5F5F5")
    }
    
    lazy var contentBriefLabel = UILabel().then { (label) in
        label.textColor = .x7A7A7A
        label.font = .xRegular(14)
        label.numberOfLines = 0
    }
    
}
