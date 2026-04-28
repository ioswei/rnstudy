//
//  BookDigestCommonView.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/11/25.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import UIKit
import SiSYPHEUIKit


class BookDigestCommonView: UIView {
    
    static let viewH: CGFloat = 64
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        addSubview(backImageView)
        addSubview(bookIcon)
        addSubview(bookTitleLabel)
        addSubview(descripLabel)
        addSubview(pressLabel)
        addSubview(centerLabel)
        
        setUI()
    }
    
    @objc func tapEvents() {
        if let tempModel = model {
            let deliverModel = GoodsLinkModel(spuType: Int(tempModel.spuType) ?? 0, spuCode: tempModel.spuCode)
            QLink.linkGoodsVC(from: deliverModel)
        }
    }
    
    var model: ReviewRelationBookModel? {
        didSet {
            if let goodsInfo = model {
                
                //上架状态: 0-全部下架  1-部分下架  2-上架
                if goodsInfo.spuPublishStatus == 0 {
                    self.bookIcon.coverImageView.image = R.image.store_goods_pld()
                    self.descripLabel.isHidden = true
//                    self.pressLabel.isHidden = true
                    self.bookTitleLabel.isHidden = true
                    self.centerLabel.isHidden = false
                } else {
                    self.bookIcon.exp_loadImagePath(path: goodsInfo.appImgUrl, placeholder: R.image.store_goods_pld(), true)
                    self.descripLabel.isHidden = false
//                    self.pressLabel.isHidden = false
                    self.bookTitleLabel.isHidden = false
                    self.centerLabel.isHidden = true
                    self.descripLabel.text = "\(goodsInfo.authorName)｜\(goodsInfo.pressName)"
//                    self.pressLabel.text = goodsInfo.pressName
                    self.bookTitleLabel.text = goodsInfo.appShowName
                    self.setNeedsLayout()
                }
            }
        }
    }
    
    func setUI() {
//        let bookViewW = 52 * Self.viewH / 78
        backImageView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        bookIcon.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_xs)
            make.centerY.equalToSuperview()
            make.size.equalTo(CGSize(width: 32.sfit, height: 48.sfit))
        }
        
        bookTitleLabel.snp.makeConstraints { make in
            make.top.equalTo(bookIcon.snp.top).offset(5.sfit)
            make.left.equalTo(bookIcon.snp.right).offset(12)
            make.right.equalToSuperview().offset(-10)
            make.height.equalTo(UIFont.font_title_serif_05_600().slineHeight)
        }
        
        descripLabel.snp.makeConstraints { make in
            make.left.equalTo(bookTitleLabel)
            make.top.equalTo(bookTitleLabel.snp.bottom).offset(3)
            make.right.equalToSuperview().offset(-8)
            make.height.equalTo(UIFont.font_label_04_300().slineHeight)
        }
        
//        pressLabel.snp.makeConstraints { make in
//            make.left.equalTo(bookIcon.snp.right).offset(10)
//            make.top.equalTo(descripLabel.snp.bottom).offset(2)
//            make.right.equalToSuperview().offset(-10)
//        }
        
        centerLabel.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.right.equalTo(bookTitleLabel)
        }
    }
    
    let backImageView = UIImageView().then { view in
        
    }
    
    // MARK: 控件
    private let bookIcon: ImageShadowBaseView = {
        let imgView = ImageShadowBaseView()
        imgView.style = ImageShadowBaseViewStyle.UGCBook.shadowLayerType
        return imgView
    }()
    
    private let bookTitleLabel : UILabel = {
        let label = UILabel()
        label.font = UIFont.font_title_serif_05_600()
        label.text = "盗墓笔记"
        label.textColor = UIColor.color_text_icon_black_1
        label.numberOfLines = 1
        label.lineBreakMode = .byTruncatingTail
        return label
    }()
    
    private let descripLabel : UILabel = {
        let label = UILabel()
        label.font = UIFont.font_label_04_300()
        label.text = "[中]南派三叔"
        label.textColor = .x7A7A7A
        label.numberOfLines = 1
        label.lineBreakMode = .byTruncatingTail
        return label
    }()
    
    private let pressLabel : UILabel = {
        let label = UILabel()
        label.font = UIFont.font_label_04_300()
        label.text = "人民教育出版社"
        label.textColor = .x7A7A7A
        label.numberOfLines = 1
        label.lineBreakMode = .byTruncatingTail
        return label
    }()
    
    private let centerLabel = UILabel().then {
        $0.font = .xRegular(13)
        $0.textAlignment = .center
        $0.textColor = .xBlack(0.2)
        $0.text = "- 该商品已失效 -"
        $0.isHidden = true
    }
}
