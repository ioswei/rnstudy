//
//  QHelpFeadBackVC.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/8/21.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import RxCocoa
import SiSYPHEUrlRoutes
import SnapKit
import SwifterSwift
import UIKit

import Then

class QHelpFeadBackVC: SBaseViewController {
    lazy var itemTableView = UITableView(frame: .zero, style: .plain).then { tableView in
        tableView.backgroundColor = .xFAFAFA
        tableView.separatorStyle = .none
        tableView.rowHeight = 62
        if #available(iOS 11.0, *) {
            tableView.contentInsetAdjustmentBehavior = .never
        }
        tableView.contentInset = UIEdgeInsets(top: 12, left: 0, bottom: 0, right: 0)
        tableView.tableFooterView = UIView()
        tableView.register(cellWithClass: QMineTableCell.self)
        tableView.dataSource = self
        tableView.delegate = self
    }

    let itemArray = [R.string.localizable.settingQATitle(), R.string.localizable.helpFeadbackTtile(),
                     R.string.localizable.settingContactTitle()]

    override func viewDidLoad() {
        super.viewDidLoad()
        customTitle = R.string.localizable.settingFeedbackTitle()
        view.addSubview(itemTableView)
        itemTableView.snp.makeConstraints { make in
            make.leading.trailing.bottom.equalToSuperview()
            make.top.equalTo(self.customNavBarView.snp.bottom)
        }
    }
}

extension QHelpFeadBackVC: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return itemArray.count
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: QMineTableCell.self)
        cell.titleLabel.text = itemArray[indexPath.row]
        if indexPath.row == itemArray.count - 1 {
            cell.separator.isHidden = true
            cell.describeLabel.isHidden = false
            cell.describeLabel.text = "023—63256028"
        } else {
            cell.separator.isHidden = false
            cell.describeLabel.isHidden = true
        }
        return cell
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        if indexPath.row == 0 {
            let webVC = QWebVC()
            webVC.naviTitle = R.string.localizable.settingQATitle()
            webVC.urlString = QWebUrl.askQuestion
            navigationController?.pushViewController(webVC, animated: true)
        } else if indexPath.row == 1 {
            routeToURL(SiSYPHEURLPathMap.routeFeedback.rawValue)
        } else {
            guard let url = URL(string: "tel://023-63256028") else { return }
            UIApplication.shared.open(url)
        }
    }
}
