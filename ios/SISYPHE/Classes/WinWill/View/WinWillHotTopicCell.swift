//
//  WinWillHotTopicCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/5/31.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import class RxSwift.DisposeBag
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QWidthScreen

import UIKit


enum BookCaseType: String, HandyJSONEnum {
    case newProductArea = "A",
         hotSales = "B",
         productArea
}
class WinWillHotTopicCell: UITableViewCell {
    var disposeBag = DisposeBag()
    var actionClosure: ((GoodsResultModel) -> Swift.Void)?
    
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
    
    var itemModel: WinWillTagModel? {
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
        self.contentView.addSubview(self.collectionView)
        
        //(QWidthScreen-40-18*2)/3.0
        let itemWidth =  QWidthScreen / 3 - 25.33
        //(itemWidth*150/100)+23/
        let itemHeight = 1.5 * itemWidth + 23
        self.collectionView.snp.makeConstraints { (maker) in
            maker.left.right.bottom.top.equalToSuperview()
            maker.height.equalTo(itemHeight).priority(.high)
        }
    }
    /// 店铺标签
    lazy var collectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.scrollDirection = UICollectionView.ScrollDirection.horizontal
        //(QWidthScreen-40-18*2)/3
        let itemWidth = QWidthScreen / 3 - 25.33
        let itemHeight = 1.5 * itemWidth + 23
        
        layout.itemSize = CGSize.init(width: itemWidth - 0.5, height: itemHeight)
        let collectionView = UICollectionView.init(frame: CGRect.zero, collectionViewLayout: layout)
        collectionView.register(cellWithClass: WinWillHotTopicSubCell.self)
        collectionView.delegate = self
        collectionView.dataSource = self
        collectionView.showsHorizontalScrollIndicator = false
        collectionView.backgroundColor = UIColor.clear
        collectionView.contentInset = UIEdgeInsets(top: 0, left: 20, bottom: 0, right: 20)
        return collectionView
    }()
}

extension WinWillHotTopicCell: UICollectionViewDataSource, UICollectionViewDelegate, UICollectionViewDelegateFlowLayout {
    
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return self.itemModel?.goods?.count ?? 0
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: WinWillHotTopicSubCell.self, for: indexPath)
        if let goodsModels = self.itemModel?.goods {
            let goods = goodsModels[indexPath.row]
            cell.goodsModel = goods
        }
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, minimumLineSpacingForSectionAt section: Int) -> CGFloat {
        return 18
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, minimumInteritemSpacingForSectionAt section: Int) -> CGFloat {
        return 0
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        if let goodsModels = self.itemModel?.goods {
            let goodsModel = goodsModels[indexPath.row]
            
            
            let model = GoodsLinkModel(spuType: goodsModel.spuType, spuCode: goodsModel.spuCode, sourcePage: "镜像店商品列表页",stationCode: ShareData.instance.stationCode)
            QLink.linkGoodsVC(from: model)
            
            
            let clickParams = ["categoryCode": self.itemModel?.tagCode ?? "", "index": indexPath.row, "spuCode": goodsModel.spuCode] as [String: Any]
            Tracker.track(event: SysAnalyticsWinWillEventName.xxfhottopics_type_goods.rawValue, properties: clickParams)
        }
    }
}

class WinWillHotTopicSubCell: UICollectionViewCell {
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
            self.goodsImageView.si.loadBookImagePath(path: (goodsModel?.appImgUrl ?? "").resizeImage(QWidthScreen/3.0),
                                                     placeholder: R.image.store_goods_pld(), true)
            self.goodsNameLable.text = goodsModel?.appShowName
        }
    }
    // MARK: - viewLayout
    func viewLayout() {
        self.contentView.addSubview(goodsImageView)
        self.contentView.addSubview(goodsNameLable)
        self.goodsImageView.addSubview(goodsSharedowImageView)
        self.makeConstraints()
    }
    
    // MARK: - makeConstraints
    func makeConstraints() {
        self.goodsImageView.snp.makeConstraints { (maker) in
            maker.left.right.top.equalToSuperview()
            maker.bottom.equalTo(-23)
        }
        self.goodsSharedowImageView.snp.makeConstraints { (maker) in
            maker.left.top.bottom.equalToSuperview()
        }
        self.goodsNameLable.snp.makeConstraints { (maker) in
            maker.left.right.bottom.equalToSuperview()
            maker.top.equalTo(goodsImageView.snp.bottom).offset(5)
        }
    }
    
    // MARK: - - lazy
    lazy var goodsImageView: ImageCommodityView = {
        let view = ImageCommodityView.init()
        view.cornerRadius = 4
        view.layer.borderWidth = 0.5
        view.layer.borderColor = UIColor.adapterColor("#C0C0C0").withAlphaComponent(0.6).cgColor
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
}
