//
//  OfflineOrderDetailGoodsCell.swift
//  SISYPHE
//
//  Created by Link on 2023/2/24.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.DisposeBag
import RxCocoa
import let SiSYPHEBase.kMargin
import SnapKit
import SwifterSwift
import Then
import UIKit


class OfflineOrderDetailGoodsCell: UITableViewCell {
    var disposeBag = DisposeBag()
    var state: QOrderReposeState = .unpay
    var orderNo = ""
    
    var model: OfflineGoodsModel = OfflineGoodsModel() {
        didSet {
            self.titleLabel.numberOfLines = 2
            
            if model.showStyleType == .book { // 图书
                publisherLabel.isHidden = false
                authorLabel.isHidden = false
                self.titleLabel.numberOfLines = !model.specsName.isEmpty ? 1 : 2
            } else if model.showStyleType == .life {
                publisherLabel.isHidden = true
                authorLabel.isHidden = true
                self.titleLabel.numberOfLines = !model.specsName.isEmpty ? 1 : 2
            } else if model.firstCategory == .VC { // 储值卡
                authorLabel.isHidden = false
            }
            
            if model.showStyleType == .life {
                iconView.snp.updateConstraints { make in
                    make.size.equalTo(CGSize(width: 80, height: 80))
                }
            } else {
                iconView.snp.updateConstraints { make in
                    make.size.equalTo(CGSize(width: 80, height: 121))
                }
            }
            
            self.iconView.exp_loadImagePath(path: model.imgUrl, placeholder: model.placHolderImage)
            
            self.titleLabel.text = model.name
            if model.firstCategory == .VC { // 储值卡
                self.authorLabel.text = model.cardNum
            }else{
                self.authorLabel.text = model.authorDisplayText
            }
            self.publisherLabel.text = model.publisherName
            let numberString = "x\(model.num)"
            self.numberLabel.text = numberString
            self.numberPreSaleLabel.attributedText = "预订数量 \(numberString)".masString(masString: " \(numberString)", color: .x7A7A7A, font: .xRegular(14))
            
            self.lifeSpuLbl.text = model.specsName // 非书属性 黄色 陶瓷
            self.lifeSpuLbl.isHidden = (self.lifeSpuLbl.text ?? "").isEmpty
            
            //售后状态
            if model.afterOrderSuccess {
                self.statueLabel.isHidden = false
                numberLabel.snp.remakeConstraints { (make) in
                    make.top.equalTo(statueLabel.snp.bottom).offset(4)
                    make.right.equalTo(-kMargin)
                }
            } else {
                numberLabel.snp.remakeConstraints { make in
                    make.top.equalTo(titleLabel)
                    make.right.equalTo(-kMargin)
                }
                self.statueLabel.isHidden = true
                self.statueLabel.text = numberString
            }
            
            let attr = NSMutableAttributedString(string: "￥\(String(format: "%.2f",model.originalPrice))")
            attr.addAttribute(.font, value: UIFont.sBold12, range: NSRange(location: 0, length: 1))
            attr.addAttribute(.font, value: UIFont.sBold14, range: NSRange(location: 1, length: attr.length-1))
            self.priceLabel.attributedText = attr
            self.priceLabel.textColor = .xC50000
        }
    }
    
    var orderType: MyOrderOfflineOrderType = .NONE {
        didSet {
            if orderType == .PRE_SALE_SELF_PICKUP {
                numberLabel.isHidden = true
                numberPreSaleLabel.isHidden = false
            } else {
                numberLabel.isHidden = false
                numberPreSaleLabel.isHidden = true
            }
        }
    }

    var cellType: DetailCellIdentify = .package{
        didSet{
            if cellType == .package || cellType == .addition{
                self.priceLabel.isHidden = false
            }else{
                self.priceLabel.isHidden = true
            }
        }
    }

