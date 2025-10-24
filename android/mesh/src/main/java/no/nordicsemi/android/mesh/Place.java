package no.nordicsemi.android.mesh;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;

import com.google.gson.annotations.Expose;

@Entity(tableName = "places",
        primaryKeys = {"placeId", "projectId"})
public class Place implements Parcelable {
    private final static String TAG = Place.class.getSimpleName();

    @ColumnInfo(name = "placeId")
    @Expose
    public int placeId;

    @ColumnInfo(name = "name")
    @Expose
    public String placeName;

    @ColumnInfo(name = "passPhrase")
    @Expose
    public String passPhrase;

    @ColumnInfo(name = "memoryRetention")
    @Expose
    public int memoryRetention;

    @ColumnInfo(name = "placeImage")
    @Expose
    public String placeImage;

    @ColumnInfo(name = "projectId")
    @Expose
    public int projectId;

    @ColumnInfo(name = "last_selected")
    @Expose
    boolean lastSelected;

    public int getPlaceId() {
        return placeId;
    }

    public void setPlaceId(int placeId) {
        this.placeId = placeId;
    }

    public String getPlaceName() {
        return placeName;
    }

    public void setPlaceName(String placeName) {
        this.placeName = placeName;
    }

    public String getPassPhrase() {
        return passPhrase;
    }

    public void setPassPhrase(String passPhrase) {
        this.passPhrase = passPhrase;
    }

    public int getMemoryRetention() {
        return memoryRetention;
    }

    public void setMemoryRetention(int memoryRetention) {
        this.memoryRetention = memoryRetention;
    }

    public String getPlaceImage() {
        return placeImage;
    }

    public void setPlaceImage(String placeImage) {
        this.placeImage = placeImage;
    }

    public int getProjectId() {
        return projectId;
    }

    public void setProjectId(int projectId) {
        this.projectId = projectId;
    }

    public boolean isLastSelected() {
        return lastSelected;
    }

    public void setLastSelected(boolean lastSelected) {
        this.lastSelected = lastSelected;
    }

    public Place(final int placeId, @NonNull final String placeName, final String passPhrase, final int memoryRetention, final String placeImage, final int projectId) {
        this.placeId = placeId;
        this.placeName = placeName;
        this.passPhrase = passPhrase;
        this.memoryRetention = memoryRetention;
        this.placeImage = placeImage;
        this.projectId = projectId;
    }

    protected Place(Parcel in) {
        placeId = in.readInt();
        placeName = in.readString();
        passPhrase = in.readString();
        memoryRetention = in.readInt();
        placeImage = in.readString();
        lastSelected = in.readInt()==1;
        projectId = in.readInt();
    }

    public static final Creator<Place> CREATOR = new Creator<Place>() {
        @Override
        public Place createFromParcel(Parcel in) {
            return new Place(in);
        }

        @Override
        public Place[] newArray(int size) {
            return new Place[size];
        }
    };


    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(final Parcel dest, final int flags) {
        dest.writeInt(placeId);
        dest.writeString(placeName);
        dest.writeString(passPhrase);
        dest.writeInt(memoryRetention);
        dest.writeString(placeImage);
        dest.writeInt(lastSelected?1:0);
        dest.writeInt(projectId);
    }

    @NonNull
    @Override
    public String toString() {
        return "Place{" +
                "PlaceId='" + placeId +
                ", PlaceName=" + placeName +
                ", PassPhrase=" + passPhrase +
                ", MemoryRetention='" + memoryRetention +
                ", placeImage='" + placeImage +
                ", lastSelected='" + lastSelected +
                ", ProjectId='" + projectId +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof Place) {
            return placeId == ((Place) obj).placeId;
        } else if (obj instanceof Integer) {
            return placeId == (Integer) obj;
        }
        return super.equals(obj);
    }

    @Override
    public int hashCode() {
        int result = placeId;
        result = 31 * result + placeName.hashCode();
        result = 31 * result + passPhrase.hashCode();
        result = 31 * result + memoryRetention;
        result = 31 * result + projectId;
        return result;
    }
}
