//
//  CulActivityReviewPicsCell.swift
//  SISYPHE
//
//  Created by sy.best on 2024/1/9.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
// 活动详情 活动回顾 图片九宫格

import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QWidthScreen
import struct SiSYPHEUIKit.SpacingMacro
import SiSYPHEUrlRoutes
import UIKit

class CulActivityReviewPicsCell: BaseCell {
    static let MiddleWidth = floor((QWidthScreen - 38.0 - SpacingMacro.spacing_s * 2) / 2.0)
    static let MinWidth = floor((QWidthScreen - 48.0 - SpacingMacro.spacing_s * 2) / 3.0)
    let BigItemSize = CGSize(width: QWidthScreen - 32.0, height: (QWidthScreen - 32.0 - SpacingMacro.spacing_s * 2) / 343.0 * 228.0)
    let MiddleItemSize = CGSize(width: CulActivityReviewPicsCell.MiddleWidth, height: CulActivityReviewPicsCell.MiddleWidth)
    let MinItemSize = CGSize(width: CulActivityReviewPicsCell.MinWidth, height: CulActivityReviewPicsCell.MinWidth)
    
    /// 照片回顾信息列表
    var photoReviewInfos = [PhotoReviewInfosModel]() {
        didSet {
            if !photoReviewInfos.isEmpty {
                contentView.isHidden = false
                collectionView.reloadData()
                updateSnp()
            } else {
                contentView.isHidden = true
                collectionView.reloadData()
            }
        }
    }
    
    lazy var titleLabel = UILabel().then { label in
        label.font = UIFont.sBold16
        label.textColor = UIColor.color_text_icon_black_2
        label.text = "活动回顾"
    }
    
    /// 数据模型
    var reviewInfoModel: TextReviewInfoModel?
    
    
    
    lazy var textView = CulAacReviewChartView().then { view in
        view.backgroundColor = .white
    }
    
    lazy var collectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.minimumLineSpacing = 8
        layout.minimumInteritemSpacing = 8
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.delegate = self
        collectionView.dataSource = self
        collectionView.register(cellWithClass: CulActivityReviewPicsItemCell.self)
        collectionView.isScrollEnabled = false
        return collectionView
    }()
    
    var refreshCellBlock: (() -> Void)?
    
    lazy var photoBrowserAnimator: PhotoBrowserAnimator = PhotoBrowserAnimator()
    
    override func mounted() {
        textView.unfoldBlock = { [weak self] in
            guard let `self` = self else { return }
            self.reviewInfoModel?.inner_unForld = !(self.reviewInfoModel?.inner_unForld ?? true)
            self.refreshCellBlock?()
        }
    }
    
    override func viewLayout() {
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
        
        groupView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.left.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.height.equalTo(22)
        }
        
        groupView.addSubview(textView)
        textView.snp.makeConstraints { make in
            make.top.equalTo(titleLabel.snp.bottom).offset(SpacingMacro.spacing_s)
            make.left.equalToSuperview()
            make.right.equalToSuperview()
            make.height.equalTo(0)
        }
        
        groupView.addSubview(collectionView)
    }
    
    /// 更新布局
    func updateSnp() {
        if photoReviewInfos.count == 1 {
            collectionView.snp.remakeConstraints { make in
                make.top.equalTo(textView.snp.bottom).offset(SpacingMacro.spacing_s)
                make.left.equalToSuperview().offset(SpacingMacro.spacing_s)
                make.right.equalToSuperview().offset(-SpacingMacro.spacing_s)
                make.height.equalTo(BigItemSize.height)
                make.bottom.equalToSuperview().offset(-SpacingMacro.spacing_s)
            }
        } else if photoReviewInfos.count == 2 {
            collectionView.snp.remakeConstraints { make in
                make.top.equalTo(textView.snp.bottom).offset(SpacingMacro.spacing_s)
                make.left.equalToSuperview().offset(16)
                make.right.equalToSuperview().offset(-16)
                make.height.equalTo(MiddleItemSize.height)
                make.bottom.equalToSuperview().offset(-SpacingMacro.spacing_s)
            }
        } else {
            let num = photoReviewInfos.count > 9 ? 8 : photoReviewInfos.count - 1
            let sections = CGFloat(num / 3) + 1.0
            let heit = MinItemSize.height * sections + 8 * sections
            collectionView.snp.remakeConstraints { make in
                make.top.equalTo(textView.snp.bottom).offset(SpacingMacro.spacing_s)
                make.left.equalToSuperview().offset(SpacingMacro.spacing_s)
                make.right.equalToSuperview().offset(-SpacingMacro.spacing_s)
                make.height.equalTo(heit)
                make.bottom.equalToSuperview().offset(-SpacingMacro.spacing_s)
            }
        }
    }
    
    func configReviewInfo(_ model: TextReviewInfoModel) {
        reviewInfoModel = model
        textView.configuModel(model: model.text, isUnfold: model.inner_unForld)
        if model.text.isEmpty {
            textView.snp.remakeConstraints { make in
                make.top.equalTo(titleLabel.snp.bottom)
                make.left.equalToSuperview()
                make.right.equalToSuperview()
                make.height.equalTo(0)
            }
        } else {
            textView.snp.remakeConstraints { make in
                make.top.equalTo(titleLabel.snp.bottom).offset(SpacingMacro.spacing_s)
                make.left.equalToSuperview()
                make.right.equalToSuperview()
                make.height.greaterThanOrEqualTo(0)
            }
        }
    }
    
}

