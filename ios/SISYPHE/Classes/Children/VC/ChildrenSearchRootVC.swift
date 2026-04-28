//
//  ChildrenSearchRootVC.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/11/8.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen

import SiSYPHEUrlRoutes
import UIKit

import RxDataSources
import SiSYPHEUIKit


enum SearchSourceType: String {
    case app = "1" // 综合app
    case children = "2" // 少儿馆
    case life = "5" // 文创
    case cartoon = "7" // 动漫馆
    
    func fetchInt() -> Int {
        switch self {
        case .app:
            return 1
        case .children:
            return 2
        case .life:
            return 5
        case .cartoon:
            return 7
        }
    }
    /// searchType可用值:1-综合,2-商品,3-文章,4-用户,5文创,6-图书与文创
    func fetchSearchType() -> String {
        switch self {
        case .app:
            return "1"
        case .children:
            return "6"
        case .life:
            return "5"
        case .cartoon:
            return "6"
        }
    }
}

class ChildrenSearchRootVC: SBaseViewController {
    
    // 首页，商城页，带过来的底纹词
    var shadingWord = ""
    var fromView = "其它"
    var shadingWordArr = [ShadingWordModel]()
    var isClickHistoryOrDiscoveryWord = false
    var isClickRootPage_SearchAndKeyboardBtn = false
    // 是否为底纹框词(埋点使用)
    var IsDefaultFilled_EVar = "否"
    
    // 搜索来源
    var searchSourceType:SearchSourceType = .children
    
    let newSearchViewModel = NewSearchViewModel()
    var searchDiscoveryDataArr = [SearchDiscoveryModel]()
    var searchHistoryDataArr = [String]()
    
    let searchViewModel = SearchViewModel()
    /// true 展开 false 关闭
    var searchHistoryShowAll: Bool = false
    /// true 不需要展开，关闭功能
    var noNeedShowAll = false
    var isShowResult: Bool = false
    
    override var preferredStatusBarStyle: UIStatusBarStyle {
        return .default
    }
    
    deinit {
        NotificationCenter.default.removeObserver(self)
    }
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        Tracker.track(event: QBuryPoint.SearchPageView, properties: ["SourcePage": fromView])
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.viewLayout()
        self.bind()
        
        addPopEdgeGesture()
        
        newSearchViewModel.searchPageDetailChannel = searchSourceType.fetchInt()
        
        self.searchAssociateView.selectKeywordBlock = { [weak self] (keyword) in
            if let keywords = keyword as? String {
                self?.isShowResult = true
                self?.isClickHistoryOrDiscoveryWord = true
                self?.showResultVC(keywords: keywords)
            }
        }
        self.searchAssociateView.selectAddKeywordBlock = { [weak self] (keyword) in
            guard let self = self else { return }
            if let keywords = keyword as? String {
                self.searchField.text = keywords
                self.searchAssociateView.searchKeyword = keywords
                //searchType可用值:1-综合,2-商品,3-文章,4-用户,5-文创,6-图书与文创
                self.newSearchViewModel.getAssociateWord(searchKey: keywords, searchType: self.searchSourceType.fetchSearchType())
            }
        }
        
        DispatchQueue.main.asyncAfter(deadline: .now()+0.4) {
            self.searchField.becomeFirstResponder()
        }
        
        NotificationCenter.default.addObserver(self, selector: #selector(getNewSearchHistoryNoti(_:)), name: NSNotification.Name(rawValue: ChildrenSearchResultVC.BackToGetNewSearchHistoryNotification), object: nil)
        
        self.customNavBarView.backgroundColor = UIColor.color_background_gray_1
    }
    
    @objc func getNewSearchHistoryNoti(_: Notification) {
        self.newSearchViewModel.getSearchPageBaseInfo(searchPageDetailChannel: self.searchSourceType.rawValue)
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
            maker.left.equalTo(backButton.snp.right)
            maker.right.equalTo(searchBtn.snp.left)
            maker.top.equalToSuperview().offset(6)
            maker.bottom.equalToSuperview().offset(-6)
        }
        
        self.view.addSubview(self.searchCollectionView)
        self.searchCollectionView.snp.makeConstraints { (maker) in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(self.titleView.snp.bottom)
        }
        
