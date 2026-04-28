//
//  SearchRootVC.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/7/6.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen

import RxDataSources
import SiSYPHEUIKit
import SiSYPHEUrlRoutes
import UIKit
import URLNavigator

class SearchRootVC: SBaseViewController {
    // 首页，商城页，带过来的底纹词
    var keywords: String?
    var showResultAfterAppear: Bool = false
    var shadingWord = ""
    var fromView = "其它"
    var shadingWordArr = [ShadingWordModel]()
    var isClickHistoryOrDiscoveryWord = false
    var isClickRootPage_SearchAndKeyboardBtn = false
    // 是否为底纹框词(埋点使用)
    var IsDefaultFilled_EVar = "否"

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

    let searchViewListModel = NewSearchViewModel.shareInteface

    var dissBlock: Function?
    lazy var titleView = UIView().then { view in
        view.backgroundColor = UIColor.color_background_gray_1
    }

    lazy var searchField = UITextField().then { textField in
        textField.enablesReturnKeyAutomatically = false
        textField.returnKeyType = .search
        textField.clearButtonMode = .whileEditing
        textField.backgroundColor = UIColor.white
        textField.cornerRadius = 16
        textField.font = .xRegular(14)
        let leftView = UIView(frame: CGRect(x: 0, y: 0, width: 36, height: 36))
        let leftButton = UIButton().then { button in
            button.frame = CGRect(x: 12, y: 8, width: 20, height: 20)
            button.isUserInteractionEnabled = false
            button.setImage(R.image.storeIconSearch()?.si.imageWithTintColor(color: UIColor.color_text_icon_black_4), for: .normal)
        }
        leftView.addSubview(leftButton)
        textField.leftView = leftView
        textField.leftViewMode = .always

        textField.rx.controlEvent(.editingDidBegin).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.isShowResult = false
            self.searchAssociateView.searchKeyword = textField.text
            if let keywords = textField.text, keywords.trimmed.count > 0 {
                self.scannerButton.isHidden = true
                let maxNumer = 300
                if keywords.trimmed.count >= maxNumer {
                    textField.text = String(textField.text!.prefix(maxNumer))
                }
                let content = "\(textField.text ?? "")"
                let resultContent = content.trimmingCharacters(in: .whitespaces)
                if !resultContent.isEmpty {
                    // searchType可用值:1-综合,2-商品,3-文章,4-用户,5-文创
                    self.newSearchViewModel.getAssociateWord(searchKey: keywords, searchType: "1")
                } else {
                    self.searchAssociateView.isHidden = true
                    self.searchAssociateView.list = []
                }
            } else {
                self.scannerButton.isHidden = false
                self.searchAssociateView.isHidden = true
                self.searchAssociateView.list = []
            }
        }).disposed(by: self.rx.disposeBag)

        textField.rx.controlEvent(.editingChanged).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.isShowResult = false
            self.searchAssociateView.searchKeyword = textField.text
            self.scannerButton.isHidden = (textField.text?.count ?? 0) > 0
            let selectRange = textField.markedTextRange
            if selectRange == nil || selectRange?.isEmpty == true {
                if let keywords = textField.text, keywords.trimmed.count > 0 {
                    let maxNumer = 300
                    if keywords.trimmed.count >= maxNumer {
                        textField.text = String(textField.text!.prefix(maxNumer))
                    }
                    let content = "\(textField.text ?? "")"
                    let resultContent = content.trimmingCharacters(in: .whitespaces)
                    if !resultContent.isEmpty {
                        // searchType可用值:1-综合,2-商品,3-文章,4-用户,5-文创
                        self.newSearchViewModel.getAssociateWord(searchKey: keywords, searchType: "1")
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

        textField.rx.controlEvent(.editingDidEndOnExit).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            if textField.text?.count ?? 0 <= 0, self.shadingWord == "搜书名/搜作者/搜分类" || self.shadingWord == "搜文创好物" {
                SIToast.makeToast("关键字不能为空", .warning)
                return
            }
            self.isShowResult = true
            let content = "\(textField.text ?? "")"
            let resultContent = content.trimmingCharacters(in: .whitespaces)
            ShareData.instance.searchSessionID = QDate.generateCurrentSestion()
            guard let keywords = textField.text, keywords.trimmed.count > 0, resultContent.trimmed.count > 0 else {
                // GRO点击事件埋点-- 键盘搜索
                self.IsDefaultFilled_EVar = "是"
                // 埋点
                Tracker.track(event: QSearchBuryPoint.SearchPageSearchButtonClick, properties: ["SourcePage": self.fromView, "SearchWord": self.shadingWord, "IsDefaultFillWord": self.IsDefaultFilled_EVar, "SearchSession": ShareData.instance.searchSessionID])

                self.isClickHistoryOrDiscoveryWord = false
                self.isClickRootPage_SearchAndKeyboardBtn = true
                self.showResultVC(keywords: self.shadingWord)
                return
            }
            self.isClickRootPage_SearchAndKeyboardBtn = false
            self.showResultVC(keywords: keywords)
            // 埋点

            self.IsDefaultFilled_EVar = QTools.containsWorids(wordArray: self.shadingWordArr, keyword: keywords)

            Tracker.track(event: QSearchBuryPoint.SearchPageSearchButtonClick, properties: ["SourcePage": self.fromView, "SearchWord": self.shadingWord, "IsDefaultFillWord": "否", "SearchSession": ShareData.instance.searchSessionID])

        }).disposed(by: self.rx.disposeBag)

        textField.rx.controlEvent(.editingDidEnd).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.searchAssociateView.searchKeyword = textField.text
        }).disposed(by: self.rx.disposeBag)
    }

    // 返回按钮
    lazy var backButton = UIButton().then {
        $0.setImage(R.image.search_newBack(), for: .normal)
        $0.rx.tap.subscribe(onNext: { [weak self] _ in
            self?.edgeGesturePressed()
        }).disposed(by: self.rx.disposeBag)
    }

    lazy var scannerButton = UIButton().then { button in
        button.setImage(R.image.home_scanner_icon()?.si.imageWithTintColor(color: UIColor.color_text_icon_black_4), for: .normal)
        button.addTarget(self, action: #selector(scannerButtonClicked), for: .touchUpInside)
    }

    // 搜索按钮
    lazy var searchBtn = UIButton().then {
        $0.setTitle("搜索", for: .normal)
        $0.setTitleColor(.black, for: .normal)
        $0.titleLabel?.font = .xRegular(14)

        $0.rx.tap.subscribe(onNext: { [weak self] _ in
            if self?.searchField.text?.count ?? 0 <= 0, self?.shadingWord == "搜书名/搜作者/搜分类" || self?.shadingWord == "搜文创好物" {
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

                // 埋点
                Tracker.track(event: QSearchBuryPoint.SearchPageSearchButtonClick, properties: ["SourcePage": self?.fromView ?? "", "SearchWord": self?.searchField.text ?? "", "IsDefaultFillWord": self?.IsDefaultFilled_EVar ?? "", "SearchSession": ShareData.instance.searchSessionID])

                self?.isClickRootPage_SearchAndKeyboardBtn = true
                self?.showResultVC(keywords: self?.searchField.text ?? "")
            } else {
                // GRO点击事件埋点
                self?.IsDefaultFilled_EVar = "是"
                // 埋点
                Tracker.track(event: QSearchBuryPoint.SearchPageSearchButtonClick, properties: ["SourcePage": self?.fromView ?? "", "SearchWord": self?.shadingWord ?? "", "IsDefaultFillWord": self?.IsDefaultFilled_EVar ?? "", "SearchSession": ShareData.instance.searchSessionID])

                self?.isClickRootPage_SearchAndKeyboardBtn = true
                self?.showResultVC(keywords: self?.shadingWord ?? "")
            }
        }).disposed(by: self.rx.disposeBag)
    }

    lazy var searchAssociateView = SearchLenovoswordView().then { view in
        view.fromView = self.fromView
        view.isHidden = true
    }

    lazy var searchCollectionView: UICollectionView = {
        let layout = VerticalLeftAlignmentFlowLayout()
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = UIColor.color_background_gray_1
        if #available(iOS 11.0, *) {
            collectionView.contentInsetAdjustmentBehavior = .never
        } else {
            self.automaticallyAdjustsScrollViewInsets = false
        }
        collectionView.contentInset = UIEdgeInsets(top: 0, left: 0, bottom: QHeightBottom, right: 0)
        collectionView.register(supplementaryViewOfKind: UICollectionView.elementKindSectionHeader, withClass: SearchSectionHeaderView.self)
        collectionView.register(cellWithClass: SearchHistoryItemCell.self)
        collectionView.register(cellWithClass: SearchEntryGroupCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.alwaysBounceVertical = true
        return collectionView
    }()
    
    deinit {
        NotificationCenter.default.removeObserver(self)
    }

    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        Tracker.track(event: QBuryPoint.SearchPageView, properties: ["SourcePage": fromView])
    }

    override func viewDidLoad() {
        super.viewDidLoad()
        addPopEdgeGesture()
        self.viewLayout()
        self.bind()

        /// 没有传入时 去获取
        if self.shadingWordArr.count < 1 {
            // 获取底纹词
            self.searchViewListModel.shadingWordRelay.subscribe(onNext: { [weak self] _ in
                guard let self = self else { return }
                UIView.performWithoutAnimation {
                    let model = self.searchViewListModel.shadingWordRelay.value
                    self.shadingWord = model.first?.shadingKey ?? ""
                    self.shadingWordArr = model
                }
            }).disposed(by: self.rx.disposeBag)
            self.searchViewListModel.getShadingWord(searchShadingChannel: "2")
        }

        self.searchAssociateView.selectKeywordBlock = { [weak self] keyword in
            if let keywords = keyword as? String {
                self?.isShowResult = true
                self?.isClickHistoryOrDiscoveryWord = true
                self?.showResultVC(keywords: keywords)
            }
        }
        self.searchAssociateView.selectAddKeywordBlock = { [weak self] keyword in
            if let keywords = keyword as? String {
                self?.searchField.text = keywords
                self?.searchAssociateView.searchKeyword = keywords
                // searchType可用值:1-综合,2-商品,3-文章,4-用户,5-文创
                self?.newSearchViewModel.getAssociateWord(searchKey: keywords, searchType: "1")
            }
        }

        if !showResultAfterAppear {
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.4) {
                self.searchField.becomeFirstResponder()
            }
        }

        NotificationCenter.default.addObserver(self, selector: #selector(getNewSearchHistoryNoti(_:)), name: NSNotification.Name(rawValue: SearchResultVC.BackToGetNewSearchHistoryNotification), object: nil)

        self.titleView.transform.tx = -38
        searchCollectionView.transform.ty = 40

        UIView.animate(withDuration: 0.25, animations: {
            self.titleView.transform.tx = 0
            self.searchCollectionView.transform.ty = 0
        })

        self.customNavBarView.backgroundColor = UIColor.color_background_gray_1
    }
    
    override func viewDidAppear(_ animated: Bool) {
        super.viewDidAppear(animated)
        if let keywords = keywords, showResultAfterAppear {
            showResultAfterAppear = false
            showResultVC(keywords: keywords, backToRoot: true)
        }
    }

    @objc func getNewSearchHistoryNoti(_: Notification) {
        self.newSearchViewModel.getSearchPageBaseInfo(searchPageDetailChannel: "1")
    }

    func viewLayout() {
        self.view.backgroundColor = UIColor.color_background_gray_1
        self.view.addSubview(self.titleView)
        self.titleView.snp.makeConstraints { maker in
            maker.leading.trailing.equalToSuperview()
            maker.top.equalToSuperview().offset(QHeightStatus)
            maker.height.equalTo(44)
        }

        self.titleView.addSubview(self.backButton)
        self.backButton.snp.makeConstraints { maker in
            maker.top.bottom.equalToSuperview()
            maker.width.equalTo(36)
            maker.left.equalToSuperview().offset(16)
        }

        self.titleView.addSubview(self.searchBtn)
        self.searchBtn.snp.makeConstraints { maker in
            maker.top.right.bottom.equalToSuperview()
            maker.width.equalTo(60)
        }

        self.titleView.addSubview(self.searchField)
        self.searchField.snp.makeConstraints { maker in
            maker.left.equalTo(backButton.snp.right)
            maker.right.equalTo(searchBtn.snp.left)
            maker.top.equalToSuperview().offset(6)
            maker.bottom.equalToSuperview().offset(-6)
        }

        self.titleView.addSubview(self.scannerButton)
        self.scannerButton.snp.makeConstraints { make in
            make.right.equalTo(self.searchField.snp.right).offset(-16)
            make.centerY.equalTo(self.searchField.snp.centerY)
            make.width.height.equalTo(20)
        }
        self.scannerButton.si.setEnlargeEdge(top: 10, bottom: 10, left: 16, right: 16)

        self.view.addSubview(self.searchCollectionView)
        self.searchCollectionView.snp.makeConstraints { maker in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(self.titleView.snp.bottom)
        }

        self.view.addSubview(self.searchAssociateView)
        self.searchAssociateView.snp.makeConstraints { maker in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(self.titleView.snp.bottom)
        }
    }

    func bind() {
        if self.shadingWord.isEmpty {
            // 获取底纹词
            self.newSearchViewModel.shadingWordRelay.subscribe(onNext: { [weak self] _ in
                guard let self = self else { return }
                let model = self.newSearchViewModel.shadingWordRelay.value
                self.shadingWordArr = model
                self.shadingWord = model.first?.shadingKey ?? "搜索"
                // 默认占位文字由前页带过来
                self.searchField.attributedPlaceholder = NSAttributedString(string: self.shadingWord, attributes: [.foregroundColor: UIColor.color_text_icon_black_5])
            }).disposed(by: self.rx.disposeBag)
            self.newSearchViewModel.getShadingWord(searchShadingChannel: "2")
        }

        // 新的联想词
        self.newSearchViewModel.associateWordRelay.asDriver().drive(onNext: { [weak self] _ in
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
        self.newSearchViewModel.getSearchPageBaseInfo(searchPageDetailChannel: "1")

        // 默认占位文字由前页带过来
        self.searchField.attributedPlaceholder = NSAttributedString(string: shadingWord, attributes: [.foregroundColor: UIColor.color_text_icon_black_5])
    }
    
    override func edgeGesturePressed() {
        searchField.resignFirstResponder()
        UIView.animate(withDuration: 0.25, animations: {
            self.titleView.transform.tx = -38
        })
        navigationController?.dismiss(animated: true)
    }

    @objc private func scannerButtonClicked() {
        self.searchField.resignFirstResponder()
        routeToURL(SiSYPHEURLPathMap.routeScanScanBook.rawValue)
    }
    
    func showResultVC(keywords: String, backToRoot: Bool = false) {
        var words = keywords
        self.searchField.resignFirstResponder()

        let resultVC = SearchResultVC()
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
            if backToRoot {
                self.navigationController?.dismiss(animated: true)
            } else {
                DispatchQueue.main.async {
                    self.searchField.becomeFirstResponder()
                }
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
            SearchHistoryKit.shared.addSearchHistoryToCloud(searchKey: words.trim(), searchTime: time, searchDiscoveryChannel: 1)
        }

        DispatchQueue.main.asyncAfter(deadline: .now() + 0.2) {
            self.searchCollectionView.reloadData()
            self.searchAssociateView.isHidden = true
            self.searchAssociateView.list = []
            self.searchField.text = ""
        }
    }
    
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

        newSearchViewModel.deleteLocalSearchHistory(searchPageDetailChannel: 1)
    }
}

