//
//  MyNewActivityCell.swift
//  SISYPHE
//
//  Created by 张传海 on 2025/2/24.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
// 我的活动列表

import UIKit
import class SiSYPHEBase.BaseCell
import SiSYPHEUIKit
import let SiSYPHEBase.QWidthScreen

class MyNewActivityCell: BaseCell {

    var myActivityModal: MyActivityModel? {
        didSet {
            stationName.text = myActivityModal?.stationName
            titleLabel.text = myActivityModal?.activityName
            // 活动时间
            if let startDay = myActivityModal?.activityStartTime.dateTimeIOS15_4?.si.stringIOS15_4(withFormat: "yyyy.MM.dd"),
               let startTime = myActivityModal?.activityStartTime.dateTimeIOS15_4?.si.stringIOS15_4(withFormat: "HH:mm"),
               let endTime = myActivityModal?.activityEndTime.dateTimeIOS15_4?.si.stringIOS15_4(withFormat: "HH:mm"),
               let week = myActivityModal?.activityStartTime.dateTimeIOS15_4?.weekday {
                activityTimeLabel.text = startDay + "（\((String.getWeekDayStr(weekday: week)))）" + startTime + " - " + endTime
            }
            activityLocationLabel.text = myActivityModal?.addressDetail
            activityLocationLabel.si.lineHeight(20.fit)
            iconView.si.loadImagePath(path: myActivityModal?.headImg)

            /// 已经报名
            if myActivityModal?.activityStatus == .notStart && myActivityModal?.publishStatus == .release {
//                backImageView.image = R.image.my_activity_back_cell_appied()
//                backImageView.snp.updateConstraints({ make in
//                    make.height.equalTo(243.fit)
//                })
//                titleLabel.setupCityThemeColor(color: .adapterColor("#004F23"))
                checkQrcodeButton.isHidden = false
                checkQrcodeButton.snp.remakeConstraints { make in
                    make.centerX.equalToSuperview()
                    make.top.equalTo(navigationView.snp.bottom).offset(12.sfit)
                    make.height.equalTo(34.fit)
                    make.width.equalTo(132.sfit)
                    make.bottom.equalTo(-15.sfit)
                }
            } else {
//                backImageView.image = R.image.my_activity_back_cell()
//                backImageView.snp.updateConstraints({ make in
//                    make.height.equalTo(202.fit)
//                })
//                titleLabel.setupCityThemeColor(color: .adapterColor("#000000"))
                checkQrcodeButton.snp.remakeConstraints { make in
                    make.centerX.equalToSuperview()
                    make.bottom.equalTo(navigationView.snp.bottom)
                    make.height.equalTo(0.0)
                    make.width.equalTo(0.0)
                    make.bottom.equalTo(-15.sfit)
                }
                checkQrcodeButton.isHidden = true
                Tracker.track(event: SysAnalyticsExposureName.xxfactivity_my_explod_enter.rawValue)
            }
        }
    }

    /// 容器
    lazy var backView = UIView().then { backView in
        backView.backgroundColor = .color_background_white
        backView.cornerRadius = 8.sfit
    }

    /// 标题
    lazy var titleLabel = SILabel().then { label in
        label.font = .font_title_serif_02_600()
        label.textColor = .color_text_icon_black_1
        label.numberOfLines = 2
    }

    /// 活动图片
    lazy var iconView = UIImageView().then { imageView in
        imageView.contentMode = .scaleAspectFill
        imageView.clipsToBounds = true
    }
    
    // 活动时间
    lazy var activityTimeLabel = UILabel().then { label in
        label.font = .font_label_02_400()
        label.textColor = .color_text_icon_black_1
        label.text = "2021.10.26 14:30 - 16:30"
    }

    // 门店
    lazy var stationName = UILabel().then { label in
        label.font = .font_label_02_400()
        label.textColor = .color_text_icon_black_1
        label.text = "重庆万象城店"
    }
    
    // 活动地点
    lazy var activityLocationLabel = UILabel().then { label in
        label.font = .font_label_03_400()
        label.textColor = .color_text_icon_black_3
        label.text = "天津市河西区乐园道9号万象城b1大地厅地址 最多写两排每一排最多20字"
    }

    lazy var distanceLabel = UILabel().then { label in
        label.font = .xRegular(10)
        label.textColor = .color_text_icon_black_4
        label.textAlignment = .center
        label.text = "导航"
    }
    
    lazy var navigateIcon = UIImageView(frame: CGRect(x: QWidthScreen - 55, y: 75, width: 32, height: 32))
    
