package rohan.trikha.n01608985.rt;

public class CourseModal {
    private String id;
    private String courseName;
    private String courseDesc;

    // Default constructor for Firebase
    public CourseModal() {}

    public CourseModal(String courseName, String courseDesc, String id) {
        this.id = id;
        this.courseName = courseName;
        this.courseDesc = courseDesc;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public String getCourseDesc() { return courseDesc; }
    public void setCourseDesc(String courseDesc) { this.courseDesc = courseDesc; }
}
