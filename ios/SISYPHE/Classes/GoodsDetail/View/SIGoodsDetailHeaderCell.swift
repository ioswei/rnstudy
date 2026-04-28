//
//  SIGoodsDetailHeaderCell.swift
//  SISYPHE
//
//  Created by blank on 2024/10/15.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUIKit
import UIKit
import Kingfisher
import SiSYPHEOCLegacy
import Kingfisher
import SiSYPHEUrlRoutes

class SIGoodsDetailHeaderCell: SIGoodsDetailBaseCell {
    
    class func cellHeight(_ model: SIGoodsDetailHeaderModel) -> CGFloat {
        if model.exclusive != nil {
            return QWidthScreen + SpacingMacro.spacing_s * 2 + UIFont.font_title_serif_03_600().slineHeight - SpacingMacro.spacing_s
        }
        return QWidthScreen
    }
    
    override var model: Any? {
        didSet {
            if let model = model as? SIGoodsDetailHeaderModel {
                if let exclusive = model.exclusive {
                    bgView.snp.remakeConstraints { make in
                        make.left.right.top.equalToSuperview()
                        make.bottom.equalTo(exclusiveContentView.snp.top).offset(SpacingMacro.spacing_s)
                        make.height.equalTo(bgView.snp.width)
                    }
                    titleLabel.text = exclusive.title
                    markLabel.text = exclusive.comment
                    exclusiveContentView.isHidden = false
                    peviewView.updateCountLayout(true)
                } else {
                    bgView.snp.remakeConstraints { make in
                        make.left.right.bottom.top.equalToSuperview()
                        make.height.equalTo(bgView.snp.width)
                    }
                    exclusiveContentView.isHidden = true
                    peviewView.updateCountLayout(false)
                }
                
                if model.videos.count > 0 || model.detailImageList.count > 0 {
                    peviewView.isHidden = false
                    bookImageBgView.isHidden = true
                    bgView.isHidden = true
                    bookShadowView.isHidden = true
                    let paramsArray = getImgAndVideoArray(model)
                    peviewView.dataSource = (model.videos.count > 0 ? 0 : nil, paramsArray)
                } else {
                    bookImageView.si.loadGoodsImagePath(path: model.appImageUrl, type: .book)
                    peviewView.isHidden = true
                    bookImageBgView.isHidden = false
                    bgView.isHidden = false
                    bookShadowView.isHidden = false
                    if QData.isFindNewProdctDetailbackColor(url: model.appImageUrl) {
                        updateBackgoundColors(color: .adapterColor(QData.fetchNewProdctDetailbackColor(url: model.appImageUrl)))
                    } else {
                        if let url = URL(string: model.appImageUrl) {
                            KingfisherManager.shared.retrieveImage(with: url) { [weak self] result in
                                guard let self = self else { return }
                                switch result {
                                case let .success(imageResult):
                                    let color = QTools.newBookDetailGetTintColor(image: imageResult.image)
                                    QData.insertNewProdctDetailbackColor(url: model.appImageUrl, adapterColor: color)
                                    self.updateBackgoundColors(color: .adapterColor(color))
                                default:
                                    break
                                }
                            }
                        } else {
                            updateBackgoundColors(color: .adapterColor("#FAFAFA"))
                        }
                    }
                }
            }
        }
    }
    
    override var spuType: Int {
        didSet {
            if oldValue != spuType {
                if spuType == 3 {
                    bookImageBgView.cornerRadius = .radius_l
                    bookShadowView.layer.cornerRadius = .radius_l
                } else {
                    bookImageBgView.cornerRadius = 0
                    bookShadowView.layer.cornerRadius = 0
                }
                bookImageBgView.snp.updateConstraints { make in
                    if spuType == 3 {
                        /// 文创
                        make.width.equalTo(SIImageType.cultural.getWidth(240.sfit))
                        make.height.equalTo(240.sfit)
                    } else {
                        /// 少儿和普通图书
                        make.width.equalTo(SIImageType.book.getWidth(240.sfit))
                        make.height.equalTo(240.sfit)
                    }
                }
            }
        }
    }
    
