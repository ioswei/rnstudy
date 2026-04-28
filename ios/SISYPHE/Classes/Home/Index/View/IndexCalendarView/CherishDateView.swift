//
//  CherishDateView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/12/21.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import UIKit
import SnapKit


class CherishDateView: UIView {
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }
    
    required init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    var isTomorrow: Bool = false {
        didSet {
            self.contentChildView.subviews.forEach { view in
                if self.isTomorrow {
                    view.isHidden = true
                } else {
                    if view == self.focusEventButton {
                        let foucsEventStr = self.model?.todayHistory ?? ""
                        self.focusEventButton.isHidden = (foucsEventStr.count <= 0)
                    } else {
                        view.isHidden = false
                    }
                }
            }
            self.backgoundTomorrowImageView.isHidden = !isTomorrow
            self.tomorrowImageView.isHidden = !isTomorrow
        }
    }
    
    var model: FocusConfigCalendarModel? {
        didSet {
            self.weakDayLabel.text = "\(self.model?.currentDate.month ?? 1)月/\(self.model?.weekDayStr ?? "")"
            self.askLabel.text = self.model?.ask


            self.commentButton.setTitle(model?.commentCountStr == "0" ? "" : model?.commentCountStr, for: .normal)
            self.commentButton.si.imagePosition(at: .left, space: 4)

            self.lunarCalendarLabel.text = self.model?.lunarCalendar

            let foucsEventStr = self.model?.todayHistory ?? ""
            self.focusEventButton.setTitle(foucsEventStr, for: .normal)
            let foucsEventStrWidth =  foucsEventStr.si.widthForComment(font: UIFont.xLight(10).fit)
            self.focusEventButton.snp.remakeConstraints { make in
                make.top.equalTo(self.holidayTopView.snp.bottom).offset(8)
                make.centerX.equalToSuperview()
                make.width.equalTo(min(QWidthScreen-78, foucsEventStrWidth+16))
                make.height.equalTo(18.fit)
            }
            self.focusEventButton.isHidden = (foucsEventStr.count <= 0)
            if let festivalsImage = model?.festivalsImage {
                self.festivalsImageView.isHidden = false
                self.holidayLabel.text = "\(model?.currentDate.month ?? 1)月\(model?.currentDate.day ?? 1)日"
                self.dayLabel.isHidden = true
                self.dayLabel.text = ""
                self.festivalsImageView.image = festivalsImage
                self.askLabel.snp.remakeConstraints { make in
                    make.left.equalTo(4)
                    make.right.equalTo(-4)
                    make.top.equalTo(self.festivalsImageView.snp.bottom).offset(2.fit)
                }
            } else {
                self.holidayLabel.text = self.model?.specialDay
                let dayAttributedText = NSAttributedString(string: self.model?.showCardDayStr ?? "",
                                                           attributes: [.foregroundColor: UIColor.black ,
                                                                        .kern: 2,
                                                                        .font: UIFont.stHeitiSCLight120.fit])
                self.dayLabel.attributedText = dayAttributedText
                self.festivalsImageView.image = nil
                self.festivalsImageView.isHidden = true
                self.dayLabel.isHidden = false
                self.askLabel.snp.remakeConstraints { make in
                    make.left.equalTo(4)
                    make.right.equalTo(-4)
                    make.top.equalTo(self.festivalsImageView.snp.bottom).offset(2.fit)
                }
            }
        }
    }

    // MARK: - viewLayout
    func viewLayout() {
        self.addSubview(self.backgoundImageView)
        self.backgoundImageView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        self.addSubview(self.contentChildView)
        self.contentChildView.snp.makeConstraints { make in
            make.left.equalTo(12)
            make.top.equalTo(14)
            make.right.equalTo(-12)
            make.bottom.equalTo(-38)
        }

        self.contentChildView.addSubview(self.holidayTopView)
        self.holidayTopView.snp.makeConstraints { make in
            make.left.right.top.equalToSuperview()
            make.height.equalTo(20)
        }
        self.holidayTopView.addSubview(self.weakDayLabel)
        self.weakDayLabel.snp.makeConstraints { make in
            make.left.top.equalToSuperview()
            make.width.equalTo(120)
        }

        self.holidayTopView.addSubview(self.holidayLabel)
        self.holidayLabel.snp.makeConstraints { make in
            make.width.equalTo(150)
            make.top.centerX.equalToSuperview()
        }

        self.holidayTopView.addSubview(self.lunarCalendarLabel)
        self.lunarCalendarLabel.snp.makeConstraints { make in
            make.right.top.equalToSuperview()
            make.left.equalTo(180)
        }

        self.contentChildView.addSubview(self.focusEventButton)
        self.focusEventButton.snp.makeConstraints { make in
            make.top.equalTo(self.holidayTopView.snp.bottom).offset(4)
            make.centerX.equalToSuperview()
            make.width.equalTo(100)
            make.height.equalTo(18)
        }

        self.contentChildView.addSubview(self.dayLabel)
        self.dayLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.height.equalTo(120.fit)
            make.top.equalTo(50.fit+12)
        }

        self.contentChildView.addSubview(self.festivalsImageView)
        self.festivalsImageView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.height.equalTo(120.fit)
            make.top.equalTo(54)
        }

        self.contentChildView.addSubview(self.askLabel)
        self.askLabel.snp.makeConstraints { make in
            make.left.equalTo(4)
            make.right.equalTo(-4)
            make.top.equalTo(self.festivalsImageView.snp.bottom).offset(2.fit)
        }

        self.contentChildView.addSubview(self.commentButton)
        self.commentButton.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-4)
            make.bottom.equalTo(-3)
            make.height.equalTo(20)
            make.width.equalTo(140)
        }
        self.commentButton.si.imagePosition(at: .left, space: 4)

        self.contentChildView.addSubview(self.tomorrowImageView)
        self.tomorrowImageView.snp.makeConstraints { make in
            make.top.equalTo(116)
            make.centerX.equalToSuperview()
        }
    }

    @objc func commentAction() {
        if let model = model {
            let commentListVC = CommentListVC()
            commentListVC.refTuple = (model.refId, CommentRefType.calendar.rawValue)
            QLink.link(commentListVC)
        }
    }

    //MARK: - lazy var
    lazy var backgoundImageView: UIImageView = {
        let backgoundImageView = UIImageView()
        backgoundImageView.si.viewRadius(8)
        backgoundImageView.image = R.image.top_bg()
        backgoundImageView.clipsToBounds = true
        backgoundImageView.contentMode = .scaleAspectFill
        backgoundImageView.addSubview(self.backgoundTomorrowImageView)
        self.backgoundTomorrowImageView.snp.makeConstraints { make in
            make.center.equalToSuperview()
        }
        return backgoundImageView
    }()
    
    lazy var backgoundTomorrowImageView: UIImageView = {
        let backgoundImageView = UIImageView()
        backgoundImageView.si.viewRadius(8)
        backgoundImageView.image = R.image.tomorrow_top_bg()
        backgoundImageView.clipsToBounds = true
        backgoundImageView.isUserInteractionEnabled = true
        backgoundImageView.isHidden = true
        return backgoundImageView
    }()

    lazy var contentChildView: UIView = {
        let childView = UIView()
        childView.backgroundColor = .clear
        return childView
    }()
    
    lazy var dayLabel: CherishDayLable = {
        let dayLabel = CherishDayLable()
        dayLabel.font = UIFont.stHeitiSCLight120.fit
        dayLabel.textAlignment = .center
        dayLabel.textColor = .black
        dayLabel.isHidden = true
        return dayLabel
    }()

    lazy var holidayTopView: UIView = {
        let view = UIView()
        view.backgroundColor = .clear
        view.tag = 888
        return view
    }()

    lazy var festivalsImageView: UIImageView = {
        let view = UIImageView()
        view.contentMode = .scaleAspectFill
        view.isHidden = true
        return view
    }()

    lazy var holidayLabel: UILabel = {
        let holidayLabel = UILabel()
        holidayLabel.font = .xRegular(12).fit
        holidayLabel.textAlignment = .center
        holidayLabel.textColor = UIColor.xD7A462
        return holidayLabel
    }()

    lazy var weakDayLabel: UILabel = {
        let weakDayLabel = UILabel()
        weakDayLabel.font = .xLight(12).fit
        weakDayLabel.textAlignment = .left
        weakDayLabel.textColor = .x7A7A7A
        return weakDayLabel
    }()

    lazy var lunarCalendarLabel: UILabel = {
        let lunarCalendarLabel = UILabel()
        lunarCalendarLabel.font = .xLight(12).fit
        lunarCalendarLabel.textAlignment = .right
        lunarCalendarLabel.textColor = .x7A7A7A
        return lunarCalendarLabel
    }()

    lazy var askLabel: UILabel = {
        let askLabel = UILabel()
        askLabel.font = .xLight(14).fit
        askLabel.textAlignment = .center
        askLabel.numberOfLines = 2
        askLabel.textColor = UIColor.black.withAlphaComponent(0.9)
        return askLabel
    }()

    ///历史上的今天
    lazy var focusEventButton: UIButton = {
        let focusEventButton = UIButton()
        focusEventButton.isUserInteractionEnabled = false
        focusEventButton.titleLabel?.font = .xLight(10).fit
        focusEventButton.setTitleColor(UIColor(hex: 0x046626)!, for: .normal)
        focusEventButton.layer.borderWidth = 0.5
        focusEventButton.titleLabel?.lineBreakMode = .byTruncatingTail
        focusEventButton.layer.borderColor = UIColor(hex: 0x95D4B0)!.cgColor
        focusEventButton.si.viewRadius(9.fit)
        focusEventButton.titleEdgeInsets = UIEdgeInsets.init(top: 0, left: 8, bottom: 0, right: 8)
        focusEventButton.isHidden = true
        return focusEventButton
    }()

    lazy var commentButton: UIButton = {
        let button = UIButton.init()
        button.setTitle("", for: .normal)
        button.contentHorizontalAlignment = .right
        button.setImage(R.image.cherish_card_commentIcon(), for: .normal)
        button.titleLabel?.font = .xRegular(14).fit
        button.setTitleColor(.x7A7A7A, for: .normal)
        button.addTarget(self, action: #selector(commentAction), for: .touchUpInside)
        return button
    }()
    
    lazy var tomorrowImageView: UIImageView = {
        let tomorrowImageView = UIImageView()
        tomorrowImageView.image = R.image.tomorrow_top_text()
        tomorrowImageView.isHidden = true
        return tomorrowImageView
    }()
}

class CherishDayLable: UILabel {
    func textInsets() -> UIEdgeInsets {
        return .init(top: 18.fit, left: 0, bottom: 0, right: 0)
    }
    override func drawText(in rect: CGRect) {
        super.drawText(in: rect.inset(by: self.textInsets()))
    }
}

class CherishCardDayLable: UILabel {
    func textInsets() -> UIEdgeInsets {
        return .init(top: -6, left: 0, bottom: 0, right: 0)
    }
    override func drawText(in rect: CGRect) {
        super.drawText(in: rect.inset(by: self.textInsets()))
    }
}
