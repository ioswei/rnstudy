//
//  ListVideoPlayView.swift
//  SISYPHE
//
//  Created by Link on 2023/4/20.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import UIKit


class ListVideoPlayView: UIView {
    var clickToDetail: Function?
    var playVideoCellClick: Function?
    var jumpToDetailBlock: (() -> Void)? {
        didSet{
            self.videoContentView.jumpToDetailBlock = self.jumpToDetailBlock
        }
    }
    func adaptData(_  dataArray: [String], _ videoUrl: String) {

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
        videoContentView.imageView.removeFromSuperview()
        for (index, value) in self.dataArray.enumerated() {

            let img = UIImageView(frame: CGRect(x: CGFloat(index) * self.width, y: 0, width: self.width, height: self.height))
            img.contentMode = .scaleAspectFill
            img.clipsToBounds = true

            img.isUserInteractionEnabled = true

            img.si.loadImagePath(path: value, placeholder: R.image.pld_life_banner())

            let tapGes = UITapGestureRecognizer(target: self, action: #selector(imageViewClick(tapGes:)))
            img.addGestureRecognizer(tapGes)
            img.tag = index

            if index == 0 {
                scrolView.insertSubview(videoContentView, at: 0)
                videoContentView.imageView = img
                videoContentView.insertSubview(img, belowSubview: videoContentView.playBtn)
                videoContentView.snp.remakeConstraints { (make) in
                    make.edges.equalToSuperview()
                    make.width.height.equalToSuperview()
                }

                videoContentView.imageView.snp.remakeConstraints { (make) in
                    make.width.height.equalTo(QWidthScreen-16)
                    make.centerX.centerY.equalToSuperview()
                }

            } else {
                scrolView.insertSubview(img, at: 0)
                img.snp.remakeConstraints { (make) in
                    make.centerY.equalToSuperview()
                    make.width.height.equalToSuperview()
                    make.left.equalTo(CGFloat(index) * (QWidthScreen-16))
                }
            }

        }
        self.videoUrl = videoUrl
        self.indexLbl.text = "1/\(self.dataArray.count) "
        self.indexLbl.isHidden = self.videoUrl.count > 0
    }

    weak var parentVC: BMPlayerDelegate? {
        didSet {
            videoContentView.playerView.delegate = parentVC
        }
    }

    lazy var photoBrowserAnimator: PhotoBrowserAnimator = PhotoBrowserAnimator()
    var dataArray = [String]()

    lazy var videoContentView: ListVideoPlayContentView = {
        let view = ListVideoPlayContentView()
        view.playBtnClickBlock = {[weak self] (isHidden)in
            if let temp = (isHidden as? Bool) {
                self?.indexLbl.isHidden = temp
                if temp == true {
                    self?.playVideoCellClick?()
                }
            }
        }
        view.backgroundColor = UIColor.clear
        return view
    }()

    lazy var scrolView: UIScrollView = {//轮播滚动图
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

    lazy var indexLbl: UILabel = {//指示器
        let indexLbl = UILabel()
        indexLbl.textColor = UIColor.white
        indexLbl.backgroundColor = UIColor.adapterColor("#000000", 0.3)
        indexLbl.font = .xRegular(12)
        indexLbl.textAlignment = .center
        return indexLbl

    }()

    var videoUrl: String = "" {
        didSet {
            videoContentView.videoUrl = videoUrl
//            videoContentView.videoUrl = "http://vfx.mtime.cn/Video/2019/02/04/mp4/190204084208765161.mp4"
        }
    }

    // MARK: - 生命周期方法
    override init(frame: CGRect) {
        super.init(frame: frame)

        addSubview(scrolView)
        scrolView.snp.makeConstraints { (make) in
            make.edges.equalToSuperview()
            make.width.height.equalToSuperview()
        }
        addSubview(indexLbl)
        indexLbl.snp.makeConstraints { (make) in
            make.right.equalToSuperview()
            make.bottom.equalTo(-15)
            make.width.equalTo(51)
            make.height.equalTo(22)
        }
        
        layoutIfNeeded()
        indexLbl.si.roundCorners([.topLeft,.bottomLeft], radius: 11)
    }
    

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func layoutSubviews() {
        superview?.layoutSubviews()
        scrolView.contentSize = CGSize(width: CGFloat(dataArray.count) * width, height: height)

    }

    @objc func imageViewClick(tapGes: UITapGestureRecognizer) {
        self.clickToDetail?()
    }

}

extension ListVideoPlayView: UIScrollViewDelegate {

    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        let index = Int(scrollView.contentOffset.x / self.width)

        if videoContentView.playBtn.isSelected {//当有视频时候
            if self.scrolView.contentOffset.x >= self.width {
                videoContentView.playerView.pause()
                self.indexLbl.isHidden = false
            } else {
                self.indexLbl.isHidden = true
            }

        } else {//纯图片
            self.indexLbl.isHidden = false
        }

        self.indexLbl.text = "\(index+1)/\(dataArray.count) "

        //监听scrollView停止滚动
        NSObject.cancelPreviousPerformRequests(withTarget: self)
        perform(#selector(scrollViewDidEndScrollingAnimation(_:)), with: scrollView, afterDelay: 0.1)
    }

    func scrollViewDidEndScrollingAnimation(_ scrollView: UIScrollView) {

        NSObject.cancelPreviousPerformRequests(withTarget: self)

        let index = Int(scrollView.contentOffset.x / self.width)
        let exposureParams = ["index": index] as [String: Any]
        //曝光统计
        Tracker.track(event: SysAnalyticsExposureName.explodCulturalBookDetailBannerList.rawValue, properties: exposureParams)

    }

}
