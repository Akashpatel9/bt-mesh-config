# 🔧 BLE Implementation Guide - Complete Provisioning Flow

## Current Status

### ✅ What's Working
- BLE scanning finds devices
- Devices displayed in UI
- Provisioning dialog shows
- Basic flow is in place

### ⚠️ What's Missing - BLE Connection
The key missing piece is **BLE GATT connection management**. Here's what needs to be implemented:

---

## 📋 Android App Provisioning Flow

### Complete Flow (from Android app):

```
1. Scanner finds device with UUID 0x1827
   ↓
2. User taps device
   ↓
3. ProvisioningActivity opens
   ↓
4. mViewModel.connect(context, device, false)
   ↓
5. BleMeshManager.connect(device)
   - Establishes BLE GATT connection
   - Discovers MESH_PROVISIONING_UUID service
   - Finds characteristics:
     * MESH_PROVISIONING_DATA_IN (0x2ADB)
     * MESH_PROVISIONING_DATA_OUT (0x2ADC)
   - Enables notifications on DATA_OUT
   - Requests MTU (517 bytes)
   ↓
6. Device Ready callback
   ↓
7. identifyNode(deviceUuid)
   - Gets device capabilities
   - Number of elements
   - OOB authentication methods
   - Public key type
   ↓
8. startProvisioning(node)
   - Sends provisioning invite
   - Exchanges keys
   - Authenticates (usually No OOB)
   - Sends provisioning data
   ↓
9. Provisioning Complete
   - Device added to network
   - Gets unicast address
   ↓
10. Configuration
    - Get composition data
    - Set default TTL
    - Add app keys
    - Bind models
```

---

## 🔌 BLE Connection Implementation Needed

### Files to Implement:

#### 1. BleMeshManager (Native - Kotlin)

**Create**: `android/app/src/main/java/com/rnproject/ble/BleMeshManager.kt`

```kotlin
class BleMeshManager(context: Context) : BleManager(context) {
    
    companion object {
        val MESH_PROVISIONING_UUID = UUID.fromString("00001827-0000-1000-8000-00805F9B34FB")
        val MESH_PROVISIONING_DATA_IN = UUID.fromString("00002ADB-0000-1000-8000-00805F9B34FB")
        val MESH_PROVISIONING_DATA_OUT = UUID.fromString("00002ADC-0000-1000-8000-00805F9B34FB")
    }
    
    private var dataInCharacteristic: BluetoothGattCharacteristic? = null
    private var dataOutCharacteristic: BluetoothGattCharacteristic? = null
    
    override fun getGattCallback(): BleManagerGattCallback {
        return object : BleManagerGattCallback() {
            override fun isRequiredServiceSupported(gatt: BluetoothGatt): Boolean {
                val service = gatt.getService(MESH_PROVISIONING_UUID)
                if (service != null) {
                    dataInCharacteristic = service.getCharacteristic(MESH_PROVISIONING_DATA_IN)
                    dataOutCharacteristic = service.getCharacteristic(MESH_PROVISIONING_DATA_OUT)
                    
                    return dataInCharacteristic != null && 
                           dataOutCharacteristic != null
                }
                return false
            }
            
            override fun initialize() {
                // Request MTU
                requestMtu(517).enqueue()
                
                // Enable notifications on DATA_OUT
                setNotificationCallback(dataOutCharacteristic)
                    .with { device, data ->
                        // Handle received provisioning PDU
                        onDataReceived(data.value)
                    }
                enableNotifications(dataOutCharacteristic).enqueue()
            }
        }
    }
    
    fun sendProvisioningPdu(pdu: ByteArray) {
        writeCharacteristic(dataInCharacteristic, pdu, BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE)
            .enqueue()
    }
}
```

#### 2. Update MeshProvisioningModule

Add BLE manager integration:

```kotlin
class MeshProvisioningModule(reactContext: ReactApplicationContext) {
    private var bleMeshManager: BleMeshManager? = null
    private val scannedDevicesMap = mutableMapOf<String, ScannedDeviceInfo>()
    
    @ReactMethod
    fun connectAndProvisionDevice(deviceAddress: String, deviceName: String, promise: Promise) {
        try {
            // 1. Get BluetoothDevice
            val bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()
            val device = bluetoothAdapter.getRemoteDevice(deviceAddress)
            
            // 2. Initialize BLE manager
            if (bleMeshManager == null) {
                bleMeshManager = BleMeshManager(reactApplicationContext)
            }
            
            // 3. Connect to device
            bleMeshManager!!.connect(device)
                .retry(3, 200)
                .useAutoConnect(false)
                .timeout(10000)
                .enqueue()
            
            // 4. Wait for connection and then identify node
            // (This requires callbacks from BLE manager)
            
        } catch (e: Exception) {
            promise.reject("ERROR", e.message, e)
        }
    }
}
```

---

## 📝 What Android App Does (Step by Step)

### From ProvisioningActivity.java:

```java
// Line 128-129: When activity opens
if (savedInstanceState == null)
    mViewModel.connect(this, device, false);
```

### From NrfMeshRepository.java:

