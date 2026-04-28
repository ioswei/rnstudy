//
//  TravelCustomBannerCell.swift
//  SISYPHE
//
//  Created by AWL on 2021/11/2.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QWidthScreen
import UIKit

class TravelCustomBannerCell: StoreDetailBannerCell {
    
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
        let itemWidth = QWidthScreen
        let itemHeight = itemWidth * (72.0 / 343.0)
        self.bannerView.itemSize = CGSize(width: itemWidth, height: itemHeight)
    }
    
}
