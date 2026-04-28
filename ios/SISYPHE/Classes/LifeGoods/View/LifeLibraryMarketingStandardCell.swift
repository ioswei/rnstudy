//
//  LifeLibraryMarketingStandardCell.swift
//  SISYPHE
//
//  Created by blank on 2023/4/19.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import UIKit
import let SiSYPHEBase.kMargin

class LifeLibraryMarketingStandardCell: UITableViewCell {
    var selectGoodsItmeBlock: ((GoodsResultModel) -> Void)?

    var collectionHeight: CGFloat = 0
    var data: LifeLibraryFloorModel = LifeLibraryFloorModel() {
        didSet {
            if oldValue == data {
                return
            }
            let width = (LifeLibraryMarketingStandardSubCell.imageWidth + LifeLibraryMarketingStandardSubCell.sapce) * CGFloat(data.goods.count)
            let array = data.goods.filter { ($0.goodsActivityDTOS?.count ?? 0) > 0 }
            self.collectionHeight = array.count > 0 ? LifeLibraryMarketingStandardSubCell.height + LifeLibraryMarketingStandardSubCell.activityDisplayHieght : LifeLibraryMarketingStandardSubCell.height
            self.collectionView.snp.updateConstraints { make in
                make.width.equalTo(min(QWidthScreen - kMargin, width))
                make.height.equalTo(self.collectionHeight)
            }
            self.titleLabel.text = data.title
            collectionView.reloadData()
        }
    }

    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }

    override func setSelected(_ selected: Bool, animated: Bool) {
        super.setSelected(selected, animated: animated)

        // Configure the view for the selected state
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        clipsToBounds = true
        backgroundColor = .white
        setUpUI()
    }

    private func setUpUI() {
        contentView.addSubview(titleLabel)
        contentView.addSubview(lookMoreView)
        contentView.addSubview(collectionView)

        titleLabel.setContentHuggingPriority(.defaultHigh, for: .horizontal)
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(kMargin)
            make.top.equalTo(12)
            make.right.lessThanOrEqualTo(self.lookMoreView.snp.left).offset(-2)
        }

        lookMoreView.snp.makeConstraints { make in
            make.centerY.equalTo(self.titleLabel.snp.centerY)
            make.right.equalTo(-kMargin)
        }

        collectionView.snp.makeConstraints { make in
            make.top.equalTo(self.lookMoreView.snp.bottom).offset(2)
            make.left.equalTo(kMargin)
            make.width.equalTo(0)
            make.height.equalTo(LifeLibraryMarketingStandardSubCell.height)
            make.bottom.equalTo(self.contentView.snp.bottom)
        }
    }

    private lazy var titleLabel = UILabel().then { label in
        label.textColor = .black
        label.font = .xMedium(16)
    }

    private lazy var lookMoreView = UIView().then { view in
        let label = UILabel()
        label.font = .xRegular(12.fit)
        label.textColor = .x999999
        label.text = "全部"

        let arrow = UIImageView()
        let image = R.image.home_card_more_arrow()?.si.imageWithTintColor(color: .x999999)
        arrow.image = image
        view.addSubviews([label, arrow])
        arrow.snp.makeConstraints { maker in
            maker.centerY.equalToSuperview()
            maker.right.equalToSuperview()
        }
        label.snp.makeConstraints { maker in
            maker.left.top.bottom.equalToSuperview()
            maker.right.equalTo(arrow.snp.left).offset(-2.fit)
            maker.centerY.equalToSuperview()
        }
    }

    private lazy var collectionView: UICollectionView = {
        let layout = HorizontalLeftAlignmentLayout()
        layout.scrollDirection = .horizontal
        layout.sectionInset = UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 0)
        layout.minimumInteritemSpacing = 0

        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .clear
        collectionView.register(cellWithClass: LifeLibraryMarketingStandardSubCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.showsHorizontalScrollIndicator = false
        collectionView.contentInset = UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 0)
        return collectionView
    }()
}

extension LifeLibraryMarketingStandardCell: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    func numberOfSections(in collectionView: UICollectionView) -> Int {
        return 1
    }

    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return data.goods.count
    }

    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: LifeLibraryMarketingStandardSubCell.self, for: indexPath)
        cell.data = data.goods[indexPath.row]
        return cell
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        return CGSize(width: LifeLibraryMarketingStandardSubCell.imageWidth + LifeLibraryMarketingStandardSubCell.sapce, height: collectionHeight)
    }

    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        selectGoodsItmeBlock?(data.goods[indexPath.row])
    }
}

