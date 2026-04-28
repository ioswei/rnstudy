//
//  InvoiceOrderCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/11/26.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.DisposeBag
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QWidthScreen

import UIKit
import SnapKit
import Then


class InvoiceOrderCell: UICollectionViewCell {

    static let goodsWidth = (QWidthScreen - 135) / 3.0
    static let goodsHeight = goodsWidth * (121.0 / 80.0)
    static let basicHeight = goodsHeight + 48 + 16
    static let actionHeight: CGFloat = 54

    lazy var numberLabel = UILabel().then { (label) in
        label.font = .xRegular(12)
        label.textColor = .x7A7A7A
    }

    lazy var timeLabel = UILabel().then { (label) in
        label.font = .xRegular(12)
        label.textColor = .x7A7A7A
    }

    lazy var goodsView = UIView().then { (view) in
        view.addSubview(self.singleGoodsView)
        self.singleGoodsView.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
        }
        view.addSubview(self.multiGoodsCollectionView)
        self.multiGoodsCollectionView.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
        }
    }

    lazy var singleGoodsView = UIView().then { (view) in
        view.addSubview(self.coverImageView)
        self.coverImageView.snp.makeConstraints { (maker) in
            maker.leading.top.bottom.equalToSuperview()
            maker.width.equalTo(self.coverImageView.snp.height).multipliedBy(80.0 / 121.0)
        }

        view.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.coverImageView.snp.right).offset(12)
            maker.top.equalTo(self.coverImageView)
            maker.trailing.equalToSuperview()
        }

        view.addSubview(self.authorLabel)
        self.authorLabel.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(self.titleLabel)
            maker.top.equalTo(self.titleLabel.snp.bottom).offset(8)
        }

        view.addSubview(self.pressLabel)
        self.pressLabel.snp.makeConstraints { (maker) in
            maker.left.right.equalTo(self.authorLabel)
            maker.top.equalTo(self.authorLabel.snp.bottom).offset(8)
        }

        view.addSubview(self.skuLabel)
        self.skuLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.titleLabel)
            maker.top.equalTo(self.titleLabel.snp.bottom).offset(8)
            maker.height.equalTo(22)
        }
    }

    lazy var coverImageView = UIImageView().then { (imageView) in
        imageView.cornerRadius = 4
        imageView.contentMode = .scaleAspectFill
        imageView.addSubview(self.preSaleFlag)
        self.preSaleFlag.snp.makeConstraints { (maker) in
            maker.leading.top.equalToSuperview().offset(4)
            maker.size.equalTo(CGSize(width: 42, height: 16))
        }
    }

    lazy var preSaleFlag = UILabel.advanceBuyLabel()

    lazy var topLineView = UIView().then { view in
        view.backgroundColor = .xF0F0F0
    }

    lazy var titleLabel = UILabel().then { (label) in
        label.font = .sMedium14
        label.textColor = .black
        label.numberOfLines = 2
    }

    lazy var authorLabel = UILabel().then { (label) in
        label.font = .xRegular(12)
        label.textColor = .x7A7A7A
    }

    lazy var pressLabel = UILabel().then { (label) in
        label.font = .xRegular(12)
        label.textColor = .x7A7A7A
    }

    lazy var skuLabel = UILabel().then { (label) in
        label.backgroundColor = .xF0F0F0
        label.font = .xRegular(12)
        label.textColor = .x7A7A7A
        label.cornerRadius = 2
    }

    lazy var priceLabel = UILabel().then { (label) in
        label.font = .sBold(14)
        label.textColor = .black
        label.textAlignment = .right
    }

    lazy var multiGoodsCollectionView: UICollectionView = {
        let flowLayout = UICollectionViewFlowLayout()
        flowLayout.itemSize = CGSize(width: Self.goodsHeight * (80.0 / 121.0), height: Self.goodsHeight)
        flowLayout.minimumLineSpacing = 12
        flowLayout.scrollDirection = .horizontal
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: flowLayout)
        collectionView.backgroundColor = .white
        collectionView.isScrollEnabled = false
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.register(cellWithClass: GoodsImageCell.self)
        return collectionView
    }()

    lazy var statusLabel = UILabel().then { (label) in
        label.font = .xMedium(12)
        label.textAlignment = .right
        label.textColor = .x7A7A7A
    }

    lazy var amountLabel = UILabel().then { (label) in
        label.font = .xRegular(14)
        label.textColor = .x7A7A7A
    }

    lazy var actionView = UIView().then { (view) in
        let lineView = UIView()
        lineView.backgroundColor = .xE5E5E5
        view.addSubview(lineView)
        lineView.snp.makeConstraints { (maker) in
            maker.leading.equalToSuperview().offset(16)
            maker.trailing.equalToSuperview().offset(-14)
            maker.top.equalToSuperview()
            maker.height.equalTo(0.5)
        }

        view.addSubview(self.actionButton)
        self.actionButton.snp.makeConstraints { (maker) in
            maker.size.equalTo(CGSize(width: 80, height: 30))
            maker.centerY.equalToSuperview()
            maker.right.equalTo(lineView)
        }
    }

    lazy var actionButton = UIButton().then { (button) in
        button.cornerRadius = 4
        button.borderColor = .xCCCCCC
        button.borderWidth = 0.5
        button.titleLabel?.font = .xRegular(14)
        button.setTitleColor(.black, for: .normal)
    }

    var orderModel: InvoiceOrderModel?

    var invoiceClosure: ((InvoiceOrderCell) -> Swift.Void)?

    var disposeBag = DisposeBag()

    override init(frame: CGRect) {
        super.init(frame: frame)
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
        self.contentView.backgroundColor = .white
        self.contentView.addSubview(self.numberLabel)
        self.contentView.addSubview(self.timeLabel)
        self.numberLabel.snp.makeConstraints { (maker) in
            maker.leading.equalToSuperview().offset(16)
            maker.top.equalToSuperview().offset(12)
        }
        self.timeLabel.snp.makeConstraints { (maker) in
            maker.trailing.equalToSuperview().offset(-16)
            maker.firstBaseline.equalTo(self.numberLabel)
        }
        self.contentView.addSubview(self.topLineView)
        self.topLineView.snp.makeConstraints { maker in
            maker.left.equalTo(self.numberLabel)
            maker.right.equalTo(self.timeLabel)
            maker.height.equalTo(0.5)
            maker.top.equalTo(36)

        }

        self.contentView.addSubview(self.goodsView)
        self.goodsView.snp.makeConstraints { (maker) in
            maker.top.equalToSuperview().offset(48)
            maker.leading.equalToSuperview().offset(16)
            maker.trailing.equalToSuperview().offset(-103)
            maker.height.equalTo(Self.goodsHeight)
        }

        self.contentView.addSubview(self.statusLabel)
        self.statusLabel.snp.makeConstraints { (maker) in
            maker.top.equalTo(self.goodsView).offset(2)
            maker.left.equalTo(self.goodsView.snp.right).offset(8)
            maker.trailing.equalToSuperview().offset(-14)
        }

        self.contentView.addSubview(self.actionView)
        self.actionView.snp.makeConstraints { (maker) in
            maker.leading.bottom.trailing.equalToSuperview()
            maker.height.equalTo(Self.actionHeight)
        }

        self.contentView.addSubview(self.amountLabel)
        self.amountLabel.snp.makeConstraints { (maker) in
            maker.trailing.equalToSuperview().offset(-16)
            maker.bottom.equalTo(self.goodsView)
        }

        self.contentView.addSubview(self.priceLabel)
        self.priceLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.goodsView.snp.right).offset(8)
            maker.right.equalTo(self.amountLabel)
            maker.bottom.equalTo(self.amountLabel.snp.top).offset(-4)
        }
    }

    func bind() {
        self.actionButton.rx.tap.subscribe(onNext: { [weak self] (_) in
            guard let self = self else { return }
            self.invoiceClosure?(self)
        }).disposed(by: self.disposeBag)
    }

    func config(_ model: InvoiceOrderModel) {
        self.orderModel = model
        self.numberLabel.text = "订单号：\(model.orderMainInfoDTO.orderCode ?? "")"
        let attributedPrice = NSMutableAttributedString(string: String(format: "¥ %.2f", model.orderMainInfoDTO.tradeAmount))
        attributedPrice.addAttribute(.font, value: UIFont.sBold12, range: NSRange(location: 0, length: 1))
        self.priceLabel.attributedText = attributedPrice
        self.amountLabel.text = "共\(model.goodsCount)件"
        self.timeLabel.text = model.orderTime

        if model.invoiceCompatibleHandleResultDTO.isOldOrder == true {  /*老订单*/
            if model.invoiceCompatibleHandleResultDTO.isMakeInvoice == true {  /*老订单已开票*/
                statusLabel.text = "已开票"
            } else {
                statusLabel.text = "未开票"
                actionButton.setTitle("申请开票", for: .normal)
                actionButton.tag =  MyOrderActionType.oldAddTicket.rawValue
            }
        } else {  /*新订单*/

            let invoiceModel = model.orderInvoiceDetailV2DTO
            switch invoiceModel.appInvoiceStatusEnum {
                case .not://补开发票
                    actionButton.setTitle("申请开票", for: .normal)
                    actionButton.tag =  MyOrderActionType.addTicket.rawValue
                    statusLabel.text =  "未开票"

                case .apply://待开发票
                    actionButton.setTitle("修改发票", for: .normal)
                    actionButton.tag =  MyOrderActionType.modifyTicket.rawValue
                    statusLabel.text = "已申请开票"

                case .processing://发票中

                    statusLabel.text = "开票中"
                    actionButton.tag =  MyOrderActionType.detailTicket.rawValue
                    actionButton.setTitle("发票详情", for: .normal)
                case .processed://已开发票
                    statusLabel.text = "已开票"
                    actionButton.tag =  MyOrderActionType.detailTicket.rawValue
                    actionButton.setTitle("发票详情", for: .normal)

                default:
                    break

            }

            //红冲发票处理
            if invoiceModel.invoiceStatus == .red {
                actionButton.setTitle("申请开票", for: .normal)
                actionButton.tag =  MyOrderActionType.addTicket.rawValue
                statusLabel.text =  "未开票"
            }
        }

        if model.invoiceCompatibleHandleResultDTO.isOldOrder == true && model.invoiceCompatibleHandleResultDTO.isMakeInvoice == true {  /*老订单已开票*/
            self.actionView.isHidden = true
        } else if model.orderInvoiceDetailV2DTO.appInvoiceStatusEnum == .processing {  /*新订单开票中*/
            self.actionView.isHidden = true
        } else {
            self.actionView.isHidden = false
        }

        if model.orderListInfoV2DTO.count > 1 {
            // 多个商品
            self.singleGoodsView.isHidden = true
            self.multiGoodsCollectionView.isHidden = false
            self.multiGoodsCollectionView.reloadData()
        } else {
            // 单个商品
            self.multiGoodsCollectionView.isHidden = true
            self.singleGoodsView.isHidden = false
            if let goods = model.orderListInfoV2DTO.first {
                self.coverImageView.si.loadImagePath(path: goods.skuImageUrl)
                self.titleLabel.text = goods.appShowName
                self.preSaleFlag.isHidden = goods.isPresell != 1
                if goods.skuType == 1 || goods.skuType == 4{
                    // 图书
                    self.coverImageView.si.loadImagePath(path: goods.skuImageUrl, placeholder: R.image.store_goods_pld(), true)
                    self.authorLabel.isHidden = false
                    self.pressLabel.isHidden = false
                    self.skuLabel.isHidden = true
                    let authors = AuthorModel.filterAuthors(at: goods.authorAdapter)
                    self.authorLabel.text = AuthorModel.joinedAuthorName(at: authors)
                    self.pressLabel.text = goods.publisher ?? ""
                } else {
                    // 文创
                    self.coverImageView.si.loadImagePath(path: goods.skuImageUrl)
                    self.authorLabel.isHidden = true
                    self.pressLabel.isHidden = true
                    var skuName = ""
                    if let properties = [LifePropertiesModel].deserialize(from: goods.skuAttribute,
                                                                          designatedPath: "attribute") as? [LifePropertiesModel] {
                        let skus = properties.map({ $0.propertyValue ?? "" }).joined(separator: " ")
                        if skus.withoutSpacesAndNewLines.count > 0 {
                            skuName = skus.trimmingCharacters(in: .whitespacesAndNewlines)
                        }
                    }
                    self.skuLabel.isHidden = skuName.count == 0
                    self.skuLabel.text = "  \(skuName)  "
                }
            }
        }
    }

    class func cellSize(_ model: InvoiceOrderModel) -> CGSize {
        let width = QWidthScreen
        var height = self.basicHeight

        if model.invoiceCompatibleHandleResultDTO.isOldOrder == true && model.invoiceCompatibleHandleResultDTO.isMakeInvoice == true {  /*老订单已开票*/
            height = self.basicHeight
        } else if model.orderInvoiceDetailV2DTO.appInvoiceStatusEnum == .processing {  /*新订单开票中*/
            height = self.basicHeight
        } else {
            height += self.actionHeight
        }

        return CGSize(width: width, height: height)
    }

}

extension InvoiceOrderCell: UICollectionViewDataSource, UICollectionViewDelegate {
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return min(3, self.orderModel?.orderListInfoV2DTO.count ?? 0)
    }

    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: GoodsImageCell.self, for: indexPath)
        if let model = self.orderModel?.orderListInfoV2DTO[indexPath.item] {
            cell.coverImageView.exp_loadImagePath(path: model.skuImageUrl)
            cell.preSaleFlag.isHidden = model.isPresell != 1
        }
        return cell
    }
}
