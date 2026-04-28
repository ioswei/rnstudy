//
//  NewThemeListVC.swift
//  SISYPHE
//
//  Created by 张传海 on 2023/5/16.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.MainScheduler
import class RxSwift.Observable
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import class SiSYPHEBase.DebugLogTool
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen

import UIKit


class NewThemeListVC: SBaseViewController {
    
    lazy var leftLayout = UICollectionViewFlowLayout().then { layout in
        layout.minimumLineSpacing = 0
        layout.minimumInteritemSpacing = 0
        layout.itemSize = CGSize(width: 112.fit, height: 162.fit)
    }
    
    lazy var rightLayout = UICollectionViewFlowLayout().then { layout in
        layout.minimumLineSpacing = 0
        layout.minimumInteritemSpacing = 0
        layout.estimatedItemSize = CGSize(width: QWidthScreen, height: 161)
    }
    
    lazy var collectionView: UICollectionView = {
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: leftLayout)
        collectionView.backgroundColor = .clear
        collectionView.showsVerticalScrollIndicator = false
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.register(supplementaryViewOfKind: UICollectionView.elementKindSectionFooter, withClass: NewMyThemeUpdateFooter.self)
        collectionView.register(cellWithClass: NewThemeListCell.self)
        collectionView.register(cellWithClass: NewThemeListCoverCell.self)
        collectionView.alwaysBounceVertical = true
        collectionView.accessibilityValue = kContentListValue
        collectionView.addEmptyDataSet(collectionView)
        return collectionView
    }()
    
    lazy var oneCollectionView: UICollectionView = {
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: rightLayout)
        collectionView.backgroundColor = .clear
        collectionView.showsVerticalScrollIndicator = false
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.register(supplementaryViewOfKind: UICollectionView.elementKindSectionFooter, withClass: NewMyThemeUpdateFooter.self)
        collectionView.register(cellWithClass: NewThemeListCell.self)
        collectionView.register(cellWithClass: NewThemeListCoverCell.self)
        collectionView.alwaysBounceVertical = true
        collectionView.accessibilityValue = kContentListValue
        collectionView.isHidden = true
        collectionView.addEmptyDataSet(collectionView)
        return collectionView
    }()
    
    /// 订阅按钮
    lazy var bookBt = NoHighlightButton().then { button in
        button.setTitle("订阅", for: .normal)
        button.setTitleColor(.white, for: .normal)
        button.setTitle("已订阅", for: .selected)
        button.setTitleColor(.x7A7A7A, for: .selected)
        button.setImage(R.image.theme_add(), for: .normal)
        button.setImage(R.image.theme_true(), for: .selected)
        button.titleLabel?.font = .xMedium(13)
        button.si.viewRadius(3)
        button.backgroundColor = .x046626
        button.si.imagePosition(at: .left, space: 4)
    }
    
    /// 书本数量
    lazy var countLbl = UILabel().then { label in
        label.text = "0 本"
        label.textColor = .x7A7A7A
        label.font = .xRegular(14)
    }
    
    /// 排序筛选
    lazy var sortBt: FilterButton = {
        let filterButton = FilterButton()
        filterButton.setTitle("推荐排序", for: .normal)
        filterButton.adjustsImageWhenHighlighted = false
        filterButton.setTitleColor(UIColor.adapterColor("#D7A462"), for: .normal)
        filterButton.setTitleColor(UIColor.adapterColor("#D7A462"), for: .selected)
        filterButton.setImage(R.image.icon_filter()?.si.imageWithTintColor(color: UIColor.adapterColor("#D7A462")), for: .normal)
        filterButton.setImage(R.image.icon_filter()?.si.imageWithTintColor(color: UIColor.adapterColor("#D7A462")), for: .selected)
        filterButton.titleLabel?.font = .xRegular(14)
        return filterButton
    }()
    
    /// 列表样式 多个 图片
    lazy var moreBt = NoHighlightButton().then { button in
        button.setImage(R.image.theme_more_list()?.si.imageWithTintColor(color: .x666666), for: .normal)
        button.setImage(R.image.theme_more_list()?.si.imageWithTintColor(color: .black), for: .selected)
        button.si.setEnlargeEdge(top: 6, bottom: 6, left: 15, right: 15)
        button.isSelected = true
    }
    
    /// 列表样式 单条 详细
    lazy var oneBt = NoHighlightButton().then { button in
        button.setImage(R.image.theme_one_list()?.si.imageWithTintColor(color: .x666666), for: .normal)
        button.setImage(R.image.theme_one_list()?.si.imageWithTintColor(color: .black), for: .selected)
        button.isSelected = false
        button.si.setEnlargeEdge(top: 6, bottom: 6, left: 15, right: 15)
    }
    
    lazy var styleContentView = UIView().then { view in
        view.si.viewRadius(12.fit)
        view.backgroundColor = .xF0F0F0
    }
    
    lazy var currentStyleView = UIView().then { view in
        view.si.viewRadius(11.fit)
        view.backgroundColor = .white
    }
    
    lazy var topBackView = UIView().then { view in
        view.backgroundColor = .white
    }
    
    private lazy var filterPopView: FilterCurveEaseInView = {
        let filterView = FilterCurveEaseInView()
        filterView.type = FilterCurveEaseInViewType.light
        let contentView = FilterCurveDefaultSortView(frame: .zero)
        filterView.contentView = contentView
        contentView.model(from: rankDetailTimeArray)
        filterView.contentSize = CGSize(width: 120, height: CGFloat(rankDetailTimeArray.count*29+20))
        return filterView
    }()
    
    private lazy var rankDetailTimeArray:[String] = {
        return ["推荐排序",
                "销量由高到低",
                "出版日期排序"]
    }()
    
    /// 排序筛选选择
    private var filterSortSelectIndex = 0
    
    var layer:CAShapeLayer = CAShapeLayer()
    
    var beganPoint: CGPoint!
    
    var gradient = CAGradientLayer()
    var shaperMask = CAShapeLayer()
    
    /// 底部下一主题提示
    lazy var bottomNextView = NewThemeNextBottomView().then { view in
        view.backgroundColor = .clear
        view.isHidden = true
    }
    
    /// UI Model
    lazy var viewModel = ThemeDetailViewModel()
    
    /// 搜索等跳转
    var tagCode: String? {
        didSet{
            viewModel.tagCode = tagCode ?? ""
        }
    }
    
    /// 当前-主题树进入
    var model: NewThemeModel? {
        didSet{
            viewModel.tagCode = model?.categoryCode ?? ""
        }
    }
    
    /// 同级主题
    var themeModels = [NewThemeModel]() {
        didSet{
            let index = themeModels.firstIndex { item in
                return model?.categoryCode == item.categoryCode
            } ?? 0
            currentTheme = index
        }
    }
    
    /// 当前主题 在 同级中的位置
    var currentTheme: Int = 0 {
        didSet{
            //已是最后一位
            if currentTheme == themeModels.count {
                currentTheme = 0
            }
            bottomNextView.titleLbl.text = themeModels[currentTheme].categoryName
        }
    }
    
    /// 是否显示下一个主题名
    var isShowNextTheme: Bool = false
    /// 是否开始加载下一个主题
    var isLoadNextTheme: Bool = false
    /// 返回时 是否提示订阅
    var isPopShowBookTip: Bool = false
    
    override func viewDidLoad() {
        super.viewDidLoad()
        
        view.backgroundColor = .xF0F0F0
        viewLayouts()
        bind()
    }
    
    func viewLayouts() {
        customNavBarView.addSubview(bookBt)
        bookBt.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 63.fit, height: 22.fit))
            make.right.equalToSuperview().inset(17)
            make.centerY.equalTo(customNavBarView.titleLabel)
        }
        
        view.addSubviews([countLbl,sortBt,styleContentView,collectionView,topBackView])
        view.sendSubviewToBack(topBackView)
        topBackView.snp.makeConstraints { make in
            make.width.equalToSuperview()
            make.top.equalTo(customNavBarView.snp.bottom)
            make.height.equalTo(48)
        }
        
        styleContentView.addSubviews([currentStyleView,moreBt,oneBt])
        countLbl.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalToSuperview().offset(NavBarHeight-9)
        }
        
        sortBt.snp.makeConstraints { make in
            make.right.equalToSuperview().inset(16)
            make.top.equalToSuperview().offset(NavBarHeight+15)
            make.height.equalTo(20.fit)
        }
        
        collectionView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: NavBarHeight+48, left: 0, bottom: 0, right: 0))
        }
        
        view.addSubview(oneCollectionView)
        oneCollectionView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: NavBarHeight+48, left: 0, bottom: 0, right: 0))
        }
        
        styleContentView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 87.fit, height: 24.fit))
            make.left.equalToSuperview().offset(16)
            make.centerY.equalTo(sortBt)
        }
        
        moreBt.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 18.fit, height: 18.fit))
            make.centerY.equalToSuperview()
            make.left.equalToSuperview().offset(13.fit)
        }
        
        oneBt.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 18.fit, height: 18.fit))
            make.centerY.equalToSuperview()
            make.right.equalToSuperview().inset(13.fit)
        }
        
        styleContentView.sendSubviewToBack(currentStyleView)
        currentStyleView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 44.fit, height: 22.fit))
            make.centerY.equalToSuperview()
            make.left.equalToSuperview().offset(1.fit)
        }
        
        view.addSubview(bottomNextView)
        bottomNextView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.width.equalTo(QWidthScreen)
            make.top.equalTo(QHeightScreen)
        }
    }
    
    ///绑定事件
    func bind() {
        collectionView.si.addPullToRefresh { [weak self] in
            //刷新
            guard let `self` = self else { return }
            self.viewModel.detailListNet(isLoadMore: false)
            self.isPopShowBookTip = true
            self.removeLoadNextTheme()
        }
        
        collectionView.si.addInfiniteScrolling(100) { [weak self] in
            //上拉加载
            guard let `self` = self else { return }
            self.viewModel.detailListNet(isLoadMore: true)
            self.isPopShowBookTip = true
        }
        
        collectionView.emptyTapBlock = { [weak self] in
            guard let `self` = self else { return }
            self.viewModel.detailListNet(isLoadMore: false)
            self.isPopShowBookTip = true
            self.removeLoadNextTheme()
        }
        
        oneCollectionView.si.addPullToRefresh { [weak self] in
            //刷新
            guard let `self` = self else { return }
            self.viewModel.detailListNet(isLoadMore: false)
            self.isPopShowBookTip = true
            self.removeLoadNextTheme()
        }
        
        oneCollectionView.si.addInfiniteScrolling(100) { [weak self] in
            //上拉加载
            guard let `self` = self else { return }
            self.viewModel.detailListNet(isLoadMore: true)
            self.isPopShowBookTip = true
        }
        
        oneCollectionView.emptyTapBlock = { [weak self] in
            guard let `self` = self else { return }
            self.viewModel.detailListNet(isLoadMore: false)
            self.isPopShowBookTip = true
            self.removeLoadNextTheme()
        }
        
        //订阅按钮
        bookBt.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] (_) in
            guard let `self` = self else { return }
            if !self.bookBt.isSelected {
                self.bookingTheme()
            } else {
                self.cancelBookingSureAlert()
            }
        }).disposed(by: self.rx.disposeBag)
        moreBt.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] (_) in
            guard let `self` = self else { return }
            //获取切换后跳转位置
            self.toggleListStyle(style: 1)
        }).disposed(by: self.rx.disposeBag)
        oneBt.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] (_) in
            guard let `self` = self else { return }
            self.toggleListStyle(style: 2)
            self.isPopShowBookTip = true
        }).disposed(by: self.rx.disposeBag)
        sortBt.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] (_) in
            guard let `self` = self else { return }
            self.sortScreenAlert()
        }).disposed(by: self.rx.disposeBag)
        
        if let contentView = self.filterPopView.contentView as? FilterCurveDefaultSortView {
            contentView.selectAccomplishBlock = {[weak self] (index)in
                guard let `self` = self else { return }
                self.filterPopView.dismiss()
                self.filterSortSelectIndex = index
                self.sortBt.setTitle(self.rankDetailTimeArray[index], for: .normal)
                self.viewModel.type = ThemeDetailSortType(rawValue: index) ?? .normal
                self.collectionView.setContentOffset(CGPoint(x: 0, y: 0), animated: false)
                self.oneCollectionView.setContentOffset(CGPoint(x: 0, y: 0), animated: false)
                self.viewModel.detailListNet()
                self.isPopShowBookTip = true
            }
        }
        
        self.viewModel.detailHeaderRelay.asDriver().skip(1).drive(onNext: { [weak self](model) in
            guard let self = self else { return }
            self.customTitle = model.tagName
            self.countLbl.text = "\(model.amount) 本"
            self.bookBt.isSelected = model.subscribe
            if model.subscribe {
                self.bookBt.backgroundColor = .clear
                self.bookBt.si.boderColor(.x999999, boderWidth: 1)
            } else {
                self.bookBt.backgroundColor = .x046626
                self.bookBt.si.boderColor(.x999999, boderWidth: 0)
            }
            if self.model != nil {
                self.currentTheme += 1
            }
        }).disposed(by: rx.disposeBag)
        
        self.viewModel.dataListRelay.asDriver().skip(1).drive(onNext: { [weak self](modelList) in
            guard let `self` = self else { return }
            self.bottomNextView.isHidden = true
            self.gradient.removeFromSuperlayer()
            self.collectionView.si.reloadData()
            self.oneCollectionView.si.reloadData()
            if self.isLoadNextTheme {
                self.isLoadNextTheme = false
                //刷新后滚动到第一条
                self.collectionView.scrollToItem(at: IndexPath(row: 0, section: self.viewModel.newUpdateListRelay.value.isEmpty ? 1 : 0), at: .centeredVertically, animated: false)
                self.oneCollectionView.scrollToItem(at: IndexPath(row: 0, section: self.viewModel.newUpdateListRelay.value.isEmpty ? 1 : 0), at: .centeredVertically, animated: false)
            }
        }).disposed(by: rx.disposeBag)
        
        self.viewModel.refreshStatus.asObservable().subscribe(
            onNext: { [weak self] (status) in
                guard let `self` = self else { return }
                self.removeLoadNextTheme()
                switch status {
                case .endHeaderRefresh:
                    self.collectionView.si.closeLoading()
                    self.collectionView.si.closeLoading(false, false)
                    
                    self.oneCollectionView.si.closeLoading()
                    self.oneCollectionView.si.closeLoading(false, false)
                    break
                case .endFooterRefresh:
                    self.collectionView.si.closeLoading()
                    self.oneCollectionView.si.closeLoading()
                    break
                case .noMoreData:
                    self.collectionView.si.closeLoading(true, false)
                    self.oneCollectionView.si.closeLoading(true, false)
                    if self.model != nil {
                        //如果是主题树 进入
                        self.loadNextThemeRingAnimation()
                        self.isShowNextTheme = true
                    }
                    break
                default:
                    break
                }
            }
        ).disposed(by: rx.disposeBag)
        
        self.viewModel.resultObject.subscribe(onNext: { [weak self] action in
            switch action {
            case .failed:
                self?.oneCollectionView.si.reloadData(.faild)
                self?.collectionView.si.reloadData(.faild)
            case .lost:
                self?.oneCollectionView.si.reloadData(.lost)
                self?.collectionView.si.reloadData(.lost)
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)
        
        viewModel.loadHeaderNet()
        viewModel.detailListNet()
        
    }
    
    override func baseLoginSucessDataRefresh() {
        super.baseLoginSucessDataRefresh()
        viewModel.loadHeaderNet()
    }
    
    //加载下一个主题 上拉效果
    func loadNextThemeRingAnimation() {
        gradient.frame = CGRect(x: 0, y: QHeightScreen-100, width: QWidthScreen, height: 100)
        gradient.colors = [UIColor(0xc7c7c7).cgColor,UIColor.xF0F0F0.cgColor,UIColor.xF0F0F0.cgColor]
        gradient.startPoint = CGPoint(x: 0.5, y: 0)
        gradient.endPoint = CGPoint(x: 0.5, y: 1)
        gradient.locations = [0,0.5,1]
        let path = UIBezierPath()
        path.move(to: CGPoint(x: -200, y: QHeightScreen))
        path.addQuadCurve(to: CGPoint(x: QWidthScreen+200, y:  QHeightScreen), controlPoint: CGPoint(x: QWidthScreen/2.0, y:  QHeightScreen - 100 * 2))
        layer.path = path.cgPath
        gradient.zPosition = -1
        gradient.mask = layer
        view.layer.addSublayer(gradient)
        
    }
    
    //移除 加载下一个主题效果
    func removeLoadNextTheme() {
        isShowNextTheme = false
        gradient.removeFromSuperlayer()
    }
    
    //切换列表样式 1封面 2详细列表
    func toggleListStyle(style: Int) {
        
        if style == 1 {
            styleContentView.layoutIfNeeded()
            UIView.animate(withDuration: 0.3) {
                self.currentStyleView.snp.remakeConstraints { make in
                    make.size.equalTo(CGSize(width: 44.fit, height: 22.fit))
                    make.centerY.equalToSuperview()
                    make.left.equalToSuperview().offset(1.fit)
                }
                self.styleContentView.layoutIfNeeded()
            }
            moreBt.isSelected = true
            oneBt.isSelected = false
            collectionView.isHidden = false
            oneCollectionView.isHidden = true
            let offsetY = oneCollectionView.contentOffset.y + 20
            let cellPoint = CGPoint(x: 50.0, y: offsetY)
            let cellIndex = oneCollectionView.indexPathForItem(at: cellPoint)
            if cellIndex?.row ?? 0 > 3 {
                collectionView.scrollToItem(at: cellIndex ?? IndexPath(row: 0, section: 0), at: .top, animated: true)
            }
        } else {
            styleContentView.layoutIfNeeded()
            UIView.animate(withDuration: 0.3) {
                self.currentStyleView.snp.remakeConstraints { make in
                    make.size.equalTo(CGSize(width: 44.fit, height: 22.fit))
                    make.centerY.equalToSuperview()
                    make.right.equalToSuperview().inset(1.fit)
                }
                self.styleContentView.layoutIfNeeded()
            }
            moreBt.isSelected = false
            oneBt.isSelected = true
            collectionView.isHidden = true
            oneCollectionView.isHidden = false
            let offsetY = collectionView.contentOffset.y + 20
            let cellPoint = CGPoint(x: 50.0, y: offsetY)
            let cellIndex = collectionView.indexPathForItem(at: cellPoint)
            if cellIndex?.row ?? 0 > 2 {
                oneCollectionView.scrollToItem(at: cellIndex ?? IndexPath(row: 0, section: 0), at: .top, animated: true)
            }
            
        }
        
    }
    
    //订阅主题事件
    func bookingTheme() {
        if !SiSYPHEAuth.isSignIn {
            QLink.linkLogin()
            return
        }
        viewModel.bookingTheme()
    }
    
    //订阅确认
    func bookingSureAlert() {
        
        let p = NSMutableParagraphStyle.init()
        p.lineSpacing = (22 - UIFont.xRegular(14).lineHeight)
        
        let alertView = CommonAlertView(title: "主题订阅", message: "1")
        let attMessage = NSMutableAttributedString(string: "主题内有新书加入时会通知你。\n", attributes: [.foregroundColor:UIColor.x7A7A7A,.font:UIFont.xLight(14)])
        let attMessageSecond = NSMutableAttributedString(string: "你想订阅吗？", attributes: [.foregroundColor:UIColor.x7A7A7A,.font:UIFont.xRegular(14)])
        let themeTitle = NSMutableAttributedString(string: "「\(customTitle ?? "")」", attributes: [.foregroundColor:UIColor.x333333,.font:UIFont.xRegular(14)])
        attMessageSecond.insert(themeTitle, at: attMessageSecond.length-2)
        attMessage.append(attMessageSecond)
        attMessage.addAttribute(.paragraphStyle, value: p, range: NSRange(location: 0, length: attMessage.length))
        
        let cancelAction = CommonAlertAction(title: "退出",
                                             type: .cancel) { [weak self] in
            guard let `self` = self else { return }
            self.leftAction()
        }
        let confirmAction = CommonAlertAction(title: "订阅") { [weak self] in
            guard let `self` = self else { return }
            self.viewModel.bookingTheme()
        }
        alertView.actions = [cancelAction, confirmAction]
        alertView.show()
        alertView.messageAttributedString = attMessage
    }
    
    //取消订阅确认
    func cancelBookingSureAlert() {
        CommonAlertView.exp_show("确定不订阅该主题了吗？", nil, "取消", "确定") { confirm in
            if confirm {
                self.viewModel.cancelBookingTheme()
            }
        }
    }
    
    //排序筛选
    func sortScreenAlert() {
        let rect = sortBt.frame
        self.filterPopView.ponit = CGPoint(x: rect.minX + rect.width/2, y: rect.minY + rect.height + 16)
        if let contentView = self.filterPopView.contentView as? FilterCurveDefaultSortView {
            contentView.selectIndex = self.filterSortSelectIndex
        }
        self.filterPopView.show()
    }
    
    //返回上页
    override func leftAction() {
        let indexNumber = QData.cache.string(forKey: QKeys.themeFindBookFirstIn.rawValue).int ?? 0
        if indexNumber == 1 {
            isPopShowBookTip = false
        }
        if isPopShowBookTip && !viewModel.detailHeaderRelay.value.subscribe {
            QData.cache.set(string: "1", forKey: QKeys.themeFindBookFirstIn.rawValue)
            bookingSureAlert()
        } else {
            super.leftAction()
        }
    }
    
}

