//
//  UGCSearchResultCell.swift
//  SISYPHE
//
//  Created by alw on 2022/11/28.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import Then
import SnapKit
import SwifterSwift
import let SiSYPHEBase.kMargin

class UGCSearchResultCell: UITableViewCell {


    lazy var coverImageView = ImageShadowBaseView().then { imageView in
        imageView.style = ImageShadowBaseViewStyle.high.shadowLayerType
        imageView.coverImageView.addBorder()
        imageView.addSubview(self.preSaleLabel)
    }

    lazy var preSaleLabel = UILabel.advanceBuyLabel()

    lazy var nameLabel = UILabel().then { (label) in
        label.font = .sBold(14)
        label.textColor = .xBlack(0.9)
        label.numberOfLines = 1
    }

    lazy var authorLabel = UILabel().then { (label) in
        label.font = .sRegular(11)
        label.textColor = .x7A7A7A
    }

    lazy var pressLabel = UILabel().then { (label) in
        label.font = .sRegular(11)
        label.textColor = .x7A7A7A
    }

    lazy var wrapView = UIView().then { (view) in
        view.backgroundColor = UIColor.adapterColor("#F0F0F0")
        view.cornerRadius = 4.0
    }

    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.viewLayout()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func viewLayout() {

        self.contentView.addSubview(self.wrapView)
        self.wrapView.snp.makeConstraints { maker in
            maker.top.equalToSuperview()
            maker.left.equalTo(kMargin)
            maker.right.equalTo(-kMargin)
            maker.height.equalTo(84)
            maker.bottom.equalTo(-12)
        }

        self.wrapView.addSubview(self.coverImageView)
        self.coverImageView.snp.makeConstraints { (maker) in
            maker.size.equalTo(CGSize(width: 56, height: 84))
            maker.leading.equalToSuperview()
            maker.top.equalToSuperview()
        }

        self.wrapView.addSubview(self.nameLabel)
        self.nameLabel.snp.makeConstraints { (maker) in
            maker.top.equalTo(self.coverImageView).offset(12)
            maker.left.equalTo(self.coverImageView.snp.right).offset(10)
            maker.trailing.equalToSuperview().offset(-10)
        }

        self.wrapView.addSubview(self.authorLabel)
        self.authorLabel.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(self.nameLabel)
            maker.top.equalTo(nameLabel.snp.bottom).offset(2)
        }

        self.wrapView.addSubview(self.pressLabel)
        self.pressLabel.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(self.authorLabel)
            maker.top.equalTo(self.authorLabel.snp.bottom).offset(2)
        }


    }


    var model = GoodsResultModel() {
        didSet {
            self.coverImageView.exp_loadImagePath(path: model.appImgUrl, placeholder: R.image.store_goods_pld(), true)
            self.authorLabel.text = model.authorName
            self.pressLabel.text = model.pressName
            self.nameLabel.text = model.appShowName
        }
    }

}
