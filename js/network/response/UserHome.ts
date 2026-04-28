export interface MineStatisticsRespVO {
  /** 退款/售后 */
  afterSaleCount: number;
  /** 余额 */
  balance: number;
  /** 优惠券数量 */
  coupon: number;
  /** 积分 */
  integral: number;
  /** 	待发货 */
  orderWaitDeliver: number;
  /** 待付款 */
  orderWaitPay: number;
  /** 待收货 */
  orderWaitReceiving: number;
  /** 消息 */
  msgCount: number;
}
export interface UserRightsInfoResDTO {
  // 权益包名称. 有就展示
  rightsPackagesName: string;
}
