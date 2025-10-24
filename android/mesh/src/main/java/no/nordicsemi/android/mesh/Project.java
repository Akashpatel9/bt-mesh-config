package no.nordicsemi.android.mesh;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

@Entity(tableName = "projects",
        primaryKeys = {"projectId"})
public class Project implements Parcelable {
    private final static String TAG = Project.class.getSimpleName();

    @ColumnInfo(name = "projectId")
    @Expose
    public int projectId;

    @ColumnInfo(name = "projectName")
    @Expose
    @SerializedName("projectName")
    private String projectName = "Home";

    @ColumnInfo(name = "projectImage")
    @Expose
    public String projectImage;

    @ColumnInfo(name = "last_selected")
    @Expose
    boolean lastSelected;

    public int getProjectId() {
        return projectId;
    }

    public void setProjectId(int projectId) {
        this.projectId = projectId;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getProjectImage() {
        return projectImage;
    }

    public void setProjectImage(String projectImage) {
        this.projectImage = projectImage;
    }

    public boolean isLastSelected() {
        return lastSelected;
    }

    public void setLastSelected(boolean lastSelected) {
        this.lastSelected = lastSelected;
    }

    public Project(final int projectId, @NonNull final String projectName, final String projectImage) {
        this.projectId = projectId;
        this.projectName = projectName;
        this.projectImage = projectImage;
        this.lastSelected = false;
    }

    protected Project(Parcel in) {
        projectId = in.readInt();
        projectName = in.readString();
        projectImage = in.readString();
        lastSelected = in.readInt()==1;
    }

    public static final Creator<Project> CREATOR = new Creator<Project>() {
        @Override
        public Project createFromParcel(Parcel in) {
            return new Project(in);
        }

        @Override
        public Project[] newArray(int size) {
            return new Project[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(final Parcel dest, final int flags) {
        dest.writeInt(projectId);
        dest.writeString(projectName);
        dest.writeString(projectImage);
        dest.writeInt(lastSelected?1:0);
    }

    @NonNull
    @Override
    public String toString() {
        return "Project{" +
                "ProjectId='" + projectId +
                ", ProjectName='" + projectName +
                ", ProjectImage='" + projectImage +
                ", LastSelected='" + lastSelected +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof Project) {
            return projectId == ((Project) obj).projectId;
        } else if (obj instanceof Integer) {
            return projectId == (Integer) obj;
        }
        return super.equals(obj);
    }

    @Override
    public int hashCode() {
        int result = projectId;
        result = 31 * result + projectName.hashCode();
        return result;
    }
}
