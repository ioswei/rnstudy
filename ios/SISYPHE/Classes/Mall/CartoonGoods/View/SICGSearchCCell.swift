//
//  SICGSearchCCell.swift
//  SISYPHE
//
//  Created by sy.best on 2024/5/30.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEBase
import SiSYPHEUIKit
import SiSYPHEUrlRoutes
import UIKit

class SICGSearchCCell: SICGBaseCollectionCell {
    lazy var searchView = QSearchView().then { view in
        view.edges = UIEdgeInsets.zero
        view.searchBgColor = .white
        view.bgColor = .clear
        view.isShowCartButton = false
    }

    /// 当前搜索文字
    public var searchString = ""

    override func mounted() {
    }

    override func viewLayout() {
        contentView.addSubview(searchView)
        searchView.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_s)
            make.right.equalTo(-SpacingMacro.spacing_s)
            make.height.equalTo(QSearchView.searchHeight)
            make.centerY.equalToSuperview()
        }
    }

    override func bind() {
        searchView.searchStringBlock = { [weak self] string in
            guard let self = self else { return }
            self.searchString = string
        }

        searchView.searchAction = { [weak self] in
            guard let `self` = self else { return }
            /// 跳转搜索
            self.showSearchView()
        }

        searchView.scannerAction = {
            /// 打开扫一扫
            routeToURL(SiSYPHEURLPathMap.routeScanScanBook.rawValue)
        }
    }

    /// 搜索
    private func showSearchView() {
        routeToURL(URLPathMap.routeStadiumSearchVC, ["searchString": searchString, "from": "动漫馆"], context: searchView.dataArray)
    }

    // MARK: - 类 funcs

    /// 高度
    override class func cellSize() -> CGSize {
        return CGSize(width: QWidthScreen, height: QSearchView.searchHeight)
    }
}