class LifeLibraryMarketingStandardSubCell: UICollectionViewCell {
    static let sapce: CGFloat = 10.fit
    static let imageWidth: CGFloat = (QWidthScreen - kMargin - LifeLibraryMarketingStandardSubCell.sapce * 3.0 - 29) / 3
    static let height: CGFloat = LifeLibraryMarketingStandardSubCell.imageWidth + 8 + 42 + 10
    static let activityDisplayHieght: CGFloat = 19

    var data: GoodsResultModel = GoodsResultModel() {
        didSet {
            if oldValue == data {
                return
            }
            // 人气新品标签
            self.goodImageView.setupTagInfo(operationType: data.operationType)
            self.goodImageView.exp_loadImagePath(path: data.appImgUrl?.resizeImage(LifeLibraryMarketingStandardSubCell.imageWidth))
            self.titleLabel.text = data.appShowName
            var priceString = ""
            if data.minSalePrice == data.maxSalePrice {
                priceString = "￥\(String(format: "%.2f", data.minSalePrice))"
            } else {
                priceString = "￥\(String(format: "%.2f", data.minSalePrice))-￥\(String(format: "%.2f", data.maxSalePrice))"
            }
            let attr = NSMutableAttributedString(string: priceString)
            attr.addAttribute(.font, value: UIFont.sBold12, range: NSRange(location: 0, length: 1))
            attr.addAttribute(.font, value: UIFont.sBold14, range: NSRange(location: 1, length: attr.length - 1))
            self.priceLabel.attributedText = attr

            self.activityDisplayAndAdvanceLableView.setAdvanceBuy(isAdvanceBuy: !(self.data.spuAdvanceSale == 0), goodsActivityDTOS: self.data.goodsActivityDTOS ?? [ProductActivityModel]())
        }
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        layoutUI()
    }

    required init?(coder: NSCoder) {
        super.init(coder: coder)
        layoutUI()
    }

    private func layoutUI() {
        contentView.addSubview(shadowView)
        contentView.addSubview(goodImageView)
        contentView.addSubview(titleLabel)
        contentView.addSubview(priceLabel)
        contentView.addSubview(activityDisplayAndAdvanceLableView)

        goodImageView.snp.makeConstraints { make in
            make.top.equalTo(10)
            make.right.left.equalTo(0)
            make.right.equalTo(-LifeLibraryMarketingStandardSubCell.sapce)
            make.size.equalTo(CGSize(width: LifeLibraryMarketingStandardSubCell.imageWidth, height: LifeLibraryMarketingStandardSubCell.imageWidth))
        }

        shadowView.snp.makeConstraints { make in
            make.top.equalTo(goodImageView.snp.top).offset(3)
            make.left.equalTo(goodImageView.snp.left).offset(3)
            make.size.equalTo(goodImageView.snp.size).offset(-3)
        }

        titleLabel.snp.makeConstraints { make in
            make.top.equalTo(self.goodImageView.snp.bottom).offset(8)
            make.left.right.equalTo(goodImageView)
        }

        priceLabel.snp.makeConstraints { make in
            make.top.equalTo(self.titleLabel.snp.bottom)
            make.left.right.equalTo(goodImageView)
        }

        activityDisplayAndAdvanceLableView.snp.makeConstraints { maker in
            maker.left.right.equalTo(self.priceLabel)
            maker.top.equalTo(self.priceLabel.snp.bottom).offset(4)
        }
    }

    private lazy var goodImageView = ImageShadowBaseView().then { view in
        view.style = ImageShadowBaseViewStyle.high.shadowLayerType
        view.coverImageView.si.viewRadius(5)
        view.backgroundColor = .white
        view.contentMode = .scaleAspectFill
        view.backgroundView.layer.shadowColor = UIColor.clear.cgColor
        view.backgroundColor = UIColor.clear
    }

    private lazy var shadowView = UIView().then { view in
        view.cornerRadius = 5
        view.backgroundColor = .white
        view.addShadow(ofColor: UIColor.adapterColor("#808080"),
                       radius: 4,
                       offset: CGSize(width: 2, height: 2),
                       opacity: 1)
    }

    private lazy var titleLabel = UILabel().then { label in
        label.numberOfLines = 1
        label.textColor = .black
        label.font = .xRegular(14)
    }

    private lazy var priceLabel = UILabel().then { label in
        label.textColor = .xC50000
        label.font = .sBold14
    }

    /// 活动
    private lazy var activityDisplayAndAdvanceLableView = ActivityDisplayAndAdvanceLableView().then { _ in
    }
}
