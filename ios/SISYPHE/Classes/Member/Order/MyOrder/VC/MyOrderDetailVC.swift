//
//  MyOrderDetailVC.swift
//  SISYPHE
//
//  Created by AWL on 2020/7/10.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightZero
import class SiSYPHEBase.DebugLogTool
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen
import UIKit
import Then
import SnapKit


let kPackageH: CGFloat = 44+8 //包裹头部高度

class MyOrderDetailVC: SBaseViewController {

    let kTimeSubDetailCellID = "kTimeSubDetailCellID"
    let kPayInfoCellID = "kPayInfoCellID"
    let kScoreCellID = "kScoreCellID"
    let kPayTimeCellID = "kPayTimeCellID"

    let viewModel = MyOrderViewModel()
    var orderNo: String?
    var dataList = [MyOrderDetailCellItem]()
    var orderModel = MyOrderModel()

    // MARK: - lazy properties
    lazy var bottomView: MyOrderDetailBottomView = {
        let view = MyOrderDetailBottomView()
        view.isHidden = true
        view.tapHandler = {[weak self] result in
            if let params = result as? MyActionModel {
                self?.viewModel.action(params)
            }
        }
        return view
    }()
    
    lazy var redemptionHeaderSection = OrderDetailHeaderTitleSection().then { view in
        view.titleLabel.text = "顺手买"
        view.backgroundColor = .white
        view.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: 33)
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

    lazy var navBarView: QOrderNavBarView = QOrderNavBarView().then { (navbarView) in
        navbarView.titleLabel.text = "订单详情"
        navbarView.leftButton.rx.tap.subscribe { [weak self] (_) in
            guard let self = self else { return }
            self.leftAction()
            Tracker.track(event: SysAnalyticsOrderDetailEventName.clickOrderDetailBack.rawValue)
        }.disposed(by: rx.disposeBag)
        navbarView.rightButton.rx.tap.subscribe { [weak self] (_) in
            guard let self = self else { return }
            SobotKit.openChat(from: self, sender: self.viewModel.orderDetailModel.value.2)
            Tracker.track(event: SysAnalyticsOrderDetailEventName.clickOrderDetailService.rawValue)
        }.disposed(by: rx.disposeBag)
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
        if self.si.getCurrentVC()?.isKind(of: MyOrderDetailVC.self) == true {
            self.refresh()
        }

    }

