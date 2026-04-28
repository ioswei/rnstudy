//
//  QModel.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/13.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

//import protocol HandyJSON.HandyJSONEnum
//import protocol HandyJSON.HandyJSON
import HandyJSON
import Moya
import UIKit
import class SiSYPHEBase.SModel

///通用排序枚举
enum SortEntity: String, HandyJSONEnum {
    ///根据 "出版/上架时间" 排序
    case PUBLISH_TIME
    ///根据 "销量" 排序
    case SOLD_VOLUME
    ///根据 "30天日均销量排序" 排序
    case SALE_AMOUNT_30_D
    ///根据 "售罄" 排序
    case SOLD_OUT
    ///根据 "陈列价值" 排序
    case DISPLAY_VALUE
    ///根据 "价格" 排序
    case PRICE
    /// 最新
    case LAST_RELEASE_TIME
    /// 热度
    case HEAT
}

enum QResp: String, HandyJSONEnum {
    ///服务器错误
    case none = "0"
    ///成功
    case success = "000"
    case successOld = "200"
    ///警告
    case warn = "117"
    ///老版本token无效码
    case forbiden = "401"
    ///新版本token无效码
    case forbidenNewCode = "200001"
    ///服务器错误
    case fail = "500"
    ///未绑定手机号
    case noneMobile = "501"
    ///未设置密码
    case nonePass = "502"
    ///刷新主接口
    case refresh = "200010"
    ///无网络
    case netLost = "-1009"
    ///个人中心主页权限
    case personPageAuth = "200019"
    ///用户关系错误
    case userRelationError = "200020"
    
    /// 身份验证失败
    case addError = "200100"
    /// 证件格式错误
    case notMatchNumber = "200101"
    /// 不存在
    case nonexistent = "200003"
    /// 权限不足
    case permissionDenied = "200005"
    ///当前营销活动V3失效
    case currentActivityExpired = "60004"
    ///当前营销活动V2失效
    case toCartActivityExpired = "200026"
    ///活动信息不存在（删除）
    case culturalLost = "200012"
    ///活动已经结束
    case culturalOver = "400101"
    ///报名信息已核销
    case culturalVerify = "400102"
    ///活动已经下架
    case culturalCancelRelease = "400103"
    ///商品管控状态
    case skuCommodityControls = "200029"
    case preSalesBuyLimit = "200104"
    case preSalesBuyStock = "200103"
    ///预售活动已结束
    case preSalesSalesEnd = "200102"
    ///预售订阅失败
    case preSalesSubscribeFailure = "200105"
    ///预售活动未开始
    case preSalesUnStart = "200106"
    /// 卡被锁定
    case cardLock = "600001"
    /// 兑换码校验错误5次
    case exchangeCodeError = "70003"
    /// 加购服务器繁忙
    case addCartBusy = "10007"
    /// 动态已经被屏蔽
    case shieldUGC = "100019"
    /// 动态已经被删除
    case deleteUGC = "100018"
    /// ugc发布书籍失效下架
    case ugcBookLose = "100016"
    ///  v1.10.0 营销换购 数量超限
    case replaceSweepOutCount = "200033"
    ///  营销商品不可用
    case replaceSweepInvalid = "200034"
    ///  v1.10.0 营销换购 数量超库存
    case replaceSweepOutBankCount = "200036"
    ///  换购活动已失效
    case replaceSweepActivityInvalid = "200035"
    ///  取消
    case cancle = "cancleRequest"
    ///  版本更新
    case versionUpdate = "111591"
    ///  已经领取过该福利
    case calendarAready = "100030"
    ///  福利已经被领完了
    case benefitDrawal = "100031"
    ///  商品已失效
    case goodsInvalid = "300001"
}

class QModel: SModel {
    required init() {}

    var codeRaw: String?  // 原始字符串

    var code: QResp {
        get {
            return QResp(rawValue: codeRaw ?? "") ?? .none
        }
        set {
            codeRaw = newValue.rawValue
        }
    }

    override func mapping(mapper: HelpingMapper) {
        // 指定 codeRaw 映射 JSON 的 "code"
        mapper <<< self.codeRaw <-- "code"
    }
}
