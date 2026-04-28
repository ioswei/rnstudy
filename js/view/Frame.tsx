import * as React from "react";
import {
  Image,
  SafeAreaView,
  ScrollView,
  StatusBar,
  StyleSheet,
  View,
} from "react-native";

const Frame = () => {
  return (
    <ScrollView style={{ flex: 1, backgroundColor: "#f7f7f7" }}>
      <StatusBar backgroundColor="transparent" barStyle="dark-content" />
      <View style={[styles.container]}>
        <View style={[styles.rightTopContainer]}>
          <View
            style={[
              styles.frameItem1,
              styles.frameChildBg1,
              { marginLeft: 16, backgroundColor: "#FFF" },
            ]}
          />
          <View
            style={[
              styles.frameItem1,
              styles.frameChildBg1,
              { marginLeft: 16, backgroundColor: "#FFF" },
            ]}
          />
        </View>
        <View style={styles.info}>
          <View style={styles.infoChild} />
          <View style={styles.frameParent1}>
            <View style={[styles.frameChild1, styles.frameLayout]} />
            <View style={[styles.frameItem2, styles.frameLayout]} />
          </View>
        </View>
        <View style={{ flex: 1, paddingHorizontal: 16 }}>
          <Image
            style={{
              flex: 1,
              width: "auto",
              resizeMode: "contain",
            }}
            source={require("../assets/images/userHome/vip_card_frame.png")}
          ></Image>
        </View>
      </View>
      <Image
        style={styles.rectangle}
        source={require("../assets/images/userHome/Rectangle_frame.png")}
      ></Image>
      <View style={[styles.frameParent, styles.parentFlexBox]}>
        <View style={[styles.sButtonParent, styles.innerFlexBox]}>
          <View style={[styles.sButton, styles.sButtonFlexBox]}>
            <View style={[styles.sButtonChild, styles.frameChildBg]} />
            <View style={[styles.sButtonItem, styles.frameInnerLayout]} />
            <View style={styles.badge} />
          </View>
          <View style={[styles.sButton, styles.sButtonFlexBox]}>
            <View style={[styles.sButtonChild, styles.frameChildBg]} />
            <View style={[styles.sButtonItem, styles.frameInnerLayout]} />
            <View style={styles.badge} />
          </View>
          <View style={[styles.sButton, styles.sButtonFlexBox]}>
            <View style={[styles.sButtonChild, styles.frameChildBg]} />
            <View style={[styles.sButtonItem, styles.frameInnerLayout]} />
            <View style={styles.badge} />
          </View>
        </View>
        <View style={[styles.view, styles.viewSpaceBlock]}>
          <View style={[styles.inner, styles.innerFlexBox]}>
            <View style={[styles.frameChild, styles.frameChildBg]} />
          </View>
          <View style={[styles.frameGroup, styles.innerFlexBox]}>
            <View style={[styles.frameContainer, styles.sButtonFlexBox]}>
              <View style={styles.frameWrapper}>
                <View style={[styles.frameItem, styles.frameChildBg]} />
              </View>
              <View style={styles.frameInnerLayout} />
            </View>
            <View style={[styles.frameContainer, styles.sButtonFlexBox]}>
              <View style={styles.frameWrapper}>
                <View style={[styles.frameItem, styles.frameChildBg]} />
              </View>
              <View style={styles.frameInnerLayout} />
            </View>
            <View style={[styles.frameContainer, styles.sButtonFlexBox]}>
              <View style={styles.frameWrapper}>
                <View style={[styles.frameItem, styles.frameChildBg]} />
              </View>
              <View style={styles.frameInnerLayout} />
            </View>
            <View style={[styles.frameContainer, styles.sButtonFlexBox]}>
              <View style={styles.frameWrapper}>
                <View style={[styles.frameItem, styles.frameChildBg]} />
              </View>
              <View style={styles.frameInnerLayout} />
            </View>
          </View>
        </View>
        <View style={styles.viewSpaceBlock}>
          <View style={[styles.inner, styles.innerFlexBox]}>
            <View style={[styles.frameChild, styles.frameChildBg]} />
          </View>
          <View style={[styles.frameGroup, styles.innerFlexBox]}>
            <View style={[styles.frameContainer, styles.sButtonFlexBox]}>
              <View style={styles.frameWrapper}>
                <View style={[styles.frameItem, styles.frameChildBg]} />
              </View>
              <View style={styles.frameInnerLayout} />
            </View>
            <View style={[styles.frameContainer, styles.sButtonFlexBox]}>
              <View style={styles.frameWrapper}>
                <View style={[styles.frameItem, styles.frameChildBg]} />
              </View>
              <View style={styles.frameInnerLayout} />
            </View>
            <View style={[styles.frameContainer, styles.sButtonFlexBox]}>
              <View style={styles.frameWrapper}>
                <View style={[styles.frameItem, styles.frameChildBg]} />
              </View>
              <View style={styles.frameInnerLayout} />
            </View>
            <View style={[styles.frameContainer, styles.sButtonFlexBox]}>
              <View style={styles.frameWrapper}>
                <View style={[styles.frameItem, styles.frameChildBg]} />
              </View>
              <View style={styles.frameInnerLayout} />
            </View>
          </View>
          <View style={[styles.frameGroup, styles.innerFlexBox]}>
            <View style={[styles.frameContainer, styles.sButtonFlexBox]}>
              <View style={styles.frameWrapper}>
                <View style={[styles.frameItem, styles.frameChildBg]} />
              </View>
              <View style={styles.frameInnerLayout} />
            </View>
            <View style={[styles.frameContainer, styles.sButtonFlexBox]}>
              <View style={styles.frameWrapper}>
                <View style={[styles.frameItem, styles.frameChildBg]} />
              </View>
              <View style={styles.frameInnerLayout} />
            </View>
            <View style={[styles.frameContainer, styles.sButtonFlexBox]}>
              <View style={styles.frameWrapper}>
                <View style={[styles.frameItem, styles.frameChildBg]} />
              </View>
              <View style={styles.frameInnerLayout} />
            </View>
            <View style={[styles.frameContainer, styles.sButtonFlexBox]}>
              <View style={styles.frameWrapper}>
                <View style={[styles.frameItem, styles.frameChildBg]} />
              </View>
              <View style={styles.frameInnerLayout} />
            </View>
          </View>
        </View>
      </View>
    </ScrollView>
  );
};
const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: "#f0f0f0",
    height: 300,
  },
  rightTopContainer: {
    flexDirection: "row-reverse",
    paddingTop: 10,
    height: 44,
    marginTop: StatusBar.currentHeight!,
    paddingHorizontal: 16,
  },
  frameLayout: {
    borderRadius: 4,
    overflow: "hidden",
    backgroundColor: "#fff",
  },
  infoChild: {
    borderRadius: 999,
    width: 48,
    height: 48,
    overflow: "hidden",
    backgroundColor: "#fff",
  },
  frameChild1: {
    width: 160,
    height: 16,
  },
  frameItem1: {
    width: 24,
    height: 24,
  },
  frameItem2: {
    width: 78,
    height: 12,
  },
  frameParent1: {
    width: 270,
    justifyContent: "center",
    gap: 4,
  },
  info: {
    flex: 1,
    width: "100%",
    flexDirection: "row",
    alignItems: "center",
    gap: 12,
    marginLeft: 16,
  },
  parentFlexBox: {
    gap: 12,
    alignSelf: "stretch",
  },
  innerFlexBox: {
    flexDirection: "row",
    alignItems: "center",
  },
  sButtonFlexBox: {
    gap: 8,
    flex: 1,
  },
  frameChildBg1: {
    overflow: "hidden",
    backgroundColor: "#e6e6e6",
    borderRadius: 4,
  },
  frameInnerLayout: {
    height: 8,
    width: 28,
    backgroundColor: "#f0f0f0",
    borderRadius: 2,
    overflow: "hidden",
  },
  viewSpaceBlock: {
    paddingVertical: 12,
    paddingHorizontal: 0,
    overflow: "hidden",
    backgroundColor: "#fff",
    borderRadius: 4,
    gap: 12,
    alignSelf: "stretch",
  },
  sButtonChild: {
    width: 48,
    zIndex: 0,
    height: 12,
    overflow: "hidden",
    backgroundColor: "#e6e6e6",
  },
  sButtonItem: {
    zIndex: 1,
  },
  badge: {
    position: "absolute",
    top: 5,
    right: 4,
    borderRadius: 999,
    backgroundColor: "#c50000",
    borderStyle: "solid",
    borderColor: "#fff",
    borderWidth: 1,
    width: 58,
    height: 18,
    display: "none",
    zIndex: 2,
    justifyContent: "center",
    alignItems: "center",
  },
  sButton: {
    height: 54,
    paddingVertical: 8,
    backgroundColor: "#fff",
    gap: 8,
    borderRadius: 4,
    paddingHorizontal: 12,
  },
  sButtonParent: {
    alignItems: "center",
    gap: 12,
    alignSelf: "stretch",
  },

  inner: {
    paddingLeft: 12,
    justifyContent: "center",
    alignItems: "center",
  },

  frameWrapper: {
    borderRadius: 4,
    alignItems: "center",
    flexDirection: "row",
  },
  frameContainer: {
    height: 46,
    justifyContent: "center",
    alignItems: "center",
  },
  frameGroup: {
    alignItems: "center",
    alignSelf: "stretch",
    flexDirection: "row",
  },
  view: {
    height: 102,
    justifyContent: "center",
  },
  frameChild: {
    width: 32,
    height: 12,
    overflow: "hidden",
    backgroundColor: "#e6e6e6",
  },
  frameParent: {
    backgroundColor: "#f7f7f7",
    width: "100%",
    paddingTop: 4,
    paddingBottom: 12,
    paddingHorizontal: 12,
    flex: 1,
    gap: 12,
  },
  frameItem: {
    width: 24,
    height: 24,
    overflow: "hidden",
    backgroundColor: "#e6e6e6",
  },
  frameChildBg: {
    overflow: "hidden",
    backgroundColor: "#e6e6e6",
    borderRadius: 4,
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
});
export default Frame;
