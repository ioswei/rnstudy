//
//  SKUAmountCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/7/9.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import class RxSwift.DisposeBag
import protocol RxSwift.ReactiveCompatible
import enum SiSYPHEBase.VerticalAlignment
import let SiSYPHEBase.QWidthScreen

import UIKit
import RxCocoa

import SiSYPHEUIKit

class SKUCounterCell: UICollectionViewCell {
    let counter = QCountView()

    var disposeBag = DisposeBag()

    var countUpdated: ((Int) -> Void)?

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
        self.bind()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func prepareForReuse() {
        super.prepareForReuse()
        self.disposeBag = DisposeBag()
        self.bind()
    }

    func viewLayout() {
        self.contentView.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(16)
            maker.centerY.equalToSuperview()
        }
        self.contentView.addSubview(self.counter)
        self.counter.snp.makeConstraints { maker in
            maker.width.equalTo(72)
            maker.trailing.equalToSuperview().offset(-16)
            maker.centerY.equalToSuperview()
        }
        self.contentView.addSubview(self.buyLimitLable)
        self.buyLimitLable.snp.makeConstraints { make in
            make.left.equalTo(titleLabel.snp.left)
            make.right.equalTo(-16)
            make.height.equalTo(32)
            make.top.equalTo(titleLabel.snp.bottom).offset(16)
        }
    }

    var isPreSales: Bool = false {
        didSet {
            self.buyLimitLable.isHidden = !isPreSales
            if self.isPreSales {
                self.titleLabel.snp.remakeConstraints { maker in
                    maker.leading.equalToSuperview().offset(16)
                    maker.top.equalToSuperview().offset(4)
                }

                self.counter.snp.remakeConstraints { maker in
                    maker.width.equalTo(72)
                    maker.trailing.equalToSuperview().offset(-16)
                    maker.centerY.equalTo(self.titleLabel.snp.centerY)
                }
            } else {
                self.titleLabel.snp.remakeConstraints { maker in
                    maker.leading.equalToSuperview().offset(16)
                    maker.top.equalToSuperview().offset(4)
                }

                self.counter.snp.remakeConstraints { maker in
                    maker.width.equalTo(72)
                    maker.trailing.equalToSuperview().offset(-16)
                    maker.centerY.equalTo(self.titleLabel.snp.centerY)
                }
            }
        }
    }

    lazy var titleLabel: UILabel = UILabel().then { lable in
        lable.font = .font_title_04_500()
        lable.textColor = .black
        lable.textAlignment = .left
        lable.text = "购买数量"
    }

    lazy var buyLimitLable: UIButton = UIButton().then { label in
        label.isUserInteractionEnabled = false
        label.setTitleColor(UIColor(hex: 0xE91331)!, for: .normal)
        label.titleLabel?.font = .xRegular(12)
        label.contentVerticalAlignment = .center
        label.contentHorizontalAlignment = .left
        label.backgroundColor = UIColor(hex: 0xFEF4F4)!
        label.layer.borderColor = UIColor(hex: 0xE91331)!.withAlphaComponent(0.5).cgColor
        label.layer.borderWidth = 0.5
        label.si.viewRadius(4)
        label.contentEdgeInsets = UIEdgeInsets.init(top: 0, left: 32, bottom: 0, right: 0)
        label.isHidden = true

        let icon = UIImageView(image: R.image.orderConfirmLimited())
        label.addSubview(icon)
        icon.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(12)
            make.width.height.equalTo(16)
            make.centerY.equalToSuperview()
        }
    }

    func bind() {
        self.counter.countObject.subscribe(onNext: { [weak self] count in
            guard let self = self else { return }
            let countWidth = "\(count)".si.widthForComment(font: .xRegular(14))
            self.counter.snp.updateConstraints { maker in
                maker.width.equalTo(max(72, countWidth + 44))
            }
        }).disposed(by: self.disposeBag)
        self.counter.countObject
            .debounce(RxTimeInterval.milliseconds(250), scheduler: MainScheduler.instance)
            .subscribe(onNext: { [weak self] count in
                self?.countUpdated?(count)
            }).disposed(by: self.rx.disposeBag)
    }

    static func size(preSales: Bool = false) -> CGSize {
        if preSales {
            return CGSize(width: QWidthScreen, height: 46 + 24 + 8)
        }
        return CGSize(width: QWidthScreen, height: 50)
    }
}
