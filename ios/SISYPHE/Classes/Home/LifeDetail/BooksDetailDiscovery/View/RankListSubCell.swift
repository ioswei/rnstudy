//
//  RankListSubCell.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2023/1/29.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class RankListSubCell: UICollectionViewCell {
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        
        contentView.backgroundColor = .xF0F0F0
        contentView.layer.cornerRadius = 4
        contentView.layer.masksToBounds = true
        
        contentView.addSubview(shadowView)
        shadowView.addSubview(icon)
        contentView.addSubview(bookTitleLabel)
        contentView.addSubview(infoLabel)
        
        setUI()
    }
    
    func configData(data: ArticleListModel) {
        icon.loadImagePath(path: data.showImgDTO.listImg, placeholder: R.image.store_goods_pld(), true)
        bookTitleLabel.text = data.title
        infoLabel.text = data.description
    }
    
    func setUI() {
        shadowView.snp.makeConstraints { make in
            make.width.equalTo(68)
            make.height.equalTo(68)
            make.left.equalToSuperview().offset(12)
            make.centerY.equalToSuperview()
        }
        
        icon.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        bookTitleLabel.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(23)
            make.left.equalTo(shadowView.snp.right).offset(12)
            make.right.equalToSuperview().offset(-24)
        }
        
        infoLabel.snp.makeConstraints { make in
            make.top.equalTo(bookTitleLabel.snp.bottom).offset(5)
            make.left.equalTo(shadowView.snp.right).offset(12)
            make.right.equalToSuperview().offset(-24)
        }
    }
    
    // MARK: - 控件
    private let shadowView: UIView = {
        let view = UIView()
        view.layer.cornerRadius = 3
        view.layer.shadowRadius = 5
        view.layer.shadowOffset = CGSize(width: 0, height: 3)
        view.backgroundColor = .adapterColor("#7A7A7A", 0.1)
        return view
    }()
    
    private let icon: ImageShadowBaseView = {
        let icon = ImageShadowBaseView()
        icon.style = .low
        return icon
    }()
    
    private let bookTitleLabel: UILabel = {
        let label = UILabel()
        label.text = "2022人文休闲畅销榜TOP 100"
        label.font = .sBold(14)
        label.textColor = .black
        label.numberOfLines = 1
        label.lineBreakMode = .byTruncatingTail
        return label
    }()
    
    private let infoLabel: UILabel = {
        let label = UILabel()
        label.text = "本书排行：No.3"
        label.font = .xRegular(12)
        label.textColor = .x7A7A7A
        label.numberOfLines = 1
        return label
    }()
}
