//
//  RealNameVC.swift
//  SISYPHE
//
//  Created by trimaximus on 2022/4/18.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QWidthScreen

import UIKit
import Then
import RxCocoa
import SnapKit
import SwifterSwift


class RealNameVC: SBaseViewController {
    
    lazy var tableView = UITableView(frame: .zero, style: .grouped).then { tableView in
        tableView.si.tableViewDefault()
        tableView.backgroundColor = .xFAFAFA
        tableView.separatorStyle = .none
        tableView.sectionHeaderHeight = 12
        if #available(iOS 15.0, *) {
            tableView.sectionHeaderTopPadding = 0
        }
        tableView.rowHeight = 64
        tableView.tableHeaderView = self.headerView
        tableView.tableFooterView = self.footerView
        tableView.register(cellWithClass: RealNameItemCell.self)
        tableView.dataSource = self
        tableView.delegate = self
    }
    
    lazy var headerView = UIView().then { view in
        let textHeight = NSString(
            string: R.string.localizable.settingRealNameHeader()
        ).boundingRect(
            with: CGSize(width: QWidthScreen - 64, height: .greatestFiniteMagnitude),
            options: [.usesFontLeading, .usesLineFragmentOrigin],
            attributes: [.font: UIFont.xRegular(11)], context: nil
        ).size.height
        view.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: textHeight + 36)
        let borderView = UIView()
        borderView.backgroundColor = UIColor(hex: 0xFBF5EF)
        borderView.cornerRadius = 4
        borderView.borderColor = .xDFA450
        borderView.borderWidth = 0.5
        view.addSubview(borderView)
        borderView.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(16)
            make.trailing.equalToSuperview().offset(-16).priority(.high)
            make.top.equalToSuperview().offset(12)
            make.height.equalTo(textHeight + 12)
        }
        let icon = UIImageView(
            image: R.image.ic_adress_tips()?.si.imageWithTintColor(color: .xDFA450)
        )
        borderView.addSubview(icon)
        icon.snp.makeConstraints { make in
            make.width.height.equalTo(13)
            make.top.equalToSuperview().offset(7.5)
            make.leading.equalToSuperview().offset(8)
        }
        let label = UILabel()
        label.font = .xRegular(11)
        label.textColor = .xDFA450
        label.numberOfLines = 0
        label.text = R.string.localizable.settingRealNameHeader()
        borderView.addSubview(label)
        label.snp.makeConstraints { make in
            make.left.equalTo(icon.snp.right).offset(5)
            make.top.equalToSuperview().offset(6)
            make.trailing.equalToSuperview().offset(-6)
        }
    }
    
    lazy var footerView = UIView().then { view in
        view.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: 54)
        let button = UIButton()
        button.titleLabel?.font = .xRegular(12)
        button.setTitleColor(.xDFA450, for: .normal)
        button.setTitle("《西西弗APP实名须知》", for: .normal)
        button.addTarget(self, action: #selector(showProtocol), for: .touchUpInside)
        view.addSubview(button)
        button.snp.makeConstraints { make in
            make.center.equalToSuperview()
        }
    }
    
    private var submitView: RealNameSubmitView?
    
    let viewModel = RealNameViewModel()

    override func viewDidLoad() {
        super.viewDidLoad()
        self.view.backgroundColor = .white
        self.customTitle = "账号实名认证"
        self.view.addSubview(self.tableView)
        self.tableView.snp.makeConstraints { make in
            make.leading.trailing.bottom.equalToSuperview()
            make.top.equalTo(self.customNavBarView.snp.bottom)
        }
        if SiSYPHEAuth.realNameAuthentication {
            self.viewModel.loadAuthenticationInfo()
        }
        self.bind()
    }
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        self.tableView.reloadData()
    }
    
    func bind() {
        self.viewModel.realNameRelay.skip(1).subscribe(onNext: { [weak self] _ in
            self?.tableView.reloadData()
            self?.submitView?.dismiss()
            self?.submitView = nil
        }).disposed(by: self.rx.disposeBag)
    }
    
    @objc private func showProtocol() {
        let webVC = QWebVC()
        webVC.naviTitle = "《西西弗APP实名须知》"
        webVC.urlString = QWebUrl.realName
        self.navigationController?.pushViewController(webVC, animated: true)
    }

}

extension RealNameVC: UITableViewDataSource, UITableViewDelegate {
    
    func numberOfSections(in tableView: UITableView) -> Int {
        if SiSYPHEAuth.realNameAuthentication {
            return 2
        } else {
            return 1
        }
    }
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        if SiSYPHEAuth.realNameAuthentication {
            return section == 0 ? 3 : 2
        } else {
            return 1
        }
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: RealNameItemCell.self)
        let numberOfRows = self.tableView(tableView, numberOfRowsInSection: indexPath.section)
        cell.separator.isHidden = indexPath.row == numberOfRows - 1
        if indexPath.section == 0 {
            if SiSYPHEAuth.realNameAuthentication {
                cell.arrow.isHidden = true
                cell.descriptionLabel.isHidden = false
                let info = self.viewModel.realNameRelay.value
                switch indexPath.row {
                case 0:
                    cell.titleLabel.text = "实名方式"
                    cell.descriptionLabel.text = info.method?.description ?? ""
                case 1:
                    cell.titleLabel.text = "实名人姓名"
                    cell.descriptionLabel.text = info.realName ?? ""
                case 2:
                    cell.titleLabel.text = "实名人证件号"
                    cell.descriptionLabel.text = info.authCode ?? ""
                default:
                    break
                }
            } else {
                cell.titleLabel.text = "添加实名认证信息"
                cell.descriptionLabel.isHidden = true
                cell.arrow.isHidden = false
            }
        } else {
            cell.descriptionLabel.isHidden = true
            cell.arrow.isHidden = false
            cell.titleLabel.text = indexPath.row == 0 ? "更换实名认证信息" : "删除实名认证信息"
        }
        return cell
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        if indexPath.section == 0 {
            if !SiSYPHEAuth.realNameAuthentication {
                let submitView = RealNameSubmitView()
                submitView.submitClosure = { [weak self] method, name, number in
                    self?.viewModel.authenticate(method: method, name: name, number: number)
                }
                submitView.show(in: self.view)
                self.submitView = submitView
            }
        } else {
            switch indexPath.row {
            case 0:
                let submitView = RealNameSubmitView()
                submitView.submitClosure = { [weak self] method, name, number in
                    self?.viewModel.modifyAuthentication(method: method, name: name, number: number)
                }
                submitView.show(in: self.view)
                self.submitView = submitView
            case 1:
                let deleteVC = RealNameDeleteVC()
                self.navigationController?.pushViewController(deleteVC, animated: true)
            default:
                break
            }
        }
    }
}
