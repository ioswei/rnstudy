//
//  SSCalendarSweepVC.swift
//  SISYPHE
//
//  Created by awl on 2023/11/28.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QiPhoneX
import let SiSYPHEBase.QWidthScreen
import UIKit
import AVFoundation
import SwiftUI


class SSCalendarSweepVC: SBaseViewController {
    
    /// 图片宽度
    let contentWidth = QWidthScreen - 64.0
    /// 图片高度
    let contentHeight = !QiPhoneX ? 378.fit : 418.fit
    
    /// 相机框
    lazy var contentView = UIView().then { contentView in
        contentView.si.viewRadius(8.fit)
        contentView.si.boderColor(.black, boderWidth: 1.2)
    }
    
    /// 拍照按钮
    lazy var takeButton = NoHighlightButton().then { button in
        button.setTitle("拍摄", for: .normal)
        button.setTitleColor(.white, for: .normal)
        button.backgroundColor = .x046626
        button.titleLabel?.font = .xMedium(14)
        button.si.viewRadius(30.fit)
        button.si.setEnlargeEdge(top: 16, bottom: 16, left: 16, right: 16)
        button.addTarget(self, action: #selector(takePhoto(_:)), for: .touchUpInside)
    }
    
    lazy var tipLabel = UILabel.label(.xMedium(14), textColor: UIColor.black, text: "相机请对准阅历页面")
    
    lazy var coverView = UIView().then { view in
        view.backgroundColor = UIColor.adapterColor("#000000")
        view.alpha = 0
    }
    
    /// 拍照按钮 外圈
    lazy var gloadView = UIView().then { view in
        view.si.boderColor(.x046626, boderWidth: 3)
        view.si.viewRadius(34.fit)
        view.backgroundColor = .clear
    }
    
    //MARK: - 相机相关
    var device: AVCaptureDevice! /// 获取设备：如摄像头
    
    /// 会话，协调着input到output的数据传输，input和output的桥梁
    var captureSession: AVCaptureSession = {
        let sesstion = AVCaptureSession()
        sesstion.sessionPreset = .photo
        // 设置为高分辨率
        if sesstion.canSetSessionPreset(AVCaptureSession.Preset.hd1920x1080) {
            sesstion.sessionPreset = AVCaptureSession.Preset.hd1920x1080
        }
        if sesstion.canSetSessionPreset(AVCaptureSession.Preset.hd4K3840x2160) {
            sesstion.sessionPreset = AVCaptureSession.Preset.hd4K3840x2160
        }
        return sesstion
    }()
    
    /// 图像预览层，实时显示捕获的图像
    lazy var previewLayer: AVCaptureVideoPreviewLayer = {
        let preLayer = AVCaptureVideoPreviewLayer(session: captureSession)
        preLayer.frame = CGRect(x: 0, y: 0, width: contentWidth, height: contentHeight)
        preLayer.videoGravity = AVLayerVideoGravity.resizeAspectFill /// 相机页面展现形式-拉伸充满frame
        return preLayer
    }()
    
    /// 相机开始拍照
    var beganTakePicture: Bool = false
    
    ///输出流
    lazy var photoOutput: AVCapturePhotoOutput = AVCapturePhotoOutput()
    
    lazy var photoSettings: AVCapturePhotoSettings = {
        let photoSettings = AVCapturePhotoSettings(format: [AVVideoCodecKey : AVVideoCodecType.jpeg])
        return photoSettings
    }()
    
    override var preferredStatusBarStyle: UIStatusBarStyle {
        return .lightContent
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        customNavBarView.isHidden = true
        view.backgroundColor = .white
        initViews()
        setupVideoUI()
        
        if hasCameraPermission() {
            captureSession.commitConfiguration()
            if Thread.isMainThread {
                DispatchQueue.global(qos: .background).async {
                    self.captureSession.startRunning()
                }
            } else {
                captureSession.startRunning()
            }
        }
        
    }
    
    func initViews() {
        view.addSubviews([contentView,tipLabel,takeButton,gloadView])
        
        contentView.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.left.equalToSuperview().offset(32)
            make.width.equalTo(contentWidth)
            make.height.equalTo(contentHeight)
        }
        
        
        tipLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(contentView.snp.bottom).offset(18)
        }
        
