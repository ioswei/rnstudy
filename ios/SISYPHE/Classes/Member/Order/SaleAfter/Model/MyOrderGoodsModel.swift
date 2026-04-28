//
//  QAfterGoodsModel.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/7/10.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import UIKit
/// 售后节点
enum OrderAfterNodesType: String, HandyJSONEnum {
    ///提交申请
    case AFTER_SALE_APPLY
    ///客服审核
    case CUSTOMER_SERVICE_AUDIT
    ///寄回商品
    case GOODS_SENT_BACK
    ///确认寄回
    case CONFIRM_RETURN_GOODS
    ///售后成功
    case AFTER_SALE_SUCCESS
    ///售后失败
    case AFTER_SALE_FAILED
    ///售后取消
    case AFTER_SALE_CANCEL
    ///换货寄出
    case SALE_EXCHANGE_DELIVER
}

/// 节点状态
enum OrderAfterNodesTypeState: Int, HandyJSONEnum {
    ///未开始
    case unknown = 0
    ///已完成
    case done = 1
    ///当前节点
    case current = 2
    ///异常节点
    case failed = 3
}

enum QAfterSalesType: Int, HandyJSONEnum {
    ///退款
    case refund = 1
    ///退货
    case returned = 2
    ///换货
    case replace = 3

    var name: String {
        switch self {
        case .refund:
            return "退款"
        case .returned:
            return "退货"
        case .replace:
            return "换货"

        }
    }
}

enum QAfterGiftProductType: String, HandyJSONEnum {
    case GIVE_AWAY          //=赠品、
    case COUPON             //=发券、 //虚拟激励
    case EACH_REACH_GIFT    //=每满赠商品、
    case REACH_GIFT         //=满赠商品 ,
}

//enum QAfterType: Int {
//    ///退货
//    case returned = 0
//    ///退款
//    case refund = 2
//    ///换货
//    case replace = 3
//
//}

class QAfterSalesDetailModel: HandyJSON {
    var applyFreightRefundAmount: String?        //申请运费退款金额 ,
    var applyProductRefundAmount: String?        //申请的商品退款金额 ,

    var actualFreightRefundAmount: String?       // 实际运费退款金额 ,
    var actualProductRefundAmount: String?       //实际商品退款金额 ,

    var actualTotalRefundAmount: String?         //实际总退款金额（含运费） ,
    var points: String?         //积分

    var sourceOrderCode: String?                 // 原订单编号
    var afterSaleOrderCode: String?              //售后单编号 ,
    var createTime: String?
    var afterSaleType = QAfterSalesType.refund                   //售后类型1:退款;2:退货,3：换货
    var orderStatus = QAfterSalesState.unknown //售后订单状态1:待退款审核;2:待退货审核;3:待退货寄回;4:待退货确认;5:退款中;6:售后成功;7:售后失败;8:售后取消; 12待仓库收货状态
    var memberCardNo: String? //会员卡号 ,
    var memberCode: String? //会员id ,
    var detailList: [MyOrderGoodsModel] = [MyOrderGoodsModel]()
    var showDetailList: [MyOrderGoodsModel] = [MyOrderGoodsModel]()
    var sendBackShowDetailList: [MyOrderGoodsModel] = [MyOrderGoodsModel]() //（前端自定义）寄回商品模型
    var receiveStationCode: String? //收货站点 ,
    var logisticsCompanyCode: String? //物流公司 ,
    var orderCreateTime: String? //下单时间 ,
    var orderConsigneeInfo: OrderConsigneeInfo?
    var evidenceImageUrls: [String]? //售后图片
    var description: String? //售后描述,
    var reason: String?  //售后原因 ,
    var reasonCode: String?  // 售后原因编码",
    var isAuditAfterFailure: Bool = false // true//是否是寄回商品售后失败
    var orderNodes: [OrderAfterStatesNodes] = [OrderAfterStatesNodes]() //售后状态节点
    var failReason: String? //售后失败原因
    var freightAmount: String? //运费 ,
    var freightAmountPayer: String? //运费承担方 ,
    var invoiceStatus: String? // 发票状态1:未申请;2:待开票;3:已开票;4:有红冲 ,

