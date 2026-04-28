//
//  MallNewPeopleCell.swift
//  SISYPHE
//
//  Created by blank on 2023/11/10.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QWidthScreen
import UIKit

/// 新人专区
class MallNewPeopleCell: MallBaseCell {
    static let height: CGFloat = (QWidthScreen - 2 * MallEdgeSpacing) * (351.0 / 345)
    
    var dataModel: MallNewUserModel = MallNewUserModel() {
        didSet {
            self.bgImageView.si.loadImagePath(path: dataModel.imgUrl)
        }
    }
    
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
        contentView.addSubviews([bgImageView, titleLabel, subTitleLabel, arrowImageView])
        
        bgImageView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: MallEdgeSpacing, bottom: 0, right: MallEdgeSpacing))
            make.size.equalTo(CGSize(width: QWidthScreen - 2 * MallEdgeSpacing, height: Self.height))
        }
        
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(contentView.snp.left).offset(MallTitleEdgeSpacing)
            make.top.equalTo(13)
            make.height.equalTo(MallSectionTitleHeight)
        }
        
        arrowImageView.snp.makeConstraints { make in
            make.right.equalTo(bgImageView.snp.right).offset(-6)
            make.centerY.equalTo(titleLabel.snp.centerY)
        }
        
        subTitleLabel.snp.makeConstraints { make in
            make.right.equalTo(arrowImageView.snp.left)
            make.centerY.equalTo(titleLabel.snp.centerY)
        }
    }
    
    lazy var bgImageView: UIImageView = {
        let view = UIImageView(frame: .zero)
        view.backgroundColor = .black.withAlphaComponent(0.3)
        view.si.viewRadius(4)
        return view
    }()
    
    lazy var titleLabel: UILabel = {
        let label = UILabel()
        label.font = MallSectionTitleFont
        label.textColor = MallSectionTitleColor
        label.text = "新人专区"
        return label
    }()
    
    lazy var subTitleLabel: UILabel = {
        let label = UILabel()
        label.font = MallSectionSubTitleFont
        label.textColor = .x333333
        label.text = "前往专区"
        return label
    }()
    
    lazy var arrowImageView: UIImageView = {
        let view = UIImageView(frame: .zero)
        view.image = MallArrowImage?.si.imageWithTintColor(color: .x333333)
        return view
    }()
}
