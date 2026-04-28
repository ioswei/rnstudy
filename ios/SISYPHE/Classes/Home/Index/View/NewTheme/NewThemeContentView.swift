//
//  NewThemeContentView.swift
//  SISYPHE
//
//  Created by 张传海 on 2023/5/5.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
// 新版主题找书 单屏内容

import Kingfisher
import class RxSwift.MainScheduler
import protocol RxSwift.ReactiveCompatible
import typealias RxSwift.RxTimeInterval
import class SiSYPHEBase.DebugLogTool
import let SiSYPHEBase.QNotification
import UIKit

class NewThemeContentView: UIView {
    /// 分格大小
    private let contentSize = 750.0
    
    /// 六大类中心 个人头像点击 - 随便看看
    var touchPersonCenterBlock: (() -> Void)?
    
    /// 点击收回事件 回调
    var touchMoveBlock: (() -> Void)?
    /// 次级点击事件 回调
    var touchItemBlock: ((NewThemeContentItemView) -> Void)?
    // 128+48 36
    /// 圆形轨道半径数组 52 + 12 + 48 = 112 -16 -24 8  -48 24
    var radiusArray = [104 + 24, 104*2 + 32, 104*3 + 40]
    
    /// 中心圆点
    var pointCenter = CGPoint(x: 750.0/2.0, y: 750.0/2.0)
    
    /// 第一级 中心logo
    var centerImgView = UIImageView().then { imgView in
        imgView.contentMode = .scaleAspectFill
        imgView.image = R.image.avatarEnlargeMale()
        imgView.si.viewRadius(34)
        imgView.si.boderColor(.x046626, boderWidth: 1)
    }
    
    /// 当前 中心父类
    var centerView = NewThemeContentItemView().then { view in
        view.backgroundColor = .x046626
    }
    
    /// 当前等级 model
    var themeModel = NewThemeModel() {
        didSet {
            themeModels = themeModel.children
        }
    }
    
    /// 当前等级 次级数据model数组
    var themeModels = [NewThemeModel]() {
        didSet {
            if themeModel.level == .none {
                // 原始第一级未展开
                setupFirstLevel()
                themeModel.level = .first
            } else {
                // 中心圆点 模型为该等级模型
                centerView.model = themeModel
                centerView.titleLbl.font = .xMedium(15)
                centerView.descLbl.font = .xRegular(11)
                setupViews()
            }
            isLast = themeModels.contains(where: { $0.isLast })
        }
    }
    
    /// 当前类的位置（0.0）
    var locationModel = NewThemeLocationModel()
    
    /// 所有次级
    lazy var items = [NewThemeContentItemView]()
    /// 当前创建view与中心的链接线
    lazy var itemLayers = [CAShapeLayer]()
    /// 当前展开次级的 背景圈集合
    lazy var gloabRings = [NewItemGloabRingView]()
    
    var viewModel = NewThemeViewModel()
    
