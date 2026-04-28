//
//  MyAfterOrderMainCell.swift
//  SISYPHE
//
//  Created by AWL on 2020/12/22.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.BaseCell
import UIKit


class MyAfterOrderMainCell: MyAfterOrderMainBaseCell {

    var style: MyOrderListSingleStyle = .afterSaleBook {
        willSet {
            switch newValue {
                case .afterSaleBook:

                    authorLabel.isHidden = false
                    publisherLabel.isHidden = false

                case .afterSaleLife:

                    authorLabel.isHidden = true
                    publisherLabel.isHidden = true

                case _:
                    break
            }
        }
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func prepareForReuse() {
        super.prepareForReuse()
    }

    func setModelData(_ dataModel: OrderListDetailModel, _ actualIndexRow: Int) {
        
        self.publisherLabel.isHidden = false
        self.authorLabel.isHidden = false
        self.priceLabel.isHidden = false
        
        let model = dataModel.showAfterDetailList[actualIndexRow]
        if model.skuType == 1 || model.skuType == 4{//图书
            self.style = .afterSaleBook
        } else {
            self.style = .afterSaleLife
        }
        iconView.snp.updateConstraints { (make) in
            if model.skuType == 1 || model.skuType == 4{//图书
                make.width.equalTo(80)
                make.height.equalTo(121)
            } else {
                make.width.equalTo(80)
                make.height.equalTo(80)
            }
        }
        let totalAmount = model.originalPrice.priceString
        let attr = NSMutableAttributedString(string: "￥\(totalAmount)")
        attr.addAttribute(.font, value: UIFont.sBold(12), range: NSRange(location: 0, length: 1))
        attr.addAttribute(.font, value: UIFont.sBold(14), range: NSRange(location: 1, length: attr.length-1))
        self.priceLabel.attributedText = attr
        

        if  self.style == .afterSaleBook {
            let authors = AuthorModel.filterAuthors(at: model.authorAdapter)
            self.authorLabel.text = AuthorModel.joinedAuthorName(at: authors)
            self.lifeSpuLbl.isHidden = true
            self.authorLabel.isHidden = false
            self.publisherLabel.text = model.publisher
            self.titleLabel.numberOfLines = !model.skuAttribute.isEmpty ? 1 : 2
            lifeSpuLbl.snp.remakeConstraints { (make) in
                make.top.equalTo(publisherLabel.snp.bottom).offset(4)
                make.left.equalTo(titleLabel)
            }
            self.iconView.exp_loadImagePath(path: model.skuImageUrl, placeholder:R.image.store_goods_pld())
        } else {
            self.iconView.exp_loadImagePath(path: model.skuImageUrl, placeholder: R.image.store_goods_life_pld())
            self.authorLabel.isHidden = true
            self.publisherLabel.isHidden = true
            self.titleLabel.numberOfLines = !model.skuAttribute.isEmpty ? 1 : 2
            lifeSpuLbl.snp.remakeConstraints { (make) in
                make.top.equalTo(titleLabel.snp.bottom).offset(4)
                make.left.equalTo(titleLabel)
            }
        }
        
        self.titleLabel.text = model.appShowName
        self.lifeSpuLbl.text = model.skuAttribute.replacingOccurrences(of: "|", with: "  ") // 非书属性 黄色 陶瓷
        self.lifeSpuLbl.isHidden =  ( self.lifeSpuLbl.text ?? "").isEmpty

        self.numberLabel.text = "申请数量: \(model.afterSaleAmount)"
        self.iconView.exp_loadImagePath(path: model.skuImageUrl, placeholder: R.image.store_goods_pld())
        
        if model.gifts == 1 {
            // 赠品需要隐藏
            self.publisherLabel.isHidden = true
            self.authorLabel.isHidden = true
            self.priceLabel.isHidden = true
        }
    }
    
}
