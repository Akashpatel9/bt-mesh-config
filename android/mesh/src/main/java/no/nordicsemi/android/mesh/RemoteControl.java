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
 * Class definitions for creating remotes config in a mesh network
 */
@Entity(tableName = "remote_control",
        foreignKeys = @ForeignKey(entity = MeshNetwork.class,
                parentColumns = "mesh_uuid",
                childColumns = "mesh_uuid",
                onUpdate = CASCADE, onDelete = CASCADE),
        primaryKeys = {"number", "controllerAddress", "controllerType", "controllerIndex"},
        indices = @Index("mesh_uuid"))
public class RemoteControl implements Parcelable {
    @NonNull
    @ColumnInfo(name = "mesh_uuid")
    @Expose
    private final String meshUuid;

    @NonNull
    @ColumnInfo(name = "name")
    @Expose
    private String name = "Remote";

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

    @ColumnInfo(name = "controllerIndex")
    @Expose
    private int controllerIndex = -1 ;

    public RemoteControl(@NonNull final String meshUuid,
                         @NonNull final int number,
                         @NonNull final String name,
                         @NonNull final String controllerName,
                         @NonNull final int controllerAddress,
                         @NonNull final String controllerType,
                         @NonNull final int controllerIndex
                        ) {
        this.meshUuid = meshUuid;
        this.number = number;
        this.name = name;
        this.controllerName = controllerName;
        this.controllerAddress = controllerAddress;
        this.controllerType = controllerType;
        this.controllerIndex = controllerIndex;
    }

    protected RemoteControl(Parcel in) {
        meshUuid = in.readString();
        number = in.readInt();
        name = in.readString();
        controllerName = in.readString();
        controllerAddress = in.readInt();
        controllerType = in.readString();
        controllerIndex = in.readInt();
    }

    public static final Creator<RemoteControl> CREATOR = new Creator<RemoteControl>() {
        @Override
        public RemoteControl createFromParcel(Parcel in) {
            return new RemoteControl(in);
        }

        @Override
        public RemoteControl[] newArray(int size) {
            return new RemoteControl[size];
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

    /**
     * Returns the address of the scene
     *
     * @return 2 byte address
     */
    public int getControllerAddress() {
        return controllerAddress;
    }

    /**
     * Sets address for this scene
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

    public int getControllerIndex() {
        return controllerIndex;
    }

    public void setControllerIndex(int controllerIndex) {
        this.controllerIndex = controllerIndex;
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
        dest.writeInt(controllerIndex);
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
        return "Remote{" +
                "meshUuid='" + meshUuid + '\'' +
                ", number=" + number +
                ", name='" + name + '\'' +
                ", controllerName=" + controllerName +
                ", controllerAddress=" + controllerAddress +
                ", controllerType=" + controllerType +
                ", controllerIndex=" + controllerIndex +
                '}';
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        final RemoteControl scene = (RemoteControl) o;

        if (number != scene.number) return false;
        if (!meshUuid.equals(scene.meshUuid)) return false;
        if (!name.equals(scene.name)) return false;
        return controllerAddress == scene.controllerAddress;
    }

}
