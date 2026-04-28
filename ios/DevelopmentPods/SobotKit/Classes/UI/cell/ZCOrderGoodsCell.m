//
//  ZCOrderGoodsCell.m
//  SobotKit
//
//  Created by 张新耀 on 2019/9/29.
//  Copyright © 2019 zhichi. All rights reserved.
//

#import "ZCLibGlobalDefine.h"
#import "ZCLibStatusDefine.h"
#import "ZCOrderGoodsCell.h"
#import "ZCStoreConfiguration.h"
#import "ZCUIColorsDefine.h"
#import "ZCUIImageView.h"
#import "ZCUIXHImageViewer.h"

/// 标题颜色（商品名称）
#define ZCOrderGoodsCellTitleColor    UIColorFromRGB(0x505679)
/// 副标题颜色（订单状态、价格、时间、交易门店）
#define ZCOrderGoodsCellSubTitleColor UIColorFromRGB(0x5E6683)
/// 商品图片大小
#define ZCOrderGoodsCellImageSize     CGSizeMake(57, 57)

/// 底部订单状态、编码、店铺名称、下单时间 label高度
#define orderInfoH                    17.0
//标题高度
#define titleH                        20.0
//价格高度
#define priceH                        18.0
//线条高度
#define lineViewH                     1.0

//显示内容距离顶部
#define bgTopSpace                    12
//显示内容距离底部
#define bgBottomSpace                 14
//价格距离标题顶部间距
#define priceTopSpace                 4
//线条距离标题顶部间距
#define lineOfTitleTopSpace           7
//线条距离价格顶部间距
#define lineOfPriceTopSpace           22
//线条距离图片顶部间距
#define lineOfImageTopSpace           7
//线条距离订单信息显示的间距（状态等）
#define infoTopSpace                  4
//订单信息之间的间距 状态 店铺名称等
#define infoSpace                     2
//标题左间距 距离图片
#define titleLeftSpace                8

//容器卡片边距
#define containerMarginWidth          16
//容器卡片底部边距
#define containerBottomMarginWidth    10
//容器显示内容距离卡片边距
#define containerPaddingWidth         16

/// 订单cell
@interface ZCOrderGoodsCell () {
}

//@property (nonatomic,strong) UIView *cellBgView;

@property (nonatomic, strong) ZCUIImageView *imgPhoto;

@property (nonatomic, strong) UILabel *lblTextTitle;

@property (nonatomic, strong) UILabel *lblPrice;
@property (nonatomic, strong) UILabel *lblStatus;
@property (nonatomic, strong) UILabel *lblShopName;
@property (nonatomic, strong) UILabel *lblOrderNo;
@property (nonatomic, strong) UILabel *lblOrderTime;
@property (nonatomic, strong) UIView *lineView;

//@property (nonatomic,strong) UIView *cellBgView;

@end




@implementation ZCOrderGoodsCell


- (instancetype)initWithStyle:(UITableViewCellStyle)style reuseIdentifier:(NSString *)reuseIdentifier {
    self = [super initWithStyle:style reuseIdentifier:reuseIdentifier];

    if (self) {
        self.ivBgView.userInteractionEnabled = YES;

        _imgPhoto = [[ZCUIImageView alloc] init];
        [_imgPhoto setBackgroundColor:[UIColor clearColor]];
        [_imgPhoto setContentMode:UIViewContentModeScaleAspectFill];
        _imgPhoto.layer.cornerRadius = 5;
        _imgPhoto.layer.masksToBounds = YES;
        [self.contentView addSubview:_imgPhoto];

        // title标题
        _lblTextTitle = [self createSubLable];
        [_lblTextTitle setTextColor:ZCOrderGoodsCellTitleColor];
        [_lblTextTitle setFont:PingFangSCMedium(14)];
        [self.contentView addSubview:_lblTextTitle];

        // 标签价格
        _lblPrice = [self createSubLable];
        [_lblPrice setTextColor:[UIColor blackColor]];
        [self.contentView addSubview:_lblPrice];

        // 标签状态
        _lblStatus = [self createSubLable];
        [self.contentView addSubview:_lblStatus];

        // 店铺名称
        _lblShopName = [self createSubLable];
        [self.contentView addSubview:_lblShopName];

        // 标签订单编码
        _lblOrderNo = [self createSubLable];
        [self.contentView addSubview:_lblOrderNo];

        // 标签下单时间
        _lblOrderTime = [self createSubLable];
        [self.contentView addSubview:_lblOrderTime];


        _lineView = [[UIView alloc] init];
        [_lineView setBackgroundColor:UIColorFromThemeColor(ZCBgLineColor)];
        [self.contentView addSubview:_lineView];

        [self.contentView setBackgroundColor:[UIColor clearColor]];


        //设置点击事件
        UITapGestureRecognizer *tapGesturer = [[UITapGestureRecognizer alloc]initWithTarget:self action:@selector(tap:)];
        self.ivBgView.userInteractionEnabled = YES;
        [self.ivBgView addGestureRecognizer:tapGesturer];
    }

    return self;
}

