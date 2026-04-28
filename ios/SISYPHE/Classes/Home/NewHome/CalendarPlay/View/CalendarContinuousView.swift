//
//  CalendarContinuousView.swift
//  SISYPHE
//
//  Created by awl on 2023/12/4.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import UIKit
import SiSYPHEUIKit

class CalendarContinuousView: UIView {

    static let height: CGFloat = 70
    
    class func cellHeight(model: CalendarLightModel) -> CGFloat {
        
        if model.checkCycleState == 3 {
            return 168.0
        } else if model.checkCycleJsonSignOff.count != 0{
            return 168.0
        } else if model.checkCycleState == 1 {//待完成
            return 130.0 + 10.0
        } else if model.checkCycleState == 2 {//连签成功
            return 158.0
        } else { //这个应该不会走
            return 158.0
        }
        
    }
    
    var viewModel = CalendarPlayViewModel()
    
    lazy var leftLabel = UILabel.label(.font_title_04_500(), textColor: UIColor.color_text_icon_black_2, text: Date.shouldExecuteNewLogic() ? "连续签到 1 天" : "连续点亮龙字 1 天")
    
    lazy var rightLabel = UILabel.label(.xSemibold(12), textColor: UIColor.adapterColor("#FFFFFF"), text: "进行中").then { label in
        label.textAlignment = .center
    }
    
    
    lazy var rightView = UIView().then { view in
        view.addSubview(self.rightLabel)
        self.rightLabel.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
    }
    
    lazy var botttomTipLabel = UILabel.label(.xRegular(10), textColor: .x046626, text: Date.shouldExecuteNewLogic() ? "连续签到任务成功，敬请期待后续活动" : "连续点亮任务成功，敬请期待后续活动")
    
    lazy var botttomTipIMG = UIImageView(image: R.image.icon()).then { imageView in
        imageView.isHidden = true
    }
    
    /// 视频等待播放的菊花
    lazy var playLoading: UIActivityIndicatorView = {
        var view = UIActivityIndicatorView()
        view.style = .medium
        view.color = .gray
        view.backgroundColor = .clear
        view.hidesWhenStopped = true
        view.stopAnimating()
        return view
    }()
    
    var handlyModelArray = [CheckCycleJsonModel]()
    ///QWidthScreen - 44 - CalendarContinuousItem.cellSize().width * 7 / 6
    let itemMargin: CGFloat = (QWidthScreen - 352) / 6
    
    var refreshBlock: Function?
    