    func updateOrderDetialCons() {
        titleLabel.snp.remakeConstraints { make in
            make.top.equalTo(iconView)
            make.left.equalTo(iconView.snp.right).offset(12)
            make.right.equalTo(-48)
        }
        priceLabel.snp.remakeConstraints { make in
            make.left.equalTo(titleLabel)
            make.bottom.equalTo(iconView)
        }
        underlinePriceL.snp.remakeConstraints { make in
            make.left.equalTo(priceLabel.snp.right).offset(5)
            make.bottom.height.equalTo(priceLabel)
        }
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        viewLayout()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func prepareForReuse() {
        super.prepareForReuse()
        disposeBag = DisposeBag()
    }

    // MARK: - viewLayout

    func viewLayout() {
        contentView.addSubview(tagNameLbl)

        contentView.addSubview(lineView)
        lineView.snp.makeConstraints { make in
            make.left.equalTo(50)
            make.right.equalTo(-kMargin)
            make.centerY.equalTo(tagNameLbl)
            make.height.equalTo(0.5)
        }

        contentView.addSubview(underlinePriceL)
        contentView.addSubview(iconView) // 图片IMG
        iconView.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.left.equalTo(kMargin)
            make.size.equalTo(CGSize(width: 80, height: 121))
            make.bottom.equalTo(-kMargin)
        }
        
        contentView.addSubview(statueLabel)
        statueLabel.snp.makeConstraints { (make) in
            make.top.equalTo(iconView)
            make.right.equalTo(-kMargin)
            make.height.equalTo(20)
        }

        contentView.addSubview(titleLabel) // 标题
        titleLabel.snp.makeConstraints { make in
            make.top.equalTo(iconView)
            make.left.equalTo(iconView.snp.right).offset(12)
            make.right.equalTo(statueLabel.snp.left).offset(5)
        }

        contentView.addSubview(authorLabel) // 作者
        authorLabel.snp.makeConstraints { make in
            make.top.equalTo(titleLabel.snp.bottom).offset(4)
            make.left.equalTo(titleLabel)
            make.right.equalTo(titleLabel).offset(-12)
        }

        contentView.addSubview(publisherLabel) // 出版社
        publisherLabel.snp.makeConstraints { make in
            make.top.equalTo(authorLabel.snp.bottom).offset(4)
            make.left.right.equalTo(authorLabel)
        }

        contentView.addSubview(numberLabel)
        numberLabel.snp.makeConstraints { make in
            make.top.equalTo(titleLabel)
            make.right.equalTo(-kMargin)
        }
        
        contentView.addSubview(numberPreSaleLabel)
        numberPreSaleLabel.snp.makeConstraints { make in
            make.bottom.equalTo(iconView)
            make.right.equalTo(-kMargin)
        }
        
        contentView.addSubview(afterSaleStatueLabel)
        afterSaleStatueLabel.snp.makeConstraints { make in
            make.bottom.equalTo(iconView)
            make.right.equalTo(-kMargin)
            make.width.equalTo(80)
            make.height.equalTo(30)
        }

        contentView.addSubview(priceLabel)
        priceLabel.snp.remakeConstraints { make in
            make.left.equalTo(titleLabel)
            make.bottom.equalTo(iconView)
        }
        
        contentView.addSubview(lifeSpuLbl)
        lifeSpuLbl.snp.makeConstraints { (make) in
            make.top.equalTo(titleLabel.snp.bottom).offset(4)
            make.left.equalTo(titleLabel)
        }
    }

    func tagPrice(_ price: Double) -> NSMutableAttributedString? {
        let text = String(format: "¥ %0.2f", price)
        let attr = NSMutableAttributedString(string: text)
        attr.addAttribute(NSAttributedString.Key.strikethroughStyle, value: NSNumber(value: 1), range: NSRange(location: 0, length: text.count))
        return attr
    }

    // MARK: - lazy properties

    lazy var tagNameLbl: UILabel = {
        let tagLbl = UILabel()
        tagLbl.font = .xRegular(14)
        tagLbl.textColor = UIColor.black
        tagLbl.isHidden = true
        return tagLbl
    }()

    lazy var lineView: UIView = {
        let view = UIView()
        view.backgroundColor = .xF0F0F0
        view.isHidden = true
        return view
    }()

    lazy var iconView = ImageShadowBaseView().then { shadowBaseView in
        shadowBaseView.style = ImageShadowBaseViewStyle.high.shadowLayerType
    }

    lazy var titleLabel: UILabel = {
        let view = UILabel()
        view.font = .sBold14
        view.textColor = .xBlack(0.9)
        view.numberOfLines = 2

        return view
    }()

    lazy var underlinePriceL: UILabel = {
        let label = UILabel.label(.sBold12, textColor: UIColor.adapterColor("#CCCCCC"), text: "")
        label.isHidden = true
        return label
    }()

    lazy var authorLabel: UILabel = {
        let view = UILabel()
        view.font = .sRegular12
        view.textColor = .x7A7A7A
        view.numberOfLines = 1

        return view
    }()

    lazy var publisherLabel: UILabel = {
        let view = UILabel()
        view.font = .sRegular12
        view.textColor = .x7A7A7A
        view.numberOfLines = 1

        return view
    }()

    lazy var lifeSpuLbl: PaddingLabel = {
        let lable = PaddingLabel()
        lable.textColor = .x7A7A7A
        lable.font = .sRegular12
        lable.backgroundColor = .xF0F0F0
        lable.textInsets = UIEdgeInsets(top: 2, left: 8, bottom: 2, right: 8)
        lable.isHidden = true
        return lable
    }()
    
    lazy var priceLabel: UILabel = {
        let view = UILabel()
        view.font = .sBold14
        view.textColor = UIColor.black
        view.numberOfLines = 1

        return view
    }()

    lazy var numberLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(14)
        view.textColor = .x7A7A7A
        view.textAlignment = .right

        return view
    }()
    
    lazy var numberPreSaleLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(12)
        view.textColor = .x7A7A7A
        view.textAlignment = .right
        view.isHidden = true
        return view
    }()

    lazy var statueLabel: UILabel = {
        let view = UILabel()
        view.font = .xMedium(12)
        view.textColor = UIColor.x7A7A7A
        view.numberOfLines = 1
        view.textAlignment = .right
        view.isHidden = true
        view.text = "售后成功"
        return view
    }()

    // 1售后中 2已退款 状态显示
    lazy var afterSaleStatueLabel: UILabel = {
        let view = UILabel()
        view.font = .xMedium(12)
        view.textColor = .x7A7A7A
        view.numberOfLines = 1
        view.textAlignment = .right
        view.isHidden = true
        return view
    }()
}