- (UILabel *)createSubLable {
    // 标签
    UILabel *lblTemp = [[UILabel alloc]initWithFrame:CGRectMake(0, 0, 0, 0)];

    [lblTemp setTextAlignment:NSTextAlignmentLeft];
    [lblTemp setFont:PingFangSCMedium(12)];
    [lblTemp setBackgroundColor:[UIColor clearColor]];
    [lblTemp setTextColor:ZCOrderGoodsCellSubTitleColor];
    lblTemp.numberOfLines = 1;

    return lblTemp;
}

- (BOOL)gestureRecognizer:(UIGestureRecognizer *)gestureRecognizer shouldReceiveTouch:(UITouch *)touch {
    //    if ([NSStringFromClass([touch.view class]) isEqualToString:@"UITableViewCellContentView"]) {
    //        //判断如果点击的是tableView的cell，就把手势给关闭了
    //        return NO;//关闭手势
    //    }
    //    //否则手势存在
    //    return YES;

    //    if (![NSStringFromClass([touch.view class]) isEqualToString:@"UIButton"]) {
    //        if(self.delegate && [self.delegate respondsToSelector:@selector(cellItemLinkClick:type:obj:)]){
    //            [self.delegate cellItemLinkClick:@"" type:ZCChatCellClickTypeOpenURL obj:[self getZCproductInfo].link];
    //        }
    //    }
    return YES;
}

+ (NSDictionary *)getZCproductInfo:(ZCLibMessage *)tempModel {
    NSDictionary *dict = nil;

    if (tempModel.richModel.msg != nil) {
        @try {
            NSError *err;
            dict = [NSJSONSerialization JSONObjectWithData:[zcLibConvertToString(tempModel.richModel.msg) dataUsingEncoding:NSUTF8StringEncoding] options:NSJSONReadingMutableLeaves error:&err];
        } @catch (NSException *exception) {
        } @finally {
        }
    }

    return dict;
}

- (NSMutableAttributedString *)getOtherColorString:(NSString *)string Color:(UIColor *)Color withString:(NSString *)originalString {
    NSMutableAttributedString *attributedString = [
        [NSMutableAttributedString alloc]
        initWithString:zcLibConvertToString(originalString)
        ];

    [attributedString addAttribute:NSForegroundColorAttributeName
                             value:Color
                             range:[attributedString.string rangeOfString:zcLibConvertToString(string)]
    ];
    return attributedString;
}

