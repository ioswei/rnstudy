//
//  VideoContentView.swift
//  SISYPHE
//
//  Created by AWL on 2020/10/19.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.DebugLogTool
import typealias SiSYPHEBase.Function
import typealias SiSYPHEBase.FunctionParam
import let SiSYPHEBase.QWidthScreen
import UIKit

class VideoContentView: UIView, VideoPlayerCustomViewDelegate {
    
    var videoUrl: String = "" {
        didSet {
            if videoUrl.count == 0 {
                playBtn.isHidden = true
                return
            }

            playBtn.isHidden = false
        }
    }

    var playBtnClickBlock: FunctionParam?

    /// 是否可以全屏
    var canFullScreen: Bool = true {
        didSet {
            playerCustomView.fullscreenButton.isHidden = canFullScreen ? false : true
        }
    }

    /// 小屏时 是否可以拖动进度条
    var canSmallDrag: Bool = true {
        didSet {
            playerCustomView.timeSlider.isEnabled = canSmallDrag
        }
    }

    var showBottomWrapperView: Bool = true {
        didSet {
            playerCustomView.bottomWrapperView.isHidden = !showBottomWrapperView
        }
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        addSubview(imageView)
        addSubview(playerView)
        addSubview(playBtn)
        imageView.clipsToBounds = true

        playBtn.snp.makeConstraints { make in
            make.width.height.equalTo(100.fit)
            make.centerX.centerY.equalToSuperview()
        }

        playerView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }

        imageView.snp.makeConstraints { make in
            make.width.height.equalTo(QWidthScreen)
            make.centerX.centerY.equalToSuperview()
        }
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    // MARK: - Method

    @objc func playBtnClick() {
        if videoUrl.count == 0 { return }
        playerCustomView.customPlayBtnClick()
        if videoUrl.count > 0 {
            playerView.setVideo(resource: BMPlayerResource(url: URL(string: videoUrl)!))
//            /// 如果播放时为静音
//            if playerCustomView.voiceButton.isSelected {
//                playerView.avPlayer?.isMuted = true
//            }
            playerCustomView.voiceButton.isSelected = UserConfigurationData.instance.isMute
            playerView.avPlayer?.isMuted = UserConfigurationData.instance.isMute
        }
    }

    func stopPlayVideo() {
        playerView.pause()
        playerCustomView.hideLoader()
    }

    func playStateDidChange(_ view: VideoPlayerCustomView, _ isPlaying: Bool) {
        updateUI(isPlaying)
    }
    
    private func updateUI(_ isPlaying: Bool) {
        imageView.isHidden = isPlaying
        playBtn.isHidden = isPlaying
        playBtn.isSelected = isPlaying
        playerView.isHidden = !isPlaying
        self.playBtnClickBlock?(isPlaying)
    }
    
    // MARK: - lazy UI

    lazy var playerCustomView: VideoPlayerCustomView = {
        let customView = VideoPlayerCustomView()
        customView.loadingIndicator.color = .white
        customView.playDelegate = self
        return customView
    }()

    lazy var playerView: BMPlayer = { // 视频入口
        let player = BMPlayer(customControlView: playerCustomView)
        player.panGesture.removeFromView()
        player.isHidden = true
        return player
    }()

    lazy var playBtn: UIButton = { // 播放按钮
        let btn = UIButton(type: .custom)
        btn.setImage(R.image.pub_video_play(), for: .normal)
        btn.addTarget(self, action: #selector(playBtnClick), for: .touchUpInside)
        return btn
    }()
    
    /// 视频封面图设置
    lazy var imageView = UIImageView()
}

@objc public protocol VideoPlayerCustomViewDelegate: AnyObject {
    func playStateDidChange(_ view: VideoPlayerCustomView, _ isPlaying: Bool)
}

public class VideoPlayerCustomView: BMPlayerControlView {
    
    weak var playDelegate: VideoPlayerCustomViewDelegate?

