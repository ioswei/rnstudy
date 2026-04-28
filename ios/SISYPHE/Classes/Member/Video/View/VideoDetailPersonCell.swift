//
//  VideoDetailPersonCell.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/8/22.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SiSYPHEUrlRoutes

class VideoDetailPersonCell: UITableViewCell {
    
    static let cellHeight = 120 + 3
    
    var authorId = ""
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.backgroundColor = .white
        
        contentView.clipsToBounds = false
        self.clipsToBounds = false
    
        contentView.addSubview(whiteBgView)
        contentView.addSubview(headIconBgView)
        headIconBgView.addSubview(headIcon)
        whiteBgView.addSubview(nameLabel)
        whiteBgView.addSubview(infoLabel)
        whiteBgView.addSubview(moreBtn)
    }
    
    func configData(model: VideoPerson) {
        headIcon.si.loadImagePath(path: model.personageImgUrl, placeholder: R.image.prizePoolGoods_Placeholder(), true)
        nameLabel.text = model.personageName
        infoLabel.text = model.describe
        // 人物类型：1站内作者 2嘉宾
        if model.personageType == "1" {
            moreBtn.isHidden = false
        } else {
            moreBtn.isHidden = true
        }
        authorId = model.personageId
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        
        whiteBgView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(49)
            make.right.equalToSuperview().offset(-16)
//            make.centerY.equalToSuperview()
//            make.top.equalToSuperview().offset(4)
            make.top.equalToSuperview()
            make.bottom.equalToSuperview().offset(-12)
        }
        
        headIconBgView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.width.height.equalTo(72)
            make.centerY.equalToSuperview()
        }
        
        headIcon.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        moreBtn.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-12)
            make.top.equalTo(15)
        }
        moreBtn.si.imagePosition(at: .right, space: 2)
        
        nameLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(50)
            make.top.equalToSuperview().offset(14)
            make.right.equalTo(moreBtn.snp.left).offset(-1)
        }
        
        infoLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(50)
            make.top.equalTo(nameLabel.snp.bottom).offset(4)
            make.right.equalToSuperview().offset(-12)
        }

    }
    
    @objc func moreEvents() {
        routeToURL(SiSYPHEURLPathMap.routeAuthorDetail.rawValue, ["authorCode": authorId])
    }
    
    //MARK: 控件
    private lazy var headIconBgView: UIView = {
        let view = UIView()
        view.backgroundColor = .white
        view.si.addShadowRoundCorner(ofColor: .adapterColor("#A3A3A3"), radius: 8, corner: 36, offset: CGSize(width: 0, height: 2), opacity: 0.15)
        return view
    }()
    
    private let headIcon: UIImageView = {
        let imgView = UIImageView()
        imgView.image = R.image.activityListicon()
        imgView.layer.cornerRadius = 36
        imgView.layer.masksToBounds = true
        return imgView
    }()
    
    private lazy var whiteBgView: UIView = {
        let view = UIView()
        view.backgroundColor = UIColor.adapterColor("#F7F7F7")
        view.cornerRadius = 8.0
        return view
    }()
    
    private let nameLabel: UILabel = {
        let label = UILabel()
        label.font = .xMedium(14)
        label.textColor = .black
        label.text = "李俊杰"
        return label
    }()
    
    private let infoLabel: UILabel = {
        let label = UILabel()
        label.font = .xLight(14)
        label.textColor = .adapterColor("#7A7A7A")
        label.lineBreakMode = .byTruncatingTail
        label.text = "著名作家，代表作《我的加班周末》，这里是对他的简介，在后台自己配置的"
        label.numberOfLines = 3
        return label
    }()
 
    // 了解更多 按钮
    private lazy var moreBtn: UIButton = {
        let btn = UIButton()
        btn.setTitle("了解更多", for: .normal)
        btn.setTitleColor(.x999999, for: .normal)
        btn.setImage(R.image.videoDetail_grayArrow(), for: .normal)
        btn.titleLabel?.font = .xRegular(12)
        btn.addTarget(self, action: #selector(moreEvents), for: .touchUpInside)
        return btn
    }()
}

