//
//  OCRController.swift
//  SISYPHE
//
//  Created by 张传海 on 2023/2/27.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen

import UIKit
import AVFoundation
import SwiftUI
import SiSYPHEOCExtensions

class OCRController: SBaseViewController {
    
    /// 图片宽度
    let contentWidth = QWidthScreen - 16.0
    /// 图片高度
    let contentHeight = QHeightScreen - NavBarHeight - 130.fit - 20
    
    /// 相机框
    lazy var contentView = UIView().then { view in
        view.backgroundColor = .white
    }
    
    /// 相机区域导航栏
    lazy var navView = UIView().then { view in
        view.backgroundColor = .xBlack(0.5)
        
        var backButton = NoHighlightButton().then { button in
            button.setImage(R.image.global_back(), for: .normal)
            button.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] (_) in
                self?.leftAction()
            }).disposed(by: self.rx.disposeBag)
        }
        
        var titleLbl = UILabel().then { label in
            label.text = "OCR文字识别"
            label.textColor = .white
            label.font = .xRegular(18)
        }
        
        view.addSubviews([backButton,titleLbl])
        backButton.snp.makeConstraints { make in
            make.left.top.bottom.equalToSuperview()
            make.width.equalTo(56)
        }
        titleLbl.snp.makeConstraints { make in
            make.center.equalToSuperview()
        }
        
    }
    
    /// 拍照按钮
    lazy var takeButton = NoHighlightButton().then { button in
        button.setTitle("拍摄", for: .normal)
        button.setTitleColor(.black, for: .normal)
        button.backgroundColor = .white
        button.titleLabel?.font = .xMedium(12)
        button.si.viewRadius(26.fit)
        button.si.setEnlargeEdge(top: 16, bottom: 16, left: 16, right: 16)
        button.addTarget(self, action: #selector(takePhoto(_:)), for: .touchUpInside)
    }
    
    /// 拍照按钮 外圈
    lazy var gloadView = UIView().then { view in
        view.si.boderColor(.xWhite(0.4), boderWidth: 3)
        view.si.viewRadius(34.fit)
        view.backgroundColor = .clear
    }
    
    /// 相册按钮
    lazy var photosButton = NoHighlightButton().then { button in
        button.setImage(R.image.ocr_asstes(), for: .normal)
        button.si.setEnlargeEdge(top: 16, bottom: 16, left: 16, right: 16)
        button.addTarget(self, action: #selector(photoPick), for: .touchUpInside)
    }
    
    /// 闪光灯按钮
    lazy var lightButton = NoHighlightButton().then { button in
        button.setImage(R.image.ocr_light_click(), for: .selected)
        button.setImage(R.image.ocr_light(), for: .normal)
        button.si.setEnlargeEdge(top: 16, bottom: 16, left: 16, right: 16)
        button.addTarget(self, action: #selector(toggleLight(_:)), for: .touchUpInside)
    }
    
    /// 提示
    lazy var tipView = OCRCameraTipView()
    
    override var preferredStatusBarStyle: UIStatusBarStyle {
        return .lightContent
    }
    
    //MARK: - 相机相关
    var device: AVCaptureDevice! /// 获取设备：如摄像头
    var captureSession: AVCaptureSession! /// 会话，协调着input到output的数据传输，input和output的桥梁
    var previewLayer: AVCaptureVideoPreviewLayer! /// 图像预览层，实时显示捕获的图像
    var output:  AVCaptureVideoDataOutput! /// 图像流输出
    var beganTakePicture:Bool = false /// 相机开始拍照
    var photoOutput:AVCapturePhotoOutput! //输出流
    var photoSettings = AVCapturePhotoSettings()
    
    override func viewDidLoad() {
        super.viewDidLoad()
//        customNavBarView.isHidden = true
        customNavBarView.title = "OCR文字识别"
        customNavBarView.tintColor = .white
        customNavBarView.backgroundColor = .black
        view.backgroundColor = .black
        initViews()
        setupVideoUI()
        
        if !hasCameraPermission() {
            UIAlertController.show("您的相机权限未开启", "请在系统设置-隐私-相机中开启应用权限", "取消", "开启") { (result) in
                if !result {
                    UIApplication.shared.open(URL(string: UIApplication.openSettingsURLString)!)
                }
            }
        } else {
            captureSession.commitConfiguration()
            captureSession.startRunning()
            //获取权限时 不弹出
            let indexNumber = QData.cache.string(forKey: QKeys.ocrFirstAlert.rawValue).int ?? 0
            if indexNumber != 1 {
                contentView.addSubview(tipView)
                tipView.snp.makeConstraints { make in
                    make.width.equalTo(278.fit)
                    make.bottom.equalToSuperview().inset(9)
                    make.centerX.equalToSuperview()
                    make.height.equalTo(60.fit)
                }
            }
            
        }
        
//        contentView.addSubview(navView)
//        navView.snp.makeConstraints { make in
//            make.left.top.right.equalToSuperview()
//            make.height.equalTo(56)
//        }
        
    }
    
    func initViews() {
        view.addSubviews([contentView,takeButton,gloadView,photosButton,lightButton])
        
        contentView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: NavBarHeight, left: 8, bottom: 130.fit + 20, right: 8))
        }
        
        view.insertSubview(gloadView, belowSubview: takeButton)
        takeButton.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(contentView.snp.bottom).offset(60)
            make.size.equalTo(CGSize(width: 52.fit, height: 52.fit))
        }
        
        gloadView.snp.makeConstraints { make in
            make.center.equalTo(takeButton)
            make.size.equalTo(CGSize(width: 68.fit, height: 68.fit))
        }
        
        photosButton.snp.makeConstraints { make in
            make.centerY.equalTo(takeButton)
            make.right.equalTo(gloadView.snp.left).offset(-50.fit)
            make.size.equalTo(CGSize(width: 32.fit, height: 32.fit))
        }
        
        lightButton.snp.makeConstraints { make in
            make.centerY.equalTo(takeButton)
            make.left.equalTo(gloadView.snp.right).offset(50.fit)
            make.size.equalTo(CGSize(width: 32.fit, height: 32.fit))
        }
        
    }
    
    //MARK: - 相机UI
    func setupVideoUI() {
        // SessionPreset,用于设置output输出流的画面质量
        captureSession = AVCaptureSession()
        captureSession.sessionPreset = .photo
        // 设置为高分辨率
        if captureSession.canSetSessionPreset(AVCaptureSession.Preset.hd1920x1080) {
            captureSession.sessionPreset = AVCaptureSession.Preset.hd1920x1080
        }
        if captureSession.canSetSessionPreset(AVCaptureSession.Preset.hd4K3840x2160) {
            captureSession.sessionPreset = AVCaptureSession.Preset.hd4K3840x2160
        }
        // 获取输入设备,builtInWideAngleCamera是通用相机,AVMediaType.video代表视频媒体,back表示前置摄像头,如果需要后置摄像头修改为front
        let availbleDevices = AVCaptureDevice.DiscoverySession(deviceTypes: [.builtInWideAngleCamera], mediaType: .video, position: .back).devices
        device = availbleDevices.first
        
        captureSession.beginConfiguration()
        do {
            // 将后置摄像头作为session的input 输入流
            let captureDeviceInput = try AVCaptureDeviceInput(device: device)
            captureSession.addInput(captureDeviceInput)
        } catch {
            print(error.localizedDescription)
        }
        // 设定视频预览层,也就是相机预览layer
        previewLayer = AVCaptureVideoPreviewLayer(session: captureSession)
        contentView.layer.addSublayer(previewLayer)    /// >>> sessionView 中
        previewLayer.frame = CGRect(x: 0, y: 0, width: contentWidth, height: contentHeight)
        previewLayer.videoGravity = AVLayerVideoGravity.resizeAspectFill /// 相机页面展现形式-拉伸充满frame
        
        // 设定输出流
        photoOutput = AVCapturePhotoOutput()
        let captureConnection = photoOutput.connection(with: .video)
        if captureConnection?.isVideoStabilizationSupported == true {
            /// 这个很重要 这个是为了拍照完成，防止图片旋转90度
            captureConnection?.videoOrientation = self.getCaptureVideoOrientation()
        }
        
        photoSettings = AVCapturePhotoSettings(format: [AVVideoCodecKey : AVVideoCodecType.jpeg])
        photoSettings.isAutoStillImageStabilizationEnabled = true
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
   
    
    //MARK: - 闪光灯
    @objc func toggleLight(_ sender: NoHighlightButton) {
        let device:AVCaptureDevice = AVCaptureDevice.default(for: .video)!
        // 呼叫控制硬件
        try! device.lockForConfiguration()
        if device.torchMode == .on {
            device.torchMode = .off
            sender.isSelected = false
        } else {
            device.torchMode = .on
            sender.isSelected = true
        }
        // 控制完毕需要关闭控制硬件
        device.unlockForConfiguration()
    }
    
    //MARK: - 拍照
    @objc func takePhoto(_ sender: NoHighlightButton) {
        
        if !hasCameraPermission() {
            UIAlertController.show("您的相机权限未开启", "请在系统设置-隐私-相机中开启应用权限", "取消", "开启") { (result) in
                if !result {
                    UIApplication.shared.open(URL(string: UIApplication.openSettingsURLString)!)
                }
            }
            return
        }
        
        let photoSettings = AVCapturePhotoSettings(format: [AVVideoCodecKey : AVVideoCodecType.jpeg])
        photoSettings.isAutoStillImageStabilizationEnabled = true
        photoOutput.capturePhoto(with: photoSettings, delegate: self)
    }
    
    //MARK: - 相册
    @objc func photoPick(){
        QImagePicker.share.openAlbum(1, false) { [weak self] images in
            guard let img = images.first else {
                self?.toast("图片选择出错")
                return
            }
            if hasCameraPermission() {
                //如果有权限
                self?.captureSession.stopRunning()
            }
            DispatchQueue.main.asyncAfter(deadline: .now()+0.5) {
                self?.linkPreview(image: img)
            }
        }
    }
    
    func linkPreview(image: UIImage, fill: Bool = false) {
        lightButton.isSelected = false
        let previewVC = OCRPreviewViewController()
        previewVC.previewImgView.contentMode = fill ? .scaleAspectFill : .scaleAspectFit
        previewVC.perviewIamge = image
        self.add(previewVC, childView: self.view)
        previewVC.rephotoBlock = { [weak self] in
            //重拍
            previewVC.view.removeFromSuperview()
            previewVC.removeFromParent()
            if hasCameraPermission() {
                self?.captureSession.startRunning()
            }
        }
    }
    
}

extension OCRController :AVCaptureVideoDataOutputSampleBufferDelegate, AVCapturePhotoCaptureDelegate {
  
    func photoOutput(_ output: AVCapturePhotoOutput, didFinishProcessingPhoto photo: AVCapturePhoto, error: Error?) {
        guard let imageData = photo.fileDataRepresentation() else { return }
        self.captureSession.stopRunning()
        let resultImage = UIImage(data: imageData) ?? UIImage()
        self.linkPreview(image: UIImage.fixOrientation(resultImage), fill: true)
        //移除提示
        self.tipView.removeFromSuperview()
        QData.cache.set(string: "1", forKey: QKeys.ocrFirstAlert.rawValue)
    }
    
}
