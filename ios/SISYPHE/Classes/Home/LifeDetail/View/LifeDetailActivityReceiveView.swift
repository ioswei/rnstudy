//
//  LifeDetailActivityReceiveView.swift
//  SISYPHE
//
//  Created by sy.best on 2022/8/1.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.DisposeBag
import protocol SiSYPHEBase.BaseCellDelegate
import let SiSYPHEBase.QHeightBottom
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen

import UIKit
import SnapKit
import MapKit


class LifeDetailActivityReceiveView: QModalView {
    var selectActivityBlock: ((ProductActivityModel) ->Void)?
    let viewModel = LifeViewModel()
    var dateModel: LifeModel = LifeModel()
    
    /// 是否有券
    var isFetchVouchers: Bool = false {
        didSet {
            self.icon.isHidden = !self.isFetchVouchers
            if self.isFetchVouchers {
                //有优惠券
                self.titleLabel.snp.remakeConstraints { (maker) in
                    maker.top.equalTo(16)
                    maker.centerX.equalToSuperview().offset(-14-3)
                    maker.height.equalTo(20)
                }
                self.backView.addSubview(self.icon)
                self.icon.snp.remakeConstraints { make in
                    make.left.equalTo(self.titleLabel.snp.right).offset(3)
                    make.centerY.equalTo(self.titleLabel.snp.centerY)
                }
                self.fetchVouchers()
            } else {
                //仅活动，无优惠券
                self.titleLabel.snp.remakeConstraints { (maker) in
                    maker.top.equalTo(16)
                    maker.centerX.equalToSuperview()
                    maker.height.equalTo(20)
                }
                let height = min(46 + self.conditions.count * 32 + 16, 389)
                self.tableView.snp.remakeConstraints { (maker) in
                    maker.leading.equalToSuperview()
                    maker.trailing.equalToSuperview()
                    maker.height.equalTo(height)
                    maker.top.equalTo(48)
                }
            }
            self.tableView.si.reloadDataWithStyle()
        }
    }
    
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
    
