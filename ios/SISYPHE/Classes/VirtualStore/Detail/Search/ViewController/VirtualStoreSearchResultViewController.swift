//
//  VirtualStoreSearchResultViewController.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/3/15.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen

import UIKit
import JXSegmentedView


/// 来源
enum SourceType {
    case findBook,noUseFindBook,other
}

class VirtualStoreSearchResultViewController: SBaseViewController {
    var searchViewModel: StoreSearchViewModel = StoreSearchViewModel()
    var isShowResult: Bool = false
    
    /// 点击输入框返回 弹出键盘 回调
    var popFieldActive: Function?
    
    ///来源门店找书的头部
    lazy var findBookNavView = FindBookNavView().then { view in
        view.popFieldActive = { [weak self] in
            self?.popFieldActive?()
        }
    }
    
    /// 来源
    var source: SourceType = .other {
        didSet{
            searchViewModel.sourceType = source
        }
    }
    
    /// 门店名称
    lazy var shopNameLbl = UILabel().then { label in
        label.textColor = .x7A7A7A
        label.font = .xRegular(14)
        label.setContentCompressionResistancePriority(.defaultLow, for: .horizontal)
        label.rx.tapGesture().when(.recognized).throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            self?.showSelectShopView()
        }).disposed(by: self.rx.disposeBag)
    }
    
    /// 门店定位
    lazy var shopMarkImgView = UIImageView().then { view in
        view.image = R.image.fb_icon_location()?.si.imageWithTintColor(color: .x999999)
        view.rx.tapGesture().when(.recognized).throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            self?.showSelectShopView()
        }).disposed(by: self.rx.disposeBag)
    }
    
    /// 门店选择
    lazy var shopBt = NoHighlightButton().then { sender in
        sender.backgroundColor = .white
        sender.si.boderColor(.x979797, boderWidth: 0.5)
        sender.setTitle("换一家", for: .normal)
        sender.setTitleColor(.x999999, for: .normal)
        sender.titleLabel?.font = .xRegular(10)
        sender.si.setEnlargeEdge(top: 6, bottom: 4, left: 4, right: 16)
        sender.si.viewRadius(9)
        sender.rx.tap.subscribe(onNext: { [weak self] (_) in
            ///选择门店
            self?.showSelectShopView()
        }).disposed(by: rx.disposeBag)
        sender.setContentCompressionResistancePriority(.required, for: .horizontal)
    }
    
    var keywords = "" {
        didSet {
            self.searchField.resignFirstResponder()
            if oldValue != keywords {
                self.searchField.text = keywords
                self.findBookNavView.textLbl.text = keywords
                self.searchViewModel.keyword = keywords.trim()
                SearchHistoryKit.sharedVirtualStore.addSearchHistoryItemToList(searchHistory: keywords.trim())
                if !SiSYPHEAuth.isSignIn {
                    let time = String.getCurrentTimeString()
                    SearchHistoryKit.sharedFindBookList.addSearchHistoryToCloud(searchKey: keywords, searchTime: time, searchDiscoveryChannel: 3)
                }
                self.searchKeywordsChanged = true
                self.updateSearchData()
            }
        }
    }
    
    var dismissBlock: Function?
    
    private var searchKeywordsChanged: Bool = false {
        didSet {
            self.goodsVC.searchKeywordsChanged = self.searchKeywordsChanged
        }
    }
    lazy var titleView = UIView().then { (view) in
        view.backgroundColor = .white
    }
    
    lazy var searchField = UITextField().then { (textField) in
        textField.enablesReturnKeyAutomatically = false
        textField.returnKeyType = .search
        textField.backgroundColor = .xF5F5F5
        textField.cornerRadius = 18
        textField.attributedPlaceholder = NSAttributedString(string: "搜索店内商品", attributes: [.foregroundColor: UIColor(hex: 0xB2B2B0) ?? UIColor.xBFBFBF])
        textField.font = .xRegular(14)
        let leftView = UIView(frame: CGRect(x: 0, y: 0, width: 36, height: 36))
        let leftButton = UIButton().then { (button) in
            button.frame = CGRect(x: 12, y: 8, width: 20, height: 20)
            button.isUserInteractionEnabled = false
            button.setImage(R.image.storeIconSearch()?.si.imageWithTintColor(color: UIColor.x7A7A7A), for: .normal)
        }
        leftView.addSubview(leftButton)
        textField.leftView = leftView
        textField.leftViewMode = .always
        textField.clearButtonMode = .whileEditing
        textField.delegate = self
        textField.rx.controlEvent(.editingDidBegin).subscribe(onNext: { [weak self] (_) in
            guard let self = self else { return }
            
            self.isShowResult = false
            if let keywords = textField.text, keywords.trimmed.count > 0 {
                let maxNumer = 300
                if keywords.trimmed.count >= maxNumer {
                    textField.text = String(textField.text!.prefix(maxNumer))
                }
                let content = "\(textField.text ?? "")"
                let resultContent =  content.trimmingCharacters(in: .whitespaces)
                if !resultContent.isEmpty {
                    
                } else {
                    
                }
            } else {
            }
        }).disposed(by: self.rx.disposeBag)
        textField.rx.controlEvent(.editingChanged).subscribe(onNext: { [weak self] (_) in
            guard let self = self else { return }
            self.isShowResult = false
            
            if let keywords = textField.text, keywords.trimmed.count > 0 {
                let maxNumer = 300
                if keywords.trimmed.count >= maxNumer {
                    textField.text = String(textField.text!.prefix(maxNumer))
                }
                let content = "\(textField.text ?? "")"
                let resultContent =  content.trimmingCharacters(in: .whitespaces)
                if !resultContent.isEmpty {
                    
                } else {
                    
                }
            } else {
                if self.source == .other {
                    textField.resignFirstResponder()
                    self.navigationController?.dismiss(animated: true, completion: nil)
                    self.dismissBlock?()
                }
            }
        }).disposed(by: self.rx.disposeBag)
        textField.rx.controlEvent(.editingDidEndOnExit).subscribe(onNext: { [weak self] (_) in
            guard let self = self else { return }
            self.isShowResult = true
            let content = "\(textField.text ?? "")"
            let resultContent =  content.trimmingCharacters(in: .whitespaces)
            guard let keywords = textField.text, keywords.trimmed.count > 0, resultContent.trimmed.count > 0 else {
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.01) {
                    QToast(message: R.string.localizable.searchKeywordsEmpty())
                    textField.text = ""
                }
                return
            }
            self.keywords = textField.text!
        }).disposed(by: self.rx.disposeBag)
        textField.rx.controlEvent(.editingDidEnd).subscribe(onNext: { [weak self](_) in
            guard let self = self else { return }
            if !self.isShowResult && (textField.text?.count ?? 0) > 0 {
                
            } else {
                
            }
        }).disposed(by: self.rx.disposeBag)
    }
    
    lazy var cancelButton = UIButton().then {
        $0.setTitle("取消", for: .normal)
        $0.titleLabel?.font = .xRegular(14)
        $0.setTitleColor(.black, for: .normal)
        $0.rx.tap.subscribe(onNext: { [weak self](_) in
            self?.edgeGesturePressed()
        }).disposed(by: self.rx.disposeBag)
    }
    
    lazy var segmentedView: JXSegmentedView = {
        let view = JXSegmentedView()
        view.backgroundColor = .white
        view.dataSource = self.resultTitles
        view.delegate = self
        view.contentEdgeInsetLeft = 20
        view.contentEdgeInsetRight = 20
        let indicator = JXSegmentedIndicatorLineView()
        indicator.verticalOffset = 0
        indicator.indicatorHeight = 2
        indicator.si.viewRadius(1)
        indicator.indicatorColor = UIColor(hex: 0x048726)!
        view.indicators = [indicator]
        view.listContainer = self.containerView
        return view
    }()
    
    var resultTitles: JXSegmentedTitleDataSource = {
        let titles = JXSegmentedTitleDataSource()
        titles.titles = ["商品"]
        titles.isItemSpacingAverageEnabled = true
        titles.isTitleZoomEnabled = false
        titles.titleNormalColor = .x7A7A7A
        titles.titleSelectedColor = .black
        titles.titleSelectedFont = .xSemibold(16)
        titles.titleNormalFont = .xRegular(16)
        titles.itemWidth = (QWidthScreen - kSegmentedMargin * 3) / CGFloat(titles.titles.count)
        titles.itemWidthIncrement = 0
        titles.itemSpacing = 0
        
        return titles
    }()
    
    lazy var containerView = JXSegmentedListContainerView(dataSource: self).then { (view) in
        view.backgroundColor = UIColor(hex: 0xFAFAFA)
    }
    
    lazy var goodsVC: VirtualStoreSearchResultGoodsViewController = {
        let goodsResultVC = VirtualStoreSearchResultGoodsViewController()
        return goodsResultVC
    }()
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.viewLayout()
        self.pageViewName = "店铺搜索结果页"
        addPopEdgeGesture()
        //样式暂时取消
        //来源为门店找书时
        if source == .findBook {
            shopNameLbl.text = ShareData.instance.stationName
        }
        
    }
    
    func viewLayout() {
        self.view.backgroundColor = .white
        self.view.addSubview(self.titleView)
        self.titleView.snp.makeConstraints { [weak self] (maker) in
            maker.leading.trailing.equalToSuperview()
            maker.top.equalToSuperview().offset(QHeightStatus)
            maker.height.equalTo(self?.source == .findBook ? 74 : 44)
        }
        
        if self.source == .findBook {
            //来源为门店找书时
            titleView.addSubviews([shopMarkImgView,shopNameLbl,shopBt])
            shopMarkImgView.snp.makeConstraints { make in
                make.left.equalToSuperview().offset(16)
                make.centerY.equalTo(shopBt)
                make.size.equalTo(CGSize(width: 12, height: 12))
            }
            
            shopNameLbl.snp.makeConstraints { make in
                make.centerY.equalTo(shopMarkImgView)
                make.left.equalTo(shopMarkImgView.snp.right).offset(4)
            }
            
            shopBt.snp.makeConstraints { make in
                make.size.equalTo(CGSize(width: 46, height: 18))
                make.top.equalToSuperview().offset(8)
                make.left.equalTo(shopNameLbl.snp.right).offset(8)
                make.right.lessThanOrEqualToSuperview().offset(-16)
            }
        }
        
        
        self.titleView.addSubview(self.cancelButton)
        self.cancelButton.snp.makeConstraints { (maker) in
            maker.right.bottom.equalToSuperview()
            maker.width.equalTo(60)
            maker.height.equalTo(44)
        }
        
        self.titleView.addSubview(self.searchField)
        self.searchField.snp.makeConstraints { (maker) in
            maker.left.equalToSuperview().offset(16)
            maker.bottom.equalToSuperview().offset(-4)
            maker.height.equalTo(36)
            maker.right.equalTo(self.cancelButton.snp.left)
        }
        
        self.view.insertSubview(self.segmentedView, belowSubview: self.titleView)
        self.segmentedView.backgroundColor = .random
        self.segmentedView.snp.makeConstraints { (maker) in
            maker.leading.trailing.equalToSuperview()
            maker.top.equalTo(self.titleView.snp.bottom).offset(-34)
            maker.height.equalTo(34)
        }
        
        self.view.addSubview(self.containerView)
        self.containerView.scrollView.isScrollEnabled = false
        self.containerView.snp.makeConstraints { (maker) in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(self.segmentedView.snp.bottom)
        }
    }
    
    //切换选择门店
    func showSelectShopView() {
        let shopView = SSFBookSelectShopView()
        shopView.selectShopBlock = { [weak self] shopModel in
            guard let `self` = self else { return }
            //选择了门店
            ShareData.instance.toolBarStyle = shopModel.mirrorType == .winWill ? .concept : .conventional
            ShareData.instance.stationCode = shopModel.stationCode
            ShareData.instance.stationName = shopModel.showName
            self.searchViewModel.stationCode = shopModel.stationCode
            self.shopNameLbl.text = shopModel.showName
            QNotification.post(name: QNotificationKey.refreshFindBookStore.name, object: nil, userInfo: ["shop":shopModel])
            self.searchViewModel.searchStoreNewBook(firstPage: true,
                                                    showsLoading: false,
                                                    goodsSourceCategory: self.goodsVC.goodsSourceCategory)
        }
        shopView.showType(type: .findBook)
    }
    
    func updateSearchData() {
        switch self.segmentedView.selectedIndex {
        case 0:
            if self.goodsVC.searchKeywordsChanged {
                self.searchViewModel.searchStoreNewBook(firstPage: true,
                                                        showsLoading: false,
                                                        goodsSourceCategory: self.goodsVC.goodsSourceCategory)
                self.goodsVC.searchKeywordsChanged = false
            }
        default:
            break
        }
    }
    
    ///移除事件
    override func edgeGesturePressed() {
        Tracker.track(event: SysAnalyticsVirtualStoreEventName.xxfgoodssearch_result_back.rawValue)
        searchField.resignFirstResponder()
        if source == .other {
            si.searchDisMissRoot()
        } else {
            //来源为门店找书时 点击直接返回
            QLink.dismiss()
        }
    }
    
}

