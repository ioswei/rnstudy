//
//  WinWillDesignerVC.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/5/31.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightNavigation
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import UIKit
import SnapKit
import Then

class WinWillDesignerVC: SBaseViewController {
    
    static let threshold: CGFloat = 128
    
    let statusView = UIView().then { view in
        view.backgroundColor = UIColor(hex: 0x050B1B)
    }
    
    lazy var fakeNavigationBar = UIView().then { navigationBar in
        navigationBar.addSubview(self.backButton)
        self.backButton.snp.makeConstraints { maker in
            maker.leading.top.bottom.equalToSuperview()
            maker.width.equalTo(52)
        }
        navigationBar.addSubview(self.designerLabel)
        self.designerLabel.snp.makeConstraints { maker in
            maker.center.equalToSuperview()
        }
    }
    
    lazy var backButton = UIButton().then { button in
        let image = EFIconFontSisypheTool.imageBackColor(.black)
        button.setImage(image, for: .normal)
        button.rx.tap.subscribe(onNext: { [weak self] _ in
            self?.navigationController?.popViewController(animated: true)
        }).disposed(by: self.rx.disposeBag)
    }
    
    lazy var scrollView = UIScrollView().then { scrollView in
        scrollView.backgroundColor = .clear
        scrollView.showsVerticalScrollIndicator = false
        scrollView.showsHorizontalScrollIndicator = false
        if #available(iOS 11.0, *) {
            scrollView.contentInsetAdjustmentBehavior = .never
        }
        let contentView = UIView()
        scrollView.addSubview(contentView)
        contentView.snp.makeConstraints { maker in
            maker.edges.width.equalToSuperview()
        }
        let titleLabel = UILabel()
        titleLabel.font = .sBold(30)
        titleLabel.textColor = .black
        titleLabel.text = "设计者说"
        contentView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { maker in
            maker.centerX.equalToSuperview()
            maker.top.equalToSuperview().offset(60)
            maker.height.equalTo(44)
        }
        let authorLabel = UILabel()
        authorLabel.font = .xRegular(14)
        authorLabel.textColor = .black
        authorLabel.text = "西西弗设计团队"
        contentView.addSubview(authorLabel)
        authorLabel.snp.makeConstraints { maker in
            maker.centerX.equalTo(titleLabel)
            maker.top.equalTo(titleLabel.snp.bottom).offset(10)
            maker.height.equalTo(14)
        }
        contentView.addSubview(self.contentLabel)
        self.contentLabel.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(32)
            maker.trailing.equalToSuperview().offset(-32)
            maker.top.equalTo(authorLabel.snp.bottom).offset(20)
            maker.bottom.equalToSuperview().offset(-QHeightBottom)
        }
    }
    lazy var contentLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = UIColor(hex: 0x414143)
        label.numberOfLines = 0
        let text = R.string.localizable.winWillDesignerSaid()
        let paragraphStyle = NSMutableParagraphStyle()
        paragraphStyle.lineSpacing = 8
        label.attributedText = NSAttributedString(string: text, attributes: [.paragraphStyle: paragraphStyle])
    }
    
    lazy var designerLabel = UILabel().then { label in
        label.font = .xRegular(16)
        label.textColor = .clear
        label.text = "设计者说"
    }
    
    override var preferredStatusBarStyle: UIStatusBarStyle {
        return .lightContent
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.isHiddenCustomNavBarView = true
        self.view.backgroundColor = .white
        let backgroundView = UIView()
        UIColor.getWinwillPatternImage("winwill-designer-background") { [weak backgroundView] color in
            backgroundView?.backgroundColor = color
        }
        self.view.addSubview(backgroundView)
        backgroundView.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }
        self.view.addSubview(self.statusView)
        self.statusView.snp.makeConstraints { maker in
            maker.leading.top.trailing.equalToSuperview()
            maker.height.equalTo(QHeightStatus)
        }
        let icon = UIImageView().setWinWillImage("winwill-designer-icon")
        self.view.addSubview(icon)
        icon.snp.makeConstraints { maker in
            maker.top.equalTo(self.statusView.snp.bottom)
            maker.trailing.equalToSuperview()
        }
        self.view.addSubview(self.scrollView)
        self.scrollView.snp.makeConstraints { maker in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(self.statusView.snp.bottom)
        }
        self.view.addSubview(self.fakeNavigationBar)
        self.fakeNavigationBar.snp.makeConstraints { maker in
            maker.leading.trailing.equalToSuperview()
            maker.top.equalTo(self.statusView.snp.bottom)
            maker.height.equalTo(QHeightNavigation)
        }
        self.scrollView.addObserver(self, forKeyPath: "contentOffset", options: [.new], context: nil)
    }
    
    override func observeValue(forKeyPath keyPath: String?, of object: Any?,
                               change: [NSKeyValueChangeKey : Any]?, context: UnsafeMutableRawPointer?) {
        if (object as? UIScrollView) == self.scrollView && keyPath == "contentOffset" {
            guard let translate = (change?[.newKey] as? CGPoint)?.y else { return }
            let percent = min(1, max(0, translate / Self.threshold))
            self.fakeNavigationBar.backgroundColor = UIColor(hex: 0x050B1B, transparency: percent)
            let image = EFIconFontSisypheTool.imageBackColor(UIColor(white: percent, alpha: 1))
            self.backButton.setImage(image, for: .normal)
            self.designerLabel.textColor = UIColor(white: 1, alpha: percent)
        }
    }
    
    deinit {
        self.scrollView.removeObserver(self, forKeyPath: "contentOffset")
    }
}
