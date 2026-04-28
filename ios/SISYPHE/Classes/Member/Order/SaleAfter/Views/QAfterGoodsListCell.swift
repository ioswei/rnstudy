//
//  QAfterGoodsListCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/7/10.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//  售后申请原来列表

import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QWidthScreen

import UIKit
import SnapKit


class QAfterGoodsListCell: BaseCell {
    lazy var contentSuperView = UIView().then { view in
        view.cornerRadius = 6
        view.backgroundColor = .white
    }
    
    lazy var coverImageView = ImageShadowBaseView().then { shadowBaseView in
        shadowBaseView.style = ImageShadowBaseViewStyle.high.shadowLayerType
    }
    
    lazy var titleLabel = UILabel().then { (label) in
        label.font = .sBold(14)
        label.textColor = .xBlack(1)
        label.textAlignment = .left
        label.numberOfLines = 2
    }
    
    lazy var authorLabel = UILabel().then { (label) in
        label.font = .sRegular(12)
        label.textColor = .x7A7A7A
    }
    
    lazy var pressLabel = UILabel().then { (label) in
        label.font = .sRegular12
        label.textColor = .x7A7A7A
    }
    
    lazy var skuButton = UIButton.skuButton()
    
    lazy var priceLabel = UILabel().then { (label) in
        label.font = .sBold(14)
        label.textColor = .xC50000
    }
    
    lazy var originPriceLabel = UILabel().then { (label) in
        label.font = .sBold(12)
        label.textColor = UIColor(hex: 0xC1c1c1)
        label.isHidden = true
    }
    
    lazy var quanityLabel = UILabel().then { (label) in
        label.font = .xRegular(14)
        label.textColor = .x7A7A7A
        label.textAlignment = .right
    }
    lazy var countView = QCountView()
    let selectionButton = UIButton().then { button in
        button.isUserInteractionEnabled = false
        button.setImage(R.image.checkBoxNormal(), for: .normal)
        button.setImage(R.image.ic_selected_s(), for: .selected)
        button.setImage(R.image.checkBoxDisable(), for: .disabled)
    }
    
    /// 营销换购标签的图片
    lazy var newTypeQute = NSTextAttachment().then { attachment in
        attachment.image = UIImage.init(named: "mall_swap_mark")
        attachment.bounds = CGRect(x: 0, y: -3, width: 56, height: 18)
    }
    
    /// 营销换购(顺手买)标签
    lazy var newImageString = NSAttributedString(attachment: newTypeQute)
    
    override func bind()  {
        self.countView.countObject.debounce(RxTimeInterval.milliseconds(100),
                                            scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] count in
            guard let self = self else { return }
            self.delegate?.actionCell?(cell: self, model: count)
        }).disposed(by: self.disposeBag)
    }
    
    override func viewLayout() {
        self.contentView.addSubview(self.contentSuperView)
        self.contentView.backgroundColor = .xFAFAFA
        self.contentSuperView.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.height.equalTo(120+24)
            make.bottom.top.equalToSuperview()
        }
        self.contentSuperView.addSubview(self.selectionButton)
        self.selectionButton.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalTo(12)
            make.width.height.equalTo(20)
        }
        self.contentSuperView.addSubview(self.coverImageView)
        self.coverImageView.snp.makeConstraints { (maker) in
            maker.size.equalTo(CGSize(width: 80, height: 120))
            maker.centerY.equalToSuperview()
            maker.left.equalTo(self.selectionButton.snp.right).offset(12)
        }
        self.coverImageView.addSubview(self.advanceBuyLabel)
        
        self.contentSuperView.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.coverImageView.snp.right).offset(12)
            maker.top.equalTo(self.coverImageView)
        }
        
        self.contentSuperView.addSubview(self.authorLabel)
        self.authorLabel.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(self.titleLabel)
            maker.top.equalTo(self.titleLabel.snp.bottom).offset(4)
        }
        
        self.contentSuperView.addSubview(self.pressLabel)
        self.pressLabel.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(self.authorLabel)
            maker.top.equalTo(self.authorLabel.snp.bottom).offset(4)
        }
        
        self.contentSuperView.addSubview(self.skuButton)
        self.skuButton.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.titleLabel)
            maker.top.equalTo(self.titleLabel.snp.bottom).offset(8)
            maker.height.equalTo(22)
            maker.width.equalTo(16)
        }
        
        self.contentSuperView.addSubview(self.priceLabel)
        self.priceLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.titleLabel)
            maker.bottom.equalTo(self.coverImageView)
        }
        
        self.contentSuperView.addSubview(self.originPriceLabel)
        self.originPriceLabel.snp.makeConstraints { (maker) in
            maker.firstBaseline.equalTo(self.priceLabel)
            maker.left.equalTo(self.priceLabel.snp.right).offset(4)
        }
        
        self.contentSuperView.addSubview(self.quanityLabel)
        self.quanityLabel.snp.makeConstraints { (maker) in
            maker.trailing.equalToSuperview().offset(-12)
            maker.left.equalTo(self.titleLabel.snp.right).offset(2)
            maker.firstBaseline.equalTo(self.titleLabel)
        }
        self.quanityLabel.setContentCompressionResistancePriority(.required, for: .horizontal)
        self.quanityLabel.setContentHuggingPriority(.required, for: .horizontal)
        
        self.contentSuperView.addSubview(self.countView)
        self.countView.snp.makeConstraints { (maker) in
            maker.right.equalTo(-12)
            maker.width.equalTo(72)
            maker.bottom.equalTo(self.coverImageView)
        }
    }
    //预售标识
    lazy var advanceBuyLabel = UILabel.advanceBuyLabel()
}