    lazy var customCollectView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.scrollDirection = .horizontal // 设置滚动方向为水平
        
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .white
        if #available(iOS 11.0, *) {
            collectionView.contentInsetAdjustmentBehavior = .never
        }
        collectionView.register(cellWithClass: CalendarContinuousItem.self)
        collectionView.dataSource = self
        collectionView.delegate =  self
        collectionView.showsHorizontalScrollIndicator = false
        collectionView.contentInset = UIEdgeInsets(top: 0, left: 0, bottom: 0, right:8)
        return collectionView
    }()
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
        self.viewLayout()
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }
    
    func viewLayout() {
        self.backgroundColor = .white
        self.cornerRadius = 8.0
        self.addSubviews([leftLabel, rightView, botttomTipLabel, botttomTipIMG, customCollectView, playLoading])
        leftLabel.snp.makeConstraints { make in
            make.top.left.equalTo(12)
        }
        
        rightView.snp.makeConstraints { make in
            make.right.top.equalToSuperview()
            make.width.equalTo(64)
            make.height.equalTo(25)
        }
        
        customCollectView.snp.makeConstraints { make in
            make.top.equalTo(43)
            make.left.equalTo(10)
            make.right.equalTo(0)
            make.height.equalTo(CalendarContinuousItem.cellSize().height)
        }

        botttomTipLabel.snp.remakeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(customCollectView.snp.bottom).offset(16)
        }
        
        botttomTipIMG.snp.makeConstraints { make in
            make.centerY.equalTo(botttomTipLabel)
            make.right.equalTo(botttomTipLabel.snp.left).offset(-4)
            make.width.height.equalTo(12)
        }
        
        playLoading.snp.makeConstraints { make in
            make.left.equalTo(botttomTipLabel.snp.right).offset(5)
            make.centerY.equalTo(botttomTipLabel)
            make.size.equalTo(CGSize(width: 30, height: 30))
        }

    }
    
    var model = CalendarLightModel() {
        didSet {
            playLoading.stopAnimating()
            playLoading.isHidden = true

            if let sublayers = rightView.layer.sublayers {
                for layer in sublayers {
                    if layer == rightSubLayer {
                        layer.removeFromSuperlayer()
                    }
                }
            }
            
            let leftStr = Date.shouldExecuteNewLogic() ? "连续签到 " : "连续点亮龙字 "
            let rightStr = " 天（\(model.checkCycleJson.count)天签到任务）"
            let attributedStr = NSMutableAttributedString(string: "\(leftStr)\(model.day)\(rightStr)")
            attributedStr.addAttributes([.foregroundColor: UIColor.color_text_icon_black_2, .font: UIFont.font_title_04_500()], range: NSRange(location: 0, length: attributedStr.length))
            let attributes: [NSAttributedString.Key: Any] = [.foregroundColor: UIColor.adapterColor("#FFAA3D"),
                                                             .font: UIFont.font_title_03_500()]
            attributedStr.addAttributes(attributes, range: NSRange(location: leftStr.count,
                                                                       length: "\(model.day)".count))
            leftLabel.attributedText = attributedStr
            leftLabel.isHidden = false
            rightView.isHidden = false
            customCollectView.snp.updateConstraints { make in
                make.top.equalTo(43)
            }
            
            
            if model.checkCycleState == 3 {
                handlyModelArray = model.checkCycleJson
                rightLabel.text = "未成功"
                rightView.backgroundColor = .x999999
                botttomTipLabel.isHidden = false
                botttomTipLabel.text = Date.shouldExecuteNewLogic() ? "连续签到任务未成功，敬请期待后续活动" : "连续点亮任务未成功，敬请期待后续活动"
                botttomTipLabel.textColor = UIColor.adapterColor("#E79522")
                
                botttomTipLabel.snp.remakeConstraints { make in
                    make.centerX.equalToSuperview()
                    make.top.equalTo(customCollectView.snp.bottom).offset(23)
                }
                botttomTipIMG.image = R.image.darg_continu_warn()
            } else if model.checkCycleJsonSignOff.count != 0{
                
                handlyModelArray = model.checkCycleJsonSignOff
                rightView.isHidden = true
                botttomTipLabel.isHidden = false
                botttomTipLabel.text = Date.shouldExecuteNewLogic() ? "连续签到任务未成功，即将重新开启任务..." : "连续点亮任务未成功，即将重新开启任务..."
                botttomTipLabel.textColor = UIColor.adapterColor("#E79522")
                botttomTipIMG.image = R.image.darg_continu_warn()
                
                playLoading.startAnimating()
                playLoading.isHidden = false
                
            } else if model.checkCycleState == 1 {//待完成
                
                handlyModelArray = model.checkCycleJson
                rightLabel.text = "进行中"
                rightView.layer.insertSublayer(rightSubLayer, at: 0)
                botttomTipLabel.isHidden = true
               
            } else if model.checkCycleState == 2 {//连签成功

                handlyModelArray = model.checkCycleJson
                rightLabel.text = "连签成功"
                rightView.backgroundColor = UIColor.adapterColor("#048726")
                botttomTipLabel.isHidden = false
                botttomTipLabel.text = Date.shouldExecuteNewLogic() ? "连续签到任务成功，敬请期待后续活动" : "连续点亮任务成功，敬请期待后续活动"
                botttomTipLabel.textColor = .x046626
                
                botttomTipLabel.snp.remakeConstraints { make in
                    make.centerX.equalToSuperview()
                    make.top.equalTo(customCollectView.snp.bottom).offset(16)
                }
                
                botttomTipIMG.image = R.image.darg_continu_light_green()
            }
            
            botttomTipIMG.isHidden = botttomTipLabel.isHidden
            self.customCollectView.reloadData()
            
            if model.checkCycleState == 1 {//待完成
                
                if let index = model.checkCycleJson.firstIndex(where: { $0.isLitUp == 1 }), index >= 1 {
                    DispatchQueue.main.asyncAfter(deadline: .now() + 0.1) {
                        self.customCollectView.safeScrollToItem(at: IndexPath(item: index, section: 0), at: .centeredHorizontally, animated: false)
                    }
                }
                
            }

        }
    }
    
    lazy var rightSubLayer = CAGradientLayer().then { bglayer1 in
        bglayer1.colors = [UIColor(red: 1, green: 0.77, blue: 0.30, alpha: 1.00).cgColor, UIColor(red: 1, green: 0.65, blue: 0.23, alpha: 1.00).cgColor]
        bglayer1.locations = [0, 1]
        bglayer1.frame = CGRectMake(0, 0, 64, 25)
        self.rightView.layer.insertSublayer(bglayer1, at: 0)
        bglayer1.startPoint = CGPoint(x: 0.74, y: 0.06)
        bglayer1.endPoint = CGPoint(x: 0.21, y: 0.91)
        bglayer1.zPosition = -1
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        rightView.si.roundCorners([.bottomLeft,.topRight], radius: 8.0)
    }
    
    

}


