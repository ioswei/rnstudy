//
//  OfflineOrderTicketCell.swift
//  SISYPHE
//
//  Created by Link on 2023/2/27.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import protocol RxSwift.ReactiveCompatible
import typealias SiSYPHEBase.FunctionParam
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.kMargin
import UIKit

class OfflineOrderTicketCell: UITableViewCell {
    var model: OfflineOrderModel = OfflineOrderModel() {
        didSet {
            itemButton.isHidden = false

            switch model.appInvoiceStatus {
            case .not: // 补开发票
                itemButton.setTitle("申请开票", for: .normal)
                itemButton.tag = MyOrderActionType.addTicket.rawValue
                itemButton.isHidden = false
                statueLabel.text = "未申请开票"

            case .apply: // 待开发票
                itemButton.setTitle("修改发票", for: .normal)
                itemButton.tag = MyOrderActionType.modifyTicket.rawValue
                itemButton.isHidden = false
                statueLabel.text = "已申请开票"

            case .processing: // 发票中
                itemButton.isHidden = true
                statueLabel.text = "开票中"
                itemButton.isHidden = false
                itemButton.tag = MyOrderActionType.detailTicket.rawValue
                itemButton.setTitle("发票详情", for: .normal)
            case .processed: // 已开发票
                itemButton.isHidden = true
                statueLabel.text = "已开票"
                itemButton.isHidden = false
                itemButton.tag = MyOrderActionType.detailTicket.rawValue
                itemButton.setTitle("发票详情", for: .normal)
            case .no_opne: // 不可开票
                itemButton.isHidden = true
                statueLabel.text = "不可开票"

            case .cancel: // 取消开票
                itemButton.isHidden = true
                statueLabel.text = "取消开票"
            case .zero:
                itemButton.isHidden = true
                statueLabel.text = "可开票金额为0或使用储值卡支付，均不可开具发票"
            }

//            //红冲发票处理
//            if invoiceModel.invoiceStatus == .red {
//                itemButton.setTitle("申请开票", for: .normal)
//                itemButton.tag =  MyOrderActionType.addTicket.rawValue
//                itemButton.isHidden = false
//                statueLabel.text =  "未申请开票"
//            }
            switch model.orderStatus {
                case .TRADE_CANCELED,.REFUNDING:
                    itemButton.isHidden = true
                    statueLabel.text = "取消开票"
                default:
                    break
            }
//            //当应收金额 = 售后成功退款金额
//            if model.orderMainInfoDTO.afterSaleRefundAmount == model.orderMainInfoDTO.tradeAmount {
//                itemButton.isHidden = true
//            }
        }
    }

    lazy var titleLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(14)
        view.textColor = UIColor.black
        view.text = "发票状态"
        view.setContentCompressionResistancePriority(.defaultHigh, for: .horizontal)
        return view
    }()

    lazy var statueLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(14)
        view.textColor = .x7A7A7A
        view.numberOfLines = 0
        view.setContentCompressionResistancePriority(.defaultLow, for: .horizontal)
        view.setContentCompressionResistancePriority(.defaultLow, for: .vertical)
        return view
    }()

    lazy var itemButton: UIButton = {
        let view = UIButton()
        view.setTitleColor(UIColor.black, for: .normal)
        view.titleLabel?.font = .xRegular(14)
        view.cornerRadius = 4.fit
        view.borderColor = UIColor.adapterColor("#C1C1C1")
        view.borderWidth = kMyOrderBtnLineW
        view.setTitle("修改发票", for: .normal)

        return view
    }()

    var tapHandler: FunctionParam?

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)

        selectionStyle = .none
        contentView.addSubview(titleLabel)
        contentView.addSubview(statueLabel)
        contentView.addSubview(itemButton)

        titleLabel.snp.remakeConstraints { make in
            make.left.equalTo(kMargin)
            make.top.equalTo(kMargin)
        }
        statueLabel.snp.makeConstraints { make in
            make.top.equalTo(kMargin)
            make.left.equalTo(titleLabel.snp.right).offset(kMargin)
            make.right.equalTo(-kMargin)
            make.bottom.equalTo(-kMargin)
        }

        itemButton.snp.makeConstraints { maker in
            maker.trailing.equalToSuperview().offset(-kMargin)
            maker.size.equalTo(CGSize(width: 80, height: 30))
            maker.centerY.equalToSuperview()
        }

        itemButton.rx.tap.subscribe(onNext: { _ in
            if self.tapHandler != nil {
                var model = MyActionModel()
                model.orderActionType = MyOrderActionType(rawValue: self.itemButton.tag)!
                model.orderNo = self.model.orderCode // self.model.orderInvoiceDetailV2DTO.orderCode ?? ""
                model.createTime = self.model.createTime
                self.tapHandler!(model)
            }
        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: rx.disposeBag)
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
