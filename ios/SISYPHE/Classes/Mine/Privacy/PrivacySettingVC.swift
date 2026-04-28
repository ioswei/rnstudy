//
//  PrivacySettingVC.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/12/10.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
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
import Combine

class PrivacySettingVC: SBaseViewController {
    
    lazy var settingTableView = UITableView(frame: .zero, style: .grouped).then { (tableView) in
        tableView.si.tableViewDefault()
        tableView.backgroundColor = .xFAFAFA
        tableView.separatorStyle = .none
        tableView.tableFooterView = self.footerView
        tableView.tableHeaderView = UIView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 0.5))
        tableView.rowHeight = 62
        tableView.dataSource = self
        tableView.delegate = self
        tableView.register(cellWithClass: SettingSwitchCell.self)
        tableView.register(cellWithClass: SettingDisclosureCell.self)
        tableView.register(cellWithClass: SettingSwitchSubtitleCell.self)
        tableView.register(cellWithClass: SettingDisclosureSubtitleCell.self)
        tableView.register(headerFooterViewClassWith: SettingSectionHeaderView.self)
    }
    lazy var footerView = PrivacyProtocolFooterView().then { view in
        view.protocolClosure = { [weak self] in
            let webVC = QWebVC()
            webVC.naviTitle = R.string.localizable.userPrivacyTitle()
            webVC.urlString = QWebUrl.userPrivacy
            self?.navigationController?.pushViewController(webVC, animated: true)
        }
    }
    
    let viewModel = PrivacySettingViewModel()
    
    var remoteNotificationRegistered = false
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.pageViewName = "隐私设置页面"
        self.viewLayout()
        self.bind()
    }
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        self.fetchNotificationSettings()
    }
    
    func viewLayout() {
        self.view.backgroundColor = .xFAFAFA
        self.customTitle = "隐私设置"
        self.view.addSubview(self.settingTableView)
        self.settingTableView.snp.makeConstraints { (maker) in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(NavBarHeight)
        }
        self.view.emptyTapBlock = { [weak self] in
            self?.viewModel.loadPrivacies()
        }
    }
    
    func bind() {
        self.viewModel.resultObject.subscribe(onNext: { [weak self] (action) in
            guard let self = self else { return }
            switch action {
            case .next:
                self.settingTableView.reloadData()
                self.view.si.removeEmptyView()
            case .lost:
                self.view.si.reloadEmptyView(.lost)
                self.view.bringSubviewToFront(self.customNavBarView)
            case .failed:
                self.view.si.reloadEmptyView(.faild)
                self.view.bringSubviewToFront(self.customNavBarView)
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)

        NetwrokMonitor.shared.status.skip(1).subscribe(onNext: { [weak self] (status) in
            guard status == .reachable, let self = self else { return }
            if self.viewModel.settingsGroup.count == 0 {
                self.viewModel.loadPrivacies()
            }
        }).disposed(by: self.rx.disposeBag)
        
        self.viewModel.refreshObject.subscribe(onNext: { [weak self] (index) in
            guard let self = self, let row = index as? Int else { return }
            self.settingTableView.reloadRows(at: [IndexPath(row: row, section: 0)], with: .none)
        }).disposed(by: self.rx.disposeBag)
        
        locationSub = LocationManager.instance.$status.sink(receiveValue: { [weak self] _ in
            self?.settingTableView.reloadData()
        })
        
        self.viewModel.loadPrivacies()
    }
    
    var locationSub: Cancellable?
    
    func fetchNotificationSettings() {
        if #available(iOS 10.0, *) {
            UNUserNotificationCenter.current().getNotificationSettings { [weak self] settings in
                self?.remoteNotificationRegistered = settings.authorizationStatus == .authorized
                DispatchQueue.main.async {
                    self?.settingTableView.reloadData()
                }
            }
        } else {
            self.remoteNotificationRegistered = UIApplication.shared.isRegisteredForRemoteNotifications
        }
    }
}

extension PrivacySettingVC: UITableViewDataSource, UITableViewDelegate {
    
