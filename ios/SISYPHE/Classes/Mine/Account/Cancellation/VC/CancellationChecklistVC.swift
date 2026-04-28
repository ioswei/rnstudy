//
//  CancellationChecklistVC.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/12/27.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.Observable
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightNavigation
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QiPhoneX
import let SiSYPHEBase.QHeightScreen
import SiSYPHEUrlRoutes
import HandyJSON
import UIKit
import RxCocoa
import SnapKit
import SwifterSwift
import Then
import TTTAttributedLabel



class CancellationChecklistVC: SBaseViewController {
    
    lazy var tableView = UITableView(frame: .zero, style: .grouped).then { tableView in
        tableView.backgroundColor = .xFAFAFA
        tableView.showsVerticalScrollIndicator = false
        tableView.separatorStyle = .none
        if #available(iOS 11.0, *) {
            tableView.contentInsetAdjustmentBehavior = .never
        }
        tableView.tableHeaderView = self.headerView
        tableView.sectionHeaderHeight = 8
        tableView.sectionFooterHeight = 8
        tableView.register(cellWithClass: CancellationChecklistItemCell.self)
        tableView.register(headerFooterViewClassWith: CancellationChecklistCornerView.self)
        tableView.dataSource = self
        tableView.delegate = self
    }
    
    let headerView = CancellationChecklistHeaderView()
    
    lazy var bottomView = UIView().then { view in
        view.backgroundColor = .xFAFAFA
        view.addSubviews([self.confirmButton, self.checkbox, self.agreementLabel])
        self.confirmButton.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(16)
            make.trailing.equalToSuperview().offset(-16)
            make.bottom.equalToSuperview().offset(QiPhoneX ? -40 : -16)
            make.height.equalTo(44)
        }
        self.checkbox.snp.makeConstraints { make in
            make.width.height.equalTo(20)
            make.centerY.equalTo(self.agreementLabel)
            make.bottom.equalTo(self.confirmButton.snp.top).offset(-16)
        }
        self.agreementLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview().offset(14)
            make.left.equalTo(self.checkbox.snp.right).offset(8)
        }
    }
    
    lazy var checkbox = UIButton().then { button in
        button.setImage(R.image.cancellationCheckboxNormal(), for: .normal)
        button.setImage(R.image.cancellationCheckboxSelected(), for: .selected)
        button.si.setEnlargeEdge(top: 10, bottom: 10, left: 10, right: 10)
        button.addTarget(self, action: #selector(checkboxStateChanged), for: .touchUpInside)
    }
    
    lazy var agreementLabel = TTTAttributedLabel(frame: .zero).then { label in
        label.font = .xRegular(12)
        label.textColor = .black
        label.text = "申请注销前需阅读并同意《西西弗APP账号注销须知》"
        label.linkAttributes = [NSAttributedString.Key.foregroundColor: UIColor.xDFA450]
        label.activeLinkAttributes = [NSAttributedString.Key.foregroundColor: UIColor.xDFA450]
        label.addLink(to: URL(string: "agreement://")!, with: NSRange(location: 11, length: 14))
        label.delegate = self
    }
    
    lazy var confirmButton = UIButton().then { button in
        button.cornerRadius = 4
        button.si.backgroundColor(UIColor(hex: 0x046626), for: .normal)
        button.titleLabel?.font = .xMedium(14)
        button.setTitleColor(.white, for: .normal)
        button.setTitle("下一步", for: .normal)
        button.addTarget(self, action: #selector(showRetainVC), for: .touchUpInside)
        button.isEnabled = false
    }
    lazy var deleteAlertView = CancellationDeleteAlertView().then { alertView in
        alertView.confirmClosure = { [weak self] in
            self?.viewModel.manualConfirmed.accept(true)
        }
    }
    
    let viewModel = CancellationViewModel()
    let titles = [R.string.localizable.cancellationCheckAccountTitle(), R.string.localizable.cancellationCheckDisputeTitle(),
                  R.string.localizable.cancellationCheckOrderTitle(), R.string.localizable.cancellationCheckAssetsTitle(),
                  R.string.localizable.cancellationCheckLocalTitle()
    ]
    let descriptions = [R.string.localizable.cancellationCheckAccount(), R.string.localizable.cancellationCheckDispute(),
                        R.string.localizable.cancellationCheckOrder(), R.string.localizable.cancellationCheckAssets(),
                        R.string.localizable.cancellationCheckLocal()
    ]
    var rejected = false
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.view.backgroundColor = .white
        self.title = "注销账号"
        self.customNavBarView.backgroundColor = .clear
        self.customNavBarView.titleLabel.textColor = .clear
        self.view.addSubview(self.bottomView)
        self.bottomView.snp.makeConstraints { make in
            make.leading.trailing.bottom.equalToSuperview()
            make.height.equalTo(QiPhoneX ? 136 : 112)
        }
        self.view.insertSubview(self.tableView, belowSubview: self.customNavBarView)
        self.tableView.snp.makeConstraints { make in
            make.leading.top.trailing.equalToSuperview()
            make.bottom.equalTo(self.bottomView.snp.top)
        }
        if self.rejected && !self.viewModel.rejectionPresented {
            let alertView = CommonAlertView(title: "您的上次注销申请被驳回，如需注销请重新申请。", message: nil)
            alertView.actions = [CommonAlertAction(title: "我知道了", handler: { [weak self] in
                self?.viewModel.rejectionPresented = true
            })]
            alertView.show()
        }
        self.bind()
    }
    
    func bind() {
        Observable.combineLatest(
            self.viewModel.agreementConfirmed, self.viewModel.manualConfirmed
        ).map({ $0 && $1 }).subscribe(onNext: { [weak self] localConfirmed in
            guard let self = self else { return }
            self.confirmButton.isEnabled = localConfirmed && self.viewModel.checklist.value.passed
        }).disposed(by: self.rx.disposeBag)
        
        self.viewModel.manualConfirmed.skip(1).subscribe(onNext: { [weak self] _ in
            self?.tableView.reloadData()
        }).disposed(by: self.rx.disposeBag)
        
        self.viewModel.checklist.skip(1).subscribe(onNext: { [weak self] _ in
            self?.tableView.reloadData()
        }).disposed(by: self.rx.disposeBag)
        
        self.viewModel.retainItems.skip(1).subscribe(onNext: { retainItems in
            if retainItems.hasContent || retainItems.valueCardExists {
//                let retainVC = CancellationRetainVC()
//                retainVC.retainItems = retainItems
//                self.navigationController?.pushViewController(retainVC, animated: true)
                if let jsonString = retainItems.toJSONString() {
                    routeToURL(SiSYPHEURLPathMap.routeLogoutAccount2Retain.rawValue, ["retainItems": jsonString])
                }
            } else {
                routeToURL(SiSYPHEURLPathMap.routeLogoutAccount2Reason.rawValue)
//                self.navigationController?.pushViewController(CancellationSubmitVC(), animated: true)
            }
        }).disposed(by: self.rx.disposeBag)
        
        self.viewModel.fetchCancellationChecklist()
    }
    
    @objc func checkboxStateChanged() {
        self.checkbox.isSelected = !self.checkbox.isSelected
        self.viewModel.agreementConfirmed.accept(self.checkbox.isSelected)
    }
    
    @objc func showRetainVC() {
        self.viewModel.fetchRetainItems()
    }
}

