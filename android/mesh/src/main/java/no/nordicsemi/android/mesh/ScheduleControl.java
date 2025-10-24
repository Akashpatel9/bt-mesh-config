package no.nordicsemi.android.mesh;

import static androidx.room.ForeignKey.CASCADE;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;

import com.google.gson.annotations.Expose;

import java.util.Locale;


/**
 * Class definitions for creating schedules in a mesh network
 */
@Entity(tableName = "schedule_control",
        foreignKeys = @ForeignKey(entity = MeshNetwork.class,
                parentColumns = "mesh_uuid",
                childColumns = "mesh_uuid",
                onUpdate = CASCADE, onDelete = CASCADE),
        primaryKeys = {"number", "controllerAddress", "controllerType"},
        indices = @Index("mesh_uuid"))
public class ScheduleControl implements Parcelable {
    @NonNull
    @ColumnInfo(name = "mesh_uuid")
    @Expose
    private final String meshUuid;

    @NonNull
    @ColumnInfo(name = "name")
    @Expose
    private String name = "Schedule";//"nRF Schedule";

    @NonNull
    @ColumnInfo(name = "number")
    @Expose
    private int number;

    // Node or Group Name
    @NonNull
    @ColumnInfo(name = "controllerName")
    @Expose
    private String controllerName ;

    // Node or Group Address
    @NonNull
    @ColumnInfo(name = "controllerAddress")
    @Expose
    protected int controllerAddress = 0;

    // Node or Group
    @NonNull
    @ColumnInfo(name = "controllerType")
    @Expose
    private String controllerType ;

    @ColumnInfo(name = "curtainPosition")
    @Expose
    private int curtainPosition = -1 ;

    public ScheduleControl(@NonNull final String meshUuid,
                           @NonNull final int number,
                           @NonNull final String name,
                           @NonNull final String controllerName,
                           @NonNull final int controllerAddress,
                           @NonNull final String controllerType,
                           @NonNull final int curtainPosition
    ) {
        this.meshUuid = meshUuid;
        this.number = number;
        this.name = name;
        this.controllerName = controllerName;
        this.controllerAddress = controllerAddress;
        this.controllerType = controllerType;
        this.curtainPosition = curtainPosition;
    }

    protected ScheduleControl(Parcel in) {
        meshUuid = in.readString();
        number = in.readInt();
        name = in.readString();
        controllerName = in.readString();
        controllerAddress = in.readInt();
        controllerType = in.readString();
        curtainPosition = in.readInt();
    }

    public static final Creator<ScheduleControl> CREATOR = new Creator<ScheduleControl>() {
        @Override
        public ScheduleControl createFromParcel(Parcel in) {
            return new ScheduleControl(in);
        }

        @Override
        public ScheduleControl[] newArray(int size) {
            return new ScheduleControl[size];
        }
    };

    public String getMeshUuid() {
        return meshUuid;
    }

    /**
     * Friendly name of the schedule
     *
     * @return name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets a friendly name to a schedule
     *
     * @param name friendly name
     */
    public void setName(final String name) {
        this.name = name;
    }

    /**
     * Returns the address of the schedule
     *
     * @return 2 byte address
     */
    public int getControllerAddress() {
        return controllerAddress;
    }

    /**
     * Sets address for this schedule
     *
     * @param address
     */
    public void setControllerAddress(final int address) {
        this.controllerAddress = address;
    }

    public int getNumber() {
        return number;
    }

    public void setNumber(final int number) {
        this.number = number;
    }

    public String getControllerType() {
        return controllerType;
    }

    public void setControllerType(String controllerType) {
        this.controllerType = controllerType;
    }

    public int getCurtainPosition() {
        return curtainPosition;
    }

    public void setCurtainPosition(int curtainPosition) {
        this.curtainPosition = curtainPosition;
    }

    @NonNull
    public String getControllerName() {
        return controllerName;
    }

    public void setControllerName(@NonNull String controllerName) {
        this.controllerName = controllerName;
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
        dest.writeString(controllerName);
        dest.writeInt(controllerAddress);
        dest.writeString(controllerType);
        dest.writeInt(curtainPosition);
    }

    /**
     * Validates the excene number
     *
     * @param scheduleNumber Schedule number
     * @return true if is a valid or throws an IllegalArgument exception
     */
    public static boolean isValidScheduleNumber(final int scheduleNumber) {
        if (scheduleNumber > 0x0000 && scheduleNumber <= 0xFFFF) return true;
        throw new IllegalArgumentException("Schedule number must range from 0x0001 to 0xFFFF!");
    }

    /**
     * Formats the schedule number in to a 4 character hexadecimal String
     *
     * @param number Schedule number
     * @param add0x  Sets "0x" as prefix if set to true or false otherwise
     */
    public static String formatScheduleNumber(final int number, final boolean add0x) {
        return add0x ?
                "0x" + String.format(Locale.US, "%04X", number) :
                String.format(Locale.US, "%04X", number);
    }

    @Override
    public int hashCode() {
        int result = meshUuid.hashCode();
        result = 31 * result + number;
        result = 31 * result + controllerAddress;
        result = 31 * result + controllerType.hashCode();
        return result;
    }

    @Override
    public String toString() {
        return "Schedule{" +
                "meshUuid='" + meshUuid + '\'' +
                ", number=" + number +
                ", name='" + name + '\'' +
                ", controllerName=" + controllerName +
                ", controllerAddress=" + controllerAddress +
                ", controllerType=" + controllerType +
                ", curtainPosition=" + curtainPosition +
                '}';
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        final ScheduleControl schedule = (ScheduleControl) o;

        if (number != schedule.number) return false;
        if (!meshUuid.equals(schedule.meshUuid)) return false;
        if (!name.equals(schedule.name)) return false;
        return controllerAddress == schedule.controllerAddress;
    }

}
