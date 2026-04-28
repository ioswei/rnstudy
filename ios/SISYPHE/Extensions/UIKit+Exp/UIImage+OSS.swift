//
//  UIImageView+Extensions.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/10/24.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import Kingfisher
import SiSYPHEBase

private let ossImagesBaseURLPath = "https://fts.sisyphe.cn/resources/image/"

extension UIImageView {
    
    convenience init(ossImageName: String) {
        self.init()
        si.setOSSImage(ossImageName)
    }
    
    
}

extension SIWrapper where Base: UIImageView {
    func setOSSImage(_ name: String) {
        let url = URL(string: ossImagesBaseURLPath + name + ".png")
        base.kf.setImage(with: url)
    }
    
    func setOSSImage(_ name: String, completionHandler: ((Result<RetrieveImageResult, KingfisherError>) -> Void)? = nil) {
        let url = URL(string: ossImagesBaseURLPath + name + ".png")
        base.kf.setImage(with: url, completionHandler: completionHandler)
    }
    
    func setOSSImage(_ name: String, options: KingfisherOptionsInfo? = nil, completionHandler: ((Result<RetrieveImageResult, KingfisherError>) -> Void)? = nil) {
        let url = URL(string: ossImagesBaseURLPath + name + ".png")
        base.kf.setImage(with: url, options: options, completionHandler: completionHandler)
    }
}

extension SIWrapper where Base: UIButton {
    func setOSSImage(_ name: String, for state: UIControl.State) {
        let url = URL(string: ossImagesBaseURLPath + name + ".png")
        base.kf.setImage(with: url, for: state)
    }
}

extension UIColor {
    
    static func getOSSPatternImage(_ name: String, completion: @escaping (UIColor?) -> Void) {
        KingfisherManager.shared.retrieveImage(with: URL(string: ossImagesBaseURLPath + name + ".png")!) { result in
            switch result {
            case .success(let value):
                let patternImage = UIColor(patternImage: value.image)
                completion(patternImage)
            case .failure:
                completion(nil)
            }
        }
    }
}


extension UIImage {
    
    static func cachedOSSImage(_ name: String) -> UIImage? {
        return KingfisherManager.shared.cache.retrieveImageInMemoryCache(forKey: ossImagesBaseURLPath + name + ".png")
    }
    
}