- (CGFloat)InitDataToView:(ZCLibMessage *)model time:(NSString *)showTime {
    CGFloat height = [super InitDataToView:model time:showTime];

    self.tempModel = model;
    //和商品卡片宽度保存一致
    self.maxWidth = 282;

    NSDictionary *dict = model.miniPageDic;

    if (dict == nil) {
        dict = [ZCOrderGoodsCell getZCproductInfo:model];
    }

    self.ivBgView.hidden = NO;

    _imgPhoto.hidden = YES;
    _lblTextTitle.hidden = YES;
    _lblPrice.hidden = YES;
    _lblStatus.hidden = YES;
    _lblShopName.hidden = YES;
    _lblOrderTime.hidden = YES;
    _lineView.hidden = YES;
    _lblOrderNo.hidden = YES;
    [_imgPhoto setImage:[ZCUITools zcuiGetBundleImage:@"zcicon_default_goods"]];

    if (dict) {
        NSArray *goods = dict[@"goods"];


        NSString *goodsDesc = @"";

        if (goods && [goods isKindOfClass:[NSArray class]] && goods.count > 0) {
            NSDictionary *good = goods[0];
            goodsDesc = good[@"name"];

            if ([good[@"pictureUrl"] isEqualToString:@"VC"]) {
                _imgPhoto.image = [UIImage imageNamed:@"placeholder_vc"];
            } else if ([good[@"pictureUrl"] isEqualToString:@"CF"]) {
                _imgPhoto.image = [UIImage imageNamed:@"placeholder_cf"];
            } else if ([good[@"pictureUrl"] isEqualToString:@"CP"]) {
                _imgPhoto.image = [UIImage imageNamed:@"placeholder_cp"];
            } else if ([good[@"pictureUrl"] isEqualToString:@"EXCITATION_GIFT"]) {
                _imgPhoto.image = [UIImage imageNamed:@"placeholder_gift"];
            } else if ([good[@"pictureUrl"] isEqualToString:@"EXCITATION_COUPON"])  {
                _imgPhoto.image = [UIImage imageNamed:@"placeholder_cp"];
            } else if ([good[@"pictureUrl"] isEqualToString:@"EXCITATION_USER"]) {
                _imgPhoto.image = [UIImage imageNamed:@"placeholder_user"];
            } else {
                if (zcUrlEncodedString(good[@"pictureUrl"]).length == 0 ) {
                    _imgPhoto.image = [ZCUITools zcuiGetBundleImage:@"zcicon_default_goods"];
                } else {
                    [_imgPhoto loadWithURL:[NSURL URLWithString:zcUrlEncodedString(good[@"pictureUrl"])] placeholer:[ZCUITools zcuiGetBundleImage:@"zcicon_default_goods"] showActivityIndicatorView:YES];
                }
            }
            _imgPhoto.hidden = NO;
        }

        NSString *orderStatus = [ZCOrderGoodsModel getOrderStatusMsg:[zcLibConvertToString(dict[@"orderStatus"]) intValue]];
        NSString *orderCode = zcLibConvertToString(dict[@"orderCode"]);
        NSString *createTime = (zcLibConvertToString(dict[@"createTime"]).length > 0) ? zcLibLongdateTransformString(FormateTime, [zcLibConvertToString(dict[@"createTime"]) longLongValue]) : @"";
        //        NSString *orderUrl = zcLibConvertToString(dict[@"orderUrl"]);
        NSString *goodsCount = zcLibConvertToString(dict[@"goodsCount"]);
        NSString *moneySum = zcLibConvertToString(dict[@"totalFee"]);

        if (zcLibValidateNumber(moneySum)) {
            moneySum = [NSString stringWithFormat:@"%0.2f%@", [zcLibConvertToString(dict[@"totalFee"]) floatValue] / 100, ZCSTLocalString(@"元")];
        }

        if (goodsDesc.length > 0) {
            [_lblTextTitle setText:goodsDesc];
            _lblTextTitle.hidden = NO;
        } else {
            [_lblTextTitle setText:@""];
        }

        if (moneySum.length > 0 || goodsCount.length > 0) {
            NSString *unitStr = ZCSTLocalString(@"件");
            NSString *goodsStr = ZCSTLocalString(@"商品");
            NSString *totalStr = ZCSTLocalString(@"合计");

            if (moneySum.length > 0 && goodsCount.length > 0) {
                [_lblPrice setText:[NSString stringWithFormat:@"%@%@%@，%@ %@", goodsCount, unitStr, goodsStr, totalStr, moneySum]];
            } else if (moneySum.length > 0 && goodsCount.length == 0) {
                [_lblPrice setText:[NSString stringWithFormat:@"%@ %@", totalStr, moneySum]];
            } else if (moneySum.length == 0 && goodsCount.length > 0) {
                [_lblPrice setText:[NSString stringWithFormat:@"%@%@%@", goodsCount, unitStr, goodsStr]];
            }

            _lblPrice.hidden = NO;
        } else {
            [_lblPrice setText:@"    "];
        }

        _lblStatus.hidden = NO;

        NSString *orderStr = ZCSTLocalString(@"订单");
        NSString *statusStr = ZCSTLocalString(@"状态");

        NSString *numStr = ZCSTLocalString(@"编号");
        NSString *giveOrderStr = ZCSTLocalString(@"下单");
        NSString *timeStr = ZCSTLocalString(@"时间");
        UIColor *statusColor = UIColorFromRGB(0xD7A462);
        /*
        待付款: 1,
        待发货: 2,
        运输中: 3,
        派送中: 4,
        已完成: 5,
        待评价: 6,
        已取消: 7,
         已完成：#046626
         待付款：#C50000
         已取消：#999999
         待发货/售后/运输中、派送中、待评价：#D7A462
         */
        if ([zcLibConvertToString(dict[@"orderStatus"]) intValue] == 5) {
            statusColor = UIColorFromRGB(0x046626);
        }  else if ([zcLibConvertToString(dict[@"orderStatus"]) intValue] == 7) {
            statusColor = UIColorFromRGB(0x999999);
        } else if ([zcLibConvertToString(dict[@"orderStatus"]) intValue] == 1) {
            statusColor = UIColorFromRGB(0xC50000);
        }
        _lblStatus.attributedText = [self getOtherColorString:orderStatus Color:statusColor withString:[NSString stringWithFormat:@"%@%@：%@", orderStr, statusStr, orderStatus]];

        if (orderCode.length > 0) {
            _lblOrderNo.hidden = NO;
            [_lblOrderNo setText:[NSString stringWithFormat:@"%@%@：%@", orderStr, numStr, orderCode]];
        } else {
            [_lblOrderNo setText:@""];
        }

        if (createTime.length > 0) {
            _lblOrderTime.hidden = NO;
            [_lblOrderTime setText:[NSString stringWithFormat:@"%@%@：%@", giveOrderStr, timeStr, createTime]];
        } else {
            [_lblOrderTime setText:@""];
        }

//        CGSize titleSize =  CGSizeMake(self.maxWidth, 20);
//
//        if (!_imgPhoto.hidden) {
//            titleSize = CGSizeMake(self.maxWidth - 58, 20);
//        }

        CGSize size = CGSizeMake(self.maxWidth, 20);

        CGFloat msgX = 0;
        CGFloat msgY = height + bgTopSpace;
        // 0,自己，1机器人，2客服
        self.marginWidth = containerMarginWidth;
        self.paddingWidth = containerPaddingWidth;

        //自己
        if (self.isRight) {
            int rx = self.viewWidth - self.maxWidth - self.marginWidth;
            msgX = rx + self.paddingWidth;

            if (_imgPhoto.hidden && _lblTextTitle.hidden && _lblPrice.hidden) {
                msgY = [self reloadInfoUI:msgX msgY:msgY size:size];
                [self.ivBgView setFrame:CGRectMake(rx, height, self.maxWidth, msgY - height)];
            } else {
                [self reloadUI:msgX msgY:msgY size:size height:height ivBgViewX:rx];
            }
        } else {
            msgX = self.marginWidth + self.paddingWidth;

            if (_imgPhoto.hidden && _lblTextTitle.hidden && _lblPrice.hidden) {
                msgY = [self reloadInfoUI:msgX msgY:msgY size:size];
                [self.ivBgView setFrame:CGRectMake(self.marginWidth, height, self.maxWidth, msgY - height)];
                //                [_cellBgView setFrame:CGRectMake(self.marginWidth, height, self.maxWidth, msgY - height)];
            } else {
                [self reloadUI:msgX msgY:msgY size:size height:height ivBgViewX:self.marginWidth];
            }
        }

        height = msgY + containerBottomMarginWidth;
    }

    [self setSendStatus:self.ivBgView.frame];

    if ([ZCUITools getZCThemeStyle] == ZCThemeStyle_Dark) {
        self.ivBgView.backgroundColor = UIColorFromThemeColor(ZCBgSystemWhiteLightGrayColor);
    } else {
        UIImage *bgImage = [ZCUITools zcuiGetBundleImage:@"zcicon_pop_green_normal_line"];
        bgImage = [bgImage resizableImageWithCapInsets:UIEdgeInsetsMake(21, 21, 21, 21)];
        [self.ivLayerView setImage:bgImage];
        self.ivBgView.image = bgImage;
    }

    self.ivBgView.contentMode = UIViewContentModeScaleToFill;
    [self.ivLayerView setFrame:self.ivBgView.frame];
    CALayer *layer = self.ivLayerView.layer;
    layer.frame = (CGRect) { {
                                 0, 0
                             }, self.ivLayerView.layer.frame.size };
    self.ivBgView.layer.mask = layer;
    [self.ivBgView setNeedsDisplay];
    [self setFrame:CGRectMake(0, 0, self.viewWidth, height)];
    return height;
}

