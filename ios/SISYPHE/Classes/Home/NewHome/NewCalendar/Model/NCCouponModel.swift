//
//  NCCouponModel.swift
//  SISYPHE
//
//  Created by awl on 2023/12/1.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import Foundation

enum NCCouponFromType {
    ///阅历主页面打开宝箱
    case main
    ///龙字打开宝箱
    case drag

}

class NCCouponModel: HandyJSON {

    /// 券信息列表-奖励类型为券使用 array
    var applyCouponResponseDTOS:[ApplyCouponResponseDTOSModel] = [ApplyCouponResponseDTOSModel]()
    /// 是否还有额外福利 1-有/0-无 integer(int32)
    var hasExtraWelfare:Int = 0
    /// 积分信息-奖励类型为积分使用 IntegralPrizeRespDTO
    var integralPrizeRespDTO:IntegralPrizeRespDTOModel = IntegralPrizeRespDTOModel()
    /// 发放奖品标题 string
    var prizeTitle:String = ""
    /// 奖励图片url---有此图就使用此图作为查看展示，为空则使用对应奖品类型的默认展示 string
    var rewardImgUrl:String = ""
    /// 奖励类型 （1-积分/2-券/3-图文） integer(int32)
    var rewardType:CalendarCouponType = .none
    /// 图文信息-奖励类型为图文使用 玩法福利图文情返回结果 - C端
    var textResDto:ImageTextRecommendDTOModel = ImageTextRecommendDTOModel()
    /// 额外福利（生肖版） \n hasExtraWelfare 为 true时，需要添加这部分 玩法福利额外配置查询详情返回结果 - C端
    var welfareExtraResDto:NCCouponModel?
    
    ///图文推荐信息
    var imageTextRecommendDTO = ImageTextRecommendDTOModel()
    
    //===============本地字段
    ///当type = main,取值textResDto +龙字玩法
    ///当type = drag,imageTextRecommendDTO 无龙字玩法
    var fromType = NCCouponFromType.main {
        didSet {
            self.didFinishMapping()
        }
    }
    var imageTextModel = ImageTextRecommendDTOModel()
    

    required init() {}
    
    func didFinishMapping() {
        if self.fromType == .main {
            imageTextModel = textResDto
        } else {
            imageTextModel = imageTextRecommendDTO
        }
        
    }

}

class ApplyCouponResponseDTOSModel: HandyJSON {
    
    /// 面值 number
    var discount:String = ""
    /// 活动结束时间 string(date-time)
    var endDate:String = ""
    /// 活动开始时间 string(date-time)
    var startDate:String = ""
    /// 优惠券备注 string
    var visibleDescription:String = ""
    /// 优惠券标题 string
    var visibleName:String = ""
    
    /// 券背景图 string
    var backgroundImage:String = ""
    /// 业务用途,可用值:MARKET_BUSINESS,BULK_BUSINESS,E_COMMERCE_BUSINESS,INTEGRAL_BUSINESS,EMPLOYEE_BUSINESS string
    
    var couponType: ActivityCouponCategory = .NONE
    /// 券图片模板 CouponImgTemplateResponse
    var couponImgTemplate:CouponImgTemplateModel = CouponImgTemplateModel()
    
    //================自定义
    /// 有效期
    var validityTime: String = ""
    /// 奖励类型 （1-积分/2-券/3-图文） integer(int32)
    var rewardType:CalendarCouponType = .integral
    
    func didFinishMapping() {
        let startStr = self.startDate.replacingOccurrences(of: "-", with: ".")
        let endStr = self.endDate.replacingOccurrences(of: "-", with: ".")
        
        self.validityTime = "有效期：\(startStr)至\(endStr)"
        
    }
    
    required init() {}
    
}

class CouponImgTemplateModel: HandyJSON {

/// 模板编号 string
    var code:String = ""
/// 模板描述 string
    var description:String = ""
/// 优惠值字体颜色值 string
    var discountValueFontColor:String = ""
/// 展示名称字体颜色值 string
    var displayNameFontColor:String = ""
/// 图片地址 string
    var imgUrl:String = ""
/// 模板名称 string
    var name:String = ""
/// 有效期字体颜色值 string
    var receiveDateFontColor:String = ""

    required init() {}

}
    
class IntegralPrizeRespDTOModel: HandyJSON {

/// 发放积分数量 number
    var integral:Double = 0.00

    required init() {}

}


class ImageTextRecommendDTOModel: HandyJSON {

/// 图文推荐-缩略图片-url string
    var abbreviationsImgUrl:String = ""
/// 图文推荐-按钮文案 string
    var buttonCopy:String = ""
    var linkType: QNewLinkType = .NONE
/// 图文推荐-上传图片-url string
    var recommendImgUrl:String = ""
/// 图文推荐-跳转页面名称 string
    var skipName:String = ""
/// 图文推荐-跳转页面值（跳转值） string
    var skipValue:String = ""
/// 图文推荐-跳转子类型（1：文创，3：商品） integer(int32)
    var subSkipType:Int = 0
/// 图文推荐-跳转值子参数 如主题标签页的分类编码 string
    var subSkipValue:String = ""
    
    /// 按钮文案 string
    var buttonText:String = ""
    /// 图片地址 string
    var imgUrl:String = ""
    
    //============本地文字
    var handlyButtonText:String = ""
    var handlyImage:String = ""
    

    required init() {}
    
    func didFinishMapping() {
        handlyButtonText = buttonCopy.count > 0 ? buttonCopy : buttonText
        handlyImage = recommendImgUrl.count > 0 ? recommendImgUrl : imgUrl
    }

}

class DargIsLightModel: HandyJSON {

/// true: 已点亮，false: 未点亮 boolean
    var isLitUp:Bool = false

    required init() {}

}



