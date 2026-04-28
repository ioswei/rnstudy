//
//  TravelCustomSectionHeaderView.swift
//  SISYPHE
//
//  Created by AWL on 2021/11/1.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SnapKit

class TravelCustomSectionHeaderView: UIView {
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        self.addSubview(self.bgImageView)
        
        
        self.bgImageView.snp.makeConstraints { maker in
            maker.centerX.equalToSuperview()
            maker.top.equalTo(12)
            maker.width.equalTo(126)
            maker.height.equalTo(25)
        }
        
        self.bgImageView.addSubview(self.titleLabel)
        
        self.titleLabel.snp.makeConstraints { maker in
            maker.left.equalTo(36)
            maker.top.equalToSuperview().offset(-3)
        }
        
        
    }
    var sectionTitle: String? {
        didSet {
            self.titleLabel.text = self.sectionTitle
        }
    }
    var layoutType: StoreDetailHomeLayout = .advantage {
        didSet {
            var textStr = ""
            if self.layoutType == .advantage {
                textStr = "特色专区"
                //预留微调间距函数
                self.bgImageView.snp.updateConstraints { maker in
                    maker.top.equalTo(32)
                    
                }
            } else if self.layoutType == .blockbuster {
                textStr = "重磅单品"
                //预留微调间距函数
                self.bgImageView.snp.updateConstraints { maker in
                    maker.top.equalTo(24)
                    
                }
            } else if self.layoutType == .bestSales {
                
                textStr = "本店畅销"
                //预留微调间距函数
                self.bgImageView.snp.updateConstraints { maker in
                    maker.top.equalTo(12)
                    
                }
            } else if self.layoutType == .newbook {
                textStr = "新书上架"
                //预留微调间距函数
                self.bgImageView.snp.updateConstraints { maker in
                    maker.top.equalTo(24)
                    
                }
            } else if self.layoutType == .travelCustom {
                textStr = "旅行专题"
                self.bgImageView.snp.updateConstraints { maker in
                    maker.top.equalTo(32)
                    
                }
            }
            if textStr.count > 0 {
                let attributedStandardPrice = NSAttributedString(string: textStr,
                                                                 attributes: [NSAttributedString.Key.kern: 1])
                self.titleLabel.attributedText = attributedStandardPrice
            }
            
        }
    }
    
    private lazy var titleLabel = UILabel().then { (label) in
        label.setContentHuggingPriority(.required, for: .horizontal)
        label.backgroundColor = .clear
        label.font = .xSemibold(16)
        label.textColor = .black
        label.text = "本店畅销"
        label.textAlignment = .center
    }
    
    private lazy var bgImageView = UIImageView().then { imageView in
        imageView.image = R.image.store_travel_sectionHeader()
    }
    
    
}
