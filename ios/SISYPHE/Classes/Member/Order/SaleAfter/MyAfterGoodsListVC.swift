//
//  MyAfterGoodsListVC.swift
//  SISYPHE
//
//  Created by AWL on 2022/1/6.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//  选择售后商品 页面


import class RxSwift.Observable
import let SiSYPHEBase.QHeightBottom
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import UIKit
import SnapKit
import SwifterSwift

import Then
import RxCocoa

class MyAfterGoodsListVC: SBaseViewController {

    var orderNo:String!
    var goodsID = ""
    var goodsList = [MyOrderGoodsModel]()
    let afterVModel = QSaleAfterVModel()
    override func viewDidLoad() {
        super.viewDidLoad()

        viewLayout()
        bindViewModel()
    }
    override func baseLoginSucessDataRefresh() {
        self.afterVModel.afterGoodsList(afterSaleOrderCode:self.orderNo)
    }
    //MARK: - bindViewModel
    func bindViewModel() {
        self.afterVModel.afterGoodsList(afterSaleOrderCode:self.orderNo)
        self.afterVModel.afterGoodsListObject.asDriver().asObservable().bind {[weak self] (model) in
            guard let self = self else { return }
            if self.goodsID.count > 0 {
                self.goodsList.removeAll()
                if let firstModel = model.first(where: {$0.id == self.goodsID}) {
                    firstModel.isSplitDeliverCell = true
                    self.goodsList.append(firstModel)
                    if let goodsModel = MyOrderGoodsModel.deserialize(from: firstModel.toJSON()) {
                        goodsModel.isSplitDeliverCell = false
                        self.goodsList.append(goodsModel)
                    }

                }
                
            } else {
                self.goodsList = model
            }

            self.tableView.reloadData()
        }.disposed(by: rx.disposeBag)
    }

    //MARK: - next

    // MARK: - viewLayout
    func viewLayout() {
        self.customTitle = "选择售后商品"
        self.view.backgroundColor = .xFAFAFA
        self.view.addSubview(self.tableView)
        self.tableView.snp.makeConstraints { (make) in
            make.leading.trailing.bottom.equalToSuperview()
            make.top.equalTo(NavBarHeight)
        }
    }

    // MARK: - Getter
    lazy var tableView: UITableView = {
        let tableView = UITableView(frame: CGRect.zero, style: .grouped)
        tableView.register(cellWithClass: MyAfterGoodsListCell.self)
        tableView.delegate = self
        tableView.dataSource = self
        tableView.separatorStyle = .none
        tableView.showsVerticalScrollIndicator = false
        tableView.scrollIndicatorInsets = UIEdgeInsets.zero
        tableView.estimatedRowHeight = 500
        tableView.contentInset = UIEdgeInsets(top: 8, left: 0, bottom: QHeightBottom, right: 0)
        tableView.si.tableViewDefault()
        tableView.backgroundColor = .xFAFAFA
        return tableView
    }()
}

extension MyAfterGoodsListVC: UITableViewDataSource,UITableViewDelegate {
    func numberOfSections(in tableView: UITableView) -> Int {
        return self.goodsList.count
    }

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return 1
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: MyAfterGoodsListCell.self, for: indexPath)
        cell.orderNo = orderNo
        cell.delegate = self
        cell.model = self.goodsList[indexPath.section]
        return cell
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        tableView.deselectRow(at: indexPath, animated: true)
    }

    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        return 0.01
    }

    func tableView(_ tableView: UITableView, heightForFooterInSection section: Int) -> CGFloat {
        return 8
    }
}

extension MyAfterGoodsListVC: MyAfterGoodsListCellDelete {
    ///退货退款
    func afterReturnedorRefund(cell: UITableViewCell, type: Int) {
        if let indexPath = self.tableView.indexPath(for: cell) {
            let model = self.goodsList[indexPath.section]
            let repalceVC = MyReplaceVC()
            repalceVC.qAfterGoodsModel = model
            repalceVC.orderNo = self.orderNo
            QLink.link(repalceVC)

        }
    }
}
