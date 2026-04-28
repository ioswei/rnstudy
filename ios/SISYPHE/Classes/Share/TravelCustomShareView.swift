//
//  TravelCustomShareView.swift
//  SISYPHE
//
//  Created by AWL on 2021/11/4.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import enum SiSYPHEBase.VerticalAlignment
import class SiSYPHEBase.SISLabel
import let SiSYPHEBase.QWidthScreen
import UIKit
import Then
import SnapKit
import SwifterSwift


class TravelCustomShareView: UIView {

    static let height = 92 + (QWidthScreen - 40) * (407.0 / 335.0)
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.addSubview(self.topImageView)
        self.addSubview(self.bottomView)

        self.topImageView.addSubviews([self.nameLabel, self.leftLine, self.rightLine,  self.soloIMG, self.addressLabel, self.locationImageView])

        self.bottomView.addSubview(self.bookShopImageView)
        self.bottomView.addSubview(self.qrCodeImageView)
        self.bottomView.addSubview(self.qrCodeIntroduceLabel)
        self.viewLayout()
    }

    required init?(coder aDecoder: NSCoder) {
        super.init(coder: aDecoder)
    }

    override func layoutSubviews() {
        super.layoutSubviews()
    }

    // MARK: - Setter
    var shareModel: ShareModel? {
        didSet {
            guard shareModel != nil else {
                return
            }
            self.nameLabel.text = self.shareModel?.storeName ?? ""
            self.addressLabel.text = (self.shareModel?.storeAddress ?? "")
            self.addressLabel.si.lineHeight(17)
            let shareUrl = (self.shareModel?.shareUrl ?? "").removingPercentEncoding ?? ""
            self.qrCodeImageView.image = UIImage.createClearQRCodeImage(text: shareUrl)
        }
    }
    // MARK: - Getter
    lazy var topImageView = UIImageView().then {
//        $0.contentMode = .scaleAspectFill
        $0.backgroundColor = .clear
        $0.clipsToBounds = true
        $0.image = R.image.store_travel_share_logo()
    }
    lazy var bottomView = UIView().then {
        $0.backgroundColor = .white
    }

    lazy var locationImageView = UIImageView().then {
        $0.image = R.image.store_travel_share_location()
    }

    lazy var nameLabel = UILabel().then {
        $0.textColor = UIColor.adapterColor("#6F6F6F")
        $0.font = .xRegular(12)
        $0.textAlignment = .justified
        $0.numberOfLines = 2
    }

    lazy var addressLabel = SISLabel().then {
        $0.textColor = UIColor.black
        $0.font = .xRegular(12)
        $0.textAlignment = .center
        $0.verticalAlignment = VerticalAlignment.VerticalAlignmentTop
        $0.numberOfLines = 2
    }

    private lazy var bookShopImageView = UIImageView().then {
        $0.contentMode = .scaleAspectFit
        $0.clipsToBounds = true
        $0.image = R.image.ic_share_logo()
    }

    lazy var leftLine = UIImageView(image: R.image.left_line()).then { view in
        view.alpha = 0.6
    }

    lazy var rightLine = UIImageView(image: R.image.right_line()).then { view in
        view.alpha = 0.6
    }

    lazy var soloIMG = UIImageView(image: R.image.store_travel_share_solo())

    private lazy var qrCodeImageView = UIImageView().then {
        $0.contentMode = .scaleAspectFit
        $0.clipsToBounds = true
    }

    private lazy var qrCodeIntroduceLabel = UILabel().then {
        $0.text = "西西弗APP"
        $0.textColor = .xBlack(0.65)
        $0.font = .xRegular(9.fit)
        $0.textAlignment = .center
    }
}

extension TravelCustomShareView {

    // MARK: - Layout
    func viewLayout() {
        self.topImageView.snp.makeConstraints { (maker) in
            maker.top.left.right.equalToSuperview()
        }

        self.nameLabel.snp.makeConstraints { (maker) in
            maker.centerX.equalToSuperview()
            maker.top.equalToSuperview().offset(16)
        }

        leftLine.snp.makeConstraints { maker in
            maker.centerY.equalTo(nameLabel)
            maker.right.equalTo(nameLabel.snp.left).offset(-16)
        }
        rightLine.snp.makeConstraints { maker in
            maker.centerY.equalTo(nameLabel)
            maker.left.equalTo(nameLabel.snp.right).offset(16)
        }

        soloIMG.snp.makeConstraints { make in
            make.top.equalTo(nameLabel.snp.bottom).offset(14)
            make.centerX.equalTo(nameLabel)
        }

        self.addressLabel.snp.makeConstraints { (maker) in
            maker.top.equalTo(soloIMG.snp.bottom).offset(12)
            maker.centerX.equalTo(nameLabel).offset(9)
        }

        self.locationImageView.snp.makeConstraints { (maker) in
            maker.width.height.equalTo(14)
            maker.top.equalTo(addressLabel).offset(2)
            maker.right.equalTo(addressLabel.snp.left).offset(-4)
        }

        self.bottomView.snp.makeConstraints { (maker) in
            maker.top.equalTo(topImageView.snp.bottom).offset(0)
            maker.left.bottom.right.equalToSuperview()
        }

        self.bookShopImageView.snp.makeConstraints { (maker) in
            maker.width.equalTo(79.fit)
            maker.height.equalTo(45.fit)
            maker.left.equalTo(20)
            maker.centerY.equalTo(qrCodeImageView).offset(6)
        }

        self.qrCodeImageView.snp.makeConstraints { (maker) in
            maker.top.equalTo(14)
            maker.size.equalTo(CGSize(width: 48.fit, height: 48.fit))
            maker.right.equalTo(-20)
            maker.bottom.equalTo(qrCodeIntroduceLabel.snp.top).offset(-6)
        }

        self.qrCodeIntroduceLabel.snp.makeConstraints { (maker) in
            maker.centerX.equalTo(qrCodeImageView)
            maker.height.equalTo(12.fit)
            maker.bottom.equalTo(bottomView.snp.bottom).offset(-16)
        }
    }

}
