//
//  PersonalInfoVC.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2022/1/20.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import var SiSYPHEBase.NavBarHeight

import UIKit
import RxCocoa
import SnapKit
import SwifterSwift
import Then
import CoreLocation
import AVFoundation
import Photos

class PersonalInfoVC: SBaseViewController {

    lazy var settingTableView = UITableView(frame: .zero, style: .grouped).then { (tableView) in
        tableView.si.tableViewDefault()
        tableView.backgroundColor = .xFAFAFA
        tableView.separatorStyle = .none
        tableView.rowHeight = 62
        if #available(iOS 15.0, *) {
            tableView.sectionHeaderTopPadding = 0
        }
        tableView.dataSource = self
        tableView.delegate = self
        tableView.contentInset = UIEdgeInsets.init(top: 12, left: 0, bottom: 0, right: 0)
        tableView.register(cellWithClass: SettingDisclosureCell.self)
    }

    override func viewDidLoad() {
        super.viewDidLoad()
        self.pageViewName = "个人信息查询"
        self.viewLayout()
    }

    func viewLayout() {
        self.view.backgroundColor = .xFAFAFA
        self.customTitle = "个人信息查询"
        self.view.addSubview(self.settingTableView)
        self.settingTableView.snp.makeConstraints { (maker) in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(NavBarHeight)
        }
    }
}

extension PersonalInfoVC: UITableViewDataSource, UITableViewDelegate {

    func numberOfSections(in tableView: UITableView) -> Int {
        return 2
    }

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        if section == 0 {
            return 2
        } else {
            return 1
        }
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: SettingDisclosureCell.self)
        if indexPath.section == 0 {
            if indexPath.row == 0 {
                cell.titleLabel.text = "个人资料"
                cell.seperator.isHidden = false
            } else {
                cell.titleLabel.text = "当前设备信息"
                cell.seperator.isHidden = true
            }
        } else {
            cell.seperator.isHidden = true
            cell.titleLabel.text = "个人信息下载"
        }
        return cell
    }

    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        return 0.01
    }

    func tableView(_ tableView: UITableView, heightForFooterInSection section: Int) -> CGFloat {
        return 8
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        if indexPath.section == 0 {
            if indexPath.row == 0 {
                self.navigationController?.pushViewController(PersonalDataVC(), animated: true)
            } else {
                self.navigationController?.pushViewController(DeviceInfoVC(), animated: true)
            }
        } else {
            self.navigationController?.pushViewController(PersonalDownloadVC(), animated: true)
        }
    }
}

