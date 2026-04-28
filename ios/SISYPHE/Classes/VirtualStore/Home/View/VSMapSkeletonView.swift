//
//  VSMapSkeletonView.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/12/28.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//  新版-镜像店-骨架屏


import let SiSYPHEBase.QWidthScreen
import UIKit

class VSMapSkeletonView: UIView {
    
    let innerBgHeight = (QWidthScreen - 32) * 93 / 343
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        
        backgroundColor = .xFAFAFA
        layer.cornerRadius = 12
        
        addSubviews([titleView,firstBgView,secondBgView])
        firstBgView.addSubviews([first_leftFirstView,first_leftSecondView,first_leftThirdView,
                                 first_lineView,
                                 first_rightFirstView,first_rightSecondView,first_rightThirdView])
        secondBgView.addSubviews([second_leftFirstView,second_leftSecondView,second_leftThirdView,
                                  second_lineView,
                                  second_rightFirstView,second_rightSecondView])
        setUI()
    }
    
    func setUI() {
        titleView.snp.makeConstraints { make in
            make.left.top.equalToSuperview().offset(16)
            make.width.equalTo(64)
            make.height.equalTo(22)
        }
        
        firstBgView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.right.equalToSuperview().offset(-16)
            make.top.equalTo(titleView.snp.bottom).offset(12)
            make.height.equalTo(innerBgHeight)
        }
        
        secondBgView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.right.equalToSuperview().offset(-16)
            make.top.equalTo(firstBgView.snp.bottom).offset(12)
            make.height.equalTo(innerBgHeight)
        }
        
        // 第一个
        first_leftFirstView.snp.makeConstraints { make in
            make.left.top.equalToSuperview().offset(12)
            make.width.equalTo(196)
            make.height.equalTo(22)
        }
        
        first_leftSecondView.snp.makeConstraints { make in
            make.top.equalTo(first_leftFirstView.snp.bottom).offset(6)
            make.left.equalToSuperview().offset(12)
            make.width.equalTo(234)
            make.height.equalTo(22)
        }
        
        first_leftThirdView.snp.makeConstraints { make in
            make.top.equalTo(first_leftSecondView.snp.bottom).offset(6)
            make.left.equalToSuperview().offset(12)
            make.width.equalTo(146)
            make.height.equalTo(14)
        }
        
        first_lineView.snp.makeConstraints { make in
            make.width.equalTo(0.5)
            make.top.equalTo(first_leftFirstView.snp.top).offset(4)
            make.bottom.equalTo(first_leftThirdView.snp.bottom)
            make.right.equalToSuperview().offset(-78)
        }
        
        first_rightFirstView.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(12)
            make.right.equalToSuperview().offset(-16)
            make.width.equalTo(48)
            make.height.equalTo(20)
        }
        
        first_rightSecondView.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-16)
            make.width.equalTo(48)
            make.height.equalTo(20)
            make.top.equalTo(first_rightFirstView.snp.bottom).offset(4)
        }
        
        first_rightThirdView.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-16)
            make.width.equalTo(48)
            make.height.equalTo(20)
            make.top.equalTo(first_rightSecondView.snp.bottom).offset(4)
        }
        
        // 第二个
        second_leftFirstView.snp.makeConstraints { make in
            make.left.top.equalToSuperview().offset(12)
            make.width.equalTo(93)
            make.height.equalTo(22)
        }
        
        second_leftSecondView.snp.makeConstraints { make in
            make.top.equalTo(second_leftFirstView.snp.bottom).offset(6)
            make.left.equalToSuperview().offset(12)
            make.width.equalTo(234)
            make.height.equalTo(22)
        }
        
        second_leftThirdView.snp.makeConstraints { make in
            make.top.equalTo(second_leftSecondView.snp.bottom).offset(6)
            make.left.equalToSuperview().offset(12)
            make.width.equalTo(47)
            make.height.equalTo(14)
        }
        
        second_lineView.snp.makeConstraints { make in
            make.width.equalTo(0.5)
            make.top.equalTo(second_leftFirstView.snp.top).offset(4)
            make.bottom.equalTo(second_leftThirdView.snp.bottom)
            make.right.equalToSuperview().offset(-78)
        }
        
        second_rightFirstView.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(24)
            make.right.equalToSuperview().offset(-16)
            make.width.equalTo(48)
            make.height.equalTo(20)
        }
        
        second_rightSecondView.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-16)
            make.width.equalTo(48)
            make.height.equalTo(20)
            make.top.equalTo(second_rightFirstView.snp.bottom).offset(4)
        }
    }
    
    //MARK: - 控件
    private let titleView: UIView = {
        let view = UIView()
        view.backgroundColor = .adapterColor("#E9E9E9")
        return view
    }()
    
    private let firstBgView: UIView = {
        let view = UIView()
        view.backgroundColor = .adapterColor("#F2F2F2")
        view.layer.cornerRadius = 8
        return view
    }()
    
    private let secondBgView: UIView = {
        let view = UIView()
        view.backgroundColor = .adapterColor("#F2F2F2")
        view.layer.cornerRadius = 8
        return view
    }()
    
    // 第一个容器的子view
    private let first_leftFirstView: UIView = {
        let view = UIView()
        view.backgroundColor = .adapterColor("#E9E9E9")
        return view
    }()
    
    private let first_leftSecondView: UIView = {
        let view = UIView()
        view.backgroundColor = .adapterColor("#E9E9E9")
        return view
    }()
    
    private let first_leftThirdView: UIView = {
        let view = UIView()
        view.backgroundColor = .adapterColor("#E9E9E9")
        return view
    }()
    
    private let first_lineView: UIView = {
        let view = UIView()
        view.backgroundColor = .adapterColor("#E4E0E0")
        return view
    }()
    
    private let first_rightFirstView: UIView = {
        let view = UIView()
        view.backgroundColor = .adapterColor("#E9E9E9")
        return view
    }()
    
    private let first_rightSecondView: UIView = {
        let view = UIView()
        view.backgroundColor = .adapterColor("#E9E9E9")
        return view
    }()
    
    private let first_rightThirdView: UIView = {
        let view = UIView()
        view.backgroundColor = .adapterColor("#E9E9E9")
        return view
    }()
    
    // 第二个容器的子view
    private let second_leftFirstView: UIView = {
        let view = UIView()
        view.backgroundColor = .adapterColor("#E9E9E9")
        return view
    }()
    
    private let second_leftSecondView: UIView = {
        let view = UIView()
        view.backgroundColor = .adapterColor("#E9E9E9")
        return view
    }()
    
    private let second_leftThirdView: UIView = {
        let view = UIView()
        view.backgroundColor = .adapterColor("#E9E9E9")
        return view
    }()
    
    private let second_lineView: UIView = {
        let view = UIView()
        view.backgroundColor = .adapterColor("#E4E0E0")
        return view
    }()
    
    private let second_rightFirstView: UIView = {
        let view = UIView()
        view.backgroundColor = .adapterColor("#E9E9E9")
        return view
    }()
    
    private let second_rightSecondView: UIView = {
        let view = UIView()
        view.backgroundColor = .adapterColor("#E9E9E9")
        return view
    }()
    
}


