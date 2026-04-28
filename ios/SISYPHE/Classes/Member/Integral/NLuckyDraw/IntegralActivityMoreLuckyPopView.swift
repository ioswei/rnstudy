//
//  IntegralActivityMoreLuckyPopView.swift
//  SISYPHE
//
//  Created by 张传海 on 2023/3/15.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
// 积分抽奖 多次抽奖中奖结果页


import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen
import UIKit

//连抽类型
enum DrawMoreType {
case three,ten
}

class IntegralActivityMoreLuckyPopView: UIView {
    
    /// 当前抽奖类型
    var drawType: DrawMoreType = .three {
        didSet{
            setUI()
        }
    }
    // 抽奖奖品model
    var lotteryModel = LotteryDrawListModel()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
                
        backgroundColor = .clear

        addSubview(maskBgView)
        addSubview(contentBgImgView)
        addSubview(headerBgImgView)
        addSubview(footerBgImgView)
        
        headerBgImgView.addSubview(titleImgView)
        headerBgImgView.addSubview(titleLabel)
        
        contentBgImgView.addSubview(tipsLabel)
        contentBgImgView.addSubview(collectionView)
        contentBgImgView.addSubview(bottomBtn)
        
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    /// 创建结果页 并传入类型
    /// - Parameter type: 抽奖类型
    /// - Returns: 结果页
    public class func initWithType(type: DrawMoreType) -> IntegralActivityMoreLuckyPopView {
        let popView = IntegralActivityMoreLuckyPopView()
        popView.drawType = type
        return popView
    }
    
    // MARK: 数据配置
    func configData(_ model: LotteryDrawListModel) {
        self.lotteryModel = model
        //判断是否中奖
        if model.hasHit {
            //中奖
            titleImgView.image = R.image.thirdTwoLine()
            titleLabel.text = "恭喜中奖"
            tipsLabel.isHidden = false
            bottomBtn.setTitle("去查看", for: .normal)
            contentBgImgView.snp.updateConstraints { make in
                make.height.equalTo(self.drawType == .three ? (QWidthScreen+48) : 493)
            }
        } else {
            //未中奖
            titleImgView.image = R.image.thirdTwoLine_not()
            titleLabel.text = "很遗憾，您没有中奖"
            tipsLabel.isHidden = true
            bottomBtn.setTitle("我知道了", for: .normal)
            collectionView.snp.updateConstraints { make in
                make.top.equalTo(tipsLabel.snp.bottom).offset(-5)
            }
            contentBgImgView.snp.updateConstraints { make in
                make.height.equalTo(self.drawType == .three ? (QWidthScreen+28) : 493)
            }
        }
        collectionView.reloadData()
    }
    
    func setUI() {
        maskBgView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        contentBgImgView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.centerY.equalToSuperview().offset(58)
            make.left.equalToSuperview().offset(38)
            make.height.equalTo(self.drawType == .three ? (QWidthScreen-32) : 493.fit)
        }
        
        headerBgImgView.snp.makeConstraints { (make) in
            make.centerX.equalToSuperview()
            make.left.equalToSuperview().offset(38)
            make.bottom.equalTo(contentBgImgView.snp.top).offset(3)
            make.height.equalTo(150)
        }
        
