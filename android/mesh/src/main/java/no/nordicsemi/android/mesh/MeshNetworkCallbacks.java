package no.nordicsemi.android.mesh;

import androidx.annotation.NonNull;

import java.util.List;

import no.nordicsemi.android.mesh.transport.ProvisionedMeshNode;

interface MeshNetworkCallbacks {

    void onMeshNetworkUpdated();

    void onNetworkKeyAdded(@NonNull final NetworkKey networkKey);

    void onNetworkKeyUpdated(@NonNull final NetworkKey networkKey);

    void onNetworkKeyDeleted(@NonNull final NetworkKey networkKey);

    void onApplicationKeyAdded(@NonNull final ApplicationKey applicationKey);

    void onApplicationKeyUpdated(@NonNull final ApplicationKey applicationKey);

    void onApplicationKeyDeleted(@NonNull final ApplicationKey applicationKey);

    void onProvisionerAdded(@NonNull final Provisioner provisioner);

    void onProvisionerUpdated(@NonNull final Provisioner provisioner);

    void onProvisionersUpdated(@NonNull final List<Provisioner> provisioner);

    void onProvisionerDeleted(@NonNull final Provisioner provisioner);

    void onNodeDeleted(@NonNull final ProvisionedMeshNode meshNode);

    void onNodeAdded(@NonNull final ProvisionedMeshNode meshNode);

    void onNodeUpdated(@NonNull final ProvisionedMeshNode meshNode);

    void onGroupAdded(@NonNull final Group group);

    void onGroupUpdated(@NonNull final Group group);

    void onGroupDeleted(@NonNull final Group group);

    void onSceneAdded(@NonNull final Scene scene);

    void onSceneUpdated(@NonNull final Scene scene);

    void onSceneDeleted(@NonNull final Scene scene);

    void onSceneControlAdded(@NonNull final SceneControl sceneControl);

    void onSceneControlUpdated(@NonNull final SceneControl sceneControl);

    void onSceneControlDeleted(@NonNull final SceneControl sceneControl);

    void onScheduleAdded(@NonNull final Schedule schedule);

    void onScheduleUpdated(@NonNull final Schedule schedule);

    void onScheduleDeleted(@NonNull final Schedule schedule);

    void onScheduleControlAdded(@NonNull final ScheduleControl scheduleControl);

    void onScheduleControlUpdated(@NonNull final ScheduleControl scheduleControl);

    void onScheduleControlDeleted(@NonNull final ScheduleControl scheduleControl);
}
