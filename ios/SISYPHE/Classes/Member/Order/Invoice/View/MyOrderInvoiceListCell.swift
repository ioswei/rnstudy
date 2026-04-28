//
//  MyOrderInvoiceListCell.swift
//  SISYPHE
//
//  Created by AWL on 2022/1/19.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.DisposeBag
import RxCocoa
import let SiSYPHEBase.kMargin
import SnapKit
import SwifterSwift
import Then
import UIKit

class MyOrderInvoiceListCell: UITableViewCell {
    let kTopBottomMargin = 12

    var type = QInvoiceType.person {
        didSet {
            actionButton.snp.removeConstraints()
            buyerTelLabel.snp.removeConstraints()
            userEmailLabel.snp.removeConstraints()

            if type == .person {
                dutyParagraphLabel.isHidden = type == .person ? true : false
                rightDutyParagraphLabel.isHidden = type == .person ? true : false
                buyerBankLabel.isHidden = type == .person ? true : false
                buyerAccountLabel.isHidden = type == .person ? true : false
                buyerAddressLabel.isHidden = type == .person ? true : false
                buyerTelLabel.isHidden = type == .person ? true : false
                rightBuyerBankLabel.isHidden = type == .person ? true : false
                rightBuyerAccountLabel.isHidden = type == .person ? true : false
                rightBuyerAddressLabel.isHidden = type == .person ? true : false
                rightBuyerTelLabel.isHidden = type == .person ? true : false
                contentLabel.snp.remakeConstraints { make in
                    make.top.equalTo(titleTypeLabel.snp.bottom).offset(kTopBottomMargin)
                    make.left.equalTo(titleNameLabel)
                }
                rightTitleNameLabel.snp.remakeConstraints { make in
                    make.left.equalTo(76)
                    make.centerY.equalTo(titleNameLabel)
                }
            } else {
                dutyParagraphLabel.isHidden = false
                rightDutyParagraphLabel.isHidden = false
                contentLabel.snp.remakeConstraints { make in
                    make.top.equalTo(dutyParagraphLabel.snp.bottom).offset(kTopBottomMargin)
                    make.left.equalTo(titleNameLabel)
                }
                rightTitleNameLabel.snp.remakeConstraints { make in
                    make.left.equalTo(100)
                    make.centerY.equalTo(titleNameLabel)
                }
            }

            if model.appInvoiceStatusEnum !=  .processed ||  model.invoiceStatus == .red {
                // 未开票完成，隐藏查看发票按钮
                lineView.isHidden = true
                actionButton.isHidden = true
                if type == .person {
                    userEmailLabel.snp.remakeConstraints { make in
                        make.top.equalTo(amountLabel.snp.bottom).offset(kTopBottomMargin)
                        make.left.equalTo(titleNameLabel)
                        make.bottom.equalTo(-kTopBottomMargin)
                    }
                } else {
                    userEmailLabel.snp.remakeConstraints { make in
                        make.top.equalTo(amountLabel.snp.bottom).offset(kTopBottomMargin)
                        make.left.equalTo(titleNameLabel)
                    }
                    buyerTelLabel.snp.remakeConstraints { make in
                        make.top.equalTo(rightBuyerAddressLabel.snp.bottom).offset(kTopBottomMargin)
                        make.left.equalTo(titleNameLabel)
                        make.bottom.equalTo(-kTopBottomMargin)
                    }
                }
            } else {
                lineView.isHidden = false
                actionButton.isHidden = false
                userEmailLabel.snp.remakeConstraints { make in
                    make.top.equalTo(amountLabel.snp.bottom).offset(kTopBottomMargin)
                    make.left.equalTo(titleNameLabel)
                }
                if type == .person {
                    lineView.snp.remakeConstraints { make in
                        make.top.equalTo(userEmailLabel.snp.bottom).offset(11)
                        make.left.equalTo(titleNameLabel)
                        make.right.equalTo(-kMargin)
                        make.height.equalTo(0.5)
                    }
                    actionButton.snp.remakeConstraints { make in
                        make.top.equalTo(lineView.snp.bottom).offset(kTopBottomMargin)
                        make.right.equalTo(-12)
                        make.width.equalTo(72)
                        make.height.equalTo(28)
                        make.bottom.equalTo(-kTopBottomMargin)
                    }
                } else {
                    buyerTelLabel.snp.remakeConstraints { make in
                        make.top.equalTo(rightBuyerAddressLabel.snp.bottom).offset(kTopBottomMargin)
                        make.left.equalTo(titleNameLabel)
                    }
                    lineView.snp.remakeConstraints { make in
                        make.top.equalTo(buyerTelLabel.snp.bottom).offset(11)
                        make.left.equalTo(titleNameLabel)
                        make.right.equalTo(-kMargin)
                        make.height.equalTo(0.5)
                    }
                    actionButton.snp.remakeConstraints { make in
                        make.top.equalTo(lineView.snp.bottom).offset(kTopBottomMargin)
                        make.right.equalTo(-12)
                        make.width.equalTo(72)
                        make.height.equalTo(28)
                        make.bottom.equalTo(-kTopBottomMargin)
                    }
                }
            }
        }
    }

