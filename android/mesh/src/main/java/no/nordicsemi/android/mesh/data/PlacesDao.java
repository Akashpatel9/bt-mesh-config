package no.nordicsemi.android.mesh.data;

import androidx.annotation.RestrictTo;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import no.nordicsemi.android.mesh.Place;

@SuppressWarnings("unused")
@Dao
@RestrictTo(RestrictTo.Scope.LIBRARY)
public interface PlacesDao {

    @Query("SELECT placeId from places order by placeId asc")
    List<Integer> getPlaceIds();

    @Query("SELECT * from places")
    List<Place> get();

    @Query("SELECT * from places WHERE projectId = :projectId")
    List<Place> get(final int projectId);

    @Query("SELECT * from places WHERE placeId = :placeId and projectId = :projectId")
    Place get(final int placeId, final int projectId);

    @Query("SELECT * from places WHERE projectId = :projectId and last_selected = 1 limit 1")
    Place getLastSelected(final int projectId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(final List<Place> places);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Place place);

    @Update(onConflict = OnConflictStrategy.REPLACE)
    void update(List<Place> places);

    @Update(onConflict = OnConflictStrategy.REPLACE)
    void update(Place place);

    @Query("DELETE FROM places WHERE `placeId` = :placeId")
    void delete(final int placeId);

    @Query("DELETE FROM places WHERE placeId = :placeId and projectId = :projectId")
    void delete(final int placeId, final int projectId);

    @Query("DELETE FROM places")
    void deleteAll();

    @Query("UPDATE places set last_selected = 0")
    void clearLastSelected();

    @Query("UPDATE places set last_selected = 1 WHERE placeId = :placeId and projectId = :projectId")
    void updateLastSelected(final int placeId, final int projectId);
}