    /// 是否为最末-只要有一个次级 无子级 就为最末
    var isLast: Bool = false
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        bind()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    /// 绑定事件
    func bind() {
        // 个人头像点击随便看看
        centerImgView.rx.tap().subscribe(onNext: { [weak self] in
            guard let `self` = self else { return }
            self.touchPersonCenterBlock?()
        }).disposed(by: self.rx.disposeBag)
        
        // 点击收回
        centerView.rx.tapGesture().when(.recognized).throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] sender in
            guard let `self` = self, let gesturView: NewThemeContentItemView = sender.view as? NewThemeContentItemView, !ShareData.instance.isTouchThemeNow else { return }
            ShareData.instance.isTouchThemeNow = true
            gesturView.touchBigSmallZcaleAnmation()
            self.secondaryPopAnimation(codePath: self.themeModel.codePath)
        }).disposed(by: self.rx.disposeBag)
    }
    
    /// 收回动画
    func secondaryPopAnimation(codePath: String?) {
        guard let path = codePath else { return }
        QNotification.post(name: QNotificationKey.NewThemeRemoveThree.name, object: path)
        secondaryLineLayerPopAnimation()
        items.forEach { [weak self] item in
            UIView.animate(withDuration: 0.5, delay: 0) {
                item.transform = CGAffineTransformMakeScale(0.1, 0.1)
                item.center = self?.pointCenter ?? .zero
            }
        }
    }
    
    /// 次级收回动画-线
    func secondaryLineLayerPopAnimation() {
        itemLayers.forEach { [weak self] line in
            line.removeAllAnimations()
            self?.drawLineAnimation(layer: line)
        }
    }
    
    // 次级 绘制动画-收回
    func drawLineAnimation(layer: CALayer) {
        let bas = CABasicAnimation(keyPath: "strokeEnd")
        bas.duration = 0.5
        bas.fromValue = 1
        bas.toValue = 0
        bas.delegate = self
        bas.isRemovedOnCompletion = false
        bas.fillMode = .forwards
        layer.add(bas, forKey: "key")
    }
    
    // 主收回
    func mainPopAnimation() {
        touchMoveBlock?()
        if let layer = locationModel.lineLayer {
            drawLineAnimation(layer: layer)
        }
    }
    
    // MARK: - 移除指定次级 背景 - 通过categarCode

    func removeSecondRingWithCode(code: String) {
        let ringViews = gloabRings.filter { $0.categaryCode == code }
        ringViews.forEach { $0.removeFromSuperview() }
    }
    
    // MARK: - 创建时 中心大小变化 效果

    func setupViewCenterAnimation() {
        addSubview(centerView)
        centerView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 104, height: 104))
            make.center.equalToSuperview()
        }
        if themeModel.isFirst { return }
        let itemSize = themeModel.topicType == 3 ? 96.0 : themeModel.topicType == 2 ? 88.0 : 72.0
        centerView.transform = CGAffineTransform(scaleX: itemSize/104.0, y: itemSize/104.0)
    }
    
    // MARK: - 回收时 中心由小变大变化 效果

    func setupViewCenterDismissAnimation() {
        if themeModel.isFirst { return }
        let itemSize = themeModel.topicType == 3 ? 96.0 : themeModel.topicType == 2 ? 88.0 : 72.0
        centerView.transform = CGAffineTransform(scaleX: itemSize/104.0, y: itemSize/104.0)
    }
    
    /// 创建子级当前内容
    func setupViews() {
        setupViewCenterAnimation()
        items.removeAll()
        var circles = [NewThemeLocationModel]()
        
        // 各层级 最大元素数量
        let maxCount = [6, 14, 14]
        // 每一层当前数量
        var currentCount = [0, 0, 0]
        // 当前第几层
        var maxIndex = 0
        // 初始偏移角度
        let angleOffset = 25.0
        // 用来记录各级偏移角度
        var intervalAngle = Array(repeating: Double(0), count: 3)
        // 计算各层级偏移角度
        if themeModels.count > 6 {
            intervalAngle[0] = 360.0/6
            intervalAngle[1] = themeModels.count > 20 ? 360.0/14.0 : 360.0/(themeModels.count - 6).double
            if themeModels.count > 20 {
                intervalAngle[2] = 360.0/(themeModels.count - 20).double
            }
        } else {
            intervalAngle[0] = 360.0/themeModels.count.double
        }
        
        for index in 0..<themeModels.count {
            let newModel = NewThemeLocationModel()
            circles.append(newModel)
            // 元素大小
            let itemSize = themeModels[index].topicType == 3 ? 96 : themeModels[index].topicType == 2 ? 88 : 72
            newModel.size = CGSize(width: itemSize, height: itemSize)
            newModel.themeModel = themeModels[index]
            // 设置数据-元素背景色
            let i = Int.getRandomNumber(from: 0, to: 2)
            // 根据中心点的层级 level 赋值当前的层级
            newModel.themeModel.level = ThemeLevelType(rawValue: themeModel.level.rawValue + 1) ?? ThemeLevelType.none
            /// 6月25 根据邹若兰 UI走查提出，第3级开始(UI图上写的第四级) 周边次级 根据中心点颜色 设 为统一颜色
            if newModel.themeModel.level.rawValue >= 3 {
                let centerColor = NewThemeModel.getFourLevelRoundBackgroudColor(color: themeModel.centerBackgrounColor ?? .black)
                newModel.themeModel.itemColors = [centerColor]
                newModel.themeModel.centerBackgrounColor = centerColor
            } else {
                newModel.themeModel.itemColors = themeModel.itemColors
                newModel.themeModel.centerBackgrounColor = themeModel.itemColors.count == 0 ? .x046626 : themeModel.itemColors[i]
            }
            
            // 计算元素位置
            let preCircleButtonModel = index == 0 ? NewThemeLocationModel() : circles[index - 1]
            var angle = intervalAngle[maxIndex] + preCircleButtonModel.angle
            if index == 0 { angle = angle + angleOffset }
            if index == 6 { angle = angle + angleOffset }
            var radiusRand = themeModels[index].topicType == 3 ? Int.getRandomNumber(from: -16, to: 0) : themeModels[index].topicType == 2 ? Int.getRandomNumber(from: -20, to: 8) : Int.getRandomNumber(from: -28, to: 12)
            let ratio = themeModels[index].topicType == 3 ? 49.0 : themeModels[index].topicType == 2 ? 46.0 : 38.0
            let space = (Double(intervalAngle[maxIndex]) - ratio)/2.0
            var angleRand = Int.getRandomNumber(from: -Int(space), to: Int(space))
            // 最后一级
            if newModel.themeModel.isLast {
                angleRand = 0
                radiusRand = 0
                if maxIndex == 1 && themeModels.count < 13 {
                    angle = intervalAngle[0] + preCircleButtonModel.angle
                    if index == 6 { angle = angle - intervalAngle[0]/2.0 }
                }
            }
            angle = angle > 360 ? (angle - 360) : angle
            newModel.angle = angle
            newModel.realAngle = angle + angleRand.double
            newModel.center = calcCircleCoordinateWithCenter(center: pointCenter, angle: newModel.realAngle, radius: Double(radiusArray[maxIndex] + radiusRand))
            
            // 计算当前层级 元素数量
            let currentNum = currentCount[maxIndex] + 1
            if currentNum >= maxCount[maxIndex] {
                maxIndex += 1
            } else {
                currentCount[maxIndex] = currentNum
            }
            
            // 创建元素
            let itemView = newModel.themeModel.isLast ? NewThemeLastItemView(frame: CGRect(center: pointCenter, size: newModel.size)) : NewThemeContentItemView(frame: CGRect(center: pointCenter, size: newModel.size))
            itemView.itemModel = newModel
            weak var weakItemView = itemView
            itemView.rx.tap().throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] in
                // 次级 点击
                guard let `self` = self, let strongItemView = weakItemView, !ShareData.instance.isTouchThemeNow else { return }
                DebugLogTool.sprint("点击角度：\(String(describing: strongItemView.itemModel?.angle))")
                ShareData.instance.isTouchThemeNow = true
                self.expandOtherLevelSecondary(itemView: strongItemView)
            }).disposed(by: rx.disposeBag)
            itemView.transform = CGAffineTransformMakeScale(0.1, 0.1)
            items.append(itemView)
            addSubview(itemView)
            // 元素展开动画
            UIView.animate(withDuration: 0.5, delay: 0.5) {
                itemView.transform = CGAffineTransformMakeScale(1, 1)
                itemView.center = newModel.center
            }
            // 画线
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) {
                let lineLayer = self.viewModel.drawLine(layer: self.layer, start: self.pointCenter, end: newModel.center, animation: true)
                self.itemLayers.append(lineLayer)
            }
        }
        bringSubviewToFront(centerView)
    }
    
    /// 第一层级 布局
    func setupFirstLevel() {
        addSubview(centerImgView)
        centerImgView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 68, height: 68))
            make.center.equalToSuperview()
        }
        items.removeAll()
        var circles = [NewThemeLocationModel]()
        for index in 0..<themeModels.count {
            let newModel = NewThemeLocationModel()
            circles.append(newModel)
            newModel.size = CGSize(width: 104, height: 104)
            newModel.themeModel = themeModels[index]
            // 设置数据-元素背景色
            newModel.themeModel.itemColors = queryLevelColors(model: newModel.themeModel)
            newModel.themeModel.centerBackgrounColor = queryLevelColor(model: newModel.themeModel)
            
            let preCircleButtonModel = index == 0 ? NewThemeLocationModel() : circles[index - 1]
            var angle = 45 + preCircleButtonModel.angle
            if index == 3 { angle = angle + 45 }
            angle = angle > 360 ? (angle - 360) : angle
            newModel.angle = angle
            newModel.realAngle = Double(angle)
            // 第一级类型 位置固定
            newModel.center = calcCircleCoordinateWithCenter(center: pointCenter, angle: Double(angle), radius: 186.0)
            let itemView = NewThemeContentItemView(frame: CGRect(center: pointCenter, size: newModel.size))
            itemView.itemModel = newModel
            itemView.rx.tap().throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] in
                // 次级 点击
                guard let `self` = self, !ShareData.instance.isTouchThemeNow else { return }
                ShareData.instance.isTouchThemeNow = true
                self.expandFirstLevelSecondary(itemView: itemView)
            }).disposed(by: rx.disposeBag)
            itemView.transform = CGAffineTransformMakeScale(0.1, 0.1)
            items.append(itemView)
            addSubview(itemView)
            
            // 文字
            let descTitle = queryLevelDesc(model: themeModels[index])
            let descWidth = descTitle.si.widthForComment(font: .xRegular(12))
            let wid = descWidth + 8
            let befor = (100 - descWidth - 8)/2.0 + 34.0
            
            let descPoint = calcCircleCoordinateWithCenter(center: pointCenter, angle: Double(angle), radius: 84)
            let descLbl = UILabel(frame: CGRect(center: pointCenter, size: CGSize(width: 64, height: 20)))
            descLbl.text = descTitle
            descLbl.font = .xRegular(12)
            descLbl.textColor = .x7A7A7A
            descLbl.textAlignment = .center
            if angle == 135 { angle = 315 }
            if angle == 225 { angle = 45 }
            descLbl.transform = CGAffineTransform(rotationAngle: CGFloat(-((angle * .pi)/180.0)))
            addSubview(descLbl)
            // 元素展开动画
            UIView.animate(withDuration: 0.5, delay: 0.5) {
                descLbl.sizeToFit()
                itemView.transform = CGAffineTransformMakeScale(1, 1)
                itemView.center = newModel.center
                descLbl.center = descPoint
            }
            
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) {
                _ = self.viewModel.drawLine(layer: self.layer, start: self.pointCenter, end: newModel.center, animation: true, dash: true, befor: befor, width: wid.double)
            }
        }
        bringSubviewToFront(centerImgView)
    }
    
    // MARK: - 第一级展开次级

    /// 第一级展开次级
    /// - Parameter itemView: 次级小圆
    func expandFirstLevelSecondary(itemView: NewThemeContentItemView) {
        itemView.touchBigSmallZcaleAnmation()
        if itemView.itemModel?.isShowMore ?? false {
            // 已经展开-收回
            itemView.itemModel?.childItemView?.secondaryPopAnimation(codePath: itemView.model?.codePath)
            return
        }
        itemView.setShowStaute()
        touchItemBlock?(itemView)
    }
    
    // MARK: - 次级展开

    /// 次级展开
    /// - Parameter itemView: 次级小圆
    func expandOtherLevelSecondary(itemView: NewThemeContentItemView) {
        itemView.touchBigSmallZcaleAnmation()
        
        // 最末级点击
        if itemView.model?.isLast ?? false {
            let listVc = NewThemeListVC()
            listVc.model = itemView.model
            listVc.themeModels = themeModels
            QLink.link(listVc)
            ShareData.instance.isTouchThemeNow = false
            return
        }
        
        if itemView.itemModel?.isShowMore ?? false {
            // 已经展开-收回
            itemView.itemModel?.childItemView?.secondaryPopAnimation(codePath: itemView.model?.codePath)
            return
        }
        itemView.setShowStaute()
        touchItemBlock?(itemView)
    }
    
    // MARK: - 1级 描述

    func queryLevelDesc(model: NewThemeModel) -> String {
        switch model.categoryCode {
        case "TC00000900": // 陪伴与养育
            return "为人父母的我"
        case "TC00000208": // 生活与休闲
            return "乐活的我"
        case "TC00000312": // 职业与发展
            return "职场中的我"
        case "TC00000115": // 文学与想象
            return "感性的我"
        case "TC00000188": // 恋爱与家庭
            return "爱情中的我"
        default: // 探索与思考
            return "理性的我"
        }
    }
    
    // MARK: - 1级获取 次级 颜色数组

    func queryLevelColors(model: NewThemeModel) -> [UIColor] {
        switch model.categoryCode {
        case "TC00000900":
            return [UIColor(0x2F931F), UIColor(0x0C683A), UIColor(0x657C50)]
        case "TC00000208":
            return [UIColor(0xDEBF03), UIColor(0x6B5105), UIColor(0xCD8C0A)]
        case "TC00000312":
            return [UIColor(0x1A5B7A), UIColor(0x314853), UIColor(0x0077B1)]
        case "TC00000115":
            return [UIColor(0xCC9A5A), UIColor(0x673F00), UIColor(0x90441E)]
        case "TC00000188":
            return [UIColor(0x9B2619), UIColor(0xD2835E), UIColor(0xD88E86)]
        default:
            return [.black, UIColor(0x68728E), UIColor(0x595959)]
        }
    }
    
    // MARK: - 1级 颜色

    func queryLevelColor(model: NewThemeModel) -> UIColor {
        switch model.categoryCode {
        case "TC00000900":
            return UIColor(0x70A268)
        case "TC00000208":
            return UIColor(0xDFB548)
        case "TC00000312":
            return UIColor(0x5D95B0)
        case "TC00000115":
            return UIColor(0xA38359)
        case "TC00000188":
            return UIColor(0xE0786D)
        default:
            return UIColor(0x787878)
        }
    }
    
    /// 设置当前坐标位置
    func setLocation(_ location: String) {
        locationModel.location = location
    }
    
    // MARK: - 计算圆弧上view的位置

    func calcCircleCoordinateWithCenter(center: CGPoint, angle: Double, radius: Double) -> CGPoint {
        let x2 = ceil(radius*cos(angle*Double.pi/180.0))
        let y2 = ceil(radius*sin(angle*Double.pi/180.0))
        return CGPoint(x: center.x + x2, y: center.y - y2)
    }
    
    deinit {
        DebugLogTool.sprint("Content释放：\(NSStringFromClass(Self.self))")
    }
}

