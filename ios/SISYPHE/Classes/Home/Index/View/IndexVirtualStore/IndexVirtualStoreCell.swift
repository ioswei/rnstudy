//
//  IndexVirtualStoreCell.swift
//  SISYPHE
//
//  Created by Link on 2022/7/20.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QWidthScreen
import UIKit


private let kIndexBgImageWith = QWidthScreen - 16*2
private let kIndexBgImageHeigh = kIndexBgImageWith * 64.0/343.0
class IndexVirtualStoreCell: BaseCell {

    static let height: CGFloat = kIndexBgImageHeigh + 8
    
    lazy var contentCenterView = UIView().then { view in
        view.si.addShadowRoundCorner(corner: 4)
    }
    
    lazy var backImageView = UIImageView().then { imageView in
        imageView.image = R.image.home_index_vitural_store()
        imageView.cornerRadius = 4
    }
    
    lazy var arrowImageView = UIImageView().then { imageView in
        imageView.image = EFIconFontSisypheTool.imageArrowRight(color: .white, size: 12.fit)
    }
    
    
    lazy var distanceLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(10.fit), title: "", fontColor: .xF0F0F0)
    }

    lazy var stationLabel = UILabel().then { label in
        label.qk.setProperty(font: .sBold(15.fit), title: "", fontColor: .white)
    }
    
    lazy var tipLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(12.fit), title: "线上逛逛", fontColor: .white)
    }
    
    override var model: Any? {
        didSet{
            guard let item = model as? StoreInfoModel else { return }
            var distanceString = ""
            if item.distance < 1 && item.distance >= 0.01 {
                distanceString =  "\(Int(item.distance * 1000))" + "m"
            } else if item.distance < 0.01 && item.distance >= 0 {
                distanceString = "<10m"
            } else if item.distance >= 1 {
                distanceString = String(format: "%.1f", item.distance) + "km"
            }
            let showDistanceString = "离你 \(distanceString) 有一家西西弗书店"
            let attributeString = NSMutableAttributedString.init(string: showDistanceString)
            attributeString.addAttributes([.foregroundColor:UIColor.adapterColor("#F9E3B8"),
                                           .font:UIFont.xMedium(12.fit)], range: NSRange.init(location: 3, length: distanceString.count)
                                           )
            distanceLabel.attributedText = attributeString
            stationLabel.text = item.showName
        }
    }
    
    func layoutUI(){
        contentView.addSubview(contentCenterView)
        contentCenterView.addSubviews([backImageView,distanceLabel, stationLabel, tipLabel,arrowImageView])

        let width = kIndexBgImageWith
        let height = kIndexBgImageHeigh

        contentCenterView.snp.makeConstraints { (maker) in
            maker.left.equalTo(16)
            maker.top.equalTo(8)
            maker.width.equalTo(width)
            maker.height.equalTo(height)
        }
        backImageView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        distanceLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(15.fit)
            make.top.equalToSuperview().offset(11.fit)
        }
        
        stationLabel.snp.makeConstraints { make in
            make.left.equalTo(distanceLabel)
            make.top.equalTo(distanceLabel.snp.bottom).offset(1.fit)
        }
        
        tipLabel.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-26.fit)
            make.centerY.equalTo(stationLabel)
        }
        
        arrowImageView.snp.makeConstraints { make in
            make.left.equalTo(tipLabel.snp.right).offset(3.fit)
            make.centerY.equalTo(tipLabel)
            make.size.equalTo(CGSize(width: 12.fit, height: 12.fit))
        }
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.backgroundColor = .clear
        self.clipsToBounds = true
        layoutUI()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    
}
