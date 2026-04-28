//
//  SIChildrenTableView.swift
//  SISYPHE
//
//  Created by blank on 2025/1/7.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class SIChildrenTableView: UITableView {

    /// 这是实现手势穿透的关键代码
    func gestureRecognizer(_ gestureRecognizer: UIGestureRecognizer, shouldRecognizeSimultaneouslyWith otherGestureRecognizer: UIGestureRecognizer) -> Bool {
        if otherGestureRecognizer.view is LifeLibrarySubCollectionView {
            return true
        }
        return false
    }
}

