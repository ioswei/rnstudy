//
//  CulReviewPhotoBrowserVC.swift
//  SISYPHE
//
//  Created by sy.best on 2024/1/10.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen

import UIKit
import Kingfisher


class CulReviewPhotoBrowserVC: PhotoBrowserController {
    
    /// 分享
    lazy var shareButton = NoHighlightButton().then { button in
        button.setImage(R.image.icon_navbar_share()?.si.imageWithTintColor(color: .white), for: .normal)
    }
    
    /// 下载
    lazy var downButton = NoHighlightButton().then { button in
        button.setImage(R.image.draw_topic_icon_download()?.si.imageWithTintColor(color: .white), for: .normal)
    }
    
    lazy var bottomDescView = UIView().then { view in
        view.backgroundColor = .xBlack(0.4)
    }
    
    lazy var bottomLabel = UILabel().then { label in
        label.textColor = .xWhite(0.8)
        label.font = .xRegular(14)
        label.numberOfLines = 0
    }
    
    var picItems = [PhotoReviewInfosModel]()
    
    // MARK: - 自定义构造函数
    init(index: Int, picURLs: [PhotoReviewInfosModel]) {
        picItems = picURLs
        let pics = picURLs.map { item in
            return item.imgUrl
        }
        super.init(index: index, picURLs: pics, type: .multi)
        collectionView.register(cellWithClass: CulPhotoBrowserViewCell.self)
        viewLayout()
        setupBottomDesc(item: picItems[index])
    }
    
    func viewLayout() {
        view.addSubviews([downButton, bottomDescView])
        downButton.snp.makeConstraints { make in
            make.right.equalToSuperview().inset(16)
            make.top.equalToSuperview().offset(QHeightStatus + 10)
            make.size.equalTo(CGSize(width: 24, height: 24))
        }
        
//        downButton.snp.makeConstraints { make in
//            make.centerY.equalTo(shareButton)
//            make.right.equalTo(shareButton.snp.left).offset(-16)
//            make.size.equalTo(CGSize(width: 24, height: 24))
//        }
        
        bottomDescView.snp.makeConstraints { make in
            make.left.bottom.right.equalToSuperview()
        }
        
        bottomDescView.addSubview(bottomLabel)
        bottomLabel.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 16, left: 16, bottom: 24 + QHeightBottom, right: 16))
        }
        
    }
    
    required init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        bind()
    }
    
    func bind() {
        downButton.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] (_) in
            guard let `self` = self else { return }
            ///点击下载
            let cell = collectionView.cellForItem(at: IndexPath(row: self.index, section: 0)) as? CulPhotoBrowserViewCell
            cell?.downLoadPicImage()
        }).disposed(by: rx.disposeBag)
    }
    
    fileprivate func setupBottomDesc(item: PhotoReviewInfosModel) {
        bottomLabel.text = "\(item.description)"
        bottomDescView.isHidden = item.description.isEmpty
    }
    
    override func imageViewClick() {
        if bottomDescView.alpha == 0 {
            UIView.animate(withDuration: 0.3) {
                self.bottomDescView.alpha = 1
                self.shareButton.alpha = 1
                self.downButton.alpha = 1
                self.indexLbl.alpha = 1
            }
        } else {
            UIView.animate(withDuration: 0.3) {
                self.bottomDescView.alpha = 0
                self.shareButton.alpha = 0
                self.downButton.alpha = 0
                self.indexLbl.alpha = 0
            }
        }
    }
    
}

extension CulReviewPhotoBrowserVC {
    
    override func scrollViewDidScroll(_ scrollView: UIScrollView) {
        super.scrollViewDidScroll(scrollView)
        setupBottomDesc(item: picItems[index])
    }
    
    override func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: CulPhotoBrowserViewCell.self, for: indexPath)
        cell.delegate = self
        cell.picURL = picItems[indexPath.item].imgUrl
        return cell
    }
    
}

class CulPhotoBrowserViewCell: PhotoBrowserViewCell {
    
    lazy var progressLabel = UILabel().then { label in
        label.textColor = .white
        label.font = .xRegular(14)
        label.textAlignment = .center
        label.backgroundColor = .xBlack(0.8)
        label.isHidden = true
        label.si.viewRadius(16)
    }
    
    ///是否正在下载
    private var isDownloading: Bool = false
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }
    
    required init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    private func viewLayout() {
//        contentView.addSubviews([progressLabel])
//        progressLabel.snp.makeConstraints { make in
//            make.centerX.equalToSuperview()
//            make.bottom.equalTo(bottomDescView.snp.top).offset(13)
//            make.height.equalTo(32)
//            make.width.equalTo(106)
//        }
        
    }
    
    override func setupContent(picURL: String) {
        super.setupContent(picURL: picURL)
        let radio = (imageView.image?.size.height ?? QHeightScreen) / (imageView.image?.size.width ?? QWidthScreen)
        imageView.height = QWidthScreen * radio
        imageView.center = scrollView.center
    }
    
    public func downLoadPicImage() {
        QTools.shared.saveImage(image: imageView.image ?? UIImage())
    }
    
}
