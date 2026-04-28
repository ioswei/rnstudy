//
//  IntegralActivityWinPrizeInfoCell.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/7/19.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//  积分抽奖奖池 - 中奖信息纵向轮播cell

import UIKit


class IntegralActivityWinPrizeInfoCell: UICollectionViewCell {
        
    override init(frame: CGRect) {
        super.init(frame: frame)
       
        contentView.addSubview(headIconView)
        contentView.addSubview(infoLabel)
        // 注销用户
        contentView.addSubview(resignReplyIcon)
        contentView.addSubview(rightLabel)
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    // MARK: 数据填充
    func config(_ model: WinListModel) {
        // 判断用户是否已经注销，样式不一样
        if model.userDisabled == true { //用户已注销
            resignReplyIcon.isHidden = false
            rightLabel.isHidden = false
            
            headIconView.image = R.image.integral_resign_headicon()
            infoLabel.text = "恭喜 "
            let prizeText = "\"" + model.prizeName + "\"" // 拼接双引号
            let tempstr = "\(" 获得 ")\(prizeText)"
            let attributedName = NSMutableAttributedString(string: tempstr)
            let attributes: [NSAttributedString.Key: Any] = [.foregroundColor: UIColor.black,
                                                             .font: UIFont.xRegular(12)]
            attributedName.addAttributes(attributes, range: NSRange(location: 3,
                                                                    length: prizeText.count))
            rightLabel.attributedText = attributedName
        } else {
            resignReplyIcon.isHidden = true
            rightLabel.isHidden = true
            // 头像
            headIconView.si.loadImagePath(path: model.userImgUrl, placeholder: R.image.pld_avatar_male(), true)
            
            let nameText = model.userNickname
            let prizeText = "\"" + model.prizeName + "\"" // 拼接双引号
            let tempstr = "\("恭喜 ")\(nameText)\(" 获得 ")\(prizeText)"
            let attributedName = NSMutableAttributedString(string: tempstr)
            let attributes: [NSAttributedString.Key: Any] = [.foregroundColor: UIColor.black,
                                                             .font: UIFont.xRegular(12)]
            attributedName.addAttributes(attributes, range: NSRange(location: 3,
                                                                    length: nameText.count))
            attributedName.addAttributes(attributes, range: NSRange(location: tempstr.count - prizeText.count,
                                                                    length: prizeText.count))
            infoLabel.attributedText = attributedName
        }
    }
    
    // MARK: 布局
    override func layoutSubviews() {
        super.layoutSubviews()
        
        headIconView.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalToSuperview().offset(1)
            make.width.height.equalTo(32)
        }
        
        infoLabel.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalTo(headIconView.snp.right).offset(10)
        }
        
        resignReplyIcon.snp.makeConstraints { make in
            make.left.equalTo(infoLabel.snp.right)
            make.centerY.equalToSuperview()
            make.width.equalTo(58)
            make.height.equalTo(16)
        }
        
        rightLabel.snp.makeConstraints { make in
            make.left.equalTo(resignReplyIcon.snp.right)
            make.centerY.equalToSuperview()
        }
    }
    
    // MARK: 控件
    private let headIconView: UIImageView = {
        let imgView = UIImageView()
        imgView.layer.cornerRadius = 16
        imgView.layer.masksToBounds = true
        return imgView
    }()
    
    lazy var infoLabel : UILabel = {
        let label = UILabel()
        label.font = .xRegular(12)
        label.textColor = .lightGray
        label.lineBreakMode = .byTruncatingTail
        return label
    }()
    
    // 注销图标
    lazy var resignReplyIcon = UIImageView.init(image: R.image.comment_user_resign_icon_winwill()).then { imageView in
        imageView.contentMode = .scaleToFill
        imageView.clipsToBounds = true
    }
    
    // 右侧文字 (用户注销时才显示)
    lazy var rightLabel : UILabel = {
        let label = UILabel()
        label.font = .xRegular(12)
        label.textColor = .lightGray
        label.lineBreakMode = .byTruncatingTail
        return label
    }()
}