    var model = InvoiceDetailModel() {
        didSet {
            switch model.appInvoiceStatusEnum {
            case .not: // 补开发票
                self.statueLabel.text = "未开票"
            case .apply: // 待开发票
                statueLabel.text = "已申请开票"
            case .processing: // 发票中
                statueLabel.text = "开票中"
            case .processed: // 已开发票
                statueLabel.text = "已开票"
            default:
                break
            }

            topTitleLabel.text = model.appInvoiceType.name
            
            // 红冲发票处理
            if model.invoiceStatus == .red {
                statueLabel.text = "未开票"
            }

            lineView.isHidden = model.hasCancelInvoice
            actionButton.isHidden = model.hasCancelInvoice

            // 设置样式
            self.type = model.buyerProperty

            rightTitleNameLabel.text = model.buyerName.isEmpty ? "-" : model.buyerName
            rightTitleTypeLabel.text = type == .person ? "个人" : "企业"
            rightContentLabel.text = "商品明细"
            if model.includeTaxAmount == 0.00 {
                //这里可能存在无数据的情况，产品要求无数据或者nuLl显示"-
                rightAmountLabel.text = "-"
            } else {
                rightAmountLabel.text = "¥\(model.includeTaxAmount)"
            }
            rightUserEmailLabel.text = model.buyerRecipientMail.isEmpty ? "-" : model.buyerRecipientMail
            rightDutyParagraphLabel.text = model.buyerTaxpayerId.isEmpty ? "-" : model.buyerTaxpayerId
            rightBuyerBankLabel.text = model.buyerBank.isEmpty ? "-" : model.buyerBank
            rightBuyerAccountLabel.text = model.buyerAccount.isEmpty ? "-" : model.buyerAccount
            rightBuyerAddressLabel.text = model.buyerAddress.isEmpty ? "-" : model.buyerAddress
            rightBuyerTelLabel.text = model.buyerTel.isEmpty ? "-" : model.buyerTel
        }
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        backgroundColor = UIColor.clear
        selectionStyle = .none
        viewLayout()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    var disposeBag = DisposeBag()

    var invoiceClosure: ((MyOrderInvoiceListCell) -> Swift.Void)?

    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }

    override func prepareForReuse() {
        super.prepareForReuse()
        disposeBag = DisposeBag()
    }

