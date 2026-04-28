//
//  ArticleVideoView.swift
//  SISYPHE
//
//  Created by AWL on 2021/4/15.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import Kingfisher
import typealias SiSYPHEBase.Function
import typealias SiSYPHEBase.FunctionParam
import let SiSYPHEBase.QWidthScreen
import UIKit

class ArticleVideoView: UIView {
    var imageBlock: FunctionParam?
    var style: ArticleStyle = .book
    func adaptData(_ dataArray: [String], _ videoUrl: String, type: ArticleStyle) {
        if dataArray.first?.count == 0 && videoUrl.count == 0 {
            return
        } else {
            self.dataArray = dataArray
        }

        scrolView.removeSubviews()
        style = type
        for (index, value) in self.dataArray.enumerated() {
            let img = UIImageView(frame: CGRect(x: CGFloat(index) * QWidthScreen, y: 0, width: QWidthScreen, height: QWidthScreen))
            img.contentMode = .scaleAspectFill
            img.clipsToBounds = true

            img.isUserInteractionEnabled = true

            var image: UIImage?
            if videoUrl.count == 0 {
                image = R.image.bookList_list_big()
            } else {
                image = R.image.pld_video_empty()
            }
            let imageUrl = value.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed)
            if let url = URL(string: imageUrl) {
                img.kf.setImage(with: url, placeholder: image) { result in
                    switch result {
                    case let .success(imageResult):
                        img.si.sLoadCalculateImage(image: imageResult.image, urlString: imageUrl ?? "")
                    default:
                        break
                    }
                }
            }

            let tapGes = UITapGestureRecognizer(target: self, action: #selector(imageViewClick(tapGes:)))
            img.addGestureRecognizer(tapGes)
            img.tag = index
            firstIMG = img

            if index == 0 {
                scrolView.insertSubview(videoContentView, at: 0)
                scrolView.insertSubview(img, at: 0)

                videoContentView.snp.remakeConstraints { make in
                    make.edges.equalToSuperview()
                    make.width.height.equalToSuperview()
                }
            }
        }
        self.videoUrl = videoUrl
    }

    weak var parentVC: ArticleDetailVC? {
        didSet {
            videoContentView.playerView.delegate = parentVC
        }
    }

    lazy var photoBrowserAnimator: PhotoBrowserAnimator = PhotoBrowserAnimator()
    var dataArray = [String]()
    var firstIMG: UIImageView?

    lazy var videoContentView: VideoContentView = {
        let view = VideoContentView()
        view.backgroundColor = .clear
        view.playerCustomView.voiceButton.isHidden = false
        return view
    }()

    lazy var scrolView: UIScrollView = { // 轮播滚动图
        let scrolleView = UIScrollView()
        scrolleView.isPagingEnabled = true
        scrolleView.showsVerticalScrollIndicator = false
        scrolleView.showsHorizontalScrollIndicator = false
        scrolleView.isUserInteractionEnabled = true
        if #available(iOS 11.0, *) {
            scrolleView.contentInsetAdjustmentBehavior = .never
        }
        return scrolleView
    }()

    var videoUrl: String = "" {
        didSet {
            videoContentView.videoUrl = videoUrl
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
        clipsToBounds = true
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func layoutSubviews() {
        superview?.layoutSubviews()
        scrolView.contentSize = CGSize(width: CGFloat(dataArray.count) * width, height: height)
        // 删除话题类型
        if style == .activity {
            firstIMG?.height = height
        }
    }
}

/// 私有方法
extension ArticleVideoView: PhotoBrowserVCDelegate {
    @objc func imageViewClick(tapGes: UITapGestureRecognizer) {
        let view = tapGes.view
        presentPhotoVC(index: view?.tag ?? 0)
    }

    func presentPhotoVC(index: Int) {
        if !videoContentView.playerCustomView.errorLbl.isHidden { return }
        firstIMG?.isHidden = true
        let photoVC = PhotoBrowserController(index: index, picURLs: dataArray, type: .article)
        photoVC.delegate = self

        if videoUrl.count > 0 && index == 0 { // 有视频
            videoContentView.imageView.snp.remakeConstraints { make in
                make.width.height.equalTo(QWidthScreen)
                make.centerX.centerY.equalToSuperview()
            }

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

        photoVC.modalPresentationStyle = .custom
        photoVC.transitioningDelegate = photoBrowserAnimator
        si.getCurrentVC()?.present(photoVC, animated: true, completion: nil)
    }

    func indexFordismiss(index: Int, videoContentView: VideoContentView) {
        firstIMG?.isHidden = false
        self.videoContentView = videoContentView
        videoContentView.playerView.delegate = parentVC

        scrolView.addSubview(videoContentView)
        videoContentView.snp.remakeConstraints { make in
            make.edges.equalToSuperview()
            make.height.width.equalToSuperview()
        }
        scrolView.setNeedsLayout()
        scrolView.layoutIfNeeded()
        scrolView.setContentOffset(CGPoint(x: CGFloat(index) * QWidthScreen, y: 0), animated: false)

        DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) {
            self.parentVC?.setNeedsStatusBarAppearanceUpdate()
        }
    }
}
