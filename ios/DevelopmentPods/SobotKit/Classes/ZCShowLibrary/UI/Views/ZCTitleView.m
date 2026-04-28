//
//  ZCTitleView.m
//  SobotKit
//
//  Created by 张新耀 on 2019/9/2.
//  Copyright © 2019 zhichi. All rights reserved.
//

#import "ZCTitleView.h"
#import "ZCLibGlobalDefine.h"
#import "ZCUIXHImageViewer.h"
#import "ZCUIImageView.h"
#import "ZCUIImageTools.h"
#import "ZCLibClient.h"
#import "ZCUITools.h"

const CGFloat imageLength = 38;
const CGFloat space = 4;

@interface ZCTitleView() {
    CGFloat lastSize;
    CGFloat maxWidth;
}

@property (strong, nonatomic) UILabel *titleLabel;
@property (strong, nonatomic) ZCUIImageView *avatarImageView;

@end

@implementation ZCTitleView


- (instancetype)initWithFrame:(CGRect)frame {
    self = [super initWithFrame:frame];
    if (self) {
        self.frame = frame;
        self.userInteractionEnabled = YES;
        self.backgroundColor = UIColor.clearColor;
        [self layoutTitleUI];
        
    }
    return self;
}

- (instancetype)initWithCoder:(NSCoder *)aDecoder {
    self = [super initWithCoder:aDecoder];
    if (self) {
        [self layoutTitleUI];
    }
    return self;
}



- (void)layoutTitleUI {
    if (!_titleLabel) {
        CGRect f = self.frame;
        maxWidth = f.size.width;
        lastSize = f.size.width;

        _titleLabel = [[UILabel alloc] init];
        [_titleLabel setBackgroundColor:UIColor.clearColor];
        [_titleLabel setTextAlignment:NSTextAlignmentCenter];
        [_titleLabel setFont:[ZCUITools zcgetTitleFont]];
        [_titleLabel setTextColor:[ZCUITools zcgetTopViewTextColor]];
        [_titleLabel setAutoresizingMask:UIViewAutoresizingFlexibleTopMargin | UIViewAutoresizingFlexibleWidth];
        _titleLabel.numberOfLines = 1;
        [self addSubview:_titleLabel];


        _avatarImageView = [[ZCUIImageView alloc] init];
        [_avatarImageView setContentMode:UIViewContentModeScaleAspectFill];
        [_avatarImageView setFrame:CGRectMake(0, self.bounds.size.height / 2 - imageLength / 2, imageLength, imageLength)];
        [_avatarImageView setBackgroundColor:[UIColor clearColor]];
        _avatarImageView.layer.cornerRadius = imageLength / 2;
        _avatarImageView.layer.masksToBounds = YES;
        _avatarImageView.layer.borderWidth = 0.5f;
        _avatarImageView.layer.borderColor = [ZCUITools zcgetBackgroundColor].CGColor;
        [self addSubview:_avatarImageView];
        _avatarImageView.hidden = YES;

    }
}

- (void)setTitle:(NSString *)title image:(NSString *)imageUrl {
    _titleLabel.hidden = NO;
    _avatarImageView.hidden = NO;
    if (_titleLabel) {
        if (zcLibConvertToString(title).length > 0) {
            [_titleLabel setText:zcLibConvertToString(title)];
        } else {
            _titleLabel.hidden = YES;
        }

        if (zcLibConvertToString(imageUrl).length > 0) {
            UIImage *image = [ZCUITools zcuiGetBundleImage:imageUrl];
            if (image) {
                [_avatarImageView setImage:image];
            } else {
                [_avatarImageView loadWithURL:[NSURL URLWithString:zcLibConvertToString(imageUrl)]];
            }
        } else {
            _avatarImageView.hidden = YES;
        }
    }
    [self centerTitleView];
}

- (void)centerTitleView {
    if (self.avatarImageView.isHidden) {
        self.titleLabel.frame = self.bounds;
        self.titleLabel.center = CGPointMake(self.bounds.size.width / 2, self.bounds.size.height / 2);
    } else if(self.titleLabel.isHidden) {
        self.avatarImageView.center = CGPointMake(self.bounds.size.width / 2, self.bounds.size.height / 2);
    } else {
        CGSize size = [self.titleLabel sizeThatFits:CGSizeMake(self.titleLabel.bounds.size.width, NavBarHeight)];
        CGRect titleFrame = self.titleLabel.frame;
        CGRect avatarFrame = self.avatarImageView.frame;
        titleFrame.size.height = self.frame.size.height;
        titleFrame.origin.y = 0;
        avatarFrame.origin.y = self.frame.size.height / 2 - imageLength / 2;

        if (size.width > 0 && size.width > (self.bounds.size.width - imageLength - space)) {
            titleFrame.origin.x = imageLength + space;
            titleFrame.size.width = self.bounds.size.width - imageLength;
            avatarFrame.origin.x = 0;
        } else {
            avatarFrame.origin.x = (self.bounds.size.width - imageLength - size.width) / 2;
            titleFrame.origin.x = avatarFrame.origin.x + imageLength + space;
            titleFrame.size.width = size.width;
        }
        self.titleLabel.frame = titleFrame;
        self.avatarImageView.frame = avatarFrame;
    }
}

// 监听暗黑模式变化
- (void)traitCollectionDidChange:(UITraitCollection *)previousTraitCollection {
    [super traitCollectionDidChange:previousTraitCollection];
    if (@available(iOS 13.0, *)) {
        if ([self.traitCollection hasDifferentColorAppearanceComparedToTraitCollection:previousTraitCollection]) {
            self.avatarImageView.layer.borderColor = [ZCUITools zcgetBackgroundColor].CGColor;
        }
    }
}

- (void)layoutSubviews {
    [super layoutSubviews];
    if (lastSize != self.frame.size.width) {
        maxWidth = self.frame.size.width;
        lastSize = maxWidth;
        CGRect frame = self.frame;
        frame.size.width = maxWidth;
        self.frame = frame;
        [self centerTitleView];
    }
}

@end
