//
//  SSTakeCameraViewController.swift
//  SISYPHE
//
//  Created by 张传海 on 2022/12/20.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QiPhoneX
import let SiSYPHEBase.QWidthScreen
import UIKit
import AVFoundation

protocol CameraViewControllerDelegate: NSObjectProtocol {
    
    func didOutput(_ code:String, _ type:AVMetadataObject.ObjectType)
    
    func didReceiveError(_ error: Error)
    
}

class SSTakeCameraViewController: UIViewController {
    
    /// 相机高度
    private let contentHeight = !QiPhoneX ? 378.fit : 418.fit
    
    weak var delegate:CameraViewControllerDelegate?
    
    //TODO: 扫描动画的图片
    lazy var animationImage = R.image.sw_cerma_line()! as UIImage
    
    public lazy var flashBtn: UIButton = .init(type: .custom)
    
    private var torchMode:TorchMode = .off {
        didSet{
            guard let captureDevice = captureDevice,
                  captureDevice.hasFlash else {
                return
            }
            guard captureDevice.isTorchModeSupported(torchMode.captureTorchMode) else{
                return
            }
            
            do {
                try captureDevice.lockForConfiguration()
                captureDevice.torchMode = torchMode.captureTorchMode
                captureDevice.unlockForConfiguration()
            }catch{}
            
            flashBtn.setImage(torchMode.image, for: .normal)
        }
    }
    
    /// `AVCaptureMetadataOutput` metadata object types.
    var avmetadata = [AVMetadataObject.ObjectType]()
    
    // MARK: - Video
    
    /// Video preview layer.
    @MainActor
    private var videoPreviewLayer: AVCaptureVideoPreviewLayer?
    /// Video capture device. This may be nil when running in Simulator.
    private lazy var captureDevice: AVCaptureDevice? = {
        
        guard let captureDevice = AVCaptureDevice.default(for: .video) else { return nil }
        
        do {
            // 获取独占配置锁
            try captureDevice.lockForConfiguration()
            
            // 获取当前设备的 activeFormat
            let activeFormat = captureDevice.activeFormat
            
            // 获取支持的颜色空间
            let supportedColorSpaces = activeFormat.supportedColorSpaces
            
            // 选择一个支持的颜色空间并应用
            if let colorSpace = supportedColorSpaces.first {
                // 设置 activeColorSpace
                captureDevice.activeColorSpace = colorSpace
                debugPrint("Using color space: \(colorSpace)")
            }
            
            // 配置完成后解锁设备
            captureDevice.unlockForConfiguration()
        } catch {
            debugPrint("Error locking device for configuration: \(error)")
        }
        
        // 自动白平衡
        if captureDevice.isWhiteBalanceModeSupported(.continuousAutoWhiteBalance) {
            do {
                try captureDevice.lockForConfiguration()
                captureDevice.whiteBalanceMode = .continuousAutoWhiteBalance
                captureDevice.unlockForConfiguration()
            } catch {}
        }
        // 自动对焦
        if captureDevice.isFocusModeSupported(.continuousAutoFocus) {
            do {
                try captureDevice.lockForConfiguration()
                captureDevice.focusMode = .continuousAutoFocus
                captureDevice.unlockForConfiguration()
            } catch {}
        }
        // 自动曝光
        if captureDevice.isExposureModeSupported(.continuousAutoExposure) {
            do {
                try captureDevice.lockForConfiguration()
                captureDevice.exposureMode = .continuousAutoExposure
                captureDevice.unlockForConfiguration()
            } catch {}
        }
        
        return captureDevice
    }()
    /// Capture session.
    private lazy var captureSession: AVCaptureSession = {
        let session = AVCaptureSession()
        ///不是所有手机都支持颜色空间
        session.automaticallyConfiguresCaptureDeviceForWideColor = false
        return session
    }()
    
    lazy var scanView = SSScanView(frame: CGRect(x: 0, y: 0, width: QWidthScreen-64, height: contentHeight))
    
    lazy var coverView = UIView().then { view in
        view.backgroundColor = UIColor.adapterColor("#000000")
        view.alpha = 0
    }
    
    private var isFrist: Bool = true
    
    //MARK: 创建
    public override func viewDidLoad() {
        super.viewDidLoad()
        scanView.frame = CGRect(x: 0, y: 0, width: QWidthScreen-64, height: contentHeight)
        setupUI()
        startAnimation()
        
    }
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        if captureSession.isRunning == false && !isFrist {
            startAll()
        }
        isFrist = false
    }
    
    /// - 开始动画
    public func startAnimation() {
        scanView.startAnimation()
    }
    /// - 结束动画
    public func stopAnimation() {
        scanView.stopAnimation()
    }
    
    //MARK: - 停止所有
    public func stopAll() {
        stopAnimation()
        stopCapturing()
    }
    
    //MARK: - 开始所有
    public func startAll() {
        startCapturing()
        startAnimation()
    }
}