class VSMapLocalADSkeletonView: UIView {
    
    private let titleView: UIView = {
        let view = UIView()
        view.backgroundColor = .adapterColor("#D8D8D8")
        return view
    }()
    
    private let timeView: UIView = {
        let view = UIView()
        view.backgroundColor = .adapterColor("#D8D8D8")
        return view
    }()
    
    private let section_firstView: UIView = {
        let view = UIView()
        view.backgroundColor = .adapterColor("#D8D8D8")
        return view
    }()
    
    private let first_firstView: UIView = {
        let view = UIView()
        view.backgroundColor = .adapterColor("#D8D8D8")
        return view
    }()
    
    private let second_firstView: UIView = {
        let view = UIView()
        view.backgroundColor = .adapterColor("#D8D8D8")
        return view
    }()
    
    private let three_firstView: UIView = {
        let view = UIView()
        view.backgroundColor = .adapterColor("#D8D8D8")
        return view
    }()
    
    private let four_firstView: UIView = {
        let view = UIView()
        view.backgroundColor = .adapterColor("#D8D8D8")
        return view
    }()
    
    private let five_firstView: UIView = {
        let view = UIView()
        view.backgroundColor = .adapterColor("#D8D8D8")
        return view
    }()
    
    private let section_secondView: UIView = {
        let view = UIView()
        view.backgroundColor = .adapterColor("#D8D8D8")
        return view
    }()
    
