//
//  SIHomeNewPeopleCell.swift
//  SISYPHE
//
//  Created by blank on 2024/4/29.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import SiSYPHEUIKit
import SiSYPHEUrlRoutes
import UIKit

public class SIHomeBannerCell: CardCell<SIHomeBannerModel> {
    override var model: SIHomeBannerModel? {
        didSet {
            guard let model = model else { return }
            guard let info = model.bannerList.first else { return }
            coverImageView.si.loadImagePath(path: info.operationPositionPatternUrl)
            if let cardType = model.cardType {
//                跳转对象类型    JumpType
//                跳转对象编码    JumpCode
//                跳转对象名称    JumpName
                var typeString = ""
                switch cardType {
                case .EXQUISITE_BANNER:
                    typeString = QBuryPoint.MainPageSelectAreaAdCardView
                case .HIGH_POPULARITY_BANNER:
                    typeString = QBuryPoint.MainPagePopularAreaAdCardView
                case .EXCLUSIVE_BANNER:
                    typeString = QBuryPoint.MainPageExclusiveAreaAdCardView
                case .SOON_UP_BANNER:
                    typeString = QBuryPoint.MainPageComingSoonAreaAdCardView
                case .SELL_WELL_RECOMMEND_BANNER:
                    typeString = QBuryPoint.MainPageRecommendAreaAdCardView
                default:
                    break
                }
                Tracker.track(
                    event: typeString,
                    properties: [
                        "JumpType": info.linkType.rawValue,
                        "JumpCode": info.skipValue,
                        "JumpName": info.skipName
                    ]
                )
            }
        }
    }

    override public func viewLayout() {
        contentView.addSubview(coverImageView)
        coverImageView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: SpacingMacro.spacing_l, left: SpacingMacro.spacing_m, bottom: 0, right: SpacingMacro.spacing_m)).priority(.high)
        }
    }

    class func cellHeight() -> CGFloat {
        return (QWidthScreen - SpacingMacro.spacing_m * 2) * (51 / 358) + SpacingMacro.spacing_l
    }

    let coverImageView = UIImageView().then { imageView in
        imageView.contentMode = .scaleAspectFill
        imageView.cornerRadius = 4.sfit
        imageView.backgroundColor = .xFAFAFA
    }
}
