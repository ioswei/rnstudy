//
//  WinWillShareView.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/6/1.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import UIKit
import SnapKit
import Then


class WinWillShareView: UIView {

    static let height: CGFloat = 92 + (QWidthScreen) * (814.0 / 668.0)

    lazy var bottomView = UIView().then { view in
        view.backgroundColor = .white
        let logo = UIImageView(image: R.image.ic_share_logo())
        view.addSubview(logo)
        logo.snp.makeConstraints { maker in
            maker.centerY.equalToSuperview().offset(-1)
            maker.leading.equalToSuperview().offset(19)
        }
        view.addSubview(self.qrCode)
        self.qrCode.snp.makeConstraints { maker in
            maker.width.height.equalTo(48)
            maker.top.equalToSuperview().offset(15)
            maker.trailing.equalToSuperview().offset(-19)
        }
        let label = UILabel()
        label.font = .xRegular(9)
        label.textColor = .xBlack(0.65)
        label.text = "西西弗APP"
        view.addSubview(label)
        label.snp.makeConstraints { maker in
            maker.centerX.equalTo(self.qrCode)
            maker.top.equalTo(self.qrCode.snp.bottom).offset(4)
        }
    }
    let qrCode = UIImageView()
    let card = UIImageView().setWinWillImage("winwill-share-card")

    var shareModel: ShareModel? {
        didSet {
            guard let model = self.shareModel else { return }
            let shareUrl = model.shareUrl?.removingPercentEncoding ?? ""
            self.qrCode.image = UIImage.createClearQRCodeImage(text: shareUrl)
        }
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.addSubview(self.bottomView)
        self.bottomView.snp.makeConstraints { maker in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.height.equalTo(92)
        }
        self.addSubview(self.card)
        self.card.snp.makeConstraints { maker in
            maker.leading.top.trailing.equalToSuperview()
            maker.bottom.equalTo(self.bottomView.snp.top)
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

}
