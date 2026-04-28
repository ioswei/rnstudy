//
//  ApplierPersonManagerVC.swift
//  SISYPHE
//
//  Created by Link on 2022/1/14.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.QHeightBottom
import enum SiSYPHEBase.SEmptyState
import UIKit
import SiSYPHEUIKit
import class SiSYPHEOCLegacy.ZJAnimationPopView


class ApplierPersonManagerVC: ApplierBaseManagerVC {
    
    lazy var tableView = UITableView().then { tableView in
        tableView.si.tableViewDefault()
        tableView.frame = CGRect(x: 0, y: NavBarHeight, width: QWidthScreen, height: self.view.height - NavBarHeight)
        tableView.backgroundColor = .clear
        tableView.separatorStyle = .none
        tableView.delegate = self
        tableView.dataSource = self
        tableView.rowHeight = UITableView.automaticDimension
        tableView.contentInset = UIEdgeInsets(top: SpacingMacro.spacing_s, left: 0, bottom: SpacingMacro.spacing_s, right: 0)
        tableView.showsVerticalScrollIndicator = false
        tableView.showsHorizontalScrollIndicator = false
        //        tableView.emptyMessage = "当前暂无报名人"
        tableView.register(cellWithClass: ApplierManagerListCell.self)
    }
    
    override func bind() {
        super.bind()
        viewModal?.applierListRelay.skip(1).subscribe(onNext: { [weak self] model in
            guard let self = self else { return }
            self.dataArray = model
            //            self.tableView.tableHeaderView = self.tableViewHeaderView
            self.tableViewReload(.empty)
        }).disposed(by: rx.disposeBag)
        
        viewModal?.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            switch action {
            case .toast(let message):
                self.view.si.makeToast(message)
            case .lost:
                self.tableViewReload(.lost)
            case .failed:
                self.tableViewReload(.faild)
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)
        
        viewModal?.refreshObject.subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            self.tableViewReload(.empty)
        }).disposed(by: self.rx.disposeBag)
        
        //        // 点击新增报名人取消按钮
        //        addPopContentView.cancelButton.rx.tap.subscribe(onNext: { [weak self] _ in
        //            guard let popAnimationView = self?.popAnimationView else {
        //                return
        //            }
        //            popAnimationView.dismiss()
        //            self?.view.endEditing(true)
        //            self?.addPopContentView.clearContenInfo()
        //            Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfactivity_newpaticipants_cancel.rawValue)
        //        }).disposed(by: rx.disposeBag)
        //
        //        // 点击新增报名人确认按钮
        //        addPopContentView.addApplierBlock = { [weak self] params in
        //            guard let popAnimationView = self?.popAnimationView else {
        //                return
        //            }
        //            self?.viewModal?.addApplier(params: params as! Dictionary<String, Any>, returnBlock: { isSuccess in
        //                if isSuccess {
        //                    popAnimationView.dismiss()
        //                    self?.addPopContentView.clearContenInfo()
        //                    self?.view.endEditing(true)
        //                }
        //            })
        //            Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfactivity_newpaticipants_confirm.rawValue)
        //        }
        addPopContentView.addApplierBlock = { [weak self] params in
            //            self?.viewModal?.addApplier(params: params as! Dictionary<String, Any>, returnBlock: { isSuccess in
            //                if isSuccess {
            //                    self?.addPopContentView.clearContenInfo()
            //                    self?.addPopContentView.dismiss()
            //                }
            //            })
            self?.refresh()
            Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfactivity_newpaticipants_confirm.rawValue)
        }
    }
    
    func layoutView() {
        
        view.addSubviews([tableView, bottomSuper])
        tableView.emptyTapBlock = {[weak self] in
            self?.refresh()
        }
        
        bottomSuper.snp.makeConstraints { make in
            make.left.bottom.right.equalToSuperview()
            make.height.equalTo(64.sfit + QHeightBottom)
        }
        
        bottomSuper.isHidden = true
        bottomSuper.addSubview(bottomAddButton)
        bottomAddButton.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(SpacingMacro.spacing_xs)
            make.left.equalToSuperview().offset(SpacingMacro.spacing_m)
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_m)
            make.height.equalTo(48.sfit)
        }
        
        tableView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.top.equalTo(customNavBarView.snp.bottom)
        }
        
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.pageViewName = "管理报名人页面"
        
        bind()
        refresh()
        
        view.backgroundColor = .color_background_gray_2
        title = "报名人管理"
        
        layoutView()
    }
    
    /// 删除报名人
    func deleteApplierPersonPressed(_ id: String, _ section: Int) {
        
        let altert = SIDialog(title: "确定删除该报名人？", content: "删除后将无法恢复", true)
        let cancleAction = SiDialogAction(title: "取消", style: .cancle) {
            
        }
        
        let comfirmAction = SiDialogAction(title: "删除", style: .confirm) { [weak self] in
            guard let `self` = self else { return }
            ///删除
            Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfactivity_paticipants_delete.rawValue)
            self.viewModal?.deleteApplier(applicantId: id)
            
            self.dataArray.remove(at: section)
            self.tableView.deleteSections(IndexSet(arrayLiteral: section), with: .left)
//            if self.dataArray.count <= 0 {
                self.tableViewReload(.empty)
//            }
        }
        altert.alertActions = [cancleAction, comfirmAction]
        if let lastButton = altert.subviews.last?.subviews.last?.subviews.last as? SIBoxButton {
            lastButton.setBackgroundColor(.color_background_error_6, .normal)
        }
        altert.showAlert()
    }
    
    private func tableViewReload(_ state: SEmptyState) {
        if state == .empty {
            self.tableView.si.reloadData(state, R.image.new_theme_empty_icon(), "你还没有添加报名人")
        } else {
            self.tableView.si.reloadData(state)
        }
        if dataArray.count == 0 && state == .empty {
            self.tableView.emptyView.addSubview(self.addButton)
            self.addButton.snp.makeConstraints { make in
                make.top.equalTo(self.tableView.emptyView.stateLabel.snp.bottom).offset(SpacingMacro.spacing_s)
                make.centerX.equalToSuperview()
                make.size.equalTo(CGSize(width: 104, height: 40).sfit)
            }
            bottomSuper.isHidden = true
            tableView.snp.remakeConstraints { make in
                make.left.right.bottom.equalToSuperview()
                make.top.equalTo(customNavBarView.snp.bottom)
            }
        } else {
            bottomSuper.isHidden = false
            tableView.snp.remakeConstraints { make in
                make.left.right.equalToSuperview()
                make.bottom.equalTo(bottomSuper.snp.top)
                make.top.equalTo(customNavBarView.snp.bottom)
            }
        }
    }
    
    //MARK: - lazy
    
    lazy var addButton: SIBoxButton = {
        let button = SIBoxButton(type: .solid, size: .L, block: true)
        button.setImage(SIKitIcon(.plus), .normal)
        button.setTitle("新增", .normal, .center)
        button.addTarget(self, action: #selector(popAddApplierView), for: .touchUpInside)
        return button
    }()
    
    lazy var bottomAddButton: SIBoxButton = {
        let button = SIBoxButton(type: .solid, size: .XL, block: true)
        button.setImage(SIKitIcon(.plus), .normal)
        button.setTitle("新增", .normal, .center)
        button.addTarget(self, action: #selector(popAddApplierView), for: .touchUpInside)
        return button
    }()
    
    lazy var bottomSuper: UIView = {
        let view = UIView()
        view.backgroundColor = .white
        return view
    }()
    
}

extension ApplierPersonManagerVC: UITableViewDelegate, UITableViewDataSource {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return 1
    }
    
    func numberOfSections(in tableView: UITableView) -> Int {
        return dataArray.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: ApplierManagerListCell.self)
        cell.updateLayout(isFirst: indexPath.section == 0, isLast: indexPath.section == dataArray.count - 1)
        cell.applierModel = dataArray[indexPath.section]
        cell.selectedHidden(enable: true)
        cell.deletedBlock = { [weak self] appid in
            guard let `self` = self else { return }
            self.deleteApplierPersonPressed(appid, indexPath.section)
        }
        return cell
    }
    
    //    func tableView(_ tableView: UITableView, canEditRowAt indexPath: IndexPath) -> Bool {
    //        return true
    //    }
    
    //    func tableView(_ tableView: UITableView, editingStyleForRowAt indexPath: IndexPath) -> UITableViewCell.EditingStyle {
    //        return .delete
    //    }
    //
    //    func tableView(_ tableView: UITableView, trailingSwipeActionsConfigurationForRowAt indexPath: IndexPath) -> UISwipeActionsConfiguration? {
    //        let action = UIContextualAction(style: .normal, title: "删除") {
    //            action, view, completionHandler in
    //            tableView.dataSource?.tableView?(tableView, commit: .delete, forRowAt: indexPath)
    //        }
    //        action.backgroundColor = .xE91331
    //        let configuration = UISwipeActionsConfiguration(actions: [action])
    //        return configuration
    //    }
    
    //    func tableView(_ tableView: UITableView, commit editingStyle: UITableViewCell.EditingStyle, forRowAt indexPath: IndexPath) {
    //        switch editingStyle {
    //        case .delete:
    //            Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfactivity_paticipants_delete.rawValue)
    //            let applierModel = dataArray[indexPath.section]
    //            viewModal?.deleteApplier(applicantId: applierModel.applicantId)
    //
    //            dataArray.remove(at: indexPath.section)
    //            tableView.deleteSections(IndexSet(arrayLiteral: indexPath.section), with: .left)
    //            if self.dataArray.count <= 0 {
    //                self.tableView.si.reloadDataWithStyle(.empty, "当前暂无报名人")
    //            }
    //            break
    //        default:
    //            break
    //        }
    //    }
    
    
    
}

