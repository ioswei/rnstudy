//
//  QExpressHeaderView.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/20.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//  
import let SiSYPHEBase.kMargin
import UIKit

class MyExpressHeaderView: UIView {

    
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
        self.backgroundColor = UIColor.white
    }

    required init?(coder: NSCoder) {
        super.init(coder: coder)
        viewLayout()
        self.backgroundColor = UIColor.white
    }

        // MARK: - viewLayout
    func remakeViewLayout(section: Int, numberOfSection: Int) {

        if section == numberOfSection - 1 {
            lineView.snp.remakeConstraints { (make) in
                make.left.equalTo(22)
                make.width.equalTo(1)
                make.bottom.equalToSuperview().offset(-15)
                make.height.equalTo(400)
            }
        } else {
            lineView.snp.remakeConstraints { (make) in
                make.top.equalTo(section == 0 ? 15 : 2)
                make.left.equalTo(22)
                make.width.equalTo(1)
                make.height.equalTo(400)
            }
        }
    }

    override func layoutSubviews() {
        super.layoutSubviews()

    }

    func viewLayout() {
//        contentView.addSubview(iconView)
//        iconView.snp.makeConstraints { (make) in
//            make.left.equalTo(16)
//            make.top.equalToSuperview()
//        }
//
//        contentView.addSubview(statusLabel)
//        statusLabel.snp.makeConstraints { (make) in
//            make.centerY.equalTo(iconView)
//            make.left.equalTo(iconView.snp.right).offset(16)
//        }
        self.addSubview(lineView)
        lineView.snp.makeConstraints { (make) in
            make.top.equalTo(2)
            make.left.equalTo(22)
            make.width.equalTo(1)
            make.height.equalTo(400)
        }
        self.layoutIfNeeded()
        QTools.drawLineDashByCAShapeLayer(lineView, 2, 4, UIColor.adapterColor("#CCCCCC"), false)

        self.addSubview(dotView)
        dotView.snp.makeConstraints { (make) in
            make.left.equalTo(18)
            make.centerY.equalToSuperview()
            make.width.height.equalTo(8)
        }

        self.addSubview(statusLabel)
        statusLabel.snp.makeConstraints { (make) in
            make.centerY.equalTo(dotView)
            make.left.equalTo(50)
            make.right.equalTo(-kMargin)
        }
        self.clipsToBounds = true

    }

    // MARK: - lazy properties
    lazy var dotView: UIImageView = {
        let view = UIImageView()
        view.contentMode = .scaleAspectFill
        view.clipsToBounds = true
        view.backgroundColor = .xE6E6E6
        view.cornerRadius = 4

        return view
    }()

    lazy var iconView: UIImageView = {
        let view = UIImageView()
        view.contentMode = .scaleAspectFill
        view.clipsToBounds = true

        return view
    }()

    lazy var statusLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(14)
        view.textColor = .x7A7A7A
        view.textAlignment = .left

        return view
    }()

    lazy var lineView = UIView().then { _ in
    }
}
