//
//  ConfirmOrderReceiveVouchersView.swift
//  SISYPHE
//
//  Created by sy.best on 2022/8/2.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import enum SiSYPHEBase.VerticalAlignment
import protocol SiSYPHEBase.BaseCellDelegate
import class SiSYPHEBase.SISLabel
import let SiSYPHEBase.QHeightBottom
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen

import UIKit
import SnapKit
import MapKit


class ConfirmOrderReceiveVouchersView: QModalView {
    private var currentOperation: Bool = false
    private var isConfirm: Bool = false
    var refreshActivityBlock: (([ProductCouponActivityModel]) ->Void)?
    var dismissBlock: ((Bool) -> Void)?
    lazy var icon = UIImageView(image: R.image.ic_order_integral()).then { view in
        view.isUserInteractionEnabled = true
    }
    
    lazy var desIcon = UIImageView(image: R.image.goodsDetail_vouchers_des_bg()).then { view in
        view.addSubview(self.desLable)
        view.alpha = 0
        self.desLable.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(10)
        }
    }
    
    lazy var desLable: UILabel = {
        let view = UILabel()
        view.font = .xRegular(10)
        view.textAlignment = .center
        view.textColor = .xD7A462
        view.text = "优惠券、代金券均为一次性使用，不兑现、不找零、不挂失，过期不补"
        view.lineBreakMode = .byTruncatingTail
        return view
    }()
    
    lazy var tableView = UITableView(frame: .zero, style: .plain).then { (tableView) in
        tableView.si.tableViewDefault()
        tableView.accessibilityValue = kActivityVouchersListValue
        tableView.separatorStyle = .none
        tableView.backgroundColor = .xFAFAFA
        tableView.si.viewRadius(4)
//        tableView.emptyMessage = "暂无优惠券可用"
        tableView.empty_verticalOffset = 0
        if #available(iOS 11.0, *) {
            tableView.contentInsetAdjustmentBehavior = .never
        }
        tableView.contentInset = UIEdgeInsets.init(top: 18, left: 0, bottom: 18, right: 0)
        tableView.register(cellWithClass: ConfirmOrderReceiveVouchersViewChildCell.self)
        tableView.si.addDelegate(self)
    }
    
    lazy var confirmButton = UIButton().then { button in
        button.si.backgroundColor(.x046626, for: .normal)
        button.si.backgroundColor(.xCCCCCC, for: .disabled)
        button.cornerRadius = 4
        button.titleLabel?.font = .xMedium(14)
        button.setTitleColor(.white, for: .normal)
        button.setTitle("确 定", for: .normal)
        button.isEnabled = true
        button.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.isConfirm = true
            self.dismiss()
        }).disposed(by: self.rx.disposeBag)
    }
    
    var vouchers: [ProductCouponActivityModel] =  [ProductCouponActivityModel]() {
        didSet {
            self.tableView.si.reloadDataWithStyle(.empty, "暂无优惠券可用")
            if self.vouchers.count <= 0 {
                self.tableView.si.reloadDataWithStyle(.empty, nil)
//                self.tableView.emptyState = (.empty, {})
            }
        }
    }
    private var isShowDes: Bool = false {
        didSet {
            let withDuration = 0.0
            if self.isShowDes {
                self.tableView.snp.remakeConstraints { (maker) in
                    maker.leading.equalToSuperview().offset(16)
                    maker.trailing.equalToSuperview().offset(-16)
                    maker.height.equalTo(328.fit)
                    maker.top.equalTo(84)
                }
                UIView.animate(withDuration: withDuration) {
                    self.desIcon.alpha = 1
                    self.layoutIfNeeded()
                }
            } else {
                self.tableView.snp.remakeConstraints { (maker) in
                    maker.leading.equalToSuperview().offset(16)
                    maker.trailing.equalToSuperview().offset(-16)
                    maker.height.equalTo(328.fit)
                    maker.top.equalTo(54)
                }
                UIView.animate(withDuration: withDuration) {
                    self.desIcon.alpha = 0
                    self.layoutIfNeeded()
                }
            }
        }
    }
    
    override func show() {
        super.show()
        self.isConfirm = false
        self.currentOperation = false
    }
    
    override func dismiss() {
        super.dismiss()
        if !self.currentOperation {
            self.isConfirm = true
        }
        self.dismissBlock?(self.isConfirm)
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .xBlack(0.3)
        self.backViewHeight = QHeightScreen * (492 / 812.0)
    }
    
    override func viewLayout() {
        super.viewLayout()
        self.titleLabel.text = "优惠券"
        let offsetX = (QWidthScreen-51-14-3)/2.0
        self.titleLabel.snp.remakeConstraints { (maker) in
            maker.top.equalTo(16)
            maker.left.equalTo(offsetX)
            maker.width.equalTo(51)
            maker.height.equalTo(20)
        }
        
        self.backView.addSubview(self.icon)
        self.icon.snp.makeConstraints { make in
            make.left.equalTo(self.titleLabel.snp.right).offset(3)
            make.centerY.equalTo(self.titleLabel.snp.centerY)
        }
        
        self.backView.addSubview(self.desIcon)
        self.desIcon.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(40)
        }
        
        self.backView.addSubview(self.tableView)
        self.tableView.snp.makeConstraints { (maker) in
            maker.leading.equalToSuperview().offset(16)
            maker.trailing.equalToSuperview().offset(-16)
            maker.height.equalTo(328.fit)
            maker.top.equalTo(54)
        }
        
        self.backView.addSubview(self.confirmButton)
        self.confirmButton.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.height.equalTo(44)
            make.right.equalTo(-16)
            if QHeightBottom > 0 {
                make.bottom.equalTo(-(QHeightBottom+8))
            } else {
                make.bottom.equalTo(-(QHeightBottom+16))
            }
        }
        self.bind()
    }
    
    func bind() {
        let tap = UITapGestureRecognizer.init(target: self, action: #selector(showDes))
        self.icon.addGestureRecognizer(tap)
    }
    
    @objc func showDes() {
        self.isShowDes = !self.isShowDes
    }
}

