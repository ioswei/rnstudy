//
//  VideoPlayView.swift
//  SISYPHE
//
//  Created by AWL on 2020/7/1.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import Kingfisher
import enum SiSYPHEBase.PFFont
import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin
import UIKit

/// 轮播展示view
class VideoPlayView: UIView {
    private var oldDataArray: [String] = [String]()
    private var oldVideoUrl: String?

    weak var parentVC: BMPlayerDelegate? {
        didSet {
            videoContentView.playerView.delegate = parentVC
        }
    }

    private var photoBrowserAnimator: PhotoBrowserAnimator = PhotoBrowserAnimator()
    
    private var dataArray = [String]()

    private var videoUrl: String? {
        didSet {
            if oldValue == videoUrl {
                return
            }
            videoContentView.videoUrl = videoUrl ?? ""
        }
    }

    // MARK: - 生命周期方法

    override init(frame: CGRect) {
        super.init(frame: frame)

        addSubview(scrolView)
        scrolView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
            make.width.height.equalToSuperview()
        }
        addSubview(indexLbl)
        indexLbl.snp.makeConstraints { make in
            make.right.equalTo(-kMargin)
            make.bottom.equalTo(-kMargin)
            make.width.equalTo(50)
            make.height.equalTo(24)
        }
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func layoutSubviews() {
        superview?.layoutSubviews()
        scrolView.contentSize = CGSize(width: CGFloat(dataArray.count) * width, height: height)
    }

    func adaptData(_ dataArray: [String], _ videoUrl: String?) {
        // 解决文创首次进入商品详情，快速点击多次导致显示异常，黑屏（导致原因：商品详情回调多次，adaptData也调用多次，错误removeFromSuperview）
        if videoUrl == oldVideoUrl && dataArray == oldDataArray {
            return
        }
        oldDataArray = dataArray
        oldVideoUrl = videoUrl
        self.videoUrl = videoUrl
        if dataArray.count == 0 {
            self.dataArray.removeAll()
            self.dataArray.append("")
            self.indexLbl.isHidden = true
        } else {
            self.dataArray = dataArray
            self.indexLbl.isHidden = false
        }

        scrolView.contentSize = CGSize(width: CGFloat(dataArray.count) * width, height: height)
        scrolView.removeSubviews()

        for (index, value) in self.dataArray.enumerated() {
            let img = UIImageView(frame: CGRect(x: CGFloat(index) * self.width, y: 0, width: self.width, height: self.height))
            img.contentMode = .scaleAspectFill
            img.clipsToBounds = true
            img.isUserInteractionEnabled = true
            img.si.loadImagePath(path: value, placeholder: R.image.pld_life_banner(), transtion: .fade(0.25), true, isAddPercentEncoding: true) { image in
                if image == nil {
                    img.contentMode = .scaleAspectFill
                } else {
                    img.contentMode = .scaleAspectFit
                }
            }
            img.backgroundColor = .black
            let tapGes = UITapGestureRecognizer(target: self, action: #selector(imageViewClick(tapGes:)))
            img.addGestureRecognizer(tapGes)
            img.tag = index

            if index == 0 && videoUrl != nil {
                scrolView.insertSubview(videoContentView, at: 0)
                videoContentView.imageView.contentMode = .scaleAspectFill
                videoContentView.imageView.si.loadImagePath(path: value, placeholder: R.image.pld_life_banner())
                videoContentView.snp.remakeConstraints { make in
                    make.edges.equalToSuperview()
                    make.width.height.equalToSuperview()
                }

            } else {
                scrolView.insertSubview(img, at: 0)
                img.snp.remakeConstraints { make in
                    make.centerY.equalToSuperview()
                    make.width.height.equalToSuperview()
                    make.left.equalTo(CGFloat(index) * self.width)
                }
            }
        }
        self.indexLbl.text = "1/\(self.dataArray.count)"
        self.indexLbl.isHidden = self.dataArray.count == 0
    }

    // MARK: - lazy UI

    lazy var videoContentView: VideoContentView = {
        let view = VideoContentView()
        view.playBtnClickBlock = { [weak self] isHidden in
            if let temp = (isHidden as? Bool) {
                self?.indexLbl.isHidden = temp
            }
        }
        view.backgroundColor = UIColor.clear
        return view
    }()

    lazy var scrolView: UIScrollView = { // 轮播滚动图
        let scrolleView = UIScrollView()
        scrolleView.isPagingEnabled = true
        scrolleView.delegate = self
        scrolleView.showsVerticalScrollIndicator = false
        scrolleView.showsHorizontalScrollIndicator = false
        scrolleView.isUserInteractionEnabled = true
        if #available(iOS 11.0, *) {
            scrolleView.contentInsetAdjustmentBehavior = .never
        }
        return scrolleView

    }()

