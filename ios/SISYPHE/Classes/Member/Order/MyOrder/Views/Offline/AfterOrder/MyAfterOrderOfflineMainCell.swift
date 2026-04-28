//
//  MyAfterOrderOfflineMainCell.swift
//  SISYPHE
//
//  Created by blank on 2023/3/1.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.BaseCell
import UIKit


class MyAfterOrderOfflineMainCell: MyAfterOrderMainBaseCell {
    
    var carModel:OfflineCardModel = OfflineCardModel() {
        didSet {
            self.iconView.style = ImageShadowConfig.orderBook
            self.iconView.coverImageView.image = R.image.placeholder_vc() ?? UIImage.init()
            self.titleLabel.text = carModel.askCardTypeName
            let totalAmount = carModel.amount
            let attr = NSMutableAttributedString(string: "￥\(String(format: "%.2f", totalAmount))")
            attr.addAttribute(.font, value: UIFont.sBold(12), range: NSRange(location: 0, length: 1))
            attr.addAttribute(.font, value: UIFont.sBold(14), range: NSRange(location: 1, length: attr.length-1))
            self.priceLabel.attributedText = attr
            self.numberLabel.text = "申请数量: \(carModel.num)"
            self.lifeSpuLbl.isHidden = true
            self.publisherLabel.isHidden = true
            self.authorLabel.isHidden = true
            self.carNOLabel.text = "卡号：\(carModel.cardCode)"
            self.carNOLabel.isHidden = false
            iconView.snp.updateConstraints { (make) in
                make.height.equalTo(121)
            }
            self.titleLabel.numberOfLines = 2
        }
    }
    
    var model: OfflineGoodsModel =  OfflineGoodsModel() {
        didSet {
            if model.showStyleType == .life {
                self.iconView.style = ImageShadowConfig.orderCultural
            } else {
                self.iconView.style = ImageShadowConfig.orderBook
            }
            self.iconView.exp_loadImagePath(path: model.imgUrl, placeholder: model.placHolderImage)
            self.titleLabel.text = model.name
                        
            self.publisherLabel.isHidden = model.showStyleType == .book ? false : true
            self.authorLabel.isHidden = model.showStyleType == .book ? false : true
            
            if model.showStyleType == .book {
                self.publisherLabel.text = model.publisherName
                let authors = AuthorModel.filterAuthors(at: model.authorAdapter)
                self.authorLabel.text = AuthorModel.joinedAuthorName(at: authors)
            }
            iconView.snp.updateConstraints { (make) in
                if model.showStyleType == .life {
                    make.height.equalTo(80)
                } else {
                    make.height.equalTo(121)
                }
            }
            
            self.numberLabel.text = "申请数量: \(model.num)"

            let totalAmount = model.originalPrice
            let attr = NSMutableAttributedString(string: "￥\(String(format: "%.2f", totalAmount))")
            attr.addAttribute(.font, value: UIFont.sBold(12), range: NSRange(location: 0, length: 1))
            attr.addAttribute(.font, value: UIFont.sBold(14), range: NSRange(location: 1, length: attr.length-1))
            self.priceLabel.attributedText = attr
            
            
            if model.showStyleType == .book {
                lifeSpuLbl.snp.remakeConstraints { (make) in
                    make.top.equalTo(publisherLabel.snp.bottom).offset(4)
                    make.left.equalTo(titleLabel)
                }
            } else {
                lifeSpuLbl.snp.remakeConstraints { (make) in
                    make.top.equalTo(titleLabel.snp.bottom).offset(4)
                    make.left.equalTo(titleLabel)
                }
            }
            
            self.lifeSpuLbl.text = model.specsName.replacingOccurrences(of: "|", with: "  ") // 非书属性 黄色 陶瓷
            self.lifeSpuLbl.isHidden =  ( self.lifeSpuLbl.text ?? "").isEmpty
            self.carNOLabel.isHidden = true
            self.titleLabel.numberOfLines = !self.lifeSpuLbl.isHidden ? 1 : 2
        }
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.contentView.addSubview(carNOLabel)
        carNOLabel.snp.makeConstraints { make in
            make.left.equalTo(self.titleLabel.snp.left)
            make.top.equalTo(self.titleLabel.snp.bottom).offset(7)
        }
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func prepareForReuse() {
        super.prepareForReuse()
    }

    private lazy var carNOLabel: UILabel = {
        let view = UILabel()
        view.font = .xMedium(13)
        view.textColor = .x999999
        return view
    }()
    
}
