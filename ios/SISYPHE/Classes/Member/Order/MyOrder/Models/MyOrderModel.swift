//
//  MyOrderModel.swift
//  SISYPHE
//
//  Created by AWL on 2020/7/14.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import Foundation
import SwifterSwift
///订单详情
class MyOrderModel: HandyJSON {
    //----------------------------服务器返回数据------------------------------------------
    var orderLogisticsV2DTOS = [OrderLogisticsModel]() // 物流明细及追踪信息 ,
    var orderConsigneeInfoV2DTO: OrderConsigneeInfoModel?  //订单收货信息 ,
    var orderMainInfoDTO = OrderInfoModel()  //订单详细记录 ,
    var orderPayInfoV2DTO: OrderPayInfo = OrderPayInfo() //支付信息
    var orderDiscountInfoDTO = [OrderDiscountInfo]()//优惠信息
    var orderFreightInfoDTO = [OrderDiscountInfo]()//运费优惠信息
    
    var orderCouponInfoDTO = [OrderDiscountInfo]() //订单券活动优惠信息
    var orderDetailV2DTOList = [MyOrderGoodsModel]() // 订单商品明细
    var orderExtInfoDTO = OrderExtInfo()
//    var appOrderCreateInfoDTOS = [LogisticsPackageTraceDTO]() //App下单信息
//    var orderShipmentInfoV2DTOS = [OrderShipmentInfoV2DTO]() //订单发货信息
    var appOrderDeliveryDetailsDTOS = [AppOrderDeliveryDetailsDTO]() //App订单发货详情信息
    var invoiceCompatibleHandleResultDTO = InvoiceCompatibleHandleResultModel() //历史发票兼容处理DTO 1.4.8及以后启用
    var orderInvoiceDetailV2DTO: InvoiceModel = InvoiceModel() //发票信息 1.4.8及以后启用
    var comboDiscountInfos = [ComboDiscountInfosDTO]() // 商品组合优惠信息
    //----------------------------本地重组数据------------------------------------------
    // 优先显示运输中的包裹
    var currentDetailsRunningWaterDTOS: DeliveryDetailsRunningWaterDTO?

    func didFinishMapping() {
        //批量申请售后的商品
        self.orderMainInfoDTO.batchAfterAalesGoods = self.orderDetailV2DTOList.filter({($0.skuActivityType == .NORMAL_GOODS || $0.skuActivityType == .REDEMPTION_GOODS) && $0.deliverAvailableAfterSaleAmount > 0})
        //月饼赠送商品
        if orderExtInfoDTO.greetings.count > 0 {
            orderExtInfoDTO.spuCode = orderDetailV2DTOList.first?.spuCode
        }
        currentDetailsRunningWaterDTOS = nil //清空数据
        orderMainInfoDTO.payMethodName = orderPayInfoV2DTO.payMethodName
        orderDiscountInfoDTO = orderDiscountInfoDTO.filter { infoModel in //过滤运费特殊金额,免邮
            if infoModel.discountType == 4 || infoModel.discountType == 6 || infoModel.discountType == 3 || infoModel.discountAmount == 0.0 {
                return false
            }
            return true
        }

//        var tempPeSalesActivityId = ""//预售标记
        var giftGoodsFlag = true //第一个赠品标记

        for (_, goodsModel) in orderDetailV2DTOList.enumerated() {
//            // 主商品才显示预计发货时间
//            if (goodsModel.skuActivityType == .NORMAL_GOODS || goodsModel.skuActivityType == .REDEMPTION_GOODS) && !goodsModel.replaceGood {
//                // 重复的预售不打标,不重复的预售都需要打标
//                if goodsModel.preSalesActivityId.count > 0 { //预售
//                    goodsModel.isDisplayPreDeliveryTime = true
//                    if tempPeSalesActivityId.count == 0 {
//                        goodsModel.isDisplayPreDeliveryTime = true
//                    } else{
//                        if tempPeSalesActivityId != goodsModel.preSalesActivityId {
//                            goodsModel.isDisplayPreDeliveryTime = true
//                        } else {
//                            goodsModel.isDisplayPreDeliveryTime = true
//                            //并且把上一个置false
//                            orderDetailV2DTOList[index - 1].isDisplayPreDeliveryTime = false
//                        }
//                    }
//                    tempPeSalesActivityId = goodsModel.preSalesActivityId
//                } else {
//                    tempPeSalesActivityId = ""
//                }
//            }

            //满赠标识
            if giftGoodsFlag == true && (goodsModel.skuActivityType == .GIFT_GOODS || goodsModel.skuActivityType == .EXCITATION_GIFT){
                giftGoodsFlag = false
                goodsModel.isFirstSort = true
            }
        }

        // 测试数据
//        appOrderDeliveryDetailsDTOS.append(contentsOf: appOrderDeliveryDetailsDTOS)

        let isHandlyShipment = orderMainInfoDTO.orderStatus == .unsend || orderMainInfoDTO.orderStatus == .partSend || orderMainInfoDTO.orderStatus == .unrecive || orderMainInfoDTO.orderStatus == .success

        // 处理物流相关
        if isHandlyShipment == true {

            for appOrderDeliveryDetails in appOrderDeliveryDetailsDTOS {

                appOrderDeliveryDetails.handleTrackingDetails = appOrderDeliveryDetails.detailsRunningWaterDTOS.reduce(into: appOrderDeliveryDetails.handleTrackingDetails) { result, trackModel in

                    let type = trackModel.deliveryType
                    let unsend = (type == .CREATE_ORDER || type == .TASK_CREATE_SUCCESS || type == .INVALID_ING || type == .INVALID_SUCCESS_USER || type == .INVALID_SUCCESS_SYSTEM || type == .INVALID_FAIL)

                    if unsend == true {
                        if let deliveryTypeDesc = result.last?.deliveryTypeDesc, deliveryTypeDesc.isEmpty {
                            result.last?.deliveryTypeDesc = trackModel.deliveryTypeDesc
                        }
                        result.last?.trackArray.append(trackModel)
                    } else {
                        for (index, handleModel) in result.enumerated() {
                            if handleModel.deliveryTypeDesc.isEmpty {
                                handleModel.deliveryTypeDesc = trackModel.deliveryTypeDesc
                            }
                            if handleModel.status == type {
                                result[index].trackArray.append(trackModel)
                                break
                            }
                        }
                    }

                }

                if let firstWaterModel = appOrderDeliveryDetails.detailsRunningWaterDTOS.first,firstWaterModel.deliveryType == .TRANSPORTING  {
                    if currentDetailsRunningWaterDTOS == nil {
                        currentDetailsRunningWaterDTOS = firstWaterModel
                    }
                }


                if let orderConsigneeInfoV2DTO = orderConsigneeInfoV2DTO {
                    // 物流地址和订单号
                    appOrderDeliveryDetails.address = "\(orderConsigneeInfoV2DTO.provinceName)\(orderConsigneeInfoV2DTO.cityName)\(orderConsigneeInfoV2DTO.districtName) \(orderConsigneeInfoV2DTO.addressDetail)"
                }
               
                appOrderDeliveryDetails.orderCode = orderMainInfoDTO.orderCode ?? ""

                // 物流头部信息
                for logisticsModel in orderLogisticsV2DTOS where logisticsModel.distributionCode == appOrderDeliveryDetails.distributionCode {

                    let localLogisticsModel = OrderLocalLogisticsModel()
                    localLogisticsModel.logisticsTrackingStatus = logisticsModel.logisticsTrackingStatus
                    localLogisticsModel.logisticsCompanyName = logisticsModel.logisticsCompanyName
                    localLogisticsModel.packageInfoNo = logisticsModel.packageInfoNo
                    localLogisticsModel.logisticsCompanyPhone = logisticsModel.logisticsCompanyPhone
                    localLogisticsModel.expectArriveTime = logisticsModel.expectArriveTime
                    localLogisticsModel.isChange = appOrderDeliveryDetails.isChange
                    localLogisticsModel.deliveryMode = logisticsModel.deliveryMode
                    localLogisticsModel.logisticsTrackingStatusDesc = logisticsModel.logisticsTrackingStatusDesc
                    localLogisticsModel.deliveryModeDesc = logisticsModel.deliveryModeDesc
                    localLogisticsModel.deliveryTypeDesc = logisticsModel.deliveryTypeDesc
                    appOrderDeliveryDetails.localLogisticsModel = localLogisticsModel
                    break
                }

                appOrderDeliveryDetails.handleTrackingDetails = appOrderDeliveryDetails.handleTrackingDetails.filter { modelTuple in
                    return modelTuple.trackArray.count > 0
                }

                //取出图书信息
                if appOrderDeliveryDetails.orderLogisticsDetailDTOS.count >= 1 {
                    for orderNumberModel in appOrderDeliveryDetails.orderLogisticsDetailDTOS {
                        for orderModel in orderDetailV2DTOList where orderModel.mergedIds.contains(orderNumberModel.businessDetailId) {
                            appOrderDeliveryDetails.goodsInfoDTOList.append(orderModel)
                            break
                        }
                    }
                }
            }
        }

    }

