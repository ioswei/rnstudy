//
//  NewThemeModel.swift
//  SISYPHE
//
//  Created by 张传海 on 2023/5/5.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import protocol HandyJSON.HandyJSON
import class SiSYPHEBase.BaseListResponseModel

import UIKit


/// 主题等级
public enum ThemeLevelType: Int {
    case first = 1
    case second = 2
    case three = 3
    case four = 4
    case five = 5
    case none = 0
}

/// 子类 在当前view内 所在方向
enum ThemeOrientationType: Int {
    case top
    case bottom
    case left
    case right
    case leftTop
    case rightTop
    case leftBottom
    case rightBottom
}

class NewThemeModel: HandyJSON {
    
    /// 商品数量
    var amount: Int = 0
    /// 商品封面图片
    var appImgUrl = [String]()
    /// 类目编码
    var categoryCode: String = ""
    /// 类目名称
    var categoryName: String = ""
    /// 子类目
    var children = [NewThemeModel]()
    /// 编码路径
    var codePath: String = ""
    /// 类目层级 - 赵鹏反馈 不准确 无法使用，目前只用于判断是否创建第一级六大类
    ///  现改为手动赋值-判断当前层级
    var level: ThemeLevelType = .none
    /// 类目描述
    var memo: String = ""
    /// 父类目编码
    var parentCategoryCode: String = ""
    /// 序号
    var sort: Int = 0
    /// 1-小,2-中,3-大,可用值:1,2,3
    var topicType: Int = 1
    
    /// 次级背景颜色数组
    var itemColors = [UIColor]()
    
    /// 中心圆点背景色
    var centerBackgrounColor: UIColor?
    
    /// 是否最后一级
    var isLast: Bool = false
    
    var isFirst: Bool = false
    
    required init() { }
    
    func didFinishMapping() {
        isLast = children.count < 1
        let firsts = ["TC00000900","TC00000208","TC00000312","TC00000115","TC00000188","TC00000369"]
        isFirst = firsts.contains(categoryCode)
        if isFirst {
            //如果为第一级 六大类
            level = .first
        }
        
        var bigs = [NewThemeModel]()
        var mids = [NewThemeModel]()
        var smalls = [NewThemeModel]()
        children.forEach({
            if $0.topicType == 3 {
                bigs.append($0)
            } else if $0.topicType == 2 {
                mids.append($0)
            } else {
                smalls.append($0)
            }
        })
        var newChildren = [NewThemeModel]()
        for i in 0..<children.count {
            if smalls.count > i {
                newChildren.append(smalls[i])
            }
            if mids.count > i {
                newChildren.append(mids[i])
            }
            if bigs.count > i {
                newChildren.append(bigs[i])
            }
            if newChildren.count == children.count {
                children = newChildren
                return
            }
        }
    }
    
    //获取层级4级以后的 次级圆点背景色
   class func getFourLevelRoundBackgroudColor(color: UIColor) -> UIColor {
        switch color {
        case .black://探索与思考
            return UIColor(0x474747)
        case UIColor(0x68728E):
            return UIColor(0x8189A0)
        case UIColor(0x595959):
            return UIColor(0x757575)
            
        case UIColor(0xDEBF03)://生活与休闲
            return UIColor(0xE7CF42)
        case UIColor(0x6B5105):
            return UIColor(0xB88D29)
        case UIColor(0xCD8C0A):
            return UIColor(0xDCAB47)
        case UIColor(0x2F931F):
            return UIColor(0x5EAB52)
        case UIColor(0x0C683A):
            return UIColor(0x438A66)
            
        case UIColor(0xCC9A5A)://文学与想象
            return UIColor(0xDEB177)
        case UIColor(0x673F00):
            return UIColor(0xBA8736)
        case UIColor(0x90441E):
            return UIColor(0xC38B6F)
            
        case UIColor(0x1A5B7A)://职业与发展
            return UIColor(0x6291A7)
        case UIColor(0x314853):
            return UIColor(0x347492)
        case UIColor(0x0077B1):
            return UIColor(0x429DC9)
            
        case UIColor(0x9B2619)://恋爱与家庭
            return UIColor(0xD17A70)
        case UIColor(0xD2835E):
            return UIColor(0xD7A086)
        case UIColor(0xD88E86):
            return UIColor(0xC49A95)
        default:
            return UIColor(0x769F54)
        }
    }
    
}