    lazy var tableView = UITableView(frame: .zero, style: .grouped).then { (tableView) in
        tableView.si.tableViewDefault()
        tableView.accessibilityValue = kContentListValue
        tableView.separatorStyle = .none
//        tableView.backgroundColor = .xFAFAFA
        tableView.backgroundColor = .white
        tableView.si.viewRadius(4)
        tableView.empty_verticalOffset = 0
        if #available(iOS 11.0, *) {
            tableView.contentInsetAdjustmentBehavior = .never
        }
        tableView.contentInset = UIEdgeInsets.init(top: 0, left: 0, bottom: 18, right: 0)
        tableView.register(cellWithClass: LifeDetailActivityReceiveViewCell.self)
        tableView.register(cellWithClass: LifeDetailActivityReceiveViewVouchersCell.self)
        tableView.si.addDelegate(self)
    }
    var vouchers: [ProductCouponActivityModel] =  [ProductCouponActivityModel]()
    var conditions: [ProductActivityModel] = [ProductActivityModel]()
    var titleString: String = "优惠券" {
        didSet {
            self.titleLabel.text = titleString
        }
    }
    private var isShowDes: Bool = false {
        didSet {
            let withDuration = 0.0
            if self.isShowDes {
                self.tableView.snp.remakeConstraints { (maker) in
                    maker.leading.equalToSuperview()
                    maker.trailing.equalToSuperview()
                    maker.bottom.equalTo(-(QHeightBottom+30))
                    maker.top.equalTo(84)
                }
                UIView.animate(withDuration: withDuration) {
                    self.desIcon.alpha = 1
                    self.layoutIfNeeded()
                }
            } else {
                self.tableView.snp.remakeConstraints { (maker) in
                    maker.leading.equalToSuperview()
                    maker.trailing.equalToSuperview()
                    maker.bottom.equalTo(-(QHeightBottom+30))
                    maker.top.equalTo(48)
                }
                UIView.animate(withDuration: withDuration) {
                    self.desIcon.alpha = 0
                    self.layoutIfNeeded()
                }
            }
        }
    }
    
    func fetchVouchers() {
        var skuCodes = self.dateModel.skus.map({$0.skuCode})
        if self.dateModel.isAssociatedSPU {
            skuCodes = self.dateModel.skus.filter({$0.spuCode == self.dateModel.spuCode}).map({$0.skuCode})
        }
        DispatchQueue.main.asyncAfter(deadline: .now()+0.3) {
            self.viewModel.queryActivityCoupon(skuCodes: skuCodes) { [weak self] coupons in
                guard let self = self else { return }
                self.vouchers = coupons
                self.tableView.si.reloadDataWithStyle()
            }
        }
    }
    
    func receiveVouchers(activityCode: String) {
        self.viewModel.receiveActivityCoupon(activityCode: activityCode) { [weak self] coupon in
            guard let self = self else { return }
            if let fristIndex = self.vouchers.firstIndex(where: {$0.activityCode == activityCode}) {
                self.vouchers[fristIndex] = coupon
                self.tableView.si.reloadDataWithStyle()
            }
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .xBlack(0.3)
        self.backViewHeight = QHeightScreen * (500 / 812.0)
    }
    
    override func viewLayout() {
        super.viewLayout()
        self.titleLabel.text = self.titleString
        let offsetX = (QWidthScreen-34-14-3)/2.0
        self.titleLabel.snp.remakeConstraints { (maker) in
            maker.top.equalTo(16)
            maker.left.equalTo(offsetX)
            maker.width.equalTo(34)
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
            maker.leading.equalToSuperview()
            maker.trailing.equalToSuperview()
            maker.bottom.equalTo(-(QHeightBottom+30))
            maker.top.equalTo(48)
        }
        self.bind()
    }
    
    func bind() {
        QNotification.addObserver(self, selector: #selector(baseLoginSucessDataRefresh),
                                  name: SiSYPHEAuth.UserCenterNotificationKey.userLogin.name,
                                  object: nil)
        let tap = UITapGestureRecognizer.init(target: self, action: #selector(showDes))
        self.icon.addGestureRecognizer(tap)
    }
    
    @objc func showDes() {
        self.isShowDes = !self.isShowDes
    }
    
    @objc func baseLoginSucessDataRefresh() {
        self.fetchVouchers()
    }
    
    deinit {
        QNotification.removeObserver(self)
    }
}

extension LifeDetailActivityReceiveView: UITableViewDataSource, UITableViewDelegate {
    
    func numberOfSections(in tableView: UITableView) -> Int {
        return 2
//        return 1
    }
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        if section == 0 {
            return self.conditions.count
        }
        return self.vouchers.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        if indexPath.section == 0 {
            let cell = tableView.dequeueReusableCell(withClass: LifeDetailActivityReceiveViewCell.self)
            cell.models = self.conditions[indexPath.row]
            return cell
        } else {
            let cell = tableView.dequeueReusableCell(withClass: LifeDetailActivityReceiveViewVouchersCell.self)
            cell.delegate = self
            cell.couponActivityModel = self.vouchers[indexPath.row]
            cell.moreButtonBlock = { [weak self] (activityModel)in
                guard let self = self else { return }
                if !activityModel.receive {
                    self.receiveVouchers(activityCode: activityModel.activityCode)
                } else {
                    self.selectActivityBlock?(activityModel.conversionProdctActivityModel())
                    self.dismiss()
                }
            }
            return cell
        }
    }
    
    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        if section == 0 {
            if self.conditions.count > 0 {
                return 14 + 12 + 12
            }
        } else {
            if self.vouchers.count > 0 {
                if self.conditions.count > 0 {
                    return 14 + 22 + 12
                } else {
                    return 14 + 12 + 12
                }
            }
        }
        return 0.01
    }
    
    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        let headerView = LifeDetailActivityReceiveHeaderView()
        headerView.section = section
        if headerView.section == 1 {
            headerView.onlyvouchers = self.conditions.count <= 0
        }
        return headerView
    }
    
    func tableView(_ tableView: UITableView, viewForFooterInSection section: Int) -> UIView? {
        return nil
    }
    
    func tableView(_ tableView: UITableView, heightForFooterInSection section: Int) -> CGFloat {
        return 0.01
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        return UITableView.automaticDimension
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        if indexPath.section == 0 {
            let activityModel = self.conditions[indexPath.row]
            self.selectActivityBlock?(activityModel)
            self.dismiss()
        }
    }
}

extension LifeDetailActivityReceiveView: BaseCellDelegate {
    func actionCell(cell: Any?, model: Any?) {
        if let cell = cell as? LifeDetailActivityReceiveViewVouchersCell,
            let indexPath = self.tableView.indexPath(for: cell) {
            let couponActivityModel = self.vouchers[indexPath.row]
            couponActivityModel.isExpand = !couponActivityModel.isExpand
            self.tableView.si.reloadDataWithStyle()
        }
    }
}

