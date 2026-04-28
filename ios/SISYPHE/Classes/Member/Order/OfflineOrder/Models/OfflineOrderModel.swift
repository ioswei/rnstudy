//
//  OfflineOrderModel.swift
//  SISYPHE
//
//  Created by Link on 2023/2/24.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import UIKit

enum OrderStatus: String, HandyJSONEnum {
    /// 无效
    case NONE
    /// 待付款（无按钮）
    case WAIT_PAY
    /// 待发货（查看物流）
    case WAIT_DELIVER
    /// 部分发货（无按钮）
    case PART_OF_DELIVER
    /// 待收货（确认收货，查看物流）
    case WAIT_RECEIVING
    /// 交易完成（删除订单，查看物流）
    case TRADE_SUCCEED
    /// 交易取消（删除订单）
    case TRADE_CANCELED
    /// 支付退款中（无按钮）
    case REFUNDING
    /// 礼品卡退款（原型暂无描述）
    case GIFT_CARD_REFUNDING
    /// 待付尾款
    case WAIT_PAY_BALANCE
    /// 转换为普通订单的订单状态
    var convertOrderStatus:QOrderReposeState {
        switch self {
        case .WAIT_PAY:
            return .unpay
        case .WAIT_DELIVER:
            return .unsend
        case .PART_OF_DELIVER:
            return .partSend
        case .WAIT_RECEIVING:
            return .unrecive
        case .TRADE_SUCCEED:
            return .success
        case .TRADE_CANCELED:
            return .cancel
        case .REFUNDING:
            return .refund
        case .GIFT_CARD_REFUNDING:
            return .normal
        case .WAIT_PAY_BALANCE:
            return .unpay
        case .NONE:
            return .normal
        }
    }
}

/// BK,CF,BA,VC,CP,MM,VS
enum GoodsType:String, HandyJSONEnum {
    /// 出版物
    case BK
    /// 轻餐饮
    case CF
    /// 文创
    case BA
    /// 储值卡
    case VC
    /// 券
    case CP
    /// 会员
    case MM
    /// 增值服务
    case VS
    
    case NONE
}

enum GiftDiscountTag:String, HandyJSONEnum {
    ///赠品
    case GIFT
    /// 换购
    case EXCHANGE_PURCHASE
    /// 发券激励
    case EXCITATION_COUPON
    /// 赠品激励
    case EXCITATION_GIFT
    /// 会员激励
    case EXCITATION_USER
}

enum ShowStyleType:Int, HandyJSONEnum {
    /// 书
    case book = 1
    /// 文创
    case life = 2
    case other = 0
}

class OfflineOrderModel: HandyJSON {
    required init() {}
    /// 订单内附加商品信息列表
    var additionalList: [OfflineGoodsModel] = [OfflineGoodsModel]()
    /// 订单内储值卡信息列表
    var askCardList: [OfflineCardModel] = [OfflineCardModel]()
    /// 订单内赠品信息列表
    var giftList: [OfflineGoodsModel] = [OfflineGoodsModel]()
    /// 订单内商品列表
    var goodsList: [OfflineGoodsModel] = [OfflineGoodsModel]()
    /// APP发票状态,可用值:NOT_INVOICE,APPLY_INVOICE,PROCESSING_INVOICE,PROCESSED_INVOICE,NO_OPEN_INVOICE,CANCEL_INVOICE
    var appInvoiceStatus: AppInvoiceStatus = .not
    /// 取餐码（仅咖啡订单-待制作状态下展示）
    var coffeeFetchNumber = ""
    /// 下单时间
    var createTime = ""
    /// 一级类目列表
    var firstCategoryList: [String] = [String]()
    /// 是否产生售后
    var hasAfterOrder = false
    /// 积分展示文案
    var integralShowMark = ""
    /// 订单编号
    var orderCode = ""
    /// 订单编号弹窗展示文案
    var orderCodeShowMark = ""
    ///订单状态,可用值:WAIT_PAY,WAIT_DELIVER,PART_OF_DELIVER,WAIT_RECEIVING,TRADE_SUCCEED,TRADE_CANCELED,REFUNDING,GIFT_CARD_REFUNDING  待付尾款WAIT_PAY_BALANCE
    var orderStatus: OrderStatus = .NONE
    /// 订单状态已完成时展示文案
    var orderStatusFinishedShowMark = ""
    /// 订单状态标识
    var orderStatusMark = ""
    /// 订单支付信息列表
    var payInfoList: [OfflinePayInfoModel] = [OfflinePayInfoModel]()
    /// 预计获得积分
    var predictIntegral:Double = 0
    /// 订单优惠金额
    var preferentialAmount: Double = 0
    /// 订单优惠券优惠总金额
    var preferentialCouponAmount: Double = 0
    /// 订单优惠明细列表
    var preferentialDetailList:[OfflinePreferentialModel] = [OfflinePreferentialModel]()
    /// 订单抹零金额
    var smallChangeAmount: Double = 0
    /// 找零金额
    var changeAmount: Double = 0
    /// 站点编码
    var stationCode = ""
    /// 站点名称
    var stationName = ""
    /// 订单应付金额
    var tradeAmount: Double = 0
    /// 订单实付金额
    var realAmount: Double = 0
    /// 订单总价
    var tradeAmountSum: Double = 0
    /// 支付合计：
    var payAmountSum: Double = 0
    /// 支付时间
    var payTime = ""
    /// 是否是储值卡
    var isCard = false
    var isDeletedClient = 0 //客户端逻辑删除标识0:未删除;1:已删除 ,
    
