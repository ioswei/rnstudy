//
//  AddImageView.swift
//  GueturePart
//
//  Created by awl on 2023/4/28.
//  Copyright © 2023 king. All rights reserved.
//

import typealias SiSYPHEBase.FunctionParam
import class SiSYPHEBase.DebugLogTool
import let SiSYPHEBase.QHeightScreen
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import Kingfisher
import Foundation
import UIKit
import SnapKit
import Then


class RotationImageView: UIView, UIGestureRecognizerDelegate {
    /** 旋转缩放参考点 */ //参考点默认为视图中心，point值为中心点比例
    var originalPoint: CGPoint = CGPoint(x: 0.5, y: 0.5)
    /** 视图初始化宽高 */
    lazy var originalWidth: CGFloat = self.frame.size.width
    lazy var originalHeight: CGFloat = self.frame.size.height
    
    let kZoomScale: CGFloat = 4.0 //落位信息显示边界
    let kbeginEnlargeScale: CGFloat = 1.2 //初始放大边界 //共2种状态,一种初始,一种放大状态(1.2) //初始值:canvasWidth
    let kMaximumZoomScale: CGFloat = 5
    let kMinimumZoomScale: CGFloat = 1
    var posionModel = MapPositionDTO()
    lazy var propsLblArray: [UILabel] = []
    lazy var zonesLblArray: [UILabel] = []
    lazy var group: DispatchGroup =  DispatchGroup()
    var toolBarStyle: StoreToolBarStyle = .conventional
    let kminCircleW: CGFloat = 12
    let kmaxCircleW: CGFloat = 16
    var lastScale: CGFloat = 1.0 {
        didSet {
            self.checkRecoveryBtnState()
        }
    }
    var lastRotation: CGFloat = 0 {
        didSet {
            self.checkRecoveryBtnState()
        }
    }
    
    lazy var findBookType: FindBookContentShowType = .mainType
    
    lazy var showType: FindPopShowType = .popMid
    
    func checkRecoveryBtnState() {
        
        if lastScale == 1.2 && abs(lastRotation) == 0.0 {
            recoveryBlcok?(true)
        } else if lastScale > 1.01 || abs(lastRotation) > 0.1 {
            recoveryBlcok?(false)
        } else {
            recoveryBlcok?(true)
        }
    }
    
    var recoveryIsHideenStatus: Bool {
        
        if lastScale == 1.2 && abs(lastRotation) == 0.0 {
            return true
        } else if lastScale > 1.01 || abs(lastRotation) > 0.1 {
            return false
        } else {
            return true
        }
        
    }
    
    var recoveryBlcok: FunctionParam?
    override init(frame: CGRect) {
        super.init(frame: frame)
        createSubview()
    }
    
    required init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    lazy var model = VSMapModel() {
        didSet {
            if let url = URL(string: model.imgUrl) {
                group.enter()
                KingfisherManager.shared.retrieveImage(with: url) { result in
                    switch result {
                    case .success(let imageResult):
                        self.setupNetContentImageView(image: imageResult.image)
                        self.group.leave()
                        self.adaptModel()
                        
                        if self.findBookType != .bookInfoType {
                            self.handlyRecovery()
                            self.handlyEnlarge()
                        }
                        
                    default:
                        break
                    }
                }
            }
        }
    }
    // MARK: - === 开放外部方法 ===
    
    func calculaCentre() -> CGPoint {
        if self.findBookType == .mainType {
            return CGPoint(x: QWidthScreen / 2, y: (QHeightScreen - FindBookContentManageView.kMapHomeBottom) / 2)
        } else if self.findBookType == .bookInfoType {
            if self.showType == .popMid {
                return CGPoint(x: QWidthScreen / 2, y: (QHeightScreen - FindBookContentManageView.kMidNoBookH) / 2)
            } else if self.showType == .popMin {
                return CGPoint(x: QWidthScreen / 2, y: (QHeightScreen - FindBookContentManageView.kMinBookInfoH) / 2)
            } else {
                return CGPoint(x: QWidthScreen / 2, y: (QHeightScreen - FindBookContentManageView.kMinBookInfoH) / 2)
            }
            
        } else { //search type
            return CGPoint(x: QWidthScreen / 2, y: (QHeightScreen - FindBookContentManageView.kMinBookInfoH) / 2)
        }
        
    }
    
