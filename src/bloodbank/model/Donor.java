package bloodbank.model;

/**
 * Represents a single blood donor.
 */
public class Donor {

    private int donorId;
    private String name;
    private int age;
    private String contact;
    private String bloodGroup;
    private String city;
    private String availability;

    public Donor(int donorId, String name, int age, String contact,
                 String bloodGroup, String city, String availability) {
        this.donorId = donorId;
        this.name = name;
        this.age = age;
        this.contact = contact;
        this.bloodGroup = bloodGroup;
        this.city = city;
        this.availability = availability;
    }

    public int getDonorId() {
        return donorId;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getContact() {
        return contact;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public String getCity() {
        return city;
    }

    public String getAvailability() {
        return availability;
    }
}
