//
//  BlockbusterVideoView.swift
//  SISYPHE
//
//  Created by 王科茗 on 2023/9/28.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import typealias SiSYPHEBase.FunctionParam
import class SiSYPHEBase.DebugLogTool
import typealias SiSYPHEBase.Function
import SiSYPHEUIKit
import UIKit


class BlockbusterVideoView: UIView {
    var playButtonSize:CGSize = CGSize(width: 64.sfit, height: 64.sfit) {
        didSet {
            playBtn.snp.updateConstraints { make in
                make.width.equalTo(playButtonSize.width)
                make.height.equalTo(playButtonSize.height)
            }
        }
    }
    
    lazy var playerView: BMPlayer = {//视频入口
        let player = BMPlayer(customControlView: playerCustomView)
        player.panGesture.removeFromView()
        player.isHidden = true
        return player
    }()

    var videoUrl: String = "" {
        didSet {
            if !videoUrl.isEmpty {
                playerView.setVideo(resource: BMPlayerResource(url: URL(string: videoUrl)!))
            }
            self.stopPlayVideo()
            self.imageView.isHidden = false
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

    lazy var playerCustomView: BlockbusterVideoCustomView = {
        let video = BlockbusterVideoCustomView()
        video.volumeChangedBlock = { [weak self] hasVolume in
            self?.playerView.avPlayer?.isMuted = !hasVolume
        }
        video.playEndBlock = { [weak self] in
            self?.stopPlayVideo()
        }
        video.playStateBlock = { [weak self] state in
            guard let `self` = self else { return }
            ///播放状态
            if state == BMPlayerState.buffering {
//                self?.playLoading.startAnimating()
            } else if state == BMPlayerState.bufferFinished {
                self.playLoading.stopAnimating()
                if !self.playerView.isHidden {
                    ///如果当前为加载视频控件 则不移除封面图
                    self.imageView.isHidden = true
                }
            }
        }
        video.mainMaskView.isHidden = true
        return video
    }()
    
    lazy var playBtn: UIButton = {//播放按钮
        let btn = UIButton(type: .custom)
        btn.setBackgroundImage(R.image.pub_video_play(), for: .normal)
//        btn.setImage(R.image.pub_video_play(), for: .normal)
        btn.addTarget(self, action: #selector(playBtnClick), for: .touchUpInside)
        btn.isHidden = true
        return btn
    }()
    
    /// 封面
    lazy var imageView = UIImageView()

    /// 视频等待播放的菊花
    lazy var playLoading: UIActivityIndicatorView = {
        var view = UIActivityIndicatorView()
        if #available(iOS 13.0, *) {
            view.style = .medium
        } else {
            view.style = .white
        }
        view.color = .white
        view.backgroundColor = .clear
        view.hidesWhenStopped = true
        view.stopAnimating()
        return view
    }()
    
    @objc func playBtnClick() {
        self.addSubview(playerView)
        self.insertSubview(playerView, belowSubview: imageView)
        bringSubviewToFront(playLoading)
        playLoading.startAnimating()
        playerView.isHidden = false
        playBtn.isHidden = true
        playBtn.isSelected = true

        self.playBtnClickBlock?(true)
        if videoUrl.count == 0 { return }
        playerCustomView.customPlayBtnClick()
        if videoUrl.count > 0 {
            playerView.setVideo(resource: BMPlayerResource(url: URL(string: videoUrl)!))
        }
        playerCustomView.volumeButton.isSelected = !UserConfigurationData.instance.isMute
        playerView.avPlayer?.isMuted = UserConfigurationData.instance.isMute
    }
    
    func stopPlayVideo() {
        playLoading.stopAnimating()
        playerView.pause()
        self.addSubview(imageView)
        self.addSubview(playBtn)
        imageView.isHidden = false
        playerView.isHidden = true
        playBtn.isHidden = false
        playBtn.isSelected = false
        self.playBtnClickBlock?(false)
    }
    
    func reusePlay() {
        self.addSubview(playerView)
        playerView.isHidden = false
        playBtn.isHidden = true
        playBtn.isSelected = true

        self.playBtnClickBlock?(true)
        if videoUrl.count == 0 { return }
        playerCustomView.customPlayBtnClick()
        playerView.play()
    }

    func reset() {
        self.addSubview(imageView)
        self.addSubview(playBtn)
        imageView.isHidden = false
        playLoading.stopAnimating()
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
        addSubview(playLoading)
        bringSubviewToFront(playLoading)
        
        playBtn.snp.makeConstraints { (make) in
            make.width.equalTo(playButtonSize.width)
            make.height.equalTo(playButtonSize.height)
            make.centerX.centerY.equalToSuperview()
        }

        playerView.snp.makeConstraints { (make) in
            make.edges.equalToSuperview()
        }

        imageView.snp.makeConstraints { (make) in
            make.edges.equalToSuperview()
        }
        
        playLoading.snp.makeConstraints { make in
            make.centerX.centerY.equalToSuperview()
            make.size.equalTo(CGSize(width: 50, height: 50))
        }
        
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

}

class BlockbusterVideoCustomView: BMPlayerControlView {
    var volumeChangedBlock: ((Bool) -> Void)?
    var jumpToDetailBlock: (() -> Void)?
    var playEndBlock: (() -> Void)?
    ///播放状态回调
    var playStateBlock: ((BMPlayerState) -> Void)?
    var preTime: Double = 0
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
        btn.setImage(R.image.blockbuster_voice_unsel(), for: .normal)
        btn.setImage(R.image.blockbuster_voice_sel(), for: .selected)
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
        let nowTime = NSDate().timeIntervalSince1970
        if nowTime - preTime < 0.25{
            return
        }
        preTime = nowTime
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
//            make.edges.equalTo(fullscreenButton)
            make.right.equalTo(-12.fit)
            make.top.equalTo(12.fit)
            make.width.height.equalTo(20.fit)
        }
        volumeButton.si.setEnlargeEdge(top: 10, bottom: 10, left: 10, right: 10)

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
            playEndBlock?()
        }
    }

    open override func playerStateDidChange(state: BMPlayerState) {

        super.playerStateDidChange(state: state)
        playStateBlock?(state)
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
