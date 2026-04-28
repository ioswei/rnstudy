//
//  CulReivewPhotosVC.swift
//  SISYPHE
//
//  Created by sy.best on 2024/1/10.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QHeightBottom
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import UIKit


class CulReivewPhotosVC: SBaseViewController {

    let MinItemSize = CGSize(width: (QWidthScreen-48.0)/3.0, height: (QWidthScreen-48.0)/3.0)
    
    /// 照片回顾信息列表
    var photoReviewInfos = [PhotoReviewInfosModel]() {
        didSet{
            collectionView.si.reloadData()
            customTitle = "照片回顾 \(photoReviewInfos.count)张"
        }
    }
    
    lazy var collectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.minimumLineSpacing = 8
        layout.minimumInteritemSpacing = 8
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.delegate = self
        collectionView.dataSource = self
        collectionView.showsVerticalScrollIndicator = false
        collectionView.backgroundColor = .white
        collectionView.register(cellWithClass: CulActivityReviewPicsItemCell.self)
        return collectionView
    }()
    
    lazy var photoBrowserAnimator: PhotoBrowserAnimator = PhotoBrowserAnimator()
    
    override func viewDidLoad() {
        super.viewDidLoad()
//        customNavBarView.barRightStyle = .iconShare
        view.backgroundColor = .white
        viewLayout()
    }
    
    func viewLayout() {
        view.addSubview(collectionView)
        collectionView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 8 + NavBarHeight, left: 16, bottom: QHeightBottom, right: 16))
        }
    }
    
}

extension CulReivewPhotosVC: UICollectionViewDelegateFlowLayout, UICollectionViewDataSource {
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return photoReviewInfos.count
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        return MinItemSize
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: CulActivityReviewPicsItemCell.self, for: indexPath)
        cell.setupModel(model: photoReviewInfos[indexPath.row])
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        ///点击查看大图
        let photoVC = CulReviewPhotoBrowserVC(index: indexPath.row, picURLs: photoReviewInfos)
        photoVC.modalPresentationStyle = .custom
        photoVC.transitioningDelegate = photoBrowserAnimator
        si.getCurrentVC()?.present(photoVC, animated: true, completion: nil)
    }
}
