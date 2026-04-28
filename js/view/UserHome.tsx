import React, { useEffect, useMemo, useRef, useState } from "react";
import {
  Image,
  ImageBackground,
  ScrollView,
  StatusBar,
  StyleSheet,
  Text,
  TouchableOpacity,
  View,
  NativeEventEmitter,
  NativeModules,
  RefreshControl,
  Platform,
} from "react-native";
import Router from "../components/Router";
import RouteInterface from "../../native_modules/RouteModule.ts";
import Http from "../network/http/Http.ts";
import Api from "../network/api/system/Api.ts";
import {
  MineStatisticsRespVO,
  UserRightsInfoResDTO,
} from "../network/response/UserHome.ts";
import Badge from "../components/Badge.tsx";
import FunctionModule from "../../native_modules/FunctionModule.ts";
import BasicResponse from "../network/response/BasicResponse.ts";
import PreviewOpenLine from "../assets/images/userHome/preview_open_line.svg";
import ChevronRightDefault from "../assets/images/userHome/chevron_right_default.svg";
import RemindLine from "../assets/images/userHome/remind_line.svg";
import SettingDefault from "../assets/images/userHome/setting_default.svg";
import PointsDefault from "../assets/images/userHome/points_default.svg";
import CouponDefault from "../assets/images/userHome/coupon_default.svg";
import CardDefault from "../assets/images/userHome/card_default.svg";
import WalletDefault from "../assets/images/userHome/wallet_default.svg";
import ShippingDefault from "../assets/images/userHome/Shipping_default.svg";
import Goodstrain_default from "../assets/images/userHome/goodstrain_default.svg";
import AfterSalesDefault from "../assets/images/userHome/After_sales_default.svg";
import OrderDefault from "../assets/images/userHome/order_default.svg";
import SaveLine from "../assets/images/userHome/save_line.svg";
import HistoryDefault from "../assets/images/userHome/history_default.svg";
import LocalCircularDefault from "../assets/images/userHome/local_circular_default.svg";
import CrowdDefault from "../assets/images/userHome/crowd_default.svg";
import ThumbsUpLine from "../assets/images/userHome/thumbs_up_line.svg";
import MedalDefault from "../assets/images/userHome/medal_default.svg";
import SearchForBooks from "../assets/images/userHome/Search_for_books.svg";
import CustomerDefault from "../assets/images/userHome/customer_default.svg";
import PreviewCloseOneLine from "../assets/images/userHome/preview_close_one_line.svg";
import LocalStore from "../assets/images/userHome/local_store.svg";
import Rectangle_177 from "../assets/images/userHome/Rectangle_177.svg";
import Member from "../assets/images/userHome/member.svg";
import LottieView from "lottie-react-native";
import sensors from "sensorsdata-analytics-react-native";

const { ReactNativeEventEmitter } = NativeModules;
const eventEmitter = new NativeEventEmitter(ReactNativeEventEmitter);

const MoreItem = (item: any) => {
  return (
    <TouchableOpacity
      activeOpacity={0.6}
      style={styles.moreItem}
      key={item.text}
      onPress={() => {
        if (item.route == Router.placeholder) {
          return;
        }
        let params = item.params;
        if (Platform.OS === "ios") {
          params = item.iosParams || {};
        }
        RouteInterface.navigate(item.route, params);
      }}
    >
      {item.icon}
      {item.route != Router.placeholder && (
        <Text style={[styles.text, { marginTop: 4 }]}>{item.text}</Text>
      )}
    </TouchableOpacity>
  );
};

