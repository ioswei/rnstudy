//
//  MyAfterOrderListVC.swift
//  SISYPHE
//
//  Created by AWL on 2020/12/22.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//  退款售后

import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightZero
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen
import UIKit
import JXSegmentedView


class MyAfterOrderListVC: SBaseViewController {

    let viewModel = MyAfterReordViewModel()
    var type: QAfterOrderState = .pending

    // MARK: - lazy properties
    lazy var customTableView: UITableView = {
        let view = UITableView(frame: .zero, style: .grouped)
        view.si.tableViewDefault()
        view.separatorStyle = .none
        view.delegate = self
        view.dataSource = self
        view.backgroundColor = .xFAFAFA
        view.contentInset = UIEdgeInsets.zero
        view.tableFooterView = UIView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: QHeightBottom))
        view.register(cellWithClass: MyAfterOrderMainCell.self)
        view.register(cellWithClass: MyAfterOrderStatusCell.self)
        view.register(cellWithClass: MyAfterOrdeNoCell.self)
        view.register(cellWithClass: QAfterDetailSegmentTitleCell.self)
        view.register(cellWithClass: MyAfterOrderTotolPriceCell.self)
        return view
    }()

    // MARK: - LifeCycle
    override func viewDidLoad() {
        super.viewDidLoad()
        viewLayout()
        bindViewModel()
        QNotification.addObserver(self, selector: #selector(refresh), name: QNotificationKey.afterOperationRefresh.name, object: nil)
        self.refresh()
    }

    override func baseLoginSucessDataRefresh() {
        if self.type != .sucess {
            self.refresh()
        }
    }
    // MARK: - Private
    func viewLayout() {
        self.isHiddenCustomNavBarView = true
        self.view.addSubview(self.customTableView)
        self.customTableView.snp.makeConstraints { (make) in
            make.edges.equalToSuperview()
        }
        self.customTableView.emptyTapBlock = {[weak self] in
            guard let self = self else { return }
            self.refresh()
        }
    }

    func bindViewModel() {
        viewModel.afterList.asDriver().skip(1).drive(onNext: { [weak self](_) in
            guard let self = self else { return }
            self.customTableView.si.reloadDataWithStyle()
        }).disposed(by: rx.disposeBag)

        self.customTableView.si.addPullToRefresh {[weak self] in
            guard let self = self else { return }
            self.viewModel.afterList(type: self.type)
        }
        self.customTableView.si.addInfiniteScrolling {[weak self] in
            guard let self = self else { return }
            self.viewModel.afterList(true, type: self.type)
        }

        viewModel.resultObject.subscribe(onNext: {[weak self] (action) in
            self?.customTableView.mj_header?.endRefreshing()
            switch action {
            case .toast(let message):
                QToast(message: message)
            case .refresh(let result):

                if let more = result as? Bool {
                    self?.customTableView.si.closeLoading(more)
                } else {
                    self?.refresh()
                }
                self?.customTableView.si.reloadData(.empty, R.image.no_shopOrderList(), "您还没有相关订单")
            case .next:
                self?.scrollToOrderTop()
            case .failed:
                self?.customTableView.si.reloadData(.faild)
            case .lost:
                self?.customTableView.si.reloadData(.lost)
            default:
                break
            }
        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: rx.disposeBag)

    }

    @objc func refresh() {
        self.viewModel.afterList(type: self.type)
    }

    func scrollToOrderTop() {
        customTableView.safeScrollToRow(at: IndexPath(row: 0, section: 0), at: .top, animated: false)
    }

    func nextVC(_ model: OrderListDetailModel) {
        let detailVC = QAfterDetailVC()
        detailVC.afterId = model.afterSaleOrderCode
        QLink.link(detailVC)
    }
}

extension MyAfterOrderListVC: UITableViewDataSource, UITableViewDelegate {

    func numberOfSections(in tableView: UITableView) -> Int {
        return self.viewModel.afterList.value.count
    }

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        let model = self.viewModel.afterList.value[section]
        return model.showAfterDetailList.count
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let model = viewModel.afterList.value[indexPath.section]
        if indexPath.row == 0 {//顶部
            let cell = tableView.dequeueReusableCell(withClass: MyAfterOrdeNoCell.self)
            cell.setModelData(model)
            return cell
        } else if indexPath.row == model.showAfterDetailList.count - 2 {//价格
            let cell = tableView.dequeueReusableCell(withClass: MyAfterOrderTotolPriceCell.self)
            cell.setModelData(model)
            return cell
        } else if indexPath.row == model.showAfterDetailList.count - 1 {//状态
            let cell = tableView.dequeueReusableCell(withClass: MyAfterOrderStatusCell.self)
            cell.setModelData(model)
            return cell
        } else {//商品
            let actualRow = indexPath.row
            let goodsModel = model.showAfterDetailList[actualRow]
            
            if goodsModel.isShowSegmentTitle == 0 {//商品
                let cell = tableView.dequeueReusableCell(withClass: MyAfterOrderMainCell.self)
                cell.setModelData(model, actualRow)
                return cell
            } else {//赠品
                let cell = tableView.dequeueReusableCell(withClass: QAfterDetailSegmentTitleCell.self)
                cell.gifts = goodsModel.gifts
                return cell
            }
        }
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        let model = viewModel.afterList.value[indexPath.section]
        if indexPath.row == model.showAfterDetailList.count - 2 && model.afterSaleType == .replace {
            return 0
        }
        return UITableView.automaticDimension
    }

    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        if section == 0 {
            return 0.1
        }
        return 8
    }

    func tableView(_ tableView: UITableView, heightForFooterInSection section: Int) -> CGFloat {
        return QHeightZero
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        tableView.deselectRow(at: indexPath, animated: true)
        let model = viewModel.afterList.value[indexPath.section]
        nextVC(model)

        let clickParams = ["index": indexPath.section, "orderId": model.afterSaleOrderCode] as [String: Any]
        Tracker.track(event: SysAnalyticsOrderEventName.clickOrderManageStatusOrderAfter.rawValue, properties: clickParams)
    }
}

extension MyAfterOrderListVC: JXSegmentedListContainerViewListDelegate {

    func listView() -> UIView {
        return view
    }

}