// 动画代理
extension NewThemeContentView: CAAnimationDelegate {
    func animationDidStop(_ anim: CAAnimation, finished flag: Bool) {
        let layerAnim = itemLayers.last?.animation(forKey: "key")
        let viewAnim = locationModel.lineLayer?.animation(forKey: "key")
        if layerAnim == anim {
            /// 次级
            mainPopAnimation()
            for layer in itemLayers {
                layer.removeFromSuperlayer()
            }
            itemLayers.removeAll()
        } else if viewAnim == anim {
            /// 主
            locationModel.superItemView?.setShowStaute()
            if let contentView = locationModel.superItemView?.superview as? NewThemeContentView {
                contentView.removeSecondRingWithCode(code: themeModel.categoryCode)
            }
            removeFromSuperview()
        }
    }
}

/// 子类按钮
class NewThemeContentItemView: UIView {
    /// 内容-位置信息
    var itemModel: NewThemeLocationModel? {
        didSet {
            model = itemModel?.themeModel
        }
    }

    /// 内容
    var model: NewThemeModel? {
        didSet {
            setupContent()
        }
    }
    
    /// 圆角
    var radius: Float {
        let width = frame.size.width
        let height = frame.size.height
        let radius = width < height ? width : height
        return Float(radius*0.5)
    }
    
