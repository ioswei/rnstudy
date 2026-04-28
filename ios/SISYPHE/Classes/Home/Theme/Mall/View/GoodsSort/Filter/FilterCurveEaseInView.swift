//
//  FilterCurveEaseInView.swift
//  SISYPHE
//
//  Created by blank on 2023/3/3.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin
import UIKit


// 类型
enum FilterCurveEaseInViewType {
    case light
    case dark
}

// 箭头位置
enum ArrowPosition {
    /// 底部
    case bottom
    /// 头部
    case top
    /// 左侧
    case left
    /// 右侧
    case right
}

class FilterCurveEaseInView: UIView {
    /// 圆角尺寸
    struct CornerSize {
        var topLeft: CGFloat
        var topRight: CGFloat
        var bottomLeft: CGFloat
        var bottomRight: CGFloat

        init(topLeft: CGFloat, topRight: CGFloat, bottomLeft: CGFloat, bottomRight: CGFloat) {
            self.topLeft = topLeft
            self.topRight = topRight
            self.bottomLeft = bottomLeft
            self.bottomRight = bottomRight
        }
    }

    // MARK: 箭头相关的属性

    /// 箭头位置，默认箭头在顶部
    var arrowPosition: ArrowPosition = .top
    /// 箭头大小，默认(8 12)【箭头高度，箭头宽度】，支持设置为(0, 0)
    var arrowSize: (CGFloat, CGFloat) = (8, 12)
    /// 箭头偏移量，默认0(自动计算默认自动居中)（水平方向箭头，从左边开始计算，垂直方向箭头，则从上边开始计算）
    var arrowOffset: CGFloat = 0

    // MARK: 圆角相关的属性

    /// 圆角值（四个角的圆角一样的话，使用这个值
    var popCornerRadius: CGFloat?
    /// 四个角圆角值
    var cornerSize: CornerSize = CornerSize(topLeft: 8, topRight: 8, bottomLeft: 8, bottomRight: 8)

    // MARK: 带三角的layer相关的属性

    /// 填充颜色，默认白色
    var fillColor: UIColor = .white
    /// 线条颜色，默认透明
    var strokeColor: UIColor = .clear
    /// 线条宽度，默认 1
    var lineWidth: CGFloat = 1

    // MARK: 文本相关的属性

    /// 文本颜色，默认淡灰
    var textColor: UIColor = .x666666 {
        didSet {
            if let contentView = contentView, let view = contentView as? FilterCurveDefaultSortView {
                view.textColor = textColor
            }
        }
    }

    /// 对齐方式，默认居左
    var textAlignment: NSTextAlignment = .center {
        didSet {
            if let contentView = contentView, let view = contentView as? FilterCurveDefaultSortView {
                view.textAlignment = textAlignment
            }
        }
    }

    /// 文本行数，默认多行自适应
    var textNumberOfLines: Int = 0 {
        didSet {
            if let contentView = contentView, let view = contentView as? FilterCurveDefaultSortView {
                view.textNumberOfLines = textNumberOfLines
            }
        }
    }

    /// 文本字体，默认系统12号字体
    var textFont: UIFont = .xRegular(12.fit) {
        didSet {
            if let contentView = contentView, let view = contentView as? FilterCurveDefaultSortView {
                view.textFont = textFont
            }
        }
    }

    // MARK: 阴影相关的属性

    /// 是否需要阴影，默认需要
    var isNeedShadow: Bool = true
    /// 阴影质量，默认1
    var popShadowOpacity: Float = 1
    /// 阴影颜色，默认淡灰
    var popShadowColor: UIColor = UIColor.adapterColor("#7A7A7A", 0.7)
    /// 阴影圆角，默认4
    var popShadowRadius: CGFloat = 4
    /// 阴影偏移量，默认(0, 3.fit)
    var popShadowOffset: CGSize = CGSize(width: 0, height: 0)

    /// 箭头开始的位置，默认0（水平方向箭头，从左边开始计算，垂直方向箭头，则从上边开始计算）
    lazy var arrowStartPosition: CGFloat = CGFloat(arrowOffset)

