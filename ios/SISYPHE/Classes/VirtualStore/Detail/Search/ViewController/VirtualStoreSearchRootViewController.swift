//
//  VirtualStoreSearchRootViewController.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/3/15.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import UIKit


/// 虚拟店搜索根目录
class VirtualStoreSearchRootViewController: SBaseViewController {
    
    let searchViewModel = StoreSearchViewModel()
    var stationCode: String?
    /// true 展开 false 关闭
    var searchHistoryShowAll: Bool = false
    /// true 不需要展开，关闭功能
    var noNeedShowAll = false
    var isShowResult: Bool = false
    deinit {
        self.dissBlock?()
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        addPopEdgeGesture()
        self.viewLayout()
        self.pageViewName = "店铺搜索页"
        DispatchQueue.main.asyncAfter(deadline: .now()+0.4) {
            self.searchField.becomeFirstResponder()
        }
    }
    
    override var preferredStatusBarStyle: UIStatusBarStyle {
        return .default
    }
    
    func viewLayout() {
        self.view.backgroundColor = .white
        self.view.addSubview(self.titleView)
        self.titleView.snp.makeConstraints { (maker) in
            maker.leading.trailing.equalToSuperview()
            maker.top.equalToSuperview().offset(QHeightStatus)
            maker.height.equalTo(44)
        }
        
        self.titleView.addSubview(self.cancelButton)
        self.cancelButton.snp.makeConstraints { (maker) in
            maker.top.trailing.bottom.equalToSuperview()
            maker.width.equalTo(60)
        }
        
        self.titleView.addSubview(self.searchField)
        self.searchField.snp.makeConstraints { (maker) in
            maker.leading.equalToSuperview().offset(16)
            maker.top.equalToSuperview().offset(4)
            maker.bottom.equalToSuperview().offset(-4)
            maker.right.equalTo(self.cancelButton.snp.left)
        }
        
        self.view.addSubview(self.searchCollectionView)
        self.searchCollectionView.snp.makeConstraints { (maker) in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(self.titleView.snp.bottom)
        }
    }
    
    func showResultVC(keywords: String) {
        var searchWords = keywords
        self.searchField.resignFirstResponder()
        
        self.searchViewModel.stationCode = self.stationCode ?? ""
        let resultVC = VirtualStoreSearchResultViewController()
        resultVC.dismissBlock = { [weak self] in
            guard let self = self else { return }
            DispatchQueue.main.async {
                self.searchField.becomeFirstResponder()
            }
        }
        resultVC.searchViewModel = self.searchViewModel
        resultVC.keywords = searchWords.trim()
        
        let resultNavigationVC = resultVC.si.addNavigation()
        resultNavigationVC.modalPresentationStyle = .custom
        resultNavigationVC.transitioningDelegate = SearchTransitionAnimator.instance
        self.present(resultNavigationVC, animated: true) {
            resultNavigationVC.transitioningDelegate = SearchTransitionAnimator.instance
        }
        
        
        SearchHistoryKit.sharedVirtualStore.addSearchHistoryItemToList(searchHistory: searchWords.trim())
        self.searchCollectionView.reloadData()
        self.searchField.text = ""
    }
    
    var dissBlock: Function?
    lazy var titleView = UIView().then { (view) in
        view.backgroundColor = .white
    }
    
