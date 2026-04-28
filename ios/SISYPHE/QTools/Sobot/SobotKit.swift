//
//  SobotKit.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/11/2.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//



#if !DEBUG && product
fileprivate let appKey = "05bdf9ea69d94914ab8a8eaac574225c"
#else
fileprivate let appKey = "36199940cbe44481b05488f1232e89dd"
#endif

import UIKit
import class SiSYPHEBase.DebugLogTool
import SiSYPHEUrlRoutes
import protocol SobotKit.SobotService
import class SobotKit.ZCKitInfo
import class SobotKit.ZCLibClient
import class SobotKit.ZCSobotApi
import class SobotKit.ZCChatController
import class SobotKit.ZCOrderGoodsModel
import class SobotKit.ZCLibCusMenu
import class SobotKit.ZCLibInitInfo
import class SobotKit.ZCProductInfo
import protocol SobotKit.ZCChatControllerDelegate

@objcMembers class SobotKit: NSObject, SobotService {
    
    func postCustomerServiceSession(_ staffName: String?, sessionID: String?) {
        guard let sessionID = sessionID else { return }
        SobotKit.postCustomerServiceSession(staffName ?? "", sessionID)
    }
    
    
    /// 单例
    private static let instance = SobotKit()
    
    /// 会话界面UI配置信息
    private lazy var kitInfo = ZCKitInfo().then { (info) in
        info.backgroundColor = UIColor.xCDCDCD.withAlphaComponent(0.3)
        info.titleFont = .xRegular(16)
        info.topViewTextColor = .black
        info.leftChatColor = .white
        info.leftChatTextColor = .black
        info.rightChatColor = UIColor(hex: 0x046626)
        info.rightChatTextColor = .white
        info.chatFont = .xRegular(14)
        // 是否显示转人工按钮
        info.isShowTansfer = false
        var menuArray = [ZCLibCusMenu]()
        let order = ZCLibCusMenu()
        order.title = "订单"
        order.url = "sobot://sendOrderMsg"
        order.imgName = "im-menu-order"
        let goods = ZCLibCusMenu()
        goods.title = "商品"
        goods.url = "sobot://sendGoodsMsg"
        goods.imgName = "im-menu-goods"
        menuArray.append(contentsOf: [order, goods])
        info.cusMoreArray = NSMutableArray(array: menuArray)
        info.hideMenuSatisfaction = true
        info.hideMenuFile = true
        info.hideMenuLeave = true
        info.navcBarHidden = true
    }
    
    /// 注册智齿机器人客服
    class func register() {
        let info = ZCLibClient.getZCLibClient()?.libInitInfo ?? ZCLibInitInfo()
        info.title_type = "4";
        info.custom_title = "我的客服";
        info.default_language = "zh-Hans_lproj";
        info.absolute_language = "zh-Hans_lproj";
        ZCLibClient.getZCLibClient()?.libInitInfo = info
        ZCSobotApi.initSobotSDK(appKey, result: { (object) in
            DebugLogTool.sDebugPrint("SobotSDK初始化完成：\(object)")
        })
        DebugLogTool.sDebugPrint("智齿机器人客服版本：\(ZCSobotApi.getVersion())")
    }
    
    class func openChat(from viewController: UIViewController? = nil, sender: AnyObject? = nil) {
        guard let currentController = viewController ?? SobotKit.getCurrentVC(),
              let navigationController = currentController.navigationController else { return }
        var viewControllers = navigationController.viewControllers
        ZCLibClient.getZCLibClient()?.libInitInfo.partnerid = SiSYPHEAuth.userModel?.userCode ?? ""
        self.autoSend(from: currentController, sender)
        if let chatVC = self.assembleChatVC() {
            if let chatIndex = viewControllers.firstIndex(where: { $0.isKind(of: ZCChatController.self) }) {
                viewControllers.removeLast(viewControllers.count - chatIndex)
                viewControllers.append(chatVC)
                navigationController.setViewControllers(viewControllers, animated: true)
            } else {
                navigationController.pushViewController(chatVC, animated: true)
            }
        }
        
    }
    
