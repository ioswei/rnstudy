//
//  GeneralVideoSettingVC.swift
//  SISYPHE
//
//  Created by sy.best on 2023/9/21.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import var SiSYPHEBase.NavBarHeight
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QWidthScreen
import UIKit

class GeneralVideoSettingVC: SBaseViewController {
    let titles: [PlayType] = [PlayType.ALL, PlayType.WIFI, PlayType.CLOSE]

    lazy var settingTableView = UITableView(frame: .zero, style: .grouped).then { tableView in
        tableView.si.tableViewDefault()
        tableView.backgroundColor = .xFAFAFA
        tableView.separatorStyle = .none
        tableView.tableHeaderView = UIView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 0.5))
        tableView.rowHeight = 62
        tableView.dataSource = self
        tableView.delegate = self
        tableView.register(cellWithClass: GeneralVideoSettingCell.self)
    }

    override func viewDidLoad() {
        super.viewDidLoad()
        pageViewName = "视频自动播放设置"
        viewLayout()
        bind()
    }

    func viewLayout() {
        view.backgroundColor = .xFAFAFA
        customTitle = "视频自动播放设置"
        view.addSubview(settingTableView)
        settingTableView.snp.makeConstraints { maker in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(NavBarHeight + 8)
        }
    }

    func bind() {
    }
}

extension GeneralVideoSettingVC: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return titles.count
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: GeneralVideoSettingCell.self)
        cell.titleLabel.text = titles[indexPath.row].showTitle
        cell.seperator.isHidden = indexPath.row == titles.count - 1
        cell.disclosure.isHidden = titles[indexPath.row] == UserConfigurationData.instance.videoAutoPlayType ? false : true
        return cell
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        tableView.deselectRow(at: indexPath, animated: false)
        if titles[indexPath.row] == UserConfigurationData.instance.videoAutoPlayType {
            return
        }
        UserConfigurationData.updteConfig(kVideoAutoPlayType, titles[indexPath.row].rawValue) { _ in
            tableView.reloadData()
        }
    }
}

/// cell
class GeneralVideoSettingCell: BaseCell {
    let seperator = UIView()

    let titleLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .black
    }

    let disclosure = UIImageView(image: R.image.video_auto_play_s())

    override func viewLayout() {
        contentView.backgroundColor = .white
        seperator.backgroundColor = UIColor(hex: 0xF0F0F0)!
        contentView.addSubviews([titleLabel, disclosure, seperator])
        titleLabel.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(16)
            maker.centerY.equalToSuperview()
        }

        disclosure.snp.makeConstraints { maker in
            maker.trailing.equalToSuperview().offset(-16)
            maker.centerY.equalToSuperview()
        }

        seperator.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(16)
            maker.trailing.equalToSuperview().offset(-16)
            maker.bottom.equalToSuperview()
            maker.height.equalTo(0.5)
        }
    }
}
