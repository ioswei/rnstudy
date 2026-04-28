//
//  SIKeyNewBookListVC.swift
//  SISYPHE
//
//  Created by blank on 2024/4/29.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import JXSegmentedView
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QiPhoneX
import let SiSYPHEBase.QWidthScreen

import SiSYPHEUIKit
import UIKit

public enum SIKeyNewBookListType: Int {
    case hightPopularity = 0 // 超高人气
    case exclusive = 1 // 独家专享
    case exquisite = 2 // 精选
    case soonUp = 3 // 即将上架
}

/// 重点新书、精选新书
class SIKeyNewBookListVC: SBaseViewController {
    
    fileprivate var alertView: SIHWNewBookSheetView?
    
    var type: SIKeyNewBookListType = .exquisite {
        didSet {
            if type == .hightPopularity {
                isEdit = false
            }
            viewModel.type = type
        }
    }
    
    /// 是否默认选中编辑
    var isEdit: Bool = false
    
    /// 之前的偏移量
    fileprivate var oldOffsetY: CGFloat = 0
    
    private let viewModel = SIKeyNewBookListViewModel()
    override func viewDidLoad() {
        super.viewDidLoad()
        viewLayout()
        bind()
    }
    
    // MARK: - ViewLayout
    
    private func viewLayout() {
        isHiddenCustomNavBarView = true
        view.backgroundColor = .white
        topBgView.addSubviews([topView, categoryButton])
        topView.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.left.right.equalToSuperview()
            make.height.equalTo(44.sfit)
        }
        categoryButton.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_m)
            make.top.equalTo(topView.snp.bottom).offset(SpacingMacro.spacing_xs)
            make.bottom.equalToSuperview()
        }
        
        view.addSubviews([topBgView, tableView, skeletonView])
        
        skeletonView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        topBgView.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.left.right.equalToSuperview()
        }
        
        if type == .hightPopularity {
            tableView.snp.makeConstraints { make in
                make.left.top.right.equalToSuperview()
                make.bottom.equalToSuperview().inset(8.sfit)
            }
            tableView.contentInset = UIEdgeInsets(top: SpacingMacro.spacing_s, left: 0, bottom: 0, right: 0)
        } else {
            tableView.snp.makeConstraints { make in
                make.top.equalTo(topBgView.snp.bottom).offset(SpacingMacro.spacing_xs)
                make.left.right.equalToSuperview()
                make.bottom.equalToSuperview().inset(8.sfit)
            }
        }
        
        tableView.si.addPullToRefresh { [weak self] in
            guard let self = self else { return }
            self.viewModel.getData(true)
        }
        
        tableView.si.addInfiniteScrolling(footerType: .bottomTip) {[weak self] in
            guard let self = self else { return }
            self.viewModel.getData()
        }
        
        tableView.emptyTapBlock = { [weak self] in
            guard let self = self else { return }
            self.viewModel.getData(true)
        }
        
        view.emptyTapBlock = { [weak self] in
            guard let self = self else { return }
            self.view.si.addHud()
            self.viewModel.getTabData(self.isEdit)
        }
    }
    
    // MARK: - bind
    
    private func bind() {
        viewModel.skeletonViewSubject.subscribe(onNext: { [weak self] state in
            guard let self = self else { return }
            self.skeletonView.removeFromSuperview()
        }).disposed(by: rx.disposeBag)
        // 列表刷新
        viewModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            self.view.si.dismissHud()
            switch action {
            case let .next(isReset):
                self.tableView.si.reloadData(.empty, UIImage.init(named: "new_theme_empty_icon"))
                if let isReset = isReset as? Bool, isReset == true, self.tableView.contentOffset.y > 0 {
                    self.tableView.safeScrollToRow(at: IndexPath(row: 0, section: 0), at: .top, animated: false)
                }
            case .refresh:
                self.tableView.si.reloadData(.empty, UIImage.init(named: "new_theme_empty_icon"))
            case .failed:
                self.tableView.si.reloadData(.faild)
            case .lost:
                self.tableView.si.reloadData(.lost)
            default:
                break
            }
        }).disposed(by: rx.disposeBag)
        
        // 顶部tab刷新（失败、成功）
        viewModel.tabRefreshSubject.subscribe(onNext: { [weak self] refresh in
            guard let self = self else { return }
            self.view.emptyView.backgroundColor = self.view.backgroundColor
            if refresh == .empty {
                self.view.si.removeEmptyView()
            } else {
                self.view.si.reloadEmptyView(refresh)
            }
        }).disposed(by: rx.disposeBag)
        
        // 列表刷新（上拉下拉）
        viewModel.refreshStatus.asDriver().drive(onNext: { [weak self] status in
            guard let self = self else { return }
            switch status {
            case .endHeaderRefresh,
                    .endFooterRefresh:
                self.tableView.si.closeLoading()
            case .noMoreData:
                self.tableView.si.closeLoading(true, true)
            default:
                break
            }
        }).disposed(by: rx.disposeBag)
        
        // 独家专享顶部banner数据获取成功
        viewModel.exclusiveTopDataRelay.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            if self.viewModel.exclusiveTopDataRelay.value.count == 0 {
                self.tableView.tableHeaderView = nil
            } else {
                let size = SIKeyNewBookHeaderView.size()
                let headerView = SIKeyNewBookHeaderView.init(frame: CGRect(x: 0, y: 0, width: size.width, height: size.height))
                headerView.bannerModel = self.viewModel.exclusiveTopDataRelay.value
                self.tableView.tableHeaderView = headerView
            }
        }).disposed(by: rx.disposeBag)
        
        // 顶部tab数据获取成功
        viewModel.categoryLabelListRelay.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.view.si.removeEmptyView()
            if self.viewModel.categoryLabelListRelay.value.count > 0 {
                var array: [String] = []
                for index in 0 ..< self.viewModel.categoryLabelListRelay.value.count {
                    array.append(self.viewModel.categoryLabelListRelay.value[index].categoryName)
                }
                self.topTitles.titles = array
                let index = self.isEdit ? self.viewModel.editIndex : 0
                self.topView.defaultSelectedIndex = index
                updateCategoryButtonDisplay(index)
                self.topView.reloadData()
            }
        }).disposed(by: rx.disposeBag)
        view.si.addHud()
        // 超高人气没有顶部菜单
        if type != . hightPopularity {
            viewModel.getTabData(isEdit)
        } else {
            viewModel.getData(true)
        }
    }
    
    @objc private func categoryAction() {
        if alertView != nil {
            alertView?.dismiss()
            return
        }
        let alertView = SIHWNewBookSheetView()
        self.alertView = alertView
        view.addSubview(alertView)
        alertView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.top.equalTo(categoryButton.snp.bottom).offset(SpacingMacro.spacing_xs)
        }
        alertView.delegate = self
        let model = viewModel.categoryLabelListRelay.value[topView.selectedIndex]
        alertView.updateCategoryForFirstLevel(model.categoryCode)
        if let filterSecondCategory = model.filterSecondCategory {
            alertView.updateCategoryForSecondThree(filterSecondCategory, model.filterThreeCategory)
        }
        alertView.show()
    }
    
    /// 更显分类按钮显示
    /// - Parameter index: 选中索引
    fileprivate func updateCategoryButtonDisplay(_ index: Int) {
        if type == .hightPopularity {
            tableView.snp.makeConstraints { make in
                make.top.equalTo(SpacingMacro.spacing_s)
                make.left.right.equalToSuperview()
                make.bottom.equalToSuperview().inset(8.sfit)
            }
            tableView.contentInset = UIEdgeInsets(top: SpacingMacro.spacing_s, left: 0, bottom: 0, right: 0)
            return
        } else {
            tableView.contentInset = .zero
        }
        //        viewModel.isEdit = index == viewModel.editIndex ? true : false
        if (index == 0 || index == 1) || type == .exclusive {
            topView.snp.remakeConstraints { make in
                make.top.equalToSuperview()
                make.left.right.equalToSuperview()
                make.height.equalTo(44.sfit)
                make.bottom.equalToSuperview()
            }
            categoryButton.snp.removeConstraints()
            categoryButton.isHidden = true
        } else {
            topView.snp.remakeConstraints { make in
                make.top.equalToSuperview()
                make.left.right.equalToSuperview()
                make.height.equalTo(44.sfit)
            }
            categoryButton.snp.remakeConstraints { make in
                make.left.equalTo(SpacingMacro.spacing_m)
                make.top.equalTo(topView.snp.bottom).offset(SpacingMacro.spacing_xs)
                make.bottom.equalToSuperview()
            }
            categoryButton.isHidden = false
        }
        view.layoutIfNeeded()
    }
    
    // MARK: - Lazy
    
    private lazy var skeletonView: SISkeletonView = {
        let view = SISkeletonView()
        return view
    }()
    
    private lazy var topTitles: JXSegmentedTitleDataSource = { // 顶部标题栏数据源
        let title = SISegmentTool.generateSegmentDataSource(type: .textBlock, titleArray: [
        ])
        return title
    }()
    
    private lazy var topView: JXSegmentedView = { // 线上顶部标题栏View
        let view = JXSegmentedView()
        view.backgroundColor = .white
        view.contentEdgeInsetLeft = SISegmentTool.edgeMargin
        view.contentEdgeInsetRight = SISegmentTool.edgeMargin
        view.dataSource = self.topTitles
        view.delegate = self
        return view
    }()
    
    private lazy var topBgView: UIView = {
        let view = UIView()
        return view
    }()
    
    fileprivate lazy var tableView = UITableView(frame: .zero, style: .plain).then { tableView in
        tableView.si.tableViewDefault(true)
        tableView.backgroundColor = .white
        tableView.separatorStyle = .none
        tableView.si.registerCellClass(SIHomeKeyNewBooksItmeTableViewCell.self)
        tableView.si.registerCellClass(SISmallCardGoodsCell.self)
        tableView.si.registerCellClass(SIKeyNewBookBnanerCell.self)
        tableView.si.addDelegate(self)
    }
    
    fileprivate lazy var categoryButton: SITextButton = {
        let button = SITextButton(size: .M)
        button.setColor(.color_text_icon_black_3, .normal)
        button.setTitle("全部", .normal)
        button.setImage(UIImage.kitIcon(.chevron_down), .normal, .center)
        button.addTarget(self, action: #selector(categoryAction), for: .touchUpInside)
        button.isHidden = true
        return button
    }()
    
    fileprivate lazy var footerView: SIFooterView = {
        let view = SIFooterView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: SIFooterView.height()))
        return view
    }()
}

