//
//  NewGoodsListContainerView.swift
//  SISYPHE
//
//  Created by 张传海 on 2024/11/1.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SiSYPHEUIKit
import let SiSYPHEBase.QWidthScreen

//MARK: - 2.7.0新版商品列表UI
class NewGoodsListContainerView: UIView {
    // *********混排*********
    /// 混排商品书本封面
    static let bookCoverSize: CGSize = .init(width: 80.sfit, height: 120.sfit)
    
    /// 混排商品文创封面
    static let culturalCoverSize: CGSize = .init(width: 80.sfit, height: 80.sfit)
    
    ///加入购物车的动画
    open weak var delegate: ShoppingCartAnimatedDelegate?
    
    // MARK: Properties
    
    /// 类型，默认混排
    var type: GoodsListContainerViewType = .combined
    
    /// 商品模型
    private var goodModel: NewSResultModel?
    
    /// 到货提醒
    var lifeModel = LifeViewModel()
    
    /// cell高度
    var cellHeight = SpacingMacro.spacing_xxs
    
    // MARK: lazy
    
    /// 封面
    lazy var coverImageView = UIImageView().then { shadowBaseView in
        shadowBaseView.contentMode = .scaleAspectFill
        shadowBaseView.clipsToBounds = true
        shadowBaseView.si.boderColor(.color_line_gray_2, boderWidth: 1)
    }
    
    /// 封面上的标签
    lazy var tagLabel = UILabel().then { label in
        label.textColor = .white
        label.font = .font_label_05_400()
        label.cornerRadius = 2.sfit
        label.backgroundColor = .adapterColor("#D90000")
    }
    
    lazy var titleLabel = UILabel().then { label in
        label.text = "秘密花园"
        label.textColor = .color_text_icon_black_1
        label.font = .font_title_serif_04_600()
        label.lastLineFillPercent = 0
    }
    
    lazy var describeLabel = UILabel().then { label in
        label.textColor = .color_text_icon_black_1
        label.font = .font_label_03_400()
        label.text = "励志强国精选好书"
    }
    
    lazy var authorLabel = UILabel().then { label in
        label.text = "[英]柯律格"
        label.textColor = .color_text_icon_black_4
        label.font = .font_label_05_400()
    }
    
    lazy var priceMarkLabel = UILabel().then { label in
        label.text = "¥"
        label.textColor = .color_text_icon_brand_tertiary
        label.font = UIFont.sRegular(11.sfit)
        label.setContentCompressionResistancePriority(.required, for: .horizontal)
    }
    
    lazy var priceLabel = UILabel().then { label in
        label.text = "23.00"
        label.textColor = .color_text_icon_brand_tertiary
        label.font = .font_price_04_600()
        label.setContentCompressionResistancePriority(.required, for: .horizontal)
    }
    
