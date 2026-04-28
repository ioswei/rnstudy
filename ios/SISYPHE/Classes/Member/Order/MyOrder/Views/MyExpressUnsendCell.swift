//
//  MyExpressUnsendCell.swift
//  SISYPHE
//
//  Created by AWL on 2021/12/7.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import let SiSYPHEBase.kMargin

class MyExpressUnsendCell: UITableViewCell {
    var isLast = false

    func setModelData(_ model: DeliveryDetailsRunningWaterDTO, _ indexPath: IndexPath, _ isLast: Bool, _ count: Int) {

        let row = indexPath.row
        self.isLast = isLast

        self.infoLabel.text = model.content
        self.timeLabel.text = model.time.dateTimeIOS15_4?.si.stringIOS15_4(withFormat: "yyyy年MM月dd日 HH:mm:ss")

        self.dotView.isHidden = false
        if count > 1 {
            self.lineView.isHidden = false
        } else {
            self.lineView.isHidden = true
        }

        if row == 0 {
            self.dotView.backgroundColor = .x046626
            lineView.snp.updateConstraints { make in
                make.top.equalTo(11)
                make.height.equalTo(400)
            }
            self.infoLabel.textColor = UIColor.black
            self.infoLabel.font = .xSemibold(14)
            
        } else {
            self.dotView.backgroundColor = .xC1C1C1
            lineView.snp.updateConstraints { make in
                make.top.equalTo(2)
                make.height.equalTo(400)
            }
            self.infoLabel.textColor = UIColor.x7A7A7A
            self.infoLabel.font = .xRegular(14)
        }
        if isLast {
            lineView.snp.updateConstraints { make in
                make.top.equalTo(4)
                make.height.equalTo(6)
            }
        }

    }

    override func layoutSubviews() {
        super.layoutSubviews()
        if isLast {
            marginContentView.layoutIfNeeded()
            marginContentView.si.roundCorners([.bottomLeft, .bottomRight], radius: 8.0)
        }

    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        backgroundColor = .clear
        marginContentView.backgroundColor = UIColor.white
        viewLayout()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    // MARK: - viewLayout
    func viewLayout() {
        selectionStyle = .none

        contentView.addSubview(marginContentView)
        marginContentView.snp.remakeConstraints { (make) in
            make.left.equalTo(kMargin)
            make.right.equalTo(-kMargin).priority(.high)
            make.top.bottom.equalToSuperview()
        }

        marginContentView.addSubview(lineView)
        lineView.snp.makeConstraints { (make) in
            make.top.equalTo(2)
            make.left.equalTo(22)
            make.width.equalTo(1)
            make.height.equalTo(400)
        }
        self.layoutIfNeeded()
        QTools.drawLineDashByCAShapeLayer(lineView, 2, 4, UIColor.adapterColor("#CCCCCC"), false)

        marginContentView.addSubview(infoLabel)
        infoLabel.snp.makeConstraints { (make) in
            make.top.equalToSuperview()
            make.left.equalTo(50)
            make.right.equalTo(-kMargin)
        }

        marginContentView.addSubview(dotView)
        dotView.snp.makeConstraints { (make) in
            make.top.equalTo(infoLabel).offset(7)
            make.centerX.equalTo(lineView)
            make.width.height.equalTo(8)
        }

        marginContentView.addSubview(timeLabel)
        timeLabel.snp.makeConstraints { (make) in
            make.top.equalTo(infoLabel.snp.bottom).offset(5)
            make.left.equalTo(infoLabel)
            make.right.equalTo(-kMargin)
            make.bottom.equalTo(-16)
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

    lazy var lineView: UIView = {

        let view = UIView()
        view.clipsToBounds = true
        return view
    }()

    lazy var marginContentView: UIView = {

        let view = UIView()
        view.backgroundColor = UIColor.white
        return view
    }()

    lazy var infoLabel: UILabel = {

        let label = UILabel()
        label.textColor = .red
        label.font = .xRegular(14)
        label.si.setLineHeight(5.0)

        label.numberOfLines = 0
        return label
    }()

    lazy var timeLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(12)
        view.textColor = .xCCCCCC

        return view
    }()

}
