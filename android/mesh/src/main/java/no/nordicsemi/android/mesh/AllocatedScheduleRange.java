package no.nordicsemi.android.mesh;

import android.os.Parcel;

import androidx.annotation.NonNull;
import androidx.room.Ignore;

import com.google.gson.annotations.Expose;

import java.util.ArrayList;
import java.util.List;

/**
 * Class definition for allocating group range for provisioners.
 */
@SuppressWarnings({"unused"})
public class AllocatedScheduleRange extends Range {

    @Expose
    private int firstSchedule;

    @Expose
    private int lastSchedule;

    @Override
    public final int getLowerBound() {
        return lowerBound;
    }

    @Override
    public final int getUpperBound() {
        return upperBound;
    }

    public List<Range> minus(final Range left, final Range right) {
        return null;
    }

    /**
     * Constructs {@link AllocatedScheduleRange} for provisioner
     *
     * @param firstSchedule high address of group range
     * @param lastSchedule  low address of group range
     */
    public AllocatedScheduleRange(final int firstSchedule, final int lastSchedule) {
        lowerBound = 0x0001;
        upperBound = 0xFFFF;
        if (firstSchedule < lowerBound || firstSchedule > upperBound)
            throw new IllegalArgumentException("firstScene value must range from 0x0000 to 0xFFFF");

        if (lastSchedule < lowerBound || lastSchedule > upperBound)
            throw new IllegalArgumentException("lastScene value must range from 0x0000 to 0xFFFF");

        /*if (firstScene > lastScene)
            throw new IllegalArgumentException("firstScene value must be lower than the lastScene value");*/

        this.firstSchedule = firstSchedule;
        this.lastSchedule = lastSchedule;
    }

    @Ignore
    AllocatedScheduleRange() {
    }

    protected AllocatedScheduleRange(Parcel in) {
        lowerBound = in.readInt();
        upperBound = in.readInt();
        firstSchedule = in.readInt();
        lastSchedule = in.readInt();
    }

    public static final Creator<AllocatedScheduleRange> CREATOR = new Creator<AllocatedScheduleRange>() {
        @Override
        public AllocatedScheduleRange createFromParcel(Parcel in) {
            return new AllocatedScheduleRange(in);
        }

        @Override
        public AllocatedScheduleRange[] newArray(int size) {
            return new AllocatedScheduleRange[size];
        }
    };

    /**
     * Returns the low address of the allocated group address
     *
     * @return low address
     */
    public int getLastSchedule() {
        return lastSchedule;
    }

    /**
     * Sets the low address of the allocated group address
     *
     * @param lastSchedule of the group range
     */
    public void setLastSchedule(final int lastSchedule) {
        this.lastSchedule = lastSchedule;
    }

    /**
     * Returns the high address of the allocated group range
     *
     * @return firstScene of the group range
     */
    public int getFirstSchedule() {
        return firstSchedule;
    }

    /**
     * Sets the high address of the group address
     *
     * @param firstSchedule of the group range
     */
    public void setFirstSchedule(final int firstSchedule) {
        this.firstSchedule = firstSchedule;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(final Parcel dest, final int flags) {
        dest.writeInt(lowerBound);
        dest.writeInt(upperBound);
        dest.writeInt(firstSchedule);
        dest.writeInt(lastSchedule);
    }

    @Override
    public int range() {
        return lastSchedule - firstSchedule;
    }

    @Override
    public boolean overlaps(@NonNull final Range otherRange) {
        if (otherRange instanceof AllocatedScheduleRange) {
            final AllocatedScheduleRange otherSceneRange = (AllocatedScheduleRange) otherRange;
            return overlaps(firstSchedule, lastSchedule, otherSceneRange.getFirstSchedule(), otherSceneRange.getLastSchedule());
        }
        return false;
    }

    /**
     * Subtracts a range from a list of ranges
     *
     * @param ranges ranges to be subtracted
     * @param other  {@link AllocatedScheduleRange} range
     * @return a resulting {@link AllocatedScheduleRange} or null otherwise
     */
    @NonNull
    public static List<AllocatedScheduleRange> minus(@NonNull final List<AllocatedScheduleRange> ranges, @NonNull final AllocatedScheduleRange other) {
        List<AllocatedScheduleRange> results = new ArrayList<>();
        for (AllocatedScheduleRange range : ranges) {
            results.addAll(range.minus(other));
            results = mergeScheduleRanges(results);
        }
        /*ranges.clear();
        ranges.addAll(results);*/
        return results;
    }

    /**
     * Deducts a range from another
     *
     * @param other right {@link AllocatedScheduleRange}
     * @return a resulting {@link AllocatedScheduleRange} or null otherwise
     */
    private List<AllocatedScheduleRange> minus(final AllocatedScheduleRange other) {
        final List<AllocatedScheduleRange> results = new ArrayList<>();
        // Left:   |------------|                    |-----------|                 |---------|
        //                  -                              -                            -
        // Right:      |-----------------|   or                     |---|   or        |----|
        //                  =                              =                            =
        // Result: |---|                             |-----------|                 |--|
        if (other.firstSchedule > firstSchedule) {
            final AllocatedScheduleRange leftSlice = new AllocatedScheduleRange(firstSchedule, (Math.min(lastSchedule, other.firstSchedule - 1)));
            results.add(leftSlice);
        }

        // Left:                |----------|             |-----------|                     |--------|
        //                         -                          -                             -
        // Right:      |----------------|           or       |----|          or     |---|
        //                         =                          =                             =
        // Result:                      |--|                      |--|                     |--------|
        if (other.lastSchedule < lastSchedule) {
            final AllocatedScheduleRange rightSlice = new AllocatedScheduleRange(Math.max(other.lastSchedule + 1, firstSchedule), lastSchedule);
            results.add(rightSlice);
        }
        return results;
    }

    @SuppressWarnings("EqualsWhichDoesntCheckParameterClass")
    @Override
    public boolean equals(final Object o) {
        final AllocatedScheduleRange range = (AllocatedScheduleRange) o;
        return firstSchedule == range.firstSchedule && lastSchedule == range.lastSchedule;
    }

    @Override
    public int hashCode() {
        int result = firstSchedule;
        result = 31 * result + lastSchedule;
        return result;
    }
}
