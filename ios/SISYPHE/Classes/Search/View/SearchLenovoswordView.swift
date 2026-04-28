//
//  SearchLenovoswordView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/10/15.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import typealias SiSYPHEBase.FunctionParam
import typealias SiSYPHEBase.Function

import SiSYPHEUrlRoutes
import UIKit
import IQKeyboardManagerSwift
import RxKeyboard


class SearchLenovoswordView: UIView {
    // 页面来源 - 埋点使用
    var fromView = ""
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
        self.viewLayout()
    }
    
    func viewLayout() {
        self.backgroundColor = .white
        self.addSubview(self.tableView)
        self.tableView.snp.makeConstraints { (maker) in
            maker.top.equalTo(4)
            maker.left.right.bottom.equalToSuperview()
        }
        RxKeyboard.instance.visibleHeight
            .drive(onNext: { [weak self] keyboardVisibleHeight in
                guard let self = self else { return }
                if self.superview != nil {
                    self.snp.updateConstraints { (maker) in
                        maker.bottom.equalTo(-keyboardVisibleHeight)
                    }
                    UIView.animate(withDuration: 0.25, animations: {
                        self.superview?.layoutIfNeeded()
                    })
                }
            }).disposed(by: rx.disposeBag)
    }
    
    lazy var tableView: UITableView = {
        let tableView = UITableView(frame: CGRect.zero, style: .plain)
        tableView.register(cellWithClass: SearchLenovoswordViewCell.self)
        tableView.delegate = self
        tableView.dataSource = self
        tableView.empty_verticalOffset = 0
        tableView.si.cellAutoHeight()
        tableView.showsVerticalScrollIndicator = false
        tableView.showsHorizontalScrollIndicator = false
        tableView.backgroundColor = UIColor.white
        if #available(iOS 11.0, *) {
            tableView.contentInsetAdjustmentBehavior = .never
        } else {
            tableView.si.getCurrentVC()?.automaticallyAdjustsScrollViewInsets = false
        }
        tableView.sectionFooterHeight = 0
        tableView.sectionHeaderHeight = 0
        tableView.estimatedSectionHeaderHeight = 0
        tableView.estimatedSectionFooterHeight = 0
        tableView.separatorStyle = .none
        return tableView
    }()
    
    var selectKeywordBlock: FunctionParam?
    var selectAddKeywordBlock: FunctionParam?
    
    var list: [ConnectWord]? {
        didSet {
            updateBuryPoint()
            self.tableView.reloadData()
        }
    }
    
    var searchKeyword: String?
        
    ///埋点
    func updateBuryPoint() {
        guard let items = list else { return }
        for i in 0..<items.count {
            //埋点
            let item = items[i]
            Tracker.track(event: QSearchBuryPoint.SearchPageSuggestWordView,
                          properties: ["SourcePage": fromView,
                                       "SearchWord": searchKeyword ?? "",
                                       "SearchSuggestWord":item.associationalWord,
                                       "DisplaySortNo":"\(i+1)"])
        }
        
    }
}

extension SearchLenovoswordView: UITableViewDelegate, UITableViewDataSource {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return (self.list?.count ?? 0)
    }
    
    func tableView(_ tableView: UITableView, willDisplay cell: UITableViewCell, forRowAt indexPath: IndexPath) {
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: SearchLenovoswordViewCell.self, for: indexPath)
        if let model = self.list?[indexPath.row] {
            cell.configModel(model: model, searchKeyword: self.searchKeyword ?? "")
        }
        return cell
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        if let count = self.list?.count, indexPath.row <= count - 1 {
            if self.selectKeywordBlock != nil, let model = self.list?[indexPath.row] {
                // cell点击事件
                self.selectKeywordBlock!(model.associationalWord)
                ShareData.instance.searchSessionID = QDate.generateCurrentSestion()
                Tracker.track(event: QSearchBuryPoint.SearchPageSuggestWordClick, properties: ["SourcePage":fromView, "SearchWord":searchKeyword, "SearchSuggestWord":model.associationalWord, "DisplaySortNo":"\(indexPath.row+1)", "SearchSession": ShareData.instance.searchSessionID])
            }
        }
    }
}