    /// 获取图片、视频Url cell显示缩略图使用
    /// - Returns: 缩略图Url
    private func getImgAndVideoArray(_ model: SIGoodsDetailHeaderModel) -> (String?, [String]) {
        var bannerArray = [String]()
        var videoImage: String?
        if let video = model.videos.first {
            bannerArray.append(video)
            if let banner = model.detailImageList.first {
                videoImage = banner
            } else { // 取不到取封面图
                videoImage = model.appImageUrl
            }
        }
        
        for value in model.detailImageList {
            bannerArray.append(value)
        }
        
        return (videoImage, bannerArray)
    }
    
    @objc private func imageViewClick() {
        if let model = model as? SIGoodsDetailHeaderModel {
            let photoVC = PhotoBrowserController(index: 0, picURLs: [model.appImageUrl], type: .single)
            photoVC.modalPresentationStyle = .custom
            photoVC.transitioningDelegate = photoBrowserAnimator
            photoVC.placeholderImage = spuType == 3 ? SIImageType.cultural.placeholderImage : SIImageType.book.placeholderImage
            si.getCurrentVC()?.present(photoVC, animated: true, completion: nil)
        }
    }
    
    /// 暂停视频
    func videoPause() {
        peviewView.videoPause()
    }
    
    override func viewLayout() {
        containerView.isHidden = true
        contentView.addSubviews([bgView, bookShadowView, bookImageBgView, peviewView, exclusiveContentView])
        updateBackgoundColors(color: .adapterColor("#FAFAFA"))
        
        bgView.snp.makeConstraints { make in
            make.left.right.top.equalToSuperview()
            make.bottom.equalTo(exclusiveContentView.snp.top).offset(SpacingMacro.spacing_s)
            make.height.equalTo(bgView.snp.width)
        }
        
        bookImageBgView.addSubview(bookImageView)
        bookImageView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        bookImageBgView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.height.equalTo(240.sfit)
            make.width.equalTo(SIImageType.book.getWidth(240.sfit))
            make.top.equalTo(94.sfit)
        }
        bookShadowView.snp.makeConstraints { make in
            make.size.centerX.centerY.equalTo(bookImageBgView)
        }
        
        peviewView.snp.makeConstraints { make in
            make.left.right.top.equalToSuperview()
            make.bottom.height.equalTo(bgView)
        }
        peviewView.isHidden = true
        
        exclusiveContentView.snp.makeConstraints { make in
            make.bottom.leading.right.equalToSuperview()
        }
        
        exclusiveContentView.addSubviews([exclusiveBgImageView, sImageView, titleLabel, markLabel, exclusiveArrowImageView, exclusiveContentButton])
        
        exclusiveBgImageView.snp.makeConstraints { make in
            make.left.right.top.bottom.equalToSuperview()
            make.height.equalTo(SpacingMacro.spacing_s * 2 + UIFont.font_title_serif_03_600().slineHeight)
        }
        
