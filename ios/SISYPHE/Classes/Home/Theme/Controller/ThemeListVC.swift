//
//  ThemeListController.swift
//  SISYPHE
//
//  Created by Link on 2022/4/29.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import UIKit
import SiSYPHEUrlRoutes

let kThemeListCellHeight: CGFloat = 170
let kThemeListCellWidth: CGFloat = (QWidthScreen - 16 * 3)*0.5
let kThemeBackColorArray = ["#F2E7E6","#EDEADF","#E1EBEE","#E9F1E4","#E2E1F0","#F1F1F1"] // 6个颜色依次获取

class ThemeListVC: SBaseViewController {
    var categoryCode:String = ""
    var isOpen = false // 是否展开
    var sortType: ThemeListSortType = .normal // 排序类型
    
    let viewModel = ThemeListViewModel()
    
    private var headerHeight: CGFloat = 46
    /// 搜索按钮
    lazy var searchBarButton = SearchBarButton()
    
    /// 选择结果View
    lazy var selectedThemeButton = SelectedThemeButton()
    
    /// 筛选菜单
    lazy var themeSelectMenu = ThemeSelectMenu()
    
    //    /// 遮罩button，当菜单展开时显示，用于收起菜单
    //    lazy var coverButton = UIButton().then { button in
    //        button.isHidden = true
    //        button.addTarget(self, action: #selector(dissmissMenu), for: .touchDown)
    //    }
    
    /// 列表头部View
    lazy var collectionViewHeader = ThemeCollectionViewHeader()
    
    var preOffset: CGFloat = 0
    
