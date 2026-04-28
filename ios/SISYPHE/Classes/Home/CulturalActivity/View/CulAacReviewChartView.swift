//
//  CulAacReviewChartView.swift
//  SISYPHE
//
//  Created by blank on 2024/8/13.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//
import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import struct SiSYPHEUIKit.SpacingMacro
import UIKit

class CulAacReviewChartView: UIView {
    var unfoldBlock: Function?

    override init(frame: CGRect) {
        super.init(frame: frame)

        setupUI()
    }

    lazy var contentLabel = UILabel().then {
        $0.textColor = .color_text_icon_black_2
        $0.font = .xRegular(14)
        $0.numberOfLines = 5
    }

    var closeContentButton: UIButton = {
        let button = UIButton()
        button.setTitle("收起", for: .normal)
        button.setTitleColor(.color_text_icon_black_1, for: .normal)
        button.titleLabel?.font = .xMedium(14)
        button.contentHorizontalAlignment = .right
        return button
    }()

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func setupUI() {
        backgroundColor = UIColor.adapterColor("#F5F5F5")
        si.viewRadius(4)

        addSubviews([contentLabel, closeContentButton])

        contentLabel.snp.makeConstraints { make in
            make.left.equalTo(SpacingMacro.spacing_s)
            make.right.equalTo(-SpacingMacro.spacing_s)
            make.top.equalToSuperview()
            make.bottom.equalToSuperview()
        }

        closeContentButton.snp.makeConstraints { make in
            make.right.equalTo(-SpacingMacro.spacing_s)
            make.bottom.equalTo(-4)
        }
        closeContentButton.rx.tap().throttle(RxTimeInterval.milliseconds(1000), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.detailLocationLabelAction()
        }).disposed(by: self.rx.disposeBag)
    }

    func configuModel(model: String, isUnfold: Bool) {
        var contentStr = model
        if isUnfold {
            contentStr += "\n"
        }
        let attr = NSMutableAttributedString(string: "\(contentStr)")
        let p = NSMutableParagraphStyle()
        p.lineSpacing = (20 - UIFont.xRegular(14).lineHeight)
        attr.addAttribute(NSAttributedString.Key.paragraphStyle, value: p, range: NSMakeRange(0, attr.length))
        attr.addAttribute(.font, value: UIFont.xRegular(14), range: NSMakeRange(0, attr.length))
        attr.addAttribute(.kern, value: 0.3, range: NSMakeRange(0, attr.length))
        contentLabel.attributedText = attr
        contentLabel.viewWithTag(1000)?.removeFromSuperview()
        if !isUnfold {
            self.closeContentButton.isHidden = true
            contentLabel.showTruncatedText(text: "展开", font: .xRegular(14), target: self, action: #selector(openContentLabelAction), contentWidth: QWidthScreen - 32 * 2)
        } else {
            self.contentLabel.numberOfLines = 0
            self.closeContentButton.isHidden = false
            if let lines = contentLabel.attributedText?.si.lines(QWidthScreen - 32 * 2) {
                if lines.count <= 5 {
                    self.closeContentButton.isHidden = true
                }
            }
        }
    }

    @objc
    func openContentLabelAction() {
        if self.unfoldBlock != nil {
            self.unfoldBlock!()
        }
    }

    @objc
    func detailLocationLabelAction() {
        if self.unfoldBlock != nil {
            self.unfoldBlock!()
        }
    }
}