    required init() {}
}

class OrderExtInfo: HandyJSON {
    
    var greetings = "" // 祝福语
    var isPresent = 0 //是否为赠送订单
    //------------本地
    var spuCode: String?// spu编号
    
    required init() {}
}

///优惠信息
class OrderDiscountInfo: HandyJSON {
    var afterDiscountOrderAmount = 0.0 // 优惠后订单金额 ,
    var discountAmount = 0.0  //优惠金额 ,
    var discountDesc: String = "" //优惠描述 ,
    var discountId: String = "" // 优惠id ,
    var discountInstanceId: String = "" // 优惠实例id（比如电子优惠券的券码） ,
    var discountType: Int = 1 // 优惠类型 1= 营销活动、2= 优惠券、3= 商品特殊优惠、4= 运费特殊金额、5=套餐、6=免邮、21=满减满折、22=每满 、23=套餐共享类、24=划线价、25=换购、26=满赠、27=券包、28=每满赠、51=折扣券、52=满减券、53=满折券、54=代金券、55=兑换券 ,
    var id: String = "" //订单优惠信息id ,
    var indexNum: Int = 1 //优惠顺序编码 ,
    var joinTimes: Int = 1 //优惠参加次数 ,
    var memo: String = "" //备注
//    var productPeculiarDiscount: Double = 0.0 //商品特殊优惠金额
//    var freightPeculiarDiscount: Double = 0.0 //运费特殊优惠金额
    required init() {}
}
///支付信息
class OrderPayInfo: HandyJSON {
    var payTradeCode: String? //支付流水号 ,
    var payMethodCode: String? //支付方式编码 支付宝：C030；微信：C031 ,
    var payTime: String? //支付时间 ,
    var payMethodName: String? //支付方式名称 ,
    var payAmount = 0.0 //支付金额 ,
    var payBusinessCode: String = "" // 支付业务单号 ,
    var payStatus: Int = 0 //支付状态 0=待支付、1=成功、2=失败、3=已取消 ,

    required init() {}
}
///1.3.5订单列表
class OrderListModel: HandyJSON {
    ///订单商品信息
    var orderListInfoV2DTO: [MyOrderGoodsModel] = [MyOrderGoodsModel]()
    ///订单主信息
    var orderMainInfoDTO: OrderListDetailModel = OrderListDetailModel()
    ///发票详情
    var invoiceV2DTO: InvoiceModel = InvoiceModel()

