//
//  SSNewGoodsContentVC.swift
//  SISYPHE
//
//  Created by blank on 2023/5/19.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import JXSegmentedView
import UIKit

class SSNewGoodsContentVC: SBaseViewController {
    static let newBookContentVCTopHeight: CGFloat = 52

    private let viewModel = SSNewGoodsViewModel()
    private var categorys: [SSNBookModel] = []

    var type: SSNewGoodsRootVCType = SSNewGoodsRootVCType.book

    override func viewDidLoad() {
        super.viewDidLoad()
        initViews()
        bind()
    }

    // MARK: - initViews

    private func initViews() {
        view.backgroundColor = .white
        isHiddenCustomNavBarView = true

        view.addSubview(rootTypeSegmentedView)
        view.addSubview(rootListContainerView)
        rootTypeSegmentedView.listContainer = rootListContainerView
        rootTypeSegmentedView.snp.makeConstraints { make in
            make.top.left.right.equalToSuperview()
            make.height.equalTo(SSNewGoodsContentVC.newBookContentVCTopHeight)
        }
        rootListContainerView.snp.makeConstraints { make in
            make.bottom.left.right.equalToSuperview()
            make.top.equalTo(self.rootTypeSegmentedView.snp.bottom)
        }
        view.layoutIfNeeded()
    }

    // MARK: - bind

    private func bind() {
        /// 获取全部类型
        viewModel.bookCategroys.skip(1).subscribe(onNext: { [weak self] list in
            guard let self = self else { return }
            self.categorys = list
            self.rootTopTitles.titles = self.categorys.map { $0.name }
            self.rootTypeSegmentedView.reloadData()
            self.rootTypeSegmentedView.selectItemAt(index: 0)
//            self.rootListContainerView.reloadData()
        }).disposed(by: rx.disposeBag)
        viewModel.categoryType = type
        viewModel.getQueryScreenType()
    }

    // MARK: - Lazy

    /// 顶部的segmente
    fileprivate lazy var rootTypeSegmentedView: JXSegmentedView = {
        let view = JXSegmentedView()
        view.backgroundColor = .white
        view.contentEdgeInsetLeft = kSegmentedMargin
        view.backgroundColor = .white
        view.dataSource = self.rootTopTitles
        view.delegate = self
        view.clipsToBounds = false
        view.layer.masksToBounds = false
        return view
    }()

    fileprivate lazy var rootListContainerView: JXSegmentedListContainerView = { // 框架内容页
        let view = JXSegmentedListContainerView(dataSource: self)
        return view
    }()

    fileprivate lazy var rootTopTitles: SSNewBookCategorysSegmentedDataSource = { // 顶部标题栏数据源
        let title = SSNewBookCategorysSegmentedDataSource()
        title.titleNormalColor = .black
        title.titleSelectedColor = .x046626
        title.titleSelectedFont = .xRegular(14)
        title.titleNormalFont = .xRegular(14)
        title.itemWidthIncrement = 0
        title.itemSpacing = 8
        title.isItemSpacingAverageEnabled = false
        title.widthForTitleClosure = { string in
            string.si.widthForComment(font: UIFont.xRegular(14)) + 24
        }
        return title
    }()
}

extension SSNewGoodsContentVC: JXSegmentedViewDelegate {
    func segmentedView(_ segmentedView: JXSegmentedView, didSelectedItemAt index: Int) {
    }
}

extension SSNewGoodsContentVC: JXSegmentedListContainerViewDataSource {
    func numberOfLists(in listContainerView: JXSegmentedListContainerView) -> Int {
        return rootTopTitles.titles.count
    }

    func listContainerView(_ listContainerView: JXSegmentedListContainerView, initListAt index: Int) -> JXSegmentedListContainerViewListDelegate {
        let viewController = rootListContainerView.validListDict[index]
        if let viewController = viewController as? SSNewGoodsViewController {
            viewController.type = type
            viewController.categorys = categorys
            if index > 0 {
                viewController.selectCategoryCode = categorys[index].frontCategoryCode
            } else {
                viewController.selectCategoryCode = ""
            }
            viewController.selectIndex = index
            return viewController
        } else {
            let viewController = SSNewGoodsViewController()
            viewController.type = type
            viewController.categorys = categorys
            if index > 0 {
                viewController.selectCategoryCode = categorys[index].frontCategoryCode
            } else {
                viewController.selectCategoryCode = ""
            }
            viewController.selectIndex = index
            return viewController
        }
    }
}

extension SSNewGoodsContentVC: JXSegmentedListContainerViewListDelegate {
    func listView() -> UIView {
        return view
    }
}
