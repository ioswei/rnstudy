//
//  CalendarTotalLightItem.swift
//  SISYPHE
//
//  Created by awl on 2023/12/4.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//  累积点亮item

import typealias SiSYPHEBase.Function
import UIKit


class CalendarTotalItem: UICollectionViewCell {
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }

    required init?(coder: NSCoder) {
        super.init(coder: coder)
        self.viewLayout()
    }


    func viewLayout() {
        self.contentView.addSubview(self.coverImageView)
        self.coverImageView.snp.makeConstraints { (maker) in
            maker.width.height.equalTo(36)
            maker.left.equalTo(2)
            maker.top.equalToSuperview()
        }

        contentView.addSubview(statueLabel)
        self.statueLabel.snp.makeConstraints { (maker) in
            maker.centerX.equalTo(coverImageView)
            maker.top.equalTo(self.coverImageView.snp.bottom).offset(5)
        }
        
        contentView.addSubview(receivedLabel)
        contentView.addSubview(goReceivedBtn)
        receivedLabel.snp.makeConstraints { make in
            make.top.equalTo(statueLabel.snp.bottom).offset(8)
            make.centerX.equalTo(coverImageView)
            make.width.equalTo(42)
            make.height.equalTo(18)
        }
        goReceivedBtn.snp.makeConstraints { make in
            make.top.centerX.height.equalTo(receivedLabel)
            make.width.equalTo(52)
        }
        
        contentView.addSubview(lineView)
        lineView.snp.makeConstraints { make in
            make.left.equalTo(coverImageView.snp.right).offset(2)
            make.width.equalTo(32)
            make.height.equalTo(2)
            make.centerY.equalTo(coverImageView)
        }
        
    }

    class func cellSize() -> CGSize {
        // 36+6+12+8+18
        // 2+36+2+32
        return CGSize(width: 72, height: 84)
    }
    
    class func firstCellSize() -> CGSize {
        return CGSize(width: 80, height: 84)
    }
    
    class func lastCellSize() -> CGSize {
        
        // 最后一个
        // 2+36+2+10
        return CGSize(width: 50, height: 84)
    }

    // MARK: Properties
    lazy var coverImageView = UIImageView()
    
    lazy var lineView = UIView()

    lazy var statueLabel = UILabel().then { (label) in
        label.font = .xMedium(10)
        label.textColor = .x7A7A7A
        label.text = !Date.shouldExecuteNewLogic() ? "1龙字" : "1天"
        label.textAlignment = .center
    }
    
    
    lazy var receivedLabel = UILabel.label(.xRegular(10), textColor: .x7A7A7A, text: "已领取").then { label in
        label.textAlignment = .center
        label.backgroundColor = UIColor.adapterColor("#F0F0F0")
        label.cornerRadius = 9.0
    }
    lazy var goReceivedBtn = UIButton().then { btn in
        btn.setBackgroundImage(R.image.darg_total_go_bg(), for: .normal)
        btn.setTitle("立即领取", for: .normal)
        btn.setTitleColor(UIColor.white, for: .normal)
        btn.titleLabel?.font = .xSemibold(10)
        btn.titleLabel?.textAlignment = .center
        btn.cornerRadius = 9.0
        btn.addTarget(self, action: #selector(goClick), for: .touchUpInside)
        btn.si.setEnlargeEdge(top: 10, bottom: 10, left: 5, right: 5)
    }
    
    
    @objc func goClick() {
        
        self.clickBlock?()
    }
    
    var clickBlock: Function?

    var model = CalendarTotalNoteModel() {
        didSet {
            
            statueLabel.text = Date.shouldExecuteNewLogic() ? "\(model.accumulatedLightingTimes)天" : "\(model.accumulatedLightingTimes)龙字"
            self.coverImageView.snp.remakeConstraints { (maker) in
                maker.width.height.equalTo(36)
                maker.left.equalTo(2)
                maker.top.equalToSuperview()
            }
            if model.isLast {
                lineView.isHidden = true
            } else {
                lineView.isHidden = false
    
            }
            
            if model.isFirst && model.isReceive == 1 {
                self.coverImageView.snp.remakeConstraints { (maker) in
                    maker.width.height.equalTo(36)
                    maker.left.equalTo(8)
                    maker.top.equalToSuperview()
                }
            }
            
            lineView.backgroundColor = UIColor.adapterColor("#E6E6E6")
            
            
            //0：无法领取，未达到龙字次数 1：待领取，已达到龙字次数 2：已领取
            if model.isReceive == 0 { //无法领取，未达到龙字次数
                
                if model.unclaimedImgUrl.count > 0 {
                    coverImageView.si.loadImagePath(path: model.unclaimedImgUrl)
                } else {
                    coverImageView.image = R.image.darg_total_unopen()
                }
                receivedLabel.isHidden = true
                goReceivedBtn.isHidden = true
                statueLabel.textColor = UIColor.adapterColor("#6A4B0B")
            } else if model.isReceive == 1 { //待领取，已达到龙字次数
                if model.unclaimedImgUrl.count > 0 {
                    coverImageView.si.loadImagePath(path: model.unclaimedImgUrl)
                } else {
                    coverImageView.image = R.image.darg_total_unopen()
                }
                receivedLabel.isHidden = true
                goReceivedBtn.isHidden = false
                statueLabel.textColor = UIColor.adapterColor("#6A4B0B")
                lineView.backgroundColor = UIColor.adapterColor("#FF573F")
            } else if model.isReceive == 2 { // 已领取
                if model.receivedImgUrl.count > 0 {
                    coverImageView.si.loadImagePath(path: model.receivedImgUrl)
                } else {
                    coverImageView.image = R.image.darg_total_open()
                }
                receivedLabel.isHidden = false
                goReceivedBtn.isHidden = true
                statueLabel.textColor = UIColor.x7A7A7A
                
                lineView.backgroundColor = UIColor.adapterColor("#FF573F")
            }
            
            if model.prevNoReceive {
                lineView.backgroundColor = UIColor.adapterColor("#E6E6E6")
            }
  
        }
    }
}