    /// 视图恢复默认
    func handlyRecovery() {
        
        self.transform = .identity
        locationView.transform = .identity
        pinNoneIMG.transform = .identity
        for propsLbl in self.propsLblArray {
            propsLbl.isHidden = true
            propsLbl.transform = .identity
        }
        
        lastScale = 1.0
        lastRotation = 0.0
        
        center = self.calculaCentre()
        imageView.center = self.calculaCentre()
        
    }
    
    func handlyValueRestore() {
        lastScale = 1.0
        lastRotation = 0.0
    }
    
    /// 地图主动放大(初始值->放大状态)
    func handlyEnlarge() {
        
        DispatchQueue.main.asyncAfter(deadline: .now() + .milliseconds(200)) {
            UIView.animateKeyframes(withDuration: 0.4, delay: 0, options: [.calculationModeLinear], animations: {
                self.commonEnlargeScale(scale: self.kbeginEnlargeScale)
            })
        }
    }
    
    /// 复原动画(放大状态->初始值)
    func handlyReduce() {
        
        DispatchQueue.main.asyncAfter(deadline: .now() + .milliseconds(100)) {
            UIView.animateKeyframes(withDuration: 0.3, delay: 0, options: [.calculationModeLinear], animations: {
                self.handlyRecovery()
            })
        }
    }
    
    func commonEnlargeScale(scale: CGFloat) {
        
        let caluteScale = scale / self.lastScale
        self.lastScale = scale
        self.transform = self.transform.scaledBy(x: caluteScale, y: caluteScale)
        self.handlySubTransform(scale: caluteScale)
        self.recoveryBlcok?(true) //隐藏恢复按钮
        
        center = self.calculaCentre()
        imageView.center = self.calculaCentre()
        
    }
    
    // MARK: - === 方法 ===
    func createSubview() {
        addSubview(imageView)
        imageView.addSubview(locationView)
        locationView.addSubview(locationTextView)
        imageView.addSubview(pinNoneIMG)
        
        pinNoneIMG.snp.makeConstraints { make in
            make.center.equalToSuperview()
            make.width.equalTo(172)
            make.height.equalTo(92)
        }
    }
    
    func setLocationPosition(centreX: Double, centreY: Double, codeStr: String) {
        
        locationLbl.text = codeStr
        tipLbl.text = "图书在这个位置"
        if codeStr.contains("不二生活") || codeStr.contains("童心宇宙") {
            lineView.backgroundColor = UIColor.adapterColor("#E79522")
            minCircle.backgroundColor = lineView.backgroundColor
            minContentView.backgroundColor = lineView.backgroundColor
            if codeStr.contains("不二生活") {
                tipLbl.text = "商品在这个位置"
            }
        }
        
        locationView.snp.remakeConstraints { make in
            make.width.height.equalTo(kmaxCircleW)
            make.centerX.equalTo(centreX)
            make.centerY.equalTo(centreY)
        }
        
        locationTextView.snp.remakeConstraints { make in
            make.width.equalTo(100+4)
            make.height.equalTo(76)
            make.centerX.equalTo(locationView)
            make.centerY.equalTo(locationView).offset(-44)
        }
        
        locationTextView.layoutIfNeeded()
        locationView.layoutIfNeeded()
        
        locationView.isHidden = true
        locationTextView.isHidden = true
        
        
        //先缩小的0.1
        locationView.transform = self.locationView.transform.scaledBy(x: 0.1, y: 0.1)
        locationView.isHidden = false
        
        UIView.animateKeyframes(withDuration: 0.3, delay: 0, options: [.calculationModeLinear], animations: {
            
            self.correctUI(view: self.locationView)
            
        }) { (_) in
            
            self.locationTextView.transform = CGAffineTransform(scaleX: 0.001, y: 0.001)
            self.locationTextView.isHidden = false
            
            UIView.animateKeyframes(withDuration: 0.3, delay: 0, options: [.calculationModeLinear], animations: {
                self.locationTextView.transform = CGAffineTransform.identity
            })
            
        }
        
    }
    
