//
//  PersonalDataVC.swift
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

class PersonalDataVC: SBaseViewController {
    var titleDataArray = ["昵称", "性别", "年龄", "城市", "头像", "个人主页\n背景图", "个人简介"]
    var contentDataArray = [String]()

    lazy var settingTableView = UITableView(frame: .zero, style: .plain).then { (tableView) in
        tableView.si.tableViewDefault()
        tableView.backgroundColor = .xFAFAFA
        tableView.separatorStyle = .none
        if #available(iOS 15.0, *) {
            tableView.sectionHeaderTopPadding = 0
        }
        tableView.dataSource = self
        tableView.delegate = self
        tableView.contentInset = UIEdgeInsets.init(top: 12, left: 0, bottom: 0, right: 0)
        tableView.register(cellWithClass: SettingPersionalDataSubtitleCell.self)
    }

    override func viewDidLoad() {
        super.viewDidLoad()
        self.pageViewName = "个人资料"
        contentDataArray = [SiSYPHEAuth.userModel?.nickName ?? "",
                            SiSYPHEAuth.userModel?.accountResponse?.gender?.displayText ?? "",
                            SiSYPHEAuth.userModel?.accountResponse?.birthDate?.date?.brief ?? "未知",
                            SiSYPHEAuth.userModel?.accountResponse?.cityName ?? "未知",
                            SiSYPHEAuth.userModel?.avatarUrl ?? "",
                            PersonalInfo.instance.backgroundImg ?? "",
                            PersonalInfo.instance.brief]
        self.viewLayout()
    }

    func viewLayout() {
        self.view.backgroundColor = .xFAFAFA
        self.customTitle = "个人资料"
        self.view.addSubview(self.settingTableView)
        self.settingTableView.snp.makeConstraints { (maker) in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(NavBarHeight)
        }
    }
}

extension PersonalDataVC: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return titleDataArray.count
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: SettingPersionalDataSubtitleCell.self)
        cell.seperator.isHidden = indexPath.row == self.tableView(tableView, numberOfRowsInSection: indexPath.section) - 1
        cell.titleLabel.text = titleDataArray[indexPath.row]
        cell.subtitleLabel.text = contentDataArray[indexPath.row]
        return cell
    }

    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        let text = contentDataArray[indexPath.row]
        if text.count > 0 {
            return UITableView.automaticDimension
        }else{
            if indexPath.row == 5 {
                return 86
            }else{
                return 62
            }
        }
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        var text = ""
        text = contentDataArray[indexPath.row]
        if text.count > 0 {
            let pastboard = UIPasteboard.general
            pastboard.string = text
            QToast(message: "拷贝成功")
        }
    }
}


