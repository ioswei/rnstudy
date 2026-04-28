//
//  AwardItemView.swift
//  SISYPHE
//
//  Created by awl on 2023/3/23.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SnapKit


class AwardItemView: UIView {

    // MARK: - Lifecycle
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .clear
        viewLayout()
    }

    override func layoutSubviews() {
        super.layoutSubviews()
    }

    required init?(coder aDecoder: NSCoder) {
        super.init(coder: aDecoder)
    }
    
    // 88 + 28 + 24
    static let itemSize: CGSize = CGSize(width: 88, height: 140)
    
    var model = AwardDetailModel() {
        didSet {
            
            if model.more {
                titleLabel.text = "敬请期待"
                imageView.image = R.image.award_list_more()
            } else {
                titleLabel.text = model.badgeName
                if model.light {
                    imageView.si.loadImagePath(path: model.badgeImage)
                } else {
                    imageView.si.loadImagePath(path: model.closeBadgeImage)
                }
            }

        }
    }

    func viewLayout() {
        self.addSubviews([imageView, titleLabel])
        imageView.snp.makeConstraints { make in
            make.width.height.equalTo(AwardItemView.itemSize.width)
            make.centerX.top.equalToSuperview()
        }
        
        titleLabel.snp.makeConstraints { make in
            make.top.equalTo(imageView.snp.bottom).offset(8)
            make.left.right.equalToSuperview()
        }

    }

    // MARK: - Getter
    
    lazy var imageView = UIImageView(image: R.image.icon())
    
    lazy var titleLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(14)
        view.textColor = .black
        view.numberOfLines = 2
        view.textAlignment = .center
        return view
    }()
    

}