    /// PRE_SALE_SELF_PICKUP  代表预售自提
    var orderType = MyOrderOfflineOrderType.NONE
    
    /// 门店信息
    var storeModel:StoreInfoModel = StoreInfoModel()
    /// 提货码
    var selfPickupFetchNumber: String = ""
    /// 订金应付金额
    var depositAmount: Double = 0
    /// 订金实付金额
    var depositRealAmount: Double = 0
    /// 提货开始时间
    var pickupStartTime = ""
    /// 提货结束时间
    var pickupEndTime = ""
    /// 尾款支付提示文案
    var tailPaymentPayShowMark = ""
    /// 尾款应付金额
    var tailAmount: Double = 0
    /// 尾款实付金额
    var tailRealAmount: Double = 0
    /// 商品原价
    var originalPriceTotal: Double = 0
    /// 订单取消原因
    var orderCancelReason = ""
    /// 订单完成时间
    var finishTime = ""
    /// 提货码提示信息
    var selfPickupFetchNumberShowMark = ""
    
    //---------本地字段----------
    var canceling = false //订单是否在取消当中
    var orderFlowType: StoreOrderFlowType = .orderCreate
    
    var payRemainingTime = 0 //待付款倒计时 ,毫秒
    var sysPayRemainingTime = 0 //待付款倒计时 ,秒
    func didFinishMapping() {
        isCard = !askCardList.isEmpty
        sysPayRemainingTime = payRemainingTime/1000
        
        var flowType: StoreOrderFlowType
        if orderType == .PRE_SALE_SELF_PICKUP {
            if orderStatus == .WAIT_PAY {
                flowType = .orderCreate
            } else if orderStatus == .WAIT_PAY_BALANCE {
                flowType = .waitPay
            } else if orderStatus == .TRADE_SUCCEED {
                flowType = .completed
            } else if orderStatus == .TRADE_CANCELED {
                flowType = .cancel
            } else if orderStatus == .WAIT_DELIVER {
                flowType = .waitDelivery
            } else if orderStatus == .REFUNDING {
                flowType = .refund
            } else {
                flowType = .waitDelivery
            }
        } else {
            flowType = .offline
        }
        orderFlowType = flowType
    }
}

/// 电子小票模型
class ElectronicTicketModel: HandyJSON {
    /// 标题
    var title = ""
    /// 最后右边展示的内容
    var content = ""
    /// 单卡充值金额 / 支付金额
    var amount = ""
    /// 购买数量
    var num = ""
    /// 优惠
    var discout = ""
    required init() {}
}

class OfflineCardModel: HandyJSON {
    required init() {}
    /// 单卡充值金额 / 支付金额
    var amount: Double = 0
    /// 支付卡号（礼品卡）
    var cardCode = ""
    /// 购买数量
    var num: Int = 0
    /// 储值卡名称
    var askCardTypeName = ""
    
    func coverToGoodsItem() -> OfflineGoodsModel {
        let model = OfflineGoodsModel()
        model.placHolderImage = UIImage.init(named: "placeholder_vc") ?? UIImage.init()
        model.name = askCardTypeName
        model.originalPrice = amount
        model.num = num
        model.cardNum = cardCode
        model.firstCategory = .VC
        return model
    }
}

class OfflinePayInfoModel: HandyJSON {
    required init() {}
    /// 支付金额
    var amount: Double = 0
    /// 支付卡号（礼品卡）
    var cardCode = ""
    ///  支付方式名称
    var name = ""
}