    /// contentView宽度 默认为120.fit
    static let width: CGFloat = 120.fit

    var contentView: UIView?

    /// contentView 大小
    var contentSize: CGSize = CGSize(width: 0, height: 0)

    /// contentView ponit
    var ponit: CGPoint = CGPoint(x: 0, y: 0)

    var type: FilterCurveEaseInViewType = FilterCurveEaseInViewType.dark

    var isAnimation: Bool = false

    var animationAnchorPoint: CGPoint = CGPoint(x: 0, y: 0)
    
    // MARK: init

    override init(frame: CGRect) {
        super.init(frame: frame)
        translatesAutoresizingMaskIntoConstraints = false
        backgroundColor = .xBlack(0.5)
        addGestureRecognizer(dismissGestureRecognizer)
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    // MARK: show dismiss

    func show() {
        backgroundColor = type == FilterCurveEaseInViewType.dark ? .xBlack(0.5) : .clear
        si.getCurrentVC()?.view.addSubview(self)
        snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }

        containerView.snp.remakeConstraints { make in
            if arrowPosition == .top || arrowPosition == .bottom {
                if ponit.x + contentSize.width > QWidthScreen - kMargin {
                    make.right.equalTo(self).offset(-kMargin)
                } else {
                    make.left.equalTo(self).offset(max(ponit.x - contentSize.width / 2, kMargin))
                }
                if arrowPosition == .top {
                    make.top.equalTo(self.snp.top).offset(ponit.y - arrowSize.1)
                } else if arrowPosition == .bottom {
                    make.bottom.equalTo(self.snp.top).offset(QHeightScreen - ponit.y + arrowSize.1)
                }
                make.size.equalTo(CGSize(width: contentSize.width, height: contentSize.height + arrowSize.1 / 2))
            } else {
                if ponit.y - contentSize.height / 2 - arrowSize.1 / 2 > QHeightScreen - kMargin {
                    make.bottom.equalTo(self).offset(-kMargin)
                } else if ponit.y - contentSize.height / 2 - arrowSize.1 / 2 < kMargin {
                    make.top.equalTo(self).offset(kMargin)
                } else {
                    make.top.equalTo(self).offset(ponit.y - contentSize.height / 2 - arrowSize.1 / 2)
                }
                if arrowPosition == .left {
                    make.left.equalTo(self).offset(ponit.x)
                } else if arrowPosition == .right {
                    make.right.equalTo(self).offset(ponit.x)
                }
                make.size.equalTo(CGSize(width: contentSize.width + arrowSize.0 / 2, height: contentSize.height))
            }
        }

        configShapeLayer()

        guard let contentView = contentView else { return }
        if !containerView.contains(contentView) {
            containerView.addSubview(contentView)
        }

        contentView.snp.remakeConstraints { make in
            if arrowPosition == .top {
                make.bottom.equalTo(containerView)
                make.left.right.equalTo(containerView)
            } else if arrowPosition == .bottom {
                make.top.equalTo(containerView)
                make.left.right.equalTo(containerView)
            } else if arrowPosition == .left {
                make.left.equalTo(arrowSize.0)
                make.top.bottom.right.equalTo(containerView)
            } else if arrowPosition == .right {
                make.right.equalTo(-arrowSize.0)
                make.top.bottom.left.equalTo(containerView)
            }
            make.size.equalTo(contentSize)
        }

        if popCornerRadius == nil {
            // 需要拿到具体bounds，才能画圆角
            layoutIfNeeded()
            contentShapeLayer.removeFromSuperlayer()
            let path = createPathWithRoundedRect(bounds: contentView.bounds, cornerRadii: cornerSize)
            contentShapeLayer.frame = contentView.bounds
            contentShapeLayer.path = path
            contentShapeLayer.fillColor = UIColor.white.cgColor
            contentShapeLayer.strokeColor = UIColor.white.cgColor
            contentView.layer.insertSublayer(contentShapeLayer, at: 0)
            contentView.layer.masksToBounds = true
        } else {
            contentView.layer.cornerRadius = popCornerRadius ?? 0
        }

        if isAnimation {
            containerView.layer.anchorPoint = animationAnchorPoint
            containerView.transform = CGAffineTransform(scaleX: 0.001, y: 0.001)
            UIView.animateKeyframes(withDuration: 0.3, delay: 0, options: [.calculationModeLinear], animations: {
                self.containerView.transform = CGAffineTransform.identity
            })
        } else {
            alpha = 0
            UIView.animate(withDuration: 0.2) {
                self.alpha = 1
            }
        }
        
    }

