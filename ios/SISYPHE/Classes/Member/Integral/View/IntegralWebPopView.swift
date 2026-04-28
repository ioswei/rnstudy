//
//  IntegralWebPopView.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/8/10.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//
import let SiSYPHEBase.kMargin
import let SiSYPHEBase.QWidthScreen
import UIKit
import SnapKit
import Then
import WebKit


class IntegralWebPopView: UIView, WKScriptMessageHandler {

    // 是否从规则页面过来
    var isFromRule = false
    // 活动规则
    var urlStr = ""
    // 商品模型
    var prizeModel = PrizeList()
    // 按比例计算高度 - 375x812的机型下是300x510的比例
    let viewHeight = (QWidthScreen - 76) * 510 / 300
    
    /// 奖品等级背景
    lazy var levlImgView = UIImageView().then { imgView in
        imgView.contentMode = .scaleAspectFill
        imgView.image = R.image.act_level_5()
//        imgView.isHidden = true
        imgView.addSubview(levlLbl)
        levlLbl.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
    }
    
    /// 奖品登记文案
    lazy var levlLbl = UILabel().then { label in
        label.text = "一等奖"
        label.textColor = .xC50000
        label.textAlignment = .center
        label.font = .xRegular(10)
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .clear
        
        self.addSubviews([self.maskBgView,self.contentBgView])
        self.contentBgView.addSubviews([self.titleView, self.webView, self.gradientView, self.detailBtn, self.okButton])
        titleView.addSubviews([titleLabel,levlImgView])
        
        setUI()
        
    }

    func setUI() {
        maskBgView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        contentBgView.snp.makeConstraints { make in
            make.center.equalToSuperview()
            make.left.equalToSuperview().offset(38)
//            make.height.equalTo(460)
            make.height.equalTo(viewHeight)
        }
        titleView.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.centerX.equalToSuperview()
            make.width.lessThanOrEqualTo(QWidthScreen-125)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(20)
            make.left.equalToSuperview()
            make.bottom.equalToSuperview().inset(14)
        }
        levlImgView.snp.makeConstraints { make in
            make.centerY.equalTo(titleLabel)
            make.left.equalTo(titleLabel.snp.right).offset(4)
            make.size.equalTo(CGSize(width: 47, height: 20))
            make.right.equalToSuperview()
        }
        
