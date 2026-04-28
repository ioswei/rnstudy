//
//  QOrderToolCell.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/19.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//


import class RxSwift.Observable
import protocol RxSwift.ReactiveCompatible
import typealias SiSYPHEBase.FunctionParam
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.kMargin
import UIKit

let kMyOrderBtnLineW: CGFloat = 0.5

class MyOrderToolCell: UITableViewCell {
    var tapHandler: FunctionParam?
    var model: OrderListModel = OrderListModel() {
        didSet {
            self.state(model)
        }

    }
    var timeObs: Observable<Int>?

    func state(_ order: OrderListModel) {
        self.rightItemButton.isHidden = false
        self.rightItemButton.backgroundColor = UIColor.clear
        switch order.orderMainInfoDTO.sysOrderStatus {
        case .unpay://待付款
            self.middleItemButton.isHidden = true
            self.leftItemButton.isHidden = true

            self.rightItemButton.setTitleColor(UIColor.white, for: .normal)
            self.rightItemButton.borderColor = .x046626
            self.rightItemButton.backgroundColor = .x046626

            self.rightItemButton.tag = MyOrderActionType.pay.rawValue
            self.rightItemButton.setTitle("立即支付", for: .normal)

        case .unrecive://待收货

            self.leftItemButton.isHidden = true

            self.rightItemButton.setTitle("确认收货", for: .normal)
            self.rightItemButton.setTitleColor(UIColor.white, for: .normal)
            self.rightItemButton.borderColor = .x046626
            self.rightItemButton.backgroundColor = .x046626
            self.rightItemButton.tag = MyOrderActionType.comfirm.rawValue

            if order.orderMainInfoDTO.userCanExtendReceiptTime == 1 {//用户能否延长收货时间 0不能 1能
                self.middleItemButton.setTitle("延长收货", for: .normal)
                self.middleItemButton.tag = MyOrderActionType.addTime.rawValue
                self.middleItemButton.isHidden = false
            } else {
                self.middleItemButton.isHidden = true
            }

        case .success://已完成

            self.rightItemButton.setTitle("删除订单", for: .normal)
            self.rightItemButton.setTitleColor(.black, for: .normal)
            self.rightItemButton.borderColor = .xCCCCCC
            self.rightItemButton.tag = MyOrderActionType.delete.rawValue
            self.leftItemButton.isHidden = true
            self.middleItemButton.isHidden = true

        case .partSend, .unsend://部分发货 //待发货

            self.rightItemButton.setTitleColor(.black, for: .normal)
            self.rightItemButton.borderColor = .xCCCCCC
            self.middleItemButton.isHidden = true
            self.leftItemButton.isHidden = true
            self.rightItemButton.setTitle("查看详情", for: .normal)
            self.rightItemButton.tag =  MyOrderActionType.look.rawValue

        case .cancel://已取消
            self.rightItemButton.setTitleColor(.black, for: .normal)
            self.rightItemButton.borderColor = .xCCCCCC
            self.rightItemButton.setTitle("删除订单", for: .normal)
            self.rightItemButton.tag =  MyOrderActionType.delete.rawValue
            self.middleItemButton.isHidden = true
            self.leftItemButton.isHidden = true

        case .refund://退款中
            self.rightItemButton.setTitleColor(.black, for: .normal)
            self.rightItemButton.borderColor = .xCCCCCC
            self.rightItemButton.setTitle("查看详情", for: .normal)
            self.rightItemButton.tag =  MyOrderActionType.look.rawValue
            self.middleItemButton.isHidden = true
            self.leftItemButton.isHidden = true
        default:
            break
        }
    }

//    ///我的订单
//    static func state(_ status: QOrderReposeState) -> String {
//
//        switch status {
//        case .unpay://待付款
//            return "待付款"
//        case .unsend:////待发货
//            return "待发货"
//
//        case .partSend:/// 已部分发货
//            return "部分发货"
//
//        case .unrecive:///待收货
//            return "待收货"
//
//        case .success:///交易成功
//            return "已完成"
//
//        case .cancel:///已取消(分两种情况，一种是付款以后，一种是未付款)
//            return "已取消"
//
//        case .refund:///退款
//            return "退款中"
//        default:
//            return ""
//        }
//    }

//    ///我的订单->售后状态
//    static func afterState(_ status: QAfterSalesState) -> String {
//
//        switch status {
//
//            case .unknown:
//                return "未知"
//
//            case .pendingReviewRefund:
//                return "待退款审核"
//            case .pendingReviewReturn:
//                return "待退货审核"
//            case .courierReturn:
//                return "待退货寄回"
//            case .confirmReturn, .unreciveWarehouse:
//                return "待退货确认"
//            case .refunding:
//                return "退款中"
//
//            case .sucess://售后成功
//                return "售后完成"
//
//            case .failed://售后失败
//                return "售后失败"
//
//            case .cancel://售后取消
//                return "售后取消"
//            
//            
//            default:
//            return "等待输入"
//        }
//
//    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)

