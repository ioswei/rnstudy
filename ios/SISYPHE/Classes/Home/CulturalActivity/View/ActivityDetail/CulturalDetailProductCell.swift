//
//  CulturalDetailProductCell.swift
//  SISYPHE
//
//  Created by sy.best on 2023/6/15.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.MainScheduler
import protocol RxSwift.ReactiveCompatible
import typealias RxSwift.RxTimeInterval
import typealias SiSYPHEBase.Function
import typealias SiSYPHEBase.FunctionParam
import let SiSYPHEBase.QWidthScreen

import struct SiSYPHEUIKit.SpacingMacro
import UIKit

class CulturalDetailProductCell: UITableViewCell {
    var cultrualDetailModal: CulturalActivityDetailModel? {
        didSet {
            guard let list = cultrualDetailModal?.sortGoodsList() else {
                return
            }
            productsArray = list
            productCountLabel.text = productsArray.count > 1 ? "\(productsArray.count)" : ""

            var haveBuyGoods = false
            productsArray.forEach { model in
                if model.type == .goods {
                    haveBuyGoods = true
                }
            }
            addToCartBtn.isHidden = !haveBuyGoods

            layout.ignoreScrollPageWidth = true
            layout.scrollPageWidth = QWidthScreen

            layout.itemSize = CGSizeMake(cellWidth, cellHeight)

            collectionView.reloadData()
            collectionView.layoutIfNeeded()
        }
    }

    /// 商品
    var productsArray: [ActivityProductModel] = []
    let cellWidth = 100.0.sfit
    let cellHeight = 150.0.sfit + 22 + 17 + 8 + 2

    lazy var layout = HomePageFlowLayout()
    lazy var collectionView: UICollectionView = {
        layout.scrollDirection = .horizontal
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)

        collectionView.contentInset = UIEdgeInsets(top: 0, left: 16, bottom: 0, right: 16)
        collectionView.showsHorizontalScrollIndicator = false
        collectionView.backgroundColor = .white
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.register(cellWithClass: CulturalAuthorProductionCell.self)
        collectionView.register(cellWithClass: CulturalAuthorProductionSimpleCell.self)
        collectionView.register(cellWithClass: SIHomeBookCell.self)
        return collectionView
    }()

    var productTitleLabel: UILabel = {
        let label = UILabel()
        label.text = "相关作品"
        label.font = .sBold16
        label.textColor = .x333333
        return label
    }()

    var productCountLabel: UILabel = {
        let label = UILabel()
        label.font = .xSemibold(12)
        label.textColor = .x333333
        return label
    }()

    // 一键加购 按钮
    lazy var addToCartBtn: UIButton = {
        let btn = UIButton()
        btn.setTitle("一键加购", for: .normal)
        btn.setTitleColor(.black, for: .normal)
        btn.titleLabel?.font = .xRegular(12)
        btn.layer.cornerRadius = 2
        btn.si.boderColor(UIColor.adapterColor("#C4C4C4"), boderWidth: 1)
        return btn
    }()

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        viewLayout()
    }

    /// 点击商品跳转
    var clickProductBlock: FunctionParam?

    func viewLayout() {
        backgroundColor = .color_background_gray_1
        let groupView = UIView()
        groupView.backgroundColor = .white
        groupView.layer.cornerRadius = 4
        groupView.clipsToBounds = true

        contentView.addSubview(groupView)
        groupView.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.left.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_s)
            make.bottom.equalToSuperview()
        }

        let placeholderView = UIView()

        groupView.addSubviews([productTitleLabel, productCountLabel, addToCartBtn, placeholderView, collectionView])

        productTitleLabel.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_s)
            make.height.equalTo(22)
            make.top.equalTo(SpacingMacro.spacing_s)
        }

        productCountLabel.snp.makeConstraints { make in
            make.left.equalTo(productTitleLabel.snp.right).offset(4)
            make.top.equalTo(SpacingMacro.spacing_s)
        }
        productCountLabel.isHidden = true

        addToCartBtn.snp.makeConstraints { make in
            make.right.equalTo(-16)
            make.centerY.equalTo(productTitleLabel)
            make.width.equalTo(64)
            make.height.equalTo(24)
        }

        placeholderView.snp.makeConstraints { make in
            make.top.equalTo(productTitleLabel.snp.bottom).offset(SpacingMacro.spacing_s)
            make.left.right.equalTo(0)
            make.height.equalTo(150.sfit + 28 + SpacingMacro.spacing_s)
            make.bottom.equalToSuperview()
        }

        collectionView.snp.makeConstraints { make in
            make.top.equalTo(productTitleLabel.snp.bottom).offset(SpacingMacro.spacing_s)
            make.left.right.equalTo(0)
            make.height.equalTo(cellHeight)
        }

        // 一键加购
        addToCartBtn.rx.tap().throttle(RxTimeInterval.milliseconds(1000), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            if !SiSYPHEAuth.isSignIn {
                QLink.linkLogin()
                return
            }
            self.getBookList()
        }).disposed(by: self.rx.disposeBag)
    }

    // 一键购买弹窗
    private lazy var buyView: ArticleBuyView = {
        let view = ArticleBuyView()
        view.cartReply.skip(1).subscribe(onNext: { _ in
//            if SiSYPHEAuth.isSignIn {
//                CartCountRefreshManager.instance.fetchShoppingCartSum()
//            }
        }).disposed(by: rx.disposeBag)
        return view
    }()

    // 获取一键加购列表数据
    private func getBookList() {
        var arr = [String]()
        for item in self.productsArray {
            if item.goodsStatus == .goods {
                arr.append(item.spuCode)
            }
        }
        if arr.count == 0 {
            return
        }
        QNetworking.request(ArticleApi.getBookList(params: ["spuList": arr]).mapi) { model in
            if model.code == .success {
                if let tempModel = model.transform(type: ArticleGoodsModel.self, data: model.data as? [Any]) {
                    self.buyView.show()
                    self.buyView.list = tempModel
                }
            } else {
                QToast(message: model.message ?? "获取一键加购列表失败")
            }
        }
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
}

extension CulturalDetailProductCell: UICollectionViewDataSource, UICollectionViewDelegate, UICollectionViewDelegateFlowLayout {
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return productsArray.count
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        return CGSizeMake(cellWidth, cellHeight)
    }

    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: SIHomeBookCell.self, for: indexPath)
        cell.model = productsArray[indexPath.row].homeBookModel
        return cell
    }

    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        if clickProductBlock != nil {
            let model = productsArray[indexPath.row]
            if model.type == .goods {
                clickProductBlock!(model)
            } else {
                QToast(message: "非西西弗商品，无法查看更多详情")
            }
        }
    }
}

extension ActivityProductModel {
    var homeBookModel: SIHomeBookModel {
        SIHomeBookModel(spuCode: spuCode, coverUrl: imgUrl, productName: spuName, labelType: .NONE)
    }
}