    /// 购物车按钮
    lazy var cartButton = SIIconButton(size: .M).then { button in
        button.append(SIKitIcon(.shopping_cart), .normal)
        button.addTarget(self, action: #selector(cartButtonClicked), for: .touchUpInside)
        button.setColor(.color_text_icon_brand_primary, .normal)
    }
    
    /// 到货提醒
    lazy var tipButton = SIOutlineButton(type: .gray, size: .S).then { button in
        button.setTitle("到货提醒", .normal)
        button.addTarget(self, action: #selector(tipButtonClicked), for: .touchUpInside)
        button.isHidden = true
    }
    
    ///排行
    lazy var bankView = NewGoodsListContainerRankItem()
    
    ///滚动
    lazy var marqueeView: FSPagerView = {
        let pagerView = FSPagerView()
        pagerView.automaticSlidingInterval = 5
        pagerView.scrollDirection = .vertical
        pagerView.isInfinite = !pagerView.isInfinite
        pagerView.removesInfiniteLoopForSingleItem = true
        pagerView.isScrollEnabled = false
        pagerView.register(SearchMarqueeCell.self, forCellWithReuseIdentifier: "SearchMarqueeCell")
        pagerView.delegate = self
        pagerView.dataSource = self
        pagerView.isUserInteractionEnabled = false
        pagerView.backgroundColor = .clear
        pagerView.setContentHuggingPriority(.defaultLow, for: .horizontal)
        return pagerView
    }()
    
    /// 标签列表
    lazy var tagsView = UIView()
    
    /// 内容 靠上布局部分
    lazy var mainTopView: UIView = {
        let topView = UIView()
        return topView
    }()
    
    /// 内容 靠下布局部分
    lazy var mainBottomView = UIView()
    
    // MARK: Class Method
    
    /// 混排列表不使用自适应时，获取高度
    /// - Parameter spuType: 商品类型
    /// - Returns: 高度
    class func height(spuType: Int) -> CGFloat {
        if spuType == 1 || spuType == 4 {
            return NewGoodsListContainerView.bookCoverSize.height
        }
        return NewGoodsListContainerView.culturalCoverSize.height
    }
    
    // MARK: init
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
        
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    // MARK: viewLayout
    
    func viewLayout() {
        backgroundColor = .clear
        
        addSubviews([coverImageView, mainTopView, mainBottomView, cartButton, tipButton])
        mainBottomView.addSubviews([priceMarkLabel, priceLabel, tagsView, marqueeView])
        mainTopView.addSubviews([titleLabel, describeLabel, authorLabel, bankView])
        
        coverImageView.snp.makeConstraints { make in
            make.top.left.equalToSuperview()
            make.size.equalTo(NewGoodsListContainerView.bookCoverSize)
        }
        coverImageView.enableFindSimilarBooksGesture(self)
        
        cartButton.snp.makeConstraints { make in
            make.right.bottom.equalToSuperview()
        }
        
        tipButton.snp.makeConstraints { make in
            make.right.equalToSuperview()
            make.bottom.equalToSuperview().offset(-7.sfit)
        }
        
        mainTopView.snp.makeConstraints { make in
            make.left.equalTo(coverImageView.snp.right).offset(SpacingMacro.spacing_s)
            make.top.right.equalToSuperview()
            make.height.equalTo(86.sfit)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.left.right.top.equalToSuperview()
            make.height.equalTo(UIFont.font_title_serif_04_600().slineHeight)
        }
        
        describeLabel.snp.makeConstraints { make in
            make.top.equalTo(titleLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
            make.left.right.equalTo(titleLabel)
            make.height.equalTo(UIFont.font_label_03_400().slineHeight)
        }
        
        authorLabel.snp.makeConstraints { make in
            make.top.equalTo(describeLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
            make.left.right.equalTo(titleLabel)
            make.height.equalTo(UIFont.font_label_05_400().slineHeight)
        }
        
        bankView.snp.makeConstraints { make in
            make.top.equalTo(authorLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
            make.left.equalTo(titleLabel.snp.left)
            make.height.equalTo(22.sfit)
        }
        
        mainBottomView.snp.makeConstraints { make in
            make.left.equalTo(mainTopView)
            make.right.equalToSuperview().offset(-30.sfit)
            make.top.greaterThanOrEqualTo(mainTopView.snp.bottom).offset(SpacingMacro.spacing_xxs)
            make.bottom.equalToSuperview()
        }
        
        priceMarkLabel.snp.makeConstraints { make in
            make.left.equalToSuperview()
            make.top.equalToSuperview().offset(1.sfit)
            make.height.equalTo(priceLabel)
        }
        
        priceLabel.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.left.equalTo(priceMarkLabel.snp.right).offset(1.sfit)
            make.height.equalTo(UIFont.font_price_04_600().slineHeight)
        }
        
        tagsView.snp.makeConstraints { make in
            make.left.bottom.equalToSuperview()
            make.height.equalTo(14.sfit)
            make.top.equalTo(priceLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
            make.width.equalToSuperview()
        }
        
        marqueeView.snp.makeConstraints { make in
            make.left.equalTo(priceLabel.snp.right).offset(SpacingMacro.spacing_xs)
            make.centerY.height.equalTo(priceLabel)
            make.right.equalToSuperview()
        }
        
        snp.makeConstraints { make in
            make.height.greaterThanOrEqualTo(NewGoodsListContainerView.bookCoverSize.height)
        }
        
        coverImageView.addSubview(tagLabel)
        tagLabel.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(SpacingMacro.spacing_xs)
            make.left.equalToSuperview().offset(SpacingMacro.spacing_xxs)
            make.height.equalTo(14.sfit)
        }
    }
    
    // MARK: Action
    /// 购物车
    @objc func cartButtonClicked() {
        cartButtonPressed()
    }
    
    /// 到货提醒
    @objc func tipButtonClicked() {
        if let model = goodModel, QLink.hasJumpLogin() {
            lifeModel.fetchRemindToggle(spuCode: model.spuCode, skuCode: nil)
        }
    }
    
    //MARK: - super
    /// 点击加入购物车按钮事件
    open func cartButtonPressed() {
        if let model = goodModel, QLink.hasJumpLogin() {
            let snapshotModel = SKUInfoModel()
            snapshotModel.spuName = model.title
            snapshotModel.imgUrl = model.imgUrl
            snapshotModel.salePrice = "\(model.price)"
            snapshotModel.spuType = model.spuType
            let skuSheet = SKUSheet.show(spuCode: model.spuCode,
                                         usageChannel: .CART,
                                         snapshotModel: snapshotModel)
            skuSheet?.addToCartSucc = { [weak self] _ in
                guard let `self` = self else { return }
                self.delegate?.addShoppingCartAnimated(goodImgView: self.coverImageView)
            }
            //            SKUComponent.show(from: si.getCurrentVC() ?? UIViewController(), spuCode: model.spuCode, actionStyle: .cart, lifeModelLoaded: { [weak self] loadLifeModel in
            //                guard let `self` = self else { return }
            //                self.delegate?.addShoppingCartAnimated(goodImgView: self.coverImageView)
            //            })
        }
    }
    
}

extension NewGoodsListContainerView {
    /// 模型赋值
    /// - Parameter model: 模型
    func config(model: NewSResultModel) {
        //        if model == goodModel {
        //            return
        //        }
        goodModel = model
        titleLabel.text = model.title
        describeLabel.text = model.recommendInfo
        authorLabel.text = model.goodsInfo
        bankView.titleLabel.text = model.rankInfo
        bankView.isHidden = model.rankInfo.isEmpty
        
        coverImageView.si.loadGoodsImagePath(path: model.imgUrl, type: (model.spuType == 1 || model.spuType == 4) ? .book : .cultural)
        
        tagLabel.text = " \(model.guideTag) "
        tagLabel.isHidden = model.guideTag.isEmpty
        
        marqueeView.reloadData()
        
        updatePriceAttribute()
        updateCartTipButtonSnp()
        resetBookGoodsImgSnp()
        resetMainTopLayout()
        setupActiveTagList()
    }
    
    /// 更新约束
    func resetMainTopLayout() {
        
        var topHeight = 0.0
        topHeight += UIFont.font_title_serif_04_600().slineHeight
        
        if !(goodModel?.recommendInfo.isEmpty ?? true) {
            topHeight += UIFont.font_label_03_400().slineHeight
            topHeight += SpacingMacro.spacing_xxs
            describeLabel.snp.updateConstraints { make in
                make.top.equalTo(titleLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
                make.height.equalTo(UIFont.font_label_03_400().slineHeight)
            }
        } else {
            describeLabel.snp.updateConstraints { make in
                make.top.equalTo(titleLabel.snp.bottom)
                make.height.equalTo(0)
            }
        }
        
        if !(goodModel?.goodsInfo.isEmpty ?? true) {
            topHeight += UIFont.font_label_05_400().slineHeight
            topHeight += SpacingMacro.spacing_xxs
            authorLabel.snp.updateConstraints { make in
                make.top.equalTo(describeLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
                make.height.equalTo(UIFont.font_label_05_400().slineHeight)
            }
        } else {
            authorLabel.snp.updateConstraints { make in
                make.top.equalTo(describeLabel.snp.bottom)
                make.height.equalTo(0)
            }
        }
        
        if !(goodModel?.rankInfo.isEmpty ?? true) {
            topHeight += 22.sfit
            topHeight += SpacingMacro.spacing_xxs
            bankView.snp.updateConstraints { make in
                make.top.equalTo(authorLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
                make.height.equalTo(22.sfit)
            }
        } else {
            bankView.snp.updateConstraints { make in
                make.top.equalTo(authorLabel.snp.bottom)
                make.height.equalTo(0)
            }
        }
        
        mainTopView.snp.updateConstraints { make in
            make.height.equalTo(topHeight)
        }
        
        cellHeight += topHeight
        
    }
    
    ///更新券活动
    func setupActiveTagList() {
        tagsView.subviews.forEach({ $0.removeFromSuperview() })
        
        if let tags = goodModel?.marketingTagList {
            
            if !(goodModel?.presale ?? false) && tags.isEmpty {
                
                tagsView.snp.updateConstraints { make in
                    make.height.equalTo(2.sfit)
                }
                cellHeight += 2.sfit
                return
            }
            
            tagsView.snp.updateConstraints { make in
                make.height.equalTo(14.sfit)
            }
            cellHeight += 14.sfit
            cellHeight += SpacingMacro.spacing_xxs
            ///最大宽度
            let sellOut = goodModel?.soldOut ?? false
            let right = sellOut ? 48.sfit : 30.sfit
            let maxW = QWidthScreen - 104.sfit - right
            ///当前已用
            var useW = 0.0
            
            var lastView: UILabel?
            if goodModel?.presale ?? false {
                let label = UILabel()
                label.text = " 预售 "
                label.font = .font_label_05_400()
                label.textColor = .white
                label.backgroundColor = .adapterColor("#D90000")
                label.cornerRadius = 2.sfit
                tagsView.addSubview(label)
                label.snp.makeConstraints { make in
                    make.left.equalToSuperview()
                    make.height.equalTo(14.sfit)
                    make.top.equalToSuperview()
                }
                lastView = label
                useW = 28.sfit
            }
            
            tags.enumerated().forEach({ (index, tag) in
                let label = UILabel()
                label.text = " \(tag) "
                label.font = .font_label_05_400()
                label.si.boderColor(.adapterColor("#D90000"), boderWidth: 1)
                label.textColor = .adapterColor("#D90000")
                label.cornerRadius = 2.sfit
                ///计算位置
                let labelW = (label.text?.si.widthForComment(font: .font_label_05_400()) ?? 4.sfit) + SpacingMacro.spacing_xxs
                useW += labelW
                if useW > maxW {
                    return
                }
                tagsView.addSubview(label)
                label.snp.makeConstraints { make in
                    if let last = lastView {
                        make.left.equalTo(last.snp.right).offset(SpacingMacro.spacing_xxs)
                    } else {
                        make.left.equalToSuperview()
                    }
                    make.height.equalTo(14.sfit)
                    make.top.equalToSuperview()
                }
                lastView = label
            })
        }
        
    }
    
    ///更新封面的约束
    func resetBookGoodsImgSnp() {
        
        if let spuType = goodModel?.spuType {
            let size = (spuType == 1 || spuType == 4) ? NewGoodsListContainerView.bookCoverSize : NewGoodsListContainerView.culturalCoverSize
            coverImageView.snp.updateConstraints { make in
                make.size.equalTo(size)
            }
            
            snp.updateConstraints { make in
                make.height.greaterThanOrEqualTo(size.height)
            }
        }
        
    }
    
    ///更新价格显示
    func updatePriceAttribute() {
        
        if let price = goodModel?.priceFormat {
            let priceAtt = NSMutableAttributedString(string: "\(price)")
            priceAtt.addAttribute(.font, value: UIFont.font_price_04_600(), range: NSRange(location: 0, length: priceAtt.length))
            priceAtt.addAttribute(.font, value: UIFont.font_price_05_600(), range: NSRange(location: priceAtt.length - 3, length: 3))
            priceLabel.attributedText = priceAtt
            cellHeight += UIFont.font_price_04_600().slineHeight
        }
        
    }
    
    ///更新加购按钮
    func updateCartTipButtonSnp() {
        if let sellOut = goodModel?.soldOut {
            cartButton.isHidden = sellOut
            tipButton.isHidden = !sellOut
            let right = sellOut ? -48.sfit : -30.sfit
            mainBottomView.snp.updateConstraints { make in
                make.right.equalToSuperview().offset(right)
            }
        }
    }
    
}

extension NewGoodsListContainerView: FSPagerViewDelegate, FSPagerViewDataSource {
    func numberOfItems(in pagerView: FSPagerView) -> Int {
        return goodModel?.rollingCopyList.count ?? 0
    }
    
    func pagerView(_ pagerView: FSPagerView, cellForItemAt index: Int) -> FSPagerViewCell {
        let cell = pagerView.dequeueReusableCell(withReuseIdentifier: "SearchMarqueeCell", at: index) as! SearchMarqueeCell
        cell.backgroundColor = .clear
        cell.contentView.backgroundColor = .clear
        cell.titleLabel.font = .font_label_05_400()
        cell.snpBottom = true
        if let dataArray = goodModel?.rollingCopyList {
            cell.titleLabel.text = dataArray[index]
        }
        
        cell.titleLabel.textColor = .color_text_icon_black_3
        cell.isUserInteractionEnabled = false
        return cell
    }
    
    func pagerView(_ pagerView: FSPagerView, didEndDisplaying cell: FSPagerViewCell, forItemAt index: Int) {
        
        
    }
}

//MARK: - 找相似
extension NewGoodsListContainerView: FindSimilarBooksProvider {
    var coverURL: URL? {
        goodModel?.imgUrl.url
    }
    
    var name: String {
        goodModel?.title ?? ""
    }
    
    var spuCode: String {
        goodModel?.spuCode ?? ""
    }
    
    var spuType: Int {
        goodModel?.spuType ?? 0
    }
}


//MARK: - 排行标签
class NewGoodsListContainerRankItem: UIView {
    
    /// 标签图片
    lazy var markImgView: UIImageView = {
        let imgView = UIImageView(image: R.image.icon_bank_mark())
        return imgView
    }()
    
    ///榜单
    lazy var titleLabel: UILabel = {
        let label = UILabel(text: "文学新书榜第1名")
        label.font = .font_label_03_400()
        label.textColor = .color_text_icon_brand_secondary
        return label
    }()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        cornerRadius = SpacingMacro.radius_s
        backgroundColor = .color_background_brand_secondary_1
        viewLayout()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        addSubviews([markImgView, titleLabel])
        markImgView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(SpacingMacro.spacing_xs)
            make.centerY.equalToSuperview()
            make.size.equalTo(CGSize(width: 12.sfit, height: 12.sfit))
        }
        
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(markImgView.snp.right).offset(SpacingMacro.spacing_xxs)
            make.height.equalTo(UIFont.font_label_03_400().slineHeight)
            make.centerY.equalToSuperview()
            make.right.equalToSuperview().inset(SpacingMacro.spacing_xxs)
        }
        
        snp.makeConstraints { make in
            make.height.equalTo(22.sfit)
        }
        
    }
    
}