extension QAfterGoodsListCell {
    
    func config(model: MyOrderGoodsModel) {
       
        let skuWidth = model.skuAttribute.si.widthForComment(font: .xLight(12))
        if model.skuType == 1 || model.skuType == 4 {
            self.authorLabel.isHidden = false
            self.pressLabel.isHidden = false
            let authors = AuthorModel.filterAuthors(at: model.authorAdapter)
            self.authorLabel.text = AuthorModel.joinedAuthorName(at: authors)
            self.pressLabel.text = model.publisher
            self.coverImageView.exp_loadImagePath(path: model.skuImageUrl, placeholder: R.image.store_goods_pld(), true)
            self.titleLabel.numberOfLines = !model.skuAttribute.isEmpty ? 1 : 2

            self.skuButton.snp.remakeConstraints { (maker) in
                maker.left.equalTo(self.titleLabel)
                maker.height.equalTo(22)
                maker.top.equalTo(self.pressLabel.snp.bottom).offset(8)
                maker.width.equalTo(min(skuWidth + 16, QWidthScreen - 168))
            }
            self.coverImageView.snp.updateConstraints { (maker) in
                maker.size.equalTo(CGSize(width: 80, height: 120))
            }
            self.contentSuperView.snp.updateConstraints { make in
                make.height.equalTo(120+24)
            }
        } else {
            self.coverImageView.exp_loadImagePath(path: model.skuImageUrl)
            self.authorLabel.isHidden = true
            self.pressLabel.isHidden = true
            self.titleLabel.numberOfLines = !model.skuAttribute.isEmpty ? 1 : 2
            self.coverImageView.snp.updateConstraints { (maker) in
                maker.size.equalTo(CGSize(width: 80, height: 80))
            }
            self.contentSuperView.snp.updateConstraints { make in
                make.height.equalTo(80+24)
            }
            self.skuButton.snp.remakeConstraints { (maker) in
                maker.left.equalTo(self.titleLabel)
                maker.height.equalTo(22)
                maker.top.equalTo(self.titleLabel.snp.bottom).offset(8)
                maker.width.equalTo(min(skuWidth + 16, QWidthScreen - 168))
            }
        }
        self.skuButton.isHidden = model.skuAttribute.isEmpty
        self.skuButton.setTitle(model.skuAttribute, for: .normal)
        
        if model.replaceGood {
            //营销换购 顺手买 商品
            let p = NSMutableParagraphStyle.init()
            p.lineSpacing = (22 - titleLabel.font.lineHeight)
            p.lineBreakMode = .byTruncatingTail
            
            let attr = NSMutableAttributedString(string: "")
            attr.append(newImageString)
            attr.append(NSAttributedString.init(string: model.appShowName))
            attr.addAttribute(NSAttributedString.Key.paragraphStyle, value: p, range: NSMakeRange(0, attr.length))
            attr.addAttribute(.font, value: titleLabel.font as Any, range: NSMakeRange(0, attr.length))
            titleLabel.attributedText = attr
        } else {
            titleLabel.text = model.appShowName
        }
            
        self.selectionButton.isSelected = model.isBatchSalesSelected
        self.countView.maxNumber = model.deliverAvailableAfterSaleAmount
        self.countView.number = ((self.countView.maxNumber != 0) ? model.userSelectAmount : 0)
        self.advanceBuyLabel.isHidden = !(model.isPresell == 1)
        
        self.quanityLabel.text = "x\(model.deliverAvailableAfterSaleAmount)"
        let priceText = "¥ \(String(format: "%.2f", model.originalPrice))"
        let attr = NSMutableAttributedString(string: priceText)
        attr.addAttribute(NSAttributedString.Key.font, value: UIFont.sBold12, range: NSMakeRange(0, 1))
        self.priceLabel.attributedText = attr
    }
    
    func tagPrice(_ price: Double) -> NSMutableAttributedString? {
        let text = String(format: "¥ %0.2f", price)
        let attr = NSMutableAttributedString(string: text)
        attr.addAttribute(NSAttributedString.Key.strikethroughStyle, value: NSNumber.init(value: 1), range: NSRange(location: 0, length: text.count))
        return attr
    }
}
