//
//  OCRCameraTipView.swift
//  SISYPHE
//
//  Created by 张传海 on 2023/2/27.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit


class OCRCameraTipView: UIView {

    lazy var takeButton = NoHighlightButton().then { button in
        button.setTitle("知道了", for: .normal)
        button.setTitleColor(.white, for: .normal)
        button.backgroundColor = .x046626
        button.titleLabel?.font = .xRegular(12.fit)
        button.si.viewRadius(2)
        button.si.setEnlargeEdge(top: 16, bottom: 16, left: 16, right: 16)
        button.addTarget(self, action: #selector(knonwPressed), for: .touchUpInside)
    }
    
    lazy var markImgView = UIImageView().then { imgView in
        imgView.contentMode = .scaleAspectFill
        imgView.image = R.image.ocr_mark()
    }
    
    lazy var tipLbl = UILabel().then { label in
        label.text = "为了快速精准地识别文字建议识别内容清晰、不倾斜"
        label.textColor = .white
        label.font = .xRegular(12.fit)
        label.numberOfLines = 2
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .xBlack(0.6)
        si.viewRadius(4.fit)
        initViews()
        
        let att = NSAttributedString.init(string: "为了快速精准地识别文字\n建议识别内容清晰、不倾斜")
        tipLbl.attributedText = att
        tipLbl.si.lineHeight(18.fit)
        
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func initViews() {
        addSubviews([takeButton,markImgView,tipLbl])
        markImgView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 24.fit, height: 27.fit))
            make.centerY.equalToSuperview()
            make.left.equalToSuperview().offset(15.fit)
        }
        
        takeButton.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 60.fit, height: 28.fit))
            make.centerY.equalToSuperview()
            make.right.equalToSuperview().inset(16.fit)
        }
        
        tipLbl.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalToSuperview().offset(46.fit)
        }
        
    }
    
    @objc func knonwPressed() {
        self.removeFromSuperview()
        QData.cache.set(string: "1", forKey: QKeys.ocrFirstAlert.rawValue)
    }

}
