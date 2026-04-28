//
//  IntegralActivityWinEntityCell.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/7/18.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit


class IntegralActivityWinEntityCell: UITableViewCell {
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.backgroundColor = .clear
       
        contentView.addSubview(titleLabel)
        contentView.addSubview(prizeImgView)
        contentView.addSubview(infoLabel)
        contentView.addSubview(lineImgView)
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func config(_ model: LotteryDrawListModel) {
        prizeImgView.si.loadImagePath(path: model.imgUrl, placeholder: R.image.prizePoolGoods_Placeholder(), true)
        titleLabel.text = model.name
        infoLabel.text = model.hitShow
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        
        titleLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(20)
            make.right.equalToSuperview().offset(-20)
            make.top.equalToSuperview().offset(20)
        }
        
        prizeImgView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(titleLabel.snp.bottom)
            make.width.height.equalTo(168)
        }
        
        infoLabel.snp.makeConstraints { make in
            make.top.equalTo(prizeImgView.snp.bottom).offset(10)
            make.centerX.equalToSuperview()
        }
        
        lineImgView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(infoLabel.snp.bottom).offset(20)
            make.left.equalToSuperview().offset(20)
        }
    }
    
    private let titleLabel: UILabel = {
        let label = UILabel()
        label.font = .xMedium(16.fit)
        label.textColor = .x046626
        label.textAlignment = .center
        return label
    }()
    
    private let prizeImgView: UIImageView = {
        let imgView = UIImageView()
        return imgView
    }()
    
    private let infoLabel: UILabel = {
        let label = UILabel()
        label.backgroundColor = UIColor.init(patternImage: R.image.msgBg()!)
        label.font = .sBold(13.fit)
        label.textColor = UIColor.adapterColor("#532F00")
        label.textAlignment = .center
        return label
    }()
    
    private let lineImgView: UIImageView = {
        let imgView = UIImageView()
        imgView.image = R.image.dottedLine()
        return imgView
    }()

}
