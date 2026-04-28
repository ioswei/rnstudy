//
//  FindBookContentManageView.swift
//  SISYPHE
//
//  Created by sy.best on 2023/4/27.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightScreen

import UIKit


/// 当前显示的面板类型：主view，搜索，书籍信息。
enum FindBookContentShowType {
    case mainType
    case searchType
    case bookInfoType
}

enum FindPopShowType {
    case popMax //pop展示最高
    case popMid //pop展示中间
    case popMin //pop展示最低
}

/// 最大尺寸的Y值
private let MaxSizeTopY = 90.0

//MARK: - 门店找书 内容页
class FindBookContentManageView: UIView {

    /// 是否跳转到线上的商品详情
    var online: Bool = true
    
    /// 是否只显示书籍View
    var onlyShowBookInfoView = false
    
    /// 如果来自扫一扫, 返回的时候需要弹提示框
    var isTakeSweep: Bool = false

    /// 选择门店回调
    var selectShopBlock: ((StoreInfoModel) -> Void)?
    
    /// 选择图书回调
    var showBookInfoBlock: ((GoodsResultModel) -> Void)?
    
    /// 更新背景蒙版
    var updateCoverBackgroudViewBlock: ((FindPopShowType) -> Void)?
    
    /// 更新展示大小
    var updateDisplaySizeBlock: ((FindPopShowType) -> Void)?
    
    static let kMinBookInfoH: CGFloat = 124
    static let kMidBookInfoH: CGFloat = 287
    static let kMidNoBookH: CGFloat = 208
    static let kMapHomeBottom: CGFloat = 134.0
    
    var maxHeight = QHeightScreen - MaxSizeTopY
    var midHeight: CGFloat {
        get {
            if showType == .bookInfoType {
                return FindBookContentManageView.kMidBookInfoH
            }
            return FindBookContentManageView.kMidNoBookH
        }
    }
    var minHeight: CGFloat {
        get {
            if showType == .bookInfoType {
                // 只有图书信息view有最小高度
                return FindBookContentManageView.kMinBookInfoH
            }
            return midHeight
        }
    }
    
    /// 是否允许切换门店
    var useExchange: Bool = true {
        didSet {
            self.mainView.useExchange = useExchange
            self.searchView.useExchange = useExchange
        }
    }
    
    /// 站点编码
    var stationCode: String? {
        didSet {
            self.searchView.stationCode = stationCode
        }
    }
    
    /// 切换门店弹窗
    var shopView: SSFBookSelectShopView?
    
    /// 当前显示的面板类型：主view，搜索，搜索结果，书籍信息。
    var showType: FindBookContentShowType = .mainType {
        didSet {
            self.updateCoverBackgroudViewBlock?(.popMid)
        }
    }
    
    // 主View，和当前contentView同级。把mainView放在contentView里只是方便管理
    lazy var mainView =  FindBookMainView()
    
    /// 搜索View
    lazy var searchView =  FindBookSearchView().then {
        $0.isHidden = true
    }
    
