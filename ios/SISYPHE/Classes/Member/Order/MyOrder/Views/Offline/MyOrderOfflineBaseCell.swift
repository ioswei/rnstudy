//
//  MyOrderOfflineBaseCell.swift
//  SISYPHE
//
//  Created by blank on 2023/7/7.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import class RxSwift.BehaviorSubject
import protocol RxSwift.ReactiveCompatible
import typealias SiSYPHEBase.FunctionParam
import class SiSYPHEBase.BaseCell
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.kMargin
import Differentiator
import RxDataSources
import UIKit

enum MyOrderOfflineGoodsType {
    case normal
    case cultural
    case more

    var size: CGSize {
        switch self {
        case .normal:
            return CGSize(width: 80, height: 121)
        case .cultural:
            return CGSize(width: 80, height: 80)
        case .more:
            return CGSize(width: 60, height: 90)
        }
    }
}

class MyOrderOfflineBaseCell: UITableViewCell {
//    var style: MyOrderListSingleStyle = .book

    private let minimumInteritemSpacing: CGFloat = 8
    var goodsSubject = BehaviorSubject(value: [SectionModel<String, OfflineGoodsModel>]())
    var lookCodeBlock: FunctionParam?
    var model: MyOrderOfflineModel = MyOrderOfflineModel()
    var tapHandler: Function?

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        setUpUI()
        bind()
        self.rx.tapGesture().when(.recognized).subscribe(onNext: { [weak self](_) in
            guard let self = self else { return }
            if self.tapHandler != nil {
                self.tapHandler!()
            }
        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: rx.disposeBag)
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }

    override func setSelected(_ selected: Bool, animated: Bool) {
        super.setSelected(selected, animated: animated)

        // Configure the view for the selected state
    }

    // MARK: - lazy setUpUI