    class func assembleChatVC() -> ZCChatController? {
        let chatVC =  ZCSobotApi.openZCChat(self.instance.kitInfo,
                                            target: self.instance,
                                            pageBlock: nil,
                                            messageLinkClick: { (link) in
            switch link {
            case "sobot://sendOrderMsg":
                let orderView = SobotOrderView()
                orderView.selectOrderClosure = { (model) in
                    self.sendOrder(model)
                }
                orderView.selectOfflineOrderClosure = { (model) in
                    self.sendOfflineOrder(model)
                }
                orderView.show()
                
            case "sobot://sendGoodsMsg":
                let goodsView = SobotGoodsView()
                goodsView.selectCartItemClosure = { (model) in
                    self.sendCartItem(model)
                }
                goodsView.selectCollectedGoodsClosure = { (model) in
                    self.sendCollectedGoods(model)
                }
                goodsView.show()
                
            case "申请售后":
                routeToURL(SiSYPHEURLPathMap.routeAfterSaleOrderList.rawValue)
                
            case "物流查询":
                routeToURL(SiSYPHEURLPathMap.routeMyOrderListVC.rawValue, ["position":"3"])
                
            case "门店查询":
                let storeListVC = StoreListVC()
                QLink.link(storeListVC)
                
            case "发票服务":
                let invoiceServiceVC = InvoiceServiceVC()
                QLink.link(invoiceServiceVC)
                
            default:
                //订单详情
                if link.hasPrefix("orderCode=") {
                    let orderInfo = link.components(separatedBy: "&")
                    //0线上 1线下 2售后
                    var orderType = 0
                    var isAfterSale = 0
                    var orderCode = ""
                    orderInfo.forEach { string in
                        if let value = string.components(separatedBy: "=").last {
                            if string.hasPrefix("orderCode=") {
                                orderCode = value
                            } else if string.hasPrefix("isAfterSale=") {
                                if value == "1" {
                                    isAfterSale = 1
                                } else if value == "0" {
                                    isAfterSale = 0
                                }
                            } else if string.hasPrefix("orderType=") {
                                if value == "0" {
                                    orderType = 0
                                } else {
                                    orderType = 1
                                }
                            }
                        }
                    }
                    if isAfterSale == 1 {
                        /// 售后订单
                        switch orderType {
                        case 0:
                            // 普通售后订单
                            let afterSaleVC = QAfterDetailVC()
                            afterSaleVC.afterId = orderCode
                            QLink.link(afterSaleVC)
                        case 1:
                            // 线下订单
                            let orderDetailVC = OfflineAfterDetailVC()
                            orderDetailVC.afterSaleOrderCode = orderCode
                            QLink.link(orderDetailVC)
                        default:
                            break
                        }
                    } else {
                        switch orderType {
                        case 0:
                            // 普通订单
                            routeToURL(SiSYPHEURLPathMap.routeOnlineOrderDetail.rawValue, ["orderNo": orderCode])
                        case 1:
                            // 线下订单
                            routeToURL(SiSYPHEURLPathMap.routeOfflineOrderDetail.rawValue, ["orderNo": orderCode])
                        default:
                            break
                        }
                    }
                } else if link.hasPrefix("spuCode=") {
                    //商品详情
                    let goodsInfo = link.components(separatedBy: "&")
                    if let spuCode = goodsInfo.first?.components(separatedBy: "=").last,
                       let spuType = goodsInfo.last?.components(separatedBy: "=").last?.int {
                        let model = GoodsLinkModel(spuType: spuType, spuCode: spuCode)
                        QLink.linkGoodsVC(from: model)
                    }
                } else {
                    return false
                }
                break
            }
            return true
        })
        chatVC?.sobotService = self.instance
        return chatVC
    }
    
    class func autoSend(from currentController: UIViewController,  _ sender: AnyObject?) {
        if sender != nil {
            self.instance.kitInfo.autoSendOrderMessage = true
            self.instance.kitInfo.isSendInfoCard = true
            self.instance.kitInfo.orderGoodsInfo = nil
            self.instance.kitInfo.productInfo = nil
            ZCLibClient.getZCLibClient()?.libInitInfo.service_mode = 4
            if currentController.isKind(of: SIGoodsDetailVC.self) {
                if let lifeModel = sender as? LifeModel {
                    self.instance.kitInfo.productInfo = self.transformLifeDetailToSend(lifeModel)
                }
            } else if currentController.isKind(of: MyOrderDetailVC.self) {
                if let orderModel = sender as? MyOrderModel {
                    self.instance.kitInfo.orderGoodsInfo = self.transformOrderDetailToSend(orderModel)
                }
            } else if currentController.isKind(of: QAfterDetailVC.self) {
                if let model = sender as? QAfterSalesDetailModel {
                    self.instance.kitInfo.orderGoodsInfo = self.transformAfterSalesToSend(model)
                }
            } else if currentController.isKind(of: StoreOrderDetailVC.self) {
                if let model = sender as? OfflineOrderModel {
                    self.instance.kitInfo.orderGoodsInfo = self.transformOffineOrderDetailToSend(model)
                }
            }  else if currentController.isKind(of: OfflineAfterDetailVC.self) {
                if let model = sender as? OfflineAfterModel {
                    self.instance.kitInfo.orderGoodsInfo = self.transformOfflineAfterSalesToSend(model)
                }
            }
        } else {
            ZCLibClient.getZCLibClient()?.libInitInfo.service_mode = 0
            self.instance.kitInfo.autoSendOrderMessage = false
            self.instance.kitInfo.productInfo = nil
            self.instance.kitInfo.orderGoodsInfo = nil
        }
    }
    
