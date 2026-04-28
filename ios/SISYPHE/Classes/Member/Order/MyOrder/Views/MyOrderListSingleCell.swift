//
//  QMyOrderAllCellTableViewCell.swift
//  SISYPHE
//
//  Created by AWL on 2020/7/9.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//  我的订单 全部样式 cell

import UIKit
import let SiSYPHEBase.kMargin
import RxCocoa


enum MyOrderListSingleStyle {
    //============MyOrderListSingleCell=============
    case book //我的订单书
    case life //我的订单非书
    case pakageBook //订单详情书
    case pakageLife //订单详情非书
    //===========MyOrderListSaleAfterCell===========
    case afterSaleBook //售后书
    case afterSaleLife //售后非书

}

class MyOrderListSingleCell: UITableViewCell {

    func setModelData(_ model: MyOrderGoodsModel, _ totalAmount: String = "", _ state: QOrderReposeState = .unpay, _ orderNo: String = "", _ orderStatusMark : String = "") {
        
        iconView.snp.updateConstraints { (make) in
            if model.skuType == 3 {
                make.height.equalTo(80)
            } else {
                make.height.equalTo(121)
            }
        }

        self.statueLabel.text = orderStatusMark
        self.statueLabel.isHidden = false

        if self.style == .book {
            self.iconView.style = ImageShadowConfig.orderBook
            let authors = AuthorModel.filterAuthors(at: model.authorAdapter)
            self.authorLabel.text = AuthorModel.joinedAuthorName(at: authors)
            self.authorLabel.isHidden = false
            self.publisherLabel.text = model.publisher
            self.titleLabel.numberOfLines = !model.skuAttribute.isEmpty ? 1 : 2
            lifeSpuLbl.snp.remakeConstraints { (make) in
                make.top.equalTo(publisherLabel.snp.bottom).offset(4)
                make.left.equalTo(titleLabel)
            }
            self.iconView.exp_loadImagePath(path: model.skuImageUrl, placeholder: R.image.store_goods_pld())
        } else {
            self.iconView.style = ImageShadowConfig.orderCultural
            self.authorLabel.isHidden = true
            self.publisherLabel.isHidden = true
            self.titleLabel.numberOfLines = !model.skuAttribute.isEmpty ? 1 : 2
            lifeSpuLbl.snp.remakeConstraints { (make) in
                make.top.equalTo(titleLabel.snp.bottom).offset(4)
                make.left.equalTo(titleLabel)
            }
            self.iconView.exp_loadImagePath(path: model.skuImageUrl, placeholder: R.image.store_goods_life_pld())
        }
        self.titleLabel.text = model.appShowName
        self.lifeSpuLbl.text = model.skuAttribute.replacingOccurrences(of: "|", with: "  ") // 非书属性 黄色 陶瓷
        self.lifeSpuLbl.isHidden = (self.lifeSpuLbl.text ?? "").isEmpty
        

        if model.gifts == 0 {
            self.advanceBuyLabel.isHidden = model.isPresell != 1
        } else {
            self.advanceBuyLabel.isHidden = true
        }
        

        let attr = NSMutableAttributedString(string: "￥\(totalAmount)")
        attr.addAttribute(.font, value: UIFont.sBold12, range: NSRange(location: 0, length: 1))
        attr.addAttribute(.font, value: UIFont.sBold14, range: NSRange(location: 1, length: attr.length-1))
        self.priceLabel.attributedText = attr
        self.selectionStyle = .none

        self.numberLabel.text = "共\(model.amount)件"
        self.numberLabel.font = .xLight(14)

        orderNoLabel.text = "订单号: \(orderNo)"

    }

    var style: MyOrderListSingleStyle = .book {
        willSet {
            switch newValue {
                case .book:

                    lifeSpuLbl.isHidden = true
                    authorLabel.isHidden = false
                    publisherLabel.isHidden = false

                    self.updateOrderListCons()

                case .life:

                    lifeSpuLbl.isHidden = false
                    authorLabel.isHidden = true
                    publisherLabel.isHidden = true

                    self.updateOrderListCons()

                case _:
                    break
            }
        }
    }

    func updateOrderListCons() {
//        titleLabel.snp.remakeConstraints { (make) in
//            make.top.equalTo(iconView)
//            make.left.equalTo(iconView.snp.right).offset(12)
//            make.right.equalTo(-71)
//        }
//        priceLabel.snp.remakeConstraints { (make) in
//            make.bottom.equalTo(numberLabel.snp.top).offset(-4)
//            make.right.equalTo(numberLabel)
//        }
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)

        viewLayout()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func prepareForReuse() {
        super.prepareForReuse()
    }

