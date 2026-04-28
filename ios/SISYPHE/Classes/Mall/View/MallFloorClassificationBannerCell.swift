//
//  MallFloorClassificationBannerCell.swift
//  SISYPHE
//
//  Created by blank on 2023/11/14.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEUIKit.FSPagerView
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QWidthScreen
import UIKit

/// 分类banner
class MallFloorClassificationBannerCell: MallBaseCell {
    static let bannerScale = 156.0 / 375.0
    static let bannerHeight = MallFloorClassificationBannerCell.bannerScale * QWidthScreen
    static let height: CGFloat = MallFloorClassificationBannerCell.bannerHeight + 32
    
    var dataArray: [CategoryFloorAdvertListModel] = [CategoryFloorAdvertListModel]() {
        didSet {
            if oldValue == dataArray {
                return
            }
            bannerView.reloadData()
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
        contentView.backgroundColor = .clear
        contentView.addSubviews([bannerView])
        bannerView.snp.makeConstraints { make in
            make.left.equalTo(0)
            make.right.equalTo(-0)
            make.top.equalTo(16)
            make.bottom.equalTo(-16)
            make.height.equalTo(MallFloorClassificationBannerCell.bannerHeight)
        }
    }
    
    lazy var bannerView: QBannerView = {
        let view = QBannerView(frame: .zero)
        view.itmeImageCornerRadius = 0
        view.delegate = self
        view.itemSize = CGSize(width: QWidthScreen, height: MallFloorClassificationBannerCell.bannerHeight)
        return view
    }()
}

extension MallFloorClassificationBannerCell: QBannerViewProtocol {
    func numberOfItems(in pagerView: FSPagerView) -> Int {
        return dataArray.count
    }
    
    func pagerView(_ pagerView: FSPagerView, cell: BannerPSCell, cellForItemAt index: Int) {
        cell.imageView?.cornerRadius = 0
        cell.imageView?.si.loadImagePath(path: dataArray[index].contentAdvertImg)
        cell.playImgView.isHidden = true
    }
}