    class func sendOrder(_ order: OrderListModel) {
        ZCSobotApi.sendOrderGoodsInfo(self.transformOrderToSend(order), resultBlock: { message, code in
            
        })
    }
    
    class func sendOfflineOrder(_ order: MyOrderOfflineModel) {
        ZCSobotApi.sendOrderGoodsInfo(self.transformOfflineOrderToSend(order), resultBlock: { message, code in
            
        })
    }
    
    class func sendCartItem(_ cartItem: CartItemModel) {
        ZCSobotApi.send(self.transformCartItemToSend(cartItem)) { (message, code) in
            
        }
    }
    
    class func sendCollectedGoods(_ goods: GoodsResultModel) {
        ZCSobotApi.send(self.transformGoodsToSend(goods)) { (message, code) in
            
        }
    }
    
    class func sendLifeDetail(_ lifeModel: LifeModel) {
        ZCSobotApi.send(self.transformLifeDetailToSend(lifeModel)) { (message, code) in
            
        }
    }
    
    class func sendOrderDetail(_ order: MyOrderModel) {
        ZCSobotApi.sendOrderGoodsInfo(self.transformOrderDetailToSend(order)) { (message, code) in
            
        }
    }
    
    class func sendAfterSales(_ order: QAfterSalesDetailModel) {
        ZCSobotApi.sendOrderGoodsInfo(self.transformAfterSalesToSend(order)) { (message, code) in
            
        }
    }
    
    class func sendOfflineAfterSales(_ order: OfflineAfterModel) {
        ZCSobotApi.sendOrderGoodsInfo(self.transformOfflineAfterSalesToSend(order)) { (message, code) in
            
        }
    }
    
    /// 记录会话日志
    /// - Parameters:
    ///   - csStaffName: 客服名称
    ///   - sessionId: 会话ID
    @objc class func postCustomerServiceSession(_ csStaffName: String, _ sessionId: String) {
        debugPrint("客服：\(csStaffName)会话Id：\(sessionId)")
        let parameters = ["csStaffName": csStaffName, "sessionId": sessionId]
        QNetworking.request(SobotApi.customerServiceSessionWriteLog(params: parameters).mapi) { response in
            if response.code == .success {
            } else {
                QToast(message: response.message ?? "记录会话日志失败")
            }
        }
    }
}

extension SobotKit {
    
    /// 转换发送线上订单
    /// - Parameter order: 订单
    /// - Returns: 智齿所需要的模型
    class func transformOrderToSend(_ order: OrderListModel) -> ZCOrderGoodsModel {
        let sendModel = ZCOrderGoodsModel()
        sendModel.orderStatus = Int32(order.orderMainInfoDTO.sysOrderStatus.imValue)
        if let createTime = order.orderMainInfoDTO.createTime, !createTime.isEmpty {
            let dateFormatter = DateFormatter()
            dateFormatter.dateFormat = "yyyy-MM-dd HH:mm"
            dateFormatter.locale = Locale.init(identifier: "zh_Hans_CN")
            dateFormatter.calendar = Calendar.init(identifier: .iso8601)
            //去掉秒
            var times = createTime.split(separator: ":")
            times.removeLast()
            let date = dateFormatter.date(from: times.joined(separator: ":"))
            sendModel.createTime = ((date?.timeIntervalSince1970 ?? 0) * 1000).int.string
        }
        sendModel.orderCode = order.orderMainInfoDTO.orderCode
        sendModel.totalFee = (order.orderMainInfoDTO.tradeAmount * 100).int.string
        var goodsArray = [[String: Any]]()
        var totalCount = 0
        for goods in order.orderListInfoV2DTO {
            let parameters: [String: Any] = ["name": goods.appShowName, "pictureUrl": goods.skuImageUrl ?? ""]
            goodsArray.append(parameters)
            totalCount += goods.amount
        }
        sendModel.goodsCount = "\(totalCount)"
        sendModel.goods = goodsArray
        sendModel.orderUrl = "orderCode=\(order.orderMainInfoDTO.orderCode)&isAfterSale=0&orderType=0"
        return sendModel
    }
    