// MARK: - CustomMethod
extension SSTakeCameraViewController {
    
    func setupUI() {
        
        view.backgroundColor = .black
        
        videoPreviewLayer = AVCaptureVideoPreviewLayer(session: captureSession)
        
        videoPreviewLayer?.videoGravity = .resizeAspectFill
        
        videoPreviewLayer?.frame = CGRect(x: 0, y: 0, width: QWidthScreen - 64, height: contentHeight)
        
        guard let videoPreviewLayer = videoPreviewLayer else {
            return
        }
        
        view.layer.addSublayer(videoPreviewLayer)
        
        view.addSubview(scanView)
        
        setupCamera()
        
        view.addSubview(coverView)
        coverView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
    }
    
    // 设置相机
    func setupCamera() {
        
        setupSessionInput()
        
        setupSessionOutput()
        
    }
    
    //捕获设备输入流
    private func setupSessionInput() {
        
        guard let device = captureDevice else {
            return
        }
        
        do {
            let newInput = try AVCaptureDeviceInput(device: device)
            
            captureSession.beginConfiguration()
            
            if let currentInput = captureSession.inputs.first as? AVCaptureDeviceInput {
                captureSession.removeInput(currentInput)
            }
            
            captureSession.addInput(newInput)
            
            captureSession.commitConfiguration()
            
        } catch {
            delegate?.didReceiveError(error)
        }
        
    }
    
    //捕获元数据输出流
    private func setupSessionOutput() {
        
        let videoDataOutput = AVCaptureVideoDataOutput()
        
        videoDataOutput.setSampleBufferDelegate(self, queue: DispatchQueue.main)
        
        captureSession.addOutput(videoDataOutput)
        
        let output = AVCaptureMetadataOutput()
        
        captureSession.addOutput(output)
        
        output.setMetadataObjectsDelegate(self, queue: DispatchQueue.main)
        
        for type in avmetadata {
            if !output.availableMetadataObjectTypes.contains(type){
                return
            }
        }
        
        output.metadataObjectTypes = avmetadata
        
        videoPreviewLayer?.session = captureSession
        
        view.setNeedsLayout()
    }
    
    
    /// 停止扫描
    func stopCapturing() {
        captureSession.stopRunning()
    }
    
    /// 开始扫描
    func startCapturing() {
        //        if Thread.isMainThread {
        //            DispatchQueue.main.async {
        //                self.captureSession.startRunning()
        //            }
        //        } else {
        captureSession.startRunning()
        //        }
        DispatchQueue.main.async {
            self.coverView.alpha = 1
            UIView.animate(withDuration: 0.01) {
                self.coverView.alpha = 0
            }
        }
        
    }
    
}


// MARK: - AVCaptureMetadataOutputObjectsDelegate
extension SSTakeCameraViewController:AVCaptureMetadataOutputObjectsDelegate{
    
    public func metadataOutput(_ output: AVCaptureMetadataOutput, didOutput metadataObjects: [AVMetadataObject], from connection: AVCaptureConnection) {
        
        stopCapturing()
        
        guard let object = metadataObjects.first as? AVMetadataMachineReadableCodeObject else {
            return
        }
        
        delegate?.didOutput(object.stringValue ?? "", object.type)
        
    }
    
}

// MARK: - AVCaptureVideoDataOutputSampleBufferDelegate
extension SSTakeCameraViewController:AVCaptureVideoDataOutputSampleBufferDelegate{
    
    public func captureOutput(_ output: AVCaptureOutput, didOutput sampleBuffer: CMSampleBuffer, from connection: AVCaptureConnection) {
        
        let metadataDict = CMCopyDictionaryOfAttachments(allocator: nil,target: sampleBuffer, attachmentMode: kCMAttachmentMode_ShouldPropagate)
        
        guard let metadata = metadataDict as? [String:Any],
              let exifMetadata = metadata[kCGImagePropertyExifDictionary as String] as? [String:Any],
              let brightnessValue = exifMetadata[kCGImagePropertyExifBrightnessValue as String] as? Double else{
            return
        }
        
        // 判断光线强弱
        if brightnessValue < -1.0 {
            
            flashBtn.isHidden = false
            
        } else {
            
            if torchMode == .on{
                flashBtn.isHidden = false
            } else {
                flashBtn.isHidden = true
            }
            
        }
        
    }
}



// MARK: - Click
extension SSTakeCameraViewController{
    
    @objc func flashBtnClick(sender:UIButton) {
        torchMode = torchMode.next
    }
    
}
