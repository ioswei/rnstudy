//
//  MyOrderLogisticsListVC.swift
//  SISYPHE
//
//  Created by AWL on 2021/12/2.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit


class MyOrderLogisticsListVC: SBaseViewController {

    var appOrderDeliveryDetailsDTOS = [AppOrderDeliveryDetailsDTO]() //订单发货信息

    override func viewDidLoad() {
        super.viewDidLoad()
        self.customTitle = "配送信息"
        self.view.backgroundColor = .xFAFAFA
        self.view.addSubview(self.customTableView)
        self.customTableView.snp.makeConstraints { maker in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(self.customNavBarView.snp.bottom)
        }
        self.customTableView.si.reloadDataWithStyle()
    }

    lazy var customTableView: UITableView = {
        let view = UITableView(frame: .zero, style: .plain)
        view.si.tableViewDefault()
        view.si.bottomView()
        view.separatorStyle = .none
        view.dataSource = self
        view.delegate = self
        view.backgroundColor = .xFAFAFA
        view.accessibilityValue = kCouponsValue
        view.contentInset = UIEdgeInsets.init(top: 0, left: 0, bottom: 0, right: 0)
        view.register(cellWithClass: MyOrderLogisticsListCell.self)
        return view
    }()

}

extension MyOrderLogisticsListVC: UITableViewDelegate, UITableViewDataSource {

    func numberOfSections(in tableView: UITableView) -> Int {
        return appOrderDeliveryDetailsDTOS.count
    }

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return 1
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let model = self.appOrderDeliveryDetailsDTOS[indexPath.section]
        let cell = tableView.dequeueReusableCell(withClass: MyOrderLogisticsListCell.self)
        cell.model = model
        return cell
    }


    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {

        return 8

    }

    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        let view = UIView()
        view.backgroundColor = .xFAFAFA
        return view
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {

        let deliveryModel = self.appOrderDeliveryDetailsDTOS[indexPath.section]
        if deliveryModel.isLogisticsInfo == true {
            let controller = MyExpressVC()
            controller.deliveryModel = deliveryModel
            QLink.link(controller)
        } else {
            let controller = MyExpressUnsendVC()
            controller.deliveryModel = deliveryModel
            QLink.link(controller)
        }
    }
}