//头部
class LifeDetailActivityReceiveHeaderView: UIView {
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    var section: Int = 0 {
        didSet {
            if self.section == 0 {
                self.taggingDesLable.text = "活动"
                self.taggingDesLable.snp.remakeConstraints { maker in
                    maker.left.equalTo(16)
                    maker.top.equalTo(12)
                }
            } else {
                self.taggingDesLable.text = "优惠券"
                self.taggingDesLable.snp.remakeConstraints { maker in
                    maker.left.equalTo(16)
                    maker.top.equalTo(22)
                }
            }
        }
    }

    var onlyvouchers: Bool = false {
        didSet {
            if self.onlyvouchers {
                self.taggingDesLable.snp.remakeConstraints { maker in
                    maker.left.equalTo(16)
                    maker.top.equalTo(12)
                }
            } else {
                self.taggingDesLable.snp.remakeConstraints { maker in
                    maker.left.equalTo(16)
                    maker.top.equalTo(22)
                }
            }
        }
    }
    
    func viewLayout() {
        self.clipsToBounds = true
        self.addSubviews([self.taggingDesLable])
        self.taggingDesLable.snp.makeConstraints { maker in
            maker.left.equalTo(12)
            maker.top.equalTo(12)
        }
    }
    
    let taggingDesLable = UILabel().then { label in
        label.font = .xMedium(14)
        label.textColor = .black
        label.text = "优惠券"
        label.numberOfLines = 1
    }
}


///条件活动
class LifeDetailActivityReceiveViewCell: UITableViewCell {
    
    var disposeBag = DisposeBag()
    
    override func prepareForReuse() {
        super.prepareForReuse()
        self.disposeBag = DisposeBag()
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.viewLayout()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        self.selectionStyle = .none
        self.backgroundColor = .white
        self.clipsToBounds = true
        self.contentView.addSubview(self.taggingButton)
        self.contentView.addSubview(self.taggingDesLable)
        self.contentView.addSubview(self.moreButton)
        self.taggingButton.setContentHuggingPriority(.required, for: .horizontal)
        self.taggingButton.snp.makeConstraints { maker in
            maker.left.height.equalTo(16)
            maker.top.equalTo(6)
            maker.bottom.equalTo(-6)
        }
        
        self.taggingDesLable.snp.makeConstraints { maker in
            maker.right.equalTo(-48)
            maker.left.equalTo(taggingButton.snp.right).offset(8)
            maker.centerY.equalTo(taggingButton)
        }
        
        self.moreButton.snp.makeConstraints { maker in
            maker.right.equalTo(-16)
            maker.width.height.equalTo(12)
            maker.centerY.equalTo(taggingButton)
        }
        self.moreButton.si.setEnlargeEdge(top: 30, bottom: 15, left: 50, right: 16)
    }
    
    var models: ProductActivityModel? {
        didSet {
            let showTypeStr = self.models?.showType ?? ""
            self.taggingButton.setTitle(showTypeStr, for: .normal)
            let width = min(showTypeStr.si.widthForComment(font: (taggingButton.titleLabel?.font)!) + 8.0, 92.0)
            self.taggingButton.setContentHuggingPriority(.required, for: .horizontal)
            self.taggingButton.snp.remakeConstraints { maker in
                maker.left.height.equalTo(16)
                maker.width.equalTo(max(width, 48))
                maker.top.equalTo(6)
                maker.bottom.equalTo(-6)
            }
            self.taggingDesLable.text = self.models?.visibleName
        }
    }
    
    lazy var taggingButton: UIButton = {
        let view = UIButton.createActivityTaggingButton(at: .redBackground)
        view.setTitle("满减满折", for: .normal)
        return view
    }()
    
    lazy var taggingDesLable: UILabel = {
        let view = UILabel()
        view.font = .xRegular(12)
        view.textAlignment = .left
        view.textColor = .x7A7A7A
        view.text = "满300元减30元"
        view.lineBreakMode = .byTruncatingTail
        return view
    }()
    
    private lazy var moreButton = UIButton().then { (button) in
        button.setImage(R.image.ic_detail_arrow_yellow()?.si.imageWithTintColor(color: .x7A7A7A), for: .normal)
        button.isUserInteractionEnabled = false
    }
}

///领劵活动
class LifeDetailActivityReceiveViewVouchersCell: BaseCell {
    var moreButtonBlock: ((ProductCouponActivityModel) -> Void)?
    
