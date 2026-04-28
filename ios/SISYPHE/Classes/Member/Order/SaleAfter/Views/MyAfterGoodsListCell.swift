//
//  MyAfterGoodsListCell.swift
//  SISYPHE
//
//  Created by AWL on 2021/12/29.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//  选择售后商品列表cell

import let SiSYPHEBase.QWidthScreen
import UIKit
import SnapKit
import SwifterSwift
import let SiSYPHEBase.kMargin
import Then
import RxCocoa


class MyAfterGoodsListCell: UITableViewCell {
    var viewModel = MyOrderViewModel()
    var orderNo = ""
    weak open var delegate: MyAfterGoodsListCellDelete?
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.viewLayout()
        self.backgroundColor = .white
        self.selectionStyle = .none

    }

    // MARK: - Event
    @objc func afterSaleButtonAction(btn:UIButton) {

        if self.delegate != nil {
            if model.isSplitDeliverCell == true {//已发货
                self.delegate?.afterReturnedorRefund?(cell: self, type: btn.tag)
            } else {//未发货
                let view = QCancelView()
                view.loadCancleReseon()
                view.resultBlock = { [weak self] result in
                    guard let self = self else { return }
                    self.viewModel.cancelRefundList([self.model], self.orderNo, result, OrderPageEnum.afterGoods)
                }
                view.show()
            }

        }
    }

    required init?(coder: NSCoder) {
        super.init(coder: coder)
    }

    var model: MyOrderGoodsModel = MyOrderGoodsModel() {
        didSet{
            self.skuButton.setTitle(model.skuAttribute, for: .normal)
            self.skuButton.isHidden = model.skuAttribute.isEmpty
            let skuWidth = model.skuAttribute.si.widthForComment(font: .xLight(12))
            if model.skuType == 1 || model.skuType == 4{
                self.iconView.exp_loadImagePath(path: model.skuImageUrl, placeholder: R.image.store_goods_pld(), true)
                self.publisherLabel.isHidden = false
                self.authorLabel.isHidden = false
                self.publisherLabel.text = model.publisher ?? ""
                let authors = AuthorModel.filterAuthors(at: model.authorAdapter)
                self.authorLabel.text = AuthorModel.joinedAuthorName(at: authors)
                self.skuButton.snp.remakeConstraints { (maker) in
                    maker.left.equalTo(self.titleLabel)
                    maker.height.equalTo(22)
                    maker.top.equalTo(self.publisherLabel.snp.bottom).offset(8)
                    maker.width.equalTo(min(skuWidth + 16, QWidthScreen - 168))
                }
                self.titleLabel.numberOfLines = !model.skuAttribute.isEmpty ? 1 : 2
            } else {
                self.iconView.exp_loadImagePath(path: model.skuImageUrl, placeholder: R.image.store_goods_pld(), true)
                self.publisherLabel.isHidden = true
                self.authorLabel.isHidden = true
                self.skuButton.snp.remakeConstraints { (maker) in
                    maker.left.equalTo(self.titleLabel)
                    maker.height.equalTo(22)
                    maker.top.equalTo(self.titleLabel.snp.bottom).offset(8)
                    maker.width.equalTo(min(skuWidth + 16, QWidthScreen - 168))
                }
                self.titleLabel.numberOfLines = 2
            }
        
            self.titleLabel.text = model.appShowName
            let priceText = "¥ \(String(format: "%.2f", (model.originalPrice)))"
            let attr = NSMutableAttributedString(string: priceText)
            attr.addAttribute(NSAttributedString.Key.font, value: UIFont.sBold12, range: NSMakeRange(0, 1))
            self.priceLabel.attributedText = attr

            if model.isSplitDeliverCell == true { //已发货
                if model.deliverAvailableAfterSaleAmount == 0 {
                    afterSaleButton.isHidden = true
                    stateLabel.isHidden = true
                    afterSaleLabel.isHidden = false
                    if model.afterState == 1 {
                        afterSaleLabel.text = "售后中"
                    } else {
                        afterSaleLabel.text = "已退款"
                    }
                    self.lineView.snp.updateConstraints { make in
                        make.bottom.equalToSuperview()
                        make.height.equalTo(0.0)
                    }
                } else {
                    afterSaleButton.isHidden = false
                    stateLabel.isHidden = false
                    afterSaleLabel.isHidden = true
                    self.lineView.snp.updateConstraints { make in
                        make.bottom.equalTo(-54)
                        make.height.equalTo(0.5)
                    }
                }
                stateLabel.text = "已发货"
                self.amountLabel.text = "x\(model.deliverAmount)"
            } else { //未发货
                afterSaleButton.isHidden = false
                stateLabel.isHidden = false
                afterSaleLabel.isHidden = true
                stateLabel.text = "待发货"
                self.amountLabel.text = "x\(model.dynamicUnDeliverAmount)"

                self.lineView.snp.updateConstraints { make in
                    make.bottom.equalTo(-54)
                    make.height.equalTo(0.5)
                }

            }

        }
    }


    func viewLayout() {

        self.contentView.addSubview(self.iconView)
        self.iconView.snp.makeConstraints { (maker) in
            maker.left.equalTo(16)
            maker.size.equalTo(CGSize(width: 80, height: 120))
            maker.top.equalToSuperview().offset(12)
        }

        self.contentView.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { (maker) in
            maker.top.equalTo(self.iconView.snp.top)
            maker.left.equalTo(self.iconView.snp.right).offset(12)
            maker.right.equalTo(-49)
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
        self.priceLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.publisherLabel.snp.left)
            maker.bottom.equalTo(self.iconView.snp.bottom)
        }

        contentView.addSubview(amountLabel)
        amountLabel.snp.makeConstraints { (make) in
            make.top.equalTo(titleLabel)
            make.right.equalTo(-kMargin)
        }

        self.contentView.addSubview(self.lineView)
        self.lineView.snp.makeConstraints { make in
            make.top.equalTo(self.iconView.snp.bottom).offset(12)
            make.left.equalTo(16)
            make.height.equalTo(0.5)
            make.right.equalTo(-16)
            make.bottom.equalTo(-54)
        }

        self.contentView.addSubview(self.afterSaleButton)
        afterSaleButton.snp.makeConstraints { (make) in
            make.top.equalTo(lineView.snp.bottom).offset(12)
            make.right.equalTo(-16)
            make.width.equalTo(80)
            make.height.equalTo(30)
        }

        self.contentView.addSubview(afterSaleLabel)
        afterSaleLabel.snp.makeConstraints { make in
            make.right.equalTo(-16)
            make.centerY.equalTo(self.iconView.snp.centerY)
        }

        self.contentView.addSubview(self.stateLabel)
        stateLabel.snp.makeConstraints { make in
            make.right.equalTo(-16)
            make.centerY.equalTo(self.iconView.snp.centerY)
        }
    }

    // MARK: - lazy properties
    lazy var iconView = ImageShadowBaseView().then { shadowBaseView in
        shadowBaseView.style = ImageShadowBaseViewStyle.high.shadowLayerType
    }

    lazy var lineView = UIView().then { view in
        view.backgroundColor = .xE5E5E5
    }

    lazy var titleLabel: UILabel = {
        let view = UILabel()
        view.font = .sBold14
        view.text = ""
        view.textColor = .xBlack(0.9)
        view.numberOfLines  = 2

        return view
    }()

    lazy var authorLabel: UILabel = {
        let view = UILabel()
        view.font = .sRegular12
        view.textColor = .x7A7A7A
        view.numberOfLines  = 1
        view.text = ""
        return view
    }()

    lazy var publisherLabel: UILabel = {
        let view = UILabel()
        view.font = .sRegular12
        view.textColor = .x7A7A7A
        view.numberOfLines  = 1
        view.text = ""
        return view
    }()

    lazy var priceLabel: UILabel = {
        let view = UILabel()
        view.font = .sBold14
        view.textColor = .xC50000
        view.text = "¥ 23.00"
        view.numberOfLines  = 1

        return view
    }()

    lazy var originPriceLabel = UILabel().then { (label) in
        label.textColor = UIColor(hex: 0xCCCCCC)
        label.font = .sMedium12
        label.attributedText = NSAttributedString(string: "¥ 23.00", attributes: [.strikethroughStyle: NSUnderlineStyle.single.rawValue])
    }

    lazy var skuButton = UIButton.skuButton()

    lazy var afterSaleButton = UIButton().then { (button) in
        button.backgroundColor = .clear
        button.layer.borderColor = UIColor.adapterColor("#CCCCCC").cgColor
        button.layer.borderWidth = 0.5
        button.layer.cornerRadius = 4
        button.clipsToBounds = true
        button.titleLabel?.font = .xRegular(14)
        button.setTitle("申请售后", for: .normal)
        button.setTitleColor(UIColor.black, for: .normal)
        button.addTarget(self, action: #selector(afterSaleButtonAction(btn:)), for: .touchUpInside)
    }

    lazy var afterSaleLabel = UILabel().then { (label) in
        label.textColor = .x7A7A7A
        label.font = .xRegular(12)
        label.textAlignment = .right
        label.text = "已退款"
    }

    lazy var stateLabel = UILabel().then { (label) in
        label.textColor = .x7A7A7A
        label.font = .xRegular(12)
        label.textAlignment = .right
        label.text = "已发货"
    }

    lazy var amountLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(14)
        view.textColor = .x7A7A7A
        view.textAlignment = .right
        return view
    }()

}

@objc protocol MyAfterGoodsListCellDelete {
    ///1.退货退款  2.退款
    @objc optional func afterReturnedorRefund(cell: UITableViewCell, type: Int)
    
    /// 选择货物状态
    /// - Parameter cell: cell
    @objc optional func afterReturnedGoodsStatus(cell: UITableViewCell)
}
