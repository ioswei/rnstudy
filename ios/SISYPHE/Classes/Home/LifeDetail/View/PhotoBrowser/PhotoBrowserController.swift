//
//  PhotoBrowserController.swift
//  SISYPHE
//
//  Created by AWL on 2020/10/14.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import protocol HandyJSON.HandyJSONEnum
import class SiSYPHEBase.DebugLogTool
import enum SiSYPHEBase.PFFont
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin
import UIKit

enum PhotoBrowserType: Int, HandyJSONEnum {
    /// 多个(多种图片,图片视频混排)
    case multi = 1
    /// 单个(单张图片)
    case single = 2
    /// 文章视频
    case article
    /// 商品详情
    case goods
}

protocol PhotoBrowserVCDelegate: NSObjectProtocol {
    func indexFordismiss(index: Int, videoContentView: VideoContentView)
}

class PhotoBrowserController: UIViewController, UICollectionViewDelegate {
    weak var delegate: PhotoBrowserVCDelegate?

    // MARK: - 定义属性

    var isFullscreen: Bool = false

    private var type: PhotoBrowserType
    /// 展示索引
    public var index: Int
    /// 视频显示索引，默认展示到第一个
    private var videoIndex = 0
    /// 数据源
    private var picURLs: [String]
    /// type为single才会使用，根据是否为图书，确定图片占位图
    var isBookImage = false
    var bookIndex: Int?

    var placeholderImage: UIImage?

    /// 设置视频view
    var videoContentView = VideoContentView() {
        didSet {
            indexLbl.isHidden = !videoContentView.playerView.isHidden
            videoContentView.playBtnClickBlock = { [weak self] isHidden in
                guard let self = self else { return }
                if let temp = (isHidden as? Bool) {
                    self.indexLbl.isHidden = temp
                    if self.type == .article {
                        self.indexLbl.isHidden = true
                    }
                }
            }
            videoContentView.playerView.delegate = self
        }
    }

    // MARK: - 懒加载属性

    fileprivate lazy var layout: UICollectionViewFlowLayout = {
        let layout = UICollectionViewFlowLayout()
        layout.minimumInteritemSpacing = 0
        layout.minimumLineSpacing = 0
        layout.scrollDirection = .horizontal
        layout.itemSize = CGSize(width: QWidthScreen, height: QHeightScreen)
        return layout
    }()

    public lazy var collectionView: UICollectionView = {
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = UIColor.black
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.isPagingEnabled = true
        collectionView.showsHorizontalScrollIndicator = false
        collectionView.showsVerticalScrollIndicator = false
        collectionView.register(cellWithClass: PhotoSingleBrowserCell.self)
        collectionView.register(cellWithClass: PhotoBrowserViewCell.self)
        collectionView.register(cellWithClass: VideoBrowserViewCell.self)
        return collectionView
    }()

    private lazy var closeBtn: NoHighlightButton = {
        let btn = NoHighlightButton()
        btn.setImage(EFIconFontSisypheTool.imageIconFont(EFIconFontSisyphe.iconArrowLeft, 24, UIColor.white), for: .normal)
        btn.contentMode = .scaleAspectFit
        return btn
    }()

    public lazy var indexLbl: UILabel = { // 指示器
        let indexLbl = UILabel()
        indexLbl.textColor = UIColor.white
        indexLbl.font = PFFont.pingFangSCMedium.of(size: 12)
        indexLbl.textAlignment = .center
        return indexLbl
    }()

    // MARK: - 自定义构造函数

    /// 自定义构造函数（可包含有视频，默认视频索引为第一个显示）
    /// - Parameters:
    ///   - index: 当前展示索引
    ///   - picURLs: 数据资源
    ///   - type: 类型
    init(index: Int, picURLs: [String], type: PhotoBrowserType) {
        self.type = type
        self.index = index
        self.picURLs = picURLs
        super.init(nibName: nil, bundle: nil)
        if type == .single || type == .article {
            indexLbl.isHidden = true
        } else {
            indexLbl.text = "1 / \(picURLs.count)"
        }
    }

    /// 自定义构造函数，（针对视频索引自定使用）
    /// - Parameters:
    ///   - index: 当前展示索引
    ///   - picURLs: 数据资源
    ///   - type: 类型
    ///   - videoIndex: 视频索引
    init(index: Int, picURLs: [String], type: PhotoBrowserType, videoIndex: Int, bookIndex: Int?) {
        self.type = type
        self.index = index
        self.videoIndex = videoIndex
        self.picURLs = picURLs
        self.bookIndex = bookIndex
        super.init(nibName: nil, bundle: nil)
        if type == .single || type == .article {
            indexLbl.isHidden = true
        } else {
            indexLbl.text = "1 / \(picURLs.count)"
        }
    }

    required init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    // MARK: - 系统回调函数

    override func loadView() {
        super.loadView()
    }

    override func viewDidLoad() {
        super.viewDidLoad()

        // 1.设置UI界面
        setupUI()

        // 1 解决视频播放重影问题 2 解决第一次滑动到视频页面下层问题
//        _ = collectionView(collectionView, cellForItemAt: IndexPath(row: 0, section: 0)) ???? 不知道干嘛的，iOS18崩溃
        collectionView.safeScrollToItem(at: IndexPath(row: index, section: 0), at: .left, animated: false)
    }

