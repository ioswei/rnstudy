//
//  SIWSAIRecoVC.swift
//  SISYPHE
//
//  Created by yh on 2025/5/8.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SiSYPHEUIKit
import SiSYPHEUrlRoutes
import JXSegmentedView
import enum SiSYPHEBase.SEmptyState
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QHeightStatus
import typealias SiSYPHEBase.Function

class SIWSAIRecoVC: SBaseViewController {
    
    enum SIWSAIRecoType: String {
        case curated = "CURATED"
        case children = "CHILDREN"
        
        static func valueForString(string: String) ->SIWSAIRecoType {
            if string == SIWSAIRecoType.curated.title {
                return .curated
            }
            return .children
        }
        
        var title: String {
            switch self {
            case .curated:
                return "精选推荐"
            case .children:
                return "少儿推荐"
            }
        }
    }
    
    private var navView: SINavigationBarView?
    
    /// 背景蒙版
    private lazy var effectView: UIVisualEffectView = {
        let effect = UIBlurEffect(style: .dark)
        let effectView = UIVisualEffectView(effect: effect)
        effectView.cornerRadius = 0.9
        effectView.clipsToBounds = true
        effectView.alpha = 1
        effectView.backgroundColor = UIColor.black.withAlphaComponent(0.5)
        return effectView
    }()
    
    private lazy var sheetView: SIWSAIRecoSheetView = {
        let view = SIWSAIRecoSheetView()
        view.delegate = self
        return view
    }()
    