    func setUpUI() {
        contentView.addSubview(tagLabel)
        contentView.addSubview(storeNameLabel)
        contentView.addSubview(topLineView)

        contentView.addSubview(orderNumberLabel)
        contentView.addSubview(orderStateLabel)

        contentView.addSubview(goodCollectView)
        contentView.addSubview(gradualView)
        contentView.addSubview(goodsNameLabel)
        contentView.addSubview(priceLabel)
        contentView.addSubview(countLabel)
        contentView.addSubview(arrowImageView)

        contentView.addSubview(bottomLineView)
        contentView.addSubview(orderNoButton)

        tagLabel.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 52, height: 18))
            make.top.equalToSuperview().offset(14)
            make.left.equalToSuperview().offset(16)
        }

        storeNameLabel.snp.makeConstraints { make in
            make.centerY.equalTo(tagLabel)
            make.left.equalTo(tagLabel.snp.right).offset(4)
        }

        topLineView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(kMargin)
            make.right.equalToSuperview().offset(-kMargin)
            make.height.equalTo(1)
            make.top.equalTo(tagLabel.snp.bottom).offset(10)
        }

        orderNumberLabel.snp.makeConstraints { make in
            make.left.equalTo(tagLabel.snp.left)
            make.top.equalTo(topLineView.snp.bottom).offset(8)
        }

        orderStateLabel.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-kMargin)
            make.centerY.equalTo(orderNumberLabel)
        }

        goodCollectView.snp.makeConstraints { make in
            make.left.equalTo(tagLabel.snp.left)
            make.size.equalTo(MyOrderOfflineGoodsType.normal.size)
            make.top.equalTo(orderNumberLabel.snp.bottom).offset(8)
        }

        gradualView.snp.makeConstraints { make in
            make.top.bottom.right.equalTo(goodCollectView)
            make.width.equalTo(21)
        }

        goodsNameLabel.snp.makeConstraints { make in
            make.left.equalTo(goodCollectView.snp.right).offset(12)
            make.right.equalToSuperview().offset(-16)
            make.top.equalTo(goodCollectView)
        }

        arrowImageView.snp.makeConstraints { make in
            make.bottom.equalTo(goodCollectView.snp.bottom)
            make.right.equalTo(-kMargin)
        }

        countLabel.snp.makeConstraints { make in
            make.centerY.equalTo(arrowImageView)
            make.right.equalTo(arrowImageView.snp.left).offset(-1)
        }

        priceLabel.snp.makeConstraints { make in
            make.centerY.equalTo(arrowImageView)
            make.right.equalTo(countLabel.snp.left).offset(-8)
        }

        contentView.addSubviews([authorLabel, publisherLabel, lifeSpuLbl])

        authorLabel.snp.makeConstraints { make in
            make.top.equalTo(goodsNameLabel.snp.bottom).offset(4)
            make.left.right.equalTo(goodsNameLabel)
        }

        publisherLabel.snp.makeConstraints { make in
            make.top.equalTo(authorLabel.snp.bottom).offset(4)
            make.left.right.equalTo(goodsNameLabel)
        }

        lifeSpuLbl.snp.makeConstraints { make in
            make.top.equalTo(goodsNameLabel.snp.bottom).offset(4)
            make.left.equalTo(goodsNameLabel)
            make.right.lessThanOrEqualToSuperview().offset(-12)
        }

        bottomLineView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(kMargin)
            make.right.equalToSuperview().offset(-kMargin)
            make.height.equalTo(1)
            make.top.equalTo(arrowImageView.snp.bottom).offset(18)
        }

        orderNoButton.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 80, height: 30))
            make.top.equalTo(bottomLineView.snp.bottom).offset(12)
            make.right.equalToSuperview().offset(-kMargin)
            make.bottom.equalToSuperview().offset(-12)
        }
    }

    // MARK: - lazy bind

    func bind() {
        goodCollectView.register(cellWithClass: MyOrderOfflineBookCell.self)
        goodCollectView.delegate = self
        let dataSource = RxCollectionViewSectionedReloadDataSource<SectionModel<String, OfflineGoodsModel>>(
            configureCell: { _, collectionView, indexPath, element -> UICollectionViewCell in
                let cell = collectionView.dequeueReusableCell(withClass: MyOrderOfflineBookCell.self, for: indexPath)
                cell.model = element
                if self.model.goodsList.count == 1 {
                    let modelType = element.showStyleType == .life ? MyOrderOfflineGoodsType.cultural : MyOrderOfflineGoodsType.normal
                    cell.shadowView.snp.updateConstraints { make in
                        make.width.equalTo(modelType.size.width)
                        make.height.equalTo(modelType.size.height)
                    }
                } else {
                    cell.shadowView.snp.updateConstraints { make in
                        if element.showStyleType == .life {
                            make.height.equalTo(MyOrderOfflineGoodsType.more.size.width)
                        } else {
                            make.height.equalTo(MyOrderOfflineGoodsType.more.size.height)
                        }
                        make.width.equalTo(MyOrderOfflineGoodsType.more.size.width)
                    }
                }
                return cell
            })

        goodsSubject.bind(to: goodCollectView.rx.items(dataSource: dataSource)).disposed(by: rx.disposeBag)
    }

    // MARK: - Func

    func lookOrderCode() {
        if lookCodeBlock != nil {
            lookCodeBlock?(model)
        }
    }

    func showData(data: MyOrderOfflineModel) {
        model = data
        if Thread.isMainThread {
            self.reloadUIWithData()
        } else {
            DispatchQueue.main.async { [weak self] in
                guard let self = self else { return }
                self.reloadUIWithData()
            }
        }
    }

    private func reloadUIWithData() {
        tagLabel.text = model.orderTypeMark
        storeNameLabel.text = model.stationName
        orderNumberLabel.text = "订单号：\(model.orderCode)"
        orderStateLabel.text = model.orderStatusMark
        // 多商品
        if model.goodsList.count > 1 {
            goodsNameLabel.isHidden = true
            authorLabel.isHidden = true
            publisherLabel.isHidden = true
            lifeSpuLbl.isHidden = true
            reloadGoodsImage(isMore: model.goodsList.count > 1, type: .more)
        } else {
            // 单个商品
            goodsNameLabel.isHidden = false
            authorLabel.isHidden = false
            publisherLabel.isHidden = false

            guard let item = model.goodsList.first else { return }
            reloadGoodsImage(isMore: model.goodsList.count > 1, type: item.showStyleType == .life ? .cultural : .normal)

            goodsNameLabel.text = item.name
            goodsNameLabel.numberOfLines = item.specsName.isEmpty ? 1 : 2
            authorLabel.text = item.authorDisplayText
            publisherLabel.text = item.publisherName
            lifeSpuLbl.text = item.specsName // 非书属性 黄色 陶瓷
            lifeSpuLbl.isHidden = (lifeSpuLbl.text ?? "").isEmpty
            
            if item.showStyleType != .book { /// 不是出版物
                authorLabel.isHidden = true
                publisherLabel.isHidden = true
            } else {
                authorLabel.isHidden = false
                publisherLabel.isHidden = false
            }
            
            if item.showStyleType == .life { /// 文创
                lifeSpuLbl.snp.remakeConstraints { make in
                    make.top.equalTo(self.goodsNameLabel.snp.bottom).offset(4)
                    make.left.equalTo(self.goodsNameLabel)
                    make.right.lessThanOrEqualToSuperview().offset(-12)
                }
            } else if item.showStyleType == .book { /// 图书
                lifeSpuLbl.snp.remakeConstraints { make in
                    make.top.equalTo(self.publisherLabel.snp.bottom).offset(4)
                    make.left.equalTo(self.goodsNameLabel)
                    make.right.lessThanOrEqualToSuperview().offset(-12)
                }
            }
        }
        countLabel.text = "共\(String(model.productTotalNum))件"
        goodsSubject.onNext([SectionModel(model: "", items: model.goodsList)])
    }

    private func reloadGoodsImage(isMore: Bool, type: MyOrderOfflineGoodsType) {
        if !isMore {
            goodCollectView.snp.remakeConstraints { make in
                make.left.equalTo(tagLabel.snp.left)
                make.height.equalTo(type.size.height)
                make.width.equalTo(type.size.width)
                make.top.equalTo(orderNumberLabel.snp.bottom).offset(8)
            }
            arrowImageView.snp.remakeConstraints { make in
                make.bottom.equalTo(goodCollectView.snp.bottom)
                make.right.equalTo(-kMargin)
            }
        } else {
            goodCollectView.snp.remakeConstraints { make in
                make.left.equalTo(tagLabel.snp.left)
                make.right.equalToSuperview().offset(-21)
                make.top.equalTo(orderNumberLabel.snp.bottom).offset(8)
                make.height.equalTo(type.size.height + 16)
            }
            arrowImageView.snp.remakeConstraints { make in
                make.top.equalTo(goodCollectView.snp.bottom).offset(13)
                make.right.equalTo(-kMargin)
            }
        }

        gradualView.isHidden = isMore ? false : true
        goodCollectView.backgroundColor = isMore ? UIColor.adapterColor("#F6F6F6") : UIColor.white
        goodCollectView.layer.cornerRadius = isMore ? 4 : 0
        goodCollectView.layer.masksToBounds = isMore ? true : false
        layout.sectionInset = isMore ? UIEdgeInsets(top: 8, left: 8, bottom: 8, right: 0) : UIEdgeInsets.zero
    }

    // MARK: - lazy properties

    /// 标签
    lazy var tagLabel: UILabel = {
        let label = UILabel()
        label.text = "充值订单"
        label.textColor = .white
        label.backgroundColor = .x046626
        label.font = .xRegular(10)
        label.layer.cornerRadius = 2
        label.clipsToBounds = true
        label.textAlignment = .center
        return label
    }()

    /// 店铺名称
    lazy var storeNameLabel: UILabel = {
        let label = UILabel()
        label.text = "店铺名称"
        label.textColor = .black
        label.font = .xRegular(14)
        return label
    }()

    /// 上线条
    lazy var topLineView: UIView = {
        let view = UIView()
        view.backgroundColor = UIColor.adapterColor("#F0F0F0").withAlphaComponent(0.4)
        return view
    }()

    /// 订单编号
    var orderNumberLabel: UILabel = {
        let label = UILabel()
        label.textColor = .x7A7A7A
        label.font = .xRegular(12)
        return label
    }()

    /// 订单状态
    lazy var orderStateLabel: UILabel = {
        let label = UILabel()
        label.font = .xMedium(12)
        label.textColor = UIColor.x7A7A7A
        return label
    }()

    lazy var layout: UICollectionViewFlowLayout = {
        let layout = HorizontalLeftAlignmentLayout()
        layout.itemSize = MyOrderOfflineGoodsType.normal.size
        layout.minimumInteritemSpacing = minimumInteritemSpacing
        layout.scrollDirection = .horizontal
        layout.sectionInset = UIEdgeInsets.zero
        layout.scrollDirection = .horizontal
        return layout
    }()

    /// 商品图片组
    lazy var goodCollectView: UICollectionView = {
        let view = UICollectionView(frame: .zero, collectionViewLayout: self.layout)
        view.backgroundColor = .white
        view.register(cellWithClass: UICollectionViewCell.self)
        view.showsVerticalScrollIndicator = false
        view.showsHorizontalScrollIndicator = false
//        view.clipToBounds = false
//        view.layer.masksToBounds = false
        return view
    }()

    /// 渐变层-多商品右边白色渐变层
    lazy var gradualView = UIView().then { view in
        view.frame = CGRect(x: 0, y: 0, width: 21, height: 106)
        let bglayer = CAGradientLayer()
        bglayer.colors = [UIColor(red: 1, green: 1, blue: 1, alpha: 0.70).cgColor, UIColor(red: 0.93, green: 0.93, blue: 0.93, alpha: 0.00).cgColor]
        bglayer.locations = [0, 1]
        bglayer.frame = view.bounds
        view.layer.addSublayer(bglayer)
        bglayer.startPoint = CGPoint(x: 1.00, y: 0.50)
        bglayer.endPoint = CGPoint(x: 0.00, y: 0.50)
        view.isUserInteractionEnabled = false
        view.backgroundColor = .clear
    }

    /// 商品名称
    lazy var goodsNameLabel: UILabel = {
        let label = UILabel()
        label.text = "￥储值卡"
        label.font = .sBold14
        label.textColor = .xBlack(0.9)
        label.numberOfLines = 2
        return label
    }()

    /// 价格
    lazy var priceLabel: UILabel = {
        let label = UILabel()
        label.text = "￥100.80"
        label.textColor = .black
        label.font = .sBold14
        return label
    }()

    lazy var authorLabel: UILabel = {
        let label = UILabel()
        label.font = .sRegular12
        label.textColor = .x7A7A7A
        label.numberOfLines = 1
        return label
    }()

    lazy var publisherLabel: UILabel = {
        let label = UILabel()
        label.font = .sRegular12
        label.textColor = .x7A7A7A
        label.numberOfLines = 1
        return label
    }()

    lazy var lifeSpuLbl: PaddingLabel = {
        let label = PaddingLabel()
        label.textColor = .x7A7A7A
        label.font = .sRegular12
        label.backgroundColor = .xF0F0F0
        label.textInsets = UIEdgeInsets(top: 2, left: 8, bottom: 2, right: 8)
        label.isHidden = true
        return label
    }()

    /// 总件数
    lazy var countLabel: UILabel = {
        let label = UILabel()
        label.text = "共1件"
        label.font = .xLight(14)
        label.textColor = .x7A7A7A
        return label
    }()

    /// 下线条
    lazy var bottomLineView: UIView = {
        let view = UIView()
        view.backgroundColor = UIColor.adapterColor("#F0F0F0").withAlphaComponent(0.4)
        return view
    }()

    /// 订单编号按钮
    lazy var orderNoButton: UIButton = {
        let button = UIButton()
        button.layer.cornerRadius = 4
        button.setTitle("订单编码", for: .normal)
        button.setTitleColor(.black, for: .normal)
        button.setTitleColor(.black, for: .selected)
        button.titleLabel?.font = .xRegular(14)
        button.layer.borderColor = UIColor(red: 0.75, green: 0.75, blue: 0.75, alpha: 1.00).cgColor
        button.borderWidth = 0.5
        button.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.lookOrderCode()
        }).disposed(by: self.rx.disposeBag)
        return button
    }()

    lazy var arrowImageView = UIImageView(image: R.image.ic_more_gray()).then { _ in
    }
}

// MARK: - UICollectionViewDataSource, UICollectionViewDelegateFlowLayout

extension MyOrderOfflineBaseCell: UICollectionViewDelegateFlowLayout {
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        if model.goodsList.count == 1 {
            let modelType = model.goodsList[0].showStyleType == .life ? MyOrderOfflineGoodsType.cultural : MyOrderOfflineGoodsType.normal
            return modelType.size
        } else {
            if model.goodsList[indexPath.item].showStyleType == .life {
                return CGSize(width: MyOrderOfflineGoodsType.more.size.height, height: MyOrderOfflineGoodsType.more.size.height)
            } else {
                return CGSize(width: MyOrderOfflineGoodsType.more.size.width, height: MyOrderOfflineGoodsType.more.size.height)
            }
        }
    }
}
