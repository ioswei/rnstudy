//
//  ScienceFictionShareView.swift
//  SISYPHE
//
//  Created by sy.best on 2023/9/12.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
// 科幻月分享海报

import UIKit


class ScienceFictionShareView: UIView {

    static let viewHeight = 558.fit + 86.0
    
    /// 背景图
    lazy var bgCoverImgView = UIImageView().then { imgView in
        imgView.contentMode = .scaleAspectFill
    }
    
    /// 渐变蒙层
    lazy var bgLayerView = UIImageView(image: R.image.share_science_layer()).then { imgView in
        imgView.contentMode = .scaleAspectFill
    }
    
    /// 底部footer
    lazy var footerCodeView = ShareKitQrCodeView().then { footer in
        footer.type = .scienceFiction
    }
    
    /// 标题
    lazy var titleLabel = UILabel().then { label in
        label.text = "世界科幻205年"
        label.textColor = .white
        label.font = .sBold(22.fit)
        label.numberOfLines = 2
    }
    
    /// 副标题
    lazy var subTitleLabel = UILabel().then { label in
        label.text = "世界科幻代表作品编年专题1818～2023"
        label.textColor = .white
        label.font = .xMedium(14.fit)
        label.numberOfLines = 2
    }
    
    /// 分割线
    lazy var descLine = UIView().then { line in
        line.backgroundColor = .white
        line.alpha = 0.4
    }
    
    /// 描述
    lazy var descLabel = UILabel().then { label in
        label.text = "科幻发展记录了跨越几个世纪的科幻文学之旅。从早期的经典作品到未来洞察的探索，书中呈现了人类想象力的… "
        label.textColor = .white
        label.font = .xRegular(13.fit)
        label.numberOfLines = 2
        label.alpha = 0.75
    }
    
    /// 底部图书列表
    lazy var booksView = ScienceFictionBooksView().then { view in
        
    }
    
    /// 分享model
    var shareModel: ShareModel? {
        didSet{
            sciensFictionModel = shareModel?.scienceFictionShareModel
        }
    }
    
    /// 展示数据
    var sciensFictionModel: ScienceFictionShareModel? {
        didSet{
            updateView()
        }
    }
    
    // MARK: - Lifecycle
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .black
        clipsToBounds = true
        
        viewLayout()
    }

    required init?(coder aDecoder: NSCoder) {
        super.init(coder: aDecoder)
    }
    
    func viewLayout() {
        addSubviews([bgCoverImgView,footerCodeView])
        bgCoverImgView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: 0, bottom: 86, right: 0))
        }
        
        footerCodeView.snp.makeConstraints { make in
            make.left.bottom.right.equalToSuperview()
            make.height.equalTo(ShareKitQrCodeView.height)
        }
        
        bgCoverImgView.addSubviews([bgLayerView, titleLabel, subTitleLabel, descLine, descLabel, booksView])
        bgCoverImgView.sendSubviewToBack(bgLayerView)
        bgLayerView.snp.makeConstraints { make in
            make.left.bottom.right.equalToSuperview()
            make.height.equalTo(352.fit)
        }
        
        booksView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
        }
        
        descLabel.snp.makeConstraints { make in
            make.bottom.equalTo(booksView.snp.top).offset(-24.fit)
            make.left.equalToSuperview().offset(24.fit)
            make.right.equalToSuperview().inset(24.fit)
        }
        
        descLine.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(24.fit)
            make.right.equalToSuperview().inset(24.fit)
            make.height.equalTo(0.5)
            make.bottom.equalTo(descLabel.snp.top).offset(-12.fit)
        }
        
        subTitleLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(24.fit)
            make.right.equalToSuperview().inset(24.fit)
            make.bottom.equalTo(descLine.snp.top).offset(-12.fit)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(24.fit)
            make.right.equalToSuperview().inset(24.fit)
            make.bottom.equalTo(subTitleLabel.snp.top).offset(-12.fit)
        }
        
    }
    
    /// 赋值
    func updateView() {
        titleLabel.text = sciensFictionModel?.title
        subTitleLabel.text = sciensFictionModel?.subtitle
        descLabel.text = sciensFictionModel?.briefIntroduction
        bgCoverImgView.si.loadImagePath(path: sciensFictionModel?.sharePosterIllustrationsUrl)
        footerCodeView.shareDateStr = shareModel?.shareUrl
        booksView.setupBooks(books: sciensFictionModel?.spuCoverList)
    }
    
}

/// 底部书本列表
class ScienceFictionBooksView: UIView {
    
    /// 各个位置距父级左边距
    let marginLeft = [24.fit, 72.fit, 112.fit, 156.fit, 192.fit, 232.fit, 256.fit]
    
    // MARK: - Lifecycle
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .clear
    }

    required init?(coder aDecoder: NSCoder) {
        super.init(coder: aDecoder)
    }
        
    /// 创建图片列表
    public func setupBooks(books: [ScienceFictionShareItemModel]?) {
        subviews.forEach({ $0.removeFromSuperview() })
        for i in 0..<(books?.count ?? 0) {
            if i >= marginLeft.count { return }
            let bookImgView = ImageShadowBaseView()
            bookImgView.style = ImageShadowConfig.scienceFiction
            bookImgView.exp_loadImagePath(path: books?[i].appImgUrl)
            addSubview(bookImgView)
            sendSubviewToBack(bookImgView)
            bookImgView.snp.makeConstraints { make in
                make.size.equalTo( i % 2 == 0 ? CGSize(width: 70.fit, height: 105.fit) : CGSize(width: 64.fit, height: 96.fit))
                make.bottom.equalToSuperview().inset(24.fit)
                make.left.equalToSuperview().offset(marginLeft[i])
                if i == 0 {
                    make.top.equalToSuperview()
                }
            }
        }
    }
    
}
