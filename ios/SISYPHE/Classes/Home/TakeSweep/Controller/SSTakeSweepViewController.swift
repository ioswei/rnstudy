//
//  SSTakeSweepViewController.swift
//  SISYPHE
//
//  Created by sy.best on 2023/8/31.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
// 扫一扫VC承载

import UIKit

class SSTakeSweepViewController: UIViewController {
    
    public var tabSweepView: SSTabSweepView?
    
    public var sweepView: SITabSweepView?
    
    /// 逛店首页扫码需要传入站点信息
    var stationCode: String?
    
    override func viewDidAppear(_ animated: Bool) {
        super.viewDidAppear(animated)
        if !Date.shouldExecuteNewLogic() {
            //此处要判断下是哪种tab
            if tabSweepView?.sweepView.isHidden == false {
                tabSweepView?.sweepView.showFirstView()
            }
        }
        
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        view.backgroundColor = .clear
        modalPresentationStyle = .overCurrentContext
    
    }
    
    /// 弹出扫一扫view
    public func showTakeSweep() {
        if Date.shouldExecuteNewLogic() {
            sweepView = SITabSweepView()
            sweepView?.sweepView.stationCode = stationCode
            sweepView?.linkPage = .dailyTopic
            sweepView?.show()
            sweepView?.dismissBlock = { [weak self] in
                guard let self = self else { return }
                self.navigationController?.dismiss(animated: false)
            }
        } else {
            tabSweepView = SSTabSweepView()
            tabSweepView?.sweepView.stationCode = stationCode
            tabSweepView?.linkPage = .dailyTopic
            tabSweepView?.show()
            tabSweepView?.dismissBlock = { [weak self] in
                guard let self = self else { return }
                self.navigationController?.dismiss(animated: false)
            }
        }
    }
    
    override func touchesBegan(_ touches: Set<UITouch>, with event: UIEvent?) {
        if view.subviews.count < 1 {
            if Date.shouldExecuteNewLogic() {
                sweepView?.dismiss()
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.6){
                    self.sweepView?.removeFromSuperview()
                }
            } else {
                tabSweepView?.dismiss()
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.6){
                    self.tabSweepView?.removeFromSuperview()
                }
            }
        }
        
    }
    
}
