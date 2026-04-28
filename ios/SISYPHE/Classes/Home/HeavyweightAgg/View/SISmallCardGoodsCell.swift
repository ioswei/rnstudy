//
//  SISmallCardGoodsCellTableViewCell.swift
//  SISYPHE
//
//  Created by blank on 2024/6/5.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEBase
import SiSYPHEUIKit
import UIKit

class SISmallCardGoodsCell: BaseCell {
    override var model: Any? {
        didSet {
            if let model = model, let data = model as? SISmallCardGoodsModel {
                dataModel = data
                goodsImageView.cornerRadius = data.contentType == 3 ? .radius_s :0
                goodsImageView.si.loadBookImagePath(path: data.appImage.resizeImage(120.sfit, 60, 1.5))
                goodsNameLabel.text = data.spuName
                authorLabel.text = data.authorName
                pressLabel.text = data.pressName
                authorLabel.isHidden = data.contentType == 3
                pressLabel.isHidden = data.contentType == 3
                recommendLabel.text = data.recommendation9w
                recommendLabel.snp.remakeConstraints { make in
                    make.left.equalTo(goodsNameLabel)
                    if data.contentType == 3  {
                        make.top.equalTo(goodsNameLabel.snp.bottom).offset(SpacingMacro.spacing_xs)
                    } else{
                        make.top.equalTo(pressLabel.snp.bottom).offset(SpacingMacro.spacing_xs)
                    }
                    make.right.equalTo(-SpacingMacro.spacing_m)
                }
                updateTagView(data)
                timeLabel.isHidden = data.pressDate.isEmpty ? true : false
                timeLabel.text = "预计上市时间:\(data.pressDate)"
            }
        }
    }
    
    private var dataModel: SISmallCardGoodsModel?
    
