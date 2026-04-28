//
//  NSString+Category.m
//  EduCare for Parents
//
//  Created by Somer.King on 2018/1/22.
//  Copyright © 2018年 Somer.King. All rights reserved.
//

#import "NSString+Category.h"

@implementation NSString (Category)

+ (CGSize)sizeWithText:(NSString *)text font:(CGFloat)font {
    CGSize size = [text sizeWithAttributes: @{NSFontAttributeName:[UIFont systemFontOfSize:font]}];
    return size;
}

- (CGSize)sizeWithMaxWidth:(CGFloat)width andFont:(UIFont *)font
{
    CGSize maxSize = CGSizeMake(width, MAXFLOAT);
    NSDictionary *dict = @{NSFontAttributeName : font};
    return [self boundingRectWithSize:maxSize options:NSStringDrawingUsesLineFragmentOrigin attributes:dict context:nil].size;
}

+ (CGSize)sizeWithText:(NSAttributedString *)text font:(CGFloat)font width:(CGFloat)width{
    UILabel *label = [[UILabel alloc]init];
    label.font = [UIFont systemFontOfSize:font];
    label.frame = CGRectMake(0, 0, width, MAXFLOAT);
    label.attributedText = text;
    label.lineBreakMode = NSLineBreakByWordWrapping;
    label.numberOfLines = 0;
    [label sizeToFit];
    
    CGFloat oneLineH = [NSString sizeWithText:@"Edu" font:font].height;
    CGFloat contH = CGRectGetHeight(label.frame);
    if (contH <= 2 * oneLineH) {
        contH = oneLineH;
    }
    CGSize size = CGSizeMake(CGRectGetWidth(label.frame), contH);
    
    return size;
}

+ (CGSize)sizeWithAttText:(NSAttributedString *)text font:(UIFont *)font width:(CGFloat)width{
    UILabel *label = [[UILabel alloc]init];
    label.frame = CGRectMake(0, 0, width, MAXFLOAT);
    label.font = font;
    label.attributedText = text;
    label.lineBreakMode = NSLineBreakByClipping;
    label.numberOfLines = 0;
    [label sizeToFit];
    
    CGFloat oneLineH = [@"我的" sizeWithAttributes: @{NSFontAttributeName:font}].height;
    CGFloat contH = CGRectGetHeight(label.frame);
    if (contH <= 2 * oneLineH) {
        contH = oneLineH;
    }
    CGSize size = CGSizeMake(CGRectGetWidth(label.frame), contH);
    
    return size;
}

+ (CGSize)sizeWithAttText:(NSAttributedString *)text font:(UIFont *)font height:(CGFloat)height{
    UILabel *label = [[UILabel alloc]init];
    label.frame = CGRectMake(0, 0, MAXFLOAT, height);
    label.attributedText = text;
    label.font = font;
    label.lineBreakMode = NSLineBreakByWordWrapping;
    label.numberOfLines = 0;
    [label sizeToFit];
    
    CGFloat oneLineH = [@"我的" sizeWithAttributes: @{NSFontAttributeName:font}].height;
    CGFloat contH = CGRectGetHeight(label.frame);
    if (contH <= 2 * oneLineH) {
        contH = oneLineH;
    }
    CGSize size = CGSizeMake(CGRectGetWidth(label.frame), contH);
    
    return size;
}


- (NSAttributedString*)getAttributedStringWithLineSpace:(CGFloat)lineSpace kern:(CGFloat)kern {
    NSMutableParagraphStyle *paragraphStyle = [NSMutableParagraphStyle new];
    //调整行间距
    paragraphStyle.lineSpacing = lineSpace;
NSDictionary*attriDict = @{NSParagraphStyleAttributeName:paragraphStyle,NSKernAttributeName:@(kern)};
    NSMutableAttributedString *attributedString = [[NSMutableAttributedString alloc] initWithString:self attributes:attriDict];
    return attributedString;
}

- (NSString *)stringWithDurataion:(NSString *)duration{
    NSDateFormatter *fmt = [[NSDateFormatter alloc] init];
    fmt.dateFormat = @"HH:mm:ss";
    NSDate *b = [fmt dateFromString:self];
    NSDate *d = [b dateByAddingTimeInterval:[duration integerValue] * 60];
    fmt.dateFormat = @"HH:mm";
    NSString *title = [NSString stringWithFormat:@"%@-%@", [fmt stringFromDate:b], [fmt stringFromDate:d]];
    return title;
}

