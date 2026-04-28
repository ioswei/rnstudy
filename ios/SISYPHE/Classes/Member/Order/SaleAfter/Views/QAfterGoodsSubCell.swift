
//
//  QAfterGoodsSubCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/7/10.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//  填写退款信息商品&&赠品 售后详情

import enum SiSYPHEBase.VerticalAlignment
import class SiSYPHEBase.SISLabel
import let SiSYPHEBase.QWidthScreen
import UIKit
import let SiSYPHEBase.kMargin


class QAfterGoodsSubCell: UITableViewCell {
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.viewLayout()
    }

    required init?(coder: NSCoder) {
        super.init(coder: coder)
    }
    var isSendBack: Bool = false {
        didSet {
            if self.isSendBack {
                self.iconView.snp.remakeConstraints { (maker) in
                    maker.left.equalTo(16)
                    maker.size.equalTo(CGSize(width: 80, height: 121))
                    maker.top.equalToSuperview().offset(16)
                }
            } else {
                self.iconView.snp.remakeConstraints { (maker) in
                    maker.left.equalTo(16)
                    maker.size.equalTo(CGSize(width: 80, height: 121))
                    maker.top.equalToSuperview().offset(16)
                }
            }
        }
    }
    var detail: Bool = false
    var goodsModel: MyOrderGoodsModel? {
        didSet {
            guard goodsModel != nil else { return }
            let skuWidth = (goodsModel?.skuAttribute ?? "").si.widthForComment(font: .xLight(12))
            self.titleLabel.numberOfLines = !(goodsModel?.skuAttribute ?? "").isEmpty ? 1 : 2
            if goodsModel?.skuType == 1 || goodsModel?.skuType == 4{
                self.iconView.snp.updateConstraints { (maker) in
                    maker.size.equalTo(CGSize(width: 80, height: 121))
                }
                self.publisherLabel.isHidden = false
                self.authorLabel.isHidden = false
                self.publisherLabel.text = goodsModel?.publisher ?? ""
                let authors = AuthorModel.filterAuthors(at: goodsModel?.authorAdapter)
                self.authorLabel.text = AuthorModel.joinedAuthorName(at: authors)
                
                self.skuButton.snp.remakeConstraints { (maker) in
                    maker.left.equalTo(self.titleLabel)
                    maker.height.equalTo(22)
                    maker.top.equalTo(self.publisherLabel.snp.bottom).offset(8)
                    maker.width.equalTo(min(skuWidth + 16, QWidthScreen - 168))
                }
                self.publisherLabel.isHidden = false
                self.authorLabel.isHidden = false
            } else {
                self.iconView.snp.updateConstraints { (maker) in
                    maker.size.equalTo(CGSize(width: 80, height: 80))
                }
                self.publisherLabel.isHidden = true
                self.authorLabel.isHidden = true
//                self.titleLabel.numberOfLines = 2
                self.skuButton.snp.remakeConstraints { (maker) in
                    maker.left.equalTo(self.titleLabel)
                    maker.height.equalTo(22)
                    maker.top.equalTo(self.titleLabel.snp.bottom).offset(8)
                    maker.width.equalTo(min(skuWidth + 16, QWidthScreen - 168))
                }
            }
            self.skuButton.setTitle(goodsModel?.skuAttribute, for: .normal)
            self.skuButton.isHidden = (goodsModel?.skuAttribute ?? "").isEmpty
           
            self.priceLabel.isHidden = false
            self.tagPriceLabel.isHidden = false
            
            self.titleLabel.text = goodsModel?.appShowName
            self.iconView.exp_loadImagePath(path: goodsModel?.skuImageUrl, placeholder: R.image.store_goods_pld(), true)
            if self.isSendBack == true {
                self.isLastCell = false
            } else {
                self.isLastCell = goodsModel?.isLastCell ?? false
            }
            if goodsModel?.gifts == 1 {
                self.tagPriceLabel.isHidden = false
                let priceText = "¥ 0.00"
                let attr = NSMutableAttributedString(string: priceText)
                attr.addAttribute(NSAttributedString.Key.font, value: UIFont.sBold12, range: NSMakeRange(0, 1))
                self.priceLabel.attributedText = attr
//                self.tagPriceLabel.attributedText = self.goodsTagPrice("\(goodsModel?.price ?? 0.00)")
            } else {
                self.tagPriceLabel.isHidden = true
                let priceText = "¥ \(String(format: "%.2f", (goodsModel?.originalPrice)!))"
                let attr = NSMutableAttributedString(string: priceText)
                attr.addAttribute(NSAttributedString.Key.font, value: UIFont.sBold12, range: NSMakeRange(0, 1))
                self.priceLabel.attributedText = attr
            }
            if detail == true {
                self.buyCountLabel.text = "x\(goodsModel?.afterSaleAmount ?? 0)"
            } else {
                self.buyCountLabel.text = "x\(goodsModel?.userSelectAmount ?? 0)"
            }
           
            if goodsModel?.gifts == 1 {
                // 赠品需要隐藏
                self.publisherLabel.isHidden = true
                self.authorLabel.isHidden = true
                self.priceLabel.isHidden = true
                self.tagPriceLabel.isHidden = true
            }
            
            self.tagPriceLabel.isHidden = true // 隐藏划线价
        }
    }
    
    var giftModel: QAfterGiftsModel? {
        didSet {
            let model = self.giftModel?.orderDetailV2DTO
            let skuWidth = (model?.skuAttribute ?? "").si.widthForComment(font: .xLight(12))
            if model?.skuType == 1 || model?.skuType == 4{
                self.publisherLabel.isHidden = false
                self.authorLabel.isHidden = false
                self.publisherLabel.text = model?.publisher ?? ""
                let authors = AuthorModel.filterAuthors(at: goodsModel?.authorAdapter)
                self.authorLabel.text = AuthorModel.joinedAuthorName(at: authors)
                self.titleLabel.numberOfLines = !(model?.skuAttribute ?? "").isEmpty ? 1 : 2
                self.skuButton.snp.remakeConstraints { (maker) in
                    maker.left.equalTo(self.titleLabel)
                    maker.height.equalTo(22)
                    maker.top.equalTo(self.publisherLabel.snp.bottom).offset(8)
                    maker.width.equalTo(min(skuWidth + 16, QWidthScreen - 168))
                }
            } else {
                self.publisherLabel.isHidden = true
                self.authorLabel.isHidden = true
                self.titleLabel.numberOfLines = 2
                self.skuButton.snp.remakeConstraints { (maker) in
                    maker.left.equalTo(self.titleLabel)
                    maker.height.equalTo(22)
                    maker.top.equalTo(self.titleLabel.snp.bottom).offset(8)
                    maker.width.equalTo(min(skuWidth + 16, QWidthScreen - 168))
                }
            }
            self.skuButton.setTitle(model?.skuAttribute, for: .normal)
            self.skuButton.isHidden = (model?.skuAttribute ?? "").isEmpty
           
            self.tagPriceLabel.isHidden = false
           
            self.titleLabel.text = model?.appShowName
            self.iconView.exp_loadImagePath(path: model?.skuImageUrl, placeholder: R.image.store_goods_pld(), true)
            self.isLastCell = model?.isLastCell ?? false
            let priceText = "¥ 0.00"
            let attr = NSMutableAttributedString(string: priceText)
            attr.addAttribute(NSAttributedString.Key.font, value: UIFont.sBold12, range: NSMakeRange(0, 1))
            self.priceLabel.attributedText = attr
//            self.tagPriceLabel.attributedText = self.goodsTagPrice("\(model?.price ?? 0.00)")
            self.buyCountLabel.text = "x\(self.giftModel?.currentReturnAmount ?? 0)"
            
            // 赠品需要隐藏
            self.publisherLabel.isHidden = true
            self.authorLabel.isHidden = true
            self.priceLabel.isHidden = true
            self.tagPriceLabel.isHidden = true
            
            // 处理激励
            if giftModel?.productType == .COUPON {
                self.skuButton.isHidden = true
                self.iconView.exp_loadImagePath(path: "", placeholder: R.image.virtual_incentive_list() , true)
            }
            
            
        }
    }
    // MARK: - viewLayout
    func viewLayout() {
        self.selectionStyle = .none
        self.contentView.addSubview(self.iconView)
        self.iconView.snp.makeConstraints { (maker) in
            maker.left.equalTo(16)
            maker.size.equalTo(CGSize(width: 80, height: 121))
            maker.top.equalToSuperview().offset(16)
        }

        self.contentView.addSubview(tipsLineView)
        self.tipsLineView.snp.makeConstraints { (make) in
            make.top.equalTo(iconView.snp.bottom).offset(15.5)
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.height.equalTo(0.5)
            make.bottom.equalToSuperview()
        }
        
        self.contentView.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { (maker) in
            maker.top.equalTo(self.iconView.snp.top)
            maker.left.equalTo(self.iconView.snp.right).offset(12)
            maker.right.equalTo(-48)
        }
        
        self.contentView.addSubview(self.skuButton)
        self.skuButton.snp.makeConstraints { (maker) in
            maker.top.equalTo(self.titleLabel.snp.bottom).offset(8)
            maker.left.equalTo(self.titleLabel.snp.left)
            maker.height.equalTo(22)
            maker.width.equalTo(16)
        }
        
        self.contentView.addSubview(self.authorLabel)
        self.authorLabel.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(self.titleLabel)
            maker.top.equalTo(self.titleLabel.snp.bottom).offset(4)
        }
        
        self.contentView.addSubview(self.publisherLabel)
        self.publisherLabel.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(self.authorLabel)
            maker.top.equalTo(self.authorLabel.snp.bottom).offset(4)
        }
        
        self.contentView.addSubview(self.priceLabel)
        self.priceLabel.setContentHuggingPriority(.required, for: .horizontal)
        self.priceLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.publisherLabel.snp.left)
            maker.bottom.equalTo(self.iconView.snp.bottom)
        }

        self.contentView.addSubview(self.tagPriceLabel)
        self.tagPriceLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(priceLabel.snp.right).offset(2)
            maker.centerY.equalTo(priceLabel)
        }
        
        self.contentView.addSubview(self.buyCountLabel)
        buyCountLabel.snp.makeConstraints { (make) in
            make.top.equalTo(titleLabel)
            make.right.equalTo(-kMargin)
        }
    }
    
    // MARK: - lazy properties
    lazy var iconView = ImageShadowBaseView().then { shadowBaseView in
        shadowBaseView.style = ImageShadowBaseViewStyle.high.shadowLayerType
    }
    
    lazy var stateLabel = UILabel().then { (label) in
        label.textColor = .xWhite(0.8)
        label.font = .xRegular(10)
        label.cornerRadius = 2
        label.backgroundColor = .xBlack(0.5)
        label.text = "  补货中  "
    }
    
    lazy var titleLabel: UILabel = {
        let view = UILabel()
        view.font = .sBold14
        view.text = "我是这本书的名字我有一点我是这本书的名字我有一点"
        view.textColor = .xBlack(0.9)
        view.numberOfLines  = 2
        
        return view
    }()
    
    lazy var authorLabel: UILabel = {
        let view = UILabel()
        view.font = .sRegular12
        view.textColor = .x7A7A7A
        view.numberOfLines  = 1
        view.text = "[英]柯律格（Craig Clunas）"
        return view
    }()

    lazy var publisherLabel: UILabel = {
        let view = UILabel()
        view.font = .sRegular12
        view.textColor = .x7A7A7A
        view.numberOfLines  = 1
        view.text = "中国出版社"
        return view
    }()
    
    lazy var priceLabel: SISLabel = {
        let view = SISLabel()
        view.font = .sBold14
        view.textColor = .xC50000
        view.numberOfLines  = 1
        view.verticalAlignment = .VerticalAlignmentBottom
        return view
    }()

    lazy var tagPriceLabel: SISLabel = {
        let view = SISLabel()
        view.font = .sBold10
        view.textColor = .xBlack(0.20)
        view.verticalAlignment = .VerticalAlignmentBottom
        view.isHidden = true
        return view
    }()
    
    lazy var buyCountLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(12)
        view.text = "申请数量: 2"
        view.textColor = .x7A7A7A
        view.numberOfLines  = 1
        view.textAlignment = .right
        return view
    }()
    lazy var skuButton = UIButton.skuButton()

    lazy var tipsLineView: UIView = {
        let view = UIView()
        view.backgroundColor = UIColor.xE5E5E5
        view.isHidden = true
        
        return view
    }()

    var isLastCell: Bool = false {
        didSet {
            self.tipsLineView.isHidden = !isLastCell
            if self.isLastCell {
                self.tipsLineView.snp.remakeConstraints { (make) in
                    make.top.equalTo(iconView.snp.bottom).offset(15.5)
                    make.left.equalTo(16)
                    make.right.equalTo(-16)
                    make.height.equalTo(0.5)
                    make.bottom.equalToSuperview()
                }
            } else {
                self.tipsLineView.snp.remakeConstraints { (make) in
                    make.top.equalTo(iconView.snp.bottom).offset(15.5)
                    make.left.equalTo(16)
                    make.right.equalTo(-16)
                    make.height.equalTo(0.5)
                    make.bottom.equalToSuperview()
                }
            }
        }
    }

    func goodsTagPrice(_ price: String?) -> NSMutableAttributedString? {
        guard var text = price else { return nil }
        text = "¥ " + text
        let attr = NSMutableAttributedString(string: text)
        attr.addAttribute(NSAttributedString.Key.strikethroughStyle, value: NSNumber.init(value: 1), range: NSRange(location: 0, length: text.count))
        return attr
    }
}