    /// 转换发送线下订单
    /// - Parameter order: 订单
    /// - Returns: 智齿所需要的模型
    class func transformOfflineOrderToSend(_ order: MyOrderOfflineModel) -> ZCOrderGoodsModel {
        let sendModel = ZCOrderGoodsModel()
        sendModel.orderStatus = Int32(order.orderStatus.convertOrderStatus.imValue)
        if !order.createTime.isEmpty {
            let dateFormatter = DateFormatter()
            dateFormatter.dateFormat = "yyyy-MM-dd HH:mm"
            dateFormatter.locale = Locale.init(identifier: "zh_Hans_CN")
            dateFormatter.calendar = Calendar.init(identifier: .iso8601)
            //去掉秒
            var times = order.createTime.split(separator: ":")
            times.removeLast()
            let date = dateFormatter.date(from: times.joined(separator: ":"))
            sendModel.createTime = ((date?.timeIntervalSince1970 ?? 0) * 1000).int.string
        }
        sendModel.orderCode = order.orderCode
        sendModel.totalFee = (order.tradeAmount * 100).int.string
        var goodsArray = [[String: Any]]()
        for goods in order.goodsList {
            var pictureUrl = goods.imgUrl
            if goods.firstCategory == .VC || goods.firstCategory == .CP{//卡券 券
                pictureUrl = goods.firstCategory.rawValue
            } else if goods.firstCategory == .CF {//轻餐
                if goods.imgUrl.isEmpty {
                    pictureUrl = goods.firstCategory.rawValue
                } else {
                    pictureUrl = goods.imgUrl
                }
            }
            if let discountTag = goods.discountTag {
                pictureUrl = discountTag.rawValue
            }
            let parameters: [String: Any] = ["name": goods.name, "pictureUrl": pictureUrl]
            goodsArray.append(parameters)
        }
        sendModel.goodsCount = "\(order.productTotalNum)"
        sendModel.goods = goodsArray
        sendModel.orderUrl = "orderCode=\(order.orderCode)&isAfterSale=0&orderType=1"
        return sendModel
    }
    
    /// 转换发送线上订单详情
    /// - Parameter order: 订单
    /// - Returns: 智齿所需要的模型
    class func transformOrderDetailToSend(_ order: MyOrderModel) -> ZCOrderGoodsModel {
        let sendModel = ZCOrderGoodsModel()
        sendModel.orderStatus = Int32(order.orderMainInfoDTO.orderStatus.imValue)
        let dateFormatter = DateFormatter()
        dateFormatter.locale = Locale.init(identifier: "zh_Hans_CN")
        dateFormatter.calendar = Calendar.init(identifier: .iso8601)
        dateFormatter.dateFormat = "yyyy-MM-dd HH:mm"
        //去掉秒
        var times = order.orderMainInfoDTO.createTime.split(separator: ":")
        if times.count > 0 {
            times.removeLast()
        }
        
        let date = dateFormatter.date(from: times.joined(separator: ":"))
        sendModel.createTime = ((date?.timeIntervalSince1970 ?? 0) * 1000).int.string
        let goodsList = order.orderDetailV2DTOList
        sendModel.orderCode = order.orderMainInfoDTO.orderCode ?? ""
        sendModel.totalFee = (order.orderMainInfoDTO.tradeAmount * 100).int.string
        var goodsArray = [[String: Any]]()
        var totalCount = 0
        for goods in goodsList {
            let parameters: [String: Any] = ["name": goods.appShowName, "pictureUrl": goods.skuImageUrl ?? ""]
            goodsArray.append(parameters)
            totalCount += goods.amount
        }
        sendModel.goodsCount = "\(totalCount)"
        sendModel.goods = goodsArray
        sendModel.orderUrl = "orderCode=\(order.orderMainInfoDTO.orderCode ?? "")&isAfterSale=0&orderType=0"
        return sendModel
    }
    
