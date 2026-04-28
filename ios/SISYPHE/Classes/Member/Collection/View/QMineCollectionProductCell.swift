//
//  QMineCollectionProductCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/7/7.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//


import typealias SiSYPHEBase.FunctionParam
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.kMargin
import SiSYPHEUIKit
import Kingfisher
import UIKit

class QMineCollectionProductCell: UITableViewCell {
    var addCartFunction: FunctionParam?
    var goods = GoodsResultModel()
    var userCode: String?
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        backgroundColor = .clear
        selectionStyle = .none
        viewLayout()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        goodsContainerView.cartClosure = { [weak self] in
            guard let self = self else { return }
            if QLink.hasJumpLogin() {
                self.addCartFunction?(self.goods)
            }
        }
        
        contentView.addSubview(containerView)
        containerView.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }
        
        containerView.addSubview(goodsContainerView)
        goodsContainerView.snp.makeConstraints { make in
            make.top.equalTo(10)
            make.left.equalTo(kMargin)
            make.right.equalTo(-kMargin)
            make.bottom.equalTo(-10)
        }
        
        goodsContainerView.addSubview(failureLable)
        failureLable.snp.makeConstraints { make in
            make.right.equalTo(-12)
            make.width.equalTo(48)
            make.height.equalTo(24)
            make.bottom.equalTo(self.goodsContainerView.coverImageView.coverImageView.snp.bottom)
        }
        
        contentView.addSubview(stationCodeLable)
        stationCodeLable.snp.makeConstraints { make in
            make.right.equalTo(failureLable.snp.right)
            make.top.equalTo(self.goodsContainerView.snp.bottom).offset(SpacingMacro.spacing_xs)
            make.bottom.equalTo(-10)
        }
    }
    
    func config(model: GoodsResultModel) {
        goods = model
        goodsContainerView.config(model: model)
        if userCode != SiSYPHEAuth.userModel?.userCode {
            // 活动标签
            goodsContainerView.activityDisplayAndAdvanceLableView.setAdvanceBuy(isAdvanceBuy: false, goodsActivityDTOS: model.goodsActivityDTOS ?? [ProductActivityModel]())
            goodsContainerView.updateActivityDisplayAndAdvanceLableViewLayout()
        }
        // 购物车
        if let stationCode = model.stationCode, !stationCode.isEmpty {
            goodsContainerView.cartButton.isHidden = true
            stationCodeLable.isHidden = false
            stationCodeLable.text = "从「\(model.stationName ?? "")」收藏"
            goodsContainerView.snp.remakeConstraints { make in
                make.top.equalTo(10)
                make.left.equalTo(kMargin)
                make.right.equalTo(-kMargin)
            }
            stationCodeLable.snp.remakeConstraints { make in
                make.right.equalTo(failureLable.snp.right)
                make.top.equalTo(self.goodsContainerView.snp.bottom).offset(SpacingMacro.spacing_xs)
                make.bottom.equalTo(-10)
            }
        } else {
            stationCodeLable.isHidden = true
            goodsContainerView.cartButton.isHidden = model.ifExpired ? true : false
            stationCodeLable.snp.removeConstraints()
            goodsContainerView.snp.remakeConstraints { make in
                make.top.equalTo(10)
                make.left.equalTo(kMargin)
                make.right.equalTo(-kMargin)
                make.bottom.equalTo(-10)
            }
        }
        // 失效状态
        failureLable.isHidden = model.ifExpired ? false : true
        if model.spuType == 1 || model.spuType == 4 {
            // 图书 设置失效
            if !model.ifExpired && model.salePrice < model.standardPrice {
                goodsContainerView.originPriceLabel.isHidden = false
                let attributes = [NSAttributedString.Key.strikethroughStyle: NSUnderlineStyle.single.rawValue]
                let attributedOriginal = NSAttributedString(string: "¥ \(model.standardPrice.priceString)",
                                                            attributes: attributes)
                goodsContainerView.originPriceLabel.attributedText = attributedOriginal
            } else {
                goodsContainerView.originPriceLabel.isHidden = true
            }
        }
        
        // 失效的其他增加样式
        goodsContainerView.authorLabel.isHidden = model.ifExpired ? true : false
        goodsContainerView.pressLabel.isHidden = model.ifExpired ? true : false
        goodsContainerView.activityDisplayAndAdvanceLableView.isHidden = model.ifExpired ? true : false
        goodsContainerView.priceLabel.isHidden = model.ifExpired ? true : false
        if model.ifExpired {
            goodsContainerView.coverImageView.coverImageView.image = R.image.store_goods_pld()
        }
        goodsContainerView.describeView.isHidden = true
    }
    
    lazy var containerView = UIView().then { view in
        view.backgroundColor = .white
        //        view.cornerRadius = 4
    }
    
    lazy var goodsContainerView = GoodsListContainerView().then { view in
        view.backgroundColor = .clear
        view.activityDisplayAndAdvanceLableView.isShowAdvanceBuy = false
        view.activityDisplayAndAdvanceLableView.isShowActivity = false
    }
    
    lazy var failureLable = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .xCCCCCC
        label.textAlignment = .center
        label.backgroundColor = .xF0F0F0
        label.cornerRadius = 2
        label.text = "已失效"
        label.isHidden = true
    }
    
    lazy var stationCodeLable = SILabel().then { label in
        label.font = .font_label_05_400()
        label.textColor = .color_text_icon_black_3
        label.textAlignment = .center
        label.isHidden = true
    }
    
}