        view.insertSubview(gloadView, belowSubview: takeButton)
        takeButton.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(contentView.snp.bottom).offset(60)
            make.size.equalTo(CGSize(width: 60.fit, height: 60.fit))
        }
        
        gloadView.snp.makeConstraints { make in
            make.center.equalTo(takeButton)
            make.size.equalTo(CGSize(width: 68.fit, height: 68.fit))
        }
        
        contentView.addSubview(coverView)
        coverView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
    }
    
    /// 停止扫描
    func stopCapturing() {
        if !hasCameraPermission() {
            return
        }
        
        captureSession.stopRunning()
    }
    
    func startCapturing() {
        
        if !hasCameraPermission() {
            return
        }
        
        if Thread.isMainThread {
            DispatchQueue.global(qos: .background).async {
                self.captureSession.startRunning()
            }
        } else {
            captureSession.startRunning()
        }
        
        DispatchQueue.main.async {
            self.coverView.alpha = 1
            UIView.animate(withDuration: 0.01) {
                self.coverView.alpha = 0
            }
        }
        
    }
    
    //MARK: - 相机UI
    func setupVideoUI() {
        
        // 获取输入设备,builtInWideAngleCamera是通用相机,AVMediaType.video代表视频媒体,back表示前置摄像头,如果需要后置摄像头修改为front
        let availbleDevices = AVCaptureDevice.DiscoverySession(deviceTypes: [.builtInWideAngleCamera], mediaType: .video, position: .back).devices
        device = availbleDevices.first
        
        captureSession.beginConfiguration()
        
        do {
            // 将后置摄像头作为session的input 输入流
            let captureDeviceInput = try AVCaptureDeviceInput(device: device)
            if !device.supportsSessionPreset(captureSession.sessionPreset) {
                captureSession.sessionPreset = .photo
            }
            captureSession.addInput(captureDeviceInput)
        } catch {
            print(error.localizedDescription)
        }
        
        // 设定视频预览层,也就是相机预览layer
        contentView.layer.insertSublayer(previewLayer, at: 0)
        
        // 设定输出流
        let captureConnection = photoOutput.connection(with: .video)
        if captureConnection?.isVideoStabilizationSupported == true {
            /// 这个很重要 这个是为了拍照完成，防止图片旋转90度
            captureConnection?.videoOrientation = self.getCaptureVideoOrientation()
        }
        
        
        photoOutput.setPreparedPhotoSettingsArray([photoSettings], completionHandler: nil)
        
        if captureSession.canAddOutput(photoOutput) {
            captureSession.addOutput(photoOutput)
        }
        
    }
    
    /// 旋转方向
    func getCaptureVideoOrientation() -> AVCaptureVideoOrientation {
        switch UIDevice.current.orientation {
        case .portrait,.faceUp,.faceDown:
            return .portrait
        case .portraitUpsideDown: // 如果这里设置成AVCaptureVideoOrientationPortraitUpsideDown,则视频方向和拍摄时的方向是相反的。
            return .portrait
        case .landscapeLeft:
            return .landscapeRight
        case .landscapeRight:
            return .landscapeLeft
        default:
            return .portrait
        }
    }
    
    
    //MARK: - 拍照
    @objc func takePhoto(_ sender: NoHighlightButton) {
        // 按钮点击时的缩小效果
        UIView.animate(withDuration: 0.25, animations: {
            sender.transform = CGAffineTransform(scaleX: 0.9, y: 0.9)
        }) { _ in
            UIView.animate(withDuration: 0.25) {
                sender.transform = CGAffineTransform.identity
            }
        }
        
        if !hasCameraPermission() {
            UIAlertController.show("您的相机权限未开启", "请在系统设置-隐私-相机中开启应用权限", "取消", "开启") { (result) in
                if !result {
                    UIApplication.shared.open(URL(string: UIApplication.openSettingsURLString)!)
                }
            }
            return
        }
        
        photoOutput.capturePhoto(with: AVCapturePhotoSettings(format: [AVVideoCodecKey : AVVideoCodecType.jpeg]), delegate: self)
    }
    
    func linkPreview(image: UIImage, fill: Bool = false) {
        let previewVC = SSCalendarPreviewVC()
        previewVC.previewImgView.contentMode = fill ? .scaleAspectFill : .scaleAspectFit
        previewVC.perviewIamge = image
        self.add(previewVC, childView: self.view)
        previewVC.rephotoBlock = { [weak self] in
            //重拍
            previewVC.view.removeFromSuperview()
            previewVC.removeFromParent()
            if hasCameraPermission() {
                
                if Thread.isMainThread {
                    DispatchQueue.global(qos: .background).async {
                        self?.captureSession.startRunning()
                    }
                } else {
                    self?.captureSession.startRunning()
                }
                
            }
            
        }
    }
    
    
}

extension SSCalendarSweepVC :AVCaptureVideoDataOutputSampleBufferDelegate, AVCapturePhotoCaptureDelegate {
    
    func photoOutput(_ output: AVCapturePhotoOutput, didFinishProcessingPhoto photo: AVCapturePhoto, error: Error?) {
        guard let imageData = photo.fileDataRepresentation() else { return }
        self.captureSession.stopRunning()
        let resultImage = UIImage(data: imageData) ?? UIImage()
        self.linkPreview(image: UIImage.fixOrientation(resultImage), fill: true)
    }
    
}