    /// 转换发送线上订单详情
    /// - Parameter order: 订单
    /// - Returns: 智齿所需要的模型
    class func transformOffineOrderDetailToSend(_ order: OfflineOrderModel) -> ZCOrderGoodsModel {
        let sendModel = ZCOrderGoodsModel()
        sendModel.orderStatus = Int32(order.orderStatus.convertOrderStatus.imValue)
        let dateFormatter = DateFormatter()
        dateFormatter.locale = Locale.init(identifier: "zh_Hans_CN")
        dateFormatter.calendar = Calendar.init(identifier: .iso8601)
        dateFormatter.dateFormat = "yyyy-MM-dd HH:mm"
        //去掉秒
        var times = order.createTime.split(separator: ":")
        if times.count > 0 {
            times.removeLast()
        }
        
        let date = dateFormatter.date(from: times.joined(separator: ":"))
        sendModel.createTime = ((date?.timeIntervalSince1970 ?? 0) * 1000).int.string
        sendModel.orderCode = order.orderCode
        sendModel.totalFee = (order.tradeAmount * 100).int.string
        var goodsArray = [[String: Any]]()
        var totalCount = 0
        for goods in order.goodsList {
            let parameters: [String: Any] = ["name": goods.name, "pictureUrl": goods.imgUrl]
            goodsArray.append(parameters)
            totalCount += goods.num
        }
        sendModel.goodsCount = "\(totalCount)"
        sendModel.goods = goodsArray
        sendModel.orderUrl = "orderCode=\(order.orderCode)&isAfterSale=0&orderType=1"
        return sendModel
    }
    
    /// 转换发送购物车数据
    /// - Parameter order: 购物车数据
    /// - Returns: 智齿所需要的模型
    class func transformCartItemToSend(_ cartItem: CartItemModel) -> ZCProductInfo {
        let sendModel = ZCProductInfo()
        sendModel.thumbUrl = cartItem.imgUrl
        //        sendModel.thumbUrl = cartItem.imgUrl.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed)
        sendModel.title = cartItem.appShowName
        if cartItem.spuType == 1 || cartItem.spuType == 4{
            sendModel.desc = "\(cartItem.authorDisplayText) \(cartItem.pressDisplayText)"
            sendModel.label = String(format: " ¥%.2f", cartItem.price)
        } else {
            sendModel.desc = " "
            sendModel.label = "¥ \(cartItem.price.priceString)"
        }
        sendModel.link = "spuCode=\(cartItem.spuCode)&spuType=\(cartItem.spuType)"
        return sendModel
    }
    
    /// 转换发送商品
    /// - Parameter order: 商品
    /// - Returns: 智齿所需要的模型
    class func transformGoodsToSend(_ goods: GoodsResultModel) -> ZCProductInfo {
        let sendModel = ZCProductInfo()
        sendModel.thumbUrl = goods.appImgUrl
        sendModel.title = goods.appShowName
        if goods.spuType == 1 || goods.spuType == 4{
            sendModel.desc = "\(goods.authorDisplayText) \(goods.pressName ?? "")"
            sendModel.label = String(format: "¥ %.2f", goods.salePrice)
        } else {
            sendModel.desc = " "
            if goods.minSalePrice < goods.maxSalePrice {
                sendModel.label = String(format: "¥ %.2f-%.2f", goods.minSalePrice, goods.maxSalePrice)
            } else {
                sendModel.label = String(format: "¥ %.2f", goods.minSalePrice)
            }
        }
        sendModel.link = "spuCode=\(goods.spuCode)&spuType=\(goods.spuType)"
        return sendModel
    }
    
    /// 转换发文创商品
    /// - Parameter order: 商品
    /// - Returns: 智齿所需要的模型
    class func transformLifeDetailToSend(_ lifeModel: LifeModel) -> ZCProductInfo {
        let sendModel = ZCProductInfo()
        sendModel.thumbUrl = lifeModel.appImgUrl
        sendModel.title = lifeModel.appShowName
        if lifeModel.spuType == 1 || lifeModel.spuType == 4{
            // 图书
            sendModel.desc = "\(lifeModel.authorDisplayText) \(lifeModel.pressDisplayText)"
            sendModel.label = String(format: "¥ %.2f", lifeModel.salePrice)
        } else {
            // 文创
            sendModel.desc = " "
            if lifeModel.minSalePrice < lifeModel.maxSalePrice {
                sendModel.label = String(format: "¥ %.2f-%.2f", lifeModel.minSalePrice, lifeModel.maxSalePrice)
            } else {
                sendModel.label = String(format: "¥ %.2f", lifeModel.minSalePrice)
            }
        }
        sendModel.link = "spuCode=\(lifeModel.spuCode)&spuType=\(lifeModel.spuType)"
        return sendModel
    }
    
