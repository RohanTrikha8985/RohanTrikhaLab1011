package rohan.trikha.n01608985.rt;

import static android.content.ContentValues.TAG;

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
    private EditText courseNameEdt, courseDescEdt;
    private Button addBtn, deleteBtn;
    private RecyclerView courseRV;

    private CourseAdapter adapter;
    private ArrayList<CourseModal> courseModalArrayList;
    private DatabaseReference courseRef;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_r_t_n_r, container, false);

        courseNameEdt = view.findViewById(R.id.rohEdtCourseName);
        courseNameEdt.setFilters(new InputFilter[]{new InputFilter.AllCaps()});
        courseDescEdt = view.findViewById(R.id.rohEdtCourseDescription);
        addBtn = view.findViewById(R.id.rohBtnAdd);
        deleteBtn = view.findViewById(R.id.rohDelete);
        courseRV = view.findViewById(R.id.rohRVCourses);

        courseModalArrayList = new ArrayList<>();
        courseRef = FirebaseDatabase.getInstance().getReference("Courses");

        buildRecyclerView();

        addBtn.setOnClickListener(v -> {
            String course_name = courseNameEdt.getText().toString();
            String course_desc = courseDescEdt.getText().toString();

            if (course_name.isEmpty()) {
                courseNameEdt.setError("Please enter course name");
                return;
            }
            if (!course_name.matches("^[A-Z]{4}-\\d{3}$")) {
                courseNameEdt.setError("Invalid course name");
                return;
            }
            if (course_desc.isEmpty()) {
                courseDescEdt.setError("Please enter course description");
                return;
            }

            // Generate new unique key
            DatabaseReference newRef = courseRef.push();
            String courseId = newRef.getKey();

            CourseModal newCourse = new CourseModal(course_name, course_desc, courseId);
            newRef.setValue(newCourse);

            // Update local list and UI
            courseModalArrayList.add(newCourse);
            adapter.notifyItemInserted(courseModalArrayList.size() - 1);

            courseNameEdt.setText("");
            courseDescEdt.setText("");
        });

        deleteBtn.setOnClickListener(v -> {
            if (courseModalArrayList.isEmpty()) {
                Toast.makeText(getContext(), "No data to delete", Toast.LENGTH_SHORT).show();
                return;
            }
            courseRef.setValue(null);
            courseModalArrayList.clear();
            adapter.notifyDataSetChanged();
        });

        courseRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                courseModalArrayList.clear();
                for (DataSnapshot childSnapShot : snapshot.getChildren()) {
                    CourseModal course = childSnapShot.getValue(CourseModal.class);
                    if (course != null) {
                        courseModalArrayList.add(course);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Failed to read data", Toast.LENGTH_SHORT).show();
                Log.w(TAG, "Failed to read value.", error.toException());
            }
        });

        return view;
    }

    private void buildRecyclerView() {
        adapter = new CourseAdapter(courseModalArrayList, getContext(), courseRef);

        LinearLayoutManager manager = new LinearLayoutManager(getContext());
        courseRV.setHasFixedSize(true);
        courseRV.setLayoutManager(manager);
        courseRV.setAdapter(adapter);
    }
}
