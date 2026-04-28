//
//  TravelCustomAdvantagesAreaCell.swift
//  SISYPHE
//
//  Created by AWL on 2021/11/1.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit


class TravelCustomAdvantagesAreaCell: StoreAdvantagesAreaCell {
    
    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }
    
    override func viewLayout() {
        super.viewLayout()
        moreLabelView.titleLabel.textColor = UIColor.black
        moreLabelView.arrowRightImageView.image = R.image.ic_detail_arrow_yellow()?.si.imageWithTintColor(color: UIColor.black)
        self.arrowRightImageView.isHidden = true
        
        self.bgImageView.backgroundColor = UIColor.white
        
        
        self.bgImageView.snp.remakeConstraints { (maker) in
            maker.top.equalTo(15)
            maker.left.equalTo(16)
            maker.right.equalTo(-16)
            maker.bottom.equalToSuperview()
        }
        
        self.bgChildImageView.snp.remakeConstraints { make in
            make.left.right.top.equalToSuperview()
            make.height.equalTo(86)
        }
        
        self.titleLabel.snp.remakeConstraints { maker in
            maker.left.equalTo(18)
            maker.height.equalTo(24)
            maker.top.equalTo(15)
        }
        
        self.collectionView.snp.remakeConstraints { (maker) in
            maker.top.equalTo(self.desLabel.snp.bottom).offset(20)
            maker.left.right.equalToSuperview()
            maker.height.equalTo(202)
        }
        
        bgImageView.si.viewRadius(8)
        self.bgChildImageView.si.viewRadius(8)
        self.bgImageView.addShadow(ofColor: UIColor.adapterColor("#DFDFDF").withAlphaComponent(0.6),
                                   radius: 4,
                                   offset: CGSize.zero,
                                   opacity: 1)
        
    }
    
    override var cellStyle: AdvantagesAreaCellStyle {
        get {
            return super.cellStyle
        }
        set {
            if newValue == .children {
                self.bgImageView.snp.remakeConstraints { (maker) in
                    maker.top.equalTo(15)
                    maker.left.equalTo(16)
                    maker.right.equalTo(-16)
                    maker.bottom.equalToSuperview().offset(-16)
                }
                self.bgChildImageView.image = R.image.store_travel_advantages_child()
            } else {
                self.bgImageView.snp.remakeConstraints { (maker) in
                    maker.top.equalTo(0)
                    maker.left.equalTo(16)
                    maker.right.equalTo(-16)
                    maker.bottom.equalToSuperview().offset(-16)
                }
                self.bgChildImageView.image = R.image.store_travel_advantages_life()
            }
        }
        
        
    }
    
}
