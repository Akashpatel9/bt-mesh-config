export interface MeshNetwork {
  uuid: string;
  name: string;
  provisionedNodesCount?: number;
}

export interface ProvisionedNode {
  uuid: string;
  name: string;
  unicastAddress: number;
  configured: boolean;
}

export interface UnprovisionedDevice {
  uuid: string;
  name?: string;
  rssi?: number;
}

export interface ProvisioningState {
  state: string;
  deviceUuid?: string;
}

export interface ProvisioningCompletedEvent {
  state: string;
  uuid: string;
  name: string;
  unicastAddress: number;
}

export interface MeshMessageEvent {
  destination?: number;
  source?: number;
}

export interface NetworkEvent {
  uuid?: string;
  error?: string;
}

export type ProvisioningStateListener = (event: ProvisioningState) => void;
export type ProvisioningFailedListener = (event: ProvisioningState) => void;
export type ProvisioningCompletedListener = (event: ProvisioningCompletedEvent) => void;
export type NetworkLoadedListener = (event: NetworkEvent) => void;
export type NetworkUpdatedListener = (event: NetworkEvent) => void;
export type MeshMessageSentListener = (event: MeshMessageEvent) => void;
export type MeshMessageReceivedListener = (event: MeshMessageEvent) => void;

