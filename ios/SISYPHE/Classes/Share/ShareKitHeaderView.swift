//
//  ShareKitHeaderView.swift
//  SISYPHE
//
//  Created by awl on 2023/3/2.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit


class ShareKitHeaderView: UIView {

    static let height: CGFloat = 76
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = UIColor.white
        self.viewLayout()
    }

    required init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    
    lazy var lineView = UIView().then { view in
        view.backgroundColor = UIColor.adapterColor("#c4c4c4")
    }
    
    lazy var typeLabel = UILabel.label(.sBold(22), textColor: UIColor.adapterColor("#056626"), text: "视频")
    
    lazy var shopImageView = UIImageView().then {
        $0.contentMode = .scaleAspectFit
        $0.clipsToBounds = true
        $0.image = R.image.share_logo()
    }

    
    var typeStr: String = "" {
        didSet {
            typeLabel.text = typeStr
        }
    }
    
    func viewLayout() {

        self.addSubviews([shopImageView, lineView, typeLabel])
        
        
        lineView.snp.makeConstraints { make in
            make.centerY.centerX.equalToSuperview()
            make.width.equalTo(1)
            make.height.equalTo(27)
        }
        
        shopImageView.snp.makeConstraints { make in
            make.width.equalTo(77.5)
            make.height.equalTo(34)
            make.centerY.equalTo(lineView)
            make.right.equalTo(lineView.snp.left).offset(-11)
        }
        
        typeLabel.snp.makeConstraints { make in
            make.left.equalTo(lineView.snp.right).offset(11)
            make.centerY.equalTo(lineView)
        }
        
        
    }

}

class ShareKitQrCodeView: UIView {
    
    static let height: CGFloat = 86
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = UIColor.white
        self.viewLayout()
    }

    required init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    lazy var qrCodeImageView = UIImageView().then {
        $0.contentMode = .scaleAspectFit
        $0.clipsToBounds = true
    }

    
    lazy var lineView = UIView().then { view in
        view.backgroundColor = UIColor.adapterColor("#c4c4c4")
    }
    
    lazy var topLineView = UIView().then { view in
        view.isHidden = true
        view.backgroundColor = UIColor.adapterColor("#EBEBEB")
    }
    
    lazy var tipTopLabel = UILabel.label(.xSemibold(13), textColor: UIColor.black, text: "打开西西弗APP")
    
    lazy var tipBottomLabel = UILabel.label(.xLight(12), textColor: UIColor.adapterColor("#000000", 0.8), text: "发现更多阅历书摘")
    
    lazy var shopImageView = UIImageView().then {
        $0.contentMode = .scaleAspectFit
        $0.clipsToBounds = true
        $0.image = R.image.share_logo()
    }
    
    lazy var logoImageView = UIImageView(image: R.image.calendar_share_logo())
    
    var type: ShareCardType = .article {
        didSet {
            if type == .comment {
                tipBottomLabel.text = "看更多精彩评论"
            } else if type == .bookDigest {
                tipBottomLabel.text = "看更多图书书摘"
            } else if type == .bookComment {
                tipBottomLabel.text = "看更多精彩书评"
            } else if type == .article {
                tipBottomLabel.text = "查看更多书单"
                self.hiddenShopImageView()
            } else if type == .blockbuster {
                tipBottomLabel.text = "查看更多书单"
                self.hiddenShopImageView()
            } else if type == .video {
                tipBottomLabel.text = "发现更多精彩视频"
                self.hiddenShopImageView()
            } else if type == .culturalActivity {
                tipBottomLabel.text = "参加丰富文化活动"
                self.hiddenShopImageView()
            } else if type == .cardCalendarDigest {
                tipBottomLabel.text = "发现线上惜福阅历"
            } else if type == .cardCalendar {
                tipBottomLabel.text = "发现线上惜福阅历"
            } else if type == .cardCalendarComment {
                tipBottomLabel.text = "参与惜福阅历问答"
//            } else if type == .drawingTopic {
//                tipBottomLabel.text = "壁纸"
            } else if type == .goods {
                tipBottomLabel.text = "发现适合你的好书"
            } else if type == .readActivitySingle {
                tipBottomLabel.text = "查看更多活动内容"
            } else if type == .bless {
               tipBottomLabel.text = "发现适合你的好书"
            } else if type == .yearsOnePress {
                tipBottomLabel.text = "30周年精彩活动"
            } else if type == .scienceFiction {
                tipBottomLabel.text = "查看更多专题"
                self.hiddenShopImageView()
            } else if type == .blockbusterDetail {
                tipBottomLabel.text = "发现更多重磅好物"
                topLineView.isHidden = false
            } else if type == .blueLockRank {
                tipBottomLabel.text = "参与主题活动"
            }
        }
    }
    
    func hiddenShopImageView() {
        shopImageView.isHidden = true
        lineView.isHidden = true
        logoImageView.snp.remakeConstraints { make in
            make.left.equalTo(24)
            make.width.height.equalTo(38)
            make.centerY.equalTo(shopImageView)
        }
    }
    
    var shareDateStr: String? {
        didSet {
            
            if var shareDate = shareDateStr, shareDate.count > 0 {
                shareDate =  shareDate.removingPercentEncoding ?? ""
                self.qrCodeImageView.image = UIImage.createQrCodeColor(codeSting: shareDate, color: UIColor.adapterColor("#004F23"))
            } else {
                let qrcodeUrl = QData.cache.string(forKey: QKeys.downurl.rawValue)
                self.qrCodeImageView.image = UIImage.createQrCodeColor(codeSting: qrcodeUrl, color: UIColor.adapterColor("#004F23"))
            }
        }
    }
    
    func viewLayout() {

        self.addSubviews([topLineView, shopImageView, lineView, logoImageView, tipTopLabel, tipBottomLabel, qrCodeImageView])
        topLineView.snp.makeConstraints { make in
            make.left.right.top.equalToSuperview()
            make.height.equalTo(0.5)
            
        }
        shopImageView.snp.makeConstraints { make in
            make.width.equalTo(77.5)
            make.height.equalTo(34)
            make.centerY.equalToSuperview()
            make.left.equalTo(24)
        }
        
        lineView.snp.makeConstraints { make in
            make.left.equalTo(shopImageView.snp.right).offset(16)
            make.width.equalTo(1)
            make.height.equalTo(27)
            make.centerY.equalTo(shopImageView)
        }
        
        logoImageView.snp.makeConstraints { make in
            make.left.equalTo(lineView.snp.right).offset(16)
            make.width.height.equalTo(38)
            make.centerY.equalTo(shopImageView)
        }
        
        tipTopLabel.snp.makeConstraints { make in
            make.left.equalTo(logoImageView.snp.right).offset(9)
            make.top.equalTo(logoImageView).offset(0)
        }
        
        tipBottomLabel.snp.makeConstraints { make in
            make.left.equalTo(tipTopLabel)
            make.bottom.equalTo(logoImageView).offset(0)
        }
        
        qrCodeImageView.snp.makeConstraints { make in
            make.right.equalTo(-24)
            make.width.height.equalTo(40)
            make.centerY.equalTo(shopImageView)
        }
    }
}



