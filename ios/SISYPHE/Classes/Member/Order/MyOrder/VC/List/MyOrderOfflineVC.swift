//
//  MyOrderOfflineVC.swift
//  SISYPHE
//
//  Created by blank on 2023/2/23.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightZero
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUrlRoutes
import JXSegmentedView
import UIKit


class MyOrderOfflineVC: SBaseViewController {
    /// 待支付定时器 Timer
    private var unPayTimer: DispatchSourceTimer?

    var searchKeyWords: String? {
        didSet {
            if !(searchKeyWords ?? "").isEmpty {
                SearchHistoryKit.sharedOrder.addSearchHistoryItemToList(searchHistory: searchKeyWords ?? "")
                self.viewModel.keyword = searchKeyWords ?? ""
                self.viewModel.loadOrderList(false)
            }
        }
    }

    override func viewDidLoad() {
        super.viewDidLoad()

        // Do any additional setup after loading the view.
        //使用线上订单通知 监听支付回调
        QNotification.addObserver(self, selector: #selector(payRefresh), name: QNotificationKey.orderFresh.name, object: nil)
        QNotification.addObserver(self, selector: #selector(refresh), name: QNotificationKey.orderOfflineRefresh.name, object: nil)
        setUpUI()
        bindViewModel()
    }

    // MARK: - setUpUI

    private func setUpUI() {
        isHiddenCustomNavBarView = true
        view.addSubview(customTableView)
        customTableView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        customTableView.si.addPullToRefresh { [weak self] in
            self?.viewModel.loadOrderList()
        }
        customTableView.si.addInfiniteScrolling { [weak self] in
            self?.viewModel.loadOrderList(true)
        }
        customTableView.emptyTapBlock = { [weak self] in
            self?.refresh()
        }
    }

    // MARK: - bind

    private func bindViewModel() {
        viewModel.unPayListObject.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.resume()
        }).disposed(by: rx.disposeBag)

        viewModel.dataList.asDriver().skip(1).drive(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.customTableView.si.reloadData(.empty, R.image.no_shopOrderList(), "您还没有相关订单")
        }).disposed(by: rx.disposeBag)

        viewModel.resultObject.subscribe(onNext: { [weak self] action in
            self?.customTableView.mj_header?.endRefreshing()
            switch action {
            case let .toast(message):
                QToast(message: message)
                if self?.viewModel.dataList.value.count == 0 {
                    self?.customTableView.si.closeLoading(false)
                }
            case let .refresh(result):
                if let more = result as? Bool {
                    self?.customTableView.si.closeLoading(more)
                } else {
                    self?.viewModel.loadOrderList()
                }
            case .next:
                self?.scrollToOrderTop()
            case .lost:
                self?.customTableView.si.reloadData(.lost)
            case .failed:
                self?.customTableView.si.reloadData(.faild)
            default:
                break
            }
        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: rx.disposeBag)

        viewModel.refreshStatus.asDriver().drive(onNext: { [weak self] status in
            switch status {
            case .noMoreData:
                self?.customTableView.mj_footer?.endRefreshingWithNoMoreData()
            case .endHeaderRefresh:
                self?.customTableView.mj_header?.endRefreshing()
            case .endFooterRefresh:
                self?.customTableView.mj_footer?.endRefreshing()

            default:
                self?.customTableView.mj_footer?.resetNoMoreData()
                break
            }
        }).disposed(by: rx.disposeBag)

        if searchKeyWords == nil {
            viewModel.loadOrderList()
        }
    }

    // MARK: - private func

    private func scrollToOrderTop() {
        customTableView.safeScrollToRow(at: IndexPath(row: 0, section: 0), at: .top, animated: false)
    }

    private func showCodeView(code: String, notice: String) {
        codeView.code = code
        codeView.linkPage = .dailyTopic
        codeView.explainLabel.text = notice
        codeView.show()
    }

    private func showDeliveryCodeView(code: String, notice: String) {
        deliveryCodeView.code = code
        deliveryCodeView.linkPage = .dailyTopic
        codeView.explainLabel.text = notice
        deliveryCodeView.show()
    }

    private func pay(model: MyOrderOfflineModel) {
        let cashierVC = CashierVC()
        cashierVC.entranceType = .orderList
        let orderInfo = QOrderInfoModel()
        orderInfo.orderCode = model.orderCode
        orderInfo.payRemainingTime = model.paySeconds * 1000
        orderInfo.tradeAmount = model.depositAmount
        orderInfo.orderType = OrderTypeEnum.PRE_SALE_SELF_PICKUP
        cashierVC.viewModel = CashierViewModel(orderInfo: orderInfo)
        QLink.link(cashierVC)
    }

    @objc func refresh() {
        viewModel.loadOrderList()
    }

    @objc func payRefresh(object: Notification) {
        if let orderCode = object.object as? String {
            let array = viewModel.dataList.value.filter { return $0.items[0].orderCode == orderCode }
            if array.count > 0 {
                refresh()
            }
        }
    }
    
    private func nextVC(_ model: MyOrderOfflineModel) {
        routeToURL(SiSYPHEURLPathMap.routeOfflineOrderDetail.rawValue, ["orderNo": model.orderCode])
    }
    
