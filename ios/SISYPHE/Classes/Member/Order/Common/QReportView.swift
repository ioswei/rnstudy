//
//  QReportView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/9/17.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//  举报弹窗


import protocol RxSwift.ReactiveCompatible
import typealias SiSYPHEBase.FunctionParam
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.kMargin
import UIKit

class QReportView: QModalView {

    static let sharedInstance = QReportView()
    let viewModel = QSaleAfterVModel()
    var resultBlock: FunctionParam?
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewModel.afterCancelReason(type: 3)
        self.viewModel.afterSelectRefundTypeList.bind(onNext: { [weak self] (_) in
            self?.customTableView.reloadData()
        }).disposed(by: self.rx.disposeBag)
    }

    // MARK: - viewLayout
    override func viewLayout() {
        super.viewLayout()
        self.backViewHeight = 539
        self.titleLabel.isHidden = false
        self.lineView.isHidden = true
        self.titleLabel.textColor = .x7A7A7A
        self.titleLabel.text = "选择举报类型"
        backView.addSubview(customTableView)
        self.backViewHeight = 302-34+QHeightBottom
        customTableView.snp.makeConstraints { (make) in
            make.top.equalTo(titleLabel.snp.bottom)
            make.left.equalTo(kMargin)
            make.right.equalTo(-kMargin)
            make.bottom.equalTo(QHeightStatus > 20 ? -(QHeightBottom+12) : -12)
        }
    }
    // MARK: - getter
    lazy var customTableView: UITableView = {
        let view = UITableView(frame: .zero, style: .plain)
        view.register(cellWithClass: QReportCell.self)
        view.si.tableViewDefault()
        view.separatorStyle = .none
        view.bounces = false
        view.showsVerticalScrollIndicator = true
        view.backgroundColor = .clear
        view.dataSource = self
        view.delegate = self

        return view
    }()
}

extension QReportView: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return self.viewModel.afterSelectRefundTypeList.value.count
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: QReportCell.self)
        let model = self.viewModel.afterSelectRefundTypeList.value[indexPath.row]
        cell.titleLabel.text = model.content
        return cell
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let model = self.viewModel.afterSelectRefundTypeList.value[indexPath.row]
        if self.resultBlock != nil {
            self.resultBlock!(model)
            self.dismiss()
        }
    }
}
