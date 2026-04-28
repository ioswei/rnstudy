//
//  SobotOrderCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/11/12.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import typealias SiSYPHEBase.FunctionParam
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.kMargin
import UIKit


class SobotOrderCell: UITableViewCell {
    var orderModel: OrderListModel?
    var orderOfflineModel: MyOrderOfflineModel?
    var type: SobotOrderViewType = SobotOrderViewType.online
    var selectOrderClosure: FunctionParam?

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        viewLayout()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func viewLayout() {
        contentView.addSubview(shopNameLabel)
        shopNameLabel.snp.makeConstraints { maker in
            maker.top.equalToSuperview().offset(12)
            maker.leading.equalToSuperview().offset(kMargin)
        }

        contentView.addSubview(numberLabel)
        numberLabel.snp.makeConstraints { maker in
            maker.top.equalToSuperview().offset(12)
            maker.leading.equalToSuperview().offset(kMargin)
        }

        contentView.addSubview(stateLabel)
        stateLabel.snp.makeConstraints { maker in
            maker.right.equalToSuperview().offset(-kMargin)
            maker.centerY.equalTo(self.numberLabel.snp.centerY)
        }

        contentView.addSubview(lineView)
        lineView.snp.makeConstraints { maker in
            maker.top.equalTo(self.numberLabel.snp.bottom).offset(1.5)
            maker.left.equalToSuperview().offset(kMargin)
            maker.right.equalToSuperview().offset(-kMargin)
            maker.height.equalTo(1)
        }

//        self.contentView.addSubview(self.timeLabel)
//        self.timeLabel.snp.makeConstraints { (maker) in
//            maker.firstBaseline.equalTo(self.numberLabel)
//            maker.trailing.equalToSuperview().offset(-12)
//        }

        contentView.addSubview(bookView)
        bookView.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(kMargin)
            maker.trailing.equalToSuperview().offset(-kMargin)
            maker.top.equalTo(self.numberLabel.snp.bottom).offset(12)
        }
        bookView.isHidden = true

        contentView.addSubview(sendButton)
        sendButton.snp.makeConstraints { maker in
            maker.top.equalTo(self.bookView.snp.bottom).offset(12)
            maker.right.equalTo(-kMargin)
            maker.width.equalTo(48)
            maker.height.equalTo(28)
        }

        contentView.addSubview(priceLabel)
        priceLabel.snp.makeConstraints { maker in
            maker.right.equalTo(self.sendButton.snp.left).offset(-15)
            maker.centerY.equalTo(self.sendButton)
        }

        contentView.addSubview(amountLabel)
        amountLabel.snp.makeConstraints { maker in
            maker.right.equalTo(self.priceLabel.snp.left).offset(-4)
            maker.firstBaseline.equalTo(self.priceLabel)
        }

        contentView.addSubview(multiGoodsCollectionView)
        multiGoodsCollectionView.snp.makeConstraints { maker in
            maker.left.equalToSuperview().offset(kMargin)
            maker.right.equalToSuperview().offset(-kMargin)
            maker.top.equalTo(self.numberLabel.snp.bottom).offset(10)
            maker.height.equalTo(120)
        }
        multiGoodsCollectionView.isHidden = true

