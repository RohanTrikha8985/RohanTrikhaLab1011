// Rohan Trikha N01608985
package rohan.trikha.n01608985.rt;

import static android.content.ContentValues.TAG; // Used for logging

// Import Android and Firebase components
import android.os.Bundle;
import android.text.InputFilter;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class RTNRFragment extends Fragment {

    // UI components
    private EditText courseNameEdt, courseDescEdt;
    private Button addBtn, deleteBtn;
    private RecyclerView courseRV;

    // Adapter and data list
    private CourseAdapter adapter;
    private ArrayList<CourseModal> courseModalArrayList;

    // Firebase reference
    private DatabaseReference courseRef;

    // Inflate the fragment layout and initialize components
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_r_t_n_r, container, false);

        // Link UI elements with layout IDs
        courseNameEdt = view.findViewById(R.id.rohEdtCourseName);
        courseNameEdt.setFilters(new InputFilter[]{new InputFilter.AllCaps()}); // Force input to be uppercase
        courseDescEdt = view.findViewById(R.id.rohEdtCourseDescription);
        addBtn = view.findViewById(R.id.rohBtnAdd);
        deleteBtn = view.findViewById(R.id.rohDelete);
        courseRV = view.findViewById(R.id.rohRVCourses);

        // Initialize the list and get a reference to the Firebase "Courses" node
        courseModalArrayList = new ArrayList<>();
        courseRef = FirebaseDatabase.getInstance().getReference(getString(R.string.courses));

        buildRecyclerView(); // Set up the RecyclerView

        // Add button logic
        addBtn.setOnClickListener(v -> {
            String course_name = courseNameEdt.getText().toString();
            String course_desc = courseDescEdt.getText().toString();

            // Validation checks for name and description
            if (course_name.isEmpty()) {
                courseNameEdt.setError(getString(R.string.please_enter_course_name));
                return;
            }
            if (!course_name.matches(getString(R.string.course_name_regex))) {
                courseNameEdt.setError(getString(R.string.invalid_course_name));
                return;
            }
            if (course_desc.isEmpty()) {
                courseDescEdt.setError(getString(R.string.please_enter_course_description));
                return;
            }

            // Generate new unique key
            DatabaseReference newRef = courseRef.push(); // Keep key in var in order to have same key on hand
            String courseId = newRef.getKey(); // Store key for the course as the ID for the course as well

            CourseModal newCourse = new CourseModal(course_name, course_desc, courseId);
            newRef.setValue(newCourse); // Add the course to the "Courses" node with the same key as the course ID

            // Update local list and UI
            courseModalArrayList.add(newCourse);
            adapter.notifyItemInserted(courseModalArrayList.size() - 1); // Notify adapter that a new item was added at the last index (size - 1)

            // Clear the input fields
            courseNameEdt.setText("");
            courseDescEdt.setText("");
        });

        // Delete button logic
        deleteBtn.setOnClickListener(v -> {
            if (courseModalArrayList.isEmpty()) {
                // Show toast if there's nothing to delete
                Toast.makeText(getContext(), R.string.no_data_to_delete, Toast.LENGTH_SHORT).show();
                return;
            }
            // Clear data in Firebase and in the local list
            courseRef.setValue(null);
            courseModalArrayList.clear();
            adapter.notifyDataSetChanged(); // Notify adapter to refresh UI
        });

        // Realtime listener to keep data in sync with Firebase
        courseRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                courseModalArrayList.clear(); // Clear current list to avoid duplication
                for (DataSnapshot childSnapShot : snapshot.getChildren()) {
                    CourseModal course = childSnapShot.getValue(CourseModal.class);
                    if (course != null) {
                        course.setId(childSnapShot.getKey());
                        courseModalArrayList.add(course); // Add each course from DB to local list
                    }
                }
                adapter.notifyDataSetChanged(); // Refresh RecyclerView
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Handle read failure
                Toast.makeText(getContext(), R.string.failed_to_read_data, Toast.LENGTH_SHORT).show();
                Log.w(TAG, getString(R.string.failed_to_read_value), error.toException());
            }
        });

        return view; // Return the fully set-up view
    }

    // Configure the RecyclerView and its adapter
    private void buildRecyclerView() {
        adapter = new CourseAdapter(courseModalArrayList, getContext(), courseRef); // Set up adapter with data and context
        LinearLayoutManager manager = new LinearLayoutManager(getContext()); // Linear layout for vertical scrolling
        courseRV.setHasFixedSize(true); // Optimizes performance when size doesn't change
        courseRV.setLayoutManager(manager); // Attach layout manager
        courseRV.setAdapter(adapter); // Attach adapter
    }
}