    required init() {}
}
/// l订单列表
class OrderListDetailModel: HandyJSON {
    var createTime: String? //创建时间 ,
    var finishTime: String? //完结时间 ,
    var isDeletedClient = 0 //客户端逻辑删除标识0:未删除;1:已删除 ,
    var isSplit = 0 //是否拆了单0:未拆单;1:已拆单 ,
    var memberCode: String? // 会员code ,
    /// 订单编号
    var orderCode = ""
    /// 发票信息
    var invoiceDTO = InvoiceModel()

    //orderStatus  非售后 ->订单状态1:待付款;2:待发货;3:已部分发货;4:待收货;5:交易成功;6:交易取消;7:退款中 ,
    //orderStatus->售后订单状态1:待退款审核;2:待退货审核;3:待退货寄回;4:待退货确认;5:退款中;6:售后成功;7:售后失败;8:售后取消; 12待仓库收货状态
    var orderStatus: Int = 0//真实取值 为 sysOrderStatus 或 sysAfterOrderStatus

    var sysOrderStatus: QOrderReposeState = .unpay
    var sysAfterOrderStatus: QAfterSalesState = .unknown
    var userCanExtendReceiptTime = 0 //用户能否延长收货时间 0不能 1能

    var presellFlag = 0 //预售标识
    var systemCancelDuration = 0 //系统自动取消间隔时间（单位：毫秒） ,
    var sysPayRemainingTime = 0 //待付款倒计时 ,秒

    var totalAmount: String = "" // 订单金额
    /// 实际支付金额
    var tradeAmount: Double = 0.00

    var applyFreightRefundAmount: Double = 0.00       //申请运费退款金额 ,
    var actualFreightRefundAmount: Double = 0.00      // 实际运费退款金额 ,
    var actualProductRefundAmount: Double = 0.00       //实际商品退款金额 ,
    var applyProductRefundAmount: Double = 0.00      //申请的商品退款金额 ,
    var actualTotalRefundAmount: Double = 0.00        //实际总退款金额（含运费） ,

    var isAuditAfterFailure: Bool = false // true//是否是寄回商品售后失败

    var sourceOrderCode: String?                 // 原订单编号
    var afterSaleOrderCode: String = ""              //售后单编号 ,
    var afterSaleType = QAfterSalesType.refund                   //售后类型1:退款;2:退货 ,3 换货
    var memberCardNo: String? //会员卡号 ,
    var detailList = [MyOrderGoodsModel]()//订单和订单售后公用商品模型
    var showAfterDetailList = [MyOrderGoodsModel]()//订单售后列表公用商品模型
    var cancelReason = "" // 售后取消原因(售后取消有值)
    var failReason = "" //售后失败原因(售后失败有值)
    var orderType: OrderTypeEnum = .ONLINE_RETAIL // 订单类型
    /// 订单状态描述
    var orderStatusMark = ""
    /// 订单状态文案
    var orderStatusShowMark = ""
//
//    var showStatusString = ""
//
//    /// 用于本地显示状态使用
//    var showStatusDesSting = ""
    required init() {}

    func didFinishMapping() {
        sysOrderStatus = QOrderReposeState(rawValue: orderStatus) ?? .unpay
        sysAfterOrderStatus = QAfterSalesState(rawValue: orderStatus) ?? .unknown
        sysPayRemainingTime = abs(systemCancelDuration)/1000

        //原始值重组
        let showDetailList =  self.detailList.filter({$0.gifts == 0})
        let showGiftsDetailList =  self.detailList.filter({$0.gifts == 1})
        var newDetailList = [MyOrderGoodsModel]()//订单售后显示商品模型
        newDetailList.append(contentsOf: showDetailList)
        newDetailList.last?.isLastCell = false
        newDetailList.append(contentsOf: showGiftsDetailList)
        self.detailList = newDetailList

        var newFirstDetailList = [MyOrderGoodsModel]()//订单售后显示商品模型 第一次重组
        let orderNoModel = MyOrderGoodsModel()
        orderNoModel.isShowSegmentList = 1

        let orderStatusModel = MyOrderGoodsModel()
        orderStatusModel.isShowSegmentList = 2

        //订单编号
        newFirstDetailList.append(orderNoModel)
        //主商品
        newFirstDetailList.append(contentsOf: showDetailList)
        if showGiftsDetailList.count > 0 {
            let goodsGiftTitleModel = MyOrderGoodsModel()
            goodsGiftTitleModel.gifts = 1
            goodsGiftTitleModel.isShowSegmentTitle = 1
            
            newFirstDetailList.append(goodsGiftTitleModel)
            newFirstDetailList.append(contentsOf: showGiftsDetailList)
        }
        
        //订单总价
        let orderTotalPriceModel = MyOrderGoodsModel()
        orderTotalPriceModel.isShowSegmentList = 2
        newFirstDetailList.append(orderTotalPriceModel)
        
        //订单状态
        newFirstDetailList.append(orderStatusModel)
        self.showAfterDetailList = newFirstDetailList
        
//        handleShowStatus()
    }

//    private func handleShowStatus() {
//
//        switch self.sysAfterOrderStatus {
//        case .pendingReviewRefund:
//            showStatusDesSting = "您的售后申请已提交，请耐心等待客服审核处理。很抱歉给您带来不便。如有疑问请咨询客服。谢谢。"
//
//        case .pendingReviewReturn:
//            showStatusDesSting = "您的售后申请已提交，请耐心等待客服审核处理。很抱歉给您带来不便，如有疑问请咨询客服。谢谢。"
//
//        case .courierReturn:
//            showStatusDesSting = "您的售后申请已通过，请将退货商品按照客服提供的收货地址寄出。如有疑问请咨询客服。谢谢。"
//
//        case .confirmReturn, .unreciveWarehouse:
//            showStatusDesSting = "请耐心等待客服确认寄回的商品。如有疑问请咨询客服。谢谢。"
//
//        case .refunding:
//            showStatusDesSting = "您的售后申请已全部审核完毕，系统正在为您进行退款，请耐心等待。如有疑问请咨询客服。谢谢。"
//
//        case .sucess:
//            showStatusDesSting = afterSaleType == .replace ? "您的换货售后已完成。如有疑问请咨询客服。谢谢。" : "已完成退款，实际到账时间可能存在延迟，以支付宝或微信实际到账为准。"
//
//        case .failed:
//            showStatusDesSting = "拒绝原因：" + "\"\(self.failReason)\""
//
//        case .cancel:
//            showStatusDesSting = "取消原因：" + "\"\(self.cancelReason)\""
//        case .replaceCheck: // 15
//            showStatusDesSting = "您的售后申请已提交，请耐心等待客服审核处理。很抱歉给您带来不便。如有疑问请咨询客服。谢谢。"
//            break
//        case .replaceSend: // 16
//            showStatusDesSting = "您的售后申请已通过，请将换货商品按照客服提供的收货地址寄出。如有疑问请咨询客服。谢谢。"
//            break
//        case .unsend: // 17
//            showStatusDesSting = "请耐心等待，我们正在为您加速备货。如有疑问请咨询客服。谢谢。"
//            break
//
//        case .partSend: // 18
//            showStatusDesSting = "部分换货商品已经为您寄出，剩余商品正在准备中。如有疑问请咨询客服。谢谢。"
//            break
//        case .unrecive: // 19
//            showStatusDesSting = "换货商品已经为您寄出。如有疑问请咨询客服。谢谢。"
//            break
//
//        case .unknown:
//            break
//        }
//    }
    
