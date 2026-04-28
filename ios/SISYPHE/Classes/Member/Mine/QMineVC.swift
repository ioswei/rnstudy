//
//  QMineVC.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/4.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.Observable
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightTabbar
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QHeight
import let SiSYPHEBase.QNotification
import SiSYPHEBase
import Differentiator
import RxSwift
import UIKit

class QMineVC: BaseViewController {
    let viewModel = QMineVModel()
    let couponViewModel = QCouponVModel()
    var usedDiscountedPrice: Int = 0   //已使用
    var unusedDiscountedPrice: Int = 0 //未使用
    var expiredSpecialPrice: Int = 0   //已过期
    var messageCount: Int = 0   //未读消息数
    var isNext = false

    override func viewDidLoad() {
        super.viewDidLoad()
        viewLayout()
        bindViewModel()
        QNotification.addObserver(self, selector: #selector(refresh), name: QNotificationKey.logoutSucess.name, object: nil)
        QNotification.addObserver(self, selector: #selector(userInfoChanged),
                                  name: SiSYPHEAuth.UserCenterNotificationKey.userInfoChanged.name, object: nil)
    }

    override func baseLoginSucessDataRefresh() {
        self.refresh()
    }

    @objc func refresh() {
        self.unusedDiscountedPrice = 0
        self.unusedDiscountedPrice = 0
        self.expiredSpecialPrice = 0
        DispatchQueue.main.async {
            self.customTableView.reloadData()
        }
    }

    @objc func userInfoChanged() {
        DispatchQueue.main.async {
            self.customTableView.reloadData()
        }
    }

    // MARK: - bindVModel
    func bindViewModel() {
        self.viewModel.resultObject.subscribe(onNext: { [weak self] (action) in
            switch action {
            case .refresh(let number):
                if let count = number as? Int {
                    delayToMainThread(0) {
                        self?.messageCount = count
                        self?.customTableView.reloadData()
                    }
                    return
                }
            default:
                break
            }
        }).disposed(by: rx.disposeBag)
        let items = Observable.just([SectionModel(model: "", items: configs)])
        let dataSource = RxTableViewSectionedReloadDataSource<SectionModel<String, (String, String, AnyClass?)>>(configureCell: { (_, tableView, indexPath, element) -> UITableViewCell in
            if indexPath.row == 0 {
                if !SiSYPHEAuth.isSignIn {
                    // 未登录
                    return tableView.dequeueReusableCell(withClass: QMineHeadDefaultCell.self)
                }
                let cell = tableView.dequeueReusableCell(withClass: QMineHeadCell.self)
                // 逐步将控制器中代码放到setupData方法中
                cell.setupData()
                cell.tapAction = { [weak self] type in
                    guard let self = self else { return }
                    if let tag = type as? Int {
                        if tag == 0 {
                            let couponManagerController = QCouponManagerVC()
                            couponManagerController.numbers = [self.unusedDiscountedPrice, self.usedDiscountedPrice, self.expiredSpecialPrice]
                            QLink.link(couponManagerController)
                        } else if tag == 1 {
                            MemberCodeView().show()
                        } else if tag == 3 {
                            // 积分明细
                            self.navigationController?.pushViewController(IntegralVC(), animated: true)
                        }
                    }
                }
                if self.unusedDiscountedPrice == 0 {
                    cell.couponView.isHidden = true
                    cell.couponButton.setTitle(Rlocalizable.mineCouponTitle("0"), for: .normal)
                    cell.couponButton.snp.remakeConstraints { (make) in
                        make.centerY.equalTo(cell.integralButton.snp_centerY)
                        make.left.equalTo(cell.integralButton.snp_right).offset(8)
                        make.height.equalTo(14)
                    }
                    cell.couponView.snp.remakeConstraints { (make) in
                        make.top.equalTo(cell.avatarView.snp.bottom).offset(0)
                        make.left.equalTo(16)
                        make.right.equalTo(-16)
                        make.bottom.equalTo(-30)
                        make.height.equalTo(0)
                    }
                } else {
                    let count = self.couponViewModel.dataList.value.first?.items.count ?? 0
                    if count <= 0 {
                        cell.couponView.isHidden = true
                        cell.couponButton.setTitle(Rlocalizable.mineCouponTitle("0"), for: .normal)
                        cell.couponButton.snp.remakeConstraints { (make) in
                            make.centerY.equalTo(cell.integralButton.snp_centerY)
                            make.left.equalTo(cell.integralButton.snp_right).offset(8)
                            make.height.equalTo(14)
                        }
                        cell.couponView.snp.remakeConstraints { (make) in
                            make.top.equalTo(cell.avatarView.snp.bottom).offset(0)
                            make.left.equalTo(16)
                            make.right.equalTo(-16)
                            make.bottom.equalTo(-30)
                            make.height.equalTo(0)
                        }
                    } else {
                        let couponModel = self.couponViewModel.dataList.value.first?.items.first
                        let pictureUrl = couponModel?.pictureUrl
                        cell.couponView.loadImagePath(path: pictureUrl, placeholder: cell.couponView.image, false)
                        cell.couponView.isHidden = false
                        cell.couponButton.setTitle(Rlocalizable.mineCouponTitle("\(self.unusedDiscountedPrice)"), for: .normal)
                        cell.couponButton.snp.remakeConstraints { (make) in
                            make.top.equalTo(cell.couponView.snp.bottom).offset(8)
                            make.right.equalTo(-16)
                            make.height.equalTo(14)
                        }
                        cell.couponView.snp.remakeConstraints { (make) in
                            make.top.equalTo(cell.avatarView.snp.bottom).offset(16)
                            make.left.equalTo(16)
                            make.right.equalTo(-16)
                            make.bottom.equalTo(-30)
                            make.height.equalTo(cell.couponView.snp.width).multipliedBy(92.0/339.0)
                        }
                    }
                }
                return cell
            }

            let cell = tableView.dequeueReusableCell(withClass: QMineTableCell.self)
            if indexPath.row == 2 || indexPath.row == 3 || indexPath.row == 5 {
                cell.bottomLine.isHidden = false
            } else {
                cell.bottomLine.isHidden = true
            }
            cell.contentView.backgroundColor = .clear
            cell.selectionStyle = .none
            if element.0 == "cart_iconFont" {
                cell.iconView.image = EFIconFontSisypheTool.imageIconFont(EFIconFontSisyphe.iconCart, 24, .black)
            } else if element.0 == "im_iconFont" {
                cell.iconView.image = EFIconFontSisypheTool.imageIMIcon()
            } else {
                cell.iconView.image = UIImage(named: element.0)
            }
            cell.titleLabel.text = element.1
            cell.titleLabel.snp.remakeConstraints { (make) in
                make.left.equalTo(cell.iconView.snp.right).offset(12)
                make.top.equalTo(18)
                make.bottom.equalTo(-18)
                make.height.greaterThanOrEqualTo(16)
            }
            cell.badgeLabel.isHidden = true

            if indexPath.row == 6 {
                if !SiSYPHEAuth.isSignIn {
                    cell.badgeLabel.isHidden = true
                } else {
                    cell.badgeLabel.isHidden = (self.messageCount == 0)
                }
            } else if indexPath.row == 8 {
                if let isNeedRedDot = UserDefaults.standard.string(forKey: "VersionRedDot"),
                   isNeedRedDot == "1" {
                    cell.badgeLabel.isHidden = false
                }
            }
            return cell
        })

        Observable.zip(customTableView.rx.itemSelected, customTableView.rx.modelSelected((String, String, AnyClass?).self))
            .bind { indexPath, item in
                self.customTableView.deselectRow(at: indexPath, animated: true)
                if indexPath.row == 0 {
                    if !SiSYPHEAuth.isSignIn {
                        QLink.linkLogin(from: self)
                    } else {
                        QAnalytics.eventAnalytics(click: SysAnalyticsAccountEventName.clickAccountInfo)
                        self.navigationController?.pushViewController(QPersonVC(), animated: true)
                    }
                    return
                }

                if let viewControllerType = item.2 as? UIViewController.Type {
                    self.acountEventAnalytics(viewControllerType: viewControllerType)
                    let viewController = viewControllerType.init()
                    if SiSYPHEAuth.isSignIn {
                        self.navigationController?.pushViewController(viewController, animated: true)
                    } else {
                        if indexPath.row == 8 {
                            self.navigationController?.pushViewController(viewController, animated: true)
                        } else {
                            QLink.linkLogin(from: self)
                        }
                    }
                } else {
                    // 客服机器人
                    if SiSYPHEAuth.isSignIn {
                        SobotKit.openChat(from: self)
                    } else {
                        QLink.linkLogin(from: self)
                    }
                }
        }.disposed(by: rx.disposeBag)

        items.bind(to: customTableView.rx.items(dataSource: dataSource)).disposed(by: rx.disposeBag)
        self.viewModel.refresh.subscribe(onNext: {[weak self] (_) in
            guard let self = self else { return }
            self.customTableView.reloadData()
        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: rx.disposeBag)
    }
    // MARK: - eventAnalytics
    func acountEventAnalytics(viewControllerType: AnyClass) {
        if viewControllerType == QShopCartVC.self {
            let clickParams = ["userCode": SiSYPHEAuth.userModel?.userCode ?? ""] as [String: Any]
            QAnalytics.eventAnalytics(click: SysAnalyticsAccountEventName.clickAccountCart, clickParams)
        } else if viewControllerType == MyOrderManagerVC.self {
            let clickParams = ["userCode": SiSYPHEAuth.userModel?.userCode ?? ""] as [String: Any]
            QAnalytics.eventAnalytics(click: SysAnalyticsAccountEventName.clickAccountOrder, clickParams)
        } else if viewControllerType == QAddressListVC.self {
            QAnalytics.eventAnalytics(click: SysAnalyticsAccountEventName.clickAccountAddress)
        } else if viewControllerType == QMineCommentManagerVC.self {
            QAnalytics.eventAnalytics(click: SysAnalyticsAccountEventName.clickAccountComment)
        } else if viewControllerType == QMessageManagerVC.self {
            QAnalytics.eventAnalytics(click: SysAnalyticsAccountEventName.clickAccountMessage)
        } else if viewControllerType == QSettingVC.self {
            QAnalytics.eventAnalytics(click: SysAnalyticsAccountEventName.clickAccountSetting)
        } else if viewControllerType == QMineCollectionManagerVC.self {
            QAnalytics.eventAnalytics(click: SysAnalyticsAccountEventName.clickAccountCollection)
        }
    }
    // MARK: - viewLayout
    func viewLayout() {
        self.view.addSubview(customTableView)
        customTableView.snp.makeConstraints { (make) in
            make.left.right.top.equalTo(0)
            make.bottom.equalTo(-(QHeightBottom + 70))
        }
    }
    func showTabBar() {
        //为了解决一个可能导致底部tabbar隐藏的bug
        var tabRect: CGRect = TabBarViewController.instance.tabBar.frame
        if tabRect.origin.y > QHeightScreen {
            tabRect.origin.y = QHeightScreen - QHeightTabbar - QHeightBottom
        }
    }
    // MARK: - lazy properties
    lazy var configs: [(String, String, AnyClass?)] = {
        return [("", "", nil),
                ("cart_iconFont", Rlocalizable.mineShopCartTitle(), QShopCartVC.self),
                (R.image.ic_mine_order.name, Rlocalizable.mineOrderTitle(), MyOrderManagerVC.self),
                (R.image.malladress.name, Rlocalizable.mineAdressTitle(), QAddressListVC.self),
                (R.image.ic_mine_comment.name, Rlocalizable.mineCommentTitle(), QMineCommentManagerVC.self),
                (R.image.ic_mine_collocation.name, Rlocalizable.mineCollectTitle(), QMineCollectionManagerVC.self),
                (R.image.ic_mine_message.name, Rlocalizable.mineMessageTitle(), QMessageManagerVC.self),
                ("im_iconFont", Rlocalizable.mineCustomerServiceTitle(), nil),
                (R.image.ic_mine_set.name, Rlocalizable.mineSettingTitle(), QSettingVC.self)]
    }()
    lazy var customTableView: UITableView = {
        let view = UITableView(frame: .zero, style: .plain)
        view.exp_tableViewDefault()
        view.exp_separatorHidden()
        view.exp_bottomView()
        view.register(cellWithClass: QMineTableCell.self)
        view.register(cellWithClass: QMineHeadCell.self)
        view.register(nibWithCellClass: QMineHeadDefaultCell.self)
        view.bounces = false
        view.backgroundColor = .white
        return view
    }()
    // MARK: - system
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        self.showTabBar()
        if isNext {
            self.exp_hiddenNavBar(true)
        } else {
            self.exp_hiddenNavBar(true, animated: false)
        }
        //数据请求
        if SiSYPHEAuth.isSignIn {
            couponViewModel.type = .nomarl
            couponViewModel.couponList(false)
            self.viewModel.loadUserInfo()

            viewModel.couponsCount {[weak self] (model) in
                guard let self = self else { return }
                guard  model.data != nil else { return }
                if let  dict = model.data as? NSDictionary {
                    let count = dict.allKeys.count
                    if count > 0 {
                        if  let usedDiscountedPrice = dict["usedDiscountedPrice"] as? Int,
                            let unusedDiscountedPrice = dict["unusedDiscountedPrice"] as? Int,
                            let expiredSpecialPrice = dict["expiredSpecialPrice"] as? Int {
                            //数据条数不变减少刷新频率
                            if self.unusedDiscountedPrice != unusedDiscountedPrice {
                                self.customTableView.reloadData()
                            }
                            self.usedDiscountedPrice = usedDiscountedPrice
                            self.unusedDiscountedPrice = unusedDiscountedPrice
                            self.expiredSpecialPrice = expiredSpecialPrice
                        }
                    }
                }
            }
            viewModel.unread()
        } else {
            self.customTableView.reloadData()
        }
    }

    override var preferredStatusBarStyle: UIStatusBarStyle {
        return .lightContent
    }

    override func viewWillDisappear(_ animated: Bool) {
        super.viewWillDisappear(animated)
        if isNext {
            self.exp_hiddenNavBar(true)
        } else {
            self.exp_hiddenNavBar(true, animated: false)
        }
    }

    override func viewDidDisappear(_ animated: Bool) {
        super.viewDidDisappear(animated)
        if navigationController!.children.count > 1 {
            isNext = true
        } else {
            isNext = false
        }
    }

    deinit {
        QNotification.removeObserver(self)
    }
}
