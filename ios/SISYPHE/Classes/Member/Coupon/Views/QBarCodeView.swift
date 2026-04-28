//
//  QBarCodeView.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/11.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import UIKit


class QBarCodeView: QModalView {
    var code: String = "" {
        willSet {
            self.barView.image = UIImage.generateBarCode(messgae: newValue, width: QWidthScreen-150.fit, height: (QWidthScreen-150.fit)*100.0/225.0)
            self.codeLab.text = newValue
            self.textAlignmentLeftAndRightWith(labWidth: QWidthScreen - 180.fit, lab: self.codeLab)
        }
    }
    var message = "" {
        willSet {
            self.detailView.text = newValue
            let attStrText = detailView.si.lineHeight(24.fit)
            if let rect = attStrText?.boundingRect(with: CGSize.init(width: QWidthScreen-40, height: 500),
                                                   options: .usesLineFragmentOrigin,
                                                   context: nil) {
                self.backViewHeight = 251.0.fit + rect.height + 75.0 + QHeightBottom
            }
        }
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        nextButton.rx.tap.subscribe { (_) in
            self.dismiss()
        }.disposed(by: rx.disposeBag)
    }

    // MARK: - viewLayout
    override func viewLayout() {
        super.viewLayout()

        self.titleLabel.text = R.string.localizable.couponDetailTitle()
        self.titleLabel.isHidden = false
        self.lineView.isHidden = true
        self.backViewHeight = 490.fit

        backView.addSubview(barView)
        barView.snp.makeConstraints { (make) in
            make.top.equalTo(lineView.snp.bottom).offset(40.fit)
            make.left.equalTo(75.fit)
            make.right.equalTo(-75.fit)
            make.height.equalTo(barView.snp.width).dividedBy(225.0/100.0)
        }

        backView.addSubview(codeLab)
        codeLab.snp.makeConstraints { (make) in
            make.top.equalTo(barView.snp.bottom).offset(6.fit)
            make.left.equalTo(85.fit)
            make.right.equalTo(-85.fit)
            make.height.equalTo(14)
        }

        backView.addSubview(detailView)
        detailView.snp.makeConstraints { (make) in
            make.top.equalTo(codeLab.snp.bottom).offset(24)
            make.left.equalTo(20)
            make.right.equalTo(-20)
            make.bottom.equalTo(-32-QHeightBottom)
        }
    }

    // MARK: - lazy properties
    lazy var codeLab: UILabel = {
        let view = UILabel()
        view.font = .xMedium(14)
        view.textColor = .xBlack(0.65)
        view.textAlignment = .center
        return view
    }()

    lazy var barView: UIImageView = {
        let view = UIImageView()

        return view
    }()

    lazy var detailView: UITextView = {
        let view = UITextView()
        view.textColor = .x7A7A7A
        view.font = .xLight(14)
        view.isEditable = false
        view.isSelectable = false
        view.textContainerInset = .zero

        return view
    }()

    lazy var nextButton: UIButton = {
        let view = UIButton()
        view.setTitle(R.string.localizable.knowButtonTitle(), for: .normal)
        view.setTitleColor(.xWhite(0.9), for: .normal)
        view.titleLabel?.font = .xRegular(14)
        view.cornerRadius = 4.fit
        view.backgroundColor = .x046626

        return view
    }()

    func textAlignmentLeftAndRightWith(labWidth: CGFloat, lab: UILabel) {
        guard let codeLabText = lab.text,codeLabText.count != 0 else {
            return
        }
        let attributes = [NSAttributedString.Key.font: lab.font]
        let option = NSStringDrawingOptions.usesLineFragmentOrigin
        let rect:CGRect = codeLabText.boundingRect(with: size, options: option, attributes: attributes as [NSAttributedString.Key : Any], context: nil)
        let labSize = rect.size

        let length = codeLabText.count - 1;

        let margin = (labWidth - labSize.width) / CGFloat(length);

        let number: NSNumber = NSNumber.init(value: Float(margin));

        let attribute:NSMutableAttributedString = NSMutableAttributedString.init(string: codeLabText);
        attribute.addAttribute(NSAttributedString.Key.kern, value: number, range: NSMakeRange(0, length))
        //        [attribute addAttribute:NSKernAttributeName value:number range:NSMakeRange(0,length)];
        lab.attributedText = attribute;
    }
}
