//
//  QImageBrowseView.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/8.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import Kingfisher
import protocol RxSwift.ReactiveCompatible
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QHeightStatus
import UIKit

import ImageSlideshow

class QImageBrowseView: UIView {
    /// 显示图片
    class func show(images: [Any],
                    leftAttr: (title: String?, icon: UIImage?)? = nil,
                    rightAttr: (title: String?, icon: UIImage?)? = nil,
                    changeAction: Function? = nil,
                    index: Int = 0,
                    rightBtnHidden: Bool = false)
    {
        var sources: [InputSource] = []
        for item in images {
            if let image = item as? UIImage {
                sources.append(ImageSource(image: image))
            } else if let image = item as? String {
                sources.append(KingfisherSource(urlString: image)!)
            }
        }
        if sources.count > 0 {
            let vc = FullScreenSlideshowViewController()
            vc.initialPage = index
            vc.slideshow.setImageInputs(sources)
            vc.slideshow.setCurrentPage(index, animated: false)
            vc.modalPresentationStyle = .fullScreen
            let currentVC = QImageBrowseView.getCurrentVC()!
            currentVC.present(vc, animated: true, completion: nil)
            vc.closeButtonFrame = CGRect(x: 0, y: QHeightStatus, width: 90, height: 44)
            vc.closeButton.contentHorizontalAlignment = .left
            vc.closeButton.imageEdgeInsets = UIEdgeInsets(top: 0, left: 12.fit, bottom: 0, right: 0)
            if let title = leftAttr?.title {
                vc.closeButton.setTitle(title, for: .normal)
            }
            if let icon = leftAttr?.icon {
                vc.closeButton.setImage(icon, for: .normal)
            }
            vc.closeButton.setTitleColor(UIColor.xWhite(0.9), for: .normal)
            vc.closeButton.titleLabel?.font = UIFont.xMedium(17)
            vc.closeButton.titleEdgeInsets = UIEdgeInsets(top: 0, left: 15.fit, bottom: 0, right: 0)
            
            if images.count == 1 && rightBtnHidden == false {
                let rightButton = UIButton()
                if let title = rightAttr?.title {
                    rightButton.setTitle(title, for: .normal)
                }
                if let icon = rightAttr?.icon {
                    rightButton.setImage(icon, for: .normal)
                }
                rightButton.setTitle(R.string.localizable.avatorChangeTitle(), for: .normal)
                rightButton.setTitleColor(UIColor.xWhite(0.9), for: .normal)
                rightButton.titleLabel?.font = UIFont.xMedium(17)
                rightButton.setTitleColor(UIColor.xWhite(0.9), for: .normal)
                rightButton.contentHorizontalAlignment = .left
                rightButton.titleLabel?.font = UIFont.xMedium(17)
                
                vc.view.addSubview(rightButton)
                rightButton.snp.makeConstraints { make in
                    make.right.equalTo(0)
                    make.height.equalTo(44)
                    make.top.equalTo(QHeightStatus)
                    make.width.equalTo(54)
                }
                
                rightButton.rx.tap.subscribe(onNext: { _ in
                    changeAction?()
                    vc.dismiss(animated: false)
                }).disposed(by: vc.rx.disposeBag)
            }
        }
    }
}
