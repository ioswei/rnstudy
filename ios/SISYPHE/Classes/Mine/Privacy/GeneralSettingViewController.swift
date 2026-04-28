//
//  GeneralSettingViewController.swift
//  SISYPHE
//
//  Created by sy.best on 2023/9/21.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUrlRoutes
import UIKit

class GeneralSettingViewController: SBaseViewController {
    
    lazy var settingTableView = UITableView(frame: .zero, style: .grouped).then { (tableView) in
        tableView.si.tableViewDefault()
        tableView.backgroundColor = .xFAFAFA
        tableView.separatorStyle = .none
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
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.pageViewName = "通用设置"
        self.viewLayout()
        self.bind()
        
    }
    
    override func viewDidAppear(_ animated: Bool) {
        super.viewDidAppear(animated)
        settingTableView.reloadData()
    }
    
    func viewLayout() {
        self.view.backgroundColor = .xFAFAFA
        self.customTitle = "通用设置"
        self.view.addSubview(self.settingTableView)
        self.settingTableView.snp.makeConstraints { (maker) in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(NavBarHeight)
        }
    }
    
    func bind() {
    }
    
    
}


extension GeneralSettingViewController: UITableViewDataSource, UITableViewDelegate {
    
    func numberOfSections(in tableView: UITableView) -> Int {
        return 2
    }
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        if section == 0 {
            return 2
        }
        return 1
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        if indexPath.section == 0 {
            if indexPath.row == 0 {
                let cell = tableView.dequeueReusableCell(withClass: SettingDisclosureCell.self)
                cell.titleLabel.text = "视频自动播放"
                cell.descLabel.text = UserConfigurationData.instance.videoAutoPlayType.showTitle
                cell.seperator.isHidden = false
                return cell
            } else {
                let cell = tableView.dequeueReusableCell(withClass: SettingSwitchCell.self)
                cell.itemLabel.text = "打开视频时默认静音"
                cell.privacySwitch.isOn = UserConfigurationData.instance.isMute
                cell.separator.isHidden = true
                cell.switchClosure = { (switchCell) in
                    UserConfigurationData.updteConfig(kIsMute, "\(switchCell.privacySwitch.isOn)") { model in
                        cell.privacySwitch.isOn = UserConfigurationData.instance.isMute
                    }
                }
                return cell
            }
        } else {
            let cell = tableView.dequeueReusableCell(withClass: SettingSwitchCell.self)
            cell.itemLabel.text = "附近有店时，打开APP自动进入逛店模式"
            cell.privacySwitch.isOn = UserConfigurationData.instance.isOpenShopAround
            cell.separator.isHidden = true
            cell.switchClosure = { (switchCell) in
                UserConfigurationData.updteConfig(kIsOpenShopAround, "\(switchCell.privacySwitch.isOn)") { model in
                    cell.privacySwitch.isOn = UserConfigurationData.instance.isOpenShopAround
                }
            }
            return cell
        }
    }
    
    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        let header = tableView.dequeueReusableHeaderFooterView(withClass: SettingSectionHeaderView.self)
        if section == 0 {
            header.titleLabel.text = "播放设置"
        } else {
            header.titleLabel.text = "逛店设置"
        }
        return header
    }
    
    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        return 40
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        tableView.deselectRow(at: indexPath, animated: false)
        if indexPath.section == 0 && indexPath.row == 0 {
            routeToURL(SiSYPHEURLPathMap.routeGeneralVideoSettingVC.rawValue)
        }
    }
}