// MARK: - SIHWNewBookSheetSeletedProtocal

extension SIKeyNewBookListVC: SIHWNewBookSheetSeletedProtocal {
    func bookSheetSeletedSucessed(_ secondCategroy: Category, _ threeCategroy: Category?) {
        view.si.addHud()
        var category: Category
        if let threeCategroy = threeCategroy {
            category = threeCategroy
        } else {
            category = secondCategroy
        }
        let model = viewModel.categoryLabelListRelay.value[topView.selectedIndex]
        if secondCategroy.categoryCode != model.categoryCode {
            model.filterSecondCategory = secondCategroy
        } else {
            model.filterSecondCategory = nil
        }
        if let threeCategroy = threeCategroy , threeCategroy.categoryCode != secondCategroy.categoryCode {
            model.filterThreeCategory = threeCategroy
        } else {
            model.filterThreeCategory = nil
        }
        categoryButton.setColor(.color_text_icon_brand_primary, .normal)
        categoryButton.setTitle(category.categoryName, .normal)
        viewModel.category = model
        viewModel.getData(true)
    }
    
    func bookSheetSeletedResetting() {
        categoryButton.setColor(.color_text_icon_black_3, .normal)
        let model = viewModel.categoryLabelListRelay.value[topView.selectedIndex]
        model.filterSecondCategory = nil
        model.filterThreeCategory = nil
        categoryButton.setTitle("全部\(model.categoryName)", .normal)
        viewModel.category = model
        view.si.addHud()
        viewModel.getData(true)
    }
    
