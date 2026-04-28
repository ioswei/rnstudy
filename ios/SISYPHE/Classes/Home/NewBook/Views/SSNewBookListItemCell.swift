//
//  SSNewBookListItemCell.swift
//  SISYPHE
//
//  Created by 张传海 on 2023/1/31.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import enum SiSYPHEBase.ActivityTaggingStyle
import let SiSYPHEBase.QWidthScreen
import Kingfisher
import UIKit
import class SiSYPHEOCLegacy.CCColorCube

class SSNewBookListItemCell: UICollectionViewCell {
    static let titleMargin: CGFloat = 8

    static let activityDisplayTop: CGFloat = 4

    static let activityDisplayHieght: CGFloat = ActivityTaggingStyle.redBorderHeightLow.height

    static let titleTop: CGFloat = 6

    static let priceTop: CGFloat = 10

    static let bottomShowActivity: CGFloat = 12

    static let bottomNoActivity: CGFloat = 13

    static let titleFont: UIFont = .xRegular(14)

    static let priceFont = UIFont.sBold14

    static let priceSymbolFont = UIFont.sBold12

    static let cellSize = CGSize(width: (QWidthScreen - 23) / 2.0, height: 153.fit + 107)

    /// 购物车点击回调
    var cartClosure: ((SSNewBookListItemCell) -> Void)?

    private let colorCube: CCColorCube = CCColorCube()

    override init(frame: CGRect) {
        super.init(frame: frame)
        contentView.backgroundColor = .xF0F0F0
        initViews()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    // MARK: - initViews

    private func initViews() {
        contentView.addSubview(mainView)
        mainView.snp.remakeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 0))
        }

        mainView.addSubview(topView)
        topView.snp.makeConstraints { make in
            make.top.left.right.equalToSuperview()
            make.height.equalTo(176.fit)
        }

        topView.addSubview(coverImageView)
        coverImageView.snp.makeConstraints { make in
            make.center.equalToSuperview()
            make.size.equalTo(CGSize(width: 92.fit, height: 138.fit))
        }

        mainView.addSubviews([titleLbl, cartButton, priceLabel, activityDisplayAndAdvanceLableView])
        titleLbl.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(SSNewBookListItemCell.titleMargin)
            make.top.equalTo(topView.snp.bottom).offset(SSNewBookListItemCell.titleTop)
            make.right.equalToSuperview().offset(-SSNewBookListItemCell.titleMargin)
        }

        priceLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(8)
            make.top.equalTo(self.titleLbl.snp.bottom).offset(SSNewBookListItemCell.priceTop)
        }

        cartButton.snp.makeConstraints { make in
            make.right.equalToSuperview().inset(8)
            make.centerY.equalTo(priceLabel)
            make.size.equalTo(CGSize(width: 24, height: 24))
        }
