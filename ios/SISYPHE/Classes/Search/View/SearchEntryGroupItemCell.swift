//
//  SearchEntryGroupItemCell.swift
//  SISYPHE
//
//  Created by awl on 2024/6/5.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEBase
import typealias SiSYPHEBase.Function
import SiSYPHEUIKit
import SiSYPHEUrlRoutes
import SnapKit
import SwifterSwift
import Then
import UIKit

class SearchEntryGroupItemCell: UICollectionViewCell {
    static let singleCellSize = CGSize(width: 358.sfit, height: SearchEntryGroupItemCell.height)
    
    static let mutiCellSize = CGSize(width: 280.sfit, height: SearchEntryGroupItemCell.height)
    
    static let height: CGFloat = SpacingMacro.spacing_s * 3 + 26.sfit + 0.5 + (SpacingMacro.spacing_l + SpacingMacro.spacing_m) * 8
    
    // 搜索来源
    var searchSourceType: SearchSourceType = .app
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        layoutUI()
    }
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
        layoutUI()
    }
    
    func layoutUI() {
        contentView.backgroundColor = UIColor.white
        contentView.cornerRadius = 8.0
        contentView.addSubview(markLabel)
        contentView.addSubview(tableView)
        contentView.addSubview(lineView)
        
        markLabel.snp.makeConstraints { make in
            make.top.equalTo(SpacingMacro.spacing_s)
            make.left.equalTo(SpacingMacro.spacing_m)
            make.right.equalTo(-SpacingMacro.spacing_m)
            make.height.equalTo(26.sfit)
        }
        
        lineView.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_m)
            make.right.equalTo(-SpacingMacro.spacing_m)
            make.height.equalTo(0.5)
            make.top.equalTo(markLabel.snp.bottom).offset(SpacingMacro.spacing_s)
        }
        
        tableView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.top.equalTo(lineView.snp.bottom).offset(SpacingMacro.spacing_s)
        }
    }
    
    lazy var lineView = UIView().then { view in
        view.backgroundColor = UIColor.color_line_gray_2
    }
    
    let markLabel = UILabel().then { label in
        label.font = UIFont.font_title_serif_02_600()
        label.textColor = UIColor.color_text_icon_black_1
        label.text = "热门活动"
    }
    
    lazy var tableView = UITableView(frame: .zero, style: .plain).then { tableView in
        tableView.si.tableViewDefault()
        tableView.separatorStyle = .none
        tableView.contentInsetAdjustmentBehavior = .never
        tableView.contentInset = UIEdgeInsets(top: 0, left: 0, bottom: QHeightBottom, right: 0)
        tableView.register(cellWithClass: SearchEntryGroupSubItem.self)
        tableView.dataSource = self
        tableView.delegate = self
        tableView.isScrollEnabled = false
    }
    
    var model = SearchDiscoveryModel() {
        didSet {
            markLabel.text = model.discoveryGroupTitle
//            let tableHeight = 36.sfit * model.detailList.count.cgFloat
//            tableView.snp.updateConstraints { make in
//                make.height.equalTo(ceil(tableHeight))
//            }
            tableView.reloadData()
        }
    }
}

extension SearchEntryGroupItemCell: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return model.detailList.count
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: SearchEntryGroupSubItem.self)
        let model = model.detailList[indexPath.row]
        model.index = indexPath.row
        cell.model = model
        return cell
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let model = model.detailList[indexPath.row]
        let jumpType = model.linkType
        
        /// 2.2.0 同步安卓 放弃该判断
        /// 当主app需要判断,当其他文创馆,不需要判断
        var skipValue = ""
//        if searchSourceType == .app {
//            skipValue = (jumpType == .ACTIVITY_LINK || jumpType == .APP_CONTENT_TOPIC) ? model.skipValue : model.linkResourceId
//        } else {
        skipValue = model.skipValue
//        }
        if jumpType == .SEARCH_RESULT {
            skipValue = model.discoveryKey
        }
        
        jumpType.linkJump(name: model.skipName, skipValue: skipValue, subSkipType: model.goodType, pageName: "搜索页")
        
        // 埋点
        var fromView = ""
        if searchSourceType == .app {
            fromView = "主搜索"
        } else if searchSourceType == .children {
            fromView = "少儿馆"
        } else if searchSourceType == .life {
            fromView = "文创馆"
        } else if searchSourceType == .cartoon {
            fromView = "动漫馆"
        }

        ShareData.instance.searchSessionID = QDate.generateCurrentSestion()
        Tracker.track(
            event: QSearchBuryPoint.SearchPageDiscoverAreaWordButtonClick,
            properties: [
                "SourcePage": fromView, "SearchWord": model.discoveryKey, "IsHotSearchWord": model.hotTag ? "是" : "否",
                "JumpType": model.linkType.rawValue,
                "JumpCode": model.skipValue,
                "JumpName": model.skipName,
                "SearchSession": QDate.generateCurrentSestion()
            ]
        )
    }
}
