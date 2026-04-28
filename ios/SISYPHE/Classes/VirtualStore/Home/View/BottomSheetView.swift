//
//  BottomSheetView.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/12/23.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//  参照JXBottomSheetView改写，原版只有两段，此处改为三段式

import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import UIKit

@objc public enum BottomSheetState: Int, HandyJSONEnum {
    case maxDisplay
    case minDisplay
    case midDisplay
}

@objc public protocol BottomSheetViewDelegate: NSObjectProtocol {
    @objc optional func bottomSheet(bottomSheet: BottomSheetView, willDisplay state: BottomSheetState)
    @objc optional func bottomSheet(bottomSheet: BottomSheetView, didDisplayed state: BottomSheetState)
}

public class BottomSheetView: UIView {
    weak public var delegate: BottomSheetViewDelegate?
    //默认最小内容高度，当contentSize.height更小时，会更新mininumDisplayHeight值
    public var defaultMininumDisplayHeight: CGFloat = 100 {
        didSet {
            mininumDisplayHeight = defaultMininumDisplayHeight
        }
    }
    //默认中间内容高度，当contentSize.height更小时，会更新middleDisplayHeight值
    public var defaultMiddleDisplayHeight: CGFloat = 200 {
        didSet {
            middleDisplayHeight = defaultMiddleDisplayHeight
        }
    }
    //默认最大内容高度，当contentSize.height更小时，会更新MaximumDisplayHeight值
    public var defaultMaximumDisplayHeight: CGFloat = 300 {
        didSet {
            maximumDisplayHeight = defaultMaximumDisplayHeight
        }
    }
    public var displayState: BottomSheetState = .minDisplay
    //1、判断triggerVelocity，大于当前切换方向，直接切换；
    //2、判断triggerDistance：
    //2.1、当超过triggerDistance时，根据结束手势时手指的方向切换状态；
    //2.2、未超过triggerDistance时，恢复状态；
    public var triggerVelocity: CGFloat = 1000  //触发状态切换的滚动速度，points/second
    public var triggerDistance: CGFloat = 50    //滚动多少距离，可以触发展开和收缩状态切换
    var mininumDisplayHeight: CGFloat = 100
    var middleDisplayHeight: CGFloat = 200
    fileprivate var maximumDisplayHeight: CGFloat = 300
    fileprivate var isFirstLayout = true
    var minFrame: CGRect {
        get {
            return CGRect(x: 0, y: self.bounds.size.height - mininumDisplayHeight, width: self.bounds.size.width, height: maximumDisplayHeight)
        }
    }
    fileprivate var midFrame: CGRect {
        get {
            return CGRect(x: 0, y: self.bounds.size.height - middleDisplayHeight, width: self.bounds.size.width, height: maximumDisplayHeight)
        }
    }
    fileprivate var maxFrame: CGRect {
        get {
            return CGRect(x: 0, y: self.bounds.size.height - maximumDisplayHeight, width: self.bounds.size.width, height: maximumDisplayHeight)
        }
    }
    fileprivate var lastContentSize: CGSize?
    
    var contentView: UIScrollView
    
    public override func willMove(toSuperview newSuperview: UIView?) {
        super.willMove(toSuperview: newSuperview)
        
        if newSuperview == nil {
            contentView.removeObserver(self, forKeyPath: "contentSize")
        }
    }
    
    public override func point(inside point: CGPoint, with event: UIEvent?) -> Bool {
        return contentView.frame.contains(point)
    }
    
