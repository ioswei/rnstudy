//
//  IntegralChangeRecordCell.swift
//  SISYPHE
//
//  Created by Link on 2021/10/9.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import typealias SiSYPHEBase.Function
import SnapKit
import SwifterSwift
import Then
import UIKit
import SiSYPHEUIKit
import SiSYPHEBase
import SiSYPHEUIKit
import SiSYPHEUrlRoutes

import class RxSwift.MainScheduler
import protocol RxSwift.ReactiveCompatible
import typealias RxSwift.RxTimeInterval

class IntegralChangeRecordCell: BaseCell {
    
    let orderViewModel = IntegralOrderViewModel().then { model in
    }
    
    let numberLabel = SILabel().then { label in
        label.font = .font_title_05_400()
        label.textColor = UIColor.color_text_icon_black_3
        label.text = "订单号：DH232432196688"
    }
    let stateLabel = SILabel().then { label in
        label.font = .font_title_05_400()
        label.textColor = .color_text_icon_brand_tertiary
        label.text = "已发放"
    }
    
    let exchangedChannelLabel = SILabel().then { label in
        label.font = .font_body_03_400()
        label.textColor = .color_text_icon_black_4
        label.textAlignment = .right
    }
    
    let integralLabel = SILabel().then { label in
        label.font = .font_body_03_400()
        label.textColor = .black
        label.text = "1500积分"
        label.textAlignment = .right
    }
    lazy var deleteButton = SIOutlineButton(type: .gray, size: .S).then { button in
        button.setTitle("删除订单", .normal)
        button.addTarget(self, action: #selector(deleteButtonClicked), for: .touchUpInside)
    }
    
    lazy var actionButton = SIOutlineButton(type: .gray, size: .S).then { button in
        button.setTitle("查看优惠券", .normal)
        button.addTarget(self, action: #selector(actionButtonClicked), for: .touchUpInside)
    }
    
    lazy var sureButton = SIOutlineButton(type: .color, size: .S).then { button in
        button.setTitle("确认收货", .normal)
        button.addTarget(self, action: #selector(sureButtonClicked), for: .touchUpInside)
    }
    
    lazy var separator: UIView = {
        let view = UIView()
        view.backgroundColor = .xF0F0F0
        return view
    }()
    
    ///商品列表
    lazy var mainView = UIScrollView().then { view in
        view.showsHorizontalScrollIndicator = false
    }
    
    ///覆盖阴影
    lazy var coverImgView = UIImageView(image: R.image.in_record_cell()).then { imgView in
        imgView.contentMode = .scaleAspectFill
        imgView.isHidden = true
    }
    
    ///券商品的按钮点击事件
    var deleteClosure: ((IntegralChangeRecordCell) -> Void)?
    var payClosure: ((IntegralChangeRecordCell) -> Void)?
    var reviewOrderClosure: ((IntegralChangeRecordCell) -> Void)?

    var actionClosure: Function?
    
    ///商品列表点击跳订单详情
    var didSelectedFunction: Function?
    
    // 积分兑换 模型
    var exchangeRecordModel = CEIntegralRecordModel()
    
    /// 按钮们
    lazy var buttonStackView = UIStackView().then { stackView in
        stackView.axis = .horizontal
        stackView.spacing = SpacingMacro.spacing_xs
        stackView.distribution = .equalSpacing
        stackView.alignment = .trailing
    }
    
    //MARK: - init funcs
    override func mounted() {
        contentView.backgroundColor = .white
        contentView.cornerRadius = SpacingMacro.radius_s
        cornerRadius = SpacingMacro.radius_s
        orderViewModel.hudObject.subscribe(onNext: { _ in
            SILoading.dismiss()
        }).disposed(by: rx.disposeBag)
        viewLayout()
    }
    
    //func
    override func viewLayout() {
        contentView.addSubviews([
            numberLabel, stateLabel, mainView, buttonStackView, coverImgView
        ])
        numberLabel.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.top.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.height.equalTo(UIFont.font_title_05_400().slineHeight)
        }
        stateLabel.snp.makeConstraints { make in
            make.trailing.equalToSuperview().offset(-SpacingMacro.spacing_s)
            make.centerY.height.equalTo(numberLabel)
        }
        mainView.snp.makeConstraints { make in
            make.left.equalTo(numberLabel)
            make.top.equalTo(numberLabel.snp.bottom).offset(SpacingMacro.spacing_s)
            make.height.equalTo(80.sfit)
            make.right.equalToSuperview().inset(62.sfit + SpacingMacro.spacing_s)
        }
        
        coverImgView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 65.sfit, height: 80.sfit))
            make.left.equalTo(mainView.snp.right).offset(-8.sfit)
            make.centerY.equalTo(mainView)
        }
        
