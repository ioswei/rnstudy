//
//  SIHomeHeaderView.swift
//  SISYPHE
//
//  Created by blank on 2024/4/28.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//


import typealias SiSYPHEBase.Function
import SiSYPHEUrlRoutes
import UIKit
import SiSYPHEUIKit

class SIHomeHeaderView: UITableViewHeaderFooterView {

    static let headerHeight = 30.sfit

    var moreClosure: Function?

    var showMore:Bool = false {
        didSet {
            moreButton.isHidden = !showMore
        }
    }
    
    var sbackgroundColor: UIColor? {
        didSet{
            backgroundView?.backgroundColor = sbackgroundColor
        }
    }
    
    override init(reuseIdentifier: String?) {
        super.init(reuseIdentifier: reuseIdentifier)
        viewLayout()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    open func viewLayout() {
        backgroundView = UIView()
        backgroundView?.backgroundColor = .white
        contentView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_m)
            make.centerY.equalToSuperview()
        }
        
        contentView.addSubview(moreButton)
        moreButton.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_m)
        }
    }
    
    @objc func moreAction() {
        moreClosure?()
    }
    
    let titleLabel = SILabel.siContentVerticalLabel(.font_title_serif_large(), textColor: .color_text_icon_black_1, text: "精选新书")
    private lazy var moreButton: SITextButton = {
        let textNoraml = SITextButton(size: .M)
        textNoraml.setColor(UIColor.color_text_icon_black_3, .normal)
        textNoraml.setTitle("更多", .normal)
        textNoraml.setImage(SIKitIcon(.chevron_right).si.imageWithTintColor(color: UIColor.color_text_icon_black_3), .normal, .center)
        textNoraml.addTarget(self, action: #selector(moreAction), for: .touchUpInside)
        return textNoraml
    }()
    
}

//MARK: - 首页 重磅发售 头部
class SIHomeBlockHeaderView: SIHomeHeaderView {
    
    /// 贴片
    lazy var bannerContentView = UIView()
    
    /// 贴片数据
    var banners: [Banner]? {
        didSet {
           mounted()
        }
    }
    
    override func viewLayout() {
        super.viewLayout()
        contentView.addSubview(bannerContentView)
        bannerContentView.snp.makeConstraints { make in
            make.width.equalTo(270.sfit)
            make.height.equalTo(40.sfit)
            make.bottom.right.equalToSuperview()
        }
        
    }
    
    /// 图片加载
    func mounted() {
        if let banners = banners {
            bannerContentView.removeSubviews()
            for (index,item) in banners.enumerated() {
                let cellImageView = UIImageView.init()
                cellImageView.isUserInteractionEnabled = true
                cellImageView.tag = index + 100
                cellImageView.addGestureRecognizer(UITapGestureRecognizer.init(target: self, action: #selector(clickBanner)))
                bannerContentView.addSubview(cellImageView)
                cellImageView.si.loadImagePath(path: item.patchImage, placeholder: nil) { image in
                    if let img = image, cellImageView.superview != nil {
                        let radio = img.size.width / img.size.height
                        cellImageView.snp.makeConstraints { make in
                            make.height.equalTo(40.sfit)
                            make.width.equalTo(cellImageView.snp.height).multipliedBy(radio)
                            make.bottom.equalToSuperview()
                            if index == 0 {
                                make.right.equalToSuperview()
                            } else if let rightImgView = self.bannerContentView.viewWithTag(index + 99) {
                                make.right.equalTo(rightImgView.snp.left)
                            }
                        }
                    }
                }
            }
        }
    }
    
    /// 重磅瓦片区域点击跳转
    @objc func clickBanner(tapGesture: UITapGestureRecognizer) {
        let index = tapGesture.view?.tag ?? 0
        let banner = self.banners?[index]
        if let item = banner {
            
            // GIO事件埋点 - 商城页焦点区点击
            let arr = ["JumpCode": item.skipValue,
                       "JumpName": item.skipName,
                       "JumpType": item.linkType.rawValue,
                       "DisplaySortNo": index + 1] as [String: Any]
            Tracker.track(event: QBuryPoint.MainPageMajorReleaseAreaStickerButtonClick, properties: arr)
            
            item.linkType.linkJump(name: item.skipName, skipValue: item.skipValue, subSkipType: item.subSkipType, pageName: "首页")
        }
        
    }
    
}

//MARK: - 首页 节尾
class SIHomeFooterView: UITableViewHeaderFooterView {
    
     var sbackgroundColor: UIColor? {
        didSet{
            backgroundView?.backgroundColor = sbackgroundColor
        }
    }
    
    override init(reuseIdentifier: String?) {
        super.init(reuseIdentifier: reuseIdentifier)
        viewLayout()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    open func viewLayout() {
        backgroundView = UIView()
        backgroundView?.backgroundColor = .white
    }
    
}
