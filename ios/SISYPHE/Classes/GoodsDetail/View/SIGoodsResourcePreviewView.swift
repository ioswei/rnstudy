//
//  SIGoodsDetailResourcePreviewView.swift
//  SISYPHE
//
//  Created by blank on 2024/10/25.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//
import let SiSYPHEBase.QWidthScreen
import class SiSYPHEBase.SZHNavigationVC
import SiSYPHEUIKit
import class SiSYPHEUIKit.FSPageControl
import class SiSYPHEUIKit.FSPagerView
import class SiSYPHEUIKit.FSPagerViewCell
import protocol SiSYPHEUIKit.FSPagerViewDataSource
import protocol SiSYPHEUIKit.FSPagerViewDelegate
import UIKit

class SIGoodsResourcePreviewView: UIView {
    var dataSource: (Int?, (String?, [String])) = (nil, (nil, [])) {
        didSet {
            vidieoImage = dataSource.1.0
            vidieoIndex = dataSource.0
            imageArray = dataSource.1.1
        }
    }
    
    weak var playerDelegate: BMPlayerDelegate?
    
    private var vidieoIndex: Int?
    
    private var vidieoImage: String?
    
    private var vidieoCell: SIGoodsResourceVideoCell?
    
    private var imageArray: [String] = [] {
        didSet {
            countBgView.isHidden = imageArray.count > 1 ? false : true
            countLabel.text = "1/\(imageArray.count)"
            pagerView.isScrollEnabled = imageArray.count > 1 ? true : false
            pagerView.reloadData()
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .white
        addSubviews([pagerView, countBgView])
        pagerView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets.zero)
        }
        countBgView.si.cornerRadius = ceil(22.sfit) / 2
        countBgView.snp.makeConstraints { make in
            make.bottom.equalTo(-24.sfit)
            make.right.equalTo(-SpacingMacro.spacing_xs)
            make.height.equalTo(ceil(22.sfit))
        }
        countBgView.addSubview(countLabel)
        countLabel.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: SpacingMacro.spacing_xs, bottom: 0, right: SpacingMacro.spacing_xs))
        }
        countBgView.isHidden = true
        if let gesture =  Self.getCurrentVC()?.navigationController?.interactivePopGestureRecognizer {
            gesture.require(toFail: pagerView.panGestureRecognizer)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    /// 更新数量显示约束
    func updateCountLayout(_ hasexclusive: Bool) {
        if hasexclusive {
            countBgView.snp.updateConstraints { make in
                make.bottom.equalTo(-24.sfit)
            }
        } else {
            countBgView.snp.updateConstraints { make in
                make.bottom.equalTo(-SpacingMacro.spacing_s)
            }
        }
    }
    
    /// 暂停视频
    func videoPause() {
        videoContentView.stopPlayVideo()
    }
    
    private func presentPhotoVC(index: Int) {
        let photoVC = PhotoBrowserController(index: index, picURLs: self.imageArray, type: .multi)
        photoVC.delegate = self
        if vidieoIndex != nil {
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
        videoContentView.canSmallDrag = true
        videoContentView.showBottomWrapperView = true
        photoVC.videoContentView = videoContentView
        photoVC.videoContentView.imageView.contentMode = .scaleAspectFit
        photoVC.videoContentView.playerView.panGesture.isEnabled = true
        photoVC.modalPresentationStyle = .custom
        photoVC.transitioningDelegate = photoBrowserAnimator
        si.getCurrentVC()?.present(photoVC, animated: true, completion: nil)
    }
    
    private lazy var pagerView = FSPagerView().then { pagerView in
        pagerView.removesInfiniteLoopForSingleItem = true
        pagerView.automaticSlidingInterval = 0.0
        pagerView.isInfinite = true
        pagerView.itemSize = CGSizeMake(QWidthScreen, QWidthScreen)
        pagerView.register(SIGoodsResourcePreviewCell.self, forCellWithReuseIdentifier: SIGoodsResourcePreviewCell.description())
        pagerView.register(SIGoodsResourceVideoCell.self, forCellWithReuseIdentifier: "SIGoodsResourceVideoCell")
        pagerView.dataSource = self
        pagerView.delegate = self
    }
    
    private lazy var countBgView: UIView = {
        let view = UIView()
        view.backgroundColor = UIColor(red: 0, green: 0, blue: 0, alpha: 0.3)
        return view
    }()
    
    private lazy var countLabel: UILabel = {
        let label = UILabel()
        label.textColor = .color_text_icon_white_1
        label.font = .font_label_03_400()
        return label
    }()
    
    private lazy var photoBrowserAnimator: PhotoBrowserAnimator = PhotoBrowserAnimator()
    
    private lazy var videoContentView: VideoContentView = {
        let view = VideoContentView()
        view.canFullScreen = false
        view.canSmallDrag = false
        view.backgroundColor = UIColor.clear
        view.showBottomWrapperView = false
        return view
    }()
}

extension SIGoodsResourcePreviewView: FSPagerViewDataSource, FSPagerViewDelegate {
    func numberOfItems(in pagerView: SiSYPHEUIKit.FSPagerView) -> Int {
        return imageArray.count
    }
    
    func pagerView(_ pagerView: FSPagerView, cellForItemAt index: Int) -> FSPagerViewCell {
        if index == vidieoIndex {
            let cell = pagerView.dequeueReusableCell(withReuseIdentifier: "SIGoodsResourceVideoCell", at: index) as! SIGoodsResourceVideoCell
            vidieoCell = cell
            if !cell.contentView.subviews.contains(where: {$0 == videoContentView}) {
                cell.contentView.addSubview(videoContentView)
                videoContentView.snp.makeConstraints { make in
                    make.edges.equalToSuperview()
                }
            }
            if videoContentView.videoUrl != imageArray[index] {
                videoContentView.videoUrl = imageArray[index]
            }
            videoContentView.imageView.contentMode = .scaleAspectFill
            videoContentView.imageView.si.loadImagePath(path: vidieoImage, type: .ad_1_1)
            if index == pagerView.currentIndex && UserConfigurationData.instance.isAutoPlayVideo && !videoContentView.playerView.isPlaying {
                videoContentView.playBtnClick()
            }
            videoContentView.playerView.panGesture.isEnabled = false
            cell.hiddenSelectedForegroundView()
            return cell
        } else {
            let cell: SIGoodsResourcePreviewCell = pagerView.dequeueReusableCell(withReuseIdentifier: SIGoodsResourcePreviewCell.description(), at: index) as! SIGoodsResourcePreviewCell
            cell.imageView?.si.loadImagePath(path: imageArray[index], type: .ad_1_1, true, isAddPercentEncoding: true, .scaleAspectFit)
            cell.imageView?.backgroundColor = .black
            cell.hiddenSelectedForegroundView()
            return cell
        }
    }
    
    func pagerViewDidScroll(_ pagerView: FSPagerView) {
        countLabel.text = "\(pagerView.currentIndex + 1)/\(imageArray.count)"
        if pagerView.currentIndex != vidieoIndex {
            DispatchQueue.main.async {
                self.videoPause()
            }
        } else {
            if UserConfigurationData.instance.isAutoPlayVideo && !videoContentView.playerView.isPlaying {
                DispatchQueue.main.async {
                    self.videoContentView.playBtnClick()
                    self.videoContentView.playerView.panGesture.isEnabled = false
                }
            }
        }
    }
    
    func pagerView(_ pagerView: FSPagerView, didSelectItemAt index: Int) {
        do {
            pagerView.deselectItem(at: index, animated: false)
        }
        presentPhotoVC(index: pagerView.currentIndex)
    }
}

extension SIGoodsResourcePreviewView: PhotoBrowserVCDelegate {
    func indexFordismiss(index: Int, videoContentView: VideoContentView) {
        self.videoContentView = videoContentView
        self.videoContentView.imageView.contentMode = .scaleAspectFill
        self.videoContentView.canSmallDrag = false
        self.videoContentView.showBottomWrapperView = false
        self.videoContentView.playerView.delegate = playerDelegate
        if let vidieoCell = vidieoCell {
            if !vidieoCell.contentView.subviews.contains(where: {$0 == videoContentView}) {
                vidieoCell.contentView.addSubview(videoContentView)
                videoContentView.snp.makeConstraints { make in
                    make.edges.equalToSuperview()
                }
            }
        }
        pagerView.selectItem(at: index, animated: false)
    }
}

class SIGoodsResourcePreviewCell: FSPagerViewCell {
    override init(frame: CGRect) {
        super.init(frame: frame)
        imageView?.contentMode = .scaleAspectFill
    }
    
    @available(*, unavailable)
    required init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func hiddenSelectedForegroundView() {
        if let imageView = imageView {
            for subview in imageView.subviews {
                subview.isHidden = true
            }
        }
    }
}

class SIGoodsResourceVideoCell: FSPagerViewCell {
    override init(frame: CGRect) {
        super.init(frame: frame)
        imageView?.contentMode = .scaleAspectFill
    }
    
    @available(*, unavailable)
    required init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func hiddenSelectedForegroundView() {
        if let imageView = imageView {
            for subview in imageView.subviews {
                subview.isHidden = true
            }
        }
    }
}
