//
//  IntegralActivityPrizeDetailCell.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/7/19.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//  积分抽奖奖池 - 奖品（6个或6个以上）

import UIKit


class IntegralActivityPrizeDetailCell: UICollectionViewCell {
    
    override init(frame: CGRect) {
        super.init(frame: frame)
       
        contentView.addSubview(bgView)
        bgView.addSubview(bgImgView)
        bgView.addSubview(bgPrizeImgView)
        bgView.addSubview(prizeImgView)
        bgView.addSubview(botView)
        botView.addSubview(countLabel)
        botView.addSubview(countImgView)
        contentView.addSubview(nameLabel)
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    // MARK: 数据填充
    func config(_ data: PrizeList) {
        nameLabel.text = data.name
        let countStr = "共" + String(data.prizeTotalLimitAmount) + "份"
        countLabel.text = countStr
        bgPrizeImgView.si.loadImagePath(path: data.imgUrl, placeholder: R.image.prizePoolGoods_Placeholder(), true)
        
        if let value = data.prizeGrade["value"] as? String {
            if value == IntegralGrade.ONE.rawValue {
                prizeImgView.image = R.image.integral_detail_price_one()
                prizeLabel.text = "一等奖"
                prizeLabel.textColor = UIColor.adapterColor("#C50000")
            } else if value == IntegralGrade.TWO.rawValue {
                prizeImgView.image = R.image.integral_detail_price_two()
                prizeLabel.text = "二等奖"
                prizeLabel.textColor = UIColor.adapterColor("#C37510")
            } else if value == IntegralGrade.THREE.rawValue {
                prizeImgView.image = R.image.integral_detail_price_three()
                prizeLabel.text = "三等奖"
                prizeLabel.textColor = UIColor.adapterColor("#046626")
            } else if value == IntegralGrade.FOUR.rawValue {
                prizeImgView.image = R.image.integral_detail_price_four()
                prizeLabel.text = "四等奖"
                prizeLabel.textColor = UIColor.adapterColor("#165F82")
            } else if value == IntegralGrade.FIVE.rawValue {
                prizeImgView.image = R.image.integral_detail_price_five()
                prizeLabel.text = "五等奖"
                prizeLabel.textColor = UIColor.adapterColor("#333333")
            }
            prizeImgView.isHidden = false
        } else {
            prizeImgView.isHidden = true
        }

    }
 
    // MARK: 布局
    override func layoutSubviews() {
        super.layoutSubviews()
        
        bgView.snp.makeConstraints { make in
            make.top.left.right.equalToSuperview()
            make.height.equalTo(bgView.snp.width)
        }
        bgView.si.addShadowRoundCorner(ofColor: .adapterColor("#A8A58A", 0.65), radius: 8, corner: 4, offset: CGSize(width: 0, height: 6), opacity: 1)
        
        bgImgView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        bgPrizeImgView.snp.makeConstraints { make in
            make.left.top.equalToSuperview().offset(5)
            make.right.bottom.equalToSuperview().offset(-5)
        }

        prizeImgView.snp.makeConstraints { make in
            make.top.equalTo(4)
            make.left.equalTo(5)
            make.width.equalTo(47)
            make.height.equalTo(20)
        }

        botView.snp.makeConstraints { make in
            make.left.bottom.right.equalToSuperview()
            make.height.equalTo(22)
        }

        countLabel.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.centerX.equalToSuperview().offset(-1)
        }
        
        countImgView.snp.makeConstraints { make in
            make.left.equalTo(countLabel.snp.right).offset(2)
            make.centerY.equalToSuperview().offset(0.5)
        }
        
        nameLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(bgView.snp.bottom).offset(10)
            make.left.right.equalTo(bgView)
        }
        
        // 先layoutIfNeeded，否则没有frame，设置自定义圆角有问题
        layoutIfNeeded()
        botView.si.roundCorners([.bottomLeft, .bottomRight], radius: 4.0)
    }
    
    // MARK: 控件
    let bgView: UIView = {
        let view = UIView()
        return view
    }()
    
    private let bgImgView: UIImageView = {
        let imgView = UIImageView()
        imgView.image = R.image.singlePoolBg()
        imgView.layer.cornerRadius = 4
        imgView.layer.masksToBounds = true
        return imgView
    }()


    private lazy var prizeImgView: UIImageView = {
        let imgView = UIImageView()
        imgView.addSubview(prizeLabel)
        prizeLabel.snp.makeConstraints { make in
            make.centerX.centerY.equalToSuperview()
        }
        return imgView
    }()

    lazy var prizeLabel = UILabel.label(.xRegular(10), textColor: UIColor.adapterColor("#C50000"), text: "一等奖")

    private let bgPrizeImgView: UIImageView = {
        let imgView = UIImageView()
        return imgView
    }()
    
    private let botView: UIView = {
        let view = UIView()
        view.backgroundColor = UIColor(red: 0.20, green: 0.31, blue: 0.18, alpha: 0.3)
        return view
    }()
    
    private let countLabel: UILabel = {
        let label = UILabel()
        label.textColor = UIColor(white: 1, alpha: 0.9)
        label.font = .xRegular(10)
        return label
    }()
    
    private let countImgView: UIImageView = {
        let imgView = UIImageView()
        imgView.image = R.image.countArrow()
        return imgView
    }()
    
    let nameLabel: UILabel = {
        let label = UILabel()
        label.numberOfLines = 2
        label.lineBreakMode = .byTruncatingTail
        label.font = .xRegular(12)
        label.textColor = .black
        label.textAlignment = .center
        return label
    }()
}
