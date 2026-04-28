//
//  CalendarCardShareView.swift
//  SISYPHE
//
//  Created by awl on 2023/2/27.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import SnapKit
import Then
import UIKit

class CalendarCardShareView: UIView {
    lazy var backImageView: UIImageView = {
        let backImageView = UIImageView()
        backImageView.contentMode = .scaleToFill
        return backImageView
    }()

    lazy var dayLabel: CherishCardDayLable = {
        let dayLabel = CherishCardDayLable()
        dayLabel.font = UIFont.xbarlowBoldItalic(46)
        dayLabel.textAlignment = .left
        dayLabel.textColor = .white
        return dayLabel
    }()

    lazy var lunarCalendarLabel: UILabel = {
        let lunarCalendarLabel = UILabel()
        lunarCalendarLabel.font = .xRegular(12)
        lunarCalendarLabel.textAlignment = .left
        lunarCalendarLabel.textColor = .white
        return lunarCalendarLabel
    }()

    lazy var weakDayLabel: UILabel = {
        let weakDayLabel = UILabel()
        weakDayLabel.font = .xRegular(12)
        weakDayLabel.textAlignment = .left
        weakDayLabel.textColor = .white
        return weakDayLabel
    }()

    lazy var topLineView = UIView().then { view in
        view.backgroundColor = UIColor.white
    }

    lazy var tipImageView = UIImageView(image: R.image.calendar_share_tip())

    lazy var cardView = CalendarCardContentShareView()

    lazy var overlapView = UIView().then { view in
        view.cornerRadius = CalendarCardContentShareView.kCalendarCardRadius
        view.backgroundColor = .adapterColor("#000000", 0.3)
    }

    lazy var qrCodeView = ShareKitQrCodeView().then { codeView in
        codeView.type = .cardCalendarDigest
    }

    lazy var cherishBg: UIImageView = {
        let backImageView = UIImageView()
        backImageView.contentMode = .scaleToFill
        backImageView.image = R.image.cherish_share_dig_bg()
        return backImageView
    }()

    let kMagin: CGFloat = 24

    var model: FocusConfigCalendarModel? {
        didSet {
            let type = model?.calendarType ?? .norm
            if let image = model?.cardfestivalImage {
                backImageView.image = image
                backImageView.isHidden = false
                cherishBg.isHidden = true
            } else {
                backImageView.isHidden = true
                cherishBg.isHidden = type != .zodiac
                backgroundColor = type == .norm ? .x046626 : .adapterColor("#2C2F2D")
            }

            cardView.model = model

            var qrcodeUrl = "\(QWebUrl.cherishCalendarShareUrl)?calendarDate=\(model?.shareCalendarDate ?? "")"
            if type == .zodiac {
                qrcodeUrl = qrcodeUrl + "&type=dragon"
            }
            qrCodeView.shareDateStr = qrcodeUrl

            weakDayLabel.text = "\(model?.currentDate.month ?? 1)月/\(model?.weekDayStr ?? "")"

            if let specialDay = model?.specialDay, specialDay.count > 0 {
                lunarCalendarLabel.text = specialDay
            } else {
                lunarCalendarLabel.text = model?.lunarCalendar
            }

            let dayAttributedText = NSAttributedString(string: model?.showCardDayStr ?? "",
                                                       attributes: [.foregroundColor: UIColor.white,
                                                                    .kern: 0.5,
                                                                    .font: UIFont.xbarlowBoldItalic(46)])
            dayLabel.attributedText = dayAttributedText

            refreshLayout()
        }
    }

    var viewHight: CGFloat = 0.0

    func refreshLayout() {
        cardView.snp.updateConstraints { make in
            make.height.equalTo(cardView.viewHight)
        }

        setNeedsLayout()
        layoutIfNeeded()

        viewHight = cardView.frame.maxY + 150
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }

    required init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func viewLayout() {
        addSubviews([backImageView, cherishBg, dayLabel, topLineView, weakDayLabel, tipImageView, lunarCalendarLabel, overlapView, cardView, qrCodeView])
        backImageView.snp.makeConstraints { make in
            make.left.right.top.equalToSuperview()
            make.bottom.equalTo(qrCodeView.snp.top)
        }
        dayLabel.snp.makeConstraints { make in
            make.left.equalTo(kMagin)
            make.top.equalTo(26)
        }

        dayLabel.setContentHuggingPriority(.required, for: .horizontal)
        dayLabel.setContentCompressionResistancePriority(.required, for: .horizontal)

        topLineView.snp.makeConstraints { make in
            make.left.equalTo(dayLabel.snp.right).offset(12)
            make.width.equalTo(1)
            make.height.equalTo(30)
            make.centerY.equalTo(dayLabel)
        }

        weakDayLabel.snp.makeConstraints { make in
            make.top.equalTo(topLineView).offset(-3)
            make.left.equalTo(topLineView.snp.right).offset(12)
        }

        lunarCalendarLabel.snp.makeConstraints { make in
            make.bottom.equalTo(topLineView).offset(3)
            make.left.equalTo(weakDayLabel)
            make.right.equalTo(tipImageView.snp.left).offset(-8)
        }

        tipImageView.snp.makeConstraints { make in
            make.width.height.equalTo(40)
            make.centerY.equalTo(dayLabel)
            make.right.equalTo(-kMagin)
        }

        cardView.snp.makeConstraints { make in
            make.top.equalTo(dayLabel.snp.bottom).offset(24)
            make.left.equalTo(kMagin)
            make.right.equalTo(-kMagin)
            make.height.equalTo(0)
        }

        overlapView.snp.makeConstraints { make in
            make.width.height.equalTo(cardView)
            make.right.equalTo(cardView).offset(6)
            make.bottom.equalTo(cardView).offset(6)
        }

        cherishBg.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.bottom.equalTo(qrCodeView.snp.top)
        }

        qrCodeView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(ShareKitQrCodeView.height)
        }

        cardView.addShadow(ofColor: UIColor.adapterColor("#000000", 0.3),
                           radius: 12,
                           offset: CGSize(width: 0, height: 2),
                           opacity: 1.0)
    }
}
