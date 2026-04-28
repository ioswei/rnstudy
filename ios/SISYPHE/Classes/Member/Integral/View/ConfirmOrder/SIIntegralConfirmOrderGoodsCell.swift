//
//  SIIntegralConfirmOrderGoodsCell.swift
//  SISYPHE
//
//  Created by blank on 2024/7/24.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUIKit
import UIKit

class SIIntegralConfirmOrderGoodsCell: UITableViewCell {
    
    var tapHandler: Function?
    
    let titleLabel = UILabel().then { label in
        label.font = .font_title_04_500()
        label.textColor = .color_text_icon_black_1
        label.text = "积分商品"
    }

    let lineView = UIView().then { view in
        view.backgroundColor = .xF0F0F0
        view.isHidden = true
    }

    lazy var collectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.scrollDirection = .horizontal
        layout.minimumLineSpacing = SpacingMacro.spacing_s
        layout.minimumInteritemSpacing = SpacingMacro.spacing_s
        layout.sectionInset = UIEdgeInsets(top: SpacingMacro.spacing_xs, left: SpacingMacro.spacing_m, bottom: SpacingMacro.spacing_m, right: 0)
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .white
        collectionView.register(cellWithClass: IntegralConfirmOrderGoodsInfoCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.showsHorizontalScrollIndicator = false
        collectionView.layer.masksToBounds = true
        return collectionView
    }()

    let gradualView = UIView().then { view in
        view.frame = CGRect(x: 0, y: 0, width: 98.sfit, height: IntegralConfirmOrderGoodsInfoCell.size.height)
        let layer = CAGradientLayer()
        layer.colors = [
            UIColor(red: 1, green: 1, blue: 1, alpha: 0).cgColor,
            UIColor(red: 1, green: 1, blue: 1, alpha: 0.7).cgColor,
            UIColor(red: 1, green: 1, blue: 1, alpha: 0.8).cgColor,
            UIColor(red: 1, green: 1, blue: 1, alpha: 1).cgColor,
        ]
        layer.locations = [0, 0.47, 0.61, 1]
        layer.startPoint = CGPoint(x: 0, y: 0)
        layer.endPoint = CGPoint(x: 0.5, y: 0)
        layer.frame = CGRect(x: 0, y: 0, width: 98.sfit, height: IntegralConfirmOrderGoodsInfoCell.size.height)
        view.layer.addSublayer(layer)
        view.isUserInteractionEnabled = false
        view.backgroundColor = .clear

    }

    let amountLabel = UILabel().then { label in
        label.font = .font_body_02_400()
        label.textColor = .color_text_icon_black_4
        label.textAlignment = .right
        label.text = "共3件"
    }

