//
//  SessionListHeaderView.swift
//  SISYPHE
//
//  Created by Somer.King on 2021/9/5.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEOCLegacy.CCColorCube
import let SiSYPHEBase.QWidthScreen
import Kingfisher
import SnapKit
import SwifterSwift
import UIKit


private let bottomRoundHeight: CGFloat = 58  // 底部圆角白色遮罩高度
class SessionListHeaderView: UIView {
    var tourActivityModal: TourActivityModel? {
        didSet {
            guard let tourModal = tourActivityModal else { return }
            let urlString = tourActivityModal?.imgUrl.addingPercentEncoding(
                withAllowedCharacters: .urlQueryAllowed)
            if let url = URL(string: urlString) {
                self.activityCoverImageView.kf.setImage(with: url, placeholder: R.image.store_goods_pld()) {
                    result in
                    switch result {
                    case .success(let imageResult):
                        guard
                            let backColor = CCColorCube().extractColors(
                                from: imageResult.image, flags: .init(rawValue: 5), count: 4
                            )?.first
                        else { return }
                        self.setupGradBackgroundColor(backColor: backColor)
                    default:
                        break
                    }
                }
            }
            sessionNameLabel.text = tourModal.tourActivityName
            briefLabel.text = tourModal.description
            briefLabel.si.lineHeight(24)
            
            citybottomView.isHidden = true
            
            if tourModal.renderingStyleEnum == .sameCity {
                citybottomView.isHidden = false
                cityLabel.text = "\(tourModal.activityInfoList.first?.areaCity ?? "")"
                guard let dateTime = tourModal.activityInfoList.first?.activityStartTime.dateTimeIOS15_4 else { return }
                timeLabel.text = "\(dateTime.si.stringIOS15_4(withFormat: "YYYY年MM月dd日"))（\(String.getWeekDayStr(weekday: dateTime.weekday))）"
            }
        }
    }
    
    // 封面图片
    lazy var activityCoverImageView = UIImageView().then { imageView in
        imageView.frame = CGRect(x: 20, y: 23, width: 112, height: 168)
        imageView.layer.shadowColor = UIColor.adapterColor("#000000", 0.3).cgColor
        imageView.layer.shadowOffset = CGSizeMake(0,2)
        imageView.layer.shadowRadius = 2
        imageView.layer.shadowOpacity = 1
        imageView.layer.cornerRadius = 4;
    }
    
    // 背景图片图片
    var backImageView = UIImageView()
    var topHeaderViewBackgoundColorType = 1
    // 活动名称
    lazy var sessionNameLabel = UILabel().then { label in
        label.font = .sBold16
        label.textColor = .white
        label.numberOfLines = 2
    }
    
    
    lazy var citybottomView = UIView().then { view in
        view.backgroundColor = .white
    }
    
    lazy var cityLabel = UILabel().then { label in
        label.font = .xMedium(16)
        label.textColor = .adapterColor("#333333")
        label.setContentHuggingPriority(.defaultHigh, for: .horizontal)
    }
    
    lazy var cityLineView = UIView().then { view in
        view.backgroundColor = .adapterColor("#7A7A7A")
    }
    
    lazy var timeLabel = UILabel().then { label in
        label.font = .xMedium(16)
        label.textColor = .adapterColor("#333333")
    }
    
    // 活动简介
    lazy var briefLabel = UILabel().then { label in
        label.font = .xRegular(14.fit)
        label.textColor = .adapterColor("#E4E4E4")
        label.numberOfLines = 2
    }
    
    // 底部圆角遮罩
    lazy var bottomRoundBackView = UIView().then { roundView in
        roundView.backgroundColor = .white
        roundView.frame = CGRect(x: 0, y: 150, width: QWidthScreen, height: bottomRoundHeight)
        roundView.si.roundCorners([.topLeft, .topRight], radius: 15)
    }
    
    func layoutView() {
        backImageView.image = R.image.session_list_top_back()
        self.addSubviews([
            self.backImageView, self.bottomRoundBackView, self.activityCoverImageView,
            self.sessionNameLabel, self.briefLabel, self.citybottomView,
        ])
        
        backImageView.snp.makeConstraints { make in
            make.edges.equalTo(self)
        }
        
        sessionNameLabel.snp.makeConstraints { make in
            make.top.equalTo(self).offset(26)
            make.left.equalTo(activityCoverImageView.snp.right).offset(20)
            make.right.equalTo(self).offset(-28)
        }
        
        briefLabel.snp.makeConstraints { make in
            make.top.equalTo(sessionNameLabel.snp.bottom).offset(8)
            make.left.equalTo(activityCoverImageView.snp.right).offset(20)
            make.right.equalTo(self).offset(-28)
        }
        
        bottomRoundBackView.snp.makeConstraints { make in
            make.left.right.bottom.equalTo(0)
            make.top.equalTo(150)
        }
        
        self.citybottomView.addSubviews([ self.timeLabel, self.cityLineView, self.cityLabel])
        self.citybottomView.snp.makeConstraints { make in
            make.left.right.bottom.equalTo(0)
            make.height.equalTo(40)
        }
        cityLabel.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.bottom.equalTo(-10)
        }
        
        cityLineView.snp.makeConstraints { make in
            make.left.equalTo(cityLabel.snp.right).offset(8)
            make.bottom.equalTo(-14)
            make.width.equalTo(1)
            make.height.equalTo(15)
        }
        
        timeLabel.snp.makeConstraints { make in
            make.left.equalTo(cityLineView.snp.right).offset(8)
            make.right.equalTo(-16)
            make.bottom.equalTo(-10)
        }
    }
    
    // 设置背景颜色
    func setupGradBackgroundColor(backColor: UIColor) {
        // 获取hue
        var h: CGFloat = 0
        var s: CGFloat = 0
        var b: CGFloat = 0
        var a: CGFloat = 0
        backColor.getHue(&h, saturation: &s, brightness: &b, alpha: &a)
        
        var startColor = ""
        var endColor = ""
        switch h * 360 {
        case 0.0...15.0, 331.0...360.0:
            startColor = "#2E0101"
            endColor = "#472102"
            break
        case 16.0...55.0:
            startColor = "#32220B"
            endColor = "#574400"
            self.topHeaderViewBackgoundColorType = 2
            break
        case 56.0...170.0:
            startColor = "#1D2900"
            endColor = "#021400"
            self.topHeaderViewBackgoundColorType = 3
            break
        case 171.0...225.0:
            startColor = "#001C24"
            endColor = "#13001F"
            self.topHeaderViewBackgoundColorType = 4
            break
        case 226.0...330.0:
            startColor = "#13001F"
            endColor = "#000000"
            self.topHeaderViewBackgoundColorType = 5
            break
        default:
            break
        }
        // 创建渐变背景
        let gradientLayer = CAGradientLayer()
        gradientLayer.frame = bounds
        gradientLayer.colors = [
            UIColor.adapterColor(startColor).cgColor, UIColor.adapterColor(endColor).cgColor,
        ]
        let arr = [0.2, 1.0]
        gradientLayer.locations = arr as [NSNumber]?
        gradientLayer.startPoint = CGPoint(x: 0, y: 0)
        gradientLayer.endPoint = CGPoint(x: 1, y: 1)
        
        layer.insertSublayer(gradientLayer, at: 0)
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        //        backgroundColor = .blue
        layoutView()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
