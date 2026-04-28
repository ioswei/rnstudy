import { ReactNode, useMemo } from "react";
import { StyleSheet, Text, View } from "react-native";

interface BadgeProps {
  children: ReactNode;
  badgeNumber?: number;
  point?: boolean;
}

const Badge = ({ children, badgeNumber, point }: BadgeProps) => {
  const positionRight = useMemo(()=> {
    if(badgeNumber ) {

      if(badgeNumber < 10) {
        return  -8
      }
      if(badgeNumber > 99) {
        return  -15
      }
      return -11
    }
    return -8
  }, [badgeNumber])
  return (
    <View>
      {children}
      {!!badgeNumber && !point && (
        <View style={[styles.badge, {
          right:  positionRight
        }]}>
          <Text style={styles.badgeNumber}>
            {badgeNumber > 99 ? "99+" : badgeNumber}
          </Text>
        </View>
      )}
      {point && <View style={styles.point}></View>}
    </View>
  );
};

const styles = StyleSheet.create({
  badge: {
    minWidth: 16,
    minHeight: 16,
    backgroundColor: "#C50000",
    borderRadius: 8,
    position: "absolute",
    top: -8,
    right: -8,
    paddingHorizontal:  5,
  },
  badgeNumber: {
    fontSize: 11,
    lineHeight: 16,
    color: "#FFFFFF",
    textAlign: "center",
  },
  point: {
    width: 8,
    height: 8,
    borderRadius: 4,
    position: "absolute",
    top: -4,
    right: -8,
    backgroundColor: "#C50000",
  },
});

export default Badge;
