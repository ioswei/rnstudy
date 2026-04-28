//
//  SKUComponentBaseView.swift
//  SISYPHE
//
//  Created by 王科茗 on 2023/11/10.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QiPhoneX
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import UIKit
import MarqueeLabel
import SiSYPHEUIKit

class SKUComponentBaseView: CardPopBaseView {
    var lifeModel: LifeModel!
    
    // MARK: - properties
    var kConfirmText: String = "确 定"
    
    private static let kHeaderHeight: CGFloat = 159
    static let kBottomHeight: CGFloat = QiPhoneX ? 97 : 72
    
    lazy var photoBrowserAnimator: PhotoBrowserAnimator = PhotoBrowserAnimator()
    lazy var preSaleFlag = UILabel.advanceBuyLabel()
    
    // MARK: - Lazy UI
    lazy var headerView = UIView().then { headerView in
        headerView.addSubviews([self.coverImageView, self.priceLabel,self.standardPriceLabel])
        self.coverImageView.snp.makeConstraints { maker in
            maker.leading.top.equalToSuperview().offset(16)
            maker.size.equalTo(CGSize(width: 90, height: 135))
        }
    }
    
    /// 单品赠送
    lazy var giftView: SKUGiveGiftsView = {
        let giftView = SKUGiveGiftsView()
        giftView.delegate = self
        return giftView
    }()
    
    lazy var coverImageView = ImageShadowBaseView().then { imageView in
        imageView.style = ImageShadowBaseViewStyle.high.shadowLayerType
        imageView.addSubview(self.preSaleFlag)
    }
    
    lazy var priceLabel = UILabel().then { label in
        label.textColor = .xC50000
        label.font = .sBold(14)
    }
    
    lazy var standardPriceLabel = UILabel().then { label in
        label.textColor = .adapterColor("#979797")
        label.font = .sRegular(12)
        label.isHidden = true
    }
    
    lazy var nameLabel = UILabel().then { label in
        label.textColor = .xBlack(0.9)
        label.numberOfLines = 2
        label.font = .sBold(14)
    }
    
    lazy var authorLabel = UILabel().then { label in
        label.textColor = .xBlack(0.5)
        label.font = .sRegular(12)
    }
    
    lazy var pressLabel = UILabel().then { label in
        label.textColor = .xBlack(0.5)
        label.font = .sRegular(12)
    }
    
