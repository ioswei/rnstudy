//
//  OfflineOrderViewModel.swift
//  SISYPHE
//
//  Created by Link on 2023/2/24.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class RxRelay.BehaviorRelay
import class SiSYPHEBase.BaseViewModel
import let SiSYPHEBase.QNotification

import Differentiator
import SiSYPHEUrlRoutes

import HandyJSON
import RxCocoa
import RxDataSources
import UIKit

class OfflineOrderViewModel: OrderDetailBaseViewModel {
    var orderDetailModel = BehaviorRelay(value: ([MyOrderDetailCellItem](), 0, OfflineOrderModel()))
    var isOrderNetScuccess = false // 监听接口请求是否成功
    var orderModer = OfflineOrderModel()
    var invoiceViewModel = InvoiceOrderViewModel()
    let cardViewModel = CardViewModel()

    /// 商店信息
    var dataStoreInfo: StoreInfoModel = StoreInfoModel()

    /// 取消订单文案
    var cancelInfoModel: FailedInfoItem?

    func action(_ actionModel: MyActionModel) {
        switch actionModel.orderActionType {
        case .look: // 查看订单
            let lookVC = OfflineAfterDetailVC()
            lookVC.afterSaleOrderCode = actionModel.orderNo
            QLink.link(lookVC)

        case .pay, .detailPay: // 立即支付
            orderDetailNet(actionModel.orderNo, action: actionModel)
        case .delete, .detailDelete: // 删除订单

            let alertView = CommonAlertView(title: "订单作为购买凭证，删除后将无法找回", message: "确认删除该订单？")
            alertView.image = UIImage(named: "notice_order")
            let cancelAction = CommonAlertAction(title: "取消", handler: {})
            let confirmAction = CommonAlertAction(title: "确认", type: .cancel) {
                self.orderDeleteNet(actionModel.orderNo, actionModel: actionModel)
            }
            alertView.actions = [cancelAction, confirmAction]
            alertView.show()

        case .oldAddTicket: // 老订单发票
            CommonAlertView.exp_show("当前订单暂无法自主开票，若需开具发票请联系客服，请谅解", nil, nil, "确定") { _ in
            }

        case .detailTicket: // 发票详情
            // 跳转查看发票详情
            routeToURL(SiSYPHEURLPathMap.invoiceList.rawValue, ["orderNo": actionModel.orderNo])
        case .addTicket: // 添加发票
            // 请调orderAddTiketNet 接口
            let dateFormatte = DateFormatter()
            dateFormatte.timeZone = TimeZone(abbreviation: "GMT+8")
            dateFormatte.dateFormat = "yyyy-MM-dd HH:mm:ss"
            dateFormatte.locale = Locale(identifier: "zh_Hans_CN")
            dateFormatte.calendar = Calendar(identifier: .iso8601)
            let timestamp = dateFormatte.date(from: "2022-5-1 00:00:00")
            let dateInterval = timestamp?.timeIntervalSince1970

            let orderDateInterval = dateFormatte.date(from: actionModel.createTime)?.timeIntervalSince1970
            guard let orderDateInterval = orderDateInterval, let dateInterval = dateInterval else { return }

            if orderDateInterval < dateInterval {
                CommonAlertView.exp_show("当前订单无法线上自主开票，若需开具发票请联系对应的门店工作人员，请谅解。", nil, nil, "确认") { _ in
                }
                return
            }
            let view = InvoicePopView()
//            view.isOffline = true
            view.orderCode = actionModel.orderNo
            view.popType = .addTicket
            view.resultBlock = { model, isNeedBtnClick in
                if let model = model {
                    if !isNeedBtnClick {
                        self.invoiceViewModel.addInvoiceBuyerInfo(model: model, type: .addTicket)
                    }
                }
            }
            view.whetherNeedInvoice.accept(true)
            view.show()

            let clickPrams = ["orderId": actionModel.orderNo] as [String: Any]
            Tracker.track(event: SysAnalyticsOrderDetailEventName.clickOrderDetailSupplementalInvoice.rawValue, properties: clickPrams)
        case .modifyTicket: // 修改发票
            // 请调orderModifyTiketNet 接口

            let view = InvoicePopView()
            view.orderCode = actionModel.orderNo
            view.popType = .modifyTicket

            view.resultBlock = { model, _ in
                if let model = model {
                    self.invoiceViewModel.addInvoiceBuyerInfo(model: model, type: .modifyTicket)
                }
            }
            view.whetherNeedInvoice.accept(false)
            view.show()

            let clickPrams = ["orderId": actionModel.orderNo] as [String: Any]
            Tracker.track(event: SysAnalyticsOrderDetailEventName.clickOrderDetailInvoice.rawValue, properties: clickPrams)
        case .cancel: // 取消订单
            self.fetchFailedOrderInfo(orderCode: actionModel.orderNo) { [weak self] model in
                guard let self = self else { return }
                if let item = model, !item.copywriting.isEmpty {
                    let alertView = CommonAlertView(title: item.copywriting, message: "")
                    alertView.hightString = item.highlight
                    let cancelAction = CommonAlertAction(title: "残忍取消", type: .cancel) {
                        self.cancelOrder(actionModel: actionModel)
                    }
                    let confirmAction = CommonAlertAction(title: "我再想想", handler: {})
                    alertView.actions = [cancelAction, confirmAction]
                    alertView.show()
                } else {
                    let alertView = CommonAlertView(title: "本单已享质量保障，有任何质量问题可包邮退换货。确定继续取消订单？", message: "")
                    alertView.titleAttributes = [.font: UIFont.xRegular(14),
                                                 .foregroundColor: UIColor.x333333]
                    let cancelAction = CommonAlertAction(title: "残忍取消", type: .cancel) {
                        self.cancelOrder(actionModel: actionModel)
                    }
                    let confirmAction = CommonAlertAction(title: "我再想想", handler: {})
                    alertView.actions = [cancelAction, confirmAction]
                    alertView.show()
                }
            }
        case .record: // 售后记录
            let afterRecordVC = MyAfterOrderOfflineListVC()
            afterRecordVC.orderCode = actionModel.orderNo
            QLink.link(afterRecordVC)
        /// 电子小票
        case .receipt:
//            if let json = orderModer.toJSONString() {
//                routeToURL(SiSYPHEURLPathMap.routeOfflineDetailTicketPreview.rawValue,["data": json])
//            }
            let vc = ElectronicTicketVC()
            if orderModer.isCard {
                vc.dataList = coverToCardReceiptModel()
            } else {
                vc.dataList = coverToGoodsReceiptModel()
            }
            vc.model = orderModer
            QLink.link(vc)
        // 绑卡
        case .bind:
            goToCardBag()
        default:
            break
        }
    }