    private let first_secondView: UIView = {
        let view = UIView()
        view.backgroundColor = .adapterColor("#D8D8D8")
        return view
    }()
    
    private let second_secondView: UIView = {
        let view = UIView()
        view.backgroundColor = .adapterColor("#D8D8D8")
        return view
    }()
    
    private let three_secondView: UIView = {
        let view = UIView()
        view.backgroundColor = .adapterColor("#D8D8D8")
        return view
    }()
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .white
        setUI()
    }
    
    func setUI() {
        addSubviews([titleView, timeView, section_firstView, first_firstView, second_firstView, three_firstView, four_firstView, five_firstView, section_secondView, first_secondView, second_secondView, three_secondView])
        titleView.snp.makeConstraints { make in
            make.left.top.equalToSuperview().offset(16)
            make.size.equalTo(CGSize(width: 120.fit, height: 24.fit))
        }
        
        timeView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.top.equalTo(titleView.snp.bottom).offset(12.fit)
            make.size.equalTo(CGSize(width: 164.fit, height: 12.fit))
        }
        
        section_firstView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.top.equalTo(timeView.snp.bottom).offset(35.fit)
            make.size.equalTo(CGSize(width: 69.fit, height: 18.fit))
        }
        
        first_firstView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.right.equalToSuperview().inset(16)
            make.top.equalTo(section_firstView.snp.bottom).offset(16.fit)
            make.height.equalTo(12.fit)
        }
        
        second_firstView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.right.equalToSuperview().inset(16)
            make.top.equalTo(first_firstView.snp.bottom).offset(8.fit)
            make.height.equalTo(12.fit)
        }
        
        three_firstView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.right.equalToSuperview().inset(16)
            make.top.equalTo(second_firstView.snp.bottom).offset(8.fit)
            make.height.equalTo(12.fit)
        }
        
        four_firstView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.right.equalToSuperview().inset(16)
            make.top.equalTo(three_firstView.snp.bottom).offset(8.fit)
            make.height.equalTo(12.fit)
        }
        
        five_firstView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.top.equalTo(four_firstView.snp.bottom).offset(8.fit)
            make.size.equalTo(CGSize(width: 282.fit, height: 12.fit))
        }
        
        section_secondView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.top.equalTo(five_firstView.snp.bottom).offset(24.fit)
            make.size.equalTo(CGSize(width: 69.fit, height: 18.fit))
        }
        
        first_secondView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.right.equalToSuperview().inset(16)
            make.top.equalTo(section_secondView.snp.bottom).offset(16.fit)
            make.height.equalTo(72.fit)
        }
        
        second_secondView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.right.equalToSuperview().inset(16)
            make.top.equalTo(first_secondView.snp.bottom).offset(16.fit)
            make.height.equalTo(72.fit)
        }
        
        three_secondView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.right.equalToSuperview().inset(16)
            make.top.equalTo(second_secondView.snp.bottom).offset(16.fit)
            make.height.equalTo(72.fit)
        }
    }
    
}
