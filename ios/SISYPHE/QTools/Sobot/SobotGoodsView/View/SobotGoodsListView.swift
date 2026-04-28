//
//  SobotGoodsListView.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/11/13.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import JXSegmentedView
import UIKit


class SobotGoodsListView: UIView {
    let viewModel = SobotGoodsViewModel()

    lazy var goodsTableView = UITableView(frame: .zero, style: .plain).then { tableView in
        tableView.si.tableViewDefault()
//        tableView.emptyMessage = "这里什么都没有哦"
        tableView.empty_verticalOffset = -32
        tableView.emptyDataSetView { _ in
        }
        tableView.accessibilityValue = kContentListValue
        tableView.separatorStyle = .none
        if #available(iOS 11.0, *) {
            tableView.contentInsetAdjustmentBehavior = .never
        }
        tableView.contentInset = UIEdgeInsets(top: 0, left: 0, bottom: QHeightBottom, right: 0)
        tableView.register(cellWithClass: SobotGoodsItmeCell.self)
        tableView.dataSource = self
        tableView.delegate = self
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
        bind()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func viewLayout() {
        addSubview(goodsTableView)
        goodsTableView.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }
        goodsTableView.si.reloadDataWithStyle(.empty, "这里什么都没有哦")
    }

    func bind() {}
}

extension SobotGoodsListView: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return 0
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        return tableView.dequeueReusableCell(withClass: SobotGoodsItmeCell.self)
    }
//
//    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
//        return 153
//    }
}