    var consignee: String? //收件人 ,
    var consigneePhone: String? //收件人 电话 ,
    var address: String? //收件人 地址 ,
    var shortAddress: String? //收件人 地址 ,

    var systemCancelDuration: Int = 0 //系统自动取消售后间隔时间（单位：毫秒）
    var receiptRemainingTime: Int = 0 //自动收货倒计时（单位：毫秒）
    var custormSystemCancelDuration: Int = 0
    var custormReceiptRemainingTime: Int = 0
    var cancelReason: String = "" //当取消状态下显示售后取消原因
    var orderType: OrderTypeEnum = .ONLINE_RETAIL
    /// 订单状态描述
    var orderStatusMark = ""
    /// 订单状态文案
    var orderStatusShowMark = ""
    required init() {}

    func didFinishMapping() {
        custormSystemCancelDuration = abs(systemCancelDuration)/1000
        custormReceiptRemainingTime = abs(receiptRemainingTime)/1000
        let mainGoodsModels = self.detailList.filter({$0.gifts == 0})
        let giftsModels = self.detailList.filter({$0.gifts == 1})

        var newDetailList = [MyOrderGoodsModel]()//订单售后显示商品模型
        //主商品标题
        let goodsTitleModel = MyOrderGoodsModel()
        goodsTitleModel.gifts = 0
        goodsTitleModel.isShowSegmentTitle = 1
        //newDetailList.append(goodsTitleModel)
        //主商品
        newDetailList.append(contentsOf: mainGoodsModels)
//        mainGoodsModels.last?.isLastCell = giftsModels.count > 0 //去除下划线

        //提示
        let goodsGiftsTipModel = MyOrderGoodsModel()
        goodsGiftsTipModel.gifts = 1
        goodsGiftsTipModel.isShowSegmentTitle = 2

        //寄回商品标题
        let goodsSendBackModel = MyOrderGoodsModel()
        goodsSendBackModel.isShowSegmentTitle = -1

        self.sendBackShowDetailList.append(goodsSendBackModel)
        self.sendBackShowDetailList.append(goodsGiftsTipModel)
        //self.sendBackShowDetailList.append(goodsTitleModel)
        self.sendBackShowDetailList.append(contentsOf: mainGoodsModels)

        if giftsModels.count > 0 {
            let goodsGiftTitleModel = MyOrderGoodsModel()
            goodsGiftTitleModel.gifts = 1
            goodsGiftTitleModel.isShowSegmentTitle = 1

            //赠品标题
            newDetailList.append(goodsGiftTitleModel)
            //赠品商品
            newDetailList.append(contentsOf: giftsModels)
            //提示
            //newDetailList.append(goodsGiftsTipModel)

            //赠品标题
            self.sendBackShowDetailList.append(goodsGiftTitleModel)
            //赠品商品
            self.sendBackShowDetailList.append(contentsOf: giftsModels)
        } else {
            //提示
            //newDetailList.append(goodsGiftsTipModel)
        }
        self.showDetailList = newDetailList
    }
}

class QAfterSalesShipmentModel: HandyJSON {
    
    var orderLogisticsV2DTOS = [OrderLogisticsModel]() // 物流明细及追踪信息 ,
    var orderConsigneeInfoV2DTO = OrderConsigneeInfoModel()  //订单收货信息 ,
    var orderDetailV2DTOList = [MyOrderGoodsModel]() // 订单商品明细
    var detailsDTOList = [AppOrderDeliveryDetailsDTO]() //交货流水
    var afterSaleOrderCode = ""//售后单编号
    
