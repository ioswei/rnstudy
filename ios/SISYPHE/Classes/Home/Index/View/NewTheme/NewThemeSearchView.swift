//
//  NewThemeSearchView.swift
//  SISYPHE
//
//  Created by 张传海 on 2023/5/17.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen

import UIKit
import SiSYPHEUrlRoutes

class NewThemeSearchView: QModalView {
    /// 总内容高度
    private static let kViewHeight = QHeightScreen-89.fit
    
    /// 搜索历史
    var searchHistoryDataArr = [String]()
    
    let searchViewModel = SearchViewModel()
    /// true 展开 false 关闭
    var searchHistoryShowAll: Bool = false
    /// true 不需要展开，关闭功能
    var noNeedShowAll = false
    var isShowResult: Bool = false
    
    //判断是否为点击主动点击 搜索按钮
    var isTouchSearch: Bool = false
    
    /// 搜索历史相关的viewmodel
    var newSearchViewModel = NewSearchViewModel()
    
    // 搜索框
    lazy var searchField = UITextField().then { textField in
        textField.placeholder = "搜索主题"
        textField.font = .xRegular(14)
//        text.delegate = self
        textField.returnKeyType = .search
        textField.clearButtonMode = .whileEditing
//        text.addTarget(self, action: #selector(searchFieldChange), for: .editingChanged)
        textField.rx.controlEvent(.editingDidBegin).subscribe(onNext: { [weak self](_) in
            guard let self = self else { return }
            self.isShowResult = false
            self.searchResultView.isHidden = true
            self.searchAssociateView.searchKeyword = textField.text
            self.searchRightBt.isSelected = (textField.text?.count ?? 0) > 0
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
                        self.updateSearchData(key: content)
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
        textField.rx.controlEvent(.editingChanged).subscribe(onNext: { [weak self](_) in
            guard let self = self else { return }
            self.isShowResult = false
            self.searchAssociateView.searchKeyword = textField.text
            self.searchRightBt.isSelected = (textField.text?.count ?? 0) > 0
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
                        self.updateSearchData(key: content)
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
            let content = "\(textField.text ?? "")"
            let resultContent =  content.trimmingCharacters(in: .whitespaces)
            guard let keywords = textField.text, keywords.trimmed.count > 0, resultContent.trimmed.count > 0 else {
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.01) {
                    QToast(message: R.string.localizable.searchKeywordsEmpty())
                    textField.text = ""
                }
                return
            }
            self.turnSearchResult(keywords: keywords)
        }).disposed(by: self.rx.disposeBag)
        textField.rx.controlEvent(.editingDidEnd).subscribe(onNext: { [weak self](_) in
            guard let self = self else { return }
        }).disposed(by: self.rx.disposeBag)
    }
    
    /// 搜索view
    lazy var searchBackView = UIView().then { view in
        view.si.viewRadius(23.5)
        view.backgroundColor = .xF5F5F5
    }
    
    /// 搜索框左侧图片
    lazy var inputLeftView = UIImageView().then { view in
        view.image = R.image.fb_location_search()?.scaled(toWidth: 20)
    }
    
    lazy var searchRightBt = NoHighlightButton().then { button in
        button.setTitle("取消", for: .normal)
        button.setTitle("搜索", for: .selected)
        button.titleLabel?.font = .xRegular(14)
        button.setTitleColor(.black, for: .normal)
        button.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] (_) in
            guard let `self` = self else { return }
            self.searchButtonPressed()
        }).disposed(by: self.rx.disposeBag)
    }
    
    lazy var searchCollectionView: UICollectionView = {
        let layout = VerticalLeftAlignmentFlowLayout()
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .white
        collectionView.contentInsetAdjustmentBehavior = .never
        collectionView.register(supplementaryViewOfKind: UICollectionView.elementKindSectionHeader, withClass: SearchSectionHeaderView.self)
        collectionView.register(cellWithClass: SearchHistoryItemCell.self)
        collectionView.register(cellWithClass: NewMyThemePreviewCell.self)
        collectionView.dataSource = self
        collectionView.delegate =  self
        collectionView.alwaysBounceVertical = true
        collectionView.showsVerticalScrollIndicator = false
        return collectionView
    }()
    
    /// 搜索联想词页面
    lazy var searchAssociateView = SearchLenovoswordView().then { (view) in
        view.fromView = "主题选书"
        view.isHidden = true
    }
    
    /// 搜索结果
    lazy var searchResultView = NewThemeSearchResultView().then { view in
        view.isHidden = true
    }
    
    // MARK: - 搜索
    var viewModel: ThemeSearchViewModel = ThemeSearchViewModel()
    /// 无搜索数据时 ，底部推荐列表
    let viewListModel = ThemeListViewModel()
    
    func updateSearchData(key: String) {
        self.viewModel.keyword = key
        self.viewModel.fetchSearchTopicList(firstPage: true,
                                    showsLoading: false)
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backViewHeight = Self.kViewHeight
        titleLabel.text = "搜索主题"
        titleLabel.font = .xRegular(16)
        initViews()
        bind()
    }
    
    func initViews() {
        backView.addSubviews([searchBackView,searchRightBt,searchCollectionView])
        searchBackView.addSubviews([inputLeftView,searchField])
        inputLeftView.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalToSuperview().offset(14)
            make.size.equalTo(CGSize(width: 16, height: 16))
        }
        
        searchField.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(34)
            make.height.centerY.equalToSuperview()
            make.right.equalToSuperview().inset(4)
        }
        
        searchBackView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(17)
            make.right.equalToSuperview().inset(56)
            make.height.equalTo(47)
            make.top.equalToSuperview().offset(52)
        }
        
        searchRightBt.snp.makeConstraints { make in
            make.centerY.equalTo(searchBackView)
            make.right.equalToSuperview()
            make.width.equalTo(56)
            make.height.height.equalTo(47)
        }
        
        searchCollectionView.snp.makeConstraints { (maker) in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(searchBackView.snp.bottom).offset(8)
        }
        
        backView.addSubview(searchAssociateView)
        searchAssociateView.snp.makeConstraints { (maker) in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(searchBackView.snp.bottom).offset(8)
        }
        
        backView.addSubview(searchResultView)
        searchResultView.snp.makeConstraints { maker in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(searchBackView.snp.bottom).offset(8)
        }
        
    }
    
    func bind() {
        //获取搜索历史
        self.newSearchViewModel.getSearchPageBaseInfoRelay.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            UIView.performWithoutAnimation {
                let model = self.newSearchViewModel.getSearchPageBaseInfoRelay.value
                if let history = model.searchHistory {
                    self.searchHistoryDataArr = history
                }
                // 刷新
                self.searchCollectionView.reloadData()
            }
        }).disposed(by: self.rx.disposeBag)
        self.newSearchViewModel.getSearchPageBaseInfo(searchPageDetailChannel: "6")
        
        //热门主题
        viewListModel.themeListRelay.skip(1).subscribe(onNext: { [weak self] listModel in
            guard let self = self else { return }
            self.searchCollectionView.reloadData()
        }).disposed(by: rx.disposeBag)
        viewListModel.fetchTopicList(categoryCode: "", type: .hot, filterCode: false)
        QLoadActivity.share.loading()
        
        //搜索结果
        viewModel.themeListRelay.skip(1).subscribe(onNext: { [weak self](model) in
            guard let self = self else { return }
            self.searchAssociateView.isHidden = false
            var words = [ConnectWord]()
            model.forEach { obj in
                let word = ConnectWord()
                word.associationalWord = obj.tagName
                words.append(word)
            }
            self.searchAssociateView.searchKeyword = self.searchField.text?.trim()
            self.searchAssociateView.list = words
            
        }).disposed(by: self.rx.disposeBag)
        //联想词 点击事件
        searchAssociateView.selectKeywordBlock = { [weak self] (keyword) in
            guard let `self` = self else { return }
            if let keywords = keyword as? String {
                self.turnSearchResult(keywords: keywords)
            }
        }

        DispatchQueue.main.asyncAfter(deadline: .now()+0.4) {
            self.searchField.becomeFirstResponder()
        }
        
        searchResultView.closeBlock = {
//            self?.dismiss()
        }
        
    }
     
    //搜索按钮点击事件
    func searchButtonPressed() {
        if searchRightBt.isSelected {
            //搜索
            isTouchSearch = true
            
            searchResultView.keyWord = searchField.text ?? ""
            searchResultView.isHidden = false
            endEditing(true)
        } else {
            //取消
            dismiss()
        }
    }
    
    //跳转搜索结果
    func turnSearchResult(keywords: String) {
        ///刷新搜索历史
        searchHistoryDataArr.insert(keywords, at: 0)
        searchCollectionView.reloadData()
        
        searchRightBt.isSelected = true
        searchResultView.keyWord = keywords
        searchResultView.isHidden = false
        searchField.text = keywords
        endEditing(true)
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        backView.si.roundCorners([.topLeft, .topRight], radius: 16.fit)
    }
    
}

