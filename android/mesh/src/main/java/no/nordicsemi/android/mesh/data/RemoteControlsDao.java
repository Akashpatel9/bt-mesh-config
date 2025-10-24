package no.nordicsemi.android.mesh.data;

import androidx.annotation.RestrictTo;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import no.nordicsemi.android.mesh.RemoteControl;

@SuppressWarnings("unused")
@Dao
@RestrictTo(RestrictTo.Scope.LIBRARY)
public interface RemoteControlsDao {

    @Query("SELECT * from remote_control WHERE mesh_uuid == :uuid")
    List<RemoteControl> loadRemoteControls(final String uuid);

    @Query("SELECT * from remote_control WHERE mesh_uuid == :uuid and number == :number")
    List<RemoteControl> loadRemoteControls(final String uuid, final int number);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(final List<RemoteControl> controls);

    @Update(onConflict = OnConflictStrategy.REPLACE)
    void update(List<RemoteControl> controls);

    @Update(onConflict = OnConflictStrategy.REPLACE)
    void update(final RemoteControl control);

    @Query("DELETE FROM remote_control")
    void deleteAll();

    @Query("DELETE FROM remote_control WHERE mesh_uuid = :uuid and `number` = :number ")
    void deleteAll(final String uuid, final int number);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(final RemoteControl controls);

    @Query("DELETE FROM remote_control WHERE mesh_uuid = :uuid and `number` = :number and controllerAddress = :controllerAddress")
    void delete(final String uuid, final int number, final int controllerAddress);

    @Delete
    void delete(RemoteControl control);

    @Query("DELETE FROM remote_control WHERE mesh_uuid = :uuid")
    void delete(final String uuid);
}
