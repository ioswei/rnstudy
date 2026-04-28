//
//  SessionDateView.swift
//  SISYPHE
//
//  Created by Somer.King on 2021/9/5.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit


class SessionDateView: UIView {
    var sessionModal: ActivitySessionModel? {
        didSet {
            guard let dateTime = sessionModal?.activityStartTime.dateTimeIOS15_4 else {
                return
            }
            guard let endTime = sessionModal?.activityEndTime.dateTimeIOS15_4 else { return }
            
            dateLabel.text = dateTime.si.stringIOS15_4(withFormat: "MM月dd日")
            weekLabel.text = String.getWeekDayStr(weekday: dateTime.weekday)
            beginTimeLabel.text = dateTime.si.stringIOS15_4(withFormat: "HH:mm")
            endTimeLabel.text = endTime.si.stringIOS15_4(withFormat: "HH:mm")
            
            // 判断活动是否过期
            let nowDate = Date() // 当前时间
            let result = endTime.compare(nowDate) // 判断过期
            outDate = result == .orderedAscending
        }
    }
    
    var renderingStyleEnum: RenderingStyleStatus = .diffCity {
        didSet {
            let diffCity = renderingStyleEnum == .diffCity
            
            dateLabel.isHidden = !diffCity
            weekLabel.isHidden = !diffCity
            
            beginTimeLabel.isHidden = diffCity
            endTimeLabel.isHidden = diffCity
            timeLineView.isHidden = diffCity
        }
    }

    // 活动是否是过期时间，判断状态设置不同的背景图片
    var outDate = false {
        didSet {
            var color = UIColor.adapterColor("#999999")
            if outDate { // 活动过期背景
                backgroundColor = UIColor.adapterColor("#F5F5F5")
            } else {
                backgroundColor = UIColor.adapterColor("#EDF4F0")
                color = UIColor.adapterColor("#046626")
            }
            
            overImageView.isHidden = !outDate
            
            dateLabel.textColor = color
            weekLabel.textColor = color
            beginTimeLabel.textColor = color
            endTimeLabel.textColor = color
            timeLineView.backgroundColor = color
        }
    }

    lazy var dateLabel = UILabel().then { label in
        label.font = .xMedium(14)
        label.textAlignment = .center
        label.textColor = .white
    }

    lazy var weekLabel = UILabel().then { label in
        label.font = .xMedium(14)
        label.textAlignment = .center
        label.textColor = .black
    }
    
    lazy var beginTimeLabel = UILabel().then { label in
        label.font = .xMedium(14)
        label.textAlignment = .center
        label.textColor = .black
    }
    
    lazy var timeLineView = UIView()
    
    lazy var endTimeLabel = UILabel().then { label in
        label.font = .xMedium(14)
        label.textAlignment = .center
        label.textColor = .black
    }
    
    lazy var overImageView = UIImageView().then { image in
        image.image = R.image.cultural_activity_over()
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        layoutView()
    }

    func layoutView() {
        si.viewRadius(4)
        
        addSubviews([dateLabel, weekLabel, beginTimeLabel, timeLineView, endTimeLabel, overImageView])

        dateLabel.snp.makeConstraints { make in
            make.top.equalTo(15)
            make.left.right.equalTo(self)
        }
        
        weekLabel.snp.makeConstraints { make in
            make.top.equalTo(dateLabel.snp.bottom).offset(6)
            make.left.right.equalTo(self)
        }
        
        beginTimeLabel.snp.makeConstraints { make in
            make.top.equalTo(8)
            make.left.right.equalTo(self)
        }
        
        timeLineView.snp.makeConstraints { make in
            make.top.equalTo(beginTimeLabel.snp.bottom).offset(4)
            make.centerX.equalToSuperview()
            make.width.equalTo(1)
            make.height.equalTo(8)
        }
        
        endTimeLabel.snp.makeConstraints { make in
            make.top.equalTo(timeLineView.snp.bottom).offset(4)
            make.left.right.equalTo(self)
        }
        
        overImageView.snp.makeConstraints { make in
            make.top.right.equalTo(0)
            make.width.height.equalTo(32)
        }
        
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
