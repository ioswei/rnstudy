//
//  SobotCartGoodsView.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/11/12.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class SobotCartGoodsView: SobotGoodsListView {
    var selectCartItemClosure: ((CartItemModel) -> Swift.Void)?

    override func bind() {
        viewModel.refreshObject.subscribe(onNext: { [weak self] _ in
            self?.goodsTableView.reloadData()
        }).disposed(by: rx.disposeBag)
        viewModel.loadCartItemList()
    }

    override func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return viewModel.cartItemList.count
    }

    override func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = super.tableView(tableView, cellForRowAt: indexPath) as! SobotGoodsItmeCell
        cell.config(viewModel.cartItemList[indexPath.row])
        cell.selectOrderClosure = { [weak self] (model) in
            guard let self = self, let model = model as? CartItemModel else { return }
            self.selectCartItemClosure?(model)
        }
        return cell
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let model = self.viewModel.cartItemList[indexPath.row]
        self.selectCartItemClosure?(model)
    }
}
