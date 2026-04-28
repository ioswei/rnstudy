//
//  GoodsActivityDetailVC.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/7/13.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QHeightStatus
import UIKit

class GoodsActivityDetailVC: SBaseViewController {
    var searchViewModel: SearchViewModel = SearchViewModel()
    var activityModel: ProductActivityModel?
    var cartPromotionModel: CartPromotionModel?

    override func viewDidLoad() {
        super.viewDidLoad()
        self.viewLayout()
        self.pageViewName = "活动商品搜索页"
    }

    func viewLayout() {
        self.view.backgroundColor = .white
        self.view.addSubview(self.titleView)
        self.titleView.snp.makeConstraints { maker in
            maker.leading.equalTo(34)
            maker.trailing.equalTo(-36)
            maker.top.equalToSuperview().offset(QHeightStatus)
            maker.height.equalTo(44)
        }

        self.titleView.addSubview(self.searchField)
        self.searchField.snp.makeConstraints { maker in
            maker.left.right.equalToSuperview()
            maker.top.equalToSuperview().offset(4)
            maker.bottom.equalToSuperview().offset(-4)
        }

        self.titleView.addSubview(self.cancelButton)
        self.cancelButton.snp.makeConstraints { maker in
            maker.top.trailing.bottom.equalToSuperview()
            maker.width.equalTo(60)
        }

        self.addChild(self.goodsVC)
        self.view.addSubview(self.goodsVC.view)
        self.goodsVC.view.snp.makeConstraints { maker in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(NavBarHeight)
        }
        self.goodsVC.activityModel = self.activityModel
        self.goodsVC.cartPromotionModel = self.cartPromotionModel
        self.goodsVC.viewModel = self.searchViewModel
    }

    var isResult: Bool = false {
        didSet {
            if !self.isResult {
                self.keywords = ""
                self.titleView.snp.remakeConstraints { maker in
                    maker.leading.equalTo(34)
                    maker.trailing.equalTo(-36)
                    maker.top.equalToSuperview().offset(QHeightStatus)
                    maker.height.equalTo(44)
                }
                self.searchField.snp.remakeConstraints { maker in
                    maker.left.right.equalToSuperview()
                    maker.top.equalToSuperview().offset(4)
                    maker.bottom.equalToSuperview().offset(-4)
                }
            } else {
                self.titleView.snp.remakeConstraints { maker in
                    maker.leading.trailing.equalToSuperview()
                    maker.top.equalToSuperview().offset(QHeightStatus)
                    maker.height.equalTo(44)
                }
                self.searchField.snp.remakeConstraints { maker in
                    maker.leading.equalToSuperview().offset(16)
                    maker.top.equalToSuperview().offset(4)
                    maker.bottom.equalToSuperview().offset(-4)
                    maker.right.equalTo(self.cancelButton.snp.left)
                }
            }
            UIView.animate(withDuration: 0.2) {
                self.view.layoutIfNeeded()
            }
            self.cancelButton.isHidden = !self.isResult
        }
    }

    var keywords = "" {
        didSet {
            self.searchField.resignFirstResponder()
            if oldValue != keywords || !self.isResult {
                self.searchField.text = keywords
                self.searchViewModel.keyword = keywords.trim()
                self.searchViewModel.searchActivityGoods(firstPage: true,
                                                         activityCode: self.activityModel?.activityCode ?? "",
                                                         couponCode: self.activityModel?.couponInfoCode ?? "",
                                                         goodsSourceCategory: .all)
            }
        }
    }

    lazy var titleView = UIView().then { view in
        view.backgroundColor = .white
    }

    lazy var cancelButton = UIButton().then {
        $0.setTitle("取消", for: .normal)
        $0.titleLabel?.font = .xRegular(14)
        $0.setTitleColor(.black, for: .normal)
        $0.isHidden = true
        $0.rx.tap.subscribe(onNext: { [weak self] _ in
            self?.searchField.resignFirstResponder()
            self?.isResult = false
            self?.keywords = ""
        }).disposed(by: self.rx.disposeBag)
    }

    lazy var searchField = UITextField().then { textField in
        textField.enablesReturnKeyAutomatically = false
        textField.returnKeyType = .search
        textField.backgroundColor = .xF5F5F5
        textField.cornerRadius = 18
        textField.attributedPlaceholder = NSAttributedString(string: "搜索商品", attributes: [.foregroundColor: UIColor(hex: 0xB2B2B0) ?? UIColor.xBFBFBF])
        textField.font = .xRegular(14)
        let leftView = UIView(frame: CGRect(x: 0, y: 0, width: 36, height: 36))
        let leftButton = UIButton().then { button in
            button.frame = CGRect(x: 12, y: 8, width: 20, height: 20)
            button.isUserInteractionEnabled = false
            button.setImage(R.image.storeIconSearch()?.si.imageWithTintColor(color: UIColor.x7A7A7A), for: .normal)
        }
        leftView.addSubview(leftButton)
        textField.leftView = leftView
        textField.leftViewMode = .always
        textField.clearButtonMode = .whileEditing
        textField.rx.controlEvent(.editingDidBegin).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            if let keywords = textField.text, keywords.trimmed.count > 0 {
                let maxNumer = 300
                if keywords.trimmed.count >= maxNumer {
                    textField.text = String(textField.text!.prefix(maxNumer))
                }
            }
        }).disposed(by: self.rx.disposeBag)
        textField.rx.controlEvent(.editingChanged).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            if let keywords = textField.text, keywords.trimmed.count > 0 {
                let maxNumer = 300
                if keywords.trimmed.count >= maxNumer {
                    textField.text = String(textField.text!.prefix(maxNumer))
                }
            } else {
                self.isResult = false
            }
        }).disposed(by: self.rx.disposeBag)
        textField.rx.controlEvent(.editingDidEndOnExit).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            let content = "\(textField.text ?? "")"
            let resultContent = content.trimmingCharacters(in: .whitespaces)
            guard let keywords = textField.text, keywords.trimmed.count > 0, resultContent.trimmed.count > 0 else {
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.01) {
                    QToast(message: R.string.localizable.searchKeywordsEmpty())
                    textField.text = ""
                }
                return
            }
            self.isResult = true
            self.keywords = textField.text!
        }).disposed(by: self.rx.disposeBag)
    }

    lazy var goodsVC: GoodsActivityDetailListVC = {
        let goodsResultVC = GoodsActivityDetailListVC()
        return goodsResultVC
    }()
}