    lazy var stateLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .x7A7A7A
        label.isHidden = true
    }
    
    lazy var combCountLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .black
        label.isHidden = true
    }
    
    lazy var cutMoneyContentView = UIView().then { view in
        view.backgroundColor = .adapterColor("#D7A462", 0.1)
        view.cornerRadius = 8
        view.isHidden = true
    }
    
    lazy var discountLabel = UILabel().then { label in
        label.font = .xRegular(10)
        label.textColor = .adapterColor("#D19E58")
    }
    
    lazy var bottomButtonsView: UIView = {
        let view = UIView()
        view.backgroundColor = .clear
        view.cornerRadius = 4.sfit
        return view
    }()
    
    lazy var bottomView = UIView().then { bottomView in
        
        bottomView.addSubview(bottomButtonsView)
        bottomButtonsView.addSubview(self.selectbuyButton)
        bottomButtonsView.addSubview(self.confirmButton)
        bottomButtonsView.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(16.sfit)
            maker.trailing.equalToSuperview().offset(-16.sfit)
            maker.top.equalToSuperview().offset(23)
            maker.height.equalTo(40.sfit)
        }
        
        bottomView.addSubview(self.presalesTipsLabel)
        self.presalesTipsLabel.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.bottom.equalTo(self.bottomButtonsView.snp.top).offset(-5)
        }
        
        self.confirmButton.snp.makeConstraints { maker in
            maker.leading.equalToSuperview()
            maker.trailing.equalToSuperview()
            maker.top.equalToSuperview()
            maker.height.equalTo(40.sfit)
        }
    }
    
    lazy var presalesTipsLabel = UILabel().then { label in
        label.font = .xRegular(13)
        label.textColor = .xC1C1C1
        label.textAlignment = .center
        label.text = "温馨提示：预售商品暂不支持加入购物车"
        label.isHidden = true
    }
    
    lazy var confirmButton = SKUActionTypeButton().then { button in
        button.titleLabel?.font = .font_label_02_500()
        button.si.backgroundColor(.color_background_brand_tertiary_6, for: .normal)
        button.si.backgroundColor(UIColor.color_background_gray_3, for: .disabled)
        button.setTitle(kConfirmText, for: .normal)
    }
    
    /// 当前选中规格
    lazy var selDesLabel = UILabel().then { label in
        label.textColor = .xBlack(1.0)
        label.font = .xRegular(12)
    }
    
    /// 当前为规格弹出时 的 加入购物车按钮
    lazy var selectbuyButton = UIButton().then { button in
        button.titleLabel?.font = .font_label_02_500()
        button.si.backgroundColor(.color_background_brand_tertiary_1, for: .normal)
        button.setTitle("加入购物车", for: .normal)
        button.setTitleColor(.color_text_icon_brand_tertiary, for: .normal)
        button.isHidden = true
    }
    
    lazy var collectionView: UICollectionView = {
        let layout = VerticalLeftAlignmentFlowLayout()
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .white
        collectionView.showsVerticalScrollIndicator = false
        collectionView.allowsMultipleSelection = true
        collectionView.register(cellWithClass: SKUCounterCell.self)
        collectionView.register(cellWithClass: SKUPromotionCell.self)
        collectionView.register(cellWithClass: SKUPropertyValueCell.self)
        collectionView.register(cellWithClass: SKUGiftServiceCell.self)
        collectionView.register(cellWithClass: SKUGoodsGroupCell.self)
        collectionView.register(supplementaryViewOfKind: UICollectionView.elementKindSectionHeader,
                                withClass: SKUPropertyNameView.self)
        return collectionView
    }()
    
    
    // 售卖渠道
    lazy var saleChannelView = UIView().then { view in
        view.backgroundColor = UIColor(hex: 0xFEF4F4)
        view.addSubview(self.saleChannelLabel)
        self.saleChannelLabel.snp.makeConstraints { maker in
            maker.center.equalToSuperview()
            maker.left.equalTo(16)
            maker.right.equalTo(-16)
        }
        view.isHidden = true
    }
    
    lazy var saleChannelLabel = MarqueeLabel().then { label in
        label.textColor = .xC50000
        label.font = .xRegular(12)
        label.trailingBuffer = QWidthScreen / 3
        label.speed = .rate(40)
        label.textAlignment = .center
        label.text = ""
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backViewHeight = QHeightScreen * 0.8
        isbackDismiss = true
        backView.addSubviews([headerView, collectionView, bottomView, saleChannelView])
        headerView.snp.makeConstraints { maker in
            maker.leading.top.trailing.equalToSuperview()
            maker.height.equalTo(Self.kHeaderHeight)
        }
        bottomView.snp.makeConstraints { maker in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.height.equalTo(Self.kBottomHeight)
        }
        saleChannelView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.bottom.equalTo(bottomView.snp.top).offset(11)
            make.height.equalTo(28)
        }
        
        collectionView.snp.makeConstraints { maker in
            maker.leading.trailing.equalToSuperview()
            maker.top.equalTo(headerView.snp.bottom).offset(0)
            maker.bottom.equalTo(bottomView.snp.top)
        }
    }
    
    func layoutUI() {
        headerView.addSubviews([nameLabel, authorLabel, pressLabel, stateLabel, combCountLabel, selDesLabel])
        nameLabel.snp.makeConstraints { maker in
            maker.left.equalTo(self.priceLabel)
            maker.top.equalTo(self.coverImageView)
            maker.trailing.equalToSuperview().offset(-16)
        }
        authorLabel.snp.makeConstraints { maker in
            maker.left.right.equalTo(self.nameLabel)
            maker.top.equalTo(self.nameLabel.snp.bottom).offset(10)
        }
        pressLabel.snp.makeConstraints { maker in
            maker.left.right.equalTo(self.authorLabel)
            maker.top.equalTo(self.authorLabel.snp.bottom).offset(5)
        }
        stateLabel.snp.makeConstraints { maker in
            maker.left.equalTo(self.priceLabel)
            maker.centerY.equalTo(self.coverImageView)
        }
        combCountLabel.snp.makeConstraints { make in
            make.left.equalTo(self.nameLabel)
            make.centerY.equalTo(self.coverImageView)
        }
        
        selDesLabel.snp.makeConstraints { make in
            make.left.equalTo(self.nameLabel)
            make.bottom.equalTo(self.coverImageView)
            make.trailing.equalToSuperview().offset(-16)
        }
        
        headerView.addSubview(cutMoneyContentView)
        cutMoneyContentView.addSubview(discountLabel)
        cutMoneyContentView.snp.makeConstraints { make in
            make.left.equalTo(priceLabel.snp.right).offset(4)
            make.centerY.equalTo(priceLabel)
            make.height.equalTo(16)
        }
        
        discountLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(8)
            make.top.bottom.equalToSuperview()
            make.right.equalToSuperview().offset(-8)
        }
    }
    
    /// 更新显示单品赠送活动
    func updateGift(show: Bool) {
        if show {
            backView.addSubview(giftView)
            giftView.snp.makeConstraints { make in
                make.height.equalTo(SKUGiveGiftsView.cellHeight())
                make.left.right.equalToSuperview()
                make.top.equalTo(headerView.snp.bottom)
            }
            
            collectionView.snp.updateConstraints { maker in
                maker.top.equalTo(headerView.snp.bottom).offset(SKUGiveGiftsView.cellHeight())
            }
        } else {
            if let _ = giftView.superview {
                giftView.removeFromSuperview()
                collectionView.snp.updateConstraints { maker in
                    maker.top.equalTo(headerView.snp.bottom).offset(0)
                }
            }
        }
    }
    
    override func gestureRecognizerShouldBegin(_ gestureRecognizer: UIGestureRecognizer) -> Bool {
        endEditing(true)
        return super.gestureRecognizerShouldBegin(gestureRecognizer)
    }
    
    func selectedGiftAction(_ model: ProductActivityModel) {
        
    }
    
}

