    // Rohan Trikha N01608985
    package rohan.trikha.n01608985.rt;
    import android.content.Context;
    import android.view.LayoutInflater;
    import android.view.View;
    import android.view.ViewGroup;
    import android.widget.TextView;

    import androidx.annotation.NonNull;
    import androidx.recyclerview.widget.RecyclerView;

    import com.google.firebase.database.DatabaseReference;

    import java.util.ArrayList;

    public class CourseAdapter extends RecyclerView.Adapter<CourseAdapter.ViewHolder> {

        // creating a variable for array list and context.
        private ArrayList<CourseModal> courseModalArrayList;
        private Context context;
        private DatabaseReference courseRef;

        // creating a constructor for our variables.
        public CourseAdapter(ArrayList<CourseModal> courseModalArrayList, Context context, DatabaseReference courseRef) {
            this.courseModalArrayList = courseModalArrayList;
            this.context = context;
            this.courseRef = courseRef;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            // below line is to inflate our layout.
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.course_rv_item, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            // setting data to our views of recycler view.
            CourseModal modal = courseModalArrayList.get(position);

            holder.itemView.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View view) {
                    int current_pos = holder.getBindingAdapterPosition(); // Gets position of item in the list
                    if (current_pos != RecyclerView.NO_POSITION) { // If the position is valid
                        CourseModal course = courseModalArrayList.get(current_pos); // Retrieve the course data about that item at that position
                        String nodeId = course.getId(); // Get the course id of that item
                        if (nodeId != null) { // If the id exists
                            courseRef.child(nodeId).removeValue(); // Remove the child node
                            courseModalArrayList.remove(current_pos); // Remove cell from recycler view
                            notifyItemRemoved(current_pos);
                        }
                        return true;
                    }
                    return false;
                }
            });

            holder.courseNameTV.setText(modal.getCourseName());
            holder.courseDescTV.setText(modal.getCourseDesc());
        }

        @Override
        public int getItemCount() {
            // returning the size of array list.
            return courseModalArrayList.size();
        }

        public class ViewHolder extends RecyclerView.ViewHolder {

            // creating variables for our views.
            private TextView courseNameTV, courseDescTV;

            public ViewHolder(@NonNull View itemView) {
                super(itemView);

                // initializing our views with their ids.
                courseNameTV = itemView.findViewById(R.id.rohTVCourseName);
                courseDescTV = itemView.findViewById(R.id.rohTVCourseDescription);
            }
        }
    }