    /// 取消订单
    func cancelOrder(actionModel: MyActionModel) {
        self.afterCancelReason { [weak self] models in
            guard let self = self else { return }
            let view = QCancelOrderView()
            view.models = models
            view.showRestoreCart = self.cancelInfoModel?.showRestoreCart ?? false
            view.noticeString = self.cancelInfoModel?.quickTips ?? "限时优惠活动、预售、秒杀等资格可能失效订单一旦取消，无法恢复"
            view.resultBlock = { result in
                self.orderCancelReasonNet(actionModel.orderNo, restoreCart: result.isAddCart, reason: result.reason)
            }
            view.show()

            let clickPrams = ["orderId": actionModel.orderNo] as [String: Any]
            Tracker.track(event: SysAnalyticsOrderDetailEventName.clickOrderDetailCancelOrder.rawValue, properties: clickPrams)
        }
    }

    override init() {
        super.init()
    }
}

extension OfflineOrderViewModel {
    // 申请取消订单
    func orderCancelReasonNet(_ orderNo: String, restoreCart: Bool, reason: String) {
        MyOrderActivity.share.loading(type: .loading, title: "已为您申请取消订单，请等待")

        QNetworking.request(QOrderApi.orderCancelReason(params: ["orderCode": orderNo, "reason": reason, "restoreCart": restoreCart]).mapi) { model in
            if model.code == .success {
                if let currentVC = (self.si.getCurrentVC() as? MyOrderDetailVC), currentVC.isKind(of: MyOrderDetailVC.self) {
                    QNotification.post(name: QNotificationKey.orderFresh.name, object: nil) // 订单详情
                } else {
                    self.resultObject.onNext(.refresh(nil))
                }
                MyOrderActivity.share.loading(type: .success, title: model.message ?? "订单已取消", isDismiss: true)
            } else if model.code == .warn {
                MyOrderActivity.share.loading(type: .unknown, title: model.message ?? "请稍后查看", isDismiss: true)

                self.updateOrderCancelStyle()

            } else if model.code == .refresh {
                MyOrderActivity.share.loading(type: .fail, title: model.message ?? "订单取消失败", isDismiss: true)
                QNotification.post(name: QNotificationKey.orderFresh.name, object: nil)
            } else {
                MyOrderActivity.share.loading(type: .fail, title: model.message ?? "订单取消失败", isDismiss: true)
            }
        }
    }

    func orderCancelApplyNet(_ orderNo: String) {
        QNetworking.request(QOrderApi.queryAppOrderCancelApply(params: ["orderCode": orderNo]).mapi) { model in
            if model.code == .success {
                if let applyModer = model.transform(type: OrderCancelApplyDTO.self) {
                    if applyModer.orderCancelStatus == 1 { // 取消中
                        self.updateOrderCancelStyle()
                    }
                }
                // 测试数据
//                let detail = self.orderModer
//                detail.orderMainInfoDTO.canceling = true
//                let allPackage = detail.orderLogisticsV2DTOS.count + (detail.unDeliverOrderDetail.count > 0 ? 1 : 0) + (detail.unDeliverCancelOrderDetail.count > 0 ? 1 : 0)
//                self.orderDetailModel.accept((self.configOrderDetail(detail), allPackage, detail))// 1 当已拆包裹+未拆包裹 > 1 都显示 2 当.package 显示物流追踪
            }
        }
    }

    func updateOrderCancelStyle() {
        let detail = self.orderModer
        detail.canceling = true
        self.orderDetailModel.accept((self.configOrderDetail(detail), 0, detail)) // 1 当已拆包裹+未拆包裹 > 1 都显示 2 当.package 显示物流追踪
    }

