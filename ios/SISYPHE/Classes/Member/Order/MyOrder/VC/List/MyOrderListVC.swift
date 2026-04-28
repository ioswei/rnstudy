//
//  QOrderListVC.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/19.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//  我的订单页面子页面

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightZero
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen
import UIKit
import JXSegmentedView
import SiSYPHEUrlRoutes

class MyOrderListVC: SBaseViewController {
    let viewModel = MyOrderViewModel()
    var type: QOrderState = .all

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
        return view
    }()

    private lazy var recommendVC: MyRecommendVC = {
        let myVC = MyRecommendVC()
        return myVC
    }()

    // MARK: - LifeCycle
    
    override func viewDidLoad() {
        super.viewDidLoad()
        viewLayout()
        bindViewModel()
        QNotification.addObserver(self, selector: #selector(refresh), name: QNotificationKey.orderFresh.name, object: nil)
    }

    override func baseLoginSucessDataRefresh() {
        self.refresh()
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

    func updateRecommendViewTop() {
        self.addChild(recommendVC)
        view.addSubview(recommendVC.view)
        recommendVC.view.isHidden = false
        recommendVC.view.snp.remakeConstraints { (make) in
            make.edges.equalToSuperview()
        }
        //只当订单数据为0请求
        recommendVC.viewModel.recommendSelectSeatListNet(2)
    }

    func hiddenRecommendView() {
        recommendVC.removeFromParent()
        recommendVC.view.removeFromSuperview()
        recommendVC.view.isHidden = true
    }

    func bindViewModel() {

        NetwrokMonitor.shared.status.skip(1).subscribe(onNext: { [weak self] status in
            guard let self = self else { return }
            if status == .reachable && self.viewModel.dataList.value.count == 0 {
                self.view.hideToast()
                self.refresh()
            }
        }).disposed(by: self.rx.disposeBag)

        customTableView.register(cellWithClass: MyOrderCollectListCell.self)
        customTableView.register(cellWithClass: MyOrderListSingleCell.self)
        customTableView.register(cellWithClass: MyOrderToolCell.self)

        viewModel.dataList.asDriver().skip(1).drive(onNext: { [weak self](_) in
            guard let self = self else { return }
            if self.viewModel.dataList.value.count == 0 {
                self.updateRecommendViewTop()
            } else {
                self.hiddenRecommendView()
            }
            self.customTableView.si.reloadData(.empty, R.image.no_shopOrderList(), "您还没有相关订单")

        }).disposed(by: rx.disposeBag)

        self.customTableView.si.addPullToRefresh {[weak self] in
            self?.viewModel.orderList(self?.type ?? .all)
        }
        self.customTableView.si.addInfiniteScrolling {[weak self] in
            self?.viewModel.orderList(self?.type ?? .all, true)
        }

        viewModel.resultObject.subscribe(onNext: {[weak self] (action) in
            self?.customTableView.mj_header?.endRefreshing()
            switch action {
            case .toast(let message):
                self?.view.makeToast(message)
            case .refresh(let result):

                if let more = result as? Bool {
                    self?.customTableView.si.closeLoading(more)
                } else {
                    self?.refresh()
                }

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

        self.viewModel.refreshStatus.asDriver().drive(onNext: { [weak self] (status) in
            switch status {
            case .endHeaderRefresh:
                self?.customTableView.mj_header?.endRefreshing()
            case .endFooterRefresh:
                self?.customTableView.mj_footer?.endRefreshing()
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)

    }

    @objc func refresh() {
        self.viewModel.orderList(type)
    }

    func scrollToOrderTop() {
        customTableView.safeScrollToRow(at: IndexPath(row: 0, section: 0), at: .top, animated: false)
    }

    func nextVC(_ model: OrderListModel) {
        if self.type == .replace {
            let detailVC = QAfterDetailVC()
            detailVC.afterId = model.orderMainInfoDTO.afterSaleOrderCode
            QLink.link(detailVC)
            return
        } else {
            routeToURL(SiSYPHEURLPathMap.routeOnlineOrderDetail.rawValue, ["orderNo": model.orderMainInfoDTO.orderCode])
        }
    }

}
extension MyOrderListVC: UITableViewDataSource, UITableViewDelegate {

    func numberOfSections(in tableView: UITableView) -> Int {
        return viewModel.dataList.value.count
    }

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        let sectionModel = viewModel.dataList.value[section]
        return  sectionModel.items.count
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let row = indexPath.row
        let model = viewModel.dataList.value[indexPath.section].items[indexPath.row]
        if row == 1 {//底部工具栏
            let cell = tableView.dequeueReusableCell(withClass: MyOrderToolCell.self)
            cell.selectionStyle = .none
            cell.model = model
            cell.tapHandler = {[weak self] result in
                guard let self = self else { return }
                if let params = result as? MyActionModel {
                    self.viewModel.action(params)
                }
            }
            return cell
        }

        if  model.orderListInfoV2DTO.count == 1 {//Single样式

            let cell = tableView.dequeueReusableCell(withClass: MyOrderListSingleCell.self)

            let subModel = model.orderListInfoV2DTO.first!
            if subModel.skuType == 1 || subModel.skuType == 4{//图书
                cell.style = .book
            } else {
                cell.style = .life
            }
            cell.setModelData(subModel, model.orderMainInfoDTO.tradeAmount.priceString, model.orderMainInfoDTO.sysOrderStatus, model.orderMainInfoDTO.orderCode, model.orderMainInfoDTO.orderStatusMark)
            return cell

        } else {//CollectList样式
            //我的订单
            let cell = tableView.dequeueReusableCell(withClass: MyOrderCollectListCell.self)
            cell.model = model
            cell.tapHandler = {[weak self] in
                guard let self = self else { return }
                self.nextVC(model)
            }
            return cell
        }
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
        let model = viewModel.dataList.value[indexPath.section].items[indexPath.row]
        nextVC(model)

        self.orderListEventAnalytics(type: self.type, index: indexPath.section, orderId: model.orderMainInfoDTO.orderCode)
    }

    func orderListEventAnalytics(type: QOrderState, index: Int, orderId: String) {
        switch type {
        case .all:
            let clickParams = ["index": index, "orderId": orderId] as [String: Any]
            Tracker.track(event: SysAnalyticsOrderEventName.clickOrderManageStatusAllgoods.rawValue, properties: clickParams)
        case .unpay:
            let clickParams = ["index": index, "orderId": orderId] as [String: Any]
            Tracker.track(event: SysAnalyticsOrderEventName.clickOrderManageStatusPayment.rawValue, properties: clickParams)
        case .unsend:
            let clickParams = ["index": index, "orderId": orderId] as [String: Any]
            Tracker.track(event: SysAnalyticsOrderEventName.clickOrderManageStatusSendgoods.rawValue, properties: clickParams)
        case .unrecive:
            let clickParams = ["index": index, "orderId": orderId] as [String: Any]
            Tracker.track(event: SysAnalyticsOrderEventName.clickOrderManageStatusForgoods.rawValue, properties: clickParams)
        case .replace:
            let clickParams = ["index": index, "orderId": orderId] as [String: Any]
            Tracker.track(event: SysAnalyticsOrderEventName.clickOrderManageStatusOrderAfter.rawValue, properties: clickParams)
        default:
            break
        }
    }
}

extension MyOrderListVC: JXSegmentedListContainerViewListDelegate {

    func listView() -> UIView {
        return view
    }

}
