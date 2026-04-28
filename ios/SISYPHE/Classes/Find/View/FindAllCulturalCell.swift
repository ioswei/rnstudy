//
//  FindCulturalCell.swift
//  SISYPHE
//
//  Created by awl on 2023/9/22.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//
import let SiSYPHEBase.kMargin
import UIKit
import SiSYPHEUIKit

class FindAllCulturalCell: UITableViewCell {

    var myActivityModal: CulturalActivityListModel? {
        didSet {
            guard let myActivityModal = myActivityModal else { return }
            iconView.si.loadImagePath(path: myActivityModal.placardImg)
            activityCityLabel.text = myActivityModal.areaCity
            activityCityLabel.si.lineHeight(12.fit)
            titleLabel.text = myActivityModal.activityName
            activityTimeLabel.text = myActivityModal.getWeekActivityTimeStirng()
            activityTimeLabel.si.lineHeight(12.fit)
            if !myActivityModal.stationName.isEmpty {
                activityLocationLabel.text = " · \(myActivityModal.stationName)"
            } else {
                activityLocationLabel.text = " · \(myActivityModal.addressDetail)"
            }
            activityLocationLabel.si.lineHeight(12.fit)
            tipNote.text = myActivityModal.statusTag
            tipNote.isHidden = myActivityModal.statusTag.isEmpty
            if myActivityModal.activityStatus == 3 {
                /// 已结束
                tipNote.textColor = .color_text_icon_brand_secondary
                tipNote.si.boderColor(.color_text_icon_brand_secondary, boderWidth: 1)
            } else {
                tipNote.textColor = .adapterColor("#008A07")
                tipNote.si.boderColor(.adapterColor("#008A07"), boderWidth: 1)
            }
        }
    }
    
    private lazy var titleLabel = SILabel().then { label in
        label.font = .font_title_04_500()
        label.numberOfLines = 2
    }
    
    /// 活动图片
    private lazy var iconView = UIImageView().then { imageView in
        imageView.cornerRadius = SpacingMacro.radius_s
        imageView.contentMode = .scaleAspectFill
    }
    
    // 活动时间
    private lazy var activityTimeLabel = UILabel().then { label in
        label.font = .font_label_03_400()
        label.textColor = .color_text_icon_black_3
        label.text = "2021.10.26 14:30 - 16:30"
    }
    
    // 活动城市
    private lazy var activityCityLabel = UILabel().then { label in
        label.font = .font_label_03_400()
        label.textColor = .color_text_icon_black_3
        label.text = "重庆"
        label.setContentCompressionResistancePriority(.required, for: .horizontal)
    }
    
    // 活动地点
    private lazy var activityLocationLabel = UILabel().then { label in
        label.font = .font_label_03_400()
        label.textColor = .color_text_icon_black_3
        label.setContentCompressionResistancePriority(.defaultLow, for: .horizontal)
    }
    
    /// 底部标签
    private lazy var tipNote = PaddingLabel().then { label in
        label.text = "活动进行中"
        label.textColor = .color_text_icon_brand_primary
        label.font = .font_label_05_400()
        label.si.viewRadius(2.fit)
        label.si.boderColor(.color_text_icon_brand_primary, boderWidth: 0.5)
        label.textInsets = UIEdgeInsets(top: 0, left: SpacingMacro.spacing_xxs, bottom: 0, right: 2)
    }
    
    private func viewLayout() {
        contentView.addSubview(iconView)
        iconView.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.left.equalTo(contentView).offset(SpacingMacro.spacing_m)
            make.width.equalTo(86.sfit)
            make.height.equalTo(114.sfit)
            make.bottom.equalTo(-SpacingMacro.spacing_m)
        }
        
        contentView.addSubviews([titleLabel, activityCityLabel, activityLocationLabel, activityTimeLabel, tipNote])
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(iconView.snp.right).offset(SpacingMacro.spacing_s)
            make.top.equalTo(iconView.snp.top).offset(2)
            make.right.equalTo(contentView).offset(-SpacingMacro.spacing_m)
        }
        
        activityTimeLabel.snp.makeConstraints { make in
            make.left.right.equalTo(titleLabel)
            make.top.equalTo(titleLabel.snp.bottom).offset(8.fit)
            make.height.equalTo(18.fit)
        }
        
        activityCityLabel.snp.makeConstraints { make in
            make.left.equalTo(titleLabel)
            make.top.equalTo(activityTimeLabel.snp.bottom).offset(2.fit)
            make.height.equalTo(18.fit)
        }
        
        activityLocationLabel.snp.makeConstraints { make in
            make.left.equalTo(activityCityLabel.snp.right)
            make.centerY.equalTo(activityCityLabel)
            make.right.lessThanOrEqualToSuperview().offset(-SpacingMacro.spacing_m)
            make.height.equalTo(18.fit)
        }
        
        tipNote.snp.makeConstraints { make in
            make.left.equalTo(activityCityLabel)
            make.top.equalTo(activityCityLabel.snp.bottom).offset(SpacingMacro.spacing_xs)
        }
        
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        backgroundColor = .clear
        selectionStyle = .none
        viewLayout()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }
    
    override func setSelected(_ selected: Bool, animated: Bool) {
        super.setSelected(selected, animated: animated)
        
        // Configure the view for the selected state
    }
}

extension FindAllCulturalCell {
    
    func updateTopSpace(_ space: CGFloat) {
        iconView.snp.remakeConstraints { make in
            make.top.equalToSuperview().offset(space)
            make.left.equalTo(contentView).offset(SpacingMacro.spacing_m)
            make.width.equalTo(86.sfit)
            make.height.equalTo(114.sfit)
            make.bottom.equalTo(-SpacingMacro.spacing_m)
        }
    }
    
}
