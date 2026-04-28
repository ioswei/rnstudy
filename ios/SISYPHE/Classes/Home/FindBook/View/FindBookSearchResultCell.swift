//
//  FindBookSearchResultCell.swift
//  SISYPHE
//
//  Created by sy.best on 2023/5/5.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QWidthScreen
import UIKit


class FindBookSearchResultCell: UICollectionViewCell {

    var model: GoodsResultModel = GoodsResultModel()

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }

    required init?(coder: NSCoder) {
        super.init(coder: coder)
    }

    func viewLayout() {
        contentView.addSubview(self.containerView)
        self.containerView.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
        }

        self.containerView.addSubview(self.coverImageView)
        self.coverImageView.snp.makeConstraints { (maker) in
            maker.leading.equalToSuperview().offset(16)
            maker.centerY.equalToSuperview()
            maker.size.equalTo(CGSize(width: 66, height: 99))
        }
        
        self.containerView.addSubview(self.locationBtn)
        self.locationBtn.snp.makeConstraints { make in
            make.width.equalTo(64)
            make.height.equalTo(28)
            make.right.equalTo(-16)
            make.centerY.equalTo(self.coverImageView.snp.centerY)
        }

        self.containerView.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.coverImageView.snp.right).offset(12)
            maker.trailing.equalToSuperview().offset(-92)
            maker.top.equalTo(self.coverImageView.snp.top)
        }

        self.containerView.addSubview(self.authorLabel)
        self.authorLabel.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(self.titleLabel)
            maker.top.equalTo(self.titleLabel.snp.bottom).offset(4)
        }
        
        self.containerView.addSubview(self.locationTitleLabel)
        self.locationTitleLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.authorLabel)
            maker.bottom.equalTo(self.coverImageView.snp.bottom)
        }
        
        self.containerView.addSubview(self.locationLabel)
        self.locationLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.locationTitleLabel.snp.right).offset(4)
            maker.right.equalTo(-16)
            maker.bottom.equalTo(self.coverImageView.snp.bottom)
        }
    }
    
    func config(model: GoodsResultModel) {
        if (ShareData.instance.stationCode.count > 0 && ShareData.instance.toolBarStyle == .concept) || ShareData.instance.isContainsMap {
            self.locationLabel.isHidden = false
            self.locationTitleLabel.isHidden = false
        } else {
            self.locationLabel.isHidden = true
            self.locationTitleLabel.isHidden = true
        }
        
        self.model = model
        if model.spuType == 1 || model.spuType == 4{
            self.coverImageView.exp_loadImagePath(path: model.appImgUrl, placeholder: R.image.store_goods_pld())
        } else {
            self.coverImageView.exp_loadImagePath(path: model.appImgUrl)
        }
        
        if model.spuType == 3 {
            // 文创
            self.coverImageView.snp.remakeConstraints { (maker) in
                maker.leading.equalToSuperview().offset(16)
                maker.centerY.equalToSuperview()
                maker.size.equalTo(CGSize(width: 66, height: 66))
            }
            
            self.locationLabel.snp.remakeConstraints { (maker) in
                maker.left.equalTo(self.locationTitleLabel.snp.right).offset(4)
                maker.right.equalTo(self.titleLabel)
                maker.bottom.equalTo(self.coverImageView.snp.bottom)
            }
        } else {
            self.coverImageView.snp.remakeConstraints { (maker) in
                maker.leading.equalToSuperview().offset(16)
                maker.centerY.equalToSuperview()
                maker.size.equalTo(CGSize(width: 66, height: 99))
                }
            
            self.locationLabel.snp.remakeConstraints { (maker) in
                maker.left.equalTo(self.locationTitleLabel.snp.right).offset(4)
                maker.right.equalTo(-16)
                maker.bottom.equalTo(self.coverImageView.snp.bottom)
            }
        }
        
        
        self.titleLabel.text = model.appShowName
        if let stationsModel = model.stationsDTO {
            if stationsModel.displayProps.count > 0 && !stationsModel.zoneName.hasPrefix("暂无") {
                if stationsModel.zoneName.count > 0 {
                    self.locationLabel.text = "\(stationsModel.zoneName)\(".")\(stationsModel.displayProps.joined(separator: ","))"
                } else {
                    self.locationLabel.text = "\(stationsModel.displayProps.joined(separator: ","))"
                }

            } else {
                if stationsModel.zoneName.isEmpty || stationsModel.zoneName == "暂无落位信息，请咨询店内工作人员" {
                    self.locationLabel.text = "暂无落位信息，请咨询店内工作人员"
                } else {
                    self.locationLabel.text = stationsModel.zoneName
                }
            }
        } else {
            self.locationLabel.text = "暂无落位信息，请咨询店内工作人员"
        }
        if model.spuType == 1 || model.spuType == 4{
            // 书类商品
            self.authorLabel.text = "\(model.authorDisplayText)｜\(model.pressInfo?.pressName ?? (model.pressName ?? ""))"
        } else {
            // 非书商品
            self.authorLabel.text = ""
        }
    }
    
    // MARK: Properties

    lazy var containerView = UIView().then { (view) in
        view.backgroundColor = .white
        view.layer.cornerRadius = 8
    }

    lazy var coverImageView = ImageShadowBaseView().then { shadowBaseView in
        shadowBaseView.style = ImageShadowBaseViewStyle.high.shadowLayerType
    }

    lazy var titleLabel = UILabel().then { (label) in
        label.text = "欧洲音乐文化如何起源的我怎么知道你自己看"
        label.textColor = .xBlack(0.9)
        label.font = .sBold(14).fit
        label.numberOfLines = 2
    }

    lazy var authorLabel = UILabel().then { (label) in
        label.text = "[英]柯律格"
        label.textColor = .x7A7A7A
        label.font = .sRegular(12)
    }
    
    
    lazy var locationBtn = UIButton().then { (button) in
        button.backgroundColor = .adapterColor("#046626")
        button.setTitle("查看位置", for: .normal)
        button.titleLabel?.font = UIFont.xMedium(12)
        button.setTitleColor(UIColor.white, for: .normal)
        button.isUserInteractionEnabled = false
        button.si.viewRadius(14)
    }

    lazy var locationTitleLabel = UILabel().then { (label) in
        label.text = "陈列位置："
        label.textColor = .adapterColor("#046626")
        label.font = .xMedium(12)
        label.setContentHuggingPriority(.defaultHigh, for: .horizontal)
    }
    
    lazy var locationLabel = UILabel().then { (label) in
        label.textColor = .adapterColor("#7A7A7A")
        label.font = .xRegular(12)
        label.setContentCompressionResistancePriority(.defaultLow, for: .horizontal)
    }

    class func cellSize(goodsModel: GoodsResultModel?) -> CGSize {
        var height = 116.0
        if let goodsModel = goodsModel {
            if goodsModel.spuType == 3 {
                // 文创
                height = 116.9 - 33.0
            }
        }
        return CGSize(width: QWidthScreen, height: height)
    }
}