//
//        taggingView.snp.makeConstraints { make in
//            make.left.equalToSuperview().offset(8)
//            make.right.equalToSuperview().inset(8)
//            make.height.equalTo(14)
//            make.top.equalTo(titleLbl.snp.bottom).offset(4)
//        }

        coverImageView.addSubview(coverLeftImageMarkView)
        coverLeftImageMarkView.snp.makeConstraints { maker in
            maker.top.equalTo(2)
            maker.left.equalTo(-3)
        }

        activityDisplayAndAdvanceLableView.snp.makeConstraints { make in
            make.left.equalTo(self.titleLbl)
            make.height.equalTo(SSNewBookListItemCell.activityDisplayHieght)
            make.top.equalTo(self.priceLabel.snp.bottom).offset(SSNewBookListItemCell.activityDisplayTop)
            make.right.equalTo(self.titleLbl)
        }
    }

    // MARK: - Method

    /// 设置数据
    /// - Parameter model: model
    func config(model: SSNGoodsModel) {
        //分类标签
        coverLeftImageMarkView.image = SSNewBookListItemCell.newBookfilterCategoryCodeImage(categoryCode: model.showCategoryCode ?? "")
        //少儿的书封圆角不一样，需要把分类标签往下移动2px
        coverLeftImageMarkView.snp.remakeConstraints { maker in
            maker.top.equalTo((model.showCategoryCode == "A1" || model.showCategoryCode == "HDQB0101") ? 4 : 2)
            maker.left.equalTo(-3)
        }
        //价格
        priceLabel.attributedText = model.priceAttributedString
        //标题
        titleLbl.attributedText = model.titleAttributedString
        //购物车
        cartButton.setImage(
            ImageFromViewManager.instance.cartMediumGreen, for: .normal)
        cartButton.displayAdvanceBuyButton(advanceSale: model.spuAdvanceSale, isOnSaleStatus: model.onSaleStatus == 0)
        //图片
        if model.spuType == 1 || model.spuType == 4 {
            coverImageView.style = model.spuType == 4 ? ImageShadowBaseViewStyle.newChildren.shadowLayerType : ImageShadowBaseViewStyle.newMall.shadowLayerType
            // 书类商品
            coverImageView.exp_loadImagePath(
                path: model.appImgUrl, placeholder: R.image.store_goods_pld(), true)
            coverImageView.snp.remakeConstraints { make in
                make.center.equalToSuperview()
                if model.spuType == 1 { // 书
                    make.size.equalTo(CGSize(width: 92.fit, height: 138.fit))
                } else { // 少儿
                    make.size.equalTo(CGSize(width: 109.fit, height: 127.fit))
                }
            }
            coverImageView.backgroundView.isHidden = false
        } else {
            // 非书商品
            coverImageView.snp.remakeConstraints { make in
                make.edges.equalToSuperview()
            }
            coverImageView.exp_loadImagePath(path: model.appImgUrl)
            coverImageView.backgroundView.isHidden = true
        }

        // 预售标签&&活动标签
        activityDisplayAndAdvanceLableView.setAdvanceBuy(isAdvanceBuy: !(model.spuAdvanceSale == 0), goodsActivityDTOS: model.goodsActivityDTOS ?? [ProductActivityModel]())

        // 文创部处理吸色
        if model.spuType == 3 {
            return
        }
        // 默认值 图片吸色
        let type = QData.fetchProdctDetailbackColor(url: model.appImgUrl)
        let colors = QTools.bookDetailTopColorsType(type: type)
        if colors.count >= 3 {
            if let type = colors.last as? BookDetailColorType {
                setupBackColor(type: type.rawValue)
            }
        }
        // 处理图片吸色
        if let url = URL(string: model.appImgUrl ?? "") {
            KingfisherManager.shared.retrieveImage(with: url) { result in
                switch result {
                case let .success(imageResult):
                    if QData.isFindProdctDetailbackColor(url: model.appImgUrl) == false {
                        if let tintColor = self.colorCube.extractColors(
                            from: imageResult.image, flags: .init(rawValue: 5), count: 4
                        )?.first {
                            let colors = QTools.bookDetailTopColors(tintColor: tintColor)
                            if colors.count >= 3, let type = colors.last as? BookDetailColorType {
                                self.setupBackColor(type: type.rawValue)
                                QData.insertProdctDetailbackColor(url: model.appImgUrl, type: type)
                            }
                        }
                    }
                default:
                    break
                }
            }
        }
    }

    private func setupBackColor(type: Int) {
        switch type {
        case 0: /// 灰色
            topView.backgroundColor = UIColor(hex: 0xEAEBEA)!
            break
        case 1: /// 红色
            topView.backgroundColor = UIColor(hex: 0xEFE5DC)!
            break
        case 2: /// 黄色
            topView.backgroundColor = UIColor(hex: 0xF9EECF)!
            break
        case 3: /// 蓝色
            topView.backgroundColor = UIColor(hex: 0xE4F3F6)!
            break
        case 4: /// 绿色
            topView.backgroundColor = UIColor(hex: 0xE5F2EA)!
            break
        case 5: /// 紫色
            topView.backgroundColor = UIColor(hex: 0xEDEBF6)!
            break
        default: /// 灰色
            topView.backgroundColor = UIColor(hex: 0xEAEBEA)!
            break
        }
    }

    // MARK: - Action

    @objc func cartButtonClicked() {
        cartClosure?(self)
    }

    // MARK: - Lazy

    private lazy var mainView = UIView().then { view in
        view.backgroundColor = .white
        view.si.viewRadius(4)
    }

    private lazy var topView = UIView().then { view in
        view.backgroundColor = .xEFFBF3
    }

    /// 类型
    lazy var coverLeftImageMarkView = UIImageView()

    // 封面
    private lazy var coverImageView = ImageShadowBaseView().then { imageView in
        imageView.style = ImageShadowBaseViewStyle.newMall.shadowLayerType
    }

    /// 第一行title
    private lazy var titleLbl = UILabel().then { label in
        label.text = "2023效率手手册升级上市3款大小手手册升级"
        label.textColor = .black
        label.font = SSNewBookListItemCell.titleFont
        label.numberOfLines = 2
    }

    private lazy var priceLabel = UILabel().then { label in
        label.text = "¥ 23.00"
        label.textColor = .xC50000
        label.font = .sBold(14)
    }

    private lazy var cartButton = QButton().then { button in
        button.addTarget(self, action: #selector(cartButtonClicked), for: .touchUpInside)
    }

    private lazy var activityDisplayAndAdvanceLableView: ActivityDisplayAndAdvanceLableView = {
        let view = ActivityDisplayAndAdvanceLableView(frame: .zero)
        return view
    }()

    // 新品类型筛选
    class func newBookfilterCategoryCodeImage(categoryCode: String) -> UIImage? {
        switch categoryCode {
        case "A1"://少儿
            return R.image.nb_wx_se()
        case "A3"://生活
            return R.image.nb_sh_mark()
        case "A9"://心理心灵
            return R.image.nb_wlxl_mark()
        case "A2"://文学
            return R.image.nb_wx_mark()
        case "A4"://艺术
            return R.image.nb_ys_mark()
        case "A5"://设计
            return R.image.nb_sj_mark()
        case "A8"://经济管理
            return R.image.nb_jjgl_mark()
        case "A7"://科技
            return R.image.nb_kj_mark()
        case "A6"://社科
            return R.image.nb_sk_mark()
//        case "BR"://不二生活
//            return R.image.nb_besh_mark()
//        case "WW"://不二生活
//            return R.image.nb_besh_mark()
        case "HDQB0101"://少儿
            return R.image.nb_wx_se()
        case "B6"://漫画
            return R.image.nb_mh_mark()
        default:
            return nil
        }
    }
}
