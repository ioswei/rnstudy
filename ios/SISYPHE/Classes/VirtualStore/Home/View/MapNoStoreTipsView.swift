//
//  MapNoStoreTipsView.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/12/20.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//  无门店提示

import UIKit

class MapNoStoreTipsView: UIView {
    
    static let UserDefaultsKey = "hasShowNoStoreTipsView"
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        
        addSubview(bgView)
        bgView.addSubview(tipsLabel)
        bgView.addSubview(closeBtn)
        bgView.addSubview(knowBtn)
        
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
        
        knowBtn.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.right.equalTo(closeBtn.snp.left).offset(-16)
        }
    }
    
    //MARK: - 事件
    @objc func closeEvents() {
        // 这个view只出现一次，点击 知道了 或者 x，就不再出现了
        UserDefaults.standard.set(true, forKey: MapNoStoreTipsView.UserDefaultsKey)
        self.removeFromSuperview()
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
        label.text = "附近尚无西西弗门店，看看以下推荐门店"
        label.font = .xRegular(12)
        label.textColor = .white
        return label
    }()
    
    private lazy var knowBtn: UIButton = {
        let btn = UIButton()
        btn.setTitle("知道了", for: .normal)
        btn.titleLabel?.font = .xMedium(12)
        btn.setTitleColor(.adapterColor("#D7A462"), for: .normal)
        btn.addTarget(self, action: #selector(closeEvents), for: .touchUpInside)
        return btn
    }()
    
    private lazy var closeBtn: UIButton = {
        let btn = UIButton()
        btn.setImage(R.image.mirror_closeTips(), for: .normal)
        btn.addTarget(self, action: #selector(closeEvents), for: .touchUpInside)
        return btn
    }()
}
