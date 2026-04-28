//
//  NotesFlowShareView.swift
//  SISYPHE
//
//  Created by awl on 2024/1/3.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import Then
import SnapKit


class NotesFlowShareView: UIView {

    static let height: CGFloat = 750.fit
    
    // MARK: - Setter
    var shareModel: ShareModel = ShareModel() {
        didSet {
            self.shareDateStr = shareModel.shareUrl ?? ""
            
            let gender = PersonalInfo.instance.genderType
            let avatarPlaceholder = gender == .female ? R.image.pld_avatar_female() : R.image.pld_avatar_male()
            avatarImageView.si.loadImagePath(path: PersonalInfo.instance.avatarUrl, placeholder: avatarPlaceholder)
            nameLabel.text = "\(PersonalInfo.instance.name)"
            
            let flowModel = shareModel.note01FlowModel ?? Note01FlowShareModel()
            if flowModel.status == .CANCEL { //购买成功
                adressLabel.text = "在 \(flowModel.stationName)购买成功"
                stateImageView.image = R.image.notes_flow_buy()
                
            } else {
                adressLabel.text = "在 \(flowModel.stationName)预约成功"
                stateImageView.image = R.image.notes_flow_apply()
            }

            titleLable.text = flowModel.productName
            infoImageView.si.loadImagePath(path: flowModel.productImg)
            infoLabel.text = flowModel.productDesc
        }
    }
    
    var shareDateStr: String? {
        didSet {
            if var shareDate = shareDateStr, shareDate.count > 0 {
                shareDate += "?from=detail"
                shareDate =  shareDate.removingPercentEncoding ?? ""
                self.qrCodeImageView.image = UIImage.createQrCodeColor(codeSting: shareDate, color: UIColor.adapterColor("#000000"), bgColor: UIColor.white)
            } else {
                let qrcodeUrl = QData.cache.string(forKey: QKeys.downurl.rawValue)
                self.qrCodeImageView.image = UIImage.createQrCodeColor(codeSting: qrcodeUrl, color: UIColor.adapterColor("#000000"), bgColor: UIColor.white)
            }
        }
    }
    
    // MARK: - Lifecycle
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = UIColor.adapterColor("#B94324")
        
        addSubview(bgImageView)
        bgImageView.snp.makeConstraints { (make) in
            make.left.top.right.equalToSuperview()
            make.height.equalTo(750.fit)
        }
        
        bgImageView.addSubview(scanView)
        scanView.snp.makeConstraints { make in
            make.bottom.equalTo(-16.fit)
            make.width.equalTo(88)
            make.height.equalTo(88+18)
            make.centerX.equalToSuperview()
        }

        scanView.addSubview(qrCodeImageView)
        qrCodeImageView.snp.makeConstraints { make in
            make.top.equalTo(4)
            make.left.equalTo(4)
            make.right.equalTo(-4)
            make.height.equalTo(80)
        }
        
        scanView.addSubview(scanImageView)
        scanImageView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(18)
        }
        
        bgImageView.addSubviews([titleLable, leftTitleImageView, rightTitleImageView, stateImageView,
                                 nameLabel, adressLabel, avatarImageView, infoImageView, infoLabel])
        titleLable.snp.makeConstraints { make in
            make.height.equalTo(21.fit)
            make.top.equalTo(375.fit)
            make.centerX.equalToSuperview()
        }
        leftTitleImageView.snp.makeConstraints { make in
            make.right.equalTo(titleLable.snp.left)
            make.height.centerY.equalTo(titleLable)
            make.width.equalTo(18.fit)
            
        }
        
        rightTitleImageView.snp.makeConstraints { make in
            make.left.equalTo(titleLable.snp.right)
            make.height.centerY.width.equalTo(leftTitleImageView)
        }
        
        infoImageView.snp.makeConstraints { make in
            make.top.equalTo(titleLable.snp.bottom).offset(19.fit)
            make.width.equalTo(137.fit)
            make.height.equalTo(120.fit)
            make.centerX.equalToSuperview()
        }
        
        infoLabel.snp.makeConstraints { make in
            make.bottom.equalTo(-182.fit)
            make.left.equalTo(44.fit)
            make.right.equalTo(-44.fit)
        }
        
        avatarImageView.snp.makeConstraints { make in
            make.left.equalTo(44.fit)
            make.height.width.equalTo(40)
            make.bottom.equalTo(titleLable.snp.top).offset(-27.fit)
        }
        
        nameLabel.snp.makeConstraints { make in
            make.top.equalTo(avatarImageView).offset(2)
            make.left.equalTo(avatarImageView.snp.right).offset(8)
        }
        
        adressLabel.snp.makeConstraints { make in
            make.bottom.equalTo(avatarImageView).offset(-2)
            make.left.equalTo(avatarImageView.snp.right).offset(8)
        }
        
        stateImageView.snp.makeConstraints { make in
            make.width.height.equalTo(67)
            make.right.equalTo(-30.fit)
            make.centerY.equalTo(avatarImageView)
        }
        

        
        
    }
    
    required init?(coder aDecoder: NSCoder) {
        super.init(coder: aDecoder)
    }
    
    // MARK: - Getter
    lazy var bgImageView = UIImageView(ossImageName: "notes_flow_bg")
    
    lazy var scanImageView = UIImageView().then {
        $0.image = R.image.notes_flow_scan()
    }
    
    lazy var qrCodeImageView = UIImageView().then {
        $0.contentMode = .scaleAspectFit
        $0.clipsToBounds = true
    }
    
    
    lazy var leftTitleImageView = UIImageView().then {
        $0.contentMode = .scaleAspectFit
        $0.clipsToBounds = true
        $0.image = R.image.notes_flow_title_left()
    }
    
    lazy var rightTitleImageView = UIImageView().then {
        $0.contentMode = .scaleAspectFit
        $0.clipsToBounds = true
        $0.image = R.image.notes_flow_title_right()
    }
    
    lazy var stateImageView = UIImageView().then {
        $0.contentMode = .scaleAspectFit
        $0.clipsToBounds = true
    }
    
    lazy var titleLable = UILabel.label(.xMedium(12).fit, textColor: UIColor.adapterColor("#B26139"), text: "套餐名字").then { label in
        label.textAlignment = .center
        label.backgroundColor = UIColor.adapterColor("#FAC747")
    }
    
    lazy var nameLabel = UILabel().then {
        $0.textAlignment = .left
        $0.textColor = UIColor.black
        $0.font = .xRegular(12)
    }
    
    lazy var adressLabel = UILabel().then {
        $0.textAlignment = .left
        $0.textColor = UIColor.black
        $0.font = .xMedium(12)
    }
    
    lazy var avatarImageView = UIImageView().then { (imageView) in
        imageView.contentMode = .scaleAspectFill
        imageView.cornerRadius = 20
    }
    
    lazy var infoImageView = UIImageView().then {
        $0.contentMode = .scaleAspectFit
        $0.clipsToBounds = true
    }
    
    lazy var infoLabel = UILabel.label(.xRegular(10), textColor: .black, text: "主题联名饮品（奶茶/咖啡）x2+贴纸x2+帆布袋x1+双杯袋x1").then { label in
        label.textAlignment = .center
        label.numberOfLines = 2
    }
    
    lazy var scanView = UIView().then { view in
        view.cornerRadius = 4.0
        view.backgroundColor = UIColor.white
    }
    

}