extension ConfirmOrderReceiveVouchersView: UITableViewDataSource, UITableViewDelegate {
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return self.vouchers.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: ConfirmOrderReceiveVouchersViewChildCell.self)
        cell.couponActivityModel = self.vouchers[indexPath.row]
        cell.delegate = self
        return cell
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        return UITableView.automaticDimension
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let voucher = self.vouchers[indexPath.row]
        if !voucher.superposition && !voucher.check {
            self.vouchers.forEach { childVoucher in
                if childVoucher.couponInfoCode != voucher.couponInfoCode {
                    childVoucher.check = false
                }
            }
        }
        if let fristIndex = self.vouchers.firstIndex(where: {$0.couponInfoCode == voucher.couponInfoCode}) {
            voucher.check = !voucher.check
            self.vouchers[fristIndex] = voucher
        }
        self.tableView.si.reloadDataWithStyle(.empty, "暂无优惠券可用")
        self.currentOperation = true
        self.refreshActivityBlock?(self.vouchers)
    }
}

extension ConfirmOrderReceiveVouchersView: BaseCellDelegate {
    func actionCell(cell: Any?, model: Any?) {
        if let cell = cell as? ConfirmOrderReceiveVouchersViewChildCell,
            let indexPath = self.tableView.indexPath(for: cell) {
            let couponActivityModel = self.vouchers[indexPath.row]
            couponActivityModel.isExpand = !couponActivityModel.isExpand
            self.tableView.si.reloadDataWithStyle(.empty, "暂无优惠券可用")
        }
    }
}

///领劵活动
class ConfirmOrderReceiveVouchersViewChildCell: BaseCell {
   
    override func viewLayout() {
        self.selectionStyle = .none
        self.backgroundColor = .xFAFAFA
        self.clipsToBounds = true
        self.contentView.addSubview(self.bgView)
        self.contentView.addSubview(self.receiveRuleView)
        self.bgView.addSubviews([self.discountbgView,
                                 self.rightContentView,
                                 self.selectionButton,
                                 self.markView])
        self.bgView.snp.makeConstraints { make in
            make.top.equalTo(0)
            make.left.equalTo(16)
            make.height.equalTo(60.fit)
            make.right.equalTo(-50)
        }
        
        self.receiveRuleView.snp.makeConstraints { maker in
            maker.left.right.equalTo(self.bgView)
            maker.top.equalTo(self.bgView.snp.bottom).offset(-1)
            maker.bottom.equalTo(-12)
        }
        
        self.markView.snp.makeConstraints { make in
            make.right.top.equalToSuperview()
        }
        
        self.discountbgView.snp.makeConstraints { make in
            make.left.top.bottom.equalToSuperview()
            make.width.equalTo(66.fit)
        }
        
        self.rightContentView.snp.makeConstraints { make in
            make.left.equalTo(self.discountbgView.snp.right).offset(12)
            make.right.equalTo(-12)
            make.centerY.equalToSuperview()
        }
        
        self.selectionButton.snp.makeConstraints { make in
            make.centerY.equalToSuperview().offset(12)
            make.left.equalTo(self.bgView.snp.right).offset(18)
            make.width.height.equalTo(18)
        }
    }
    
