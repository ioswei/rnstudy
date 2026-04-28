//
//  ArticleCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/12/17.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import UIKit


class ArticleCell: UITableViewCell {

    lazy var backgroundCornerView = UIView().then { (view) in
        view.backgroundColor = .white
        view.cornerRadius = 4
    }

    lazy var coverImageView = ImageCommodityView().then { (imageView) in
        imageView.cornerRadius = 4
        imageView.addSubview(self.amountLabel)
        self.amountLabel.snp.makeConstraints { (maker) in
            maker.leading.equalToSuperview().offset(4)
            maker.bottom.equalToSuperview().offset(-4)
            maker.height.equalTo(16)
        }
    }

    lazy var shadowImageView = UIImageView().then { view in
        view.image = R.image.book_no_Image_shadow()
        view.contentMode = .scaleAspectFit
    }

    lazy var amountLabel = UILabel().then { (label) in
        label.font = .xRegular(10)
        label.textColor = .xWhite(0.8)
        label.backgroundColor = .xBlack(0.5)
        label.cornerRadius = 2
        label.isHidden = true
    }

    lazy var titleLabel = UILabel().then { (label) in
        label.font = .sBold14
        label.textColor = .xBlack(0.9)
        label.numberOfLines = 2
        label.setContentHuggingPriority(.defaultLow, for: .vertical)
    }

    lazy var briefLabel = UILabel().then { (label) in
        label.font = .xLight(14)
        label.textColor = .xBlack(0.5)
        label.numberOfLines = 4
        label.setContentHuggingPriority(.defaultHigh, for: .vertical)
    }

    lazy var emptyLbl = UILabel().then { (label) in
        label.font = .sBold14
        label.textColor = .black
        label.text = "此内容已被删除"
        label.isHidden = true
    }

    lazy var timeLbl = UILabel.label(.xRegular(12), textColor: UIColor.adapterColor("#999999"), text: "")

    var model: ArticleListModel? {
        didSet {
            guard let subjectModel = self.model else { return }

            if let thumbUpTime = model?.thumbUpTime, thumbUpTime.count > 0 {
                self.timeLbl.text = "\(thumbUpTime) 赞过"
            }

            if subjectModel.status == .release {
                self.coverImageView.si.loadBookImagePath(path: subjectModel.showImgDTO.showListImg?.first,
                                                  placeholder: R.image.store_goods_pld(), true)
                self.titleLabel.isHidden =  false
                self.briefLabel.isHidden = false
                self.emptyLbl.isHidden = true
                self.titleLabel.text = subjectModel.title
                self.briefLabel.text = subjectModel.description
                self.amountLabel.isHidden = subjectModel.goodsCount == 0
                self.amountLabel.text = "  \(subjectModel.goodsCount)本  "
                if subjectModel.goodsCount > 1 {
                    self.shadowImageView.image = R.image.book_no_Image_shadow()
                } else {
                    self.shadowImageView.image = R.image.book_no_Image_shadow_single()
                }
                briefLabel.si.setLineHeight(2)

            } else {
                self.coverImageView.image = R.image.store_goods_pld()
                self.titleLabel.isHidden = true
                self.briefLabel.isHidden = true
                self.amountLabel.isHidden = true
                self.emptyLbl.isHidden = false
                if subjectModel.status == .delete {
                    emptyLbl.text = "此内容已被删除"
                } else {
                    emptyLbl.text = "此内容已被作者撤回"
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

    func viewLayout() {
        self.contentView.backgroundColor = .xFAFAFA
        self.contentView.addSubview(self.backgroundCornerView)
        self.backgroundCornerView.snp.makeConstraints { (maker) in
            maker.leading.equalToSuperview().offset(16)
            maker.trailing.equalToSuperview().offset(-16)
            maker.top.equalToSuperview().offset(8)
            maker.bottom.equalToSuperview().offset(-8)
        }

        self.backgroundCornerView.addSubview(self.shadowImageView)
        self.backgroundCornerView.addSubview(self.coverImageView)
        self.coverImageView.snp.makeConstraints { (maker) in
            maker.size.equalTo(CGSize(width: 80, height: 121))
            maker.leading.equalToSuperview().offset(12)
            maker.top.equalToSuperview().offset(12)
            maker.bottom.equalToSuperview().offset(-12)
        }

        self.shadowImageView.snp.makeConstraints { (maker) in
            maker.top.bottom.equalTo(coverImageView)
            maker.width.equalTo(12)
            maker.left.equalTo(coverImageView.snp.right).offset(-3)
        }

        self.backgroundCornerView.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.shadowImageView.snp.right).offset(12)
            maker.top.equalTo(self.shadowImageView)
            maker.right.equalToSuperview().offset(-12)
        }

        self.backgroundCornerView.addSubview(self.emptyLbl)
        self.emptyLbl.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.shadowImageView.snp.right).offset(12)
            maker.top.trailing.bottom.equalToSuperview()
        }

        self.backgroundCornerView.addSubview(self.timeLbl)
        self.timeLbl.snp.makeConstraints { make in
            make.left.equalTo(titleLabel)
            make.bottom.equalTo(coverImageView)
        }


        self.backgroundCornerView.addSubview(self.briefLabel)
        self.briefLabel.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(self.titleLabel)
            maker.top.equalTo(self.titleLabel.snp.bottom).offset(9)
            maker.bottom.lessThanOrEqualTo(-15)
        }


    }
}
