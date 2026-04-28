//
//  SiWidget.swift
//  SiWidget
//
//  Created by 张传海 on 2024/7/12.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import WidgetKit
import SwiftUI

struct Provider: TimelineProvider {
    let index: Int
    init(index: Int) {
        self.index = index
    }
    
    func placeholder(in context: Context) -> SimpleEntry {
        SimpleEntry(date: Date(), index: index)
    }

    func getSnapshot(in context: Context, completion: @escaping (SimpleEntry) -> ()) {
        let entry = SimpleEntry(date: Date(), index: index)
        completion(entry)
    }

    func getTimeline(in context: Context, completion: @escaping (Timeline<Entry>) -> ()) {
        let timeline = Timeline(entries: [SimpleEntry(date: Date(), index: index)], policy: .atEnd)
        completion(timeline)
    }
}

struct SimpleEntry: TimelineEntry {
    let date: Date
    let index: Int
    init(date: Date, index: Int) {
        self.date = date
        self.index = index
    }
}

struct SiWidgetEntryView : View {
    var entry: SimpleEntry
    @Environment(\.widgetFamily) var family // 尺寸环境变量
    
    var body: some View {
        Image(entry.index == 0 ? "widget_search" : entry.index == 1 ? "widget_scan" : "widget_vip")
            .frame(width: 100, height: 100)
            .background(in: .circle)
    }
}

struct SiWidget: Widget {
    init() {
        
    }
    
    var index = 0
    var kind: String = ""
    var title: String {
        get{
            return index == 0 ? "搜图书" : index == 1 ? "扫一扫" : "会员码"
        }
    }
    
    var url: String {
        get{
            return index == 0 ? "sisyphe://v1/search" : index == 1 ? "sisyphe://v1/sweep" : "sisyphe://v1/vip"
        }
    }
    
    var body: some WidgetConfiguration {
        StaticConfiguration(kind: kind, provider: Provider(index: index)) { entry in
            if #available(iOS 17.0, *) {
                SiWidgetEntryView(entry: entry)
                    .containerBackground(.fill.tertiary, for: .widget)
                    .widgetURL(URL(string:url)!)
            } else {
                SiWidgetEntryView(entry: entry)
                    .padding()
                    .background()
                    .widgetURL(URL(string:url)!)
            }
        }
        .configurationDisplayName(title)
        .supportedFamilies([.accessoryCircular])
    }
    
    init(index: Int) {
        self.index = index
        kind = "SiWidget" + String(index)
    }
}
