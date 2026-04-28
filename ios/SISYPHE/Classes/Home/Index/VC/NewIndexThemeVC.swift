//
//  NewIndexThemeVC.swift
//  SISYPHE
//
//  Created by 张传海 on 2023/5/5.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import Kingfisher
import class RxSwift.MainScheduler
import protocol RxSwift.ReactiveCompatible
import typealias RxSwift.RxTimeInterval
import class SiSYPHEBase.DebugLogTool
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import func SiSYPHEBase.QSafeHeightBottom
import let SiSYPHEBase.QWidthScreen
import class SiSYPHEBase.SZHNavigationVC

import UIKit
import SiSYPHEUIKit

class NewIndexThemeVC: SBaseViewController {
    /// 画布大小
    private let themeCSize = 150000.0
    /// 分格大小
    private let contentSize = 750.0
    
    /// 视图模型
    var viewModel = NewThemeViewModel()
    
    lazy var titleLbl = UILabel().then { label in
        label.text = "主题选书"
        label.textColor = .black
        label.font = .xRegular(16.fit)
    }
    
    lazy var randScanBt = NoHighlightButton().then { button in
        button.setImage(R.image.theme_refrsh(), for: .normal)
        button.setTitle("随便看看", for: .normal)
        button.setTitleColor(.x046626, for: .normal)
        button.titleLabel?.font = .xMedium(14.fit)
        button.si.imagePosition(at: .left, space: 7)
        button.si.viewRadius(21.fit)
        button.si.boderColor(.x046626, boderWidth: 1)
        button.backgroundColor = .xWhite(0.5)
    }
    
    lazy var mineScanBt = NoHighlightButton().then { button in
        button.setImage(R.image.theme_mine_per(), for: .normal)
        button.setTitle("我的主题", for: .normal)
        button.setTitleColor(.x046626, for: .normal)
        button.titleLabel?.font = .xMedium(14.fit)
        button.si.imagePosition(at: .left, space: 7)
        button.si.viewRadius(21.fit)
        button.si.boderColor(.x046626, boderWidth: 1)
        button.backgroundColor = .xWhite(0.5)
    }
    
    /// 滚动
    lazy var mainView = UIScrollView().then { view in
        view.contentSize = CGSize(width: themeCSize, height: themeCSize)
        view.minimumZoomScale = 0.2
        view.maximumZoomScale = 2.0
        view.delegate = self
        view.bounces = false
        view.scrollsToTop = false
        view.contentInset = UIEdgeInsets.zero
        view.contentInsetAdjustmentBehavior = .never
    }
    
    /// 画布
    lazy var contentView = UIView().then { view in
        view.backgroundColor = .clear
    }
    
    /// 第一等级内容
    lazy var centerView = NewThemeContentView().then { view in
        view.locationModel = NewThemeLocationModel()
        /// 只是为了 避免 随便看看 计算进去
        view.isLast = true
        weak var weakCenter = view
        view.touchItemBlock = { [weak self] itemView in
            // 展开次级
            guard let `self` = self, let strongCenter = weakCenter else { return }
            self.developedSecondaryShowMore(itemView: itemView, superView: strongCenter, firstLevel: true)
        }
    }
    
    /// 当前点击view 计算周边位置
    lazy var nearbyPoints = [String]()
    /// 当前计算的view 坐标位置
    lazy var currentX = 0
    lazy var currentY = 0
    
    /// 当前创建view与中心的链接线
    lazy var itemLayers = [CALayer]()
    /// 当前六大类 展开的顺序-记录的类code
    var nowSecondarys = [String]()
    
    /// 是否已经关闭 安装后 第一次的弹窗
    private var isCloseFirstTip: Bool = true
    
    /// 六大类的数组
    private var firstLevelModels = [NewThemeModel]()
        
    override func viewDidAppear(_ animated: Bool) {
        super.viewDidAppear(animated)
        // 禁用滑动返回上一页的手势
        if let nav = self.navigationController as? SZHNavigationVC {
            nav.popGestureRecognizerEnabled = false
        }
    }
    
