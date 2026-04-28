//
//  IntegralOrderTicketCell.swift
//  SISYPHE
//
//  Created by blank on 2024/7/29.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//
import class RxSwift.MainScheduler
import protocol RxSwift.ReactiveCompatible
import typealias RxSwift.RxTimeInterval
import typealias SiSYPHEBase.Function
import typealias SiSYPHEBase.FunctionParam
import SiSYPHEUIKit

import UIKit

class IntegralOrderTicketCell: UITableViewCell {
    var model: MyOrderModel = MyOrderModel() {
        didSet {
            itemButton.isHidden = false
            if model.invoiceCompatibleHandleResultDTO.isOldOrder == true { /* 老订单 */
                if model.invoiceCompatibleHandleResultDTO.isMakeInvoice == true { /* 老订单已开票 */
                    statueLabel.text = "已开票"
                    itemButton.isHidden = true
                } else {
                    statueLabel.text = "未申请开票"
                    itemButton.setTitle("申请开票", for: .normal)
                    itemButton.tag = MyOrderActionType.oldAddTicket.rawValue
                }
            } else { /* 新订单 */
                let invoiceModel = model.orderInvoiceDetailV2DTO
                switch invoiceModel.appInvoiceStatusEnum {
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

                case .zero: // 取消开票
                    itemButton.isHidden = true
                    statueLabel.text = "可开票金额为0，不可开具发票"
                }
                // 红冲发票处理
                if invoiceModel.invoiceStatus == .red {
                    itemButton.setTitle("申请开票", for: .normal)
                    itemButton.tag = MyOrderActionType.addTicket.rawValue
                    itemButton.isHidden = false
                    statueLabel.text = "未申请开票"
                }
            }

            switch model.orderMainInfoDTO.orderStatus {
            case .cancel:
                itemButton.isHidden = true
                if model.orderMainInfoDTO.orderStatus == .cancel {
                    statueLabel.text = "取消开票"
                }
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
        view.font = .font_body_02_400()
        view.textColor = .color_text_icon_black_1
        view.text = "发票状态"
        return view
    }()

    lazy var statueLabel: UILabel = {
        let view = UILabel()
        view.font = .font_body_02_400()
        view.textColor = .color_text_icon_black_4
        return view
    }()

    lazy var itemButton: UIButton = {
        let view = UIButton()
        view.setTitleColor(.color_text_icon_black_1, for: .normal)
        view.titleLabel?.font = .font_body_02_400()
        view.cornerRadius = 4.sfit
        view.borderColor = .color_line_gray_1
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
            make.left.equalTo(SpacingMacro.spacing_m)
            make.top.equalTo(SpacingMacro.spacing_s)
            make.height.equalTo(30.sfit)
            make.bottom.equalTo(-SpacingMacro.spacing_s)
        }
        statueLabel.snp.makeConstraints { make in
            make.left.equalTo(titleLabel.snp.right).offset(SpacingMacro.spacing_xs)
            make.centerY.equalTo(titleLabel)
        }

        self.itemButton.snp.makeConstraints { maker in
            maker.trailing.equalToSuperview().offset(-SpacingMacro.spacing_m)
            maker.size.equalTo(CGSize(width: 80.sfit, height: 30.sfit))
            maker.centerY.equalToSuperview()
        }

        itemButton.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { _ in
            if self.tapHandler != nil {
                var model = MyActionModel()
                model.orderActionType = MyOrderActionType(rawValue: self.itemButton.tag)!
                model.orderNo = self.model.orderInvoiceDetailV2DTO.orderCode ?? ""
                model.createTime = self.model.orderMainInfoDTO.createTime
                self.tapHandler!(model)
            }
        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: rx.disposeBag)
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