    var path: UIBezierPath {
        let center = CGPoint(x: Double(radius), y: Double(radius))
        let path = UIBezierPath(arcCenter: center, radius: CGFloat(radius), startAngle: 0.0, endAngle: Double.pi*2, clockwise: true)
        path.close()
        return path
    }
    
    /// 标题
    var titleLbl = UILabel().then { label in
        label.textColor = .white
        label.textAlignment = .center
        label.font = .xMedium(15)
        label.numberOfLines = 2
    }
    
    /// 描述
    var descLbl = UILabel().then { label in
        label.textColor = .white
        label.textAlignment = .center
        label.font = .xRegular(10)
    }
    
    var contentView = UIStackView().then { stack in
        stack.axis = .vertical
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        initViews()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func initViews() {
//        addSubviews([titleLbl,descLbl])
        contentView.addArrangedSubviews([titleLbl, descLbl])
        addSubview(contentView)
        contentView.snp.makeConstraints { make in
            make.center.equalToSuperview()
            make.left.equalToSuperview().offset(7)
            make.right.equalToSuperview().inset(7)
        }
    }
    
    // 绑定数据
    func setShowStaute() {
        itemModel?.isShowMore = !(itemModel?.isShowMore ?? true)
        if itemModel?.isShowMore ?? false {
            // 点击展开
            backgroundColor = backgroundColor?.withAlphaComponent(0.3)
            descLbl.isHidden = true
            
        } else {
            // 收起
            backgroundColor = backgroundColor?.withAlphaComponent(1)
            descLbl.isHidden = false
        }
    }
    
    override func draw(_ rect: CGRect) {
        super.draw(rect)
        
        let shapLayer = CAShapeLayer()
        shapLayer.path = path.cgPath
        layer.mask = shapLayer
    }
    
    // MARK: - 设置内容

    func setupContent() {
        descLbl.text = "\(String(format: "%d", model?.amount ?? 0))本"
        titleLbl.text = model?.categoryName
        backgroundColor = model?.centerBackgrounColor
        if itemModel?.size.width == 104 { return }
        let count = model?.categoryName.count ?? 0
        switch model?.topicType {
        case 3:
            titleLbl.font = count >= 6 ? .xMedium(14) : count == 5 ? .xMedium(15) : .xMedium(16)
            if count >= 6 {
                contentView.snp.remakeConstraints { make in
                    make.centerY.equalToSuperview().offset(3)
                    make.left.equalToSuperview().offset(7)
                    make.right.equalToSuperview().inset(7)
                }
            }
        case 2:
            titleLbl.font = count >= 6 ? .xMedium(13) : count == 5 ? .xMedium(14) : .xMedium(16)
            if count >= 6 {
                contentView.snp.remakeConstraints { make in
                    make.centerY.equalToSuperview().offset(3)
                    make.left.equalToSuperview().offset(5)
                    make.right.equalToSuperview().inset(5)
                }
            }
        default:
            titleLbl.font = count >= 6 ? .xMedium(11) : count == 5 ? .xMedium(12) : .xMedium(13)
            if count >= 6 {
                contentView.snp.remakeConstraints { make in
                    make.centerY.equalToSuperview().offset(4)
                    make.left.equalToSuperview().offset(1)
                    make.right.equalToSuperview().inset(1)
                }
            }
        }
    }
    
    // MARK: - 点击放大缩小动画

    func touchBigSmallZcaleAnmation() {
        transform = CGAffineTransformIdentity
        UIView.animateKeyframes(withDuration: 0.4, delay: 0) {
            UIView.addKeyframe(withRelativeStartTime: 0, relativeDuration: 0.2) {
                self.transform = CGAffineTransform(scaleX: 1.2, y: 1.2)
            }
            UIView.addKeyframe(withRelativeStartTime: 0.2, relativeDuration: 0.4) {
                self.transform = CGAffineTransform(scaleX: 1, y: 1)
            }
        } completion: { _ in
        }
    }
    
    deinit {
        DebugLogTool.sprint("Content Item 释放：\(NSStringFromClass(Self.self))")
    }
}

class NewThemeLastItemView: NewThemeContentItemView {
    // MARK: - 最后一级