/// 刷新布局
/// - Parameters:
///   - msgX: 起始位置X
///   - msgY: 起始位置Y
///   - size: 卡片大小
///   - height: 高度
///   - ivBgViewX: 背景卡片位置X
- (void)reloadUI:(CGFloat)msgX msgY:(CGFloat)msgY size:(CGSize)size height:(CGFloat)height ivBgViewX:(CGFloat)ivBgViewX {
    //标题、价格x坐标
    CGFloat titleX = _imgPhoto.hidden ? msgX : msgX + ZCOrderGoodsCellImageSize.width + titleLeftSpace;
    //标题、价格宽度
    CGFloat titleW = size.width - (!_imgPhoto.hidden ? (ZCOrderGoodsCellImageSize.width + titleLeftSpace + self.paddingWidth * 2) : self.paddingWidth * 2);

    if (!_imgPhoto.hidden) {
        [_imgPhoto setFrame:CGRectMake(msgX, msgY, ZCOrderGoodsCellImageSize.width, ZCOrderGoodsCellImageSize.height)];
    }

    //标题
    [_lblTextTitle setFrame:CGRectMake(titleX, msgY, titleW, titleH)];
    msgY = msgY + titleH;

    //价格 4距离标题间距 22 距离底部线条间距
    if (!_lblPrice.hidden) {
        [_lblPrice setFrame:CGRectMake(titleX, msgY, titleW, priceH)];
        msgY = msgY + priceH + priceTopSpace + lineOfPriceTopSpace;
    }

    //线条 4距离订单状态间距
    if ((msgY - height - 10) > 22) {
        if (_lblPrice.hidden && !_imgPhoto.hidden) {
            msgY = msgY + _imgPhoto.frame.origin.y + ZCOrderGoodsCellImageSize.height + lineOfImageTopSpace;
        } else if (_lblPrice.hidden && _imgPhoto.hidden) {
            msgY = msgY + lineOfTitleTopSpace;
        }

        _lineView.hidden = NO;
        [_lineView setFrame:CGRectMake(msgX, msgY, size.width - self.paddingWidth * 2, 1)];
        msgY = msgY + lineViewH;
    }

    msgY = [self reloadInfoUI:msgX msgY:msgY size:size];
    //14 为底部间距
    msgY = msgY + bgBottomSpace;

    [self.ivBgView setFrame:CGRectMake(ivBgViewX, height, self.maxWidth, msgY - height)];
}

