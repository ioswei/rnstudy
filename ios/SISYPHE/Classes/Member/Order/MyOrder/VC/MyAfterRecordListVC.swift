//
//  MyAfterRecordListVC.swift
//  SISYPHE
//
//  Created by AWL on 2021/12/28.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightZero
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen
import UIKit
import SnapKit
import SwifterSwift

import Then
import RxCocoa


class MyAfterRecordListVC: SBaseViewController {

    let viewModel = MyAfterReordViewModel()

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
        self.customTitle = "售后记录"
        viewLayout()
        bindViewModel()
        QNotification.addObserver(self, selector: #selector(refresh), name: QNotificationKey.afterOperationRefresh.name, object: nil)
        self.refresh()
    }

    override func baseLoginSucessDataRefresh() {

        self.refresh()

    }
    // MARK: - Private
    func viewLayout() {
        self.view.addSubview(self.customTableView)
        self.customTableView.snp.makeConstraints { (make) in
            make.leading.trailing.bottom.equalToSuperview()
            make.top.equalTo(NavBarHeight)
        }
        self.customTableView.emptyTapBlock = {[weak self] in
            guard let self = self else { return }
            self.refresh()
        }
    }

    func bindViewModel() {
        viewModel.afterList.asDriver().skip(1).drive(onNext: { [weak self](_) in
            guard let self = self else { return }
            self.customTableView.si.reloadData(.empty, R.image.no_shopOrderList(), "您还没有相关订单")
        }).disposed(by: rx.disposeBag)

        self.customTableView.si.addPullToRefresh {[weak self] in
            guard let self = self else { return }
            self.viewModel.afterRecordList(isLoadMore: false)
        }
        self.customTableView.si.addInfiniteScrolling {[weak self] in
            guard let self = self else { return }
            self.viewModel.afterRecordList(isLoadMore: true)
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
            case .lost:
                self?.customTableView.si.reloadData(.lost)
            case .failed:
                self?.customTableView.si.reloadData(.faild)
            case .next:
                self?.scrollToOrderTop()
            default:
                break
            }
        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: rx.disposeBag)

    }

    @objc func refresh() {
        self.viewModel.afterRecordList(isLoadMore: false)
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

extension MyAfterRecordListVC: UITableViewDataSource, UITableViewDelegate {

    func numberOfSections(in tableView: UITableView) -> Int {
        return self.viewModel.afterList.value.count
    }

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        let model = self.viewModel.afterList.value[section]
        return model.showAfterDetailList.count
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let model = viewModel.afterList.value[indexPath.section]
        if indexPath.row == 0 {
            let cell = tableView.dequeueReusableCell(withClass: MyAfterOrdeNoCell.self)
            cell.setModelData(model)
            return cell
        } else if indexPath.row == model.showAfterDetailList.count - 2 {
            let cell = tableView.dequeueReusableCell(withClass: MyAfterOrderTotolPriceCell.self)
            cell.setModelData(model)
            return cell
        } else if indexPath.row == model.showAfterDetailList.count - 1 {
            let cell = tableView.dequeueReusableCell(withClass: MyAfterOrderStatusCell.self)
            cell.setModelData(model)
            return cell
        } else {
            let actualRow = indexPath.row
            let goodsModel = model.showAfterDetailList[actualRow]
            
            if goodsModel.isShowSegmentTitle == 0 {
                let cell = tableView.dequeueReusableCell(withClass: MyAfterOrderMainCell.self)
                cell.setModelData(model, actualRow)
                return cell
            } else {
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