    @objc func dismiss() {
        if isAnimation {
            UIView.animateKeyframes(withDuration: 0.3, delay: 0, options: [.calculationModeLinear], animations: {
                self.containerView.transform =  CGAffineTransform(scaleX: 0.001, y: 0.001)
            }) { (_) in
                self.removeFromSuperview()
            }
        } else {
            UIView.animate(withDuration: 0.2) {
                self.alpha = 0
            } completion: { [weak self] _ in
                self?.arrowOffset = 0
                self?.removeFromSuperview()
            }
        }
    }

    // MARK: ShapeLayer

    /// 配置 shapeLayer
    func configShapeLayer() {
        // 需要拿到具体bounds，才能画圆角
        layoutIfNeeded()

        if arrowOffset == 0 {
            switch arrowPosition {
            case .top:
                arrowOffset = containerView.convert(ponit, from: self).x - cornerSize.topLeft - cornerSize.topRight
            case .bottom:
                arrowOffset = containerView.convert(ponit, from: self).x - cornerSize.bottomLeft - cornerSize.bottomRight
            case .left:
                arrowOffset = containerView.convert(ponit, from: self).x - cornerSize.topLeft - cornerSize.bottomLeft
            default:
                arrowOffset = containerView.convert(ponit, from: self).x - cornerSize.topRight - cornerSize.bottomRight
            }
        }

        shapeLayer.removeFromSuperlayer()
        if let radius = popCornerRadius {
            cornerSize = CornerSize(topLeft: radius, topRight: radius, bottomLeft: radius, bottomRight: radius)
        }

        var borderBounds = containerView.bounds
        switch arrowPosition {
        case .top, .bottom:
            borderBounds.size.height = borderBounds.size.height - arrowSize.0
        case .left, .right:
            borderBounds.size.width = borderBounds.size.width - arrowSize.0
        }

        let path = fetchPathWithRect(bounds: borderBounds)

        shapeLayer.fillColor = fillColor.cgColor
        shapeLayer.strokeColor = strokeColor.cgColor
        shapeLayer.lineWidth = lineWidth

        shapeLayer.path = path.cgPath

        // 需要阴影的话
        if isNeedShadow {
            shapeLayer.shadowOffset = popShadowOffset
            shapeLayer.shadowColor = popShadowColor.cgColor
            shapeLayer.shadowOpacity = popShadowOpacity
            shapeLayer.shadowRadius = popShadowRadius
        }

        containerView.layer.insertSublayer(shapeLayer, at: 0)
    }

    /// 计算正确的开始箭头偏移值
    /// - Parameters:
    ///   - maxX: 最大x值
    ///   - maxY: 最大y值
    func calculateCorrectArrowStartPosition(maxX: CGFloat, maxY: CGFloat) {
        switch arrowPosition {
        case .bottom:
            if arrowStartPosition > maxX - cornerSize.bottomLeft - cornerSize.bottomRight - arrowSize.1 {
                arrowStartPosition = maxX - cornerSize.bottomLeft - cornerSize.bottomRight - arrowSize.1
            }
        case .top:
            if arrowStartPosition > maxX - cornerSize.topLeft - cornerSize.topRight - arrowSize.1 {
                arrowStartPosition = maxX - cornerSize.topLeft - cornerSize.topRight - arrowSize.1
            }
        case .left:
            if arrowStartPosition > maxY - cornerSize.topLeft - cornerSize.bottomLeft - arrowSize.1 {
                arrowStartPosition = maxY - cornerSize.topLeft - cornerSize.bottomLeft - arrowSize.1
            }
        case .right:
            if arrowStartPosition > maxY - cornerSize.topRight - cornerSize.bottomRight - arrowSize.1 {
                arrowStartPosition = maxY - cornerSize.topRight - cornerSize.bottomRight - arrowSize.1
            }
        }
    }

