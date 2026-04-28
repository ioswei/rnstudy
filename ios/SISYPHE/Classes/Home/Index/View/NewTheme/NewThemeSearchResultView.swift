//
//  NewThemeSearchResultView.swift
//  SISYPHE
//
//  Created by 张传海 on 2023/5/23.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import class RxSwift.Observable
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen

import UIKit
import SiSYPHEUrlRoutes

class NewThemeSearchResultView: UIView {
    
    /// 关闭弹窗回调
    var closeBlock: Function?
    
    /// 搜索关键词
    var keyWord: String = "" {
        didSet{
            saveThemeSearchLocalRecord()
        }
    }
    
    /// 主题搜索结果
    var themeList = [ThemeModel]() {
        didSet{
            if themeList.count > 0 {
                collectionView.reloadData()
            } else {
                viewListModel.fetchTopicList(categoryCode: "", type: .normal, isFirst: true, filterCode: true)
            }
        }
    }
   
    lazy var collectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.minimumLineSpacing = 0
        layout.minimumInteritemSpacing = 0
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .white
        collectionView.contentInsetAdjustmentBehavior = .never
        collectionView.register(cellWithClass: NewSearchResultEmptyCell.self)
        collectionView.register(cellWithClass: NewMyThemePreviewCell.self)
        collectionView.dataSource = self
        collectionView.delegate =  self
        collectionView.alwaysBounceVertical = true
        collectionView.showsVerticalScrollIndicator = false
        return collectionView
    }()
    
    // MARK: - 搜索
    var viewModel: ThemeSearchViewModel = ThemeSearchViewModel()
    
    /// 无搜索数据时 ，底部推荐列表
    let viewListModel = ThemeListViewModel()
    
    func updateSearchData(key: String) {
        self.viewModel.keyword = key
        self.viewModel.fetchSearchTopicList(firstPage: true,
                                    showsLoading: true, remeber: true)
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        initViews()
        bind()
        
        collectionView.si.addPullToRefresh { [weak self] in
            //刷新
            guard let `self` = self else { return }
            self.viewModel.fetchSearchTopicList(firstPage: true,
                                        showsLoading: true, remeber: true)
        }
        
        collectionView.si.addInfiniteScrolling { [weak self] in
            //上拉加载
            guard let `self` = self else { return }
            self.viewModel.fetchSearchTopicList(firstPage: false,
                                        showsLoading: true, remeber: true)
        }
        
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func initViews() {
        addSubview(collectionView)
        collectionView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
    }
    
    func bind() {
        //搜索结果
        viewModel.themeListRelay.skip(1).subscribe(onNext: { [weak self](model) in
            guard let self = self else { return }
            self.themeList = model
        }).disposed(by: self.rx.disposeBag)
        //推荐列表
        viewListModel.themeListRelay.skip(1).subscribe(onNext: { [weak self] listModel in
            guard let self = self else { return }
            self.collectionView.reloadData()
        }).disposed(by: self.rx.disposeBag)
        
        self.viewModel.refreshStatus.asObservable().subscribe(
            onNext: { [weak self] (status) in
                guard let `self` = self else { return }
                switch status {
                case .endHeaderRefresh:
                    self.collectionView.si.closeLoading()
                    self.collectionView.si.closeLoading()
                    break
                case .endFooterRefresh:
                    self.collectionView.si.closeLoading()
                    break
                case .noMoreData:
                    self.collectionView.si.closeLoading(true, false)
                    break
                default:
                    break
                }
            }
        ).disposed(by: self.rx.disposeBag)
        
    }
    
    //保存搜索记录
    func saveThemeSearchLocalRecord() {
        updateSearchData(key: keyWord)
        // 未登录时 - 缓存搜索历史
        SearchHistoryKit.sharedThemeList.addSearchHistoryItemToList(searchHistory: keyWord)
        if !SiSYPHEAuth.isSignIn {
            let time = String.getCurrentTimeString()
            SearchHistoryKit.sharedThemeList.addSearchHistoryToCloud(searchKey: keyWord, searchTime: time, searchDiscoveryChannel: 6)
        }
    }
    
}


extension NewThemeSearchResultView: UICollectionViewDelegateFlowLayout, UICollectionViewDataSource {
    func numberOfSections(in collectionView: UICollectionView) -> Int {
        return 2
    }

    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        if section == 0 {
            return !themeList.isEmpty ? 0 : viewListModel.themeListRelay.value.count > 0 ? 1 : 0
        } else {
            return !themeList.isEmpty ? themeList.count : viewListModel.themeListRelay.value.count > 6 ? 6 : viewListModel.themeListRelay.value.count
        }
    }

    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        if indexPath.section == 0 {
            let cell = collectionView.dequeueReusableCell(withClass: NewSearchResultEmptyCell.self, for: indexPath)
            cell.configKeyWord(text: keyWord)
            return cell
        } else {
            let cell = collectionView.dequeueReusableCell(withClass: NewMyThemePreviewCell.self, for: indexPath)
            cell.searchWord = keyWord
            if !themeList.isEmpty {
                cell.configTheme(model: themeList[indexPath.row])
            } else {
                cell.configTheme(model: viewListModel.themeListRelay.value[indexPath.row])
            }
            cell.mainView.backgroundColor = UIColor.adapterColor(kThemeBackColorArray[indexPath.row%6])
            return cell
        }
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionÏÏViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        if indexPath.section == 0 {
            return CGSize(width: QWidthScreen, height: 268)
        } else {
            return CGSize(width: 166.fit, height: 160.fit)
        }
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, insetForSectionAt section: Int) -> UIEdgeInsets {
        return UIEdgeInsets(top: section == 0 ? 7 : 0, left: 16.fit, bottom: section == 0 ? 0 : QHeightBottom, right: 16.fit)
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, minimumLineSpacingForSectionAt section: Int) -> CGFloat {
        return 18
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        if indexPath.section == 0 {
           
        } else {
            //跳转主题详情列表
            closeBlock?()
            let model = !themeList.isEmpty ? themeList[indexPath.row] : viewListModel.themeListRelay.value[indexPath.row]
            routeToURL(SiSYPHEURLPathMap.routeMarketThemeSearchBookThemeList.rawValue, ["categoryCode": model.tagCode])
        }
    }
    
}
