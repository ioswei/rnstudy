//
//  QTools.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/7/3.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import AVKit
import Kingfisher
import Photos
import typealias SiSYPHEBase.Function
import typealias SiSYPHEBase.FunctionParam
import UIKit
import SiSYPHEOCLegacy
import SiSYPHEUIKit

class QTools: NSObject {
    let preProdTrafficId = "X0lJmqi25CmkESAE" // 预发环境
    let productTrafficId = "5i8M9ZQcWQiyeOCS" // 线上用
    
    var localAdress: String?
    var trafficId: String?
    var lastEditingCartTableView: UITableView?
    @objc static var shared: QTools {
        enum Static {
            static let instance: QTools = .init()
        }
        return Static.instance
    }
    
    /// 是否是新版阅历
    /// - Parameter oldTime: time
    /// - Returns: true=新版阅历，false=老版阅历
    func isCherishCalendar(oldTime: Double?) -> Bool {
        let minDateStr = "2022-01-01"
        let datefmatter = DateFormatter()
        datefmatter.dateFormat = "yyyy-MM-dd"
        if let minDate = datefmatter.date(from: minDateStr) {
            let minDateStamp: TimeInterval = minDate.timeIntervalSince1970
            let minDateLong = Double(minDateStamp) * 1000
            if oldTime ?? 0 >= minDateLong {
                return true
            }
        }
        return false
    }
    
    /// 保存图片到相册
    /// - Parameters:
    ///   - image: 图片
    ///   - isWatermark: 是否打水印
    private func saveImageAlbum(image: UIImage? = nil, imageUrl: String? = nil, isWatermark: Bool = false, isPreview: Bool) {
        DispatchQueue.main.async {
            self.downImage(image: image, imageUrl: imageUrl, isWatermark: isWatermark)
        }
    }
    
    func saveImage(image: UIImage? = nil, imageUrl: String? = nil, isWatermark: Bool = false, isPreview: Bool) {
        DispatchQueue.main.async {
            if isPreview {
                self.saveImageAlbum(image: image, imageUrl: imageUrl, isWatermark: isWatermark, isPreview: isPreview)
            } else {
                let alertController = CommonAlertView(title: "是否确认保存到相册？",
                                                      message: nil)
                let cancelAction = CommonAlertAction(title: "取消", type: .cancel)
                let confirmAction = CommonAlertAction(title: "保存", handler: {
                    self.saveImageAlbum(image: image, imageUrl: imageUrl, isWatermark: isWatermark, isPreview: isPreview)
                })
                alertController.actions = [cancelAction, confirmAction]
                alertController.show()
            }
        }
    }
    
    func downImage(image: UIImage? = nil, imageUrl: String? = nil, isWatermark: Bool = false) {
        DispatchQueue.main.async {
            if let image = image {
                self.saveImage(image: image, isWatermark: isWatermark)
            } else if let imageUrl = URL(string: imageUrl) {
                KingfisherManager.shared.retrieveImage(with: imageUrl) { result in
                    switch result {
                    case let .success(imageResult):
                        self.saveImage(image: imageResult.image, isWatermark: isWatermark)
                    default:
                        break
                    }
                }
            }
        }
    }
    