    func bookSheetDismiss() {
        alertView = nil
    }
}

// MARK: - UITableViewDelegate, UITableViewDataSource

extension SIKeyNewBookListVC: UITableViewDelegate, UITableViewDataSource {
    func numberOfSections(in tableView: UITableView) -> Int {
        return 1
    }
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        if viewModel.category?.categoryName == "编辑推荐" {
            if type == .exclusive {
                // 独家专享 编辑
                return viewModel.exclusiveEditData.count
            }
            return viewModel.editDataArray.count
        }
        return viewModel.smallCardDataArray.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        if viewModel.category?.categoryName == "编辑推荐" {
            if type == .exclusive {
                // 独家专享 编辑
                let cell = tableView.dequeueReusableCell(withClass: SIKeyNewBookBnanerCell.self)
                cell.model = viewModel.exclusiveEditData[safe:indexPath.row]
                return cell
                
            } else {
                let cell = tableView.dequeueReusableCell(withClass: SIHomeKeyNewBooksItmeTableViewCell.self)
                if type == .soonUp {
                    cell.model = (viewModel.editDataArray[safe:indexPath.row], true)
                } else {
                    cell.model = (viewModel.editDataArray[safe:indexPath.row], false)
                }
                return cell
            }
        }
        let cell = tableView.dequeueReusableCell(withClass: SISmallCardGoodsCell.self)
        cell.model = viewModel.smallCardDataArray[safe:indexPath.row]
        return cell
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        if viewModel.category?.categoryName == "编辑推荐" {
            if type == .exclusive, let item = viewModel.exclusiveEditData[safe:indexPath.row] {
                item.linkType.linkJump(name: item.skipName, skipValue: item.skipValue, subSkipType: item.subSkipType, pageName: "独家专享")
            }
            if let keyItem = viewModel.editDataArray[safe:indexPath.row] {
                let model = GoodsLinkModel()
                model.spuCode = keyItem.spuCode
                model.spuType = keyItem.spuType
                QLink.linkGoodsVC(from: model)
            }
        } else {
            if let keyItem = viewModel.smallCardDataArray[safe:indexPath.row] {
                let model = GoodsLinkModel()
                model.spuCode = keyItem.spuCode
                model.spuType = keyItem.contentType
                QLink.linkGoodsVC(from: model)
            }
        }
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        if viewModel.category?.categoryName == "编辑推荐" && type != .exclusive {
            return SIHomeKeyNewBooksItmeTableViewCell.cellHeight()
        }
        return UITableView.automaticDimension
    }
    
    func scrollViewWillBeginDragging(_ scrollView: UIScrollView) {
        oldOffsetY = scrollView.contentOffset.y
    }
    
    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        if type == .hightPopularity {
            // 超高人气没有标签
            return
        }
        
        var y = scrollView.contentOffset.y - oldOffsetY
        let contentOffsetY = scrollView.contentOffset.y
        if scrollView.contentOffset.y - oldOffsetY > 0 {
            // 向下 隐藏
            if topBgView.frame.origin.y == -topBgView.frame.height {
                return
            }
            if contentOffsetY <= 0 {
                y = 0
            } else if isScrolledToBottom() || abs(y) >= topBgView.frame.height {
                y = topBgView.frame.height
            }
            topBgView.snp.updateConstraints { make in
                make.top.equalTo(-abs(y))
            }
            
        } else {
            // 向上 显示
            if topBgView.frame.origin.y == 0 {
                return
            }
            if isScrolledToBottom() && contentOffsetY > 0 {
                y = 0
            } else if contentOffsetY <= 0 || abs(y) >= topBgView.frame.height {
                y = topBgView.frame.height
            }
            topBgView.snp.updateConstraints { make in
                make.top.equalTo(-(topBgView.frame.height - abs(y)))
            }
        }
        view.layoutIfNeeded()
    }
    
    private func isScrolledToBottom() -> Bool {
        return tableView.contentOffset.y + tableView.bounds.size.height >= tableView.contentSize.height
    }
}

