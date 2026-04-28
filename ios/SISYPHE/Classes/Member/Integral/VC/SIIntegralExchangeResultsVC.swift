//
//  SIIntegralExchangeResultsVC.swift
//  SISYPHE
//
//  Created by blank on 2024/7/25.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//
import SiSYPHEBase
import SiSYPHEUIKit
import SiSYPHEUrlRoutes

import UIKit

class SIIntegralExchangeResultsVC: UIViewController {
    var orderCode: String = ""
    var entranceType = PayEntranceType.integral

    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        
        ///刷新兑换袋数量
        SICEViewModel.share.fetchScreditsExchangeAllCount()
        
        ///清空本地兑换袋选中记录
        QData.creditsiCache.clear()
        
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        viewLayout()
    }

    // MARK: viewLayout

    private func viewLayout() {
        view.backgroundColor = .white
        /// 导航
        view.addSubview(customNav)
        customNav.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(QHeightStatus)
            make.height.equalTo(44)
        }
        view.addSubviews([iconImaegView, titleLabel, desLabel, backMallButton, reviewOrderButton])
        iconImaegView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(customNav.snp.bottom).offset(48.sfit)
            make.size.equalTo(CGSize(width: 72, height: 72).sfit)
        }
        titleLabel.snp.makeConstraints { make in
            make.top.equalTo(iconImaegView.snp.bottom).offset(SpacingMacro.spacing_m)
            make.centerX.equalToSuperview()
            make.height.equalTo(titleLabel.font.lineHeight)
        }

        desLabel.snp.makeConstraints { make in
            make.top.equalTo(titleLabel.snp.bottom).offset(SpacingMacro.spacing_xs)
            make.centerX.equalToSuperview()
            make.height.equalTo(desLabel.font.lineHeight)
        }
        backMallButton.snp.makeConstraints { make in
            make.top.equalTo(desLabel.snp.bottom).offset(SpacingMacro.spacing_xxl)
            make.right.equalTo(self.view.snp.centerX).offset(-SpacingMacro.spacing_xs / 2)
            make.width.equalTo(116.sfit)
            make.height.equalTo(32.sfit)
        }
        reviewOrderButton.snp.makeConstraints { make in
            make.top.equalTo(desLabel.snp.bottom).offset(SpacingMacro.spacing_xxl)
            make.left.equalTo(self.view.snp.centerX).offset(SpacingMacro.spacing_xs / 2)
            make.width.equalTo(116.sfit)
        }
    }

    override func leftAction() {
        super.leftAction()
    }

    @objc private func backMallAction() {
        if let mallViewController = navigationController?.viewControllers.first(where: { $0 is IntegralMallVC }) {
            navigationController?.popToViewController(mallViewController, animated: true)
        } else {
            if var viewControllers = navigationController?.viewControllers {
                viewControllers.removeLast()
                viewControllers.append(IntegralMallVC())
                navigationController?.setViewControllers(viewControllers, animated: true)
            }
        }
    }

    @objc private func reviewOrderAction() {
        if var viewControllers = navigationController?.viewControllers, entranceType == .integral {
            viewControllers.removeLast()
            let detailVC = IntegralOrderDetailVC()
            detailVC.orderNo = orderCode
            viewControllers.append(detailVC)
            navigationController?.setViewControllers(viewControllers, animated: true)
        } else {
            navigationController?.popViewController()
        }
    }

    // MARK: Lazy

    /// 导航栏
    private lazy var customNav = SINavigationBar().then { navBar in
        navBar.title = "积分兑换"
        navBar.titleColor = .adapterColor("#000000")
        navBar.backgroundColor = .clear
        navBar.addLeftButton(barButton: leftButton) { [weak self] in
            guard let `self` = self else { return }
            /// 返回上页
            self.leftAction()
        }
    }

    /// 返回按钮
    private lazy var leftButton = SIBarButton(image: UIImage.kitIcon(.close_regular))

    private lazy var iconImaegView: UIImageView = {
        let view = UIImageView()
        view.image = UIImage(named: "integral_exchange_results_succ")
        return view
    }()

    private lazy var titleLabel: UILabel = {
        let view = UILabel()
        view.text = "兑换成功"
        view.textColor = .color_text_icon_black_1
        view.font = .font_title_01_500()
        return view
    }()

    private lazy var desLabel: UILabel = {
        let view = UILabel()
        view.text = "兑换成功，可前往兑换记录查看～"
        view.textColor = .color_text_icon_black_3
        view.font = .font_body_02_400()
        return view
    }()

    private lazy var backMallButton: SIOutlineButton = {
        let button = SIOutlineButton(type: .gray, size: .M, block: true)
        button.setTitle("返回积分商城", .normal)
        button.addTarget(self, action: #selector(backMallAction), for: .touchUpInside)
        return button
    }()

    private lazy var reviewOrderButton: SIOutlineButton = {
        let button = SIOutlineButton(type: .color, size: .M)
        button.setTitle("查看订单", .normal)
        button.addTarget(self, action: #selector(reviewOrderAction), for: .touchUpInside)
        return button
    }()
}