    func handlyPinUITransform() {
        self.pinNoneIMG.transform = CGAffineTransform(scaleX: 0.001, y: 0.001)
        UIView.animateKeyframes(withDuration: 0.3, delay: 0, options: [.calculationModeLinear], animations: {
            self.pinNoneIMG.transform = CGAffineTransform.identity
        })
    }
    
    // 当旋转添加图钉或无数据时需要纠偏
    func correctUI(view: UIView) {
        view.transform =  CGAffineTransformMakeScale(1 / self.lastScale, 1 / self.lastScale)//会重置Rotation
        view.transform = view.transform.rotated(by: -self.lastRotation)
    }
    
    func setupNetContentImageView(image: UIImage) {
        DispatchQueue.main.async {
            // 2.计算image实际的frame
            let width = VSMapTool.canvasWidth
            let mapHeight = width / image.size.width * image.size.height
            var originY: CGFloat = 0
            let scrollViewHeight  = UIScreen.main.bounds.height - FindBookContentManageView.kMapHomeBottom
            if mapHeight > scrollViewHeight {
                originY = 0
            } else {
                originY = (scrollViewHeight - mapHeight) * 0.5
            }
            
            self.imageView.frame = CGRect(x: (QWidthScreen - width) / 2, y: originY, width: width, height: mapHeight)
            self.center = self.calculaCentre()
            self.imageView.center = self.calculaCentre()
            self.imageView.image = image
        }
    }
    
    func adaptModel() {
        
        if propsLblArray.count > 0 {
            self.propsLblArray.removeAll()
        }
        if zonesLblArray.count > 0 {
            self.zonesLblArray.removeAll()
        }
        
        for (propsModel) in model.props {
            
            guard let geo = propsModel.geo else { continue }
            
            let textLbl = UILabel.label(
                .xLight(9), textColor: UIColor.adapterColor("#FFFFFF"), text: propsModel.propCode)
            if self.toolBarStyle == .concept {
                textLbl.textColor = .white
            } else {
                textLbl.textColor = .black
            }
            textLbl.isHidden = true
            imageView.insertSubview(textLbl, at: 0)
            let transformTuple = VSMapTool.transform(coordinatesX: geo.coordinates.first ?? 0.0, coordinatesY: geo.coordinates.last ?? 0.0, canvasProportion: model.canvasProportion,canvasWidth: QWidthScreen.double - 16 * 2)
            textLbl.snp.makeConstraints { maker in
                maker.centerX.equalTo(transformTuple.0)
                maker.centerY.equalTo(transformTuple.1)
            }
            propsLblArray.insert(textLbl, at: 0)
        }
        
    }
    
    func addViewGesture() {
        if let superview = superview {
            superview.addGestureRecognizer(panGesture)
            superview.addGestureRecognizer(pinchGesture)
            superview.addGestureRecognizer(rotateGesture)
        } else {
            addGestureRecognizer(panGesture)
            addGestureRecognizer(pinchGesture)
            addGestureRecognizer(rotateGesture)
        }
        
    }
    
    // MARK: - === 手势操作 ===
    @objc func rotateAction(_ rotateGesture: UIRotationGestureRecognizer) {
        
        if self.isHidden == true {
            return
        }
        
        let touchCount = pinchGesture.numberOfTouches
        if touchCount <= 1 {
            return
        }
        let p1 = rotateGesture.location(ofTouch: 0, in: self)
        let p2 = rotateGesture.location(ofTouch: 1, in: self)
        let newCenter = CGPoint(x: (p1.x + p2.x) / 2, y: (p1.y + p2.y) / 2)
        originalPoint = CGPoint(x: newCenter.x / bounds.size.width, y: newCenter.y / bounds.size.height)
        
        var oPoint = convert(getRealOriginalPoint(), to: superview)
        center = oPoint
        
        transform = transform.rotated(by: rotateGesture.rotation)
        self.lastRotation = self.lastRotation + rotateGesture.rotation
        
        locationView.transform = locationView.transform.rotated(by: -rotateGesture.rotation)
        pinNoneIMG.transform = pinNoneIMG.transform.rotated(by: -rotateGesture.rotation)
        
        oPoint = convert(getRealOriginalPoint(), to: superview)
        center = CGPoint(x: center.x + (center.x - oPoint.x), y: center.y + (center.y - oPoint.y))
        
        rotateGesture.rotation = 0
    }
    