    var goodsList: [SIIntegralConfirmOrderInfoModel]? {
        didSet {
            guard let goodsList = self.goodsList else {
                gradualView.isHidden = true
                return
            }
            var count = 0
            goodsList.forEach { model in
                count += model.number
            }
            self.amountLabel.text = "共\(count)件"
            self.collectionView.reloadData()
            let width = CGFloat(goodsList.count) * (IntegralConfirmOrderGoodsInfoCell.size.width + SpacingMacro.spacing_s) + SpacingMacro.spacing_m
            if width > QWidthScreen - 98.sfit {
                gradualView.isHidden = false
                collectionView.contentInset = UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 98.sfit)
            } else {
                collectionView.contentInset = UIEdgeInsets.zero
                gradualView.isHidden = true
            }
        }
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        rx.tapGesture().when(.recognized).subscribe(onNext: { _ in
            if self.tapHandler != nil {
                self.tapHandler!()
            }
        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: rx.disposeBag)

        contentView.addSubviews([titleLabel, lineView, collectionView, gradualView])
        titleLabel.snp.makeConstraints { maker in
            maker.top.equalToSuperview().offset(SpacingMacro.spacing_m)
            maker.left.equalTo(SpacingMacro.spacing_m)
        }
        lineView.snp.makeConstraints { make in
            make.left.equalTo(50)
            make.right.equalTo(-SpacingMacro.spacing_m)
            make.centerY.equalTo(titleLabel)
            make.height.equalTo(0.5)
        }

        let arrow = UIImageView(image: R.image.ic_more_gray())
        contentView.addSubview(arrow)
        arrow.snp.makeConstraints { maker in
            maker.trailing.equalToSuperview().offset(-SpacingMacro.spacing_m)
            maker.centerY.equalTo(self.collectionView)
        }
        contentView.addSubview(amountLabel)
        amountLabel.snp.makeConstraints { maker in
            maker.centerY.equalTo(arrow)
            maker.right.equalTo(arrow.snp.left).offset(-SpacingMacro.spacing_xxxs)
        }
        collectionView.snp.makeConstraints { maker in
            maker.left.right.equalToSuperview()
            maker.top.equalTo(titleLabel.snp.bottom)
            maker.height.equalTo(IntegralConfirmOrderGoodsInfoCell.size.height + SpacingMacro.spacing_xs + SpacingMacro.spacing_m)
            maker.bottom.equalToSuperview()
        }

        gradualView.snp.makeConstraints { maker in
            maker.right.equalTo(self.collectionView.snp.right)
            maker.top.equalTo(self.collectionView).offset(SpacingMacro.spacing_xs)
            maker.width.equalTo(98.sfit)
            maker.height.equalTo(IntegralConfirmOrderGoodsInfoCell.size.height)
        }

        amountLabel.setContentHuggingPriority(.defaultHigh, for: .horizontal)
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

extension SIIntegralConfirmOrderGoodsCell: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    func numberOfSections(in collectionView: UICollectionView) -> Int {
        return goodsList?.count ?? 0
    }

    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return 1
    }

    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: IntegralConfirmOrderGoodsInfoCell.self, for: indexPath)
        if let goods = goodsList?[indexPath.section] {
            cell.config(goods)
        }
        return cell
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        return IntegralConfirmOrderGoodsInfoCell.size
    }
}

internal class IntegralConfirmOrderGoodsInfoCell: UICollectionViewCell {
    static let size = CGSize(width: 80.sfit, height: 80.sfit)

    lazy var coverImageView = ImageShadowBaseView().then { shadowBaseView in
        shadowBaseView.style = ImageShadowBaseViewStyle.high.shadowLayerType
    }

    private lazy var bookImageView = SIImageView(imageType: .cultural).then { view in
        view.clipsToBounds = true
        view.contentMode = .scaleAspectFill
    }

    private lazy var bookBgView = UIView().then { view in
        view.backgroundColor = .white
    }

//    private lazy var bookShadowView = UIView().then { view in
//        view.backgroundColor = .white
//        view.layer.shadowColor = UIColor(red: 0.478, green: 0.478, blue: 0.478, alpha: 0.15).cgColor
//        view.layer.shadowOpacity = 1
//        view.layer.shadowRadius = 6
//        view.layer.shadowOffset = CGSize(width: 0.sfit, height: 4.sfit)
//    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        bookImageView.si.cornerRadius = 4.sfit
        contentView.addSubviews([bookBgView])

        bookBgView.addSubview(bookImageView)

//        bookShadowView.snp.makeConstraints { make in
//            make.center.size.equalTo(bookImageView)
//        }

        bookBgView.snp.remakeConstraints { make in
            make.top.left.right.equalToSuperview()
            make.height.equalTo(IntegralConfirmOrderGoodsInfoCell.size.height)
        }

        bookImageView.snp.remakeConstraints { make in
            make.edges.equalToSuperview()
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func config(_ goods: SIIntegralConfirmOrderInfoModel) {
        bookImageView.si.loadImagePath(path: goods.productImg, type: .cultural)
    }
}
