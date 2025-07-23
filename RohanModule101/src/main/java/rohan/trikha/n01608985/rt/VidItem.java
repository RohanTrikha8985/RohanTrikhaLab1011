// Rohan Trikha N01608985
package rohan.trikha.n01608985.rt;

/*
    Declare and define specific attributes for each video item in recycler view
 */
public class VidItem {
    String title;
    int imageResId;
    String videoUrl;

    public VidItem(String title, int imageResId, String videoUrl) {
        this.title = title;
        this.imageResId = imageResId;
        this.videoUrl = videoUrl;
    }
}