    let afterVModel: QSaleAfterVModel =  QSaleAfterVModel()
}

///订单商品明细
class MyOrderGoodsModel: HandyJSON {
    var afterSaleAmount: Int = 0 //售后数量 ,
    var availableAfterSaleAmount: Int = 0 //可售后数量 ,
    var deliverAvailableAfterSaleAmount: Int = 0 //已发货-可以售后的数量
    var notDeliverAvailableAfterSaleAmount: Int = 0 //未发货-可以售后的数量
    /// 订单商品数量
    var amount = 0
//    var authorList = [AuthorModel]()// 作者信息
//    var author: String?// 作者 ,
    var authorAdapter: [AuthorModel]?  //作者 ,
    var category: String?//类目 ,
    var categoryCode: String?// 类目 ,
    var deliverAmount: Int = 0//发货数量 ,
    var unDeliverAmount: Int = 0// 未发货数量
    var dynamicUnDeliverAmount: Int = 0// 未发货动态计算数量
    var discountAmount: String?//优惠金额 ,
    var isPresell = 0// 是否预售 , 1是预售 0非预售
    var isSupportRefund: Int = 1// 是否支持退款 ,
    var isSupportReturn: Int = 1// 是否支持退货 ,
    var isbn: String?// sku条码 ,
    var memo: String?// 备注 ,
    var orderDetailId: String? //订单明细ID
    var orderId: String?//订单id ,
    var originalPrice: Double = 0.0// 原价 ,
    var peculiarDiscountAmount: String?// 特殊优惠金额 ,
    var price: Double = 0.0// 售价 ,
    var publisher: String?//出版社 ,
    var skuAttribute: String = ""//sku关键属性 ,
    var spuCode: String?// spu编号 ,
    var skuCode: String?// sku编号 ,
    var skuImageUrl: String?// sku图片url ,
//    var skuName: String?//sku名称 ,
    var appShowName: String = ""
    var skuType: Int = 1  //sku类型 1图书 3文创 ,
    var afterState: Int = 0// 售后状态 0无售后 1售后中 2已退款 ",
    var afterSaleOrderCode: String = "" //售后订单号
    var gifts: Int = 0// 是否为赠品 1=是、0=否 ,
    /// 商品是否选中
    var isSelected = false
    var isBatchSalesSelected = false
    var deliveryStatus: Int = 0 // 发货状态1=已发货 满足条件（ 发货数量>0）2=未发货 满足条件（ 发货数量=0 并且 售后状态=无售后）3=取消中 满足条件（ 发货数量=0 并且 售后状态=售后中）4=取消成功 满足条件 （发货数量=0 并且 售后状态=售后成功->已退款）
    var businessDetailId: String = "" //业务明细id 订单明细id或者售后单明细id
    var skuActivityType: SkuActivityType = .NORMAL_GOODS
    var unSale: Int = 0 // 是否只送不卖 0否 1是
    
    var estimatedDeliveryTime = "" // 预售订单预计发货时间
    var estimatedDeliveryTimeDesc = "" // 预计发货时间描述
    var preSalesActivityId = "" // 预售活动id
    var mergedIds = [String]() // 订单行号集合
    //------------------------本地字段
    var isFirstSort = false //是否商品或满赠数组的第一个
    var isLastCell: Bool = false //前端自定义，是否是最后一个主商品
    var isShowSegmentTitle: Int = 0  //前端自定义 (售后详情，寄回商品使用，申请退款退货)，是否显示标签 0正常商品 1 标题，2赠品退货提醒 -1，寄回商品标题 3 提交售后申请后，系统自动回收优惠券
    var isShowSegmentList: Int = 0  //前端自定义，(售后列表),是否显示标签 0正常商品 1 订单编号，2订单状态
    var id: String? //"订单明细id" 有些地方字段是id，有些地方是orderDetailId ，坑啊
    var isMutiGiftExctitionDisplay = false //处理isShowSegmentTitle = 2的时候 同时含有激励和赠品
    var isDisplayPreDeliveryTime = false //是否展示预售发货时间
    var orderType:OrderTypeEnum = .ONLINE_RETAIL
    var userSelectAmount: Int = 0// 用户去申请售后选择的数量
    var isSplitDeliverCell = true //单sku拆分已发货,未发货,是否是已发货cell

