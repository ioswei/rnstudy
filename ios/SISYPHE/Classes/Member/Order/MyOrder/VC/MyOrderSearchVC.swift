//
//  MyOrderSearchVC.swift
//  SISYPHE
//
//  Created by AWL on 2020/9/1.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import UIKit
import JXSegmentedView


///订单搜索
class MyOrderSearchVC: SBaseViewController {

    let searchViewModel = SearchViewModel()
        
    var type: MyOrderManagerType = .online {
        didSet {
        }
    }
    
    private var keywords = ""
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.viewLayout()
        //self.bind()
    }

    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        self.searchCollectionView.reloadData()
    }

    private func viewLayout() {
        self.isHiddenCustomNavBarView = true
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

    private func bind() {
        self.searchViewModel.getHotRecommended()
        self.searchViewModel.dataHotRecommendedList.asDriver().drive(onNext: { [weak self](_) in
            self?.searchCollectionView.reloadData()
        }).disposed(by: rx.disposeBag)
    }

    func showResultVC(keywords: String) {
        SearchHistoryKit.sharedOrder.addSearchHistoryItemToList(searchHistory: keywords)
        self.searchCollectionView.reloadData()
        
        self.keywords = keywords

        self.rootTypeSegmentedView.isHidden = false
        self.rootListContainerView.isHidden = false
        
        if self.type == .online {
            self.resultVC.keywords = keywords
        } else {
            self.offlineResultVC.searchKeyWords = keywords
        }
        
    }
    
    /// 顶部的segmente
    fileprivate lazy var rootTypeSegmentedView: JXSegmentedView = {
        let view = JXSegmentedView()
        view.backgroundColor = .white
        view.contentEdgeInsetLeft = kSegmentedMargin
        view.contentEdgeInsetRight = kSegmentedMargin
        let indicator = JXSegmentedIndicatorLineView()
        indicator.verticalOffset = 0
        indicator.indicatorHeight = 2
        indicator.si.viewRadius(1)
        indicator.indicatorColor = .x048726
//        indicator.indicatorWidth = 65
        view.backgroundColor = .white
        view.indicators = [indicator]
        view.dataSource = self.rootTopTitles
        
        self.view.addSubview(view)
        self.view.addSubview(self.rootListContainerView)

        view.listContainer = self.rootListContainerView

        view.snp.makeConstraints { (maker) in
            maker.leading.trailing.equalToSuperview()
            maker.top.equalTo(self.titleView.snp.bottom)
            maker.height.equalTo(kSegmentedViewHeight)
        }
        
        self.rootListContainerView.snp.makeConstraints { (make) in
            make.bottom.left.right.equalToSuperview()
            make.top.equalTo(view.snp.bottom)
        }
        return view
    }()
    
    fileprivate lazy var rootListContainerView: JXSegmentedListContainerView = {  //框架内容页
        let view = JXSegmentedListContainerView(dataSource: self)
        return view
    }()

    fileprivate lazy var rootTopTitles: JXSegmentedTitleDataSource = {  //顶部标题栏数据源
        let title = JXSegmentedTitleDataSource()
        title.titles = ["线上订单", "线下订单"]
        title.isItemSpacingAverageEnabled = false
        title.isTitleZoomEnabled = false
        title.titleNormalColor = .x7A7A7A
        title.titleSelectedColor = .black
        title.titleSelectedFont = .xMedium(14)
        title.titleNormalFont = .xRegular(14)
        title.itemWidth = (QWidthScreen - kSegmentedMargin * 2) / CGFloat(title.titles.count)
        title.itemWidthIncrement = 0
        title.itemSpacing = 0
        return title
    }()
    
    /// 线上
    fileprivate lazy var resultVC = MyOrderSearchResultVC().then { (resultVC) in

    }
    
    /// 线下
    fileprivate lazy var offlineResultVC = MyOrderOfflineVC().then { (resultVC) in
        resultVC.searchKeyWords = ""
    }
    
    fileprivate lazy var titleView = UIView().then { (view) in
        view.backgroundColor = .white
    }

    fileprivate lazy var searchField = UITextField().then { (textField) in
        textField.enablesReturnKeyAutomatically = true
        textField.returnKeyType = .search
        textField.clearButtonMode = .whileEditing
        textField.backgroundColor = .xF5F5F5
        textField.cornerRadius = 18
        textField.becomeFirstResponder()
        textField.attributedPlaceholder = NSAttributedString(string: "商品名/订单号", attributes: [.foregroundColor: UIColor(hex: 0xB2B2B0) ?? UIColor.xBFBFBF])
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
        textField.rx.controlEvent(.editingDidEndOnExit).subscribe(onNext: {[weak self] (_) in
            guard let self = self else { return }
            guard let keywords = textField.text, keywords.trimmed.count > 0 else {
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.01) {
                    QToast(message: R.string.localizable.searchKeywordsEmpty())
                    textField.becomeFirstResponder()
                    textField.text = ""
                }
                return
            }
            self.showResultVC(keywords: keywords)
        }).disposed(by: self.rx.disposeBag)

        textField.rx.controlEvent(.editingChanged).subscribe(onNext: { [weak self](_) in
            guard let self = self else { return }
            if let keywords = textField.text, keywords.trimmed.count > 0 {
            } else {
                self.rootTypeSegmentedView.isHidden = true
                self.rootListContainerView.isHidden = true
            }
        }).disposed(by: self.rx.disposeBag)
    }

    fileprivate lazy var cancelButton = UIButton().then { (button) in
        button.setTitle("取消", for: .normal)
        button.titleLabel?.font = .xRegular(14)
        button.setTitleColor(.black, for: .normal)
        button.rx.tap.subscribe(onNext: {[weak self] (_) in
            guard let self = self else { return }
            self.view.endEditing(true)
            UIView.animate(withDuration: 0.2) {
                self.view.alpha = 0
            } completion: { (_) in
                self.view.removeFromSuperview()
                self.removeFromParent()
            }
        }).disposed(by: self.rx.disposeBag)
    }

    fileprivate lazy var searchCollectionView: UICollectionView = {
        let layout = VerticalLeftAlignmentFlowLayout()
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .white
        if #available(iOS 11.0, *) {
            collectionView.contentInsetAdjustmentBehavior = .never
        } else {
            self.automaticallyAdjustsScrollViewInsets = false
        }
        collectionView.register(supplementaryViewOfKind: UICollectionView.elementKindSectionHeader, withClass: SearchSectionHeaderView.self)
        collectionView.register(cellWithClass: SearchHistoryItemCell.self)
        collectionView.dataSource = self
        collectionView.delegate =  self
        return collectionView
    }()

}