    lazy var searchField = UITextField().then { (textField) in
        textField.enablesReturnKeyAutomatically = false
        textField.returnKeyType = .search
        textField.clearButtonMode = .whileEditing
        textField.backgroundColor = .xF5F5F5
        textField.cornerRadius = 18
        //textField.becomeFirstResponder()
        textField.attributedPlaceholder = NSAttributedString(string: "搜索店内商品",
                                                             attributes: [.foregroundColor: UIColor(hex: 0xB2B2B0) ?? UIColor.xBFBFBF])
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
        textField.rx.controlEvent(.editingDidBegin).subscribe(onNext: { [weak self](_) in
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
        textField.rx.controlEvent(.editingChanged).subscribe(onNext: { [weak self](_) in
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
        textField.rx.controlEvent(.editingDidEndOnExit).subscribe(onNext: { [weak self](_) in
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
            self.showResultVC(keywords: keywords)
        }).disposed(by: self.rx.disposeBag)
        textField.rx.controlEvent(.editingDidEnd).subscribe(onNext: { [weak self](_) in
            guard let self = self else { return }
            if !self.isShowResult && (textField.text?.count ?? 0) > 0 {
                
            } else {
                
            }
        }).disposed(by: self.rx.disposeBag)
    }
    
    lazy var cancelButton = UIButton().then { (button) in
        button.setTitle("取消", for: .normal)
        button.titleLabel?.font = .xRegular(14)
        button.setTitleColor(.black, for: .normal)
        button.rx.tap.subscribe(onNext: { [weak self] (_) in
            self?.edgeGesturePressed()
        }).disposed(by: self.rx.disposeBag)
    }
    
    lazy var searchCollectionView: UICollectionView = {
        let layout = VerticalLeftAlignmentFlowLayout()
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .white
        if #available(iOS 11.0, *) {
            collectionView.contentInsetAdjustmentBehavior = .never
        } else {
            self.automaticallyAdjustsScrollViewInsets = false
        }
        collectionView.contentInset = UIEdgeInsets.init(top: 0, left: 0, bottom: QHeightBottom, right: 0)
        collectionView.register(supplementaryViewOfKind: UICollectionView.elementKindSectionHeader, withClass: SearchSectionHeaderView.self)
        collectionView.register(cellWithClass: SearchHistoryItemCell.self)
        collectionView.register(cellWithClass: SearchFollowCell.self)
        collectionView.dataSource = self
        collectionView.delegate =  self
        return collectionView
    }()
    
    override func edgeGesturePressed() {
        navigationController?.dismiss(animated: true)
        //埋点
        Tracker.track(event: SysAnalyticsVirtualStoreEventName.xxfgoodssearch_result_cancel.rawValue)
    }
}

extension VirtualStoreSearchRootViewController: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    func numberOfSections(in collectionView: UICollectionView) -> Int {
        return 1
    }
    
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        if section == 0 {
            var itemAllWidth: Int = 16
            var count = 0
            for historyKeyword in SearchHistoryKit.sharedVirtualStore.getSearchHistoryList() {
                //下一个宽度
                let nextItemWidth: Int = Int(SearchHistoryItemCell.calculateCellSize(itemTitle: historyKeyword).width + 16 - 1)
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
                return SearchHistoryKit.sharedVirtualStore.getSearchHistoryList().count
            } else {
                self.noNeedShowAll = false
                if self.searchHistoryShowAll == true {
                    return SearchHistoryKit.sharedVirtualStore.getSearchHistoryList().count + 1
                } else {
                    count = 0
                    itemAllWidth = 16
                    for historyKeyword in SearchHistoryKit.sharedVirtualStore.getSearchHistoryList() {
                        if (itemAllWidth + 30 + 16) > Int(QWidthScreen) * 2 {
                            if (itemAllWidth + 30 + 16) - Int(QWidthScreen) * 2 <= 45 {
                                return count + 1
                            } else {
                                return count
                            }
                        }
                        //下一个宽度
                        let nextItemWidth: Int = Int(SearchHistoryItemCell.calculateCellSize(itemTitle: historyKeyword).width + 16 - 1)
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
            return SearchHistoryKit.sharedVirtualStore.getSearchHistoryList().count
        } else if section == 1 {
            return  0
        } else {
            return  0
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        if indexPath.section == 0 {
            let cell = collectionView.dequeueReusableCell(withClass: SearchHistoryItemCell.self, for: indexPath)
            let historyList = SearchHistoryKit.sharedVirtualStore.getSearchHistoryList()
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
        } else if indexPath.section == 1 {
            let cell = collectionView.dequeueReusableCell(withClass: SearchFollowCell.self, for: indexPath)
            return cell
        } else {
            let cell = collectionView.dequeueReusableCell(withClass: SearchFollowCell.self, for: indexPath)
            return cell
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        if indexPath.section == 0 {
            let historyList = SearchHistoryKit.sharedVirtualStore.getSearchHistoryList()
            if self.noNeedShowAll == true {
                return SearchHistoryItemCell.calculateCellSize(itemTitle: historyList[indexPath.item], true, true, false)
            } else {
                let maxCount = self.collectionView(collectionView, numberOfItemsInSection: indexPath.section)
                if indexPath.item >= maxCount - 1 {
                    return  CGSize.init(width: 30, height: 30)
                } else {
                    let count = (self.collectionView(collectionView, numberOfItemsInSection: indexPath.section) - 1)
                    return SearchHistoryItemCell.calculateCellSize(itemTitle: historyList[indexPath.item],
                                                                   false, self.searchHistoryShowAll, (indexPath.row==count-1))
                }
            }
        } else {
            return SearchFollowCell.cellSize()
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, insetForSectionAt section: Int) -> UIEdgeInsets {
        return UIEdgeInsets(top: 0, left: 16, bottom: 0, right: 0)
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, minimumInteritemSpacingForSectionAt section: Int) -> CGFloat {
        if section == 0 {
            return 16
        } else {
            return 36
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, minimumLineSpacingForSectionAt section: Int) -> CGFloat {
        return 18
    }
    
    func collectionView(_ collectionView: UICollectionView, viewForSupplementaryElementOfKind kind: String, at indexPath: IndexPath) -> UICollectionReusableView {
        if kind == UICollectionView.elementKindSectionHeader {
            let header = collectionView.dequeueReusableSupplementaryView(ofKind: kind, withClass: SearchSectionHeaderView.self, for: indexPath)
            if indexPath.section == 0 {
                header.titleLabel.text = "搜索历史"
                header.setupRightButton(image: R.image.ic_search_delete())
                header.rightSubject.subscribe(onNext: { (_) in
                    SearchHistoryKit.sharedVirtualStore.removeAllSearchHistory()
                    collectionView.reloadData()
                    
                    //埋点
                    Tracker.track(event: SysAnalyticsVirtualStoreEventName.xxfgoodssearch_history_delete.rawValue)
                }).disposed(by: header.disposeBag)
            } else  if indexPath.section == 1 {
                header.titleLabel.text = "热门搜索"
                header.setupRightButton(title: "查看更多", titleColor: UIColor(hex: 0xC89839), image: UIImage(named: "search_hot_all"))
                header.rightSubject.subscribe(onNext: { (_) in
                    let searchHotController = SearchHotViewController()
                    QLink.link(searchHotController)
                    
                }).disposed(by: header.disposeBag)
                
            } else if indexPath.section == 2 {
                header.titleLabel.text = "猜你喜欢"
                header.setupRightButton(title: "不感兴趣，换一批", titleColor: UIColor(hex: 0xC89839), image: UIImage(named: "search_follow_refresh"))
            }
            return header
        }
        return UICollectionReusableView()
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, referenceSizeForHeaderInSection section: Int) -> CGSize {
        if section == 0 {
            let historyList = SearchHistoryKit.sharedVirtualStore.getSearchHistoryList()
            return historyList.count > 0 ? SearchSectionHeaderView.cellSize : .zero
        } else {
            return SearchSectionHeaderView.cellSize
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        if indexPath.section == 0 {
            if self.noNeedShowAll == true {
                let keywords = SearchHistoryKit.sharedVirtualStore.getSearchHistoryList()[indexPath.item]
                self.showResultVC(keywords: keywords)
            } else {
                let maxCount = self.collectionView(collectionView, numberOfItemsInSection: indexPath.section)
                if indexPath.item >= maxCount - 1 {
                    self.searchHistoryShowAll =  !self.searchHistoryShowAll
                    collectionView.reloadData()
                    if self.searchHistoryShowAll == true {
                        ///展开
                        Tracker.track(event: SysAnalyticsVirtualStoreEventName.xxfgoodssearch_unfold.rawValue)
                    } else {
                        ///收起
                        Tracker.track(event: SysAnalyticsVirtualStoreEventName.xxfgoodssearch_fold.rawValue)
                    }
                } else {
                    let keywords = SearchHistoryKit.sharedVirtualStore.getSearchHistoryList()[indexPath.item]
                    self.showResultVC(keywords: keywords)
                }
            }
        }
    }
}