class NewThemeLocationModel: HandyJSON {
    
    /// 坐标位置
    var location: String = "0.0" {
        didSet{
            let css: [String] = location.components(separatedBy: ".")
            fromX = css.first?.int ?? 0
            fromY = css.last?.int ?? 0
        }
    }
    /// X轴坐标
    var fromX: Int = 0
    /// Y轴坐标
    var fromY: Int = 0
    
    //MARK: - 父级
    /// X轴坐标
    var superX: Int = 0
    /// Y轴坐标
    var superY: Int = 0
    
    /// 次级展开位 view - 实体
    weak var childItemView: NewThemeContentView?
    
    /// 在父类中的次级位 view - 实体
    var superItemView: NewThemeContentItemView?
    
    //MARK: - 次级 一屏内 周边小圆圈相关
    /// 次级展开时 连接次级中心圈 的线
    var lineLayer: CAShapeLayer?
    
    //次子级数据模型 圆圈内 title 数量 显示用
    var themeModel = NewThemeModel()
    /// 是否展开
    var isShowMore = false
    //动画 位置相关
    /// 大小 size
    var size: CGSize = CGSize(width: 96, height: 96)
    /// 位置
    var center: CGPoint = CGPoint(x: 0, y: 0)
    /// 动画起始点
    var fromCenter: CGPoint?
    /// 动画终点
    var toCenter: CGPoint?
    /// 角度-未加偏移
    var angle: Double = 0.0 {
        didSet{
            /**
             if angle >= 45 && angle < 135 {
                 //上
                 self.orientationType = .top;
             } else if angle >= 135 && angle < 225 {
                 //左
                 self.orientationType = .left;
             } else if angle >= 225 && angle < 315 {
                 //下
                 self.orientationType = .bottom;
             } else {
                 //右
                 self.orientationType = .right;
             }
             **/
        }
    }
    
    /// 真实角度 - 加上偏移
    var realAngle: Double = 0.0 {
        didSet{
            let relativeAngle = realAngle.truncatingRemainder(dividingBy: 360.0)
            if relativeAngle >= 22.5 && relativeAngle < 67.5 {
                //右上
                self.orientationType = .rightTop;
            } else if relativeAngle >= 67.5 && relativeAngle < 112.5 {
                //上
                self.orientationType = .top;
            } else if relativeAngle >= 112.5 && relativeAngle < 157.5 {
                //左上
                self.orientationType = .leftTop;
            } else if relativeAngle >= 157.5 && relativeAngle < 202.5 {
                //左
                self.orientationType = .left;
            } else if relativeAngle >= 202.5 && relativeAngle < 247.5 {
                //左下
                self.orientationType = .leftBottom;
            } else if relativeAngle >= 247.5 && relativeAngle < 292.5 {
                //下
                self.orientationType = .bottom;
            } else if relativeAngle >= 292.5 && relativeAngle < 337.5 {
                //右下
                self.orientationType = .rightBottom;
            } else {
                //右
                self.orientationType = .right;
            }
        }
    }
    
    /// 当前按钮所在方位
    var orientationType: ThemeOrientationType = .left;
    
    required init() {

    }
    
    //MARK: - 1级 描述 画布背景
    class func queryCategaryBackColor(code: String) -> UIColor {
        switch code {
        case "TC00000900":
            return UIColor(0xEEF7ED)
        case "TC00000208":
            return UIColor(0xFFF7D7)
        case "TC00000312":
            return UIColor(0xE1EFF6)
        case "TC00000115":
            return UIColor(0xF3E7D7)
        case "TC00000188":
            return UIColor(0xF1E6E6)
        case "TC00000369":
            return UIColor(0xE9E9E9)
        default:
            return UIColor(0xFBF8F0)
        }
    }
    
}


class BookThemeSucessModel: HandyJSON {
    
    var firstSub: Bool = false
    var message: String = ""
    
    required init() {

    }
}


class NewTopicPageModel: HandyJSON {
    //原分页数据
    var pageData: BaseListResponseModel = BaseListResponseModel()
    //更新数据
    var newUpdateData = [ThemeDetailModel]()
    required init() {

    }
}
