//
//  DoneAccessoryView.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2023/1/4.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import typealias SiSYPHEBase.Function
import UIKit


class DoneAccessoryView: UIView {
    
    var doneBlock:Function?
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = UIColor.adapterColor("#FFFFFF", 0.9)
        self.layer.borderWidth = 0.5
        self.layer.borderColor = UIColor.adapterColor("#979797", 0.2).cgColor
        self.layer.shadowColor = UIColor.adapterColor("#999999", 0.06).cgColor
        self.layer.shadowOffset = CGSize(width: 0, height: -6)
        
//        addSubview(leftIcon)
//        addSubview(leftLabel)
//        addSubview(leftTF)
        
        addSubview(sureBtn)
        
        setUI()
    }
    
    func setUI() {
//        leftIcon.snp.makeConstraints { make in
//            make.centerY.equalToSuperview()
//            make.left.equalToSuperview().offset(16)
//            make.width.height.equalTo(16)
//        }
        
//        leftLabel.snp.makeConstraints { make in
//            make.centerY.equalToSuperview()
//            make.left.equalTo(leftIcon.snp.right).offset(6)
//        }
        
//        leftTF.snp.makeConstraints { make in
//            make.centerY.equalToSuperview()
//            make.left.equalTo(leftIcon.snp.right).offset(6)
//            make.right.equalToSuperview().offset(-100)
//        }
        
        sureBtn.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.right.equalToSuperview().offset(-16)
            make.height.equalTo(30)
        }
        
        layoutIfNeeded()
        sureBtn.si.imagePosition(at: .right, space: 6)
    }
    
    // 点击事件
    @objc func sureEvents() {
        self.doneBlock?()
    }
    
    private let leftIcon: UIImageView = {
        let imgView = UIImageView()
        imgView.image = R.image.keyboard_editNum()
        return imgView
    }()
    
//    let leftLabel: UILabel = {
//        let label = UILabel()
//        label.font = .xRegular(14)
//        label.text = "请输入页码"
//        label.textColor = .adapterColor("#000000", 0.3)
//        return label
//    }()
//
//    let leftTF: UITextField = {
//        let tf = UITextField()
//        tf.font = .xRegular(14)
//        tf.placeholder = "请输入页码"
//        tf.keyboardType = .numberPad
//        tf.textColor = .x333333
//        return tf
//    }()
    
    lazy var sureBtn: UIButton = {
        let btn = UIButton()
        btn.setTitle("收起键盘", for: .normal)
        btn.titleLabel?.font = .xRegular(12)
        btn.setTitleColor(.x7A7A7A, for: .normal)
        btn.setImage(EFIconFontSisypheTool.arrowDown(color: .x7A7A7A, size: 14), for: .normal)
        btn.addTarget(self, action: #selector(sureEvents), for: .touchUpInside)
        return btn
    }()
}


