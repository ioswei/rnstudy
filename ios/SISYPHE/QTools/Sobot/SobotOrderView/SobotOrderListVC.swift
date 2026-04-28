//
//  SobotOrderListVC.swift
//  SISYPHE
//
//  Created by blank on 2023/7/4.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import typealias SiSYPHEBase.Function
import JXSegmentedView
import UIKit
import SiSYPHEUrlRoutes

/// 订单类型
enum SobotOrderType: Int {
    /// 线上
    case online = 0
    /// 线下
    case offline = 1
}

class SobotOrderListVC: SBaseViewController {
    /// OrderListModel 订单信息
    var selectOrderClosure: ((OrderListModel) -> Swift.Void)?
    var selectOfflineOrderClosure: ((MyOrderOfflineModel) -> Swift.Void)?
    var closeClosure: Function?

    var type: SobotOrderViewType = SobotOrderViewType.online
    private let viewModel = SobotOrderViewModel()

    override func viewDidLoad() {
        super.viewDidLoad()
        viewLayout()
        bind()
    }

    // MARK: - viewLayout

    private func viewLayout() {
        view.addSubview(orderTableView)
        orderTableView.snp.makeConstraints { maker in
            maker.leading.trailing.top.bottom.equalToSuperview()
        }
    }

    // MARK: - bind

    private func bind() {
        orderTableView.si.addInfiniteScrolling { [weak self] in
            self?.loadData()
        }
        viewModel.refreshObject.subscribe(onNext: { [weak self] _ in
            self?.orderTableView.si.reloadDataWithStyle()
        }).disposed(by: rx.disposeBag)
        viewModel.refreshStatus.asDriver().drive(onNext: { [weak self] status in
            switch status {
            case .endFooterRefresh:
                self?.orderTableView.si.closeLoading()
            case .noMoreData:
                self?.orderTableView.si.closeLoading(true)
            default:
                break
            }
        }).disposed(by: rx.disposeBag)
        self.loadData()
    }

    // MARK: - Method

    private func loadData() {
        if type == .online {
            viewModel.loadOrderList()
        } else {
            viewModel.loadofflineOrderList()
        }
    }
    
    // MARK: - Action

    fileprivate func sendOrder(model: Any) {
        if type == .online {
            selectOrderClosure?(model as? OrderListModel ?? OrderListModel())
        } else {
            selectOfflineOrderClosure?(model as? MyOrderOfflineModel ?? MyOrderOfflineModel())
//            if let offlineModel = model as? MyOrderOfflineModel {
//                let orderModel = OrderListModel()
//                orderModel.orderMainInfoDTO.orderCode = offlineModel.orderCode
//                orderModel.orderMainInfoDTO.tradeAmount = offlineModel.tradeAmount
//                var array:[MyOrderGoodsModel] = [MyOrderGoodsModel]()
//                offlineModel.goodsList.forEach { offlineGoodsModel in
//                    let goodsModel = MyOrderGoodsModel()
//                    goodsModel.appShowName = offlineGoodsModel.name
//                    goodsModel.skuImageUrl = offlineGoodsModel.imgUrl
//                    array.append(goodsModel)
//                }
//                orderModel.orderListInfoV2DTO = array
//                orderModel.orderMainInfoDTO.sysOrderStatus = offlineModel.orderStatus.convertOrderStatus
//                orderModel.orderMainInfoDTO.createTime = offlineModel.createTime
//                selectOrderClosure?(orderModel, .offline)
//            }
        }
    }

    fileprivate func nextOrderInfo(model: OrderListModel) {
        closeClosure?()
        routeToURL(SiSYPHEURLPathMap.routeOnlineOrderDetail.rawValue, ["orderNo": model.orderMainInfoDTO.orderCode])
    }

    fileprivate func nextOflineOrderInfo(model: MyOrderOfflineModel) {
        closeClosure?()
        routeToURL(SiSYPHEURLPathMap.routeOfflineOrderDetail.rawValue, ["orderNo": model.orderCode])
    }

    // MARK: - Lazy

    lazy var orderTableView = UITableView(frame: .zero, style: .plain).then { tableView in
        tableView.si.tableViewDefault()
        tableView.accessibilityValue = kShopOrderListValue
        tableView.empty_verticalOffset = -32
        tableView.separatorStyle = .none
        if #available(iOS 11.0, *) {
            tableView.contentInsetAdjustmentBehavior = .never
        }
        tableView.contentInset = UIEdgeInsets(top: 0, left: 0, bottom: QHeightBottom, right: 0)
        tableView.register(cellWithClass: SobotOrderCell.self)
        tableView.dataSource = self
        tableView.delegate = self
    }
}

// MARK: - UITableViewDataSource, UITableViewDelegate

extension SobotOrderListVC: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        if type == .online {
            return viewModel.orderList.count
        }
        return viewModel.offlineOrderList.count
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: SobotOrderCell.self)
        cell.type = type
        if type == .online {
            let model = viewModel.orderList[indexPath.row]
            cell.config(model)
        } else {
            let model = viewModel.offlineOrderList[indexPath.row]
            cell.config(model)
        }
        cell.selectOrderClosure = { [weak self] model in
            guard let self = self else { return }
            self.sendOrder(model: model)
        }
        return cell
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        if type == .online {
            let model = viewModel.orderList[indexPath.row]
            self.sendOrder(model: model)
//            nextOrderInfo(model: model)
        } else {
            let model = viewModel.offlineOrderList[indexPath.row]
            self.sendOrder(model: model)
//            nextOflineOrderInfo(model: model)
        }
    }
}

// MARK: - JXSegmentedListContainerViewListDelegate

extension SobotOrderListVC: JXSegmentedListContainerViewListDelegate {
    func listView() -> UIView {
        return view
    }
}
