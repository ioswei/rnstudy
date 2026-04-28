//
//  SIFontScalingTitleDataSource.swift
//  SISYPHE
//
//  Created by Link on 2022/9/24.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import JXSegmentedView
import UIKit

class SIFontScalingTitleDataSource: JXSegmentedTitleDataSource {
    // MARK: - JXSegmentedViewDataSource

    override open func registerCellClass(in segmentedView: JXSegmentedView) {
        segmentedView.collectionView.register(SIFontScalingTitleCell.self, forCellWithReuseIdentifier: "cell")
    }
}