    func orderDetailNet(_ orderNo: String?, action: MyActionModel? = nil) {
        QNetworking.request(QOrderApi.offlineOrderDetail(params: ["orderCode": orderNo ?? ""]).mapi) { model in
            if model.code == .success {
                if let detail = model.transform(type: OfflineOrderModel.self) {
                    self.orderModer = detail
                    // 获取镜像店信息
                    self.fetchMirrorStoreInfoNoStaute(stationCode: detail.stationCode)
                    if detail.orderStatus == .WAIT_DELIVER {
                        self.orderCancelApplyNet(orderNo ?? "")
                    }
                    if let orderAction = action {
                        let actionType = orderAction.orderActionType
                        switch actionType {
                        case .pay, .detailPay:
                            let cashierOrderInfo = QOrderInfoModel.transformOffline(from: detail)
                            let cashierVC = CashierVC()
                            cashierVC.entranceType = actionType == .pay ? .orderList : .orderDetail
                            cashierVC.viewModel = CashierViewModel(orderInfo: cashierOrderInfo)
                            QLink.link(cashierVC)
                        default:
                            break
                        }
                    }
                }
            } else {
                self.resultObject.onNext(model.code == .netLost ? .lost : .failed)
                if NetwrokMonitor.shared.status.value == .reachable {
                    self.resultObject.onNext(.toast(model.message ?? "获取订单详情失败"))
                }
                if action == nil {
                    self.resultObject.onNext(.next(QResp.fail))
                    return
                }
            }
        }
    }

    /// 获取镜像店信息
    func fetchMirrorStoreInfo(stationCode: String) {
        let parameter = ["stationCode": stationCode]
        QNetworking.request(QOrderApi.fentchMirrorStore(parameters: parameter).mapi) { model in
            if model.code == .success {
                if let storeModel = model.transform(type: StoreInfoModel.self) {
                    self.orderModer.stationName = storeModel.showName
                    self.dataStoreInfo = storeModel
                    self.orderModer.storeModel = storeModel
                } else {
                    QToast(message: "暂无店铺信息")
                }
            } else {
                QToast(message: "获取店铺信息失败")
            }
            self.orderDetailModel.accept((self.configStoreOrderDetail(self.orderModer), 0, self.orderModer))
        }
    }

    /// 获取镜像店信息 - 全部门店
    func fetchMirrorStoreInfoNoStaute(stationCode: String) {
        let parameter = ["stationCode": stationCode]
        QNetworking.request(QOrderApi.fentchMirrorStoreNoStaute(parameters: parameter).mapi) { model in
            if model.code == .success {
                if let storeModel = model.transform(type: StoreInfoModel.self) {
                    self.orderModer.stationName = storeModel.showName
                    self.dataStoreInfo = storeModel
                    self.orderModer.storeModel = storeModel
                } else {
                    QToast(message: "暂无店铺信息")
                }
            } else {
                QToast(message: "获取店铺信息失败")
            }
            self.orderDetailModel.accept((self.configStoreOrderDetail(self.orderModer), 0, self.orderModer))
        }
    }

    /// 删除订单
    func orderDeleteNet(_ orderNo: String, actionModel: MyActionModel) {
        QNetworking.request(QOrderApi.orderClientDelete(params: ["orderCode": orderNo]).mapi) { model in
            if model.code == .success {
                self.resultObject.onNext(.toast(model.message ?? "订单删除成功"))
                if actionModel.orderActionType == .delete {
                    self.resultObject.onNext(.refresh(nil))
                } else if actionModel.orderActionType == .detailDelete {
                    QNotification.post(name: QNotificationKey.orderFresh.name, object: nil)
                    QLink.dismiss()
                }

            } else {
                self.resultObject.onNext(.toast(model.message ?? "订单删除失败"))
            }
        }
    }

    func goToCardBag() {
        if QLink.hasJumpLogin() {
            cardViewModel.queryCardAlertProtocolsRecord { [weak self] status in
                guard let self = self else { return }
                if status && SiSYPHEAuth.realNameAuthentication { // 两个条件都满足，进入我的卡包
                    self.cardViewModel.queryElectronicsCardStatus { status in
                        let cardListVC = CardsListController()
                        cardListVC.isSingleAddCard = status
                        QLink.link(cardListVC)
                    }
                } else { // 只要有一个不满足，关闭当前页面，返回 我的tab
                    QLink.linkHome(index: TabbarEnum.mine.rawValue)
                }
            }
        }
    }