        sImageView.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_s)
            make.centerY.equalToSuperview()
        }
        
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(sImageView.snp.right).offset(SpacingMacro.spacing_xs)
            make.centerY.equalToSuperview()
        }
        
        markLabel.snp.makeConstraints { make in
            make.right.equalTo(exclusiveArrowImageView.snp.left)
            make.centerY.equalToSuperview()
        }
        
        exclusiveArrowImageView.snp.makeConstraints { make in
            make.right.equalTo(-SpacingMacro.spacing_s)
            make.size.equalTo(CGSizeMake(16.sfit, 16.sfit))
            make.centerY.equalToSuperview()
        }
        
        exclusiveContentButton.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
    }
    
    @objc private func exclusiveContentAction() {
        routeToURL(SiSYPHEURLPathMap.routeHeavyAggregate.rawValue, ["select_tab": "ExclusiveSpecial"])
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        self.gradientLayer.frame = CGRect(x: 0, y: 0, width:self.bounds.width, height: self.bounds.height)
    }
    
    private func updateBackgoundColors(color: UIColor) {
        self.gradientLayer.colors = [color.cgColor, color.cgColor]
        self.setNeedsLayout()
    }
    
    private lazy var bgView: UIView = {
        let view = UIView()
        view.layer.addSublayer(self.gradientLayer)
        view.addSubview(bgBookImageView)
        bgBookImageView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        if #available(iOS 17.0, *) {
            bgBookImageView.si.setOSSImage("goods_detail_book_bg", options: [ .forceRefresh], completionHandler: nil)
        } else {
            bgBookImageView.si.setOSSImage("goods_detail_book_bg")
        }
        return view
    }()
    
    private lazy var bgBookImageView: UIImageView = {
        let view = UIImageView()
        view.clipsToBounds = true
        view.contentMode = .scaleAspectFill
        return view
    }()
    
    private lazy var bookShadowView = UIView().then { view in
        view.backgroundColor = .white
        view.layer.shadowColor = UIColor(red: 0, green: 0, blue: 0, alpha: 0.16).cgColor
        view.layer.shadowOpacity = 1
        view.layer.shadowRadius = 24
        view.layer.shadowOffset = CGSize(width: 8, height: 8)
    }
    
    private lazy var bookImageView: UIImageView = {
        let view = UIImageView()
        view.isUserInteractionEnabled = true
        let tapGes = UITapGestureRecognizer(target: self, action: #selector(imageViewClick))
        view.addGestureRecognizer(tapGes)
        return view
    }()
    
    private lazy var bookImageBgView: UIView = {
        let view = UIView()
        view.backgroundColor = .white
        view.clipsToBounds = true
        return view
    }()
    
    lazy var peviewView: SIGoodsResourcePreviewView = {
        let view = SIGoodsResourcePreviewView(frame: CGRect.zero)
        return view
    }()
    
    lazy var exclusiveContentView: UIView = {
        let view = UIView()
        return view
    }()
    
    private lazy var exclusiveContentButton: UIButton = {
        let button = UIButton()
        button.addTarget(self, action: #selector(exclusiveContentAction), for: .touchUpInside)
        return button
    }()
    
    private lazy var exclusiveBgImageView: UIImageView = {
        let imageView = UIImageView(ossImageName: "goods_s_bg")
        return imageView
    }()
    
    private lazy var sImageView: UIImageView = {
        let imageView = UIImageView()
        imageView.image = UIImage(named: "goods_s")
        return imageView
    }()
    
    private lazy var titleLabel: SILabel = {
        let label = SILabel.siLabel(UIFont.font_title_serif_03_600(), textColor: .adapterColor("#F7C17B"), text: "全网独家")
        return label
    }()
    
    private lazy var markLabel: SILabel = {
        let label = SILabel.siLabel(UIFont.font_label_03_400(), textColor: .color_text_icon_white_1, text: "全网独家好书 只在西西弗")
        return label
    }()
    
    private lazy var exclusiveArrowImageView: UIImageView = {
        let imageView = UIImageView.init(image: SIKitIcon(.arrow_right).si.imageWithTintColor(color: .color_text_icon_white_1))
        return imageView
    }()
    
    private lazy var gradientLayer = CAGradientLayer().then { (layer) in
        layer.startPoint = CGPoint(x: 0, y: 0)
        layer.endPoint = CGPoint(x: 0, y: 1)
        layer.frame = CGRect(x: 0, y: 0, width: self.bounds.width, height: self.bounds.height)
    }
    
    private lazy var photoBrowserAnimator: PhotoBrowserAnimator = PhotoBrowserAnimator()
}