    override func viewWillDisappear(_ animated: Bool) {
        super.viewWillDisappear(animated)
        if let nav = self.navigationController as? SZHNavigationVC {
            nav.popGestureRecognizerEnabled = true
        }
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        
        customRightIcon = R.image.theme_search_icon()?.si.imageWithTintColor(color: .black)
        view.backgroundColor = UIColor(0xFBF8F0)
        customNavBarView.backgroundColor = .clear
        customTitle = ""
        
        initViews()
        bind()
        view.bringSubviewToFront(customNavBarView)
        // 移除次级🌲
        QNotification.addObserver(self, selector: #selector(removeNotification(_:)), name: QNotificationKey.NewThemeRemoveThree.name, object: nil)
        // 第一次进入时 需要弹出
        let indexNumber = QData.cache.string(forKey: QKeys.indexThemeNumber.rawValue).int ?? 0
        if indexNumber == 0 {
            let alertView = NewThemeFirstTipAlertView()
            alertView.show()
            alertView.dismissBlock = { [weak self] in
                guard let `self` = self else { return }
                self.isCloseFirstTip = true
                self.firstIntoThemeEstiame(models: self.firstLevelModels)
            }
            isCloseFirstTip = false
        }
        
        if SiSYPHEAuth.isSignIn {
            let gender = PersonalInfo.instance.genderType
            let avatarPlaceholder = gender == .female ? R.image.pld_avatar_female() : R.image.pld_avatar_male()
            centerView.centerImgView.si.loadImagePath(path: PersonalInfo.instance.avatarUrl, placeholder: avatarPlaceholder)
        }
    }
    
    override func rightAction() {
        let searchAlert = NewThemeSearchView()
        searchAlert.linkPage = .dailyTopic
        searchAlert.show()
    }
    
    override func leftAction() {
        let indexNumber = QData.cache.string(forKey: QKeys.indexThemeCloseNumber.rawValue).int ?? 0
        if indexNumber == 1 {
            super.leftAction()
        } else {
            // 退出二次确认
            let p = NSMutableParagraphStyle()
            p.lineSpacing = (22 - UIFont.xRegular(14).lineHeight)
            
            let attMessage = NSMutableAttributedString(string: "退出后不会保存主题的展开状态，你可以在「我的主题」中查看浏览历史。", attributes: [.foregroundColor: UIColor.x7A7A7A, .font: UIFont.xLight(14)])
            attMessage.addAttribute(.paragraphStyle, value: p, range: NSRange(location: 0, length: attMessage.length))
            
            let alertView = CommonAlertView(title: "确定退出「主题选书」吗？", message: "1")
            let cancelAction = CommonAlertAction(title: "取消", type: .cancel)
            let confirmAction = CommonAlertAction(title: "退出") { [weak self] in
                guard let `self` = self else { return }
                QData.cache.set(string: "1", forKey: QKeys.indexThemeCloseNumber.rawValue)
                self.navigationController?.popViewController(animated: true)
            }
            alertView.actions = [cancelAction, confirmAction]
            alertView.show()
            alertView.messageAttributedString = attMessage
        }
    }
    
    func initViews() {
        customNavBarView.addSubview(titleLbl)
        titleLbl.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(48)
            make.centerY.equalTo(customNavBarView.leftButton)
        }
        
        view.addSubviews([mainView, randScanBt, mineScanBt])
        mainView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        randScanBt.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 165.fit, height: 42.fit))
            make.bottom.equalToSuperview().inset(QSafeHeightBottom() + 30)
            make.left.equalToSuperview().offset(16.fit)
        }
        
        mineScanBt.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 165.fit, height: 42.fit))
            make.bottom.equalToSuperview().inset(QSafeHeightBottom() + 30)
            make.right.equalToSuperview().inset(16.fit)
        }
        
        mainView.addSubview(contentView)
        contentView.snp.makeConstraints { make in
            make.left.top.equalToSuperview()
            make.size.equalTo(CGSize(width: themeCSize, height: themeCSize))
        }
        
        contentView.addSubview(centerView)
        centerView.snp.makeConstraints { make in
            make.center.equalToSuperview()
            make.size.equalTo(CGSize(width: contentSize, height: contentSize))
        }
        
        // 默认 滚动到中心
        mainView.setContentOffset(CGPoint(x: themeCSize/2.0 - QWidthScreen/2.0, y: themeCSize/2.0 - QHeightScreen/2.0), animated: false)
    }
    
    func bind() {
        viewModel.treeModels.asDriver().skip(1).drive(onNext: { [weak self] models in
            // 获取树形结构
            guard let `self` = self else { return }
            self.firstIntoThemeEstiame(models: models)
        }).disposed(by: rx.disposeBag)
        viewModel.getQueryTopicThree()
        
        /// 我的主题
        mineScanBt.rx.tap().throttle(RxTimeInterval.milliseconds(1000), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            self.showMyBookingTheme()
        }).disposed(by: self.rx.disposeBag)
        
        /// 随便看看
        randScanBt.rx.tap().throttle(RxTimeInterval.microseconds(1000), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            if !self.viewModel.treeModels.value.isEmpty {
                self.lookAroundCategery()
            }
        }).disposed(by: self.rx.disposeBag)
        
        viewModel.isNowRandScan.asDriver().skip(1).drive(onNext: { [weak self] falg in
            self?.randScanBt.setTitle(falg ? "推荐中" : "随便看看", for: .normal)
            ShareData.instance.isTouchThemeNow = falg
        }).disposed(by: self.rx.disposeBag)
        
        // 随便看看
        centerView.touchPersonCenterBlock = { [weak self] in
            self?.lookAroundCategery()
        }
    }
    
    // MARK: - 弹出我的主题

    public func showMyBookingTheme() {
        let myThemeAlert = NewMyThemeView()
        myThemeAlert.linkPage = .dailyTopic
        myThemeAlert.show()
    }
    
    // MARK: - 首次进入的判断方法

    func firstIntoThemeEstiame(models: [NewThemeModel]) {
        if isCloseFirstTip {
            centerView.themeModels = models
            ShareData.instance.themeitems.append("0.0")
        } else {
            firstLevelModels = models
        }
    }

    // MARK: - 生成新子级

    /// 生成新子级
    /// - Parameters:
    ///   - fromPoint: 初始生成时的位置 - 点击次级的位置
    ///   - model: 数据模型
    ///   - fromX: 来自 次级 X轴坐标
    ///   - fromY: 来自 次级 Y轴坐标
    ///   - toX: 生成 次级 目标X轴坐标
    ///   - toY: 生成 次级 目标Y轴坐标
    func createNewItemFromPoint(fromItemSuperView: NewThemeContentItemView, fromPoint: CGPoint, model: NewThemeModel, fromX: Int, fromY: Int, toX: Int, toY: Int) {
        let wX = contentSize
        let wY = contentSize
        
        let locationModel = NewThemeLocationModel()
        locationModel.location = "\(toX).\(toY)"
        locationModel.fromCenter = fromPoint
        locationModel.superItemView = fromItemSuperView
        locationModel.superX = fromX
        locationModel.superY = fromY
        
        // 动画终点
        let endX = CGFloat(toX) * wX + themeCSize/2.0
        let endY = CGFloat(toY) * wY + themeCSize/2.0
        let endPoint = CGPoint(x: endX, y: endY)
        locationModel.toCenter = endPoint
        
        let newItemView = NewThemeContentView()
        // 测试
        newItemView.themeModel = model
        contentView.addSubview(newItemView)
        
        newItemView.snp.makeConstraints { make in
            make.center.equalTo(CGPoint(x: fromPoint.x, y: fromPoint.y))
            make.size.equalTo(CGSize(width: wX, height: wY))
        }
        
        // 点击事件-生成子级
        weak var weakNewItemView = newItemView
        newItemView.touchItemBlock = { [weak self] itemView in
            // 展开次级
            guard let `self` = self, let strongNewItemView = weakNewItemView else { return }
            self.developedSecondaryShowMore(itemView: itemView, superView: strongNewItemView)
        }
        
        // 主-收回到父级
        newItemView.touchMoveBlock = { [weak self] in
            guard let `self` = self, let strongNewItemView = weakNewItemView else { return }
            self.centerMoveToSecondAnimation(centerView: strongNewItemView)
        }
        
        contentView.layoutIfNeeded()
        UIView.animate(withDuration: 0.5, delay: 0, options: .curveLinear) {
            newItemView.snp.updateConstraints { make in
                make.center.equalTo(endPoint)
            }
            newItemView.centerView.transform = CGAffineTransformIdentity
            self.setContentOffset(toX: toX, toY: toY)
            self.contentView.layoutIfNeeded()
        }
        let lineLayer = viewModel.drawLine(layer: contentView.layer, start: fromPoint, end: endPoint, animation: true)
        locationModel.lineLayer = lineLayer
        nearbyPoints.removeFirst()
        newItemView.locationModel = locationModel
        
        fromItemSuperView.itemModel?.childItemView = newItemView
        
        ShareData.instance.themeitems.append(locationModel.location)
        if !viewModel.isNowRandScan.value {
            // 非随便看看 事件
            ShareData.instance.isTouchThemeNow = false
        }
    }
    
    // 计算画布移动位置
    /// 计算画布移动位置
    /// - Parameters:
    ///   - toX: 目标 X坐标
    ///   - toY: 目标 Y坐标
    func setContentOffset(toX: Int, toY: Int) {
        let dis = themeCSize/2.0 * mainView.zoomScale
        let toXdis = CGFloat(toX) * contentSize * mainView.zoomScale
        let toYdis = CGFloat(toY) * contentSize * mainView.zoomScale
        let X = dis + toXdis - QWidthScreen/2.0
        let Y = dis + toYdis - QHeightScreen/2.0
        mainView.setContentOffset(CGPoint(x: X, y: Y), animated: false)
    }
    
    // MARK: - 位置计算相关

    // 获取下一个子级位置
    func planNextLocationBlock(completion: ((Int, Int) -> Void)?) {
        let last = nearbyPoints.first
        let location = last?.components(separatedBy: ".")
        let toX = location?.first?.int ?? 0
        let toY = location?.last?.int ?? 0
        completion?(toX, toY)
    }
    
    // MARK: - 计算当前距离 坐标组

    /// 计算当前距离 坐标组
    /// - Parameters:
    ///   - sum: 距离
    ///   - type: 方位
    ///   - fromX: 当前X坐标
    ///   - fromY: 当前Y坐标
    func planLocationXY(sum: Int = 1, type: ThemeOrientationType, fromX: Int, fromY: Int) {
        nearbyPoints.removeAll()
        currentX = fromX
        currentY = fromY
        uprightGetXY(sum: sum, type: type, fromX: fromX, fromY: fromY)
        if nearbyPoints.isEmpty {
            // 如果该距离下没有找到
            planLocationXY(sum: sum + 1, type: type, fromX: fromX, fromY: fromY)
        }
    }
    
    /// 正角 下次XY位置
    func uprightGetXY(sum: Int = 1, type: ThemeOrientationType, fromX: Int, fromY: Int) {
        var toX = fromX
        var toY = fromY
        
        let types = getOtherOrientationTypes(type: type)
        for tp in types {
            switch tp {
            case .right:
                toX = fromX + sum
                toY = fromY
            case .top:
                toX = fromX
                toY = fromY - sum
            case .left:
                toX = fromX - sum
                toY = fromY
            case .bottom:
                toX = fromX
                toY = fromY + sum
            case .rightTop:
                toX = fromX + sum
                toY = fromY - sum
            case .leftTop:
                toX = fromX - sum
                toY = fromY - sum
            case .leftBottom:
                toX = fromX - sum
                toY = fromY + sum
            default:
                // .rightBottom
                toX = fromX + sum
                toY = fromY + sum
            }
            let point = "\(toX).\(toY)"
            if !ShareData.instance.themeitems.contains(point) && !nearbyPoints.contains(point) {
                nearbyPoints.append(point)
                return
            }
        }
    }
    
    /// 方位顺序数组
    /// - Parameter type: 占位方位
    /// - Returns: 顺序数组
    func getOtherOrientationTypes(type: ThemeOrientationType) -> [ThemeOrientationType] {
        switch type {
        case .right:
            return [.right, .rightTop, .rightBottom, .top, .bottom, .leftTop, .leftBottom, .left]
        case .top:
            return [.top, .leftTop, .rightTop, .left, .right, .leftBottom, .rightBottom, .bottom]
        case .left:
            return [.left, .leftTop, .leftBottom, .top, .bottom, .rightTop, .rightBottom, .right]
        case .bottom:
            return [.bottom, .leftBottom, .rightBottom, .left, .right, .leftTop, .rightTop, .top]
        case .rightTop:
            return [.rightTop, .top, .right, .leftTop, .rightBottom, .left, .bottom, .leftBottom]
        case .leftTop:
            return [.leftTop, .top, .left, .rightTop, .leftBottom, .right, .bottom, .rightBottom]
        case .leftBottom:
            return [.leftBottom, .left, .bottom, .leftTop, .rightBottom, .top, .right, .rightTop]
        default:
            // .rightBottom
            return [.rightBottom, .bottom, .right, .leftBottom, .rightTop, .left, .top, .leftTop]
        }
    }

    // MARK: - 展开次级

    /// 展开次级
    /// - Parameters:
    ///   - itemView: 点击点次类
    ///   - superView: 当前类 容器
    ///   - firstLevel: 是否 点击的第一级
    func developedSecondaryShowMore(itemView: NewThemeContentItemView, superView: NewThemeContentView, firstLevel: Bool = false) {
        let fromPoint = superView.convert(itemView.center, to: self.contentView)
        itemView.itemModel?.isShowMore = true
        // 数据模型
        let themeModel = itemView.model ?? NewThemeModel()
        
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.4) {
            self.planLocationXY(type: itemView.itemModel?.orientationType ?? ThemeOrientationType.left, fromX: superView.locationModel.fromX, fromY: superView.locationModel.fromY)
            weak var weakItemView = itemView
            self.planNextLocationBlock { [weak self] toX, toY in
                guard let `self` = self, let strongItemView = weakItemView else { return }
                self.createNewItemFromPoint(fromItemSuperView: strongItemView, fromPoint: fromPoint, model: themeModel, fromX: superView.locationModel.fromX, fromY: superView.locationModel.fromY, toX: toX, toY: toY)
            }
        }
        if firstLevel {
            // 变化次级背景色
            self.coverBackgrounColorAnimation(itemView: itemView)
        }
        // 点击添加圆背景
        self.showMoreCreateItemBackgaround(model: itemView.itemModel ?? NewThemeLocationModel(), centerView: itemView, superView: superView)
    }
    
    // MARK: - 背景扩散动画-假动画

    func coverBackgrounColorAnimation(itemView: NewThemeContentItemView) {
        // 获取当前扩散背景色
        let code = itemView.itemModel?.themeModel.categoryCode ?? ""
        let color = NewThemeLocationModel.queryCategaryBackColor(code: code)
        nowSecondarys.append(code)
        // 计算起始位置
        let fromRect = itemView.superview?.convert(itemView.frame, to: contentView) ?? CGRectZero
        let fromContRect = contentView.convert(fromRect, to: mainView)
        let bgImageView = UIView(frame: fromContRect)
        bgImageView.backgroundColor = color
        bgImageView.si.viewRadius(fromContRect.size.width/2.0)
        mainView.addSubview(bgImageView)
        mainView.sendSubviewToBack(bgImageView)
        UIView.animate(withDuration: 0.5) {
            bgImageView.transform = CGAffineTransform(scaleX: 100, y: 100)
        } completion: { _ in
            bgImageView.removeFromSuperview()
            self.view.backgroundColor = color
        }
    }
 
    // MARK: - 背景收回动画-假动画

    func coverBackgroundHidden(itemView: NewThemeContentItemView) {
        let code = itemView.itemModel?.themeModel.categoryCode ?? ""
        if code == nowSecondarys.last {
            // 当前收回为最后展开
            let color = NewThemeLocationModel.queryCategaryBackColor(code: code)
            nowSecondarys.removeLast()
            // 通知所有展开次级 修改背景色
            QNotification.post(name: QNotificationKey.NewItemGloabRingColorRefrsh.name, object: nowSecondarys.last)
            let fromRect = itemView.superview?.convert(itemView.frame, to: contentView) ?? CGRectZero
            let fromContRect = contentView.convert(fromRect, to: mainView)
            let bgImageView = UIView(frame: fromContRect)
            bgImageView.backgroundColor = color
            bgImageView.si.viewRadius(fromContRect.width/2.0)
            bgImageView.transform = CGAffineTransform(scaleX: 100, y: 100)
            mainView.addSubview(bgImageView)
            mainView.sendSubviewToBack(bgImageView)
            UIView.animate(withDuration: 0.5) {
                bgImageView.transform = .identity
            } completion: { _ in
                bgImageView.removeFromSuperview()
            }
            view.backgroundColor = NewThemeLocationModel.queryCategaryBackColor(code: nowSecondarys.last ?? "")
        } else {
            nowSecondarys = nowSecondarys.filter { $0 != code }
        }
    }
    
    // MARK: - 主 - 收回到父级中次级的效果

    func centerMoveToSecondAnimation(centerView: NewThemeContentView) {
        contentView.layoutIfNeeded()
        UIView.animate(withDuration: 0.5, delay: 0, options: .curveLinear) {
            centerView.snp.updateConstraints { make in
                make.center.equalTo(centerView.locationModel.fromCenter ?? .zero)
            }
            centerView.setupViewCenterDismissAnimation()
            self.contentView.layoutIfNeeded()
        } completion: { _ in
            ShareData.instance.removeThemeItemLocation(loc: centerView.locationModel.location)
        }
        // 移动画布
        if let superItemView = centerView.locationModel.superItemView {
            self.removeMoveNotification(itemView: superItemView, toX: centerView.locationModel.superX, toY: centerView.locationModel.superY)
        }
    }
    
    // MARK: - 次级展开创建背景

    ///  次级展开创建背景 - 展开次级状态的圆圈⭕️
    /// - Parameters:
    ///   - model: 次级方位模型
    ///   - centerView: 点击的哪个次级
    ///   - superView: 点击类族的容积
    func showMoreCreateItemBackgaround(model: NewThemeLocationModel, centerView: NewThemeContentItemView, superView: NewThemeContentView) {
        let color = NewThemeLocationModel.queryCategaryBackColor(code: nowSecondarys.last ?? "")
        // 通知所有展开次级 修改背景色
        QNotification.post(name: QNotificationKey.NewItemGloabRingColorRefrsh.name, object: nowSecondarys.last)
        let borderView = NewItemGloabRingView()
        borderView.backgroundColor = color
        borderView.categaryCode = model.themeModel.categoryCode
        borderView.si.viewRadius(model.size.width/2.0 + 5)
        borderView.si.boderColor(model.themeModel.centerBackgrounColor?.withAlphaComponent(0.3) ?? UIColor(0xFBF8F0), boderWidth: 2)
        superView.addSubview(borderView)
        superView.insertSubview(borderView, belowSubview: centerView)
        superView.gloabRings.append(borderView)
        borderView.snp.makeConstraints { make in
            make.width.equalTo(model.size.width + 10)
            make.height.equalTo(model.size.height + 10)
            make.center.equalTo(centerView)
        }
    }
    
    // MARK: - 收回移除画布动画

    @objc func removeMoveNotification(itemView: NewThemeContentItemView, toX: Int, toY: Int) {
        coverBackgroundHidden(itemView: itemView)
        UIView.animate(withDuration: 0.5, delay: 0, options: .curveLinear) {
            self.setContentOffset(toX: toX, toY: toY)
        }
    }
    
    // MARK: - 收回移除次2级

    @objc func removeNotification(_ noti: Notification) {
        let codePath = noti.object as? String ?? ""
        removeThreeLevelContentViews(codePath: codePath)
    }
    
    func removeThreeLevelContentViews(codePath: String) {
        let contents = contentView.subviews.filter { $0 is NewThemeContentView } as? [NewThemeContentView]
        contents?.forEach { conte in
            if conte.themeModel.codePath.hasPrefix(codePath) && conte.themeModel.codePath.count > codePath.count {
                // 为当前删除次级
                ShareData.instance.removeThemeItemLocation(loc: conte.locationModel.location)
                conte.locationModel.lineLayer?.removeFromSuperlayer()
                conte.removeFromSuperview()
            }
        }
    }
    
    // 随机展开
    func getRaondChild(childContents: [NewThemeContentView]) {
        if childContents.isEmpty {
            SIToast.makeToast("你已展开所有主题", .warning)
        } else {
            let index = Int.getRandomNumber(from: 0, to: childContents.count - 1)
            let element = childContents[index]
            let childItem = element.items.first(where: {
                $0.itemModel?.childItemView == nil
            })
            if let child: NewThemeContentItemView = childItem {
                element.expandFirstLevelSecondary(itemView: child)
                DispatchQueue.main.asyncAfter(deadline: .now() + 1.5) {
                    self.lookAroundSecondaryCategary(contentView: child.itemModel?.childItemView)
                }
                viewModel.isNowRandScan.accept(true)
                return
            } else {
                var children = childContents
                children.remove(at: index)
                getRaondChild(childContents: children)
            }
        }
    }
    
    // MARK: - 随便看看

    func lookAroundCategery() {
        if ShareData.instance.isTouchThemeNow { return }
        if nowSecondarys.count == 6 {
            /// 获取当前所有次级 content
            let contents = contentView.subviews.filter { $0.self.isKind(of: NewThemeContentView.self) } as? [NewThemeContentView]
            let realContens = contents?.filter { !$0.isLast }
            if let childContents = realContens {
                getRaondChild(childContents: childContents)
            }
            
        } else {
            let childItems = centerView.items.filter { item in
                !nowSecondarys.contains(item.model?.categoryCode ?? "")
            }
            if childItems.count > 1 {
                let index = childItems.count > 2 ? Int.getRandomNumber(from: 0, to: childItems.count - 1) : 0
                let childItem = childItems.isEmpty ? centerView.items.last : childItems[index]
                if let child: NewThemeContentItemView = childItem {
                    centerView.expandFirstLevelSecondary(itemView: child)
                    DispatchQueue.main.asyncAfter(deadline: .now() + 1.5) {
                        self.lookAroundSecondaryCategary(contentView: child.itemModel?.childItemView)
                    }
                    viewModel.isNowRandScan.accept(true)
                }
            }

        }
    }
    
    func lookAroundSecondaryCategary(contentView: NewThemeContentView?) {
        guard let content = contentView, !content.items.isEmpty else { return }
        let index = Int.getRandomNumber(from: 0, to: content.items.count - 1)
        let child = content.items[index]
        if let model: NewThemeModel = child.model, model.children.isEmpty {
            // 展开结束
            DebugLogTool.sprint("-------主题展开结束------")
            viewModel.isNowRandScan.accept(false)
            return
        }
        content.expandOtherLevelSecondary(itemView: child)
        DispatchQueue.main.asyncAfter(deadline: .now() + 1.5) {
            if let itemView = child.itemModel?.childItemView {
                self.lookAroundSecondaryCategary(contentView: itemView)
            }
        }
    }
    
    override func didReceiveMemoryWarning() {
        super.didReceiveMemoryWarning()
        KingfisherManager.shared.cache.clearMemoryCache()
    }
    
    deinit {
        QNotification.removeObserver(self)
        KingfisherManager.shared.cache.clearMemoryCache()
        ShareData.instance.isTouchThemeNow = false
        ShareData.instance.themeitems.removeAll()
        DebugLogTool.sprint("控制释放：\(NSStringFromClass(Self.self))")
    }
}

// MARK: - 滚动缩放 代理

extension NewIndexThemeVC: UIScrollViewDelegate {
    func viewForZooming(in scrollView: UIScrollView) -> UIView? {
        return contentView
    }
}

// MARK: - 次级点击展开时的 圆圈背景

class NewItemGloabRingView: UIView {
    /// 类型code
    lazy var categaryCode = ""
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        initViews()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func initViews() {
        QNotification.addObserver(self, selector: #selector(setBackGroundColor(_:)), name: QNotificationKey.NewItemGloabRingColorRefrsh.name, object: nil)
    }
    
    @objc func setBackGroundColor(_ noti: Notification) {
        let code = noti.object as? String ?? ""
        backgroundColor = NewThemeLocationModel.queryCategaryBackColor(code: code)
    }
    
    deinit {
        QNotification.removeObserver(self)
    }
}