    var couponActivityModel: ProductCouponActivityModel = ProductCouponActivityModel() {
        didSet {
            self.partLabel.isHidden = true
            self.taggingDateLable.textColor = self.couponActivityModel.showReceiveColor
            self.taggingTitleLable.textColor = self.couponActivityModel.showDisplayColor
            self.discountLable.textColor = self.couponActivityModel.showDiscountColor
            self.bgView.si.loadImagePath(path: self.couponActivityModel.backgroundImage, placeholder: R.image.coupon_pic_small(), true)
            self.receiveRuleView.titleDesLable.text = self.couponActivityModel.visibleDescription
            self.receiveRuleView.isExpand = self.couponActivityModel.isExpand
            self.taggingTitleLable.text = self.couponActivityModel.visibleName
            self.taggingDateLable.text = "有效期：\(self.couponActivityModel.timeText)"
            self.markView.isHidden = !self.couponActivityModel.superposition
            self.selectionButton.isSelected = self.couponActivityModel.check
            self.discountLable.font = QCouponsDiscountDisplayRule.discountFontDisplayRule(by: .small, disCount: self.couponActivityModel.discount)
            if self.couponActivityModel.conditionActivityType == .FULL_PRICE_MINUS_CASH ||
                self.couponActivityModel.conditionActivityType == .CASH_VOUCHER {
                let disCountStr = "¥\(self.couponActivityModel.discount)"
                let attText = NSMutableAttributedString.init(string: disCountStr)
                attText.addAttribute(.kern, value: QCouponsDiscountDisplayRule.textSpaceDisplayRule(by: .small, disCount: self.couponActivityModel.discount), range: NSRange.init(location: 1, length: self.couponActivityModel.discount.count))
                attText.addAttribute(.font, value: QCouponsDiscountDisplayRule.moneyFontDisplayRule(by: .small, disCount: self.couponActivityModel.discount), range: NSRange.init(location: 0, length: 1))
                attText.addAttribute(.baselineOffset, value: 6, range: NSRange.init(location: 0, length: 1))
                self.discountLable.attributedText = attText
                self.discountLable.snp.updateConstraints { make in
                    make.centerY.equalToSuperview()
                }
            } else if self.couponActivityModel.conditionActivityType == .NORMAL_DISCOUNT ||
                        self.couponActivityModel.conditionActivityType == .FULL_QUANTITY_DISCOUNT ||
                        self.couponActivityModel.conditionActivityType == .FIXED_QUANTITY_DISCOUNT {
                let disCountStr = "\(self.couponActivityModel.discount)"
                let attText = NSMutableAttributedString.init(string: disCountStr)
                attText.addAttribute(.kern, value: QCouponsDiscountDisplayRule.textSpaceDisplayRule(by: .small, disCount: self.couponActivityModel.discount), range: NSRange.init(location: 0, length: self.couponActivityModel.discount.count))
                let spacing = NSTextAttachment()
                spacing.image = UIImage.init()
                spacing.bounds = CGRect(x: 0, y: 0, width: 3, height: 6)
                let spacingattText = NSAttributedString(attachment: spacing)
                attText.append(spacingattText)
                let salesStringattText = NSMutableAttributedString(string: "折",
                                                                attributes: [
                                                                    .font:QCouponsDiscountDisplayRule.textFontDisplayRule(by: .small, disCount: self.couponActivityModel.discount),
                                                                    .foregroundColor: self.couponActivityModel.showDiscountColor])
                salesStringattText.addAttribute(.baselineOffset, value: 2, range: NSRange.init(location: 0, length: 1))
                attText.append(salesStringattText)
                self.discountLable.attributedText = attText
                /// 是否是部分折扣
                var isPart = false
                if let ruleConditionModel = self.couponActivityModel.activityRuleConditionDTO, let ruleResultModel = self.couponActivityModel.activityRuleResultItemDTO,self.couponActivityModel.conditionActivityType == .FULL_QUANTITY_DISCOUNT {
                    if ruleResultModel.type == "PRODUCT_PRICE_ASC" || ruleResultModel.type == "PRODUCT_PRICE_DESC" {
                        if ruleResultModel.amountLimit < ruleConditionModel.compareValue {
                            isPart = true
                        }
                    }
                }
                
                if isPart {
                    self.partLabel.textColor = self.couponActivityModel.showDiscountColor
                    self.partLabel.isHidden = false
                    self.discountLable.snp.updateConstraints { make in
                        make.centerY.equalToSuperview().offset(-6)
                    }
                } else {
                    self.discountLable.snp.updateConstraints { make in
                        make.centerY.equalToSuperview().offset(-3)
                    }
                }
//                self.discountLable.snp.updateConstraints { make in
//                    make.centerY.equalToSuperview().offset(-3)
//                }
            } else if self.couponActivityModel.conditionActivityType == .EXCHANGE {
                self.discountLable.text = "兑换券"
                self.discountLable.font = UIFont.xJiangXieTi(16)
                self.discountLable.snp.updateConstraints { make in
                    make.centerY.equalToSuperview()
                }
            } else if self.couponActivityModel.conditionActivityType == .FULL_QUANTITY_FREE {
                //满免券
                self.discountLable.text = self.couponActivityModel.discount
                self.discountLable.font = UIFont.xJiangXieTi(16)
                self.discountLable.snp.updateConstraints { make in
                    make.centerY.equalToSuperview()
                }
            } else {
                let disCountStr = "¥\(self.couponActivityModel.discount)"
                let attText = NSMutableAttributedString.init(string: disCountStr)
                attText.addAttribute(.kern, value: QCouponsDiscountDisplayRule.textSpaceDisplayRule(by: .small, disCount: self.couponActivityModel.discount), range: NSRange.init(location: 1, length: self.couponActivityModel.discount.count))
                attText.addAttribute(.font, value: QCouponsDiscountDisplayRule.moneyFontDisplayRule(by: .small, disCount: self.couponActivityModel.discount), range: NSRange.init(location: 0, length: 1))
                attText.addAttribute(.baselineOffset, value: 6, range: NSRange.init(location: 0, length: 1))
                self.discountLable.attributedText = attText
                self.discountLable.snp.updateConstraints { make in
                    make.centerY.equalToSuperview()
                }
            }
        }
    }
    