    /// v1.10.0 是否是换购商品
    var replaceGood: Bool = false
    var openSearch = 0
    
    /// 消耗积分数量 积分订单使用
    var consumeIntegralAmount: Double = 0.0
    
    required init() {}

    func didFinishMapping() {
        self.isPresell = (self.preSalesActivityId.count > 0 ? 1 : 0)
        if self.orderDetailId == nil {
            self.orderDetailId = self.id
        }
        if self.replaceGood {
            //v1.10.0 营销换购 顺手买不展示 预计发货时间
            self.isDisplayPreDeliveryTime = false
        }
    }
}

enum LogisticsDeliveryMode: String, HandyJSONEnum {
    case FAST_EXPRESS = "FAST_EXPRESS" //急送
    case EXPRESS = "EXPRESS" // 快递
    case SELF_DELIVERY = "SELF_DELIVERY" // 门店配送
    
//    func showName() ->String {
//        switch self {
//        case .FAST_EXPRESS:
//            return "门店急送"
//        case .EXPRESS:
//            return "快递"
//        case .SELF_DELIVERY:
//            return "门店配送"
//        }
//    }
    
}

/// 物流明细及追踪信息
class OrderLogisticsModel: HandyJSON {
    var deliverTime: String? // 发货时间
    var logisticsCompanyName = ""  // 物流公司
    var logisticsCompanyCode = ""  // 物流公司编码 ,
    var id: String?  // 物流包裹id
    var logisticsCompanyPhone = "" //物流公司电话 ,
    var packageInfoName = "" //包裹名称
    var packageInfoNo = "" //物流运单号
    var logisticsTrackingStatus: LogisticsPackageStatusType = .DELIVERED //物流状态//
    var expectArriveTime: String? // 预计到达时间" 格式: yyyy-MM-dd HH:mm:ss
    var deliveryMode:LogisticsDeliveryMode = LogisticsDeliveryMode.FAST_EXPRESS //配送方式：FAST_EXPRESS 急送；EXPRESS 快递;SELF_DELIVERY 自配(门店配送,可用值:EXPRESS,FAST_EXPRESS,SELF_DELIVERY
//    var logisticsPackageTraceList = [LogisticsPackageTraceDTO]() //包裹物流跟踪信息,服务器字段不解析
    var packageGoodsInfoDTOList = [MyOrderGoodsModel]() //包裹商品信息
    var distributionCode = "" //配货单号 -> 可用于匹配物流信息 taskCode 出货单号
    /// 物流追踪状态描述
    var logisticsTrackingStatusDesc = ""
    /// 配送方式描述
    var deliveryModeDesc = ""
    var deliveryTypeDesc = ""
    required init() {

    }

//    func topInfo(status: LogisticsPackageStatusType) -> (String, UIColor) {
//        if status == .DELIVERED {
//            return ("已发货", UIColor.black)
//        } else if status == .TRANSPORTING {
//            return ("运输中", UIColor.black)
//        } else if status == .SIGNED {
//            return ("已签收", UIColor.black)
//        } else if status == .RETURN {
//            return ("退件中", UIColor.black)
//        } else if status == .RETURN_SIGNED {
//            return ("已退件签收", UIColor.black)
//        } else if status == .EXCEPTION {
//            return ("异常", .xE91331)
//        } else {
//            return ("", .xE91331)
//        }
//    }
}

class OrderLocalLogisticsModel: HandyJSON {

    var logisticsTrackingStatus: LogisticsPackageStatusType = .DELIVERED //物流状态//
    var logisticsCompanyName = ""  // 物流公司
    var packageInfoNo = "" //物流运单号
    var logisticsCompanyPhone = "" //物流公司电话
    var expectArriveTime: String? // 预计到达时间" 格式: yyyy-MM-dd HH:mm:ss
    var isChange = "NO" // 是否改签,可用值:YES,NO ,默认 NO
    var deliveryMode:LogisticsDeliveryMode = LogisticsDeliveryMode.FAST_EXPRESS //配送方式：FAST_EXPRESS 急送；EXPRESS 快递;SELF_DELIVERY 自配(门店配送,可用值:EXPRESS,FAST_EXPRESS,SELF_DELIVERY
    /// 物流追踪状态描述
    var logisticsTrackingStatusDesc = ""
    /// 配送方式描述
    var deliveryModeDesc = ""
    var deliveryTypeDesc = ""
    required init() {

    }

    func topInfo(status: LogisticsPackageStatusType) -> (String, UIColor) {
        if status == .DELIVERED {
            return ("已发货", UIColor.black)
        } else if status == .TRANSPORTING {
            return ("运输中", UIColor.black)
        } else if status == .SIGNED {
            return ("已签收", UIColor.black)
        } else if status == .RETURN {
            return ("退件中", UIColor.black)
        } else if status == .RETURN_SIGNED {
            return ("已退件签收", UIColor.black)
        } else if status == .EXCEPTION {
            return ("异常", .xE91331)
        } else {
            return ("", .xE91331)
        }
    }

}

//商品sku活动类型 正常商品 NORMAL_GOODS、换购商品 REDEMPTION_GOODS、满赠商品 GIFT_GOODS、 激励商品 EXCITATION_GIFT,可用值:NORMAL_GOODS,REDEMPTION_GOODS,GIFT_GOODS,EXCITATION_GIFT
enum SkuActivityType: String, HandyJSONEnum {
    /// 正常商品
    case NORMAL_GOODS
    /// 换购商品
    case REDEMPTION_GOODS
    /// 满赠商品
    case GIFT_GOODS
    /// 激励商品
    case EXCITATION_GIFT

}