    private lazy var changeButton: SITextButton = {
        let button = SITextButton(size: .S, customSpacing: SpacingMacro.spacing_xxs)
        button.setImage(UIImage.kitIcon(.setting_genal).scaled(toWidth: 16.sfit)?.withTintColor(.color_text_icon_white_1) ?? UIImage.kitIcon(.setting_genal).withTintColor(.color_text_icon_white_1), .normal, .leading)
        button.setColor(.color_text_icon_white_1, .normal)
        button.setTitle("修改偏好", .normal, .center)
        button.addTarget(self, action: #selector(changeAction), for: .touchUpInside)
        return button
    }()
    
    private lazy var loadingView: SIWSAIRecoLoadingView = {
        let view = SIWSAIRecoLoadingView()
        view.isHidden = true
        return view
    }()
    
    private lazy var topBgView: UIView = {
        let view = UIView()
        view.clipsToBounds = true
        return view
    }()
    
    private lazy var topView: JXSegmentedView = {  //线上顶部标题栏View
        let view = JXSegmentedView()
        view.backgroundColor = .white
        view.contentEdgeInsetLeft = 16
        view.contentEdgeInsetRight = 16
        
        let indicator = JXSegmentedIndicatorLineView()
        indicator.verticalOffset = 0
        indicator.indicatorHeight = 2
        indicator.indicatorColor = UIColor.color_line_brand_primary
        indicator.indicatorWidth = 16.sfit
        view.indicators = [indicator]
        view.dataSource = self.topTitles
        view.delegate = self
        view.backgroundColor = .clear
        view.isHidden = true
        return view
    }()
    
    private lazy var topTitles: JXSegmentedTitleDataSource = {  //顶部标题栏数据源
        let title = SISegmentTool.generateSegmentDataSource(type: .lineAverage, titleArray: [
            SIWSAIRecoType.curated.title, SIWSAIRecoType.children.title
        ])
        title.titleNormalColor = UIColor.color_text_icon_white_3
        title.titleSelectedColor = UIColor.color_text_icon_white_1
        return title
    }()
    
    private lazy var cardStackAnimationView: CardStackAnimationView = {
        let view = CardStackAnimationView(frame: .zero)
        view.dataSource = self
        view.delegate = self
        view.isHidden = true
        view.cardsSize = SIWSAIRecoCardView.size()
        view.cardAnimationExpandedScope = SpacingMacro.spacing_m * 2.0
        view.cardAnimationTranslateX = SIWSAIRecoCardView.size().width
        view.cardAnimationRotationX = SIWSAIRecoCardView.size().width
        return view
    }()
    
    private lazy var childreCardStackAnimationView: CardStackAnimationView = {
        let view = CardStackAnimationView(frame: .zero)
        view.dataSource = self
        view.delegate = self
        view.isHidden = true
        view.cardsSize = SIWSAIRecoCardView.size()
        view.cardAnimationExpandedScope = SpacingMacro.spacing_m * 2.0
        view.cardAnimationTranslateX = SIWSAIRecoCardView.size().width
        view.cardAnimationRotationX = SIWSAIRecoCardView.size().width
        return view
    }()
    
    private lazy var collectButton: SIButton = {
        let button = SIButton(type: .text, size: .M, customSpacing: SpacingMacro.spacing_xxs)
        button.append((UIImage.kitIcon(.save_line).scaled(toWidth: 16.sfit) ?? UIImage.kitIcon(.save_line)).withRenderingMode(.alwaysTemplate).si.imageWithTintColor(color: .color_text_icon_white_3),
                      .normal)
        button.append("我的收藏", .color_text_icon_white_3, .normal)
        button.addTarget(self, action: #selector(collectAction), for: .touchUpInside)
        button.isHidden = true
        return button
    }()
    
    private lazy var changeBatchButton: SIButton = {
        let button = SIButton(type: .text, size: .M, customSpacing: SpacingMacro.spacing_xxs)
        button.append(UIImage.kitIcon(.refresh).scaled(toWidth: 16.sfit)?.withRenderingMode(.alwaysTemplate).si.imageWithTintColor(color: .color_text_icon_white_1) ?? UIImage.kitIcon(.refresh).withRenderingMode(.alwaysTemplate).si.imageWithTintColor(color:.color_text_icon_white_1), .normal)
        button.append("换一批", .color_text_icon_white_1, .normal)
        button.addTarget(self, action: #selector(refreshAction), for: .touchUpInside)
        button.isHidden = true
        return button
    }()
    
    /// 动画时长
    private let animationDuration: CGFloat = 0.6
    
    private var stationCode: String = ""
    
    private var isAIRecommendedBookTagSelected: Bool = false
    
    private let viewModel = SIWSAIRecoViewModel()
    
    private var type: SIWSAIRecoType = .curated
    
    private var showLastToast: Bool = false

    // MARK: - Lifecycle
    
    init(stationCode: String, isAIRecommendedBookTagSelected: Bool) {
        self.stationCode = stationCode
        self.isAIRecommendedBookTagSelected = isAIRecommendedBookTagSelected
        viewModel.stationCode = stationCode
        super.init(nibName: nil, bundle: nil)
    }
    
    @MainActor required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        view.backgroundColor = .clear
        customNavBarView.isHidden = true
        viewLayout()
        bind()
        sheetView.hasBeenSelected = isAIRecommendedBookTagSelected
        // true：不需要选择标签 false：需要
        if !isAIRecommendedBookTagSelected {
            sheetViewShow()
        } else {
            showLoadingAndLoadData()
        }
    }
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        Tracker.track(properties: ["EventType": "View",
                                   "Page": "逛店模式主页",
                                   "Component": "AI荐书主页"])
    }
    
    // MARK: - ViewLayout
    
    private func viewLayout() {
        let navView = SINavigationBarView.add(self.view, "AI荐书")
        navView.leftButton.udpateButtonImage(UIImage.kitIcon(.arrow_left).si.imageWithTintColor(color: .color_text_icon_white_1))
        navView.navBar.titleColor = .color_text_icon_white_1
        navView.backgroundColor = .clear
        navView.navBar.backgroundColor = .clear
        self.navView = navView
        
        navView.insertSubview(effectView, at: 0)
        effectView.snp.makeConstraints { (make) in
            make.edges.equalToSuperview()
        }
        
        navView.addSubview(changeButton)
        changeButton.snp.makeConstraints { make in
            make.right.equalTo(-SpacingMacro.spacing_m)
            make.centerY.equalTo(navView.navBar.snp.centerY)
            //            make.size.equalTo(CGSize(width: 76, height: 20).sfit)
        }
        
        view.insertSubview(loadingView, at: 0)
        loadingView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        view.addSubview(topBgView)
        topBgView.snp.makeConstraints { (make) in
            make.left.right.equalToSuperview()
            make.height.equalTo(40.sfit)
            make.top.equalTo(navView.snp.bottom).offset(SpacingMacro.spacing_xs)
        }
        
        topBgView.addSubview(topView)
        topView.snp.makeConstraints { (make) in
            make.left.right.equalToSuperview()
            make.height.equalTo(40.sfit)
            make.bottom.equalTo(topBgView.snp.top)
        }
        
        view.addSubview(cardStackAnimationView)
        cardStackAnimationView.snp.makeConstraints { make in
            make.top.equalTo(navView.snp.bottom).offset(SpacingMacro.spacing_xs + 40.sfit)
            make.size.equalTo(SIWSAIRecoCardView.size())
            make.centerX.equalToSuperview()
        }
        
        view.addSubview(childreCardStackAnimationView)
        childreCardStackAnimationView.snp.makeConstraints { make in
            make.top.equalTo(navView.snp.bottom).offset(SpacingMacro.spacing_xs + 40.sfit)
            make.size.equalTo(SIWSAIRecoCardView.size())
            make.centerX.equalToSuperview()
        }
        
        view.addSubview(collectButton)
        collectButton.snp.makeConstraints { make in
            make.bottom.equalTo(-37.sfit)
            make.centerX.equalToSuperview()
        }
        
        view.addSubview(changeBatchButton)
        changeBatchButton.snp.makeConstraints { make in
            make.top.equalTo(cardStackAnimationView.snp.bottom).offset(SpacingMacro.spacing_m + 44.sfit)
            make.centerX.equalToSuperview()
        }
        
        self.view.emptyTapBlock = { [weak self] in
            guard let self = self else { return }
            self.showLoadingAndLoadData()
        }
    }
    
    // MARK: - bind
    
    private func bind() {
        viewModel.stationCode = stationCode
        
        /// 加载更多
        viewModel.appendSubject.subscribe(onNext: {[weak self] (type) in
            guard let self = self else { return }
            if type == .children {
                self.childreCardStackAnimationView.relodData()
            } else {
                self.cardStackAnimationView.relodData()
            }
        }).disposed(by: rx.disposeBag)
        
        viewModel.resultObject.subscribe(onNext: {[weak self] (action) in
            guard let self = self else { return }
            switch action {
            case .toast(let value):
                SIToast.makeToast(value , .failure, false, .window)
            case .refresh(let value):
                if let value = value as? SIWSAIRecoModel {
                    self.viewModel.dataModel = value
                    let curatedCount = value.curatedRcmndResult.rcmndBookList.count
                    let childrenCount = value.childrenRcmndResult.rcmndBookList.count
                    if childrenCount == 0 && curatedCount == 0 {
                        // 无数据
                        self.addEmptyView(.empty)
                        return
                    }
                    //                    self.setNavColor(color: .white)
                    var titleArray: [String] = []
                    if curatedCount > 0 {
                        titleArray.append(SIWSAIRecoType.curated.title)
                    }
                    if childrenCount > 0 {
                        titleArray.append(SIWSAIRecoType.children.title)
                    }
                    self.type = SIWSAIRecoType.valueForString(string: titleArray[0])
                    self.topTitles.titles = titleArray
                    self.topView.defaultSelectedIndex = 0
                    self.topView.reloadData()
                    self.cardStackAnimationView.isHidden = self.type == .children
                    self.childreCardStackAnimationView.isHidden = self.type == .curated
                    self.upddateTopViewLayout(childrenCount > 0 && curatedCount > 0)
                    self.cardAnimation()
                } else if let value = value as? (String, Bool) {
                    // 不感兴趣
                    let spuCode = value.0
                    let showCardView = self.type == .curated ? self.cardStackAnimationView : self.childreCardStackAnimationView
                    reloadCardData(showCardView, true)
                    let otherCardView = self.type == .curated ? self.childreCardStackAnimationView : self.cardStackAnimationView
                    reloadCardData(otherCardView, false)
                    func reloadCardData(_ cardView: CardStackAnimationView,_ animateToNextCard: Bool) {
                        cardView.subviews.forEach { view in
                            if let view = view as? SIWSAIRecoCardView, let model = view.model {
                                if model.spuCode == spuCode {
                                    // 不感兴趣 传spuCode + cancel=false
                                    // 取消不感兴趣 传spuCode+cancel=true
//                                    model.uninterested.toggle()
                                    if model.uninterested && animateToNextCard {
                                        // 0.4s延迟移除
                                        delayToMainThread(0.4) {
                                            cardView.animateToNextCard()
                                        }
                                    }
                                    view.reloadData()
                                }
                            }
                        }
                    }
                }
            case .lost:
                self.addEmptyView(.lost)
            case .failed:
                self.addEmptyView(.lost)
            case .next(_):
                break
            default:
                break
            }
        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: rx.disposeBag)
        
        viewModel.loadingSubject.subscribe(onNext: {[weak self] (action) in
            guard let self = self else { return }
            self.hiddenLoading()
        }).disposed(by: rx.disposeBag)
        
        viewModel.hudSubject.subscribe(onNext: {[weak self] (action) in
            guard let self = self else { return }
            self.view.si.dismissHud()
        }).disposed(by: rx.disposeBag)
    }
    
    // MARK: - Action
    
    /// 修改偏好
    @objc private func changeAction() {
        sheetViewShow()
        Tracker.track(properties: ["EventType": "Click",
                                   "Page": "逛店模式主页",
                                   "Component": "AI荐书主页—修改偏好"])
    }
    
    /// 收藏
    @objc private func collectAction() {
        Tracker.track(properties: ["EventType": "Click",
                                   "Page": "逛店模式主页",
                                   "Component": "AI荐书主页—我的收藏"])
        if !SiSYPHEAuth.isSignIn {
            QLink.linkLogin(from: self)
            return
        }
        // 收藏
        routeToURL(SiSYPHEURLPathMap.routeUserMyFavoritesList.rawValue,
                   ["userCode": SiSYPHEAuth.userModel?.userCode])
    }
    
    /// 换一批
    @objc private func refreshAction() {
        Tracker.track(properties: ["EventType": "Click",
                                   "Page": "AI荐书主页",
                                   "Component": "AI荐书主页-换一批"])
        showLoadingAndLoadData()
    }
    
    // MARK: - method
    
    /// 显示loading 并且加载数据
    private func showLoadingAndLoadData() {
        self.loadingView.play()
        self.view.si.removeEmptyView()
        view.backgroundColor = .clear
        //        setNavColor(color: .white)
        changeButton.isUserInteractionEnabled = false
        
        effectView.isHidden = false
        loadingView.isHidden = false
        upddateTopViewLayout(false)
        cardStackAnimationView.isHidden = true
        childreCardStackAnimationView.isHidden = true
        collectButton.isHidden = true
        changeBatchButton.isHidden = true
        viewModel.getData()
    }
    
    /// 隐藏loading
    private func hiddenLoading() {
        self.loadingView.stop()
        effectView.isHidden = true
        loadingView.isHidden = true
    }
    
    /// 设置导航栏颜色
    /// - Parameter color: 导航栏颜色
    private func setNavColor(color: UIColor) {
        let tintColor = color == .white ? UIColor.color_text_icon_white_1 : UIColor.color_text_icon_black_1
        navView?.leftButton.udpateButtonImage(UIImage.kitIcon(.arrow_left).si.imageWithTintColor(color: tintColor))
        navView?.navBar.titleColor = tintColor
        
        navView?.backgroundColor = .clear
        navView?.navBar.backgroundColor = .clear
        
        changeButton.setImage(UIImage.kitIcon(.setting_genal).scaled(toWidth: 16.sfit)?.withTintColor(tintColor) ?? UIImage.kitIcon(.setting_genal).withTintColor(tintColor), .normal, .leading)
        changeButton.setColor(tintColor, .normal)
        
        let collectTintColor = color == .white ? UIColor.color_text_icon_white_3 : UIColor.color_text_icon_black_3
        
        collectButton.update((UIImage.kitIcon(.save_line).scaled(toWidth: 16.sfit) ?? UIImage.kitIcon(.save_line)).withRenderingMode(.alwaysTemplate).si.imageWithTintColor(color: collectTintColor), 0, .normal)
        collectButton.setColor(collectTintColor, .normal)
        collectButton.setColor(collectTintColor, .highlight)
        collectButton.setColor(collectTintColor, .selected)
        
        let changeBatchTintColor = color == .white ? UIColor.color_text_icon_white_1 : UIColor.color_text_icon_black_1
        changeBatchButton.update(UIImage.kitIcon(.refresh).scaled(toWidth: 16.sfit)?.withRenderingMode(.alwaysTemplate).si.imageWithTintColor(color: changeBatchTintColor) ?? UIImage.kitIcon(.refresh).withRenderingMode(.alwaysTemplate).si.imageWithTintColor(color: changeBatchTintColor), 0, .normal)
        changeBatchButton.setColor(changeBatchTintColor, .normal)
        changeBatchButton.setColor(changeBatchTintColor, .highlight)
        changeBatchButton.setColor(changeBatchTintColor, .selected)
    }
    
    /// 添加空视图
    /// - Parameter emptyState: 空视图状态
    private func addEmptyView(_ emptyState: SEmptyState) {
        // 无数据
        self.collectButton.isHidden = false
        self.changeBatchButton.isHidden = true
        upddateTopViewLayout(false)
        self.cardStackAnimationView.resetData()
        self.childreCardStackAnimationView.resetData()
        //        self.setNavColor(color: .black)
        //        self.view.si.reloadEmptyView(emptyState)
        //        self.view.emptyView.isUserInteractionEnabled = emptyState != .empty
        //        if let navView = self.navView {
        //            self.view.bringSubviewToFront(navView)
        //        }
        self.view.bringSubviewToFront(collectButton)
        self.view.bringSubviewToFront(changeBatchButton)
        self.changeButton.isUserInteractionEnabled = true
        self.changeBatchButton.isUserInteractionEnabled = true
    }
    
    /// 更新顶部选择项目约束
    /// - Parameter show: 是否显示
    private func upddateTopViewLayout(_ show: Bool) {
        topView.isHidden = !show
        if show {
            self.topView.isUserInteractionEnabled = false
            UIView.animate(
                withDuration: animationDuration,
                delay: 0,
                usingSpringWithDamping: 0.9,             // 中等弹性 阻尼系数，范围从 0.0 到 1.0。 值越小：弹性越大，振荡次数越多。 值越大：弹性越小，动画越接近线性。
                initialSpringVelocity: 0.0,             // 较高的初始速度 正值：与动画方向相同的初始速度。负值：与动画方向相反的初始速度。 值为 0.0：系统根据动画距离自动计算初始速度。
                options: [.curveEaseOut],
                animations: { [weak self] in
                    guard let self = self else { return }
                    self.topView.snp.remakeConstraints { (make) in
                        make.left.right.equalToSuperview()
                        make.height.equalTo(40.sfit)
                        make.top.equalTo(0)
                    }
                    self.topBgView.layoutIfNeeded()
                },
                completion: { [weak self] finish in
                    guard let self = self else { return }
                    self.topView.isUserInteractionEnabled = true
                }
            )
        } else {
            topView.snp.remakeConstraints { (make) in
                make.left.right.equalToSuperview()
                make.height.equalTo(40.sfit)
                make.bottom.equalTo(topBgView.snp.top)
            }
            topBgView.layoutIfNeeded()
        }
    }
    
    private func cardAnimation() {
        guard let dataModel = viewModel.dataModel else { return }
        let y = QHeightScreen - QHeightStatus - SINavigationBar.height - SpacingMacro.spacing_xs - 40.sfit
        let cardView = type == .curated ? cardStackAnimationView : childreCardStackAnimationView
        cardView.resetDataWithAnimation(y: y, duration: self.animationDuration) { [weak self] _ in
            guard let self = self else { return }
            self.changeButton.isUserInteractionEnabled = true
            self.collectButton.isHidden = false
            self.changeBatchButton.isHidden = false
        }
        pageExposure(1, type == .curated ? dataModel.curatedRcmndResult.rcmndBookList : dataModel.childrenRcmndResult.rcmndBookList)
        if type == .curated  {
            childreCardStackAnimationView.resetData()
        } else {
            cardStackAnimationView.resetData()
        }
    }
    
    private func sheetViewShow() {
        if sheetView.dataArray == nil {
            sheetView.viewModel.getData()
        }
        sheetView.show()
    }
    
    /// AI荐书主页-每页 曝光
    private func pageExposure(_ page: Int, _ list: [SIWSAIRecoGoodsModel]) {
        let spuCodes: [String] = list
            .filter { $0.page == page }
            .map { $0.spuCode }
        Tracker.track(properties: ["EventType": "View",
                                   "Page": "AI荐书主页",
                                   "Component": "AI荐书主页-每页",
                                   "pageNo": page,
                                   "rcmndId": viewModel.rcmndId ?? "",
                                   "rcmndReqId": viewModel.rcmndReqId ?? "",
                                   "spucodeList": spuCodes])
    }
    
}

// MARK: - SIWSAIRecoSheetViewDelegate 条件选择弹窗

extension SIWSAIRecoVC: SIWSAIRecoSheetViewDelegate {
    
    /// 关闭
    func close(_ hasBeenSelected: Bool) {
        if hasBeenSelected == false {
            self.leftAction()
        }
    }
    
    /// 已经选择
    func hasBeenSelected(_ tagCodeList: [String]) {
        showLoadingAndLoadData()
    }
}

// MARK: - JXSegmentedViewDelegate

extension SIWSAIRecoVC: JXSegmentedViewDelegate {
    func segmentedView(_ segmentedView: JXSegmentedView, didSelectedItemAt index: Int) {
        type = SIWSAIRecoType.valueForString(string: topTitles.titles[index])
        cardStackAnimationView.isHidden = type == .curated ? false : true
        childreCardStackAnimationView.isHidden = type == .children ? false : true
        // 埋点曝光
        guard let dataModel = viewModel.dataModel else { return }
        let list = type == .curated ? dataModel.curatedRcmndResult.rcmndBookList : dataModel.childrenRcmndResult.rcmndBookList
        let cardView = type == .curated ? cardStackAnimationView : childreCardStackAnimationView
        if let view = cardView.viewWithTag(cardView.originalValueTag),
           let cardView = view as? SIWSAIRecoCardView,
           let model = cardView.model {
            pageExposure(model.page, list)
        }
    }
}

// MARK: - CardStackAnimationViewDataSource

extension SIWSAIRecoVC: CardStackAnimationViewDataSource {
    func numberOfCards(in cardStackView: CardStackAnimationView) -> Int {
        if cardStackAnimationView == cardStackView {
            return viewModel.dataModel?.curatedRcmndResult.rcmndBookList.count ?? 0
        }
        return viewModel.dataModel?.childrenRcmndResult.rcmndBookList.count ?? 0
    }
    
    func cardStackView(_ cardStackView: CardStackAnimationView, cardForIndex index: Int) -> UIView {
        guard let dataModel = viewModel.dataModel else { return UIView() }
        let view = SIWSAIRecoCardView()
        view.delegate = self
        view.stationCode = stationCode
        if cardStackAnimationView == cardStackView {
            view.model = dataModel.curatedRcmndResult.rcmndBookList[safe: index]
        } else {
            view.model = dataModel.childrenRcmndResult.rcmndBookList[safe: index]
        }
        return view
    }
}

// MARK: - CardStackAnimationViewDelegate

extension SIWSAIRecoVC: CardStackAnimationViewDelegate {
    
    /// 卡片滑动到最后一张
    func cardStackViewSlideTheLastOne(_ cardStackView: CardStackAnimationView) {
        guard let dataModel = viewModel.dataModel, showLastToast == false else { return }
        let lastRequest = cardStackView == cardStackAnimationView ? dataModel.curatedRcmndResult.lastRequest : dataModel.childrenRcmndResult.lastRequest
        if lastRequest {
            showLastToast = true
            SIToast.makeToast("已到底～点击【换一批】发现好书！" , .warning, false, .window, nil, { [weak self] _ in
                self?.showLastToast = false
            })
       }
    }
    
    func cardStackView(_ cardStackView: CardStackAnimationView, _ cardView: UIView, didSelectCardAt index: Int) {
        guard let dataModel = viewModel.dataModel else { return }
        var model: SIWSAIRecoGoodsModel?
        if cardStackView == cardStackAnimationView {
            model = dataModel.curatedRcmndResult.rcmndBookList[safe: index]
        } else {
            model = dataModel.childrenRcmndResult.rcmndBookList[safe: index]
        }
        guard let model = model else { return }
        /// 跳转到商品详情
        Tracker.track(properties: ["EventType": "Click",
                                   "Page": "逛店模式主页",
                                   "Component": "AI荐书主页—点击商品卡片",
                                   "spuCode": model.spuCode,
                                   "rcmndId": viewModel.rcmndId ?? "",
                                   "rcmndReqId": viewModel.rcmndReqId ?? ""])
        let vc = SIWSStronglyGoodsInfoVC()
        if cardStackView == cardStackAnimationView {
            vc.sourceComponent = "AI荐书—精选推荐"
        } else {
            vc.sourceComponent = "AI荐书—少儿推荐"
        }
        vc.spuCode = model.spuCode
        vc.stationCode = stationCode
        vc.sourcePage = "AI荐书"
        QLink.link(vc)
    }
    
    /// 卡片已经跳转到下一个
    /// - Parameters:
    ///   - cardStackView: view
    ///   - index: 跳到的索引
    func cardStackView(_ cardStackView: CardStackAnimationView, didToNextCard index: Int) {
        guard let dataModel = viewModel.dataModel else { return }
        let value = cardStackView == cardStackAnimationView ? dataModel.curatedRcmndResult : dataModel.childrenRcmndResult
        if let model = value.rcmndBookList[safe: index],
           let lastModel = value.rcmndBookList[safe: index - 1],
           model.page != lastModel.page {
            // 需要埋点
            pageExposure(model.page , value.rcmndBookList)
        }
        if value.lastRequest {
            return
        }
        if value.rcmndBookList[safe: index]?.refresh ?? false {
            viewModel.getData(cardStackView == cardStackAnimationView ? .curated : .children, false)
        }
    }
    
    /// 卡片已经跳转到上一个
    /// - Parameters:
    ///   - cardStackView: view
    ///   - index: 跳到的索引
    func cardStackView(_ cardStackView: CardStackAnimationView, didToLastCard index: Int) {
        guard let dataModel = viewModel.dataModel else { return }
        let value = cardStackView == cardStackAnimationView ? dataModel.curatedRcmndResult : dataModel.childrenRcmndResult
        if let model = value.rcmndBookList[safe: index],
           let nextModel = value.rcmndBookList[safe: index + 1],
           model.page != nextModel.page {
            // 需要埋点
            pageExposure(model.page , value.rcmndBookList)
        }
    }
}

// MARK: - SIWSAIRecoCardViewDelegate

extension SIWSAIRecoVC: SIWSAIRecoCardViewDelegate {
    
    /// 收藏
    /// - Parameter spuCode: spuCode
    /// - Parameter collected: collected
    func collect(_ spuCode: String, _ collected: Bool) {
        Tracker.track(properties: ["EventType": "Click",
                                   "Page": "逛店模式主页",
                                   "Component": "AI荐书主页—收藏",
                                   "spuCode": spuCode,
                                   "rcmndId": viewModel.rcmndId ?? "",
                                   "rcmndReqId": viewModel.rcmndReqId ?? ""])
        if !SiSYPHEAuth.isSignIn {
            QLink.linkLogin(from: self)
            return
        }
//        self.view.si.addHud()
        SIWindowShoppingManager.collect(spuCode, collected, stationCode) { _ in
//            self.view.si.dismissHud()
        }
    }
    
    /// 不喜欢
    /// - Parameter spuCode: spuCode
    func dislike(_ spuCode: String, _ cancel: Bool) {
        Tracker.track(properties: ["EventType": "Click",
                                   "Page": "逛店模式主页",
                                   "Component": "AI荐书主页—不感兴趣",
                                   "spuCode": spuCode,
                                   "rcmndId": viewModel.rcmndId ?? "",
                                   "rcmndReqId": viewModel.rcmndReqId ?? ""])
        if !SiSYPHEAuth.isSignIn {
            QLink.linkLogin(from: self)
            return
        }
//        view.si.addHud()
        viewModel.uninterested(spuCode, cancel)
    }
    
    /// 落位信息
    /// - Parameters:
    ///   - spuCode: spuCode
    func position(_ spuCode: String) {
        let mapPositionDTOModel = MapPositionDTO()
        mapPositionDTOModel.stationCode = stationCode
        mapPositionDTOModel.spuCode = spuCode
        // 跳转到店内找书界面，并且展示书籍信息
        FindBookViewController.gotoFindBookViewControllerWithBookInfo(posionModel: mapPositionDTOModel,
                                                                      hideBookDetailBtn: true,
                                                                      online: false)
    }
    
}
