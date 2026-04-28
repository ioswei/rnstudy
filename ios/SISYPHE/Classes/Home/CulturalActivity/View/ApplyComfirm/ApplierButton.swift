//
//  ApplierButton.swift
//  SISYPHE
//
//  Created by Link on 2021/9/13.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class ApplierButton: UIButton {
    lazy var textLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(12), title: "", fontColor: .x7A7A7A)
        label.textAlignment = .center
        label.isUserInteractionEnabled = false
    }

    override var isSelected: Bool {
        didSet {
            Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfactivity_signup_participants.rawValue)
            if isSelected {
                self.borderWidth = 0
                textLabel.snp.updateConstraints { make in
                    make.left.equalTo(6)
                    make.right.equalTo(self).offset(-15)
                }
                textLabel.textColor = .white
            } else {
                self.borderWidth = 0.5
                textLabel.snp.updateConstraints { make in
                    make.left.equalTo(self)
                    make.right.equalTo(self)
                }
                textLabel.textColor = .x7A7A7A
            }
        }
    }

    override var isHighlighted: Bool {
        set {
        }
        get {
            return false
        }
    }

//    override func hitTest(_ point: CGPoint, with event: UIEvent?) -> UIView? {
//        return self
//    }

    func layoutView() {
        addSubview(textLabel)
        textLabel.snp.makeConstraints { make in
            make.top.left.bottom.right.equalTo(self)
        }
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        cornerRadius = 14
        borderColor = .adapterColor("#979797")
        borderWidth = 0.5
        setBackgroundImage(R.image.comfirm_applier_back(), for: .selected)
//        self.setTitleColor(.adapterColor("#979797"), for: .normal)
//        self.setTitleColor(.adapterColor("#FFFFFF"), for: .selected)
        layoutView()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
