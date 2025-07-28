package rohan.trikha.n01608985.rt;

public class CourseItem {

    public String courseName;
    public String courseDesc;
    public String id;

    public CourseItem(){}

    public CourseItem(String courseName, String courseDesc, String id) {
        this.courseDesc = courseDesc;
        this.courseName = courseName;
        this.id = id;
    }

    public String getCourseName() {
        return courseName;
    }

    public String getCourseDesc() {
        return courseDesc;
    }

    public String getID() {
        return id;
    }
}
