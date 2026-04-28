//
//  ChildrenSearchResultVC.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/11/8.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.Observable
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QHeightScreen
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.kMargin
import SiSYPHEUrlRoutes
import class SiSYPHEBase.BaseCollectionCell
import UIKit
import SiSYPHEUIKit

class ChildrenSearchResultVC: SBaseViewController {
    
    // 是否点击了 联想词
    var isClickLenovosWord = false
    // 点击了SearchRoot页的 右上角和键盘 搜索
    var isClickRootPage_SearchAndKeyboardBtn = false
    // 从 聚焦or商城 页过来(搜索来源页面-埋点使用)
    var fromView = "其它"
    // 是否为底纹框词(埋点使用)
    var IsDefaultFilled_EVar = "否"
    // 底纹词词组模型
    var shadingWordArr = [ShadingWordModel]()
    // 首页，商城页，带过来的底纹词
    var shadingWord = ""
    // 新的搜索模型
    var newSearchViewModel = NewSearchViewModel()
    // 搜索按钮是否出现
    var isSearchBtnShow: Bool = false
    // 模型
    var isShowResult: Bool = false
    // 埋点曝光用
    var isFirstPagePoint = true
    // 当前搜索类型: 默认是 图书与商品 - 6
    var currentSearchType = "6"
    // 搜索来源
    var searchSourceType:SearchSourceType = .children {
        didSet {
            if searchSourceType == .life {
                currentSearchType = "5"
            }
        }
    }
    
    var dismissBlock: Function?
    
    // 返回并请求新的搜索历史记录
    static let BackToGetNewSearchHistoryNotification = "BackToGetNewSearchHistoryNotification"
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.viewLayout()
        addPopEdgeGesture()
        bind()
        
        self.searchAssociateView.selectKeywordBlock = { [weak self] (keyword) in
            //            self?.newSearchViewModel.correctwordIsFilter = false
            if let keywords = keyword as? String {
                self?.isClickLenovosWord = true
                self?.isShowResult = true
                self?.keywords = keywords
                self?.searchField.text = self?.keywords
            }
        }
        self.searchAssociateView.selectAddKeywordBlock = { [weak self] (keyword) in
            if let keywords = keyword as? String {
                self?.searchField.text = keywords
                self?.searchAssociateView.searchKeyword = keywords
                
                //searchType可用值:1-综合,2-商品,3-文章,4-用户,6-图书与文创
                self?.newSearchViewModel.getAssociateWord(searchKey: keywords, searchType: self?.currentSearchType ?? "6")
            }
        }
        