    /// 转换发送线上订单售后
    /// - Parameter order: 订单
    /// - Returns: 智齿所需要的模型
    class func transformAfterSalesToSend(_ order: QAfterSalesDetailModel) -> ZCOrderGoodsModel {
        let sendModel = ZCOrderGoodsModel()
        let dateFormatter = DateFormatter()
        dateFormatter.dateFormat = "yyyy-MM-dd HH:mm"
        dateFormatter.locale = Locale.init(identifier: "zh_Hans_CN")
        dateFormatter.calendar = Calendar.init(identifier: .iso8601)
        
        //去掉秒
        var times = (order.createTime ?? "").split(separator: ":")
        times.removeLast()
        let date = dateFormatter.date(from: times.joined(separator: ":"))
        
        sendModel.createTime = ((date?.timeIntervalSince1970 ?? 0) * 1000).int.string
        sendModel.orderCode = order.afterSaleOrderCode ?? ""
        sendModel.orderUrl = "orderCode=\(order.afterSaleOrderCode ?? "")&isAfterSale=1&orderType=0"
        if order.orderStatus == .sucess {
            let refund = order.actualTotalRefundAmount?.double() ?? 0
            sendModel.totalFee = (refund * 100).int.string
        } else {
            let product = order.applyProductRefundAmount?.double() ?? 0
            let freight = order.applyFreightRefundAmount?.double() ?? 0
            sendModel.totalFee = ((product + freight) * 100).int.string
        }
        var totalCount = 0
        var goodsArray = [[String: Any]]()
        for goods in order.detailList {
            let parameters: [String: Any] = ["name": goods.appShowName, "pictureUrl": goods.skuImageUrl ?? ""]
            goodsArray.append(parameters)
            totalCount += goods.amount
        }
        sendModel.goods = goodsArray
        sendModel.goodsCount = "\(totalCount)"
        return sendModel
    }
    
    /// 转换发送线下订单售后
    /// - Parameter order: 订单
    /// - Returns: 智齿所需要的模型
    class func transformOfflineAfterSalesToSend(_ order: OfflineAfterModel) -> ZCOrderGoodsModel {
        let sendModel = ZCOrderGoodsModel()
        let dateFormatter = DateFormatter()
        dateFormatter.dateFormat = "yyyy-MM-dd HH:mm"
        dateFormatter.locale = Locale.init(identifier: "zh_Hans_CN")
        dateFormatter.calendar = Calendar.init(identifier: .iso8601)
        
        //去掉秒
        var times = (order.createTime).split(separator: ":")
        times.removeLast()
        let date = dateFormatter.date(from: times.joined(separator: ":"))
        
        sendModel.createTime = ((date?.timeIntervalSince1970 ?? 0) * 1000).int.string
        sendModel.orderCode = order.afterSaleOrderCode
        sendModel.orderUrl = "orderCode=\(order.afterSaleOrderCode)&isAfterSale=1&orderType=1"
        let refund = order.actualProductRefundAmount
        sendModel.totalFee = (refund * 100).int.string
        var totalCount = 0
        var goodsArray = [[String: Any]]()
        if order.isCard {
            for goods in order.askCardList {
                let parameters: [String: Any] = ["name": goods.askCardTypeName, "pictureUrl": GoodsType.VC]
                goodsArray.append(parameters)
                totalCount += goods.num
            }
        } else {
            for goods in order.goodsList {
                var pictureUrl = goods.imgUrl
                if goods.firstCategory == .VC || goods.firstCategory == .CP {//卡券 券
                    pictureUrl = goods.firstCategory.rawValue
                } else if goods.firstCategory == .CF {//轻餐
                    if goods.imgUrl.isEmpty {
                        pictureUrl = goods.firstCategory.rawValue
                    } else {
                        pictureUrl = goods.imgUrl
                    }
                }
                if let discountTag = goods.discountTag {
                    pictureUrl = discountTag.rawValue
                }
                let parameters: [String: Any] = ["name": goods.name, "pictureUrl": pictureUrl]
                goodsArray.append(parameters)
                totalCount += goods.num
            }
        }
        
        sendModel.goods = goodsArray
        sendModel.goodsCount = "\(totalCount)"
        return sendModel
    }
    
}

extension SobotKit: ZCChatControllerDelegate {}
