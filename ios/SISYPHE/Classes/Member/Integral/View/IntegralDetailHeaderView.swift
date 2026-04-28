//
//  IntegralDetailHeaderView.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/9/26.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import UIKit
import Then
import SnapKit


class IntegralDetailHeaderView: UIView {

    static let fixedFrame = CGRect(x: 0, y: 0, width: QWidthScreen, height: 120)

    private let background = UIImageView().then { view in
        view.image = R.image.integral_list_top_bg()
        view.contentMode = .scaleAspectFill
    }

    private let shadowView = UIView().then { view in
        view.backgroundColor = .white
    }

    let integralLabel = UILabel().then { label in
        label.font = .sBold(24)
        label.textColor = .white
        label.text = "0.00"
    }

    let effectiveLabel = UILabel().then { label in
        label.font = .xRegular(10)
        label.textColor = .xD7A462
        label.isHidden = true
    }

    let expireLabel = UILabel().then { label in
        label.font = .xRegular(10)
        label.textColor = .xD7A462
        label.isHidden = true
    }

    override var frame: CGRect {
        get {
            return super.frame
        }
        set {
            super.frame = Self.fixedFrame
        }
    }

    override init(frame: CGRect) {
        super.init(frame: Self.fixedFrame)
        self.clipsToBounds = true
        self.backgroundColor = .white
        self.addSubview(self.background)
        self.background.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(16)
            maker.trailing.equalToSuperview().offset(-16)
            maker.bottom.equalToSuperview()
            maker.height.equalTo(104)
        }
        let icon = UIImageView(image: R.image.iconIntegral())
        let descriptionLabel = UILabel()
        descriptionLabel.font = .xRegular(8)
        descriptionLabel.textColor = .white
//        descriptionLabel.text = "积分"
        self.background.addSubviews([
            icon, descriptionLabel, self.integralLabel,
            self.effectiveLabel, self.expireLabel
        ])
        self.integralLabel.snp.makeConstraints { maker in
            maker.left.equalTo(icon.snp.right).offset(8)
            maker.centerY.equalToSuperview().offset(-17)
        }
        icon.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(16)
            maker.centerY.equalTo(self.integralLabel).offset(2)
        }
        descriptionLabel.snp.makeConstraints { maker in
            maker.left.equalTo(self.integralLabel.snp.right).offset(4)
            maker.firstBaseline.equalTo(self.integralLabel)
        }
        self.effectiveLabel.snp.makeConstraints { maker in
            maker.left.equalTo(icon)
            maker.top.equalTo(self.integralLabel.snp.bottom).offset(7)
            maker.height.equalTo(16)
        }
        self.expireLabel.snp.makeConstraints { maker in
            maker.left.equalTo(self.effectiveLabel)
            maker.top.equalTo(self.effectiveLabel.snp.bottom)
            maker.height.equalTo(16)
        }

        self.addSubview(self.shadowView)
        self.shadowView.snp.makeConstraints { maker in
            maker.leading.trailing.equalToSuperview()
            maker.top.equalTo(self.background.snp.bottom)
            maker.height.equalTo(4)
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func layoutSubviews() {
        super.layoutSubviews()
        self.background.si.roundCorners([.topLeft, .topRight], radius: 8)
//        self.shadowView.addShadow(ofColor: .xBlack(0.4), radius: 4,
//                                  offset: CGSize(width: 0, height: -2), opacity: 1)
    }

    func config(_ model: IntegralStatisticsModel) {
        let total = String(format: "%.2f", model.totalAmount.double() ?? 0)
        let wait = String(format: "%.2f", model.waitAmount.double() ?? 0)
        let due = String(format: "%.2f", model.willDueAmount.double() ?? 0)
        self.integralLabel.text = total
        self.effectiveLabel.text = String(format: "含待生效%@积分", wait)
        let date = model.willDueDate.date(withFormat: "yyyy-MM-dd") ?? Date()
        let dateComponents = Calendar.current.dateComponents(
            [.year, .month, .day], from: date)
        let month = dateComponents.month ?? 12
        let numberOfDaysInMonth = dateComponents.numberOfDaysInMonth
        self.expireLabel.text = String(
            format: "%@积分\(month)月\(numberOfDaysInMonth)日将过期！", due, model.willDueDate)
        if (wait.double() ?? 0) > 0 || (due.double() ?? 0) > 0 {
            self.integralLabel.snp.updateConstraints { make in
                make.centerY.equalToSuperview().offset(-17)
            }
            self.effectiveLabel.isHidden = wait.double() == 0
            self.effectiveLabel.snp.updateConstraints { make in
                make.height.equalTo((wait.double() ?? 0) > 0 ? 16 : 0)
            }
            self.expireLabel.isHidden = due.double() == 0 || model.willDueDate.isEmpty
        } else {
            self.integralLabel.snp.updateConstraints { make in
                make.centerY.equalToSuperview()
            }
        }
    }
}
