//
//  StoreBookCaseCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/3/15.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import class RxSwift.DisposeBag
import protocol RxSwift.ReactiveCompatible
import RxSwift
import HandyJSON
import UIKit

enum BookCaseType: String, HandyJSONEnum {
    case newProductArea = "A",
         hotSales = "B",
         productArea
}

class StoreBookCaseCell: UITableViewCell {
    var disposeBag = DisposeBag()
    var actionClosure: ((StoreInfoActionType) -> Swift.Void)?

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func prepareForReuse() {
        super.prepareForReuse()
        self.disposeBag = DisposeBag()
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.backgroundColor = .clear
        self.clipsToBounds = true
        self.selectionStyle = .none
        self.viewLayout()
    }
    
    var itemModel: StoreInfoLayoutItemModel? {
        didSet {
            self.collectionView.reloadData()
            self.bind()
        }
    }

    func bind() {
        self.itemModel?.isUIRefresh.bind { [weak self] (flag) in
            guard let self = self else { return }
            if flag {
                self.collectionView.reloadData()
                self.itemModel?.isUIRefresh.accept(false)
            }
        }.disposed(by: self.rx.disposeBag)
    }

    func viewLayout() {
        self.contentView.addSubview(self.bgImageView)
        self.contentView.addSubview(self.goodsBookCaseImageView)

        self.bgImageView.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
        }

        self.contentView.addSubview(self.collectionView)
        self.collectionView.snp.makeConstraints { (maker) in
            maker.left.right.top.equalToSuperview()
            maker.bottom.equalTo(-10)
            maker.height.equalTo(158).priority(.high)
        }

        self.goodsBookCaseImageView.snp.makeConstraints { (maker) in
            maker.right.equalTo(10)
            maker.left.equalTo(-9)
            maker.height.equalTo(34)
            maker.top.equalTo(collectionView.snp.bottom).offset(-44)
        }
    }

    lazy var goodsBookCaseImageView: UIImageView = {
        let view = UIImageView.init()
        view.image = R.image.store_goods_shelves()
        view.contentMode = .scaleAspectFill
        view.clipsToBounds = true
        return view
    }()

    lazy var bgImageView: UIImageView = {
        let view = UIImageView.init()
        view.contentMode = .scaleAspectFill
        view.clipsToBounds = true
        view.alpha = 0.4
        view.image = R.image.store_bottom_bg()
        return view
    }()

    /// 店铺标签
    lazy var collectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.scrollDirection = UICollectionView.ScrollDirection.horizontal
        let collectionView = UICollectionView.init(frame: CGRect.zero, collectionViewLayout: layout)
        collectionView.register(cellWithClass: StoreBookCaseSubViewCell.self)
        collectionView.delegate = self
        collectionView.dataSource = self
        collectionView.showsHorizontalScrollIndicator = false
        collectionView.backgroundColor = UIColor.clear
        collectionView.contentInset = UIEdgeInsets(top: 0, left: 16, bottom: 0, right: 16)
        return collectionView
    }()
}

extension StoreBookCaseCell: UICollectionViewDataSource, UICollectionViewDelegate, UICollectionViewDelegateFlowLayout {

    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return self.itemModel?.goodsList?.count ?? 0
    }

    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: StoreBookCaseSubViewCell.self, for: indexPath)
        if let goodsModels = self.itemModel?.goodsList {
            let goods = goodsModels[indexPath.row]
            if goods.stationsDTO?.currentZoneDetail == "A" {
                cell.caseType = .newProductArea
            } else if goods.stationsDTO?.currentZoneDetail == "B" {
                cell.caseType = .hotSales
            } else {
                cell.caseType = .productArea
            }
            cell.goodsModel = goods
        }
        return cell
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, minimumLineSpacingForSectionAt section: Int) -> CGFloat {
        return 22
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, minimumInteritemSpacingForSectionAt section: Int) -> CGFloat {
        return 0
    }

    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        if let goodsModels = self.itemModel?.goodsList {
            let goodsModel = goodsModels[indexPath.row]
            if goodsModel.spuType == 1 {
                let vc = MyBooksDetailVC()
                vc.spuCode = goodsModel.spuCode
                QLink.link(vc)
            } else {
                let vc = LifeDetailVC()
                vc.spuCode = goodsModel.spuCode
                QLink.link(vc)
            }
        }
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        return CGSize(width: 80, height: self.height-12)
    }
}

