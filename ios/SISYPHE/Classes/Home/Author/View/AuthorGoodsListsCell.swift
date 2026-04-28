//
//  AuthorGoodsListsCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/9/3.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.BaseCell
import UIKit


class AuthorGoodsListsCell: BaseCell {

    deinit {
        AuthorDetailBaseTablView.gestureRecognizer = true
    }
    
    override func viewLayout() {
        self.contentView.addSubview(self.collectionView)
        self.collectionView.snp.makeConstraints { maker in
            maker.height.equalTo(200-135+135.fit) // , -20荣耀高度
            maker.top.bottom.left.right.equalTo(0)
        }
    }
    var authorCode: String = ""
    override var model: Any? {
        didSet {
            if let goodsList = model as? [AuthorGoodsModel] {
                self.goodsList = goodsList
                if goodsList.first(where: { $0.showGoodsRelatedTitle.count > 0 }) != nil {
                    self.collectionView.snp.remakeConstraints { maker in
                        maker.height.equalTo(200-135+135.fit)
                        maker.top.bottom.left.right.equalTo(0)
                    }
                } else {
                    self.collectionView.snp.remakeConstraints { maker in
                        maker.height.equalTo(200-135+135.fit-25)
                        maker.top.bottom.left.right.equalTo(0)
                    }
                }
                DispatchQueue.main.async {
                    self.collectionView.reloadData()
                    DispatchQueue.main.async {
                        self.exposureEvent()
                    }
                }
            }
        }
    }
    private var goodsList =  [AuthorGoodsModel]()
    lazy var collectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.scrollDirection = UICollectionView.ScrollDirection.horizontal
        let collectionView = UICollectionView.init(frame: CGRect.zero, collectionViewLayout: layout)
        collectionView.register(cellWithClass: AuthorBookItemCell.self)
        collectionView.delegate = self
        collectionView.dataSource = self
        collectionView.bounces = false
        collectionView.showsHorizontalScrollIndicator = false
        collectionView.backgroundColor = .white
        collectionView.contentInset = UIEdgeInsets(top: 0, left: 16, bottom: 0, right: 16)
        return collectionView
    }()
}

extension AuthorGoodsListsCell: UICollectionViewDataSource, UICollectionViewDelegate, UICollectionViewDelegateFlowLayout {

    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return self.goodsList.count
    }

    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: AuthorBookItemCell.self, for: indexPath)
        cell.authorCode = self.authorCode
        cell.model = self.goodsList[indexPath.item]
        return cell
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, minimumLineSpacingForSectionAt section: Int) -> CGFloat {
       return 16
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, minimumInteritemSpacingForSectionAt section: Int) -> CGFloat {
        return 0
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        return CGSize(width: 90.fit, height: self.height)
    }

    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        self.delegate?.actionCell?(cell: self, model: self.goodsList[indexPath.item])

        let goodsModel = self.goodsList[indexPath.item]
        let params = ["index": "\(indexPath.item)", "spuCode": goodsModel.spuCode]
        Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxwriter_detail_goods.rawValue, properties: params)
    }

    func scrollViewDidEndDecelerating(_ scrollView: UIScrollView) {
        self.scrollStop(scrollView: scrollView)
    }

    func scrollViewDidEndDragging(_ scrollView: UIScrollView, willDecelerate decelerate: Bool) {
        if !decelerate {
            self.scrollStop(scrollView: scrollView)
        }
    }

    func scrollViewWillBeginDragging(_ scrollView: UIScrollView) {
        self.exposureEvent()
    }

    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        AuthorDetailBaseTablView.gestureRecognizer = false
    }

    func scrollStop(scrollView: UIScrollView) {
        let scrollStop = !scrollView.isTracking && !scrollView.isDragging && !scrollView.isDecelerating
        if scrollStop {
            AuthorDetailBaseTablView.gestureRecognizer = true
        }
    }

    func exposureEvent() {
        for cell in self.collectionView.visibleCells {
            if let cell = cell as? AuthorBookItemCell,
               let goodsModel = cell.model,
               let indexPath = self.collectionView.indexPath(for: cell) {
                let params = ["index": "\(indexPath.item)", "spuCode": goodsModel.spuCode]
                Tracker.track(event: SysAnalyticsExposureName.xxwriter_detail_explod_good.rawValue, properties: params)
            }
        }
    }
}

class AuthorBookItemCell: UICollectionViewCell {
    // MARK: - system
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }

    required init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    // MARK: - viewLayout
    func viewLayout() {
        self.addSubview(self.titleLabel)
        self.addSubview(self.coverImageView)
        self.addSubview(self.honorLable)
        self.makeConstraints()
    }
    var authorCode: String = ""
    var model: AuthorGoodsModel? {
        didSet {
//            if let _ = model?.authors?.first(where: {$0.authorType == 2 && $0.authorCode == self.authorCode}) {
//                self.honorLable.text = "参与翻译"
//            } else {
//                self.honorLable.text = ""
//            }
            if model?.showGoodsRelatedTitle.count ?? 0 > 0 {
                self.honorLable.text = model?.showGoodsRelatedTitle
            }else{
                self.honorLable.text = ""
            }
            if model?.spuType == 1 || model?.spuType == 4{
                self.coverImageView.exp_loadImagePath(path: model?.appImgUrl, placeholder: R.image.store_goods_pld(), true)
            } else {
                self.coverImageView.exp_loadImagePath(path: model?.appImgUrl)
            }
            self.titleLabel.text = model?.spuName
            self.advanceBuyLabel.isHidden = (model?.spuAdvanceSale == 0)
        }
    }
    // MARK: - makeConstraints
    func makeConstraints() {
        self.coverImageView.snp.makeConstraints { (maker) in
            maker.left.right.top.equalToSuperview()
            maker.height.equalTo(135.fit)
        }
        self.coverImageView.addSubview(advanceBuyLabel)
        self.titleLabel.snp.makeConstraints { (maker) in
            maker.leading.trailing.equalTo(coverImageView)
            maker.top.equalTo(coverImageView.snp.bottom).offset(8)
            maker.height.equalTo(20)
        }
        self.honorLable.snp.makeConstraints { maker in
            maker.leading.trailing.equalTo(coverImageView)
            maker.top.equalTo(titleLabel.snp.bottom)
            maker.height.equalTo(20)
        }
    }
    // MARK: - lazy
    lazy var coverImageView = ImageShadowBaseView().then { shadowBaseView in
        shadowBaseView.style = ImageShadowBaseViewStyle.high.shadowLayerType
    }

    lazy var titleLabel: UILabel = {
        let label = UILabel()
        label.textAlignment = .left
        label.font = .xRegular(12)
        label.textColor = .black
        label.text = "知更鸟女孩6"
        return label
    }()

    lazy var honorLable: UILabel = {
        let label = UILabel()
        label.textAlignment = .left
        label.font = .xRegular(12)
        label.textColor = .x7A7A7A
        label.text = ""
        return label
    }()

    //预售标识
    lazy var advanceBuyLabel = UILabel.advanceBuyLabel()
}
