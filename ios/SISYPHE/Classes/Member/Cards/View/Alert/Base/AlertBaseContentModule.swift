//
//  AlertBaseContentModule.swift
//  SISYPHE
//
//  Created by Link on 2022/4/20.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import typealias SiSYPHEBase.Function
import UIKit


/**
 阅读卡弹窗基本基类框架
 */
enum AlertRightType: Int {
    case normal = 0 // 普通，可点击样式为字体主题色，背景透明
    case theme // 主题，可点击样式为字体白色，背景主题色
}

class AlertBaseContentModule: UIView {
    var title = "" {
        didSet {
            titleLabel.text = title
        }
    }
    
    lazy var titleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(16), title: "提示", fontColor: .x333333)
    }
    
    lazy var backButton = UIButton().then { button in
        button.setImageForAllStates(R.image.global_back()?.si.imageWithTintColor(color: .x333333) ?? UIImage())
        button.addTarget(self, action: #selector(backClick), for: .touchUpInside)
        button.isHidden = true
    }
    
    lazy var leftButton = UIButton().then { button in
        button.qk.setProperty(font: .xRegular(14), title: "取消", fontColor: .x999999)
        button.addTarget(self, action: #selector(leftClick), for: .touchUpInside)
    }
    
    lazy var rightButton = UIButton().then { button in
        button.qk.setProperty(font: .xRegular(14), title: "下一步", fontColor: UIColor.x046626)
        button.setTitleColor(UIColor.x999999, for: .disabled)
        button.setBackgroundImage(UIImage(color: UIColor.xF0F0F0, size: CGSize(width: 10, height: 10)), for: .disabled)
        button.isEnabled = false
        button.addTarget(self, action: #selector(rightClick), for: .touchUpInside)
    }
    
    var leftBlock: Function?
    var rightBlock: Function?
    var backBlock: Function?
    
    /// 右边按钮主题
    var rightButtonType: AlertRightType = .normal {
        didSet {
            if rightButtonType == .normal {
                rightButton.setTitleColor(UIColor.x046626, for: .normal)
                rightButton.setBackgroundImage(nil, for: .normal)
            } else if rightButtonType == .theme {
                rightButton.setTitleColor(UIColor.white, for: .normal)
                rightButton.setBackgroundImage(UIImage(color: UIColor.x046626, size: CGSize(width: 10, height: 10)), for: .normal)
            }
        }
    }
    
    /// 创建弹窗初始化UI参数
    /// - Parameters:
    ///   - title: 标题
    ///   - rightButtonType: 右边按钮样式
    ///   - hasBack: 是否带有返回按钮
    ///   - leftButtonTitle: 左边按钮标题
    ///   - rightBUttonTitle: 右边按钮标题
    func setupUIConfig(title: String, rightButtonType: AlertRightType = .normal, hasBack: Bool = false, rightBUttonTitle: String = "下一步") {
        titleLabel.text = title
        self.rightButtonType = rightButtonType
        rightButton.setTitle(rightBUttonTitle, for: .normal)
        backButton.isHidden = !hasBack
    }
    
    func layoutBaseView() {
        addSubviews([titleLabel, backButton, leftButton, rightButton])
        
        titleLabel.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(16)
            make.centerX.equalToSuperview()
        }
        
        backButton.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.centerY.equalTo(titleLabel)
            make.height.equalTo(35)
        }
        
        /// 水平分割线
        let horLineView = UIView()
        horLineView.backgroundColor = .xF0F0F0
        addSubview(horLineView)
        horLineView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.height.equalTo(0.5)
            make.bottom.equalToSuperview().offset(-45)
        }
        
        /// 垂直分割线
        let vertLineView = UIView()
        vertLineView.backgroundColor = .xF0F0F0
        addSubview(vertLineView)
        vertLineView.snp.makeConstraints { make in
            make.top.equalTo(horLineView)
            make.bottom.equalToSuperview()
            make.width.equalTo(0.5)
            make.centerX.equalToSuperview()
        }
        
        leftButton.snp.makeConstraints { make in
            make.left.bottom.equalToSuperview()
            make.top.equalTo(horLineView)
            make.right.equalTo(vertLineView.snp.left)
        }
        
        rightButton.snp.makeConstraints { make in
            make.right.bottom.equalToSuperview()
            make.top.equalTo(horLineView)
            make.left.equalTo(vertLineView.snp.right)
        }
    }
    
    @objc func backClick() {
        if backBlock != nil {
            backBlock!()
        }
    }
    
    @objc func leftClick() {
        if leftBlock != nil {
            leftBlock!()
        }
    }
    
    @objc func rightClick() {
        if rightBlock != nil {
            rightBlock!()
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .white
        cornerRadius = 12
        layoutBaseView()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
