//
//  ReceiveVouchersCartView.swift
//  SISYPHE
//
//  Created by sy.best on 2022/8/1.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//  购物车-领劵

import protocol RxSwift.ReactiveCompatible
import protocol SiSYPHEBase.BaseCellDelegate
import let SiSYPHEBase.QHeightBottom
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUIKit
import UIKit
import SnapKit


class ReceiveVouchersCartView: QModalView {
    private var tempCardModels = [CartSku]()
    let viewModel = LifeViewModel()
    let cartViewModel = CartViewModel()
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
        tableView.empty_verticalOffset = -50
        tableView.separatorStyle = .none
        tableView.backgroundColor = .white
        tableView.si.viewRadius(4)
        if #available(iOS 11.0, *) {
            tableView.contentInsetAdjustmentBehavior = .never
        }
        tableView.contentInset = UIEdgeInsets.init(top: 0, left: 0, bottom: QHeightBottom+16, right: 0)
        tableView.register(cellWithClass: ReceiveVouchersCartViewChildCell.self)
        tableView.si.addDelegate(self)
    }
    var receive: [MostDiscuontCouponModel] =  [MostDiscuontCouponModel]()
    var notReceive: [MostDiscuontCouponModel] =  [MostDiscuontCouponModel]()
    var models: [MostDiscuontCouponModel] =  [MostDiscuontCouponModel]() {
        didSet {
            self.receive = self.models.filter({$0.receive == true})
            self.notReceive =  self.models.filter({$0.receive == false})
            self.tableView.si.reloadData(.empty, R.image.activity_vouchers(), "暂无优惠券，先看看别的吧")
        }
    }
    
    private var isShowDes: Bool = false {
        didSet {
            let withDuration = 0.0
            if self.isShowDes {
                self.tableView.snp.remakeConstraints { (maker) in
                    maker.leading.trailing.bottom.equalToSuperview()
                    maker.top.equalTo(84)
                }
                UIView.animate(withDuration: withDuration) {
                    self.desIcon.alpha = 1
                    self.layoutIfNeeded()
                }
            } else {
                self.tableView.snp.remakeConstraints { (maker) in
                    maker.leading.trailing.bottom.equalToSuperview()
                    maker.top.equalTo(58)
                }
                UIView.animate(withDuration: withDuration) {
                    self.desIcon.alpha = 0
                    self.layoutIfNeeded()
                }
            }
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .xBlack(0.3)
        self.backViewHeight = QHeightScreen * (572 / 812.0)
    }
    
    var closeBlock: Function?
    
    override func dismiss() {
        self.closeBlock?()
        UIView.animateKeyframes(withDuration: 0.3, delay: 0, options: [.calculationModeLinear], animations: {
            self.backView.transform = CGAffineTransform(translationX: 0, y: QHeightScreen)
            self.backgroundColor = .clear
        }) { (_) in
            self.removeFromSuperview()
        }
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
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(58)
        }
        self.bind()
    }
    
    func bind() {
        QNotification.addObserver(self, selector: #selector(baseLoginSucessDataRefresh),
                                  name: SiSYPHEAuth.UserCenterNotificationKey.userLogin.name,
                                  object: nil)
        let tap = UITapGestureRecognizer.init(target: self, action: #selector(showDes))
        self.icon.addGestureRecognizer(tap)
        
        
        self.tableView.emptyTapBlock = { [weak self] in
            guard let self = self else { return }
            self.fetchVouchers(cardModels: self.tempCardModels)
        }
        
        self.cartViewModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            switch action {
            case .refresh(let sender):
                if let section = sender as? Int, section == 0 {
                    self.baseLoginSucessDataRefresh()
                }
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)
        
    }
    
    func fetchVouchers(cardModels: [CartSku]) {
        if cardModels.count > 0 {
            self.tempCardModels = cardModels
            self.si.addHud()
            self.viewModel.queryMostDiscountCoupon(cardModels: cardModels) { [weak self] coupons in
                guard let self = self else { return }
                self.si.dismissHud()
                self.models = coupons
                self.tableView.si.reloadData(.empty, R.image.activity_vouchers(), "暂无优惠券，先看看别的吧")
            } errorBlock: { [weak self] error in
                guard let self = self else { return }
                self.tableView.si.reloadData(error.code == .netLost ? .lost : .faild)
                self.si.dismissHud()
            }
        } else {
            self.tableView.si.reloadData(.empty, R.image.activity_vouchers(), "暂无优惠券，先看看别的吧")
        }
    }
    
    func receiveVouchers(activityCode: String) {
        self.viewModel.receiveActivityCoupon(activityCode: activityCode) { [weak self] coupon in
            guard let self = self else { return }
            QToast(message: "领取成功，该券已放入您的优惠券包中")
            if let fristIndex = self.notReceive.firstIndex(where: {$0.activityCode == coupon.activityCode}) {
                
                let tempModel = self.notReceive[fristIndex]
                tempModel.receive = true
                tempModel.timeText = coupon.timeText
                tempModel.couponInfoCode = coupon.couponInfoCode
                
                self.notReceive[fristIndex] = tempModel
                self.tableView.si.reloadData(.empty, R.image.activity_vouchers(), "暂无优惠券，先看看别的吧")
            }
        }
    }
    
    @objc func showDes() {
        self.isShowDes = !self.isShowDes
    }
        @objc func baseLoginSucessDataRefresh() {
        self.fetchVouchers(cardModels: self.tempCardModels)
    }
    
    deinit {
        QNotification.removeObserver(self)
    }
}

