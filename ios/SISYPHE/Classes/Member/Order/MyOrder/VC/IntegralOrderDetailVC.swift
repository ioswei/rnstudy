//
//  IntegralOrderDetailVC.swift
//  SISYPHE
//
//  Created by awl on 2024/7/24.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import class SiSYPHEBase.DebugLogTool
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QHeightZero
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUIKit
import SnapKit
import Then
import UIKit

class IntegralOrderDetailVC: SBaseViewController {
    let viewModel = IntegralOrderViewModel()
    var orderNo: String?
    var dataList = [MyOrderDetailCellItem]()
    var orderModel = MyOrderModel()

    // MARK: - lazy properties

    lazy var bottomView: IntegralOrderDetailBottomView = {
        let view = IntegralOrderDetailBottomView()
        view.isHidden = true
        view.tapHandler = { [weak self] result in
            if let params = result as? MyActionModel {
                self?.viewModel.action(params)
            }
        }
        return view
    }()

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

    lazy var navBarView: QOrderNavBarView = QOrderNavBarView().then { navbarView in
        navbarView.titleLabel.text = "订单详情"
        navbarView.leftButton.rx.tap.subscribe { [weak self] _ in
            guard let self = self else { return }
            self.leftAction()
            Tracker.track(event: SysAnalyticsOrderDetailEventName.clickOrderDetailBack.rawValue)
        }.disposed(by: rx.disposeBag)
        navbarView.rightButton.isHidden = true
//        navbarView.rightButton.rx.tap.subscribe { [weak self] _ in
//            guard let self = self else { return }
//            SobotKit.openChat(from: self, sender: self.viewModel.orderDetailModel.value.2)
//            Tracker.track(event: SysAnalyticsOrderDetailEventName.clickOrderDetailService)
//        }.disposed(by: rx.disposeBag)
    }

    // MARK: - LifeCycle

