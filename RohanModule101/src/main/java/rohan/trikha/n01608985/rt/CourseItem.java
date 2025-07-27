package rohan.trikha.n01608985.rt;

public class CourseItem {

    public String courseName;
    public String courseDesc;

    public CourseItem(){}

    public CourseItem(String courseName, String courseDesc) {
        this.courseDesc = courseDesc;
        this.courseName = courseName;
    }

    public String getCourseName() {
        return courseName;
    }

    public String getCourseDesc() {
        return courseDesc;
    }
}