extension MyOrderSearchVC: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    func numberOfSections(in collectionView: UICollectionView) -> Int {
        return 1
    }

    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return SearchHistoryKit.sharedOrder.getSearchHistoryList().count
    }

    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {

        let cell = collectionView.dequeueReusableCell(withClass: SearchHistoryItemCell.self, for: indexPath)
        let historyList = SearchHistoryKit.sharedOrder.getSearchHistoryList()
        cell.titleButton.setTitle(historyList[indexPath.item], for: .normal)
        return cell

    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        let historyList = SearchHistoryKit.sharedOrder.getSearchHistoryList()
        return SearchHistoryItemCell.calculateCellSize(itemTitle: historyList[indexPath.item])
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, insetForSectionAt section: Int) -> UIEdgeInsets {
        return UIEdgeInsets(top: 0, left: 16, bottom: 0, right: 0)
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, minimumInteritemSpacingForSectionAt section: Int) -> CGFloat {
        return 16
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, minimumLineSpacingForSectionAt section: Int) -> CGFloat {
        return 12
    }

    func collectionView(_ collectionView: UICollectionView, viewForSupplementaryElementOfKind kind: String, at indexPath: IndexPath) -> UICollectionReusableView {
        if kind == UICollectionView.elementKindSectionHeader {
            let header = collectionView.dequeueReusableSupplementaryView(ofKind: kind, withClass: SearchSectionHeaderView.self, for: indexPath)
            if indexPath.section == 0 {
                header.titleLabel.text = "搜索历史"
                header.setupRightButton(image: R.image.ic_search_delete())
                header.rightSubject.subscribe(onNext: { (_) in
                    SearchHistoryKit.sharedOrder.removeAllSearchHistory()
                    collectionView.reloadData()
                }).disposed(by: header.disposeBag)
            } else {
                header.titleLabel.text = "猜你喜欢"
                header.setupRightButton(title: "不感兴趣，换一批", titleColor: UIColor(hex: 0xC89839), image: UIImage(named: "search_follow_refresh"))
                header.rightSubject.subscribe(onNext: {[weak self] (_) in
                    guard let self = self else { return }
                    self.searchViewModel.getHotRecommended()
                }).disposed(by: header.disposeBag)
            }
            return header
        }
        return UICollectionReusableView()
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, referenceSizeForHeaderInSection section: Int) -> CGSize {

        let historyList = SearchHistoryKit.sharedOrder.getSearchHistoryList()
        return historyList.count > 0 ? SearchSectionHeaderView.cellSize : .zero

    }

    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {

        let keywords = SearchHistoryKit.sharedOrder.getSearchHistoryList()[indexPath.item]
        self.searchField.text = keywords
        self.showResultVC(keywords: keywords)

    }
}

extension MyOrderSearchVC: JXSegmentedListContainerViewDataSource {

    func numberOfLists(in listContainerView: JXSegmentedListContainerView) -> Int {
        return self.rootTopTitles.titles.count
    }

    func listContainerView(_ listContainerView: JXSegmentedListContainerView, initListAt index: Int) -> JXSegmentedListContainerViewListDelegate {
        if index == 0 {
            self.resultVC.keywords = keywords
            return self.resultVC
        } else {
            self.offlineResultVC.searchKeyWords = keywords
            return self.offlineResultVC
        }
    }

}