+ (NSString *)saveStringWithOnly:(NSString *)name token:(NSString *)token{
    return [[NSSearchPathForDirectoriesInDomains(NSDocumentDirectory, NSUserDomainMask, YES) firstObject] stringByAppendingPathComponent:[NSString stringWithFormat:@"%@%@.data",token,name]];
}


+ (NSMutableAttributedString *)getAttWithString:(NSString *)string font:(UIFont *)font fontColor:(UIColor *)fontColor{
    if (string == nil) {
        return [[NSMutableAttributedString alloc] init];
    }
    NSMutableAttributedString *placeholderAtt = [[NSMutableAttributedString alloc] initWithString:string];
    [placeholderAtt addAttribute:NSForegroundColorAttributeName
                           value:fontColor
                           range:NSMakeRange(0, string.length)];
    [placeholderAtt addAttribute:NSFontAttributeName
                           value:font
                           range:NSMakeRange(0, string.length)];
    return placeholderAtt;
}

- (NSString *)urlEncode{
    NSString *charactersToEscape = @"?!@#$^&%*+,:;='\"`<>()[]{}/\\| ";
    NSCharacterSet *allowedCharacters = [[NSCharacterSet characterSetWithCharactersInString:charactersToEscape] invertedSet];
    NSString *sec = [self stringByAddingPercentEncodingWithAllowedCharacters:allowedCharacters];
    return sec;
}

- (NSString *)urlDecode{
    return [self stringByAddingPercentEncodingWithAllowedCharacters:[NSCharacterSet URLFragmentAllowedCharacterSet]];
//    return [self stringByReplacingPercentEscapesUsingEncoding:NSUTF8StringEncoding];
}

- (NSString *)sk_stringByReplacingOccurrencesOfString:(NSString *)target withString:(NSString *)replacement{
    if (replacement == nil) {
        replacement = @"";
    }
    return [self stringByReplacingOccurrencesOfString:target withString:replacement];
}

- (NSMutableAttributedString *)masString:(NSString *)string withColor:(UIColor *)color withFont:(UIFont *)font{
    
    NSMutableAttributedString *textColor = [[NSMutableAttributedString alloc]initWithString:self];
    if (string == nil || ![string isKindOfClass:[NSString class]]) {
        return textColor;
    }
    NSRange rangel = [[textColor string] rangeOfString:string];
    [textColor addAttribute:NSForegroundColorAttributeName value:color range:rangel];
    [textColor addAttribute:NSFontAttributeName value:font range:rangel];
    
    return textColor;
}

- (NSMutableAttributedString *)masString:(NSString *)string lineSpace:(CGFloat)lineSpace span:(CGFloat)span withColor:(UIColor *)color withFont:(UIFont *)font{
    NSMutableAttributedString *textColor = [[NSMutableAttributedString alloc]initWithString:self];
    NSRange rangel = [[textColor string] rangeOfString:string];
    [textColor addAttribute:NSForegroundColorAttributeName value:color range:rangel];
    [textColor addAttribute:NSFontAttributeName value:font range:rangel];
    [textColor addAttribute:NSKernAttributeName value:@(span) range:rangel];
    
    NSMutableParagraphStyle *paragraphStyle = [NSMutableParagraphStyle new];
        //调整行间距
    paragraphStyle.lineBreakMode = NSLineBreakByTruncatingTail;
    paragraphStyle.lineSpacing = lineSpace;
    [textColor addAttribute:NSParagraphStyleAttributeName value:paragraphStyle range:[[textColor string] rangeOfString:self]];
    
    return textColor;
}

- (NSMutableAttributedString *)masStringArray:(NSArray *)strings lineSpace:(CGFloat)lineSpace withColors:(NSArray *)colors withFonts:(NSArray *)fonts{
    NSMutableAttributedString *textColor = [[NSMutableAttributedString alloc]initWithString:self];
    for (int i = 0; i < strings.count; i ++) {
        NSRange rangel = [[textColor string] rangeOfString:strings[i]];
        [textColor addAttribute:NSForegroundColorAttributeName value:colors[i] range:rangel];
        [textColor addAttribute:NSFontAttributeName value:fonts[i] range:rangel];
    }
    
    NSMutableParagraphStyle *paragraphStyle = [NSMutableParagraphStyle new];
        //调整行间距
    paragraphStyle.lineBreakMode = NSLineBreakByTruncatingTail;
    paragraphStyle.lineSpacing = lineSpace;
    [textColor addAttribute:NSParagraphStyleAttributeName value:paragraphStyle range:[[textColor string] rangeOfString:self]];
    
    return textColor;
}

@end
