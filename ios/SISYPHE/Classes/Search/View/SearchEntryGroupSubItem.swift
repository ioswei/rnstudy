//
//  SearchEntryGroupSubItem.swift
//  SISYPHE
//
//  Created by awl on 2024/6/5.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import UIKit
import SiSYPHEUIKit

class SearchEntryGroupSubItem: UITableViewCell {

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        clipsToBounds = true
        self.backgroundColor = .white
        setUpUI()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    var model = Discovery() {
        didSet {
            
            let numberIndex = model.index + 1
            
            numberLabel.text = "\(numberIndex)"
            if numberIndex <= 3 {
                numberLabel.textColor = UIColor.adapterColor("#D90000")
                titleLabel.font = UIFont.font_label_02_500()
                titleLabel.textColor = UIColor.color_text_icon_black_1
            } else {
                numberLabel.textColor = UIColor.color_text_icon_black_5
                titleLabel.font = UIFont.font_label_02_400()
                titleLabel.textColor = UIColor.color_text_icon_black_2
            }
            titleLabel.text = model.discoveryKey
            
            if !model.tagName.isEmpty {
                // 词条颜色浅色：lightColor、深色：darkColor
                tagLabel.isHidden = false
                tagLabel.text = model.tagName
                if model.tagColor == "lightColor" {
                    tagLabel.backgroundColor = UIColor.clear
                    tagLabel.textColor = UIColor.adapterColor("#008A07")
                    tagLabel.layer.borderColor = UIColor.adapterColor("#046626").cgColor
                    tagLabel.layer.borderWidth = 0.5
                } else {
                    tagLabel.backgroundColor = UIColor.adapterColor("#008A07")
                    tagLabel.textColor = UIColor.white
                    tagLabel.layer.borderColor = UIColor.clear.cgColor
                    tagLabel.layer.borderWidth = 0
                }
            } else {
                tagLabel.isHidden = true
                tagLabel.text = ""
            }
            
            self.contentView.layoutIfNeeded()
            
        }
    }


    
    lazy var numberLabel = UILabel().then {
        $0.font = UIFont.font_label_02_500()
        $0.textColor = UIColor.adapterColor("#008A07")
    }
    
    lazy var titleLabel = UILabel().then {
        $0.font = UIFont.font_label_02_500()
        $0.textColor = UIColor.color_text_icon_black_1
//        $0.setContentCompressionResistancePriority(.defaultLow, for: .horizontal)
    }
    
    lazy var tagLabel = PaddingLabel().then {
        $0.font = UIFont.font_label_05_400()
        $0.textColor = UIColor.adapterColor("#008A07")
        $0.cornerRadius = 2.0
        ///当SpacingMacro.spacing_xxxs会在某些机型出现...
        $0.textInsets = UIEdgeInsets(top: 0, left: 2.0, bottom: 0, right: 2.0)
//        $0.setContentCompressionResistancePriority(.required, for: .horizontal)
    }
    
    private func setUpUI() {
        self.contentView.addSubview(numberLabel)
        self.contentView.addSubview(titleLabel)
        self.contentView.addSubview(tagLabel)
        numberLabel.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.left.equalTo(SpacingMacro.spacing_m)
            make.height.equalTo(SpacingMacro.spacing_l).priority(.high)
            make.bottom.equalTo(-SpacingMacro.spacing_m)
            make.width.equalTo(9.sfit)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(numberLabel.snp.right).offset(11)
            make.centerY.equalTo(numberLabel)
        }
        
        tagLabel.snp.makeConstraints { make in
            make.left.equalTo(titleLabel.snp.right).offset(SpacingMacro.spacing_xs)
            make.height.equalTo(14.sfit).priority(.high)
            make.centerY.equalTo(titleLabel)
            make.right.lessThanOrEqualTo(-SpacingMacro.spacing_m)
        }
        
        tagLabel.setContentCompressionResistancePriority(.required, for: .horizontal)
        tagLabel.setContentHuggingPriority(.required, for: .horizontal)
    
    }
    
    override func setSelected(_ selected: Bool, animated: Bool) {
        super.setSelected(selected, animated: animated)

        // Configure the view for the selected state
    }
    
    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }

}