    // MARK: - LifeCycle
    override func viewDidLoad() {
        super.viewDidLoad()
        self.pageViewName = "订单详情页"
        viewLayout()
        bindViewModel()
        self.refresh()
    }

    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
    }

    // MARK: - Priviate
    func bindViewModel() {

        NetwrokMonitor.shared.status.skip(1).subscribe(onNext: { [weak self] status in
            guard let self = self else { return }
            if status == .reachable && self.orderModel.orderMainInfoDTO.orderCode == nil {
                self.view.hideToast()
                self.refresh()
            }
        }).disposed(by: self.rx.disposeBag)

        QNotification.addObserver(self, selector: #selector(refreshNotifi), name: QNotificationKey.orderFresh.name, object: nil)
        customTableView.register(MyOrderSubDetailCell.self, forCellReuseIdentifier: kTimeSubDetailCellID)
        customTableView.register(MyOrderSubDetailCell.self, forCellReuseIdentifier: kPayInfoCellID)
        customTableView.register(MyOrderSubDetailCell.self, forCellReuseIdentifier: kScoreCellID)
        customTableView.register(OfflineOrderSubDetailCell.self, forCellReuseIdentifier: kPayTimeCellID)
        customTableView.register(cellWithClass: MyOrderDetailTopCell.self)
        customTableView.register(cellWithClass: MyOrderDetailAddressCell.self)
        customTableView.register(cellWithClass: MyOrderDetailSingleCell.self)
        customTableView.register(cellWithClass: MyOrderTicketCell.self)
        customTableView.register(cellWithClass: MyOrderDetailNoteCell.self)
        customTableView.register(cellWithClass: MyOrderDetailScoreCell.self)
        customTableView.register(cellWithClass: MyOrderDetailLogisticsCell.self)
        customTableView.register(cellWithClass: IndexEmptyCell.self)

        viewModel.orderDetailModel.subscribe(onNext: {[weak self] (model) in
            guard let self = self else { return }
            if model.2.orderMainInfoDTO.orderCode == nil { return }
            if self.dataList.count == 0 { //当有数据后不在赋值
                self.navBarView.noNetwork = false
            }
            self.dataList = model.0
            self.orderModel = model.2

//            self.orderModel.orderInfo.isDeletedClient = 1 //测试数据
            if self.orderModel.orderMainInfoDTO.isDeletedClient == 1 {//已删除
                self.navBarView.noNetwork = true
                self.navBarView.rightButton.isHidden = true
                self.navBarView.titleLabel.text = ""
                self.customTableView.si.reloadData(.empty, R.image.no_delete(), "该订单已被删除")
                return

            }

            self.bottomView.model = model.2.orderMainInfoDTO
            let isActivity = self.bottomView.btnArray.contains(where: {$0.isHidden == false})

            if !isActivity {//底部工具按钮隐藏
                self.bottomView.isHidden = true
                self.customTableView.snp.remakeConstraints { (make) in
                    make.edges.equalToSuperview()
                }
                self.customTableView.si.bottomView()
            } else {

                self.bottomView.isHidden = false

                self.bottomView.snp.updateConstraints { make in
                    make.height.equalTo(self.bottomView.contentView.height + QHeightBottom)
                }

                let mainModel = model.2.orderMainInfoDTO
                if mainModel.canceling == true && mainModel.orderStatus == .unsend {
                    self.cancelLabel.isHidden = false
                    self.customTableView.snp.remakeConstraints { (make) in
                        make.left.top.right.equalToSuperview()
                        make.bottom.equalTo(self.cancelLabel.snp.top)
                    }
                } else {
                    self.customTableView.snp.remakeConstraints { (make) in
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

        viewModel.resultObject.subscribe(onNext: {[weak self] (action) in
            switch action {
            case .toast(let message):
                self?.view.makeToast(message)
            case .refresh:
                self?.refresh()
            case .next(let resp):
                if let model = resp as? QResp {
                    if model == .success {//网络请求成功
                        self?.navBarView.noNetwork = false
                    } else {//网络请求失败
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

    func viewLayout() {
        self.view.backgroundColor = .xFAFAFA
        self.customTitle = "订单详情"
        self.isHiddenCustomNavBarView = true
        self.view.addSubview(self.customTableView)
        self.view.addSubview(self.bottomView)
        self.view.addSubview(self.cancelLabel)

        self.customTableView.snp.makeConstraints { (make) in
            make.edges.equalToSuperview()
        }

        self.bottomView.snp.makeConstraints { (make) in
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(self.bottomView.contentView.height + QHeightBottom)
        }

        self.cancelLabel.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.height.equalTo(32)
            make.bottom.equalTo(bottomView.snp.top)
        }

        self.view.addSubview(self.navBarView)
        self.navBarView.scrollView = self.customTableView
        self.navBarView.scrollLopHeight = (196-44 + QHeightStatus)
        self.navBarView.snp.makeConstraints { (make) in
            make.left.right.top.equalToSuperview()
            make.height.equalTo(NavBarHeight)
        }
        self.customTableView.emptyTapBlock = {[weak self] in
            self?.refresh()
        }
    }

    @objc func refreshNotifi(object: Notification) {
        let orderCode = object.object as? String
        if let orderCode = orderCode {
            if orderCode == orderNo {
                refresh()
            }
        } else {
            refresh()
        }
    }
    
    @objc func refresh() {
        self.viewModel.orderDetailNet(self.orderNo)
    }

}

extension MyOrderDetailVC: UITableViewDataSource, UITableViewDelegate {
    func numberOfSections(in tableView: UITableView) -> Int {

        if self.orderModel.orderMainInfoDTO.isDeletedClient == 1 {//已删除
            return 0

        }

        return self.dataList.count
    }

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return  self.dataList[section].datas.count
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let itemModel =  self.dataList[indexPath.section]
        switch itemModel.identifyType {
        case .topState:
            let cell = tableView.dequeueReusableCell(withClass: MyOrderDetailTopCell.self)
            cell.model = itemModel.datas.first as? OrderInfoModel ?? OrderInfoModel()
            cell.tapHandler = {[weak self] result in
                if let params = result as? MyActionModel {
                    self?.viewModel.action(params)
                }
            }
            return cell

        case .logistics:
            let cell = tableView.dequeueReusableCell(withClass: MyOrderDetailLogisticsCell.self)
            cell.model = itemModel.datas.first as? DeliveryDetailsRunningWaterDTO ?? DeliveryDetailsRunningWaterDTO()
            return cell

        case .address:
            let cell = tableView.dequeueReusableCell(withClass: MyOrderDetailAddressCell.self)
            cell.model = itemModel.datas.first as? OrderConsigneeInfoModel
            if self.viewModel.orderModer.orderMainInfoDTO.orderStatus == .unpay || self.viewModel.orderModer.orderMainInfoDTO.orderStatus == .unsend {
                cell.changeAddressButton.isHidden = false
            } else {
                cell.changeAddressButton.isHidden = true
            }
            /// 修改地址
            cell.changeAddressBlock = { [weak self] in
                guard let self = self else { return }
                if let orderCode = self.viewModel.orderModer.orderMainInfoDTO.orderCode {
                    let addressPopView = MyOrderChangeAddressPopView().then { popView in
                        popView.linkPage = .dailyTopic
                    }
                    addressPopView.orderStatus = self.viewModel.orderModer.orderMainInfoDTO.orderStatus
                    addressPopView.viewModel.orderCode = orderCode
                    addressPopView.viewModel.fetchChangeAddress()
                    addressPopView.show()
                } else {
                    QToast(message: "订单号异常")
                }
            }
            return cell

        case .package:

            let cell = tableView.dequeueReusableCell(withClass: MyOrderDetailSingleCell.self)

            let model = itemModel.datas[indexPath.row] as? MyOrderGoodsModel ?? MyOrderGoodsModel()
            if model.skuType == 1 || model.skuType == 4{//图书
                cell.style = .pakageBook
            } else {
                cell.style = .pakageLife
            }
            /// 补差价单独处理
            model.orderType = itemModel.orderType

            cell.setModelData(model, orderModel, self.viewModel)
            return cell
            
        case .redemption:///营销换购
            let cell = tableView.dequeueReusableCell(withClass: MyOrderDetailSingleCell.self)

            let model = itemModel.datas[indexPath.row] as? MyOrderGoodsModel ?? MyOrderGoodsModel()
            if model.skuType == 1 || model.skuType == 4 {//图书
                cell.style = .pakageBook
            } else {
                cell.style = .pakageLife
            }
            /// 补差价单独处理
            model.orderType = itemModel.orderType

            cell.setModelData(model, orderModel, self.viewModel)
            return cell

        case .ticket:
            let cell = tableView.dequeueReusableCell(withClass: MyOrderTicketCell.self)
            cell.model = self.orderModel
            cell.tapHandler = {[weak self] result in

                if let params = result as? MyActionModel {
                    self?.viewModel.action(params)
                }

            }
            return cell

        case .orderNote:
            let cell = tableView.dequeueReusableCell(withClass: MyOrderDetailNoteCell.self)
            cell.model = self.orderModel
            return cell

        case .time, .payInfo, .score:
            var identifier = ""

            if itemModel.identifyType == .time {
                identifier = kTimeSubDetailCellID
            } else if itemModel.identifyType == .payInfo {
                identifier = kPayInfoCellID
            } else if itemModel.identifyType == .score {
                identifier = kScoreCellID
            } else if itemModel.identifyType == .payTime {
                identifier = kPayTimeCellID
            }

            guard let cell = tableView.dequeueReusableCell(withIdentifier: identifier,
                                                           for: indexPath) as? MyOrderSubDetailCell else { return MyOrderSubDetailCell() }
            let typeModel = itemModel.datas[indexPath.row] as? SubMyOrderDetailCellItem
            if let typeModel = typeModel {
                cell.subItemModel = typeModel
                cell.model = self.orderModel
            }
            return cell
        default:
            return tableView.dequeueReusableCell(withClass: IndexEmptyCell.self)
        }
    }

    func tableView(_ tableView: UITableView, willDisplay cell: UITableViewCell, forRowAt indexPath: IndexPath) {
        let itemModel =  self.dataList[indexPath.section]
        if itemModel.identifyType == .topState {
            self.navBarView.styleColor = UIColor.clear
            self.navBarView.scrollLopHeight = cell.height
        }
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let itemModel =  self.dataList[indexPath.section]
        switch itemModel.identifyType {

        case .logistics:


                if orderModel.appOrderDeliveryDetailsDTOS.count > 1 { //多个配送信息
                    let controller = MyOrderLogisticsListVC()
                    controller.appOrderDeliveryDetailsDTOS = orderModel.appOrderDeliveryDetailsDTOS
                    QLink.link(controller)
                } else if orderModel.appOrderDeliveryDetailsDTOS.count == 1{ //1个配送信息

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

        case .package,.redemption:
            if indexPath.row < itemModel.datas.count { //商品
                let model = itemModel.datas[indexPath.row] as? MyOrderGoodsModel ?? MyOrderGoodsModel()
                if model.skuActivityType == .EXCITATION_GIFT {
                    return
                }
                if itemModel.orderType == .PAY_DIFFERENCE {
                    return
                }
                
                let vcModel = GoodsLinkModel(spuType: model.skuType, spuCode: model.spuCode ?? "", sourcePage: "订单详情页")
                QLink.linkGoodsVC(from: vcModel)

                let clickPrams = ["index": indexPath.row, "skuCode": model.skuCode ?? ""] as [String: Any]
                Tracker.track(event: SysAnalyticsOrderDetailEventName.clickOrderDetailGoods.rawValue, properties: clickPrams)
            }
        case .payInfo:
            let typeModel = itemModel.datas[indexPath.row] as? SubMyOrderDetailCellItem
            if let typeModel = typeModel {
                if typeModel.subIdentifyType == .discountPrice {
                    let popView = MyOrderDiscountPopView()
                    var discountArray = self.orderModel.orderDiscountInfoDTO
                    let productPeculiarDiscount = self.orderModel.orderMainInfoDTO.productPeculiarDiscount
                    let freightPeculiarDiscount = self.orderModel.orderMainInfoDTO.freightPeculiarDiscount
                    var totalCouponsDiscountAmount = 0.0
                    self.orderModel.orderCouponInfoDTO.forEach({
                        totalCouponsDiscountAmount += $0.discountAmount
                    })
                    self.orderModel.comboDiscountInfos.forEach {
                        discountArray.append($0.convertOrderDiscountInfoModel())
                    }
                    let totalDiscountAmount = self.orderModel.orderMainInfoDTO.discountAmount - totalCouponsDiscountAmount
                    popView.model = (discountArray, totalDiscountAmount, productPeculiarDiscount, freightPeculiarDiscount)
                    popView.show()
                } else if typeModel.subIdentifyType == .expressDiscountPrice {
                    var discountArr = [ConfirmOrderDiscountItem]()
                    var totalDiscountAmount = 0.0
                    for item in self.orderModel.orderFreightInfoDTO {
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
//            let typeModel = itemModel.datas[indexPath.row] as? SubMyOrderDetailCellItem
//            if let typeModel = typeModel {
//                if typeModel.subIdentifyType == .subScore {
//                    QIntegralView().show()
//                }
//            }
            break

        default:
            break
        }

    }

    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {

        let itemModel =  self.dataList[section]
        switch itemModel.identifyType {
        case .ticket, .time, .payInfo, .address:
            let type = itemModel.identifyType
            if type == .address && (self.orderModel.appOrderDeliveryDetailsDTOS.first?.detailsRunningWaterDTOS.count ?? 0) == 0 {
                return QHeightZero
            } else {
                return 8
            }
        case .package:

            return 8 + 16
        case .redemption:
            return self.dataList[section].datas.count > 0 ? self.redemptionHeaderSection.height : QHeightZero
        default:
            return QHeightZero
        }

    }

    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        let itemModel =  self.dataList[section]
        if itemModel.identifyType == .package {
            let headerView = UIView()
            let bottomView = UIView()
            bottomView.backgroundColor = UIColor.white
            headerView.addSubview(bottomView)
            bottomView.snp.makeConstraints { make in
                make.left.bottom.right.equalToSuperview()
                make.height.equalTo(16)
            }
            return headerView
        } else if itemModel.identifyType == .redemption {
            return self.redemptionHeaderSection
        }
        return nil
    }

    func tableView(_ tableView: UITableView, heightForFooterInSection section: Int) -> CGFloat {

        return QHeightZero

    }

    func tableView(_ tableView: UITableView, viewForFooterInSection section: Int) -> UIView? {

        return nil

    }

}
