//
//  ActivityDetailHeaderView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/7/13.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import enum SiSYPHEBase.VerticalAlignment
import UIKit

import SnapKit
import SwifterSwift
import Then


class ActivityDetailHeaderView: UIView {

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.isSkeletonable = true
        self.viewLayout()
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        self.bottomView.si.roundCorners([.topLeft, .topRight], radius: 8)
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func viewLayout() {
        self.addSubviews([self.bottomView,self.taggingButton, self.taggingDesLable
        ])
        self.subviews.forEach { subview in
            subview.isSkeletonable = true
        }
        
        self.taggingButton.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(16)
            maker.top.equalToSuperview().offset(10)
            maker.size.equalTo(CGSize(width: 32, height: 16))
        }
        
        self.taggingDesLable.snp.makeConstraints { maker in
            maker.right.equalToSuperview().offset(-16)
            maker.left.equalTo(self.taggingButton.snp.right).offset(8)
            maker.centerY.equalTo(self.taggingButton.snp.centerY)
        }
        
        self.bottomView.snp.makeConstraints { make in
            make.left.bottom.right.equalToSuperview()
            make.top.equalTo(self.taggingButton.snp.bottom).offset(10)
            make.height.equalTo(30)
        }
        
        self.subviews.forEach { subview in
            subview.isSkeletonable = true
        }
        taggingDesLable.lastLineFillPercent = 100
    }
    
    var model: ProductActivityModel? {
        didSet {
            guard let activity = self.model else { return }
            let type = activity.showType
            self.taggingButton.setTitle(type, for: .normal)
            let font = self.taggingButton.titleLabel?.font ?? .xRegular(10)
            let width = min(type.si.widthForComment(font: font) + 8, 92)
            self.taggingButton.snp.updateConstraints { make in
                make.width.equalTo(max(width, 48))
            }
            if model?.activityType == .CONDITION {
                self.taggingDesLable.text = "以下商品可享受优惠：\(activity.visibleName)"
            } else {
                self.taggingDesLable.text = "以下商品可使用\(activity.visibleName)的优惠券"
            }
            let typeStr: String = activity.activityType == .COUPON ? "有效期":"活动时间"
            let time = "  \(typeStr):\(activity.startDate)至\(activity.endDate)"
            self.timeButton.setTitle(time, for: .normal)
            if !activity.visibleDescription.isEmpty && !self.activityExpired {
                self.moreButton.isHidden = false
            } else {
                self.moreButton.isHidden = true
            }
            let expired = self.activityExpired
            self.activityExpired = expired
        }
    }

    var activityExpired = false {
        didSet {
            self.taggingDesLable.textColor = self.activityExpired ? .xBlack(0.3) : .black
            self.timeButton.isEnabled = !self.activityExpired
            self.taggingButton.isEnabled = !self.activityExpired
            if self.activityExpired {
                self.moreButton.isHidden = true
            } else {
                if let description = self.model?.visibleDescription, !description.isEmpty {
                    self.moreButton.isHidden = false
                } else {
                    self.moreButton.isHidden = true
                }
            }
        }
    }

    lazy var taggingButton: UIButton = {
        let button = UIButton.createActivityTaggingButton(at: .redBackground)
        button.setTitle("满减满折", for: .normal)
        button.si.backgroundColor(.xC50000, for: .normal)
        button.si.backgroundColor(UIColor.adapterColor("#C1C1C1", 1), for: .disabled)
        return button
    }()
    
    let taggingDesLable = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .black
        label.text = "满300元减30元"
        label.numberOfLines = 1
    }

    private lazy var moreButton = NoHighlightButton().then { (button) in
        button.backgroundColor = .clear
        button.addTarget(self, action: #selector(click), for: .touchUpInside)
        button.contentHorizontalAlignment = .right
        button.setImage(R.image.ic_detail_arrow_yellow()?.si.imageWithTintColor(color: .xDFA450), for: .normal)
    }

    private lazy var timeButton = UIButton().then { (button) in
        button.setImage(R.image.activity_time(), for: .normal)
        button.titleLabel?.font = .xMedium(12)
        button.setTitleColor(.xDFA450, for: .normal)
        button.isUserInteractionEnabled = false
        button.contentHorizontalAlignment = .left
        button.contentVerticalAlignment = .center
    }
    
    lazy var bottomView = UIView().then { view in
        view.addSubview(self.moreButton)
        self.moreButton.snp.makeConstraints { make in
            make.trailing.equalToSuperview().offset(-16)
            make.height.equalTo(17)
            make.centerY.equalToSuperview()
            make.width.equalTo(60)
        }
        
        view.addSubview(self.timeButton)
        self.timeButton.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(16)
            make.right.equalTo(self.moreButton.snp.left).offset(50)
            make.centerY.equalToSuperview()
        }
        
        view.subviews.forEach { subview in
            subview.isSkeletonable = true
        }
    }

    @objc func click() {
        let popView = ActivityDetailIntroducePopVIew()
        popView.model = self.model
        popView.show()
    }
}
