import React, { useEffect, useState, useCallback } from 'react';
import {
  View,
  Text,
  StyleSheet,
  FlatList,
  TouchableOpacity,
  ActivityIndicator,
  RefreshControl,
  Alert,
} from 'react-native';
import { useNavigation, useFocusEffect } from '@react-navigation/native';
import { NativeStackNavigationProp } from '@react-navigation/native-stack';
import Icon from 'react-native-vector-icons/MaterialCommunityIcons';
import MeshManager, { ProvisionedNode, MeshNetwork } from '../services/MeshManager';
import { RootStackParamList } from '../navigation/AppNavigator';

type NavigationProp = NativeStackNavigationProp<RootStackParamList, 'MainTabs'>;

export default function NetworkScreen() {
  const navigation = useNavigation<NavigationProp>();
  const [nodes, setNodes] = useState<ProvisionedNode[]>([]);
  const [network, setNetwork] = useState<MeshNetwork | null>(null);
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);

  const loadData = useCallback(async () => {
    try {
      // Try to get existing network first
      try {
        const meshNetwork = await MeshManager.getMeshNetwork();
        setNetwork(meshNetwork);
      } catch (error) {
        // If no network exists, create one
        console.log('No network found, creating new one...');
        const newNetwork = await MeshManager.createMeshNetwork();
        setNetwork(newNetwork);
      }

      // Load provisioned nodes
      const provisionedNodes = await MeshManager.getProvisionedNodes();
      setNodes(provisionedNodes);
    } catch (error) {
      console.error('Error loading data:', error);
      Alert.alert('Error', 'Failed to load mesh network');
    } finally {
      setLoading(false);
      setRefreshing(false);
    }
  }, []);

  useFocusEffect(
    useCallback(() => {
      setLoading(true);
      loadData();
    }, [loadData])
  );

  useEffect(() => {
    const subscriptions = [
      MeshManager.addProvisioningCompletedListener(() => {
        loadData();
      }),
      MeshManager.addNetworkLoadedListener(() => {
        loadData();
      }),
    ];

    return () => {
      subscriptions.forEach(sub => MeshManager.removeListener(sub));
    };
  }, [loadData]);

  const onRefresh = () => {
    setRefreshing(true);
    loadData();
  };

  const handleDevicePress = (node: ProvisionedNode) => {
    navigation.navigate('DeviceControl', {
      nodeUuid: node.uuid,
      nodeName: node.name,
      unicastAddress: node.unicastAddress,
    });
  };

  const handleAddDevice = () => {
    navigation.navigate('Scanner');
  };

  const renderNode = ({ item }: { item: ProvisionedNode }) => (
    <TouchableOpacity
      style={styles.nodeCard}
      onPress={() => handleDevicePress(item)}>
      <View style={styles.nodeIcon}>
        <Icon name="lightbulb-outline" size={32} color="#4A90E2" />
      </View>
      <View style={styles.nodeInfo}>
        <Text style={styles.nodeName}>{item.name}</Text>
        <Text style={styles.nodeAddress}>
          Address: 0x{item.unicastAddress.toString(16).toUpperCase()}
        </Text>
        <Text style={styles.nodeStatus}>
          {item.configured ? 'Configured' : 'Not Configured'}
        </Text>
      </View>
      <Icon name="chevron-right" size={24} color="#999" />
    </TouchableOpacity>
  );

  if (loading) {
    return (
      <View style={styles.centerContainer}>
        <ActivityIndicator size="large" color="#4A90E2" />
        <Text style={styles.loadingText}>Loading mesh network...</Text>
      </View>
    );
  }

  return (
    <View style={styles.container}>
      {/* Network Info Header */}
      {network && (
        <View style={styles.networkInfo}>
          <Text style={styles.networkLabel}>Network:</Text>
          <Text style={styles.networkName}>{network.name || 'Mesh Network'}</Text>
          <Text style={styles.networkCount}>
            {nodes.length} {nodes.length === 1 ? 'Device' : 'Devices'}
          </Text>
        </View>
      )}

      {/* Device List */}
      {nodes.length > 0 ? (
        <FlatList
          data={nodes}
          renderItem={renderNode}
          keyExtractor={item => item.uuid}
          contentContainerStyle={styles.listContent}
          refreshControl={
            <RefreshControl refreshing={refreshing} onRefresh={onRefresh} />
          }
        />
      ) : (
        <View style={styles.emptyContainer}>
          <Icon name="devices" size={64} color="#ccc" />
          <Text style={styles.emptyText}>No devices provisioned</Text>
          <Text style={styles.emptySubtext}>
            Tap the + button to add your first device
          </Text>
        </View>
      )}

      {/* Floating Action Button */}
      <TouchableOpacity style={styles.fab} onPress={handleAddDevice}>
        <Icon name="plus" size={28} color="#fff" />
      </TouchableOpacity>
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#f5f5f5',
  },
  centerContainer: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
    backgroundColor: '#f5f5f5',
  },
  loadingText: {
    marginTop: 16,
    fontSize: 16,
    color: '#666',
  },
  networkInfo: {
    backgroundColor: '#fff',
    padding: 16,
    borderBottomWidth: 1,
    borderBottomColor: '#e0e0e0',
  },
  networkLabel: {
    fontSize: 12,
    color: '#999',
    marginBottom: 4,
  },
  networkName: {
    fontSize: 18,
    fontWeight: 'bold',
    color: '#333',
    marginBottom: 4,
  },
  networkCount: {
    fontSize: 14,
    color: '#666',
  },
  listContent: {
    padding: 16,
  },
  nodeCard: {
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
  nodeIcon: {
    marginRight: 16,
  },
  nodeInfo: {
    flex: 1,
  },
  nodeName: {
    fontSize: 16,
    fontWeight: '600',
    color: '#333',
    marginBottom: 4,
  },
  nodeAddress: {
    fontSize: 13,
    color: '#666',
    marginBottom: 2,
  },
  nodeStatus: {
    fontSize: 12,
    color: '#4A90E2',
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
  fab: {
    position: 'absolute',
    right: 16,
    bottom: 16,
    width: 56,
    height: 56,
    borderRadius: 28,
    backgroundColor: '#4A90E2',
    justifyContent: 'center',
    alignItems: 'center',
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 4 },
    shadowOpacity: 0.3,
    shadowRadius: 8,
    elevation: 8,
  },
});

