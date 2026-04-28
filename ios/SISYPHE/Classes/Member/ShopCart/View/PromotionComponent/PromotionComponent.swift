//
//  PromotionComponent.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/7/20.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QiPhoneX
import let SiSYPHEBase.QHeightScreen
import SiSYPHEUIKit
import UIKit


class PromotionComponent: QModalView {
    
    lazy var tableView = UITableView().then { tableView in
        tableView.backgroundColor = .white
        tableView.cornerRadius = 4
        tableView.bounces = false
        tableView.showsVerticalScrollIndicator = false
        tableView.separatorStyle = .none
        tableView.contentInset = UIEdgeInsets(top: 6, left: 0, bottom: 6, right: 0)
        tableView.register(cellWithClass: PromotionItemCell.self)
        tableView.dataSource = self
        tableView.delegate = self
    }
    
    lazy var confirmButton: SIBoxButton = {
        let button = SIBoxButton(type: .soft, size: .L)
        button.setTitle("确 定", .normal)
        button.addTarget(self, action: #selector(confirmAction), for: .touchUpInside)
        button.setColor(.color_text_icon_white_1, .normal)
        button.setBackgroundColor(.color_background_brand_primary_6, .normal)
        return button
    }()
    
    var activities: [ProductActivityModel]? {
        didSet {
            self.tableView.reloadData()
        }
    }
    
    var selectedActivity: ProductActivityModel?
    
    var sku: CartSku? {
        didSet {
            guard let sku = self.sku, let activities = self.activities else { return }
            if let row = activities.firstIndex(where: { $0.activityCode == sku.activityCode }) {
                self.selectedActivity = activities[row]
                DispatchQueue.main.async {
                    self.tableView.selectRow(at: IndexPath(row: row, section: 0),
                                             animated: false, scrollPosition: .top)
                }
            }
        }
    }
    
    var originalActivityCode: String {
        return self.sku?.currentActivity?.activityCode ?? ""
    }
    
    var confirmClosure: ((CartSku, String) -> Void)?
    
    override func viewLayout() {
        super.viewLayout()
        self.backViewHeight = 524.sfit
        self.titleLabel.font = .font_title_03_500()
        self.titleLabel.text = "优惠活动"
        self.titleLabel.textColor = .color_text_icon_black_1
        
        closeButton.setImage(SIKitIcon(.close_regular).si.imageWithTintColor(color: .color_text_icon_black_1), for: .normal)
        closeButton.snp.remakeConstraints { maker in
            maker.centerY.equalTo(self.titleLabel)
            maker.trailing.equalTo(-SpacingMacro.spacing_m)
            maker.size.equalTo(CGSize(width: 24, height: 24).sfit)
        }
        closeButton.isHidden = false
        
        self.backView.addSubview(self.confirmButton)
        self.confirmButton.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(SpacingMacro.spacing_m)
            maker.trailing.equalToSuperview().offset(-SpacingMacro.spacing_m)
            maker.bottom.equalToSuperview().offset(QiPhoneX ? -33 : -16)
//            maker.height.equalTo(40.sfit)
        }
        
        self.backView.addSubview(self.tableView)
        self.tableView.snp.makeConstraints { maker in
            maker.leading.equalToSuperview()
            maker.trailing.equalToSuperview()
            maker.bottom.equalTo(self.confirmButton.snp.top).offset(-SpacingMacro.spacing_m).priority(.high)
            maker.top.equalTo(self.titleLabel.snp.bottom).offset(10).priority(.high)
        }
    }
    
    @objc private  func confirmAction() {
        guard let sku = self.sku,
              let selectedActivity = self.selectedActivity else { return }
        if selectedActivity.activityCode != self.originalActivityCode {
            self.confirmClosure?(sku, selectedActivity.activityCode)
        }
        self.dismiss()
    }
    
    @objc private  func closeAction() {
        self.dismiss()
    }
    
    class func show(with sku: CartSku,
                    confirmClosure: ((CartSku, String) -> Void)?) {
        delayToMainThread(0) {
            SILoading.loading()
        }
        let skuId = sku.skuId
        var isCombine = false
        if sku.comboDetail.count > 0 {
            isCombine = true
        }
        QViewModel().fetchSkuSpuActivityInfoV2(skuCode: skuId, quantity: sku.quantity, isCombine: isCombine, activityModelsBlock: { model in
            delayToMainThread(0) {
                SILoading.dismiss()
            }
            if !model.activity.isEmpty {
                let component = PromotionComponent()
                component.activities = model.activity
                component.sku = sku
                component.confirmClosure = confirmClosure
                component.show()
            }
        }) { model in
            delayToMainThread(0) {
                SILoading.dismiss()
            }
        }
    }
}

extension PromotionComponent: UITableViewDataSource, UITableViewDelegate {
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return self.activities?.count ?? 0
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: PromotionItemCell.self)
        if let activity = self.activities?[indexPath.row] {
            cell.config(activity, isEnabble: true)
            if let selectedActivity = self.selectedActivity {
                cell.isSelected = selectedActivity.activityCode == activity.activityCode
            } else {
                cell.isSelected = false
            }
        }
        return cell
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        guard let activity = self.activities?[indexPath.row] else { return 0 }
        return PromotionItemCell.cellHeight(activity)
    }
    
    func tableView(_ tableView: UITableView, didDeselectRowAt indexPath: IndexPath) {
        let cell = tableView.cellForRow(at: indexPath)
        cell?.isSelected = false
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        guard let activity = self.activities?[indexPath.row] else { return }
        let cell = tableView.cellForRow(at: indexPath)
        cell?.isSelected = true
        self.selectedActivity = activity
    }
    
}
