//
//  DoubleExtensions.swift
//  SISYPHE
//
//  Created by blank on 2024/11/21.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import SwiftUI

extension Double {
    func formattedWithTwoDecimals() -> String {
        let formatter = NumberFormatter()
        formatter.minimumFractionDigits = 2
        formatter.maximumFractionDigits = 2
        formatter.numberStyle = .decimal
        return formatter.string(from: NSNumber(value: self)) ?? ""
    }
    
    func formattedWithCommas() -> String {
        let formatter = NumberFormatter()
        formatter.numberStyle = .decimal
        return formatter.string(from: NSNumber(value: self)) ?? ""
    }
    
}