const UserHome = () => {
  const [mineStatistics, setMineStatistics] =
    useState<Partial<MineStatisticsRespVO>>();
  const [refreshing, setRefreshing] = useState(false);
  const [eyeStatus, setEyeStatus] = useState(true);
  const [rightsPackagesName, setRightsPackagesName] = useState("");
  const [userInfo, setUserInfo] = useState<any>();
  const [storageObj, setStorageObj] = useState<{
    integral: string;
    coupon: string;
  }>({
    integral: "",
    coupon: "",
  });
  const animation = useRef<LottieView>(null);

  const balanceFontSize = useMemo(() => {
    let { balance = 0 } = mineStatistics || {};
    if (balance > 10000) {
      return 10;
    }
    if (balance > 1000) {
      return 11;
    }
    return 12;
  }, [mineStatistics]);

  const rights = useMemo(() => {
    return [
      {
        title: "积分",
        text:
          typeof mineStatistics?.integral === "number"
            ? mineStatistics?.integral
            : "--",
        icon: <PointsDefault />,
        route: Router.vipIntegral,
        showBadge:
          !!mineStatistics?.integral &&
          mineStatistics.integral > (Number(storageObj.integral) || 0),
        key: "integral",
        event: "MyPageOrderAreaRewardPointsButtonClick",
      },
      {
        title: "优惠券",
        text:
          typeof mineStatistics?.coupon === "number"
            ? mineStatistics?.coupon + "张"
            : "--",
        icon: <CouponDefault />,
        route: Router.couponList,
        showBadge:
          !!mineStatistics?.coupon &&
          mineStatistics.coupon > (Number(storageObj.coupon) || 0),
        key: "coupon",
        event: "MyPageOrderAreaCouponButtonClick",
      },
      {
        title: "卡包",
        text:
          typeof mineStatistics?.balance === "number"
            ? "￥" + mineStatistics?.balance
            : "--",
        icon: <CardDefault />,
        route: Router.cardpackages,
        params: {},
        showBadge: false,
        event: "MyPageOrderAreaPurseButtonClick",
      },
    ];
  }, [mineStatistics, storageObj]);

  const orderList = useMemo(
    () => [
      {
        icon: <WalletDefault />,
        text: "待付款",
        badge: mineStatistics?.orderWaitPay,
        position: 1,
        event: "MyPageOrderAreaToPayButtonClick",
      },
      {
        icon: <ShippingDefault />,
        text: "待发货",
        badge: mineStatistics?.orderWaitDeliver,
        position: 2,
        event: "MyPageOrderAreaToShipButtonClick",
      },
      {
        icon: <Goodstrain_default />,
        text: "待收货",
        badge: mineStatistics?.orderWaitReceiving,
        position: 3,
        event: "MyPageOrderAreaToReceiveButtonClick",
      },
      {
        icon: <AfterSalesDefault />,
        text: "售后",
        badge: mineStatistics?.afterSaleCount,
        event: "MyPageOrderAreaPostsaleButtonClick",
      },
      {
        icon: <OrderDefault />,
        text: "全部订单",
        position: 0,
        event: "MyPageOrderAreaAllButtonClick",
      },
    ],
    [mineStatistics]
  );

  const moreList1 = useMemo(
    () => [
      {
        icon: <SaveLine />,
        text: "我的收藏",
        route: Router.myFavoritesList,
        params: {
          personalHomepageUserCode: userInfo?.userCode || "",
          setCurrentItemIndex: 0,
        },
        iosParams: {
          userCode: "",
          index: 0,
        },
      },
      {
        icon: <HistoryDefault />,
        text: "浏览历史",
        route: Router.myFootprint,
        params: {},
      },
      {
        icon: <LocalCircularDefault />,
        text: "收货地址",
        route: Router.addressManager,
        params: {},
      },
      {
        icon: <CrowdDefault />,
        text: "文化活动",
        route: Router.myCultureList,
        params: {},
      },
    ],
    [userInfo]
  );
  const moreList2 = useMemo(
    () => [
      {
        icon: <ThumbsUpLine />,
        text: "点赞评论",
        route: Router.thumbUpComments,
        params: {
          personalHomepageUserCode: userInfo?.userCode || "",
          setCurrentItemIndex: 0,
        },
        iosParams: {
          setCurrentItemIndex: 0,
        },
      },
      {
        icon: <MedalDefault />,
        text: "我的勋章",
        route: Router.userMedal,
        params: {},
      },
      {
        icon: <SearchForBooks />,
        text: "门店找书",
        route: Router.findBook,
        iosParams: { type: 1 },
        params: {},
      },
      {
        icon: <CustomerDefault />,
        text: "客服",
        route: Router.customerService,
        params: {},
      },
    ],
    [userInfo]
  );

  const moreList3 = useMemo(
    () => [
      {
        icon: <LocalStore />,
        text: "附近门店",
        route: Router.localStores,
        params: {},
      },
      {
        icon: "",
        text: "p1",
        route: Router.placeholder,
        iosParams: { type: 1 },
        params: {},
      },
      {
        icon: "",
        text: "p2",
        route: Router.placeholder,
        iosParams: { type: 1 },
        params: {},
      },
      {
        icon: "",
        text: "p3",
        route: Router.placeholder,
        iosParams: { type: 1 },
        params: {},
      },
    ],
    []
  );

  const setStorage = async (
    key: string,
    data: { [key: string]: string }
  ): Promise<string> => {
    return new Promise(() => {
      FunctionModule.setStorage(key, String(data?.[key]) || "");
    });
  };

  const getStorage = async (key: string): Promise<string> => {
    return new Promise((resolve, _) => {
      FunctionModule.getStorage(key, (res) => {
        resolve(res);
      });
    });
  };

  const getMineStatistics = async () => {
    const apiHost = FunctionModule.getAPIHost();

    const res = await Http.get<BasicResponse<Partial<MineStatisticsRespVO>>>(
      apiHost + Api.mineStatistics,
      {}
    );

    if (res.code === "401" || res.code === "403") {
      FunctionModule.logout(() => {
        getUserInfo();
      });
    } else {
      setMineStatistics(res.data);
    }
  };

  const getUserRightsInfo = async () => {
    const apiHost = FunctionModule.getAPIHost();

    const res = await Http.get<BasicResponse<UserRightsInfoResDTO>>(
      apiHost + Api.getRightsInfo,
      {}
    );
    if (res.code === "401" || res.code === "403") {
      FunctionModule.logout(() => {
        getUserInfo();
      });
    } else {
      setRightsPackagesName(res?.data?.rightsPackagesName);
    }
  };

  const getUserInfo = async () => {
    const info: any = await new Promise((resolve, _) => {
      FunctionModule.getUserInfo((_info: any) => {
        resolve(_info);
      });
    });

    const nextInfo = JSON.parse(info || "{}");
    setUserInfo(nextInfo);
    getStorageObj();

    if (nextInfo.id) {
      await getMineStatistics();
      getUserRightsInfo();
    } else {
      await setMineStatistics({});
    }
  };

  const onRefresh = async () => {
    if (userInfo) {
      await getUserInfo();
    }
  };

  const getStorageObj = async () => {
    const integral = await getStorage("integral");
    const coupon = await getStorage("coupon");

    setStorageObj({
      integral,
      coupon,
    });
  };

  const getEyeStatus = async () => {
    const eye = await getStorage("eyeStatus");
    setEyeStatus(eye !== "close");
  };

  const [showLottie, setShowLottie] = useState(false);
  useEffect(() => {
    const UserStateChanged = eventEmitter.addListener(
      "UserStateChanged",
      async () => {
        getUserInfo();
      }
    );
    const onResume = eventEmitter.addListener("onResume", async () => {
      sensors.track("MyPageView");
      getUserInfo();
    });
    getUserInfo();
    getEyeStatus();

    const systemVersion = Platform.Version?.toString();
    if (systemVersion && Number(systemVersion.split(".")[0]) >= 15) {
      setShowLottie(true);
    }
    

    return () => {
      UserStateChanged.remove();
      onResume.remove();
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  return (
    <ScrollView
      style={styles.container}
      // bounces={false}
      onScrollEndDrag={(e) => {
        if (e.nativeEvent.contentOffset.y < -80) {
          setRefreshing(true);
          animation.current?.play();
          setTimeout(() => {
            setRefreshing(false);
          }, 1500);
          setTimeout(() => {
            animation.current?.reset();
          }, 1700);
        }
      }}
      refreshControl={
        <RefreshControl
          refreshing={refreshing}
          onRefresh={onRefresh}
          tintColor={showLottie ? "transparent" : ""}
          style={showLottie ? { height: refreshing ? 80 : 0 } : {}}
        >
          {showLottie ? (
            <LottieView
              ref={animation}
              style={{
                width: 48,
                height: 48,
                position: "absolute",
                top: 80,
                left: "50%",
                transform: [
                  {
                    translateX: -24,
                  },
                ],
              }}
              source={require("../assets/lottie/book_loading_green.json")}
            />
          ) : undefined}
        </RefreshControl>
      }
    >
      <StatusBar backgroundColor="transparent" />
      <ImageBackground
        style={[styles.topBanner]}
        source={require("../assets/images/userHome/bg.png")}
      >
        <View
          style={[
            styles.rightTopContainer,
            Platform.OS === "ios"
              ? { marginTop: 44 }
              : {
                  marginTop: StatusBar.currentHeight,
                },
          ]}
        >
          <TouchableOpacity
            activeOpacity={0.6}
            onPress={() => {
              RouteInterface.navigate(Router.messageNotify, {});
            }}
          >
            <Badge badgeNumber={mineStatistics?.msgCount}>
              <RemindLine style={styles.rightTopIcon} />
            </Badge>
          </TouchableOpacity>
          <TouchableOpacity
            activeOpacity={0.6}
            onPress={() => {
              RouteInterface.navigate(Router.settings, {
                moduleName: "Settings",
                initialProperties: {
                  id: userInfo?.id,
                },
              });
            }}
          >
            <SettingDefault style={styles.rightTopIcon} />
          </TouchableOpacity>
        </View>
        <TouchableOpacity
          activeOpacity={0.6}
          onPress={() => {
            if (!userInfo?.userCode) {
              RouteInterface.navigate(Router.login, {});
            } else {
              RouteInterface.navigate(Router.userInfo, {});
            }
          }}
        >
          <View
            style={styles.login}
          >
            <ImageBackground
              style={styles.userHead}
              source={
                userInfo?.avatarUrl
                  ? { uri: userInfo?.avatarUrl }
                  : require("../assets/images/userHome/avatar.png")
              }
            />
            <View style={styles.userInfo}>
              <View style={styles.nameBox}>
                <Text
                  style={styles.userName}
                  numberOfLines={1}
                  ellipsizeMode="tail"
                >
                  {userInfo?.nickName || "点击登录/注册"}
                </Text>
                {!!rightsPackagesName && userInfo?.userCode && (
                  <View style={styles.memberTag}>
                    <Rectangle_177 style={styles.memberIconBg} />
                    <Member style={styles.memberIcon} />
                    <Text style={styles.memberText}>{rightsPackagesName}</Text>
                  </View>
                )}
              </View>
              <Text style={styles.userDesc}>
                {userInfo?.userCode
                  ? "Hi，欢迎来到西西弗"
                  : "登录后获取更多精彩内容"}
              </Text>
            </View>
            <ChevronRightDefault style={styles.userMore} />
          </View>
        </TouchableOpacity>
        <TouchableOpacity
          activeOpacity={0.6}
          onPress={() => {
            sensors.track("MyPageOrderAreaQRButtonClick");
            RouteInterface.navigate(Router.userCode, {});
          }}
          style={{
            flex: 1,
            width: "auto",
          }}
        >
          <Image
            style={{
              flex: 1,
              width: "auto",
              resizeMode: "contain",
            }}
            source={require("../assets/images/userHome/vip_card.png")}
          />
        </TouchableOpacity>
      </ImageBackground>
      <Image
        style={styles.rectangle}
        source={require("../assets/images/userHome/Rectangle_175.png")}
      />
      <View style={styles.content}>
        <View style={styles.rights}>
          {rights.map((item, index) => {
            return (
              <TouchableOpacity
                activeOpacity={0.6}
                style={[
                  styles.smallCard,
                  index === rights.length - 1 && { marginRight: 0 },
                ]}
                key={item.title}
                onPress={() => {
                  sensors.track(item.event);
                  if (mineStatistics && typeof mineStatistics === "object") {
                    if (item.key) {
                      setStorage(
                        item.key,
                        mineStatistics as { [key: string]: string }
                      );
                      setStorageObj({
                        ...storageObj,
                        // @ts-ignore
                        [item.key]: mineStatistics[item.key],
                      });
                    }
                  }
                  RouteInterface.navigate(item.route, item.params || {});
                }}
              >
                <View
                  style={{
                    flexDirection: "column",
                    alignItems: "flex-start",
                  }}
                >
                  <Badge point={item.showBadge}>
                    <View
                      style={{ flexDirection: "row", alignItems: "center" }}
                    >
                      <Text style={styles.title}>{item.title}</Text>
                      {item.title === "卡包" && !!userInfo?.id && (
                        <TouchableOpacity
                          activeOpacity={0.6}
                          onPress={(e) => {
                            e.stopPropagation();
                            setStorage("eyeStatus", {
                              eyeStatus: !eyeStatus ? "open" : "close",
                            });
                            setEyeStatus(!eyeStatus);
                          }}
                          style={{ padding: 4, paddingRight: 8 }}
                        >
                          {eyeStatus && <PreviewOpenLine />}
                          {!eyeStatus && <PreviewCloseOneLine />}
                        </TouchableOpacity>
                      )}
                    </View>
                  </Badge>
                  {item.title === "卡包" && (
                    <Text
                      style={[
                        styles.text,
                        {
                          fontSize: balanceFontSize,
                        },
                      ]}
                    >
                      {eyeStatus ? item.text : "******"}
                    </Text>
                  )}
                  {item.title !== "卡包" && (
                    <Text style={[styles.text]}>{item.text}</Text>
                  )}
                </View>
                {item.icon}
              </TouchableOpacity>
            );
          })}
        </View>
        <View style={styles.order}>
          <View>
            <Text style={styles.title}>订单</Text>
          </View>
          <View style={styles.orderGroup}>
            {orderList.map((item) => {
              return (
                <TouchableOpacity
                  activeOpacity={0.6}
                  key={item.text}
                  style={styles.orderItem}
                  onPress={() => {
                    sensors.track(item.event);
                    if (item.text === "售后") {
                      RouteInterface.navigate(Router.afterSaleOrderList, {});
                    } else {
                      RouteInterface.navigate(Router.orderList, {
                        position: item.position,
                      });
                    }
                  }}
                >
                  <View style={styles.orderBtn}>
                    <Badge badgeNumber={item.badge}>{item.icon}</Badge>
                    <Text style={[styles.text, { marginTop: 4 }]}>
                      {item.text}
                    </Text>
                  </View>
                </TouchableOpacity>
              );
            })}
          </View>
        </View>
        <View style={styles.more}>
          <View>
            <Text style={[styles.title, { paddingLeft: 12, paddingTop: 12 }]}>
              更多
            </Text>
          </View>
          <View style={[styles.moreGroup, { marginBottom: 24 }]}>
            {moreList1.map((item) => {
              return MoreItem(item);
            })}
          </View>
          <View style={[styles.moreGroup, { marginTop: 0, marginBottom: 24 }]}>
            {moreList2.map((item) => {
              return MoreItem(item);
            })}
          </View>
          <View style={[styles.moreGroup, { marginTop: 0, marginBottom: 12 }]}>
            {moreList3.map((item) => {
              return MoreItem(item);
            })}
          </View>
        </View>
      </View>
    </ScrollView>
  );
};

const styles = StyleSheet.create({
  container: {
    backgroundColor: "#F7F7F7",
  },
  rightTopContainer: {
    flexDirection: "row-reverse",
    paddingTop: 10,
    marginBottom: 16,
    height: 44,
  },
  rightTopIcon: {
    width: 24,
    height: 24,
    marginLeft: 16,
  },
  topBanner: {
    height: 300,
    paddingLeft: 16,
    paddingRight: 16,
  },
  login: {
    display: "flex",
    flexDirection: "row",
    alignItems: "center",
    overflow: "hidden",
  },
  userInfo: {
    flex: 1,
    overflow: "hidden",
  },
  userHead: {
    width: 48,
    height: 48,
    marginRight: 12,
    borderRadius: 24,
    overflow: "hidden",
  },
  nameBox: {
    flexDirection: "row",
    alignItems: "center",
    paddingRight: 24,
    overflow: "hidden",
  },
  userName: {
    fontSize: 18,
    fontWeight: "500",
    lineHeight: 26,
    color: "#fff",
    marginRight: 4,
    marginBottom: 2,
    flexShrink: 1,
    overflow: "hidden",
    // maxWidth: 150,
  },
  memberTag: {
    backgroundColor: "#D7A462",
    borderRadius: 2,
    flexDirection: "row",
    alignItems: "center",
    position: "relative",
    paddingLeft: 20,
    paddingVertical: 2,
    paddingRight: 4,
  },
  memberIconBg: {
    position: "absolute",
    left: 0,
    top: 0,
  },
  memberIcon: {
    width: 12,
    height: 12,
    position: "absolute",
    left: 4,
    top: 3,
  },

  memberText: {
    color: "#fff",
    fontSize: 10,
  },
  userDesc: {
    fontSize: 12,
    lineHeight: 18,
    color: "rgba(255,255,255,0.6)",
    fontWeight: "400",
  },
  userMore: {
    width: 16,
    height: 16,
    minWidth: 16,
  },
  rectangle: {
    width: "auto",
    height: 24,
    marginTop: -50,
    transform: [
      {
        scaleX: 1.1,
      },
    ],
  },
  content: {
    backgroundColor: "#F7F7F7",
    flex: 1,
    marginTop: -1,
    paddingLeft: 12,
    paddingRight: 12,
  },
  rights: {
    flexDirection: "row",
    justifyContent: "space-between",
    height: 54,
  },
  smallCard: {
    flex: 1,
    height: 54,
    borderRadius: 4,
    backgroundColor: "#FFFFFF",
    marginRight: 12,
    paddingVertical: 8,
    paddingHorizontal: 12,
    flexDirection: "row",
    justifyContent: "space-between",
    alignItems: "center",
  },
  title: {
    fontSize: 14,
    fontWeight: "500",
    lineHeight: 20,
    color: "rgba(0,0,0,0.9)",
  },
  text: {
    fontSize: 12,
    fontWeight: "400",
    color: "rgba(0,0,0,0.6)",
    lineHeight: 18,
  },

  order: {
    backgroundColor: "#FFFFFF",
    borderRadius: 4,
    height: 102,
    padding: 12,
    marginTop: 12,
  },
  orderGroup: {
    flexDirection: "row",
    marginTop: 12,
    justifyContent: "space-between",
  },
  orderItem: {
    position: "relative",
    flex: 1,
  },
  orderBtn: {
    flexDirection: "column",
    justifyContent: "center",
    alignItems: "center",
  },

  more: {
    backgroundColor: "#FFFFFF",
    borderRadius: 4,
    marginTop: 12,
  },
  moreGroup: {
    flexDirection: "row",
    marginTop: 12,
    justifyContent: "space-between",
    flexWrap: "wrap",
  },
  moreItem: {
    flexDirection: "column",
    justifyContent: "center",
    alignItems: "center",
    flex: 1,
  },
});

export default UserHome;
