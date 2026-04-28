//
//  IntegralActivityTopTimeCell.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/7/19.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//  积分抽奖活动主页 - 顶部 抽奖活动时间cell

import UIKit


class IntegralActivityTopTimeCell: UITableViewCell {
    
    var mainModel = IntegralActivityMainModel()
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.backgroundColor = .clear

        contentView.addSubview(bgImgView)
        bgImgView.addSubview(timeLabel)
        bgImgView.addSubview(leftImgView)
        bgImgView.addSubview(rightImgView)
        bgImgView.addSubview(ruleBtn)
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        
        bgImgView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.left.equalToSuperview().offset(16)
            make.top.equalToSuperview().offset(10)
            make.height.equalTo(40)
        }
        
        timeLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalToSuperview().offset(12)
        }
        
        leftImgView.snp.makeConstraints { make in
            make.centerY.equalTo(timeLabel)
            make.right.equalTo(timeLabel.snp.left).offset(-8)
        }
        
        rightImgView.snp.makeConstraints { make in
            make.centerY.equalTo(timeLabel)
            make.left.equalTo(timeLabel.snp.right).offset(8)
        }
        
        ruleBtn.snp.makeConstraints { make in
            make.top.equalTo(timeLabel.snp.bottom)
            make.right.equalTo(bgImgView.snp.right).offset(-12)
            make.width.equalTo(60)
            make.height.equalTo(20)
        }
        
        ruleBtn.si.imagePosition(at: .right, space: 5.fit)
    }
    
    // MARK: 数据填充
    func config(_ model: IntegralActivityMainModel) {
        mainModel = model
        
        let leftText = "活动时间  "
        var timeText = ""
        if let startTime = model.base?.startTime, let endTime = model.base?.endTime {
            let startStr = startTime.replacingOccurrences(of: "-", with: ".").dropLast(3)
            let endStr = endTime.replacingOccurrences(of: "-", with: ".").dropLast(3)
            timeText = startStr + " - " + endStr
        }
        let attributedName = NSMutableAttributedString(string: "\(leftText)\(timeText)")
        let attributes: [NSAttributedString.Key: Any] = [.foregroundColor: UIColor(hexString: "#046636")!,
                                                         .font: UIFont(name: "Barlow-SemiBoldItalic", size: 12.fit)!]
        attributedName.addAttributes(attributes, range: NSRange(location: leftText.count,
                                                                length: timeText.count))
        timeLabel.attributedText = attributedName
    }
    
    // MARK: 点击事件 -- 展示 活动规则
    @objc func ruleEvents() {
        let alertView = IntegralWebPopView()
        alertView.urlStr = mainModel.base?.ruleContent ?? ""
        alertView.isFromRule = true
        self.si.getCurrentVC()?.view.addSubview(alertView)
        alertView.snp.makeConstraints { (make) in
            make.edges.equalToSuperview()
        }
        alertView.show()
    }
    
    // MARK: 控件
    private let bgImgView: UIImageView = {
        let imgView = UIImageView(image: R.image.activityTimeBg())
        imgView.isUserInteractionEnabled = true
        return imgView
    }()
    
    lazy var timeLabel = UILabel.label(.xMedium(12.fit), textColor: .x333333, text: "")
    
    private let leftImgView: UIImageView = {
        let imgView = UIImageView(image: R.image.leftGreenLine())
        return imgView
    }()
    
    private let rightImgView: UIImageView = {
        let imgView = UIImageView(image: R.image.rightGreenLine())
        return imgView
    }()
    
    private lazy var ruleBtn: UIButton = {
        let btn = UIButton()
        btn.setTitle("活动规则", for: .normal)
        btn.setImage(R.image.ruleArrow(), for: .normal)
        btn.setTitleColor(.x7A7A7A, for: .normal)
        btn.titleLabel?.font = .xRegular(11.fit)
        btn.addTarget(self, action: #selector(ruleEvents), for: .touchUpInside)
        return btn
    }()
}
