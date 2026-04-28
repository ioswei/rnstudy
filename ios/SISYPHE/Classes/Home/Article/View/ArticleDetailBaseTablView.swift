//
//  ThemeDetailBaseTablView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/12/30.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class ArticleDetailBaseTablView: UITableView {
    static var gestureRecognizer: Bool = true
    func gestureRecognizer(_ gestureRecognizer: UIGestureRecognizer, shouldRecognizeSimultaneouslyWith otherGestureRecognizer: UIGestureRecognizer) -> Bool {
        return ArticleDetailBaseTablView.gestureRecognizer
    }
}