    lazy var receiveRuleView: ActivityReceiveRuleView = {
        let view = ActivityReceiveRuleView()
        view.style = .order
        view.expandBlock = { [weak self] in
            guard let self = self else { return }
            self.delegate?.actionCell?(cell: self, model: nil)
        }
        return view
    }()
    
    lazy var rightContentView = UIView().then { view in
        view.addSubview(taggingTitleLable)
        view.addSubview(taggingDateLable)
        self.taggingTitleLable.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.left.equalToSuperview()
            make.right.equalTo(-24)
        }
        self.taggingDateLable.snp.makeConstraints { make in
            make.left.equalToSuperview()
            make.top.equalTo(self.taggingTitleLable.snp.bottom).offset(2)
            make.bottom.equalToSuperview()
            make.right.equalTo(-24)
        }
    }
    
    lazy var bgView: UIImageView = {
        let view = UIImageView()
        view.isUserInteractionEnabled = true
        view.image = R.image.goodsDetail_vouchers_small()
        return view
    }()
    
    lazy var markView: UIImageView = {
        let view = UIImageView()
        view.isUserInteractionEnabled = false
        view.image = R.image.goodsDetail_vouchers_add()
        return view
    }()
    
    lazy var  discountbgView: UIView = {
        let view = UIImageView()
        view.backgroundColor = .clear
        view.addSubview(self.discountLable)
        self.discountLable.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.centerY.equalToSuperview()
            make.left.equalTo(10)
            make.right.equalTo(-10)
        }
        view.addSubview(partLabel)
        partLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(self.discountLable.snp.bottom).offset(-1.5)
        }
        return view
    }()
    
    lazy var discountLable: UILabel = {
        let view = UILabel()
        view.font = .xbarlowBoldItalic(32)
        view.textAlignment = .center
        view.textColor = .x046626
        view.lineBreakMode = .byTruncatingTail
        view.minimumScaleFactor = 0.6
        view.adjustsFontSizeToFitWidth = true
        return view
    }()
    
    lazy var partLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(11), title: "（部分）", fontColor: .x046626)
    }
    
    lazy var taggingDesLable: SISLabel = {
        let view = SISLabel()
        view.font = .xRegular(9)
        view.textAlignment = .left
        view.textColor = .x7A7A7A
        view.numberOfLines = 3
        view.verticalAlignment = .VerticalAlignmentMiddle
        view.text = "1.仅限部分商品可用仅限部分商品可用；\n2.分商品可用仅限部分，仅限部分商品可用； \n3.仅限部分商品可用品可用，仅限部分商品可用"
        view.lineBreakMode = .byTruncatingTail
        return view
    }()
    
    lazy var taggingDateLable: UILabel = {
        let view = UILabel()
        view.font = .xRegular(9)
        view.textAlignment = .left
        view.textColor = .x7A7A7A
        view.numberOfLines = 2
        view.text = "领用后30天内有效"
        view.lineBreakMode = .byTruncatingTail
        return view
    }()
    
    lazy var taggingTitleLable: UILabel = {
        let view = UILabel()
        view.font = .xMedium(12)
        view.textAlignment = .left
        view.textColor = .x046626
        view.numberOfLines = 2
        view.text = "满200元可用"
        view.lineBreakMode = .byTruncatingTail
        return view
    }()
    
    let selectionButton = UIButton().then { button in
        button.isUserInteractionEnabled = false
        button.setImage(R.image.checkBoxNormal(), for: .normal)
        button.setImage(R.image.ic_selected_s(), for: .selected)
        button.setImage(R.image.checkBoxDisable(), for: .disabled)
    }
}