    override func viewLayout() {
        self.selectionStyle = .none
//        self.backgroundColor = .xFAFAFA
        self.backgroundColor = .white
        self.clipsToBounds = true
        self.contentView.addSubview(self.bgView)
        self.contentView.addSubview(self.receiveRuleView)
        self.bgView.addSubviews([self.discountbgView,
                                 self.detailButton,
                                 self.receiveButton,
                                 self.rightContentView])
        self.bgView.snp.makeConstraints { make in
            make.top.equalTo(0)
            make.left.equalTo(12)
            make.height.equalTo(80.fit)
            make.right.equalTo(-10)
        }
        
        self.receiveRuleView.snp.makeConstraints { maker in
            maker.left.right.equalTo(self.bgView)
            maker.top.equalTo(self.bgView.snp.bottom).offset(-1)
            maker.bottom.equalTo(-12)
        }
        
        self.discountbgView.snp.makeConstraints { make in
            make.left.top.bottom.equalToSuperview()
            make.width.equalTo(76.fit)
        }
        
        self.detailButton.snp.makeConstraints { maker in
            maker.right.equalTo(-12)
            maker.height.equalTo(26)
            maker.width.equalTo(66)
            maker.centerY.equalToSuperview()
        }
        
        self.detailButton.si.imagePosition(at: .right, space: 1)
        
        self.receiveButton.snp.makeConstraints { make in
            make.edges.equalTo(self.detailButton)
        }
        
        self.rightContentView.snp.makeConstraints { make in
            make.left.equalTo(self.discountbgView.snp.right).offset(12)
            make.right.equalTo(self.detailButton.snp.left).offset(-2)
            make.centerY.equalToSuperview()
        }
    }
    
