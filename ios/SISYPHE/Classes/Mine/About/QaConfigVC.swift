//
//  QaConfigVC.swift
//  SISYPHE
//
//  Created by AWL on 2020/6/17.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
// ----------------------------------------------- //
//               测试配置项
// ----------------------------------------------- //

import protocol HandyJSON.HandyJSON
import protocol RxSwift.ReactiveCompatible
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QWidthScreen
import UIKit
import SiSYPHENetworkCache


class LocalAdresssModel: NSObject, HandyJSON {
    var index: Int = 0
    var adress: String = ""
    var selected: Bool = false
    required override init() {
    }
}

class QaConfigVC: SBaseViewController {

    // MARK: - Getter
    private lazy var tableView: UITableView = {
        let tableView = UITableView(frame: CGRect.zero, style: .grouped)
        tableView.register(cellWithClass: QaConfigCell.self)
        tableView.register(cellWithClass: UITableViewCell.self)
        tableView.register(cellWithClass: QaConfigAdressTextFiledCell.self)
        tableView.delegate = self
        tableView.dataSource = self
        tableView.separatorStyle = .none
        tableView.si.tableViewDefault()
        #if DEBUG
        tableView.tableHeaderView = self.configTrafficIdView
        #endif
        tableView.backgroundColor = .white
        tableView.tableFooterView = self.footerView
        tableView.showsVerticalScrollIndicator = false
        return tableView
    }()

    var isNeedKillApp = false

    lazy var footerView = UIView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 300)).then {
        view in
        let button = UIButton()
        button.cornerRadius = 4
        button.si.backgroundColor(.xE91331, for: .normal)
        button.titleLabel?.font = .xRegular(14)
        button.setTitleColor(.white, for: .normal)
        button.setTitle("清除接口缓存", for: .normal)
        button.rx.tap.subscribe(onNext: { _ in
            SiSYPHENetworkCache.clearAllCaches()
            QToast(message: "清除接口缓存成功")
        }).disposed(by: self.rx.disposeBag)
        view.addSubview(button)
        button.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(16)
            maker.trailing.equalToSuperview().offset(-16)
            maker.height.equalTo(44)
            maker.centerY.equalToSuperview()
        }
        
        let statndardButton = UIButton()
        statndardButton.cornerRadius = 4
        statndardButton.si.backgroundColor(.xE91331, for: .normal)
        statndardButton.titleLabel?.font = .xRegular(14)
        statndardButton.setTitleColor(.white, for: .normal)
        statndardButton.setTitle("清除开屏广告缓存", for: .normal)
        statndardButton.rx.tap.subscribe(onNext: { _ in
            UserDefaults.standard.removeObject(forKey: LuanchAdvertisementViewModel.KTodyShowAdKey)
            QToast(message: "清除开屏广告缓存成功")
        }).disposed(by: self.rx.disposeBag)
        view.addSubview(statndardButton)
        statndardButton.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(16)
            maker.trailing.equalToSuperview().offset(-16)
            maker.height.equalTo(44)
            maker.top.equalTo(button.snp.bottom).offset(16)
        }
        
    }

    override func viewDidLoad() {
        super.viewDidLoad()
        self.view.backgroundColor = .white
        self.customTitle = "测试配置项11"
        self.customRightTitle = "ok了"
        self.view.addSubview(tableView)
        self.tableView.snp.makeConstraints { (maker) in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(NavBarHeight)
        }
        let json = QData.cache.string(forKey: QKeys.configurationLocalAdresss.rawValue)
        if let models = [LocalAdresssModel].deserialize(from: json) as? [LocalAdresssModel] {
            self.localAddress = models
            self.tableView.reloadData()
        }
    }

    var localAddress = [LocalAdresssModel]()
    lazy var configTrafficIdView = QaConfigTrafficIdView().then {
        $0.frame = CGRect.init(x: 0, y: 0, width: QWidthScreen, height: 90)
    }
    override func rightAction() {
        if self.isNeedKillApp {
            DispatchQueue.main.asyncAfter(deadline: .now() + .seconds(1)) {
                exit(0)
            }
        } else {
            QLink.dismiss()
        }
    }
}

extension QaConfigVC: UITableViewDelegate, UITableViewDataSource {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return (2 + self.localAddress.count)
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        if indexPath.row == 0 {
            let cell = tableView.dequeueReusableCell(withClass: QaConfigCell.self, for: indexPath)
            cell.resultBlock = { [weak self] () in
                self?.isNeedKillApp = true
            }
            return cell
        } else if indexPath.row == 1 {
            let cell = tableView.dequeueReusableCell(withClass: UITableViewCell.self, for: indexPath)
            cell.textLabel?.text = "(点-点)新增本机调试地址"
            return cell
        } else {
            let cell = tableView.dequeueReusableCell(
                withClass: QaConfigAdressTextFiledCell.self, for: indexPath)
            let localAdresssModel = self.localAddress[indexPath.row - 2]
            cell.textField.text = localAdresssModel.adress
            cell.selectButton.isSelected = localAdresssModel.selected
            cell.resultBlock = { [weak self] (param) in
                guard let self = self else { return }
                if let adress = param as? String {
                    localAdresssModel.adress = adress
                    self.tableView.reloadData()
                    QData.cache.set(string: self.localAddress.toJSONString() ?? "",
                                    forKey: QKeys.configurationLocalAdresss.rawValue)
                    self.isNeedKillApp = true
                }
            }
            cell.selectResultBlock = { [weak self] (param) in
                guard let self = self else { return }
                if let selected = param as? Bool {
                    localAdresssModel.selected = selected
                    self.tableView.reloadData()
                    QData.cache.set(string: self.localAddress.toJSONString() ?? "",
                                    forKey: QKeys.configurationLocalAdresss.rawValue)
                    self.isNeedKillApp = true
                }
            }
            return cell
        }
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        tableView.deselectRow(at: indexPath, animated: true)
        if indexPath.row == 1 {
            let localAdresssModel = LocalAdresssModel()
            if self.localAddress.count > 0 {
                localAdresssModel.index = self.localAddress.last!.index + 1
            } else {
                localAdresssModel.index = 1
            }
            self.localAddress.append(localAdresssModel)
            self.tableView.reloadData()

            self.isNeedKillApp = true
        }
    }
}