extension NewThemeListVC: UIScrollViewDelegate {
    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        //判断是否最后一页
        if model == nil || self.viewModel.refreshStatus.value != QZHRefreshStatus.noMoreData {
            return
        }
        if scrollView.contentOffset.y > scrollView.contentSize.height - scrollView.height && scrollView.contentOffset.y > 0 || scrollView.contentSize.height < scrollView.height && scrollView.contentOffset.y > 0 {
            let currentPoint = scrollView.contentOffset
            var pointY = currentPoint.y - scrollView.contentSize.height + scrollView.height
            if scrollView.contentSize.height < scrollView.height {
                pointY = currentPoint.y
            }
            //如果y轴移动的距离大于100就让他等于100，不让无限拉伸
            if pointY > 100 {
                pointY = 100
                isLoadNextTheme = true
            }else{
                pointY = currentPoint.y - scrollView.contentSize.height + scrollView.height
                if scrollView.contentSize.height < scrollView.height {
                    pointY = currentPoint.y
                }
            }
            
            let path = UIBezierPath()
            path.move(to: CGPoint(x: -200, y: 100))
            path.addQuadCurve(to: CGPoint(x: QWidthScreen+200, y:  100), controlPoint: CGPoint(x: QWidthScreen/2.0, y:  100 - pointY * 2))
            //            gradient.frame = path.bounds
            layer.path = path.cgPath
            bottomNextView.transform = CGAffineTransform(translationX: 0, y: -pointY)
            bottomNextView.isHidden = !isShowNextTheme
        } else {
            let path = UIBezierPath()
            //            gradient.frame = path.bounds
            layer.path = path.cgPath
            bottomNextView.isHidden = true
        }
    }
    
    func scrollViewDidEndDragging(_ scrollView: UIScrollView, willDecelerate decelerate: Bool) {
        
        if model == nil || self.viewModel.refreshStatus.value != QZHRefreshStatus.noMoreData {
            return
        }
        
        let currentPoint = scrollView.contentOffset
        var pointY = currentPoint.y - scrollView.contentSize.height + scrollView.height
        if scrollView.contentSize.height < scrollView.height {
            pointY = currentPoint.y
        }
        if pointY >= 100 {
            DebugLogTool.sprint("--------加载下一个主题--------")
            model = themeModels[currentTheme]
            viewModel.loadHeaderNet()
            viewModel.detailListNet()
        }
    }
    
    
    
    //加入购物车
    func showSKUSelectionView(_ model: GoodsResultModel) {
        //        if let lifeModel = model.lifeModel {
        //            SKUComponent.show(from: nil, lifeModel: lifeModel, actionStyle: .cart)
        //        } else {
        //            SKUComponent.show(from: nil, spuCode: model.spuCode, actionStyle: .cart, lifeModelLoaded: { loadLifeModel in
        //                model.lifeModel = loadLifeModel
        //            })
        //        }
        let snapshotModel = SKUInfoModel()
        snapshotModel.spuName = model.appShowName
        snapshotModel.imgUrl = model.appImgUrl ?? ""
        snapshotModel.salePrice = "\(model.salePrice)"
        snapshotModel.authorName = model.authorDisplayText
        snapshotModel.pressName = model.pressDisplayText
        snapshotModel.spuType = model.spuType
        SKUSheet.show(spuCode: model.spuCode,
                      usageChannel: .CART,
                      snapshotModel: snapshotModel)
    }
    
}


