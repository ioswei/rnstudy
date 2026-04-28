//
//  YearsPressShareView.swift
//  SISYPHE
//
//  Created by 张传海 on 2023/7/25.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
// 30周年 单个出版社分享海报

import UIKit


class YearsPressShareView: UIView {
    
    static let height: CGFloat = 605.fit + ShareKitQrCodeView.height
    
    // MARK: - Setter
    var shareModel: ShareModel = ShareModel() {
        didSet {
            footerQrView.shareDateStr = shareModel.shareUrl ?? ""
            if let bookParkModel = shareModel.yearsPressShareModel {
//                pressImageView.si.sLoadImageUrlString(path: bookParkModel.pressLogoUrl)
                pressNameLabel.text = bookParkModel.pressName
                countLabel.text = "为你推荐了\(bookParkModel.count)本好书"
                for index in 0..<(bookParkModel.recommendBookCover?.count ?? 0) {
                    switch index {
                    case 0:
                        bookImageView1.imageUrl = bookParkModel.recommendBookCover?[index]
                    case 1:
                        bookImageView2.imageUrl = bookParkModel.recommendBookCover?[index]
                    case 2:
                        bookImageView3.imageUrl = bookParkModel.recommendBookCover?[index]
                    case 3:
                        bookImageView4.imageUrl = bookParkModel.recommendBookCover?[index]
                    default:
                        bookImageView5.imageUrl = bookParkModel.recommendBookCover?[index]
                    }
                }
            }
        }
    }
    
    // MARK: - Lifecycle
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = UIColor.adapterColor("#0F1017")
        
        addSubview(bgImageView)
        bgImageView.snp.makeConstraints { (make) in
            make.left.top.right.equalToSuperview()
            make.height.equalTo(605.fit)
        }
        
        bgImageView.addSubviews([pressNameLabel, lineView, countLabel, blineImageView])
        pressNameLabel.snp.makeConstraints { make in
            make.height.equalTo(26.fit)
            make.centerX.equalToSuperview()
            make.top.equalToSuperview().offset(292.fit)
        }
        
        lineView.snp.makeConstraints { make in
            make.height.equalTo(4.fit)
            make.width.equalTo(124.fit)
            make.centerX.equalToSuperview()
            make.top.equalTo(pressNameLabel.snp.bottom).offset(7.fit)
        }
        
        countLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(lineView.snp.bottom).offset(8.fit)
        }
        
        bgImageView.bringSubviewToFront(blineImageView)
        blineImageView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16.fit)
            make.right.equalToSuperview().inset(16.fit)
            make.bottom.equalToSuperview().inset(24.fit)
            make.height.equalTo(49.fit)
        }
        
        addSubview(footerQrView)
        footerQrView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(ShareKitQrCodeView.height)
        }
        
        bgImageView.addSubview(self.bookImageView1)
        bgImageView.insertSubview(self.bookImageView2, belowSubview: self.bookImageView1)
        bgImageView.insertSubview(self.bookImageView3, belowSubview: self.bookImageView2)
        bgImageView.insertSubview(self.bookImageView4, belowSubview: self.bookImageView3)
        bgImageView.insertSubview(self.bookImageView5, belowSubview: self.bookImageView4)
        bookImageView1.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 96.fit, height: 144.fit))
            make.centerX.equalToSuperview()
            make.bottom.equalTo(blineImageView.snp.top)
        }
        
        bookImageView2.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 87.fit, height: 131.fit))
            make.left.equalTo(bookImageView1.snp.left).offset(-56.fit)
            make.bottom.equalTo(blineImageView.snp.top)
        }
        
        bookImageView3.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 87.fit, height: 131.fit))
            make.right.equalTo(bookImageView1.snp.right).inset(-56.fit)
            make.bottom.equalTo(blineImageView.snp.top)
        }
        
        bookImageView4.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 78.fit, height: 117.fit))
            make.left.equalTo(bookImageView2.snp.left).offset(-48.fit)
            make.bottom.equalTo(blineImageView.snp.top)
        }
        
        bookImageView5.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 78.fit, height: 117.fit))
            make.right.equalTo(bookImageView3.snp.right).inset(-48.fit)
            make.bottom.equalTo(blineImageView.snp.top)
        }
    }
    
    required init?(coder aDecoder: NSCoder) {
        super.init(coder: aDecoder)
    }
    
    // MARK: - Getter
    lazy var bgImageView = UIImageView(ossImageName: "years_cbs_bg")
    
    //出版社
    lazy var pressNameLabel = UILabel().then {
        $0.textColor = .x333333
        $0.font = .sBold(18.fit)
        $0.text = "磨铁文化"
        $0.textAlignment = .center
    }
    
    //5本书底部分割
    lazy var blineImageView = UIImageView().then {
        $0.image = R.image.years_cbs_bottomline()
    }
    
    //logo 数量 分割
    lazy var lineView = UIImageView().then {
        $0.image = R.image.years_name_bline()
    }
    
    //书本数量
    lazy var countLabel = UILabel().then {
        $0.textColor = UIColor.adapterColor("#0F0704")
        $0.font = .sBold(14.fit)
        $0.text = "为你推荐了0本好书"
        $0.textAlignment = .center
    }
   
    //底部二维码
    lazy var footerQrView = ShareKitQrCodeView().then {
        $0.type = .yearsOnePress
    }

    /// 书本列表
    var bookImageView1 = BookShadowImageView()
    var bookImageView2 = BookShadowImageView()
    var bookImageView3 = BookShadowImageView()
    var bookImageView4 = BookShadowImageView()
    var bookImageView5 = BookShadowImageView()
}
