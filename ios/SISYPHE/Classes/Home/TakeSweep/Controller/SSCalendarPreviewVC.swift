//
//  SSCalendarPreviewVC.swift
//  SISYPHE
//
//  Created by awl on 2023/11/28.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import class SiSYPHEBase.DebugLogTool
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QiPhoneX
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUrlRoutes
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

class SSCalendarPreviewVC: SBaseViewController {
    /// 重新拍照回调
    var rephotoBlock: Function?
    
    var isReset = false
    
    /// 图片宽度
    let contentWidth = QWidthScreen - 64.0
    /// 图片高度
    let contentHeight = !QiPhoneX ? 378.fit : 418.fit
    
    let leftMargin: CGFloat = 8.0
    var topMagin: CGFloat = 8.0
    /// 拍照图片
    var perviewIamge = UIImage() {
        didSet {
            self.previewImgView.image = perviewIamge
        }
    }
    
    /// 预览视图
    public lazy var previewImgView = UIImageView().then { imgView in
        imgView.backgroundColor = .black
        imgView.clipsToBounds = true
    }
    
    /// 相机内容
    lazy var contentView = UIView().then { contentView in
        contentView.si.viewRadius(8.fit)
        contentView.si.boderColor(.black, boderWidth: 1.2)
    }
    