        contentView.addSubview(separator)
        separator.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.trailing.equalToSuperview().offset(-SpacingMacro.spacing_s)
            make.height.equalTo(0.5)
            make.bottom.equalToSuperview().offset(-48.sfit)
        }
        
        buttonStackView.snp.makeConstraints { make in
            make.right.equalTo(separator)
            make.bottom.equalToSuperview().offset(-SpacingMacro.spacing_s)
        }
        
        contentView.addSubviews([integralLabel, exchangedChannelLabel])
        bringSubviewToFront(integralLabel)
        integralLabel.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_s - SpacingMacro.spacing_xxs)
            make.bottom.equalTo(exchangedChannelLabel.snp.top)
            make.height.equalTo(UIFont.font_body_03_400().slineHeight)
        }
        
        bringSubviewToFront(exchangedChannelLabel)
        exchangedChannelLabel.snp.makeConstraints { make in
            make.right.equalTo(integralLabel.snp.right)
            make.bottom.equalTo(mainView.snp.bottom)
            make.height.equalTo(UIFont.font_body_03_400().slineHeight)
        }
        
//        // 设置自适应高度的约束
//        contentView.snp.makeConstraints { make in
//            make.left.right.equalToSuperview()
//            make.bottom.greaterThanOrEqualTo(mainView.snp.bottom).offset(60.5.sfit)
//            make.bottom.greaterThanOrEqualTo(integralLabel.snp.bottom).offset(60.5.sfit)
//        }
        
        
        
    }
    
    override func bind() {
        mainView.rx.tapGesture().when(.recognized).throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.didSelectedFunction?()
        }).disposed(by: rx.disposeBag)
    }
    
    // 查询物流详情
    func queryLogisticsDetails() {
        QNetworking.request(QOrderApi.orderDetail(params: ["orderCode": self.exchangeRecordModel.orderCode]).mapi) { (model) in
            if model.code == .success {
                if let detail = model.transform(type: MyOrderModel.self) {
                    // 查看物流 - 两种展现形式
                    if let deliveryModel = detail.appOrderDeliveryDetailsDTOS.first {
                        if deliveryModel.isLogisticsInfo == true {
                            let controller = MyExpressVC()
                            controller.deliveryModel = deliveryModel
                            QLink.link(controller)
                        } else {
                            let controller = MyExpressUnsendVC()
                            controller.deliveryModel = deliveryModel
                            QLink.link(controller)
                        }
                    }
                }
            }
        }
    }
    
    ///左侧gary样式按钮
    @objc func deleteButtonClicked() {
        if exchangeRecordModel.orderStatus == "WAIT_DELIVER" ||
            exchangeRecordModel.orderStatus == "PART_OF_DELIVER"  ||
            exchangeRecordModel.orderStatus == "WAIT_RECEIVING" ||
            exchangeRecordModel.orderStatus == "TRADE_SUCCEED" {
            // 查看订单
            routeToURL(SiSYPHEURLPathMap.integralOrderDetail.rawValue, ["orderCode": exchangeRecordModel.orderCode])
        }
    }
    
    ///右侧第一个gray样式按钮
    @objc func actionButtonClicked() {
        if exchangeRecordModel.isCouponProduct { // 券商品，走原逻辑
            self.actionClosure?()
        } else {  // 实物 - 新逻辑
            if exchangeRecordModel.orderStatus == "WAIT_DELIVER" ||
                exchangeRecordModel.orderStatus == "TRADE_SUCCEED" ||
                exchangeRecordModel.orderStatus == "PART_OF_DELIVER" ||
                exchangeRecordModel.orderStatus == "WAIT_RECEIVING" {
                // 跳到 查看物流页面
                queryLogisticsDetails()
            }
            if exchangeRecordModel.orderStatus == "TRADE_CANCELED" ||
                exchangeRecordModel.orderStatus == "WAIT_PAY" ||
                exchangeRecordModel.orderStatus == "REFUNDING" {
                // 查看订单
                routeToURL(SiSYPHEURLPathMap.integralOrderDetail.rawValue, ["orderCode": exchangeRecordModel.orderCode])
            }
            
        }
    }
    
    ///最右侧color样式按钮： 立即购买、确认收货
    @objc func sureButtonClicked() {
        if exchangeRecordModel.isCouponProduct { // 券商品，走原逻辑
            self.actionClosure?()
        } else {  // 实物 - 新逻辑
            if exchangeRecordModel.orderStatus == "WAIT_RECEIVING" {
                // 确认收货
                CommonAlertView.exp_show("确认收货？", nil, "取消", "确认") { (cancel) -> () in
                    if cancel {
                        self.orderViewModel.orderConfirmNet(self.exchangeRecordModel.orderCode)
                    }
                }
            } else if exchangeRecordModel.orderStatus == "WAIT_PAY" {
                //TODO: - 待支付 - 立即支付
                SILoading.loading()
//                QLoadActivity.share.loading()
                let actionModel = MyActionModel(orderNo: self.exchangeRecordModel.orderCode, orderActionType: .pay)
                self.orderViewModel.action(actionModel)
            }
            
        }
    }
    
    func config(_ model: CEIntegralRecordModel) {
        // 赋值
        exchangeRecordModel = model
        
        numberLabel.text = "订单号：\(model.orderCode)"
        
        let integral = model.consumeIntegralAmount
        if integral.contains(".") {
            self.integralLabel.text = String(format: "%.2f积分",
                                             model.consumeIntegralAmount.double() ?? 0)
        } else {
            self.integralLabel.text = "\(integral)积分"
        }
        
        exchangedChannelLabel.text = "共\(model.skuCount)件"
        
        setupMainViewContentPics()
        
        // 按钮样式改变
        /* 订单状态
         WAIT_PAY,            待付款（查看订单，立即支付）
         WAIT_DELIVER,        待发货（查看订单，查看物流）
         PART_OF_DELIVER,     部分发货（查看订单，查看物流）
         WAIT_RECEIVING,      待收货（确认收货，查看物流，查看订单）
         TRADE_SUCCEED,       交易完成（查看订单，查看物流）
         TRADE_CANCELED,      交易取消（查看订单）
         REFUNDING,           支付退款中（查看订单）
         GIFT_CARD_REFUNDING  礼品卡退款（原型暂无描述： 查看订单）
         */
        deleteButton.isHidden = true
        actionButton.isHidden = true
        sureButton.isHidden = true
        if model.isCouponProduct == false {
            if model.orderStatus == "WAIT_PAY" {
                stateLabel.text = "待付款"
                stateLabel.textColor = .color_text_icon_brand_tertiary
                deleteButton.isHidden = true
                actionButton.isHidden = false
                sureButton.isHidden = false
                separator.isHidden = true
                actionButton.setTitle("查看订单", .normal)
                sureButton.setTitle("立即支付", .normal)
                buttonStackView.addArrangedSubviews([actionButton, sureButton])
            } else if model.orderStatus == "WAIT_DELIVER" {
                stateLabel.text = "待发货"
                stateLabel.textColor = .color_text_icon_brand_primary
                deleteButton.isHidden = false
                actionButton.isHidden = false
                separator.isHidden = false
                deleteButton.setTitle("查看订单", .normal)
                actionButton.setTitle("查看物流", .normal)
                buttonStackView.addArrangedSubviews([deleteButton, actionButton])
            } else if model.orderStatus == "PART_OF_DELIVER" {
                stateLabel.text = "部分发货"
                stateLabel.textColor = .color_text_icon_brand_primary
                deleteButton.isHidden = false
                actionButton.isHidden = false
                separator.isHidden = true
                deleteButton.setTitle("查看订单", .normal)
                actionButton.setTitle("查看物流", .normal)
                buttonStackView.addArrangedSubviews([deleteButton, actionButton])
            } else if model.orderStatus == "WAIT_RECEIVING" {
                stateLabel.text = "待收货"
                stateLabel.textColor = .color_text_icon_brand_primary
                deleteButton.isHidden = false
                actionButton.isHidden = false
                sureButton.isHidden = false
                separator.isHidden = false
                deleteButton.setTitle("查看订单", .normal)
                actionButton.setTitle("查看物流", .normal)
                sureButton.setTitle("确认收货", .normal)
                buttonStackView.addArrangedSubviews([deleteButton, actionButton, sureButton])
            } else if model.orderStatus == "TRADE_SUCCEED" {
                stateLabel.text = "已完成"
                stateLabel.textColor = .color_text_icon_black_3
                deleteButton.isHidden = false
                actionButton.isHidden = false
                separator.isHidden = false
                deleteButton.setTitle("查看订单", .normal)
                actionButton.setTitle("查看物流", .normal)
                buttonStackView.addArrangedSubviews([deleteButton, actionButton])
            } else if model.orderStatus == "TRADE_CANCELED" {
                stateLabel.text = "已取消"
                stateLabel.textColor = .color_text_icon_black_3
                actionButton.isHidden = false
                separator.isHidden = false
                actionButton.setTitle("查看订单", .normal)
                buttonStackView.addArrangedSubviews([actionButton])
            } else if model.orderStatus == "REFUNDING" || model.orderStatus == "GIFT_CARD_REFUNDING" {
                stateLabel.text = "退款中"
                stateLabel.textColor = .color_text_icon_brand_tertiary
                actionButton.isHidden = false
                separator.isHidden = true
                actionButton.setTitle("查看订单", .normal)
                buttonStackView.addArrangedSubviews([actionButton])
            }
        } else {
            stateLabel.text = "已发放"
            stateLabel.textColor = .color_text_icon_black_3
            actionButton.isHidden = false
            deleteButton.isHidden = false
            separator.isHidden = false
            deleteButton.setTitle("查看订单", .normal)
            actionButton.setTitle("查看优惠券", .normal)
            buttonStackView.addArrangedSubviews([deleteButton, actionButton])
        }
    }
    
    // 设置商品图片列表
    func setupMainViewContentPics() {
        ///商品图片列表
        mainView.subviews.forEach({ $0.removeFromSuperview() })
        var lastImgView: UIImageView?
        exchangeRecordModel.skuImgUrlList.enumerated().forEach { (index, item) in
            let goodImgView = UIImageView()
            goodImgView.contentMode = .scaleAspectFill
            goodImgView.cornerRadius = SpacingMacro.radius_s
            mainView.addSubview(goodImgView)
            goodImgView.si.loadImagePath(path: item, type: .cultural)
            if let last = lastImgView {
                goodImgView.snp.makeConstraints { make in
                    make.size.equalTo(CGSize(width: 80.sfit, height: 80.sfit))
                    make.left.equalTo(last.snp.right).offset(SpacingMacro.spacing_xs)
                    make.top.equalToSuperview()
                    if index == exchangeRecordModel.skuImgUrlList.count - 1 {
                        make.right.equalToSuperview().offset(-SpacingMacro.spacing_xs)
                    }
                }
            } else {
                goodImgView.snp.makeConstraints { make in
                    make.size.equalTo(CGSize(width: 80.sfit, height: 80.sfit))
                    make.left.equalToSuperview()
                    make.top.equalToSuperview()
                }
            }
            lastImgView = goodImgView
        }
        
        ///如果商品少于4个 不显示
        coverImgView.isHidden = exchangeRecordModel.skuImgUrlList.count < 4
    }
    
}