    lazy var navigationView: UIStackView = {
        let iconBgView = UIView()
        iconBgView.backgroundColor = .color_background_gray_1
        iconBgView.cornerRadius = 12
        contentView.addSubview(iconBgView)

        iconBgView.snp.makeConstraints { make in
            make.right.equalTo(contentView).offset(-SpacingMacro.spacing_s * 2)
            make.width.height.equalTo(24)
        }

        iconBgView.addSubview(navigateIcon)
        navigateIcon.image = .kitIcon(.navigation_line)
        navigateIcon.contentMode = .scaleAspectFit
        navigateIcon.snp.makeConstraints { make in
            make.center.equalToSuperview()
            make.width.height.equalTo(16)
        }

        let stackView = UIStackView(arrangedSubviews: [iconBgView, distanceLabel], axis: .vertical, spacing: 2)
        return stackView
    }()
    
    /// 查看二维码
    lazy var checkQrcodeButton = UIButton().then { button in
        button.qk.setProperty(font: .font_label_02_400(), title: "查看报名二维码", fontColor: .color_text_icon_brand_primary)
        button.si.boderColor(.color_line_brand_primary, boderWidth: 1)
        button.cornerRadius = 4.sfit
    }
    
    lazy var markLeftView = UIView().then { view in
        view.backgroundColor = .color_background_gray_2
        view.cornerRadius = 12.sfit
    }
    
    lazy var markRightView = UIView().then { view in
        view.backgroundColor = .color_background_gray_2
        view.cornerRadius = 12.sfit
    }
    
    override func mounted() {
        
    }
    
    override func viewLayout() {
        contentView.addSubview(backView)
        backView.snp.makeConstraints({ make in
            make.edges.equalTo(UIEdgeInsets(top: SpacingMacro.spacing_s, left: SpacingMacro.spacing_s, bottom: 0, right: SpacingMacro.spacing_s))
//            make.height.equalTo(418.sfit)
        })

        backView.addSubview(iconView)
        iconView.snp.makeConstraints { make in
            make.left.right.top.equalToSuperview()
            make.height.equalTo(206.sfit)
        }

        backView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(SpacingMacro.spacing_m)
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_m)
            make.top.equalTo(iconView.snp.bottom).offset(15.sfit)
        }
        
        backView.addSubview(activityTimeLabel)
        
        backView.addSubview(stationName)
        backView.addSubview(activityLocationLabel)
        backView.addSubview(navigationView)
        
        activityTimeLabel.snp.makeConstraints { make in
            make.left.right.equalTo(titleLabel)
            make.top.equalTo(titleLabel.snp.bottom).offset(12.sfit)
        }
        
        stationName.snp.makeConstraints { make in
            make.left.equalTo(titleLabel)
            make.height.equalTo(20.sfit)
            make.top.equalTo(navigationView.snp.top)
        }

        activityLocationLabel.snp.makeConstraints { make in
            make.left.equalTo(titleLabel)
            make.right.equalTo(navigationView.snp.left).offset(-16.sfit)
            make.height.equalTo(18.sfit)
            make.bottom.equalTo(navigationView.snp.bottom)
        }

        
        navigationView.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-16.sfit)
            make.size.equalTo(CGSize(width: 24, height: 42).sfit)
            make.top.equalTo(activityTimeLabel.snp.bottom).offset(SpacingMacro.spacing_s)
        }
        
        backView.addSubview(checkQrcodeButton)
        checkQrcodeButton.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(navigationView.snp.bottom).offset(12.sfit)
            make.height.equalTo(34.fit)
            make.width.equalTo(132.sfit)
            make.bottom.equalTo(-15.sfit)
        }
        
        contentView.addSubviews([markLeftView, markRightView])
        markLeftView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 24, height: 24).sfit)
            make.left.equalToSuperview()
            make.bottom.equalTo(iconView.snp.bottom).offset(12.sfit)
        }
        
        markRightView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 24, height: 24).sfit)
            make.right.equalToSuperview()
            make.bottom.equalTo(iconView.snp.bottom).offset(12.sfit)
        }
        
        navigationView.rx.tap().subscribe(onNext: { [weak self] _ in
            guard let `self` = self, let myActivityModal = myActivityModal else { return }
            let navigationModalView = NavigationModalView()
            let model = myActivityModal.addressLocation
            let infoModel = StoreInfoModel()
            infoModel.blatitude = model.baiDuAddress.latitude
            infoModel.blongitude =  model.baiDuAddress.longitude
            infoModel.glatitude = model.gaoDeAddress.latitude
            infoModel.glongitude = model.gaoDeAddress.longitude
            infoModel.wlatitude = model.appleAddress.latitude
            infoModel.wlongitude = model.appleAddress.longitude
            infoModel.showName = myActivityModal.stationName
            infoModel.addressDetail = myActivityModal.addressDetail
        navigationModalView.show(with: infoModel)
        }).disposed(by: rx.disposeBag)
    }
    
   
    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }

    override func setSelected(_ selected: Bool, animated: Bool) {
        super.setSelected(selected, animated: animated)

        // Configure the view for the selected state
    }
}
