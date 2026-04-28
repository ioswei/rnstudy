//
//  NotesMainShareView.swift
//  SISYPHE
//
//  Created by awl on 2023/12/28.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//  盗墓笔记活动主页面分享

import UIKit


class NotesMainShareView: UIView {
    
    static let height: CGFloat = 812.fit
    
    // MARK: - Setter
    var shareModel: ShareModel = ShareModel() {
        didSet {
            self.shareDateStr = shareModel.shareUrl ?? ""
        }
    }
    
    var shareDateStr: String? {
        didSet {
            if var shareDate = shareDateStr, shareDate.count > 0 {
                shareDate =  shareDate.removingPercentEncoding ?? ""
                self.qrCodeImageView.image = UIImage.createQrCodeColor(codeSting: shareDate, color: UIColor.adapterColor("#FAF8CE"), bgColor: UIColor.clear)
            } else {
                let qrcodeUrl = QData.cache.string(forKey: QKeys.downurl.rawValue)
                self.qrCodeImageView.image = UIImage.createQrCodeColor(codeSting: qrcodeUrl, color: UIColor.adapterColor("#FAF8CE"), bgColor: UIColor.clear)
            }
        }
    }
    
    // MARK: - Lifecycle
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = UIColor.adapterColor("#B94324")
        
        addSubview(bgImageView)
        bgImageView.snp.makeConstraints { (make) in
            make.left.top.right.equalToSuperview()
            make.height.equalTo(812.fit)
        }
        
        bgImageView.addSubview(qrCodeImageView)
        qrCodeImageView.snp.makeConstraints { make in
            make.right.equalTo(-24.fit)
            make.width.height.equalTo(50.fit)
            make.bottom.equalTo(-12.fit)
        }
    }
    
    required init?(coder aDecoder: NSCoder) {
        super.init(coder: aDecoder)
    }
    
    // MARK: - Getter
    lazy var bgImageView = UIImageView(ossImageName: "notes_main_bg")
    
    lazy var qrCodeImageView = UIImageView().then {
        $0.contentMode = .scaleAspectFit
        $0.clipsToBounds = true
    }


}
