//
//  SIHighValueSmallCell.swift
//  SISYPHE
//
//  Created by blank on 2025/1/9.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEBase
import SiSYPHEUIKit
import UIKit

class SIHighValueSmallCell: BaseCollectionCell {
    private var gradientLayer: CAGradientLayer?
    /// 数据
    var dataModel = SIHighValueCollectiblesModel() {
        didSet {
            if oldValue == dataModel {
                return
            }
            mainView.removeSubviews()
            
            if !dataModel.spuName.isEmpty {
                mainView.addArrangedSubview(titleLabel)
            }
            if !dataModel.authorName.isEmpty {
                mainView.addArrangedSubview(authorLabel)
            }
            if !dataModel.label.isEmpty {
                mainView.addArrangedSubview(recomLabel)
            }
            
            titleLabel.text = dataModel.spuName
            authorLabel.text = dataModel.authorName
            recomLabel.text = dataModel.label
            
            playImageView.isHidden = dataModel.videoUrl?.isEmpty ?? true ? true : false
            titleLabel.textColor = dataModel.cardTextColor == 1 ? .color_text_icon_white_1 : .color_text_icon_black_1
            authorLabel.textColor = dataModel.cardTextColor == 1 ? .color_text_icon_white_3 : .color_text_icon_black_3
            recomLabel.textColor = dataModel.cardTextColor == 1 ? .color_text_icon_white_1 : .color_text_icon_black_1
            
            coverImaeView.si.loadImagePath(path: dataModel.imgUrl, type: .ad_1_1, true, isAddPercentEncoding: true, .scaleAspectFill)
            
            gradientLayer?.removeFromSuperlayer()
            let topLayer = CAGradientLayer().then { layer in
                layer.frame = gradientLayerView.bounds
                layer.locations = [0, NSNumber(value: 32.0 / 92.0), 1]
                layer.colors = [UIColor.adapterColor(dataModel.cardBackgroundColor).withAlphaComponent(0).cgColor,
                                UIColor.adapterColor(dataModel.cardBackgroundColor).cgColor,
                                UIColor.adapterColor(dataModel.cardBackgroundColor).cgColor]
            }
            gradientLayerView.layer.addSublayer(topLayer)
            gradientLayer = topLayer
        }
    }
    
    private lazy var containerView: UIView = {
        let view = UIView()
        view.backgroundColor = .white
        view.cornerRadius = SpacingMacro.radius_s
        view.clipsToBounds = true
        return view
    }()
    
    /// coverImaeView
    private lazy var coverImaeView: UIImageView = {
        let view = UIImageView()
        view.contentMode = .scaleAspectFill
        view.clipsToBounds = true
        return view
    }()
    
    /// 渐变层
    private lazy var gradientLayerView: UIView = {
        let view = UIView()
        return view
    }()
    
    /// 标题
    private lazy var titleLabel: UILabel = {
        let label = UILabel(text: "河流的回忆")
        label.font = .font_title_serif_03_600()
        return label
    }()
    
    /// 发售时间
    private lazy var authorLabel: UILabel = {
        let label = UILabel(text: "1月2日发售")
        label.font = .font_label_05_400()
        return label
    }()
    
    /// 推荐
    private lazy var recomLabel: UILabel = {
        let label = UILabel(text: "盘点中国建筑之美啊")
        label.font = .font_body_03_400()
        return label
    }()
    
    /// 播放图片
    private lazy var playImageView: UIImageView = {
        let imageView = UIImageView(image: R.image.pub_video_play())
        return imageView
    }()
    
    private lazy var mainView: UIStackView = {
        let view = UIStackView()
        view.axis = .vertical
        view.distribution = .equalSpacing
        view.alignment = .leading
        view.spacing = SpacingMacro.spacing_xxxs
        return view
    }()
    
    override func viewLayout() {
        contentView.backgroundColor = .white
        
        contentView.addSubview(containerView)
        containerView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        containerView.addSubview(coverImaeView)
        containerView.addSubview(playImageView)
        coverImaeView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: 0, bottom: 58.sfit, right: 0))
        }
        playImageView.snp.makeConstraints { make in
            make.center.equalTo(coverImaeView)
            make.size.equalTo(CGSize(width: 40.sfit, height: 40.sfit))
        }
        containerView.addSubview(gradientLayerView)
        containerView.addSubview(mainView)
        
        gradientLayerView.frame = CGRect(x: 0, y: SIHighValueSmallCell.cellSize().height - 92.sfit, width: SIHighValueSmallCell.cellSize().width, height: 92.sfit)
        
        mainView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(SpacingMacro.spacing_xs)
            make.bottom.equalToSuperview().offset(-SpacingMacro.spacing_xs)
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_xs)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.height.equalTo(UIFont.font_title_serif_03_600().slineHeight)
        }
        
        authorLabel.snp.makeConstraints { make in
            make.height.equalTo(UIFont.font_label_05_400().slineHeight)
        }
        
        recomLabel.snp.makeConstraints { make in
            make.height.equalTo(UIFont.font_body_03_400().slineHeight)
        }
        
        layoutIfNeeded()
    }
    
    class func cellSize() -> CGSize {
        return CGSize(width: floor(179.sfit), height: 240.sfit)
    }
    
    
}
