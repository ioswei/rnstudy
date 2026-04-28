//
//  QuestionShareView.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/6/2.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import UIKit


class QuestionShareView: UIView {

    static let height: CGFloat = 92 + (QWidthScreen - 40) * (407.0 / 335.0)

    lazy var bottomView = UIView().then { view in
        view.backgroundColor = .white
        let logo = UIImageView(image: R.image.ic_share_logo())
        view.addSubview(logo)
        logo.snp.makeConstraints { maker in
            maker.centerY.equalToSuperview().offset(-1)
            maker.leading.equalToSuperview().offset(19)
        }
        view.addSubview(self.qrCode)
        self.qrCode.snp.makeConstraints { maker in
            maker.width.height.equalTo(48)
            maker.top.equalToSuperview().offset(15)
            maker.trailing.equalToSuperview().offset(-19)
        }
        let label = UILabel()
        label.font = .xRegular(9)
        label.textColor = .xBlack(0.65)
        label.text = "西西弗APP"
        view.addSubview(label)
        label.snp.makeConstraints { maker in
            maker.centerX.equalTo(self.qrCode)
            maker.top.equalTo(self.qrCode.snp.bottom).offset(4)
        }
    }

    let contentImageView = UIImageView().then { (imageView) in
        imageView.isHidden = true
        imageView.contentMode = .scaleAspectFit
    }

    lazy var qrCode = UIImageView()

    lazy var card = UIImageView().then { imageView in

        imageView.addSubview(contentImageView)
        imageView.setWinWillImage("question-share-card")
        let topImageView = UIImageView().setWinWillImage("question-share-top")
        imageView.addSubview(topImageView)
        topImageView.snp.makeConstraints { maker in
            maker.top.trailing.equalToSuperview()
        }
        let questionIcon = UIImageView().setWinWillImage("question-share-number")
        imageView.addSubviews([questionIcon, self.numberLabel])
        questionIcon.snp.makeConstraints { maker in
            maker.leading.equalToSuperview()
            maker.top.equalToSuperview().offset(16)
        }
        self.numberLabel.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(48)
            maker.centerY.equalTo(questionIcon).offset(-4)
        }
        let quote = UIImageView().setWinWillImage("winwill_question_introduction")
        imageView.addSubviews([quote, self.contentLabel])
        self.contentLabel.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(kWinWillQuestionMinLeft)
            maker.trailing.equalToSuperview().offset(-kWinWillQuestionMinLeft)
            maker.centerY.equalToSuperview().offset(20)
        }
        quote.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(2)
            maker.top.equalTo(self.contentLabel).offset(-28)
        }
    }
    lazy var numberLabel = UILabel().then { label in
        label.font = .sMedium20
        label.textColor = UIColor(hex: 0xB87132)
        label.text = "000"
    }
    lazy var contentLabel = UILabel().then { label in
        label.textColor = .black
        label.numberOfLines = 0
        label.textAlignment = .justified
    }

    var shareModel: ShareModel? {
        didSet {
            guard let model = self.shareModel else { return }
            let numberString = String(format: "%.3d", model.questionCode.int ?? 0)
            self.numberLabel.text = numberString
            self.qrCode.image = UIImage.createClearQRCodeImage(text: model.shareUrl ?? "")
            let maxFont = UIFont.xRegular(18)
            let lineHeight = maxFont.lineHeight
            let lineWidth = QWidthScreen - (kWinWillQuestionMaxLeft + 20) * 2
            let contentHeight = NSString(string: model.questionContent)
                .boundingRect(with: CGSize(width: lineWidth, height: CGFloat.greatestFiniteMagnitude),
                              options: [.usesLineFragmentOrigin, .usesFontLeading],
                              attributes: [.font: maxFont], context: nil).height
            let numberOfLines = Int(contentHeight / lineHeight)

            if model.questionIMGUrl.count > 0 {
                contentImageView.si.loadImagePath(path: model.questionIMGUrl, true, isAddPercentEncoding: false)
                contentImageView.isHidden = false
                contentImageView.snp.remakeConstraints { (make) in
                    make.width.equalTo(252)
                    make.height.equalTo(140)
                    make.centerX.equalToSuperview()
                    make.centerY.equalToSuperview().offset(-30)
                }
            } else {
                contentImageView.isHidden = true
            }

            if numberOfLines > 3 {
                self.contentLabel.font = .xRegular(14)
                contentLabel.si.lineHeight(21)
                contentLabel.snp.remakeConstraints { (maker) in
                    maker.leading.equalToSuperview().offset(kWinWillQuestionMinLeft)
                    maker.trailing.equalToSuperview().offset(-kWinWillQuestionMinLeft)
                    if model.questionIMGUrl.count > 0 {
                        maker.top.equalTo(contentImageView.snp.bottom).offset(3)
                    } else {
                        maker.centerY.equalToSuperview().offset(20)
                    }
                }

            } else {
                self.contentLabel.font = .xRegular(18)
                contentLabel.si.lineHeight(27)
                contentLabel.snp.remakeConstraints { (maker) in
                    maker.leading.equalToSuperview().offset(kWinWillQuestionMaxLeft)
                    maker.trailing.equalToSuperview().offset(-kWinWillQuestionMaxLeft)
                    if model.questionIMGUrl.count > 0 {
                        maker.top.equalTo(contentImageView.snp.bottom).offset(3)
                    } else {
                        maker.centerY.equalToSuperview().offset(20)
                    }
                }
            }

            self.contentLabel.text = model.questionContent
            self.contentLabel.textAlignment = .justified



 
        }
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.addSubview(self.bottomView)
        self.bottomView.snp.makeConstraints { maker in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.height.equalTo(92)
        }
        self.addSubview(self.card)
        self.card.snp.makeConstraints { maker in
            maker.leading.top.trailing.equalToSuperview()
            maker.bottom.equalTo(self.bottomView.snp.top)
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
