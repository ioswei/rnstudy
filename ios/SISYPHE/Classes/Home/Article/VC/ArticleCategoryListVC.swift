//
//  ArticleCategoryListVC.swift
//  SISYPHE
//
//  Created by Link on 2022/8/1.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import enum SiSYPHEBase.VerticalAlignment
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import UIKit


class ArticleCategoryListVC: SBaseViewController {
    var categoryItem: (id: String, path: String) = ("","") {
        didSet{
            if categoryItem.id.count <= 0 {
                if let cateId = categoryItem.path.split(separator: "-").last {
                    categoryId = String(cateId)
                }
            }else{
                categoryId = categoryItem.id
            }
            categoryPath = categoryItem.path
        }
    }
    private var categoryId:String = ""
    private var categoryPath:String = ""
    var navbarTitle: String? {
        didSet {
            self.customTitle = self.navbarTitle
        }
    }
    var isOpen = false // 是否展开
    var categoryList = ArticleFullCategoryViewModel.instance.fetchAloneCategroyList()
    let viewModel = ArticleRankingListViewModel()
    
    private var headerHeight: CGFloat = 53

    /// 选择结果View
    lazy var selectedThemeButton = SelectedThemeButton()

    /// 筛选菜单
    lazy var articleSelectMenu = ArticleSelectMenu()

//    /// 遮罩button，当菜单展开时显示，用于收起菜单
//    lazy var coverButton = UIButton().then { button in
//        button.isHidden = true
//        button.addTarget(self, action: #selector(dissmissMenu), for: .touchDown)
//    }

    /// 列表头部View
//    lazy var tableViewHeader = ThemeCollectionViewHeader()

    var preOffset: CGFloat = 0

    lazy var tableView: UITableView = {
        let tableView = UITableView(frame: CGRect.zero, style: .plain)
        tableView.register(cellWithClass: ArticleListCell.self)
        tableView.delegate = self
        tableView.dataSource = self
        tableView.empty_verticalOffset = 0
        tableView.si.tableViewDefault(true)
        tableView.separatorStyle = .none
        tableView.backgroundColor = .xFAFAFA
        tableView.contentInset = UIEdgeInsets(top: 0, left: 0, bottom: 16, right: 0)
        tableView.accessibilityValue = kContentListValue
        tableView.isSkeletonable = true
        tableView.decelerationRate = UIScrollView.DecelerationRate(rawValue: 0.02)
        tableView.alwaysBounceVertical = true
        return tableView
    }()
    // MARK: - Properties
    
    lazy var filterButton: UIButton = {
        let button = UIButton()
        let selectImage = R.image.icon_filter()?.si.imageWithTintColor(color: UIColor.xD7A462)
        let image = R.image.icon_filter()!.rotated(by: .pi)!.si.imageWithTintColor(color: UIColor.xD7A462)
        button.setTitle("最新排序", for: .normal)
        button.adjustsImageWhenHighlighted = false
        button.setTitleColor(UIColor.xD7A462, for: .normal)
        button.setImage(selectImage, for: .selected)
        button.setImage(image , for: .normal)
        button.titleLabel?.font = .xRegular(12)
        button.contentHorizontalAlignment = .right
        button.contentVerticalAlignment = .center
        button.isSelected = true
        button.backgroundColor = .xFAFAFA
        button.rx.tap.subscribe(onNext: { [weak self](_) in
            self?.filterButton.isSelected = false
            IndexColumnSortMeunPopView.show(currentView: button, selectSortType: self?.selectSortType ?? .time, type: 2) { [weak self] (type) in
                self?.selectSortType = type
            }
        }).disposed(by: self.rx.disposeBag)
        return button
    }()
    
    lazy var tableViewHeader = IndexColumnHeaderView().then { view in
        view.addSubview(self.filterButton)
        self.filterButton.snp.makeConstraints { make in
            make.height.equalTo(headerHeight)
            make.centerY.equalToSuperview()
            make.trailing.equalTo(-18)
        }
        self.filterButton.si.imagePosition(at: .right, space: 4)
    }
    var apiSortType: ArticleSortType = .timeDesc
    var selectSortType: ColumnSortType = .time {
        didSet {
            self.filterButton.isSelected = true
            if self.selectSortType != oldValue {
                if self.selectSortType == .time {
                    self.filterButton.setTitle("最新排序", for: .normal)
                    self.apiSortType = .timeDesc
                } else {
                    self.filterButton.setTitle("最热排序", for: .normal)
                    self.apiSortType = .heatDesc
                }
                self.refreshList()
            }
        }
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        selectedThemeButton.title = ""
        bind()
//        viewModel.topicListCategroyTree()
//        viewModel.fetchTopicList(categoryCode: categoryCode, type: sortType)
        self.articleSelectMenu.categroyHandyTuple = (categoryList, self.categoryId)
        self.selectedThemeButton.title = self.articleSelectMenu.fetchContentTitle()
        self.navbarTitle = self.articleSelectMenu.firstTitle
        self.refreshList()
        view.backgroundColor = .white
        layoutUI()
    }
    