    /// 根据contentView的bounds及配置属性画出贝泽尔曲线
    /// - Parameters:
    ///   - bounds: contentView的bounds
    ///   - cornerRadii: 圆角
    /// - Returns: path
    func createPathWithRoundedRect(bounds: CGRect, cornerRadii: CornerSize) -> CGPath {
        let minX = bounds.minX
        let minY = bounds.minY
        let maxX = bounds.maxX
        let maxY = bounds.maxY
        // 获取四个圆心
        let topLeftCenterY = minY + cornerRadii.topLeft
        let topLeftCenterX = minX + cornerRadii.topLeft

        let topRightCenterX = maxX - cornerRadii.topRight
        let topRightCenterY = minY + cornerRadii.topRight

        let bottomLeftCenterX = minX + cornerRadii.bottomLeft
        let bottomLeftCenterY = maxY - cornerRadii.bottomLeft

        let bottomRightCenterX = maxX - cornerRadii.bottomRight
        let bottomRightCenterY = maxY - cornerRadii.bottomRight

        // 虽然顺时针参数是YES，在iOS中的UIView中，这里实际是逆时针
        let path: CGMutablePath = CGMutablePath()
        path.addArc(center: CGPoint(x: topLeftCenterX, y: topLeftCenterY), radius: cornerRadii.topLeft, startAngle: CGFloat.pi, endAngle: CGFloat.pi * 3 / 2, clockwise: false)
        path.addArc(center: CGPoint(x: topRightCenterX, y: topRightCenterY), radius: cornerRadii.topRight, startAngle: CGFloat.pi * 3 / 2, endAngle: 0, clockwise: false)
        path.addArc(center: CGPoint(x: bottomRightCenterX, y: bottomRightCenterY), radius: cornerRadii.bottomRight, startAngle: 0, endAngle: CGFloat.pi / 2, clockwise: false)
        path.addArc(center: CGPoint(x: bottomLeftCenterX, y: bottomLeftCenterY), radius: cornerRadii.bottomLeft, startAngle: CGFloat.pi / 2, endAngle: CGFloat.pi, clockwise: false)
        path.closeSubpath()
        return path
    }

