package no.nordicsemi.android.mesh.data;

import androidx.annotation.RestrictTo;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import no.nordicsemi.android.mesh.ScheduleControl;
import no.nordicsemi.android.mesh.ScheduleControl;

@SuppressWarnings("unused")
@Dao
@RestrictTo(RestrictTo.Scope.LIBRARY)
public interface ScheduleControlsDao {

    @Query("SELECT * from schedule_control WHERE mesh_uuid == :uuid")
    List<ScheduleControl> loadScheduleControls(final String uuid);

    @Query("SELECT * from schedule_control WHERE mesh_uuid == :uuid and number == :number")
    List<ScheduleControl> loadScheduleControls(final String uuid, final int number);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(final List<ScheduleControl> scheduleControls);

    @Update(onConflict = OnConflictStrategy.REPLACE)
    void update(List<ScheduleControl> scheduleControls);

    @Update(onConflict = OnConflictStrategy.REPLACE)
    void update(final ScheduleControl scheduleControl);

    @Query("DELETE FROM schedule_control")
    void deleteAll();

    @Query("DELETE FROM schedule_control WHERE mesh_uuid = :uuid and `number` = :number ")
    void deleteAll(final String uuid, final int number);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(final ScheduleControl scheduleControl);

    @Query("DELETE FROM schedule_control WHERE mesh_uuid = :uuid and `number` = :number and controllerAddress = :controllerAddress")
    void delete(final String uuid, final int number, final int controllerAddress);

    @Delete
    void delete(ScheduleControl scheduleControl);
}
