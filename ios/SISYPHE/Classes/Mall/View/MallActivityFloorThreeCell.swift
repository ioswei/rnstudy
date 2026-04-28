//
//  MallActivityFloorThreeCell.swift
//  SISYPHE
//
//  Created by blank on 2023/11/9.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QWidthScreen
import UIKit

/// 活动楼层模版三
class MallActivityFloorThreeCell: MallBaseCell {
    class func getCellHeight() -> CGFloat {
        return MallActivityFloorThreeCell.height + 5
    }
    
    private static let scales = 85.0 / 175.0
    private static let width = (QWidthScreen - MallEdgeSpacing * 2 - 5) / 2
    private static let height = width * scales
    
    var selectItmeBlock: ((StyleListModel) -> Void)?
    
    var dataModel: MallActivityFloorModel = MallActivityFloorModel() {
        didSet {
            setUI(with: dataModel.styleList)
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
    }
    
    func setUI(with data: [StyleListModel]) {
        let number = data.count
        contentView.removeSubviews()
        if number == 0 {
            return
        }
        var imageViewArray: [UIImageView] = []
        for index in 0 ..< dataModel.floorStyle.rawValue + 1 {
            let imageView = UIImageView()
            imageView.contentMode = .scaleAspectFill
            imageView.si.viewRadius(4)
            if index < data.count {
                imageView.si.loadImagePath(path: data[index].bannerUrl)
                imageView.rx.tap().subscribe(onNext: { [weak self] in
                    guard let self = self else { return }
                    self.selectItmeBlock?(data[index])
                }).disposed(by: rx.disposeBag)
            }
            imageViewArray.append(imageView)
            contentView.addSubview(imageView)
        }
        imageViewArray.snp.distributeViewsAlong(axisType: .horizontal, fixedSpacing: 5, leadSpacing: MallEdgeSpacing, tailSpacing: MallEdgeSpacing)
        imageViewArray.snp.makeConstraints {
            $0.top.equalTo(0)
            $0.bottom.equalTo(-5)
            $0.height.equalTo(MallActivityFloorThreeCell.height)
        }
    }
}
