//
//  SIGoodsDetailLocationCell.swift
//  SISYPHE
//
//  Created by blank on 2024/10/15.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//
import protocol SiSYPHEBase.BaseCellDelegate
import SiSYPHEUIKit
import UIKit

protocol SIGoodsDetailLocationCellDelegate: BaseCellDelegate {
    
    /// 导航
    func navigation()
    
    /// 重新定位
    func location()
    
    /// 授权
    func authorize()
    
    /// 店内位置
    func storePosition()
    
    /// 更多门店
    func moreStores()
}

class SIGoodsDetailLocationCell: SIGoodsDetailBaseCell {
    
    var locationStatus: LocationManager.Status? {
        didSet {
            updateLocationStatus()
        }
    }
    
    var infoModel: [LifeNearStoreModel] = [] {
        didSet {
            if locationStatus != .located {
                return
            }
            if infoModel.count > 0 {
                if let model = infoModel.filter({ $0.stock}).first {
                    shopAddressLabel.isHidden = false
                    moreShopButton.isHidden = false
                    positionButton.isHidden = false
                    shopNameLabel.isHidden = false
                    shopMoreImgView.isHidden = false
                    navigationButton.isHidden = false
                    shopNameLabel.text = ""
                    shopAddressLabel.text = ""
                    shopNameLabel.text = model.showName
                    var distance = ""
                    if model.distance < 1.0 {
                        distance = String(format: "%.1fm", model.distance * 1000)
                    } else {
                        distance = String(format: "%.1f", model.distance) + "km"
                    }
                    shopAddressLabel.text = " · 距您 \(distance)"
                } else {
                    authorizeTipLabel.text = "附近门店暂无库存"
                    authorizeTipLabel.isHidden = false
                    shopAddressLabel.isHidden = true
                    moreShopButton.isHidden = true
                    positionButton.isHidden = true
                    shopNameLabel.isHidden = true
                    shopMoreImgView.isHidden = true
                    navigationButton.isHidden = true
                }
            } else {
                shopMoreImgView.isHidden = true
                navigationButton.isHidden = true
                shopAddressLabel.isHidden = true
                moreShopButton.isHidden = true
                positionButton.isHidden = true
                shopNameLabel.isHidden = true
                authorizeTipLabel.isHidden = false
                authorizeTipLabel.text = "暂无门店"
            }
        }
    }
    
    override var model: Any? {
        didSet {
            if let model = model as? SICardBaseModel {
                titleLabel.text = model.title
            }
        }
    }
    
    override var spuType: Int {
        didSet {
            positionButton.setTitle(spuType == 3 ? "店内文创位置" : "店内图书位置", for: .normal)
        }
    }
    
    private lazy var bgImageView: UIImageView = {
        let imageView = UIImageView(ossImageName: "goods_map_bg")
        return imageView
    }()
    
    private lazy var titleLabel: SILabel = {
        let label = SILabel.siLabel(UIFont.font_title_04_500(), textColor: .color_text_icon_black_1, text: "附近有货门店")
        return label
    }()
    
