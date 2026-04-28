//
//  ZCQuickEntryView.m
//  SobotKit
//
//  Created by lizhihui on 2018/5/25.
//  Copyright © 2018年 zhichi. All rights reserved.
//

#import "ZCQuickEntryView.h"
#import "ZCLibGlobalDefine.h"
#import "ZCUIColorsDefine.h"
#import "ZCPlatformTools.h"
#import "ZCUIKeyboard.h"
#import "ZCUIImageTools.h"

@interface ZCQuickEntryView() {
    CGFloat viewWidth;
    CGFloat viewHeight;
    NSMutableArray * listArray;
    ZCUIKeyboard * _keyboardView;
    UIScrollView * _scrollView;
}

@end

@implementation ZCQuickEntryView

- (ZCQuickEntryView *)initCustomViewWith:(NSMutableArray *)array WithView:(UIView *)view {
    self = [super init];
    if (self) {
        viewWidth = view.frame.size.width;
        viewHeight = view.frame.size.height;
        listArray = array;
        if (!listArray) {
            listArray = [NSMutableArray array];
        }
        self.frame = CGRectMake(0, 0, viewWidth, 44);
        self.autoresizingMask = UIViewAutoresizingFlexibleWidth | UIViewAutoresizingFlexibleHeight;
        self.autoresizesSubviews = YES;
        [self createSubviews];
    }
    return  self;
}

- (void)setFrame:(CGRect)frame {
    [super setFrame:frame];
    [_scrollView setContentInset:UIEdgeInsetsMake(0, 0, 0, 0)];
    NSString *version = [UIDevice currentDevice].systemVersion;
      if (version.doubleValue >= 11.0) {
         if([UIApplication sharedApplication].statusBarOrientation == UIInterfaceOrientationLandscapeRight){
             [_scrollView setContentInset:UIEdgeInsetsMake(0, XBottomBarHeight, 0, 0)];
          }
      }
    
}

- (void)createSubviews {
    _scrollView = [[UIScrollView alloc] initWithFrame:CGRectMake(0, 0, viewWidth, 44)];
    _scrollView.showsHorizontalScrollIndicator = NO;
    _scrollView.bounces = NO;
    _scrollView.autoresizingMask = UIViewAutoresizingFlexibleWidth;
    _scrollView.backgroundColor = [UIColor clearColor];
    [self addSubview:_scrollView];

    CGFloat x = 16;
    for (int i = 0; i < listArray.count; i++) {
        UIButton * itemBtn = [self addItemView:listArray[i] withX:x withY:8 withW:88 withH:28];
        itemBtn.userInteractionEnabled = YES;
        itemBtn.tag = i;
        [itemBtn addTarget:self action:@selector(itemClick:) forControlEvents:UIControlEventTouchUpInside];
        itemBtn.layer.borderWidth = 0.5;
        x = x + CGRectGetWidth(itemBtn.frame) + 12;
        [_scrollView addSubview:itemBtn];
    }
    [_scrollView setContentSize:CGSizeMake(x, 0)];
}


- (UIButton*)addItemView:(ZCLibCusMenu *)model withX:(CGFloat)x withY:(CGFloat)y withW:(CGFloat)w withH:(CGFloat)h {
    UIButton *button = [[UIButton alloc] initWithFrame:CGRectMake(x, y, w, h)];
    [button setBackgroundColor:UIColor.whiteColor];
    button.layer.cornerRadius = h * 0.5;
    button.layer.borderWidth = 0.5;
    UIColor *titleColor = [UIColor colorWithRed:4.f / 255.f
                                          green:102.f / 255.f
                                           blue:38.f / 255.f
                                          alpha:1];
    button.layer.borderColor = titleColor.CGColor;
    button.layer.masksToBounds = YES;
    button.titleLabel.font = [UIFont systemFontOfSize:12 weight:UIFontWeightRegular];
    [button setTitleColor:titleColor forState:UIControlStateNormal];
    NSString *title = zcLibConvertToString(model.title);
    [button setTitle:title forState:UIControlStateNormal];
    UIImage *icon;
    if ([title isEqualToString:@"申请售后"]) {
        icon = [UIImage imageNamed:@"sobot-quick-afterSale"];
    } else if ([title isEqualToString:@"物流查询"]) {
        icon = [UIImage imageNamed:@"sobot-quick-express"];
    } else if ([title isEqualToString:@"发票服务"]) {
        icon = [UIImage imageNamed:@"sobot-quick-invoice"];
    } else if ([title isEqualToString:@"门店查询"]) {
        icon = [UIImage imageNamed:@"sobot-quick-store"];
    }
    if (icon) {
        [button setImage:icon forState:UIControlStateNormal];
    }
    
    return button;
}

- (void)showInView:(UIView *)view{
    [view addSubview:self];
    // 如果技能组先出现，为遮挡技能组的显示
//    [self insertSubview:_quickEntryView aboveSubview:_listTable];
}

- (void)tappedCancel:(BOOL) isClose{
    
}

-(void)itemClick:(UIButton *)sender{
//    UIButton * btn = (UIButton*)sender;
//    NSLog(@"%@",btn.titleLabel.text);
    if (_quickClickBlock) {
        _quickClickBlock(listArray[sender.tag]);
    }
}

@end