    override func viewLayout() {
        contentView.addSubviews([goodsShadowView, goodsImageView, goodsNameLabel, authorLabel, pressLabel, recommendLabel, tagView, timeLabel])
        goodsShadowView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 100.sfit, height: SIImageType.book.getHeight(100.sfit)))
            make.left.equalTo(SpacingMacro.spacing_m)
            make.top.equalToSuperview()
            make.bottom.equalToSuperview().offset(-SpacingMacro.spacing_s)
        }
        
        goodsImageView.snp.makeConstraints { make in
            make.size.centerX.centerY.equalTo(goodsShadowView)
        }
        goodsNameLabel.snp.makeConstraints { make in
            make.left.equalTo(goodsShadowView.snp.right).offset(SpacingMacro.spacing_s)
            make.right.equalTo(-SpacingMacro.spacing_m)
            make.top.equalToSuperview()
        }
        authorLabel.snp.makeConstraints { make in
            make.left.equalTo(goodsNameLabel)
            make.top.equalTo(goodsNameLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
            make.right.equalTo(-SpacingMacro.spacing_m)
        }
        pressLabel.snp.makeConstraints { make in
            make.left.equalTo(goodsNameLabel)
            make.top.equalTo(authorLabel.snp.bottom).offset(SpacingMacro.spacing_xxs)
            make.right.equalTo(-SpacingMacro.spacing_m)
        }
        recommendLabel.snp.makeConstraints { make in
            make.left.equalTo(goodsNameLabel)
            make.top.equalTo(pressLabel.snp.bottom).offset(SpacingMacro.spacing_xs)
            make.right.equalTo(-SpacingMacro.spacing_m)
        }
        tagView.snp.makeConstraints { make in
            make.left.equalTo(goodsNameLabel)
            make.top.equalTo(recommendLabel.snp.bottom)
            make.right.equalTo(-SpacingMacro.spacing_m)
        }
        timeLabel.snp.makeConstraints { make in
            make.left.equalTo(goodsNameLabel)
            make.top.equalTo(tagView.snp.bottom).offset(SpacingMacro.spacing_xs)
            make.right.equalTo(-SpacingMacro.spacing_m)
        }
        
        goodsImageView.enableFindSimilarBooksGesture(self)
    }
    
    private func updateTagView(_ model: SISmallCardGoodsModel) {
        tagView.removeSubviews()
        var array: [String] = []
        var widthArray: [CGFloat] = []
        var textColorArray: [UIColor] = []
        let showWidth = QWidthScreen - 120.sfit - 2 * SpacingMacro.spacing_m - SpacingMacro.spacing_s
        
        if !model.exclusiveInfo.isEmpty {
            array.append(model.exclusiveInfo)
            widthArray.append(min(showWidth, model.exclusiveInfo.si.widthForComment(font: UIFont.font_label_05_400())))
            textColorArray.append(UIColor.adapterColor("#008A07"))
        }
        if !model.sellWellInfo.isEmpty {
            array.append(model.sellWellInfo)
            widthArray.append(min(showWidth, model.sellWellInfo.si.widthForComment(font: UIFont.font_label_05_400())))
            textColorArray.append(UIColor.adapterColor("#E59A37"))
        }
        if !model.popularityInfo.isEmpty {
            array.append(model.popularityInfo)
            widthArray.append(min(showWidth, model.popularityInfo.si.widthForComment(font: UIFont.font_label_05_400())))
            textColorArray.append(UIColor.adapterColor("#E59A37"))
        }
        if array.count == 0 {
            updateLayout(false)
            return
        }
        var lastView: UIView?
        let space = SpacingMacro.spacing_xxs
        let lineSpace = SpacingMacro.spacing_xxs
        var tagLines = 1
        var allWidth = 0.0
        array.enumerated().forEach { index, title in
            let label = SILabel.siLabel(UIFont.font_label_05_400(), textColor: textColorArray[index], text: title)
            label.textAlignment = .center
            label.cornerRadius = SpacingMacro.radius_xs
            tagView.addSubview(label)
            label.snp.makeConstraints { make in
                if let lastView = lastView {
                    if (widthArray[index] + space + allWidth) > showWidth {
                        make.left.equalToSuperview()
                        make.top.equalTo(lastView.snp.bottom).offset(lineSpace)
                        tagLines = tagLines + 1
                    } else {
                        make.left.equalTo(lastView.snp.right).offset(space)
                        make.top.equalTo(lastView.snp.top)
                    }
                } else {
                    make.left.top.equalToSuperview()
                }
                make.size.equalTo(CGSize(width: widthArray[index], height: UIFont.font_label_05_400().slineHeight))
                if index == array.count - 1 {
                    make.bottom.equalToSuperview()
                }
                allWidth = allWidth + widthArray[index]
            }
            lastView = label
        }
        
        let attributedText = NSAttributedString(string: model.spuName, attributes: [.font: UIFont.font_title_serif_03_600()])
        
        // 标题行数
        let spuNameLine = attributedText.si.calculateLines(QWidthScreen - SpacingMacro.spacing_m * 2 - 120.sfit - SpacingMacro.spacing_s)
        /// 是否右边的数据显示高度高
        var isRightHigher = false
        if spuNameLine > 1 && tagLines > 1 && !model.recommendation9w.isEmpty {
            if model.contentType == 3 {
                isRightHigher = true
            } else {
                if !model.pressDate.isEmpty {
                    isRightHigher = true
                }
            }
        }
        
        updateLayout(isRightHigher)
    }
    
    private func updateLayout(_ isRightHigher: Bool) {
        guard let model = dataModel else { return }
        goodsShadowView.snp.remakeConstraints { make in
            make.size.equalTo(CGSize(width: 100.sfit, height: model.contentType == 3 ? SIImageType.cultural.getHeight(100.sfit) : SIImageType.book.getHeight(100.sfit)))
            make.left.equalTo(SpacingMacro.spacing_m)
            make.top.equalToSuperview()
            if !isRightHigher {
                make.bottom.equalToSuperview().offset(-SpacingMacro.spacing_s)
            }
        }
        
        if model.pressDate.isEmpty {
            timeLabel.snp.removeConstraints()
            tagView.snp.remakeConstraints { make in
                make.left.equalTo(goodsNameLabel)
                if model.recommendation9w.isEmpty && model.contentType != 3 {
                    make.top.equalTo(pressLabel.snp.bottom).offset(SpacingMacro.spacing_xs)
                } else {
                    make.top.equalTo(recommendLabel.snp.bottom)
                }
                make.right.equalTo(-SpacingMacro.spacing_m)
                if isRightHigher {
                    make.bottom.equalTo(-SpacingMacro.spacing_s)
                }
            }
        } else {
            timeLabel.snp.remakeConstraints { make in
                make.left.equalTo(goodsNameLabel)
                make.top.equalTo(tagView.snp.bottom).offset(SpacingMacro.spacing_xs)
                if isRightHigher {
                    make.bottom.equalTo(-SpacingMacro.spacing_s)
                }
            }
            tagView.snp.remakeConstraints { make in
                make.left.equalTo(goodsNameLabel)
                if model.recommendation9w.isEmpty && model.contentType != 3 {
                    make.top.equalTo(pressLabel.snp.bottom).offset(SpacingMacro.spacing_xs)
                } else {
                    make.top.equalTo(recommendLabel.snp.bottom)
                }
                make.right.equalTo(-SpacingMacro.spacing_m)
            }
        }
    }
    
    private lazy var goodsShadowView = UIView().then { view in
        view.backgroundColor = .white
        view.layer.shadowColor = UIColor(red: 0, green: 0, blue: 0, alpha: 0.15).cgColor
        view.layer.shadowOpacity = 1
        view.layer.shadowRadius = 12
        view.layer.shadowOffset = CGSize(width: 2, height: 2)
    }
    
    private lazy var goodsImageView = UIImageView().then { view in
        view.clipsToBounds = true
    }
    
    private lazy var goodsNameLabel: SILabel = {
        let label = SILabel.siLabel(.font_title_serif_03_600(), textColor: .color_text_icon_black_1, text: "小满即是圆满")
        label.numberOfLines = 2
        return label
    }()
    
    private lazy var authorLabel: SISLabel = {
        let label = SISLabel.sisLabel(.font_body_03_400(), textColor: .color_text_icon_black_4, text: "[韩]千先兰·老晃 著")
        return label
    }()
    
    private lazy var pressLabel: SISLabel = {
        let label = SISLabel.sisLabel(.font_body_03_400(), textColor: .color_text_icon_black_4, text: "浙江传媒出版社")
        return label
    }()
    
    private lazy var recommendLabel: SISLabel = {
        let label = SISLabel.sisLabel(.font_label_03_400(), textColor: .color_text_icon_black_2, text: "书写东南亚痛苦的童年")
        return label
    }()
    
    private lazy var timeLabel: SISLabel = {
        let label = SISLabel.sisLabel(.font_body_03_400(), textColor: .color_text_icon_black_4, text: "预计上市时间:2024-4")
        return label
    }()
    
    private lazy var tagView: UIView = {
        let view = UIView()
        return view
    }()
    
    //    private lazy var arrivalReminderButton: SIBoxButton = {
    //        let button = SIBoxButton(type: .solid, size: .S)
    //        button.setBorderColor(.color_background_brand_secondary_6, .normal)
    //        button.setTitle("到货提醒",  .color_text_icon_white_3, .normal)
    //        button.addTarget(self, action: #selector(arrivalReminderAction), for: .touchUpInside)
    //        return button
    //    }()
}


extension SISmallCardGoodsCell: FindSimilarBooksProvider {
    
    var cardModel:SISmallCardGoodsModel? {
        model as? SISmallCardGoodsModel
    }
    
    var coverURL: URL? {
        cardModel?.appImage.resizeImage(100.sfit, 60, 1.5).url
    }
    
    var name: String {
        cardModel?.spuName ?? ""
    }
    
    var spuCode: String {
        cardModel?.spuCode ?? ""
    }
    
    var spuType: Int {
        cardModel?.contentType ?? 0
    }
    
}