    @objc func pinchAction(_ pinchGesture: UIPinchGestureRecognizer) {
        if self.isHidden == true {
            return
        }
        
        let touchCount = pinchGesture.numberOfTouches
        if touchCount <= 1 {
            return
        }
        
        
        if pinchGesture.scale > 1.0 {
            if lastScale >= kMaximumZoomScale {
                return
            }
        }
        if pinchGesture.scale < 1.0 {
            if lastScale <= kMinimumZoomScale {
                return
            }
        }
        
        let scale = pinchGesture.scale
        self.lastScale = self.lastScale * scale
        
        let p1 = pinchGesture.location(ofTouch: 0, in: self)
        let p2 = pinchGesture.location(ofTouch: 1, in: self)
        let newCenter = CGPoint(x: (p1.x + p2.x) / 2, y: (p1.y + p2.y) / 2)
        originalPoint = CGPoint(x: newCenter.x / bounds.size.width, y: newCenter.y / bounds.size.height)
        
        var oPoint = convert(getRealOriginalPoint(), to: superview)
        center = oPoint
        
        transform = transform.scaledBy(x: scale, y: scale)
        oPoint = convert(getRealOriginalPoint(), to: superview)
        center = CGPoint(x: center.x + (center.x - oPoint.x), y: center.y + (center.y - oPoint.y))
        
        self.handlySubTransform(scale: scale)
        // 复原
        pinchGesture.scale = 1
    }
    
    func handlySubTransform(scale: CGFloat) {
        
        // 处理子label
        for propsLbl in self.propsLblArray {
            if lastScale <= kZoomScale {
                propsLbl.isHidden = true
            } else {
                propsLbl.isHidden = false
            }
            propsLbl.transform = propsLbl.transform.scaledBy(x: 1 / scale, y: 1 / scale)
            if posionModel.propCode == propsLbl.text {
                propsLbl.isHidden = true
            }
        }
        self.pinNoneIMG.transform = self.pinNoneIMG.transform.scaledBy(x: 1 / scale, y: 1 / scale)
        //        self.locationTextView.transform = self.locationTextView.transform.scaledBy(x: 1 / scale, y: 1 / scale)
        self.locationView.transform = self.locationView.transform.scaledBy(x: 1 / scale, y: 1 / scale)
    }
    
    @objc func panGestureAction(_ panGesture: UIPanGestureRecognizer) {
        if self.isHidden == true {
            return
        }
        if panGesture.state == .changed {
            let translation = panGesture.translation(in: superview)
            center = CGPoint(x: center.x + translation.x, y: center.y + translation.y)
            DebugLogTool.sprint("后*******\(translation.x)*******\(translation.y)*******\(center)")
            panGesture.setTranslation(.zero, in: superview)
        }
    }
    /** 获取参考点坐标 */
    func getRealOriginalPoint() -> CGPoint {
        return CGPoint(x: bounds.size.width * originalPoint.x, y: bounds.size.height * originalPoint.y)
    }
    
    //MARK: - UIGestureRecognizerDelegate
    /* 同时触发多个手势 */
    func gestureRecognizer(_ gestureRecognizer: UIGestureRecognizer, shouldRecognizeSimultaneouslyWith otherGestureRecognizer: UIGestureRecognizer) -> Bool {
        return true
    }
    
