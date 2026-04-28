//
//  SSScanView.swift
//  SISYPHE
//
//  Created by 张传海 on 2022/12/20.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit


class SSScanView: UIView {

    /// 扫描样式
//    public lazy var scanAnimationStyle = ScanAnimationStyle.default
    
    /// 扫描动画图片高度
    public lazy var sweepHeight:CGFloat = 36
    
    /// 边框线宽度，默认0.2
    public lazy var borderLineWidth:CGFloat = 0.2
    
    /// 边角颜色
    public lazy var cornerColor = UIColor.x088726
    
    /// 边角宽度，默认2.0
    public lazy var cornerWidth:CGFloat = 2.5
    
    /// 扫描区周边颜色的 alpha 值，默认 0.6
    public lazy var backgroundAlpha:CGFloat = 0.6
    
    /// 扫描区的宽度跟屏幕宽度的比
    public lazy var scanBorderWidthRadio:CGFloat = 0.6
    
    /// 扫描区的宽度
    lazy var scanBorderWidth = 219.fit
    
    lazy var scanBorderHeight = 222.fit
    
    /// 扫描区的x值
    lazy var scanBorderX = 47.fit
    
    /// 扫描区的y值
    lazy var scanBorderY = 103.fit
    
    lazy var contentView = UIView(frame: CGRect(x: scanBorderX, y: scanBorderY, width: scanBorderWidth, height:scanBorderHeight))
    
    //扫码动画的图片
    lazy var imageView = UIImageView().then { view in
        view.image = R.image.sw_cerma_line()?.si.imageWithTintColor(color: cornerColor)
    }
    
    /// 扫描动画
    private let animationShared = ScanAnimation()
    
    override public init(frame: CGRect) {
        
        super.init(frame: frame)
        
        /// 扫描区的x值
//        scanBorderX = 0.5 * (1 - scanBorderWidthRadio) * frame.width
        
        /// 扫描区的y值
//        scanBorderY = 0.5 * (frame.height - scanBorderWidth)
        
        backgroundColor = .clear
        
    }
    
    required init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override public func draw(_ rect: CGRect) {
        
        super.draw(rect)
        
        drawScan(rect)
        
        //TODO: 扫描动画的样式
        let rect:CGRect = CGRect(x: 0, y: -(sweepHeight + 20), width: scanBorderWidth, height:sweepHeight)

        contentView.backgroundColor = .clear
        
        contentView.clipsToBounds = true
        
        addSubview(contentView)
        
        animationShared.startWith(rect, contentView, imageView: imageView)
        
    }
    
    deinit {
        //清除动画
        animationShared.clearAnimation()
    }
}


// MARK: - CustomMethod
extension SSScanView{
    
    func startAnimation() {
        animationShared.startAnimation()
    }
    
    func stopAnimation() {
        animationShared.stopAnimation()
    }
    
    /// 绘制扫码效果
    func drawScan(_ rect: CGRect) {
        
        /// 空白区域设置
        UIColor.black.withAlphaComponent(backgroundAlpha).setFill()
        
        UIRectFill(rect)
        
        let context = UIGraphicsGetCurrentContext()
        
        // 获取上下文，并设置混合模式 -> destinationOut
        context?.setBlendMode(.destinationOut)
        
        // 设置空白区
        let bezierPath = UIBezierPath(rect: CGRect(x: scanBorderX + 0.5 * borderLineWidth, y: scanBorderY + 0.5 * borderLineWidth, width: scanBorderWidth - borderLineWidth, height: scanBorderHeight - borderLineWidth))
        
        bezierPath.fill()
        
        // 执行混合模式
        context?.setBlendMode(.normal)
        
        /// 边框设置
        let borderPath = UIBezierPath(rect: CGRect(x: scanBorderX, y: scanBorderY, width: scanBorderWidth, height: scanBorderHeight))
        
        borderPath.lineCapStyle = .butt
        
        borderPath.lineWidth = borderLineWidth
        
        borderPath.stroke()
        
        //角标长度
        let cornerLenght:CGFloat = 20
        
        /// 左上角角标
        let leftTopPath = UIBezierPath()
        
        leftTopPath.lineWidth = cornerWidth
        
        cornerColor.set()
        
        leftTopPath.move(to: CGPoint(x: scanBorderX, y: scanBorderY + cornerLenght))
        
        leftTopPath.addLine(to: CGPoint(x: scanBorderX, y: scanBorderY))
        
        leftTopPath.addLine(to: CGPoint(x: scanBorderX + cornerLenght, y: scanBorderY))
        
        leftTopPath.stroke()
        
        /// 左下角角标
        let leftBottomPath = UIBezierPath()
        
        leftBottomPath.lineWidth = cornerWidth
        
        cornerColor.set()
        
        leftBottomPath.move(to: CGPoint(x: scanBorderX + cornerLenght, y: scanBorderY + scanBorderHeight))
        
        leftBottomPath.addLine(to: CGPoint(x: scanBorderX, y: scanBorderY + scanBorderHeight))
        
        leftBottomPath.addLine(to: CGPoint(x: scanBorderX, y: scanBorderY + scanBorderHeight - cornerLenght))
        
        leftBottomPath.stroke()
        
        /// 右上角小图标
        let rightTopPath = UIBezierPath()
        
        rightTopPath.lineWidth = cornerWidth
        
        cornerColor.set()
        
        rightTopPath.move(to: CGPoint(x: scanBorderX + scanBorderWidth - cornerLenght, y: scanBorderY))
        
        rightTopPath.addLine(to: CGPoint(x: scanBorderX + scanBorderWidth, y: scanBorderY))
        
        rightTopPath.addLine(to: CGPoint(x: scanBorderX + scanBorderWidth, y: scanBorderY + cornerLenght))
        
        rightTopPath.stroke()
        
        /// 右下角小图标
        let rightBottomPath = UIBezierPath()
        
        rightBottomPath.lineWidth = cornerWidth
        
        cornerColor.set()
        
        rightBottomPath.move(to: CGPoint(x: scanBorderX + scanBorderWidth, y: scanBorderY + scanBorderHeight - cornerLenght))
        
        rightBottomPath.addLine(to: CGPoint(x: scanBorderX + scanBorderWidth, y: scanBorderY + scanBorderHeight))
        
        rightBottomPath.addLine(to: CGPoint(x: scanBorderX + scanBorderWidth - cornerLenght, y: scanBorderY + scanBorderHeight))
        
        rightBottomPath.stroke()
        
        
    }
    
}