        self.customNavBarView.backgroundColor = UIColor.color_background_gray_1
    }
    
    
    func viewLayout() {
        self.view.backgroundColor = UIColor.color_background_gray_1
        
        self.view.addSubview(self.titleView)
        self.titleView.snp.makeConstraints { (maker) in
            maker.leading.trailing.equalToSuperview()
            maker.top.equalToSuperview().offset(QHeightStatus)
            maker.height.equalTo(44)
        }
        
        self.titleView.addSubview(self.backButton)
        self.backButton.snp.makeConstraints { (maker) in
            maker.top.bottom.equalToSuperview()
            maker.width.equalTo(36)
            maker.left.equalToSuperview().offset(16)
        }
        
        self.titleView.addSubview(self.searchBtn)
        self.searchBtn.snp.makeConstraints { (maker) in
            maker.top.right.bottom.equalToSuperview()
            maker.width.equalTo(60)
        }
        
        self.titleView.addSubview(self.searchField)
        self.searchField.snp.makeConstraints { (maker) in
            maker.top.equalToSuperview().offset(6)
            maker.bottom.equalToSuperview().offset(-6)
            maker.left.equalTo(backButton.snp.right)
            maker.right.equalToSuperview().offset(-16)
        }
        
        self.view.addSubview(self.sortView)
        self.sortView.snp.remakeConstraints { (maker) in
            maker.leading.right.equalToSuperview()
            maker.top.equalTo(titleView.snp.bottom).offset(5)
            maker.height.equalTo(54)
        }
        
        self.view.addSubview(self.goodsCollectionView)
        self.goodsCollectionView.snp.makeConstraints { (maker) in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(self.sortView.snp.bottom)
        }
        
        self.view.addSubview(self.searchAssociateView)
        self.searchAssociateView.snp.makeConstraints { (maker) in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(self.titleView.snp.bottom).offset(4)
        }
    }
    
    lazy var titleView = UIView().then { (view) in
        view.backgroundColor = UIColor.color_background_gray_1
    }
    
    func bind() {
        
        // 刷新
        self.goodsCollectionView.si.addInfiniteScrolling { [weak self] in
            guard let self = self else { return }
            self.newSearchViewModel.getSearchResult(firstPage: false)
        }
        
        self.goodsCollectionView.si.addPullToRefresh { [weak self] in
            guard let self = self else { return }
            self.newSearchViewModel.getSearchResult(firstPage: true)
        }
        
        // 默认占位文字由前页带过来
        self.searchField.attributedPlaceholder = NSAttributedString(string: shadingWord, attributes: [.foregroundColor: UIColor.color_text_icon_black_5])
        
        // 联想词
        self.newSearchViewModel.associateWordRelay.asDriver().skip(1).drive(onNext: { [weak self](_) in
            guard let self = self else { return }
            // 搜索按钮和搜索框的动画展示
            if self.isSearchBtnShow == false {
                self.searchBtn.isHidden = false
                self.searchBtn.transform = CGAffineTransform.init(translationX: 60, y: 0)
                UIView.animate(withDuration: 0.25) {
                    self.searchBtn.transform = CGAffineTransform.init(translationX: 0, y: 0)
                    self.searchField.snp.remakeConstraints({ make in
                        make.top.equalToSuperview().offset(6)
                        make.bottom.equalToSuperview().offset(-6)
                        make.left.equalTo(self.backButton.snp.right)
                        make.right.equalTo(self.searchBtn.snp.left)
                    })
                    self.titleView.layoutIfNeeded()
                } completion: { finished in
                    self.isSearchBtnShow = true
                }
            }
            
            self.searchAssociateView.isHidden = false
            let model = self.newSearchViewModel.associateWordRelay.value
            self.searchAssociateView.list = model.result
            
        }).disposed(by: rx.disposeBag)
        
        // 搜索结果
        self.newSearchViewModel.getSearchResultRelay.skip(1).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            UIView.performWithoutAnimation {
                
                let model = self.newSearchViewModel.getSearchResultRelay.value
                
                ///曝光埋点
                if self.isFirstPagePoint {
                    self.isFirstPagePoint = false
                    
                    Tracker.track(event: QBuryPoint.SearchResultPageView, properties: ["SearchRoutine":model.trace, "SearchWord": self.searchField.text ?? "", "SearchSession": ShareData.instance.searchSessionID])
                }
                
                ///定义一个字典
                let parameters = ["goods": model.good.goodsPage.list?.count ?? 0,"article": 0, "user": 0] as [String : Any]
                
                let jsonString = parameters.jsonString() ?? ""
                
                let buryPram = ["SearchRecallQty": jsonString,"SearchWord": self.newSearchViewModel.keyword, "CurrentTab": "", "SearchRoutine": model.trace, "SearchSession": ShareData.instance.searchSessionID]
                Tracker.track(event: QSearchBuryPoint.SearchResultPageSearchResultRecall, properties: buryPram)
                
                
                if let goodList = model.good.goodsPage.list {
                    self.dataModel = goodList
                }
                ///隐藏footer
                self.goodsCollectionView.mj_footer?.isHidden = !model.good.goodsPage.hasNextPage
                self.goodsCollectionView.si.reloadDataWithStyle()
            }
        }).disposed(by: self.rx.disposeBag)
        
        self.newSearchViewModel.refreshStatus.asObservable().subscribe(onNext: { [weak self] (status) in
            self?.goodsCollectionView.si.reloadDataWithStyle()
            switch status {
            case .endHeaderRefresh:
                self?.goodsCollectionView.si.closeLoading()
                DispatchQueue.main.async {
                    self?.goodsCollectionView.setContentOffset(CGPoint.init(x: 0, y: 0), animated: false)
                }
            case .endFooterRefresh:
                self?.goodsCollectionView.si.closeLoading()
            case .noMoreData:
                self?.goodsCollectionView.si.closeLoading(true, false)
            default:
                break
            }
            ///隐藏footer
            if let goodList = self?.newSearchViewModel.getSearchResultRelay.value.good.goodsPage.list, goodList.count < 10 {
                self?.goodsCollectionView.mj_footer?.isHidden = true
            }
        }).disposed(by: self.rx.disposeBag)
        
        self.newSearchViewModel.toastObject.subscribe(onNext: { (msg) in
            QToast(message: msg)
        }).disposed(by: self.rx.disposeBag)
    }
    
    var keywords = "" {
        didSet {
            self.searchField.resignFirstResponder()
            self.searchAssociateView.isHidden = true
            if self.keywords.count > 0 {
                self.newSearchViewModel.keyword = keywords.trim()
                self.newSearchViewModel.searchType = currentSearchType
                self.newSearchViewModel.searchPageDetailChannel = self.searchSourceType.fetchInt()
                // 未登录时 - 缓存搜索历史
                if !SiSYPHEAuth.isSignIn {
                    let time = String.getCurrentTimeString()
                    SearchHistoryKit.sharedChildrenList.addSearchHistoryToCloud(searchKey: keywords.trim(), searchTime: time, searchDiscoveryChannel: self.searchSourceType.fetchInt())
                }
                
                if isClickLenovosWord == false {
                    
                    if isClickRootPage_SearchAndKeyboardBtn == false {
                        var tempArr = [String]()
                        
                        for item in self.shadingWordArr {
                            tempArr.append(item.shadingKey)
                        }
                        if tempArr.contains(self.newSearchViewModel.keyword) {
                            self.IsDefaultFilled_EVar = "是"
                        } else {
                            self.IsDefaultFilled_EVar = "否"
                        }
                        
                        //埋点 - 点击搜索
                        ShareData.instance.searchSessionID = QDate.generateCurrentSestion()
                        Tracker.track(event: QSearchBuryPoint.SearchPageSearchButtonClick, properties: ["SourcePage": fromView, "SearchWord": self.newSearchViewModel.keyword, "IsDefaultFillWord": self.IsDefaultFilled_EVar, "SearchSession": ShareData.instance.searchSessionID])
                        
                    }
                    isClickRootPage_SearchAndKeyboardBtn = false
                }
                
                self.newSearchViewModel.getSearchResult(firstPage: true)
            }
        }
    }
    
    lazy var searchField = UITextField().then { (textField) in
        textField.enablesReturnKeyAutomatically = false
        textField.returnKeyType = .search
        textField.backgroundColor = UIColor.white
        textField.cornerRadius = 16
        textField.font = .xRegular(14)
        let leftView = UIView(frame: CGRect(x: 0, y: 0, width: 36, height: 36))
        let leftButton = UIButton().then { (button) in
            button.frame = CGRect(x: 12, y: 8, width: 20, height: 20)
            button.isUserInteractionEnabled = false
            button.setImage(R.image.storeIconSearch()?.si.imageWithTintColor(color: UIColor.color_text_icon_black_4), for: .normal)
        }
        leftView.addSubview(leftButton)
        textField.leftView = leftView
        textField.leftViewMode = .always
        textField.clearButtonMode = .whileEditing
        
        textField.rx.controlEvent(.editingDidBegin).subscribe(onNext: { [weak self] (_) in
            guard let self = self else { return }
            self.isShowResult = false
            self.searchAssociateView.searchKeyword = textField.text
            if let keywords = textField.text, keywords.trimmed.count > 0 {
                let maxNumer = 300
                if keywords.trimmed.count >= maxNumer {
                    textField.text = String(textField.text!.prefix(maxNumer))
                }
                let content = "\(textField.text ?? "")"
                let resultContent =  content.trimmingCharacters(in: .whitespaces)
                if !resultContent.isEmpty {
                    //searchType可用值:1-综合,2-商品,3-文章,4-用户,5-文创,6-图书与文创
                    self.newSearchViewModel.getAssociateWord(searchKey: keywords, searchType: self.currentSearchType)
                } else {
                    self.searchAssociateView.isHidden = true
                    self.searchAssociateView.list = []
                }
            } else {
                self.searchAssociateView.isHidden = true
                self.searchAssociateView.list = []
            }
        }).disposed(by: self.rx.disposeBag)
        
        textField.rx.controlEvent(.editingChanged).subscribe(onNext: { [weak self] (_) in
            guard let self = self else { return }
            self.isShowResult = false
            self.searchAssociateView.searchKeyword = textField.text
            if let keywords = textField.text, keywords.trimmed.count > 0 {
                let maxNumer = 300
                if keywords.trimmed.count >= maxNumer {
                    textField.text = String(textField.text!.prefix(maxNumer))
                }
                let content = "\(textField.text ?? "")"
                let resultContent =  content.trimmingCharacters(in: .whitespaces)
                if !resultContent.isEmpty {
                    //searchType可用值:1-综合,2-商品,3-文章,4-用户,5-文创,6-图书与文创
                    self.newSearchViewModel.getAssociateWord(searchKey: keywords, searchType: self.currentSearchType)
                } else {
                    self.searchAssociateView.isHidden = true
                    self.searchAssociateView.list = []
                }
            } else {
                self.searchAssociateView.isHidden = true
                self.searchAssociateView.list = []
                
                textField.resignFirstResponder()
                
                self.navigationController?.dismiss(animated: true, completion: nil)
            }
        }).disposed(by: self.rx.disposeBag)
        
        textField.rx.controlEvent(.editingDidEndOnExit).subscribe(onNext: { [weak self] (_) in
            guard let self = self else { return }
            self.isClickLenovosWord = false
            self.isShowResult = true
            let content = "\(textField.text ?? "")"
            let resultContent =  content.trimmingCharacters(in: .whitespaces)
            
            guard let keywords = textField.text, keywords.trimmed.count > 0, resultContent.trimmed.count > 0 else {
                self.IsDefaultFilled_EVar = "是"
                
                self.keywords = self.shadingWord
                return
            }
            
            self.isClickRootPage_SearchAndKeyboardBtn = false
            
            self.keywords = textField.text!
        }).disposed(by: self.rx.disposeBag)
        
        textField.rx.controlEvent(.editingDidEnd).subscribe(onNext: { [weak self](_) in
            guard let self = self else { return }
            self.searchAssociateView.searchKeyword = textField.text
            
            self.searchAssociateView.isHidden = true
            self.searchAssociateView.list = []
            // 刷新搜索栏样式
            self.refreshSearchBarUI()
        }).disposed(by: self.rx.disposeBag)
    }
    
    // 搜索按钮和搜索框的动画展示
    private func refreshSearchBarUI() {
        if isSearchBtnShow == true {
            searchBtn.isHidden = true
            searchBtn.transform = CGAffineTransform.init(translationX: -60, y: 0)
            UIView.animate(withDuration: 0.25) {
                self.searchBtn.transform = CGAffineTransform.init(translationX: 0, y: 0)
                self.searchField.snp.remakeConstraints { make in
                    make.top.equalToSuperview().offset(6)
                    make.bottom.equalToSuperview().offset(-6)
                    make.left.equalTo(self.backButton.snp.right)
                    make.right.equalToSuperview().offset(-16)
                }
                self.titleView.layoutIfNeeded()
            } completion: { finished in
                self.isSearchBtnShow = false
            }
        }
    }
    
    //MARK - 控件
    lazy var searchAssociateView = SearchLenovoswordView().then { (view) in
        view.fromView = self.fromView
        view.isHidden = true
    }
    
    // 返回按钮
    lazy var backButton = UIButton().then {
        $0.setImage(R.image.search_newBack(), for: .normal)
        $0.rx.tap.subscribe(onNext: { [weak self](_) in
            self?.edgeGesturePressed()
        }).disposed(by: self.rx.disposeBag)
    }
    
    // 搜索按钮
    lazy var searchBtn: UIButton = {
        let btn = UIButton()
        btn.setTitle("搜索", for: .normal)
        btn.setTitleColor(.black, for: .normal)
        btn.titleLabel?.font = .xRegular(14)
        btn.addTarget(self, action: #selector(searchEvents), for: .touchUpInside)
        btn.isHidden = true
        return btn
    }()
    
    // 筛选view
    lazy var sortView: ResultGoodsSortView = {
        let sortView = ResultGoodsSortView()
        sortView.isFromNewSearch = true
        sortView.sortViewType = SortViewType.goods
        sortView.newSearchViewModel = self.newSearchViewModel
        sortView.backgroundColor = UIColor.color_background_gray_1
        return sortView
    }()
    
    lazy var goodsCollectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.minimumLineSpacing = 0
        layout.estimatedItemSize = ChildrenSearchResultCell.cellSize()
        //        layout.sectionInset = UIEdgeInsets(top: 0, left: 16, bottom: 16, right: 16)
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.si.collectionViewDefault()
        //        collectionView.backgroundColor = UIColor.color_background_gray_1
        collectionView.backgroundColor = UIColor.white
        collectionView.alwaysBounceVertical = true
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.empty_verticalOffset = -40
        collectionView.register(cellWithClass: ChildrenSearchResultCell.self)
        collectionView.register(cellWithClass: SearchSynthesizeSummaryGoodsCell.self)
        collectionView.accessibilityValue = kContentListValue
        return collectionView
    }()
    
    @objc func searchEvents() {
        refreshSearchBarUI()
        self.isClickLenovosWord = false
        // 调用keywords的didSet方法即可
        keywords = self.searchField.text ?? ""
    }
    
    func showSKUSelectionView(at indexPath: IndexPath) {
        let model = dataModel[indexPath.item]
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
    
    var dataModel = [GoodsResultModel]() {
        didSet {
            goodsCollectionView.si.reloadDataWithStyle()
        }
    }
    
    /// 返回
    override func edgeGesturePressed() {
        searchField.resignFirstResponder()
        NotificationCenter.default.post(name: Notification.Name(rawValue: ChildrenSearchResultVC.BackToGetNewSearchHistoryNotification), object: nil)
        navigationController?.dismiss(animated: true)
    }
}