    func saveImage(image: UIImage, isWatermark: Bool = false) {
        var tempImage = image
        if isWatermark {
            tempImage = image.si.waterMarkedImage(waterMarkImage: R.image.watermark()!)
        }
        UIImageWriteToSavedPhotosAlbum(tempImage, self, #selector(save(image:didFinishSavingWithError:contextInfo:)), nil)
    }
    
    @objc func save(image: UIImage, didFinishSavingWithError: NSError?, contextInfo: AnyObject) {
        if didFinishSavingWithError == nil {
            SIToast.makeToast("保存到相册成功")
        } else {
            SIToast.makeToast("保存到相册失败", .failure)
        }
    }
    
    func drawImageOnCanvas(_ useImage: UIImage, canvasSize: CGSize, canvasColor: UIColor) -> UIImage {
        let rect = CGRect(origin: .zero, size: canvasSize)
        UIGraphicsBeginImageContextWithOptions(rect.size, false, 0.0)
        canvasColor.setFill()
        UIRectFill(rect)
        let centeredImageRect = CGRect(x: (canvasSize.width - useImage.size.width) / 2,
                                       y: (canvasSize.height - useImage.size.height) / 2,
                                       width: useImage.size.width,
                                       height: useImage.size.height)
        let context = UIGraphicsGetCurrentContext()
        context?.clear(centeredImageRect)
        useImage.draw(in: centeredImageRect)
        
        let image = UIGraphicsGetImageFromCurrentImageContext()
        UIGraphicsEndImageContext()
        
        return image ?? UIImage()
    }
    
    //    /// 获取活动榜单地址
    //    /// - Parameter bannerBlock: bannerBlock
    //    func fetchActivityRank(bannerBlock: FunctionParam?) {
    //        let banner = fetchLocalActivityBanner()
    //        if banner == nil {
    //            DispatchQueue.global().async {
    //                NewIndexViewModel().loadIndexCardBanner()
    //                DispatchQueue.main.asyncAfter(deadline: .now() + 1) {
    //                    bannerBlock?(self.fetchLocalActivityBanner() as Any)
    //                }
    //            }
    //        } else {
    //            bannerBlock?(banner as Any)
    //        }
    //    }
    //
    //    private func fetchLocalActivityBanner() -> Banner? {
    //        let json = QData.cache.string(forKey: QKeys.activityListKey.rawValue)
    //        if let banner = Banner.deserialize(from: json), banner.skipType == 1 {
    //            return banner
    //        }
    //        return nil
    //    }
    
    /// 获取本机调试地址
    func fetchLocalAdrsss() {
        fetchTrafficId()
        let json = QData.cache.string(forKey: QKeys.configurationLocalAdresss.rawValue)
        if let models = [LocalAdresssModel].deserialize(from: json) as? [LocalAdresssModel], !models.isEmpty {
            localAdress = models.map { $0.adress }.joined(separator: ",")
        }
    }
    
    /// 判断用户点击搜索按钮时，搜索框中的文本与当前配置的底纹框词是否相同  枚举：是、否
    static func containsWorids(wordArray: [ShadingWordModel], keyword: String) -> String {
        var tempArr = [String]()
        for item in wordArray {
            tempArr.append(item.shadingKey)
        }
        
        if tempArr.contains(keyword) {
            return "是"
        } else {
            return "否"
        }
    }
    
    // 获取变更线上xxf_traffic_id
    func fetchTrafficId() {
        trafficId = UserDefaults.standard.string(forKey: "xxf_traffic_id")
    }
    
    // . 切换根视图
    static func switchTabBarRootViewVC() {
        if let delegate = UIApplication.shared.delegate as? AppDelegate {
            ShareData.instance.isCurrentNoProticolWeb = false
            delegate.window?.rootViewController = TabBarViewController.instance.si.addNavigation()
            delegate.window?.addSubview(FullMaskView.shareInterface)
            TabBarViewController.instance.dealAfterLuanch()
        }
    }
    
    // MARK: - 切换根视图 到 未同意协议的浏览界面
    
    static func switchTabBarRootViewH5VC() {
        if let delegate = UIApplication.shared.delegate as? AppDelegate {
            ShareData.instance.isCurrentNoProticolWeb = true
            let toolsVC = ActivitiesToolsVC()
            toolsVC.activityToolsId = QVisitorIdConfig.getVisitorH5Id
            delegate.window?.rootViewController = toolsVC
            delegate.window?.addSubview(FullMaskView.shareInterface)
        }
    }
    
    /// 十分秒
    static func dealDurationTime(time: Int) -> String {
        var tempTime = time
        // 时
        let hour = tempTime / 3600
        tempTime = tempTime % 3600
        // 分
        let minute = tempTime / 60
        tempTime = tempTime % 60
        // 秒
        let second = tempTime
        
        let hourStr = String(format: "%02d", hour)
        let minuteStr = String(format: "%02d", minute)
        let secondStr = String(format: "%02d", second)
        return hourStr + ":" + minuteStr + ":" + secondStr
    }
    
    /// 十分秒 为0时 不展示相应位置
    static func dealDurationTimeFit(time: Int) -> String {
        var tempTime = time
        // 时
        let hour = tempTime / 3600
        tempTime = tempTime % 3600
        // 分
        let minute = tempTime / 60
        tempTime = tempTime % 60
        // 秒
        let second = tempTime
        
        let hourStr = String(format: "%02d", hour)
        let minuteStr = String(format: "%02d", minute)
        let secondStr = String(format: "%02d", second)
        if hour > 0 {
            return hourStr + ":" + minuteStr + ":" + secondStr
        }
        return minuteStr + ":" + secondStr
    }
    
    static func shareColorsType(type: Int) -> [Any] {
        var colors = [Any]()
        if type == 0 {
            // 灰
            colors.append(UIColor.adapterColor("#424242"))
            colors.append(UIColor.adapterColor("#757575", 0.6))
            colors.append(BookDetailColorType.bookDetailColorTypeGray)
            return colors
        } else if type == 1 {
            // 红
            colors.append(UIColor.adapterColor("#B53D13"))
            colors.append(UIColor.adapterColor("#C33B0B", 0.6))
            colors.append(BookDetailColorType.bookDetailColorTypeRed)
            return colors
        } else if type == 2 {
            // 黄
            colors.append(UIColor.adapterColor("#A2842C"))
            colors.append(UIColor.adapterColor("#BD9205", 0.6))
            colors.append(BookDetailColorType.bookDetailColorTypeYellow)
            return colors
        } else if type == 3 {
            // 蓝
            colors.append(UIColor.adapterColor("#19609E"))
            colors.append(UIColor.adapterColor("#1068AF", 0.6))
            colors.append(BookDetailColorType.bookDetailColorTypeBlue)
            return colors
        } else if type == 4 {
            // 绿
            colors.append(UIColor.adapterColor("#1A6032"))
            colors.append(UIColor.adapterColor("#246B38", 0.6))
            colors.append(BookDetailColorType.bookDetailColorTypeGreen)
            return colors
        } else if type == 5 {
            // 紫
            colors.append(UIColor.adapterColor("#594989"))
            colors.append(UIColor.adapterColor("#6B57A6", 0.6))
            colors.append(BookDetailColorType.bookDetailColorTypepurple)
            return colors
        } else {
            colors.append(UIColor.adapterColor("#424242"))
            colors.append(UIColor.adapterColor("#757575", 0.6))
            colors.append(BookDetailColorType.bookDetailColorTypeGray)
            return colors
        }
    }
    
    static func shareColors(tintColor: UIColor?) -> [Any] {
        var type = 0
        if tintColor == nil {
            // 灰
            type = 0
        }
        let hue = tintColor!.hsbaComponents.hue * 360
        
        if tintColor!.hsbaComponents.saturation * 100 > 3 && tintColor!.hsbaComponents.brightness * 100 > 10 {
            switch hue {
            case 0..<16, 330..<360:
                // 红
                type = 1
            case 16..<56:
                // 黄
                type = 2
            case 56..<171:
                // 绿
                type = 4
            case 171..<226:
                // 蓝
                type = 3
            case 226..<330:
                // 紫色
                type = 5
            default:
                type = 0
            }
        } else {
            // 灰
            type = 0
        }
        return shareColorsType(type: type)
    }
    
    static func bookDetailTopColorsType(type: Int) -> [Any] {
        var colors = [Any]()
        if type == 0 {
            // 灰
            colors.append(UIColor.adapterColor("#FFFFFF"))
            colors.append(UIColor.adapterColor("#F0F0F0"))
            colors.append(BookDetailColorType.bookDetailColorTypeGray)
            return colors
        } else if type == 1 {
            // 红
            colors.append(UIColor.adapterColor("#FAF6F5"))
            colors.append(UIColor.adapterColor("#F0E4E1"))
            colors.append(BookDetailColorType.bookDetailColorTypeRed)
            return colors
        } else if type == 2 {
            // 黄
            colors.append(UIColor.adapterColor("#FAF8F5"))
            colors.append(UIColor.adapterColor("#F0EBE1"))
            colors.append(BookDetailColorType.bookDetailColorTypeYellow)
            return colors
        } else if type == 3 {
            // 蓝
            colors.append(UIColor.adapterColor("#F0F7FA"))
            colors.append(UIColor.adapterColor("#E1EBF0"))
            colors.append(BookDetailColorType.bookDetailColorTypeBlue)
            return colors
        } else if type == 4 {
            // 绿
            colors.append(UIColor.adapterColor("#F5FAF0"))
            colors.append(UIColor.adapterColor("#E9F0E1"))
            colors.append(BookDetailColorType.bookDetailColorTypeGreen)
            return colors
        } else if type == 5 {
            // 紫
            colors.append(UIColor.adapterColor("#F0F2FA"))
            colors.append(UIColor.adapterColor("#E1E1F0"))
            colors.append(BookDetailColorType.bookDetailColorTypepurple)
            return colors
        } else {
            colors.append(UIColor.adapterColor("#FFFFFF"))
            colors.append(UIColor.adapterColor("#F0F0F0"))
            colors.append(BookDetailColorType.bookDetailColorTypeGray)
            return colors
        }
    }
    
    static func bookDetailTopColors(tintColor: UIColor?) -> [Any] {
        var type = 0
        if tintColor == nil {
            // 灰
            type = 0
        }
        let hue = tintColor!.hsbaComponents.hue * 360
        if tintColor!.hsbaComponents.saturation * 100 > 10 && tintColor!.hsbaComponents.brightness * 100 > 20 {
            switch hue {
            case 0..<16, 330..<360:
                // 红
                type = 1
            case 16..<56:
                // 黄
                type = 2
            case 56..<171:
                // 绿
                type = 4
            case 171..<226:
                // 蓝
                type = 3
            case 226..<330:
                // 紫色
                type = 5
            default:
                type = 0
            }
        } else {
            // 灰
            type = 0
        }
        return bookDetailTopColorsType(type: type)
    }
    
    /// 新版商品详情顶部颜色处理
    /// - Parameter tintColor: 主题颜色
    /// - Returns: 颜色
    static func newBookDetailTintColor(tintColor: UIColor?) -> String {
        if tintColor == nil {
            // 灰
            return "#FAFAFA"
        }
        let hue = tintColor!.hsbaComponents.hue * 360
        if tintColor!.hsbaComponents.saturation * 100 > 5 && tintColor!.hsbaComponents.brightness * 100 > 8 {
            switch hue {
            case 0..<18, 330..<360:
                return "#FFF1F0"
            case 19..<36:
                return "#FFF2E8"
            case 37..<58:
                return "#FFF7E6"
            case 59..<85:
                return "#FEFFE6"
            case 86..<129:
                return "#F6FFED"
            case 130..<165:
                return "#E8FFEF"
            case 166..<190:
                return "#E6FFFB"
            case 191..<215:
                return "#E6F7FF"
            case 216..<248:
                return "#F0F5FF"
            case 249..<338:
                return "#FFF0F7"
            default:
                return "#FAFAFA"
            }
        } else {
            // 灰
            return "#FAFAFA"
        }
    }
    
    /// 新版商品详情顶部颜色处理
    /// - Parameter tintColor: 主题颜色
    /// - Returns: 颜色
    static func newBookDetailGetTintColor(image: UIImage) -> String {
        let colorCube: CCColorCube = .init()
        if let colors = colorCube.extractColors(
            from: image, flags: .init(rawValue: 5), count: 8
        ), colors.count > 0 {
            for index in 0 ..< colors.count {
                let colorString = self.newBookDetailTintColor(tintColor: colors[index])
                if colorString != "#FAFAFA" {
                    return colorString
                }
            }
        }
        return "#FAFAFA"
    }
    
    static func callPhone(_ phone: String) {
        CommonAlertView.exp_show("联系电话", "\(phone)", "取消", "确认") { confirm in
            if confirm {
                guard let url = URL(string: "tel:\(phone)") else { return }
                UIApplication.shared.open(url)
            }
        }
    }
    
    /**
     *  通过 CAShapeLayer 方式绘制虚线
     *
     *  param lineView:       需要绘制成虚线的view
     *  param lineLength:     虚线的宽度
     *  param lineSpacing:    虚线的间距
     *  param lineColor:      虚线的颜色
     *  param isHorizonal   虚线的方向  YES 为水平方向， NO 为垂直方向
     **/
    static func drawLineDashByCAShapeLayer(_ lineView: UIView, _ lineLength: Int, _ lineSpacing: Int, _ lineColor: UIColor, _ isHorizonal: Bool) {
        let shapeLayer = CAShapeLayer()
        shapeLayer.bounds = lineView.bounds
        if isHorizonal {
            shapeLayer.position = CGPoint(x: lineView.frame.width / 2, y: lineView.frame.height)
        } else {
            shapeLayer.position = CGPoint(x: lineView.frame.width / 2, y: lineView.frame.height / 2)
        }
        shapeLayer.fillColor = UIColor.clear.cgColor
        //  设置虚线颜色为lineColor
        shapeLayer.strokeColor = lineColor.cgColor
        //  设置虚线宽度
        if isHorizonal {
            shapeLayer.lineWidth = lineView.frame.height
        } else {
            shapeLayer.lineWidth = lineView.frame.width
        }
        shapeLayer.lineJoin = .round
        //  设置线宽，线间距
        shapeLayer.lineDashPattern = [NSNumber(value: lineLength), NSNumber(value: lineSpacing)]
        //  设置路径
        let path = CGMutablePath()
        path.move(to: CGPoint(x: 0, y: 0))
        
        if isHorizonal {
            path.addLine(to: CGPoint(x: lineView.frame.width, y: 0))
        } else {
            path.addLine(to: CGPoint(x: 0, y: lineView.frame.height))
        }
        
        shapeLayer.path = path
        //  把绘制好的虚线添加上来
        lineView.layer.addSublayer(shapeLayer)
    }
    
    // delay(2) { print("2 秒后输出") }
    // let task = delay(5) { print("拨打 110") } cancel(task)
    typealias Task = (_ cancel: Bool) -> Void
    static func GCDDelay(_ time: TimeInterval, task: @escaping () -> Void) -> Task? {
        func dispatch_later(block: @escaping () -> Void) {
            let deadline = DispatchTime.now() + time
            DispatchQueue.main.asyncAfter(deadline: deadline, execute: block)
        }
        var closure: (() -> Void)? = task
        var result: Task?
        let delayedClosure: Task = { cancel in
            if let internalClosure = closure {
                if cancel == false {
                    DispatchQueue.main.async(execute: internalClosure)
                }
            }
            closure = nil
            result = nil
        }
        result = delayedClosure
        dispatch_later {
            if let delayedClosure = result {
                delayedClosure(false)
            }
        }
        return result
    }
    
    static func GCDCancel(_ task: Task?) {
        task?(true)
    }
    
    // 启用或禁止旋转
    static func restrictRotation(_ restriction: Bool) {
        SILuanchGetConfiguration.instance.restrictRotation = restriction
    }
    
    /// 根据评论的什么内容返回不同标题
    static func getCommentTitleName(_ refType: CommentRefType) -> String {
        if refType == .author {
            return "留言"
        } else {
            return "评论"
        }
    }
    
    /// 数字字符串格式化
    static func formatWithCommas(numberString: String) -> String? {
        guard let number = Int(numberString) else {
            return nil
        }
        
        let numberFormatter = NumberFormatter()
        numberFormatter.numberStyle = .decimal
        
        return numberFormatter.string(from: NSNumber(value: number))
    }
    
    /// JSON转数组
    /// - Parameter arrayJson: 数组json
    /// - Returns: 数组列表
   static func parseJsonToArray(_ arrayJson: String?) -> [Any]? {
        if let jsonData = arrayJson?.data(using: .utf8) {
            do {
                // 将 JSON 数据转换为数组
                if let array = try JSONSerialization.jsonObject(with: jsonData, options: []) as? [Any] {
                    return array
                }
            } catch {
                logger.error("JSON解析失败：\(error)")
                return nil
            }
        }
        return nil
    }
    
}

enum GradientDirections: Int {
    case leftToRight
    case rightToLeft
    case topToBottom
    case bottomToTop
    case topLeftToBottomRight
    case topRightToBottomLeft
    case bottomLeftToTopRight
    case bottomRightToTopLeft
}

enum BookDetailColorType: Int {
    /// 灰色
    case bookDetailColorTypeGray
    /// 红色
    case bookDetailColorTypeRed
    /// 黄色
    case bookDetailColorTypeYellow
    /// 蓝色
    case bookDetailColorTypeBlue
    /// 绿色
    case bookDetailColorTypeGreen
    /// 紫色
    case bookDetailColorTypepurple
}

extension CAGradientLayer {
    /// 渐变图层
    @discardableResult
    func gradientLayer(startColor: UIColor, endColor: UIColor, direction: GradientDirections) -> CAGradientLayer {
        let gradientColors = [startColor.cgColor, endColor.cgColor]
        colors = gradientColors
        switch direction {
        case .topToBottom:
            startPoint = CGPoint(x: 0.5, y: 0)
            endPoint = CGPoint(x: 0.5, y: 1)
            
        case .bottomToTop:
            startPoint = CGPoint(x: 0.5, y: 1)
            endPoint = CGPoint(x: 0.5, y: 0)
            
        case .leftToRight:
            startPoint = CGPoint(x: 0, y: 0.5)
            endPoint = CGPoint(x: 1, y: 0.5)
            
        case .rightToLeft:
            startPoint = CGPoint(x: 1, y: 0.5)
            endPoint = CGPoint(x: 0, y: 0.5)
            
        case .topLeftToBottomRight:
            startPoint = CGPoint(x: 0, y: 0)
            endPoint = CGPoint(x: 1, y: 1)
            
        case .topRightToBottomLeft:
            startPoint = CGPoint(x: 1, y: 0)
            endPoint = CGPoint(x: 0, y: 1)
            
        case .bottomLeftToTopRight:
            startPoint = CGPoint(x: 0, y: 1)
            endPoint = CGPoint(x: 1, y: 0)
            
        case .bottomRightToTopLeft:
            startPoint = CGPoint(x: 1, y: 1)
            endPoint = CGPoint(x: 0, y: 0)
        }
        
        return self
    }
}
