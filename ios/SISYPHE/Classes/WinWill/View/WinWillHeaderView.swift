//
//  WinWillHeaderView.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/5/24.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import UIKit
import SnapKit
import SwifterSwift
import Then

class WinWillHeaderView: UIView {
    
    private static let buildingHeight = 458 * (QWidthScreen / 375.0)
    static let height = buildingHeight - 44 + QHeightStatus + 2.fit
    static let frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: height)
    
    let building = UIImageView().setWinWillImage("winwill-top-building")
    let logo = UIImageView().setWinWillImage("winwill-logo")
    lazy var addressIcon = UIImageView().then { imageView in
        imageView.contentMode = .center
        imageView.image = R.image.kingkong_adress_winwill()
        imageView.rx.tapGesture().when(.recognized).subscribe(onNext: {[weak self] _ in
            guard let self = self , let info = self.storeInfo else { return }
            let navigationModalView = NavigationModalView()
            navigationModalView.show(with: info)
            Tracker.track(event: SysAnalyticsVirtualStoreEventName.xxfmirrorstore_details_navigation.rawValue)
        }).disposed(by: self.rx.disposeBag)
        
    }
    lazy var addressLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .xWhite(0.7)
        label.text = "地址：重庆市渝中区瑞天路58号"
        label.rx.tapGesture().when(.recognized).subscribe(onNext: {[weak self] _ in
            guard let self = self , let info = self.storeInfo else { return }
            let navigationModalView = NavigationModalView()
            navigationModalView.show(with: info)
            Tracker.track(event: SysAnalyticsVirtualStoreEventName.xxfmirrorstore_details_navigation.rawValue)
        }).disposed(by: self.rx.disposeBag)
    }
    let typeLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textAlignment = .center
        label.textColor = UIColor(hex: 0xEA6900)
        label.backgroundColor = UIColor(hex: 0xEA6900, transparency: 0.11)
        label.borderColor = UIColor(hex: 0xEA6900)
        label.borderWidth = 0.5
        label.cornerRadius = 11
        label.text = "西西弗总部概念店"
    }
    let cornerView = UIView().then { view in
        UIColor.getWinwillPatternImage("winwill-detail-background") { [weak view] color in
            view?.backgroundColor = color
        }
        view.cornerRadius = 20.fit
    }
    var storeInfo: StoreInfoModel? {
        didSet {
            guard let info = self.storeInfo else { return }
            let address = info.cityAddressName + info.areaAddressName + info.addressDetail
            self.addressLabel.text = "地址：\(address)"
        }
    }
    
    private lazy var backgroundView = UIView().then { view in
        view.backgroundColor = UIColor(hex: 0x060B1B)
    }
    
    private lazy var contentView = UIView().then { view in
        view.clipsToBounds = true
        view.addSubview(self.cornerView)
        self.cornerView.snp.makeConstraints { make in
            make.leading.trailing.equalToSuperview()
            make.bottom.equalToSuperview().offset(20.fit)
            make.height.equalTo(40.fit)
        }
        view.addSubviews([self.logo, self.addressIcon, self.addressLabel, self.typeLabel])
        self.logo.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalToSuperview().offset(110.fit)
            make.size.equalTo(CGSize(width: 260, height: 80).fit)
        }
        self.addressLabel.snp.makeConstraints { make in
            make.left.equalTo(self.addressIcon.snp.right).offset(6)
            make.centerX.equalToSuperview().offset(9)
            make.centerY.equalTo(self.addressIcon)
        }
        self.addressIcon.snp.makeConstraints { make in
            make.width.height.equalTo(12)
            make.top.equalTo(self.logo.snp.bottom).offset(16)
        }
        self.typeLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(self.addressIcon.snp.bottom).offset(12)
            make.size.equalTo(CGSize(width: 120, height: 22))
        }
    }
    
    private var offsetY: CGFloat = 0
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.clipsToBounds = false
        self.addSubview(self.backgroundView)
        self.backgroundView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        self.addSubview(self.building)
        self.building.snp.makeConstraints { make in
            make.leading.trailing.equalToSuperview()
            make.bottom.equalToSuperview().offset(-2.fit)
            make.height.equalTo(Self.buildingHeight)
        }
        self.addSubview(self.contentView)
        self.contentView.snp.makeConstraints { make in
            make.leading.trailing.bottom.equalToSuperview()
            make.top.equalTo(self.building)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func updateOffset(_ offset: CGPoint) {
        if offset.y > 0 {
            if self.offsetY != 0 {
                self.offsetY = 0
                self.backgroundView.snp.updateConstraints { make in
                    make.top.equalToSuperview()
                }
            }
        } else {
            self.offsetY = min(0, offset.y)
            self.backgroundView.snp.updateConstraints { make in
                make.top.equalToSuperview().offset(self.offsetY)
            }
        }
    }
    
}
