package no.nordicsemi.android.mesh.data;

import androidx.annotation.RestrictTo;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import no.nordicsemi.android.mesh.Scene;
import no.nordicsemi.android.mesh.Schedule;

@Dao
@RestrictTo(RestrictTo.Scope.LIBRARY)
public interface ScheduleDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(final Schedule schedule);

    @Update(onConflict = OnConflictStrategy.REPLACE)
    void update(final Schedule schedule);

    @Query("DELETE FROM schedule WHERE `number` = :number")
    void delete(final int number);

    @Query("SELECT * from schedule WHERE mesh_uuid == :uuid")
    List<Schedule> loadSchedules(final String uuid);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(final List<Schedule> schedules);

    @Update(onConflict = OnConflictStrategy.REPLACE)
    void update(List<Schedule> schedules);

    @Query("DELETE FROM schedule")
    void deleteAll();
}