        self.view.addSubview(self.searchAssociateView)
        self.searchAssociateView.snp.makeConstraints { (maker) in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(self.titleView.snp.bottom)
        }
    }
    
    func bind() {
        // 新的联想词
        self.newSearchViewModel.associateWordRelay.asDriver().drive(onNext: { [weak self](_) in
            if let searchText = self?.searchField.text, searchText.count > 0 {
                self?.searchAssociateView.isHidden = false
                let model = self?.newSearchViewModel.associateWordRelay.value
                self?.searchAssociateView.list = model?.result
            }
        }).disposed(by: rx.disposeBag)
        
        // 搜索发现的词组
        self.newSearchViewModel.getSearchPageBaseInfoRelay.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            UIView.performWithoutAnimation {
                let model = self.newSearchViewModel.getSearchPageBaseInfoRelay.value
                if let data = model.discovery {
                    self.searchDiscoveryDataArr = data
                }
                if let history = model.searchHistory {
                    self.searchHistoryDataArr = history
                }
                // 刷新
                self.searchCollectionView.reloadData()
            }
        }).disposed(by: self.rx.disposeBag)
        self.newSearchViewModel.getSearchPageBaseInfo(searchPageDetailChannel: self.searchSourceType.rawValue)
        
        // 默认占位文字由前页带过来
        self.searchField.attributedPlaceholder = NSAttributedString(string: shadingWord, attributes: [.foregroundColor: UIColor.color_text_icon_black_5])
    }
    
    func showResultVC(keywords: String) {
        var words = keywords
        self.searchField.resignFirstResponder()
        
        let resultVC = ChildrenSearchResultVC()
        resultVC.searchSourceType = searchSourceType
        // 这2个 埋点使用
        resultVC.isClickLenovosWord = self.isClickHistoryOrDiscoveryWord
        resultVC.isClickRootPage_SearchAndKeyboardBtn = self.isClickRootPage_SearchAndKeyboardBtn
        resultVC.IsDefaultFilled_EVar = self.IsDefaultFilled_EVar
        
        resultVC.fromView = self.fromView
        resultVC.shadingWord = self.shadingWord
        resultVC.shadingWordArr = self.shadingWordArr
        resultVC.keywords = words.trim()
        resultVC.dismissBlock = { [weak self] in
            guard let self = self else { return }
            DispatchQueue.main.async {
                self.searchField.becomeFirstResponder()
            }
        }
        resultVC.searchField.text = words.trim()
        let resultNavigationVC = resultVC.si.addNavigation()
        resultNavigationVC.modalPresentationStyle = .custom
        resultNavigationVC.transitioningDelegate = SearchTransitionAnimator.instance
        resultNavigationVC.modalPresentationCapturesStatusBarAppearance = true
        self.present(resultNavigationVC, animated: true) {
            resultNavigationVC.transitioningDelegate = SearchTransitionAnimator.instance
        }
        // 未登录时 - 缓存搜索历史
        if !SiSYPHEAuth.isSignIn {
            let time = String.getCurrentTimeString()
            
            if self.searchSourceType == .children {
                SearchHistoryKit.sharedChildrenList.addSearchHistoryToCloud(searchKey: words.trim(), searchTime: time, searchDiscoveryChannel: searchSourceType.fetchInt())
            } else if self.searchSourceType == .cartoon {
                SearchHistoryKit.sharedCartoonListList.addSearchHistoryToCloud(searchKey: words.trim(), searchTime: time, searchDiscoveryChannel: searchSourceType.fetchInt())
            } else {
                SearchHistoryKit.sharedLifeListList.addSearchHistoryToCloud(searchKey: words.trim(), searchTime: time, searchDiscoveryChannel: searchSourceType.fetchInt())
            }
        }
        
        DispatchQueue.main.asyncAfter(deadline: .now()+0.2) {
            self.searchCollectionView.reloadData()
            self.searchAssociateView.isHidden = true
            self.searchAssociateView.list = []
            self.searchField.text = ""
        }
    }
    
    @objc func cancelSearch() {
        self.navigationController?.dismiss(animated: true)
        QNotification.post(name: QNotificationKey.searchResultVCBack.name, object: nil)
    }
    
    var dissBlock: Function?
    lazy var titleView = UIView().then { (view) in
        view.backgroundColor = UIColor.color_background_gray_1
    }
    
    lazy var searchField = UITextField().then { (textField) in
        textField.enablesReturnKeyAutomatically = false
        textField.returnKeyType = .search
        textField.clearButtonMode = .whileEditing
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
        
        textField.rx.controlEvent(.editingDidBegin).subscribe(onNext: { [weak self](_) in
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
                    self.newSearchViewModel.getAssociateWord(searchKey: keywords, searchType: self.searchSourceType.fetchSearchType())
                } else {
                    self.searchAssociateView.isHidden = true
                    self.searchAssociateView.list = []
                }
            } else {
                self.searchAssociateView.isHidden = true
                self.searchAssociateView.list = []
            }
        }).disposed(by: self.rx.disposeBag)
        
        textField.rx.controlEvent(.editingChanged).subscribe(onNext: { [weak self](_) in
            guard let self = self else { return }
            self.isShowResult = false
            self.searchAssociateView.searchKeyword = textField.text
            
            let selectRange = textField.markedTextRange
            if selectRange == nil || selectRange?.isEmpty == true {
                
                if let keywords = textField.text, keywords.trimmed.count > 0 {
                    let maxNumer = 300
                    if keywords.trimmed.count >= maxNumer {
                        textField.text = String(textField.text!.prefix(maxNumer))
                    }
                    let content = "\(textField.text ?? "")"
                    let resultContent =  content.trimmingCharacters(in: .whitespaces)
                    if !resultContent.isEmpty {
                        
                        //searchType可用值:1-综合,2-商品,3-文章,4-用户,5-文创,6-图书与文创
                        self.newSearchViewModel.getAssociateWord(searchKey: keywords, searchType: self.searchSourceType.fetchSearchType())
                    } else {
                        self.searchAssociateView.isHidden = true
                        self.searchAssociateView.list = []
                    }
                } else {
                    self.searchAssociateView.isHidden = true
                    self.searchAssociateView.list = []
                }
            }
            
        }).disposed(by: self.rx.disposeBag)
        
        textField.rx.controlEvent(.editingDidEndOnExit).subscribe(onNext: { [weak self](_) in
            guard let self = self else { return }
            if textField.text?.count ?? 0 <= 0 && (self.shadingWord == "搜少儿图书" || self.shadingWord == "搜文创好物" || self.shadingWord == "搜动漫") {
                SIToast.makeToast("关键字不能为空", .warning)
                return
            }
            self.isShowResult = true
            let content = "\(textField.text ?? "")"
            let resultContent =  content.trimmingCharacters(in: .whitespaces)
            
            //埋点生成sessionID
            ShareData.instance.searchSessionID = QDate.generateCurrentSestion()
            
            guard let keywords = textField.text, keywords.trimmed.count > 0, resultContent.trimmed.count > 0 else {
                
                // GRO点击事件埋点-- 键盘搜索
                self.IsDefaultFilled_EVar = "是"
                //埋点 - 点击搜索
                
                Tracker.track(event: QSearchBuryPoint.SearchPageSearchButtonClick, properties: ["SourcePage":self.fromView, "SearchWord": self.shadingWord, "IsDefaultFillWord":self.IsDefaultFilled_EVar, "SearchSession": ShareData.instance.searchSessionID])
                
                self.isClickHistoryOrDiscoveryWord = false
                self.isClickRootPage_SearchAndKeyboardBtn = true
                self.showResultVC(keywords: self.shadingWord)
                return
            }
            //埋点 - 点击搜索
            
            self.IsDefaultFilled_EVar = QTools.containsWorids(wordArray: self.shadingWordArr, keyword: keywords)
            
            Tracker.track(event: QSearchBuryPoint.SearchPageSearchButtonClick, properties: ["SourcePage":self.fromView, "SearchWord": content, "IsDefaultFillWord":self.IsDefaultFilled_EVar, "SearchSession": ShareData.instance.searchSessionID])
            
            self.isClickRootPage_SearchAndKeyboardBtn = false
            self.showResultVC(keywords: keywords)
        }).disposed(by: self.rx.disposeBag)
        
        textField.rx.controlEvent(.editingDidEnd).subscribe(onNext: { [weak self](_) in
            guard let self = self else { return }
            self.searchAssociateView.searchKeyword = textField.text
        }).disposed(by: self.rx.disposeBag)
    }
    
    // 返回按钮
    lazy var backButton = UIButton().then {
        $0.setImage(R.image.search_newBack(), for: .normal)
        $0.rx.tap.subscribe(onNext: { [weak self](_) in
            self?.edgeGesturePressed()
        }).disposed(by: self.rx.disposeBag)
    }
    
    // 搜索按钮
    lazy var searchBtn = UIButton().then {
        $0.setTitle("搜索", for: .normal)
        $0.setTitleColor(.black, for: .normal)
        $0.titleLabel?.font = .xRegular(14)
        
        $0.rx.tap.subscribe(onNext: { [weak self](_) in
            if self?.searchField.text?.count ?? 0 <= 0 && (self?.shadingWord == "搜少儿图书" || self?.shadingWord == "搜文创好物" || self?.shadingWord == "搜动漫") {
                SIToast.makeToast("关键字不能为空", .warning)
                return
            }
            
            self?.searchField.resignFirstResponder()
            
            self?.isClickHistoryOrDiscoveryWord = false
            ShareData.instance.searchSessionID = QDate.generateCurrentSestion()
            // 有值搜索值。无值搜索底纹词
            if self?.searchField.text?.count ?? 0 > 0 {
                // GRO点击事件埋点
                
                self?.IsDefaultFilled_EVar = QTools.containsWorids(wordArray: self?.shadingWordArr ?? [ShadingWordModel](), keyword: self?.searchField.text ?? "")
                
                //埋点 - 点击搜索
                Tracker.track(event: QSearchBuryPoint.SearchPageSearchButtonClick, properties: ["SourcePage":self?.fromView ?? "", "SearchWord": self?.searchField.text ?? "", "IsDefaultFillWord":self?.IsDefaultFilled_EVar ?? "", "SearchSession": ShareData.instance.searchSessionID])
                
                self?.isClickRootPage_SearchAndKeyboardBtn = true
                self?.showResultVC(keywords: self?.searchField.text ?? "")
            } else {
                // GRO点击事件埋点
                self?.IsDefaultFilled_EVar = "是"
                
                //埋点 - 点击搜索
                Tracker.track(event: QSearchBuryPoint.SearchPageSearchButtonClick, properties: ["SourcePage":self?.fromView ?? "", "SearchWord": self?.shadingWord ?? "", "IsDefaultFillWord":self?.IsDefaultFilled_EVar ?? "", "SearchSession": ShareData.instance.searchSessionID])
                
                self?.isClickRootPage_SearchAndKeyboardBtn = true
                self?.showResultVC(keywords: self?.shadingWord ?? "")
            }
        }).disposed(by: self.rx.disposeBag)
    }
    
    lazy var searchAssociateView = SearchLenovoswordView().then { (view) in
        view.fromView = self.fromView
        view.isHidden = true
    }
    
    lazy var searchCollectionView: UICollectionView = {
        let layout = VerticalLeftAlignmentFlowLayout()
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = UIColor.color_background_gray_1
        collectionView.contentInsetAdjustmentBehavior = .never
        collectionView.contentInset = UIEdgeInsets.init(top: 0, left: 0, bottom: QHeightBottom, right: 0)
        collectionView.register(supplementaryViewOfKind: UICollectionView.elementKindSectionHeader, withClass: SearchSectionHeaderView.self)
        collectionView.register(cellWithClass: SearchHistoryItemCell.self)
        collectionView.register(cellWithClass: ChildrenSearchDiscoveryItemCell.self)
        collectionView.register(cellWithClass: SearchEntryGroupCell.self)
        collectionView.dataSource = self
        collectionView.delegate =  self
        collectionView.alwaysBounceVertical = true
        return collectionView
    }()
    
    // 1.7.1 - 新增删除搜索记录接口
    private func deleteSearchHistory() {
        newSearchViewModel.deleteLocalSearchHistoryRelay.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            UIView.performWithoutAnimation {
                QToast(message: "删除成功")
                self.searchHistoryDataArr.removeAll()
                self.searchCollectionView.reloadData()
            }
        }).disposed(by: self.rx.disposeBag)
        
        newSearchViewModel.deleteLocalSearchHistory(searchPageDetailChannel: searchSourceType.fetchInt())
    }
    
    func getLocalHistory() -> [String] {
        if self.searchSourceType == .children {
            return SearchHistoryKit.sharedChildrenList.getSearchHistoryList()
        } else if self.searchSourceType == .cartoon {
            return SearchHistoryKit.sharedCartoonListList.getSearchHistoryList()
        } else {
            return SearchHistoryKit.sharedLifeListList.getSearchHistoryList()
        }
    }
    
    ///返回
    override func edgeGesturePressed() {
        searchField.resignFirstResponder()
        navigationController?.dismiss(animated: true)
    }
    
}

