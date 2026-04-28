//
//  SKUPromotionCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/7/12.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import protocol SiSYPHEBase.BaseCellDelegate
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QWidthScreen
import UIKit
import SiSYPHEUIKit

class SKUPromotionCell: UICollectionViewCell {
    weak var delegate: BaseCellDelegate?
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
        tableView.register(cellWithClass: SKUPromotionItemCell.self)
        tableView.dataSource = self
        tableView.delegate = self
    }
    
    var activities: [ProductActivityModel]? {
        didSet {
            self.tableView.reloadData()
        }
    }
    
    var selectedActivity: ProductActivityModel? {
        didSet {
            guard let activity = self.selectedActivity else { return }
            if let row = self.activities?.firstIndex(where: { $0.activityCode == activity.activityCode }) {
                DispatchQueue.main.async {
                    self.tableView.selectRow(at: IndexPath(row: row, section: 0), animated: false, scrollPosition: .none)
                }
            }
        }
    }
    
    var selectionClosure: ((ProductActivityModel) -> Void)?
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.contentView.addSubview(self.containerView)
        self.containerView.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(16)
            maker.trailing.equalToSuperview().offset(-16)
            maker.top.equalToSuperview().offset(0)
            maker.bottom.equalToSuperview()
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    class func cellSize(_ activities: [ProductActivityModel]?) -> CGSize {
        guard let activities = activities, !activities.isEmpty else { return .zero }
        var height: CGFloat = 36
        activities.forEach { activity in
            height += SKUPromotionItemCell.cellHeight(activity)
        }
        //        height += 6
        //        return CGSize(width: QWidthScreen, height: height + 30)
        return CGSize(width: QWidthScreen, height: height + 20.sfit)
    }
}

extension SKUPromotionCell: UITableViewDataSource, UITableViewDelegate {
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        guard let activities = self.activities else { return 0 }
        return activities.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: SKUPromotionItemCell.self)
        cell.delegate = self
        if let activity = self.activities?[indexPath.row] {
            if let selectedActivity = self.selectedActivity {
                cell.isSelected = selectedActivity.activityCode == activity.activityCode
            } else {
                cell.isSelected = false
            }
            cell.config(activity)
        }
        return cell
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        guard let activity = self.activities?[indexPath.row] else { return 0 }
        return SKUPromotionItemCell.cellHeight(activity)
    }
    
    func tableView(_ tableView: UITableView, willSelectRowAt indexPath: IndexPath) -> IndexPath? {
        guard let activity = self.activities?[indexPath.row] else { return nil }
        if (activity.activityCategory != .EXCHANGE_PURCHASE && activity.isCanJoin == true) {
            return indexPath
        } else {
            SIToast.makeToast("暂不满足活动条件", .warning)
            return nil
        }
    }
    
    func tableView(_ tableView: UITableView, didDeselectRowAt indexPath: IndexPath) {
        let cell = tableView.cellForRow(at: indexPath)
        cell?.isSelected = false
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        guard let activity = self.activities?[indexPath.row] else { return }
        let cell = tableView.cellForRow(at: indexPath) as? SKUPromotionItemCell
        cell?.isSelected = true
        self.selectionClosure?(activity)
    }
}

extension SKUPromotionCell: BaseCellDelegate {
    func action(model: Any?) {
        self.delegate?.action?(model: model)
    }
}