extension VirtualStoreSearchResultViewController: JXSegmentedViewDelegate, UITextFieldDelegate {
    func segmentedView(_ segmentedView: JXSegmentedView, didSelectedItemAt index: Int) {

    }
}

extension VirtualStoreSearchResultViewController: JXSegmentedListContainerViewDataSource {
    
    func numberOfLists(in listContainerView: JXSegmentedListContainerView) -> Int {
        return self.resultTitles.titles.count
    }
    
    func listContainerView(_ listContainerView: JXSegmentedListContainerView, initListAt index: Int) -> JXSegmentedListContainerViewListDelegate {
        self.goodsVC.viewModel = self.searchViewModel
        return self.goodsVC
    }
}

//MARK: - 门店找书-》搜索结果头部-〉已丢弃 更改了需求
class FindBookNavView: UIView {
    
    /// 点击输入框返回 弹出键盘 回调
    var popFieldActive: Function?
    
    /// 返回按钮
    lazy var cancelButton = NoHighlightButton().then { sender in
        sender.setImage(R.image.children_rank_back(), for: .normal)
        sender.si.setEnlargeEdge(top: 6, bottom: 6, left: 16, right: 6)
        sender.rx.tap.subscribe(onNext: { (_) in
            Tracker.track(event: SysAnalyticsVirtualStoreEventName.xxfgoodssearch_result_back.rawValue)
            QLink.dismiss()
        }).disposed(by: self.rx.disposeBag)
    }
    