    func configStoreOrderDetail(_ orderModel: OfflineOrderModel) -> [MyOrderDetailCellItem] {
        if orderModel.orderType != .PRE_SALE_SELF_PICKUP { // 线下订单
            return configOrderDetail(orderModel)
        }
        var dataList = [MyOrderDetailCellItem]()

        let topStateModel = MyOrderDetailCellItem()
        topStateModel.identifyType = .topState
        topStateModel.datas.append(orderModel)
        dataList.append(topStateModel)

        // 包裹信息
        let packageModel = MyOrderDetailCellItem()
        if !orderModel.goodsList.isEmpty {
            packageModel.identifyType = .package
            packageModel.datas = orderModel.goodsList
        } else if !orderModel.askCardList.isEmpty {
            packageModel.identifyType = .card
            packageModel.datas = orderModel.askCardList
        }
        packageModel.orderType = .OFFLINE_RETAIL
        dataList.append(packageModel)

        // 附加商品
        if !orderModel.additionalList.isEmpty {
            let addingModel = MyOrderDetailCellItem()
            addingModel.identifyType = .addition
            addingModel.orderType = .OFFLINE_RETAIL
            addingModel.datas = orderModel.additionalList
            dataList.append(addingModel)
        }

        // 赠品
        if !orderModel.giftList.isEmpty {
            let giftModel = MyOrderDetailCellItem()
            giftModel.identifyType = .gift
            giftModel.orderType = .OFFLINE_RETAIL
            giftModel.datas = orderModel.giftList
            dataList.append(giftModel)
        }

        if orderModel.orderFlowType != .cancel && orderModel.orderFlowType != .refund && orderModel.orderType == .PRE_SALE_SELF_PICKUP {
            // 店铺信息
            let infoModel = MyOrderDetailCellItem()
            infoModel.identifyType = .storeInfo
            dataList.append(infoModel)
            infoModel.datas = {
                let deliveryWay = SubMyOrderDetailCellItem()
                deliveryWay.isFirst = true
                deliveryWay.subIdentifyType = .deliveryWay
                deliveryWay.content = "到店自提"

                let deliveryStore = SubMyOrderDetailCellItem()
                deliveryStore.subIdentifyType = .deliveryStore
                deliveryStore.content = self.dataStoreInfo.showName

                let openTime = SubMyOrderDetailCellItem()
                openTime.subIdentifyType = .openTime
                openTime.content = "\(self.dataStoreInfo.businessStart) - \(self.dataStoreInfo.businessEnd)"

                let phone = SubMyOrderDetailCellItem()
                phone.subIdentifyType = .phone
                phone.content = self.dataStoreInfo.showPhone
                var array: [SubMyOrderDetailCellItem] = [SubMyOrderDetailCellItem]()
                array.append(contentsOf: [deliveryWay, deliveryStore, openTime, phone])

                if orderModel.orderFlowType != .orderCreate {
                    let prePay = SubMyOrderDetailCellItem()
                    if orderModel.orderFlowType == .waitPay {
                        prePay.subIdentifyType = .prePayDelivery
                        prePay.content = "\(orderModel.pickupStartTime) 至 \(orderModel.pickupEndTime)"
                    } else if orderModel.orderFlowType == .waitDelivery {
                        prePay.subIdentifyType = .preDeliveryTime
                        prePay.content = "\(orderModel.pickupStartTime) 至 \(orderModel.pickupEndTime)"
                    } else if orderModel.orderFlowType == .completed {
                        prePay.subIdentifyType = .deliveryTime
                        prePay.content = orderModel.finishTime
                    }
                    prePay.isLast = true

                    array.append(prePay)
                } else {
                    phone.isLast = true
                }

                return array
            }()
        }

        /// 订单状态流程
        let orderStatus = MyOrderDetailCellItem()
        orderStatus.identifyType = .orderStatus
        orderStatus.datas.append(orderModel)
        dataList.append(orderStatus)

        let timeModel = MyOrderDetailCellItem()
        timeModel.identifyType = .time
        dataList.append(timeModel)
        timeModel.datas = {
            let orderNoModel = SubMyOrderDetailCellItem()
            if orderModel.orderFlowType == .orderCreate || orderModel.orderFlowType == .cancel || orderModel.orderFlowType == .refund {
                orderNoModel.subIdentifyType = .orderNo
            } else {
                orderNoModel.subIdentifyType = .orderNoCode
            }

            let timeModel = SubMyOrderDetailCellItem()
            timeModel.subIdentifyType = .orderTime

            var array: [SubMyOrderDetailCellItem] = [SubMyOrderDetailCellItem]()
            orderNoModel.isFirst = true
            array.append(contentsOf: [orderNoModel, timeModel])

            if !orderModel.payTime.isEmpty {
                let payTimeModel = SubMyOrderDetailCellItem()
                if orderModel.orderFlowType == .waitPay || orderModel.orderFlowType == .refund {
                    payTimeModel.title = "订金支付时间"
                } else if orderModel.orderFlowType == .waitDelivery {
                    payTimeModel.title = "尾款支付时间"
                } else {
                    payTimeModel.title = "支付时间"
                }
                payTimeModel.subIdentifyType = .payTime
                array.append(payTimeModel)
            }
            return array
        }()

        /// 线下线上订单支付信息
        let payStoreInfoModel = MyOrderDetailCellItem()
        payStoreInfoModel.identifyType = .storePayInfo
        dataList.append(payStoreInfoModel)
        if orderModel.orderFlowType == .cancel || orderModel.orderFlowType == .refund {
            payStoreInfoModel.datas = {
                var modelArray = [SubMyOrderDetailCellItem]()

                if orderModel.depositRealAmount > 0 {
                    let handselModel = SubMyOrderDetailCellItem()
                    handselModel.title = "订金"
                    handselModel.subIdentifyType = .preMoney
                    handselModel.content = orderModel.depositAmount.priceString
                    modelArray.append(handselModel)

//                    if orderModel.orderFlowType == .refund {
//                        let leftMoneyModel = SubMyOrderDetailCellItem()
//                        leftMoneyModel.title = "尾款"
//                        leftMoneyModel.subIdentifyType = .leftMoney
//                        leftMoneyModel.content = orderModel.tailAmount.priceString
//                        modelArray.append(leftMoneyModel)
//                    }

                    let priceModel = SubMyOrderDetailCellItem()
                    priceModel.title = "商品原价"
                    priceModel.subIdentifyType = .goodsPrice
                    priceModel.content = orderModel.originalPriceTotal.priceString
                    modelArray.append(priceModel)

                    let tradeModel = SubMyOrderDetailCellItem()
//                    if orderModel.orderFlowType == .refund {
//                        tradeModel.title = "实付金额"
//                    } else {
//                        tradeModel.title = "实收金额"
//                    }
                    tradeModel.title = "实付金额"
                    tradeModel.subIdentifyType = .payPrice
                    tradeModel.content = orderModel.depositRealAmount.priceString
                    modelArray.append(tradeModel)

                    /// 找零
                    if orderModel.changeAmount != 0 {
                        let cutPriceModel = SubMyOrderDetailCellItem()
                        cutPriceModel.title = "找零"
                        cutPriceModel.subIdentifyType = .cutPrice
                        cutPriceModel.content = orderModel.changeAmount.priceString
                        modelArray.append(cutPriceModel)
                    }

                    /// 抹零
                    if orderModel.smallChangeAmount != 0 {
                        let cutPriceModel = SubMyOrderDetailCellItem()
                        cutPriceModel.subIdentifyType = .cutPrice
                        modelArray.append(cutPriceModel)
                    }

                    modelArray.last?.isLast = true
                } else {
                    let priceModel = SubMyOrderDetailCellItem()
                    priceModel.title = "商品原价"
                    priceModel.subIdentifyType = .goodsPrice
                    priceModel.isLine = true
                    priceModel.content = orderModel.originalPriceTotal.priceString
                    modelArray.append(priceModel)
                }

                return modelArray
            }()
        } else {
            payStoreInfoModel.datas = {
                var modelArray = [SubMyOrderDetailCellItem]()

                let handselModel = SubMyOrderDetailCellItem()
                handselModel.title = "订金"
                handselModel.subIdentifyType = .preMoney
                handselModel.content = orderModel.depositAmount.priceString
                modelArray.append(handselModel)

                let leftMoneyModel = SubMyOrderDetailCellItem()
                leftMoneyModel.title = "尾款"
                leftMoneyModel.subIdentifyType = .leftMoney
                leftMoneyModel.content = orderModel.tailAmount.priceString
                modelArray.append(leftMoneyModel)

                let priceModel = SubMyOrderDetailCellItem()
                if orderModel.orderFlowType == .orderCreate {
                    priceModel.title = "商品原价"
                    priceModel.subIdentifyType = .goodsPrice
                    priceModel.content = orderModel.originalPriceTotal.priceString
                } else if orderModel.orderFlowType == .waitPay {
                    priceModel.title = "订金实付金额"
                    priceModel.subIdentifyType = .payPrice
                    priceModel.content = orderModel.depositRealAmount.priceString
                } else {
                    priceModel.title = "实收金额"
                    priceModel.subIdentifyType = .payPrice
                    priceModel.content = orderModel.realAmount.priceString
                }
                modelArray.append(priceModel)

                /// 找零
                if orderModel.changeAmount != 0 {
                    let cutPriceModel = SubMyOrderDetailCellItem()
                    cutPriceModel.title = "找零"
                    cutPriceModel.subIdentifyType = .cutPrice
                    cutPriceModel.content = orderModel.changeAmount.priceString
                    modelArray.append(cutPriceModel)
                }

                /// 抹零
                if orderModel.smallChangeAmount != 0 {
                    let cutPriceModel = SubMyOrderDetailCellItem()
                    cutPriceModel.subIdentifyType = .cutPrice
                    modelArray.append(cutPriceModel)
                }
                modelArray.last?.isLast = true

                return modelArray
            }()
        }

        if orderModel.orderFlowType == .orderCreate {
            /// 订金需支付
            let payStoreInfoModel = MyOrderDetailCellItem()
            payStoreInfoModel.identifyType = .depositPay
            dataList.append(payStoreInfoModel)
            payStoreInfoModel.datas = {
                let priceModel = SubMyOrderDetailCellItem()
                priceModel.title = "订金需支付"
                priceModel.isLast = true
                priceModel.isFirst = true
                priceModel.subIdentifyType = .moneyNeedPay
                priceModel.content = orderModel.depositAmount.priceString
                var modelArray = [SubMyOrderDetailCellItem]()
                modelArray.append(priceModel)
                return modelArray
            }()
        }

        // 支付信息
        if orderModel.payInfoList.count > 0 {
            let payListModel = MyOrderDetailCellItem()
            payListModel.identifyType = .payList
            payListModel.datas = orderModel.payInfoList
            dataList.append(payListModel)
        }

        // 持有发票模型(通过接口请求),当有数据的时候显示,无数据的不显示
        let ticketModel = MyOrderDetailCellItem()
        ticketModel.identifyType = .ticket
        ticketModel.datas.append(orderModel)
        dataList.append(ticketModel)

        // 积分相关
        var hasScore = true
        if orderModel.orderFlowType == .cancel {
            if orderModel.depositRealAmount <= 0 {
                hasScore = false
            }
        } else if orderModel.orderFlowType == .orderCreate {
            hasScore = false
        }

        if hasScore {
            let scoreModel = MyOrderDetailCellItem()
            scoreModel.identifyType = .score
            scoreModel.datas.append(orderModel)
            dataList.append(scoreModel)

            scoreModel.datas = {
                let subScoreModel = SubMyOrderDetailCellItem()
                subScoreModel.subIdentifyType = .subScore
                return [subScoreModel]
            }()
        }

        return dataList
    }

