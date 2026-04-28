//
//  H5ActivityView.swift
//  SISYPHE
//
//  Created by awl on 2023/4/10.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import Kingfisher
import UIKit


class H5ActivityView: UIView {

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }

    required init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    var viewHight: CGFloat = 0.0
    
    var model: ShareModel = ShareModel() {
        didSet {
            var urlString = model.posterImg ?? ""
            if urlString.containsChineseCharacters {
                urlString = urlString.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed) ?? ""
            }
            if let url = URL(string: urlString) {
                KingfisherManager.shared.retrieveImage(with: url) { result in
                    switch result {
                    case .success(let imageResult):
                        
                        let image = imageResult.image
                        
                        let realWidth = QWidthScreen

                        let realHeight = image.size.height * realWidth / image.size.width
                        self.viewHight = realHeight
                        self.imageView.image = image
//                        self.imageView.snp.updateConstraints { make in
//                            make.height.equalTo(realHeight)
//                            make.width.equalTo(realWidth)
//                            make.bottom.equalTo(self.model.noBottomCode ? 0 : -ShareKitQrCodeView.height)
//                        }
                        
                        self.imageView.snp.remakeConstraints { make in
                            make.left.right.top.equalToSuperview()
                            make.height.equalTo(realHeight)
                            make.width.equalTo(QWidthScreen)
                            make.bottom.equalTo(self.model.noBottomCode ? 0 : -ShareKitQrCodeView.height)
                        }
                        
                        self.qrCodeView.isHidden = self.model.noBottomCode
                        self.refreshLayout()
                    default:
                        break
                    }
                }
            }
            self.qrCodeView.shareDateStr = model.shareUrl
            self.refreshLayout()
        }
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
//        self.imageView.si.roundCorners([.topLeft, .topRight], radius: 8)
    }
    
    func refreshLayout() {
        self.setNeedsLayout()
        self.layoutIfNeeded()
        if !self.model.noBottomCode {
            self.viewHight = self.imageView.frame.maxY + ShareKitQrCodeView.height
        }

    }
    
    func viewLayout() {
        self.addSubviews([self.imageView, self.qrCodeView])
        self.imageView.snp.remakeConstraints { make in
            make.left.right.top.equalToSuperview()
            make.height.equalTo(500)
            make.width.equalTo(QWidthScreen)
            make.bottom.equalTo(-ShareKitQrCodeView.height)
        }
        qrCodeView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(ShareKitQrCodeView.height)
        }
    }
    
    
    lazy var imageView: UIImageView = {
        let coverImageView = UIImageView()
        coverImageView.contentMode = .scaleAspectFill
        return coverImageView
    }()
    
    lazy var qrCodeView = ShareKitQrCodeView().then { codeView in
        codeView.type = .readActivitySingle
    }

}
