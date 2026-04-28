//
//  CalendarPlayTextCell.swift
//  SISYPHE
//
//  Created by awl on 2023/12/4.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit


class CalendarContinuousItem: UICollectionViewCell {
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }

    required init?(coder: NSCoder) {
        super.init(coder: coder)
        self.viewLayout()
    }
    
    lazy var containerView: UIView = {
        let view = UIView()
        view.backgroundColor = UIColor.adapterColor("#F5F5F5")
        view.cornerRadius = 8.0
        return view
        
    }()
    
    lazy var surprisedView = UIView().then { view in
        view.cornerRadius = 7
        view.clipsToBounds = true
        let bglayer1 = CAGradientLayer()
        bglayer1.colors = [UIColor(red: 1, green: 0.71, blue: 0.23, alpha: 1.00).cgColor, UIColor(red: 1, green: 0.55, blue: 0.23, alpha: 1.00).cgColor]
        bglayer1.locations = [0, 1]
        bglayer1.frame = CGRectMake(0, 0, 40, 14)
        view.layer.insertSublayer(bglayer1, at: 0)
        bglayer1.startPoint = CGPoint(x: 1.00, y: 0.00)
        bglayer1.endPoint = CGPoint(x: 0.08, y: 0.69)
        bglayer1.zPosition = -1
        
        view.addSubview(self.surprisedLable)
        self.surprisedLable.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
    }
    
    lazy var surprisedLable = UILabel.label(.xSemibold(8), textColor: .white, text: "神秘大礼").then { view in
        view.textAlignment = .center
    }

    func viewLayout() {

        self.contentView.addSubview(containerView)
        containerView.snp.makeConstraints { make in
            make.top.equalTo(7)
            make.centerX.equalToSuperview()
            make.width.equalTo(44)
            make.height.equalTo(56)
        }
        
        self.coverImageView.backgroundColor = .clear
        containerView.addSubview(coverImageView)
        self.coverImageView.snp.makeConstraints { (maker) in
            maker.width.height.equalTo(24)
            maker.centerX.equalToSuperview()
            maker.top.equalTo(8)
        }

        containerView.addSubview(statueLabel)
        self.statueLabel.snp.makeConstraints { (maker) in
            maker.leading.trailing.equalToSuperview()
            maker.top.equalTo(self.coverImageView.snp.bottom).offset(8)
        }
        
        self.contentView.addSubview(surprisedView)
        surprisedView.snp.makeConstraints { make in
            make.width.equalTo(40)
            make.height.equalTo(14)
            make.centerX.equalToSuperview()
            make.top.equalToSuperview()
        }
        
        self.contentView.addSubview(dayLabel)
        dayLabel.snp.makeConstraints { make in
            make.top.equalTo(containerView.snp.bottom).offset(8)
            make.centerX.equalTo(containerView)
        }
    }

    class func cellSize() -> CGSize {
        // 56+8+10
        return CGSize(width: 44, height: 74+7)
    }

    // MARK: Properties
    lazy var coverImageView = UIImageView().then { (imageView) in
        imageView.addSubview(self.addCountLabel)
        self.addCountLabel.snp.makeConstraints { make in
            make.centerX.centerY.equalToSuperview()
        }
    }
    
    lazy var addCountLabel = UILabel.label(.xSemibold(10), textColor: .white, text: "+2").then { label in
        label.isHidden = true
        label.textAlignment = .center
    }

    lazy var statueLabel = UILabel().then { (label) in
        label.font = .xMedium(9)
        label.textColor = .x999999
        label.text = "11.1"
        label.textAlignment = .center
    }
    
    lazy var dayLabel = UILabel().then { (label) in
        label.font = .xRegular(9)
        label.textColor = .x999999
        label.text = "11.1"
        label.textAlignment = .center
    }

    var model = CheckCycleJsonModel() {
        didSet {
            addCountLabel.isHidden = true
            surprisedView.isHidden = true
            dayLabel.text = model.dateToBeIlluminated

            if model.isLitUp == 2 {//已点亮
                if model.isSpecialNodes == 0 {//非神秘大礼
                    coverImageView.image = R.image.darg_continu_light()
                    statueLabel.text = Date.shouldExecuteNewLogic() ? "已签到" : "已点亮"
                    statueLabel.textColor = .x999999
                    
                } else {//神秘大礼
                    if model.isRewardReceived == 2 { //未领取
                        
                        
                        if model.unclaimedImgUrl.count > 0 {
                            coverImageView.si.loadImagePath(path: model.unclaimedImgUrl)
                        } else {
                            coverImageView.image = R.image.darg_continu_light_suprise_unopen()
                        }

                        statueLabel.text = Date.shouldExecuteNewLogic() ? "已签到" : "已点亮"
                        statueLabel.textColor = .x999999

                    } else { //已领取
                        
                        coverImageView.image = R.image.darg_continu_light_suprise_open()
                        
                        statueLabel.text = Date.shouldExecuteNewLogic() ? "已签到" : "已点亮"
                        statueLabel.textColor = .x999999
                    }
                }
            
            } else if model.isLitUp == 1 {//待点亮
                if model.isSpecialNodes == 1 { //有惊喜

                   
                    
                    if model.isRewardReceived == 2 && model.unclaimedImgUrl.count > 0 {
                        coverImageView.si.loadImagePath(path: model.unclaimedImgUrl)
                    } else {
                        coverImageView.image = R.image.darg_continu_light_suprise_unopen()
                    }

                    statueLabel.text = "第\(model.id)天"
                    statueLabel.textColor = UIColor.adapterColor("#6A4B0B")
                } else {
                    coverImageView.image = R.image.darg_continu_pendlight()
                    
                    addCountLabel.isHidden = false
                    addCountLabel.text = "+\(model.integral)"
                    
                    statueLabel.text = "第\(model.id)天"
                    statueLabel.textColor = UIColor.adapterColor("#6A4B0B")
                }
                
            } else if model.isLitUp == 3 {//未点亮
                if model.isSpecialNodes == 1{ //有惊喜
                    
                    if model.notIlluminatedImgUrl.count > 0 {
                        coverImageView.si.loadImagePath(path: model.notIlluminatedImgUrl)
                    } else {
                        coverImageView.image = R.image.darg_continu_nolight_suprise()
                    }

                    statueLabel.text = Date.shouldExecuteNewLogic() ? "未签到" : "未点亮"
                    statueLabel.textColor = .x999999
                } else {
                    coverImageView.image = R.image.darg_continu_nolight()
                    
                    statueLabel.text = Date.shouldExecuteNewLogic() ? "未签到" : "未点亮"
                    statueLabel.textColor = .x999999
                }
            }
            // 神秘大礼标识处理
            if model.isSpecialNodes == 1 && model.isRewardReceived == 2 && model.specialNodesText.count > 0 {
                self.surprisedView.isHidden = false
                if model.isLitUp == 2 {
                    surprisedLable.text = "立即领取"
                } else {
                    surprisedLable.text = model.specialNodesText
                }

            } else {
                self.surprisedView.isHidden = true
            }
            
            // 已领取图片网络 取图逻辑
            if model.receivedImgUrl.count > 0 && model.isRewardReceived == 1 {
                coverImageView.si.loadImagePath(path: model.receivedImgUrl)
            }
            
            if model.isLitUp == 2 || model.isLitUp == 3 {//已点亮背景样式 灰色背景
                containerView.backgroundColor = UIColor.adapterColor("#F5F5F5")
            } else {
                containerView.backgroundColor = UIColor.adapterColor("#FFF6DE")
            }
            
        }
    }
}