    override func viewDidLoad() {
        super.viewDidLoad()
        self.pageViewName = "积分订单详情页"
        viewLayout()
        bindViewModel()
        self.refresh()
    }

    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
    }

    // MARK: - Priviate

    private func bindViewModel() {
        NetwrokMonitor.shared.status.skip(1).subscribe(onNext: { [weak self] status in
            guard let self = self else { return }
            if status == .reachable && self.orderModel.orderMainInfoDTO.orderCode == nil {
                self.refresh()
            }
        }).disposed(by: self.rx.disposeBag)

        QNotification.addObserver(self, selector: #selector(refreshNotifi), name: QNotificationKey.orderFresh.name, object: nil)

        customTableView.register(cellWithClass: IntegralOrderSubDetailCell.self)
        customTableView.register(cellWithClass: IntegralOrderTicketCell.self)
        customTableView.register(cellWithClass: IntegralOrderDetailTopCell.self)
        customTableView.register(cellWithClass: IntegralOrderDetailAddressCell.self)
        customTableView.register(cellWithClass: IntegralOrderDetailSingleCell.self)
        customTableView.register(cellWithClass: IntegralOrderDetailNoteCell.self)
        customTableView.register(cellWithClass: MyOrderDetailScoreCell.self)
        customTableView.register(cellWithClass: IntegralOrderDetailLogisticsCell.self)
        customTableView.register(cellWithClass: IndexEmptyCell.self)

        viewModel.hudObject.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.view.si.dismissHud()
        }).disposed(by: rx.disposeBag)

        viewModel.toastStateObject.subscribe(onNext: { (string, state) in
            SIToast.makeToast(string, state, true, .window)
        }).disposed(by: rx.disposeBag)

        viewModel.orderDetailModel.subscribe(onNext: { [weak self] model in
            guard let self = self else { return }
            self.view.si.dismissHud()
            if model.2.orderMainInfoDTO.orderCode == nil { return }
            if self.dataList.count == 0 { // 当有数据后不在赋值
                self.navBarView.noNetwork = false
            }
            self.dataList = model.0
            self.orderModel = model.2

//            self.orderModel.orderInfo.isDeletedClient = 1 //测试数据
            if self.orderModel.orderMainInfoDTO.isDeletedClient == 1 { // 已删除
                self.navBarView.noNetwork = true
//                self.navBarView.rightButton.isHidden = true
                self.navBarView.titleLabel.text = ""
                self.customTableView.si.reloadData(.empty, R.image.no_delete(), "该订单已被删除")
                return
            }

            self.bottomView.model = model.2.orderMainInfoDTO
            let isActivity = self.bottomView.btnArray.contains(where: { $0.isHidden == false })

            if !isActivity { // 底部工具按钮隐藏
                self.bottomView.isHidden = true
                self.customTableView.snp.remakeConstraints { make in
                    make.edges.equalToSuperview()
                }
                self.customTableView.si.bottomView()
            } else {
                self.bottomView.isHidden = false
//                self.bottomView.snp.updateConstraints { make in
//                    make.height.equalTo(self.bottomView.contentView.height + QHeightBottom)
//                }

                let mainModel = model.2.orderMainInfoDTO
                if mainModel.canceling == true && mainModel.orderStatus == .unsend {
                    self.cancelLabel.isHidden = false
                    self.customTableView.snp.remakeConstraints { make in
                        make.left.top.right.equalToSuperview()
                        make.bottom.equalTo(self.cancelLabel.snp.top)
                    }
                } else {
                    self.customTableView.snp.remakeConstraints { make in
                        make.left.top.right.equalToSuperview()
                        make.bottom.equalTo(self.bottomView.snp.top)
                    }
                    self.cancelLabel.isHidden = true
                }

                let bottomView = UIView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 8))
                bottomView.backgroundColor = .xFAFAFA
                self.customTableView.tableFooterView = bottomView
            }
            self.customTableView.si.reloadData(.empty, R.image.no_shopOrderList(), "您还没有相关订单")

        }).disposed(by: rx.disposeBag)

        viewModel.resultObject.subscribe(onNext: { [weak self] action in
            switch action {
            case .refresh:
                self?.refresh()
            case let .next(resp):
                if let model = resp as? QResp {
                    if model == .success { // 网络请求成功
                        self?.navBarView.noNetwork = false
                    } else { // 网络请求失败
                        if self?.orderModel.orderMainInfoDTO.orderCode == nil {
                            self?.navBarView.noNetwork = true
                        }
                    }
                }
            case .lost:
                self?.customTableView.si.reloadData(.lost)
            case .failed:
                self?.customTableView.si.reloadData(.faild)
            default:
                break
            }
        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: rx.disposeBag)
    }

    private func viewLayout() {
        self.view.backgroundColor = .xFAFAFA
        self.customTitle = "订单详情"
        self.isHiddenCustomNavBarView = true
        self.view.addSubview(self.customTableView)
        self.view.addSubview(self.bottomView)
        self.view.addSubview(self.cancelLabel)

        self.customTableView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }

        self.bottomView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
        }

        self.cancelLabel.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.height.equalTo(32)
            make.bottom.equalTo(bottomView.snp.top)
        }

        self.view.addSubview(self.navBarView)
        self.navBarView.scrollView = self.customTableView
        self.navBarView.scrollLopHeight = (196 - 44 + QHeightStatus)
        self.navBarView.snp.makeConstraints { make in
            make.left.right.top.equalToSuperview()
            make.height.equalTo(NavBarHeight)
        }
        
        customTableView.emptyTapBlock = { [weak self] in
            self?.refresh()
        }
    }

    @objc private func refreshNotifi(object: Notification) {
        let orderCode = object.object as? String
        if let orderCode = orderCode {
            if orderCode == orderNo {
                refresh()
            }
        } else {
            refresh()
        }
    }

    @objc private func refresh() {
        DispatchQueue.main.async {
            self.view.si.addHud()
        }
        self.viewModel.orderDetailNet(self.orderNo)
    }

    override var preferredStatusBarStyle: UIStatusBarStyle {
        if self.navBarView.viewBarStyle {
            return .default
        }
        return .lightContent
    }

    override func baseLoginSucessDataRefresh() {
        self.refresh()
    }

    override func checkDismissTime() {
        if self.si.getCurrentVC()?.isKind(of: IntegralOrderDetailVC.self) == true {
            self.refresh()
        }
    }
}

extension IntegralOrderDetailVC: UITableViewDataSource, UITableViewDelegate {
    func numberOfSections(in tableView: UITableView) -> Int {
        if orderModel.orderMainInfoDTO.isDeletedClient == 1 { // 已删除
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
            let cell = tableView.dequeueReusableCell(withClass: IntegralOrderDetailTopCell.self)
            cell.model = itemModel.datas.first as? OrderInfoModel ?? OrderInfoModel()
            cell.tapHandler = { [weak self] result in
                if let params = result as? MyActionModel {
                    self?.viewModel.action(params)
                }
            }
            return cell

        case .logistics:
            let cell = tableView.dequeueReusableCell(withClass: IntegralOrderDetailLogisticsCell.self)
            cell.model = itemModel.datas.first as? DeliveryDetailsRunningWaterDTO ?? DeliveryDetailsRunningWaterDTO()
            return cell

        case .address:
            let cell = tableView.dequeueReusableCell(withClass: IntegralOrderDetailAddressCell.self)
            cell.model = itemModel.datas.first as? OrderConsigneeInfoModel
            return cell

        case .package:
            let cell = tableView.dequeueReusableCell(withClass: IntegralOrderDetailSingleCell.self)
            let model = itemModel.datas[indexPath.row] as? MyOrderGoodsModel ?? MyOrderGoodsModel()
            /// 补差价单独处理
            model.orderType = itemModel.orderType
            cell.setModelData(model, orderModel, indexPath.row == 0, itemModel.datas.count == indexPath.row + 1)
            return cell

        case .ticket:
            let cell = tableView.dequeueReusableCell(withClass: IntegralOrderTicketCell.self)
            cell.model = orderModel
            cell.tapHandler = { [weak self] result in
                if let params = result as? MyActionModel {
                    self?.viewModel.action(params)
                }
            }
            return cell

        case .time, .payInfo, .score, .integralActualReturn:
            let cell = tableView.dequeueReusableCell(withClass: IntegralOrderSubDetailCell.self)
            let typeModel = itemModel.datas[indexPath.row] as? SubMyOrderDetailCellItem
            if let typeModel = typeModel {
                cell.subItemModel = typeModel
                cell.model = orderModel
            }
            return cell
        default:
            return tableView.dequeueReusableCell(withClass: IndexEmptyCell.self)
        }
    }

