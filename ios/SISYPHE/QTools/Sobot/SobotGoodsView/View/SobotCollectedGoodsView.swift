//
//  SobotCollectedGoodsView.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/11/12.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class SobotCollectedGoodsView: SobotGoodsListView {
    var selectCollectedGoodsClosure: ((GoodsResultModel) -> Swift.Void)?

    override func bind() {
        goodsTableView.si.addInfiniteScrolling { [weak self] in
            self?.viewModel.loadCollectedGoodsList()
        }
        viewModel.refreshObject.subscribe(onNext: { [weak self] _ in
            self?.goodsTableView.reloadData()
        }).disposed(by: rx.disposeBag)
        viewModel.refreshStatus.asDriver().drive(onNext: { [weak self] status in
            switch status {
            case .endFooterRefresh:
                self?.goodsTableView.si.closeLoading()
            case .noMoreData:
                self?.goodsTableView.si.closeLoading(true)
            default:
                break
            }
        }).disposed(by: rx.disposeBag)
        viewModel.loadCollectedGoodsList()
    }

    override func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return viewModel.collectedGoodsList.count
    }

    override func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = super.tableView(tableView, cellForRowAt: indexPath) as! SobotGoodsItmeCell
        cell.config(viewModel.collectedGoodsList[indexPath.row])
        cell.selectOrderClosure = { [weak self] model in
            guard let self = self, let model = model as? GoodsResultModel else { return }
            self.selectCollectedGoodsClosure?(model)
        }
        return cell
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let model = self.viewModel.collectedGoodsList[indexPath.row]
        self.selectCollectedGoodsClosure?(model)
    }
}