    lazy var collectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.minimumLineSpacing = 16
        layout.minimumInteritemSpacing = 16
        layout.itemSize = CGSize(width: kThemeListCellWidth, height: kThemeListCellHeight)
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.contentInset = UIEdgeInsets(top: 8, left: 0, bottom: 16, right: 0)
        collectionView.contentInsetAdjustmentBehavior = .never
        collectionView.register(cellWithClass: ThemeListCell.self)
        collectionView.backgroundColor = .white
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.si.collectionViewDefault()
        collectionView.decelerationRate = UIScrollView.DecelerationRate(rawValue: 0.02)
        collectionView.accessibilityValue = kContentListValue
        collectionView.alwaysBounceVertical = true
        return collectionView
    }()
    
    override func viewDidLoad() {
        super.viewDidLoad()
        selectedThemeButton.title = ""
        bind()
        viewModel.topicListCategroyTree()
        viewModel.fetchTopicList(categoryCode: categoryCode, type: sortType)
        
        view.backgroundColor = .white
        layoutUI()
    }
    
    /// 刷新列表
    /// - Parameters:
    ///   - isFirst: 是否是第一页
    ///   - scrollToTopBlock: 是否滚动到顶部
    func refreshList(isFirst: Bool = true, scrollToTopBlock: (()->Void)? = nil) {
        self.viewModel.fetchTopicList(categoryCode: self.categoryCode, type: self.sortType, isFirst: isFirst, scrollToTopBlock: scrollToTopBlock)
    }
    
    func bind() {
        viewModel.categroyListRelay.skip(0).subscribe(onNext: { [weak self] categroy in
            guard let self = self else { return }
            self.themeSelectMenu.categroyHandyTuple = (categroy, self.categoryCode)
            self.selectedThemeButton.title = self.themeSelectMenu.fetchContentTitle()
        }).disposed(by: rx.disposeBag)
        
        viewModel.themeListRelay.skip(1).subscribe(onNext: { [weak self] listModel in
            guard let self = self else { return }
            self.collectionView.si.reloadDataWithStyle()
        }).disposed(by: rx.disposeBag)
        
        viewModel.totalRelay.skip(1).subscribe(onNext: { [weak self] count in
            guard let self = self else { return }
            self.collectionViewHeader.titleLabel.text = "共找到\(count)个主题"
        }).disposed(by: rx.disposeBag)
        
        collectionView.si.addPullToRefresh { [weak self] in
            guard let self = self else { return }
            self.refreshList()
        }
        collectionView.mj_footer?.isHidden = true
        
        collectionView.si.addInfiniteScrolling { [weak self] in
            guard let self = self else { return }
            self.refreshList(isFirst: false)
        }
        
        viewModel.refreshStatus.asDriver().drive(onNext: { [weak self] (status) in
            switch status {
            case .endHeaderRefresh:
                self?.collectionView.mj_header?.endRefreshing()
            case .endFooterRefresh:
                self?.collectionView.mj_footer?.endRefreshing()
            case .noMoreData:
                self?.collectionView.si.closeLoading(true)
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)
        
        /// 跳转搜索页面
        searchBarButton.rx.tap.subscribe(onNext: { [weak self] in
            guard let self = self else { return }
            let searchRootVC = ThemeSearchVC().si.addNavigation()
            searchRootVC.modalPresentationStyle = .custom
            searchRootVC.transitioningDelegate = SearchTransitionAnimator.instance
            searchRootVC.modalPresentationCapturesStatusBarAppearance = true
            self.present(searchRootVC, animated: true) {
                searchRootVC.transitioningDelegate = SearchTransitionAnimator.instance
            }
        }).disposed(by: rx.disposeBag)
        
        /// 点击展开收起
        selectedThemeButton.rx.tap.subscribe(onNext: { [weak self] in
            guard let self = self else { return }
            self.selectedThemeButton.isSelected = !self.selectedThemeButton.isSelected
            if self.selectedThemeButton.isSelected {
                self.show()
            } else {
                self.dissmiss()
            }
        }).disposed(by: rx.disposeBag)
        
        // 排序点击回调
        collectionViewHeader.sortSelectBlock = {[weak self] sortType in
            guard let self = self else { return }
            self.sortType = sortType
            self.refreshList(isFirst: true) {
                self.collectionView.contentOffset = CGPoint(x: 0, y: -8)
            }
        }
        
        /// 菜单选择后回调
        themeSelectMenu.selectedBlcok = {[weak self] categoryModel in
            guard let self = self else { return }
            self.selectedThemeButton.title = self.themeSelectMenu.fetchContentTitle()
            self.categoryCode = categoryModel.categoryCode
            self.refreshList(isFirst: true) {
                self.collectionView.contentOffset = CGPoint(x: 0, y: -8)
            }
        }
    }
    
    func layoutUI() {
        customNavBarView.addSubview(searchBarButton)
        searchBarButton.snp.makeConstraints { make in
            make.left.equalTo(40)
            make.height.equalTo(36)
            make.bottom.equalTo(-4)
            make.right.equalTo(-16)
        }
        
        view.addSubviews([selectedThemeButton, themeSelectMenu, collectionViewHeader, collectionView])
        selectedThemeButton.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(customNavBarView.snp.bottom)
            make.height.equalTo(30)
        }
        
        themeSelectMenu.frame = CGRect(x: 0, y: customNavBarView.bottom + 30, width: QWidthScreen, height: kTableMenuHeight)
        themeSelectMenu.alpha = 0
        
        collectionViewHeader.frame = CGRect (x: 0, y: themeSelectMenu.y, width: QWidthScreen, height: headerHeight)
        collectionViewHeader.backgroundColor = .white
        
        collectionView.frame = CGRect(x: 16, y: collectionViewHeader.bottom, width: QWidthScreen-32, height: QHeightScreen - collectionViewHeader.bottom)
        collectionView.backgroundColor = .white
        
        if self.isOpen {
            self.selectedThemeButton.isSelected = true
            self.themeSelectMenu.showTable(false)
            self.collectionViewHeader.y = self.themeSelectMenu.bottom
            self.collectionView.y = self.collectionViewHeader.bottom
        }
    }
    
    @objc func dissmissMenu() {
        if selectedThemeButton.isSelected {
            selectedThemeButton.isSelected = false
            self.dissmiss()
        }
    }
    
    func show() {
        self.themeSelectMenu.showTable()
        //        self.coverButton.isHidden = false
        UIView.animate(withDuration: 0.25) {
            self.collectionViewHeader.y = self.themeSelectMenu.bottom
            self.collectionView.y = self.collectionViewHeader.bottom
        }
    }
    
    func dissmiss() {
        self.themeSelectMenu.dismissTable()
        //        self.coverButton.isHidden = true
        UIView.animate(withDuration: 0.25) {
            self.collectionViewHeader.y = self.themeSelectMenu.bottom
            self.collectionView.y = self.collectionViewHeader.bottom
        }
    }
}

extension ThemeListVC: UICollectionViewDataSource, UICollectionViewDelegate {
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return self.viewModel.themeListRelay.value.count
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: ThemeListCell.self, for: indexPath)
        cell.setGradientLayerColor(color: UIColor.adapterColor(kThemeBackColorArray[indexPath.row%6]))
        cell.themeModel = self.viewModel.themeListRelay.value[indexPath.row]
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        let model = self.viewModel.themeListRelay.value[indexPath.row]
        routeToURL(SiSYPHEURLPathMap.routeMarketThemeSearchBookThemeList.rawValue, ["categoryCode": model.tagCode])
    }
    
    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        if self.selectedThemeButton.isSelected {
            self.selectedThemeButton.isSelected = false
            self.dissmiss()
        }
        self.preOffset = scrollView.contentOffset.y
    }
}