enum OrderTypeEnum: String, HandyJSONEnum {
    /// 线上零售
    case ONLINE_RETAIL
    /// 线上预售
    case ONLINE_PRE_SALES
    /// 补差价
    case PAY_DIFFERENCE
    /// 线下零售
    case OFFLINE_RETAIL
    /// 预售自提
    case PRE_SALE_SELF_PICKUP
}

//包裹状态 DELIVERED=已发货、TRANSPORTING=运输中、SIGNED=已签收、RETURN=退件中、RETURN_SIGNED=退件签收、EXCEPTION=异常
enum LogisticsPackageStatusType: String, HandyJSONEnum {
    //--------------本地状态
    /// 未发货
    case UNSEND
    //--------------服务器状态
    //--------------未发货状态
    /// 订单创建成功
    case CREATE_ORDER
    /// 任务创建成功
    case TASK_CREATE_SUCCESS
    /// 作废中
    case INVALID_ING
    /// 用户发起作废-作废成功
    case INVALID_SUCCESS_USER
    /// 系统发起作废-作废成功
    case INVALID_SUCCESS_SYSTEM
    /// 作废失败
    case INVALID_FAIL
    //--------------已发货状态
    /// 已出库
    case STORED
    /// 已发货
    case DELIVERED
    /// 运输中
    case TRANSPORTING
    /// 已签收
    case SIGNED
    /// 退件中
    case RETURN
    /// 退件签收
    case RETURN_SIGNED
    /// 异常
    case EXCEPTION

}

/// 交货流水
class DeliveryDetailsRunningWaterDTO: HandyJSON {
    var time: String = "" //创建时间
    var content: String = "" // 内容描述
    //交付流程类型CREATE_ORDER=订单创建成功、TASK_CREATE_SUCCESS=任务创建成功、STORED=已出库、INVALID_ING=作废中、INVALID_SUCCESS=作废成功、INVALID_FAIL=作废失败、DELIVERED=已发货、TRANSPORTING=运输中、SIGNED=已签收、RETURN=退件中、RETURN_SIGNED=退件签收、EXCEPTION=异常
    var deliveryType: LogisticsPackageStatusType = .UNSEND
    var deliveryTypeDesc = ""
    // 本地数据
    var isLogisticsInfo = false //是否有物流信息
    func didFinishMapping() {
        if deliveryType == .STORED { //已出库合并到已发货
            deliveryType = .DELIVERED
        }
        if deliveryType == .DELIVERED || deliveryType == .TRANSPORTING || deliveryType == .SIGNED || deliveryType == .RETURN || deliveryType == .RETURN_SIGNED || deliveryType == .EXCEPTION {
            isLogisticsInfo = true
        } else {
            isLogisticsInfo = false
        }
    }
    required init() {}
}

/// 包裹内商品详情
class OrderLogisticsDetailDTO: HandyJSON {
    var businessDetailId: String = "" //业务明细id 订单明细id或者售后单明细id
    var deliverAmount = 0 // 发货数量
    required init() {

    }
}

/// App订单发货详情信息
class AppOrderDeliveryDetailsDTO: HandyJSON {
    var detailsRunningWaterDTOS = [DeliveryDetailsRunningWaterDTO]() //交货流水
    var distributionCode = "" // 配货单号
    var orderLogisticsDetailDTOS = [OrderLogisticsDetailDTO]() //包裹内商品详情
    var packageInfoNo = "" // 物流运单号
    var isChange = "NO" // 是否改签,可用值:YES,NO ,默认 NO
    var deliveryTypeDesc = ""
    //===============本地数据===========根据shipmentDetails取出图书放入goodsInfoDTOList
    var goodsInfoDTOList = [MyOrderGoodsModel]() //包裹商品信息
    var handleTrackingDetails = [HandleNewTrackingModel(.EXCEPTION, []), HandleNewTrackingModel(.RETURN_SIGNED, []), HandleNewTrackingModel(.RETURN, []), HandleNewTrackingModel(.SIGNED, []), HandleNewTrackingModel(.TRANSPORTING, []), HandleNewTrackingModel(.DELIVERED, []), HandleNewTrackingModel(.UNSEND, [])]
    var isLogisticsInfo = false //是否有物流信息
    var localLogisticsModel: OrderLocalLogisticsModel? //物流信息相关
    var address = ""//收货地址
    var orderCode = ""//订单编号
    var type = MyOrderType.order//区别是否售后

    func didFinishMapping() {
        if let waterModel = detailsRunningWaterDTOS.first {
            let type = waterModel.deliveryType
            if type == .DELIVERED || type == .TRANSPORTING || type == .SIGNED || type == .RETURN || type == .RETURN_SIGNED || type == .EXCEPTION {
                isLogisticsInfo = true
            } else {
                isLogisticsInfo = false
            }
        }
    }

    required init() {}
}

///订单收货信息
class OrderConsigneeInfoModel: HandyJSON {
    var addressDetail: String = "" //收货地址详细信息 ,
    var cityCode: String? //市编码
    var cityName: String = "" //市名称
    var consignee: String? //收货人名称 ,
    var consigneePhone: String? //收货人联系电话 ,
    var consigneePhoneAreaCode: String? //区号 ,
    var districtCode: String? //区编码 ,
    var districtName: String = "" //区名称 ,
    var provinceCode: String? //省编码 ,
    var provinceName: String = "" //省名称

