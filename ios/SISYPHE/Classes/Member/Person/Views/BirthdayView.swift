//
//  BirthdayView.swift
//  SISYPHE
//
//  Created by trimaximus on 2022/3/15.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import UIKit
import SnapKit
import SwifterSwift
import Then

class BirthdayView: QModalView {
    
    private lazy var titleView = UIView().then { view in
        let label = UILabel()
        label.font = .xRegular(14)
        label.textColor = .x7A7A7A
        label.text = "请选择您的出生日期"
        let cancelButton = UIButton()
        cancelButton.titleLabel?.font = .xRegular(14)
        cancelButton.setTitleColor(.xBlack(0.4), for: .normal)
        cancelButton.setTitle("取消", for: .normal)
        cancelButton.addTarget(self, action: #selector(dismiss), for: .touchUpInside)
        let confirmButton = UIButton()
        confirmButton.titleLabel?.font = .xRegular(14)
        confirmButton.setTitleColor(.x046626, for: .normal)
        confirmButton.setTitle("确认", for: .normal)
        confirmButton.addTarget(self, action: #selector(confirmSelection), for: .touchUpInside)
        view.addSubviews([label, cancelButton, confirmButton])
        label.snp.makeConstraints { make in
            make.center.equalToSuperview()
        }
        cancelButton.snp.makeConstraints { make in
            make.leading.top.bottom.equalToSuperview()
            make.width.equalTo(60)
        }
        confirmButton.snp.makeConstraints { make in
            make.top.trailing.bottom.equalToSuperview()
            make.width.equalTo(60)
        }
    }
    
    lazy var datePicker = UIDatePicker().then { picker in
        if #available(iOS 13.4, *) {
            picker.preferredDatePickerStyle = .wheels
        }
        picker.datePickerMode = .date
        picker.maximumDate = Date()
    }
    
    var resultClosure: ((Date) -> Void)?
    
    override func viewLayout() {
        super.viewLayout()
        self.backViewHeight = 226 + QHeightBottom
        self.backView.addSubviews([self.titleView, self.datePicker])
        self.titleView.snp.makeConstraints { make in
            make.leading.top.trailing.equalToSuperview()
            make.height.equalTo(52)
        }
        self.datePicker.snp.makeConstraints { make in
            make.leading.trailing.equalToSuperview()
            make.top.equalTo(self.titleView.snp.bottom)
            make.height.equalTo(174)
        }
    }
    
    func setDate(_ date: Date) {
        self.datePicker.date = date
    }
    
    @objc private func confirmSelection() {
        self.resultClosure?(self.datePicker.date)
        self.dismiss()
    }
}
