//
//  FindBookSearchResultView.swift
//  SISYPHE
//
//  Created by sy.best on 2023/4/27.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import class RxSwift.Observable
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QWidthScreen

import Foundation
import JXSegmentedView


class FindBookSearchResultView: UIView {
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
        self.bind()
    }
    

    func viewLayout() {
        self.addSubview(self.sortView)

        self.sortView.snp.remakeConstraints { (maker) in
            maker.leading.top.right.equalToSuperview()
            maker.height.equalTo(50).priority(.high)
        }

        self.addSubview(self.goodsCollectionView)
        self.goodsCollectionView.snp.makeConstraints { (maker) in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(self.sortView.snp.bottom)
        }
    }

    func bind() {
        self.goodsCollectionView.si.addInfiniteScrolling { [weak self] in
            guard let self = self else { return }
            self.viewModel.searchStoreNewBook(firstPage: false,
                                       showsLoading: false,
                                       goodsSourceCategory: self.goodsSourceCategory)
        }

        self.goodsCollectionView.mj_footer?.isHidden = true
        self.viewModel.refreshStatus.asObservable().subscribe(onNext: { [weak self] (status) in
            self?.goodsCollectionView.si.reloadDataWithStyle()
            switch status {
            case .endHeaderRefresh:
                self?.goodsCollectionView.si.closeLoading()
                self?.goodsCollectionView.si.closeLoading(false, false)
                self?.goodsCollectionView.setContentOffset(CGPoint.init(x: 0, y: 0), animated: false)
            case .endFooterRefresh:
                self?.goodsCollectionView.si.closeLoading()
            case .noMoreData:
                self?.goodsCollectionView.si.closeLoading(true, false)
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)

        /// 排序
        self.sortView.sortAction = {[weak self] (sender) in
            guard let self = self else { return }
            let rect = sender.superview?.convert(sender.frame, to: UIWindow.key) ?? .zero
            self.filterSortView.ponit = CGPoint(x: rect.minX + rect.width/2, y: rect.minY + rect.height)
            if let contentView = self.filterSortView.contentView as? FilterCurveDefaultSortView {
                contentView.selectIndex = self.filterSortSelectIndex
            }
            self.filterSortView.show()
        }
        
        /// 排序弹窗
        if let contentView = self.filterSortView.contentView as? FilterCurveDefaultSortView {
            contentView.selectAccomplishBlock = {[weak self] (index) in
                guard let self = self else { return }
                self.filterSortSelectIndex = index
                self.viewModel.sortGoodsType.accept(self.sortArray[index])
                // 更新数据
                self.sortView.selSortBySortType(type: self.sortArray[index])
                self.filterSortView.dismiss()
            }
        }
        
        
        self.viewModel.sortGoodsType.asObservable().skip(1).subscribe(onNext: { [weak self](flag) in
            if flag == .normal {
                Tracker.track(event: SysAnalyticsVirtualStoreEventName.xxfgoodssearch_result_good_default.rawValue)
            } else if flag == .priceAsc || flag == .priceDesc {
                Tracker.track(event: SysAnalyticsVirtualStoreEventName.xxfgoodssearch_result_price.rawValue)
            } else {
                Tracker.track(event: SysAnalyticsVirtualStoreEventName.xxfgoodssearch_result_sales.rawValue)
            }

            self?.viewModel.searchStoreNewBook(firstPage: true,
                                                showsLoading: true,
                                                goodsSourceCategory: self?.goodsSourceCategory ?? .all)
        }).disposed(by: self.rx.disposeBag)

        self.viewModel.toastObject.subscribe(onNext: { (msg) in
            QToast(message: msg)
        }).disposed(by: self.rx.disposeBag)

    }

    // MARK: - Properties
    lazy var sortView:GoodsSortHeader = GoodsSortHeader().then { sortView in
        sortView.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: 50)
        sortView.hiddenAllTitle(isHidden: true)
        /// 不需要更多按钮
        sortView.moreButton.removeFromSuperview()
        sortView.sortButton.snp.remakeConstraints { maker in
            maker.top.bottom.equalToSuperview()
            maker.left.equalTo(16)
        }
          
    }
    
    lazy var filterSortView: FilterCurveEaseInView = {
        let filterView = FilterCurveEaseInView()
        let contentView = FilterCurveDefaultSortView(frame: .zero)
        filterView.contentView = contentView
        func showStrig(type: Any) -> String {
            guard let type = type as? SortType else { return "" }
            return type.sortName()
        }
        contentView.model(from: self.sortArray,
                          getContentString: showStrig)
        filterView.contentSize = CGSize(width: FilterCurveEaseInView.width, height: CGFloat(self.sortArray.count*29+20))
        return filterView
    }()
    private var filterSortSelectIndex = 0
    
    // 排序数组
    var sortArray = [SortType.normal, SortType.volume]

    lazy var goodsCollectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.minimumLineSpacing = 16
        layout.sectionInset = UIEdgeInsets(top: 0, left: 0, bottom: 16, right: 0)
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.si.collectionViewDefault()
        collectionView.backgroundColor = .white
        collectionView.alwaysBounceVertical = true
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.register(cellWithClass: FindBookSearchResultCell.self)
        collectionView.accessibilityValue = kContentListValue
        return collectionView
    }()
    // MARK: - Setter
    var goodsSourceCategory: GoodsSourceCategory = .all
    
    var viewModel: StoreSearchViewModel = StoreSearchViewModel().then{
        $0.sourceType = .findBook
    }
    
    /// 选中Item的Block回调
    var didSelectedItemBlock: ((_ item:  GoodsResultModel) -> Void)?
    
    /// 更新搜索关键字
    func updateKeywords(keywords: String) {
        self.isHidden = false
        
        var resultKeywords = keywords
        self.viewModel.keyword = resultKeywords.trim()
        SearchHistoryKit.sharedVirtualStore.addSearchHistoryItemToList(searchHistory: resultKeywords.trim())
        if !SiSYPHEAuth.isSignIn {
            let time = String.getCurrentTimeString()
            SearchHistoryKit.sharedFindBookList.addSearchHistoryToCloud(searchKey: keywords, searchTime: time, searchDiscoveryChannel: 3)
        }
        self.viewModel.searchStoreNewBook(firstPage: true,
                                                        showsLoading: false,
                                                        goodsSourceCategory: self.goodsSourceCategory)
    }
    
    
}

extension FindBookSearchResultView: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return self.viewModel.dataGoodsVariable.value.list?.count ?? 0
    }

    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: FindBookSearchResultCell.self, for: indexPath)
        if let goods = self.viewModel.dataGoodsVariable.value.list {
            cell.config(model: goods[indexPath.row])
//            cell.addToCartClosure = { [weak self] actionCell in
//                guard let self = self,
//                      let actionIndexPath = self.goodsCollectionView.indexPath(for: actionCell)
//                else { return }
//                if QLink.hasJumpLogin() {
//                    self.showSKUSelectionView(at: actionIndexPath)
//                }
//            }
        }
        return cell
    }

    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        guard let item = self.viewModel.dataGoodsVariable.value.list?[indexPath.item] else { return }
        
        self.didSelectedItemBlock?(item)
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        let item = self.viewModel.dataGoodsVariable.value.list?[indexPath.item]
        return FindBookSearchResultCell.cellSize(goodsModel: item)
    }
}
