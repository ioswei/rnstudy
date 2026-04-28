//
//  StoreGoodsListCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/3/17.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import UIKit


let WillWinStationCode = "HDQB01"
let WillWinCategoryCodeWW = "WW"
let WillWinCategoryCodeHDQB = "HDQB0101"
let ConventionalCategoryCodeBR = "BR"
let ConventionalCategoryCodeA1 = "A1"
class StoreGoodsListCell: UICollectionViewCell {
    
    var addToCartClosure: ((StoreGoodsListCell) -> Void)?
    var model: GoodsResultModel = GoodsResultModel()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
        
        ///查看位置点击回调
        locationView.didTapBlock = { [weak self] in
            self?.pushToMapView()
        }
        
    }
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
    }
    
    func viewLayout() {
        contentView.addSubview(self.containerView)
        
        self.containerView.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
        }
        
        self.containerView.addSubview(self.goodsView)
        self.goodsView.snp.makeConstraints { (maker) in
            maker.left.equalTo(12)
            maker.right.equalTo(-12)
            maker.top.equalTo(12)
        }
        
        self.containerView.addSubview(self.locationView)
        self.locationView.snp.makeConstraints { (maker) in
            maker.left.equalTo(12)
            maker.right.equalTo(-12)
            maker.top.equalTo(goodsView.snp.bottom).offset(12)
            maker.bottom.equalToSuperview().offset(-12)
        }
        self.goodsView.cartClosure = {[weak self] in
            guard let self = self else { return }
            self.addToCartClosure?(self)
        }
    }
    
    func config(model: GoodsResultModel) {
        self.model = model
        
        self.goodsView.config(model: model)
        
        if (ShareData.instance.stationCode.count > 0 && ShareData.instance.toolBarStyle == .concept) || ShareData.instance.isContainsMap {
            self.locationView.isUserInteractionEnabled = true
            self.locationView.locationTextIMG.isHidden = false
        } else {
            self.locationView.isUserInteractionEnabled = false
            self.locationView.locationTextIMG.isHidden = true
        }
        if let stationsModel = model.stationsDTO {
            if stationsModel.displayProps.count > 0 && !stationsModel.zoneName.hasPrefix("暂无") {
                if stationsModel.zoneName.count > 0 {
                    self.locationView.desLabel.text = "\(stationsModel.zoneName)\(".")\(stationsModel.displayProps.joined(separator: ","))"
                } else {
                    self.locationView.desLabel.text = "\(stationsModel.displayProps.joined(separator: ","))"
                }
                
            } else {
                if stationsModel.zoneName.isEmpty {
                    self.locationView.desLabel.text = "暂无落位信息，请咨询店内工作人员"
                } else {
                    self.locationView.desLabel.text = stationsModel.zoneName
                }
            }
        } else {
            self.locationView.desLabel.text = "暂无落位信息，请咨询店内工作人员"
        }
        self.locationView.desLabel.si.lineHeight(22, .justified, lineBreakMode: .byCharWrapping)
    }
    
    ///点击查看位置 跳转门店地图
    func pushToMapView() {
        VSMapViewModel.getMapPointNet(spuCode: self.model.spuCode, stationCode: ShareData.instance.stationCode) { model in
            // 跳转到店内找书界面，并且展示书籍信息
            FindBookViewController.gotoFindBookViewControllerWithBookInfo(posionModel: model)
        }
        
    }
    
    // MARK: Properties
    
    lazy var containerView = UIView().then { (view) in
        view.backgroundColor = .white
        view.layer.cornerRadius = 8
    }
    
    lazy var goodsView = GoodsListContainerView().then { (view) in
        //        //镜像店铺不展示
        //        view.activityDisplayAndAdvanceLableView.isShowAdvanceBuy = false
    }
    
    lazy var locationView = StoreInLocationView()
    
    class func cellSize(goodsModel: GoodsResultModel?) -> CGSize {
        let offset:CGFloat = ( goodsModel?.spuType == 1 || goodsModel?.spuType == 4) ? 0 : 41
        if let stationsModel = goodsModel?.stationsDTO {
            var areaText = ""
            if stationsModel.displayProps.count > 0 && !stationsModel.zoneName.hasPrefix("暂无") {
                if stationsModel.zoneName.count > 0 {
                    areaText = stationsModel.zoneName + "." +  stationsModel.displayProps.joined(separator: ",")
                } else {
                    areaText = stationsModel.displayProps.joined(separator: ",")
                }
                
            } else {
                areaText = stationsModel.zoneName
            }
            let height = areaText.si.heightForComment(font: .xRegular(12), width: QWidthScreen-140)
            if height >= 20 {
                return CGSize(width: QWidthScreen - 32, height: 218 - offset )
            } else {
                return CGSize(width: QWidthScreen - 32, height: 193 - offset)
            }
        } else {
            return CGSize(width: QWidthScreen - 32, height: 193 - offset)
        }
    }
}

