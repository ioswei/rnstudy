//
//  IntegralActivityRecommendForYouCell.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/7/22.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//  为你推荐banner

import let SiSYPHEBase.QWidthScreen
import UIKit
import SwiftUI


class IntegralActivityRecommendForYouCell: UITableViewCell {
    
    var bannerModel: [BannerList]?
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.backgroundColor = .clear

        contentView.addSubview(lineView)
        contentView.addSubview(bgImgview)
        bgImgview.addSubview(titleImgview)
        bgImgview.addSubview(middleLineView)
        bgImgview.addSubview(firstBgView)
        bgImgview.addSubview(secondBgView)
        firstBgView.addSubview(firstBannerImgView)
        secondBgView.addSubview(secondBannerImgView)
        
        setUI()
    }

    private func setUI() {
        lineView.snp.makeConstraints { make in
            make.height.equalTo(0.3)
            make.top.equalToSuperview()
            make.left.equalToSuperview().offset(16)
            make.right.equalToSuperview().offset(-16)
        }
        
        bgImgview.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(30)
            make.right.equalToSuperview().offset(-16)
            make.top.equalToSuperview().offset(30)
            make.centerY.equalToSuperview()
        }
        
        titleImgview.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(-20)
            make.centerY.equalToSuperview().offset(8)
        }
        
        middleLineView.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.height.equalTo(0.5)
            make.left.right.equalToSuperview()
        }
        
        firstBgView.snp.makeConstraints { make in
            make.bottom.equalTo(middleLineView.snp.top).offset(-7)
            make.left.equalToSuperview().offset(30)
            make.right.equalTo(bgImgview.snp.right).offset(-15)
            make.height.equalTo((QWidthScreen - 91) * 105 / 296)
        }
        
        secondBgView.snp.makeConstraints { make in
            make.top.equalTo(middleLineView.snp.bottom).offset(7)
            make.left.equalToSuperview().offset(30)
            make.right.equalTo(bgImgview.snp.right).offset(-15)
            make.height.equalTo((QWidthScreen - 91) * 105 / 296)
        }
        
        firstBannerImgView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        secondBannerImgView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        firstBgView.si.addShadowRoundCorner(ofColor: UIColor(red: 0.79, green: 0.80, blue: 0.71, alpha: 1.00), radius: 5, corner: 5, offset: CGSize(width: 1, height: 4), opacity: 1)
        secondBgView.si.addShadowRoundCorner(ofColor: UIColor(red: 0.79, green: 0.80, blue: 0.71, alpha: 1.00), radius: 5, corner: 5, offset: CGSize(width: 1, height: 4), opacity: 1)
    }
    
    // MARK: 加载数据
    func config(_ model: IntegralActivityMainModel) {
        bannerModel = model.bannerList
        
        if let list = model.bannerList {
            if list.count == 1 {
                bgImgview.image = R.image.recommendOneBg()
                secondBgView.isHidden = true
                secondBannerImgView.isHidden = true
                bgImgview.snp.remakeConstraints { make in
                    make.left.equalToSuperview().offset(30)
                    make.right.equalToSuperview().offset(-16)
                    make.top.equalToSuperview().offset(16)
                    make.centerY.equalToSuperview()
                }
                firstBgView.snp.remakeConstraints { make in
                    make.centerY.equalToSuperview()
                    make.left.equalToSuperview().offset(30)
                    make.right.equalTo(bgImgview.snp.right).offset(-15)
                    make.height.equalTo((QWidthScreen - 91) * 105 / 296)
                }
                // 设置背景图片
                let url = list.first?.imgUrl
                firstBannerImgView.si.loadImagePath(path: url, placeholder: R.image.mall_banner_placeholder(), true)
            } else {
                let url = list.first?.imgUrl
                firstBannerImgView.si.loadImagePath(path: url, placeholder: R.image.mall_banner_placeholder(), true)
                let url2 = list.last?.imgUrl
                secondBannerImgView.si.loadImagePath(path: url2, placeholder: R.image.mall_banner_placeholder(), true)
            }
        }
    }
    
    // MARK: 点击事件
    @objc func clickFirstBanner() {
        if let model = bannerModel?.first{
            model.linkType.linkJump(name: model.name, skipValue: model.targetVal, subSkipType: model.targetSubVal.int ?? 0, pageName: "积分抽奖")
        }
    }
    
    @objc func clickSecondBanner() {
        if let model = bannerModel?.last{
            model.linkType.linkJump(name: model.name, skipValue: model.targetVal, subSkipType: model.targetSubVal.int ?? 0, pageName: "积分抽奖")
        }
    }
    
    // MARK: 控件
    private let lineView: UIView = {
        let view = UIView()
        view.backgroundColor = .adapterColor("#046626", 0.3)
        return view
    }()
    
    lazy var firstBgView: UIView = {
        let view = UIView()
        view.isUserInteractionEnabled = true
        return view
    }()
    
    lazy var secondBgView: UIView = {
        let view = UIView()
        view.isUserInteractionEnabled = true
        return view
    }()
    
    lazy var firstBannerImgView: UIImageView = {
        let imgView = UIImageView()
        imgView.layer.cornerRadius = 6.5
        imgView.layer.masksToBounds = true
        imgView.isUserInteractionEnabled = true
        imgView.addGestureRecognizer(UITapGestureRecognizer.init(target: self, action: #selector(clickFirstBanner)))
        return imgView
    }()
    
    lazy var secondBannerImgView: UIImageView = {
        let imgView = UIImageView()
        imgView.layer.cornerRadius = 6.5
        imgView.layer.masksToBounds = true
        imgView.isUserInteractionEnabled = true
        imgView.addGestureRecognizer(UITapGestureRecognizer.init(target: self, action: #selector(clickSecondBanner)))
        return imgView
    }()
    
    private let titleImgview: UIImageView = {
        let imgView = UIImageView(image: R.image.recommendForYou())
        return imgView
    }()
    
    private let bgImgview: UIImageView = {
        let imgView = UIImageView(image: R.image.recommendTwoBg())
        imgView.isUserInteractionEnabled = true
        return imgView
    }()
    
    // 仅为了方便布局使用
    private let middleLineView: UIView = {
        let view = UIView()
        view.backgroundColor = .clear
        return view
    }()
}