// MARK: - JXSegmentedViewDelegate

extension SIKeyNewBookListVC: JXSegmentedViewDelegate {
    func segmentedView(_ segmentedView: JXSegmentedView, canClickItemAt index: Int) -> Bool {
        if index == topView.selectedIndex {
            return false
        }
        return true
    }
    
    func segmentedView(_ segmentedView: JXSegmentedView, didSelectedItemAt index: Int) {
        alertView?.dismiss()
        view.si.addHud()
        let category = viewModel.categoryLabelListRelay.value[index]
        viewModel.category = category
        updateCategoryButtonDisplay(index)
        if (index != 0 && index != 1) && type != .exclusive {
            if let filterSecondCategory = category.filterSecondCategory {
                categoryButton.setColor(.color_text_icon_brand_primary, .normal)
                categoryButton.setTitle("\(filterSecondCategory.categoryName)", .normal)
                if let filterThreeCategory = category.filterThreeCategory {
                    categoryButton.setTitle("\(filterThreeCategory.categoryName)", .normal)
                }
            } else {
                categoryButton.setColor(.color_text_icon_black_3, .normal)
                categoryButton.setTitle("全部\(category.categoryName)", .normal)
            }
        }
        viewModel.getData(true)
    }
}

extension SIKeyNewBookListVC: JXSegmentedListContainerViewListDelegate {
    func listView() -> UIView {
        return view
    }
}
