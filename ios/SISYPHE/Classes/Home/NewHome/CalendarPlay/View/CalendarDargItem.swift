//
//  CalendarDargItem.swift
//  SISYPHE
//
//  Created by awl on 2023/12/6.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit


class CalendarDargItem: UICollectionViewCell {
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }

    required init?(coder: NSCoder) {
        super.init(coder: coder)
        self.viewLayout()
    }

    func viewLayout() {
        self.coverImageView.backgroundColor = .clear
        self.contentView.backgroundColor = UIColor.white
        self.contentView.addSubview(coverImageView)
        self.contentView.cornerRadius = 3.0
        self.contentView.layer.borderColor = UIColor.adapterColor("#E6E6E6").cgColor
        self.contentView.layer.borderWidth = 0.5
        self.coverImageView.snp.makeConstraints { (maker) in
            maker.width.equalTo(68)
            maker.height.equalTo(68)
            maker.centerX.equalToSuperview()
            maker.top.equalTo(4)
        }

        self.contentView.addSubview(titleLabel)
        self.titleLabel.snp.makeConstraints { (maker) in
            maker.leading.trailing.equalToSuperview()
            maker.top.equalTo(self.coverImageView.snp.bottom).offset(4)
        }
    }

    class func cellSize() -> CGSize {
        return CGSize(width: 76.0, height: 100.0)
    }
    
    static let lineMargin: CGFloat = 8

    // MARK: Properties
    lazy var coverImageView = UIImageView().then { (imageView) in
        imageView.cornerRadius = 3.0
        imageView.isUserInteractionEnabled = true
    }

    lazy var titleLabel = UILabel().then { (label) in
        label.font = .xRegular(12)
        label.textColor = UIColor.adapterColor("#7A7A7A")
        label.text = "11.1"
        label.textAlignment = .center
    }

    var model = CalendarFindRecordsModel() {
        didSet {
            self.coverImageView.si.loadImagePath(path: model.shengxiaoUrl, placeholder: R.image.store_goods_pld(), true)
            self.titleLabel.text = model.litUpTime
        }
    }
}