    func configOrderDetail(_ orderModel: OfflineOrderModel) -> [MyOrderDetailCellItem] {
        var dataList = [MyOrderDetailCellItem]()

        let topStateModel = MyOrderDetailCellItem()
        topStateModel.identifyType = .topState
        topStateModel.datas.append(orderModel)
        dataList.append(topStateModel)

        if !orderModel.coffeeFetchNumber.isEmpty {
            let makingModel = MyOrderDetailCellItem()
            makingModel.identifyType = .making
            makingModel.datas.append(orderModel)
            dataList.append(makingModel)
        }

        // 包裹信息
        let packageModel = MyOrderDetailCellItem()
        if !orderModel.goodsList.isEmpty {
            packageModel.identifyType = .package
            packageModel.datas = orderModel.goodsList
        } else if !orderModel.askCardList.isEmpty {
            packageModel.identifyType = .card
            packageModel.datas = orderModel.askCardList
        }
        packageModel.orderType = .OFFLINE_RETAIL
        dataList.append(packageModel)

        // 附加商品
        if !orderModel.additionalList.isEmpty {
            let addingModel = MyOrderDetailCellItem()
            addingModel.identifyType = .addition
            addingModel.orderType = .OFFLINE_RETAIL
            addingModel.datas = orderModel.additionalList
            dataList.append(addingModel)
        }

        // 赠品
        if !orderModel.giftList.isEmpty {
            let giftModel = MyOrderDetailCellItem()
            giftModel.identifyType = .gift
            giftModel.orderType = .OFFLINE_RETAIL
            giftModel.datas = orderModel.giftList
            dataList.append(giftModel)
        }

        /// 订单状态流程
        let orderStatus = MyOrderDetailCellItem()
        orderStatus.identifyType = .orderStatus
        orderStatus.datas.append(orderModel)
        dataList.append(orderStatus)

        let timeModel = MyOrderDetailCellItem()
        timeModel.identifyType = .time
        dataList.append(timeModel)
        timeModel.datas = {
            let cardModel = SubMyOrderDetailCellItem()

            let orderNoModel = SubMyOrderDetailCellItem()
            orderNoModel.subIdentifyType = .orderNoCode

            let timeModel = SubMyOrderDetailCellItem()
            timeModel.subIdentifyType = .orderTime

            var array: [SubMyOrderDetailCellItem] = [SubMyOrderDetailCellItem]()
            if orderModel.isCard {
                cardModel.subIdentifyType = .card
                cardModel.isFirst = true
                array.append(contentsOf: [cardModel, orderNoModel, timeModel])
            } else {
                orderNoModel.isFirst = true
                array.append(contentsOf: [orderNoModel, timeModel])
            }

            if !orderModel.payTime.isEmpty {
                let payTimeModel = SubMyOrderDetailCellItem()
                payTimeModel.subIdentifyType = .payTime
                array.append(payTimeModel)
            }
            return array
        }()

        /// 付款信息
        let payInfoModel = MyOrderDetailCellItem()
        payInfoModel.identifyType = .payInfo
        dataList.append(payInfoModel)
        payInfoModel.datas = {
            var modelArray = [SubMyOrderDetailCellItem]()

            let goodsPriceModel = SubMyOrderDetailCellItem()
            goodsPriceModel.subIdentifyType = .goodsPrice
            goodsPriceModel.isFirst = true
            modelArray.append(goodsPriceModel)

            if orderModel.orderStatus != .TRADE_CANCELED && orderModel.orderStatus != .WAIT_PAY {
                let realPriceModel = SubMyOrderDetailCellItem()
                realPriceModel.subIdentifyType = .tradeAccount
                modelArray.append(realPriceModel)
            }

            /// 找零
            if orderModel.changeAmount != 0 {
                let cutPriceModel = SubMyOrderDetailCellItem()
                cutPriceModel.title = "找零"
                cutPriceModel.subIdentifyType = .cutPrice
                cutPriceModel.content = orderModel.changeAmount.priceString
                modelArray.append(cutPriceModel)
            }

            /// 抹零
            if orderModel.smallChangeAmount != 0 {
                let cutPriceModel = SubMyOrderDetailCellItem()
                cutPriceModel.subIdentifyType = .cutPrice
                modelArray.append(cutPriceModel)
            }

            /// 优惠金额
            if orderModel.preferentialAmount != 0 {
                let discountModel = SubMyOrderDetailCellItem()
                discountModel.subIdentifyType = .discountPrice
                modelArray.append(discountModel)
            }

            /// 优惠券
            if orderModel.preferentialCouponAmount != 0 {
                let couponsDiscountModel = SubMyOrderDetailCellItem()
                couponsDiscountModel.subIdentifyType = .couponsiscountPrice
                modelArray.append(couponsDiscountModel)
            }

            modelArray.last?.isLast = true
            return modelArray
        }()

        if orderModel.payInfoList.count > 0 {
            // 支付信息
            let payListModel = MyOrderDetailCellItem()
            payListModel.identifyType = .payList
            payListModel.datas = orderModel.payInfoList
            dataList.append(payListModel)
        }

        // 持有发票模型(通过接口请求),当有数据的时候显示,无数据的不显示
        let ticketModel = MyOrderDetailCellItem()
        ticketModel.identifyType = .ticket
        ticketModel.datas.append(orderModel)
        dataList.append(ticketModel)

        // 积分相关
        var hasScore = true
        if orderModel.orderFlowType == .cancel {
            if orderModel.depositRealAmount <= 0 {
                hasScore = false
            }
        }
        if hasScore {
            let scoreModel = MyOrderDetailCellItem()
            scoreModel.identifyType = .score
            scoreModel.datas.append(orderModel)
            dataList.append(scoreModel)

            scoreModel.datas = {
                let subScoreModel = SubMyOrderDetailCellItem()
                subScoreModel.subIdentifyType = .subScore
                return [subScoreModel]
            }()
        }

        return dataList
    }