    /// 搜索
    lazy var contentView = UIView().then { view in
        view.backgroundColor = .xF2F2F2
        view.si.viewRadius(16)
        view.rx.tapGesture().when(.recognized).throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            Tracker.track(event: SysAnalyticsVirtualStoreEventName.xxfgoodssearch_result_back.rawValue)
            //来源为门店找书时 点击直接返回
            QLink.dismiss()
            //通知弹出键盘
            self?.popFieldActive?()
        }).disposed(by: self.rx.disposeBag)
    }
    
    /// 搜索图
    lazy var tipImgView = UIImageView().then { view in
        view.image = R.image.fb_location_search()
    }
    
    /// 关键词
    lazy var textLbl = UILabel().then { text in
        text.textColor = .x333333
        text.font = .xRegular(12)
        text.numberOfLines = 1
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        
        backgroundColor = .white
        
        self.addSubviews([cancelButton,contentView])
        contentView.addSubviews([tipImgView,textLbl])
        
        contentView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(36)
            make.right.equalToSuperview().inset(16)
            make.height.equalTo(36)
            make.bottom.equalToSuperview().inset(6)
        }
        
        cancelButton.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 16, height: 16))
            make.centerY.equalTo(contentView)
            make.left.equalToSuperview().offset(16)
        }
        
        tipImgView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 14, height: 14))
            make.centerY.equalToSuperview()
            make.left.equalToSuperview().offset(11)
        }
        
        textLbl.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalToSuperview().offset(29)
            make.right.equalToSuperview().inset(8)
        }
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    
}