    public init(contentView: UIScrollView) {
        self.contentView = contentView
        super.init(frame: CGRect.zero)
        
        clipsToBounds = true
        backgroundColor = .clear
        
        contentView.bounces = false
        if let tableView = contentView as? UITableView {
            tableView.estimatedRowHeight = 0
        }
        addSubview(contentView)
        contentView.addObserver(self, forKeyPath: "contentSize", options: NSKeyValueObservingOptions.new, context: nil)
        
        let panGesture = UIPanGestureRecognizer(target: self, action: #selector(processPan(gesture:)))
        panGesture.delegate = self
        contentView.addGestureRecognizer(panGesture)
    }
    
    required public init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override public func layoutSubviews() {
        super.layoutSubviews()
        
        if isFirstLayout {
            isFirstLayout = false
            if displayState == .minDisplay {
                contentView.frame = minFrame
            } else if displayState == .midDisplay {
                contentView.frame = midFrame
            } else {
                contentView.frame = maxFrame
            }
        }
    }
    
    @objc fileprivate func processPan(gesture: UIPanGestureRecognizer) {
        if mininumDisplayHeight == maximumDisplayHeight {
            return
        }
        switch gesture.state {
        case .changed:
            var canMoveFrame = false
            if displayState == .minDisplay {
                canMoveFrame = true
            } else if displayState == .midDisplay {
                canMoveFrame = true
            } else {
                if contentView.frame.origin.y > maxFrame.origin.y || contentView.contentOffset.y <= 0 {
                    canMoveFrame = true
                }
            }
            if canMoveFrame {
                let point = gesture.translation(in: contentView)
                var frame = contentView.frame
                frame.origin.y += point.y
                frame.origin.y = max(frame.origin.y, maxFrame.origin.y)
                frame.origin.y = min(frame.origin.y, minFrame.origin.y)
                contentView.frame = frame
            }
            gesture.setTranslation(CGPoint.zero, in: contentView)
            if displayState == .minDisplay {
                if contentView.frame.origin.y <= maxFrame.origin.y {
                    delegate?.bottomSheet?(bottomSheet: self, willDisplay: .midDisplay)
                    displayState = .midDisplay
                    delegate?.bottomSheet?(bottomSheet: self, didDisplayed: .midDisplay)
                }
            } else if displayState == .midDisplay {
                if contentView.frame.origin.y <= midFrame.origin.y {
                    delegate?.bottomSheet?(bottomSheet: self, willDisplay: .maxDisplay)
                    displayState = .maxDisplay
                    delegate?.bottomSheet?(bottomSheet: self, didDisplayed: .maxDisplay)
                } else {
                    delegate?.bottomSheet?(bottomSheet: self, willDisplay: .minDisplay)
                    displayState = .minDisplay
                    delegate?.bottomSheet?(bottomSheet: self, didDisplayed: .minDisplay)
                }
            } else {
                if contentView.frame.origin.y >= minFrame.origin.y {
                    delegate?.bottomSheet?(bottomSheet: self, willDisplay: .minDisplay)
                    displayState = .minDisplay
                    delegate?.bottomSheet?(bottomSheet: self, didDisplayed: .minDisplay)
                }
            }
            
            if contentView.frame.origin.y > maxFrame.origin.y ||
                (contentView.frame.origin.y == minFrame.origin.y && contentView.frame.origin.y == maxFrame.origin.y) {
                //当contentView本身还未滚动到最大显示值时，内部的内容不允许滚动。mininumDisplayHeight = MaximumDisplayHeight时也不允许内部内容滚动。
                contentView.setContentOffset(CGPoint.zero, animated: false)
            }
        case .cancelled, .ended, .failed:
            let velocity = gesture.velocity(in: gesture.view)
            if displayState == .minDisplay {
                if velocity.y < -triggerVelocity {
                    displayMid()
                } else if minFrame.origin.y - contentView.frame.origin.y > triggerDistance {
                    if velocity.y <= 0 {
                        //往上滚
                        displayMid()
                    } else {
                        //往下滚
                        displayMin()
                    }
                } else {
                    displayMin()
                }
                contentView.setContentOffset(CGPoint.zero, animated: false)
            } else if displayState == .midDisplay {
                if velocity.y > triggerVelocity && contentView.contentOffset.y <= 0 {
                    displayMid()
                } else if contentView.frame.origin.y - maxFrame.origin.y > triggerDistance {
                    if velocity.y < 0 {
                        //往上滚
                        displayMax()
                    } else {
                        //往下滚
                        displayMin()
                    }
                } else {
                    displayMid()
                }
                contentView.setContentOffset(CGPoint.zero, animated: false)
            } else {
                if velocity.y > triggerVelocity && contentView.contentOffset.y <= 0 {
                    displayMid()
                } else if contentView.frame.origin.y - maxFrame.origin.y > triggerDistance {
                    if velocity.y < 0 {
                        //往上滚
                        displayMax()
                        contentView.setContentOffset(CGPoint.zero, animated: false)
                    }else {
                        //往下滚
                        displayMid()
                    }
                } else {
                    displayMax()
                }
                
            }
        default:
            break
        }
    }
    
    public func displayMax() {
        if contentView.frame == maxFrame {
            return
        }
        delegate?.bottomSheet?(bottomSheet: self, willDisplay: BottomSheetState.maxDisplay)
        UIView.animate(withDuration: 0.25, delay: 0, options: UIView.AnimationOptions.curveEaseOut, animations: {
            self.contentView.frame = self.maxFrame
        }) { (finished) in
            self.displayState = .maxDisplay
            self.delegate?.bottomSheet?(bottomSheet: self, didDisplayed: BottomSheetState.maxDisplay)
        }
    }
    
    public func displayMid() {
        if contentView.frame == midFrame {
            return
        }
        delegate?.bottomSheet?(bottomSheet: self, willDisplay: BottomSheetState.midDisplay)
        UIView.animate(withDuration: 0.25, delay: 0, options: UIView.AnimationOptions.curveEaseOut, animations: {
            self.contentView.frame = self.midFrame
        }) { (finished) in
            self.displayState = .midDisplay
            self.delegate?.bottomSheet?(bottomSheet: self, didDisplayed: BottomSheetState.midDisplay)
        }
    }
    
    public func displayMin() {
        if contentView.frame == minFrame {
            return
        }
        delegate?.bottomSheet?(bottomSheet: self, willDisplay: BottomSheetState.minDisplay)
        UIView.animate(withDuration: 0.25, delay: 0, options: UIView.AnimationOptions.curveEaseOut, animations: {
            self.contentView.frame = self.minFrame
        }) { (finished) in
            self.displayState = .minDisplay
            self.delegate?.bottomSheet?(bottomSheet: self, didDisplayed: BottomSheetState.minDisplay)
        }
    }
    
    public override func observeValue(forKeyPath keyPath: String?, of object: Any?, change: [NSKeyValueChangeKey : Any]?, context: UnsafeMutableRawPointer?) {
        if keyPath == "contentSize" {
            guard let newContentSize = change?[NSKeyValueChangeKey.newKey] as? CGSize else {
                return
            }
            guard newContentSize != lastContentSize else {
                return
            }
            
            if displayState == .maxDisplay {
                contentView.frame = maxFrame
            } else if displayState == .midDisplay {
                contentView.frame = midFrame
            } else {
                contentView.frame = minFrame
            }
            lastContentSize = newContentSize
        }
    }
    
}

extension BottomSheetView: UIGestureRecognizerDelegate {
    public func gestureRecognizer(_ gestureRecognizer: UIGestureRecognizer, shouldRecognizeSimultaneouslyWith otherGestureRecognizer: UIGestureRecognizer) -> Bool {
        return true
    }
}