    // MARK: - viewLayout
    func viewLayout() {
        contentView.addSubview(orderNoLabel)
        orderNoLabel.snp.makeConstraints { (make) in
            make.top.equalTo(8)
            make.height.equalTo(20)
            make.left.equalTo(kMargin)
        }
        ///发货状态
        contentView.addSubview(statueLabel)
        statueLabel.snp.remakeConstraints { (make) in
            make.right.equalTo(-kMargin)
            make.top.height.equalTo(orderNoLabel)
        }


        contentView.addSubview(lineView)
        lineView.snp.makeConstraints { (make) in
            make.bottom.equalTo(orderNoLabel.snp.bottom).offset(8)
            make.right.equalTo(-kMargin)
            make.left.equalTo(kMargin)
            make.height.equalTo(1)
        }

        contentView.addSubview(iconView)//图片IMG
        iconView.snp.remakeConstraints { (make) in
            make.top.equalTo(lineView.snp.bottom).offset(12)
            make.left.equalTo(kMargin)
            make.width.equalTo(80)
            make.height.equalTo(121)
            make.bottom.equalTo(-12)
        }
        iconView.addSubview(self.advanceBuyLabel)

        contentView.addSubview(titleLabel)//标题
        titleLabel.snp.makeConstraints { (make) in
            make.top.equalTo(iconView)
            make.left.equalTo(iconView.snp.right).offset(12)
            make.right.equalTo(-kMargin)
        }

        contentView.addSubview(authorLabel)//作者
        authorLabel.snp.makeConstraints { (make) in
            make.top.equalTo(titleLabel.snp.bottom).offset(4)
            make.left.right.equalTo(titleLabel)
        }

        contentView.addSubview(publisherLabel)//出版社
        publisherLabel.snp.makeConstraints { (make) in
            make.top.equalTo(authorLabel.snp.bottom).offset(4)
            make.left.right.equalTo(titleLabel)
        }

        contentView.addSubview(arrowImageView)
        arrowImageView.snp.makeConstraints { (make) in
            make.bottom.equalTo(iconView.coverImageView.bottom).offset(-6)
            make.right.equalTo(-kMargin)
        }
        
        contentView.addSubview(numberLabel)
        numberLabel.snp.makeConstraints { (make) in
            make.centerY.equalTo(arrowImageView)
            make.right.equalTo(arrowImageView.snp.left).offset(-1)
        }
        
        contentView.addSubview(priceLabel)
        priceLabel.snp.makeConstraints { (make) in
            make.centerY.equalTo(arrowImageView)
            make.right.equalTo(numberLabel.snp.left).offset(-8)
        }
        
//        contentView.addSubview(afterSaleStatueLabel)
//        afterSaleStatueLabel.snp.makeConstraints { (make) in
//            make.bottom.equalTo(iconView)
//            make.right.equalTo(-kMargin)
//        }

//        contentView.addSubview(afterSaleNumberLabel)
//        afterSaleNumberLabel.snp.makeConstraints { (make) in
//            make.top.equalTo(titleLabel)
//            make.right.equalTo(-kMargin)
//        }

        contentView.addSubview(lifeSpuLbl)
        lifeSpuLbl.snp.makeConstraints { (make) in
            make.top.equalTo(titleLabel.snp.bottom).offset(4)
            make.left.equalTo(titleLabel)
        }
    }

    func tagPrice(_ price: Double) -> NSMutableAttributedString? {

        let text = String(format: "¥ %0.2f", price)
        let attr = NSMutableAttributedString(string: text)
        attr.addAttribute(NSAttributedString.Key.strikethroughStyle, value: NSNumber.init(value: 1), range: NSRange(location: 0, length: text.count))
        return attr
    }
    // MARK: - lazy properties
    lazy var iconView = ImageShadowBaseView().then { shadowBaseView in
        shadowBaseView.style = ImageShadowBaseViewStyle.high.shadowLayerType
    }

    lazy var titleLabel: UILabel = {
        let view = UILabel()
        view.font = .sBold14
        view.textColor = .xBlack(0.9)
        view.numberOfLines  = 2

        return view
    }()

    lazy var authorLabel: UILabel = {
        let view = UILabel()
        view.font = .sRegular12
        view.textColor = .x7A7A7A
        view.numberOfLines  = 1

        return view
    }()

    lazy var publisherLabel: UILabel = {
        let view = UILabel()
        view.font = .sRegular12
        view.textColor = .x7A7A7A
        view.numberOfLines  = 1

        return view
    }()

    lazy var priceLabel: UILabel = {
        let view = UILabel()
        view.font = .sBold14
        view.textColor = UIColor.black
        view.numberOfLines  = 1

        return view
    }()

    lazy var numberLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(14)
        view.textColor = .x7A7A7A
        view.textAlignment = .right

        return view
    }()
//    ///有售后状态下显示 右上角显示x数量
//    lazy var afterSaleNumberLabel: UILabel = {
//        let view = UILabel()
//        view.font = .xRegular(14)
//        view.textColor = .x7A7A7A
//        view.textAlignment = .right
//        view.isHidden = true
//        return view
//    }()

    lazy var lineView: UIView = {
        let view = UIView()
        view.backgroundColor = UIColor.adapterColor("#F0F0F0").withAlphaComponent(0.4)
        return view
    }()

    lazy var statueLabel: UILabel = {
        let view = UILabel()
        view.font = .xMedium(12)
        view.textColor = UIColor.x7A7A7A
        view.numberOfLines  = 1
        view.textAlignment = .right
        view.isHidden = false

        return view
    }()
//    // 0无售后 1售后中 2已退款 状态显示
//    lazy var afterSaleStatueLabel: UILabel = {
//        let view = UILabel()
//        view.font = .xRegular(12)
//        view.textColor = UIColor.adapterColor("#5E825E")
//        view.numberOfLines  = 1
//        view.textAlignment = .right
//        view.isHidden = true
//
//        return view
//    }()

    lazy var lifeSpuLbl: PaddingLabel = {
        let lable = PaddingLabel()
        lable.textColor = .x7A7A7A
        lable.font = .sRegular12
        lable.backgroundColor = .xF0F0F0
        lable.textInsets = UIEdgeInsets(top: 2, left: 8, bottom: 2, right: 8)
        lable.isHidden = true
        return lable
    }()

    //预售标识
    lazy var advanceBuyLabel = UILabel.advanceBuyLabel()
    //订单编号
    lazy var orderNoLabel: UILabel = {
        let label = UILabel()
        label.textColor = .x7A7A7A
        label.font = .xRegular(12)
        return label
    }()
    
    lazy var arrowImageView = UIImageView(image: R.image.ic_more_gray()).then { view in
    }
    
}
