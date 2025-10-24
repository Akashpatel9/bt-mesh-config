package no.nordicsemi.android.mesh;

import static androidx.room.ForeignKey.CASCADE;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;
import androidx.room.TypeConverters;

import com.google.gson.annotations.Expose;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Class definitions for creating scenes in a mesh network
 */
@Entity(tableName = "schedule",
        foreignKeys = @ForeignKey(entity = MeshNetwork.class,
                parentColumns = "mesh_uuid",
                childColumns = "mesh_uuid",
                onUpdate = CASCADE, onDelete = CASCADE),
        indices = @Index("mesh_uuid"))
public class Schedule implements Parcelable {
    @ColumnInfo(name = "mesh_uuid")
    @Expose
    private final String meshUuid;

    @PrimaryKey
    @ColumnInfo(name = "number")
    @Expose
    private int number;

    @ColumnInfo(name = "name")
    @Expose
    private String name = "Schedule";//"nRF Schedule";

    @TypeConverters(MeshTypeConverters.class)
    @Expose
    protected List<Integer> addresses = new ArrayList<>();

    @ColumnInfo(name = "time")
    @Expose
    private String time = "";//"06:00 AM";

    @ColumnInfo(name = "repeat")
    @Expose
    private int isRepeat;

    @ColumnInfo(name = "repeat_days")
    @Expose
    private String repeatDays = "";//"01010000"; SMTWTFS

    @ColumnInfo(name = "is_applied")
    @Expose
    private int isApplied;

    public Schedule(final int number, @NonNull final String meshUuid, final int isApplied) {
        this.number = number;
        this.meshUuid = meshUuid;
        this.isApplied = isApplied;
    }

    @Ignore
    public Schedule(final int number, @NonNull final String name, @NonNull final String meshUuid, final int isApplied) {
        this.meshUuid = meshUuid;
        this.number = number;
        this.name = name;
        this.isApplied = isApplied;
    }

    protected Schedule(Parcel in) {
        meshUuid = in.readString();
        number = in.readInt();
        name = in.readString();
        time = in.readString();
        isRepeat = in.readInt();
        repeatDays = in.readString();
        isApplied = in.readInt();
    }

    public static final Creator<Schedule> CREATOR = new Creator<Schedule>() {
        @Override
        public Schedule createFromParcel(Parcel in) {
            return new Schedule(in);
        }

        @Override
        public Schedule[] newArray(int size) {
            return new Schedule[size];
        }
    };

    public String getMeshUuid() {
        return meshUuid;
    }

    /**
     * Friendly name of the scene
     *
     * @return name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets a friendly name to a scene
     *
     * @param name friendly name
     */
    public void setName(final String name) {
        this.name = name;
    }

    public int getNumber() {
        return number;
    }

    public void setNumber(final int number) {
        this.number = number;
    }

    /**
     * Returns the address of the scene
     *
     * @return 2 byte address
     */
    public List<Integer> getAddresses() {
        return Collections.unmodifiableList(addresses);
    }

    /**
     * Sets addresses for this group
     *
     * @param addresses list of addresses
     */
    public void setAddresses(final List<Integer> addresses) {
        this.addresses.clear();
        this.addresses.addAll(addresses);
    }

    public int getIsApplied() {
        return isApplied;
    }

    public void setIsApplied(int isApplied) {
        this.isApplied = isApplied;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getRepeatDays() {
        return repeatDays;
    }

    public void setRepeatDays(String repeatDays) {
        this.repeatDays = repeatDays;
    }

    public int getIsRepeat() {
        return isRepeat;
    }

    public void setIsRepeat(int isRepeat) {
        this.isRepeat = isRepeat;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(final Parcel dest, final int flags) {
        dest.writeString(meshUuid);
        dest.writeInt(number);
        dest.writeString(name);
        dest.writeString(time);
        dest.writeInt(isRepeat);
        dest.writeString(repeatDays);
        dest.writeInt(isApplied);
    }

    /**
     * Validates the excene number
     *
     * @param sceneNumber Scene number
     * @return true if is a valid or throws an IllegalArgument exception
     */
    public static boolean isValidSceneNumber(final int sceneNumber) {
        if (sceneNumber > 0x0000 && sceneNumber <= 0xFFFF) return true;
        throw new IllegalArgumentException("Scene number must range from 0x0001 to 0xFFFF!");
    }

    /**
     * Formats the scene number in to a 4 character hexadecimal String
     *
     * @param number Scene number
     * @param add0x  Sets "0x" as prefix if set to true or false otherwise
     */
    public static String formatSceneNumber(final int number, final boolean add0x) {
        return add0x ?
                "0x" + String.format(Locale.US, "%04X", number) :
                String.format(Locale.US, "%04X", number);
    }

    @Override
    public String toString() {
        return "Scene{" +
                "meshUuid='" + meshUuid + '\'' +
                ", name='" + name + '\'' +
                ", number=" + number +
                ", time=" + time +
                ", repeatDays=" + repeatDays +
                ", isApplied=" + isApplied +
                '}';
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        final Schedule scene = (Schedule) o;

        if (number != scene.number) return false;
        if (!meshUuid.equals(scene.meshUuid)) return false;
        if (!name.equals(scene.name)) return false;
        return true;
    }

    @Override
    public int hashCode() {
        int result = meshUuid.hashCode();
        result = 31 * result + name.hashCode();
        result = 31 * result + number;
        return result;
    }
}
