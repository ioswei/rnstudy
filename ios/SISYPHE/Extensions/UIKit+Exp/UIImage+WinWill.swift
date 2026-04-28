//
//  UIImageView+WinWill.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/10/22.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import Kingfisher

private let winWillImagesBaseURLPath = "https://fts.sisyphe.cn/resources/winwill/"
private let imageNames = [
    "kingkong_all_winwill",
    "winwill-designer-icon",
    "kingkong_check_winwill",
    "winwill-detail-background",
    "kingkong_dynamic_winwill",
    "winwill-feature-group",
    "kingkong_find_winwill",
    "winwill-feature-inner",
    "kingkong_good_winwill",
    "winwill-introduce-0",
    "kingkong_hot_winwill",
    "winwill-introduce-1",
    "kingkong_life_winwill",
    "winwill-introduce-2",
    "kingkong_new_winwill",
    "winwill-introduce-3",
    "question-share-card",
    "winwill-introduce-4",
    "question-share-top",
    "winwill-introduce-5",
    "theme-header-0",
    "winwill-introduce-background",
    "theme-header-1",
    "winwill-logo",
    "theme-header-2",
    "winwill-question-card",
    "theme-header-3",
    "winwill-question-comment",
    "theme-header-4",
    "winwill-question-number",
    "theme-header-5",
    "winwill-question-quote",
    "theme-header-6",
    "winwill-share-background",
    "theme-header-7",
    "winwill-share-card",
    "theme-header-8",
    "winwill-share-im",
    "theme-header-9",
    "winwill-theme-0",
    "theme-header-background",
    "winwill-theme-1",
    "theme-icon-0",
    "winwill-theme-2",
    "theme-icon-1",
    "winwill-theme-3",
    "theme-icon-2",
    "winwill-theme-4",
    "theme-icon-3",
    "winwill-theme-5",
    "theme-icon-4",
    "winwill-theme-6",
    "theme-icon-5",
    "winwill-theme-7",
    "theme-icon-6",
    "winwill-theme-8",
    "theme-icon-7",
    "winwill-theme-9",
    "theme-icon-8",
    "winwill-top-building",
    "theme-icon-9",
    "winwill_question_bg",
    "winwill-about-0",
    "winwill_question_bottom",
    "winwill-about-1",
    "winwill_question_comment",
    "winwill-about-2",
    "winwill_question_introduction",
    "winwill-about-3",
    "winwill_question_number",
    "winwill-about-4",
    "winwill_question_placeholder",
    "winwill-about",
    "winwill_question_top",
    "winwill-cell-title",
    "winwill_tips_close",
    "winwill-designer-background",
]


extension KingfisherManager {
    func prefetchWinWillImages() {
        let urls = imageNames.compactMap { URL(string: winWillImagesBaseURLPath + $0 + ".png") }
        let prefetcher = ImagePrefetcher(urls: urls) {
            skippedResources, failedResources, completedResources in
            logger.debug("These resources are prefetched: \(completedResources)")
        }
        prefetcher.start()
    }
    
    func prefetchWinWillImages(with names: [String], completion: (([Resource]) -> Void)? = nil) {
        let urls = names.compactMap { URL(string: winWillImagesBaseURLPath + $0 + ".png") }
        let prefetcher = ImagePrefetcher(urls: urls) {
            skippedResources, failedResources, completedResources in
            completion?(completedResources)
            logger.debug("These resources are prefetched: \(completedResources)")
        }
        prefetcher.start()
    }
}

extension UIImageView {
    
    @discardableResult
    func setWinWillImage(_ name: String, completion: ((Result<RetrieveImageResult, KingfisherError>) -> Void)? = nil) -> Self {
        guard let url = URL(string: winWillImagesBaseURLPath + name + ".png") else {
            return self
        }
        kf.setImage(with: url, options: [.transition(.fade(0.1))], completionHandler: completion)
        return self
    }
    
}


extension UIButton {
    
    @discardableResult
    func setBackgroundWinWillImage(_ name: String, for state: UIControl.State, completion: ((Result<RetrieveImageResult, KingfisherError>) -> Void)? = nil) -> Self {
        guard let url = URL(string: winWillImagesBaseURLPath + name + ".png") else {
            return self
        }
        kf.setBackgroundImage(with: url, for: state, options: [.transition(.fade(0.1))], completionHandler: completion)
        return self
    }
    
    @discardableResult
    func setWillWillImage(_ name: String, for state: UIControl.State, completion: ((Result<RetrieveImageResult, KingfisherError>) -> Void)? = nil) -> Self {
        guard let url = URL(string: winWillImagesBaseURLPath + name + ".png") else {
            return self
        }
        kf.setImage(with: url, for: state, options: [.transition(.fade(0.1))], completionHandler: completion)
        return self
    }
}

extension UIColor {
    
    static func getWinwillPatternImage(_ name: String, completion: @escaping (UIColor?) -> Void) {
        KingfisherManager.shared.retrieveImage(with: URL(string: winWillImagesBaseURLPath + name + ".png")!) { result in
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
    
    static func cachedWinWillImage(_ name: String) -> UIImage? {
        return KingfisherManager.shared.cache.retrieveImageInMemoryCache(forKey: winWillImagesBaseURLPath + name + ".png")
    }
    
}
