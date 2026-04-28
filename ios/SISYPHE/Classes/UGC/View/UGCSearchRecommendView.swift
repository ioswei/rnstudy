//
//  UGCSearchRecommendView.swift
//  SISYPHE
//
//  Created by alw on 2022/11/29.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//  默认推荐页

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.kMargin
import UIKit
import SnapKit
import Then


class UGCSearchRecommendView: UIView {

    let viewModel = UGCSearchViewModel()

    var hotArray = [GoodsResultModel]()
    var maybeArray = [GoodsResultModel]()
    var historyModel = UGCSearchHistroyModel()
    
    var deleteViewModel = NewSearchViewModel()
    
    var isOpen: Bool = false

    lazy var recommendTableView = UITableView(frame: .zero, style: .grouped).then { (tableView) in
        tableView.dataSource = self
        tableView.delegate = self
        tableView.si.tableViewDefault()
        tableView.accessibilityValue = kContentListValue
//        tableView.emptyMessage = "暂无推荐内容"
        tableView.empty_verticalOffset = -32
        tableView.separatorStyle = .none
        if #available(iOS 11.0, *) {
            tableView.contentInsetAdjustmentBehavior = .never
        }
        tableView.contentInset = UIEdgeInsets(top: 0, left: 0, bottom: QHeightBottom, right: 0)
        tableView.register(cellWithClass: UGCSearchResultCell.self)
        tableView.register(cellWithClass: UGCSearchHistoryCell.self)
//        tableView.emptyDataSetView { view in
//            view.isHidden = false
//        }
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

    var selectHistoryClosure: ((String) -> Swift.Void)?
    var selectClosure: ((GoodsResultModel) -> Swift.Void)?

    func viewLayout() {
        self.addSubview(self.recommendTableView)
        self.recommendTableView.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
        }
    }

    func bind() {

        self.viewModel.recommendRelay.asDriver().skip(1).drive(onNext: { [weak self](model) in
            guard let self = self else { return }

            self.historyModel = UGCSearchRecommendModel.calculateHistoryFrame(history: model.history, isOpen: self.isOpen)
            self.hotArray = model.hots
            self.maybeArray = model.maybeChoice

            self.recommendTableView.si.reloadDataWithStyle(.empty, "暂无推荐内容")

        }).disposed(by: rx.disposeBag)

    }

    func recommendRefresh() {
        self.viewModel.loadRecommendList()
    }

    @objc func deleteHistory() {
        closeEditing()
        let alertView = CommonAlertView(title: "确定删除全部历史记录？", message: nil)
        let cancelAction = CommonAlertAction(title: "取消",
                                             type: .cancel, handler: {})
        let confirmAction = CommonAlertAction(title: "确定") { [weak self] in
            guard let self = self else { return }
            self.deleteHistoryAction()
        }
        alertView.actions = [cancelAction, confirmAction]
        alertView.show()
    }
    
    func deleteHistoryAction() {
        deleteViewModel.deleteLocalSearchHistoryRelay.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            UIView.performWithoutAnimation {
                QToast(message: "删除成功")
                self.historyModel.history = [UGCHistroyViewModel]()
                self.recommendTableView.si.reloadDataWithStyle(.empty, "暂无推荐内容")
            }
        }).disposed(by: self.rx.disposeBag)
        // 4 ugc搜索
        self.deleteViewModel.deleteLocalSearchHistory(searchPageDetailChannel: 4)
    }

    func closeEditing() {
        self.superview?.endEditing(true)
    }
}

extension UGCSearchRecommendView: UITableViewDataSource, UITableViewDelegate {

    func numberOfSections(in tableView: UITableView) -> Int {

        if historyModel.history.count == 0 && self.hotArray.count == 0 && self.maybeArray.count == 0 {
            return 0
        }
        return 3
    }

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        if section == 0 {
            return 1
        }else if section == 1 {
            return self.maybeArray.count
        } else {
            return self.hotArray.count
        }
    }

    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        let headerView = UIView()
        let titleLabel = UILabel.label(.xMedium(14), textColor: .x333333, text: "")
        if section == 0 {
            titleLabel.text = "搜索历史"
        }else if section == 1 {
            titleLabel.text = "你可能会选择"
        } else {
            titleLabel.text = "近期热门"
        }
        headerView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { maker in
            maker.left.equalTo(kMargin)
            maker.right.equalTo(-kMargin)
            maker.top.equalTo(12)
        }
        if section == 0 {
            let deleteButton = UIButton(type: .custom)
            deleteButton.setImage(UIImage.init(named: "ugc_delete_icon"), for: .normal)
            headerView.addSubview(deleteButton)
            deleteButton.snp.makeConstraints { make in
                make.right.equalToSuperview().offset(-7)
                make.centerY.equalTo(titleLabel)
                make.size.equalTo(CGSize(width: 30, height: 30))
            }
            deleteButton.addTarget(self, action: #selector(deleteHistory), for: .touchUpInside)
            return historyModel.history.count > 0 ? headerView : nil
        } else if section == 1 {
            return maybeArray.count > 0 ? headerView : nil
        } else {
            return hotArray.count > 0 ? headerView : nil
        }
        
    }
        

    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        // 12 + 22 + 8
        if section == 0 {
            return historyModel.history.count > 0 ? 42 : 0.1
        } else if section == 1 {
            return maybeArray.count > 0 ? 42 : 0.1
        } else {
            return hotArray.count > 0 ? 42 : 0.1
        }
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        if indexPath.section == 0 {
            let cell = tableView.dequeueReusableCell(withClass: UGCSearchHistoryCell.self)
            cell.model = historyModel
            cell.foldActionClosure = {[weak self] in
                guard let self = self else { return }
                self.closeEditing()
                self.isOpen = !self.isOpen
                self.historyModel = UGCSearchRecommendModel.calculateHistoryFrame(history: self.viewModel.recommendRelay.value.history, isOpen: self.isOpen)
                self.recommendTableView.si.reloadDataWithStyle()
            }
            cell.selectedItemClosure = {[weak self] histroy in
                guard let self = self else { return }
                self.selectHistoryClosure?(histroy)
            }
            return cell
        }
        let cell = tableView.dequeueReusableCell(withClass: UGCSearchResultCell.self)
        if indexPath.section == 1 {
            cell.model = self.maybeArray[indexPath.row]
        } else {
            cell.model = self.hotArray[indexPath.row]
        }

        return cell
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        if indexPath.section == 0 {
            if historyModel.history.count == 0 {
                return 0.01
            }else{
                if historyModel.isCanOpen {
                    return historyModel.actionFrame.maxY + 12
                } else {
                    return (historyModel.history.last?.wordFrame.maxY ?? 0) + 12
                }
            }
        } else {
            return UITableView.automaticDimension
        }
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        if indexPath.section == 0 {
         
            return
        }
        var model: GoodsResultModel
        if indexPath.section == 1 {
            model = self.maybeArray[indexPath.row]
        } else {
            model = self.hotArray[indexPath.row]
        }
        self.selectClosure?(model)
    }
    
    func scrollViewWillBeginDragging(_ scrollView: UIScrollView) {
        closeEditing()
    }
}
