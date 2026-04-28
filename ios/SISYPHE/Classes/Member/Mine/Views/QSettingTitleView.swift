//
//  QSettingTitleView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/8/21.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import UIKit


class QSettingTitleView: UIView {

    // MARK: - Lifecycle
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .clear
        viewLayout()
    }

    override func layoutSubviews() {
        super.layoutSubviews()
    }

    required init?(coder aDecoder: NSCoder) {
        super.init(coder: aDecoder)
    }

    func viewLayout() {
        self.addSubview(self.leftLineView)
        self.addSubview(self.titleLabel)
        self.leftLineView.snp.makeConstraints { (make) in
            make.left.equalTo(16)
            make.centerY.equalTo(self.titleLabel.snp.centerY)
            make.size.equalTo(CGSize(width: 3, height: 16))
        }
        self.titleLabel.snp.makeConstraints { (make) in
            make.top.equalTo(16)
            make.left.equalTo(self.leftLineView.snp.right).offset(12)
            make.right.equalTo(-20)
            make.bottom.equalTo(-16)
        }
    }

    // MARK: - Getter
    lazy var titleLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(14)
        view.textColor = .black
        view.numberOfLines = 0
        view.si.lineHeight(24.fit)
        return view
    }()

    lazy var leftLineView: UIView = {
        let view = UIView()
        view.backgroundColor = UIColor(hex: 0x046626)!
        return view
    }()
}
