//
//  DeviceInfoVC.swift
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

class DeviceInfoVC: SBaseViewController {

    lazy var settingTableView = UITableView(frame: .zero, style: .plain).then { (tableView) in
        tableView.si.tableViewDefault()
        tableView.backgroundColor = .xFAFAFA
        tableView.separatorStyle = .none
        if #available(iOS 15.0, *) {
            tableView.sectionHeaderTopPadding = 0
        }
        tableView.dataSource = self
        tableView.delegate = self
        tableView.rowHeight = 62
        tableView.contentInset = UIEdgeInsets.init(top: 12, left: 0, bottom: 0, right: 0)
        tableView.register(cellWithClass: SettingPersionalDataSubtitleCell.self)
    }

    override func viewDidLoad() {
        super.viewDidLoad()
        self.pageViewName = "当前设备信息"
        self.viewLayout()
    }

    func viewLayout() {
        self.view.backgroundColor = .xFAFAFA
        self.customTitle = "当前设备信息"
        self.view.addSubview(self.settingTableView)
        self.settingTableView.snp.makeConstraints { (maker) in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(NavBarHeight)
        }
    }
}

extension DeviceInfoVC: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return 4
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: SettingPersionalDataSubtitleCell.self)
        cell.seperator.isHidden = indexPath.row == self.tableView(tableView, numberOfRowsInSection: indexPath.section) - 1
        cell.subtitleLabel.textAlignment = .right
        switch indexPath.row {
        case 0:
            cell.titleLabel.text = "设备型号"
            cell.subtitleLabel.text = UIDevice.jk_platformString()
        case 1:
            cell.titleLabel.text = "操作系统名称"
            cell.subtitleLabel.text = "iOS"
        case 2:
            cell.titleLabel.text = "操作系统版本"
            cell.subtitleLabel.text = QInfo.systemVersion
        case 3:
            cell.titleLabel.text = "应用软件版本"
            cell.subtitleLabel.text = QInfo.currentVersion
        default:
            break
        }
        return cell
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        var text = ""
        switch indexPath.row {
        case 0:
            text = UIDevice.jk_platformString()
        case 1:
            text = "iOS"
        case 2:
            text = QInfo.systemVersion
        case 3:
            text = QInfo.currentVersion ?? ""
        default:
            break
        }
        if text.count > 0 {
            let pastboard = UIPasteboard.general
            pastboard.string = text
            QToast(message: "拷贝成功")
        }
    }
}



