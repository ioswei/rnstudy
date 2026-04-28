//
//  UGCSearchLenovoView.swift
//  SISYPHE
//
//  Created by alw on 2022/11/29.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//  联想词页

import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen

import UIKit
import IQKeyboardManagerSwift
import RxKeyboard
import SnapKit
import Then


class UGCSearchLenovoView: UIView {

    let viewModel = UGCSearchViewModel()

    var resultArray = [ConnectWord]()

    lazy var lenovoTableView = UITableView(frame: .zero, style: .plain).then { (tableView) in
        tableView.dataSource = self
        tableView.delegate = self
        tableView.si.tableViewDefault()
        tableView.accessibilityValue = kContentListValue
        tableView.empty_verticalOffset = -32
        tableView.separatorStyle = .none
        if #available(iOS 11.0, *) {
            tableView.contentInsetAdjustmentBehavior = .never
        }
        tableView.contentInset = UIEdgeInsets(top: 0, left: 0, bottom: QHeightBottom, right: 0)
        tableView.register(cellWithClass: SearchLenovoswordViewCell.self)

    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
        self.bind()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }


    var selectClosure: ((ConnectWord) -> Swift.Void)?

    var searchKeyword: String = ""

    func viewLayout() {
        self.addSubview(self.lenovoTableView)
        self.lenovoTableView.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
        }

        RxKeyboard.instance.visibleHeight
            .drive(onNext: { [weak self] keyboardVisibleHeight in
                guard let self = self else { return }

                if keyboardVisibleHeight > 0 {
                    self.lenovoTableView.snp.remakeConstraints { maker in
                        maker.top.left.right.equalToSuperview()
                        maker.bottom.equalTo(-keyboardVisibleHeight)
                    }
                } else {
                    self.lenovoTableView.snp.remakeConstraints { (maker) in
                        maker.edges.equalToSuperview()
                    }
                }
                self.lenovoTableView.superview?.layoutIfNeeded()

            }).disposed(by: rx.disposeBag)
    }

    func bind() {

        self.viewModel.lenovoRelay.asDriver().skip(1).drive(onNext: { [weak self](model) in
            guard let self = self else { return }

            self.lenovoTableView.safeScrollToRow(at: IndexPath.init(item: 0, section: 0), at: .top, animated: false)

            if let list = model.result {
                self.resultArray = list
            }

            self.lenovoTableView.si.reloadDataWithStyle()


        }).disposed(by: rx.disposeBag)


    }

    func lenovoRefresh() {
        //searchType可用值:1-综合,2-商品,3-文章,4-用户,5-文创
        self.viewModel.loadLenovoList(searchKey: self.searchKeyword, searchType: "2")
    }

}

extension UGCSearchLenovoView: UITableViewDataSource, UITableViewDelegate {

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return self.resultArray.count
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: SearchLenovoswordViewCell.self)
        let model = self.resultArray[indexPath.row]
        cell.configModel(model: model, searchKeyword: self.searchKeyword)
        return cell
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let model = self.resultArray[indexPath.row]
        self.selectClosure?(model)
    }
}