    required init() {

    }
}
///订单详细记录
class OrderInfoModel: HandyJSON {
    var businessType: String? //业务类型B001:书店零售;B002:咖啡零售;B003:会员业务;4:阅读卡业务;5:线上业务;6:批销业务;7:辅助收银业务;8:APP; ,
    var cancelPayTradeCode: String? //取消订单支付流水号 ,
    var cancelReason: String? //取消原因 ,
    var cancelType = 0 //订单取消类型1:用户自主取消;2:管理人员取消;3:系统自动取消 ,
    var channel = 0 //渠道1:APP ,
    var confirmOperatorType = 0 //确认收货人1：用户；2：系统 ,
    var confirmTime: String? // 确认收货时间 ,
    var consignee: String? //收货人姓名 ,
    var createTime: String = "" //创建时间 ,
    var predictIntegral: String? //预计获得积分 ,
    var actualIntegral: String? //实际获得积分 ,

    var deliverTime: String? //发货时间 ,
    var discountAmount: Double = 0.0 //优惠金额 ,
    var finishTime: String? //完结时间 ,
    var freightAmount: Double = 0.0 //运费 ,
    var freightAfterFullReduction: Double = 0.0 //满减后运费=运费-运费优惠金额
//    var actualPayFreight: Double = 0.0 //实际运费
    var freightDiscountAmount: Double = 0.0//运费优惠金额 ,
    var freightPeculiarDiscount: Double = 0.0 //运费特殊优惠金额 ,
    var invoiceAmount: Double = 0.0 //开票金额 ,
    var invoiceOffsetAmount: Double = 0.0 //红冲金额 ,
    var invoiceStatus = 0 //发票状态1:未申请;2:待开票;3:已开票;4:有红冲 ,

    var isAfterSales = 0 //是否存在售后标识0:否1:是 ,
    var isAllAfterSales = 0 //是否必须整单售后0:否;1:是 ,
    var isDeletedClient = 0 //客户端逻辑删除标识0:未删除;1:已删除 ,
    var isSplit = 0 //是否拆了单0:未拆单;1:已拆单 ,
    var isSupportSystemCancel = 0 //是否支持系统自动取消0:否;1:是 ,
    var memberCode: String? //会员id
    var memberName: String? // 会员昵称 ,
    var memo: String? //备注 ,
    var orderCode: String? // 订单编号 ,

    var orderStatus: QOrderReposeState = .unpay //订单状态1:待付款;2:待发货;3:已部分发货;4:待收货;5:交易成功;6:交易取消;7:退款中 ,
    /// 订单状态展示文案 字段
    var orderStatusShowMark = ""
    /// 订单状态描述
    var orderStatusMark = ""

    var hideAfterSale = 0 //已完成售后按钮状态 0 显示 1 隐藏
//    var payMethodCode: String? //支付方式编码 支付宝：C030；微信：C031 ,
    var payMethodName: String? //支付方式名称 ,

    var payTime: String? //支付时间 ,
    var payTradeCode: String? //支付流水号 ,
    var phone: String? //用户手机号 ,
    var presellFlag = 0 //预售标识

    var productPeculiarDiscount: Double = 0.0 //商品特殊优惠金额 ,

    var refundAmount: Double = 0.0 //已退金额
    var stationCode: String? //站点编号
    var stationName: String? //站点名称 ,
    var systemCancelDuration = 0 //系统自动取消间隔时间（单位：毫秒） ,
    var systemPlanAutoConfirmTime: String? //系统自动确认收货时间 ,
    var totalAmount: Double = 0.0 //订单金额 ,
    var tradeAmount: Double = 0.0 //应收金额 ,
    var afterSaleRefundAmount: Double = 0.0 //售后成功退款金额

    var tradeFreightAmount: Double = 0.0 //应收运费 ,
    var updateTime: String? //更新时间 ,
    var userCanExtendReceiptTime = 0 //用户能否延长收货时间 0不能 1能

    var receiptRemainingTime = 0 //自动收货倒计时 ,毫秒
    var payRemainingTime = 0 //待付款倒计时 ,毫秒

    var sysReceiptRemainingTime = 0 //自动收货倒计时 ,秒
    var sysPayRemainingTime = 0 //待付款倒计时 ,秒
    
    var isAfterSaleTimeLimit: Bool = false // 是否超过售后期限
    
    var orderType:OrderTypeEnum = .ONLINE_RETAIL
    
    /// 零售（RETAIL）
    var tradeModel = ""

    //---------自提订单----------
    
    /// 预售类型 预售类型定金加尾款（DEPOSIT）
    var preSaleType = ""
    
    /// 订金应付
    var depositTotalAmount: Double = 0.0
    
    /// 尾款应付
    var balanceTotalAmount: Double = 0.0
    
    //---------本地字段----------
    var canceling = false //订单是否在取消当中
    var isBatchAfterAales: Bool = false //是否支持批处理售后
    
    var batchAfterAalesGoods = [MyOrderGoodsModel]() {
        didSet {
            if !self.isAfterSaleTimeLimit {
                self.isBatchAfterAales = self.batchAfterAalesGoods.count > 1
            }
        }
    }
    
    /// 积分订单使用
    /// 消耗积分数量 积分订单使用
    var consumeIntegralAmount: Double = 0.0
    /// 积分到期时间
    var expireTime = ""
    /// 是否展示退款退积分信息
    var showRefundInfo = false
    var isOpen = false
    
    func didFinishMapping() {
        // 测试数据
//        orderStatus = QOrderReposeState.unsend
//        canceling = false
        sysPayRemainingTime = abs(payRemainingTime) / 1000
        sysReceiptRemainingTime = abs(receiptRemainingTime) / 1000
    }

    required init() {}
}

/// 发票信息
class InvoiceModel: HandyJSON {