    /// 识别
    lazy var takeButton = NoHighlightButton().then { button in
        button.setTitle("识别", for: .normal)
        button.setTitleColor(.white, for: .normal)
        button.backgroundColor = .x046626
        button.titleLabel?.font = .xMedium(12)
        button.si.viewRadius(30.fit)
        button.si.setEnlargeEdge(top: 16, bottom: 16, left: 16, right: 16)
        button.addTarget(self, action: #selector(takePhoto), for: .touchUpInside)
    }
    
    lazy var tipLabel = UILabel.label(.xMedium(14), textColor: UIColor.black, text: "相机请对准阅历页面")
    
    /// 识别按钮 外圈
    lazy var gloadView = UIView().then { view in
        view.si.boderColor(.x046626, boderWidth: 3)
        view.si.viewRadius(34.fit)
        view.backgroundColor = .clear
    }
    
    /// 重拍按钮
    lazy var photosButton = NoHighlightButton().then { button in
        button.setTitle("重拍", for: .normal)
        button.setTitleColor(.black, for: .normal)
        button.titleLabel?.font = .xMedium(14)
        button.si.setEnlargeEdge(top: 16, bottom: 16, left: 16, right: 16)
        button.addTarget(self, action: #selector(photoPick), for: .touchUpInside)
    }
    
    /// 重置裁剪框
    lazy var lightButton = NoHighlightButton().then { button in
        button.setTitle("重置框选", for: .normal)
        button.setTitleColor(.black, for: .normal)
        button.titleLabel?.font = .xMedium(14)
        button.si.setEnlargeEdge(top: 16, bottom: 16, left: 16, right: 16)
        button.addTarget(self, action: #selector(toggleLight(_:)), for: .touchUpInside)
    }
    
    lazy var warnView = SSCalendarWarnView().then { view in
        view.isHidden = true
        view.rx.tap().subscribe(onNext: { [weak self] in
            guard let self = self else { return }
            view.isHidden = true
            self.photoPick()
        }).disposed(by: self.rx.disposeBag)
    }
    
    override var preferredStatusBarStyle: UIStatusBarStyle {
        return .lightContent
    }
    
    // 裁剪相关属性
    var containerView: UIView!
    
    var overlay: OCROverlayView = .init()
    
    var topConstraint: NSLayoutConstraint!
    var leftConstraint: NSLayoutConstraint!
    var widthConstraint: NSLayoutConstraint!
    var heightConstraint: NSLayoutConstraint!
    
    var startPoint: CGPoint = .zero
    var panEdge: PanEdge = .none
    var startFrame: CGRect = .zero
    
    let maxWidth: CGFloat = 62.fit
    let maxHeight: CGFloat = 23.fit
    
    var panGesture: UIPanGestureRecognizer!
    
    lazy var shapeLayer = CAShapeLayer()
    
    override func viewWillDisappear(_ animated: Bool) {
        super.viewWillDisappear(animated)
        navigationController?.interactivePopGestureRecognizer?.isEnabled = true
    }
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        if isReset {
            photoPick()
        }
        if !isReset {
            isReset = true
        }
    }
    
    override func viewDidAppear(_ animated: Bool) {
        super.viewDidAppear(animated)
        navigationController?.interactivePopGestureRecognizer?.isEnabled = false
        addLouKong()
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        customNavBarView.isHidden = true
        
        view.backgroundColor = .white
        initViews()
        initOverlay()
    }
    
    func initViews() {
        view.addSubviews([contentView, tipLabel, takeButton, gloadView, photosButton, lightButton])
        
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
            make.edges.equalToSuperview()
        }
    }
    
    // MARK: - 裁剪相关

    func initOverlay() {
        containerView = UIView()
        containerView.backgroundColor = UIColor.black.withAlphaComponent(0.5)
        contentView.addSubviews([containerView, overlay, warnView])
        
        warnView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        containerView.translatesAutoresizingMaskIntoConstraints = false
        containerView.leadingAnchor.constraint(equalTo: contentView.leadingAnchor).isActive = true
        containerView.topAnchor.constraint(equalTo: contentView.topAnchor).isActive = true
        containerView.bottomAnchor.constraint(equalTo: contentView.bottomAnchor).isActive = true
        containerView.trailingAnchor.constraint(equalTo: contentView.trailingAnchor).isActive = true
        /// 初始位置
        overlay.translatesAutoresizingMaskIntoConstraints = false
        topConstraint = overlay.topAnchor.constraint(equalTo: contentView.topAnchor, constant: topMagin)
        topConstraint.isActive = true
        leftConstraint = overlay.leftAnchor.constraint(equalTo: contentView.leftAnchor, constant: leftMargin)
        leftConstraint.isActive = true
        widthConstraint = overlay.widthAnchor.constraint(equalToConstant: contentWidth - 2*leftMargin)
        widthConstraint.isActive = true
        heightConstraint = overlay.heightAnchor.constraint(equalToConstant: contentHeight - 2*topMagin)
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
        if !warnView.isHidden {
            return
        }
        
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
        
        let movedWidth = point.x - startPoint.x
        let movedHeight = point.y - startPoint.y
        
        switch panEdge {
        case .topLeft:
            leftConstraint.constant = min(CGRectGetMaxX(startFrame) - maxWidth, max(CGRectGetMinX(startFrame) + movedWidth, 0))
            widthConstraint.constant = CGRectGetMaxX(startFrame) - leftConstraint.constant
            
            topConstraint.constant = min(CGRectGetMaxY(startFrame) - maxHeight, max(CGRectGetMinY(startFrame) + movedHeight, 0))
            heightConstraint.constant = CGRectGetMaxY(startFrame) - topConstraint.constant

        case .topRight:
            widthConstraint.constant = min(max(CGRectGetWidth(startFrame) + movedWidth, maxWidth), contentWidth - leftConstraint.constant)
            
            topConstraint.constant = min(CGRectGetMaxY(startFrame) - maxHeight, max(CGRectGetMinY(startFrame) + movedHeight, 0))
            heightConstraint.constant = CGRectGetMaxY(startFrame) - topConstraint.constant
            
        case .bottomLeft:
            leftConstraint.constant = min(CGRectGetMaxX(startFrame) - maxWidth, max(CGRectGetMinX(startFrame) + movedWidth, 0))
            widthConstraint.constant = CGRectGetMaxX(startFrame) - leftConstraint.constant
            
            heightConstraint.constant = min(contentHeight - CGRectGetMinY(overlay.frame), max(CGRectGetHeight(startFrame) + movedHeight, maxHeight))
            
        case .bottomRight:
            widthConstraint.constant = min(max(CGRectGetWidth(startFrame) + movedWidth, maxWidth), contentWidth - leftConstraint.constant)
            heightConstraint.constant = min(max(CGRectGetHeight(startFrame) + movedHeight, maxHeight), contentHeight - topConstraint.constant)
            
        case .center:
            leftConstraint.constant = min(max(startFrame.origin.x + movedWidth, 0), contentWidth - CGRectGetWidth(startFrame))
            topConstraint.constant = min(max(startFrame.origin.y + movedHeight, 0), contentHeight - CGRectGetHeight(startFrame))
            
        case .top:
            topConstraint.constant = min(CGRectGetMaxY(startFrame) - maxHeight, max(CGRectGetMinY(startFrame) + movedHeight, 0))
            heightConstraint.constant = CGRectGetMaxY(startFrame) - topConstraint.constant
            
        case .left:
            leftConstraint.constant = min(CGRectGetMaxX(startFrame) - maxWidth, max(CGRectGetMinX(startFrame) + movedWidth, 0))
            widthConstraint.constant = CGRectGetMaxX(startFrame) - leftConstraint.constant
            
        case .bottom:
            heightConstraint.constant = min(contentHeight - topConstraint.constant, max(CGRectGetHeight(startFrame) + movedHeight, maxHeight))
            
        case .right:
            widthConstraint.constant = min(max(CGRectGetWidth(startFrame) + movedWidth, maxWidth), contentWidth - leftConstraint.constant)

        case .none:
            print("")
        }
    }
    
    // MARK: - 重置裁剪框

    @objc func toggleLight(_ sender: NoHighlightButton) {
        if !warnView.isHidden {
            return
        }
        
        topConstraint.constant = topMagin
        leftConstraint.constant = leftMargin
        widthConstraint.constant = contentWidth - leftMargin*2
        heightConstraint.constant = contentHeight - 2*topMagin
        addLouKong()
    }
    
    // MARK: - 识别

    @objc func takePhoto() {
        if !warnView.isHidden {
            return
        }
        
        /// 裁剪图片
        guard let clipImage = previewImgView.sl_imageByView(in: overlay.frame) else { return }
        if let imageRef = clipImage.cgImage {
            let resultImage = UIImage(cgImage: imageRef, scale: UIScreen.main.scale, orientation: .up)
            uploadImgOcr(images: [resultImage])
        }
    }
    
    func uploadImgOcr(images: [UIImage]) {
        QOCRLoadActivity.share.loading()
        
        QObsObject.uploadImage(images: images, channel: .calendar, resultModel: { [weak self] model in
            guard let self = self else { return }
            
            if let model = model as? CalendarScanModel {
                if model.jumpType == .scan {
                    routeToURL(URLPathMap.routeCherishCalendarVC, ["sweep": "1", "date": model.calendarDate], context: model.calendarType == 1 ? NCCalendarType.norm.rawValue : NCCalendarType.zodiac.rawValue)
                    DebugLogTool.sprint("-----成功了----")
                    
                    /// 埋点
                    Tracker.track(
                        event: QBuryPoint.ScanQueryPopupScanCalendarTabRecognizeButtonClick,
                        properties: ["CalendarDate": model.calendarDate,
                                     "CalendarType": "\(model.calendarType)",
                                     "RecognizeType": "\(model.recognizeType)"]
                    )
                    
                } else if model.jumpType == .current {
                    routeToURL(URLPathMap.routeCherishCalendarVC, ["date": QSign.shared.getSystemTime().si.stringIOS15_4(withFormat: "yyyy-MM-dd")], context: NCCalendarType.norm.rawValue)
                } else if model.jumpType == .error {
                    self.warnView.isHidden = false
                    self.lightButton.alpha = 0.3
                    self.takeButton.alpha = 0.3
                    self.gloadView.alpha = 0.3
                }
            }
            
        }) { _ in
        }
    }
    
    // MARK: - 重拍

    @objc func photoPick() {
        rephotoBlock?()
    }
    
    // 缩放到指定宽度或高度
    func compressImage(_ image: UIImage) -> UIImage? {
        let maxWidthHeight: CGFloat = 800.0
        
        // 检查图像的宽度和高度
        let width = image.size.width
        let height = image.size.height
        
        var newWidth = width
        var newHeight = height
        
        // 如果宽度或高度大于最大值，进行压缩
        if width > maxWidthHeight || height > maxWidthHeight {
            if width > height {
                newWidth = maxWidthHeight
                newHeight = height*(maxWidthHeight / width)
            } else {
                newHeight = maxWidthHeight
                newWidth = width*(maxWidthHeight / height)
            }
        }
        
        // 创建一个图形上下文并绘制压缩后的图像
        UIGraphicsBeginImageContextWithOptions(CGSize(width: newWidth, height: newHeight), true, 1.0)
        image.draw(in: CGRect(x: 0, y: 0, width: newWidth, height: newHeight))
        let newImage = UIGraphicsGetImageFromCurrentImageContext()
        UIGraphicsEndImageContext()
        
        return newImage
    }
}
