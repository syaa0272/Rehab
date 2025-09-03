package myRehab.RehabTrack.y2024v1;

import android.os.Parcel;
import android.os.Parcelable;

public class UserData implements Parcelable {

    private String name;
    private String email;
    private String phoneNumber;
    private String password;
    private String address;
    private String gender;
    private String selectedClinician;
    private String condition;
    private String bookingDate;
    private String bookingTime;
    private String targetDistance;
    private String bookingMethod;
    private String selectedBorgscaleB4;
    private int spo2before;
    private int hrbefore;
    private String passport;
    private String username;
    private String height;
    private String weight;
    private String age;

    // Constructor
    public UserData(String name, String email, String phoneNumber, String password, String address, String gender,
                    String selectedClinician, String condition, String bookingDate, String bookingTime, String targetDistance,
                    String bookingMethod, String selectedBorgscaleB4, int spo2before, int hrbefore, String passport,
                    String username, String height, String weight, String age) {
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.password = password;
        this.address = address;
        this.gender = gender;
        this.selectedClinician = selectedClinician;
        this.condition = condition;
        this.bookingDate = bookingDate;
        this.bookingTime = bookingTime;
        this.targetDistance = targetDistance;
        this.bookingMethod = bookingMethod;
        this.selectedBorgscaleB4 = selectedBorgscaleB4;
        this.spo2before = spo2before;
        this.hrbefore = hrbefore;
        this.passport = passport;
        this.username = username;
        this.height = height;
        this.weight = weight;
        this.age = age;
    }

    // Getters and Setters for all fields
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getSelectedClinician() {
        return selectedClinician;
    }

    public void setSelectedClinician(String selectedClinician) {
        this.selectedClinician = selectedClinician;
    }

    public String getCondition() {
        return condition;
    }

    public void setCondition(String condition) {
        this.condition = condition;
    }

    public String getBookingDate() {
        return bookingDate;
    }

    public void setBookingDate(String bookingDate) {
        this.bookingDate = bookingDate;
    }

    public String getBookingTime() {
        return bookingTime;
    }

    public void setBookingTime(String bookingTime) {
        this.bookingTime = bookingTime;
    }

    public String getTargetDistance() {
        return targetDistance;
    }

    public void setTargetDistance(String targetDistance) {
        this.targetDistance = targetDistance;
    }

    public String getBookingMethod() {
        return bookingMethod;
    }

    public void setBookingMethod(String bookingMethod) {
        this.bookingMethod = bookingMethod;
    }

    public String getSelectedBorgscaleB4() {
        return selectedBorgscaleB4;
    }

    public void setSelectedBorgscaleB4(String selectedBorgscaleB4) {
        this.selectedBorgscaleB4 = selectedBorgscaleB4;
    }

    public int getSpo2before() {
        return spo2before;
    }

    public void setSpo2before(int spo2before) {
        this.spo2before = spo2before;
    }

    public int getHrbefore() {
        return hrbefore;
    }

    public void setHrbefore(int hrbefore) {
        this.hrbefore = hrbefore;
    }

    public String getPassport() {
        return passport;
    }

    public void setPassport(String passport) {
        this.passport = passport;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getHeight() {
        return height;
    }

    public void setHeight(String height) {
        this.height = height;
    }

    public String getWeight() {
        return weight;
    }

    public void setWeight(String weight) {
        this.weight = weight;
    }

    public String getAge() {
        return age;
    }

    public void setAge(String age) {
        this.age = age;
    }

    // Parcelable implementation

    protected UserData(Parcel in) {
        name = in.readString();
        email = in.readString();
        phoneNumber = in.readString();
        password = in.readString();
        address = in.readString();
        gender = in.readString();
        selectedClinician = in.readString();
        condition = in.readString();
        bookingDate = in.readString();
        bookingTime = in.readString();
        targetDistance = in.readString();
        bookingMethod = in.readString();
        selectedBorgscaleB4 = in.readString();
        spo2before = in.readInt();
        hrbefore = in.readInt();
        passport = in.readString();
        username = in.readString();
        height = in.readString();
        weight = in.readString();
        age = in.readString();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(name);
        dest.writeString(email);
        dest.writeString(phoneNumber);
        dest.writeString(password);
        dest.writeString(address);
        dest.writeString(gender);
        dest.writeString(selectedClinician);
        dest.writeString(condition);
        dest.writeString(bookingDate);
        dest.writeString(bookingTime);
        dest.writeString(targetDistance);
        dest.writeString(bookingMethod);
        dest.writeString(selectedBorgscaleB4);
        dest.writeInt(spo2before);
        dest.writeInt(hrbefore);
        dest.writeString(passport);
        dest.writeString(username);
        dest.writeString(height);
        dest.writeString(weight);
        dest.writeString(age);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<UserData> CREATOR = new Creator<UserData>() {
        @Override
        public UserData createFromParcel(Parcel in) {
            return new UserData(in);
        }

        @Override
        public UserData[] newArray(int size) {
            return new UserData[size];
        }
    };
}
