//
//  NSString+Category.h
//  EduCare for Parents
//
//  Created by Somer.King on 2018/1/22.
//  Copyright © 2018年 Somer.King. All rights reserved.
//

#import <UIKit/UIKit.h>

@interface NSString (Category)

/**
 计算文字的尺寸
 @param font 字体
 @return 文字的size
 */
+ (CGSize)sizeWithText:(NSString *)text font:(CGFloat)font;

- (CGSize)sizeWithMaxWidth:(CGFloat)width andFont:(UIFont *)font;

/**
 计算可变文字定宽的尺寸
 @param text 可变文字
 @param font 字体大小
 @param width 文字狂赌
 @return 文字长宽
 */
+ (CGSize)sizeWithText:(NSAttributedString *)text font:(CGFloat)font width:(CGFloat)width;
+ (CGSize)sizeWithAttText:(NSAttributedString *)text font:(UIFont *)font width:(CGFloat)width;
+ (CGSize)sizeWithAttText:(NSAttributedString *)text font:(UIFont *)font height:(CGFloat)height;

/**
  设置行间距和字间距
@param lineSpace 行间距
@param kern      字间距
@return 富文本
 */
- (NSAttributedString*)getAttributedStringWithLineSpace:(CGFloat)lineSpace kern:(CGFloat)kern;


- (NSMutableAttributedString *)masString:(NSString *)string lineSpace:(CGFloat)lineSpace span:(CGFloat)span withColor:(UIColor *)color withFont:(UIFont *)font;


/**
 文字阴影
 @param string 需要阴影的文字
 */
//+ (NSAttributedString *)shadowString:(NSString *)string;

/**
 可变字符串
 @param string 字符串
 @param font 字体
 @param fontColor 颜色
 @return 带有属性的字符串
 */
+ (NSMutableAttributedString *)getAttWithString:(NSString *)string font:(UIFont *)font fontColor:(UIColor *)fontColor;

- (NSMutableAttributedString *)masStringArray:(NSArray *)strings lineSpace:(CGFloat)lineSpace withColors:(NSArray *)colors withFonts:(NSArray *)fonts;
/**
 url编码无特殊符号
 @return 字符串
 */
- (NSString *)urlEncode;

/**
 url解码
 @return 有特殊服务，base64编码
 */
- (NSString *)urlDecode;

/**
 创建颜色字体
 @param string 其中改版的颜色字
 @param color 颜色字体
 @return 可变字符串
 */
- (NSMutableAttributedString *)masString:(NSString *)string withColor:(UIColor *)color withFont:(UIFont *)font;

@end