        footerBgImgView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.left.equalToSuperview().offset(38)
            make.top.equalTo(contentBgImgView.snp.bottom).offset(-2)
        }
        
        titleImgView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.centerY.equalTo(titleLabel)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.bottom.equalToSuperview().offset(-1)
        }
        
        tipsLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalToSuperview().offset(4)
            make.height.equalTo(20)
        }
      
        bottomBtn.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.left.equalToSuperview().offset(17)
            make.bottom.equalToSuperview().offset(-5)
            make.height.equalTo(44)
        }
        
        collectionView.snp.makeConstraints { make in
            make.top.equalTo(tipsLabel.snp.bottom).offset(13)
            make.left.equalToSuperview().offset(16)
            make.right.equalToSuperview().inset(16)
            make.bottom.equalTo(bottomBtn.snp.top).offset(-14)
        }
        
        
    }
    
    // MARK: 点击事件
    @objc func tapMask() {
        dismiss()
    }
    
    @objc func bottomBtnEvents() {
        dismiss()
        if lotteryModel.hasHit == true { // 中奖
            //TODO: - 跳转中奖列表
            QNotification.post(name: QNotificationKey.IntegralActivityMoreLucky.name, object: nil)
        }
    }
    
    // MARK: 控件
    lazy var maskBgView: UIView = {
        let view = UIView()
        view.backgroundColor = .xBlack(0.2)
        view.isUserInteractionEnabled = true
        view.addGestureRecognizer(UITapGestureRecognizer(target: self, action: #selector(tapMask)))
        return view
    }()
    
    // 三段式背景图片
    let headerBgImgView: UIImageView = {
        let imgView = UIImageView()
        imgView.image = R.image.greenBgHead()
        return imgView
    }()
    
    let contentBgImgView: UIImageView = {
        let imgView = UIImageView(ossImageName: "greenBgContent")
        imgView.isUserInteractionEnabled = true
        return imgView
    }()
    
    let footerBgImgView: UIImageView = {
        let imgView = UIImageView()
        imgView.image = R.image.greenBgFoot()
        return imgView
    }()
    
    private let titleImgView: UIImageView = {
        let imgView = UIImageView()
        imgView.image = R.image.thirdTwoLine()
        return imgView
    }()
    
    private let titleLabel: UILabel = {
        let label = UILabel()
        label.text = "恭喜中奖"
        label.font = .sBold18
        label.textColor = UIColor.init(hexString: "#053C25")
        return label
    }()
    
    private let tipsLabel: UILabel = {
        let label = UILabel()
        label.text = "请在活动结束前去往“中奖记录”兑奖"
        label.font = .xRegular(12.fit)
        label.textColor = .x7A7A7A
        return label
    }()
    
    // 底部btn
    private lazy var bottomBtn: UIButton = {
        let btn = UIButton()
        btn.backgroundColor = .x046626
        btn.layer.cornerRadius = 4
        btn.layer.masksToBounds = true
        btn.addTarget(self, action: #selector(bottomBtnEvents), for: .touchUpInside)
        btn.setTitle("去查看", for: .normal)
        btn.titleLabel?.font = .xMedium(14)
        btn.setTitleColor(.white, for: .normal)
        return btn
    }()

    lazy var collectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.scrollDirection = .vertical
        layout.minimumLineSpacing = 10
        layout.minimumInteritemSpacing = 4
        let collectionView = UICollectionView(frame: CGRectZero, collectionViewLayout: layout)
        collectionView.delegate = self
        collectionView.dataSource = self
        collectionView.backgroundColor = .clear
        collectionView.register(cellWithClass: IntergralActivityResultViewCell.self)
        return collectionView
    }()
    
}

extension IntegralActivityMoreLuckyPopView: UICollectionViewDelegateFlowLayout, UICollectionViewDataSource {
    
    func numberOfSections(in collectionView: UICollectionView) -> Int {
        return drawType == .three ? 2 : 1
    }
    
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return drawType == .three ? (section == 0 ? 2 : 1) : 10
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        return CGSize(width: (QWidthScreen-104-8)/2.0, height: (QWidthScreen-104-8)/2.0 + 20)
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, referenceSizeForHeaderInSection section: Int) -> CGSize {
        return CGSize(width: 0, height: 0)
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, insetForSectionAt section: Int) -> UIEdgeInsets {
        if drawType == .three {
            return section == 0 ? .zero : UIEdgeInsets(top: 10, left: 40, bottom: 20, right: 40)
        } else {
            return UIEdgeInsets(top: 0, left: 0, bottom: 20, right: 0)
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: IntergralActivityResultViewCell.self, for: indexPath)
        if drawType == .three {
            cell.index = indexPath.section == 1 ? 2 : indexPath.row
            if lotteryModel.hasHit {
                if indexPath.section == 0 {
                    cell.configData(lotteryModel.prizeInfos[indexPath.row])
                } else {
                    cell.configData(lotteryModel.prizeInfos.last ?? LotteryDrawModel())
                }
            }
        } else {
            cell.index = indexPath.row % 6
            if lotteryModel.hasHit {
                cell.configData(lotteryModel.prizeInfos[indexPath.row])
            }
        }
        return cell
    }
    
}

extension IntegralActivityMoreLuckyPopView {
    
    private func dismiss() {
        UIView.animate(withDuration: 0.2) {
            self.backgroundColor = .clear
            self.alpha = 0
        } completion: { _ in
            self.removeFromSuperview()
        }
    }

    func show() {
        backgroundColor = UIColor.init(white: 0, alpha: 0.5)
        self.alpha = 0
        UIView.animate(withDuration: 0.2) {
            self.alpha = 1
        }
    }
}
