import React, { useState, useEffect, useCallback } from 'react';
import {
  View,
  Text,
  StyleSheet,
  TouchableOpacity,
  ActivityIndicator,
  Alert,
  FlatList,
  PermissionsAndroid,
  Platform,
} from 'react-native';
import { useNavigation, useFocusEffect } from '@react-navigation/native';
import { NativeStackNavigationProp } from '@react-navigation/native-stack';
import Icon from 'react-native-vector-icons/MaterialCommunityIcons';
import MeshManager from '../services/MeshManager';
import { RootStackParamList } from '../navigation/AppNavigator';

type NavigationProp = NativeStackNavigationProp<RootStackParamList, 'Scanner'>;

interface ScannedDevice {
  uuid: string;
  name: string;
  rssi: number;
  address?: string;
}

export default function ScannerScreen() {
  const navigation = useNavigation<NavigationProp>();
  const [scanning, setScanning] = useState(false);
  const [devices, setDevices] = useState<ScannedDevice[]>([]);
  const [permissionsGranted, setPermissionsGranted] = useState(false);

  useEffect(() => {
    requestBluetoothPermissions();
  }, []);

  // Auto-start scanning when screen is focused and permissions are granted
  useFocusEffect(
    useCallback(() => {
      if (permissionsGranted && !scanning) {
        // Small delay to let UI settle
        const timer = setTimeout(() => {
          startScanning();
        }, 300);
        return () => clearTimeout(timer);
      }
    }, [permissionsGranted])
  );

  const requestBluetoothPermissions = async () => {
    if (Platform.OS === 'android') {
      try {
        if (Platform.Version >= 31) {
          // Android 12+
          const granted = await PermissionsAndroid.requestMultiple([
            PermissionsAndroid.PERMISSIONS.BLUETOOTH_SCAN,
            PermissionsAndroid.PERMISSIONS.BLUETOOTH_CONNECT,
            PermissionsAndroid.PERMISSIONS.ACCESS_FINE_LOCATION,
          ]);

          const allGranted = Object.values(granted).every(
            permission => permission === PermissionsAndroid.RESULTS.GRANTED
          );

          setPermissionsGranted(allGranted);

          if (!allGranted) {
            Alert.alert(
              'Permissions Required',
              'Bluetooth permissions are required for mesh provisioning.',
              [{ text: 'OK', onPress: () => requestBluetoothPermissions() }]
            );
          }
        } else {
          // Android 11 and below
          const granted = await PermissionsAndroid.requestMultiple([
            PermissionsAndroid.PERMISSIONS.ACCESS_FINE_LOCATION,
          ]);

          const allGranted = Object.values(granted).every(
            permission => permission === PermissionsAndroid.RESULTS.GRANTED
          );

          setPermissionsGranted(allGranted);
        }
      } catch (err) {
        console.error('Permission request error:', err);
        Alert.alert('Error', 'Failed to request permissions');
      }
    } else {
      setPermissionsGranted(true);
    }
  };

  const startScanning = async () => {
    if (!permissionsGranted) {
      Alert.alert(
        'Permissions Required',
        'Please grant Bluetooth permissions to scan for devices.',
        [{ text: 'Grant', onPress: () => requestBluetoothPermissions() }]
      );
      return;
    }

    try {
      setScanning(true);
      setDevices([]);

      // Listen for device discoveries
      const subscription = MeshManager.addListener('onDeviceDiscovered', (event: any) => {
        if (event.device) {
          setDevices(prev => {
            // Check if device already exists
            const exists = prev.some(d => d.uuid === event.device.uuid);
            if (!exists) {
              return [...prev, event.device];
            }
            return prev;
          });
        }
      });

      const result = await MeshManager.scanForUnprovisionedDevices();

      // Remove listener
      subscription.remove();

      if (result && result.devices && result.devices.length > 0) {
        setDevices(result.devices);
      }

      if (result && result.message) {
        const message = result.devicesFound > 0 
          ? `Scan complete! Found ${result.devicesFound} device(s)`
          : 'Scan complete. No devices found. Make sure devices are powered on and in provisioning mode.';
        Alert.alert('Scan Complete', message);
      }
    } catch (error) {
      console.error('Error scanning:', error);
      Alert.alert('Error', 'Failed to start scanning: ' + error);
    } finally {
      setScanning(false);
    }
  };

  const handleDeviceSelect = async (device: ScannedDevice) => {
    Alert.alert(
      'Provision Device',
      `Connect and provision ${device.name}?`,
      [
        { text: 'Cancel', style: 'cancel' },
        {
          text: 'Provision',
          onPress: async () => {
            try {
              // Show loading
              Alert.alert('Connecting', 'Connecting to device...');
              
              // Connect and provision
              const result = await MeshManager.connectAndProvisionDevice(
                device.address || device.uuid,
                device.name
              );
              
              Alert.alert(
                'Provisioning',
                result.status || 'Device provisioning started. Note: Full BLE connection implementation needed.',
                [
                  {
                    text: 'OK',
                    onPress: () => navigation.goBack(),
                  },
                ]
              );
            } catch (error) {
              Alert.alert('Error', 'Failed to provision device: ' + error);
            }
          },
        },
      ]
    );
  };

  const renderDevice = ({ item }: { item: ScannedDevice }) => (
    <TouchableOpacity
      style={styles.deviceCard}
      onPress={() => handleDeviceSelect(item)}>
      <View style={styles.deviceIcon}>
        <Icon name="bluetooth" size={32} color="#4A90E2" />
      </View>
      <View style={styles.deviceInfo}>
        <Text style={styles.deviceName}>{item.name}</Text>
        <Text style={styles.deviceUuid}>UUID: {item.uuid}</Text>
        <Text style={styles.deviceRssi}>Signal: {item.rssi} dBm</Text>
      </View>
      <Icon name="plus-circle" size={24} color="#4A90E2" />
    </TouchableOpacity>
  );

  return (
    <View style={styles.container}>
      {/* Scan Status */}
      <View style={styles.statusContainer}>
        {scanning ? (
          <>
            <ActivityIndicator size="large" color="#4A90E2" />
            <Text style={styles.statusText}>Scanning for devices...</Text>
          </>
        ) : (
          <>
            <Icon name="radar" size={48} color="#4A90E2" />
            <Text style={styles.statusText}>
              {devices.length > 0
                ? `Found ${devices.length} device(s)`
                : 'Tap scan to find devices'}
            </Text>
          </>
        )}
      </View>

      {/* Scan Button */}
      <TouchableOpacity
        style={[styles.scanButton, scanning && styles.scanButtonDisabled]}
        onPress={startScanning}
        disabled={scanning}>
        <Icon name="magnify" size={24} color="#fff" />
        <Text style={styles.scanButtonText}>
          {scanning ? 'Scanning...' : 'Start Scan'}
        </Text>
      </TouchableOpacity>

      {/* Device List */}
      {devices.length > 0 ? (
        <FlatList
          data={devices}
          renderItem={renderDevice}
          keyExtractor={item => item.uuid}
          contentContainerStyle={styles.listContent}
        />
      ) : (
        <View style={styles.emptyContainer}>
          <Icon name="bluetooth-off" size={64} color="#ccc" />
          <Text style={styles.emptyText}>No devices found</Text>
          <Text style={styles.emptySubtext}>
            Make sure your devices are powered on and in provisioning mode
          </Text>
        </View>
      )}
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#f5f5f5',
  },
  statusContainer: {
    backgroundColor: '#fff',
    padding: 32,
    alignItems: 'center',
    borderBottomWidth: 1,
    borderBottomColor: '#e0e0e0',
  },
  statusText: {
    marginTop: 16,
    fontSize: 16,
    color: '#666',
    textAlign: 'center',
  },
  scanButton: {
    backgroundColor: '#4A90E2',
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    padding: 16,
    margin: 16,
    borderRadius: 8,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.1,
    shadowRadius: 4,
    elevation: 3,
  },
  scanButtonDisabled: {
    backgroundColor: '#ccc',
  },
  scanButtonText: {
    color: '#fff',
    fontSize: 16,
    fontWeight: '600',
    marginLeft: 8,
  },
  listContent: {
    padding: 16,
  },
  deviceCard: {
    backgroundColor: '#fff',
    borderRadius: 8,
    padding: 16,
    marginBottom: 12,
    flexDirection: 'row',
    alignItems: 'center',
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.1,
    shadowRadius: 4,
    elevation: 3,
  },
  deviceIcon: {
    marginRight: 16,
  },
  deviceInfo: {
    flex: 1,
  },
  deviceName: {
    fontSize: 16,
    fontWeight: '600',
    color: '#333',
    marginBottom: 4,
  },
  deviceUuid: {
    fontSize: 12,
    color: '#666',
    marginBottom: 2,
  },
  deviceRssi: {
    fontSize: 12,
    color: '#999',
  },
  emptyContainer: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
    padding: 32,
  },
  emptyText: {
    fontSize: 18,
    fontWeight: '600',
    color: '#999',
    marginTop: 16,
    marginBottom: 8,
  },
  emptySubtext: {
    fontSize: 14,
    color: '#999',
    textAlign: 'center',
  },
});

