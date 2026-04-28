import React from 'react';
import { View, Text, StyleSheet, Image } from 'react-native';

type StoreInfoModel = {
    showName: string;
    addressDetail: string;
    stationType: string;
    stationTypeText: string;
    stationLvText: string;
    nearest: boolean;
    distance: number;
}

function displayDistance(distance: number): string {
    if (distance < 0) {
        return '  ';
    } else if (distance < 1) {
        return Math.round(distance * 1000 * 10) / 10 + 'm';
    } else {
        return Math.round(distance * 10) / 10 + 'km';
    }
}

type StationType = 'custom' | 'red' | 'green' | 'black' | 'topic' | 'fast';

function stationTypeColor(stationType: StationType): string {
    if (!stationType) {
        return '#000000';
    }
    const type = stationType.toLowerCase();
    switch (type) {
        case 'custom':
            return '#EA6900';
        case 'red':
            return '#C50000';
        case 'green':
            return '#046626';
        case 'black':
            return '#000000';
        case 'topic':
            return '#0C83D5';
        case 'fast':
            return '#046626';
        default:
            return '#000000'; // default color in case none of the cases match
    }
}


const StoreLocationView: React.FC<StoreInfoModel> = (model: StoreInfoModel) => {
    const labelColor = stationTypeColor(model.stationType as StationType);

    return (
        <View style={styles.container}>
            <View style={styles.leftContainer}>
                <View style={styles.titleContainer}>
                    <Text style={styles.title}>{model.showName}</Text>
                </View>
                <View style={styles.subtitleContainer}>
                    <Image source={{ uri: 'fb_location_mark' }} style={styles.locationIcon} />
                    <Text style={styles.subtitle} numberOfLines={1} ellipsizeMode="tail">{model.addressDetail}</Text>
                </View>
                <View style={styles.labelContainer}>
                    <Text style={[styles.labelText, {
                        borderColor: labelColor,
                        color: labelColor,
                    }]}>{model.stationTypeText}</Text>
                    <View style={{ width: 5 }} />
                    <Text style={[styles.labelText, {
                        color: '#D7A462',
                        borderColor: '#D7A462',

                    }]}>{model.stationLvText}</Text>
                </View>
            </View>
            <View style={styles.seperatorLine} />
            <View style={styles.rightContainer}>
                <Text style={styles.enterText} numberOfLines={1} ellipsizeMode="tail">进店看看</Text>
                <Text style={styles.distanceText} numberOfLines={1}>{displayDistance(model.distance)}</Text>
                {model.nearest && <Text style={styles.neaestText} numberOfLines={1}>距离最近</Text>}
            </View>
        </View>
    );
};

export default StoreLocationView;

const styles = StyleSheet.create({
    container: {
        flexDirection: 'row',
        flex: 1,
        marginHorizontal: 15,
        marginVertical: 12,
        backgroundColor: '#fff',
        shadowColor: '#000',
        shadowOffset: { width: 0, height: 0.8 },
        shadowOpacity: 0.15, // Add this line
        shadowRadius: 2, // Add this line
        elevation: 5, // Add this line (for Android)
        borderRadius: 4,
    },
    leftContainer: {
        flexDirection: 'column',
        flex: 3,
    },
    locationIcon: {
        width: 14,
        height: 14,
    },
    seperatorLine: {
        width: 0.5,
        flexDirection: 'column',
        backgroundColor: '#ECECEC',
        marginVertical: 11,
    },
    rightContainer: {
        flexDirection: 'column',
        justifyContent: 'center',
        alignItems: 'center',
        width: 80,
    },
    titleContainer: {
        flex: 1,
        marginHorizontal: 12,
        marginTop: 12,
        justifyContent: 'center',
    },
    title: {
        fontSize: 14,
        fontWeight: 'bold',
    },
    subtitleContainer: {
        flex: 1,
        flexDirection: 'row',
        marginHorizontal: 12,
    },
    subtitle: {
        fontSize: 12,
        color: '#888',
        marginRight: 10,
    },
    labelContainer: {
        flexDirection: 'row',
        marginHorizontal: 12,
        justifyContent: 'flex-start',
    },
    labelText: {
        fontSize: 10,
        marginBottom: 12,
        paddingHorizontal: 5,
        borderWidth: 0.5,
        borderRadius: 7,
    },
    enterText: {
        fontSize: 12,
        color: '#046626',
    },
    distanceText: {
        marginTop: 2,
        fontSize: 12,
        color: '#999999',
    },
    neaestText: {
        marginTop: 2,
        fontSize: 10,
        color: '#999999',
    },
});
