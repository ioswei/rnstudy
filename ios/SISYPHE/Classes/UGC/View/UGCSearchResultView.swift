//
//  UGCSearchResultView.swift
//  SISYPHE
//
//  Created by alw on 2022/11/29.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//  搜索结果页

import protocol RxSwift.ReactiveCompatible
import enum SiSYPHEBase.PFFont
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin
import UIKit



class UGCSearchResultView: UIView {

    let viewModel = UGCSearchViewModel()

    var resultArray = [GoodsResultModel]()

    lazy var resultTableView = UITableView(frame: .zero, style: .grouped).then { (tableView) in
        tableView.dataSource = self
        tableView.delegate = self
        tableView.si.tableViewDefault()
        tableView.empty_verticalOffset = -32
        tableView.separatorStyle = .none
        if #available(iOS 11.0, *) {
            tableView.contentInsetAdjustmentBehavior = .never
        }
        tableView.accessibilityValue = kContentListValue
        tableView.contentInset = UIEdgeInsets(top: 0, left: 0, bottom: QHeightBottom, right: 0)
        tableView.register(cellWithClass: UGCSearchResultCell.self)
        tableView.tableFooterView = tableViewFooterView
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

    var selectClosure: ((GoodsResultModel) -> Swift.Void)?

    var searchKeyword: String = ""

    lazy var tableViewFooterView: UIView = {
        let view = UIView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 51))
        view.backgroundColor = .clear
        let lable = UILabel().then { (label) in
            label.text = "- 到底了 -"
            label.textColor = .x7A7A7A
            label.font = PFFont.pingFangSCRegular.of(size: 12)
            view.addSubview(label)
            label.snp.makeConstraints { (make) in
                make.top.equalTo(18)
                make.centerX.equalToSuperview()
            }
        }
        view.isHidden = true
        return view
    }()

    func viewLayout() {
        self.addSubview(self.resultTableView)
        self.resultTableView.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
        }
    }

    func bind() {
        self.resultTableView.si.addInfiniteScrolling {  [weak self] in
            guard let self = self else { return }
            self.resultRefresh()
        }


        self.viewModel.resultRelay.asDriver().skip(1).drive(onNext: { [weak self](model) in
            guard let self = self else { return }

            if model.pageNum == 1 {
                self.resultTableView.safeScrollToRow(at: IndexPath.init(item: 0, section: 0), at: .top, animated: false)
            }

            if let list = model.list {
                self.resultArray = list
            }
            
            if self.resultArray.count == 0 {
                self.resultTableView.emptyDataSetView { view in
                    view.isHidden = false
                }
            }

            self.resultTableView.si.reloadDataWithStyle()

        }).disposed(by: rx.disposeBag)


        self.viewModel.refreshStatus.asDriver().drive(onNext: { [weak self] (status) in
            guard let self = self else { return }
            self.tableViewFooterView.isHidden = true
            switch status {
            case .endFooterRefresh:
                self.resultTableView.si.closeLoading()
            case .noMoreData:
                if self.resultArray.count > 0 {
                    self.tableViewFooterView.isHidden = false
                }
                self.resultTableView.si.closeLoading(true)
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)


    }

    func resultRefresh(refresh: Bool = false) {
        self.viewModel.loadResultList(refresh: refresh, searchKey: self.searchKeyword)
    }

}


extension UGCSearchResultView: UITableViewDataSource, UITableViewDelegate {
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return self.resultArray.count
    }

    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        let headerView = UIView()
        let titleLabel = UILabel.label(.xMedium(14), textColor: .x333333, text: "搜索结果")
        headerView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { maker in
            maker.left.equalTo(kMargin)
            maker.right.equalTo(-kMargin)
            maker.top.equalTo(12)
        }
        return headerView
    }

    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        // 12 + 22 + 8
        return 42
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: UGCSearchResultCell.self)
        let model = self.resultArray[indexPath.row]
        cell.model = model
        return cell
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let model = self.resultArray[indexPath.row]
        self.selectClosure?(model)
    }
}