/// 刷新UI 订单状态 订单编号订单支付时间 门店
/// - Parameters:
///   - msgX: 起始位置X
///   - msgY: 起始位置Y
///   - size: 卡片大小
- (CGFloat)reloadInfoUI:(CGFloat)msgX msgY:(CGFloat)msgY size:(CGSize)size {
    BOOL isTop = YES;
    CGFloat topSpace = self.lineView.isHidden ? 0 : infoTopSpace;

    //订单状态 2 距离下一个间距
    if (!_lblStatus.hidden) {
        msgY = msgY + topSpace;
        isTop = NO;
        [_lblStatus setFrame:CGRectMake(msgX, msgY, size.width - self.paddingWidth * 2, orderInfoH)];
        msgY = msgY + orderInfoH;
    }

    if (!_lblShopName.hidden) {
        if (isTop) {
            msgY = msgY + topSpace;
        } else {
            msgY = msgY + infoSpace;
        }

        [_lblShopName setFrame:CGRectMake(msgX, msgY, size.width - self.paddingWidth * 2, orderInfoH)];
        msgY = msgY + orderInfoH;
    }

    if (!_lblOrderNo.hidden) {
        if (isTop) {
            msgY = msgY + topSpace;
        } else {
            msgY = msgY + infoSpace;
        }

        [_lblOrderNo setFrame:CGRectMake(msgX, msgY, size.width - self.paddingWidth * 2, orderInfoH)];
        msgY = msgY + orderInfoH;
    }

    if (!_lblOrderTime.hidden) {
        if (isTop) {
            msgY = msgY + topSpace;
        } else {
            msgY = msgY + infoSpace;
        }

        [_lblOrderTime setFrame:CGRectMake(msgX, msgY, size.width - self.paddingWidth * 2, orderInfoH)];
        msgY = msgY + orderInfoH;
    }

    return msgY;
}

// 点击查看大图
- (void)tap:(UITapGestureRecognizer *)recognizer {
    [self onCellClick];
}

- (void)onCellClick {
    if (self.delegate && [self.delegate respondsToSelector:@selector(cellItemLinkClick:type:obj:)]) {
        NSString *link = @"";
        NSDictionary *dict = self.tempModel.miniPageDic;

        if (dict == nil) {
            dict = [ZCOrderGoodsCell getZCproductInfo:self.tempModel];
        }

        if (dict) {
            link = zcLibConvertToString(dict[@"orderUrl"]);
        }

        [self.delegate cellItemLinkClick:@"" type:ZCChatCellClickTypeOpenURL obj:link];
    }
}