    lazy var indexLbl: UILabel = { // 指示器
        let indexLbl = UILabel()
        indexLbl.textColor = UIColor.white
        indexLbl.backgroundColor = UIColor.adapterColor("#000000", 0.3)
        indexLbl.font = PFFont.pingFangSCMedium.of(size: 11)
        indexLbl.textAlignment = .center
        indexLbl.layer.cornerRadius = 12
        indexLbl.layer.masksToBounds = true
        return indexLbl

    }()
}

/// 私有方法
extension VideoPlayView: PhotoBrowserVCDelegate {
    @objc func imageViewClick(tapGes: UITapGestureRecognizer) {
        let view = tapGes.view
        presentPhotoVC(index: view?.tag ?? 0)
    }

    func presentPhotoVC(index: Int) {
        let photoVC = PhotoBrowserController(index: index, picURLs: self.dataArray, type: .multi)
        photoVC.delegate = self

        if let videoUrl = videoUrl, videoUrl.count > 0 && index == 0 { // 有视频
            if !videoContentView.playerCustomView.customPlayBtn.isHidden { // 有自定义的播放按钮
                videoContentView.playerCustomView.customPlayBtnClick()
            } else {
                if !videoContentView.playBtn.isSelected {
                    videoContentView.playBtnClick()
                }
            }
        } else {
            let clickParams = ["index": index, "bannerType": "图片"] as [String: Any]
            Tracker.track(event: SysAnalyticsLifeDetailEventName.clickLifeDetailBanner.rawValue, properties: clickParams)
        }
        photoVC.videoContentView = videoContentView
        photoVC.videoContentView.imageView.contentMode = .scaleAspectFit
        photoVC.modalPresentationStyle = .custom
        photoVC.transitioningDelegate = photoBrowserAnimator
        si.getCurrentVC()?.present(photoVC, animated: true, completion: nil)
    }

    func indexFordismiss(index: Int, videoContentView: VideoContentView) {
        if videoUrl != nil {
            self.videoContentView = videoContentView
            self.videoContentView.imageView.contentMode = .scaleAspectFill

            videoContentView.playBtnClickBlock = { [weak self] isHidden in
                if let temp = (isHidden as? Bool) {
                    self?.indexLbl.isHidden = temp
                }
            }

            videoContentView.playerView.delegate = parentVC

            scrolView.addSubview(videoContentView)
            videoContentView.snp.remakeConstraints { make in
                make.edges.equalToSuperview()
                make.height.width.equalToSuperview()
            }
            scrolView.setNeedsLayout()
            scrolView.layoutIfNeeded()
        }

        scrolView.setContentOffset(CGPoint(x: CGFloat(index) * QWidthScreen, y: 0), animated: false)
    }
}

extension VideoPlayView: UIScrollViewDelegate {
    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        let index = Int(scrollView.contentOffset.x / self.width)

        if videoContentView.playBtn.isSelected { // 当有视频时候
            if self.scrolView.contentOffset.x >= self.width {
                videoContentView.playerView.pause()
                self.indexLbl.isHidden = false
            } else {
                self.indexLbl.isHidden = true
            }

        } else { // 纯图片
            self.indexLbl.isHidden = false
        }

        self.indexLbl.text = "\(index + 1)/\(dataArray.count)"

        // 监听scrollView停止滚动
        NSObject.cancelPreviousPerformRequests(withTarget: self)
        perform(#selector(scrollViewDidEndScrollingAnimation(_:)), with: scrollView, afterDelay: 0.1)
    }

    func scrollViewDidEndScrollingAnimation(_ scrollView: UIScrollView) {
        NSObject.cancelPreviousPerformRequests(withTarget: self)

        let index = Int(scrollView.contentOffset.x / self.width)
        let exposureParams = ["index": index] as [String: Any]
        // 曝光统计
        Tracker.track(event: SysAnalyticsExposureName.explodCulturalBookDetailBannerList.rawValue, properties: exposureParams)
    }
}