    // 获取商品小票模型
    func coverToGoodsReceiptModel() -> [SectionModel<String, ElectronicTicketModel>] {
        var items = [SectionModel<String, ElectronicTicketModel>]()

        let timeSection = setupSectionModel(title: "下单时间：", content: orderModer.createTime)
        let propertySection = SectionModel(model: "属性", items: [ElectronicTicketModel()])

        // 商品组合一起
        var goodsSection: SectionModel<String, ElectronicTicketModel> {
            var goods = [ElectronicTicketModel]()
            /// 商品
            for item in orderModer.goodsList {
                let elc = ElectronicTicketModel()
                elc.title = item.name
                elc.content = "¥" + item.tradeAmount.priceString
                elc.amount = "¥" + item.originalPrice.priceString
                elc.num = "\(item.num)"
                elc.discout = "-¥" + item.preferentialAmount.priceString
                goods.append(elc)
            }

            /// 附加商品
            for item in orderModer.additionalList {
                let elc = ElectronicTicketModel()
                elc.title = "【加】\(item.name)"
                elc.content = "¥" + item.tradeAmount.priceString
                elc.amount = "¥" + item.originalPrice.priceString
                elc.num = "\(item.num)"
                elc.discout = "-¥" + item.preferentialAmount.priceString
                goods.append(elc)
            }
            let model = SectionModel(model: "商品", items: goods)
            return model
        }

        var giftSection: SectionModel<String, ElectronicTicketModel> {
            var gifts = [ElectronicTicketModel]()
            if !orderModer.giftList.isEmpty {
                gifts.append(ElectronicTicketModel())
            }
            for (index, item) in orderModer.giftList.enumerated() {
                let elc = ElectronicTicketModel()
                elc.title = "\(index + 1)、\(item.name)"
                gifts.append(elc)
            }
            let model = SectionModel(model: "赠品", items: gifts)
            return model
        }

        let totalSection = setupSectionModel(title: "合计：", content: "¥" + orderModer.tradeAmountSum.priceString)
        let priceSection = setupSectionModel(title: "应付金额：", content: "¥" + orderModer.tradeAmount.priceString)
        let tradeSection = setupSectionModel(title: "实收金额：", content: "¥" + orderModer.realAmount.priceString)
        let smallSection = setupSectionModel(title: "抹零：", content: "¥" + orderModer.smallChangeAmount.priceString)
        let rebackSection = setupSectionModel(title: "找零：", content: "¥" + orderModer.changeAmount.priceString)

        var disSection: SectionModel<String, ElectronicTicketModel> {
            var preferentials = [ElectronicTicketModel]()
            if !orderModer.preferentialDetailList.isEmpty || orderModer.preferentialCouponAmount != 0 {
                preferentials.append(ElectronicTicketModel())
            }
            for item in orderModer.preferentialDetailList {
                let elc = ElectronicTicketModel()
                elc.title = item.name
                elc.content = "-¥" + item.amount.priceString
                preferentials.append(elc)
            }

            if orderModer.preferentialCouponAmount != 0 {
                let elc = ElectronicTicketModel()
                elc.title = "优惠券"
                elc.content = "-¥" + orderModer.preferentialCouponAmount.priceString
                preferentials.append(elc)
            }

            let model = SectionModel(model: "优惠活动：", items: preferentials)
            return model
        }

        var paySection: SectionModel<String, ElectronicTicketModel> {
            var pays = [ElectronicTicketModel]()
            if !orderModer.payInfoList.isEmpty {
                pays.append(ElectronicTicketModel())
            }
            for item in orderModer.payInfoList {
                let elc = ElectronicTicketModel()
                if !item.cardCode.isEmpty {
                    elc.title = "\(item.name) \(item.cardCode)"
                } else {
                    elc.title = item.name
                }
                elc.content = "¥" + item.amount.priceString
                pays.append(elc)
            }

            let model = SectionModel(model: "支付方式：", items: pays)
            return model
        }

        var sorceSection: SectionModel<String, ElectronicTicketModel> {
            var sorces = [ElectronicTicketModel]()
            let sor = ElectronicTicketModel()
            sor.content = orderModer.predictIntegral.priceString
            sorces.append(sor)

            let notice = ElectronicTicketModel()
            notice.title = "（\(orderModer.integralShowMark)）"
            sorces.append(notice)
            let model = SectionModel(model: "本次积分：", items: sorces)
            return model
        }

        items.append(timeSection)
        items.append(propertySection)
        items.append(goodsSection)
        items.append(giftSection)
        items.append(totalSection)
        items.append(priceSection)
        items.append(tradeSection)
        if self.orderModer.changeAmount != 0 {
            items.append(rebackSection)
        }
        if self.orderModer.smallChangeAmount != 0 {
            items.append(smallSection)
        }
        items.append(disSection)
        items.append(paySection)
        items.append(sorceSection)

        return items
    }