        contentView.addSubview(bottomLineView)
        bottomLineView.snp.makeConstraints { maker in
            maker.top.equalTo(self.sendButton.snp.bottom).offset(12)
            maker.bottom.left.right.equalToSuperview()
            maker.height.equalTo(8)
        }
    }

    private func reloadGoodsImageView(isBook: Bool) {
        bookImageView.snp.remakeConstraints { maker in
            maker.leading.top.bottom.equalToSuperview()
            maker.width.equalTo(80.0)
            maker.height.equalTo(isBook ? 120.0 : 80.0)
        }
        bookImageView.style = isBook ? ImageShadowConfig.bookLight : ImageShadowConfig.culturalLight
    }

    private func reloadUI(isOffline: Bool) {
        if isOffline {
            shopNameLabel.isHidden = false
            shopNameLabel.snp.remakeConstraints { maker in
                maker.top.equalToSuperview().offset(12)
                maker.leading.equalToSuperview().offset(kMargin)
            }
            lineView.snp.remakeConstraints { maker in
                maker.top.equalTo(self.shopNameLabel.snp.bottom).offset(3.5)
                maker.left.equalToSuperview().offset(kMargin)
                maker.right.equalToSuperview().offset(-kMargin)
                maker.height.equalTo(1)
            }
            numberLabel.snp.remakeConstraints { maker in
                maker.top.equalTo(lineView.snp.bottom).offset(7.5)
                maker.leading.equalToSuperview().offset(kMargin)
            }
            bookView.snp.remakeConstraints { maker in
                maker.leading.equalToSuperview().offset(kMargin)
                maker.trailing.equalToSuperview().offset(-kMargin)
                maker.top.equalTo(self.numberLabel.snp.bottom).offset(8)
            }
        } else {
            shopNameLabel.isHidden = true
            numberLabel.snp.remakeConstraints { maker in
                maker.top.equalToSuperview().offset(12)
                maker.leading.equalToSuperview().offset(kMargin)
            }
            lineView.snp.remakeConstraints { maker in
                maker.top.equalTo(self.numberLabel.snp.bottom).offset(1.5)
                maker.left.equalToSuperview().offset(kMargin)
                maker.right.equalToSuperview().offset(-kMargin)
                maker.height.equalTo(1)
            }
            bookView.snp.remakeConstraints { maker in
                maker.leading.equalToSuperview().offset(kMargin)
                maker.trailing.equalToSuperview().offset(-kMargin)
                maker.top.equalTo(self.numberLabel.snp.bottom).offset(12)
            }
        }
    }

    private func reloadCollectionView(isMore: Bool) {
        multiGoodsCollectionView.reloadData()
        if isMore {
            bookView.isHidden = true
            multiGoodsCollectionView.isHidden = false
            sendButton.snp.remakeConstraints { maker in
                maker.top.equalTo(self.multiGoodsCollectionView.snp.bottom).offset(8)
                maker.right.equalTo(-kMargin)
//                maker.bottom.equalToSuperview().offset(-12)
                maker.width.equalTo(48)
                maker.height.equalTo(28)
            }
        } else {
            bookView.isHidden = false
            multiGoodsCollectionView.isHidden = true
            sendButton.snp.remakeConstraints { maker in
                maker.top.equalTo(self.bookView.snp.bottom).offset(12)
                maker.right.equalTo(-kMargin)
//                maker.bottom.equalToSuperview().offset(-12)
                maker.width.equalTo(48)
                maker.height.equalTo(28)
            }
        }
    }

    func config(_ model: OrderListModel) {
        reloadUI(isOffline: false)
//        //去掉秒
//        var times = (model.orderMainInfoDTO.createTime ?? "").split(separator: ":")
//        times.removeLast()
        orderModel = model
        numberLabel.text = "订单号：\(model.orderMainInfoDTO.orderCode)"
        reloadCollectionView(isMore: model.orderListInfoV2DTO.count > 1)
//        self.timeLabel.text = times.joined(separator: ":")
        if model.orderListInfoV2DTO.count > 1 {
            multiGoodsCollectionView.reloadData()
        } else {
            if let goods = model.orderListInfoV2DTO.first {
                reloadGoodsImageView(isBook: (goods.skuType == 1 || goods.skuType == 4) ? true : false)
                bookTitleLabel.text = goods.appShowName
                preSaleFlag.isHidden = goods.isPresell != 1
                if goods.skuType == 1 || goods.skuType == 4 {
                    // 图书
                    bookImageView.exp_loadImagePath(path: goods.skuImageUrl, placeholder: R.image.store_goods_pld(), true)
                    pressLabel.isHidden = false
                    authorLabel.isHidden = false
                    skuLabel.isHidden = true
                    pressLabel.text = goods.publisher ?? ""
                    let authors = AuthorModel.filterAuthors(at: goods.authorAdapter)
                    authorLabel.text = AuthorModel.joinedAuthorName(at: authors)
                } else { 
                    bookImageView.exp_loadImagePath(path: goods.skuImageUrl, placeholder: R.image.store_goods_life_pld(), true)
                    pressLabel.isHidden = true
                    authorLabel.isHidden = true
                    skuLabel.isHidden = goods.skuAttribute.count == 0
                    skuLabel.setTitle("\(goods.skuAttribute)", for: .normal)
                }
            }
        }
        
        let attr = NSMutableAttributedString(string: "￥\(model.orderMainInfoDTO.tradeAmount.priceString)")
        attr.addAttribute(.font, value: UIFont.sBold12, range: NSRange(location: 0, length: 1))
        attr.addAttribute(.font, value: UIFont.sBold14, range: NSRange(location: 1, length: attr.length-1))
        self.priceLabel.attributedText = attr

        var amount = 0
        for goods in model.orderListInfoV2DTO {
            amount += goods.amount
        }
        amountLabel.text = "共\(amount)件"
        stateLabel.text = model.orderMainInfoDTO.sysOrderStatus.displayText
//        self.stateLabel.textColor = (model.orderMainInfoDTO.sysOrderStatus == .success ?
//                                        UIColor(hex: 0x27AB62) : UIColor(hex: 0xDD2914))
    }

    func config(_ model: MyOrderOfflineModel) {
        reloadUI(isOffline: true)
        orderOfflineModel = model
        shopNameLabel.text = model.stationName
        numberLabel.text = "订单号：\(model.orderCode)"
        stateLabel.text = model.orderStatusMark
        preSaleFlag.isHidden = true
        reloadCollectionView(isMore: model.goodsList.count > 1)
        if model.goodsList.count > 1 {
            multiGoodsCollectionView.reloadData()
        } else {
            if let goods = model.goodsList.first {
                bookTitleLabel.text = goods.name
                bookImageView.exp_loadImagePath(path: goods.imgUrl, placeholder: goods.placHolderImage, true)
                skuLabel.setTitle(goods.specsName, for: .normal)
                reloadGoodsImageView(isBook: goods.showStyleType == .life ? false : true)
                // 图书
                if goods.showStyleType != .life {
                    authorLabel.text = goods.authorDisplayText
                    pressLabel.text = goods.publisherName
                    authorLabel.isHidden = false
                    pressLabel.isHidden = false
                    skuLabel.isHidden = true
                } else {
                    authorLabel.isHidden = true
                    pressLabel.isHidden = true
                    skuLabel.isHidden = goods.specsName.isEmpty ? true : false
                    skuLabel.setTitle("\(goods.specsName)", for: .normal)
                }
            }
        }
        let attr = NSMutableAttributedString(string: "￥\(model.tradeAmount.priceString)")
        attr.addAttribute(.font, value: UIFont.sBold12, range: NSRange(location: 0, length: 1))
        attr.addAttribute(.font, value: UIFont.sBold14, range: NSRange(location: 1, length: attr.length-1))
        self.priceLabel.attributedText = attr
        amountLabel.text = "共\(model.productTotalNum)件"
    }

    // MARK: - Action

    @objc func sendAction() {
        if type == .online {
            guard let orderModel = orderModel else { return }
            selectOrderClosure?(orderModel)
        } else {
            guard let orderOfflineModel = orderOfflineModel else { return }
            selectOrderClosure?(orderOfflineModel)
        }
    }

    // MARK: - Lazy

    private lazy var shopNameLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .black
    }

    private lazy var numberLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .x7A7A7A
        label.text = "订单号：DD232432"
    }

    private lazy var stateLabel = UILabel().then { label in
        label.font = .xMedium(12)
        label.textColor = .x7A7A7A
        label.text = "已完成"
    }

    private lazy var lineView = UIView().then { view in
        view.backgroundColor = UIColor.adapterColor("#F0F0F0").withAlphaComponent(0.4)
    }