extension SKUComponentBaseView: SKUGiveGiftsDelegate {
    func selectedGiftActionDelegate(_ model: ProductActivityModel) {
        selectedGiftAction(model)
    }
}

protocol SKUGiveGiftsDelegate: AnyObject {
    func selectedGiftActionDelegate(_ model: ProductActivityModel)
}

//MARK: - 单品赠送
class SKUGiveGiftsView: UIView {
    
    var giftModel: ProductActivityModel = ProductActivityModel()
    
    weak var delegate: SKUGiveGiftsDelegate?
    
    lazy var contentView: UIView = {
        let view = UIView()
        view.backgroundColor = .color_background_brand_tertiary_1
        view.cornerRadius = .radius_s
        return view
    }()
    
    lazy var markImgView: UIImageView = {
        let imgView = UIImageView(image: R.image.icon_sale_gift())
        imgView.contentMode = .scaleAspectFill
        return imgView
    }()
    
    lazy var titleLabel: UILabel = {
        let label = UILabel(text: "赠品活动名称赠品活动名称赠品活动名称赠品活动名称")
        label.font = .font_label_03_400()
        label.textColor = .color_text_icon_brand_tertiary
        label.setContentCompressionResistancePriority(.defaultLow, for: .horizontal)
        return label
    }()
    
    lazy var ruleLabel: UILabel = {
        let label = UILabel(text: "")
        label.font = .font_label_03_400()
        label.textColor = .color_text_icon_brand_tertiary
        label.setContentCompressionResistancePriority(.required, for: .horizontal)
        return label
    }()
    
    lazy var changeButton: SITextButton = {
        let button = SITextButton(size: .S)
        button.setTitle("更换赠品", .selected)
        button.setImage(SIKitIcon(.chevron_right), .selected, .center)
        button.setColor(.color_text_icon_brand_tertiary, .selected)
        button.addTarget(self, action: #selector(actionDelegate), for: .touchUpInside)
        return button
    }()
    
    let noStockLabel = UILabel().then { label in
        label.font = .font_label_03_400()
        label.textColor = .color_text_icon_black_4
        label.lineBreakMode = .byCharWrapping
        label.text = "赠品已领完"
        label.isHidden = true
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        
        viewLayout()
        bind()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        addSubview(contentView)
        contentView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: SpacingMacro.spacing_xxs, left: SpacingMacro.spacing_m, bottom: SpacingMacro.spacing_xs, right: SpacingMacro.spacing_m))
        }
        
        contentView.addSubviews([markImgView, titleLabel, ruleLabel, changeButton, noStockLabel])
        markImgView.snp.makeConstraints { make in
            make.left.top.bottom.equalToSuperview()
            make.width.equalTo(32.sfit)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.top.bottom.equalToSuperview()
            make.left.equalTo(markImgView.snp.right).offset(SpacingMacro.spacing_xs)
        }
        
        ruleLabel.snp.makeConstraints { make in
            make.top.bottom.equalToSuperview()
            make.left.equalTo(titleLabel.snp.right)
            make.right.lessThanOrEqualTo(changeButton.snp.left).offset(-SpacingMacro.spacing_xs)
        }
        
        changeButton.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_xxs)
            make.width.equalTo(64.sfit)
        }
        
        noStockLabel.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_s)
            make.centerY.equalToSuperview()
        }
        
    }
    
    func bind() {
        
    }
    
    public func setupGiftModel(_ model: ProductActivityModel) {
        giftModel = model
        noStockLabel.isHidden = true
        
        titleLabel.text = model.visibleName
        ruleLabel.text = model.ruleConditionText.isEmpty ? "" : "，\(model.ruleConditionText)"
        if model.activityCategory == .EACH_REACH_GIFT {
            changeButton.setTitle("查看赠品", .selected)
            changeButton.isSelected = true
        } else {
            if model.giftStatus == 0 {
                changeButton.isSelected = false
            } else {
                changeButton.setTitle("更换赠品", .selected)
                changeButton.isSelected = true
            }
        }
        
        noStockLabel.isHidden = !model.nostock
        
        if !model.isCanJoin && !model.nostock {
            
            changeButton.isHidden = true
            
            ruleLabel.snp.updateConstraints { make in
                make.right.lessThanOrEqualTo(changeButton.snp.left).offset(64.sfit)
            }
        } else {
            
            changeButton.isHidden = model.nostock
            
            ruleLabel.snp.updateConstraints { make in
                make.right.lessThanOrEqualTo(changeButton.snp.left).offset(-SpacingMacro.spacing_xs)
            }
        }
        
    }
    
    @objc func actionDelegate() {
        if giftModel.isCanJoin {
            delegate?.selectedGiftActionDelegate(giftModel)
        } else {
            SIToast.makeToast("当前不满足活动条件！", .failure)
        }
        
    }
    
    class func cellHeight() -> CGFloat {
        return 36.sfit
    }
    
}