    /// 假的搜索view，用于做动画
    var fakeSearchTextView = FindBookMainViewInputView().then {
        $0.layer.shadowColor = UIColor.clear.cgColor
        $0.layer.shadowOpacity = 0
        $0.layer.shadowOffset = CGSizeMake(0, 0)
        $0.layer.borderWidth = 0
    }
    /// 图书信息view
    lazy var bookInfoView = FindBookInfoView().then{
        $0.isHidden = true
        $0.backgroundColor = .white
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .clear
        
        initViews()
        bind()
    }
    
    
    func bind() {
        /// 点击搜索框 -- 跳转到搜索界面
        self.mainView.inputContentView.rx.tap().subscribe(onNext: { [weak self] in
            guard let self = self else { return }
            self.showSearchView()
        }).disposed(by: self.rx.disposeBag)
        
        // 点击热门查找 -- 跳转到搜索结果页面
        self.mainView.toSearchResultViewBlock = { [weak self] keywords in
            guard let self = self else { return }
            self.pushSearchResuld(keywords: keywords, animation: true)
        }
        
        //切换选择门店
        self.mainView.shopView.rx.tap().throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.showSelectShopView()
        }).disposed(by: self.rx.disposeBag)
        
        //切换选择门店
        self.searchView.shopBtn.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.showSelectShopView()
        }).disposed(by: self.rx.disposeBag)
        
        //切换选择门店
        self.searchView.shopNameLbl.rx.tap().throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.showSelectShopView()
        }).disposed(by: self.rx.disposeBag)
        
        // 搜索界面 -- 跳转到搜索结果页面
        self.searchView.toSearchResultViewBlock = {[weak self]  keywords in
            guard let self = self else { return }
            self.pushSearchResuld(keywords: keywords)
        }
        
        /// 回到主页
        self.searchView.closeView.rx.tapGesture().when(.recognized).throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            
            if self.searchView.searchResultView.isHidden == false {
                Tracker.track(event: SysAnalyticsVirtualStoreEventName.xxfgoodssearch_result_back.rawValue)
            }
            
            self.showMainView()
        }).disposed(by: self.rx.disposeBag)
        
        /// 搜索结果页面---》跳转到书籍详情
        self.searchView.searchResultView.didSelectedItemBlock = {[weak self] item in
            guard let self = self else { return }
            self.pushBookInfoView(spuCode: item.spuCode)
        }
    }
    
    func configBookInfoDetailAction() {
        /// 书籍详情界面---回到搜索结果页面
        self.bookInfoView.closeView.rx.tapGesture().when(.recognized).throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            if self.onlyShowBookInfoView {
                // 如果来自扫一扫, 返回的时候需要弹提示框
                if self.isTakeSweep {
                    let haveShow =  UserDefaults.standard.bool(forKey: KFindBookViewTakeSweepHaveShowKey)
                    if !haveShow {
                        UserDefaults.standard.set(true, forKey: KFindBookViewTakeSweepHaveShowKey)
                        let tipView = SSQRBookMapTipSheetView()
                        tipView.show()
                        tipView.dismissBlock = {
                            QLink.dismiss()
                        }
                    } else {
                        // 返回上页
                        QLink.dismiss()
                    }
                } else {
                    // 返回上一个界面
                    QLink.dismiss()
                }
            } else {
                // 返回搜索结果View
                self.bookInfoToSearchView()
            }
        }).disposed(by: self.rx.disposeBag)
        
        /// 跳转到商品详情界面
        self.bookInfoView.detailBtn.rx.tapGesture().when(.recognized).throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            guard let model = self.bookInfoView.model else { return }
            if online {
                let vcModel = GoodsLinkModel(spuType: model.spuType, spuCode: model.spuCode, sourcePage: "门店找书")
                QLink.linkGoodsVC(from: vcModel)
            } else {
                let vc = SIWSStronglyGoodsInfoVC()
                vc.spuCode =  model.spuCode
                vc.stationCode = self.stationCode ?? ""
                vc.sourcePage = "店内找书"
                QLink.link(vc)
            }
          
        }).disposed(by: self.rx.disposeBag)
        
        self.bookInfoView.titleView.rx.tapGesture().when(.recognized).throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            guard let model = self.bookInfoView.model else { return }
            if online {
                let vcModel = GoodsLinkModel(spuType: model.spuType, spuCode: model.spuCode, sourcePage: "门店找书")
                QLink.linkGoodsVC(from: vcModel)
            } else {
                let vc = SIWSStronglyGoodsInfoVC()
                vc.spuCode =  model.spuCode
                vc.stationCode = self.stationCode ?? ""
                vc.sourcePage = "店内找书"
                QLink.link(vc)
            }
          
        }).disposed(by: self.rx.disposeBag)
    }
    
    /// 跳转到书籍详情
    func pushBookInfoView(spuCode: String, showAnimation: Bool = true) {
        self.endEditing(true)
        // 获取spu简介信息
        QNetworking.request(BookDetailApi.spuConciseInfo(parameters: ["stationCode": stationCode ?? "", "spuCode": spuCode]).mapi) {[weak self] (model) in
            guard let self = self else { return }
            if model.code == .success {
                if let tempModel = model.transform(type: GoodsResultModel.self) {
                    self.bookInfoView.configModel(model: tempModel)
                    
                    self.showType = .bookInfoType
                    self.mainView.isHidden = true
                    if showAnimation {
                        self.displayMidSize()
                        self.showAnimationWithView(showView: self.bookInfoView)
                    }
                    DispatchQueue.main.asyncAfter(deadline: .now() + self.animationTime) {
                        self.showBookInfoBlock?(tempModel)
                    }
                } else {
                    QToast(message: model.message ?? "解析商品信息失败")
                }
            } else {
                QToast(message: model.message ?? "未获取到商品信息")
            }
        }
        
    }
    
    
    // 跳转到搜索结果View
    func pushSearchResuld(keywords: String, animation: Bool = false) {
        self.endEditing(true)
        searchView.inputField.text = keywords
        searchView.searchResultView.updateKeywords(keywords: keywords)
        
        if self.showType != .searchType {
            self.showType = .searchType
            
            if !animation {
                return
            }
            
            self.showSearchViewAnimation(keywords: keywords)
        }
    }
    
    
    func showSearchViewAnimation(keywords: String? = nil) {
        
        self.updateCoverBackgroudViewBlock?(.popMax)
        self.updateDisplaySizeBlock?(.popMax)
        
        self.searchView.isHidden = false
        
        self.superview?.addSubview(self.fakeSearchTextView)
        self.fakeSearchTextView.frame = mainView.inputContentView.frame
        self.fakeSearchTextView.y = self.mainView.inputContentView.y + self.mainView.y
        self.fakeSearchTextView.searchIcon.image = mainView.inputContentView.searchIcon.image
        self.fakeSearchTextView.placeLbl.x = searchView.inputField.frame.minX
        self.fakeSearchTextView.placeLbl.snp.remakeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalToSuperview().offset(36)
        }
        
        if let keywords = keywords {
            self.fakeSearchTextView.placeLbl.textColor = UIColor.adapterColor("#333333")
            self.fakeSearchTextView.placeLbl.text = keywords
        } else {
            self.fakeSearchTextView.placeLbl.textColor = UIColor.adapterColor("#999999")
            self.fakeSearchTextView.placeLbl.text = mainView.inputContentView.placeLbl.text
        }
        
        self.backgroundColor = .white
        self.alpha = 0
        self.transform = CGAffineTransform(translationX: 0, y: self.maxHeight-self.midHeight)
        
        self.subviews.forEach { subView in
            subView.alpha = 0
        }
        self.mainView.alpha = 0
        
        UIView.animate(withDuration: animationTime, delay: 0, options: UIView.AnimationOptions.curveEaseOut, animations: {
            
            self.alpha = 1
            self.transform = .identity
            self.fakeSearchTextView.y = self.y + self.searchView.inputContentView.y
            self.fakeSearchTextView.layer.cornerRadius = 20
            
            self.fakeSearchTextView.placeLbl.font = .xRegular(14)
            self.fakeSearchTextView.backgroundColor = UIColor.adapterColor("#f0f0f0")
            self.fakeSearchTextView.height = 36
        }) { _ in
            self.mainView.alpha = 1
            self.searchView.inputContentView.alpha = 1
        }
        
        UIView.animate(withDuration: animationTime, delay: animationTime * 3.0 / 4.0, options: UIView.AnimationOptions.curveEaseOut, animations: {
            self.subviews.forEach { subView in
                subView.alpha = 1
            }
            self.fakeSearchTextView.alpha = 0
        }) { _ in
            self.fakeSearchTextView.alpha = 1
            self.fakeSearchTextView.removeFromSuperview()
            self.backgroundColor = .clear
        }
    }
    
    /// 显示选择门店View
    func showSelectShopView() {
        if !self.useExchange {
            return
        }
        self.endEditing(true)
        self.shopView = SSFBookSelectShopView()
        self.shopView?.selectShopBlock = { [weak self] model in
            //选择了门店
            self?.selectShopBlock?(model)
        }
        self.shopView?.showType(type: .findBook)
    }
    
    func initViews() {
        self.transform = CGAffineTransform(translationX: 0, y: self.maxHeight)
        
        self.addGestureRecognizer(self.panGestureRecognizer)
        
        addSubviews([self.searchView, self.bookInfoView])
        
        self.searchView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 0))
        }
        
        self.bookInfoView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 0))
        }
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        self.si.roundCorners([.topLeft,.topRight], radius: 12)
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    private lazy var panGestureRecognizer: UIPanGestureRecognizer = {
        let gestureRecognize = UIPanGestureRecognizer(target: self, action: #selector(interactiveDismiss(_:)))
        gestureRecognize.delegate = self
        return gestureRecognize
    }()
    
    var beginOffsetY = 0.0
    /// 移动手势
    /// - Parameter gestureRecognizer: 手势
    @objc func interactiveDismiss(_ gestureRecognizer: UIPanGestureRecognizer) {
        let translateOffsetY = gestureRecognizer.translation(in: self).y
        switch gestureRecognizer.state {
        case .began:
            beginOffsetY = self.y - MaxSizeTopY
        case .changed:
            self.transform.ty = min(max(0, translateOffsetY + beginOffsetY), QHeightScreen - self.minHeight - MaxSizeTopY)
        case .ended, .cancelled, .failed:
            let midOffsetY = QHeightScreen - midHeight
            if translateOffsetY > 0 {
                // 向下划动
                if self.showType == .searchType {
                    self.showMainView()
                } else {
                    if self.y >= midOffsetY {
                        self.displayMinSize()
                    } else {
                        self.displayMidSize()
                    }
                }
            } else {
                // 向上滑动
                if self.y >= midOffsetY {
                    if self.showType == .searchType {
                        self.showMainView()
                    } else {
                        self.displayMidSize()
                    }
                } else {
                    self.displayMaxSize()
                }
            }
        default:
            break
        }
    }
    
    // 显示主View
    func showMainView() {
        self.showType = .mainType
        self.mainView.isHidden = false
        
        self.updateCoverBackgroudViewBlock?(.popMax)
        self.updateDisplaySizeBlock?(.popMax)
        
        self.hideSearchView()
    }
    // 显示搜索view
    func showSearchView() {
        self.showType = .searchType
        
        self.showSearchViewAnimation()
        
        // 清空联系词和搜索内容
        self.searchView.inputField.text = nil
        self.searchView.list = []
        self.searchView.searchAction()
        self.searchView.searchResultView.isHidden = true
        DispatchQueue.main.asyncAfter(deadline: .now() + animationTime) {
            self.searchView.inputField.becomeFirstResponder()
        }
    }
    
    /// 隐藏搜索View
    func hideSearchView() {
        
        self.superview?.addSubview(self.fakeSearchTextView)
        self.fakeSearchTextView.y = self.y + self.searchView.inputContentView.y
        
        self.fakeSearchTextView.searchIcon.image = mainView.inputContentView.searchIcon.image
        self.fakeSearchTextView.placeLbl.snp.remakeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalToSuperview().offset(40)
        }
        
        self.fakeSearchTextView.placeLbl.text = "你想在这家店内找哪本书？"
        self.fakeSearchTextView.placeLbl.textColor = .adapterColor("#7A7A7A")
        self.fakeSearchTextView.placeLbl.font = .xMedium(18)
        
        self.backgroundColor = .white
        
        self.subviews.forEach { subView in
            subView.alpha = 0
        }
        self.mainView.isHidden = false
        self.mainView.alpha = 0
        UIView.animate(withDuration: animationTime, delay: 0, options: UIView.AnimationOptions.curveEaseOut, animations: {
            self.alpha = 0
            self.transform = CGAffineTransform(translationX: 0, y: self.maxHeight-self.midHeight)
            self.fakeSearchTextView.y = self.mainView.inputContentView.y + self.mainView.y
            self.fakeSearchTextView.layer.cornerRadius = 8
            
            self.fakeSearchTextView.backgroundColor = UIColor.white
            self.fakeSearchTextView.height = 56
        }) { _ in
            self.subviews.forEach { subView in
                subView.alpha = 1
            }
            self.alpha = 1
            self.transform = CGAffineTransform(translationX: 0, y: self.maxHeight)
            self.backgroundColor = .clear
            self.isHidden = false
        }
        
        UIView.animate(withDuration: animationTime, delay: animationTime * 3.0 / 4.0, options: UIView.AnimationOptions.curveEaseOut, animations: {
            self.fakeSearchTextView.alpha = 0
            self.mainView.alpha = 1
        }) { _ in
            self.fakeSearchTextView.alpha = 1
            self.fakeSearchTextView.removeFromSuperview()
        }
    }
    
    /// 从图书详情到搜索界面
    func bookInfoToSearchView() {
        self.showType = .searchType
        
        /// 创建一个假的图书详情ImageView用于过度动画
        let fakeImageView = UIImageView()
        fakeImageView.image = self.bookInfoView.si.asImage()
        fakeImageView.frame = self.frame
        fakeImageView.frame.origin.x += self.transform.tx
        fakeImageView.si.roundCorners([.topLeft, .topRight], radius: 2, borderColor: UIColor.xBlack(0.2), lineWidth: 1)
        self.superview?.addSubview(fakeImageView)
        self.hideFakeImageView(hideView: fakeImageView)
        
        self.displayMaxSize()
        self.bookInfoView.isHidden = true
        self.bookInfoView.transform = .identity        
    }
    
    private let animationTime = 0.3
    /// 隐藏动画
    func hideFakeImageView(hideView: UIView) {
        UIView.animateKeyframes(withDuration: animationTime*2, delay: 0, animations: {
            hideView.transform = CGAffineTransform(translationX: 0, y: self.maxHeight)
        }) { _ in
            hideView.removeFromSuperview()
        }
    }
    
    /// 显示动画
    func showAnimationWithView(showView: UIView) {
        showView.isHidden = false
        showView.transform = CGAffineTransform(translationX: 0, y: self.maxHeight)
        
        UIView.animateKeyframes(withDuration: animationTime, delay: 0, animations: {
            showView.transform = .identity
        })
    }
    
    
    /// 显示最大尺寸
    @objc func displayMaxSize() {
        self.updateCoverBackgroudViewBlock?(.popMax)
        self.updateDisplaySizeBlock?(.popMax)
        
        if self.transform == .identity {
            return
        }
        
        UIView.animate(withDuration: animationTime, delay: 0, options: UIView.AnimationOptions.curveEaseOut, animations: {
            self.transform = .identity
        })
    }
    
    /// 显示中等尺寸
    func displayMidSize() {
        self.updateCoverBackgroudViewBlock?(.popMid)
        self.updateDisplaySizeBlock?(.popMid)
        
        UIView.animateKeyframes(withDuration: animationTime, delay: 0, animations: {
            self.transform = CGAffineTransform(translationX: 0, y: self.maxHeight-self.midHeight)
        })
    }
    
    /// 显示最小尺寸
    func displayMinSize() {
        self.updateCoverBackgroudViewBlock?(.popMin)
        self.updateDisplaySizeBlock?(.popMin)
        
        if self.transform == CGAffineTransform(translationX: 0, y: self.maxHeight-self.minHeight) {
            return
        }
        
        UIView.animateKeyframes(withDuration: animationTime, delay: 0, options: [.calculationModeLinear], animations: {
            self.transform = CGAffineTransform(translationX: 0, y: self.maxHeight-self.minHeight)
        })
    }
}

extension FindBookContentManageView: UIGestureRecognizerDelegate {
    
    override func gestureRecognizerShouldBegin(_ gestureRecognizer: UIGestureRecognizer) -> Bool {
        if self.showType == .mainType {
            // 主界面不允许滑动
            return false
        }
        self.endEditing(true)
        if gestureRecognizer == self.panGestureRecognizer {
            return gestureRecognizer.location(in: self).y > 0
        }
        return true
    }
    
}
