//
//  SessionSameView.swift
//  SISYPHE
//
//  Created by awl on 2023/6/13.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class SessionSameView: UIView {
    var sessionModal: ActivitySessionModel = ActivitySessionModel() {
        didSet {
            // 活动时间
            let startDate = sessionModal.activityStartTime.dateTimeIOS15_4
            if let dateMonth = startDate?.si.stringIOS15_4(
                withFormat: "MM/dd") {
                let weekDay = "\(sessionModal.activityStartTime.weekDayStr)"
                dateLabel.text = dateMonth
                weekLabel.text = weekDay
            }
            cityLabel.text = sessionModal.areaCity
        }
    }

    lazy var cityLabel = UILabel().then { label in
        label.font = .xMedium(13)
        label.textAlignment = .center
        label.textColor = .black
    }

    lazy var dateLabel = UILabel().then { label in
        label.font = .xMedium(13)
        label.textAlignment = .center
        label.textColor = .black
    }

    lazy var weekLabel = UILabel().then { label in
        label.font = .xRegular(10)
        label.textAlignment = .center
        label.textColor = .black
    }

    override func layoutSubviews() {
        super.layoutSubviews()
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = UIColor.white
        cornerRadius = 4.0
        layoutView()
    }

    func layoutView() {
        addSubview(dateLabel)
        addSubview(cityLabel)

        cityLabel.snp.makeConstraints { make in
            make.top.equalTo(8)
            make.centerX.equalToSuperview()
            make.left.equalTo(6)
            make.right.equalTo(-6)
        }

        dateLabel.snp.makeConstraints { make in
            make.top.equalTo(cityLabel.snp.bottom).offset(2)
            make.left.right.centerX.equalToSuperview()
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