    func viewLayout() {
        contentView.addSubview(userContentView)
        userContentView.addSubviews([topTitleLabel, statueLabel, titleNameLabel, rightTitleNameLabel, titleTypeLabel, rightTitleTypeLabel, dutyParagraphLabel, rightDutyParagraphLabel, contentLabel, rightContentLabel, amountLabel, rightAmountLabel, userEmailLabel, rightUserEmailLabel, buyerBankLabel, rightBuyerBankLabel, buyerAccountLabel, rightBuyerAccountLabel, buyerAddressLabel, rightBuyerAddressLabel, buyerTelLabel, rightBuyerTelLabel, lineView, actionButton])
        userContentView.snp.makeConstraints { make in
            make.left.top.equalTo(8)
            make.right.equalTo(-8)
            make.bottom.equalToSuperview()
        }

        topTitleLabel.snp.makeConstraints { make in
            make.top.equalTo(12)
            make.left.equalTo(12)
        }

        statueLabel.snp.makeConstraints { make in
            make.right.equalTo(-12)
            make.centerY.equalTo(topTitleLabel)
        }

        titleNameLabel.snp.makeConstraints { make in
            make.left.equalTo(12)
            make.top.equalTo(topTitleLabel.snp.bottom).offset(kTopBottomMargin)
        }

        rightTitleNameLabel.snp.makeConstraints { make in
            make.left.equalTo(100)
            make.centerY.equalTo(titleNameLabel)
        }

        titleTypeLabel.snp.makeConstraints { make in
            make.top.equalTo(titleNameLabel.snp.bottom).offset(kTopBottomMargin)
            make.left.equalTo(titleNameLabel)
        }

        rightTitleTypeLabel.snp.makeConstraints { make in
            make.left.equalTo(rightTitleNameLabel)
            make.centerY.equalTo(titleTypeLabel)
        }

        dutyParagraphLabel.snp.makeConstraints { make in
            make.top.equalTo(titleTypeLabel.snp.bottom).offset(kTopBottomMargin)
            make.left.equalTo(titleNameLabel)
        }

        rightDutyParagraphLabel.snp.makeConstraints { make in
            make.left.equalTo(rightTitleNameLabel)
            make.centerY.equalTo(dutyParagraphLabel)
        }

        contentLabel.snp.makeConstraints { make in
            make.top.equalTo(dutyParagraphLabel.snp.bottom).offset(kTopBottomMargin)
            make.left.equalTo(titleNameLabel)
        }

        rightContentLabel.snp.makeConstraints { make in
            make.left.equalTo(rightTitleNameLabel)
            make.centerY.equalTo(contentLabel)
        }

        amountLabel.snp.makeConstraints { make in
            make.top.equalTo(contentLabel.snp.bottom).offset(kTopBottomMargin)
            make.left.equalTo(titleNameLabel)
        }

        rightAmountLabel.snp.makeConstraints { make in
            make.left.equalTo(rightTitleNameLabel)
            make.centerY.equalTo(amountLabel)
        }

        userEmailLabel.snp.makeConstraints { make in
            make.top.equalTo(amountLabel.snp.bottom).offset(kTopBottomMargin)
            make.left.equalTo(titleNameLabel)
        }

        rightUserEmailLabel.snp.makeConstraints { make in
            make.left.equalTo(rightTitleNameLabel)
            make.centerY.equalTo(userEmailLabel)
        }

        buyerBankLabel.snp.makeConstraints { make in
            make.top.equalTo(userEmailLabel.snp.bottom).offset(kTopBottomMargin)
            make.left.equalTo(titleNameLabel)
        }

        rightBuyerBankLabel.snp.makeConstraints { make in
            make.left.equalTo(rightTitleNameLabel)
            make.centerY.equalTo(buyerBankLabel)
        }

        buyerAccountLabel.snp.makeConstraints { make in
            make.top.equalTo(buyerBankLabel.snp.bottom).offset(kTopBottomMargin)
            make.left.equalTo(titleNameLabel)
        }

        rightBuyerAccountLabel.snp.makeConstraints { make in
            make.left.equalTo(rightTitleNameLabel)
            make.centerY.equalTo(buyerAccountLabel)
        }

        buyerAddressLabel.snp.makeConstraints { make in
            make.top.equalTo(buyerAccountLabel.snp.bottom).offset(kTopBottomMargin)
            make.left.equalTo(titleNameLabel)
        }

        rightBuyerAddressLabel.snp.makeConstraints { make in
            make.left.equalTo(rightTitleNameLabel)
            make.right.equalTo(-8)
            make.top.equalTo(buyerAddressLabel)
        }

        buyerTelLabel.snp.makeConstraints { make in
            make.top.equalTo(rightBuyerAddressLabel.snp.bottom).offset(kTopBottomMargin)
            make.left.equalTo(titleNameLabel)
        }

        rightBuyerTelLabel.snp.makeConstraints { make in
            make.left.equalTo(rightTitleNameLabel)
            make.centerY.equalTo(buyerTelLabel)
        }

//        lineView.snp.makeConstraints { make in
//            make.top.equalTo(userEmailLabel.snp.bottom).offset(11)
//            make.left.equalTo(titleNameLabel)
//            make.right.equalTo(-kMargin)
//            make.height.equalTo(0.5)
//        }
//
//        actionButton.snp.makeConstraints { make in
//            make.top.equalTo(lineView.snp.bottom).offset(kTopBottomMargin)
//            make.right.equalTo(-12)
//            make.width.equalTo(72)
//            make.height.equalTo(28)
//            make.bottom.equalTo(-kTopBottomMargin)
//        }
    }