- (void)resetCellView {
    [super resetCellView];
    [self.lblNickName setText:@""];
}

+ (CGFloat)getCellHeight:(ZCLibMessage *)model time:(NSString *)showTime viewWith:(CGFloat)width {
    CGFloat cellheith = [super getCellHeight:model time:showTime viewWith:width];
    NSDictionary *dict = model.miniPageDic;

    if (dict == nil) {
        dict = [ZCOrderGoodsCell getZCproductInfo:model];
    }

    if (dict) {
        NSString *orderStatus = [ZCOrderGoodsModel getOrderStatusMsg:[zcLibConvertToString(dict[@"orderStatus"]) intValue]];
        NSString *orderCode = zcLibConvertToString(dict[@"orderCode"]);
        NSString *createTime = zcLibConvertToString(dict[@"createTime"]);
        NSArray *goods = dict[@"goods"];

        NSString *picStr = @"";

        if (goods && [goods isKindOfClass:[NSArray class]] && goods.count > 0) {
            NSDictionary *good = goods[0];
            picStr = good[@"pictureUrl"];
        }

        NSString *goodsCount = zcLibConvertToString(dict[@"goodsCount"]);
        NSString *moneySum = zcLibConvertToString(dict[@"totalFee"]);

        if (zcLibValidateNumber(moneySum)) {
            moneySum = [NSString stringWithFormat:@"%0.2f%@", [zcLibConvertToString(dict[@"totalFee"]) floatValue] / 100, ZCSTLocalString(@"元")];
        }

        CGFloat msgY = cellheith + bgTopSpace;

        BOOL hasImg = NO;
        BOOL hasTitle = NO;
        BOOL hasPrice = NO;

        if (moneySum.length > 0 || goodsCount.length > 0) {
            hasPrice = YES;
        }

        hasTitle = YES;
        //        if (goodsDesc.length> 0) {
        //            hasTitle = YES;
        //        }

        if (picStr.length > 0) {
            hasImg = YES;
        }

        if (!hasImg && !hasTitle && !hasPrice) {
            // 状态肯定有数据
            msgY = msgY + orderInfoH;

            if (orderCode.length > 0) {
                msgY = msgY + infoSpace + orderInfoH;
            }

            if (createTime.length > 0) {
                msgY = msgY + infoSpace + orderInfoH;
            }
        } else {
            msgY = msgY + titleH ;

            //价格
            if (hasPrice) {
                msgY = msgY + priceH + priceTopSpace + lineOfPriceTopSpace;
            }

            //线条 4距离订单状态间距
            if ((msgY - cellheith - 10) > 22) {
                if (!hasPrice && !hasImg) {
                    msgY = msgY + lineOfTitleTopSpace;
                }
                msgY = msgY + lineViewH;
            }

            BOOL isTop = YES;
            CGFloat topSpace = ((msgY - cellheith - 10) > 22) ? infoTopSpace : 0;

            //订单状态 2 距离下一个间距
            if (orderStatus.length > 0) {
                msgY = msgY + topSpace;
                isTop = NO;
                msgY = msgY + orderInfoH;
            }

            //            if (!_lblShopName.hidden) {
            //                if (isTop) {
            //                    msgY = msgY + topSpace;
            //                } else {
            //                    msgY = msgY + infoSpace;
            //                }
            //
            //                [_lblShopName setFrame:CGRectMake(msgX, msgY, size.width - self.paddingWidth * 2, orderInfoH)];
            //                msgY = msgY + orderInfoH;
            //            }

            if (orderCode.length > 0) {
                if (isTop) {
                    msgY = msgY + topSpace;
                } else {
                    msgY = msgY + infoSpace;
                }

                msgY = msgY + orderInfoH;
            }

            if (createTime.length > 0) {
                if (isTop) {
                    msgY = msgY + topSpace;
                } else {
                    msgY = msgY + infoSpace;
                }

                msgY = msgY + orderInfoH;
            }
        }

        cellheith = msgY;
    }

    cellheith = bgBottomSpace + containerBottomMarginWidth + cellheith;

    return cellheith;
}

- (CGSize)sizeThatFits:(CGSize)size {
    CGSize rSize = [super sizeThatFits:size];

    rSize.height += 1;
    return rSize;
}

@end