extension SearchRootVC: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    func numberOfSections(in collectionView: UICollectionView) -> Int {
        return 2
    }

    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        if section == 0 {
            var itemAllWidth = 16
            var count = 0

            let arr = SiSYPHEAuth.isSignIn ? searchHistoryDataArr : SearchHistoryKit.shared.getSearchHistoryList()
            for historyKeyword in arr {
                // 下一个宽度
                let nextItemWidth = Int(SearchHistoryItemCell.calculateCellSize(itemTitle: historyKeyword).width + 11)
                let totalWidth = (itemAllWidth + nextItemWidth)
                if totalWidth > Int(QWidthScreen) && itemAllWidth < Int(QWidthScreen) {
                    itemAllWidth = (itemAllWidth + (Int(QWidthScreen) - itemAllWidth % Int(QWidthScreen)) + 16) // 16换行开始宽度
                } else if totalWidth > Int(QWidthScreen) * 2 && (itemAllWidth > Int(QWidthScreen) && itemAllWidth < Int(QWidthScreen) * 2) {
                    itemAllWidth = (itemAllWidth + (Int(QWidthScreen) - itemAllWidth % Int(QWidthScreen)) + 16)
                } else if totalWidth > Int(QWidthScreen) * 3 && (itemAllWidth > Int(QWidthScreen) * 2 && itemAllWidth < Int(QWidthScreen) * 3) {
                    itemAllWidth = (itemAllWidth + (Int(QWidthScreen) - itemAllWidth % Int(QWidthScreen)) + 16)
                } else if totalWidth > Int(QWidthScreen) * 4 && (itemAllWidth > Int(QWidthScreen) * 3 && itemAllWidth < Int(QWidthScreen) * 4) {
                    itemAllWidth = (itemAllWidth + (Int(QWidthScreen) - itemAllWidth % Int(QWidthScreen)) + 16)
                    break
                }
                // 新增下一个宽度
                itemAllWidth = (itemAllWidth + nextItemWidth)
                count = (count + 1)
            }
            if itemAllWidth <= Int(QWidthScreen) * 2 {
                noNeedShowAll = true
                return arr.count
            } else {
                noNeedShowAll = false
                if searchHistoryShowAll == true {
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
                        // 下一个宽度
                        let nextItemWidth = Int(SearchHistoryItemCell.calculateCellSize(itemTitle: historyKeyword).width + 12 - 1)
                        let totalWidth = (itemAllWidth + nextItemWidth)
                        if totalWidth > Int(QWidthScreen) && itemAllWidth < Int(QWidthScreen) {
                            itemAllWidth = (itemAllWidth + (Int(QWidthScreen) - itemAllWidth % Int(QWidthScreen)) + 16) // 16换行开始宽度
                        } else if totalWidth > Int(QWidthScreen) * 2 && (itemAllWidth > Int(QWidthScreen) && itemAllWidth < Int(QWidthScreen) * 2) {
                            itemAllWidth = (itemAllWidth + (Int(QWidthScreen) - itemAllWidth % Int(QWidthScreen)) + 16)
                        } else if totalWidth > Int(QWidthScreen) * 3 && (itemAllWidth > Int(QWidthScreen) * 2 && itemAllWidth < Int(QWidthScreen) * 3) {
                            itemAllWidth = (itemAllWidth + (Int(QWidthScreen) - itemAllWidth % Int(QWidthScreen)) + 16)
                        } else if totalWidth > Int(QWidthScreen) * 4 && (itemAllWidth > Int(QWidthScreen) * 3 && itemAllWidth < Int(QWidthScreen) * 4) {
                            itemAllWidth = (itemAllWidth + (Int(QWidthScreen) - itemAllWidth % Int(QWidthScreen)) + 16)
                        }
                        // 新增下一个宽度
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

            let historyList = SiSYPHEAuth.isSignIn ? searchHistoryDataArr : SearchHistoryKit.shared.getSearchHistoryList()
            cell.titleButton.setImage(nil, for: .normal)
            cell.titleButton.setTitle("", for: .normal)
            /// 0607背景色变化
            cell.contentBackView.backgroundColor = UIColor.white
            cell.titleButton.setTitleColor(UIColor.color_text_icon_black_2, for: .normal)

            if noNeedShowAll == true {
                cell.titleButton.setTitle(historyList[indexPath.item], for: .normal)
            } else {
                let maxCount = self.collectionView(collectionView, numberOfItemsInSection: indexPath.section)
                if indexPath.item >= maxCount - 1 {
                    cell.isTopButtonStyle = true
                    if searchHistoryShowAll == false {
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
            cell.modelArray = searchDiscoveryDataArr
            return cell
        }
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        if indexPath.section == 0 {
            let historyList = SiSYPHEAuth.isSignIn ? searchHistoryDataArr : SearchHistoryKit.shared.getSearchHistoryList()
            if noNeedShowAll == true {
                let title = historyList.count > indexPath.item ? historyList[indexPath.item] : ""
                return SearchHistoryItemCell.calculateCellSize(itemTitle: title, true, true, false)
            } else {
                let maxCount = self.collectionView(collectionView, numberOfItemsInSection: indexPath.section)
                if indexPath.item >= maxCount - 1 {
                    return CGSize(width: 32, height: 32)
                } else {
                    let count = (self.collectionView(collectionView, numberOfItemsInSection: indexPath.section) - 1)
                    return SearchHistoryItemCell.calculateCellSize(itemTitle: historyList[indexPath.item],
                                                                   false, searchHistoryShowAll, indexPath.row == count - 1)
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
                header.rightSubject.subscribe(onNext: { [weak self] _ in
                    guard let `self` = self else { return }
                    self.searchField.resignFirstResponder()
                    // 删除搜索历史时，二次弹框
                    CommonAlertView.exp_show("确定删除全部历史记录？", nil, "取消", "确定") { [weak self] confirm in
                        guard let self = self else { return }
                        if confirm {
                            SearchHistoryKit.shared.removeAllSearchHistory()
                            SearchHistoryKit.shared.uploadHistoryArr.removeAll()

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
            let historyList = SiSYPHEAuth.isSignIn ? searchHistoryDataArr : SearchHistoryKit.shared.getSearchHistoryList()
            return historyList.count > 0 ? SearchSectionHeaderView.cellSize : .zero
        } else {
            return .zero
        }
    }

    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        if indexPath.section == 0 {
            if noNeedShowAll == true {
                var keywords = ""
                if SiSYPHEAuth.isSignIn {
                    if searchHistoryDataArr.count > indexPath.item {
                        keywords = searchHistoryDataArr[indexPath.item]
                    }
                } else {
                    if SearchHistoryKit.shared.getSearchHistoryList().count > indexPath.item {
                        keywords = SearchHistoryKit.shared.getSearchHistoryList()[indexPath.item]
                    }
                }
                isClickHistoryOrDiscoveryWord = true
                showResultVC(keywords: keywords)
                // 埋点生成sessionID
                ShareData.instance.searchSessionID = QDate.generateCurrentSestion()
                Tracker.track(event: QSearchBuryPoint.SearchPageSearchHistoryAreaSearchWordButtonClick, properties: ["SourcePage": fromView, "SearchWord": keywords, "IsDefaultFillWord": QTools.containsWorids(wordArray: shadingWordArr, keyword: keywords), "SearchSession": ShareData.instance.searchSessionID])
            } else {
                let maxCount = self.collectionView(collectionView, numberOfItemsInSection: indexPath.section)
                if indexPath.item >= maxCount - 1 {
                    searchHistoryShowAll = !searchHistoryShowAll
                    collectionView.reloadData()
                } else {
                    let keywords = SiSYPHEAuth.isSignIn ? searchHistoryDataArr[indexPath.item] : SearchHistoryKit.shared.getSearchHistoryList()[indexPath.item]
                    isClickHistoryOrDiscoveryWord = true
                    showResultVC(keywords: keywords)
                    // 埋点生成sessionID
                    ShareData.instance.searchSessionID = QDate.generateCurrentSestion()
                    Tracker.track(event: QSearchBuryPoint.SearchPageSearchHistoryAreaSearchWordButtonClick, properties: ["SourcePage": fromView, "SearchWord": keywords, "IsDefaultFillWord": QTools.containsWorids(wordArray: shadingWordArr, keyword: keywords), "SearchSession": ShareData.instance.searchSessionID])
                }
            }
        }
    }

    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        searchField.resignFirstResponder()
    }
}
