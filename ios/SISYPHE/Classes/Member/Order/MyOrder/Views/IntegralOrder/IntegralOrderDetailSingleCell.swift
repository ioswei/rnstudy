//
//  IntegralOrderDetailSingleCell.swift
//  SISYPHE
//
//  Created by blank on 2024/7/29.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.DisposeBag
import SiSYPHEUIKit
import SnapKit
import SwifterSwift
import UIKit

import RxCocoa
import Then

class IntegralOrderDetailSingleCell: UITableViewCell {
    var disposeBag = DisposeBag()
    var model = MyOrderGoodsModel()
    var orderModel = MyOrderModel()

    var state: QOrderReposeState = .unpay
    var orderNo = ""

    func setModelData(_ model: MyOrderGoodsModel, _ orderModel: MyOrderModel, _ isFirst: Bool = false, _ isLast: Bool = false) {
        self.model = model
        self.orderModel = orderModel
        self.state = orderModel.orderMainInfoDTO.orderStatus
        self.orderNo = orderModel.orderMainInfoDTO.orderCode ?? ""

        self.statueLabel.isHidden = true

        self.integralLabel.isHidden = false

        self.titleLabel.text = model.appShowName

        self.goodsImageView.si.loadImagePath(path: model.skuImageUrl, type: .cultural)

        integralLabel.text = "\(model.consumeIntegralAmount.handlingDecimalPoints())积分"

        self.numberLabel.text = "x\(model.amount)"

        // 处理发货状态 && 售后按钮及状态

        if state == .cancel {
            self.afterSaleStatueLabel.isHidden = false
            self.statueLabel.isHidden = true
            if orderModel.orderPayInfoV2DTO.payMethodName == nil {
                afterSaleStatueLabel.text = "已取消"
            } else {
                afterSaleStatueLabel.text = "已退款"
            }
        } else {
            if model.availableAfterSaleAmount == 0 {
                self.statueLabel.isHidden = true
                self.afterSaleStatueLabel.isHidden = false
                if model.afterState == 1 {
                    afterSaleStatueLabel.text = "售后中"
                } else if model.afterState == 2 {
                    afterSaleStatueLabel.text = "已退款"
                }
            } else {
                self.statueLabel.isHidden = false
                self.afterSaleStatueLabel.isHidden = true
                
                if model.dynamicUnDeliverAmount == 0 || model.orderType == .PAY_DIFFERENCE {
                    if state == .success {
                        statueLabel.text = "已完成"
                    } else {
                        statueLabel.text = "已发货"
                    }
                } else {
                    if model.deliverAmount == 0 {
                        statueLabel.text = "待发货"
                    } else {
                        statueLabel.text = "部分发货"
                    }
                }
            }
        }
        // 订单状态为待支付、待发货时，不显示
        if state == .unpay || state == .unsend {
            afterSaleStatueLabel.isHidden = true
        }
        // 订单状态为待支付,退款中时，不显示
        if state == .unpay {
            statueLabel.isHidden = true
        }

        if state == .refund { // 退款中后台数据有延迟
            self.statueLabel.isHidden = true
            self.afterSaleStatueLabel.isHidden = false
            self.afterSaleStatueLabel.text = "售后中"
        }

        bottomLineView.isHidden = isLast

        goodsBgView.snp.updateConstraints { make in
            if isFirst {
                make.top.equalTo(SpacingMacro.spacing_m)
            } else {
                make.top.equalTo(SpacingMacro.spacing_s)
            }
            if isLast {
                make.bottom.equalTo(-SpacingMacro.spacing_m)
            } else {
                make.bottom.equalTo(-SpacingMacro.spacing_s)
            }
        }
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        viewLayout()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func prepareForReuse() {
        super.prepareForReuse()
        disposeBag = DisposeBag()
    }

    // MARK: - viewLayout

    private func viewLayout() {
//        contentView.addSubview(goodsShadowView)
//        goodsShadowView.snp.makeConstraints { make in
//            make.top.equalToSuperview()
//            make.left.equalTo(SpacingMacro.spacing_m)
//            make.width.equalTo(80.sfit)
//            make.height.equalTo(80.sfit)
//            make.bottom.equalTo(-SpacingMacro.spacing_m)
//        }

        contentView.addSubview(goodsBgView)
        goodsBgView.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.left.equalTo(SpacingMacro.spacing_m)
            make.width.equalTo(80.sfit)
            make.height.equalTo(80.sfit)
            make.bottom.equalTo(-SpacingMacro.spacing_m)
        }

        goodsBgView.addSubview(goodsImageView)
        goodsImageView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }

