package no.nordicsemi.android.mesh.data;

import androidx.annotation.RestrictTo;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import no.nordicsemi.android.mesh.Project;

@SuppressWarnings("unused")
@Dao
@RestrictTo(RestrictTo.Scope.LIBRARY)
public interface ProjectsDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(final Project project);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(final List<Project> projects);

    @Update(onConflict = OnConflictStrategy.REPLACE)
    void update(final Project project);

    @Update(onConflict = OnConflictStrategy.REPLACE)
    void update(List<Project> projects);

    @Query("DELETE FROM projects WHERE `projectId` = :projectId")
    void delete(final int projectId);

    @Query("DELETE FROM projects")
    void deleteAll();

    @Query("SELECT * from projects")
    List<Project> get();

    @Query("SELECT * from projects WHERE projectId = :projectId")
    Project get(final int projectId);

    @Query("SELECT * from projects WHERE last_selected = 1 limit 1")
    Project getLastSelected();

    @Query("UPDATE projects set last_selected = 1 WHERE projectId = :projectId")
    void updateLastSelected(int projectId);

    @Query("UPDATE projects set last_selected = 0")
    void clearLastSelected();
}
