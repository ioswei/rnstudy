//
//  StoreOrderTravelHeaderCell.swift
//  SISYPHE
//
//  Created by Link on 2023/7/12.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import UIKit
import SnapKit
import SwifterSwift
import Then


class StoreOrderTravelHeaderCell: UITableViewCell {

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
        contentView.addSubviews([contentInfoView, headerTopView])
        
        headerTopView.snp.makeConstraints { make in
            make.leading.top.trailing.equalToSuperview()
            make.height.equalTo(12.fit)
        }
        
        contentInfoView.snp.makeConstraints { make in
            make.leading.trailing.equalToSuperview()
            make.top.equalTo(self.headerTopView.snp.bottom)
        }

        contentInfoView.addSubviews([
            addressIconImageView, addressLabel,
        ])
        
        addressLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(32.fit)
            make.width.lessThanOrEqualTo(182.fit)
            make.top.equalTo(self.headerTopView.snp.bottom).offset(94.fit)
        }
        
        addressIconImageView.snp.makeConstraints { make in
            make.top.equalTo(self.addressLabel).offset(3.fit)
            make.right.equalTo(self.addressLabel.snp.left).offset(-4.fit)
            make.size.equalTo(CGSize(width: 12, height: 12).fit)
        }
    }

    lazy var model: StoreInfoModel = StoreInfoModel() {
        didSet {
            let info = model
            contentInfoView.subviews.forEach({ $0.isHidden = false })
            storeLabelView.model = info
            let address = info.cityAddressName + info.areaAddressName + info.addressDetail
            addressLabel.text = address
            addressLabel.si.lineHeight(16, .center, lineBreakMode: .byTruncatingTail)
        }
    }

    lazy var addressIconImageView = UIImageView().then { iconImageView in
        iconImageView.image = R.image.kingkong_adress_travel()
        iconImageView.rx.tapGesture().when(.recognized).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            let navigationModalView = NavigationModalView()
            navigationModalView.show(with: self.model)
            Tracker.track(event: SysAnalyticsVirtualStoreEventName.xxfmirrorstore_details_navigation.rawValue)
        }).disposed(by: self.rx.disposeBag)
    }

    lazy var addressLabel = UILabel().then { maker in
        maker.textColor = .x333333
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

    private lazy var storeLabelView = StoreLabelView().then { maker in
        maker.type = .detail
    }

    private lazy var headerTopView: UIView = {
        let headerTopView = UIView()
        headerTopView.backgroundColor = .adapterColor("#1A1919")
        return headerTopView
    }()

    private lazy var contentInfoView = UIImageView().then { contentInfoView in
        contentInfoView.contentMode = .scaleAspectFill
        contentInfoView.isUserInteractionEnabled = true
        contentInfoView.image = R.image.store_order_bg_shanghai()
    }
}