    func tableView(_ tableView: UITableView, willDisplay cell: UITableViewCell, forRowAt indexPath: IndexPath) {
        let itemModel = dataList[indexPath.section]
        if itemModel.identifyType == .topState {
            navBarView.styleColor = UIColor.clear
            navBarView.scrollLopHeight = cell.height
        }
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let itemModel = dataList[indexPath.section]
        switch itemModel.identifyType {
        case .logistics:

            if orderModel.appOrderDeliveryDetailsDTOS.count > 1 { // 多个配送信息
                let controller = MyOrderLogisticsListVC()
                controller.appOrderDeliveryDetailsDTOS = orderModel.appOrderDeliveryDetailsDTOS
                QLink.link(controller)
            } else if orderModel.appOrderDeliveryDetailsDTOS.count == 1 { // 1个配送信息
                if let deliveryModel = orderModel.appOrderDeliveryDetailsDTOS.first {
                    if deliveryModel.isLogisticsInfo == true {
                        let controller = MyExpressVC()
                        controller.deliveryModel = deliveryModel
                        QLink.link(controller)
                    } else {
                        let controller = MyExpressUnsendVC()
                        controller.deliveryModel = deliveryModel
                        QLink.link(controller)
                    }
                }
            }

            DebugLogTool.sDebugPrint("跳转物流相关")

        case .package:
//            if indexPath.row < itemModel.datas.count { // 商品
//                let model = itemModel.datas[indexPath.row] as? MyOrderGoodsModel ?? MyOrderGoodsModel()
//            }
            break
        case .payInfo:
            let typeModel = itemModel.datas[indexPath.row] as? SubMyOrderDetailCellItem
            if let typeModel = typeModel {
                if typeModel.subIdentifyType == .discountPrice {
                    let popView = MyOrderDiscountPopView()
                    var discountArray = orderModel.orderDiscountInfoDTO
                    let productPeculiarDiscount = orderModel.orderMainInfoDTO.productPeculiarDiscount
                    let freightPeculiarDiscount = orderModel.orderMainInfoDTO.freightPeculiarDiscount
                    var totalCouponsDiscountAmount = 0.0
                    orderModel.orderCouponInfoDTO.forEach({
                        totalCouponsDiscountAmount += $0.discountAmount
                    })
                    orderModel.comboDiscountInfos.forEach {
                        discountArray.append($0.convertOrderDiscountInfoModel())
                    }
                    let totalDiscountAmount = orderModel.orderMainInfoDTO.discountAmount - totalCouponsDiscountAmount
                    popView.model = (discountArray, totalDiscountAmount, productPeculiarDiscount, freightPeculiarDiscount)
                    popView.show()
                } else if typeModel.subIdentifyType == .expressDiscountPrice {
                    var discountArr = [ConfirmOrderDiscountItem]()
                    var totalDiscountAmount = 0.0
                    for item in orderModel.orderFreightInfoDTO {
                        totalDiscountAmount += item.discountAmount
                        let freight = ConfirmOrderDiscountItem()
                        freight.discountPrice = item.discountAmount.priceString
                        freight.activityName = item.discountDesc
                        discountArr.append(freight)
                    }

                    let discountView = ConfirmOrderDiscountView()
                    discountView.linkPage = .dailyTopic
                    discountView.showData(dataArray: discountArr, discountAmount: totalDiscountAmount.priceString, title: "运费优惠")
                    discountView.show()
                }
            }
        case .score:
            break
        case .integralActualReturn:
            let typeModel = itemModel.datas[indexPath.row] as? SubMyOrderDetailCellItem
            if typeModel?.subIdentifyType == .integralOpen {
                viewModel.updateIntegralReturn()
            }
        default:
            break
        }
    }

    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        return QHeightZero
    }

    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        return nil
    }

    func tableView(_ tableView: UITableView, heightForFooterInSection section: Int) -> CGFloat {
        if section == 0 {
            return QHeightZero
        }
        return SpacingMacro.spacing_xs
    }

    func tableView(_ tableView: UITableView, viewForFooterInSection section: Int) -> UIView? {
        if section == 0 {
            return nil
        }
        let view = UIView()
        view.backgroundColor = .xFAFAFA
        return view
    }
}
