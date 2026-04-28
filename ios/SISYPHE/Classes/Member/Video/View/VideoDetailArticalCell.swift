//
//  VideoDetailArticalCell.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/8/22.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit


class VideoDetailArticalCell: UITableViewCell {
    
    static let cellHeight = 136
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.backgroundColor = .white
    
        contentView.addSubview(bookIcon)
        contentView.addSubview(shadowIcon)
        bookIcon.addSubview(countLabel)
        contentView.addSubview(titleLabel)
        contentView.addSubview(infoLabel)
    }
    
    func configData(model: MoreRecommendArticle) {
        bookIcon.si.loadBookImagePath(path: model.img, placeholder: R.image.store_goods_pld(), true)
        countLabel.text = "  " + model.goodsCount + " 本  "
        titleLabel.text = model.title
        infoLabel.text = model.description
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        
        bookIcon.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.top.equalToSuperview()
            make.width.equalTo(80)
            make.height.equalTo(121)
        }
        
        shadowIcon.snp.makeConstraints { make in
            make.left.equalTo(bookIcon.snp.right)
            make.top.bottom.equalTo(bookIcon)
            make.width.equalTo(6)
        }
        
        countLabel.snp.makeConstraints { make in
            make.left.equalTo(bookIcon.snp.left).offset(4)
            make.bottom.equalTo(bookIcon.snp.bottom).offset(-4)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(bookIcon.snp.right).offset(18)
            make.top.equalTo(bookIcon.snp.top)
            make.right.equalToSuperview().offset(-16)
        }
        
        infoLabel.snp.makeConstraints { make in
            make.left.equalTo(titleLabel.snp.left)
            make.top.equalTo(titleLabel.snp.bottom).offset(6)
            make.right.equalToSuperview().offset(-16)
        }
    }
    
    //MARK: 控件
    private let bookIcon: ImageCommodityView = {
        let imgView = ImageCommodityView()
        imgView.image = R.image.activityListicon()
        imgView.layer.cornerRadius = 2
        imgView.layer.masksToBounds = true
        return imgView
    }()
    
    private let shadowIcon: UIImageView = {
        let imgView = UIImageView()
        imgView.image = R.image.book_bord_frame()
        imgView.contentMode = .scaleAspectFill
        return imgView
    }()
    
    private let titleLabel: UILabel = {
        let label = UILabel()
        label.font = .sBold(14)
        label.textColor = .black
        label.lineBreakMode = .byTruncatingTail
        label.numberOfLines = 2
        return label
    }()
    
    private let infoLabel: UILabel = {
        let label = UILabel()
        label.font = .xLight(12)
        label.textColor = .x7A7A7A
        label.lineBreakMode = .byTruncatingTail
        label.numberOfLines = 2
        return label
    }()
    
    private let countLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(10)
        label.textColor = .white
        label.backgroundColor = UIColor(red: 0, green: 0, blue: 0, alpha: 0.5)
        label.layer.cornerRadius = 2
        label.layer.masksToBounds = true
        return label
    }()
}