        viewLayout()
        bindVModel()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    // MARK: - action

    func bindVModel() {
        rightItemButton.rx.tap.subscribe(onNext: { (_) in
            if self.tapHandler != nil {
                var model = MyActionModel()
                model.orderActionType = (MyOrderActionType(rawValue: self.rightItemButton.tag))!
                model.orderNo = self.model.orderMainInfoDTO.orderCode
                model.createTime = self.model.orderMainInfoDTO.createTime ?? ""
                self.tapHandler!(model)
            }
        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: rx.disposeBag)
        middleItemButton.rx.tap.subscribe(onNext: { (_) in
            if self.tapHandler != nil {

                var model = MyActionModel()
                model.orderActionType = (MyOrderActionType(rawValue: self.middleItemButton.tag))!
                model.orderNo = self.model.orderMainInfoDTO.orderCode
                model.createTime = self.model.orderMainInfoDTO.createTime ?? ""
                self.tapHandler!(model)

            }
        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: rx.disposeBag)
        leftItemButton.rx.tap.subscribe(onNext: { (_) in
            if self.tapHandler != nil {

                var model = MyActionModel()
                model.orderActionType = (MyOrderActionType(rawValue: self.leftItemButton.tag))!
                model.orderNo = self.model.orderMainInfoDTO.orderCode
                model.createTime = self.model.orderMainInfoDTO.createTime ?? ""
                self.tapHandler!(model)

            }
        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: rx.disposeBag)
    }

    // MARK: - viewLayout
    func viewLayout() {
        contentView.addSubview(lineView)
        lineView.snp.makeConstraints { (make) in
            make.top.equalTo(0)
            make.right.equalTo(-kMargin)
            make.left.equalTo(kMargin)
            make.height.equalTo(1)
        }

        contentView.addSubview(rightItemButton)
        rightItemButton.snp.makeConstraints { (make) in
            make.top.equalTo(12)
            make.bottom.equalTo(-12)
            make.right.equalTo(-16)
            make.width.equalTo(80)
            make.height.equalTo(30)

        }

        contentView.addSubview(middleItemButton)
        middleItemButton.snp.makeConstraints { (make) in
            make.centerY.width.height.equalTo(rightItemButton)
            make.right.equalTo(rightItemButton.snp.left).offset(-16)
        }

        contentView.addSubview(leftItemButton)
        leftItemButton.snp.makeConstraints { (make) in
            make.centerY.width.height.equalTo(middleItemButton)
            make.right.equalTo(middleItemButton.snp.left).offset(-16)
        }
    }

    // MARK: - lazy properties
    lazy var lineView: UIView = {
        let view = UIView()
        view.backgroundColor = UIColor.adapterColor("#F0F0F0").withAlphaComponent(0.4)

        return view
    }()

    lazy var rightItemButton: UIButton = {
        let view = UIButton()
        view.setTitleColor(.x7A7A7A, for: .normal)
        view.titleLabel?.font = .xRegular(14)
        view.cornerRadius = 4
        view.borderColor = .xBFBFBF
        view.borderWidth = kMyOrderBtnLineW

        return view
    }()

    lazy var middleItemButton: UIButton = {
        let view = UIButton()
        view.setTitleColor(.black, for: .normal)
        view.titleLabel?.font = .xRegular(14)
        view.cornerRadius = 4
        view.borderColor = .xCCCCCC
        view.borderWidth = kMyOrderBtnLineW

        return view
    }()

    lazy var leftItemButton: UIButton = {
        let view = UIButton()
        view.setTitleColor(.black, for: .normal)
        view.titleLabel?.font = .xRegular(14)
        view.cornerRadius = 4
        view.borderColor = .xCCCCCC
        view.borderWidth = kMyOrderBtnLineW

        return view
    }()
}
