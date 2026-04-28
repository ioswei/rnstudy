//
//  AnimatedImageView.swift
//  SISYPHE
//
//  Created by blank on 2023/3/30.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import Kingfisher

class IndexAnimatedImageView: UIImageView, CAAnimationDelegate {
    
    /// 是否正在播放
    public var isPlaying: Bool = false
    
    private var completion: ((_ completed: Bool) -> Void)?
    
    private var imageArray: [UIImage] = [UIImage]()
    private var duration: TimeInterval = 0.0
    
    var loadImageUrl:String = "" {
        didSet {
            playLoadImageUrl(false, completion: nil)
        }
    }
    
    var data: Data = Data() {
        didSet {
            self.createImage(gifData: data)
        }
    }
    
    /// 播放次数
    var loopRepeatCount: Float = 1.0
    
    /// 加载gif资源
    /// - Parameter start: 是否自动播放
    /// - Parameter completion: 动画完成回调
    func playLoadImageUrl(_ start: Bool = true, completion:((_ completed: Bool) -> Void)?) {
        if let url = URL(string: loadImageUrl) {
            let imgData = QData.cache.data(forKey: loadImageUrl)
            if imgData != nil {
                self.data = imgData ?? Data()
                if start {
                    self.startAnimate(completion: completion)
                }
            } else {
                
                KingfisherManager.shared.retrieveImage(with: url, options:[.forceRefresh]) { result in
                    switch result {
                    case .success(let imageResult):
                        self.data = imageResult.data() ?? Data()
                        if start {
                            self.startAnimate(completion: completion)
                        }
                        //进行本地缓存
                        QData.cache.set(data: self.data, forKey: self.loadImageUrl)
                    default:
                        
                        break
                    }
                }
                
            }
            
        }
    }
    
    /// 将data图片数据转换成image数组
    private func createImage(gifData: Data?) {
        guard gifData != nil else {
            return
        }
        let gifDataSource: CGImageSource = CGImageSourceCreateWithData(gifData! as CFData, nil)!
        let gifImageCount: NSInteger = CGImageSourceGetCount(gifDataSource)
        
        if gifImageCount == 0 {
            return
        }
        
        var images: [UIImage] = [UIImage]()
        var gifDuration = 0.0
        for index in 0 ... gifImageCount - 1 {
            let imageref: CGImage? = CGImageSourceCreateImageAtIndex(gifDataSource, index, nil)
            let image: UIImage = UIImage(cgImage: imageref!, scale: UIScreen.main.scale, orientation: UIImage.Orientation.up)
            if gifImageCount == 1 {
                gifDuration = .infinity
            } else {
                // Get current animated GIF frame duration
                gifDuration += GIFAnimatedImage.getFrameDuration(from: gifDataSource, at: index)
            }
            images.append(image)
        }
        self.imageArray = images
        self.duration = gifDuration
        animationImages = self.imageArray
    }
    
    /// 获取时长
    private func getFrameDuration(from imageSource: CGImageSource, at index: Int) -> TimeInterval {
        guard let properties = CGImageSourceCopyPropertiesAtIndex(imageSource, index, nil)
                as? [String: Any] else { return 0.0 }
        
        let gifInfo = properties[kCGImagePropertyGIFDictionary as String] as? [String: Any]
        return getFrameDuration(from: gifInfo)
    }
    
    private func getFrameDuration(from gifInfo: [String: Any]?) -> TimeInterval {
        let defaultFrameDuration = 0.1
        guard let gifInfo = gifInfo else { return defaultFrameDuration }
        
        let unclampedDelayTime = gifInfo[kCGImagePropertyGIFUnclampedDelayTime as String] as? NSNumber
        let delayTime = gifInfo[kCGImagePropertyGIFDelayTime as String] as? NSNumber
        let duration = unclampedDelayTime ?? delayTime
        
        guard let frameDuration = duration else { return defaultFrameDuration }
        return frameDuration.doubleValue > 0.011 ? frameDuration.doubleValue : defaultFrameDuration
    }
    
    func startAnimate(completion: ((_ completed: Bool) -> Void)?) {
        isPlaying = true
        self.completion = completion
        if let animationImages = animationImages {
            if imageArray.count > 0 {
                image = imageArray.last
            }
            let cgImages = animationImages.map({ $0.cgImage as AnyObject })
            let animation = CAKeyframeAnimation(keyPath: "contents")
            animation.values = cgImages
            animation.repeatCount = loopRepeatCount
            animation.duration = self.duration
            animation.delegate = self
            
            layer.add(animation, forKey: nil)
        } else {
            isPlaying = false
            self.completion?(false)
        }
    }
    
    /// 取消动画
    func stopAnimate() {
        layer.removeAllAnimations()
        isPlaying = false
        completion?(false)
    }
    
    internal func animationDidStop(_ anim: CAAnimation, finished flag: Bool) {
        isPlaying = false
        completion?(flag)
    }
    
}
