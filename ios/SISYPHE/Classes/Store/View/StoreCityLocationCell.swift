//
//  StoreCityLocationCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/11/24.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//


import class RxSwift.DisposeBag
import protocol RxSwift.ReactiveCompatible
import UIKit
import Combine
import let SiSYPHEBase.kMargin

class StoreCityLocationCell: UITableViewCell {

    static let height: CGFloat = 48

    lazy var cityNameLbl = UILabel.label(.xRegular(14), textColor: UIColor.black, text: "")

    lazy var relocateButton = UIButton().then { (button) in
        button.setTitle("重新定位", for: .normal)
        button.contentHorizontalAlignment = .right
        button.titleLabel?.font = .xRegular(14)
        button.setTitleColor(UIColor.adapterColor("#C9A063"), for: .normal)
    }

    lazy var animationImageView = UIImageView(image: R.image.storeLocationRefresh()?.si.imageWithTintColor(color: UIColor.adapterColor("#C9A063")))

    lazy var rotationAnimation = CABasicAnimation(keyPath: "transform.rotation.z").then { (animation) in
        animation.toValue = NSNumber(floatLiteral: Double.pi * 2)
        animation.duration = 1.5
        animation.repeatCount = Float.greatestFiniteMagnitude
        animation.isCumulative = true
    }

    var disposeBag = DisposeBag()

    var isJumpSetting = false


    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.contentView.backgroundColor = .white
        self.selectionStyle = .none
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
        let currentLabel = UILabel()
        currentLabel.font = .xLight(14)
        currentLabel.textColor = .x999999
        currentLabel.text = "当前定位:"

        self.contentView.addSubview(currentLabel)
        self.contentView.addSubview(self.animationImageView)
        self.contentView.addSubview(self.relocateButton)
        self.contentView.addSubview(cityNameLbl)

        currentLabel.snp.makeConstraints { (maker) in
            maker.leading.equalToSuperview().offset(16)
            maker.centerY.equalToSuperview()
        }

        cityNameLbl.snp.makeConstraints { (make) in
            make.left.equalTo(currentLabel.snp.right).offset(10)
            make.centerY.equalTo(currentLabel)
        }

        self.relocateButton.snp.makeConstraints { (maker) in
            maker.right.equalTo(-kMargin)
            maker.width.equalTo(80)
            maker.height.equalTo(34)
            maker.centerY.equalToSuperview()
        }

        self.animationImageView.snp.makeConstraints { (maker) in
            maker.right.equalTo(relocateButton.snp.left).offset(15)
            maker.centerY.equalTo(relocateButton)
        }


//        self.animationImageView.snp.makeConstraints { (maker) in
//            maker.left.equalTo(self.cityButton.snp.right).offset(16)
//            maker.centerY.equalTo(self.cityButton).offset(2)
//        }
//
//
//        self.relocateButton.snp.makeConstraints { (maker) in
//            maker.top.equalTo(self.cityButton)
//            maker.left.equalTo(self.cityButton.snp.right).offset(16)
//            maker.width.equalTo(70)
//            maker.height.equalTo(34)
//        }
    }
    
    var locationSub: Cancellable?

    func bind() {
        locationSub = LocationManager.instance.$status.sink(receiveValue: { [weak self] (status) in
            guard let self = self else { return }
            self.animationImageView.layer.removeAllAnimations()
            switch status {
            case .notDetermined, .locating:
                break
            case .located:
                self.isJumpSetting = false
                self.relocateButton.setTitle("重新定位", for: .normal)
                self.cityNameLbl.text = LocationManager.instance.currentCity

                self.relocateButton.isHidden = true
                self.animationImageView.isHidden = true

            case .failed,.unauthorized:

                self.relocateButton.isHidden = false
                self.animationImageView.isHidden = false

                self.relocateButton.setTitle("重新定位", for: .normal)
                self.cityNameLbl.text = "定位失败"
                if status == .unauthorized && self.isJumpSetting == true {
                    self.isJumpSetting = false
                    self.openBtnClick()
                }

            }
        })
        self.relocateButton.rx.tap.subscribe(onNext: { [weak self] (_) in
            guard let self = self else { return }
            self.relocateButton.setTitle("定位中..", for: .normal)
            self.locateAnimation()
            DispatchQueue.main.asyncAfter(deadline: .now() + .milliseconds(1500)) {
                if LocationManager.instance.status != .located {
                    self.isJumpSetting = true
                }
                LocationManager.instance.start()
            }
        }).disposed(by: self.disposeBag)
    }

    func locateAnimation() {
        self.animationImageView.layer.add(self.rotationAnimation, forKey: "rotationAnimation")
    }

    func openBtnClick() {
        if let url = URL(string: UIApplication.openSettingsURLString),UIApplication.shared.canOpenURL(url) {
            UIApplication.shared.open(url)
        }
    }


}
