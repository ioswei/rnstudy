//
//  StoreOrderHeaderCell.swift
//  SISYPHE
//
//  Created by Link on 2023/7/10.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import UIKit
import SnapKit
import SwifterSwift
import Then


class StoreOrderHeaderCell: UITableViewCell {

    static let contentHeight: CGFloat = 200.fit

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        clipsToBounds = true
        viewLayout()
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func viewLayout() {
        contentView.addSubviews([contentInfoView, headerTopView,
            contentLogoView,
        ])
        
        headerTopView.snp.makeConstraints { make in
            make.leading.top.trailing.equalToSuperview()
            make.height.equalTo(12.fit)
        }
        
        contentInfoView.snp.makeConstraints { make in
            make.leading.trailing.equalToSuperview()
            make.top.equalTo(self.headerTopView.snp.bottom)
        }

        contentLogoView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(contentInfoView.snp.top).offset(-10.fit)
        }

        contentInfoView.addSubviews([
            storeNameLabel,
            addressIconImageView, addressLabel,
        ])
        
        storeNameLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalToSuperview().offset(48.fit)
            make.width.equalTo(270.fit)
        }
        
        addressLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview().offset(5.5)
            make.width.lessThanOrEqualTo(182.fit)
            make.top.equalTo(self.storeNameLabel.snp.bottom).offset(12)
        }
        
        addressIconImageView.snp.makeConstraints { make in
            make.top.equalTo(self.addressLabel).offset(3.fit)
            make.right.equalTo(self.addressLabel.snp.left).offset(-4.fit)
            make.size.equalTo(CGSize(width: 12, height: 12).fit)
        }

//        contentInfoView.subviews.forEach { subview in
//            subview.isHidden = true
//        }
    }

    var toolBarStyle: StoreToolBarStyle = .conventional

    var stationType: StoreLogoType = .green {
        didSet {
//            var padding = 0
            var suffix = ""
            var color: UIColor?
            switch self.stationType {
            case .red:
//                padding = 1
                suffix = "red"
                color = UIColor(hex: 0x710C00)
            case .black:
//                padding = 4
                suffix = "black"
                color = .black
            default:
//                padding = 2
                suffix = "green"
                color = UIColor(hex: 0x055621)
            }
//            self.contentLogoView.snp.updateConstraints { make in
//                make.top.equalToSuperview().offset(padding)
//            }
            self.headerTopView.backgroundColor = color
//            self.contentBottomImageView.image = UIImage(named: "kingkong_bg_\(suffix)")
            self.contentInfoView.image = UIImage(named: "store_order_bg_\(suffix)")
            self.contentLogoView.image = UIImage(named: "store_order_logo_\(suffix)")
        }
    }

    lazy var model: StoreInfoModel = StoreInfoModel() {
        didSet {
            let info = model
            contentInfoView.subviews.forEach({ $0.isHidden = false })
            storeLabelView.model = info
            storeNameLabel.text = info.showName
            storeNameLabel.font = .xMedium(info.showName.count > 10 ? 18 : 20)
            let address = info.cityAddressName + info.areaAddressName + info.addressDetail
            addressLabel.text = address
            addressLabel.si.lineHeight(16, .center, lineBreakMode: .byTruncatingTail)
        }
    }

    lazy var addressIconImageView = UIImageView().then { iconImageView in
        iconImageView.image = R.image.kingkong_adress_convent()
        iconImageView.rx.tapGesture().when(.recognized).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            let navigationModalView = NavigationModalView()
            navigationModalView.show(with: self.model)
            Tracker.track(event: SysAnalyticsVirtualStoreEventName.xxfmirrorstore_details_navigation.rawValue)
        }).disposed(by: self.rx.disposeBag)
    }

    lazy var addressLabel = UILabel().then { maker in
        maker.textColor = UIColor.adapterColor("#412600")
        maker.font = .xRegular(12.fit)
        maker.numberOfLines = 3
        maker.textAlignment = .center
        maker.text = "中山北路3300号地上四层L4155、L4256号"
        maker.si.lineHeight(16)

        maker.rx.tapGesture().when(.recognized).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            let navigationModalView = NavigationModalView()
            navigationModalView.show(with: self.model)
            Tracker.track(event: SysAnalyticsVirtualStoreEventName.xxfmirrorstore_details_navigation.rawValue)
        }).disposed(by: self.rx.disposeBag)
    }

    private lazy var storeNameLabel = UILabel().then { storeNameLable in
        storeNameLable.textAlignment = .center
        storeNameLable.font = .xMedium(20)
        storeNameLable.text = "上海月星环球港店"
        storeNameLable.textColor = .black
    }

    private lazy var storeLabelView = StoreLabelView().then { maker in
        maker.type = .detail
    }

    private lazy var headerTopView: UIView = {
        let headerTopView = UIView()
        return headerTopView
    }()

    private lazy var contentInfoView = UIImageView().then { contentInfoView in
        contentInfoView.contentMode = .scaleAspectFill
        contentInfoView.isUserInteractionEnabled = true
    }

    private lazy var contentLogoView = UIImageView().then { contentLogoView in
        contentLogoView.contentMode = .scaleAspectFill
    }

}
