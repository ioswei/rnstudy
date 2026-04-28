//
//  UserReportAskCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/4/15.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import class RxSwift.DisposeBag
import let SiSYPHEBase.QWidthScreen

import UIKit

class UserReportAskCell: UITableViewCell {
    var disposeBag = DisposeBag()
    var actionClosure: ((UserReportReasonsModel) -> Swift.Void)?
    var model: UserReportModel?
    var reasonModels: [UserReportReasonsModel]? {
        didSet {
            self.leftButton.isHidden = true
            self.rightButton.isHidden = true
            if let list = self.reasonModels {
                if list.count >= 2 {
                    self.leftButton.isSelected = list[0].selected
                    self.rightButton.isSelected = list[1].selected
                    self.leftButton.setTitle(list[0].reportDes, for: .normal)
                    self.rightButton.setTitle(list[1].reportDes, for: .normal)
                    self.leftButton.isHidden = false
                    self.rightButton.isHidden = false
                    if list[0].selected {
                        self.leftButton.backgroundColor = UIColor.adapterColor("#EDF3EF")
                        self.leftButton.layer.borderColor = UIColor.x046626.cgColor
                    } else {
                        self.leftButton.backgroundColor = UIColor.adapterColor("#F5F5F5")
                        self.leftButton.layer.borderColor = UIColor.adapterColor("#F5F5F5").cgColor
                    }
                    if list[1].selected {
                        self.rightButton.backgroundColor = UIColor.adapterColor("#EDF3EF")
                        self.rightButton.layer.borderColor = UIColor.x046626.cgColor
                    } else {
                        self.rightButton.backgroundColor = UIColor.adapterColor("#F5F5F5")
                        self.rightButton.layer.borderColor = UIColor.adapterColor("#F5F5F5").cgColor
                    }
                } else {
                    if let reasonModel = self.reasonModels?.first {
                        self.leftButton.isSelected = reasonModel.selected
                        self.leftButton.setTitle(reasonModel.reportDes, for: .normal)
                        self.leftButton.isHidden = false
                        if reasonModel.selected {
                            self.leftButton.backgroundColor = UIColor.adapterColor("#EDF3EF")
                            self.leftButton.layer.borderColor = UIColor.x046626.cgColor
                        } else {
                            self.leftButton.backgroundColor = UIColor.adapterColor("#F5F5F5")
                            self.leftButton.layer.borderColor = UIColor.adapterColor("#F5F5F5").cgColor
                        }
                    }
                }
            }
        }
    }
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.viewLayout()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func prepareForReuse() {
        super.prepareForReuse()
        self.disposeBag = DisposeBag()
    }
    var lastRow: Bool = false {
        didSet {
            if self.lastRow {
                self.leftButton.snp.remakeConstraints { (make) in
                    make.top.equalToSuperview()
                    make.left.equalTo(16)
                    make.height.equalTo(30)
                    make.width.equalTo((QWidthScreen-32-24)/2)
                    make.bottom.equalTo(-16)
                }
            } else {
                self.leftButton.snp.remakeConstraints { (make) in
                    make.top.equalToSuperview()
                    make.left.equalTo(16)
                    make.height.equalTo(30)
                    make.width.equalTo((QWidthScreen-32-24)/2)
                    make.bottom.equalTo(-12)
                }
            }
        }
    }
    func viewLayout() {
        self.backgroundColor = .white
        self.selectionStyle = .none
        self.contentView.addSubview(self.leftButton)
        self.leftButton.snp.makeConstraints { (make) in
            make.top.equalToSuperview()
            make.left.equalTo(16)
            make.height.equalTo(30)
            make.width.equalTo((QWidthScreen-32-24)/2)
            make.bottom.equalTo(-12)
        }
        
        self.contentView.addSubview(self.rightButton)
        self.rightButton.snp.makeConstraints { (make) in
            make.right.equalTo(-16)
            make.centerY.height.width.equalTo(leftButton)
        }
    }

    lazy var leftButton: UIButton = {
        let view = UIButton.reportButton()
        view.tag = 0
        view.addTarget(self, action: #selector(click(button:)), for: .touchUpInside)
        view.contentEdgeInsets = UIEdgeInsets.init(top: 0, left: 10, bottom: 0, right: 10)
        view.isHidden = true
        return view
    }()

    lazy var rightButton: UIButton = {
        let view = UIButton.reportButton()
        view.tag = 1
        view.addTarget(self, action: #selector(click(button:)), for: .touchUpInside)
        view.contentEdgeInsets = UIEdgeInsets.init(top: 0, left: 10, bottom: 0, right: 10)
        view.isHidden = true
        return view
    }()

    @objc func click(button: UIButton) {
        if button.tag == 0 {
            if let reasonModel = self.reasonModels?.first {
                self.model?.reportType = reasonModel.reportType
                self.actionClosure?(reasonModel)
            }
        } else {
            if let list = self.reasonModels, list.count >= 2 {
                if list.count >= 2 {
                    self.model?.reportType = list[1].reportType
                    self.actionClosure?(list[1])
                }
            }
        }
    }
}

extension UIButton {
   static func reportButton() -> UIButton {
        let view = UIButton()
        view.titleLabel?.font = .xRegular(14)
        view.setTitleColor(.x7A7A7A, for: .normal)
        view.setTitleColor(.x046626, for: .selected)
        view.layer.borderWidth = 0.5
        view.backgroundColor = UIColor.adapterColor("#F5F5F5")
        view.layer.borderColor = UIColor.adapterColor("#F5F5F5").cgColor
        view.si.viewRadius(2)
        return view
    }
}