    // 根据containerView的bounds及配置属性画出贝泽尔曲线
    /// - Parameter bounds: containerView的bounds
    /// - Returns: 贝泽尔曲线
    func fetchPathWithRect(bounds: CGRect) -> UIBezierPath {
        let minX = bounds.minX + (arrowPosition == .left ? arrowSize.0 : 0)
        let minY = bounds.minY + (arrowPosition == .top ? arrowSize.0 : 0)
        let maxX = bounds.maxX + (arrowPosition == .left ? arrowSize.0 : 0)
        let maxY = bounds.maxY + (arrowPosition == .top ? arrowSize.0 : 0)

        calculateCorrectArrowStartPosition(maxX: maxX, maxY: maxY)

        // 左上圆心
        let topLeftCenterPoint = CGPoint(x: minX + cornerSize.topLeft,
                                         y: minY + cornerSize.topLeft)

        // 左下圆心
        let bottomLeftCenterPoint = CGPoint(x: minX + cornerSize.bottomLeft,
                                            y: maxY - cornerSize.bottomLeft)

        // 右上圆心
        let topRightCenterPoint = CGPoint(x: maxX - cornerSize.topRight,
                                          y: minY + cornerSize.topRight)

        // 右下圆心
        let bottomRightCenterPoint = CGPoint(x: maxX - cornerSize.bottomRight,
                                             y: maxY - cornerSize.bottomRight)

        let path = UIBezierPath()

        path.move(to: CGPoint(x: topLeftCenterPoint.x, y: minY))
        // 左上圆角
        path.addArc(withCenter: CGPoint(x: topLeftCenterPoint.x, y: topLeftCenterPoint.y), radius: cornerSize.topLeft, startAngle: CGFloat.pi / 2 * 3, endAngle: CGFloat.pi, clockwise: false)

        // 左边箭头
        if arrowPosition == .left {
            path.addLine(to: CGPoint(x: minX, y: topLeftCenterPoint.y + arrowStartPosition))
            path.addLine(to: CGPoint(x: minX - arrowSize.0, y: topLeftCenterPoint.y + arrowStartPosition + arrowSize.1 / 2))
            path.addLine(to: CGPoint(x: minX, y: topLeftCenterPoint.y + arrowStartPosition + arrowSize.1))
        }

        path.addLine(to: CGPoint(x: minX, y: bottomLeftCenterPoint.y))
        // 左下圆角
        path.addArc(withCenter: CGPoint(x: bottomLeftCenterPoint.x, y: bottomLeftCenterPoint.y), radius: cornerSize.bottomLeft, startAngle: CGFloat.pi, endAngle: CGFloat.pi / 2, clockwise: false)

        // 底部箭头
        if arrowPosition == .bottom {
            path.addLine(to: CGPoint(x: bottomLeftCenterPoint.x + arrowStartPosition, y: maxY))
            path.addLine(to: CGPoint(x: bottomLeftCenterPoint.x + arrowStartPosition + arrowSize.1 / 2, y: maxY + arrowSize.0))
            path.addLine(to: CGPoint(x: bottomLeftCenterPoint.x + arrowStartPosition + arrowSize.1, y: maxY))
        }

        path.addLine(to: CGPoint(x: bottomRightCenterPoint.x, y: maxY))
        // 右下圆角
        path.addArc(withCenter: CGPoint(x: bottomRightCenterPoint.x, y: bottomRightCenterPoint.y), radius: cornerSize.bottomRight, startAngle: CGFloat.pi / 2, endAngle: 0, clockwise: false)

        // 右侧箭头
        if arrowPosition == .right {
            path.addLine(to: CGPoint(x: maxX, y: topRightCenterPoint.y + arrowStartPosition + arrowSize.1))
            path.addLine(to: CGPoint(x: maxX + arrowSize.0, y: topRightCenterPoint.y + arrowStartPosition + arrowSize.1 / 2))
            path.addLine(to: CGPoint(x: maxX, y: topRightCenterPoint.y + arrowStartPosition))
        }

        path.addLine(to: CGPoint(x: maxX, y: topRightCenterPoint.y))
        // 右上圆角
        path.addArc(withCenter: CGPoint(x: topRightCenterPoint.x, y: topRightCenterPoint.y), radius: cornerSize.topRight, startAngle: 0, endAngle: CGFloat.pi / 2 * 3, clockwise: false)

        // 顶部箭头
        if arrowPosition == .top {
            path.addLine(to: CGPoint(x: arrowStartPosition + bottomLeftCenterPoint.x + arrowSize.1, y: minY))
            path.addLine(to: CGPoint(x: arrowStartPosition + bottomLeftCenterPoint.x + arrowSize.1 / 2, y: minY - arrowSize.0))
            path.addLine(to: CGPoint(x: arrowStartPosition + bottomLeftCenterPoint.x, y: minY))
        }

        path.close()

        return path
    }

    // MARK: lazy

    private lazy var dismissGestureRecognizer: UITapGestureRecognizer = {
        let gestureRecognize = UITapGestureRecognizer(target: self, action: #selector(dismiss))
        gestureRecognize.delegate = self
        return gestureRecognize
    }()

    private lazy var containerView: UIView = {
        let view = UIView()
        view.backgroundColor = .clear
        self.addSubview(view)
        return view
    }()

    private var shapeLayer: CAShapeLayer = CAShapeLayer()

    private var contentShapeLayer: CAShapeLayer = CAShapeLayer()
}

extension FilterCurveEaseInView: UIGestureRecognizerDelegate {
    func gestureRecognizer(_ gestureRecognizer: UIGestureRecognizer, shouldReceive touch: UITouch) -> Bool {
        guard let view = touch.view else { return true }
        if view.isKind(of: UITableView.self) == true || view == contentView || view.isKind(of: UITableViewCell.self) == true || view.superview?.isKind(of: UITableViewCell.self) == true {
            return false
        }
        return true
    }
}