        contentView.addSubview(titleLabel) // 标题
        titleLabel.snp.makeConstraints { make in
            make.top.equalTo(goodsBgView)
            make.left.equalTo(goodsBgView.snp.right).offset(SpacingMacro.spacing_s)
            make.right.equalTo(-70)
        }

        // 发货状态
        contentView.addSubview(statueLabel)
        statueLabel.snp.makeConstraints { make in
            make.top.equalTo(goodsBgView)
            make.right.equalTo(-SpacingMacro.spacing_m)
            make.left.equalTo(titleLabel.snp.right).offset(SpacingMacro.spacing_xs)
        }
        statueLabel.setContentHuggingPriority(.defaultHigh, for: .horizontal)

        contentView.addSubview(numberLabel)
        numberLabel.snp.makeConstraints { make in
            make.top.equalTo(statueLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
            make.right.equalTo(-SpacingMacro.spacing_m)
        }

        contentView.addSubview(afterSaleStatueLabel)
        afterSaleStatueLabel.snp.makeConstraints { make in
            make.top.equalTo(goodsBgView)
            make.height.equalTo(20)
            make.right.equalTo(-SpacingMacro.spacing_m)
        }

        contentView.addSubview(integralLabel)
        integralLabel.snp.makeConstraints { make in
            make.left.equalTo(titleLabel)
            make.bottom.equalTo(goodsBgView)
        }

        contentView.addSubview(bottomLineView)
        bottomLineView.snp.makeConstraints { make in
            make.bottom.equalToSuperview()
            make.left.equalTo(SpacingMacro.spacing_m)
            make.right.equalTo(-SpacingMacro.spacing_m)
            make.height.equalTo(0.5)
        }
    }

    // MARK: - lazy properties

    private lazy var titleLabel: UILabel = {
        let view = UILabel()
        view.font = .font_body_02_400()
        view.textColor = .color_text_icon_black_1
        view.numberOfLines = 1
        return view
    }()

    private lazy var integralLabel: UILabel = {
        let view = UILabel()
        view.numberOfLines = 1
        view.textColor = .color_background_brand_secondary_6
        view.font = .font_label_02_500()
        return view
    }()

    private lazy var numberLabel: UILabel = {
        let view = UILabel()
        view.font = .font_body_02_400()
        view.textColor = .color_text_icon_black_4
        view.textAlignment = .right

        return view
    }()

    private lazy var statueLabel: UILabel = {
        let view = UILabel()
        view.font = .font_body_03_400()
        view.textColor = UIColor.color_text_icon_black_4
        view.numberOfLines = 1
        view.textAlignment = .right
        view.isHidden = false
        view.text = "已发货"
        return view
    }()

    // 1售后中 2已退款 状态显示
    private lazy var afterSaleStatueLabel: UILabel = {
        let view = UILabel()
        view.font = .font_body_03_400()
        view.textColor = UIColor.color_text_icon_black_4
        view.numberOfLines = 1
        view.textAlignment = .right
        view.isHidden = true
        return view
    }()

    private lazy var bottomLineView: UIView = {
        let view = UIView()
        view.backgroundColor = .color_line_gray_2
        return view
    }()

    private lazy var goodsImageView = SIImageView(imageType: .cultural).then { view in
        view.clipsToBounds = true
        view.cornerRadius = 4.sfit
        view.backgroundColor = .white
        view.contentMode = .scaleAspectFill
    }

    private lazy var goodsBgView = UIView().then { view in
        view.backgroundColor = .white
    }

//    private lazy var goodsShadowView = UIView().then { view in
//        view.backgroundColor = .white
//        view.layer.shadowColor = UIColor(red: 0, green: 0, blue: 0, alpha: 0.06).cgColor
//        view.layer.shadowOpacity = 1
//        view.layer.shadowRadius = 8.sfit
//        view.layer.shadowOffset = CGSize(width: 0, height: 1.sfit)
//    }
}
