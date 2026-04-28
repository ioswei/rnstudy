//
//  SessionListCell.swift
//  SISYPHE
//
//  Created by Somer.King on 2021/9/5.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit


class SessionListCell: UITableViewCell {
    var renderingStyleEnum: RenderingStyleStatus = .diffCity {
        didSet {
            dateBackgroundView.renderingStyleEnum = renderingStyleEnum
        }
    }
    var sessionModal: ActivitySessionModel? {
        didSet {
            dateBackgroundView.sessionModal = sessionModal
            
            guard let sessionModal = sessionModal else { return }
            
            if self.renderingStyleEnum == .diffCity {
                titleLabel.text = sessionModal.areaCity
            } else {
                if sessionModal.activitySecondaryTitle.count > 0 {
                    titleLabel.text = sessionModal.activitySecondaryTitle
                } else {
                    titleLabel.text = sessionModal.activityName
                }
            }
            // 活动时间
            if let startTime = sessionModal.activityStartTime.dateTimeIOS15_4?.si.stringIOS15_4(withFormat: "yyyy年MM月dd日 HH:mm")
                , let endTime = sessionModal.activityEndTime.dateTimeIOS15_4?.si.stringIOS15_4(withFormat: "HH:mm") {
                timeLabel.text = startTime + " - " + endTime
            }
            
            if sessionModal.stationName.count > 0 {
                locationLabel.text = sessionModal.stationName
            } else {
                locationLabel.text = sessionModal.relateStationName
            }
            
            var haveTimeLabel = false
            if renderingStyleEnum == .diffCity {
                haveTimeLabel = true
                timeLabel.isHidden = false
            } else {
                haveTimeLabel = false
                timeLabel.isHidden = true
            }
            let haveLocaionLable =  locationLabel.text?.count ?? 0 > 0
            if haveTimeLabel {
                if haveLocaionLable {
                    locationLabel.snp.remakeConstraints { make in
                        make.left.equalTo(titleLabel.snp.left)
                        make.top.equalTo(titleLabel.snp.bottom).offset(36)
                        make.height.equalTo(12)
                    }
                } else {
                    locationLabel.snp.remakeConstraints { make in
                        make.left.equalTo(titleLabel.snp.left)
                        make.top.equalTo(titleLabel.snp.bottom).offset(24)
                        make.height.equalTo(0)
                    }
                }
            } else {
                if haveLocaionLable {
                    locationLabel.snp.remakeConstraints { make in
                        make.left.equalTo(titleLabel.snp.left)
                        make.height.equalTo(12)
                        make.top.equalTo(titleLabel.snp.bottom).offset(12)
                    }
                } else {
                    locationLabel.snp.remakeConstraints { make in
                        make.left.equalTo(titleLabel.snp.left)
                        make.height.equalTo(0)
                        make.top.equalTo(titleLabel.snp.bottom).offset(4)
                    }
                }
            }
            
            
            
            
            detailLocationLabel.text = sessionModal.addressDetail
            detailLocationLabel.setupLineHeigtContent(content: sessionModal.addressDetail, lineHeight: 18)

            if dateBackgroundView.outDate { // 过期
                titleLabel.textColor = .adapterColor("#999999")
                timeLabel.textColor = .adapterColor("#999999")
                locationLabel.textColor = .adapterColor("#999999")
                detailLocationLabel.textColor = .adapterColor("#999999")
            }else{
                titleLabel.textColor = .adapterColor("#000000")
                timeLabel.textColor = .adapterColor("#000000")
                locationLabel.textColor = .adapterColor("#000000")
                detailLocationLabel.textColor = .adapterColor("#7A7A7A")
            }
        }
    }

    /// 日期View
    lazy var dateBackgroundView = SessionDateView().then { view in
        view.frame = CGRect(x: 20, y: 15, width: 56, height: 59)
    }

    /// 标题
    lazy var titleLabel = UILabel().then { label in
        label.textColor = .adapterColor("#046626")
        label.font = .xMedium(14)
        label.numberOfLines = 2
    }
    /// 时间
    lazy var timeLabel = UILabel().then { label in
        label.textColor = .adapterColor("#046626")
        label.font = .xRegular(12)
    }

    /// 城市位置
    lazy var locationLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .x333333
    }

    /// 活动地点
    lazy var detailLocationLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .x7A7A7A
        label.numberOfLines = 2
    }

    lazy var lineView = UIView().then { view in
        view.backgroundColor = .adapterColor("#E4E4E4")
    }

    func layoutView() {
        contentView.addSubviews([dateBackgroundView, lineView, titleLabel, timeLabel, locationLabel, detailLocationLabel])
        
        dateBackgroundView.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.top.equalTo(16)
            make.width.height.equalTo(72)
        }

        lineView.snp.makeConstraints { make in
            make.left.equalTo(contentView).offset(100)
            make.right.equalTo(0)
            make.bottom.equalTo(contentView)
            make.height.equalTo(0.5)
        }

        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(dateBackgroundView.snp.right).offset(12)
            make.right.equalTo(-12)
            make.top.equalTo(16)
            make.height.equalTo(14)
        }

        timeLabel.snp.makeConstraints { make in
            make.left.equalTo(titleLabel.snp.left)
            make.right.equalTo(titleLabel.snp.right)
            make.top.equalTo(titleLabel.snp.bottom).offset(12)
            make.height.equalTo(12)
        }
        
        locationLabel.snp.makeConstraints { make in
            make.left.equalTo(titleLabel.snp.left)
            make.right.equalTo(titleLabel.snp.right)
            make.top.equalTo(titleLabel.snp.bottom).offset(24)
            make.height.equalTo(12)
        }

        detailLocationLabel.snp.makeConstraints { make in
            make.left.equalTo(titleLabel.snp.left)
            make.right.equalTo(titleLabel.snp.right)
            make.top.equalTo(locationLabel.snp.bottom).offset(8)
            make.bottom.equalTo(-16)
        }
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.backgroundColor = .clear
        selectionStyle = .none
        layoutView()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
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
