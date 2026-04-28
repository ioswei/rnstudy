//
//  StoreOrderDetailVC.swift
//  SISYPHE
//
//  Created by Link on 2023/7/6.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightZero
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen
import UIKit
import Then
import SnapKit


class StoreOrderDetailVC: SBaseViewController {
    let kTimeSubDetailCellID = "kTimeSubDetailCellID"
    let kPayInfoCellID = "kPayInfoCellID"
    let kScoreCellID = "kScoreCellID"
    let kPayTimeCellID = "kPayTimeCellID"
    let kStorePayInfoCellID = "kStorePayInfoCellID"
    
    override var preferredStatusBarStyle: UIStatusBarStyle {
        return .lightContent
    }

    let viewModel = OfflineOrderViewModel()
    var orderNo: String?
    var dataList = [MyOrderDetailCellItem]()
    var orderModel = OfflineOrderModel()

    override func baseLoginSucessDataRefresh() {
        refresh()
    }

    override func checkDismissTime() {
        if si.getCurrentVC()?.isKind(of: MyOrderDetailVC.self) == true {
            refresh()
        }
    }

    // MARK: - LifeCycle

    override func viewDidLoad() {
        super.viewDidLoad()
//        self.orderNo = "1363703087935488"
        
        viewLayout()
        bindViewModel()
        refresh()
    }

    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
    }

    // MARK: - Priviate

    func bindViewModel() {
        NetwrokMonitor.shared.status.skip(1).subscribe(onNext: { [weak self] status in
            guard let self = self else { return }
            if status == .reachable && self.orderModel.orderCode.isEmpty {
                self.view.hideToast()
                self.refresh()
            }
        }).disposed(by: rx.disposeBag)

        QNotification.addObserver(self, selector: #selector(offlineRefresh), name: QNotificationKey.orderFresh.name, object: nil)
        customTableView.register(OfflineOrderSubDetailCell.self, forCellReuseIdentifier: kTimeSubDetailCellID)
        customTableView.register(OfflineOrderSubDetailCell.self, forCellReuseIdentifier: kPayInfoCellID)
        customTableView.register(OfflineOrderSubDetailCell.self, forCellReuseIdentifier: kScoreCellID)
        customTableView.register(OfflineOrderSubDetailCell.self, forCellReuseIdentifier: kPayTimeCellID)
        customTableView.register(OfflineOrderSubDetailCell.self, forCellReuseIdentifier: kStorePayInfoCellID)
        
        customTableView.register(cellWithClass: OfflineOrderDetailTopCell.self)
        customTableView.register(cellWithClass: OfflineOrderDetailMakingCell.self)
        customTableView.register(cellWithClass: OfflineOrderDetailGoodsCell.self)
        customTableView.register(cellWithClass: OfflineOrderTicketCell.self)
        customTableView.register(cellWithClass: MyOrderDetailNoteCell.self)
        customTableView.register(cellWithClass: MyOrderDetailScoreCell.self)
        customTableView.register(cellWithClass: MyOrderDetailLogisticsCell.self)
        customTableView.register(cellWithClass: IndexEmptyCell.self)
        customTableView.register(cellWithClass: OfflineOrderCardCell.self)
        customTableView.register(cellWithClass: OfflineOrderPayInfoCell.self)
        
        customTableView.register(cellWithClass: StoreOrderHeaderCell.self)
        customTableView.register(cellWithClass: StoreOrderSubDetailCell.self)
        customTableView.register(cellWithClass: StoreOrderStatusCell.self)
        customTableView.register(cellWithClass: StoreOrderWinWillHeaderCell.self)
        customTableView.register(cellWithClass: StoreOrderTravelHeaderCell.self)
        
        viewModel.orderDetailModel.subscribe(onNext: { [weak self] model in
            guard let self = self else { return }
            // 导航栏背景颜色
            let sotreType = model.2.storeModel.mirrorType
            if sotreType == .winWill {
                self.customNavBarView.backgroundColor = .black
            } else if sotreType == .travelCustom {
                self.customNavBarView.backgroundColor = .adapterColor("#1A1919")
            } else {
                let stationType = model.2.storeModel.stationType
                if stationType == .red {
                    self.customNavBarView.backgroundColor = .adapterColor("#710C00")
                } else if stationType == .black {
                    self.customNavBarView.backgroundColor = .black
                } else {
                    self.customNavBarView.backgroundColor = .adapterColor("#055621")
                }
            }
            
            if model.2.orderCode.isEmpty { return }
            self.dataList = model.0
            self.orderModel = model.2

            if self.orderModel.isDeletedClient == 1 { // 已删除
                self.customTableView.si.reloadData(.empty, R.image.no_delete(), "该订单已被删除")
                return
            }

            self.bottomView.model = model.2
            let isActivity = self.bottomView.btnArray.contains(where: { $0.isHidden == false })

            if !isActivity { // 底部工具按钮隐藏
                self.bottomView.isHidden = true
                self.customTableView.snp.remakeConstraints { make in
                    make.top.equalTo(NavBarHeight)
                    make.left.bottom.right.equalToSuperview()
                }
                self.customTableView.si.bottomView()
            } else {
                self.bottomView.isHidden = false

                self.bottomView.snp.updateConstraints { make in
                    make.height.equalTo(self.bottomView.contentView.height + QHeightBottom)
                }

                self.customTableView.snp.remakeConstraints { make in
                    make.top.equalTo(NavBarHeight)
                    make.left.right.equalToSuperview()
                    make.bottom.equalTo(self.bottomView.snp.top)
                }
                self.cancelLabel.isHidden = true

                let bottomView = UIView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 8))
                bottomView.backgroundColor = .xFAFAFA
                self.customTableView.tableFooterView = bottomView
            }
            self.customTableView.si.reloadData(.empty, R.image.no_shopOrderList(), "您还没有相关订单")
        }).disposed(by: rx.disposeBag)
        
        viewModel.resultObject.subscribe(onNext: { [weak self] action in
            switch action {
            case let .toast(message):
                self?.view.makeToast(message)
            case .refresh:
                self?.refresh()
            case .lost:
                self?.customTableView.si.reloadData(.lost)
            case .failed:
                self?.customTableView.si.reloadData(.faild)
            default:
                break
            }
        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: rx.disposeBag)
    }

    func viewLayout() {
        view.backgroundColor = .xFAFAFA
        customTitle = "订单详情"
        customNavBarView.backgroundColor = .adapterColor("#055621")
        customNavBarView.tintColor = .white
        
        view.addSubview(customTableView)
        view.addSubview(bottomView)
        view.addSubview(cancelLabel)

        customTableView.snp.makeConstraints { make in
            make.top.equalTo(NavBarHeight)
            make.left.bottom.right.equalToSuperview()
        }

        bottomView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(self.bottomView.contentView.height + QHeightBottom)
        }

        cancelLabel.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.height.equalTo(32)
            make.bottom.equalTo(bottomView.snp.top)
        }
        customTableView.emptyTapBlock = {[weak self] in
            self?.refresh()
        }
    }

    @objc func offlineRefresh() {
        QNotification.post(name: QNotificationKey.orderOfflineRefresh.name, object: nil)
        refresh()
    }

    func refresh() {
        viewModel.orderDetailNet(orderNo)
    }

    /// 显示条形码
    func showOrderNoQrCode() {
        orderNoPopView.code = orderModel.orderCode
        orderNoPopView.linkPage = .dailyTopic
        orderNoPopView.explainLabel.text = orderModel.orderCodeShowMark
        orderNoPopView.show()
    }
    
    lazy var bottomView: OfflineOrderDetailBottomView = {
        let view = OfflineOrderDetailBottomView()
        view.isHidden = true
        view.tapHandler = { [weak self] result in
            guard let self = self else { return }
            if let params = result as? MyActionModel {
                /// 订单编号
                if params.orderActionType == .orderNo {
                    self.showOrderNoQrCode()
                } else {
                    self.viewModel.action(params)
                }
            }
        }
        return view
    }()

    lazy var storeHeaderSection = OfflineStoreNameSectionHeader().then { view in
        view.backgroundColor = UIColor.white
        view.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: 16)
        view.titleLabel.text = ""
    }

    lazy var additionHeaderSection = OrderDetailHeaderTitleSection().then { view in
        view.titleLabel.text = "附加商品"
        view.backgroundColor = .white
        view.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: 34)
    }

    lazy var giftHeaderSection = OrderDetailHeaderTitleSection().then { view in
        view.titleLabel.text = "赠品"
        view.backgroundColor = .white
        view.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: 34)
    }

    lazy var payTypeHeaderSection = UIView().then { view in
        view.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: 32.5)
        view.backgroundColor = .white
        let lineView = UIView(frame: CGRect(x: 16, y: 0, width: QWidthScreen - 32, height: 1))
        lineView.backgroundColor = .xF0F0F0
        let titleLabel = UILabel(frame: CGRect(x: 16, y: 9.5, width: 200, height: 22))
        titleLabel.qk.setProperty(font: .xRegular(14), title: "支付方式", fontColor: .black)
        view.addSubviews([lineView, titleLabel])
    }

    lazy var cancelLabel: UILabel = {
        let cancelLabel = UILabel.label(.xRegular(12), textColor: .xE91331, text: "已为您申请取消订单，如有疑问请咨询客服")
        cancelLabel.backgroundColor = UIColor.adapterColor("#FEF4F4")
        cancelLabel.isHidden = true
        cancelLabel.textAlignment = .center
        return cancelLabel
    }()

    lazy var customTableView: UITableView = {
        let view = UITableView(frame: .zero, style: .grouped)
        view.si.tableViewDefault()
        view.separatorStyle = .none
        view.delegate = self
        view.dataSource = self
        view.backgroundColor = .xFAFAFA
        view.contentInset = UIEdgeInsets.zero
        view.bounces = false
        return view
    }()

    lazy var orderNoPopView = MyOrderOfflineOrderCodeView(frame: .zero)
}