class StoreBookCaseSubViewCell: UICollectionViewCell {
    // MARK: - system
    override func awakeFromNib() {
        super.awakeFromNib()
        self.viewLayout()
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }

    required init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    var caseType: BookCaseType = .productArea
    var goodsModel: GoodsResultModel? {
        didSet {
            self.goodsSharedowImageView.isHidden = (goodsModel?.spuType == 3)
            if goodsModel?.spuType == 1 {
                self.goodsImageView.loadImagePath(path: goodsModel?.appImgUrl ?? "",
                                                  placeholder: R.image.store_goods_pld(), true)
            } else {
                self.goodsImageView.loadImagePath(path: goodsModel?.appImgUrl ?? "")
            }
            self.goodsNameLable.text = goodsModel?.appShowName
            self.classificationButton.setTitle(goodsModel?.firstCategoryName, for: .normal)
            self.classificationButton.isHidden = true

            if let firstCategoryName = goodsModel?.firstCategoryName {
                var width = firstCategoryName.exp_widthBoldForComment(fontSize: 10)
                width = (width > 50 ? 50 : width)
                self.classificationButton.snp.remakeConstraints { (maker) in
                    maker.left.equalToSuperview()
                    maker.height.equalTo(16)
                    maker.width.equalTo(width+20)
                    maker.top.equalTo(6)
                }
            }
            if self.caseType == .newProductArea {
                self.classificationButton.isHidden = (goodsModel?.firstCategoryName == nil)
                self.classificationButton.setBackgroundImage(R.image.store_goods_Yellow_tag(), for: .normal)
            } else if self.caseType == .hotSales {
                self.classificationButton.isHidden = (goodsModel?.firstCategoryName == nil)
                self.classificationButton.setBackgroundImage(R.image.store_goods_Red_tag(), for: .normal)
            } else {
                self.classificationButton.isHidden = true
            }
        }
    }
    // MARK: - viewLayout
    func viewLayout() {
        self.contentView.addSubview(goodsImageView)
        self.contentView.addSubview(goodsNameLable)
        self.goodsImageView.addSubview(classificationButton)
        self.goodsImageView.addSubview(goodsSharedowImageView)
        self.makeConstraints()
    }

    // MARK: - makeConstraints
    func makeConstraints() {

        self.goodsImageView.snp.makeConstraints { (maker) in
            maker.left.right.top.equalToSuperview()
        }
        self.classificationButton.snp.makeConstraints { (maker) in
            maker.left.equalToSuperview()
            maker.height.equalTo(16)
            maker.width.equalTo(50)
            maker.top.equalTo(6)
        }
        self.goodsSharedowImageView.snp.makeConstraints { (maker) in
            maker.left.top.bottom.equalToSuperview()
        }
        self.goodsNameLable.snp.makeConstraints { (maker) in
            maker.top.equalTo(goodsImageView.snp.bottom).offset(21)
            maker.height.equalTo(18)
            maker.left.right.bottom.equalToSuperview()
        }
    }

    // MARK: - - lazy
    lazy var goodsImageView: UIImageView = {
        let view = UIImageView.init()
        view.cornerRadius = 4
        view.layer.borderWidth = 0.5
        view.layer.borderColor = UIColor.adapterColor("#C0C0C0").withAlphaComponent(0.6).cgColor
        view.contentMode = .scaleAspectFill
        view.image = R.image.store_goods_pld()
        return view
    }()

    lazy var goodsSharedowImageView: UIImageView = {
        let view = UIImageView.init()
        view.image = R.image.store_goods_3d()
        return view
    }()

    lazy var goodsNameLable: UILabel = {
        let view = UILabel.init()
        view.font = .xRegular(12)
        view.textColor = .x666666
        view.textAlignment = .center
        view.text = "花园中的处子"
        view.lineBreakMode = .byTruncatingTail

        return view
    }()

    lazy var classificationButton: UIButton = {
        let view = UIButton.init()
        view.isUserInteractionEnabled = false
        view.titleLabel?.font =  UIFont.boldSystemFont(ofSize:10)
        view.setTitleColor(.white, for: .normal)
        view.contentHorizontalAlignment = .center
        view.titleLabel?.lineBreakMode = .byTruncatingTail
        view.contentEdgeInsets = UIEdgeInsets.init(top: 0, left: 10, bottom: 0, right: 10)
        view.setBackgroundImage(R.image.store_goods_Yellow_tag(), for: .normal)
        return view
    }()
}
