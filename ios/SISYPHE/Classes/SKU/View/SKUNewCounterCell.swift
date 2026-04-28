//
//  SKUNewCounterCell.swift
//  SISYPHE
//
//  Created by 张传海 on 2025/2/6.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import class RxSwift.DisposeBag
import protocol RxSwift.ReactiveCompatible
import enum SiSYPHEBase.VerticalAlignment
import let SiSYPHEBase.QWidthScreen

import UIKit
import RxCocoa

import SiSYPHEUIKit
import class SiSYPHEBase.BaseCollectionCell
import let SiSYPHEBase.QWidthScreen

///步进器数量更新
protocol SKUNewCounterCountUpdateDelegate: AnyObject {
    
    func counterCountUpdated(_ count: Int)
    
}

extension SKUNewCounterCell: SKUNewCounterCountUpdateDelegate {
    
    func counterCountUpdated(_ count: Int) {
        
    }
    
}

class SKUNewCounterCell: BaseCollectionCell {
    
    public weak var counterDelegate: SKUNewCounterCountUpdateDelegate?
    
    //    var countUpdated: ((Int) -> Void)?
    
    lazy var counter = {
        let counter = QCountView()
        counter.counterPage = .sku
        return counter
    }()
    
    var isPreSales: Bool = false {
        didSet {
            limitContentView.isHidden = !isPreSales
            limitTopView.isHidden = !isPreSales
            if isPreSales {
                titleLabel.snp.remakeConstraints { maker in
                    maker.height.equalTo(32.sfit)
                    maker.top.leading.equalToSuperview()
                }
                
                counter.snp.remakeConstraints { maker in
                    maker.width.equalTo(104.sfit)
                    maker.trailing.equalToSuperview()
                    maker.centerY.equalTo(titleLabel.snp.centerY)
                }
            } else {
                titleLabel.snp.remakeConstraints { maker in
                    maker.height.equalTo(32.sfit)
                    maker.top.leading.equalToSuperview()
                }
                
                counter.snp.remakeConstraints { maker in
                    maker.width.equalTo(104.sfit)
                    maker.trailing.equalToSuperview()
                    maker.centerY.equalTo(titleLabel.snp.centerY)
                }
            }
        }
    }
    
    private lazy var limitTopView: UIImageView = {
        var view = UIImageView()
        view.image = UIImage(named: "sku_sheet_limit_top")
        return view
    }()
    