//    lazy var timeLabel = UILabel().then { (label) in
//        label.font = .xRegular(12)
//        label.textColor = .x666666
//        label.text = "2020-10-20 15:30"
//    }

    private lazy var bookView = UIView().then { view in
        view.backgroundColor = .clear
        view.isUserInteractionEnabled = false
        view.addSubview(self.bookImageView)
        view.addSubview(self.bookTitleLabel)
        view.addSubview(self.pressLabel)
        view.addSubview(self.authorLabel)
        view.addSubview(self.skuLabel)

        self.bookImageView.snp.makeConstraints { maker in
            maker.left.top.bottom.equalToSuperview()
            maker.width.equalTo(60.0)
            maker.height.equalTo(90)
        }

        self.bookTitleLabel.snp.makeConstraints { maker in
            maker.left.equalTo(self.bookImageView.snp.right).offset(12)
            maker.top.equalTo(self.bookImageView)
            maker.trailing.equalToSuperview()
        }

        self.authorLabel.snp.makeConstraints { maker in
            maker.left.equalTo(self.bookTitleLabel)
            maker.top.equalTo(self.bookTitleLabel.snp.bottom).offset(2)
            maker.right.equalToSuperview()
        }

        self.pressLabel.snp.makeConstraints { maker in
            maker.left.right.equalTo(self.authorLabel)
            maker.top.equalTo(self.authorLabel.snp.bottom)
        }

        self.skuLabel.snp.makeConstraints { maker in
            maker.left.equalTo(self.bookTitleLabel)
            maker.top.equalTo(self.bookTitleLabel.snp.bottom).offset(2)
            maker.height.equalTo(24)
        }
    }

    private lazy var bookTitleLabel = UILabel().then { label in
        label.font = .sBold14
        label.textColor = .adapterColor("#141514")
        label.numberOfLines = 2
    }

    private lazy var bookImageView = ImageShadowBaseView().then { imageView in
        imageView.addSubview(self.preSaleFlag)
    }

    private lazy var preSaleFlag = UILabel.advanceBuyLabel()
    private lazy var pressLabel = UILabel().then { label in
        label.font = .sRegular(12)
        label.textColor = .x666666
    }

    private lazy var authorLabel = UILabel().then { label in
        label.font = .sRegular(12)
        label.textColor = .x666666
    }

    private lazy var skuLabel = UIButton().then { label in
        label.backgroundColor = .xF0F0F0
        label.titleLabel?.font = .xLight(12)
        label.setTitleColor(.x7A7A7A, for: .normal)
        label.cornerRadius = 2
        label.contentEdgeInsets = UIEdgeInsets(top: 0, left: 5, bottom: 0, right: 5)
        label.isUserInteractionEnabled = false
    }

    private lazy var multiGoodsCollectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.scrollDirection = .horizontal
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.isUserInteractionEnabled = false
        collectionView.showsHorizontalScrollIndicator = false
        collectionView.backgroundColor = .clear
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.register(cellWithClass: GoodsImageCell.self)
        collectionView.layer.masksToBounds = false
        return collectionView
    }()

    private lazy var priceLabel = UILabel().then { label in
        label.font = .sBold(14)
        label.textColor = .adapterColor("#191B19")
//        label.minimumScaleFactor = 0.5
//        label.adjustsFontSizeToFitWidth = true
        label.setContentCompressionResistancePriority(.defaultLow, for: .horizontal)
//        let attributedText = NSMutableAttributedString(string: "¥2576.40")
//        attributedText.addAttribute(.font, value: UIFont.sBold10, range: NSRange(location: 0, length: 1))
//        label.attributedText = attributedText
    }

    private lazy var amountLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .x7A7A7A
        label.text = "x6"
    }

    private lazy var sendButton = UIButton().then { button in
        button.setTitle("发送", for: .normal)
        button.setTitle("发送", for: .highlighted)
        button.si.backgroundColor(.x046626, for: .normal)
        button.si.backgroundColor(.x046626, for: .highlighted)
        button.setTitleColor(UIColor.white, for: .normal)
        button.titleLabel?.font = .xMedium(12)
        button.cornerRadius = 2
        button.addTarget(self, action: #selector(sendAction), for: .touchUpInside)
    }

    private lazy var bottomLineView = UIView().then { view in
        view.backgroundColor = .xFAFAFA
    }
}

