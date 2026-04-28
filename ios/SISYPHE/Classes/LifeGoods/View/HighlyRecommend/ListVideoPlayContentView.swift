//
//  ListVideoPlayContentView.swift
//  SISYPHE
//
//  Created by Link on 2023/4/26.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import typealias SiSYPHEBase.FunctionParam
import class SiSYPHEBase.DebugLogTool
import typealias SiSYPHEBase.Function
import UIKit


class ListVideoPlayContentView: UIView {
    
    lazy var playerView: BMPlayer = {//视频入口
        let player = BMPlayer(customControlView: playerCustomView)
        player.panGesture.removeFromView()
        player.isHidden = true
        return player
    }()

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
    var jumpToDetailBlock: (() -> Void)? {
        didSet{
            self.playerCustomView.jumpToDetailBlock = self.jumpToDetailBlock
        }
    }

    lazy var playerCustomView: ListVideoPlayerCustomView = {
        let video = ListVideoPlayerCustomView()
        video.volumeChangedBlock = { [weak self] hasVolume in
            ListVideoStoreManager.single.isMute = !hasVolume
            self?.playerView.avPlayer?.isMuted = !hasVolume
        }
        video.mainMaskView.isHidden = true
        return video
    }()

    lazy var playBtn: UIButton = {//播放按钮
        let btn = UIButton(type: .custom)
        btn.setImage(R.image.pub_video_play(), for: .normal)
        btn.addTarget(self, action: #selector(playBtnClick), for: .touchUpInside)
        btn.isHidden = true
        return btn
    }()

    lazy var imageView = UIImageView()

    @objc func playBtnClick() {
        self.addSubview(playerView)
        playerView.isHidden = false
        playBtn.isHidden = true
        playBtn.isSelected = true

        self.playBtnClickBlock?(true)
        if videoUrl.count == 0 { return }
        playerCustomView.customPlayBtnClick()
        if videoUrl.count > 0 {
            playerView.setVideo(resource: BMPlayerResource(url: URL(string: videoUrl)!))
        }
        playerCustomView.volumeButton.isSelected = !ListVideoStoreManager.single.isMute
        playerView.avPlayer?.isMuted = ListVideoStoreManager.single.isMute
    }
    
    func stopPlayVideo() {
        playerView.pause()
        self.addSubview(imageView)
        self.addSubview(playBtn)
        playerView.isHidden = true
        playBtn.isHidden = false
        playBtn.isSelected = false
        self.playBtnClickBlock?(false)
    }

    func reset() {
        self.addSubview(imageView)
        self.addSubview(playBtn)
        playerView.isHidden = true
        playBtn.isHidden = false
        playBtn.isSelected = false
        self.playBtnClickBlock?(false)
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        addSubview(imageView)
        addSubview(playerView)
        addSubview(playBtn)

        playBtn.snp.makeConstraints { (make) in
            make.width.height.equalTo(100.fit)
            make.centerX.centerY.equalToSuperview()
        }

        playerView.snp.makeConstraints { (make) in
            make.edges.equalToSuperview()
        }

        imageView.snp.makeConstraints { (make) in
            make.edges.equalToSuperview()
        }
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

}

class ListVideoPlayerCustomView: BMPlayerControlView {
    var volumeChangedBlock: ((Bool) -> Void)?
    var jumpToDetailBlock: (() -> Void)?
    
    //本地植入中间播放按钮
    lazy var customPlayBtn: UIButton = {//播放按钮
        let btn = UIButton(type: .custom)
        btn.setImage(R.image.pub_video_play(), for: .normal)
        btn.addTarget(self, action: #selector(customPlayBtnClick), for: .touchUpInside)
        btn.isHidden = true
        return btn

    }()
    
    //本地植入音量播放按钮
    lazy var volumeButton: UIButton = {//播放按钮
        let btn = UIButton(type: .custom)
        btn.setImage(R.image.volume_silent(), for: .normal)
        btn.setImage(R.image.volume_play(), for: .selected)
        btn.addTarget(self, action: #selector(volumeChanged), for: .touchUpInside)
        return btn

    }()

    lazy var errorPlayBtn: UIButton = {
        let btn = UIButton(type: .custom)
        btn.setImage(R.image.ic_play_replay(), for: .normal)
        btn.addTarget(self, action: #selector(errorCustomPlayBtnClick), for: .touchUpInside)
        btn.isHidden = true
        return btn

    }()
    

    lazy var errorLbl = UILabel().then { (label) in
        label.text = "网络异常，视频加载失败"
        label.textColor = UIColor.white
        label.font = .xRegular(14)
        label.isHidden = true
    }
    
    @objc override func onTapGestureTapped(_ gesture: UITapGestureRecognizer) {
        self.jumpToDetailBlock?()
    }

    @objc func customPlayBtnClick() {
        onButtonPressed(playButton)
        customPlayBtn.isHidden = true
        errorPlayBtn.isHidden = true
        errorLbl.isHidden = true
        //点击按钮统计
        let clickParams = ["index": 0, "bannerType": "视频"] as [String: Any]
        Tracker.track(event: SysAnalyticsLifeDetailEventName.clickLifeDetailBanner.rawValue, properties: clickParams)
    }

    @objc func errorCustomPlayBtnClick() {

        customPlayBtn.isHidden = true
        errorPlayBtn.isHidden = true
        errorLbl.isHidden = true
        //点击按钮统计
        //播放完成回到初始状态
        if let temp = player?.superview as? VideoContentView {
            temp.playBtnClick()
        }

    }
    
    /// 音量开关
    @objc func volumeChanged(sender: UIButton) {
        sender.isSelected = !sender.isSelected
        self.volumeChangedBlock?(sender.isSelected)
    }

    //组件本地化
    override func customizeUIComponents() {

        BMPlayerConf.topBarShowInCase = .none
        //        currentTimeLabel.removeFromSuperview()
        //        totalTimeLabel.removeFromSuperview()
        //        timeSlider.removeFromSuperview()
        //        fullscreenButton.removeFromSuperview()
        //        progressView.removeFromSuperview()
        fullscreenButton.isHidden = true
        fullscreenButton.setImage(R.image.ic_detail_full(), for: .normal)
        fullscreenButton.setImage(R.image.ic_detail_full(), for: .selected)

        playButton.setImage(R.image.ic_detail_play_video(), for: .normal)
        playButton.setImage(R.image.ic_detail_stop_video(), for: .selected)

        addSubview(customPlayBtn)
        addSubview(errorLbl)
        addSubview(errorPlayBtn)
        addSubview(volumeButton)
        
        
        
        volumeButton.snp.makeConstraints { make in
            make.edges.equalTo(fullscreenButton)
        }

        customPlayBtn.snp.remakeConstraints { (make) in
            make.width.height.equalTo(100.fit)
            make.centerX.centerY.equalToSuperview()
        }
        errorLbl.snp.remakeConstraints { (make) in
            make.centerX.equalToSuperview()
            make.centerY.equalToSuperview().offset(-15)
        }
        errorPlayBtn.snp.remakeConstraints { (make) in
            make.centerX.equalToSuperview()
            make.centerY.equalToSuperview().offset(15)
        }

    }
    //横屏切换
    override open func updateUI(_ isForFullScreen: Bool) {

        QTools.restrictRotation(isForFullScreen)
        super.updateUI(isForFullScreen)
    }
    
    open override func playStateDidChange(isPlaying: Bool) {
        super.playStateDidChange(isPlaying: isPlaying)
        if isPlaying {
            customPlayBtn.isHidden = true
        } else {
            customPlayBtn.isHidden = false
        }
    }

    open override func playerStateDidChange(state: BMPlayerState) {

        super.playerStateDidChange(state: state)

        switch state {
        case .playedToTheEnd:
            //全屏状态回到竖屏状态
            if let currentVC = (si.getCurrentVC() as? ArticleDetailVC), currentVC.isKind(of: ArticleDetailVC.self) {

                if currentVC.isFullscreen {
                    currentVC.playedToTheEnd()
                }
            }
            //全屏状态回到竖屏状态
            if let currentVC = (si.getCurrentVC() as? PhotoBrowserController), currentVC.isKind(of: PhotoBrowserController.self) {

                if currentVC.isFullscreen {
                    currentVC.closeBtnClick()
                }
            }
            //播放完成回到初始状态
            if let temp = player?.superview as? ListVideoPlayContentView {
                temp.reset()
            }

        case .error:
            DebugLogTool.sDebugPrint("")
            break

        default:
            break
        }
    }

}
