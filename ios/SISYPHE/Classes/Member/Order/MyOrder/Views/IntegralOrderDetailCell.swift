////
////  IntegralOrderDetailCell.swift
////  SISYPHE
////
////  Created by awl on 2024/7/24.
////  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
////
//
//import class RxSwift.DisposeBag
//import UIKit
//import SnapKit
//import SwifterSwift
//
//import Then
//import RxCocoa
//
//class IntegralOrderDetailCell: UITableViewCell {
//
//    var disposeBag = DisposeBag()
//    var model = MyOrderGoodsModel()
//    var orderModel = MyOrderModel()
//    
//    var state: QOrderReposeState = .unpay
//    var orderNo = ""
//    var viewModel = MyOrderViewModel()
//
//    
//    func setModelData(_ model: MyOrderGoodsModel, _ orderModel: MyOrderModel, _ viewModel: MyOrderViewModel) {
//        self.model = model
//        self.orderModel = orderModel
//        self.state = orderModel.orderMainInfoDTO.orderStatus
//        self.viewModel = viewModel
//        self.orderNo = orderModel.orderMainInfoDTO.orderCode ?? ""
//
//        self.statueLabel.isHidden = true
//        
//        self.publisherLabel.isHidden = false
//        self.authorLabel.isHidden = false
//        self.priceLabel.isHidden = false
//        self.underlinePriceL.isHidden = false
//        self.preSellTimeLabel.isHidden = false
//
//        self.titleLabel.numberOfLines = !model.skuAttribute.isEmpty ? 1 : 2
//        if self.style == .pakageBook {
//            let authors = AuthorModel.filterAuthors(at: model.authorAdapter)
//            self.authorLabel.text = AuthorModel.joinedAuthorName(at: authors)
//            self.authorLabel.isHidden = false
//            self.publisherLabel.text = model.publisher
//            lifeSpuLbl.snp.remakeConstraints { (make) in
//                make.top.equalTo(publisherLabel.snp.bottom).offset(4)
//                make.left.equalTo(titleLabel)
//            }
//        } else {
//            self.authorLabel.isHidden = true
//            self.publisherLabel.isHidden = true
////            self.titleLabel.numberOfLines = 2
//            lifeSpuLbl.snp.remakeConstraints { (make) in
//                make.top.equalTo(titleLabel.snp.bottom).offset(4)
//                make.left.equalTo(titleLabel)
//            }
//        }
//        self.titleLabel.text = model.appShowName
//        self.lifeSpuLbl.text = model.skuAttribute.replacingOccurrences(of: "|", with: "  ") // 非书属性 黄色 陶瓷
//        self.lifeSpuLbl.isHidden = (self.lifeSpuLbl.text ?? "").isEmpty
//
//        if model.skuActivityType == .NORMAL_GOODS || model.skuActivityType == .REDEMPTION_GOODS {
//            self.advanceBuyLabel.isHidden = model.isPresell != 1
//        } else {
//            self.advanceBuyLabel.isHidden = true
//        }
//        
//        self.iconView.exp_loadImagePath(path: model.skuImageUrl, placeholder: R.image.store_goods_pld())
//
//
//        let attr = NSMutableAttributedString(string: "￥\(model.originalPrice.priceString)")
//        attr.addAttribute(.font, value: UIFont.sBold12, range: NSRange(location: 0, length: 1))
//        attr.addAttribute(.font, value: UIFont.sBold14, range: NSRange(location: 1, length: attr.length-1))
//        self.priceLabel.attributedText = attr
//
//        self.numberLabel.text = "x\(model.amount)"
//        self.numberLabel.font = .xRegular(14)
//        self.priceLabel.textColor = .xC50000
//
//        //处理发货状态 && 售后按钮及状态
//
//        if state == .cancel  {
//            self.afterSaleStatueLabel.isHidden = false
//            self.afterSaleStatueButton.isHidden = true
//            self.statueLabel.isHidden = true
//            if orderModel.orderPayInfoV2DTO.payMethodName == nil {
//                afterSaleStatueLabel.text = "已取消"
//            } else {
//                afterSaleStatueLabel.text = "已退款"
//            }
//        } else {
//
//            if model.availableAfterSaleAmount == 0 {
//                self.statueLabel.isHidden = true
//                self.afterSaleStatueLabel.isHidden = false
//                self.afterSaleStatueButton.isHidden = true
//                if model.afterState == 1 {
//                    afterSaleStatueLabel.text = "售后中"
//                } else if model.afterState == 2 {
//                    afterSaleStatueLabel.text = "已退款"
//                }
//            } else {
//                self.statueLabel.isHidden = false
//                self.afterSaleStatueLabel.isHidden = true
//                self.afterSaleStatueButton.isHidden = false
//
//                if model.dynamicUnDeliverAmount == 0 || model.orderType == .PAY_DIFFERENCE {
//                    if state == .success {
//                        statueLabel.text = "已完成"
//                    } else {
//                        statueLabel.text = "已发货"
//                    }
//                } else {
//                    if model.deliverAmount == 0 {
//                        statueLabel.text = "待发货"
//                    } else {
//                        statueLabel.text = "部分发货"
//                    }
//                }
//            }
//        }
//        //订单状态为待支付、待发货时，不显示
//        if state == .unpay || state == .unsend  {
//            afterSaleStatueLabel.isHidden = true
//            afterSaleStatueButton.isHidden = true
//        }
//        //订单状态为待支付,退款中时，不显示
//        if state == .unpay {
//            statueLabel.isHidden = true
//        }
//
//        if state == .refund {//退款中后台数据有延迟
//            self.statueLabel.isHidden = true
//            self.afterSaleStatueLabel.isHidden = false
//            self.afterSaleStatueButton.isHidden = true
//            self.afterSaleStatueLabel.text = "售后中"
//        }
//
//        //满赠商品隐藏申请售后按钮
//        if model.skuActivityType == .GIFT_GOODS {
//            afterSaleStatueButton.isHidden = true
//        }
//
//        self.lineView.isHidden = true
//        self.tagNameLbl.isHidden = true
//        // 测试数据
////        orderModel.orderMainInfoDTO.orderType = .ONLINE_PRE_SALES
////        orderModel.orderMainInfoDTO.estimatedDeliveryTime = "2022-09-02 12:23:59"
//
//        ///是否展示 预计发货时间
////        let showBook: Bool = model.replaceGood ? false : model.isDisplayPreDeliveryTime
//        let showBook: Bool = model.replaceGood ? false : !(model.estimatedDeliveryTimeDesc.isEmpty)
//            if (model.skuActivityType == .GIFT_GOODS || model.skuActivityType == .EXCITATION_GIFT) && model.isFirstSort == true { //暂定处理激励
//            tagNameLbl.text = "赠品"
//            lineView.isHidden = false
//            tagNameLbl.isHidden = false
//            self.tagNameLbl.snp.remakeConstraints { make in
//                make.top.equalTo(0)
//                make.left.equalTo(kMargin)
//            }
//
//            iconView.snp.remakeConstraints { (make) in
//                make.top.equalTo(tagNameLbl.snp.bottom).offset(12)
//                make.left.equalTo(kMargin)
//                make.width.equalTo(80)
//                make.height.equalTo(121)
//
//                if !showBook {
//                    make.bottom.equalTo(-kMargin)
//                }
//            }
//        } else {
//            iconView.snp.remakeConstraints { (make) in
//                make.top.equalToSuperview()
//                make.left.equalTo(kMargin)
//                make.width.equalTo(80)
//                make.height.equalTo(121)
//                if !showBook {
//                    make.bottom.equalTo(-kMargin)
//                }
//            }
//        }
//
//        preSellTimeView.isHidden = !showBook
//        if showBook {
//            preSellTimeView.snp.remakeConstraints { make in
//                make.left.equalTo(kMargin)
//                make.right.equalTo(-kMargin)
//                make.height.equalTo(32)
//                make.bottom.equalTo(-kMargin)
//                make.top.equalTo(iconView.snp.bottom).offset(12)
//            }
//            
//            preSellTimeLabel.text = model.estimatedDeliveryTimeDesc
//
//        }
//        
//        if model.skuActivityType == .GIFT_GOODS {//满赠商品
//            self.publisherLabel.isHidden = true
//            self.authorLabel.isHidden = true
//            self.priceLabel.isHidden = true
//            self.underlinePriceL.isHidden = true
//            self.preSellTimeLabel.isHidden = true
//            self.afterSaleStatueButton.isHidden = true
//        } else if model.skuActivityType == .EXCITATION_GIFT {//暂定处理激励
//            self.publisherLabel.isHidden = true
//            self.authorLabel.isHidden = true
//            self.priceLabel.isHidden = true
//            self.underlinePriceL.isHidden = true
//            self.preSellTimeLabel.isHidden = true
//            self.afterSaleStatueButton.isHidden = true
//            self.iconView.exp_loadImagePath(path: "", placeholder: R.image.virtual_incentive_list() , true)
//            self.statueLabel.isHidden = true
//            
//            self.statueLabel.isHidden = true
//            self.afterSaleStatueLabel.isHidden = true
//            self.afterSaleStatueButton.isHidden = true
//            self.advanceBuyLabel.isHidden = true
//            self.lifeSpuLbl.isHidden = true
//        }
//        underlinePriceL.isHidden = true //隐藏划线价
//
//        self.iconView.snp.updateConstraints { make in
//            make.height.equalTo(80)
//        }
//    }
//
//    @objc func afterSaleBtnClick(_ button: UIButton) {
//        if self.orderModel.orderMainInfoDTO.isAfterSaleTimeLimit { // 超过售后
//            QToast(message: "您的订单已经超过可售后期。如有任何疑问，请咨询客服。谢谢。")
//            return
//        }
//        if statueLabel.text == "部分发货" {
//            let salesVC = MyAfterGoodsListVC()
//            salesVC.orderNo = self.orderNo
//            salesVC.goodsID = self.model.id ?? ""
//
//            QLink.link(salesVC)
//        } else if statueLabel.text == "已发货" || statueLabel.text == "已完成"{
//            let repalceVC = MyReplaceVC()
//            repalceVC.qAfterGoodsModel = self.model
//            repalceVC.orderNo = self.orderNo
//            QLink.link(repalceVC)
//        } else if statueLabel.text == "待发货" {
//            let view = QCancelView()
//            view.loadCancleReseon()
//            let viewM = self.viewModel
//            let model = self.model
//            let orderNo = self.orderNo
//            view.resultBlock = { result in
//                viewM.cancelRefundList([model], orderNo, result)
//            }
//            view.show()
//        }
//    }
//
//    var style: MyOrderListSingleStyle = .book {
//        willSet {
//            switch newValue {
//                case .pakageBook:
//
//                    lifeSpuLbl.isHidden = true
//                    authorLabel.isHidden = false
//                    publisherLabel.isHidden = false
//
//                    self.updateOrderDetialCons()
//                case .pakageLife:
//
//                    lifeSpuLbl.isHidden = false
//                    authorLabel.isHidden = true
//                    publisherLabel.isHidden = true
//
//                    self.updateOrderDetialCons()
//
//                case _:
//                    break
//            }
//        }
//    }
//
//    func updateOrderDetialCons() {
//        titleLabel.snp.remakeConstraints { (make) in
//            make.top.equalTo(iconView)
//            make.left.equalTo(iconView.snp.right).offset(12)
//            make.right.equalTo(-60)
//        }
//        priceLabel.snp.remakeConstraints { (make) in
//            make.left.equalTo(titleLabel)
//            make.bottom.equalTo(iconView)
//        }
//        underlinePriceL.snp.remakeConstraints { (make) in
//            make.left.equalTo(priceLabel.snp.right).offset(5)
//            make.bottom.height.equalTo(priceLabel)
//        }
//    }
//
//    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
//        super.init(style: style, reuseIdentifier: reuseIdentifier)
//        self.selectionStyle = .none
//        viewLayout()
//    }
//
//    required init?(coder: NSCoder) {
//        fatalError("init(coder:) has not been implemented")
//    }
//
//    override func prepareForReuse() {
//        super.prepareForReuse()
//        disposeBag = DisposeBag()
//    }
//
//    // MARK: - viewLayout
//    func viewLayout() {
//
//        contentView.addSubview(tagNameLbl)
//        
//        contentView.addSubview(lineView)
//        lineView.snp.makeConstraints { (make) in
//            make.left.equalTo(50)
//            make.right.equalTo(-kMargin)
//            make.centerY.equalTo(tagNameLbl)
//            make.height.equalTo(0.5)
//        }
//
//        contentView.addSubview(underlinePriceL)
//        contentView.addSubview(iconView)//图片IMG
//        iconView.snp.makeConstraints { (make) in
//            make.top.equalToSuperview()
//            make.left.equalTo(kMargin)
//            make.width.equalTo(80)
//            make.height.equalTo(121)
//            make.bottom.equalTo(-kMargin)
//        }
//        iconView.addSubview(self.advanceBuyLabel)
//
//        contentView.addSubview(titleLabel)//标题
//        titleLabel.snp.makeConstraints { (make) in
//            make.top.equalTo(iconView)
//            make.left.equalTo(iconView.snp.right).offset(12)
//            make.right.equalTo(-70)
//        }
//
//        contentView.addSubview(authorLabel)//作者
//        authorLabel.snp.makeConstraints { (make) in
//            make.top.equalTo(titleLabel.snp.bottom).offset(4)
//            make.left.equalTo(titleLabel)
//            make.right.equalTo(titleLabel).offset(-12)
//        }
//
//        contentView.addSubview(publisherLabel)//出版社
//        publisherLabel.snp.makeConstraints { (make) in
//            make.top.equalTo(authorLabel.snp.bottom).offset(4)
//            make.left.right.equalTo(authorLabel)
//        }
//        contentView.addSubview(numberLabel)
//        contentView.addSubview(afterSaleStatueButton)
//        afterSaleStatueButton.snp.makeConstraints { (make) in
//            make.bottom.equalTo(iconView)
//            make.right.equalTo(-kMargin)
//            make.width.equalTo(80)
//            make.height.equalTo(30)
//        }
//
//        contentView.addSubview(afterSaleStatueLabel)
//        afterSaleStatueLabel.snp.makeConstraints { make in
//            make.top.equalTo(iconView)
//            make.height.equalTo(20)
//            make.right.equalTo(-kMargin)
//        }
//
//        contentView.addSubview(priceLabel)
//        priceLabel.snp.makeConstraints { (make) in
//            make.bottom.equalTo(numberLabel.snp.top).offset(-4)
//            make.right.equalTo(numberLabel)
//        }
//
//        //发货状态
//        contentView.addSubview(statueLabel)
//        statueLabel.snp.makeConstraints { (make) in
//            make.top.equalTo(iconView)
//            make.height.equalTo(20)
//            make.right.equalTo(-kMargin)
//        }
//        
//        numberLabel.snp.makeConstraints { (make) in
//            make.top.equalTo(statueLabel.snp.bottom).offset(4)
//            make.right.equalTo(-kMargin)
//        }
//
//        contentView.addSubview(lifeSpuLbl)
//        lifeSpuLbl.snp.makeConstraints { (make) in
//            make.top.equalTo(titleLabel.snp.bottom).offset(4)
//            make.left.equalTo(titleLabel)
//        }
//
//        contentView.addSubview(preSellTimeView)
//    }
//
//    func tagPrice(_ price: Double) -> NSMutableAttributedString? {
//
//        let text = String(format: "¥ %0.2f", price)
//        let attr = NSMutableAttributedString(string: text)
//        attr.addAttribute(NSAttributedString.Key.strikethroughStyle, value: NSNumber.init(value: 1), range: NSRange(location: 0, length: text.count))
//        return attr
//    }
//    // MARK: - lazy properties
//
//    lazy var tagNameLbl: UILabel = {
//        let tagLbl = UILabel()
//        tagLbl.font = .xRegular(14)
//        tagLbl.textColor = UIColor.black
//        tagLbl.isHidden = true
//        return tagLbl
//    }()
//
//    lazy var lineView: UIView = {
//        let view = UIView()
//        view.backgroundColor = .xF0F0F0
//        view.isHidden = true
//        return view
//    }()
//
//    lazy var iconView = ImageShadowBaseView().then { shadowBaseView in
//        shadowBaseView.style = ImageShadowBaseViewStyle.high.shadowLayerType
//    }
//
//    lazy var titleLabel: UILabel = {
//        let view = UILabel()
//        view.font = .sBold14
//        view.textColor = .xBlack(0.9)
//        view.numberOfLines  = 2
//
//        return view
//    }()
//
//    lazy var underlinePriceL: UILabel = {
//        let label = UILabel.label(.sBold12, textColor: UIColor.adapterColor("#CCCCCC"), text: "")
//        label.isHidden = true
//        return label
//    }()
//
//    lazy var authorLabel: UILabel = {
//        let view = UILabel()
//        view.font = .sRegular12
//        view.textColor = .x7A7A7A
//        view.numberOfLines  = 1
//
//        return view
//    }()
//
//    lazy var publisherLabel: UILabel = {
//        let view = UILabel()
//        view.font = .sRegular12
//        view.textColor = .x7A7A7A
//        view.numberOfLines  = 1
//
//        return view
//    }()
//
//    lazy var priceLabel: UILabel = {
//        let view = UILabel()
//        view.font = .sBold14
//        view.textColor = UIColor.black
//        view.numberOfLines  = 1
//
//        return view
//    }()
//
//    lazy var numberLabel: UILabel = {
//        let view = UILabel()
//        view.font = .xRegular(14)
//        view.textColor = .x7A7A7A
//        view.textAlignment = .right
//
//        return view
//    }()
//
//    lazy var statueLabel: UILabel = {
//        let view = UILabel()
//        view.font = .xMedium(12)
//        view.textColor = UIColor.x7A7A7A
//        view.numberOfLines  = 1
//        view.textAlignment = .right
//        view.isHidden = false
//        view.text = "已发货"
//        return view
//    }()
//
//    // 1售后中 2已退款 状态显示
//    lazy var afterSaleStatueLabel: UILabel = {
//        let view = UILabel()
//        view.font = .xMedium(12)
//        view.textColor = .x7A7A7A
//        view.numberOfLines  = 1
//        view.textAlignment = .right
//        view.isHidden = true
//        return view
//    }()
//    
//    /// 申请售后按钮
//    lazy var afterSaleStatueButton: UIButton = {
//        let view = UIButton()
//        view.titleLabel?.font = .xRegular(14)
//        view.setTitleColor(.black, for: .normal)
//        view.cornerRadius = 4
//        view.borderWidth = kMyOrderBtnLineW
//        view.borderColor = UIColor.adapterColor("#CCCCCC")
//        view.addTarget(self, action: #selector(afterSaleBtnClick(_:)), for: .touchUpInside)
//        view.tag = MyOrderActionType.applyAfterSales.rawValue
//        view.setTitle("申请售后", for: .normal)
//        view.isHidden = true
//        return view
//    }()
//
//    lazy var lifeSpuLbl: PaddingLabel = {
//        let lable = PaddingLabel()
//        lable.textColor = .x7A7A7A
//        lable.font = .sRegular12
//        lable.backgroundColor = .xF0F0F0
//        lable.textInsets = UIEdgeInsets(top: 2, left: 8, bottom: 2, right: 8)
//        lable.isHidden = true
//        return lable
//    }()
//
//    //预售标识
//    lazy var advanceBuyLabel = UILabel.advanceBuyLabel()
//
//    lazy var preSellTimeView: UIView = UIView().then { view in
//        view.cornerRadius = 4.0
//        view.backgroundColor = UIColor.adapterColor("#FBF6EF")
//        view.borderColor = UIColor.adapterColor("#D7A462")
//        view.borderWidth = 0.5
//        let imageView = UIImageView.init(image: R.image.ic_orderdetail_presell_time())
//        view.addSubviews([imageView, self.preSellTimeLabel])
//        imageView.snp.makeConstraints { make in
//            make.width.height.equalTo(kMargin)
//            make.left.equalTo(8)
//            make.centerY.equalToSuperview()
//        }
//        self.preSellTimeLabel.snp.makeConstraints { make in
//            make.left.equalTo(imageView.snp.right).offset(4)
//            make.centerY.equalTo(imageView).offset(0.5)
//        }
//    }
//
//    lazy var preSellTimeLabel: UILabel = UILabel.label(.xRegular(12), textColor: .xD7A462, text: "")
//
//}
