//
//  OrderCollectListCell.swift
//  SISYPHE
//
//  Created by AWL on 2020/7/9.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.BehaviorSubject
import protocol RxSwift.ReactiveCompatible
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.kMargin
import Differentiator

import RxDataSources
import UIKit


class MyOrderCollectListCell: UITableViewCell {

    var model: OrderListModel =  OrderListModel() {
        didSet {

            self.statueLabel.text =  model.orderMainInfoDTO.orderStatusMark
            self.orderNoLabel.text = "订单号: \(model.orderMainInfoDTO.orderCode)"
            var allCount = 0
            for value in model.orderListInfoV2DTO {
                allCount += Int(value.amount)
            }

            self.numLabel.text = "共\(allCount)件"
            self.goodsSubject.onNext([SectionModel(model: "", items: model.orderListInfoV2DTO)])

            let attr = NSMutableAttributedString(string: "￥\(model.orderMainInfoDTO.tradeAmount.priceString)")
            attr.addAttribute(.font, value: UIFont.sBold12, range: NSRange(location: 0, length: 1))
            attr.addAttribute(.font, value: UIFont.sBold14, range: NSRange(location: 1, length: attr.length-1))
            self.priceLabel.attributedText = attr

        }

    }
    var type: QOrderState = .all

    var goodsSubject = BehaviorSubject(value: [SectionModel<String, MyOrderGoodsModel>]())
    var tapHandler: Function?

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        viewLayout()
        bindModel()
        self.rx.tapGesture().when(.recognized).subscribe(onNext: { (_) in
            if self.tapHandler != nil {
                self.tapHandler!()
            }
        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: rx.disposeBag)
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func prepareForReuse() {
        super.prepareForReuse()

    }

    // MARK: - bind
    func bindModel() {
        goodCollectView.register(cellWithClass: UICollectionViewCell.self)

        let dataSource = RxCollectionViewSectionedReloadDataSource<SectionModel<String, MyOrderGoodsModel>>(
            configureCell: { (_, collectionView, indexPath, element) -> UICollectionViewCell in
                let cell = collectionView.dequeueReusableCell(withClass: UICollectionViewCell.self, for: indexPath)

                var imageView = cell.contentView.viewWithTag(100) as? ImageShadowBaseView
                if imageView == nil {
                    imageView = ImageShadowBaseView()
                    imageView?.style = ImageShadowBaseViewStyle.high.shadowLayerType
                    imageView?.tag = 100
                    let tagLable = UILabel.advanceBuyLabel()
                    tagLable.tag = 101

                    imageView?.addSubview(tagLable)
                    cell.contentView.addSubview(imageView!)
                    imageView?.snp.makeConstraints { (make) in
                        make.left.right.equalToSuperview()
                        make.top.equalTo(8)
                        make.bottom.equalTo(-8)
                        make.height.equalTo(90)
                        make.width.equalTo(60)
                    }
                }

                let tagLable = cell.contentView.viewWithTag(101) as? UILabel

                if let tagLable = tagLable {
                    if element.gifts == 0 {
                        tagLable.isHidden = element.isPresell != 1 //预售相关
                    } else {
                        tagLable.isHidden = true
                    }
                }

                var width = 0.0
                //文创
                if element.skuType == 3 {
                    imageView?.style = ImageShadowConfig.orderCultural
                    width = 90
                    imageView?.exp_loadImagePath(path: element.skuImageUrl, placeholder: R.image.store_goods_life_pld())
                } else {
                    imageView?.style = ImageShadowConfig.orderBook
                    width = 60
                    imageView?.exp_loadImagePath(path: element.skuImageUrl, placeholder: R.image.store_goods_pld())
                }
                imageView?.snp.updateConstraints { (make) in
                    make.width.equalTo(width)
                    make.height.equalTo(90)
                }
                return cell
        })
        goodsSubject.bind(to: goodCollectView.rx.items(dataSource: dataSource)).disposed(by: rx.disposeBag)
    }

    
    // MARK: - viewLayout
    func viewLayout() {
        selectionStyle = .none

        contentView.addSubview(orderNoLabel)
        orderNoLabel.snp.makeConstraints { (make) in
            make.top.equalTo(12)
            make.height.equalTo(20).priority(.high)
            make.left.equalTo(kMargin)
        }

        contentView.addSubview(statueLabel)
        statueLabel.snp.makeConstraints { (make) in
            make.right.equalTo(-kMargin)
            make.top.height.equalTo(orderNoLabel)
        }

        contentView.addSubview(goodCollectView)
        goodCollectView.snp.makeConstraints { (make) in
            make.top.equalTo(orderNoLabel.snp.bottom).offset(2)
            make.height.equalTo(106).priority(.high)
            make.left.equalTo(8)
            make.right.equalTo(-21)
//            make.width.equalTo(80*3+12*3)
        }
        
        contentView.addSubview(gradualView)
        gradualView.snp.makeConstraints { (make) in
            make.top.bottom.right.equalTo(goodCollectView)
            make.width.equalTo(21)
        }
        
        contentView.addSubview(arrowImageView)
        arrowImageView.snp.makeConstraints { (make) in
            make.top.equalTo(goodCollectView.snp.bottom).offset(13)
            make.right.equalTo(-kMargin)
        }
        
        contentView.addSubview(numLabel)
        numLabel.snp.makeConstraints { (make) in
            make.centerY.equalTo(arrowImageView)
            make.right.equalTo(arrowImageView.snp.left).offset(-1)
        }
        
        contentView.addSubview(priceLabel)
        priceLabel.snp.makeConstraints { (make) in
            make.centerY.equalTo(arrowImageView)
            make.right.equalTo(numLabel.snp.left).offset(-8)
            make.bottom.equalTo(-17)
        }

    }

    // MARK: - lazy properties
    
    let gradualView = UIView().then { view in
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
    
    lazy var goodCollectView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.minimumLineSpacing = 8
        layout.sectionInset = UIEdgeInsets(top: 0, left: 8, bottom: 0, right: 18)
//        layout.itemSize = CGSize(width: 80, height: 121+20)
        layout.estimatedItemSize = CGSize(width: 80, height: 121+20)
        layout.scrollDirection = .horizontal
        let view = UICollectionView(frame: .zero, collectionViewLayout: layout)
        view.backgroundColor = .adapterColor("#F6F6F6")
        view.showsHorizontalScrollIndicator = false
        view.register(cellWithClass: UICollectionViewCell.self)
        view.layer.cornerRadius = 4
        return view
    }()

    lazy var statueLabel: UILabel = {
        let view = UILabel()
        view.font = .xMedium(12)
        view.textColor = UIColor.x7A7A7A
        view.numberOfLines  = 1
        view.textAlignment = .right
        return view
    }()

    lazy var numLabel: UILabel = {
        let view = UILabel()
        view.font = .xLight(14)
        view.textColor = .x7A7A7A
        view.numberOfLines  = 1

        return view
    }()

    lazy var priceLabel: UILabel = {
        let view = UILabel()
        view.font = .sBold14
        view.textColor = UIColor.black
        return view
    }()

    lazy var orderNoLabel: UILabel = {
        let label = UILabel()
        label.textColor = .x7A7A7A
        label.font = .xRegular(12)
        return label
    }()

    lazy var arrowImageView = UIImageView(image: R.image.ic_more_gray()).then { view in
    }
    
}
