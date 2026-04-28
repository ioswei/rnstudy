//
//  MapHeaderView.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/12/19.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import typealias SiSYPHEBase.Function
import UIKit

class MapHeaderView: UIView {
    
    var changeBlock: Function?
    
    static var height: CGFloat = 50
    static var bottomMargin: CGFloat = 10
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        
        addSubview(titleLabel)
        addSubview(changeBtn)
        addSubview(titleDescLabel)
        setUI()
    }
    
    func setUI() {
        titleLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.top.equalTo(16)
        }
        changeBtn.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-16)
            make.centerY.equalTo(titleLabel)
        }
        
        titleDescLabel.snp.makeConstraints { make in
            make.left.equalTo(titleLabel.snp.right).offset(7)
            make.top.equalToSuperview().offset(18)
            make.height.equalTo(24)
        }
    }
    
    lazy var titleLabel = UILabel().then { (label) in
        label.text = "附近门店"
        label.textColor = .black
        label.textAlignment = .left
        label.font = .xSemibold(16)
    }
    
    lazy var titleDescLabel = UILabel().then { (label) in
        label.text = "当前城市门店有新活动啦！"
        label.textColor = UIColor.adapterColor("#E91331")
        label.textAlignment = .left
        label.font = .xRegular(10)
        label.alpha = 0
    }
    
    lazy var changeBtn: UIButton = {
        let btn = UIButton()
        btn.setTitle("换一换", for: .normal)
        btn.setTitleColor(.x333333, for: .normal)
        btn.titleLabel?.font = .xRegular(12)
        btn.addTarget(self, action: #selector(changeEvents), for: .touchUpInside)
        btn.isHidden = true
        return btn
    }()
    
    @objc func changeEvents() {
        self.changeBlock?()
    }
    
    //5s隐藏活动描述
    public func delayHiddenTitleDesc( _ hidden: Bool = true, _ delay: Bool = true) {
        if delay {
            DispatchQueue.main.asyncAfter(deadline: .now() + 5) {
                self.titleDescLabel.isHidden = hidden
            }
        } else {
            self.titleDescLabel.isHidden = hidden
        }
    }
    
}

///列表节头
class MapSectionHeaderView: UITableViewHeaderFooterView {
    
    lazy var mainView = {
        let view = MapHeaderView()
        view.changeBtn.isHidden = true
        view.backgroundColor = .clear
        view.titleLabel.alpha = 1
        return view
    }()
    
    override init(reuseIdentifier: String?) {
        super.init(reuseIdentifier: reuseIdentifier)
        self.contentView.backgroundColor = .white
        viewLayout()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    private func viewLayout() {
        contentView.addSubview(mainView)
        mainView.snp.makeConstraints { make in
            make.left.top.right.equalToSuperview()
            make.bottom.equalTo(MapHeaderView.bottomMargin)
        }
    }
    
}
