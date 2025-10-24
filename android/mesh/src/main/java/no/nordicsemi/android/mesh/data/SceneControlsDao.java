package no.nordicsemi.android.mesh.data;

import androidx.annotation.RestrictTo;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import no.nordicsemi.android.mesh.Scene;
import no.nordicsemi.android.mesh.SceneControl;

@SuppressWarnings("unused")
@Dao
@RestrictTo(RestrictTo.Scope.LIBRARY)
public interface SceneControlsDao {

    @Query("SELECT * from scene_control WHERE mesh_uuid == :uuid")
    List<SceneControl> loadSceneControls(final String uuid);

    @Query("SELECT * from scene_control WHERE mesh_uuid == :uuid and number == :number")
    List<SceneControl> loadSceneControls(final String uuid, final int number);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(final List<SceneControl> sceneControls);

    @Update(onConflict = OnConflictStrategy.REPLACE)
    void update(List<SceneControl> sceneControls);

    @Update(onConflict = OnConflictStrategy.REPLACE)
    void update(final SceneControl sceneControl);

    @Query("DELETE FROM scene_control")
    void deleteAll();

    @Query("DELETE FROM scene_control WHERE mesh_uuid = :uuid and `number` = :number ")
    void deleteAll(final String uuid, final int number);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(final SceneControl sceneControl);

    @Query("DELETE FROM scene_control WHERE mesh_uuid = :uuid and `number` = :number and controllerAddress = :controllerAddress")
    void delete(final String uuid, final int number, final int controllerAddress);

    @Delete
    void delete(SceneControl sceneControl);
}
