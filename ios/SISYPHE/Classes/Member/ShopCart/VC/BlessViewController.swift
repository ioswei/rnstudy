//
//  BlessViewController.swift
//  SISYPHE
//
//  Created by awl on 2022/7/19.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import SnapKit
import UIKit
import IQKeyboardManagerSwift


class BlessViewController: SBaseViewController {
    var calculatorInput = ConfirmOrderInput()
    var viewModel = SKUComponentViewModel()
    
    var scrollView: UIScrollView = UIScrollView().then { scrollView in
        scrollView.showsVerticalScrollIndicator = false
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        title = "选择祝福语"
        view.insertSubview(bgImageView, at: 0)
        bgImageView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }

        customNavBarView.backgroundColor = UIColor.clear
        customNavBarView.titleLabel.textColor = UIColor.white
        customNavBarView.titleLabel.font = .xRegular(16)
        customNavBarView.leftButton.setImage(R.image.global_back()?.si.imageWithTintColor(color: .white), for: .normal)

        view.addSubview(scrollView)
        scrollView.snp.makeConstraints { make in
            make.left.bottom.right.equalToSuperview()
            make.top.equalTo(customNavBarView.snp.bottom)
        }
        
        scrollView.addSubview(blessView)
        blessView.snp.makeConstraints { make in
            make.top.equalTo(43)
            make.left.equalTo(12)
            make.width.equalTo(QWidthScreen-24)
        }

        viewModel.blessVariable.asDriver().skip(1).drive(onNext: { [weak self] modelArray in
            guard let self = self else { return }
            self.blessView.modelArray = modelArray

            if self.blessView.selectIndexPath != IndexPath(row: 0, section: 1) {
                self.blessView.selectIndexPath = IndexPath(row: 0, section: 0)
            }

            self.blessView.tableView.reloadData()
        }).disposed(by: rx.disposeBag)

        guard let orderGoodsDetailList = calculatorInput.orderGoodsDetailList else { return }
        viewModel.loadBlessingPages(spuCode: orderGoodsDetailList[0].spuCode)
    }
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        IQKeyboardManager.shared.enable = false
    }
    
    override func viewWillDisappear(_ animated: Bool) {
        super.viewWillDisappear(animated)
        IQKeyboardManager.shared.enable = true
    }

    // MARK: Action

    func okButtonClick() {
        if blessView.editView.textView.text.count == 0 && blessView.selectIndexPath == IndexPath(row: 0, section: 1) {
            QToast(message: "请输入祝福语")
            return
        } else if blessView.selectIndexPath == IndexPath(row: 0, section: 1) {
            self.view.endEditing(true)
            let tagetSearchFilter: QApiTarget = IndexApi.blessFilter(params: ["text": blessView.editView.textView.text ?? ""]).mapi
            QNetworking.request(tagetSearchFilter) { model in
                if model.code == .success, let through = model.data as? Bool {
                    if through == false {
                        QToast(message: "内容涉及敏感词，请修改后提交")
                        return
                    }
                }
                self.submitNet()
            }
            return
        }

        submitNet()
    }

    // MARK: Function

    private func submitNet() {
        let requestModel = BlessRequestModel()
        if blessView.selectIndexPath == IndexPath(row: 0, section: 1) {
            requestModel.greetingId = -1
            requestModel.selfGreeting = blessView.editView.textView.text
        } else {
            if viewModel.blessVariable.value.count > 0 {
                let model = viewModel.blessVariable.value[blessView.selectIndexPath.row]
                requestModel.greetingId = model.id
                requestModel.selfGreeting = model.greetings
            }
        }
        calculatorInput.giveOrderDTO = requestModel

        let confirmOrderVC = ConfirmOrderVC()
        confirmOrderVC.source = .buy
        confirmOrderVC.viewModel.calculatorInput = calculatorInput
        navigationController?.pushViewController(confirmOrderVC, animated: true)
    }

    // MARK: Lazy

    private lazy var bgImageView = UIImageView(image: R.image.ic_bless_bg())

    private lazy var blessView = BlessView().then { view in
        view.sectionMoreBlock = { [weak self] in
            guard let self = self, let orderGoodsDetailList = self.calculatorInput.orderGoodsDetailList else { return }
            self.viewModel.loadBlessingPages(spuCode: orderGoodsDetailList[0].spuCode)
        }
        view.comfrimBlock = { [weak self] in
            self?.okButtonClick()
        }
    }

//    private lazy var okButton = UIButton().then { button in
//        button.cornerRadius = 4
//        button.titleLabel?.font = .xMedium(14)
//        button.setTitleColor(.white, for: .normal)
//        button.setTitle("写好了", for: .normal)
//        button.backgroundColor = UIColor.x046626
//        button.addTarget(self, action: #selector(okButtonClick), for: .touchUpInside)
//    }

    // MARK: UIStatusBarStyle

    override var preferredStatusBarStyle: UIStatusBarStyle {
        return .lightContent
    }
}
