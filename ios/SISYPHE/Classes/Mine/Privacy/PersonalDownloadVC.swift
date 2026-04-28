//
//  PersonalDownloadVC.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2022/1/20.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QWidthScreen

import UIKit

import RxCocoa
import SnapKit
import SwifterSwift
import Then
import CoreLocation
import AVFoundation
import Photos
import SiSYPHEUIKit

class PersonalDownloadVC: SBaseViewController {

    lazy var settingTableView = UITableView(frame: .zero, style: .grouped).then { (tableView) in
        tableView.si.tableViewDefault()
        tableView.backgroundColor = .xFAFAFA
        tableView.separatorStyle = .none
        if #available(iOS 15.0, *) {
            tableView.sectionHeaderTopPadding = 0
        }
        tableView.dataSource = self
        tableView.delegate = self
        tableView.contentInset = UIEdgeInsets.init(top: 0, left: 0, bottom: 0, right: 0)
        tableView.register(cellWithClass: SettingDisclosureCell.self)
        tableView.register(cellWithClass: SettingPersonalDownloadTopCell.self)
        self.footerView.frame = CGRect.init(x: 0, y: 0, width: QWidthScreen, height: 40+44)
        tableView.tableFooterView = self.footerView
    }

    lazy var footerView = UIView().then { view in
        view.backgroundColor = .clear
        view.addSubview(self.downloadButton)

        self.downloadButton.snp.makeConstraints { maker in
            maker.centerX.equalToSuperview()
            maker.width.equalTo(QWidthScreen-32)
            maker.height.equalTo(44)
            maker.bottom.equalToSuperview()
        }
    }

    lazy var downloadButton = UIButton().then { (button) in
        button.cornerRadius = 4
        button.titleLabel?.font = .xMedium(14)
        button.si.backgroundColor(UIColor(hex: 0x046626)!, for: .normal)
        button.setTitle("下载个人信息图片", for: .normal)
        button.setTitleColor(.white, for: .normal)
    }

    override func viewDidLoad() {
        super.viewDidLoad()
        self.pageViewName = "个人信息下载"
        self.viewLayout()
    }

    func viewLayout() {
        self.view.backgroundColor = .xFAFAFA
        self.customTitle = "个人信息下载"
        self.view.addSubview(self.settingTableView)
        self.settingTableView.snp.makeConstraints { (maker) in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(NavBarHeight)
        }
        self.downloadButton.rx.tap.subscribe(onNext: { [weak self](_) in
            guard let self = self else { return }
            DispatchQueue.main.async {
                let downloadView = PersonalDownloadView()
                downloadView.frame = CGRect.init(x: 0, y: 0, width: QWidthScreen, height: 812)
                self.view.addSubview(downloadView)
                if let image = downloadView.si.screenshotContainsBlurEffect() {
                    downloadView.removeFromSuperview()
                    UIImageWriteToSavedPhotosAlbum(image, self, #selector(self.save(image:didFinishSavingWithError:contextInfo:)), nil)
                }
            }
        }).disposed(by: self.rx.disposeBag)
    }

    @objc func save(image: UIImage, didFinishSavingWithError: NSError?, contextInfo: AnyObject) {
        if didFinishSavingWithError == nil {
            SIToast.makeToast("个人信息图片已保存至相册")
        } else {
            SIToast.makeToast("个人信息图片保存至相册失败", .failure)
        }
    }
}

extension PersonalDownloadVC: UITableViewDataSource, UITableViewDelegate {

    func numberOfSections(in tableView: UITableView) -> Int {
        return 2
    }

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        if section == 0 {
            return 1
        } else {
            return 2
        }
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        if indexPath.section == 1 {
            let cell = tableView.dequeueReusableCell(withClass: SettingDisclosureCell.self)
            cell.disclosure.isHidden = true
            if indexPath.row == 0 {
                cell.titleLabel.text = "个人资料"
                cell.seperator.isHidden = false
            } else {
                cell.titleLabel.text = "当前设备信息"
                cell.seperator.isHidden = true
            }
            return cell
        } else {
            let cell = tableView.dequeueReusableCell(withClass: SettingPersonalDownloadTopCell.self)
            return cell
        }
    }

    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        if section == 1 {
            return 40
        }
        return 0.01
    }

    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        if indexPath.section == 1 {
            return 62
        } else {
            return UITableView.automaticDimension
        }
    }

    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        if section == 1 {
            let headerView = UIView()
            headerView.backgroundColor = .xFAFAFA

            let titleLabel  = UILabel()
            titleLabel.text = "下载的图片包含信息"
            titleLabel.font = .xRegular(12)
            titleLabel.textAlignment = .left
            titleLabel.textColor = .x7A7A7A
            headerView.addSubview(titleLabel)
            titleLabel.snp.makeConstraints { make in
                make.left.equalTo(16)
                make.centerY.equalToSuperview()
            }
            return headerView
        }
        return nil
    }

    func tableView(_ tableView: UITableView, heightForFooterInSection section: Int) -> CGFloat {
        return 0.1
    }
}


