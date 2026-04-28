//
//  BookListModuleView.swift
//  SISYPHE
//
//  Created by awl on 2023/8/18.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import SnapKit
import Then
import UIKit

enum BookListModuleType {
    case small // 书单->热门书单
    case medium // 商品详情->发现->本书所属分类
    case large // 书单->影响
}

class BookListModuleView: UIView {
    var type: BookListModuleType = .large
    
    static let lagerBookSize: CGSize = CGSizeMake(80, 120)
    static let mediumBookSize: CGSize = CGSizeMake(66, 99)
    static let smallBookSize: CGSize = CGSizeMake(56, 84)
    
    init(_ type: BookListModuleType) {
        super.init(frame: CGRect.zero)
        self.type = type
        viewLayout()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    var model: Any? {
        didSet {
            if let model = model as? ArticleListModel {
                if type == .large {
                    coverImageView.exp_loadImagePath(path: model.showImgDTO.showListImg?.first, placeholder: R.image.store_goods_pld(), true)
                    titleLabel.text = model.title
                    subtitleLabel.text = model.description

                    countModule.viewLabel.text = model.viewNumStr
                    countModule.zanLabel.text = model.thumbsUpNumStr
                    bookCountLabel.text = "\(model.goodsCount)本"
                    bookCountLabel.isHidden = (model.goodsCount == 0)
                    if !bookCountLabel.isHidden && bookCountLabel.text != nil {
                        var bookSizeWidth = (bookCountLabel.text?.si.widthForComment(font: bookCountLabel.font))! + 12.0
                        bookSizeWidth = (bookSizeWidth <= 32 ? 32 : bookSizeWidth)
                        bookCountLabel.snp.updateConstraints { maker in
                            maker.width.equalTo(bookSizeWidth)
                        }
                    }
                } else if type == .small {
                    titleLabel.text = model.title
                    coverImageView.exp_loadImagePath(path: model.showImgDTO.showListImg?.first ?? "", placeholder: R.image.store_goods_pld(), true)
                    if let categoryName = model.drawingCategoryNameDot {
                        subtitleLabel.isHidden = false
                        subtitleLabel.text = "\(categoryName)"
                    } else {
                        subtitleLabel.isHidden = true
                    }
                } else if type == .medium {
                    coverImageView.exp_loadImagePath(path: model.showImgDTO.listImg, placeholder: R.image.store_goods_pld(), true)
                    titleLabel.text = model.title
                    subtitleLabel.text = model.description
                }
                
                titleLabel.si.lineHeight(20.fit, .left, lineBreakMode: .byTruncatingTail)
                subtitleLabel.si.lineHeight(18.fit, .left, lineBreakMode: .byTruncatingTail)
            }
        }
    }
    
    func viewLayout() {
        backgroundColor = .white
        addSubviews([bookShadowImageView, coverImageView, titleLabel, subtitleLabel])
        if type == .large {
            addSubview(countModule)
        }
        makeConstraints()
    }
    
    func makeConstraints() {
        bookShadowImageView.snp.makeConstraints { maker in
            maker.top.bottom.equalTo(coverImageView)
            maker.width.equalTo(9)
            maker.left.equalTo(coverImageView.snp.right).offset(-3)
        }
        
        if type == .small {
            coverImageView.snp.makeConstraints { make in
                make.size.equalTo(BookListModuleView.smallBookSize)
                make.left.top.equalTo(12)
            }

            titleLabel.snp.makeConstraints { maker in
                maker.top.equalToSuperview().offset(12)
                maker.left.equalTo(coverImageView.snp.right).offset(15)
                maker.right.equalTo(-12)
            }
            subtitleLabel.snp.makeConstraints { make in
                make.top.equalTo(titleLabel.snp.bottom).offset(9)
                make.left.right.equalTo(self.titleLabel)
            }
            
        } else if type == .medium {
            coverImageView.snp.makeConstraints { make in
                make.size.equalTo(BookListModuleView.mediumBookSize)
                make.left.top.equalTo(12)
                make.bottom.equalTo(-12)
            }
            titleLabel.snp.makeConstraints { make in
                make.top.equalToSuperview().offset(12)
                make.left.equalTo(coverImageView.snp.right).offset(17)
                make.right.equalToSuperview().offset(-12)
            }
            subtitleLabel.snp.makeConstraints { make in
                make.top.equalTo(titleLabel.snp.bottom).offset(9)
                make.left.right.equalTo(self.titleLabel)
            }
        } else if type == .large {
            coverImageView.snp.makeConstraints { make in
                make.size.equalTo(BookListModuleView.lagerBookSize)
                make.left.top.equalTo(12)
                make.bottom.equalTo(-12)
            }
            
            titleLabel.snp.makeConstraints { maker in
                maker.top.equalTo(12)
                maker.left.equalTo(coverImageView.snp.right).offset(17)
                maker.right.equalTo(-12)
            }
            
            subtitleLabel.snp.makeConstraints { maker in
                maker.top.equalTo(titleLabel.snp.bottom).offset(8)
                maker.left.right.equalTo(self.titleLabel)
            }
            
            countModule.snp.makeConstraints { make in
                make.bottom.right.equalToSuperview().offset(-12)
                make.height.equalTo(18)
            }
        }
    }
    
    lazy var coverImageView = ImageShadowBaseView().then { maker in
        maker.style = ImageShadowBaseViewStyle.none.shadowLayerType
        if self.type == .large {
            maker.addSubview(self.bookCountLabel)
            self.bookCountLabel.snp.makeConstraints { make in
                make.left.equalTo(4)
                make.bottom.equalTo(-4)
                make.height.equalTo(16)
                make.width.equalTo(32)
            }
        }
    }

    lazy var bookShadowImageView = UIImageView().then { maker in
        maker.contentMode = .scaleAspectFit
        
        if self.type == .small {
            maker.image = R.image.book_shadow_small()
        } else if self.type == .medium {
            maker.image = R.image.book_shadow_medium()
        } else if self.type == .large {
            maker.image = R.image.book_shadow_large()
        }
    }
    
    lazy var titleLabel = UILabel().then { maker in
        maker.font = .xMedium(14.fit)
        maker.textColor = .black
        maker.numberOfLines = 2
    }
    
    lazy var subtitleLabel = UILabel().then { maker in
        maker.textColor = .x999999
        maker.font = .xRegular(12.fit)
        maker.numberOfLines = 2
        maker.si.lineHeight(18)
    }
    
    lazy var bookCountLabel = UILabel().then { maker in
        maker.textColor = UIColor.white.withAlphaComponent(0.8)
        maker.layer.cornerRadius = 2
        maker.clipsToBounds = true
        maker.font = .xRegular(10)
        maker.textAlignment = .center
        maker.backgroundColor = .xBlack(0.5)
    }
    
    let countModule = ZanViewBooKListModule().then { view in
        view.isSmall = true
    }
}

class ZanViewBooKListModule: UIView {
    /// 是否是高亮
    var isLight = false {
        didSet {
            if isLight {
                zanImageView.image = R.image.index_thumb()?.si.imageWithTintColor(color: .adapterColor("#E2E2E2"))
                viewImageView.image = R.image.home_card_view_icon()?.si.imageWithTintColor(color: .adapterColor("#E2E2E2"))
            }
        }
    }
    /// 是否是小卡片
    var isSmall = false {
        didSet {
            if isSmall {
                zanLabel.font = .xRegular(12.fit)
                viewLabel.font = .xRegular(12.fit)
                
                viewLabel.snp.updateConstraints { make in
                    make.right.equalTo(zanImageView.snp.left).offset(-5.fit)
                }
                zanImageView.snp.updateConstraints { make in
                    make.size.equalTo(CGSize(width: 16.fit, height: 16.fit))
                }
                
                viewImageView.snp.updateConstraints { make in
                    make.size.equalTo(CGSize(width: 16.fit, height: 16.fit))
                }
            } else{
                zanLabel.font = .xRegular(14.fit)
                viewLabel.font = .xRegular(14.fit)
                
                viewLabel.snp.updateConstraints { make in
                    make.right.equalTo(zanImageView.snp.left).offset(-6.fit)
                }
                zanImageView.snp.updateConstraints { make in
                    make.size.equalTo(CGSize(width: 18.fit, height: 18.fit))
                }
                
                viewImageView.snp.updateConstraints { make in
                    make.size.equalTo(CGSize(width: 18.fit, height: 18.fit))
                }
            }
        }
    }
    