    private lazy var limitContentView: UIView = {
        var view = UIView()
        view.si.cornerRadius = .radius_s
        view.backgroundColor = .color_background_gray_1
        view.addSubviews([limitLogoView, limitLabel])
        limitLogoView.snp.makeConstraints { make in
            make.top.left.bottom.equalToSuperview()
            make.width.equalTo(24.sfit)
        }
        limitLabel.snp.makeConstraints { make in
            make.top.bottom.equalToSuperview()
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_xs)
            make.left.equalTo(limitLogoView.snp.right).offset(SpacingMacro.spacing_xs)
        }
        return view
    }()
    
    private lazy var limitLogoImageView: UIImageView = {
        var view = UIImageView()
        view.backgroundColor = .color_background_brand_tertiary_1
        view.image = UIImage(named: "sku_sheet_limit_logo")
        view.contentMode = .scaleAspectFit
        return view
    }()
    
    private lazy var limitLogoView: UIView = {
        var view = UIView()
        view.backgroundColor = .color_background_brand_tertiary_1
        view.addSubview(limitLogoImageView)
        limitLogoImageView.snp.makeConstraints { make in
            make.center.equalToSuperview()
            make.size.equalTo(CGSize(width: 9.sfit, height: 19.sfit))
        }
        return view
    }()
    
    private lazy var limitLabel: UILabel = {
        var view = UILabel()
        view.textColor = .color_text_icon_black_3
        view.font = .font_label_03_400()
        return view
    }()
    
    lazy var titleLabel: UILabel = UILabel().then { lable in
        lable.font = .font_title_04_500()
        lable.textColor = .color_text_icon_black_1
        lable.textAlignment = .left
        lable.text = "购买数量"
    }
    
    override func viewLayout() {
        contentView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { maker in
            maker.height.equalTo(32.sfit)
            maker.top.leading.equalToSuperview()
        }
        
        contentView.addSubview(counter)
        counter.snp.makeConstraints { maker in
            maker.width.equalTo(104.sfit)
            maker.trailing.equalToSuperview()
            maker.centerY.equalTo(titleLabel.snp.centerY)
        }
        
        contentView.addSubview(limitTopView)
        limitTopView.snp.makeConstraints { make in
            make.centerX.equalTo(counter.snp.centerX)
            make.size.equalTo(CGSize(width: 10, height: 4).sfit)
            make.top.equalTo(counter.snp.bottom)
        }
        
        contentView.addSubview(limitContentView)
        limitContentView.snp.makeConstraints { make in
            //            make.left.equalTo(titleLabel.snp.left)
            make.right.equalToSuperview()
            make.height.equalTo(28.sfit)
            make.top.equalTo(limitTopView.snp.bottom)
        }
    }
    
    override func bind() {
        
        counter.countObject.subscribe(onNext: { [weak self] count in
            guard let self = self else { return }
            let countWidth = "\(count)".si.widthForComment(font: .xRegular(14.sfit))
            self.counter.snp.updateConstraints { maker in
                maker.width.equalTo(max(104.sfit, countWidth + 44.sfit))
            }
        }).disposed(by: rx.disposeBag)
        
        counter.countObject
            .debounce(RxTimeInterval.milliseconds(250), scheduler: MainScheduler.instance)
            .subscribe(onNext: { [weak self] count in
                guard let `self` = self else { return }
                //                self.countUpdated?(count)
                self.counterDelegate?.counterCountUpdated(count)
            }).disposed(by: rx.disposeBag)
        
    }
    
    /// 设置限购模型
    /// - Parameter model: model
    public func setupLimitModel(_ model: SKULimitInfoModel?) {
        guard let limit = model else {
            isPreSales = false
            return
        }
        
        isPreSales = limit.limit > 0
        
        if isPreSales {
            if SiSYPHEAuth.isSignIn {
                let attributedString = NSMutableAttributedString(string: "最多可购买\(limit.limit)件（已购买\(limit.purchased)件）")

                attributedString.addAttribute(.foregroundColor, value: UIColor.color_text_icon_brand_tertiary, range: NSRange(location: 5, length: "\(limit.limit)".count))
                
                if limit.purchased > 0 {
                    attributedString.addAttribute(.foregroundColor, value: UIColor.color_text_icon_brand_tertiary, range: NSRange(location: 4 + "\(limit.limit)".count + 6, length: "\(limit.purchased)".count))
                }
                
                limitLabel.attributedText = attributedString

                //                buyLimitLable.setTitle("限购: 每个用户可购买的最大数量为\(limit.limit)（已购买\(limit.purchased)）", for: .normal)
                ///最大数量限制
                let max = limit.limit - limit.purchased
                counter.maxNumber = max > limit.stock ? limit.stock : max
            } else {
                let attributedString = NSMutableAttributedString(string: "最多可购买\(limit.limit)件")
                attributedString.addAttribute(.foregroundColor, value: UIColor.color_text_icon_brand_tertiary, range: NSRange(location: 5, length: "\(limit.limit)".count))
                limitLabel.attributedText = attributedString
                //                buyLimitLable.setTitle("限购: 每个用户可购买的最大数量为\(limit.limit)", for: .normal)
                ///最大数量限制
                counter.maxNumber = limit.limit > limit.stock ? limit.stock : limit.limit
            }
        } else {
            //            buyLimitLable.setTitle("", for: .normal)
            ///最大数量限制
            counter.maxNumber = limit.stock
        }
        
    }
    
    /// 根据选中的规格设置步进器状态
    /// - Parameters:
    ///   - skuModel: 当前sku
    ///   - comboModel: 当前组合
    public func setupCounterStaute(_ skuModel: SKUInfoModel?, _ comboModel: SKUComModel?) {
        if let combo = comboModel {
            ///组合
            counter.isEnable = combo.salePropertyStatus == .NORMAL
        } else if let sku = skuModel {
            ///规格
            counter.isEnable = sku.salePropertyStatus == .NORMAL
        }
    }
    
    static func size(_ model: SKULimitInfoModel?) -> CGSize {
        guard let limit = model else {
            return CGSize(width: QWidthScreen - SpacingMacro.spacing_xxl, height: 32.sfit)
        }
        if limit.limit > 0 {
            // 28 + 4
            return CGSize(width: QWidthScreen - SpacingMacro.spacing_xxl, height: 32.sfit + 28.sfit + 4.sfit)
        }
        return CGSize(width: QWidthScreen - SpacingMacro.spacing_xxl, height: 32.sfit)
    }
}
