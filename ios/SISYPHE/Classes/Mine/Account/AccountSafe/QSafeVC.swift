//
//  QSafeVC.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/6.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//


import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUrlRoutes

import UIKit
import RxCocoa
import SnapKit
import SwifterSwift
import Then

class QSafeVC: SBaseViewController {
    
    enum SafeItem {
        case password, mobile, wechat, apple
        
        var title: String {
            switch self {
            case .password:
                return R.string.localizable.safeModifyPassword()
            case .mobile:
                return R.string.localizable.safeModifyMobile()
            case .wechat:
                return R.string.localizable.safeBindWeixin()
            case .apple:
                return R.string.localizable.safeBindApple()
            }
        }
    }
    
    lazy var tableView = UITableView(frame: .zero, style: .grouped).then { tableView in
        tableView.si.tableViewDefault()
        tableView.backgroundColor = .xFAFAFA
        tableView.separatorStyle = .none
        tableView.tableHeaderView = UIView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 0.5))
        tableView.tableFooterView = UIView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 0.5))
        tableView.rowHeight = 58
        tableView.register(cellWithClass: QSafeTableCell.self)
        tableView.register(headerFooterViewClassWith: SettingSectionHeaderView.self)
        tableView.dataSource = self
        tableView.delegate = self
    }
    
    let items: [SafeItem] = {
        var array: [SafeItem] = [.mobile, .wechat]
#if DEBUG
        array.insert(.password, at: 0)
#else
        let info = SiSYPHEAuth.userModel?.accountResponse
        let passwordSetted = info?.passwordState == SiSYPHEAuth.UserModel.Account.PassWordState.setted
        if passwordSetted {
            array.insert(.password, at: 0)
        }
#endif
        if #available(iOS 13.0, *) {
            array.append(.apple)
        }
        return array
    }()
    

    let viewModel = QSafeViewModel()
    let cancellationViewModel = CancellationViewModel()
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.customTitle = R.string.localizable.settingSafeTitle()
        self.view.addSubview(self.tableView)
        self.tableView.snp.makeConstraints { make in
            make.leading.trailing.bottom.equalToSuperview()
            make.top.equalTo(self.customNavBarView.snp.bottom)
        }
        self.viewModel.refreshObject.subscribe(onNext: { [weak self] _ in
            self?.tableView.reloadData()
        }).disposed(by: self.rx.disposeBag)
        self.cancellationViewModel.status.subscribe(onNext: { status in
            switch status {
            case .none, .reject, .revoke:
                routeToURL(SiSYPHEURLPathMap.routeLogoutAccount.rawValue, ["isRejected": status == .reject])
            case .waiting:
                routeToURL(SiSYPHEURLPathMap.routeLogoutAccount2Successfully.rawValue)
            case .success:
                CommonAlertView.exp_show("账号已被系统注销", nil, nil, "关闭") { (confirm) in
                    SiSYPHEAuth.logout()
                }
            }
        }).disposed(by: self.rx.disposeBag)
    }

    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        self.tableView.reloadData()
    }

    func showConfirmUnbindAlert(thirdPart: SiSYPHEAuth.ThirdParty) {
        let content = "是否确认解绑\(thirdPart == .wechat ? "微信" : "苹果")"
        let alertView = QTwoBtnAlert(content: content) { [weak self] in
            guard let self = self else { return }
            if thirdPart == .wechat {
                self.viewModel.unbindWechat()
            } else {
                self.viewModel.unbindApple()
            }
        }
        alertView.show()
    }
}

extension QSafeVC: UITableViewDataSource, UITableViewDelegate {
    
    func numberOfSections(in tableView: UITableView) -> Int {
        return 3
    }
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return section == 1 ? self.items.count : 1
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: QSafeTableCell.self)
        if indexPath.section == 0 {
            cell.titleLabel.text = "账号实名认证"
            cell.separator.isHidden = true
            if SiSYPHEAuth.realNameAuthentication {
                cell.describeLabel.textColor = .x333333
                cell.describeLabel.text = "已认证"
            } else {
                cell.describeLabel.textColor = .xC1C1C1
                cell.describeLabel.text = "未实名"
            }
        } else if indexPath.section == 1 {
            let item = self.items[indexPath.row]
            cell.titleLabel.text = item.title
            cell.separator.isHidden = indexPath.item == 3
            switch item {
            case .password:
                let info = SiSYPHEAuth.userModel?.accountResponse
                if info?.passwordState == .setted {
                    cell.describeLabel.textColor = .x333333
                    cell.describeLabel.text = "已设置"
                } else {
                    cell.describeLabel.textColor = .xC1C1C1
                    cell.describeLabel.text = "未设置"
                }
            case .mobile:
                cell.describeLabel.textColor = .x333333
                cell.describeLabel.text = "\(SiSYPHEAuth.areaCode.displayText) \(SiSYPHEAuth.encryptedMobile)"
            case .wechat:
                let statusString = SiSYPHEAuth.bindWechat ? R.string.localizable.safeBindEnd() : R.string.localizable.safeBindBegin()
                cell.describeLabel.textColor = SiSYPHEAuth.bindWechat ? .x333333 : .xC1C1C1
                cell.describeLabel.text = statusString
            case .apple:
                let statusString = SiSYPHEAuth.bindApple ? R.string.localizable.safeBindEnd() : R.string.localizable.safeBindBegin()
                cell.describeLabel.textColor = SiSYPHEAuth.bindApple ? .x333333 : .xC1C1C1
                cell.describeLabel.text = statusString
            }
        } else {
            cell.titleLabel.text = "注销账号"
            cell.describeLabel.text = ""
            cell.separator.isHidden = true
        }
        return cell
    }
    
    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        let header = tableView.dequeueReusableHeaderFooterView(withClass: SettingSectionHeaderView.self)
        if section == 0 {
            header.titleLabel.text = "实名认证"
        } else if section == 1 {
            header.titleLabel.text = "账号"
        } else {
            header.titleLabel.text = "安全"
        }
        return header
    }
    
    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        return 40
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        if indexPath.section == 0 {
            let realNameVC = RealNameVC()
            self.navigationController?.pushViewController(realNameVC, animated: true)
        } else if indexPath.section == 1 {
            let item = self.items[indexPath.row]
            switch item {
            case .password:
                routeToURL(SiSYPHEURLPathMap.routeModifyPasswordVC.rawValue)
            case .mobile:
                routeToURL(SiSYPHEURLPathMap.routeModifyMobileVC.rawValue)
            case .wechat:
                if SiSYPHEAuth.bindWechat {
                    self.showConfirmUnbindAlert(thirdPart: .wechat)
                } else {
                    self.viewModel.bindWechat()
                }
            case .apple:
                if SiSYPHEAuth.bindApple {
                    self.showConfirmUnbindAlert(thirdPart: .apple)
                } else {
                    self.viewModel.bindApple()
                }
            }
        } else {
            self.cancellationViewModel.fetchCancellationStatus()
        }
    }
}