```java
// Line 330-344: Connect method
void connect(final Context context, final ExtendedBluetoothDevice device, 
             final boolean connectToNetwork) {
    mMeshNetworkLiveData.setNodeName(device.getName());
    mIsProvisioningComplete = false;
    final LogSession logSession = Logger.newSession(context, null, 
                                    device.getAddress(), device.getName());
    mBleMeshManager.setLogger(logSession);
    initIsConnectedLiveData(connectToNetwork);
    mConnectionState.postValue("Connecting....");
    mBleMeshManager.connect(device.getDevice()).retry(3, 200).enqueue();
}
```

### From BleMeshManager.java:

```java
// Lines 86-113: GATT Callback
@Override
public boolean isRequiredServiceSupported(@NonNull final BluetoothGatt gatt) {
    // Check for MESH_PROVISIONING_UUID service
    final BluetoothGattService meshProvisioningService = gatt.getService(MESH_PROVISIONING_UUID);
    if (meshProvisioningService != null) {
        isProvisioningComplete = false;
        mMeshProvisioningDataInCharacteristic = meshProvisioningService.getCharacteristic(MESH_PROVISIONING_DATA_IN);
        mMeshProvisioningDataOutCharacteristic = meshProvisioningService.getCharacteristic(MESH_PROVISIONING_DATA_OUT);

        return mMeshProvisioningDataInCharacteristic != null &&
                mMeshProvisioningDataOutCharacteristic != null &&
                hasNotifyProperty(mMeshProvisioningDataOutCharacteristic) &&
                hasWriteNoResponseProperty(mMeshProvisioningDataInCharacteristic);
    }
    return false;
}

@Override
protected void initialize() {
    requestMtu(MTU_SIZE_MAX).enqueue();
    
    // Enable notifications on DATA_OUT characteristic
    final BluetoothGattCharacteristic characteristic = mMeshProvisioningDataOutCharacteristic;
    setNotificationCallback(characteristic).with(onDataReceived);
    enableNotifications(characteristic).enqueue();
}
```

---

## 🎯 Implementation Steps

### Phase 1: Add BLE Manager (Nordic BLE Library)

The Android app uses **Nordic's BLE library** (`no.nordicsemi.android:ble`). This is already in your dependencies!

**File**: `android/app/build.gradle`
```gradle
implementation 'no.nordicsemi.android:ble:2.6.1'  // ✅ Already added
```

### Phase 2: Create BleMeshManager

**Create**: `android/app/src/main/java/com/rnproject/ble/BleMeshManager.kt`

This will handle:
- BLE GATT connection
- Service discovery
- Characteristic setup
- Data send/receive
- Callbacks to MeshProvisioningModule

### Phase 3: Integrate with MeshProvisioningModule

Update `MeshProvisioningModule.kt` to:
- Create BleMeshManager instance
- Connect to device when provisioning
- Send/receive PDUs
- Handle callbacks

### Phase 4: Implement Provisioning Callbacks

When BLE manager receives data:
1. Pass to `meshManagerApi.handleNotifications()`
2. MeshManagerApi processes provisioning PDU
3. Calls callbacks (onProvisioningStateChanged, etc.)
4. Send response PDUs via BLE

---

## 💡 Quick Implementation Option

Since full BLE implementation is complex, here's a **simpler approach** using `react-native-ble-plx` library (already in your dependencies):

### Option A: Use react-native-ble-plx (JavaScript)

**Pros**:
- Already installed
- JavaScript-based (easier to debug)
- Good documentation

**Cons**:
- Need to bridge data to Nordic Mesh SDK
- Slightly less performant

### Option B: Native BLE Manager (Recommended for Production)

**Pros**:
- Direct integration with Nordic SDK
- Better performance
- Same as Android app

**Cons**:
- More complex
- Kotlin/Java knowledge needed

---

## 🚀 Immediate Fix (Temporary)

For now, let me create a **comprehensive guide** showing exactly what needs to be implemented:

### What You Have Now:
✅ Scanning works
✅ Devices found
✅ UI shows devices
✅ Tap device shows dialog

### What's Missing:
❌ BLE GATT connection to device
❌ Characteristic read/write
❌ Provisioning PDU exchange
❌ Configuration after provisioning

---

## 📖 Reference Implementation

**Android App Files to Study**:

1. **BLE Connection**: `BleMeshManager.java` (lines 40-200)
2. **Provisioning Flow**: `ProvisioningActivity.java` (lines 128-546)  
3. **Repository**: `NrfMeshRepository.java` (lines 313-370)
4. **ViewModel**: `ProvisioningViewModel.java`

---

## 🔨 Next Steps

Would you like me to:

**Option 1**: Implement full native BLE manager (complex, production-ready)
**Option 2**: Use react-native-ble-plx with bridge to Nordic SDK (medium complexity)
**Option 3**: Create detailed implementation guide for you to follow

Which approach would you prefer?

---

## ⚡ Quick Test

The current implementation will:
1. ✅ Show devices when scanning
2. ✅ Let you tap device
3. ⚠️ Show "Provisioning started" but won't actually connect

To test actual provisioning, you need BLE connection implemented first.

---

**The scanning is working! The next critical step is implementing BLE GATT connection. Let me know which approach you'd like me to take!**

