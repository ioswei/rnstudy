//
//  MyOrderDiscountPopView.swift
//  SISYPHE
//
//  Created by AWL on 2021/7/28.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightZero
import let SiSYPHEBase.QHeightScreen
import UIKit


class MyOrderDiscountPopView: QModalView {

    lazy var tableView = UITableView(frame: .zero, style: .plain).then { (tableView) in
        tableView.si.tableViewDefault()
        tableView.si.viewRadius(4)
        tableView.backgroundColor = .xF7F7F7
        if #available(iOS 15.0, *) {
            tableView.sectionHeaderTopPadding = 0
        }
        tableView.separatorStyle = .none
        if #available(iOS 11.0, *) {
            tableView.contentInsetAdjustmentBehavior = .never
        }
        tableView.contentInset = UIEdgeInsets.init(top: 0, left: 0, bottom: 16, right: 0)
        tableView.register(cellWithClass: MyOrderDiscountCell.self)
        tableView.register(headerFooterViewClassWith: MyOrderDiscountHeaderView.self)
        tableView.si.addDelegate(self)
        tableView.bounces = false
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .xBlack(0.3)
        self.backViewHeight = QHeightScreen * (353.0 / 812.0)
    }

    override func viewLayout() {
        super.viewLayout()
        self.titleLabel.text = "优惠明细"
        self.backView.addSubview(self.tableView)
        self.tableView.snp.makeConstraints { (maker) in
            maker.bottom.equalToSuperview().offset(-(QHeightBottom+86))
            maker.leading.equalToSuperview().offset(16)
            maker.trailing.equalToSuperview().offset(-16)
            maker.top.equalTo(54)
        }
    }

    var model: (payInfoArray: [OrderDiscountInfo], discountAmount: Double, productPeculiarDiscount: Double, freightPeculiarDiscount: Double) = ([OrderDiscountInfo](), 0.0, 0.0, 0.0)

    var isFold = false

}

extension MyOrderDiscountPopView: UITableViewDataSource, UITableViewDelegate {

    func numberOfSections(in tableView: UITableView) -> Int {
        return 4
    }

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        if section == 0 && self.isFold {

            return model.payInfoArray.count

        }
        return 0
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: MyOrderDiscountCell.self)
        let isLast = indexPath.row == model.payInfoArray.count - 1
        cell.model = (isLast, model.payInfoArray[indexPath.row])
        return cell
    }

    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        if section == 3 {
            return 52
        }
        if section == 0 && model.discountAmount == 0.0 {
            return QHeightZero
        }
        if section == 1 && model.productPeculiarDiscount == 0.0 {
            return QHeightZero
        }
        if section == 2 && model.freightPeculiarDiscount == 0.0 {
            return QHeightZero
        }
        return 36

    }

    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        let headerView = tableView.dequeueReusableHeaderFooterView(withClass: MyOrderDiscountHeaderView.self)
        let count = model.payInfoArray.count
        if section == 0 {
            headerView.model = (section, model.discountAmount, count)
        } else if section == 1 {
            headerView.model = (section, model.productPeculiarDiscount, count)
        } else if section == 2 {
            headerView.model = (section, model.freightPeculiarDiscount, count)
        } else if section == 3 {
            headerView.model = (section, model.discountAmount + model.productPeculiarDiscount + model.freightPeculiarDiscount, count)
        }
        headerView.isFold = self.isFold
        headerView.lineView.isHidden = section != 3
        headerView.rx.tap().subscribe(onNext: { [weak self] (_) in
            guard let self = self else { return }
            if section == 0 && self.model.discountAmount > 0.0 {

                self.isFold = !self.isFold
                self.tableView.reloadSections([0], with: .none)

            }
        }).disposed(by: rx.disposeBag)

        return headerView
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {

    }
}
