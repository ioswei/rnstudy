//
//  ThemeImageGroupView.swift
//  SISYPHE
//
//  Created by awl on 2022/5/12.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SnapKit
import Then


enum ThemeImageGroupStyle {
    case little   // 60*47
    case small   //90 * 64
    case middle    //122 * 81
    case list  // 94 * 62
    case theme // 94.fit * 62.fit
    case smallTheme // 80.fit * 53.fit
}

class ThemeImageGroupView: UIView {

    static func viewSize(style: ThemeImageGroupStyle) -> CGSize {
        if style == .small {
            return CGSize(width: 72, height: 90)
        } else if style == .middle {
            return CGSize(width: 93, height: 122)
        } else if style == .list{
            return CGSize(width: 86, height: 94)
        } else if style == .little{
            return CGSize(width: 47, height: 60)
        } else if style == .theme{
            return CGSize(width: 86.fit, height: 94.fit)
        } else if style == .smallTheme{
            return CGSize(width: 73.fit, height: 80.fit)
        }
        return CGSize.zero
    }
    
    init(frame: CGRect, style: ThemeImageGroupStyle) {
        super.init(frame: frame)
        self.style = style
        self.viewLayout()
    }
    required init?(coder: NSCoder) {
        super.init(coder: coder)
    }
    
    var style: ThemeImageGroupStyle = .small
    
    var firstIMG: UIImageView = UIImageView(image: R.image.store_goods_pld()).then { imageView in
        imageView.isUserInteractionEnabled = true
        imageView.cornerRadius = 4.0
        imageView.contentMode = .scaleAspectFill
    }
    
    var secondIMG: UIImageView = UIImageView(image: R.image.store_goods_pld()).then { imageView in
        imageView.isUserInteractionEnabled = true
        imageView.cornerRadius = 4.0
        imageView.contentMode = .scaleAspectFill
    }
    
    var thirdIMG: UIImageView = UIImageView(image: R.image.store_goods_pld()).then { imageView in
        imageView.isUserInteractionEnabled = true
        imageView.cornerRadius = 4.0
        imageView.contentMode = .scaleAspectFill
    }
    
    func viewLayout() {
        self.backgroundColor = .clear
        self.addSubviews([thirdIMG, secondIMG, firstIMG])
        self.addShadow()
    }
    