    lazy var firstBook = UIImageView().then { imgView in
        imgView.image = UIImage(named: "store_goods_pld")
        imgView.contentMode = .scaleAspectFill
        imgView.si.viewRadius(1)
        imgView.backgroundColor = .x046626
    }
    
    lazy var secondBook = UIImageView().then { imgView in
        imgView.image = UIImage(named: "store_goods_pld")
        imgView.contentMode = .scaleAspectFill
        imgView.si.viewRadius(1)
        imgView.backgroundColor = .x048726
    }
    
    lazy var threeBook = UIImageView().then { imgView in
        imgView.image = UIImage(named: "store_goods_pld")
        imgView.contentMode = .scaleAspectFill
        imgView.si.viewRadius(1)
        imgView.backgroundColor = .x181818
    }
    
    lazy var lastContentView = UIView().then { view in
        view.backgroundColor = .white
//        view.si.viewRadius(4)
        view.layer.cornerRadius = 4
    }
    
    lazy var lastTitleLbl = UILabel().then { label in
        label.text = "唯意义主义"
        label.textColor = .black
        label.font = .xSemibold(12)
        label.numberOfLines = 2
    }
    
    lazy var lastCountLbl = NoHighlightButton().then { button in
        button.setTitle("662本", for: .normal)
        button.setTitleColor(.black, for: .normal)
        button.setImage(R.image.theme_last_arrow(), for: .normal)
        button.titleLabel?.font = .xRegular(9)
        button.isUserInteractionEnabled = false
        button.si.imagePosition(at: .right, space: 4)
    }
    