extension SobotOrderCell: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        if type == .online {
            return min(3, orderModel?.orderListInfoV2DTO.count ?? 0)
        } else {
            return min(3, orderOfflineModel?.goodsList.count ?? 0)
        }
    }

    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: GoodsImageCell.self, for: indexPath)
        if type == .online {
            let model = orderModel?.orderListInfoV2DTO[indexPath.item]
            if model?.skuType == 1 || model?.skuType == 4 {
                cell.coverImageView.exp_loadImagePath(path: model?.skuImageUrl, placeholder: R.image.store_goods_pld(), true)
                cell.coverImageView.style = ImageShadowConfig.bookLight
            } else {
                cell.coverImageView.exp_loadImagePath(path: model?.skuImageUrl, placeholder: R.image.store_goods_life_pld(), true)
                cell.coverImageView.style = ImageShadowConfig.culturalLight
            }
            cell.preSaleFlag.isHidden = model?.isPresell != 1
        } else {
            let model = orderOfflineModel?.goodsList[indexPath.item]
            cell.coverImageView.style = model?.showStyleType == .life ? ImageShadowConfig.culturalLight : ImageShadowConfig.bookLight
            cell.coverImageView.exp_loadImagePath(path: model?.imgUrl, placeholder: model?.placHolderImage, true)
            cell.preSaleFlag.isHidden = true
        }
        return cell
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        if type == .online {
            let model = orderModel?.orderListInfoV2DTO[indexPath.item]
            if model?.skuType == 1 || model?.skuType == 4 {
                return CGSize(width: 80.0, height: 120.0)
            } else {
                return CGSize(width: 120.0, height: 120.0)
            }
        } else {
            let model = orderOfflineModel?.goodsList[indexPath.item]
            if model?.showStyleType == .life {
                return CGSize(width: 120.0, height: 120.0)
            }
            return CGSize(width: 80.0, height: 120.0)
        }
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, minimumInteritemSpacingForSectionAt section: Int) -> CGFloat {
        return 8
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, minimumLineSpacingForSectionAt section: Int) -> CGFloat {
        return 8
    }
}