extension CulActivityReviewPicsCell: UICollectionViewDelegateFlowLayout, UICollectionViewDataSource {
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return photoReviewInfos.count > 9 ? 9 : photoReviewInfos.count
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, minimumInteritemSpacingForSectionAt section: Int) -> CGFloat {
        return photoReviewInfos.count == 2 ? 6 : 8
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        if photoReviewInfos.count > 2 {
            return MinItemSize
        } else {
            if photoReviewInfos.count == 2 {
                return MiddleItemSize
            } else {
                return BigItemSize
            }
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: CulActivityReviewPicsItemCell.self, for: indexPath)
        cell.coverMoreLalbe.isHidden = !(indexPath.row == 8 && photoReviewInfos.count > 9)
        cell.coverMoreLalbe.text = "+\(photoReviewInfos.count - 9)"
        cell.setupModel(model: photoReviewInfos[indexPath.row])
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        /// 点击查看大图
        let photoVC = CulReviewPhotoBrowserVC(index: indexPath.row, picURLs: photoReviewInfos)
        photoVC.delegate = self
        photoVC.modalPresentationStyle = .custom
        photoVC.transitioningDelegate = photoBrowserAnimator
        si.getCurrentVC()?.present(photoVC, animated: true, completion: nil)
    }
}

// MARK: - PhotoBrowserVCDelegate

extension CulActivityReviewPicsCell: PhotoBrowserVCDelegate {
    func indexFordismiss(index: Int, videoContentView: VideoContentView) {
    }
}

/// 图片item
class CulActivityReviewPicsItemCell: UICollectionViewCell {
    lazy var itemImgView = UIImageView().then { imgView in
        imgView.contentMode = .scaleAspectFill
        imgView.image = UIImage(named: "store_goods_pld")
    }
    
    lazy var coverMoreLalbe = UILabel().then { label in
        label.text = "+12"
        label.textColor = .white
        label.font = .xMedium(40)
        label.textAlignment = .center
        label.isHidden = true
        label.backgroundColor = .xBlack(0.6)
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.si.viewRadius(4.0)
        viewLayout()
    }
    
    func viewLayout() {
        contentView.addSubview(itemImgView)
        itemImgView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 0))
        }
        
        contentView.addSubview(coverMoreLalbe)
        coverMoreLalbe.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 0))
        }
    }
    
    func setupModel(model: PhotoReviewInfosModel) {
        itemImgView.si.loadImagePath(path: model.imgUrl)
    }
}
