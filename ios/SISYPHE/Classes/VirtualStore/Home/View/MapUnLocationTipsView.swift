//
//  MapUnLocationTipsView.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/12/9.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//  未开启定位提示

import UIKit

class MapUnLocationTipsView: UIView {
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        
        addSubview(bgView)
        bgView.addSubview(tipsLabel)
        bgView.addSubview(closeBtn)
        bgView.addSubview(openBtn)
        
        setUI()
    }
    
    func setUI() {
        bgView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.right.equalToSuperview().offset(-16)
            make.top.bottom.equalToSuperview()
        }
        
        tipsLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(12)
            make.centerY.equalToSuperview()
        }
        
        closeBtn.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.right.equalToSuperview().offset(-17)
        }
        
        openBtn.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.right.equalTo(closeBtn.snp.left).offset(-16)
            make.width.equalTo(52)
            make.height.equalTo(24)
        }
    }
    
    //MARK: - 事件
    @objc func openEvents() {
        if let url = URL.init(string: UIApplication.openSettingsURLString) {
            if UIApplication.shared.canOpenURL(url) {
                UIApplication.shared.open(url)
            }
        }
    }
    
    @objc func closeEvents() {
        self.isHidden = true
    }
    
    //MARK: - 控件
    private lazy var bgView: UIView = {
        let view = UIView()
        view.backgroundColor = .adapterColor("#373737", 0.95)
        view.layer.cornerRadius = 4
        view.layer.shadowRadius = 5
        view.layer.shadowOffset = CGSize(width: 0, height: 4)
        view.layer.shadowColor = UIColor.adapterColor("#000000", 0.08).cgColor
        return view
    }()
    
    private let tipsLabel: UILabel = {
        let label = UILabel()
        label.text = "定位服务未开启，无法查看附近的门店"
        label.font = .xRegular(12)
        label.textColor = .white
        return label
    }()
    
    private lazy var openBtn: UIButton = {
        let btn = UIButton()
        btn.backgroundColor = .adapterColor("#D7A462")
        btn.layer.cornerRadius = 12
        btn.titleLabel?.font = .xMedium(12)
        btn.setTitle("去开启", for: .normal)
        btn.setTitleColor(.white, for: .normal)
        btn.layer.masksToBounds = true
        btn.addTarget(self, action: #selector(openEvents), for: .touchUpInside)
        return btn
    }()
    
    private lazy var closeBtn: UIButton = {
        let btn = UIButton()
        btn.setImage(R.image.mirror_closeTips(), for: .normal)
        btn.addTarget(self, action: #selector(closeEvents), for: .touchUpInside)
        return btn
    }()
}
