//
//  IntegralActivityPrizePoolView.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/7/22.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//  积分抽奖活动 - 奖池 ：奖品<6个

import let SiSYPHEBase.QWidthScreen
import UIKit


class IntegralActivityPrizePoolView: UIView {
    
    var prizeListModel = [PrizeList]()
    
    private let singleW = (QWidthScreen - 87) / 3
    private let singleH = (QWidthScreen - 87) / 3 + 40
    
    override init(frame: CGRect) {
        super.init(frame: frame)
                
        backgroundColor = .clear
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    // MARK: 点击事件
    @objc func firstViewClick() {
        popView(model: prizeListModel[0])
    }
    
    @objc func secondViewClick() {
        popView(model: prizeListModel[1])
    }
    
    @objc func thirdViewClick() {
        popView(model: prizeListModel[2])
    }
    
    @objc func forthViewClick() {
        popView(model: prizeListModel[3])
    }
    
    @objc func fifthViewClick() {
        popView(model: prizeListModel[4])
    }
    
    private func popView(model: PrizeList) {
        let alertView = IntegralWebPopView()
        alertView.prizeModel = model
        alertView.isFromRule = false
        self.si.getCurrentVC()?.view.addSubview(alertView)
        alertView.snp.makeConstraints { (make) in
            make.edges.equalToSuperview()
        }
        alertView.show()
    }
    
    // MARK: 数据配置
    func config(_ data: [PrizeList]) {
        prizeListModel = data
        
        switch data.count {
        case 1:
            addSubview(firstView)
            firstView.snp.makeConstraints { make in
                make.top.centerX.equalToSuperview()
                make.width.equalTo(singleW)
                make.height.equalTo(singleH)
            }

            firstView.config(data[0])

        case 2:
            addSubview(lineView)
            addSubview(firstView)
            addSubview(secondView)
            
            lineView.snp.makeConstraints { make in
                make.centerX.equalToSuperview()
                make.width.equalTo(0.5)
                make.top.bottom.equalToSuperview()
            }
            
            firstView.snp.makeConstraints { make in
                make.top.equalToSuperview()
                make.right.equalTo(lineView.snp.left).offset(-5)
                make.width.equalTo(singleW)
                make.height.equalTo(singleH)
            }
            secondView.snp.makeConstraints { make in
                make.top.equalToSuperview()
                make.left.equalTo(lineView.snp.right).offset(5)
                make.width.equalTo(singleW)
                make.height.equalTo(singleH)
            }

            firstView.config(data[0])
            secondView.config(data[1])

        case 3:
            addSubview(firstView)
            addSubview(secondView)
            addSubview(thirdView)
            secondView.snp.makeConstraints { make in
                make.top.centerX.equalToSuperview()
                make.width.equalTo(singleW)
                make.height.equalTo(singleH)
            }
            firstView.snp.makeConstraints { make in
                make.right.equalTo(secondView.snp.left).offset(-9)
                make.width.equalTo(singleW)
                make.height.equalTo(singleH)
            }
            thirdView.snp.makeConstraints { make in
                make.left.equalTo(secondView.snp.right).offset(9)
                make.width.equalTo(singleW)
                make.height.equalTo(singleH)
            }

            firstView.config(data[0])
            secondView.config(data[1])
            thirdView.config(data[2])

            
        case 4:
            addSubview(firstView)
            addSubview(secondView)
            addSubview(thirdView)
            addSubview(forthView)
            secondView.snp.makeConstraints { make in
                make.top.centerX.equalToSuperview()
                make.width.equalTo(singleW)
                make.height.equalTo(singleH)
            }
            firstView.snp.makeConstraints { make in
                make.right.equalTo(secondView.snp.left).offset(-9)
                make.width.equalTo(singleW)
                make.height.equalTo(singleH)
            }
            thirdView.snp.makeConstraints { make in
                make.left.equalTo(secondView.snp.right).offset(9)
                make.width.equalTo(singleW)
                make.height.equalTo(singleH)
            }
            forthView.snp.makeConstraints { make in
                make.centerX.equalToSuperview()
                make.top.equalTo(secondView.snp.bottom).offset(15)
                make.width.equalTo(singleW)
                make.height.equalTo(singleH)
            }

            firstView.config(data[0])
            secondView.config(data[1])
            thirdView.config(data[2])
            forthView.config(data[3])
        
        case 5:
            addSubview(firstView)
            addSubview(secondView)
            addSubview(thirdView)
            addSubview(lineView)
            addSubview(forthView)
            addSubview(fifthView)
            secondView.snp.makeConstraints { make in
                make.top.centerX.equalToSuperview()
                make.width.equalTo(singleW)
                make.height.equalTo(singleH)
            }
            firstView.snp.makeConstraints { make in
                make.right.equalTo(secondView.snp.left).offset(-9)
                make.width.equalTo(singleW)
                make.height.equalTo(singleH)
            }
            thirdView.snp.makeConstraints { make in
                make.left.equalTo(secondView.snp.right).offset(9)
                make.width.equalTo(singleW)
                make.height.equalTo(singleH)
            }
            lineView.snp.makeConstraints { make in
                make.centerX.equalToSuperview()
                make.width.equalTo(0.5)
                make.bottom.equalToSuperview()
                make.height.equalTo(50)
            }
            forthView.snp.makeConstraints { make in
                make.right.equalTo(lineView.snp.left).offset(-5)
                make.top.equalTo(secondView.snp.bottom).offset(15)
                make.width.equalTo(singleW)
                make.height.equalTo(singleH)
            }
            fifthView.snp.makeConstraints { make in
                make.left.equalTo(lineView.snp.right).offset(5)
                make.top.equalTo(secondView.snp.bottom).offset(15)
                make.width.equalTo(singleW)
                make.height.equalTo(singleH)
            }

            firstView.config(data[0])
            secondView.config(data[1])
            thirdView.config(data[2])
            forthView.config(data[3])
            fifthView.config(data[4])

        default:
            break
        }
    }
    
    //MARK: 控件
    lazy var firstView: IntegralActivityPrizeDetailView = {
        let view = IntegralActivityPrizeDetailView()
        view.isUserInteractionEnabled = true
        view.addGestureRecognizer(UITapGestureRecognizer(target: self, action: #selector(firstViewClick)))
        return view
    }()
    
    lazy var secondView: IntegralActivityPrizeDetailView = {
        let view = IntegralActivityPrizeDetailView()
        view.isUserInteractionEnabled = true
        view.addGestureRecognizer(UITapGestureRecognizer(target: self, action: #selector(secondViewClick)))
        return view
    }()
    
    lazy var thirdView: IntegralActivityPrizeDetailView = {
        let view = IntegralActivityPrizeDetailView()
        view.isUserInteractionEnabled = true
        view.addGestureRecognizer(UITapGestureRecognizer(target: self, action: #selector(thirdViewClick)))
        return view
    }()
    
    lazy var forthView: IntegralActivityPrizeDetailView = {
        let view = IntegralActivityPrizeDetailView()
        view.isUserInteractionEnabled = true
        view.addGestureRecognizer(UITapGestureRecognizer(target: self, action: #selector(forthViewClick)))
        return view
    }()
    
    lazy var fifthView: IntegralActivityPrizeDetailView = {
        let view = IntegralActivityPrizeDetailView()
        view.isUserInteractionEnabled = true
        view.addGestureRecognizer(UITapGestureRecognizer(target: self, action: #selector(fifthViewClick)))
        return view
    }()
    
    // 纵向分割线 - 辅助布局线
    private let lineView: UIView =  {
        let view = UIView()
        view.backgroundColor = .clear
        return view
    }()
}