    var invoiceStatus: OrderInvoiceStatus = .normal //订单中心发票状态
    var appInvoiceStatusEnum: AppInvoiceStatus = .not //App发票状态1:未申请;2:已申请开票;3:开票中;4:已开票 5 不可开票 6 已取消
    var orderCode: String? //订单编号 ,
    var code: String?  /// 发票编码

    var buyerName: String = "" //抬头名称 ,
    var buyerRecipientMail: String = "" //发票收票邮箱

    var buyerTaxpayerId: String = ""// 购买方税号
    var buyerProperty = QInvoiceType.none //购买方性质;0-企业，1-个人
    
    /// 换开发票
    var appInvoiceTypeCode = QInvoiceCodeType.nomal

    var buyerBank = "" // 购买方银行
    var buyerAccount = "" // 购买方账号
    var buyerAddress = "" // 购买方地址
    var buyerTel = "" // 购买方电话
    var invoiceTypeCode = "" //新增发票类型的code
    /// 发票类型
    var invoiceType: InvoiceTypeModel? {
        didSet{
            invoiceTypeCode = invoiceType?.code ?? ""
        }
    }
    
    /// 发票类型列表
    var appInvoiceTypeList: [InvoiceNewTypeModel] = [InvoiceNewTypeModel]()
    /// 存储发票类型
    var appInvoiceType: InvoiceNewTypeModel = InvoiceNewTypeModel()
    
    required init() {}
}

class InvoiceTypeModel: HandyJSON {
    var code = ""
    var desc = ""
    required init() {}
}

/// 2.2.0版本，新增发票类型模型
class InvoiceNewTypeModel: HandyJSON {
    var code: QInvoiceCodeType = .nomal
    var name = ""
    required init() {}
}

class InvoiceCompatibleHandleResultModel: HandyJSON {
    var isMakeInvoice = false //true=老订单已开票、false=老订单未开票
    var isOldOrder = false //true=老订单、false=新订单
    
    required init() {}
}

class OrderCancelApplyDTO: HandyJSON {
    var createTime = "" //创建时间
    var orderCancelStatus = 2 //订单取消状态 1=取消中、2=取消成功、3=取消失败
    var orderCode = "" // 订单Code
    required init() {}
}

/// 商品组合优惠信息
class ComboDiscountInfosDTO: HandyJSON {
    var comboCode = ""
    var comboName = ""
    var totalDiscountAmount = 0.0
    func convertOrderDiscountInfoModel() -> OrderDiscountInfo {
        let discountInfo = OrderDiscountInfo()
        discountInfo.discountDesc = self.comboName
        discountInfo.afterDiscountOrderAmount = self.totalDiscountAmount
        discountInfo.discountAmount = self.totalDiscountAmount
        return discountInfo
    }
    required init() {}
}

class HandleNewTrackingModel: NSObject {
    var status: LogisticsPackageStatusType = .UNSEND
    var trackArray: [DeliveryDetailsRunningWaterDTO] = []
    var deliveryTypeDesc = ""
    convenience init(_ status: LogisticsPackageStatusType = .UNSEND, _ trackArray: [DeliveryDetailsRunningWaterDTO] = []) {
        self.init()
        self.status = status
        self.trackArray = trackArray
    }
}



///包裹物流跟踪信息
//class LogisticsPackageTraceDTO: HandyJSON {
//    //包裹物流跟踪信息
//    var createTime: String = "" //创建时间
//    var logisticsPackageStatusEnum: LogisticsPackageStatusType = .DELIVERED //物流状态
//    var traceContent: String = "" //内容
//    var traceDateTime: String = "" //日期、时间
//    var updateTime: String = "" //更新时间
//
//    //OrderShipmentFlowDTO(出货详细信息流)
//    var deliveryTaskStatus = "" //出货任务状态
//    var deliveryTaskStatusInfo = "" //出货任务状态信息
//    var shipmentInfoId = "" //出货信息ID
//
//    //AppOrderCreateInfoDTO(App下单信息)
//    var createOrderMessage = "" //订单消息
//    var orderCode = "" //订单编号
//    var orderId = "" //订单ID
//
//    required init() {
//
//    }
//}

/////订单发货信息
//class OrderShipmentInfoV2DTO: HandyJSON {
//    var calloutStationCode = "" //调出站点编码
//    var calloutStationName = "" //调出站点名称
//    var distributionCode = "" //配货单号 -> 可用于匹配物流信息 taskCode 出货单号
//    var id = "" //出货主表ID
//    var orderId = "" //订单ID
//    var shipmentDetails = [String]() //出货商品明细
//    var orderShipmentFlows = [LogisticsPackageTraceDTO]()
//    //本地根据shipmentDetails取出图书放入goodsInfoDTOList
//    var goodsInfoDTOList = [MyOrderGoodsModel]() //包裹商品信息
//    var handleTrackingDetails = [HandleTrackingModel(.EXCEPTION, []), HandleTrackingModel(.RETURN_SIGNED, []), HandleTrackingModel(.RETURN, []), HandleTrackingModel(.SIGNED, []), HandleTrackingModel(.TRANSPORTING, []), HandleTrackingModel(.DELIVERED, []), HandleTrackingModel(.UNSEND, [])]
//    var isLogisticsInfo = false //是否有物流信息
//    var localLogisticsModel: OrderLocalLogisticsModel? //物流信息相关
//    var address = ""//收货地址
//    var orderCode = ""//订单编号
//
//    func didFinishMapping() {
//
//    }
//
//    required init() {}
//}
//
//class HandleTrackingModel: NSObject {
//    var status: LogisticsPackageStatusType = .UNSEND
//    var trackArray: [LogisticsPackageTraceDTO] = []
//    convenience init(_ status: LogisticsPackageStatusType = .UNSEND, _ trackArray: [LogisticsPackageTraceDTO] = []) {
//        self.init()
//        self.status = status
//        self.trackArray = trackArray
//    }
//}