extension NewThemeSearchView: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    func numberOfSections(in collectionView: UICollectionView) -> Int {
        return 2
    }

    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        if section == 0 {
            var itemAllWidth: Int = 16
            var count = 0
            
            let arr = SiSYPHEAuth.isSignIn ? searchHistoryDataArr : SearchHistoryKit.sharedThemeList.getSearchHistoryList()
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
            return viewListModel.themeListRelay.value.count > 6 ? 6 : viewListModel.themeListRelay.value.count
        }
    }

    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        if indexPath.section == 0 {
            let cell = collectionView.dequeueReusableCell(withClass: SearchHistoryItemCell.self, for: indexPath)
            
            let historyList = SiSYPHEAuth.isSignIn ? searchHistoryDataArr : SearchHistoryKit.sharedThemeList.getSearchHistoryList()
            cell.titleButton.setImage(nil, for: .normal)
            cell.titleButton.setTitle("", for: .normal)
            if self.noNeedShowAll == true {
                cell.titleButton.setTitle(historyList[indexPath.item], for: .normal)
            } else {
                let maxCount = self.collectionView(collectionView, numberOfItemsInSection: indexPath.section)
                if indexPath.item >= maxCount - 1 {
                    cell.isTopButtonStyle = true
                    if self.searchHistoryShowAll == false {
                        cell.titleButton.setImage(R.image.search_history_all(), for: .normal)
                    } else {
                        cell.titleButton.setImage(R.image.search_history_all_up(), for: .normal)
                    }
                } else {
                    cell.isTopButtonStyle = false
                    cell.titleButton.setTitle(historyList[indexPath.item], for: .normal)
                }
            }
            return cell
        } else {
            let cell = collectionView.dequeueReusableCell(withClass: NewMyThemePreviewCell.self, for: indexPath)
            cell.mainView.backgroundColor = UIColor.adapterColor(kThemeBackColorArray[indexPath.row%6])
            cell.configTheme(model: viewListModel.themeListRelay.value[indexPath.row])
            cell.setRankIndex(index: indexPath.row + 1)
            return cell
        }
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        if indexPath.section == 0 {
            let historyList = SiSYPHEAuth.isSignIn ? searchHistoryDataArr : SearchHistoryKit.sharedThemeList.getSearchHistoryList()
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
            return CGSize(width: 166.fit, height: 160.fit)
        }
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, insetForSectionAt section: Int) -> UIEdgeInsets {
        return UIEdgeInsets(top: section == 0 ? -2 : 0, left: 16.fit, bottom: section == 1 ? QHeightBottom : 7, right: 16.fit)
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, minimumLineSpacingForSectionAt section: Int) -> CGFloat {
        return 18
    }

    func collectionView(_ collectionView: UICollectionView, viewForSupplementaryElementOfKind kind: String, at indexPath: IndexPath) -> UICollectionReusableView {
        if kind == UICollectionView.elementKindSectionHeader {
            let header = collectionView.dequeueReusableSupplementaryView(ofKind: kind, withClass: SearchSectionHeaderView.self, for: indexPath)
            header.rightButton.isHidden = false
            if indexPath.section == 0 {
                header.titleLabel.text = "搜索历史"
                header.setupRightButton(image: R.image.ic_search_delete())
                header.rightSubject.subscribe(onNext: { (_) in
                    
                    self.searchField.resignFirstResponder()
                    // 删除搜索历史时，二次弹框
                    CommonAlertView.exp_show("确定删除全部历史记录？", nil, "取消", "确定") { confirm in
                        if confirm {
                            if SiSYPHEAuth.isSignIn { // 登录情况下，调接口
                                self.newSearchViewModel.deleteLocalSearchHistoryRelay.subscribe(onNext: { [weak self] _ in
                                    guard let self = self else { return }
                                    UIView.performWithoutAnimation {
                                        QToast(message: "删除成功")
                                        self.searchHistoryDataArr.removeAll()
                                        self.searchCollectionView.reloadData()
                                    }
                                }).disposed(by: self.rx.disposeBag)
                                self.newSearchViewModel.deleteLocalSearchHistory(searchPageDetailChannel: 6)
                            } else { // 未登录 - 删除本地记录后刷新
                                SearchHistoryKit.sharedThemeList.removeAllSearchHistory()
                                QToast(message: "删除成功")
                                self.searchCollectionView.reloadData()
                            }
                        }
                        self.searchField.becomeFirstResponder()
                    }
                }).disposed(by: header.disposeBag)
            } else {
                header.rightButton.isHidden = true
                // 热门主题title 无值时不显示
//                let model = self.newSearchViewModel.getSearchPageBaseInfoRelay.value
//                if let discovery = model.discovery, discovery.count > 0 {
                    header.titleLabel.text = "热门主题"
//                } else {
//                    header.titleLabel.text = ""
//                }
            }
            return header
        }
        return UICollectionReusableView()
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, referenceSizeForHeaderInSection section: Int) -> CGSize {
        if section == 0 {
            let historyList = SiSYPHEAuth.isSignIn ? searchHistoryDataArr : SearchHistoryKit.sharedThemeList.getSearchHistoryList()
            return historyList.count > 0 ? SearchSectionHeaderView.cellSize : .zero
        }
        else {
            return SearchSectionHeaderView.cellSize
        }
    }

    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        
        if indexPath.section == 0 {
            if self.noNeedShowAll == true {
                let keywords = SiSYPHEAuth.isSignIn ? searchHistoryDataArr[indexPath.item] : SearchHistoryKit.sharedThemeList.getSearchHistoryList()[indexPath.item]
                //点击搜索历史
                turnSearchResult(keywords: keywords)
            } else {
                let maxCount = self.collectionView(collectionView, numberOfItemsInSection: indexPath.section)
                if indexPath.item >= maxCount - 1 {
                    self.searchHistoryShowAll =  !self.searchHistoryShowAll
                    collectionView.reloadData()
                } else {
                    let keywords = SiSYPHEAuth.isSignIn ? searchHistoryDataArr[indexPath.item] : SearchHistoryKit.sharedThemeList.getSearchHistoryList()[indexPath.item]
                    //点击搜索历史
                    turnSearchResult(keywords: keywords)
                }
            }
        }
        else {
            //跳转主题详情列表
//            dismiss()
            let model = viewListModel.themeListRelay.value[indexPath.row]
            routeToURL(SiSYPHEURLPathMap.routeMarketThemeSearchBookThemeList.rawValue, ["categoryCode": model.tagCode])
        }
    }

    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        self.searchField.resignFirstResponder()
    }
}