    lazy var shadowImgView = UIImageView().then { imgView in
        let img = R.image.new_theme_shadow()
        imgView.image = img?.resizableImage(withCapInsets: UIEdgeInsets(top: 20, left: 20, bottom: 20, right: 20), resizingMode: .stretch)
//        imgView.image = R.image.new_theme_shadow()
//        imgView.contentMode = .aspectFill
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        initViews()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func initViews() {}
    
    override func layoutSubviews() {
        super.layoutSubviews()
        lastCountLbl.si.imagePosition(at: .right, space: 4)
    }
    
    override func setupContent() {
        addSubviews([threeBook, secondBook, firstBook, lastContentView])
        threeBook.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 51.92, height: 72.86))
            make.left.equalToSuperview().offset(18.08)
            make.bottom.equalTo(firstBook)
        }
        
        secondBook.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 55.63, height: 79.31))
            make.left.equalToSuperview().offset(9.27)
            make.bottom.equalTo(firstBook)
        }
        
        firstBook.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 59.34, height: 83))
            make.left.top.equalToSuperview()
        }
        
        lastContentView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(6)
            make.bottom.equalTo(firstBook.snp.bottom).offset(10)
            if model?.categoryName.count ?? 0 <= 12 {
                make.width.lessThanOrEqualTo(85)
                make.width.greaterThanOrEqualTo(70)
            } else {
                make.width.lessThanOrEqualTo(113)
            }
        }
        
        lastContentView.addSubview(shadowImgView)
        shadowImgView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: -2, left: -4, bottom: -6, right: -4))
        }
        
        lastContentView.addSubviews([lastTitleLbl, lastCountLbl])
        lastTitleLbl.snp.makeConstraints { make in
            make.left.top.equalToSuperview().offset(6)
            make.right.equalToSuperview().inset(8)
        }
        
        lastCountLbl.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(8)
            make.height.equalTo(15)
            make.bottom.equalToSuperview().inset(4)
            make.top.equalTo(lastTitleLbl.snp.bottom)
        }
        
        lastTitleLbl.text = model?.categoryName
        lastCountLbl.setTitle("\(String(format: "%d", model?.amount ?? 0))本", for: .normal)
        model?.appImgUrl.enumerated().forEach { index, url in
            if index == 0 {
                firstBook.kf.setImage(with: URL(string: "\(url)?x-image-process=image/quality,Q_40"), placeholder: UIImage(named: "store_goods_pld"))
            } else if index == 1 {
                secondBook.kf.setImage(with: URL(string: "\(url)?x-image-process=image/resize,w_60,limit_0"), placeholder: UIImage(named: "store_goods_pld"))
            } else {
                threeBook.kf.setImage(with: URL(string: "\(url)?x-image-process=image/resize,w_60,limit_0"), placeholder: UIImage(named: "store_goods_pld"))
            }
        }
        
//        lastContentView.addShadow(ofColor: .xBlack(0.3), offset: CGSize(width: 0, height: 3))
    }

    override func draw(_ rect: CGRect) {}
}
