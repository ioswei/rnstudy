//
//  CalendarCouponContentView.swift
//  SISYPHE
//
//  Created by awl on 2023/11/30.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import let SiSYPHEBase.QHeightScreen
import typealias SiSYPHEBase.Function
import UIKit
import SnapKit
import Then


enum CalendarCouponType: Int, HandyJSONEnum {
    /// 劵
    case coupon = 2
    /// 积分
    case integral = 1
    /// 活动入场劵
    case activity = 3
    
    case none = 0
}


class CalendarCouponContentView: UIScrollView {

    // MARK: - Lifecycle
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .white
        self.contentSize = CGSize(width: 320, height: 0)
    }
    
    static let contentWidth: CGFloat = 311

    override func layoutSubviews() {
        super.layoutSubviews()
    }

    required init?(coder aDecoder: NSCoder) {
        super.init(coder: aDecoder)
    }
    
    var refreshBlock: Function?
    
    lazy var maxHeight:CGFloat = QHeightScreen * 0.58
    lazy var contentHeight:CGFloat = 0
    lazy var viewHeight:CGFloat = 0
    lazy var miniHeight:CGFloat = 90
    
    lazy var contentWidth:CGFloat = CalendarCouponAlertView.ratioWidth - 48
    
    lazy var isMixture:Bool = false
    
    let elementH: CGFloat = 74
    
    var model = NCCouponModel()
    
    func layoutSubContent(model: NCCouponModel) {
        self.model = model
        let type = model.rewardType
        contentHeight = 0.0
        if model.rewardType == .coupon {
            
            if model.rewardImgUrl.count > 0 {
                self.handlyDynamicImage(url: model.rewardImgUrl)
                return
            }
            
            let marginY: CGFloat = 16
            let itemHeight: CGFloat = elementH
            let modelArray = model.applyCouponResponseDTOS
//            modelArray.append(ApplyCouponResponseDTOSModel())

            for (index, item) in modelArray.enumerated() {
                let couponView = CalenedarCouponView()
                self.addSubview(couponView)

                couponView.couponActivityModel = item
                
                let itemViewY = index == 0 ? 0 : (itemHeight + marginY) * CGFloat(index)
                
                couponView.snp.makeConstraints { make in
                    make.top.equalTo(itemViewY)
                    make.left.equalTo(24)
                    make.width.equalTo(self.contentWidth)
                    make.height.equalTo(itemHeight)
                }
                
            }

            let maxY = itemHeight * CGFloat(modelArray.count) + marginY * CGFloat((modelArray.count - 1))

            contentHeight = maxY
            self.handlyMixUI()

        } else if type == .integral {

            let imageView = UIImageView()
            if model.rewardImgUrl.count > 0 {
                imageView.kf.setImage(with: URL(string: model.rewardImgUrl)) { result in
                    switch result {
                    case let .success(imageResult):
                        imageView.image = imageResult.image
                    default:
                        break
                    }

                }
            } else {
                imageView.image = R.image.calendar_coupon_integal()
            }

            self.addSubview(imageView)
            imageView.snp.makeConstraints { make in
                make.top.equalTo(0)
                make.centerX.equalToSuperview()
                make.width.height.equalTo(elementH)
            }
            
            contentHeight = elementH
            self.handlyMixUI()
        } else if type == .activity {
            let urlString = model.rewardImgUrl.count > 0 ? model.rewardImgUrl : model.imageTextModel.handlyImage
            self.handlyDynamicImage(url: urlString)

        } else {
            self.handlyMixUI()
        }
    }
    
    func handlyDynamicImage(url: String) {
        let imageView = UIImageView()
        self.addSubview(imageView)
        var urlString = url
        if urlString.containsChineseCharacters {
            urlString = urlString.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed) ?? ""
        }

        imageView.kf.setImage(with: URL(string: urlString)) { [weak self] result in
            guard let self = self else { return }

            switch result {
            case let .success(imageResult):
                let size = imageResult.image.size
                contentHeight = size.height * (CalendarCouponContentView.contentWidth-48) / size.width
                
                imageView.image = imageResult.image
                imageView.snp.makeConstraints { make in
                    make.top.equalTo(0)
                    make.left.equalTo(24)
                    make.width.equalTo(self.contentWidth)
                    make.height.equalTo(self.contentHeight)
                }

                self.handlyMixUI()
            default:
                break
            }
        }
    }
    
    func handlyMixDynamicImage(url: String, top: CGFloat) {
        let imageView = UIImageView()
        self.addSubview(imageView)
        var urlString = url
        if urlString.containsChineseCharacters {
            urlString = urlString.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed) ?? ""
        }

        imageView.kf.setImage(with: URL(string: urlString)) { [weak self] result in
            guard let self = self else { return }

            switch result {
            case let .success(imageResult):
                let size = imageResult.image.size
                let imageHeight = size.height * (CalendarCouponContentView.contentWidth-48) / size.width
                
                imageView.image = imageResult.image
                imageView.snp.makeConstraints { make in
                    make.top.equalTo(top + 8)
                    make.left.equalTo(24)
                    make.width.equalTo(self.contentWidth)
                    make.height.equalTo(imageHeight)
                }
                
                contentHeight = (top + 8 + imageHeight + 16)
                
                self.refreshUI()

            default:
                break
            }
        }
    }
    
    func handlyMixUI() {
        if self.model.hasExtraWelfare == 1 {

            var lastHeight: CGFloat = contentHeight
            
            let addImage = UIImageView(image: R.image.calendar_coupon_add())
            let tipLable = UILabel.label( .xSemibold(12), textColor: UIColor.adapterColor("#333333"), text: "龙版阅历用户专属")
            self.addSubviews([addImage,tipLable])
            addImage.snp.makeConstraints { maker in
                maker.top.equalTo(lastHeight + 16)
                maker.width.height.equalTo(24)
                maker.centerX.equalToSuperview()
            }
            
            tipLable.snp.makeConstraints { make in
                make.top.equalTo(addImage.snp.bottom).offset(8)
                make.centerX.equalToSuperview()
            }
            if self.model.rewardType == .none {
                addImage.isHidden = true
                tipLable.isHidden = true
            }
            
            
            //16 + 24 + 8 + 12
            if self.model.rewardType != .none {
                lastHeight = lastHeight + 60
            }
            

            let mixView = CalenedarMixCouponView()
            
            if let extModel = model.welfareExtraResDto {
                
                if extModel.rewardImgUrl.count > 0 {
                    self.handlyMixDynamicImage(url: extModel.rewardImgUrl, top: lastHeight)
                    return
                }

                mixView.model = extModel
            }

            
            self.addSubview(mixView)
            mixView.snp.makeConstraints { make in
                make.top.equalTo(lastHeight + 10)
                make.left.equalTo(24)
                make.width.equalTo(self.contentWidth)
                make.height.equalTo(elementH)
            }
            contentHeight = (lastHeight + elementH + 14)
        }
        
        self.refreshUI()
    }
    
    func refreshUI() {
        viewHeight = contentHeight > maxHeight ? maxHeight : contentHeight
        self.layoutIfNeeded()
        self.refreshBlock?()
    }

}