extension ReceiveVouchersCartView: UITableViewDataSource, UITableViewDelegate {
    
    func numberOfSections(in tableView: UITableView) -> Int {
        return 2
    }
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        if section == 0 {
            return self.notReceive.count
        }
        return self.receive.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: ReceiveVouchersCartViewChildCell.self)
        cell.delegate = self
        cell.moreButtonBlock = { [weak self] (activityModel, type)in
            guard let self = self else { return }
            if type == .receive {
                self.receiveVouchers(activityCode: activityModel.activityCode)
            } else if type == .jump {
                self.viewModel.fetchGoodsActivityInfo(activityCode: activityModel.activityCode,
                                                      couponCode: activityModel.couponInfoCode) { activityModel in
                    if activityModel.activityStatus == .VALID {
                        self.dismiss()
                        let activityDetailVC = GoodsActivityDetailVC()
                        activityDetailVC.activityModel = activityModel
                        QLink.link(activityDetailVC)
                    } else {
                        QToast(message: "活动已失效")
                    }
                }
            }
        }
        cell.checkButtonBlock = { [weak self] (model) in
            guard let self = self else { return }
            self.cartViewModel.updateCheckBox(for: [model], selected: (model.chooseStatus == 0))
        }
        
        if indexPath.section == 0 {
            cell.couponActivityModel = self.notReceive[indexPath.row]
        } else {
            cell.couponActivityModel = self.receive[indexPath.row]
        }
        return cell
    }
    
    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        if section == 0 {
            if self.notReceive.count > 0 {
                return 18
            }
        } else {
            if self.receive.count > 0 {
                if self.notReceive.count > 0 {
                    return 34
                } else {
                    return 18
                }
            }
        }
        return 0.01
    }
    
    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        let headerView = LifeDetailActivityReceiveCartHeaderView()
        headerView.section = section
        if section == 1 {
            headerView.onlyReceive = self.notReceive.count <= 0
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
        if indexPath.section == 0 {
            if self.notReceive.count > 0 {
                return UITableView.automaticDimension
            }
        } else {
            if self.receive.count > 0 {
                return UITableView.automaticDimension
            }
        }
        return 0
    }
}

extension ReceiveVouchersCartView: BaseCellDelegate {
    func actionCell(cell: Any?, model: Any?) {
        if let cell = cell as? ReceiveVouchersCartViewChildCell,
            let indexPath = self.tableView.indexPath(for: cell) {
            if indexPath.section == 0 {
                let couponActivityModel = self.notReceive[indexPath.row]
                couponActivityModel.isExpand = !couponActivityModel.isExpand
            } else {
                let couponActivityModel = self.receive[indexPath.row]
                couponActivityModel.isExpand = !couponActivityModel.isExpand
            }
            
            self.tableView.si.reloadDataWithStyle(.empty, "暂无优惠券，先看看别的吧")
        }
    }
}