        detailBtn.snp.makeConstraints { make in
            make.bottom.equalTo(okButton.snp.top).offset(-8)
            make.height.equalTo(18)
            make.left.right.equalToSuperview()
        }
        webView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.left.equalToSuperview().offset(25)
            make.top.equalTo(self.titleView.snp.bottom)
            make.bottom.equalTo(self.detailBtn.snp.top).offset(-9)
        }
        gradientView.snp.makeConstraints { make in
            make.bottom.equalTo(self.detailBtn.snp.top).offset(-9)
            make.height.equalTo(50)
            make.left.equalToSuperview().offset(kMargin)
            make.right.equalToSuperview().offset(-kMargin)
        }
        okButton.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(kMargin)
            make.right.equalToSuperview().offset(-kMargin)
            make.bottom.equalToSuperview().offset(-kMargin)
            make.height.equalTo(44)
        }
        
        detailBtn.si.imagePosition(at: .right, space: 6.fit)
    }
    
    // MARK: 数据配置
    func configData() {
        if !isFromRule {
            if let value = prizeModel.prizeType["value"] as? String {
                titleLabel.text = prizeModel.name
                levlLbl.text = prizeModel.prizeGrade["label"] as? String ?? ""
                switch prizeModel.prizeGrade["value"] as? String {
                case "ONE":
                    levlLbl.textColor = .xC50000
                    levlImgView.image = R.image.act_level_1()
                    break
                case "TWO":
                    levlLbl.textColor = UIColor(0xC37510)
                    levlImgView.image = R.image.act_level_2()
                    break
                case "THREE":
                    levlLbl.textColor = .x046626
                    levlImgView.image = R.image.act_level_3()
                    break
                case "FOUR":
                    levlLbl.textColor = UIColor(0x165F82)
                    levlImgView.image = R.image.act_level_4()
                    break
                case "FIVE":
                    levlLbl.textColor = .x333333
                    levlImgView.image = R.image.act_level_5()
                    break
                default:
                    levlImgView.isHidden = true
                    titleLabel.snp.remakeConstraints { make in
                        make.top.equalToSuperview().offset(20)
                        make.left.right.equalToSuperview()
                        make.bottom.equalToSuperview().inset(14)
                    }
                    break
                }
                
                let string = prizeModel.prizeDetailDesc.urlDecode()
                self.webView.loadHTMLString(string, baseURL: nil)

                if prizeModel.available == true && value == "REAL" {
                    detailBtn.isHidden = false
                } else {
                    detailBtn.isHidden = true
                    webView.snp.remakeConstraints { make in
                        make.centerX.equalToSuperview()
                        make.left.equalToSuperview().offset(25)
                        make.top.equalTo(self.titleView.snp.bottom)
                        make.bottom.equalTo(self.okButton.snp.top).offset(-8)
                    }
                    gradientView.snp.remakeConstraints { make in
                        make.bottom.equalTo(self.okButton.snp.top).offset(-8)
                        make.height.equalTo(50)
                        make.left.equalToSuperview().offset(kMargin)
                        make.right.equalToSuperview().offset(-kMargin)
                    }
                }
            }
        } else { // 展示规则
            levlImgView.isHidden = true
            titleLabel.snp.remakeConstraints { make in
                make.top.equalToSuperview().offset(20)
                make.left.right.equalToSuperview()
                make.bottom.equalToSuperview().inset(14)
            }
            
            webView.snp.remakeConstraints { make in
                make.centerX.equalToSuperview()
                make.left.equalToSuperview().offset(25)
                make.top.equalTo(self.titleView.snp.bottom)
                make.bottom.equalTo(self.okButton.snp.top).offset(-8)
            }
            gradientView.snp.remakeConstraints { make in
                make.bottom.equalTo(self.okButton.snp.top).offset(-8)
                make.height.equalTo(50)
                make.left.equalToSuperview().offset(kMargin)
                make.right.equalToSuperview().offset(-kMargin)
            }
            
            let string = urlStr.urlDecode()
            self.webView.loadHTMLString(string, baseURL: nil)
        }
    }

    func userContentController(_ userContentController: WKUserContentController, didReceive message: WKScriptMessage) {
        self.webView.showHyperlinks(message: message)
    }

    func show() {
        configData()
        
        backgroundColor = UIColor.init(white: 0, alpha: 0.5)
        self.alpha = 0
        UIView.animate(withDuration: 0.2) {
            self.alpha = 1
        }
    }

    func dismiss() {
        UIView.animate(withDuration: 0.2) {
            self.backgroundColor = .clear
            self.alpha = 0
        } completion: { _ in
            self.removeFromSuperview()
        }
    }
    
    // MARK: 点击事件
    @objc func detailBtnClick(){
        
        
        let vcModel = GoodsLinkModel(spuType: prizeModel.contentType, spuCode: prizeModel.spuCode)
        QLink.linkGoodsVC(from: vcModel)
        
    }
    
    @objc func tapMask() {
        dismiss()
    }
    
    @objc func okButtonClick() {
        dismiss()
    }

    // MARK: 控件
    lazy var titleLabel = UILabel.label(.xRegular(16), textColor: .black, text: "活动规则").then { label in
        label.textAlignment = .center
        label.numberOfLines = 1
    }
    
    lazy var titleView = UIView().then { view in
        
    }

    lazy var webView:WKWebView = {
        let webView = QKitHelper.loadWebView()
        // 设置背景色透明
        webView.isOpaque = false
        webView.backgroundColor = .clear
        webView.scrollView.backgroundColor = .clear
        webView.si.addScriptMessageHandlers([H5_Action_toLink, H5_Action_toDetail], self)
        return webView
    }()

    lazy var gradientView = UIImageView().then { imageView in
        imageView.image = R.image.integral_pop_web_mask()
        imageView.isUserInteractionEnabled = true
        imageView.backgroundColor = .clear
    }
    
    lazy var detailBtn = UIButton().then { (btn) in
        btn.setImage(R.image.integral_gotoDetail(), for: .normal)
        btn.setTitleColor(.adapterColor("#CE9853"), for: .normal)
        btn.titleLabel?.font = .xMedium(11)
        btn.contentHorizontalAlignment = .center
        btn.setTitle("该奖品商城在售，点击进入详情", for: .normal)
        btn.addTarget(self, action: #selector(detailBtnClick), for: .touchUpInside)
        btn.isHidden = true
    }
    
    lazy var maskBgView: UIView = {
        let view = UIView()
        view.backgroundColor = .xBlack(0.2)
        view.isUserInteractionEnabled = true
        view.addGestureRecognizer(UITapGestureRecognizer(target: self, action: #selector(tapMask)))
        return view
    }()
    
    lazy var contentBgView = UIImageView(ossImageName: "activityRuleBg").then { imageView in
        imageView.isUserInteractionEnabled = true
    }
    
    lazy var okButton = UIButton().then { button in
        button.cornerRadius = 4
        button.titleLabel?.font = .xMedium(14)
        button.setTitleColor(.white, for: .normal)
        button.setTitle("我知道了", for: .normal)
        button.backgroundColor = UIColor.x046626
        button.addTarget(self, action: #selector(okButtonClick), for: .touchUpInside)
    }
    
    // MARK: deinit

    deinit {
        self.webView.si.removeAllScriptMessageHandlers()
        QKitHelper.removeWebView(self.webView)
    }
}