    func numberOfSections(in tableView: UITableView) -> Int {
        if self.viewModel.isPersonalQuery {
            return self.viewModel.settingsGroup.keys.count + 2
        }
        return self.viewModel.settingsGroup.keys.count + 1
    }
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        if section == 0 {
            let privacySettings = self.viewModel.settingsGroup[.privacy]
            return privacySettings?.count ?? 0
        } else if section == 1 {
            let recommendSettings = self.viewModel.settingsGroup[.recommend]
            return recommendSettings?.count ?? 0
        } else if section == 2 {
            return 5
        } else {
            return 1
        }
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        if indexPath.section < self.viewModel.settingsGroup.count {
            if indexPath.section == 0 {
                let cell = tableView.dequeueReusableCell(withClass: SettingSwitchCell.self)
                if let privacySettings = self.viewModel.settingsGroup[.privacy],
                   privacySettings.count > 0 {
                    let model = privacySettings[indexPath.row]
                    cell.itemLabel.text = model.name
                    cell.privacySwitch.isOn = model.able
                    cell.separator.isHidden = indexPath.row == self.tableView(tableView, numberOfRowsInSection: indexPath.section) - 1
                    cell.switchClosure = { [weak self] (switchCell) in
                        guard let self = self else { return }
                        if let index = self.settingTableView.indexPath(for: switchCell)?.row {
                            self.viewModel.updatePrivacy(type: .privacy, atIndex: index)
                        }
                    }
                }
                return cell
            } else {
                let cell = tableView.dequeueReusableCell(withClass: SettingSwitchSubtitleCell.self)
                cell.separator.isHidden = indexPath.row == self.tableView(tableView, numberOfRowsInSection: indexPath.section) - 1
                if let model = self.viewModel.settingsGroup[.recommend]?[indexPath.row] {
                    cell.itemLabel.text = model.name
                    cell.subtitleLabel.text = model.description
                    cell.privacySwitch.isOn = model.able
                    cell.switchClosure = { [weak self] (switchCell) in
                        guard let self = self else { return }
                        if let index = self.settingTableView.indexPath(for: switchCell)?.row {
                            self.viewModel.updatePrivacy(type: .recommend, atIndex: index)
                        }
                    }
                }
                return cell
            }
        } else if indexPath.section == self.viewModel.settingsGroup.count {
            let cell = tableView.dequeueReusableCell(withClass: SettingDisclosureSubtitleCell.self)
            cell.seperator.isHidden = indexPath.row == 4
            switch indexPath.row {
            case 0:
                cell.titleLabel.text = R.string.localizable.privacyLocationTitle()
                cell.subtitleLabel.text = R.string.localizable.privacyLocationDescription()
                let status = self.locationAuthorizationStatus
                let authorized = status == .authorizedWhenInUse || status == .authorizedAlways
                self.config(cell: cell, authorized: authorized)
            case 1:
                cell.titleLabel.text = R.string.localizable.privacyNotificationTitle()
                cell.subtitleLabel.text = R.string.localizable.privacyNotificationDescription()
                var registered = false
                if #available(iOS 10.0, *) {
                    registered = self.remoteNotificationRegistered
                } else {
                    registered = UIApplication.shared.isRegisteredForRemoteNotifications
                }
                self.config(cell: cell, authorized: registered)
            case 2:
                cell.titleLabel.text = R.string.localizable.privacyCameraTitle()
                cell.subtitleLabel.text = R.string.localizable.privacyCameraDescription()
                let status = AVCaptureDevice.authorizationStatus(for: .video)
                self.config(cell: cell, authorized: status == .authorized)
            case 3:
                cell.titleLabel.text = R.string.localizable.privacyMicrophoneTitle()
                cell.subtitleLabel.text = R.string.localizable.privacyMicrophoneDescription()
                let status = AVCaptureDevice.authorizationStatus(for: .audio)
                self.config(cell: cell, authorized: status == .authorized)
            case 4:
                cell.titleLabel.text = R.string.localizable.privacyAlbumTitle()
                cell.subtitleLabel.text = R.string.localizable.privacyAlbumDescription()
                var authorized = false
                let status = self.albumAuthorizationStatus
                if #available(iOS 14.0, *) {
                    authorized = status == .authorized || status == .limited
                } else {
                    authorized = status == .authorized
                }
                self.config(cell: cell, authorized: authorized)
            default:
                break
            }
            return cell
        } else {
            let cell = tableView.dequeueReusableCell(withClass: SettingDisclosureCell.self)
            cell.titleLabel.text = "个人信息查询"
            cell.seperator.isHidden = true
            return cell
        }
    }
    
    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        let header = tableView.dequeueReusableHeaderFooterView(withClass: SettingSectionHeaderView.self)
        if section < self.viewModel.settingsGroup.count {
            if section == 0 {
                if let privacySettings = self.viewModel.settingsGroup[.privacy],
                   privacySettings.count > 0 {
                    header.titleLabel.text = "个人主页"
                    return header
                }
            } else {
                header.titleLabel.text = "推荐管理"
                return header
            }
        } else if section == self.viewModel.settingsGroup.count {
            header.titleLabel.text = "系统权限设置"
            return header
        } else {
            header.titleLabel.text = "个人信息"
            return header
        }
        return nil
    }
    
    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        return 40
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        tableView.deselectRow(at: indexPath, animated: false)
        if indexPath.section < self.viewModel.settingsGroup.count {

        } else if indexPath.section == self.viewModel.settingsGroup.count {
            switch indexPath.row {
            case 0:
                self.setLocationAuthorization()
            case 1:
                self.showApplicationSettings()
            case 2:
                self.setCameraAuthorization()
            case 3:
                self.setMicrophoneAuthorization()
            case 4:
                self.setAlbumAuthorization()
            default:
                break
            }
        } else {
            self.navigationController?.pushViewController(PersonalInfoVC(), animated: true)
        }
    }
    
    private func config(cell: SettingDisclosureSubtitleCell, authorized: Bool) {
        if authorized {
            cell.actionLabel.textColor = .x333333
            cell.actionLabel.text = "已开启"
        } else {
            cell.actionLabel.textColor = UIColor(hex: 0xC1C1C1)
            cell.actionLabel.text = "去设置"
        }
    }
    
    private func showApplicationSettings() {
        if #available(iOS 10.0, *) {
            UIApplication.shared.open(URL(string: UIApplication.openSettingsURLString)!)
        } else {
            UIApplication.shared.openURL(URL(string: UIApplication.openSettingsURLString)!)
        }
    }
    
    var locationAuthorizationStatus: CLAuthorizationStatus {
        if #available(iOS 14.0, *) {
            return LocationManager.instance.locationManager.authorizationStatus
        } else {
            return CLLocationManager.authorizationStatus()
        }
    }
    
    var albumAuthorizationStatus: PHAuthorizationStatus {
        if #available(iOS 14.0, *) {
            return PHPhotoLibrary.authorizationStatus(for: .readWrite)
        } else {
            return PHPhotoLibrary.authorizationStatus()
        }
    }
    
    private func setLocationAuthorization() {
        if self.locationAuthorizationStatus == .notDetermined {
            LocationManager.instance.locationManager.requestWhenInUseAuthorization()
        } else {
            self.showApplicationSettings()
        }
    }
    
    private func setCameraAuthorization() {
        let status = AVCaptureDevice.authorizationStatus(for: .video)
        if status == .notDetermined {
            AVCaptureDevice.requestAccess(for: .video) { [weak self] _ in
                DispatchQueue.main.async {
                    self?.settingTableView.reloadData()
                }
            }
        } else {
            self.showApplicationSettings()
        }
    }
    
    private func setMicrophoneAuthorization() {
        let status = AVCaptureDevice.authorizationStatus(for: .audio)
        if status == .notDetermined {
            AVCaptureDevice.requestAccess(for: .audio) { [weak self] _ in
                DispatchQueue.main.async {
                    self?.settingTableView.reloadData()
                }
            }
        } else {
            self.showApplicationSettings()
        }
    }
    
    private func setAlbumAuthorization() {
        if self.albumAuthorizationStatus == .notDetermined {
            if #available(iOS 14.0, *) {
                PHPhotoLibrary.requestAuthorization(for: .readWrite) { [weak self] _ in
                    DispatchQueue.main.async {
                        self?.settingTableView.reloadData()
                    }
                }
            } else {
                PHPhotoLibrary.requestAuthorization { [weak self] _ in
                    DispatchQueue.main.async {
                        self?.settingTableView.reloadData()
                    }
                }
            }
        } else {
            self.showApplicationSettings()
        }
    }
}
