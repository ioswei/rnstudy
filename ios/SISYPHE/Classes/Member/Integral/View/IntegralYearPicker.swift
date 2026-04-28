//
//  IntegralYearPicker.swift
//  SISYPHE
//
//  Created by Link on 2023/8/16.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import SnapKit
import SwifterSwift
import Then
import UIKit

class IntegralYearPicker: QModalView {
    private lazy var titleView = UIView().then { view in
        let label = UILabel()
        label.font = .xRegular(14)
        label.textColor = .x7A7A7A
        label.text = "请选择年份"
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
    
    let years: [Int] = {
            let currentYear = Calendar.current.component(.year, from: Date())
            return Array(2021...currentYear)
        }()

    lazy var datePicker = UIPickerView().then { picker in
        picker.dataSource = self
        picker.delegate = self
    }

    var resultClosure: ((Int) -> Void)?

    override func viewLayout() {
        super.viewLayout()
        backViewHeight = 252 + QHeightBottom
        backView.addSubviews([titleView, datePicker])
        titleView.snp.makeConstraints { make in
            make.leading.top.trailing.equalToSuperview()
            make.height.equalTo(52)
        }
        datePicker.snp.makeConstraints { make in
            make.leading.trailing.equalToSuperview()
            make.top.equalTo(self.titleView.snp.bottom)
            make.height.equalTo(174)
        }
        
        datePicker.selectRow(years.count-1, inComponent: 0, animated: false)
    }
    // 当前选中的年
    var selYear: Int = Calendar.current.component(.year, from: Date())

    @objc private func confirmSelection() {
        resultClosure?(selYear)
        dismiss()
    }
}

extension IntegralYearPicker: UIPickerViewDelegate, UIPickerViewDataSource {
    func pickerView(_ pickerView: UIPickerView, titleForRow row: Int, forComponent component: Int) -> String? {
        return "\(years[row])年"
    }

    func pickerView(_ pickerView: UIPickerView, didSelectRow row: Int, inComponent component: Int) {
        selYear = years[row]
    }

    // MARK: - UIPickerViewDataSource
    func numberOfComponents(in pickerView: UIPickerView) -> Int {
        return 1
    }

    func pickerView(_ pickerView: UIPickerView, numberOfRowsInComponent component: Int) -> Int {
        return years.count
    }
    
    func pickerView(_ pickerView: UIPickerView, rowHeightForComponent component: Int) -> CGFloat {
        return 44
    }
}