extension CancellationChecklistVC: UITableViewDataSource, UITableViewDelegate {
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return self.titles.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: CancellationChecklistItemCell.self)
        var passed = false
        if indexPath.row == self.titles.count - 1 {
            passed = self.viewModel.manualConfirmed.value
        } else {
            let checklist = self.viewModel.checklist.value
            switch indexPath.row {
            case 0:
                passed = checklist.accountIsSafe
            case 1:
                passed = checklist.disputeIsPass
            case 2:
                passed = checklist.orderIsClear
            case 3:
                passed = checklist.storedValueCardIsClear
            default:
                break
            }
        }
        cell.config(
            title: self.titles[indexPath.row],
            description: self.descriptions[indexPath.row],
            passed: passed,
            enableManualConfirm: indexPath.row == self.titles.count - 1
        )
        return cell
    }
    
    func tableView(_ tableView: UITableView, willDisplay cell: UITableViewCell, forRowAt indexPath: IndexPath) {
        self.tableView.sendSubviewToBack(self.headerView)
    }
    
    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        let header = tableView.dequeueReusableHeaderFooterView(withClass: CancellationChecklistCornerView.self)
        header.position = .top
        return header
    }
    
    func tableView(_ tableView: UITableView, viewForFooterInSection section: Int) -> UIView? {
        let footer = tableView.dequeueReusableHeaderFooterView(withClass: CancellationChecklistCornerView.self)
        footer.position = .bottom
        return footer
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        if indexPath.row == self.titles.count - 1 {
            self.deleteAlertView.confirmed = self.viewModel.manualConfirmed.value
            self.deleteAlertView.show()
        }
    }
    
    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        self.headerView.update(scrollView.contentOffset)
        let threshold = CancellationChecklistHeaderView.frame.height - QHeightNavigation - QHeightStatus
        let alpha = min(1, max(0, scrollView.contentOffset.y / threshold))
        self.customNavBarView.backgroundColor = .xWhite(alpha)
        self.customNavBarView.titleLabel.textColor = .xBlack(alpha)
    }
}

extension CancellationChecklistVC: TTTAttributedLabelDelegate {
    func attributedLabel(_ label: TTTAttributedLabel!, didSelectLinkWith url: URL!) {
        if url.absoluteString == "agreement://" {
            let webVC = QWebVC()
            webVC.naviTitle = R.string.localizable.userCancelAcountTitle()
            webVC.urlString = QWebUrl.logoutAgreement
            self.navigationController?.pushViewController(webVC, animated: true)
        }
    }
}