    func addShadow(){
    
        if self.style == .small {
            self.firstIMG.snp.remakeConstraints { make in
                make.top.left.equalToSuperview()
                make.width.equalTo(64)
                make.height.equalTo(90)
            }

            self.secondIMG.snp.remakeConstraints { make in
                make.right.equalTo(firstIMG.snp.right).offset(4)
                make.width.equalTo(60)
                make.height.equalTo(86)
                make.bottom.equalTo(firstIMG)
            }
            
            self.thirdIMG.snp.remakeConstraints { make in
                make.right.equalTo(secondIMG.snp.right).offset(4)
                make.width.equalTo(56)
                make.height.equalTo(79)
                make.bottom.equalTo(firstIMG)
            }
        } else if self.style == .middle {
            self.firstIMG.snp.remakeConstraints { make in
                make.top.left.equalToSuperview()
                make.width.equalTo(81)
                make.height.equalTo(122)
            }

            self.secondIMG.snp.remakeConstraints { make in
                make.right.equalTo(firstIMG.snp.right).offset(6)
                make.width.equalTo(76)
                make.height.equalTo(114)
                make.bottom.equalTo(firstIMG)
            }
            
            self.thirdIMG.snp.remakeConstraints { make in
                make.right.equalTo(secondIMG.snp.right).offset(4)
                make.width.equalTo(70)
                make.height.equalTo(105)
                make.bottom.equalTo(firstIMG)
            }
        } else if self.style == .list {
            self.firstIMG.snp.remakeConstraints { make in
                make.top.left.equalToSuperview()
                make.width.equalTo(62)
                make.height.equalTo(94)
            }

            self.secondIMG.snp.remakeConstraints { make in
                make.right.equalTo(firstIMG.snp.right).offset(12)
                make.width.equalTo(53)
                make.height.equalTo(85)
                make.bottom.equalTo(firstIMG)
            }
            
            self.thirdIMG.snp.remakeConstraints { make in
                make.right.equalTo(secondIMG.snp.right).offset(12)
                make.width.equalTo(47)
                make.height.equalTo(77)
                make.bottom.equalTo(firstIMG)
            }
        } else if self.style == .little {
            self.firstIMG.snp.remakeConstraints { make in
                make.top.left.equalToSuperview()
                make.width.equalTo(43)
                make.height.equalTo(60)
            }

            self.secondIMG.snp.remakeConstraints { make in
                make.right.equalTo(firstIMG.snp.right).offset(2)
                make.width.equalTo(38)
                make.height.equalTo(55)
                make.bottom.equalTo(firstIMG)
            }
            
            self.thirdIMG.snp.remakeConstraints { make in
                make.right.equalTo(secondIMG.snp.right).offset(2)
                make.width.equalTo(38)
                make.height.equalTo(52)
                make.bottom.equalTo(firstIMG)
            }
        } else if self.style == .theme {
            self.firstIMG.snp.remakeConstraints { make in
                make.top.left.equalToSuperview()
                make.width.equalTo(62.fit)
                make.height.equalTo(94.fit)
            }

            self.secondIMG.snp.remakeConstraints { make in
                make.right.equalTo(firstIMG.snp.right).offset(12.fit)
                make.width.equalTo(53.fit)
                make.height.equalTo(85.fit)
                make.bottom.equalTo(firstIMG)
            }
            
            self.thirdIMG.snp.remakeConstraints { make in
                make.right.equalTo(secondIMG.snp.right).offset(12.fit)
                make.width.equalTo(47.fit)
                make.height.equalTo(77.fit)
                make.bottom.equalTo(firstIMG)
            }
        } else if self.style == .smallTheme {
            self.firstIMG.snp.remakeConstraints { make in
                make.top.left.equalToSuperview()
                make.width.equalTo(53.fit)
                make.height.equalTo(80.fit)
            }

            self.secondIMG.snp.remakeConstraints { make in
                make.right.equalTo(firstIMG.snp.right).offset(10.fit)
                make.width.equalTo(45.fit)
                make.height.equalTo(72.fit)
                make.bottom.equalTo(firstIMG)
            }
            
            self.thirdIMG.snp.remakeConstraints { make in
                make.right.equalTo(secondIMG.snp.right).offset(10.fit)
                make.width.equalTo(38.fit)
                make.height.equalTo(66.fit)
                make.bottom.equalTo(firstIMG)
            }
        }

        self.layoutIfNeeded()
        if style != .theme {
            self.addlayerView()
        }
    }
    
    func addlayerView() {
        let bgLayer1 = CALayer()
        bgLayer1.frame = secondIMG.bounds
        bgLayer1.backgroundColor = UIColor(red: 0, green: 0, blue: 0, alpha: 0.50).cgColor
        secondIMG.layer.addSublayer(bgLayer1)
        
        let thirdBgLayer = CALayer()
        thirdBgLayer.frame = thirdIMG.bounds
        thirdBgLayer.backgroundColor = UIColor(red: 0, green: 0, blue: 0, alpha: 0.60).cgColor
        thirdIMG.layer.addSublayer(thirdBgLayer)
    }
    
    var imageArray = [String]() {
        didSet {
            firstIMG.image = R.image.store_goods_pld()
            secondIMG.image = R.image.store_goods_pld()
            thirdIMG.image = R.image.store_goods_pld()
            for (index, imageString) in imageArray.enumerated() where index < 3 {
                var urlString = imageString
                if urlString.containsChineseCharacters {
                    urlString = urlString.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed) ?? ""
                }
                let url = URL(string: urlString)
                if index == 0 {
                    firstIMG.kf.setImage(with: url, placeholder: R.image.store_goods_pld())
                } else if index == 1 {
                    secondIMG.kf.setImage(with: url, placeholder: R.image.store_goods_pld())
                } else if index == 2 {
                    thirdIMG.kf.setImage(with: url, placeholder: R.image.store_goods_pld())
                }
            }
        }
    }

}