    var couponActivityModel: ProductCouponActivityModel = ProductCouponActivityModel() {
        didSet {
            self.partLabel.isHidden = true
            self.taggingDateLable.textColor = self.couponActivityModel.showReceiveColor
            self.taggingTitleLable.textColor = self.couponActivityModel.showDisplayColor
            self.discountLable.textColor = self.couponActivityModel.showDiscountColor
            self.bgView.si.loadImagePath(path: self.couponActivityModel.backgroundImage, placeholder: R.image.coupon_pic_midde(), true)
            self.taggingTitleLable.text = self.couponActivityModel.visibleName
            self.receiveRuleView.titleDesLable.text = self.couponActivityModel.visibleDescription
            self.receiveRuleView.isExpand = self.couponActivityModel.isExpand
            self.detailButton.isHidden = !self.couponActivityModel.receive
            self.receiveButton.isHidden = self.couponActivityModel.receive
            self.taggingDateLable.text = "有效期：\(self.couponActivityModel.timeText)"
            self.discountLable.font = QCouponsDiscountDisplayRule.discountFontDisplayRule(by: .middle, disCount: self.couponActivityModel.discount)
            if self.couponActivityModel.conditionActivityType == .FULL_PRICE_MINUS_CASH ||
                self.couponActivityModel.conditionActivityType == .CASH_VOUCHER {
                let disCountStr = "¥\(self.couponActivityModel.discount)"
                let attText = NSMutableAttributedString.init(string: disCountStr)
                attText.addAttribute(.kern, value: QCouponsDiscountDisplayRule.textSpaceDisplayRule(by: .middle, disCount: self.couponActivityModel.discount), range: NSRange.init(location: 1, length: self.couponActivityModel.discount.count))
                attText.addAttribute(.font, value: QCouponsDiscountDisplayRule.moneyFontDisplayRule(by: .middle, disCount: self.couponActivityModel.discount), range: NSRange.init(location: 0, length: 1))
                attText.addAttribute(.baselineOffset, value: 6, range: NSRange.init(location: 0, length: 1))
                self.discountLable.attributedText = attText
                self.discountLable.snp.updateConstraints { make in
                    make.centerY.equalToSuperview()
                }
            } else if self.couponActivityModel.conditionActivityType == .FULL_QUANTITY_FREE {
                self.discountLable.text = self.couponActivityModel.discount
                self.discountLable.snp.updateConstraints { make in
                    make.centerY.equalToSuperview()
                }
            } else if self.couponActivityModel.conditionActivityType == .NORMAL_DISCOUNT ||
                        self.couponActivityModel.conditionActivityType == .FULL_QUANTITY_DISCOUNT ||
                        self.couponActivityModel.conditionActivityType == .FIXED_QUANTITY_DISCOUNT {
                let disCountStr = "\(self.couponActivityModel.discount)"
                let attText = NSMutableAttributedString.init(string: disCountStr)
                attText.addAttribute(.kern, value: QCouponsDiscountDisplayRule.textSpaceDisplayRule(by: .middle, disCount: self.couponActivityModel.discount), range: NSRange.init(location: 0, length: self.couponActivityModel.discount.count))
                let spacing = NSTextAttachment()
                spacing.image = UIImage.init()
                spacing.bounds = CGRect(x: 0, y: 0, width: 3, height: 6)
                let spacingattText = NSAttributedString(attachment: spacing)
                attText.append(spacingattText)
                let salesStringattText = NSMutableAttributedString(string: "折",
                                                                attributes: [
                                                                    .font:QCouponsDiscountDisplayRule.textFontDisplayRule(by: .middle, disCount: self.couponActivityModel.discount),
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
            } else {
                let disCountStr = "¥\(self.couponActivityModel.discount)"
                let attText = NSMutableAttributedString.init(string: disCountStr)
                attText.addAttribute(.kern, value: QCouponsDiscountDisplayRule.textSpaceDisplayRule(by: .middle, disCount: self.couponActivityModel.discount), range: NSRange.init(location: 1, length: self.couponActivityModel.discount.count))
                attText.addAttribute(.font, value: QCouponsDiscountDisplayRule.moneyFontDisplayRule(by: .middle, disCount: self.couponActivityModel.discount), range: NSRange.init(location: 0, length: 1))
                attText.addAttribute(.baselineOffset, value: 6, range: NSRange.init(location: 0, length: 1))
                self.discountLable.attributedText = attText
                self.discountLable.snp.updateConstraints { make in
                    make.centerY.equalToSuperview()
                }
            }
        }
    }
    
    lazy var bgView: UIImageView = {
        let view = UIImageView()
        view.isUserInteractionEnabled = true
        view.image = R.image.goodsDetail_vouchers()
        return view
    }()
    
    lazy var discountbgView: UIView = {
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
        view.font = .xbarlowBoldItalic(34)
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
    
    
    lazy var receiveRuleView: ActivityReceiveRuleView = {
        let view = ActivityReceiveRuleView()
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
            make.left.right.equalToSuperview()
        }
        self.taggingDateLable.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(self.taggingTitleLable.snp.bottom).offset(2)
            make.bottom.equalToSuperview()
        }
    }
    
    lazy var taggingDateLable: UILabel = {
        let view = UILabel()
        view.font = .xRegular(10)
        view.textAlignment = .left
        view.textColor = .x7A7A7A
        view.numberOfLines = 2
        view.text = "领用后30天内有效"
        view.lineBreakMode = .byTruncatingTail
        return view
    }()
    
    lazy var taggingTitleLable: UILabel = {
        let view = UILabel()
        view.font = .xMedium(14)
        view.textAlignment = .left
        view.textColor = .x046626
        view.numberOfLines = 2
        view.text = "满200元可用"
        view.lineBreakMode = .byTruncatingTail
        return view
    }()
    
    private lazy var detailButton = UIButton().then { (button) in
        button.setImage(R.image.ic_detail_arrow_yellow()?.si.imageWithTintColor(color: .x046626), for: .normal)
        button.addTarget(self, action: #selector(click(button:)), for: .touchUpInside)
        button.backgroundColor = UIColor.clear
        button.titleLabel?.font = .xRegular(11)
        button.setTitleColor(.x046626, for: .normal)
        button.setTitle("适用商品", for: .normal)
        button.cornerRadius = 13
        button.contentHorizontalAlignment = .center
        button.isHidden = true
    }
    
    private lazy var receiveButton = UIButton().then { (button) in
        button.isHidden = true
        button.addTarget(self, action: #selector(click(button:)), for: .touchUpInside)
        button.backgroundColor = .x046626
        button.titleLabel?.font = .xRegular(11)
        button.setTitleColor(.white, for: .normal)
        button.setTitle("点击领取", for: .normal)
        button.cornerRadius = 13
        button.layer.borderColor = UIColor.x046626.cgColor
        button.layer.borderWidth = 0.5
        button.contentHorizontalAlignment = .center
        button.isHidden = true
    }
    
    @objc func click(button: UIButton) {
        self.moreButtonBlock?(self.couponActivityModel)
    }
}