extension NewThemeListVC: UICollectionViewDelegateFlowLayout, UICollectionViewDataSource {
    func numberOfSections(in collectionView: UICollectionView) -> Int {
        if viewModel.newUpdateListRelay.value.count == 0 && viewModel.dataListRelay.value.count == 0 {
            return 0
        }
        return 2
    }
    
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        if section == 0 {
            return viewModel.newUpdateListRelay.value.count
        } else {
            return viewModel.dataListRelay.value.count
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, insetForSectionAt section: Int) -> UIEdgeInsets {
        if section == 0 {
            return collectionView == oneCollectionView ? UIEdgeInsets.init(top: 12, left: 0, bottom: 0, right: 0) : UIEdgeInsets.init(top: 17, left: 19.5, bottom: 0, right: 19.5)
        } else {
            return collectionView == oneCollectionView ? UIEdgeInsets.init(top: 0, left: 0, bottom: 0, right: 0) : UIEdgeInsets.init(top: 0, left: 19.5, bottom: 0, right: 19.5)
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        if collectionView == oneCollectionView {
            let cell = collectionView.dequeueReusableCell(withClass: NewThemeListCell.self, for: indexPath)
            if indexPath.section == 0 {
                cell.model = viewModel.newUpdateListRelay.value[indexPath.row]
            } else {
                cell.model = viewModel.dataListRelay.value[indexPath.row]
            }
            cell.addCartFunction = { [weak self] goodsModel in
                if let goods = goodsModel as? GoodsResultModel {
                    self?.showSKUSelectionView(goods)
                }
            }
            return cell
        } else {
            let cell = collectionView.dequeueReusableCell(withClass: NewThemeListCoverCell.self, for: indexPath)
            if indexPath.section == 0 {
                cell.configData(model: viewModel.newUpdateListRelay.value[indexPath.row])
            } else {
                cell.configData(model: viewModel.dataListRelay.value[indexPath.row])
            }
            return cell
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, viewForSupplementaryElementOfKind kind: String, at indexPath: IndexPath) -> UICollectionReusableView {
        if kind == UICollectionView.elementKindSectionFooter && indexPath.section == 0 {
            if viewModel.newUpdateListRelay.value.count > 0 {
                let footer = collectionView.dequeueReusableSupplementaryView(ofKind: kind, withClass: NewMyThemeUpdateFooter.self, for: indexPath)
                return footer
            }
        }
        return UICollectionReusableView()
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, referenceSizeForFooterInSection section: Int) -> CGSize {
        return section == 0 && viewModel.newUpdateListRelay.value.count > 0 ? CGSize(width: QWidthScreen, height: 80) : .zero
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        isPopShowBookTip = true
        let model = indexPath.section == 0 ? viewModel.newUpdateListRelay.value[indexPath.row] : viewModel.dataListRelay.value[indexPath.row]
        let vcModel = GoodsLinkModel(spuType: model.spuType, spuCode: model.spuCode, sourcePage: "主题商品列表页")
        QLink.linkGoodsVC(from: vcModel)
    }
    
}

//MARK: - 底部上拉查看下一个主题
class NewThemeNextBottomView: UIView {
    
    /// 头部描述
    lazy var topDesc = NoHighlightButton().then { button in
        button.setTitle("上滑继续看下一主题", for: .normal)
        button.setTitleColor(.x7A7A7A, for: .normal)
        button.setImage(R.image.theme_bottom_top(), for: .normal)
        button.titleLabel?.font = .xRegular(11)
    }
    
    lazy var titleLbl = UILabel().then { label in
        label.textColor = .x333333
        label.textAlignment = .center
        label.font = .sBold(16)
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        initViews()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func initViews() {
        addSubviews([topDesc,titleLbl])
        topDesc.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalToSuperview().offset(11)
        }
        
        titleLbl.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(topDesc.snp.bottom).offset(8)
        }
    }
    
}
