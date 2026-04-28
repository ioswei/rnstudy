//
//  TravelCustomCaseExploreHeaderView.swift
//  SISYPHE
//
//  Created by AWL on 2021/11/1.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SnapKit

class TravelCustomCaseExploreHeaderView: UIView {
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
        self.viewLayout()
    }
    
    func viewLayout() {
        self.backgroundColor = .clear
        self.addSubview(self.bgImageView)
        
        self.bgImageView.snp.makeConstraints { maker in
            maker.left.right.top.equalToSuperview()
            maker.top.equalTo(0)
            maker.height.equalTo(85)
        }
        
        self.bgImageView.addSubview(self.textImageView)
        self.textImageView.snp.makeConstraints { make in
            make.centerX.equalToSuperview().offset(25)
            make.bottom.equalTo(bgImageView.snp.centerY).offset(-6)
        }
        
        
        self.bgImageView.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(textImageView)
            maker.top.equalTo(bgImageView.snp.centerY).offset(4)
            
        }
        
    }
    // MARK: Properties
    lazy var titleLabel = UILabel().then { (maker) in
        maker.textAlignment = .left
        maker.font = .xSemibold(16)
        maker.textColor = .black
        let attributedStandardPrice = NSAttributedString(string: "更多分类",
                                                         attributes: [NSAttributedString.Key.kern: 1])
        maker.attributedText = attributedStandardPrice
    }
    
    lazy var bgImageView = UIImageView().then { (maker) in
        maker.contentMode = .scaleAspectFill
        maker.image = R.image.store_travel_case_header_bg()
        maker.clipsToBounds = true
    }
    
    lazy var textImageView = UIImageView().then { (maker) in
        maker.contentMode = .scaleAspectFill
        maker.image = R.image.store_travel_case_header_text()
    }
    
}
