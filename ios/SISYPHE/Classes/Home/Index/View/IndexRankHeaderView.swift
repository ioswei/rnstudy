//
//  IndexRankHeaderView.swift
//  SISYPHE
//
//  Created by blank on 2023/3/2.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QHeightStatus
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.kMargin
import UIKit


class IndexRankHeaderView: UIView {

    static let height: CGFloat = 244 - 44 + QHeightStatus
    let kTitleHeight: CGFloat = 30
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
        self.clipsToBounds = true
        self.titleLabel.addShadow(ofColor: UIColor.adapterColor("#000000", 0.54), radius: 4, offset: CGSize(width: 2, height: 4), opacity: 1)
        self.viewLayout()
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.clipsToBounds = true
        self.titleLabel.addShadow(ofColor: UIColor.adapterColor("#000000", 0.54), radius: 4, offset: CGSize(width: 2, height: 4), opacity: 1)
        self.viewLayout()
    }
    
    private func viewLayout() {
        self.backgroundColor = .clear
        self.addSubviews([imageView, titleLabel, subTitleLabel, lineView])
        imageView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        titleLabel.snp.makeConstraints { make in
            make.top.equalTo(NavBarHeight)
            make.left.equalTo(kMargin)
            make.height.equalTo(kTitleHeight)
        }
        
        lineView.snp.makeConstraints { make in
            make.left.equalTo(titleLabel)
            make.height.equalTo(2)
            make.top.equalTo(titleLabel.snp.bottom).offset(20)
            make.width.equalTo(19)
        }
        
        subTitleLabel.snp.makeConstraints { make in
            make.left.equalTo(titleLabel)
            make.right.equalTo(-kMargin)
            make.top.equalTo(lineView.snp.bottom).offset(34)
        }
        
    }
    
    private lazy var imageView = UIImageView(image: R.image.index_rank_header_bg()).then { imageView in
        imageView.contentMode = .scaleAspectFill
    }
    
    private lazy var titleLabel = UILabel.label(.sBold(20), textColor: UIColor.white, text: "月度榜单")
    
    private lazy var subTitleLabel = UILabel.label(.xRegular(14.fit), textColor: UIColor.adapterColor("#FFFFFF", 0.85), text: "根据西西弗书店线下实体门店真实销售数据，每月优选最受欢迎的畅销精品图书").then { label in
        label.numberOfLines = 2
        label.si.lineHeight(20)
    }
    
    private lazy var lineView = UIView().then { view in
        view.backgroundColor = UIColor.white
        
    }
//    
//    func updateTitleAttribute() {
//        let attributedStr = NSMutableAttributedString(string: titleLabel.text!)
//        let attributes: [NSAttributedString.Key: Any] = [.foregroundColor: UIColor.adapterColor("FFF5DC")]
//        attributedStr.addAttributes(attributes, range: NSRange(location: 2,
//                                                                   length: 1))
//
//        titleLabel.attributedText = attributedStr
//        
//    }
}
