//
//  UGCSearchView.swift
//  SISYPHE
//
//  Created by alw on 2022/11/28.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.kMargin
import UIKit
import SnapKit
import Then


enum UGCSearchType: Int {
    case recommend, lenovo, result
}

enum UGCSearchShowType {
    case none
    case newBookList//新建书单
    
}

class UGCSearchView: QModalView {

    func handlyGoResult(passKey: String = "") {
        if passKey.count > 0 {
            self.searchField.text = passKey
        }
        self.searchField.resignFirstResponder()
        let resultContent = (self.searchField.text ?? "").trimmingCharacters(in: .whitespaces)
        self.lenovoView.searchKeyword = resultContent
        self.resultView.searchKeyword = resultContent
        if resultContent.count > 0 {
            self.resultView.resultRefresh(refresh: true)
            self.show(type: .result)
            self.searchField.text = resultContent
        } else {
            self.clearTextFiled()
        }
    }

    var resultClosure: ((GoodsResultModel) -> Swift.Void)?

    var lenovoClosure: ((ConnectWord) -> Swift.Void)?

    var addBookSaveBlcok:((_ image: UIImage, _ text: String) -> Void)?
    
    var showType:UGCSearchShowType = .none {
        didSet {
            self.addBookButton.isHidden = showType == .none ? true : false
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .xBlack(0.3)
        self.backViewHeight = QHeightScreen * (752.0 / 812.0)
//        self.bind()
    }

    override func viewLayout() {
        super.viewLayout()
        
        self.closeButton.isHidden = false
        self.closeButton.setImage(R.image.ugc_pickBook_close(), for: .normal)
        
        self.titleLabel.text = "选择图书"
        self.titleLabel.font = .xRegular(16)
        self.titleLabel.snp.remakeConstraints { (maker) in
            maker.leading.trailing.top.equalToSuperview()
            maker.height.equalTo(56)
        }

        self.backView.addSubviews([self.recommendView, self.lenovoView, self.resultView, self.titleView, self.addBookButton])

        self.titleView.snp.makeConstraints { (maker) in
            maker.leading.trailing.equalToSuperview()
            maker.top.equalTo(self.titleLabel.snp.bottom).offset(7)
            maker.height.equalTo(47)
        }

        self.recommendView.snp.makeConstraints { (maker) in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(self.titleView.snp.bottom).offset(12)
        }
        self.resultView.snp.makeConstraints { (maker) in
            maker.edges.equalTo(recommendView)
        }
        self.lenovoView.snp.makeConstraints { (maker) in
            maker.edges.equalTo(recommendView)
        }

        self.titleView.addSubviews([self.searchBtn, self.searchField])
        self.searchField.snp.makeConstraints { (maker) in
            maker.left.equalTo(kMargin - 2)
            maker.right.equalTo(-56)
            maker.top.equalToSuperview()
            maker.bottom.equalToSuperview()
        }
        self.searchBtn.snp.makeConstraints { (maker) in
            maker.top.bottom.equalToSuperview()
            maker.width.equalTo(56)
            maker.left.equalTo(searchField.snp.right)
        }

        self.addBookButton.snp.makeConstraints { (maker) in
            maker.bottom.equalToSuperview().offset(-QHeightBottom-36)
            maker.size.equalTo(CGSize(width: 180, height: 32).fit)
            maker.centerX.equalTo(self.backView.snp.centerX)
        }
        
        self.scrollView = self.recommendView.recommendTableView
//        self.recommendView.recommendRefresh()
        
        self.searchField.becomeFirstResponder()
    }

    func show(type: UGCSearchType = .recommend) {
        if type == .recommend {
            self.recommendView.isHidden = false
            self.lenovoView.isHidden = true
            self.resultView.isHidden = true
            self.scrollView = self.recommendView.recommendTableView
            self.recommendView.recommendRefresh()
        } else if type == .lenovo {
            self.recommendView.isHidden = true
            self.lenovoView.isHidden = false
            self.resultView.isHidden = true
            self.scrollView = self.lenovoView.lenovoTableView
            
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.01) {
                self.searchBtn.isHidden = false
                UIView.animate(withDuration: 0.25) {
                    self.searchField.snp.remakeConstraints { (maker) in
                        maker.left.equalTo(kMargin)
                        maker.right.equalTo(-56)
                        maker.top.equalToSuperview()
                        maker.bottom.equalToSuperview()
                    }
                    self.titleView.layoutIfNeeded()
                }
            }
            
        } else {
            self.recommendView.isHidden = true
            self.lenovoView.isHidden = true
            self.resultView.isHidden = false
            self.scrollView = self.resultView.resultTableView
            
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.01) {
                self.searchBtn.isHidden = true
                UIView.animate(withDuration: 0.25) {
                    self.searchField.snp.remakeConstraints { (maker) in
                        maker.left.equalTo(kMargin)
                        maker.right.equalTo(-kMargin)
                        maker.top.equalToSuperview()
                        maker.bottom.equalToSuperview()
                    }
                    self.titleView.layoutIfNeeded()
                }
            }
            
        }

    }


    func clearTextFiled() {
        QToast(message: R.string.localizable.searchKeywordsEmpty())
        self.searchField.becomeFirstResponder()
        self.searchField.text = ""
    }

    func bind() {


    }

    lazy var recommendView = UGCSearchRecommendView().then { (view) in
        view.selectClosure = { [weak self] (model) in
            guard let self = self else { return }
            self.resultClosure?(model)
            self.dismiss()
        }
        view.selectHistoryClosure = { [weak self] (histroy) in
            guard let self = self else { return }
            self.handlyGoResult(passKey: histroy)
        }
    }

    lazy var resultView = UGCSearchResultView().then { (view) in
        view.selectClosure = { [weak self] (model) in
            guard let self = self else { return }
            self.resultClosure?(model)
            self.dismiss()
        }
        view.isHidden = true
    }

    lazy var lenovoView = UGCSearchLenovoView().then { (view) in
        view.selectClosure = { [weak self] (model) in
            guard let self = self else { return }
            self.handlyGoResult(passKey: model.associationalWord)
        }
        view.isHidden = true
    }
    
    lazy var titleView = UIView().then { (view) in
        view.backgroundColor = .white
    }

    // 搜索按钮
    lazy var searchBtn = UIButton().then {
        $0.setTitle("搜索", for: .normal)
        $0.setTitleColor(.black, for: .normal)
        $0.titleLabel?.font = .xRegular(14)

        $0.rx.tap.subscribe(onNext: { [weak self](_) in
            guard let self = self else { return }
            self.handlyGoResult()
        }).disposed(by: self.rx.disposeBag)
    }

    lazy var searchField = UITextField().then { (textField) in
        textField.enablesReturnKeyAutomatically = false
        textField.returnKeyType = .search
        textField.clearButtonMode = .whileEditing
        textField.backgroundColor = .xF5F5F5
        textField.cornerRadius = 4
        textField.attributedPlaceholder = NSAttributedString(string: "请输入书名搜索", attributes: [.foregroundColor: UIColor.x7A7A7A])
        textField.font = .xRegular(14)
        let leftView = UIView(frame: CGRect(x: 0, y: 0, width: 36, height: 36))
        let leftButton = UIButton().then { (button) in
            button.frame = CGRect(x: 12, y: 8, width: 20, height: 20)
            button.isUserInteractionEnabled = false
            button.setImage(R.image.storeIconSearch()?.si.imageWithTintColor(color: UIColor.x7A7A7A), for: .normal)
        }
        leftView.addSubview(leftButton)
        textField.leftView = leftView
        textField.leftViewMode = .always

        textField.inputAccessoryView = UIView()

        textField.rx.controlEvent(.editingDidBegin).subscribe(onNext: { [weak self](_) in
            guard let self = self else { return }
            let resultContent = (textField.text ?? "").trimmingCharacters(in: .whitespaces)
            if resultContent.count > 0 {
                self.lenovoView.lenovoRefresh()
                self.show(type: .lenovo)
            } else {
                self.show(type: .recommend)
            }

        }).disposed(by: self.rx.disposeBag)

        textField.rx.controlEvent(.editingChanged).subscribe(onNext: { [weak self](_) in
            guard let self = self else { return }

            let selectRange = textField.markedTextRange
            if selectRange == nil || selectRange?.isEmpty == true {

                if let keywords = textField.text, keywords.trimmed.count > 0 {
                    let maxNumer = 300
                    if keywords.trimmed.count >= maxNumer {
                        textField.text = String(textField.text!.prefix(maxNumer))
                    }
                    let resultContent = (textField.text ?? "").trimmingCharacters(in: .whitespaces)

                    self.lenovoView.searchKeyword = resultContent
                    self.resultView.searchKeyword = resultContent

                    if resultContent.count > 0 {
                        self.lenovoView.lenovoRefresh()
                        self.show(type: .lenovo)
                    } else {
                        self.show(type: .recommend)
                    }
                } else {
                    self.show(type: .recommend)
                }
            }

        }).disposed(by: self.rx.disposeBag)

        textField.rx.controlEvent(.editingDidEndOnExit).subscribe(onNext: { [weak self](_) in
            guard let self = self else { return }
            self.handlyGoResult()
        }).disposed(by: self.rx.disposeBag)
    }
    
    lazy var addBookButton = UIButton().then { (btn) in
        btn.setTitle("没找到？手动添加这本书", for: .normal)
        btn.backgroundColor = .white
        btn.titleLabel?.font = .xMedium(12)
        btn.layer.cornerRadius = 16.fit
        btn.layer.borderColor = UIColor.adapterColor("#046626").cgColor
        btn.layer.masksToBounds = true
        btn.layer.borderWidth = 0.5
        btn.setTitleColor(.x046626, for: .normal)
        btn.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self else {return}
            self.addBookView.isHidden =  false
            self.addBookView.resetting()
        }).disposed(by: self.rx.disposeBag)
        btn.si.addShadowRoundCorner(corner: 16.fit)
        btn.isHidden = true
    }
    
    private lazy var addBookView: BookListReleaseAddView = {
        let view = BookListReleaseAddView(frame: .zero)
        self.backView.addSubview(view)
        view.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets.zero)
        }
        view.saveBlcok = {[weak self] (image, text) in
            self?.addBookSaveBlcok?(image, text)
            self?.dismiss()
        }
        return view
    }()
    
}

