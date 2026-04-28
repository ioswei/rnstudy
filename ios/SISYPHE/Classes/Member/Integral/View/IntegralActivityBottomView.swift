//
//  IntegralActivityBottomView.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/7/15.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//  积分抽奖活动主页 - 底部分享view


import typealias SiSYPHEBase.Function
import UIKit

class IntegralActivityBottomView: UIView {
    
    var shareBlock: Function?
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        
        // 设置背景图片
        backgroundColor = .clear
        addSubview(bgImgView)
        
        addSubview(shareImgView)
        addSubview(topLabel)
        addSubview(bottomLabel)
        addSubview(shareBtn)
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        
        bgImgView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        shareImgView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(20)
            make.top.equalToSuperview().offset(-5)
        }
        
        topLabel.snp.makeConstraints { make in
            make.left.equalTo(shareImgView.snp.right).offset(8)
            make.top.equalToSuperview().offset(15 + 20)
        }
        
        bottomLabel.snp.makeConstraints { make in
            make.left.equalTo(shareImgView.snp.right).offset(8)
            make.top.equalTo(topLabel.snp.bottom).offset(3)
        }
        
        shareBtn.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(20 + 20)
            make.right.equalToSuperview().offset(-25)
            make.width.equalTo(84)
            make.height.equalTo(34)
        }
    }
    
    // MARK: 控件
    private let bgImgView: UIImageView = {
        let imgView = UIImageView()
        imgView.image = R.image.bottomShareBg()
        return imgView
    }()
    
    private let shareImgView: UIImageView = {
        let imgView = UIImageView()
        imgView.image = R.image.bottomShareImg()
        return imgView
    }()
    
    private let topLabel: UILabel = {
        let label = UILabel()
        label.text = "分享给好友"
        label.font = .xRegular(14)
        label.textColor = .black
        return label
    }()
    
    private let bottomLabel: UILabel = {
        let label = UILabel()
        label.text = "一起来获得西西福利"
        label.font = .xRegular(14)
        label.textColor = .black
        return label
    }()
    
    private lazy var shareBtn: UIButton = {
        let btn = UIButton()
        btn.setTitle(" 分享", for: .normal)
        btn.titleLabel?.font = .xRegular(14)
        btn.setTitleColor(.white, for: .normal)
        btn.setImage(R.image.white_share(), for: .normal)
        btn.backgroundColor = .x046626
        btn.layer.cornerRadius = 4
        btn.layer.masksToBounds = true
        btn.addTarget(self, action: #selector(shareActionButton), for: .touchUpInside)
        return btn
    }()
    
    // MARK: 点击事件
    @objc func shareActionButton() {
        self.shareBlock?()
    }
}
