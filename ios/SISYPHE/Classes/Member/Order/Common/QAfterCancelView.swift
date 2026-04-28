//
//  QAfterCancelView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/9/1.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import protocol RxSwift.ReactiveCompatible
import typealias SiSYPHEBase.FunctionParam
import let SiSYPHEBase.QiPhoneX
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.kMargin

import UIKit

class QAfterCancelView: QModalView {
    var resultBlock: FunctionParam?
    var textEdit = BehaviorRelay<Int>(value: -1)
    let kCellmagin: CGFloat = 10
    override init(frame: CGRect) {
        super.init(frame: frame)
        customTableView.register(cellWithClass: QStyleCell.self)
        customTableView.register(cellWithClass: UITableViewCell.self)
        confirmButton.rx.tap.subscribe {[weak self] (_) in
            guard let self = self else { return }
            if self.textEdit.value == -1 {
                QToast(message: "请选择原因")
                return
            }
            if self.resultBlock != nil {
                self.resultBlock!(self.textEdit.value)
                self.dismiss()
            }
        }.disposed(by: rx.disposeBag)
    }

    // MARK: - viewLayout
    override func viewLayout() {
        super.viewLayout()
        self.backViewHeight = 539
        self.titleLabel.isHidden = false
        self.lineView.isHidden = true
        self.titleLabel.text = "申请原因"

        backView.addSubview(confirmButton)
        confirmButton.snp.makeConstraints { (make) in
            make.height.equalTo(44)
            make.bottom.equalTo(QiPhoneX ? -40.fit:-16.fit)
            make.left.equalTo(20)
            make.right.equalTo(-20)
        }

        backView.addSubview(customTableView)
        customTableView.snp.makeConstraints { (make) in
            make.top.equalTo(54)
            make.left.equalTo(kMargin)
            make.right.equalTo(-kMargin)
            make.bottom.equalTo(confirmButton.snp.top).offset(-10)
        }
    }

    // MARK: - getter
    var reasons: [MyAfterRefundtypeModel]?
    lazy var customTableView: UITableView = {
        let view = UITableView(frame: .zero, style: .plain)
        view.si.tableViewDefault()
        view.separatorStyle = .none
        view.bounces = false
        view.backgroundColor = .clear
        view.dataSource = self
        view.delegate = self
        view.clipsToBounds = true
        view.cornerRadius = 8.fit

        return view
    }()

    lazy var confirmButton: UIButton = {
        let view = UIButton()
        view.setTitle("确 定", for: .normal)
        view.setTitleColor(.white, for: .normal)
        view.titleLabel?.font = .xMedium(14)
        view.si.viewRadius(4)
        view.backgroundColor = .x046626

        return view
    }()
}

extension QAfterCancelView: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return self.reasons?.count ?? 0
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let row = indexPath.row
        let cell = tableView.dequeueReusableCell(withClass: QStyleCell.self)
        if  let model = self.reasons?[row] {
            cell.backgroundColor = UIColor.white
            cell.titleLabel.text = model.content
            cell.titleLabel.textColor = .x7A7A7A
            cell.lineView.isHidden = true
            cell.topSpace = kCellmagin
            cell.bottomSpace = kCellmagin
            cell.titleLabel.left = 0
            cell.style = .access
            self.textEdit.map {$0 == row}.bind(to: cell.checkButton.rx.isSelected).disposed(by: rx.disposeBag)
        }
        return cell
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        self.textEdit.accept(indexPath.row)
    }

}
