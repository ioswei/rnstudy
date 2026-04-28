//
//  SKUNewPromotionCell.swift
//  SISYPHE
//
//  Created by 张传海 on 2025/2/7.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import protocol SiSYPHEBase.BaseCellDelegate
import class SiSYPHEBase.BaseCell
import class SiSYPHEBase.BaseCollectionCell
import let SiSYPHEBase.QWidthScreen
import UIKit
import SiSYPHEUIKit

protocol SKUNewSelectionClosureDelegate: AnyObject {
    
    func selectionClosure(_ model: SKUActivityDetailModel)
    
    func toggleSelectedActivityGifts(_ model: SKUActivityDetailModel?)
    
}

extension SKUNewSelectionClosureDelegate {
    
    func selectionClosure(_ model: SKUActivityDetailModel) {
        
    }
    
    func toggleSelectedActivityGifts(_ model: SKUActivityDetailModel) {
        
    }
    
}

class SKUNewPromotionCell: BaseCollectionCell {
    
    public weak var selectedDelegate: SKUNewSelectionClosureDelegate?
    
    lazy var containerView = UIView().then { view in
        view.addSubview(self.tableView)
        self.tableView.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }
    }
    
    lazy var tableView = UITableView().then { tableView in
        let headerView = UIView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 20.sfit))
        let titleLabel = UILabel()
        titleLabel.font = .font_title_04_500()
        titleLabel.textColor = .color_text_icon_black_1
        titleLabel.text = "优惠活动"
        headerView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { maker in
            maker.leading.equalToSuperview()
            maker.top.equalToSuperview()
        }
        tableView.tableHeaderView = headerView
        tableView.separatorStyle = .none
        tableView.isScrollEnabled = false
        tableView.register(cellWithClass: SKUNewPromotionItemCell.self)
        tableView.dataSource = self
        tableView.delegate = self
    }
    
    var activities: [SKUActivityDetailModel]? {
        didSet {
            tableView.reloadData()
            selectedActivity = activities?.first(where: { $0.activityJoinStatus == .SELECTED })
        }
    }
    
    var selectedActivity: SKUActivityDetailModel? {
        didSet {
            guard let activity = self.selectedActivity else { return }
            if let row = self.activities?.firstIndex(where: { $0.activityCode == activity.activityCode }) {
                DispatchQueue.main.async {
                    self.tableView.selectRow(at: IndexPath(row: row, section: 0), animated: false, scrollPosition: .none)
                }
            }
        }
    }
    
//    var selectionClosure: ((SKUActivityDetailModel) -> Void)?
    
    override func viewLayout() {
        contentView.addSubview(containerView)
        containerView.snp.makeConstraints { maker in
            maker.leading.equalToSuperview()
            maker.trailing.equalToSuperview()
            maker.top.equalToSuperview().offset(0)
            maker.bottom.equalToSuperview()
        }
    }
    
    class func cellSize(_ activities: [SKUActivityDetailModel]?) -> CGSize {
        guard let activities = activities, !activities.isEmpty else { return .zero }
        var height: CGFloat = 36.sfit
        activities.forEach { _ in
            height += SKUNewPromotionItemCell.cellHeight()
        }
        return CGSize(width: QWidthScreen - SpacingMacro.spacing_xxl, height: height + 20.sfit)
    }
}

extension SKUNewPromotionCell: UITableViewDataSource, UITableViewDelegate {
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        guard let activities = self.activities else { return 0 }
        return activities.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: SKUNewPromotionItemCell.self)
        cell.delegate = self
        if let activity = self.activities?[indexPath.row] {
            cell.isSelected = activity.activityJoinStatus == .SELECTED
            cell.config(activity)
        }
        return cell
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        return SKUNewPromotionItemCell.cellHeight()
    }
    
    func tableView(_ tableView: UITableView, willSelectRowAt indexPath: IndexPath) -> IndexPath? {
        guard let activity = self.activities?[indexPath.row] else { return nil }
        if (activity.activityJoinStatus != .SELECTABLE) {
            return indexPath
        } else {
            SIToast.makeToast("暂不满足活动条件", .warning, false, .window)
            return nil
        }
    }
    
    func tableView(_ tableView: UITableView, didDeselectRowAt indexPath: IndexPath) {
        let cell = tableView.cellForRow(at: indexPath)
        cell?.isSelected = false
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        guard let activity = self.activities?[indexPath.row] else { return }
        let cell = tableView.cellForRow(at: indexPath) as? SKUNewPromotionItemCell
        cell?.isSelected = true
//        self.selectionClosure?(activity)
        self.selectedDelegate?.selectionClosure(activity)
    }
    
    
}

extension SKUNewPromotionCell: BaseCellDelegate {
    func action(model: Any?) {
        self.selectedDelegate?.toggleSelectedActivityGifts(model as? SKUActivityDetailModel)
    }
}