    // 本地植入中间播放按钮
    lazy var customPlayBtn: UIButton = { // 播放按钮
        let btn = UIButton(type: .custom)
        btn.setImage(R.image.pub_video_play(), for: .normal)
        btn.addTarget(self, action: #selector(customPlayBtnClick), for: .touchUpInside)
        btn.isHidden = true
        return btn

    }()

    lazy var errorPlayBtn: UIButton = {
        let btn = UIButton(type: .custom)
        btn.setImage(R.image.ic_play_replay(), for: .normal)
        btn.addTarget(self, action: #selector(errorCustomPlayBtnClick), for: .touchUpInside)
        btn.isHidden = true
        return btn

    }()

    lazy var errorLbl = UILabel().then { label in
        label.text = "网络异常，视频加载失败"
        label.textColor = UIColor.white
        label.font = .xRegular(14)
        label.isHidden = true
    }

    @objc func customPlayBtnClick() {
        onButtonPressed(playButton)
        customPlayBtn.isHidden = true
        errorPlayBtn.isHidden = true
        errorLbl.isHidden = true
        // 点击按钮统计
        let clickParams = ["index": 0, "bannerType": "视频"] as [String: Any]
        Tracker.track(event: SysAnalyticsLifeDetailEventName.clickLifeDetailBanner.rawValue, properties: clickParams)
    }

    @objc func errorCustomPlayBtnClick() {
        customPlayBtn.isHidden = true
        errorPlayBtn.isHidden = true
        errorLbl.isHidden = true
        // 点击按钮统计
        // 播放完成回到初始状态
        if let temp = player?.superview as? VideoContentView {
            temp.playBtnClick()
        }
    }

    // 组件本地化
    public override func customizeUIComponents() {
        BMPlayerConf.topBarShowInCase = .none
        fullscreenButton.setImage(R.image.ic_detail_full(), for: .normal)
        fullscreenButton.setImage(R.image.ic_detail_full(), for: .selected)

        playButton.setImage(R.image.ic_detail_play_video(), for: .normal)
        playButton.setImage(R.image.ic_detail_stop_video(), for: .selected)

        addSubview(customPlayBtn)
        addSubview(errorLbl)
        addSubview(errorPlayBtn)

        voiceButton.isHidden = false

        customPlayBtn.snp.remakeConstraints { make in
            make.width.height.equalTo(100.fit)
            make.centerX.centerY.equalToSuperview()
        }
        errorLbl.snp.remakeConstraints { make in
            make.centerX.equalToSuperview()
            make.centerY.equalToSuperview().offset(-15)
        }
        errorPlayBtn.snp.remakeConstraints { make in
            make.centerX.equalToSuperview()
            make.centerY.equalToSuperview().offset(15)
        }
    }

    // 横屏切换
    override open func updateUI(_ isForFullScreen: Bool) {
        QTools.restrictRotation(isForFullScreen)

        super.updateUI(isForFullScreen)
    }

    // 非全屏点击弹出全屏浏览器
    @objc override open func onTapGestureTapped(_ gesture: UITapGestureRecognizer) {
        if let currentVC = (si.getCurrentVC() as? ArticleDetailVC), currentVC.isKind(of: ArticleDetailVC.self), !currentVC.isFullscreen {
            currentVC.headerView.presentPhotoVC(index: 0)
            return
        }
        super.onTapGestureTapped(gesture)
    }

    override open func playStateDidChange(isPlaying: Bool) {
        super.playStateDidChange(isPlaying: isPlaying)
        if isPlaying {
            customPlayBtn.isHidden = true
        } else {
            customPlayBtn.isHidden = false
        }
        self.playDelegate?.playStateDidChange(self, isPlaying)
    }

    override open func playerStateDidChange(state: BMPlayerState) {
        super.playerStateDidChange(state: state)

        switch state {
        case .playedToTheEnd:
            // 全屏状态回到竖屏状态
            if let currentVC = (si.getCurrentVC() as? ArticleDetailVC), currentVC.isKind(of: ArticleDetailVC.self) {
                if currentVC.isFullscreen {
                    currentVC.playedToTheEnd()
                }
            }
            // 全屏状态回到竖屏状态
            if let currentVC = (si.getCurrentVC() as? PhotoBrowserController), currentVC.isKind(of: PhotoBrowserController.self) {
                if currentVC.isFullscreen {
                    currentVC.closeBtnClick()
                }
            }
//            // 播放完成回到初始状态
//            if let temp = player?.superview as? VideoContentView {
//                temp.reset()
//            }

        case .error:
            DebugLogTool.sDebugPrint("")
            break

        default:
            break
        }
    }
}