    let zanImageView = UIImageView.init(image: R.image.index_thumb())
    let viewImageView = UIImageView.init(image: R.image.home_card_view_icon())
    
    lazy var zanLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(14.fit), title: "0", fontColor: .adapterColor("#C4C4C4", 1.0))
    }
    
    lazy var viewLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(14.fit), title: "0", fontColor: .adapterColor("#C4C4C4", 1.0))
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        addSubviews([zanImageView, zanLabel, viewImageView, viewLabel])
        
        zanLabel.snp.makeConstraints { make in
            make.right.equalToSuperview()
            make.centerY.equalToSuperview()
        }
        zanImageView.snp.makeConstraints { make in
            make.right.equalTo(zanLabel.snp.left).offset(-3.fit)
            make.centerY.equalTo(zanLabel)
            make.size.equalTo(CGSize(width: 18.fit, height: 18.fit))
        }
        
        viewLabel.snp.makeConstraints { make in
            make.right.equalTo(zanImageView.snp.left).offset(-6.fit)
            make.centerY.equalToSuperview()
        }
        viewImageView.snp.makeConstraints { make in
            make.right.equalTo(viewLabel.snp.left).offset(-3.fit)
            make.centerY.equalTo(viewLabel)
            make.size.equalTo(CGSize(width: 18.fit, height: 18.fit))
            make.left.equalToSuperview()
        }
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