    private lazy var moreShopButton: SIButton = {
        let button = SIButton(type: .text, size: .S, customSpacing: SpacingMacro.spacing_xxs)
        button.append("更多门店", UIColor.color_text_icon_black_3, .normal)
        button.append(UIImage.kitIcon(.chevron_right).scaled(toWidth: 12.sfit)?.withTintColor(.color_text_icon_black_4) ?? UIImage.kitIcon(.chevron_right).withTintColor(.color_text_icon_black_4), .normal)
        button.addTarget(self, action: #selector(moreAction), for: .touchUpInside)
        return button
    }()
    
    private lazy var shopNameLabel: SILabel = {
        let label = SILabel.siLabel(UIFont.font_label_03_400(), textColor: .color_text_icon_black_2, text: "问闻书店（西西弗概念店）")
        label.setContentCompressionResistancePriority(.defaultLow, for: .horizontal)
        return label
    }()
    
    private lazy var shopAddressLabel: SILabel = {
        let label = SILabel.siLabel(UIFont.font_label_03_400(), textColor: .color_text_icon_black_2, text: "距您 99km")
        label.setContentCompressionResistancePriority(.required, for: .horizontal)
        return label
    }()
    
    private lazy var shopMoreImgView: UIImageView = {
        let imgView = UIImageView(image: UIImage.kitIcon(.chevron_right).scaled(toWidth: 12.sfit)?.withTintColor(.color_text_icon_black_4))
        return imgView
    }()
    
    
    private lazy var positionButton: NoHighlightButton = {
        let button = NoHighlightButton()
        button.setTitle("店内图书位置", for: .normal)
        button.setTitleColor(.color_text_icon_black_4, for: .normal)
        button.setImage(UIImage(named: "goods_detail_location_default")?.withTintColor(.color_text_icon_black_1), for: .normal)
        button.titleLabel?.font = .font_label_03_400()
        button.addTarget(self, action: #selector(positionAction), for: .touchUpInside)
        button.si.imagePosition(at: .left, space: SpacingMacro.spacing_xxs)
        button.addTarget(self, action: #selector(positionAction), for: .touchUpInside)
        button.setContentCompressionResistancePriority(.required, for: .horizontal)
        return button
    }()
    
    private lazy var navigationButton: UIButton = {
        let button = UIButton()
        button.addTarget(self, action: #selector(navigationAction), for: .touchUpInside)
        button.isHidden = true
        return button
    }()
    
    private lazy var authorizeButton: SITextButton = {
        let button = SITextButton(size: .M)
        button.setTitle("去授权", .normal)
        button.setImage(UIImage.kitIcon(.chevron_right).scaled(toWidth: 16.sfit)?.withTintColor(.color_text_icon_brand_primary) ?? UIImage.kitIcon(.chevron_right).withTintColor(.color_text_icon_brand_primary), .normal, .center)
        button.setColor(.color_text_icon_brand_primary, .normal)
        button.addTarget(self, action: #selector(authorizeAction), for: .touchUpInside)
        return button
    }()
    
    private lazy var authorizeTipLabel: SILabel = {
        let label = SILabel.siLabel(UIFont.font_label_03_400(), textColor: .color_text_icon_black_4, text: "您暂未授权位置信息，授权后将为您提供门店服务")
        label.setContentCompressionResistancePriority(.required, for: .horizontal)
        label.isHidden = true
        return label
    }()
    
    private lazy var locationButton: SITextButton = {
        let button = SITextButton(size: .M)
        button.setImage(UIImage.kitIcon(.refresh).scaled(toWidth: 16.sfit)?.withTintColor(.color_text_icon_brand_primary) ?? UIImage.kitIcon(.refresh).withTintColor(.color_text_icon_brand_primary), .normal, .leading)
        button.setTitle("重新定位", .normal, .center)
        button.setColor(.color_text_icon_brand_primary, .normal)
        button.addTarget(self, action: #selector(locationAction), for: .touchUpInside)
        return button
    }()
    
    private lazy var locationFailImageView: UIImageView = {
        let imageView = UIImageView()
        imageView.image = UIImage(named: "goods_location_fail")
        return imageView
    }()
    
    private lazy var locationFailLabel: SILabel = {
        let label = SILabel.siLabel(.font_label_03_400(), textColor: .color_text_icon_black_4, text: "定位失败")
        return label
    }()
    
    private weak var baseDelegate: SIGoodsDetailLocationCellDelegate? {
        delegate as? SIGoodsDetailLocationCellDelegate
    }
    
    override func viewLayout() {
        super.viewLayout()
        containerView.addSubviews([bgImageView, titleLabel, moreShopButton, shopNameLabel, shopAddressLabel, shopMoreImgView, positionButton, authorizeButton, authorizeTipLabel, locationButton, locationFailImageView, locationFailLabel])
        bgImageView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
            make.height.equalTo(70.sfit)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.left.top.equalTo(SpacingMacro.spacing_s)
        }
        
        authorizeButton.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.right.equalTo(-SpacingMacro.spacing_s)
        }
        
        authorizeTipLabel.snp.makeConstraints { make in
            make.left.centerY.equalTo(shopNameLabel)
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_s)
        }
        
        shopNameLabel.snp.makeConstraints { make in
            make.left.equalTo(titleLabel)
            make.top.equalTo(titleLabel.snp.bottom).offset(SpacingMacro.spacing_xs)
        }
        
        shopAddressLabel.snp.makeConstraints { make in
            make.left.equalTo(shopNameLabel.snp.right)
            make.centerY.equalTo(shopNameLabel)
        }
        
        shopMoreImgView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 12, height: 12).sfit)
            make.centerY.equalTo(shopAddressLabel)
            make.left.equalTo(shopAddressLabel.snp.right).offset(SpacingMacro.spacing_xxs)
            make.right.lessThanOrEqualTo(positionButton.snp.left).offset(-SpacingMacro.spacing_s)
        }
        
        positionButton.snp.makeConstraints { make in
            make.centerY.equalTo(shopAddressLabel)
            make.right.equalTo(moreShopButton.snp.right)
        }
        
        moreShopButton.snp.makeConstraints { make in
            make.centerY.equalTo(titleLabel)
            make.right.equalTo(-SpacingMacro.spacing_s)
        }
        
        locationButton.snp.makeConstraints { make in
            make.right.equalTo(-SpacingMacro.spacing_s)
            make.centerY.equalTo(titleLabel)
        }
        
        locationFailImageView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(titleLabel.snp.bottom)
        }
        