class YearsShareKitQrCodeView: UIView {
    
    static let height: CGFloat = 71.fit
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = UIColor.adapterColor("#0F1017")
        self.viewLayout()
    }

    required init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    lazy var qrCodeImageView = UIImageView().then {
        $0.contentMode = .scaleAspectFit
        $0.clipsToBounds = true
    }

    lazy var topLineView = UIView().then { view in
        view.backgroundColor = UIColor.adapterColor("#FEE2BE")
        view.alpha = 0.3
    }
    
    lazy var lineView = UIView().then { view in
        view.backgroundColor = UIColor.adapterColor("#817466")
    }
    
    lazy var tipTopLabel = UILabel.label(.xRegular(10.fit), textColor: UIColor.adapterColor("#817466"), text: "打开西西弗APP")
    
    lazy var tipBottomLabel = UILabel.label(.xRegular(10.fit), textColor: UIColor.adapterColor("#817466"), text: "30周年精彩活动")
    
    lazy var logoImageView = UIImageView().then {
        $0.contentMode = .scaleAspectFit
        $0.clipsToBounds = true
        $0.image = R.image.years_share_logo()
    }
    
    var shareDateStr: String? {
        didSet {
            
            if var shareDate = shareDateStr, shareDate.count > 0 {
                shareDate =  shareDate.removingPercentEncoding ?? ""
                self.qrCodeImageView.image = UIImage.createQrCodeColor(codeSting: shareDate, color: UIColor.adapterColor("#A0907D"), bgColor: UIColor.adapterColor("#0F1017"))
            } else {
                let qrcodeUrl = QData.cache.string(forKey: QKeys.downurl.rawValue)
                self.qrCodeImageView.image = UIImage.createQrCodeColor(codeSting: qrcodeUrl, color: UIColor.adapterColor("#A0907D"), bgColor: UIColor.adapterColor("#0F1017"))
            }
        }
    }
    
    func viewLayout() {

        self.addSubviews([lineView, topLineView, logoImageView, tipTopLabel, tipBottomLabel, qrCodeImageView])
        topLineView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(28.fit)
            make.right.equalToSuperview().inset(28.fit)
            make.top.equalToSuperview()
            make.height.equalTo(0.5)
        }
        
        logoImageView.snp.makeConstraints { make in
            make.width.equalTo(65.fit)
            make.height.equalTo(28.fit)
            make.centerY.equalToSuperview()
            make.left.equalTo(24.fit)
        }
        
        lineView.snp.makeConstraints { make in
            make.left.equalTo(logoImageView.snp.right).offset(10.fit)
            make.width.equalTo(0.5)
            make.height.equalTo(28.fit)
            make.centerY.equalTo(logoImageView)
        }
        
        tipTopLabel.snp.makeConstraints { make in
            make.left.equalTo(lineView.snp.right).offset(10.fit)
            make.top.equalTo(logoImageView).offset(0)
            make.height.equalTo(12.fit)
        }
        
        tipBottomLabel.snp.makeConstraints { make in
            make.left.equalTo(tipTopLabel)
            make.bottom.equalTo(logoImageView).offset(0)
            make.height.equalTo(12.fit)
        }
        
        qrCodeImageView.snp.makeConstraints { make in
            make.right.equalTo(-24.fit)
            make.width.height.equalTo(40.fit)
            make.centerY.equalTo(logoImageView)
        }
    }
}
