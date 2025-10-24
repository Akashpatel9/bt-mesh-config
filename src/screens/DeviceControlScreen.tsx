import React, { useState, useEffect } from 'react';
import {
  View,
  Text,
  StyleSheet,
  TouchableOpacity,
  ScrollView,
  Alert,
  Switch,
} from 'react-native';
import { RouteProp, useRoute } from '@react-navigation/native';
import Slider from '@react-native-community/slider';
import Icon from 'react-native-vector-icons/MaterialCommunityIcons';
import { RootStackParamList } from '../navigation/AppNavigator';

type DeviceControlRouteProp = RouteProp<RootStackParamList, 'DeviceControl'>;

export default function DeviceControlScreen() {
  const route = useRoute<DeviceControlRouteProp>();
  const { nodeUuid, nodeName, unicastAddress } = route.params;

  // Device state
  const [isOn, setIsOn] = useState(false);
  const [level, setLevel] = useState(50);
  const [transitioning, setTransitioning] = useState(false);

  // Transition settings
  const [transitionTime, setTransitionTime] = useState(0);
  const [delay, setDelay] = useState(0);

  useEffect(() => {
    // In real implementation, query device state on mount
    // sendGenericOnOffGet();
    // sendGenericLevelGet();
  }, []);

  const sendOnOffCommand = async (state: boolean) => {
    try {
      setTransitioning(true);
      
      // TODO: Implement actual mesh message sending
      // const message = new GenericOnOffSet(appKey, state, tid, transitionSteps, transitionResolution, delay);
      // await meshManager.sendMessage(unicastAddress, message);
      
      // For now, just update local state
      setTimeout(() => {
        setIsOn(state);
        setTransitioning(false);
        Alert.alert(
          'Command Sent',
          `Device turned ${state ? 'ON' : 'OFF'}`,
          [{ text: 'OK' }]
        );
      }, 500);
    } catch (error) {
      setTransitioning(false);
      Alert.alert('Error', 'Failed to send command');
    }
  };

  const sendLevelCommand = async (newLevel: number) => {
    try {
      setTransitioning(true);
      
      // TODO: Implement actual mesh message sending
      // Convert 0-100% to -32768 to 32767 range
      // const genericLevel = ((newLevel * 65535) / 100) - 32768;
      // const message = new GenericLevelSet(appKey, transitionSteps, transitionResolution, delay, genericLevel, tid);
      // await meshManager.sendMessage(unicastAddress, message);
      
      // For now, just update local state
      setTimeout(() => {
        setLevel(newLevel);
        setTransitioning(false);
      }, 500);
    } catch (error) {
      setTransitioning(false);
      Alert.alert('Error', 'Failed to send command');
    }
  };

  const sendQuickCommand = (command: 'up' | 'down' | 'stop') => {
    switch (command) {
      case 'up':
        sendOnOffCommand(true);
        break;
      case 'down':
        sendOnOffCommand(true);
        break;
      case 'stop':
        sendOnOffCommand(false);
        break;
    }
  };

  return (
    <ScrollView style={styles.container}>
      {/* Device Info */}
      <View style={styles.infoCard}>
        <Icon name="lightbulb-outline" size={48} color="#4A90E2" />
        <Text style={styles.deviceName}>{nodeName}</Text>
        <Text style={styles.deviceAddress}>
          Address: 0x{unicastAddress.toString(16).toUpperCase()}
        </Text>
        <Text style={styles.deviceUuid}>UUID: {nodeUuid}</Text>
      </View>

      {/* Quick Controls for Curtain/Window */}
      <View style={styles.section}>
        <Text style={styles.sectionTitle}>Quick Controls</Text>
        <View style={styles.quickControls}>
          <TouchableOpacity
            style={[styles.quickButton, styles.quickButtonUp]}
            onPress={() => sendQuickCommand('up')}
            disabled={transitioning}>
            <Icon name="arrow-up" size={32} color="#fff" />
            <Text style={styles.quickButtonText}>Open/Up</Text>
          </TouchableOpacity>

          <TouchableOpacity
            style={[styles.quickButton, styles.quickButtonStop]}
            onPress={() => sendQuickCommand('stop')}
            disabled={transitioning}>
            <Icon name="stop" size={32} color="#fff" />
            <Text style={styles.quickButtonText}>Stop</Text>
          </TouchableOpacity>

          <TouchableOpacity
            style={[styles.quickButton, styles.quickButtonDown]}
            onPress={() => sendQuickCommand('down')}
            disabled={transitioning}>
            <Icon name="arrow-down" size={32} color="#fff" />
            <Text style={styles.quickButtonText}>Close/Down</Text>
          </TouchableOpacity>
        </View>
      </View>

      {/* On/Off Control */}
      <View style={styles.section}>
        <Text style={styles.sectionTitle}>Power Control</Text>
        <View style={styles.controlCard}>
          <View style={styles.controlRow}>
            <View>
              <Text style={styles.controlLabel}>Device Status</Text>
              <Text style={styles.controlValue}>
                {isOn ? 'ON' : 'OFF'}
              </Text>
            </View>
            <Switch
              value={isOn}
              onValueChange={sendOnOffCommand}
              disabled={transitioning}
              trackColor={{ false: '#ccc', true: '#4A90E2' }}
              thumbColor={isOn ? '#fff' : '#f4f3f4'}
            />
          </View>

          <View style={styles.buttonRow}>
            <TouchableOpacity
              style={[
                styles.controlButton,
                isOn && styles.controlButtonActive,
              ]}
              onPress={() => sendOnOffCommand(true)}
              disabled={transitioning}>
              <Icon name="power" size={24} color={isOn ? '#fff' : '#4A90E2'} />
              <Text
                style={[
                  styles.controlButtonText,
                  isOn && styles.controlButtonTextActive,
                ]}>
                Turn ON
              </Text>
            </TouchableOpacity>

            <TouchableOpacity
              style={[
                styles.controlButton,
                !isOn && styles.controlButtonActive,
              ]}
              onPress={() => sendOnOffCommand(false)}
              disabled={transitioning}>
              <Icon name="power-off" size={24} color={!isOn ? '#fff' : '#666'} />
              <Text
                style={[
                  styles.controlButtonText,
                  !isOn && styles.controlButtonTextActive,
                ]}>
                Turn OFF
              </Text>
            </TouchableOpacity>
          </View>
        </View>
      </View>

      {/* Level Control */}
      <View style={styles.section}>
        <Text style={styles.sectionTitle}>Level Control</Text>
        <View style={styles.controlCard}>
          <View style={styles.levelDisplay}>
            <Text style={styles.levelValue}>{level}%</Text>
            <Text style={styles.levelLabel}>Current Level</Text>
          </View>

          <Slider
            style={styles.slider}
            minimumValue={0}
            maximumValue={100}
            value={level}
            onValueChange={setLevel}
            onSlidingComplete={sendLevelCommand}
            minimumTrackTintColor="#4A90E2"
            maximumTrackTintColor="#ddd"
            thumbTintColor="#4A90E2"
            disabled={transitioning}
          />

          <View style={styles.sliderLabels}>
            <Text style={styles.sliderLabel}>0%</Text>
            <Text style={styles.sliderLabel}>50%</Text>
            <Text style={styles.sliderLabel}>100%</Text>
          </View>
        </View>
      </View>

      {/* Transition Settings */}
      <View style={styles.section}>
        <Text style={styles.sectionTitle}>Transition Settings</Text>
        <View style={styles.controlCard}>
          <View style={styles.settingRow}>
            <Text style={styles.settingLabel}>Transition Time</Text>
            <Text style={styles.settingValue}>{transitionTime / 10} s</Text>
          </View>
          <Slider
            style={styles.slider}
            minimumValue={0}
            maximumValue={62}
            value={transitionTime}
            onValueChange={setTransitionTime}
            minimumTrackTintColor="#4A90E2"
            maximumTrackTintColor="#ddd"
            thumbTintColor="#4A90E2"
            step={1}
          />

          <View style={styles.settingRow}>
            <Text style={styles.settingLabel}>Delay</Text>
            <Text style={styles.settingValue}>{delay * 5} ms</Text>
          </View>
          <Slider
            style={styles.slider}
            minimumValue={0}
            maximumValue={255}
            value={delay}
            onValueChange={setDelay}
            minimumTrackTintColor="#4A90E2"
            maximumTrackTintColor="#ddd"
            thumbTintColor="#4A90E2"
            step={1}
          />
        </View>
      </View>

      {transitioning && (
        <View style={styles.transitioningOverlay}>
          <Text style={styles.transitioningText}>Sending command...</Text>
        </View>
      )}
    </ScrollView>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#f5f5f5',
  },
  infoCard: {
    backgroundColor: '#fff',
    padding: 24,
    alignItems: 'center',
    borderBottomWidth: 1,
    borderBottomColor: '#e0e0e0',
  },
  deviceName: {
    fontSize: 20,
    fontWeight: 'bold',
    color: '#333',
    marginTop: 12,
    marginBottom: 4,
  },
  deviceAddress: {
    fontSize: 14,
    color: '#666',
    marginBottom: 2,
  },
  deviceUuid: {
    fontSize: 12,
    color: '#999',
  },
  section: {
    padding: 16,
  },
  sectionTitle: {
    fontSize: 16,
    fontWeight: '600',
    color: '#333',
    marginBottom: 12,
  },
  quickControls: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    gap: 8,
  },
  quickButton: {
    flex: 1,
    aspectRatio: 1,
    borderRadius: 8,
    justifyContent: 'center',
    alignItems: 'center',
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.1,
    shadowRadius: 4,
    elevation: 3,
  },
  quickButtonUp: {
    backgroundColor: '#4CAF50',
  },
  quickButtonStop: {
    backgroundColor: '#FF9800',
  },
  quickButtonDown: {
    backgroundColor: '#F44336',
  },
  quickButtonText: {
    color: '#fff',
    fontSize: 12,
    fontWeight: '600',
    marginTop: 4,
  },
  controlCard: {
    backgroundColor: '#fff',
    borderRadius: 8,
    padding: 16,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.1,
    shadowRadius: 4,
    elevation: 3,
  },
  controlRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: 16,
  },
  controlLabel: {
    fontSize: 14,
    color: '#666',
    marginBottom: 4,
  },
  controlValue: {
    fontSize: 18,
    fontWeight: 'bold',
    color: '#333',
  },
  buttonRow: {
    flexDirection: 'row',
    gap: 12,
  },
  controlButton: {
    flex: 1,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    padding: 12,
    borderRadius: 8,
    borderWidth: 2,
    borderColor: '#4A90E2',
    backgroundColor: '#fff',
  },
  controlButtonActive: {
    backgroundColor: '#4A90E2',
    borderColor: '#4A90E2',
  },
  controlButtonText: {
    marginLeft: 8,
    fontSize: 14,
    fontWeight: '600',
    color: '#4A90E2',
  },
  controlButtonTextActive: {
    color: '#fff',
  },
  levelDisplay: {
    alignItems: 'center',
    marginBottom: 16,
  },
  levelValue: {
    fontSize: 48,
    fontWeight: 'bold',
    color: '#4A90E2',
  },
  levelLabel: {
    fontSize: 14,
    color: '#666',
    marginTop: 4,
  },
  slider: {
    width: '100%',
    height: 40,
  },
  sliderLabels: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    marginTop: 8,
  },
  sliderLabel: {
    fontSize: 12,
    color: '#999',
  },
  settingRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: 8,
  },
  settingLabel: {
    fontSize: 14,
    color: '#666',
  },
  settingValue: {
    fontSize: 14,
    fontWeight: '600',
    color: '#333',
  },
  transitioningOverlay: {
    position: 'absolute',
    top: 0,
    left: 0,
    right: 0,
    bottom: 0,
    backgroundColor: 'rgba(0,0,0,0.5)',
    justifyContent: 'center',
    alignItems: 'center',
  },
  transitioningText: {
    color: '#fff',
    fontSize: 16,
    fontWeight: '600',
  },
});