    // MARK: - Timer

    /// 启用定时器
    private func resume() {
        stop()
        if viewModel.unPayList.count == 0 {
            return
        }
        createTimer()
    }

    /// 停止定时器
    private func stop() {
        if unPayTimer != nil {
            unPayTimer?.cancel()
            unPayTimer = nil
        }
    }

    /// 创建定时器
    private func createTimer() {
        // 设置定时器
        unPayTimer = DispatchSource.makeTimerSource(flags: .init(rawValue: 0), queue: DispatchQueue.global())
        unPayTimer?.schedule(wallDeadline: .now(), repeating: DispatchTimeInterval.seconds(1))
        unPayTimer?.setEventHandler { [weak self] in
            guard let self = self else { return }
            self.calculateCurrentDate()
        }
        unPayTimer?.resume()
    }

    /// 定时器计时事件
    private func calculateCurrentDate() {
        if viewModel.unPayList.count > 0 {
            for index in 0 ..< viewModel.unPayList.count {
                if let model = viewModel.unPayList[index] {
                    model.paySeconds = model.paySeconds - 1
                    model.setPayTimeDisplay()
                    QNotification.post(name: QNotificationKey.OfflineOrderListRefrsh.name, object: nil)
                }
            }
        }
    }

    // MARK: - deinit

    deinit {
        QNotification.removeObserver(self)
        stop()
    }

    // MARK: - lazy

    private lazy var customTableView: UITableView = {
        let view = UITableView(frame: .zero, style: .grouped)
        view.si.tableViewDefault()
        view.separatorStyle = .none
        view.delegate = self
        view.dataSource = self
        view.backgroundColor = .xFAFAFA
        view.contentInset = UIEdgeInsets.zero
        view.tableFooterView = UIView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: QHeightBottom))
        view.register(cellWithClass: MyOrderOfflineCell.self)
        view.register(cellWithClass: MyOrderOfflinePickedUpCell.self)
        view.estimatedRowHeight = 266
        return view
    }()

    private lazy var codeView: MyOrderOfflineOrderCodeView = {
        let view = MyOrderOfflineOrderCodeView(frame: .zero)
        return view
    }()

    private lazy var deliveryCodeView: MyOrderOfflineDeliveryCodeView = {
        let view = MyOrderOfflineDeliveryCodeView(frame: .zero)
        return view
    }()

    private lazy var viewModel: MyOrderOfflineViewModel = {
        viewModel = MyOrderOfflineViewModel()
        return viewModel
    }()
}

extension MyOrderOfflineVC: UITableViewDataSource, UITableViewDelegate {
    func numberOfSections(in tableView: UITableView) -> Int {
        return viewModel.dataList.value.count
    }

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return 1
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let sectionModel = viewModel.dataList.value[indexPath.section]
        if sectionModel.model == "pickedUp" {
            // 门店自提
            let cell = tableView.dequeueReusableCell(withClass: MyOrderOfflinePickedUpCell.self)
            cell.selectionStyle = .none
            cell.showData(data: sectionModel.items[indexPath.row])
            cell.lookCodeBlock = { [weak self] selectModel in
                guard let self = self else { return }
                if let model = selectModel as? MyOrderOfflineModel {
                    self.showCodeView(code: model.orderCode, notice: model.orderCodeShowMark)
                }
            }
            cell.deliveryCodeBlock = { [weak self] selectModel in
                guard let self = self else { return }
                if let model = selectModel as? MyOrderOfflineModel {
                    self.showDeliveryCodeView(code: model.selfPickupFetchNumber, notice: model.selfPickupFetchNumberShowMark)
                }
            }
            cell.payBlock = { [weak self] selectModel in
                guard let self = self else { return }
                if let model = selectModel as? MyOrderOfflineModel {
                    self.pay(model: model)
                }
            }
            cell.tapHandler = {[weak self] in
                guard let self = self else { return }
                self.nextVC(sectionModel.items[indexPath.row])
            }
            return cell
        }
        let cell = tableView.dequeueReusableCell(withClass: MyOrderOfflineCell.self)
        cell.selectionStyle = .none
        cell.showData(data: sectionModel.items[indexPath.row])
        cell.lookCodeBlock = { [weak self] selectModel in
            guard let self = self else { return }
            if let model = selectModel as? MyOrderOfflineModel {
                self.showCodeView(code: model.orderCode, notice: model.orderCodeShowMark)
            }
        }
        cell.tapHandler = {[weak self] in
            guard let self = self else { return }
            self.nextVC(sectionModel.items[indexPath.row])
        }
        return cell
    }

    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        return 8
    }

    func tableView(_ tableView: UITableView, heightForFooterInSection section: Int) -> CGFloat {
        return QHeightZero
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        tableView.deselectRow(at: indexPath, animated: true)
//        let model = viewModel.dataList.value[indexPath.section].items[indexPath.row]
//        self.nextVC(model)
    }
}

extension MyOrderOfflineVC: JXSegmentedListContainerViewListDelegate {
    func listView() -> UIView {
        return view
    }
}