    private func setupUI() {
        view.backgroundColor = UIColor.black
        // 1.添加子控件
        view.addSubview(collectionView)
        view.addSubview(closeBtn)
        view.addSubview(indexLbl)

        // 2.设置frame
        collectionView.frame = view.bounds
        layout.itemSize = collectionView.frame.size

        closeBtn.snp.makeConstraints { make in
            make.leading.equalTo(kMargin + 0.5)
            make.top.equalTo(QHeightStatus + 11)
            make.width.height.equalTo(24)
        }
        closeBtn.si.setEnlargeEdge(top: 15, bottom: 15, left: 15, right: 15)

        indexLbl.snp.makeConstraints { make in
            make.centerY.equalTo(closeBtn)
            make.centerX.equalToSuperview()
        }
        view.layoutIfNeeded()
        // 4.监听两个按钮的点击
        closeBtn.addTarget(self, action: #selector(closeBtnClick), for: .touchUpInside)
    }

    @objc func closeBtnClick() {
        if isFullscreen {
            videoContentView.playerCustomView.fullscreenButton.sendActions(for: .touchUpInside)
        } else {
            if !videoContentView.videoUrl.isEmpty {
                videoContentView.stopPlayVideo()
            }
            dismiss(animated: true, completion: nil)
            delegate?.indexFordismiss(index: indexForDismiss(), videoContentView: videoContentView)
        }
    }

    private func indexForDismiss() -> Int {
        let cell = collectionView.visibleCells.first!
        return collectionView.indexPath(for: cell)!.row
    }
}

// MARK: - UIScrollViewDelegate

extension PhotoBrowserController: UIScrollViewDelegate {
    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        if isFullscreen {
            return
        }

        let index = Int(scrollView.contentOffset.x / QWidthScreen)
        self.index = index
        if !videoContentView.playerView.isHidden {
            if index != videoIndex {
                videoContentView.playerView.pause()
                indexLbl.isHidden = false
            } else {
                indexLbl.isHidden = true
            }
        } else { // 纯图片
            indexLbl.isHidden = false
        }

        indexLbl.text = "\(index + 1) / \(picURLs.count)"
        if type == .single || type == .article {
            indexLbl.isHidden = true
        }
    }
}

// MARK: - 私有方法

extension PhotoBrowserController: PhotoBrowserViewCellDelegate {
    @objc func imageViewClick() {
        closeBtnClick()
    }
}

// MARK: - 实现collectionView的数据源方法

extension PhotoBrowserController: UICollectionViewDataSource {
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return picURLs.count
    }

    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        // 单个(单张图片)
        if type == .single {
            let cell = collectionView.dequeueReusableCell(withClass: PhotoSingleBrowserCell.self, for: indexPath)
            cell.delegate = self
            // 2.给cell设置数据
            cell.placeholderImage = placeholderImage
            cell.picURL = picURLs[indexPath.item]
            return cell
        }

        if let bookIndex = bookIndex, bookIndex == indexPath.row {
            let cell = collectionView.dequeueReusableCell(withClass: PhotoSingleBrowserCell.self, for: indexPath)
            cell.delegate = self
            // 2.给cell设置数据
            cell.placeholderImage = placeholderImage
            cell.picURL = picURLs[indexPath.item]
            return cell
        }

        // 当有视频
        if videoContentView.videoUrl.count > 0 {
            if indexPath.row == videoIndex {
                let cell = collectionView.dequeueReusableCell(withClass: VideoBrowserViewCell.self, for: indexPath)
                cell.videoContentView = videoContentView
                return cell
            }
        }

        let cell = collectionView.dequeueReusableCell(withClass: PhotoSingleBrowserCell.self, for: indexPath)
//        if type == .goods {
//            if videoContentView.videoUrl.count > 0 {
//                cell.imageView.contentMode = .scaleAspectFit
//            } else {
//                cell.imageView.contentMode = .scaleAspectFill
//            }
//        }
        cell.delegate = self
        cell.picURL = picURLs[indexPath.item]
        return cell
    }
}

// MARK: - BMPlayerDelegate

extension PhotoBrowserController: BMPlayerDelegate {
    func bmPlayer(player: BMPlayer, playerOrientChanged isFullscreen: Bool) {
        self.isFullscreen = isFullscreen
        DispatchQueue.main.async { [weak self] in
            guard let self = self else { return }
            self.collectionView.isScrollEnabled = isFullscreen ? false : true
            self.collectionView.frame = self.view.frame
            self.layout.itemSize = self.view.frame.size
            self.collectionView.scrollToItem(at: IndexPath(row: self.videoIndex, section: 0), at: .left, animated: false)
        }
    }

    // Call back when playing state changed, use to detect is playing or not
    func bmPlayer(player: BMPlayer, playerIsPlaying playing: Bool) {
        DebugLogTool.sprint("| BMPlayerDelegate | playerIsPlaying | playing - \(playing)")
    }

    // Call back when playing state changed, use to detect specefic state like buffering, bufferfinished
    func bmPlayer(player: BMPlayer, playerStateDidChange state: BMPlayerState) {
        DebugLogTool.sprint("| BMPlayerDelegate | playerStateDidChange | state - \(state)")
    }

    // Call back when play time change
    func bmPlayer(player: BMPlayer, playTimeDidChange currentTime: TimeInterval, totalTime: TimeInterval) {
        //        print("| BMPlayerDelegate | playTimeDidChange | \(currentTime) of \(totalTime)")
    }

    // Call back when the video loaded duration changed
    func bmPlayer(player: BMPlayer, loadedTimeDidChange loadedDuration: TimeInterval, totalDuration: TimeInterval) {
        //        print("| BMPlayerDelegate | loadedTimeDidChange | \(loadedDuration) of \(totalDuration)")
    }
}
