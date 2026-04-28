//
//  IconPlaceholderTextView.m
//  SISYPHE
//
//  Created by trimaximus on 2020/11/13.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

#import "IconPlaceholderTextView.h"

@interface IconPlaceholderTextView ()

@property (strong, nonatomic) UILabel *placeholderLabel;

@end


@implementation IconPlaceholderTextView

- (instancetype)initWithFrame:(CGRect)frame {
    self = [super initWithFrame:frame];
    if (self) {
        [self addSubview:self.placeholderLabel];
        self.showsVerticalScrollIndicator = NO;
        self.showsHorizontalScrollIndicator = NO;
        [[NSNotificationCenter defaultCenter] addObserver:self
                                                 selector:@selector(editingChanged:)
                                                     name:UITextViewTextDidChangeNotification
                                                   object:nil];
        [self addObserver:self forKeyPath:@"text" options:NSKeyValueObservingOptionNew context:nil];
    }
    return self;
}

- (void)observeValueForKeyPath:(NSString *)keyPath
                      ofObject:(id)object
                        change:(NSDictionary<NSKeyValueChangeKey,id> *)change
                       context:(void *)context {
    if ([keyPath isEqualToString:@"text"]) {
        NSString *targetText = [change objectForKey:NSKeyValueChangeNewKey];
        self.placeholderLabel.hidden = targetText.length > 0;
    }
}

- (void)layoutSubviews {
    [super layoutSubviews];
    [self.placeholderLabel sizeToFit];
    CGRect frame = self.placeholderLabel.frame;
    frame.origin.x = self.textContainerInset.left + 4;
    frame.origin.y = self.textContainerInset.top;
    self.placeholderLabel.frame = frame;
}

- (void)editingChanged:(NSNotification *)notification {
    if ([notification.object isEqual:self]) {
        self.placeholderLabel.hidden = self.text.length > 0;
    }
}

- (UILabel *)placeholderLabel {
    if (!_placeholderLabel) {
        _placeholderLabel = [[UILabel alloc] initWithFrame:CGRectZero];
        _placeholderLabel.text = @"请输入您想咨询的问题吧";
        _placeholderLabel.font = self.font;
        _placeholderLabel.textColor = [UIColor colorWithWhite:0 alpha:0.3];
    }
    return _placeholderLabel;
}

- (void)setFont:(UIFont *)font {
    [super setFont:font];
    [self.placeholderLabel setFont:font];
}

- (void)dealloc {
    [[NSNotificationCenter defaultCenter] removeObserver:self];
    [self removeObserver:self forKeyPath:@"text"];
}

@end
