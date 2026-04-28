//
//  SIAddApplierPikerView.swift
//  SISYPHE
//
//  Created by yh on 2025/3/26.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//
import SiSYPHEUIKit
import SiSYPHEBase
import UIKit

class SIAddApplierPikerView: UIView {
    
    var dismissBlock: Function?
    var selectRowBlock: FunctionParam?

    /// 单个Picker cell高度
    private let pickerCellHeight = 48.sfit
    private let contentHeightH = UIScreen.main.bounds.width + SINavigationBar.height - 48.sfit * 2
    
    private let idTitleArray = ["身份证", "港澳居民往来内地通行证", "台胞证", "护照"]

    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
        mounted()
    }
    
    public required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    private func mounted() {
        
        pickerView.delegate = self
        pickerView.dataSource = self
        
        //        // 设置默认选中项
        //        setSelectedRowComponent(date: Date(), animate: false)
        
        contentHeightView.addSubview(navigationBar)
        contentHeightView.layer.maskedCorners = [.layerMinXMinYCorner, .layerMaxXMinYCorner]
        contentHeightView.layer.cornerRadius = SpacingMacro.radius_l
        contentHeightView.layer.masksToBounds = true
    }
    
    private func viewLayout() {
        backgroundColor = .black.withAlphaComponent(0.5)
        addSubview(contentHeightView)
        contentHeightView.addSubview(navigationBar)
        contentHeightView.addSubview(pickerView)
        contentHeightView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.bottom.equalToSuperview().offset(contentHeightH)
            make.height.equalTo(contentHeightH)
        }
        navigationBar.snp.makeConstraints { make in
            make.top.right.left.equalToSuperview()
            make.height.equalTo(SINavigationBar.height)
        }
        
        pickerView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(navigationBar.snp.bottom)
            make.bottom.equalToSuperview()
        }
        
        addGestureRecognizer(dismissGestureRecognizer)
    }
    
    /// 弹出Picker
    open func showPop() {
        Self.getCurrentVC()?.view.addSubview(self)
        snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        layoutIfNeeded()
        UIView.animate(withDuration: 0.2) {
            self.contentHeightView.snp.updateConstraints { make in
                make.bottom.equalToSuperview()
            }
            self.layoutIfNeeded()
        }
    }
    
    /// 隐藏Picker
    @objc open func dismissPop() {
        self.dismissBlock?()
        UIView.animate(withDuration: 0.2) {
            self.contentHeightView.snp.updateConstraints { make in
                make.bottom.equalToSuperview().offset(self.contentHeightH)
            }
            self.layoutIfNeeded()
        } completion: { _ in
            self.removeFromSuperview()
        }
    }
    
    /// 确认选择日期
    private func confrimChoseDate() {
        self.selectRowBlock?(pickerView.selectedRow(inComponent: 0))
        self.dismissPop()
    }
    
    /// 选择器
    lazy var pickerView: UIPickerView = {
        let view = UIPickerView()
        return view
    }()
    
    private lazy var contentHeightView: UIView = {
        let view = UIView()
        view.backgroundColor = .white
        return view
    }()
    
    /// 导航栏
    private lazy var navigationBar: SINavigationBar = {
        let view = SINavigationBar()
        view.addLeftButton(barButton: SIBarButton(title: "取消", font: UIFont.font_label_02_400(), color: UIColor.black.withAlphaComponent(0.6))) { [weak self] in
            self?.dismissPop()
        }
        view.addRightButton(barButton: SIBarButton(title: "确认", font: UIFont.font_label_02_400(), color: UIColor.color_text_icon_brand_primary)) { [weak self] in
            self?.confrimChoseDate()
        }
        return view
    }()
    
    private lazy var dismissGestureRecognizer: UITapGestureRecognizer = {
        let gestureRecognize = UITapGestureRecognizer(target: self, action: #selector(dismissPop))
        gestureRecognize.delegate = self
        return gestureRecognize
    }()
}

// MARK: UIPickerViewDelegate, UIPickerViewDataSource

extension SIAddApplierPikerView: UIPickerViewDelegate, UIPickerViewDataSource {
    public func numberOfComponents(in pickerView: UIPickerView) -> Int {
        return 1
    }
    
    public func pickerView(_ pickerView: UIPickerView, numberOfRowsInComponent component: Int) -> Int {
        return idTitleArray.count
    }
    
    // 自定义视图以设置字体大小
    public func pickerView(_ pickerView: UIPickerView, viewForRow row: Int, forComponent component: Int, reusing view: UIView?) -> UIView {
        var label: UILabel
        if let view = view as? UILabel {
            label = view
        } else {
            label = UILabel()
            label.textAlignment = .center
        }
        
        label.font = .font_label_02_500() // 设置字体大小为20
        label.textColor = .black // 设置字体颜色
        label.backgroundColor = .white // 设置背景颜色
        label.text = idTitleArray[row]

        return label
    }
    
    public func pickerView(_ pickerView: UIPickerView, rowHeightForComponent component: Int) -> CGFloat {
        return pickerCellHeight
    }
    
    public func pickerView(_ pickerView: UIPickerView, didSelectRow row: Int, inComponent component: Int) {
        
        
    }
    
}

extension SIAddApplierPikerView: UIGestureRecognizerDelegate {
    override public func gestureRecognizerShouldBegin(_ gestureRecognizer: UIGestureRecognizer) -> Bool {
        if gestureRecognizer == dismissGestureRecognizer {
            return gestureRecognizer.location(in: contentHeightView).y < 0
        }
        return true
    }
}