class OfflineGoodsModel: HandyJSON {
    required init() {}
    /// 售后订单状态,可用值:WAIT_REFUND_AUDIT,WAIT_SALE_RETURN_AUDIT,WAIT_SALE_RETURN_SEND_BACK,WAIT_SALE_RETURN_CONFIRM,REFUNDING,AFTER_SALE_SUCCESS,AFTER_SALE_FAILED,AFTER_SALE_CANCEL,WITHDRAW_ING,CANCEL_ING,AFTER_SALE_WITHDRAW,WAIT_WAREHOUSE_RECEIVE_GOODS,GIFT_CARD_REFUNDING,PART_WAREHOUSE_RECEIVE_GOODS,WAIT_SALE_EXCHANGE_AUDIT,WAIT_SALE_EXCHANGE_SEND_BACK,WAIT_WAREHOUSE_DELIVER_GOODS,PART_OF_DELIVER,WAIT_RECEIVING
    var afterOrderStatus = "" // AFTER_SALE_SUCCESS
    /// 一级类目,可用值:BK,CF,BA,VC,CP,MM,VS
    var firstCategory:GoodsType = .NONE
    var imgUrl = ""
    /// 商品名称
    var name = ""
    /// 购买数量
    var num: Int = 0
    /// 定价
    var originalPrice: Double = 0
    /// 出版社名称（出版物）
    var publisherName = ""
    /// 商品规格（文创）
    var specsName = ""
    /// 商品优惠金额
    var preferentialAmount: Double = 0
    /// 应收价格
    var tradeAmount: Double = 0
    var spuCode = ""
    var skuCode = ""
    var skuType: Int = 1
    /// 内容领域编码 出版物 A1 是少儿馆图书
    var territoryCode = ""
    
    /// 储值卡卡号
    var cardNum = ""
    
    /// 是否售后成功
    var afterOrderSuccess = false
    
    var openSearch = 0
    
    var placHolderImage:UIImage = R.image.store_goods_pld() ?? UIImage.init()
    
    var discountTag: GiftDiscountTag?
    
    /// 展示类型
    var showStyleType: ShowStyleType = ShowStyleType.book
    
    func didFinishMapping() {
        if afterOrderStatus == "AFTER_SALE_SUCCESS" {
            afterOrderSuccess = true
        }

        func setPlacHolderImage(type: ShowStyleType) -> UIImage {
            var placHolderImage: UIImage = UIImage()
            if self.firstCategory == .VC { // 卡券
                self.showStyleType = .other
                placHolderImage = R.image.placeholder_vc() ?? UIImage()
            } else if self.firstCategory == .CF { // 轻餐
                self.showStyleType = .other
                placHolderImage = R.image.placeholder_cf() ?? UIImage()
            } else if self.firstCategory == .CP { // 券
                self.showStyleType = .other
                placHolderImage = R.image.placeholder_cp() ?? UIImage()
            } else {
                if type == .book {
                    placHolderImage = R.image.store_goods_pld() ?? UIImage()
                } else {
                    placHolderImage = R.image.store_goods_life_pld() ?? UIImage()
                }
            }
            return placHolderImage
        }

        placHolderImage = setPlacHolderImage(type: showStyleType)

        if let discountTag = discountTag {
            if discountTag == .EXCITATION_GIFT {
                placHolderImage = R.image.placeholder_gift() ?? UIImage()
            } else if discountTag == .EXCITATION_COUPON {
                placHolderImage = R.image.placeholder_cp() ?? UIImage.init()
            } else if discountTag == .EXCITATION_USER {
                placHolderImage = R.image.placeholder_user() ?? UIImage.init()
            }
        }
        
        if showStyleType == .book {
            skuType = 1
        } else if showStyleType == .life {
            skuType = 3
        }
        
    }
    
    /// 作者名称（出版物）
    var authorAdapter: [AuthorModel]?  //作者 ,
    /// 作者名称
    var authorDisplayText: String {
        if let authorArray = self.authorAdapter {
            return AuthorModel.joinedAuthorName(at: authorArray)
        }
        return ""
    }
}

class OfflinePreferentialModel: HandyJSON {
    required init() {}
    /// 优惠金额
    var amount: Double = 0
    /// 优惠名称
    var name = ""
    /// 商品特殊优惠  PRODUCT_PECULIAR_DISCOUNT
    var discountType: String = ""
    
    var isSpecial = false
    func convertToOrderDiscountInfo() -> OrderDiscountInfo {
        let item = OrderDiscountInfo()
        item.discountDesc = name
        item.discountAmount = amount
        return item
    }
    
    func didFinishMapping() {
        if discountType == "PRODUCT_PECULIAR_DISCOUNT" {
            isSpecial = true
        }
    }
}
