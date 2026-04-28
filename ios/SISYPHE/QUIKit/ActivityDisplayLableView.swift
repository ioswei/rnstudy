//
//  ActivityDisplayLableView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/7/14.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import enum SiSYPHEBase.ActivityTaggingStyle
import UIKit

class ActivityDisplayLableView: UIView {
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        backgroundColor = .clear
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        if width > 0 {
            for button in taggingButtons {
                button.removeFromSuperview()
            }
            var framX: CGFloat = 0.0
            let maxWidth: CGFloat = (style == .redBorderHeightLow1 ? 80.0 : 92.0)
            for taggingButton in taggingButtons {
                let width: CGFloat = min((taggingButton.titleLabel?.text ?? "").si.widthForComment(font: (taggingButton.titleLabel?.font)!) + 8.0, maxWidth)
                if storeBestSalesImageWidth > 0 {
                    if framX + width > storeBestSalesImageWidth {
                        break
                    }
                } else {
                    if framX + width > self.width {
                        break
                    }
                }
                addSubview(taggingButton)
                taggingButton.setContentHuggingPriority(.required, for: .horizontal)
                taggingButton.snp.makeConstraints { maker in
                    maker.left.equalTo(framX)
                    maker.width.equalTo(width)
                    maker.height.equalTo(self.style.height)
                    maker.centerY.equalToSuperview()
                }
                framX += width
                framX += 4.0
            }
        }
    }
    
    var style: ActivityTaggingStyle = .redBorderHeightLow
    var models: [ProductActivityModel]? {
        didSet {
            for button in taggingButtons {
                button.removeFromSuperview()
            }
            taggingButtons.removeAll()
            if let models = models {
                for item in models {
                    let taggingButton = UIButton.createActivityTaggingButton(at: style)
                    var description = ""
                    if item.activityType == .CONDITION {
                        if item.activityCategory == .REACH_GIFT ||
                            item.activityCategory == .EACH_REACH_GIFT ||
                            item.activityCategory == .EXCHANGE_PURCHASE
                        {
                            description = item.showType
                        } else {
                            description = item.description
                        }
                    } else {
                        description = "领券\(item.visibleName)"
                    }
                    taggingButton.setTitle(description, for: .normal)
                    taggingButtons.append(taggingButton)
                }
            }
            setNeedsLayout()
        }
    }
    
    var taggingButtons = [UIButton]()
    var storeBestSalesImageWidth: CGFloat = 0.0 {
        didSet {
            if let models = models, models.count > 0, storeBestSalesImageWidth > 0 {
                setNeedsLayout()
            }
        }
    }
}
