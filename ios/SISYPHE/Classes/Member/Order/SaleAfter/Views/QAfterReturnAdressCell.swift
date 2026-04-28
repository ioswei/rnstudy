//
//  QAfterReturnAdressCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/7/10.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.Observable
import class RxSwift.DisposeBag
import protocol RxSwift.ReactiveCompatible
import typealias SiSYPHEBase.Function

import UIKit


class QAfterReturnAdressCell: UITableViewCell {
    var disposeBag = DisposeBag()
    var copyAdrsssBlock: Function?
    override func prepareForReuse() {
        super.prepareForReuse()
        disposeBag = DisposeBag()
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.viewLayout()
        
        self.rx.longPressGesture().skip(1).asObservable().bind { [weak self](gesture) in
            self?.copyAdrsssBlock?()
        }.disposed(by: self.disposeBag)
    }

    required init?(coder: NSCoder) {
        super.init(coder: coder)
    }

    @objc func copyAdrsssButtonAction() {
        self.copyAdrsssBlock?()
    }

    // MARK: - viewLayout
    func viewLayout() {
        self.contentView.addSubview(self.titleLabel)
        self.titleLabel.setContentHuggingPriority(.required, for: .horizontal)
        self.titleLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(16)
            maker.top.equalToSuperview().offset(16)
        }

        self.contentView.addSubview(self.copyAdrsssButton)
        self.copyAdrsssButton.snp.makeConstraints { (maker) in
            maker.centerY.equalTo(titleLabel)
            maker.width.equalTo(48)
            maker.height.equalTo(24)
            maker.right.equalTo(-16)
        }
        self.copyAdrsssButton.si.setEnlargeEdge(top: 10, bottom: 10, left: 30, right: 30)

        self.contentView.addSubview(self.lineView)
        self.lineView.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.bottom.equalTo(self.titleLabel.snp.bottom).offset(12)
            make.height.equalTo(0.5)
        }


        self.contentView.addSubview(self.provincesLabel)
        self.provincesLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(16)
            maker.top.equalTo(self.lineView.snp.bottom).offset(12)
            maker.width.equalTo(56)
        }
        
        self.contentView.addSubview(self.detailedAddressLabel)
        self.detailedAddressLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(16)
            maker.top.equalTo(self.provincesLabel.snp.bottom).offset(12)
            maker.width.equalTo(56)
        }
        
        self.contentView.addSubview(self.contactLabel)
        self.contactLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(16)
            maker.top.equalTo(self.detailedAddressLabel.snp.bottom).offset(12)
            maker.width.equalTo(56)
            maker.bottom.equalTo(-12)
        }

        self.contentView.addSubview(self.provincesDesLabel)
        self.provincesDesLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(contactLabel.snp.right).offset(16)
            maker.right.equalTo(-16)
            maker.centerY.equalTo(provincesLabel)
        }

        self.contentView.addSubview(self.detailedAddressDesLabel)
        self.detailedAddressDesLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(contactLabel.snp.right).offset(16)
            maker.right.equalTo(-16)
            maker.centerY.equalTo(detailedAddressLabel)
        }

        self.contentView.addSubview(self.contactDesLabel)
        self.contactDesLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(contactLabel.snp.right).offset(16)
            maker.right.equalTo(-16)
            maker.centerY.equalTo(contactLabel)
        }
    }

    lazy var lineView: UIImageView = {
        let view = UIImageView()
        view.contentMode = .scaleAspectFill
        view.clipsToBounds = true
        view.backgroundColor = .xE5E5E5

        return view
    }()

    lazy var titleLabel: UILabel = {
        let view = UILabel()
        view.font = .xMedium(14)
        view.text = "寄回地址"
        view.textColor = .black
        view.numberOfLines  = 0
        
        return view
    }()

    lazy var copyAdrsssButton: UIButton = {
        let button = UIButton()
        button.layer.borderColor = UIColor.x046626.cgColor
        button.layer.borderWidth = 0.5
        button.setTitle("复制", for: .normal)
        button.setTitleColor(.x046626, for: .normal)
        button.si.viewRadius(2)
        button.addTarget(self, action: #selector(copyAdrsssButtonAction), for: .touchUpInside)
        button.titleLabel?.font = .xRegular(12)
        
        return button
    }()

    lazy var provincesLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(14)
        view.text = ""
        view.textColor = .black
        view.numberOfLines  = 0

        return view
    }()

    lazy var detailedAddressLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(14)
        view.text = ""
        view.textColor = .black
        view.numberOfLines  = 0
        
        return view
    }()
    
    lazy var contactLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(14)
        view.text = ""
        view.textColor = .black
        view.numberOfLines  = 0
        
        return view
    }()

    lazy var provincesDesLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(14)
        view.text = ""
        view.textColor = .x7A7A7A
        view.numberOfLines  = 0
        view.textAlignment = .right
        return view
    }()

    lazy var detailedAddressDesLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(14)
        view.text = ""
        view.textColor = .x7A7A7A
        view.numberOfLines  = 0
        view.textAlignment = .right
        return view
    }()

    lazy var contactDesLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(14)
        view.text = ""
        view.textColor = .x7A7A7A
        view.numberOfLines  = 0
        view.textAlignment = .right
        return view
    }()
}
