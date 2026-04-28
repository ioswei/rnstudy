//
//  SIFindAllCulturalNoDataCell.swift
//  SISYPHE
//
//  Created by yh on 2025/4/27.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//
import SiSYPHEUIKit
import UIKit

class SIFindAllCulturalNoDataCell: UITableViewCell {

    private lazy var iconImageView: UIImageView = {
        let imageView = UIImageView()
        imageView.image = R.image.new_theme_empty_icon()
        return imageView
    }()
    
    private lazy var titleLabel: UILabel = {
        let label = UILabel()
        label.font = .font_body_03_400()
        label.textColor = .color_text_icon_black_4
        label.text = "本店暂无文化活动，敬请期待后续更新"
        return label
    }()
    
    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        contentView.backgroundColor = .color_background_gray_1
        
        contentView.addSubview(iconImageView)
        iconImageView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.centerY.equalToSuperview()
        }
        
        contentView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(iconImageView.snp.bottom).offset(SpacingMacro.spacing_m)
        }
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func setSelected(_ selected: Bool, animated: Bool) {
        super.setSelected(selected, animated: animated)

        // Configure the view for the selected state
    }
    
    private func viewLayout() {
    }
}
