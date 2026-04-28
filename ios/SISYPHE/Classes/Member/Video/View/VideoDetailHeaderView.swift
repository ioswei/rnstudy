//
//  VideoDetailHeaderView.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/8/22.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import typealias SiSYPHEBase.Function
import UIKit


class VideoDetailHeaderView: UITableViewHeaderFooterView {
    
    var videoId = ""
    
    // 一键购买
    var buyBlock: Function?
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override init(reuseIdentifier: String?) {
        super.init(reuseIdentifier: reuseIdentifier)
        contentView.backgroundColor = .white
        
        contentView.addSubview(topView)
        contentView.addSubview(bottomView)
        topView.addSubview(greenTagView)
        topView.addSubview(titleLabel)
        topView.addSubview(addToCartBtn)
        topView.addSubview(moreBtn)
        bottomView.addSubview(lineView)
        bottomView.addSubview(subTitleLabel)
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        
        topView.snp.makeConstraints { make in
            make.left.right.top.equalToSuperview()
            make.height.equalTo(50)
        }
        
        bottomView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(50)
        }
        
        lineView.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.height.equalTo(0.5)
            make.left.equalToSuperview().offset(16)
            make.right.equalToSuperview().offset(-16)
        }
        
        subTitleLabel.snp.makeConstraints { make in
            make.left.top.equalToSuperview().offset(16)
        }
        
        greenTagView.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalToSuperview().offset(16)
            make.width.equalTo(4)
            make.height.equalTo(16)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalTo(greenTagView.snp.right).offset(6)
        }
        
        addToCartBtn.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.width.equalTo(74)
            make.height.equalTo(24)
            make.right.equalToSuperview().offset(-16)
        }
        
        moreBtn.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.right.equalToSuperview().offset(-16)
        }
        
        moreBtn.si.imagePosition(at: .right, space: 1)
    }
    
    //MARK: 点击事件
    // 查看更多
    @objc func moreEvents() {
        let listVC = CommentListVC()
        listVC.refTuple = (videoId, CommentRefType.video.rawValue)
        QLink.link(listVC)
    }
    
    // 一键加购
    @objc func addToCartEvents() {
        buyBlock?()
    }

    //MARK: 控件
    let topView: UIView = {
        let view = UIView()
        view.backgroundColor = .white
        return view
    }()
    
    let bottomView: UIView = {
        let view = UIView()
        view.backgroundColor = .white
        return view
    }()
    
    let greenTagView: UIView = {
        let view = UIView()
        view.backgroundColor = .x046626
        return view
    }()
    
    let titleLabel: UILabel = {
        let label = UILabel()
        label.font = .xSemibold(16)
        label.textColor = .black
        return label
    }()
 
    // 一键加购 按钮
    lazy var addToCartBtn: UIButton = {
        let btn = UIButton()
        btn.setTitle("一键加购", for: .normal)
        btn.setTitleColor(.white, for: .normal)
        btn.titleLabel?.font = .xRegular(12)
        btn.backgroundColor = .x046626
        btn.layer.cornerRadius = 12
        btn.addTarget(self, action: #selector(addToCartEvents), for: .touchUpInside)
        return btn
    }()
    
    // 查看全部 按钮
    lazy var moreBtn: UIButton = {
        let btn = UIButton()
        btn.setTitle("查看全部", for: .normal)
        btn.setTitleColor(.adapterColor("#D7A462"), for: .normal)
        btn.titleLabel?.font = .xRegular(12)
        btn.setImage(R.image.videoDetail_yellowArrow(), for: .normal)
        btn.addTarget(self, action: #selector(moreEvents), for: .touchUpInside)
        return btn
    }()
    
    // 副标题
    let subTitleLabel: UILabel = {
        let label = UILabel()
        label.font = .xMedium(16)
        label.textColor = .x333333
        label.text = "视频"
        return label
    }()
    
    // 分割线
    let lineView: UIView = {
        let view = UIView()
        view.backgroundColor = .xF0F0F0
        return view
    }()
}