    // 获取储值卡
    func coverToCardReceiptModel() -> [SectionModel<String, ElectronicTicketModel>] {
        var items = [SectionModel<String, ElectronicTicketModel>]()

        let timeSection = setupSectionModel(title: "下单时间：", content: orderModer.createTime)
        items.append(timeSection)

        // 单卡展示样式不同
        if orderModer.askCardList.count == 1 && orderModer.askCardList.first?.num == 1 {
            var cards = [ElectronicTicketModel]()
            let cardNo = ElectronicTicketModel()
            cardNo.title = "卡号："
            cardNo.content = orderModer.askCardList.first?.cardCode ?? ""
            cards.append(cardNo)

            let elcType = ElectronicTicketModel()
            elcType.title = "卡类型："
            elcType.content = orderModer.askCardList.first?.askCardTypeName ?? "储值卡"
            cards.append(elcType)

            let model = SectionModel(model: "储值卡", items: cards)
            items.append(model)
        } else {
            /// 储值卡
            for item in orderModer.askCardList {
                var cards = [ElectronicTicketModel]()
                let elcNo = ElectronicTicketModel()
                elcNo.title = "卡号："
                elcNo.content = item.cardCode
                cards.append(elcNo)

                let elcType = ElectronicTicketModel()
                elcType.title = "卡类型："
                elcType.content = item.askCardTypeName
                cards.append(elcType)

                let elc = ElectronicTicketModel()
                elc.title = "单卡充值金额："
                elc.content = fetchDisplayPrice(price: item.amount)
                cards.append(elc)

                let elcNum = ElectronicTicketModel()
                elcNum.title = "充值张数："
                elcNum.content = "\(item.num)"
                cards.append(elcNum)

                let model = SectionModel(model: "储值卡", items: cards)
                items.append(model)
            }
        }

        var giftSection: SectionModel<String, ElectronicTicketModel> {
            var gifts = [ElectronicTicketModel]()
            if !orderModer.giftList.isEmpty {
                gifts.append(ElectronicTicketModel())
            }
            for (index, item) in orderModer.giftList.enumerated() {
                let elc = ElectronicTicketModel()
                elc.title = "\(index + 1)、\(item.name)"
                gifts.append(elc)
            }
            let model = SectionModel(model: "赠品", items: gifts)
            return model
        }

        let totalSection = setupSectionModel(title: "合计：", content: fetchDisplayPrice(price: orderModer.tradeAmountSum))
        let tradePrice = setupSectionModel(title: "应付金额：", content: fetchDisplayPrice(price: orderModer.tradeAmount))
        let disCountPrice = setupSectionModel(title: "优惠金额：", content: fetchDisplayPrice(price: orderModer.preferentialAmount))
        let realPrice = setupSectionModel(title: "实收金额：", content: fetchDisplayPrice(price: orderModer.realAmount))
        let rebackSection = setupSectionModel(title: "找零：", content: "¥" + orderModer.changeAmount.priceString)

        var disSection: SectionModel<String, ElectronicTicketModel> {
            var preferentials = [ElectronicTicketModel]()
            if !orderModer.preferentialDetailList.isEmpty || orderModer.preferentialCouponAmount != 0 {
                preferentials.append(ElectronicTicketModel())
            }
            for item in orderModer.preferentialDetailList {
                let elc = ElectronicTicketModel()
                elc.title = item.name
                elc.content = fetchDisplayPrice(price: item.amount, isSub: true)
                preferentials.append(elc)
            }

            if orderModer.preferentialCouponAmount != 0 {
                let elc = ElectronicTicketModel()
                elc.title = "优惠券"
                elc.content = "-¥" + orderModer.preferentialCouponAmount.priceString
                preferentials.append(elc)
            }

            let model = SectionModel(model: "优惠活动：", items: preferentials)
            return model
        }

        var paySection: SectionModel<String, ElectronicTicketModel> {
            var pays = [ElectronicTicketModel]()
            if !orderModer.payInfoList.isEmpty {
                pays.append(ElectronicTicketModel())
            }
            for item in orderModer.payInfoList {
                let elc = ElectronicTicketModel()
                if !item.cardCode.isEmpty {
                    elc.title = "\(item.name) \(item.cardCode)"
                } else {
                    elc.title = item.name
                }
                elc.content = fetchDisplayPrice(price: item.amount)
                pays.append(elc)
            }

            let model = SectionModel(model: "支付方式：", items: pays)
            return model
        }

        items.append(contentsOf: [giftSection, totalSection, tradePrice, realPrice, rebackSection, disCountPrice, disSection, paySection])

        return items
    }

    func setupSectionModel(title: String, content: String) -> SectionModel<String, ElectronicTicketModel> {
        let timeItem = ElectronicTicketModel()
        timeItem.content = content
        return SectionModel(model: title, items: [timeItem])
    }

    func fetchDisplayPrice(price: Double, isSub: Bool = false) -> String {
        if isSub {
            return "-¥" + price.priceString
        } else {
            return "¥" + price.priceString
        }
    }

    /// 查询订单挽留文案
    func fetchFailedOrderInfo(orderCode: String, resultBlock: ((FailedInfoItem?) -> Void)?) {
        if self.cancelInfoModel != nil {
            resultBlock?(self.cancelInfoModel)
            return
        }
        let params = ["orderCode": orderCode, "type": "CANCEL_ORDER", "showsLoading": true] as [String: Any]
        QNetworking.request(QOrderApi.failedPayInfo(parameters: params).mapi) { model in
            if model.code == .success {
                if let detail = model.transform(type: FailedInfoItem.self) {
                    self.cancelInfoModel = detail
                    resultBlock?(detail)
                } else {
                    resultBlock?(nil)
                }
            } else {
                resultBlock?(nil)
            }
        }
    }
}