extension ChildrenSearchRootVC: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    func numberOfSections(in collectionView: UICollectionView) -> Int {
        return 2
    }
    
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        if section == 0 {
            var itemAllWidth: Int = 16
            var count = 0
            
            let arr = SiSYPHEAuth.isSignIn ? searchHistoryDataArr : getLocalHistory()
            for historyKeyword in arr {
                //下一个宽度
                let nextItemWidth: Int = Int(SearchHistoryItemCell.calculateCellSize(itemTitle: historyKeyword).width + 11)
                let totalWidth = (itemAllWidth + nextItemWidth)
                if totalWidth > Int(QWidthScreen) && itemAllWidth <  Int(QWidthScreen) {
                    itemAllWidth = (itemAllWidth + (Int(QWidthScreen) - itemAllWidth % Int(QWidthScreen)) + 16) // 16换行开始宽度
                } else if totalWidth > Int(QWidthScreen) * 2 && (itemAllWidth > Int(QWidthScreen) && itemAllWidth <  Int(QWidthScreen) * 2) {
                    itemAllWidth = (itemAllWidth + (Int(QWidthScreen) - itemAllWidth % Int(QWidthScreen)) + 16)
                } else if totalWidth > Int(QWidthScreen) * 3 && (itemAllWidth > Int(QWidthScreen) * 2 && itemAllWidth <  Int(QWidthScreen) * 3) {
                    itemAllWidth = (itemAllWidth + (Int(QWidthScreen) - itemAllWidth % Int(QWidthScreen)) + 16)
                } else if totalWidth > Int(QWidthScreen) * 4 && (itemAllWidth > Int(QWidthScreen) * 3 && itemAllWidth <  Int(QWidthScreen) * 4) {
                    itemAllWidth = (itemAllWidth + (Int(QWidthScreen) - itemAllWidth % Int(QWidthScreen)) + 16)
                    break
                }
                //新增下一个宽度
                itemAllWidth = (itemAllWidth + nextItemWidth)
                count = (count + 1)
            }
            if itemAllWidth <= Int(QWidthScreen) * 2 {
                self.noNeedShowAll = true
                return arr.count
            } else {
                self.noNeedShowAll = false
                if self.searchHistoryShowAll == true {
                    return arr.count + 1
                } else {
                    count = 0
                    itemAllWidth = 16
                    for historyKeyword in arr {
                        if (itemAllWidth + 46) > Int(QWidthScreen) * 2 {
                            if (itemAllWidth + 46) - Int(QWidthScreen) * 2 <= 45 {
                                return count + 1
                            } else {
                                return count
                            }
                        }
                        //下一个宽度
                        let nextItemWidth: Int = Int(SearchHistoryItemCell.calculateCellSize(itemTitle: historyKeyword).width + 12 - 1)
                        let totalWidth = (itemAllWidth + nextItemWidth)
                        if totalWidth > Int(QWidthScreen) && itemAllWidth <  Int(QWidthScreen) {
                            itemAllWidth = (itemAllWidth + (Int(QWidthScreen) - itemAllWidth % Int(QWidthScreen))  + 16) // 16换行开始宽度
                        } else if totalWidth > Int(QWidthScreen) * 2 && (itemAllWidth > Int(QWidthScreen) && itemAllWidth <  Int(QWidthScreen) * 2) {
                            itemAllWidth = (itemAllWidth + (Int(QWidthScreen) - itemAllWidth % Int(QWidthScreen))  + 16)
                        } else if totalWidth > Int(QWidthScreen) * 3 && (itemAllWidth > Int(QWidthScreen) * 2 && itemAllWidth <  Int(QWidthScreen) * 3) {
                            itemAllWidth = (itemAllWidth + (Int(QWidthScreen) - itemAllWidth % Int(QWidthScreen))  + 16)
                        } else if totalWidth > Int(QWidthScreen) * 4 && (itemAllWidth > Int(QWidthScreen) * 3 && itemAllWidth <  Int(QWidthScreen) * 4) {
                            itemAllWidth = (itemAllWidth + (Int(QWidthScreen) - itemAllWidth % Int(QWidthScreen))  + 16)
                        }
                        //新增下一个宽度
                        itemAllWidth = (itemAllWidth + nextItemWidth)
                        count = (count + 1)
                    }
                }
            }
            return arr.count
        } else {
            var count = searchDiscoveryDataArr.count
            count = (count > 0 ? 1 : 0)
            return count
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        if indexPath.section == 0 {
            let cell = collectionView.dequeueReusableCell(withClass: SearchHistoryItemCell.self, for: indexPath)
            
            let historyList = SiSYPHEAuth.isSignIn ? searchHistoryDataArr : getLocalHistory()
            cell.titleButton.setImage(nil, for: .normal)
            cell.titleButton.setTitle("", for: .normal)
            ///0607背景色变化
            cell.contentBackView.backgroundColor = UIColor.white
            cell.titleButton.setTitleColor(UIColor.color_text_icon_black_2, for: .normal)
            
            if self.noNeedShowAll == true {
                cell.titleButton.setTitle(historyList[indexPath.item], for: .normal)
            } else {
                let maxCount = self.collectionView(collectionView, numberOfItemsInSection: indexPath.section)
                if indexPath.item >= maxCount - 1 {
                    cell.isTopButtonStyle = true
                    if self.searchHistoryShowAll == false {
                        cell.titleButton.setImage(R.image.search_history_all()?.si.imageWithTintColor(color: UIColor.color_text_icon_black_2), for: .normal)
                    } else {
                        cell.titleButton.setImage(R.image.search_history_all_up()?.si.imageWithTintColor(color: UIColor.color_text_icon_black_2), for: .normal)
                    }
                } else {
                    cell.isTopButtonStyle = false
                    cell.titleButton.setTitle(historyList[indexPath.item], for: .normal)
                }
            }
            return cell
        } else {
            let cell = collectionView.dequeueReusableCell(withClass: SearchEntryGroupCell.self, for: indexPath)
            cell.searchSourceType = self.searchSourceType
            cell.modelArray = searchDiscoveryDataArr
            return cell
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        if indexPath.section == 0 {
            
            let historyList = SiSYPHEAuth.isSignIn ? searchHistoryDataArr : getLocalHistory()
            if self.noNeedShowAll == true {
                return SearchHistoryItemCell.calculateCellSize(itemTitle: historyList[indexPath.item], true, true, false)
            } else {
                let maxCount = self.collectionView(collectionView, numberOfItemsInSection: indexPath.section)
                if indexPath.item >= maxCount - 1 {
                    return CGSize.init(width: 32, height: 32)
                } else {
                    let count = (self.collectionView(collectionView, numberOfItemsInSection: indexPath.section) - 1)
                    return SearchHistoryItemCell.calculateCellSize(itemTitle: historyList[indexPath.item],
                                                                   false, self.searchHistoryShowAll, (indexPath.row==count-1))
                }
            }
        } else {
            return SearchEntryGroupCell.cellSize
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, insetForSectionAt section: Int) -> UIEdgeInsets {
        if section == 0 {
            return UIEdgeInsets(top: 0, left: 16, bottom: 0, right: 16)
        } else {
            return UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 0)
        }
        
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, minimumInteritemSpacingForSectionAt section: Int) -> CGFloat {
        if section == 0 {
            return 12
        } else {
            return 0
        }
        
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, minimumLineSpacingForSectionAt section: Int) -> CGFloat {
        if section == 0 {
            return 12
        } else {
            return 0
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, viewForSupplementaryElementOfKind kind: String, at indexPath: IndexPath) -> UICollectionReusableView {
        if kind == UICollectionView.elementKindSectionHeader {
            let header = collectionView.dequeueReusableSupplementaryView(ofKind: kind, withClass: SearchSectionHeaderView.self, for: indexPath)
            header.rightButton.isHidden = false
            if indexPath.section == 0 {
                header.titleLabel.text = "搜索历史"
                header.setupRightButton(image: SIKitIcon(.trush_line).si.imageWithTintColor(color: UIColor.x999999).scaled(toWidth: 16.0))
                header.rightSubject.subscribe(onNext: { (_) in
                    
                    self.searchField.resignFirstResponder()
                    // 删除搜索历史时，二次弹框
                    CommonAlertView.exp_show("确定删除全部历史记录？", nil, "取消", "确定") { confirm in
                        if confirm {
                            if self.searchSourceType == .children {
                                SearchHistoryKit.sharedChildrenList.removeAllSearchHistory()
                                SearchHistoryKit.sharedChildrenList.uploadHistoryArr.removeAll()
                            } else if self.searchSourceType == .cartoon {
                                SearchHistoryKit.sharedCartoonListList.removeAllSearchHistory()
                                SearchHistoryKit.sharedCartoonListList.uploadHistoryArr.removeAll()
                            }else{
                                SearchHistoryKit.sharedLifeListList.removeAllSearchHistory()
                                SearchHistoryKit.sharedLifeListList.uploadHistoryArr.removeAll()
                            }
                            if SiSYPHEAuth.isSignIn { // 登录情况下，调接口
                                self.deleteSearchHistory()
                            } else { // 未登录 - 删除本地记录后刷新
                                collectionView.reloadData()
                            }
                        }
                        self.searchField.becomeFirstResponder()
                    }
                }).disposed(by: header.disposeBag)
                
                return header
            }
            
        }
        return UICollectionReusableView()
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, referenceSizeForHeaderInSection section: Int) -> CGSize {
        if section == 0 {
            let historyList = SiSYPHEAuth.isSignIn ? searchHistoryDataArr : self.getLocalHistory()
            return historyList.count > 0 ? SearchSectionHeaderView.cellSize : .zero
        }
        else {
            return .zero
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        
        if indexPath.section == 0 {
            if self.noNeedShowAll == true {
                guard let keywords = SiSYPHEAuth.isSignIn ? searchHistoryDataArr[safe: indexPath.item] : self.getLocalHistory()[safe: indexPath.item] else { return }
                isClickHistoryOrDiscoveryWord = true
                self.showResultVC(keywords: keywords)
                //埋点生成sessionID
                ShareData.instance.searchSessionID = QDate.generateCurrentSestion()
                Tracker.track(event: QSearchBuryPoint.SearchPageSearchHistoryAreaSearchWordButtonClick, properties: ["SourcePage":self.fromView, "SearchWord":keywords, "IsDefaultFillWord": QTools.containsWorids(wordArray: self.shadingWordArr, keyword: keywords), "SearchSession": ShareData.instance.searchSessionID])
                
            } else {
                let maxCount = self.collectionView(collectionView, numberOfItemsInSection: indexPath.section)
                if indexPath.item >= maxCount - 1 {
                    self.searchHistoryShowAll =  !self.searchHistoryShowAll
                    collectionView.reloadData()
                } else {
                    let keywords = SiSYPHEAuth.isSignIn ? searchHistoryDataArr[indexPath.item] : self.getLocalHistory()[indexPath.item]
                    isClickHistoryOrDiscoveryWord = true
                    self.showResultVC(keywords: keywords)
                    
                    //埋点生成sessionID
                    ShareData.instance.searchSessionID = QDate.generateCurrentSestion()
                    Tracker.track(event: QSearchBuryPoint.SearchPageSearchHistoryAreaSearchWordButtonClick, properties: ["SourcePage":self.fromView, "SearchWord":keywords, "IsDefaultFillWord": QTools.containsWorids(wordArray: self.shadingWordArr, keyword: keywords), "SearchSession": ShareData.instance.searchSessionID])
                    
                }
            }
        }
        
    }
    
    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        self.searchField.resignFirstResponder()
    }
}