        locationStatus = .notDetermined
        
        containerView.addSubview(navigationButton)
        navigationButton.snp.makeConstraints { make in
            make.height.equalTo(18.sfit)
            make.top.equalTo(titleLabel.snp.bottom).offset(SpacingMacro.spacing_xs)
            make.left.equalTo(SpacingMacro.spacing_s)
            make.right.equalTo(-104.sfit)
        }
    }
    
    private func updateLocationStatus() {
        guard let locationStatus = locationStatus else {
            containerView.isHidden = true
            return
        }
        containerView.isHidden = false
        moreShopButton.isHidden = true
        shopNameLabel.isHidden = true
        positionButton.isHidden = true
        authorizeButton.isHidden = true
        authorizeTipLabel.isHidden = true
        bgImageView.isHidden = true
        shopAddressLabel.isHidden = true
        shopMoreImgView.isHidden = true
        navigationButton.isHidden = true
        locationButton.isHidden = true
        locationFailImageView.isHidden = true
        locationFailLabel.isHidden = true
        locationFailLabel.snp.removeConstraints()
        switch locationStatus {
        case .notDetermined,
                .unauthorized:
            bgImageView.isHidden = false
            authorizeButton.isHidden = false
            authorizeTipLabel.isHidden = false
        case .located,
                .locating:
            break
        case .failed:
            locationButton.isHidden = false
            locationFailImageView.isHidden = false
            locationFailLabel.isHidden = false
            locationFailLabel.snp.makeConstraints { make in
                make.centerX.equalToSuperview()
                make.top.equalTo(locationFailImageView.snp.bottom)
                make.bottom.equalTo(-SpacingMacro.spacing_s)
            }
            bgImageView.snp.updateConstraints { make in
                make.height.equalTo(134.sfit)
            }
        }
    }
    
    @objc private func moreAction() {
        self.baseDelegate?.moreStores()
    }
    
    @objc private func locationAction() {
        self.baseDelegate?.location()
    }
    
    @objc private func authorizeAction() {
        self.baseDelegate?.authorize()
    }
    
    @objc private func positionAction() {
        self.baseDelegate?.storePosition()
    }
    
    @objc private func navigationAction() {
        self.baseDelegate?.navigation()
    }
    
    
}
