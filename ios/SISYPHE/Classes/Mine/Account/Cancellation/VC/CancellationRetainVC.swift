//
//  CancellationRetainVC.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/12/28.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightNavigation
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QiPhoneX
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen

import SiSYPHEUrlRoutes
import UIKit
import RxCocoa
import SnapKit
import SwifterSwift
import Then


class CancellationRetainVC: SBaseViewController {
    
    lazy var tableView = UITableView().then { tableView in
        tableView.backgroundColor = .xF7F7F7
        tableView.tableHeaderView = self.headerView
        tableView.showsVerticalScrollIndicator = false
        tableView.separatorStyle = .none
        tableView.contentInsetAdjustmentBehavior = .never
        tableView.register(cellWithClass: CancellationRetainItemCell.self)
        tableView.register(cellWithClass: CancellationRetainCardCell.self)
        tableView.dataSource = self
        tableView.delegate = self
    }
    let headerView = CancellationRetainHeaderView()
    lazy var confirmButton = UIButton().then { button in
        button.cornerRadius = 4
        button.si.backgroundColor(.x046626, for: .normal)
        button.titleLabel?.font = .xMedium(14)
        button.setTitleColor(.white, for: .normal)
        button.setTitle("确 认", for: .normal)
        button.addTarget(self, action: #selector(showSubmitVC), for: .touchUpInside)
    }
    lazy var footerView = UIView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 140)).then { view in
        let label = UILabel()
        label.textColor = .x7A7A7A
        label.font = .xRegular(12)
        label.numberOfLines = 0
        let text = "\(R.string.localizable.cancellationRetainTipTitle())：\(R.string.localizable.cancellationRetainTipContent())"
        let paragraphStyle = NSMutableParagraphStyle()
        paragraphStyle.lineSpacing = 3
        let attributedText = NSAttributedString(
            string: text,
            attributes: [.paragraphStyle: paragraphStyle, .kern: 0.2]
        )
        label.attributedText = attributedText
        view.addSubview(label)
        label.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.leading.equalToSuperview().offset(20)
            make.trailing.equalToSuperview().offset(-20).priority(.high)
        }
    }
    
    var retainItems: RetainItems?
    private var loaded = false
    let viewModel = CancellationViewModel()
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.title = "注销账号"
        self.customNavBarView.backgroundColor = .clear
        self.customNavBarView.titleLabel.textColor = .clear
        self.view.insertSubview(self.tableView, belowSubview: self.customNavBarView)
        self.tableView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        self.view.addSubview(self.confirmButton)
        self.confirmButton.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(16)
            make.trailing.equalToSuperview().offset(-16)
            make.bottom.equalToSuperview().offset(QiPhoneX ? -46 : -16)
            make.height.equalTo(44)
        }
        self.viewModel.retainItems.skip(1).subscribe(onNext: { [weak self] items in
            guard let `self` = self else { return }
            self.retainItems = items
            if items.hasContent {
                self.tableView.tableFooterView = items.valueCardExists ? self.footerView : nil
            }
            self.tableView.reloadData()
        }).disposed(by: self.rx.disposeBag)
        if let retainItems = retainItems {
            self.tableView.tableFooterView = retainItems.valueCardExists ? self.footerView : nil
        } else {
            self.viewModel.fetchRetainItems()
        }
    }
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        if self.loaded {
            self.viewModel.fetchRetainItems()
        } else {
            self.loaded = true
        }
    }

    @objc func showSubmitVC() {
        routeToURL(SiSYPHEURLPathMap.routeLogoutAccount2Reason.rawValue)
    }
}

extension CancellationRetainVC: UITableViewDataSource, UITableViewDelegate {
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        guard let retainItems = retainItems else { return 0}
        if retainItems.hasContent {
            return retainItems.dataSource.count
        } else {
            return retainItems.valueCardExists ? 1 : 0
        }
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        guard let retainItems = retainItems else { return tableView.dequeueReusableCell(withClass: CancellationRetainCardCell.self)}
        if retainItems.hasContent {
            let cell = tableView.dequeueReusableCell(withClass: CancellationRetainItemCell.self)
            let sortedKeys = retainItems.dataSource.sorted(by: { $0.rawValue < $1.rawValue })
            let key = sortedKeys[indexPath.row]
            switch key {
            case .rights:
                cell.titleLabel.text = "西西弗会员身份（门店将无法使用）"
                cell.descriptionLabel.text = retainItems.rightsItems?.first?.visibleDescription ?? ""
                cell.actionLabel.isHidden = true
                cell.disclosure.isHidden = true
            case .integral:
                cell.titleLabel.text = String(format: "会员积分%.02f分", retainItems.integralItem?.totalAmount ?? 0)
                cell.descriptionLabel.text = "会员积分可以在APP内兑换礼品，后续还有更多精彩的积分活动等您参与哦"
                cell.actionLabel.isHidden = false
                cell.actionLabel.text = "去兑换"
                cell.disclosure.isHidden = false
            case .coupon:
                let unusedCouponCount = retainItems.couponItem?.unusedDiscountedPrice ?? 0
                cell.titleLabel.text = "优惠券\(unusedCouponCount)张"
                cell.descriptionLabel.text = "您还有\(unusedCouponCount)张优惠券未使用"
                cell.actionLabel.isHidden = false
                cell.actionLabel.text = "去查看"
                cell.disclosure.isHidden = false
            default:
                break
            }
            return cell
        } else {
            return tableView.dequeueReusableCell(withClass: CancellationRetainCardCell.self)
        }
    }
    
    func tableView(_ tableView: UITableView, willDisplay cell: UITableViewCell, forRowAt indexPath: IndexPath) {
        self.tableView.sendSubviewToBack(self.headerView)
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        guard let retainItems = retainItems else { return }
        if retainItems.hasContent {
            let sortedKeys = retainItems.dataSource.sorted(by: { $0.rawValue < $1.rawValue })
            let key = sortedKeys[indexPath.row]
            switch key {
            case .integral:
                routeToURL(SiSYPHEURLPathMap.routeMyIntergralVC.rawValue)
            case .coupon:
                routeToURL(SiSYPHEURLPathMap.routeUserCouponList.rawValue)
            default:
                break
            }
        }
    }
    
    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        self.headerView.update(scrollView.contentOffset)
        let threshold = CancellationRetainHeaderView.frame.height - QHeightNavigation - QHeightStatus
        let alpha = min(1, max(0, scrollView.contentOffset.y / threshold))
        self.customNavBarView.backgroundColor = .xWhite(alpha)
        self.customNavBarView.titleLabel.textColor = .xBlack(alpha)
    }
}
