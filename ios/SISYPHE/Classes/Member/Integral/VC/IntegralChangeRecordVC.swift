//
//  IntegralChangeRecordVC.swift
//  SISYPHE
//
//  Created by Link on 2021/10/9.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import func SiSYPHEBase.QSafeHeightBottom
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUrlRoutes

import UIKit
import MJRefresh
import RxCocoa
import SnapKit
import SwifterSwift
import Then
import SiSYPHEUIKit

class IntegralChangeRecordVC: SBaseViewController {
    
    lazy var tableView = UITableView(frame: .zero, style: .grouped).then { tableView in
        tableView.si.tableViewDefault()
        tableView.separatorStyle = .none
        tableView.contentInset = UIEdgeInsets(
            top: 0, left: 0, bottom: QSafeHeightBottom() + SpacingMacro.spacing_s, right: 0
        )
        tableView.tableHeaderView = UIView(
            frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: SpacingMacro.spacing_s)
        )
        tableView.sectionHeaderHeight = SpacingMacro.spacing_s
        tableView.sectionFooterHeight = 0
        tableView.accessibilityValue = kIntegralValue
        tableView.backgroundColor = .clear
        tableView.dataSource = self
        tableView.delegate = self
        tableView.rowHeight = 183.sfit
        tableView.register(cellWithClass: IntegralChangeRecordCell.self)
    }
    
    let viewModel = IntegralRecordViewModel()

    override func viewDidLoad() {
        super.viewDidLoad()
        pageViewName = "积分兑换订单页"
        title = "兑换记录"
        customNavBarView.rightButton.setImage(R.image.iconCustomerService_black(), for: .normal)
        view.backgroundColor = .color_background_gray_1
        view.addSubview(tableView)
        tableView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.right.equalToSuperview().inset(SpacingMacro.spacing_s)
            make.bottom.equalToSuperview()
            make.top.equalTo(customNavBarView.snp.bottom)
        }
        tableView.emptyTapBlock = { [weak self] in
            self?.viewModel.fetchRecordList(refresh: true, showsLoading: true)
        }
        self.bind()
        QNotification.addObserver(self, selector: #selector(refreshListNoti), name: QNotificationKey.integralExchangeRecordRefresh.name, object: nil)
        ///订单支付成功刷新列表
        QNotification.addObserver(self, selector: #selector(refreshListNoti), name: QNotificationKey.orderFresh.name, object: nil)
        
    }
    
    @objc func refreshListNoti() {
        self.viewModel.fetchRecordList(refresh: true)
    }
    
    deinit {
        QNotification.removeObserver(self)
    }
    
    override func rightAction() {
        if QLink.hasJumpLogin() {
            SobotKit.openChat()
        }
    }
    
    func bind() {
        self.tableView.si.addPullToRefresh { [weak self] in
            self?.viewModel.fetchRecordList(refresh: true)
        }
        self.tableView.si.addInfiniteScrolling { [weak self] in
            self?.viewModel.fetchRecordList()
        }
        self.viewModel.refreshObject.subscribe(onNext: { [weak self] _ in
//            self?.tableView.reloadData()
            self?.tableView.si.reloadData(.empty, R.image.no_integral(), "暂无积分明细记录")
        }).disposed(by: self.rx.disposeBag)
        
        self.viewModel.refreshStatus.asDriver().drive(onNext: { [weak self] status in
            guard let self = self else { return }
            switch status {
            case .endHeaderRefresh:
                self.tableView.mj_header?.endRefreshing()
                self.tableView.mj_footer?.resetNoMoreData()
            case .endFooterRefresh:
                self.tableView.mj_footer?.endRefreshing()
            case .noMoreData:
                self.tableView.mj_footer?.endRefreshingWithNoMoreData()
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)
        
        self.viewModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            switch action {
            case .refresh(let sender):
                if let index = sender as? Int {
                    self.tableView.deleteSections(IndexSet(integer: index), with: .automatic)
                }
            case .lost:
                self.tableView.si.reloadData(.lost)
            case .failed:
                self.tableView.si.reloadData(.faild)
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)
        
        self.viewModel.fetchRecordList(refresh: true, showsLoading: true)
    }
    
    func showDeleteAlert(at index: Int) {
        let alertView = CommonAlertView(title: "确定删除该兑换记录？删除\n后不可找回哦～", message: nil)
        let cancelAction = CommonAlertAction(
            title: "取消", attributes: [.foregroundColor: UIColor.x7A7A7A])
        let confirmAction = CommonAlertAction(
            title: "确定", attributes: [.foregroundColor: UIColor(hex: 0x046626)!]) { [weak self] in
                self?.viewModel.deleteOrder(at: index)
            }
        alertView.actions = [cancelAction, confirmAction]
        alertView.show()
    }
    private func pay(at index: Int) {
        let model = self.viewModel.recordList[index]
        let cashierVC = CashierVC()
        cashierVC.entranceType = .integral
        let orderInfo = QOrderInfoModel()
        orderInfo.orderCode = model.orderCode
//        orderInfo.payRemainingTime = model.paySeconds * 1000
//        orderInfo.tradeAmount = model.depositAmount
        orderInfo.orderType = OrderTypeEnum.PRE_SALE_SELF_PICKUP
        cashierVC.viewModel = CashierViewModel(orderInfo: orderInfo)
        QLink.link(cashierVC)
    }

    private func reviewOrderClosure(at index: Int) {
        let model = self.viewModel.recordList[index]
        routeToURL(SiSYPHEURLPathMap.integralOrderDetail.rawValue, ["orderCode": model.orderCode])
    }
}


extension IntegralChangeRecordVC: UITableViewDataSource, UITableViewDelegate {
    
    func numberOfSections(in tableView: UITableView) -> Int {
        return self.viewModel.recordList.count
    }
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return 1
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: IntegralChangeRecordCell.self)
        let model = self.viewModel.recordList[indexPath.section]
        cell.config(model)
        cell.deleteClosure = { [weak self] actionCell in
            guard let self = self,
                  let index = self.tableView.indexPath(for: actionCell)?.section
            else { return }
            self.showDeleteAlert(at: index)
        }
        cell.payClosure = { [weak self] actionCell in
            guard let self = self,
                  let index = self.tableView.indexPath(for: actionCell)?.section
            else { return }
            self.pay(at: index)
        }
        cell.reviewOrderClosure = { [weak self] actionCell in
            guard let self = self,
                  let index = self.tableView.indexPath(for: actionCell)?.section
            else { return }
            self.reviewOrderClosure(at: index)
        }
        cell.actionClosure = {
            routeToURL(SiSYPHEURLPathMap.routeUserCouponList.rawValue)
        }
        ///商品点击跳订单详情
        cell.didSelectedFunction = { [weak self] in
            guard let `self` = self else { return }
            self.reviewOrderClosure(at: indexPath.section)
        }
        return cell
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        reviewOrderClosure(at: indexPath.section)
    }
    
    func scrollViewWillBeginDragging(_ scrollView: UIScrollView) {
        self.exposureEvent()
    }

    func exposureEvent() {
//        for cell in self.tableView.visibleCells {
//            if  let indexPath = self.tableView.indexPath(for: cell) {
//                let model = self.viewModel.recordList[indexPath.section].integralVirtualGoods()
//                let params = ["index": "\(indexPath.section)", "spuCode": model.productCode]
//                Tracker.track(event: SysAnalyticsExposureName.xxfrewardpoints_exchange_record_explod_card_list, params)
//            }
//        }
    }
    
    
}
