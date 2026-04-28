//
//  IdTypePopView.swift
//  SISYPHE
//
//  Created by Link on 2021/9/8.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import typealias SiSYPHEBase.Function
import typealias SiSYPHEBase.FunctionParam
import UIKit

class IdTypePopView: UIView {
    var dataArray: [String]? {
        didSet {
            tableView.reloadData()
        }
    }

    var selectRowBlock: FunctionParam?

    private lazy var tableView = UITableView().then { tableView in
        tableView.separatorStyle = .none
        tableView.delegate = self
        tableView.dataSource = self
        tableView.rowHeight = UITableView.automaticDimension

        tableView.showsVerticalScrollIndicator = false
        tableView.showsHorizontalScrollIndicator = false
        tableView.register(cellWithClass: IdTypeCell.self)
    }

    /// 弹出View（如果已经显示的情况下就会隐藏）
    func show(toView: UIView) {
        if superview != nil {
            dismiss()
            return
        }
        toView.addSubview(self)
        UIView.animate(withDuration: 0.2) {
            self.alpha = 1
        }
    }

    /// 收起View
    func dismiss() {
        UIView.animate(withDuration: 0.2) {
            self.alpha = 0
        } completion: { _ in
            self.removeFromSuperview()
        }
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        alpha = 0
//        tableView.frame = CGRect(x: 0, y: 0, width: frame.width, height: frame.height)
        addSubview(tableView)
        tableView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

extension IdTypePopView: UITableViewDelegate, UITableViewDataSource {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return dataArray?.count ?? 0
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: IdTypeCell.self)
        cell.contentTitleLabel.text = dataArray![indexPath.row]
        if indexPath.row == dataArray!.count - 1 {
            cell.lineView.isHidden = true
        }
        return cell
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        if selectRowBlock != nil {
            selectRowBlock!(indexPath.row)
            dismiss()
        }
    }
}