    @objc func lookAction() {
        self.invoiceClosure?(self)
    }

    lazy var userContentView = UIView().then { view in
        view.backgroundColor = UIColor.white
        view.si.viewRadius(8.0)
    }

    let topTitleLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = UIColor.black
        label.text = "增值税普通电子发票"
    }

    /// 已开票
    let statueLabel = UILabel().then { label in
        label.font = .xMedium(12)
        label.textColor = .x999999
        label.text = "已开票"
    }

    /// 发票抬头
    let titleNameLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .x999999
        label.text = "发票抬头"
    }

    let rightTitleNameLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .black
    }

    /// 抬头类型
    let titleTypeLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .x999999
        label.text = "抬头类型"
    }

    let rightTitleTypeLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .black
    }

    /// 纳税人识别号
    let dutyParagraphLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .x999999
        label.text = "纳税人识别号"
    }

    let rightDutyParagraphLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .black
    }

    /// 发票内容
    let contentLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .x999999
        label.text = "发票内容"
    }

    let rightContentLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .black
    }

    /// 发票金额
    let amountLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .x999999
        label.text = "发票金额"
    }

    let rightAmountLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .black
    }

    /// 电子邮箱
    let userEmailLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .x999999
        label.text = "电子邮箱"
    }

    let rightUserEmailLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .black
    }

    /// 开户银行
    let buyerBankLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .x999999
        label.text = "开户银行"
    }

    let rightBuyerBankLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .black
    }

    /// 开户银行
    let buyerAccountLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .x999999
        label.text = "开户银行"
    }

    let rightBuyerAccountLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .black
    }

    /// 企业地址
    let buyerAddressLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .x999999
        label.text = "企业地址"
    }

    let rightBuyerAddressLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .black
        label.numberOfLines = 0
        label.setContentCompressionResistancePriority(.defaultLow, for: .vertical)
    }

    /// 企业地址
    let buyerTelLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .x999999
        label.text = "企业电话"
    }

    let rightBuyerTelLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .black
    }

    let lineView = UIView().then { view in
        view.backgroundColor = .xF0F0F0
    }

    /// 查看发票
    lazy var actionButton = UIButton().then { button in
        button.cornerRadius = 4
        button.borderColor = .x046626
        button.borderWidth = 0.5
        button.titleLabel?.font = .xRegular(14)
        button.setTitleColor(.x046626, for: .normal)
        button.setTitle("查看发票", for: .normal)
        button.addTarget(self, action: #selector(lookAction), for: .touchUpInside)
    }
}