extension StoreOrderDetailVC: UITableViewDataSource, UITableViewDelegate {
    func numberOfSections(in tableView: UITableView) -> Int {
        if orderModel.isDeletedClient == 1 { // 已删除
            return 0
        }
        return dataList.count
    }

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return dataList[section].datas.count
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let itemModel = dataList[indexPath.section]
        switch itemModel.identifyType {
        case .topState:
            if viewModel.dataStoreInfo.stationCode.isEmpty {
                return tableView.dequeueReusableCell(withClass: IndexEmptyCell.self)
            } else {
                let model = viewModel.dataStoreInfo
                if model.mirrorType == .winWill {
                    let model = viewModel.dataStoreInfo
                    let cell = tableView.dequeueReusableCell(withClass: StoreOrderWinWillHeaderCell.self)
                    cell.model = model
                    return cell
                } else if model.mirrorType == .travelCustom {
                    let model = viewModel.dataStoreInfo
                    let cell = tableView.dequeueReusableCell(withClass: StoreOrderTravelHeaderCell.self)
                    cell.model = model
                    return cell
                } else {
                    let cell = tableView.dequeueReusableCell(withClass: StoreOrderHeaderCell.self)
                    cell.model = model
                    cell.stationType = viewModel.dataStoreInfo.stationType
                    return cell
                }
            }
        case .making:
            let cell = tableView.dequeueReusableCell(withClass: OfflineOrderDetailMakingCell.self)
            cell.model = itemModel.datas.first as? OfflineOrderModel ?? OfflineOrderModel()
            return cell
        case .package, .addition, .gift:
            let cell = tableView.dequeueReusableCell(withClass: OfflineOrderDetailGoodsCell.self)
            let model = itemModel.datas[indexPath.row] as? OfflineGoodsModel ?? OfflineGoodsModel()
            cell.model = model
            cell.cellType = itemModel.identifyType
            cell.orderType = orderModel.orderType
            return cell
        case .card:
            let cell = tableView.dequeueReusableCell(withClass: OfflineOrderCardCell.self)
            let model = itemModel.datas[indexPath.row] as? OfflineCardModel ?? OfflineCardModel()
            cell.model = model
            return cell
        case .storeInfo: // 店铺信息
            let cell = tableView.dequeueReusableCell(withClass: StoreOrderSubDetailCell.self)
            let model = itemModel.datas[indexPath.row] as? SubMyOrderDetailCellItem ?? SubMyOrderDetailCellItem()
            cell.subItemModel = model
            cell.model = orderModel
            return cell
        case .orderStatus: // 订单流程
            let cell = tableView.dequeueReusableCell(withClass: StoreOrderStatusCell.self)
            cell.model = itemModel.datas.first as? OfflineOrderModel ?? OfflineOrderModel()
            // 取消预订
            cell.cancelOrderBlock = {[weak self] in
                guard let self = self else { return }
                var model = MyActionModel()
                model.orderActionType = MyOrderActionType.cancel
                model.orderNo = self.orderModel.orderCode
                model.createTime = self.orderModel.createTime
                self.viewModel.action(model)
            }
            return cell
        case .ticket: // 发票
            let cell = tableView.dequeueReusableCell(withClass: OfflineOrderTicketCell.self)
            cell.model = orderModel
            cell.tapHandler = { [weak self] result in
                if let params = result as? MyActionModel {
                    self?.viewModel.action(params)
                }
            }
            return cell
        case .time, .payInfo, .score, .storePayInfo, .depositPay:
            var identifier = ""
            if itemModel.identifyType == .time {
                identifier = kTimeSubDetailCellID
            } else if itemModel.identifyType == .payInfo || itemModel.identifyType == .depositPay {
                identifier = kPayInfoCellID
            } else if itemModel.identifyType == .score {
                identifier = kScoreCellID
            } else if itemModel.identifyType == .payTime {
                identifier = kPayTimeCellID
            } else if itemModel.identifyType == .storePayInfo { // 定金相关信息
                identifier = kStorePayInfoCellID
            }

            guard let cell = tableView.dequeueReusableCell(withIdentifier: identifier,
                                                           for: indexPath) as? OfflineOrderSubDetailCell else { return OfflineOrderSubDetailCell() }
            let typeModel = itemModel.datas[indexPath.row] as? SubMyOrderDetailCellItem
            if let typeModel = typeModel {
                cell.subItemModel = typeModel
                cell.model = orderModel
            }
            return cell
        case .payList: // 支付方式
            let cell = tableView.dequeueReusableCell(withClass: OfflineOrderPayInfoCell.self)
            let model = itemModel.datas[indexPath.row] as? OfflinePayInfoModel ?? OfflinePayInfoModel()
            cell.model = model
            cell.isLast = itemModel.datas.count - 1 == indexPath.row
            return cell
        default:
            return tableView.dequeueReusableCell(withClass: IndexEmptyCell.self)
        }
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        let itemModel = dataList[indexPath.section]
        switch itemModel.identifyType {
            case .topState:
                return 200.fit
            default:
                return UITableView.automaticDimension
        }
    }

    func tableView(_ tableView: UITableView, willDisplay cell: UITableViewCell, forRowAt indexPath: IndexPath) {
        let itemModel = dataList[indexPath.section]
        if itemModel.identifyType == .topState {
//            navBarView.styleColor = UIColor.clear
        }
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let itemModel = dataList[indexPath.section]
        switch itemModel.identifyType {
        case .package, .addition, .gift:
            if indexPath.row < itemModel.datas.count { // 商品
                let model = itemModel.datas[indexPath.row] as? OfflineGoodsModel ?? OfflineGoodsModel()
                if model.firstCategory != .BK && model.firstCategory != .BA {
                    return
                }
                if model.firstCategory == .BK && model.territoryCode == "01" {
                    // 跳转少儿图书
                    model.skuType = 4
                }

                let vcModel = GoodsLinkModel(spuType: model.skuType, spuCode: model.spuCode, sourcePage: "订单详情页")
                QLink.linkGoodsVC(from: vcModel)
            }
        case .payInfo:
            let typeModel = itemModel.datas[indexPath.row] as? SubMyOrderDetailCellItem
            if let typeModel = typeModel {
                if typeModel.subIdentifyType == .discountPrice {
                    let popView = MyOrderDiscountPopView()
                    /// 包装优惠信息数据
                    var discountArray: [OrderDiscountInfo] = [OrderDiscountInfo]()
                    var productPeculiarDiscount: Double = 0
                    for item in orderModel.preferentialDetailList {
                        if item.isSpecial {
                            productPeculiarDiscount += item.amount
                        } else {
                            discountArray.append(item.convertToOrderDiscountInfo())
                        }
                    }
                    popView.model = (discountArray, orderModel.preferentialAmount, productPeculiarDiscount, 0)
                    popView.tableView.reloadData()
                    popView.show()
                }
            }
        case .time:
            let typeModel = itemModel.datas[indexPath.row] as? SubMyOrderDetailCellItem
            if typeModel?.subIdentifyType == .orderNoCode {
                showOrderNoQrCode()
            }
        default:
            break
        }
    }

    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        let itemModel = dataList[section]
        switch itemModel.identifyType {
        case .ticket, .time, .payInfo, .score, .storeInfo, .orderStatus, .storePayInfo:
            return 8
        case .package, .card:
            if dataList[section].datas.count > 0 {
                return storeHeaderSection.height
            }
        case .addition:
            if dataList[section].datas.count > 0 {
                return additionHeaderSection.height
            }
        case .gift:
            if dataList[section].datas.count > 0 {
                return giftHeaderSection.height
            }
        case .payList:
            if dataList[section].datas.count > 0 {
                return payTypeHeaderSection.height
            }
        default:
            return QHeightZero
        }
        return QHeightZero
    }

    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        let itemModel = dataList[section]
        if itemModel.identifyType == .package || itemModel.identifyType == .card {
//            storeHeaderSection.titleLabel.text = orderModel.stationName
            return storeHeaderSection
        } else if itemModel.identifyType == .addition {
            return additionHeaderSection
        } else if itemModel.identifyType == .gift {
            return giftHeaderSection
        } else if itemModel.identifyType == .payList {
            return payTypeHeaderSection
        }
        return nil
    }

    func tableView(_ tableView: UITableView, heightForFooterInSection section: Int) -> CGFloat {
        let itemModel = dataList[section]
        if itemModel.identifyType == .card {
            return 16
        }
        return QHeightZero
    }

    func tableView(_ tableView: UITableView, viewForFooterInSection section: Int) -> UIView? {
        let itemModel = dataList[section]
        if itemModel.identifyType == .card {
            let view = UIView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 16))
            view.backgroundColor = .white
            return view
        }
        return nil
    }
}