    func didFinishMapping() {

        for appOrderDeliveryDetails in detailsDTOList {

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

            // 物流地址和订单号
            appOrderDeliveryDetails.address = "\(orderConsigneeInfoV2DTO.provinceName)\(orderConsigneeInfoV2DTO.cityName)\(orderConsigneeInfoV2DTO.districtName) \(orderConsigneeInfoV2DTO.addressDetail)"
            appOrderDeliveryDetails.orderCode = afterSaleOrderCode
            appOrderDeliveryDetails.type = .afterOrder
            // 物流头部信息
            for logisticsModel in orderLogisticsV2DTOS where logisticsModel.distributionCode == appOrderDeliveryDetails.distributionCode {

                let localLogisticsModel = OrderLocalLogisticsModel()
                localLogisticsModel.logisticsTrackingStatus = logisticsModel.logisticsTrackingStatus
                localLogisticsModel.logisticsCompanyName = logisticsModel.logisticsCompanyName
                localLogisticsModel.packageInfoNo = logisticsModel.packageInfoNo
                localLogisticsModel.logisticsCompanyPhone = logisticsModel.logisticsCompanyPhone
                localLogisticsModel.expectArriveTime = logisticsModel.expectArriveTime
                localLogisticsModel.isChange = appOrderDeliveryDetails.isChange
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
                    for orderModel in orderDetailV2DTOList where orderModel.id == orderNumberModel.businessDetailId {
                        appOrderDeliveryDetails.goodsInfoDTOList.append(orderModel)
                        break
                    }
                }
            }
        }

    }

    
    required init() {}
}

extension QAfterSalesDetailModel {
    ///模板: 收件人+电话+省市区+详细地址
    func copyAdrsss() {
        if let consignee = self.consignee,
           let consigneePhone = self.consigneePhone,
           let shortAddress = self.shortAddress,
           let address = self.address {
            let text = String(format:"%@  %@  %@  %@",consignee,consigneePhone,shortAddress,address)
            let pastboard = UIPasteboard.general
            pastboard.string = text
            QToast(message: "拷贝成功")
        }
    }
}

//反计价赠品信息
class QAfterGiftsModel: HandyJSON {
    var currentReturnAmount: Int = 0  //本次回退数量 ,
    var orderDetailId: String = ""     // 商品明细id（赠品有此id，激励无此id） ,
    var orderDetailV2DTO: MyOrderGoodsModel = MyOrderGoodsModel() // 商品明细 ,
    var productTotalAmount: Int = 0  // 商品数量 ,
    var productType: QAfterGiftProductType = .GIVE_AWAY //商品类型 GIVE_AWAY=赠品、COUPON=发券、EACH_REACH_GIFT=每满赠商品、REACH_GIFT=满赠商品 ,
    var returnableAmount: Int = 0 //  可售后数量
    required init() {

    }
    /// 模型转换（提交售后申请）
    /// - Returns: MyOrderGoodsModel
    func goodsModel() -> MyOrderGoodsModel {
        self.orderDetailV2DTO.userSelectAmount = currentReturnAmount
        return self.orderDetailV2DTO
    }
}

class QAfterGiftsTotalModel: HandyJSON {
    var predictRefundAmount: Double = 0.0
    var detailList = [QAfterGiftsModel]()
    /// 编辑申请退款金额开关. true：可编辑，false：不可编辑
    var editApplyRefundAmountSwitch = false
    required init() {
        
    }
}

class OrderConsigneeInfo: HandyJSON {

    var addressDetail: String?  //收货地址详细信息 ,
    var cityCode: String?  // 市编码 ,
    var cityName: String?//市名称 ,
    var consignee: String?// 收货人名称 ,
    var consigneePhone: String?//: 收货人联系电话 ,
    var consigneePhoneAreaCode: String?// 区号 ,
    var districtCode: String?//区编码 ,
    var districtName: String?//区名称 ,
    var provinceCode: String?//省编码 ,
    var provinceName: String?//省名称

    required init() {

    }
}

class OrderAfterStatesNodes: HandyJSON {

    var node: OrderAfterNodesType = .AFTER_SALE_APPLY
    var state: OrderAfterNodesTypeState = .unknown
    var nodeStr: String = ""
    required init() {

    }
    func didFinishMapping() {
        switch node {
        case .AFTER_SALE_APPLY:
            self.nodeStr = "提交申请"
        case .CUSTOMER_SERVICE_AUDIT:
            self.nodeStr = "客服审核"
        case .GOODS_SENT_BACK:
            self.nodeStr = "寄回商品"
        case .CONFIRM_RETURN_GOODS:
            self.nodeStr = "确认寄回"
        case .AFTER_SALE_SUCCESS:
            self.nodeStr = "售后成功"
        case .AFTER_SALE_FAILED:
            self.nodeStr = "售后失败"
        case .AFTER_SALE_CANCEL:
            self.nodeStr = "售后取消"
        case .SALE_EXCHANGE_DELIVER:
            self.nodeStr = "换货寄出"
        }
    }
}
