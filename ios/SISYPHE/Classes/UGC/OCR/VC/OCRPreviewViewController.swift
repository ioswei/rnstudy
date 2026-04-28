//
//  OCRPreviewViewController.swift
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
import let SiSYPHEBase.QNotification
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen

import UIKit


enum PanEdge {
    case none
    case top
    case bottom
    case left
    case right
    case topLeft
    case topRight
    case bottomLeft
    case bottomRight
    case center
}

class OCRPreviewViewController: SBaseViewController {
    
    /// 重新拍照回调
    var rephotoBlock: Function?
    
    /// 图片宽度
    let contentWidth = QWidthScreen - 16.0
    /// 图片高度
    let contentHeight = QHeightScreen - NavBarHeight - 130.fit - 20
    
    /// 拍照图片
    var perviewIamge = UIImage() {
        didSet{
            self.previewImgView.image = perviewIamge
        }
    }
    
    /// 预览视图
    public lazy var previewImgView = UIImageView().then { imgView in
        imgView.backgroundColor = .black
        imgView.clipsToBounds = true
    }
    
    /// 相机内容
    lazy var contentView = UIView().then { view in
        view.backgroundColor = .black
    }
    
    /// 相机区域导航栏
    lazy var navView = UIView().then { view in
        view.backgroundColor = .clear
        
        var backButton = NoHighlightButton().then { button in
            button.setImage(R.image.global_back(), for: .normal)
            button.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] (_) in
                self?.leftAction()
            }).disposed(by: self.rx.disposeBag)
        }
        
        var titleLbl = UILabel().then { label in
            label.text = "选择识别范围"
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
    
    /// 识别
    lazy var takeButton = NoHighlightButton().then { button in
        button.setTitle("识别", for: .normal)
        button.setTitleColor(.black, for: .normal)
        button.backgroundColor = .white
        button.titleLabel?.font = .xMedium(12)
        button.si.viewRadius(26.fit)
        button.si.setEnlargeEdge(top: 16, bottom: 16, left: 16, right: 16)
        button.addTarget(self, action: #selector(takePhoto(_:)), for: .touchUpInside)
    }
    
    /// 识别按钮 外圈
    lazy var gloadView = UIView().then { view in
        view.si.boderColor(.xWhite(0.4), boderWidth: 3)
        view.si.viewRadius(34.fit)
        view.backgroundColor = .clear
    }
    
    /// 重拍按钮
    lazy var photosButton = NoHighlightButton().then { button in
        button.setTitle("重拍", for: .normal)
        button.setTitleColor(.white, for: .normal)
        button.titleLabel?.font = .xRegular(14)
        button.si.setEnlargeEdge(top: 16, bottom: 16, left: 16, right: 16)
        button.addTarget(self, action: #selector(photoPick), for: .touchUpInside)
    }
    
    /// 重置裁剪框
    lazy var lightButton = NoHighlightButton().then { button in
        button.setTitle("重置框选", for: .normal)
        button.setTitleColor(.white, for: .normal)
        button.titleLabel?.font = .xRegular(14)
        button.si.setEnlargeEdge(top: 16, bottom: 16, left: 16, right: 16)
        button.addTarget(self, action: #selector(toggleLight(_:)), for: .touchUpInside)
    }
    
    override var preferredStatusBarStyle: UIStatusBarStyle {
        return .lightContent
    }
    
    //裁剪相关属性
    var containerView: UIView!
    
    var overlay: OCROverlayView = OCROverlayView()
    
    var topConstraint: NSLayoutConstraint!
    var leftConstraint: NSLayoutConstraint!
    var widthConstraint: NSLayoutConstraint!
    var heightConstraint: NSLayoutConstraint!
    
    var startPoint: CGPoint = .zero
    var panEdge: PanEdge = .none
    var startFrame: CGRect = .zero
    
    let maxWidth: CGFloat = 62.fit
    let maxHeight: CGFloat = 23.fit
    var ratioW: CGFloat = 0.0
    var reduceH: CGFloat = 0.0
    
    var panGesture: UIPanGestureRecognizer!
    
    lazy var shapeLayer = CAShapeLayer()
    
    override func viewWillDisappear(_ animated: Bool) {
        super.viewWillDisappear(animated)
        navigationController?.interactivePopGestureRecognizer?.isEnabled = true
    }
    
    override func viewDidAppear(_ animated: Bool) {
        super.viewDidAppear(animated)
        navigationController?.interactivePopGestureRecognizer?.isEnabled = false
        addLouKong()
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        customNavBarView.title = "选择识别范围"
        customNavBarView.tintColor = .white
        customNavBarView.backgroundColor = .black
        view.backgroundColor = .black
        ratioW = (contentWidth-16)/contentWidth
        reduceH = (contentHeight - contentHeight*ratioW)/2.0
        initViews()
        initOverlay()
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
            make.size.equalTo(CGSize(width: 56.fit, height: 32.fit))
        }
        
        lightButton.snp.makeConstraints { make in
            make.centerY.equalTo(takeButton)
            make.left.equalTo(gloadView.snp.right).offset(50.fit)
            make.size.equalTo(CGSize(width: 56.fit, height: 32.fit))
        }
        
        contentView.addSubview(previewImgView)
        previewImgView.snp.makeConstraints { make in
            make.edges.edges.equalTo(UIEdgeInsets(top: reduceH, left: 8, bottom: reduceH, right: 8))
        }
        
//        contentView.addSubview(navView)
//        navView.snp.makeConstraints { make in
//            make.left.top.right.equalToSuperview()
//            make.height.equalTo(56)
//        }
        
    }
    
    //MARK: - 裁剪相关
    func initOverlay() {
        containerView = UIView()
        containerView.backgroundColor = UIColor.black.withAlphaComponent(0.5)
//        contentView.insertSubview(containerView, belowSubview: navView)
//        contentView.insertSubview(overlay, belowSubview: navView)
        contentView.addSubviews([containerView,overlay])
        
        containerView.translatesAutoresizingMaskIntoConstraints = false
        containerView.leadingAnchor.constraint(equalTo: contentView.leadingAnchor).isActive = true
        containerView.topAnchor.constraint(equalTo: contentView.topAnchor).isActive = true
        containerView.bottomAnchor.constraint(equalTo: contentView.bottomAnchor).isActive = true
        containerView.trailingAnchor.constraint(equalTo: contentView.trailingAnchor).isActive = true
        ///初始位置
        overlay.translatesAutoresizingMaskIntoConstraints = false
        topConstraint = overlay.topAnchor.constraint(equalTo: contentView.topAnchor, constant: reduceH)
        topConstraint.isActive = true
        leftConstraint = overlay.leftAnchor.constraint(equalTo: contentView.leftAnchor, constant: 8)
        leftConstraint.isActive = true
        widthConstraint = overlay.widthAnchor.constraint(equalToConstant: contentWidth - 16)
        widthConstraint.isActive = true
        heightConstraint = overlay.heightAnchor.constraint(equalToConstant: contentHeight - 2*reduceH)
        heightConstraint.isActive = true
        
        panGesture = UIPanGestureRecognizer(target: self, action: #selector(handlePanGestureAnction(_:)))
        contentView.addGestureRecognizer(panGesture)
    }

    /// 镂空部分
    func addLouKong() {
        contentView.layoutIfNeeded()
        
        let path = UIBezierPath(rect: containerView.frame)
        let overlayPath = UIBezierPath(rect: overlay.frame)
        path.append(overlayPath)
        
        shapeLayer.path = path.cgPath
        shapeLayer.fillRule = .evenOdd
        containerView.layer.mask = shapeLayer
    }
    
    @objc func handlePanGestureAnction(_ pan: UIPanGestureRecognizer) {
        let point = pan.location(in: contentView)
        switch pan.state {
        case .began:
            startPoint = point
            startFrame = overlay.frame
            panEdge = calculatePanEdge(at: point)
        case .changed:
            updateOverlayFrame(at: point)
            addLouKong()
        default:
            panEdge = .none
        }
    }
    
    func calculatePanEdge(at point: CGPoint) -> PanEdge {
        let frame = overlay.frame.insetBy(dx: -30, dy: -30)
        
        if !CGRectContainsPoint(frame, point) {
            return .none
        }
        
        let cornerSize = CGSize(width: 60, height: 60)
        
        let topLeftRect = CGRect(origin: frame.origin, size: cornerSize)
        if topLeftRect.contains(point) {
            return .topLeft
        }
        
        let topRightRect = CGRect(origin: CGPoint(x: frame.maxX - cornerSize.width, y: frame.minY), size: cornerSize)
        if topRightRect.contains(point) {
            return .topRight
        }
        
        let bottomLeftRect = CGRect(origin: CGPoint(x: frame.minX, y: frame.maxY - cornerSize.height), size: cornerSize)
        if bottomLeftRect.contains(point) {
            return .bottomLeft
        }
        
        let bottomRightRect = CGRect(origin: CGPoint(x: frame.maxX - cornerSize.width, y: frame.maxY - cornerSize.height), size: cornerSize)
        if bottomRightRect.contains(point) {
            return .bottomRight
        }
        
        let topRect = CGRect(origin: frame.origin, size: CGSize(width: frame.width, height: cornerSize.height))
        if topRect.contains(point) {
            return .top
        }
        
        let bottomRect = CGRect(origin: CGPoint(x: frame.minX, y: frame.maxY - cornerSize.height), size: CGSize(width: frame.width, height: cornerSize.height))
        if bottomRect.contains(point) {
            return .bottom
        }
        
        let leftRect = CGRect(origin: frame.origin, size: CGSize(width: cornerSize.width, height: frame.height))
        if leftRect.contains(point) {
            return .left
        }
        
        let rightRect = CGRect(origin: CGPoint(x: frame.maxX - cornerSize.width, y: frame.minY), size: CGSize(width: cornerSize.width, height: frame.height))
        if rightRect.contains(point) {
            return .right
        }
        
        return .center
    }
    
    func updateOverlayFrame(at point: CGPoint) {
        if panEdge == .none { return }
        
        let movedWidth = point.x  - startPoint.x
        let movedHeight = point.y - startPoint.y
        
        switch panEdge {
        case .topLeft:
            leftConstraint.constant =  min(CGRectGetMaxX(startFrame) - maxWidth, max(CGRectGetMinX(startFrame) + movedWidth,0))
            widthConstraint.constant = CGRectGetMaxX(startFrame) - leftConstraint.constant
            
            topConstraint.constant = min(CGRectGetMaxY(startFrame) - maxHeight,max(CGRectGetMinY(startFrame) + movedHeight,0))
            heightConstraint.constant = CGRectGetMaxY(startFrame) - topConstraint.constant
        case .topRight:
            widthConstraint.constant = min(max(CGRectGetWidth(startFrame) + movedWidth,maxWidth),contentWidth - leftConstraint.constant)
            
            topConstraint.constant = min(CGRectGetMaxY(startFrame) - maxHeight,max(CGRectGetMinY(startFrame) + movedHeight,0))
            heightConstraint.constant =  CGRectGetMaxY(startFrame) - topConstraint.constant
            
        case .bottomLeft:
            leftConstraint.constant = min(CGRectGetMaxX(startFrame) - maxWidth,max(CGRectGetMinX(startFrame) + movedWidth,0))
            widthConstraint.constant = CGRectGetMaxX(startFrame) - leftConstraint.constant
            
            heightConstraint.constant = min(contentHeight - CGRectGetMinY(overlay.frame),max(CGRectGetHeight(startFrame) + movedHeight,maxHeight))
            
        case .bottomRight:
            widthConstraint.constant = min(max(CGRectGetWidth(startFrame) + movedWidth,maxWidth),contentWidth - leftConstraint.constant)
            heightConstraint.constant = min(max(CGRectGetHeight(startFrame) + movedHeight,maxHeight),contentHeight - topConstraint.constant)
        
        case .center:
            leftConstraint.constant = min(max(startFrame.origin.x + movedWidth,0),contentWidth - CGRectGetWidth(startFrame))
            topConstraint.constant = min(max(startFrame.origin.y + movedHeight,0),contentHeight - CGRectGetHeight(startFrame))
            
        case .top:
            topConstraint.constant = min(CGRectGetMaxY(startFrame) - maxHeight,max(CGRectGetMinY(startFrame) + movedHeight,0))
            heightConstraint.constant = CGRectGetMaxY(startFrame) - topConstraint.constant
            
        case .left:
            leftConstraint.constant =  min(CGRectGetMaxX(startFrame) - maxWidth, max(CGRectGetMinX(startFrame) + movedWidth,0))
            widthConstraint.constant = CGRectGetMaxX(startFrame) - leftConstraint.constant
            
        case .bottom:
            heightConstraint.constant = min(contentHeight - topConstraint.constant,max(CGRectGetHeight(startFrame) + movedHeight,maxHeight))
            
        case .right:
            widthConstraint.constant = min(max(CGRectGetWidth(startFrame) + movedWidth,maxWidth),contentWidth - leftConstraint.constant)
        case .none:
            print("")
        }
    }
    
    //MARK: - 重置裁剪框
    @objc func toggleLight(_ sender: NoHighlightButton) {
        topConstraint.constant = reduceH
        leftConstraint.constant = 8
        widthConstraint.constant = contentWidth - 16
        heightConstraint.constant = contentHeight - 2*reduceH
        addLouKong()
    }
    
    //MARK: - 识别
    @objc func takePhoto(_ sender: NoHighlightButton) {
        ///裁剪图片
        guard let clipImage = previewImgView.sl_imageByView(in: overlay.frame) else { return }
        if let imageRef = clipImage.cgImage {
            let resultImage = UIImage.init(cgImage: imageRef, scale: UIScreen.main.scale, orientation: .up)
            uploadImgOcr(images: [resultImage])
        }
//        if let imageRef = previewImgView.sl_imageByView(in: previewImgView.frame).cgImage {
//            let range = overlay.convert(overlay.frame, to: previewImgView)
//            let imageRefRect = imageRef.cropping(to: CGRect(x: overlay.frame.x*3.0, y: overlay.frame.y*3.0, width: overlay.frame.width*3.0, height: overlay.frame.height*3.0))
//            if let imageRefRect = imageRefRect {
//        let resultImage = UIImage.init(cgImage: clipImage.cgImage!, scale: UIScreen.main.scale, orientation: .up)
//                uploadImgOcr(images: [resultImage])
//                let vc = OCRScanViewController()
//                vc.previewImgView.image = resultImage
//                QLink.link(vc)
//            }
//        }
    }
    
    func uploadImgOcr(images:[UIImage]) {
        QOCRLoadActivity.share.loading()
        QObsObject.uploadImage(images: images, channel: .ocr) { urlStrings in
            if urlStrings.count > 0 {
                self.leftAction()
                QNotification.post(name: QNotificationKey.ocrShuZhaiText.name, object: urlStrings.joined())
            }
        }
    }
    
    //MARK: - 重拍
    @objc func photoPick(){
        rephotoBlock?()
    }
    
}