    /// 刷新列表
    /// - Parameters:
    ///   - isFirst: 是否是第一页
    ///   - scrollToTopBlock: 是否滚动到顶部
    func refreshList(isFirst: Bool = true, scrollToTopBlock: (()->Void)? = nil) {
//        self.viewModel.fetchTopicList(categoryCode: self.categoryCode, type: self.sortType, isFirst: isFirst, scrollToTopBlock: scrollToTopBlock)
        self.viewModel.fetchArticleList(isRefresh: isFirst,
                                        categoryId: categoryId,
                                        categoryPath: categoryPath,
                                        style: .book,
                                        releaseChannel: 4, sort: self.apiSortType)
    }
    
    
    func bind() {
//        viewModel.categroyListRelay.skip(0).subscribe(onNext: { [weak self] categroy in
//            guard let self = self else { return }
//            self.articleSelectMenu.categroyHandyTuple = (categroy, self.categoryCode)
//            self.selectedThemeButton.title = self.articleSelectMenu.fetchContentTitle()
//        }).disposed(by: rx.disposeBag)
        
        self.viewModel.articleList.asDriver().drive(onNext: { [weak self](articleList) in
            guard let self = self else { return }
            self.tableView.si.reloadDataWithStyle()
            self.tableView.hideSkeleton()
        }).disposed(by: rx.disposeBag)

        tableView.si.addPullToRefresh { [weak self] in
            guard let self = self else { return }
            self.refreshList()
        }
        tableView.mj_footer?.isHidden = true
        
        tableView.si.addInfiniteScrolling { [weak self] in
            guard let self = self else { return }
            self.refreshList(isFirst: false)
        }
        
        viewModel.refreshStatus.asDriver().drive(onNext: { [weak self] (status) in
            switch status {
            case .endHeaderRefresh:
                self?.tableView.mj_header?.endRefreshing()
            case .endFooterRefresh:
                self?.tableView.mj_footer?.endRefreshing()
            case .noMoreData:
                self?.tableView.si.closeLoading(true)
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)
        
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
//        tableViewHeader.sortSelectBlock = {[weak self] sortType in
//            guard let self = self else { return }
//            self.sortType = sortType
//            self.refreshList(isFirst: true) {
//                self.tableView.contentOffset = CGPoint(x: 0, y: -8)
//            }
//        }
        
        /// 菜单选择后回调
        articleSelectMenu.selectedBlcok = {[weak self] categoryModel in
            guard let self = self else { return }
            self.selectedThemeButton.title = self.articleSelectMenu.fetchContentTitle()
            self.navbarTitle = self.articleSelectMenu.firstTitle
            self.categoryId = categoryModel.categoryId
            self.categoryPath = categoryModel.categoryPath
            self.refreshList(isFirst: true) {
                self.tableView.contentOffset = CGPoint(x: 0, y: -8)
            }
        }
    }

    func layoutUI() {
        view.backgroundColor = .xFAFAFA
        tableViewHeader.titleLabel.text = "排序筛选"
        tableViewHeader.pageType = .subList
        tableViewHeader.backgroundColor = .xFAFAFA

        view.addSubviews([selectedThemeButton, articleSelectMenu, tableViewHeader, tableView])
        selectedThemeButton.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(customNavBarView.snp.bottom)
            make.height.equalTo(30)
        }

        articleSelectMenu.frame = CGRect(x: 0, y: customNavBarView.bottom + 30, width: QWidthScreen, height: kTableMenuHeight)
        articleSelectMenu.alpha = 0

        tableViewHeader.frame = CGRect (x: 0, y: articleSelectMenu.y, width: QWidthScreen, height: headerHeight)
        
        tableView.frame = CGRect(x: 0, y: tableViewHeader.bottom, width: QWidthScreen, height: QHeightScreen - tableViewHeader.bottom)
        
        if self.isOpen {
            self.selectedThemeButton.isSelected = true
            self.articleSelectMenu.showTable(false)
            self.tableViewHeader.y = self.articleSelectMenu.bottom
            self.tableView.y = self.tableViewHeader.bottom
        }
    }

    @objc func dissmissMenu() {
        if selectedThemeButton.isSelected {
            selectedThemeButton.isSelected = false
            self.dissmiss()
        }
    }
    
    func show() {
        self.articleSelectMenu.showTable()
//        self.coverButton.isHidden = false
        UIView.animate(withDuration: 0.25) {
            self.tableViewHeader.y = self.articleSelectMenu.bottom
            self.tableView.y = self.tableViewHeader.bottom
        }
    }
    
    func dissmiss() {
        self.articleSelectMenu.dismissTable()
//        self.coverButton.isHidden = true
        UIView.animate(withDuration: 0.25) {
            self.tableViewHeader.y = self.articleSelectMenu.bottom
            self.tableView.y = self.tableViewHeader.bottom
        }
    }
}

extension ArticleCategoryListVC: UITableViewDelegate, UITableViewDataSource {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return self.viewModel.articleList.value.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: ArticleListCell.self, for: indexPath)
        cell.backgroundColor = tableView.backgroundColor
        cell.frameView.backgroundColor = .white
        cell.model = self.viewModel.articleList.value[indexPath.row]
        return cell
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let model = self.viewModel.articleList.value[indexPath.row]
        let detailVC = ArticleDetailVC()
        detailVC.OriginPage_Pvar = "分类文章列表页"
        detailVC.model = model
        self.navigationController?.pushViewController(detailVC)
    }
    
    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        if self.selectedThemeButton.isSelected {
            self.selectedThemeButton.isSelected = false
            self.dissmiss()
        }
        self.preOffset = scrollView.contentOffset.y
    }
}