    // MARK: - 属性初始化
    //旋转手势
    lazy var rotateGesture: UIRotationGestureRecognizer = {
        let rotateGesture = UIRotationGestureRecognizer(target: self, action: #selector(rotateAction(_:)))
        rotateGesture.delegate = self
        return rotateGesture
    }()
    
    //捏合手势
    lazy var pinchGesture: UIPinchGestureRecognizer = {
        let pinchGesture = UIPinchGestureRecognizer(target: self, action: #selector(pinchAction(_:)))
        pinchGesture.delegate = self
        return pinchGesture
    }()
    
    //平移手势
    lazy var panGesture: UIPanGestureRecognizer = {
        let panGesture = UIPanGestureRecognizer(target: self, action: #selector(panGestureAction(_:)))
        panGesture.delegate = self
        return panGesture
    }()
    
    lazy var imageView = UIImageView().then {
        $0.contentMode = .scaleAspectFill
        $0.clipsToBounds = false
        $0.isUserInteractionEnabled = true
    }
    
    lazy var pinNoneIMG = UIImageView(image: R.image.map_pin_none()).then { imageView in
        imageView.isUserInteractionEnabled = true
        imageView.contentMode = .scaleToFill
        imageView.isHidden = true
    }
    
    lazy var tipLbl: UILabel = {
        let lable = UILabel.label(UIFont.xSemibold(12), textColor: UIColor.white, text: "图书在这个位置")
        lable.textAlignment = .center
        return lable
    }()
    
    lazy var locationLbl: UILabel = {
        let lable = UILabel.label(UIFont.xSemibold(16), textColor: UIColor.x333333, text: "")
        lable.backgroundColor = UIColor.white
        lable.cornerRadius = 4.0
        lable.textAlignment = .center
        return lable
    }()
    
    lazy var locationView: UIView = {
        let view = UIView()
        view.isHidden = true
        view.backgroundColor = UIColor.clear
        
        let maxCircle = UIView()
        maxCircle.backgroundColor = UIColor.white
        maxCircle.cornerRadius = self.kmaxCircleW / 2
        view.addSubview(maxCircle)
        
        view.addSubview(minCircle)
        
        maxCircle.snp.makeConstraints { make in
            make.centerX.centerY.equalToSuperview()
            make.width.equalTo(kmaxCircleW)
            make.height.equalTo(kmaxCircleW)
        }
        
        minCircle.snp.makeConstraints { make in
            make.centerX.centerY.equalToSuperview()
            make.width.equalTo(kminCircleW)
            make.height.equalTo(kminCircleW)
        }
        return view
    }()
    
    lazy var minCircle: UIView = {
        let minCircle = UIView()
        minCircle.backgroundColor = UIColor.x048726
        minCircle.cornerRadius = self.kminCircleW / 2
        return minCircle
    }()
    
    lazy var minContentView: UIView = {
        let minView = UIView()
        minView.backgroundColor = UIColor.x048726
        minView.cornerRadius = 6.0
        return minView
    }()
    
    lazy var lineView: UIView = {
        let lineView = UIView()
        lineView.backgroundColor = UIColor.x048726
        return lineView
    }()
    
    lazy var locationTextView: UIView = {
        let view = UIView()
        view.isHidden = true
        let maxView = UIView()
        maxView.backgroundColor = UIColor.white
        maxView.cornerRadius = 8.0
        
        view.addSubviews([lineView, maxView, minContentView, tipLbl, locationLbl])
        
        lineView.snp.makeConstraints { make in
            make.bottom.equalToSuperview()
            make.centerX.equalToSuperview()
            make.height.equalTo(30)
            make.width.equalTo(3)
        }
        
        maxView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.height.equalTo(60 + 4)
            make.top.equalToSuperview()
            make.centerX.equalToSuperview()
        }
        
        minContentView.snp.makeConstraints { make in
            make.width.equalTo(100)
            make.height.equalTo(60)
            make.top.equalTo(2)
            make.centerX.equalToSuperview()
        }
        
        tipLbl.snp.makeConstraints { make in
            make.top.equalTo(5 + 3)
            make.centerX.equalToSuperview()
        }
        
        locationLbl.snp.makeConstraints { make in
            make.top.equalTo(tipLbl.snp.bottom).offset(4)
            make.centerX.equalToSuperview()
            make.left.equalTo(minContentView).offset(4)
            make.right.equalTo(minContentView).offset(-4)
            make.height.equalTo(28)
        }
        return view
        
    }()
    
    
}