extension ChildrenSearchResultVC: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        return searchSourceType == .cartoon ? GoodsResultItemCell.cellSize() : ChildrenSearchResultCell.cellSize()
    }
    
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return dataModel.count
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        if searchSourceType == .cartoon {
            ///动漫馆
            let cell = collectionView.dequeueReusableCell(withClass: SearchSynthesizeSummaryGoodsCell.self, for: indexPath)
            cell.config(model: dataModel[indexPath.row])
            cell.containerView.cartButton.rx.tap.subscribe(onNext: { [weak self] (_) in
                if !SiSYPHEAuth.isSignIn {
                    QLink.linkLogin()
                    return
                }
                self?.showSKUSelectionView(at: indexPath)
            }).disposed(by: cell.disposeBag)
            return cell
        }
        ///少儿馆
        let cell = collectionView.dequeueReusableCell(withClass: ChildrenSearchResultCell.self, for: indexPath)
        if searchSourceType == .life {
            cell.goodsContainerView.type = .cultural
        }
        cell.config(model: dataModel[indexPath.row])
        cell.cartClosure = { [weak self] actionCell in
            if QLink.hasJumpLogin() {
                guard let `self` = self,
                      let actionIndexPath = self.goodsCollectionView.indexPath(
                        for: actionCell
                      )
                else { return }
                self.showSKUSelectionView(at: actionIndexPath)
            }
        }
        
        //埋点
        let model = dataModel[indexPath.row]
        
        let trace = self.newSearchViewModel.getSearchResultRelay.value.trace
        
        let buryPram = ["SourcePage":fromView, "SearchWord":self.newSearchViewModel.keyword, "CurrentTab":"", "IsDefaultFillWord":IsDefaultFilled_EVar, "IsExistBestMatch":"", "IsBestMatch":"", "SearchResultType":"商品", "SearchResultCode":model.spuCode, "SearchResultName":model.appShowName, "DisplaySortNo":"\(indexPath.row+1)", "SearchRoutine": trace, "SearchSession": ShareData.instance.searchSessionID]
        Tracker.track(event: QSearchBuryPoint.SearchResultPageSearchResultCardView, properties: buryPram)
        
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        let item = dataModel[indexPath.item]
        
        QData.cache.set(string: item.spuCode, forKey: QKeys.hotRecommendedSpuCode.rawValue)
        QData.cache.set(value: 1, forKey: QKeys.hotRecommendedPageNum.rawValue)
        
        // GIO事件埋点 - 搜索页搜索结果卡片点击
        //埋点
        let model = dataModel[indexPath.row]
        let trace = self.newSearchViewModel.getSearchResultRelay.value.trace
        let buryPram = ["SourcePage":fromView, "SearchWord":self.newSearchViewModel.keyword, "CurrentTab":"", "IsDefaultFillWord":IsDefaultFilled_EVar, "IsExistBestMatch":"", "IsBestMatch":"", "SearchResultType":"商品", "SearchResultCode":model.spuCode, "SearchResultName":model.appShowName, "DisplaySortNo":"\(indexPath.row+1)", "SearchRoutine": trace, "SearchSession": ShareData.instance.searchSessionID]
        Tracker.track(event: QSearchBuryPoint.SearchResultPageSearchResultCardClick, properties: buryPram)
        var sourcePage = ""
        var sourceComponent = ""
        switch searchSourceType {
        case .children:
            sourcePage = "童书馆"
            sourceComponent = "童书馆_搜索框"
        case .app:
            sourcePage = "搜索结果页"
        case .life:
            sourcePage = "文创馆"
            sourceComponent = "文创馆_搜索框"
        case .cartoon:
            sourcePage = "动漫馆"
            sourceComponent = "动漫馆_搜索框"
        }
        
        let vcModel = GoodsLinkModel(spuType: item.spuType, spuCode: item.spuCode, sourcePage: sourcePage, sourceComponent: sourceComponent)
        QLink.linkGoodsVC(from: vcModel)
        
    }
}

// MAKR: - 搜索 商品列表
class SearchSynthesizeSummaryGoodsCell: BaseCollectionCell {
    
    /// 内容
    lazy var containerView = GoodsListContainerView().then { view in
        view.type = .search
    }
    
    override func viewLayout() {
        contentView.backgroundColor = .white
        contentView.addSubview(containerView)
        containerView.snp.makeConstraints { maker in
            maker.edges.equalTo(UIEdgeInsets(top: 0, left: 12, bottom: kMargin, right: 12))
        }
    }
    
    /// 更新数据
    /// - Parameter model: 数据
    func config(model: GoodsResultModel) {
        containerView.config(model: model)
    }
    
    // 高度自适应
    override func preferredLayoutAttributesFitting(_ layoutAttributes: UICollectionViewLayoutAttributes) -> UICollectionViewLayoutAttributes {
        setNeedsLayout()
        layoutIfNeeded()
        let size = contentView.systemLayoutSizeFitting(layoutAttributes.size)
        var cellFrame = layoutAttributes.frame
        cellFrame.size.height = size.height
        layoutAttributes.frame = cellFrame
        return layoutAttributes
    }
    
}