extension CalendarContinuousView: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {

    func numberOfSections(in collectionView: UICollectionView) -> Int {
        return 1
    }

    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return  handlyModelArray.count
    }

    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: CalendarContinuousItem.self, for: indexPath)
        cell.model = handlyModelArray[indexPath.row]
        return cell
    }

    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        return CalendarContinuousItem.cellSize()
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, minimumLineSpacingForSectionAt section: Int) -> CGFloat {
        return itemMargin
    }

    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        let model = handlyModelArray[indexPath.row]
        
        collectionView.cellForItem(at: indexPath)
        
        
        if model.isLitUp == 2 && model.isSpecialNodes == 1 && model.isRewardReceived == 2 {//点击点亮宝箱
            
            CalendarPlayViewModel().continuGamesFetchActivateBenefits(activityId: self.model.id, ruleId: model.id) {[weak self] couponModel in
                model.isRewardReceived = 1
                couponModel.fromType = .drag
                CalendarCouponAlertView().show(model: couponModel)
                self?.refreshBlock?()
            }
        
        } else {
            AppDelegate.instance.window?.hideAllToasts()
            if let cell = collectionView.cellForItem(at: indexPath) as? CalendarContinuousItem {
                if Date.shouldExecuteNewLogic() {
                    if cell.statueLabel.text == "已签到" {
                        AppDelegate.instance.window?.makeToast("福利已领取，请在领取记录进行查看", duration: 1, position: .center)
                    } else if cell.statueLabel.text == "未签到" {
                        AppDelegate.instance.window?.makeToast("签到未成功，再接再厉", duration: 1, position: .center)
                    } else if (cell.statueLabel.text ?? "").count > 0 {
                        AppDelegate.instance.window?.makeToast("请先签到再领取福利", duration: 1, position: .center)
                    }
                } else {
                    if cell.statueLabel.text == "已点亮" {
                        AppDelegate.instance.window?.makeToast("福利已领取，请在阅历主页领取记录进行查看", duration: 1, position: .center)
                    } else if cell.statueLabel.text == "未点亮" {
                        AppDelegate.instance.window?.makeToast("点亮未成功，再接再厉", duration: 1, position: .center)
                    } else if (cell.statueLabel.text ?? "").count > 0 {
                        AppDelegate.instance.window?.makeToast("请先点亮龙字再领取福利", duration: 1, position: .center)
                    }
                }
            }
        }
    }

}
