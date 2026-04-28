//
//  MallThemeCell.swift
//  SISYPHE
//
//  Created by blank on 2023/11/10.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import Lottie
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QWidthScreen
import UIKit

/// 主题找书
class MallThemeCell: MallBaseCell {
    class func getCellHeight() -> CGFloat {
        return 28.0 + MallSectionTitleHeight + 12 + ceil(14.fit) + 50 + 510.0 / 620.0 * Self.centerViewWidth + 100
    }
    
    static let centerViewWidth = QWidthScreen - 30.0
    // 源文件 w620 h510  620x510 头像w50（50*2） 259/50
    static let headImgViewWidth = QWidthScreen / 350.0 * 51.0
    
    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }
    
    override func setSelected(_ selected: Bool, animated: Bool) {
        super.setSelected(selected, animated: animated)
        
        // Configure the view for the selected state
    }
    
    override func viewLayout() {
        super.viewLayout()
        contentView.backgroundColor = .adapterColor("#FFFBEC")
        contentView.addSubviews([titleLabel, subTitleLabel, tagImgView, tagTitleLabel, centerView, headImgView])
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(contentView.snp.left).offset(MallTitleEdgeSpacing)
            make.top.equalTo(28)
            make.height.equalTo(MallSectionTitleHeight)
        }
        
        subTitleLabel.snp.makeConstraints { make in
            make.left.equalTo(titleLabel)
            make.top.equalTo(titleLabel.snp.bottom).offset(12)
            make.height.equalTo(ceil(14.fit))
        }
        
        tagImgView.snp.makeConstraints { make in
            make.left.equalTo(subTitleLabel.snp.right).offset(3)
            make.centerY.equalTo(subTitleLabel.snp.centerY)
        }
        
        tagTitleLabel.snp.makeConstraints { make in
            make.left.equalTo(tagImgView.snp.right).offset(3)
            make.centerY.equalTo(subTitleLabel.snp.centerY)
        }
        
        centerView.snp.makeConstraints { make in
            make.top.equalTo(subTitleLabel.snp.bottom).offset(50)
            make.left.equalTo(30)
            make.right.equalTo(-30)
            make.height.equalTo(510.0 / 620.0 * Self.centerViewWidth)
            make.bottom.equalTo(-100)
        }
        centerView.layer.sublayers?.forEach({ layer in
            layer.backgroundColor = UIColor.adapterColor("#FFFBEC").cgColor
        })
        centerView.play()
        headImgView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: Self.headImgViewWidth, height: Self.headImgViewWidth))
            // 不是居中的，有点向左边偏移7.5px，这个动画做得很牛逼🐂 宽度350的稿子下偏移5px
            make.centerY.equalTo(centerView.snp.centerY).offset(QWidthScreen / 350.0 * 5.0)
            make.centerX.equalTo(centerView.snp.centerX).offset(-QWidthScreen / 350.0 * 7.5)
        }
        
        updateCenterHeadImgView()
    }
    
    lazy var titleLabel: UILabel = {
        let label = UILabel()
        label.font = MallSectionTitleFont
        label.textColor = MallSectionTitleColor
        label.text = "主题找书"
        return label
    }()
    
    lazy var subTitleLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(14.fit)
        label.textColor = .black
        label.text = "没找到心仪的书？试试"
        return label
    }()
    
    lazy var tagImgView: UIImageView = {
        let imgView = UIImageView()
        imgView.contentMode = .scaleAspectFill
        imgView.image = R.image.mall_find_book()
        return imgView
    }()
    
    lazy var tagTitleLabel: UILabel = {
        let label = UILabel()
        label.font = .xMedium(14.fit)
        label.textColor = .adapterColor("#046626")
        label.text = "主题选书"
        return label
    }()
    
    lazy var centerView: LottieAnimationView = {
        let imageView = LottieAnimationView()
        imageView.animation = LottieAnimation.named("new_theme_into")
        imageView.loopMode = .loop
        imageView.backgroundColor = .clear
        return imageView
    }()
    
    lazy var headImgView: UIImageView = {
        let imgView = UIImageView()
        imgView.contentMode = .scaleAspectFill
        imgView.image = R.image.avatarEnlargeMale()
        imgView.si.viewRadius(Self.headImgViewWidth / 2)
        imgView.si.boderColor(.x046626, boderWidth: 1)
        imgView.isHidden = true
        return imgView
    }()
    
    // 更新中间头像
    public func updateCenterHeadImgView() {
        if SiSYPHEAuth.isSignIn {
            let gender = PersonalInfo.instance.genderType
            let avatarPlaceholder = gender == .female ? R.image.pld_avatar_female() : R.image.pld_avatar_male()
            headImgView.si.loadImagePath(path: PersonalInfo.instance.avatarUrl, placeholder: avatarPlaceholder)
            headImgView.isHidden = false
        } else {
            headImgView.isHidden = true
        }
    }
}
