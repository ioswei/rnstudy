import React from "react";
import {
  FlatList,
  SafeAreaView,
  StyleSheet,
  Image,
  TouchableOpacity,
  View,
  Text,
  Dimensions,
} from "react-native";

import Router from "../components/Router.ts";
import BaseModule from "../../native_modules/BaseModule.ts";
import Route from "../../native_modules/RouteModule.ts";
import ActionBarView from "../components/ActionBarView.tsx";

const DATA = [
  {
    title: "个人资料",
    route: Router.personalMaterial,
  },
  {
    title: "当前设备信息",
    route: Router.deviceInfo,
  },
  {
    title: "个人信息下载",
    route: Router.personalDownload,
  },
];

type sectionModel = {
  title: string;
  showSeparator?: boolean; // 新增可选属性
  separatorHeight?: number;
  separatorMarginHorizontal?: number;
};

const AddressSection: React.FC<sectionModel> = ({
  title,
  showSeparator,
  separatorHeight,
  separatorMarginHorizontal,
}) => {
  return (
    <View style={styles.sectionContainer}>
      {title === "个人资料" && <View style={styles.topSeparator} />}
      <View style={styles.section}>
        <Text>{title}</Text>
        <Image source={{ uri: "ic_more_gray" }} style={styles.sectionArrow} />
      </View>
      {showSeparator && (
        <View
          style={[
            styles.separator,
            {
              height: separatorHeight,
              marginHorizontal: separatorMarginHorizontal,
            },
          ]}
        />
      )}
    </View>
  );
};

const PersonalInfoList: React.FC = () => {
  const { width } = Dimensions.get("window");

  return (
    <SafeAreaView style={styles.container}>
      <ActionBarView
        title={"个人信息查询"}
        color={"#000"}
        backgroundColor={"#fff"}
      />
      <FlatList
        data={DATA}
        keyExtractor={(item) => item.title}
        renderItem={({ item, index }) => (
          <TouchableOpacity
            onPress={() => {
              console.log(item.route);
              Route.navigate(item.route, {});
            }}
          >
            <AddressSection
              {...item}
              showSeparator={index === 0 || index === 1}
              separatorHeight={index === 1 ? 8 : 1}
              separatorMarginHorizontal={index === 1 ? 0 : 16}
            ></AddressSection>
          </TouchableOpacity>
        )}
        style={{ width: width }}
      />
    </SafeAreaView>
  );
};

const styles = StyleSheet.create({
  container: {
    // 页面
    flex: 1,
    justifyContent: "flex-start",
    alignItems: "center",
    backgroundColor: "#fafafa",
  },
  topSeparator: {
    height: 8,
    backgroundColor: "#fafafa",
  },
  sectionContainer: {
    backgroundColor: "#ffffff",
  },
  section: {
    backgroundColor: "#ffffff",
    justifyContent: "space-between",
    flexDirection: "row",
    padding: 16,
    alignItems: "center",
    height: 50,
  },
  separator: {
    backgroundColor: "#fafafa",
  },
  sectionArrow: {
    width: 14,
    height: 14,
  },
  sectionTitles: {
    justifyContent: "space-between",
    alignItems: "center",
    flexDirection: "row",
    marginBottom: 16,
  },
  sectionTitleStyle: {
    fontWeight: 500,
    fontSize: 15,
  },
  sectionDesc: {
    fontSize: 13,
    color: "#999999",
    lineHeight: 20,
  },
});

export default PersonalInfoList;
