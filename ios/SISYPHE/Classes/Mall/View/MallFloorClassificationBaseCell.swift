//
//  MallFloorClassificationBaseCell.swift
//  SISYPHE
//
//  Created by blank on 2024/2/23.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.BaseCell
import UIKit

class MallFloorClassificationBaseCell: MallBaseCell {
    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }
    
    override func setSelected(_ selected: Bool, animated: Bool) {
        super.setSelected(selected, animated: animated)
        
        // Configure the view for the selected state
    }
    
    lazy var bgImaegView: UIImageView = {
        let imageView = UIImageView()
        return imageView
    }()
    
    lazy var titleLabel: UILabel = {
        let label = UILabel()
        label.font = MallSectionTitleFont
        label.textColor = MallSectionTitleColor
        label.text = "艺术与设计"
        return label
    }()
    
    lazy var arowImaegView: UIImageView = {
        let imageView = UIImageView()
        imageView.image = UIImage(named: "mall_floor_classificationarow")
        return imageView
    }()
    
    lazy var lineView: UIView = {
        let view = UIView()
        view.backgroundColor = .adapterColor("#888888", 0.4)
        return view
    }()
    
    lazy var topLineView: UIView = {
        let view = UIView(frame: .zero)
        view.backgroundColor = .adapterColor("#ECECEC")
        return view
    }()
    
    lazy var bottomLineView: UIView = {
        let view = UIView(frame: .zero)
        view.backgroundColor = .adapterColor("#ECECEC")
        return view
    }()
}
