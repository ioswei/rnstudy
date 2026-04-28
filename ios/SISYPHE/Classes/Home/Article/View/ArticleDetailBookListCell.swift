//
//  ThemeDetailBookListCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/12/30.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//
import let SiSYPHEBase.kMargin
import typealias SiSYPHEBase.Function
import UIKit

let kThemeMoreH: CGFloat = 52.0

class ArticleDetailBookListCell: UITableViewCell {
    var buyBlock: Function?
    var isFold = false {
        didSet {
            if isFold {
                buyBtn.isHidden = false
                UIView.animate(withDuration: 0.2) {
                    self.imageArrow.transform = CGAffineTransform(rotationAngle: CGFloat(Double.pi))
                }
            } else {
                buyBtn.isHidden = true
                UIView.animate(withDuration: 0.2) {
                    self.imageArrow.transform = CGAffineTransform.identity
                }
            }
            rightFoldLbl.isHidden = !buyBtn.isHidden
        }
    }

    var modelList = [ArticleGoodsModel]() {
        didSet {
            self.collectionView.reloadData()
        }
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        backgroundColor = UIColor.clear
        viewLayout()
    }

    required init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    lazy var blurView = UIView().then { view in
        view.backgroundColor = UIColor.adapterColor("#E6E6E6")
    }

    lazy var buyBtn = UIButton().then {
        $0.setTitle("一键加购", for: .normal)
        $0.backgroundColor = UIColor.white
        $0.setTitleColor(UIColor.black, for: .normal)
        $0.titleLabel?.font = .xRegular(12)
        $0.layer.cornerRadius = 12
        $0.layer.masksToBounds = true
        $0.addTarget(self, action: #selector(buyClick), for: .touchUpInside)
        $0.isHidden = true
    }

    lazy var imageArrow = UIImageView().then {
        $0.image = EFIconFontSisypheTool.imageIconFont(.iconArrowDown, 16, UIColor.adapterColor("#7A7A7A"), nil)
        $0.isUserInteractionEnabled = true
    }

    lazy var nameLbl = UILabel().then {
        $0.textColor = UIColor.black
        $0.text = "文中好物"
        $0.font = .xRegular(14)
    }

    lazy var rightFoldLbl = UILabel().then {
        $0.textColor = UIColor.adapterColor("#7A7A7A")
        $0.text = "展开看看"
        $0.font = .xRegular(14)
        $0.textAlignment = .right
    }

    lazy var rightFoldSkeletonLbl = UIView()

    // MARK: - viewLayout

    @objc func buyClick() {
        buyBlock?()
    }

    /// 骨架图布局
    func layoutSkeletonableView() {
        isSkeletonable = true
        nameLbl.isSkeletonable = true
        rightFoldSkeletonLbl.isSkeletonable = true
        rightFoldSkeletonLbl.isUserInteractionEnabled = false
    }

    func viewLayout() {
        layoutSkeletonableView()

        clipsToBounds = true
        contentView.addSubview(blurView)
        blurView.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }

        contentView.addSubview(collectionView)
        collectionView.snp.makeConstraints { make in
            make.top.equalTo(kThemeMoreH + 2)
            make.left.right.equalToSuperview()
            make.height.equalTo(ArticleDetailBookCollectCell.cellSize.height)
        }

        contentView.addSubview(buyBtn)
        buyBtn.snp.makeConstraints { make in
            make.width.equalTo(76)
            make.height.equalTo(24)
            make.top.equalTo(14)
            make.right.equalTo(-44)
        }

        contentView.addSubview(nameLbl)
        nameLbl.snp.makeConstraints { make in
            make.centerY.equalTo(buyBtn)
            make.left.equalTo(kMargin)
            make.width.equalTo(66)
        }

        contentView.addSubview(imageArrow)
        imageArrow.snp.makeConstraints { make in
            make.right.equalTo(-kMargin)
            make.width.height.equalTo(kMargin)
            make.centerY.equalTo(buyBtn)
        }

        contentView.addSubview(rightFoldLbl)
        rightFoldLbl.snp.makeConstraints { make in
            make.right.equalTo(imageArrow.snp.left).offset(-4)
            make.centerY.equalTo(buyBtn)
        }

        contentView.addSubview(rightFoldSkeletonLbl)
        rightFoldSkeletonLbl.snp.makeConstraints { make in
            make.right.equalTo(contentView).offset(-16)
            make.centerY.equalTo(buyBtn)
            make.width.equalTo(80)
            make.height.equalTo(20)
        }
    }

    lazy var collectionView: UICollectionView = {
        let flowLayout = UICollectionViewFlowLayout()
//        flowLayout.itemSize = ArticleDetailBookCollectCell.cellSize
//        flowLayout.minimumLineSpacing = kMargin
//        flowLayout.minimumInteritemSpacing = 12
        flowLayout.scrollDirection = .horizontal

        let collection = UICollectionView(frame: CGRect.zero, collectionViewLayout: flowLayout)
        contentView.addSubview(collection)
        collection.backgroundColor = UIColor.clear
        collection.contentInset = UIEdgeInsets(top: 0, left: kMargin, bottom: 0, right: kMargin)
        collection.showsVerticalScrollIndicator = false
        collection.showsHorizontalScrollIndicator = false
        collection.si.addDelegate(self)
        collection.register(cellWithClass: ArticleDetailBookCollectCell.self)
        collection.isScrollEnabled = true
        return collection

    }()
}

extension ArticleDetailBookListCell: UICollectionViewDataSource, UICollectionViewDelegate, UICollectionViewDelegateFlowLayout {
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return modelList.count
    }

    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: ArticleDetailBookCollectCell.self, for: indexPath)
        cell.model = modelList[indexPath.row]
        return cell
    }

    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        let model = modelList[indexPath.row]

        let vcModel = GoodsLinkModel(spuType: model.spuType, spuCode: model.spuCode, sourcePage: "文章页")
        QLink.linkGoodsVC(from: vcModel)
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, minimumLineSpacingForSectionAt section: Int) -> CGFloat {
        return kMargin
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, minimumInteritemSpacingForSectionAt section: Int) -> CGFloat {
        return 12
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        let model = modelList[indexPath.row]
        let size = ArticleDetailBookCollectCell.cellSize
        if model.spuType == 3 {
            return CGSize(width: size.height, height: size.height)
        } else {
            return size
        }
    }
}
