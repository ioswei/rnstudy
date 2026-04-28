//
//  PersonalDownloadView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2022/1/20.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import UIKit
import RxCocoa
import SnapKit
import SwifterSwift
import Then
import CoreLocation
import AVFoundation
import Photos

class PersonalDownloadView: UIView {
    var titleDataArray = ["昵称", "性别", "年龄", "城市", "头像", "个人主页\n背景图", "个人简介"]
    var contentDataArray = [String]()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .white
        contentDataArray = [SiSYPHEAuth.userModel?.nickName ?? "",
                                SiSYPHEAuth.userModel?.accountResponse?.gender?.displayText ?? "",
                                SiSYPHEAuth.userModel?.accountResponse?.birthDate?.date?.brief ?? "未知",
                                SiSYPHEAuth.userModel?.accountResponse?.cityName ?? "未知",
                                SiSYPHEAuth.userModel?.avatarUrl ?? "",
                                PersonalInfo.instance.backgroundImg ?? "",
                            PersonalInfo.instance.brief.replacingOccurrences(of: "\r", with: " ").replacingOccurrences(of: "\n", with: " ")]
        self.viewLayout()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func viewLayout() {
        self.addSubview(self.backImageView)
        self.backImageView.snp.makeConstraints { make in
            make.top.right.equalToSuperview()
        }
        self.addSubview(self.settingTableView)
        self.settingTableView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
    }

    lazy var backImageView = UIImageView().then { view in
        view.image = R.image.personal_download_logo()
    }

    lazy var settingTableView = UITableView(frame: .zero, style: .grouped).then { (tableView) in
        tableView.si.tableViewDefault()
        tableView.backgroundColor = .clear
        tableView.separatorStyle = .none
        if #available(iOS 15.0, *) {
            tableView.sectionHeaderTopPadding = 0
        }
        tableView.dataSource = self
        tableView.delegate = self
        tableView.contentInset = UIEdgeInsets.init(top: 0, left: 0, bottom: 0, right: 0)
        tableView.register(cellWithClass: SettingPersionalDataSubtitleCell.self)
    }
}

extension PersonalDownloadView: UITableViewDataSource, UITableViewDelegate {
    func numberOfSections(in tableView: UITableView) -> Int {
        return 2
    }

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        if section == 0 {
            return titleDataArray.count
        } else {
            return 4
        }
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: SettingPersionalDataSubtitleCell.self)
        cell.backgroundColor = .clear
        cell.contentView.backgroundColor = .clear
        cell.seperator.isHidden = true
        cell.isDownLoad = true
        
        if indexPath.section == 0 {
            cell.titleLabel.text = titleDataArray[indexPath.row]
            cell.subtitleLabel.text = contentDataArray[indexPath.row]
        } else {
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
        return cell
    }

    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        if section == 0 {
            return 70
        }
        return 80
    }

    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        if indexPath.section == 1 {
            return 48
        } else {
            let text = contentDataArray[indexPath.row]
            if text.count > 0 {
                return UITableView.automaticDimension
            }else{
                if indexPath.row == 5 {
                    return 70
                }else{
                    return 48
                }
            }
        }
    }

    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        let headerView = UIView()
        headerView.backgroundColor = .clear
        let titleLabel  = UILabel()
        titleLabel.font = .xSemibold(20)
        titleLabel.textAlignment = .left
        titleLabel.textColor = .black
        headerView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.bottom.equalTo(-19)
        }
        if section == 0 {
            titleLabel.text = "个人资料"
        } else {
            titleLabel.text = "设备信息"
        }
        return headerView
    }

    func tableView(_ tableView: UITableView, heightForFooterInSection section: Int) -> CGFloat {
        return 0.1
    }
}



