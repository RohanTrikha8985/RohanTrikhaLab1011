// Rohan Trikha N01608985
package rohan.trikha.n01608985.rt;

import static android.content.ContentValues.TAG;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.text.InputFilter;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.lang.reflect.Type;
import java.util.ArrayList;

public class RTNRFragment extends Fragment {
    // creating variables for our ui components.
    private EditText courseNameEdt, courseDescEdt;
    private Button addBtn, saveBtn, deleteBtn;
    private RecyclerView courseRV;

    // variable for our adapter class and array list
    private CourseAdapter adapter;
    private ArrayList<CourseModal> courseModalArrayList;
    DatabaseReference courseName,courseDesc;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_r_t_n_r, container, false);

        // initializing our variables.
        courseNameEdt = view.findViewById(R.id.rohEdtCourseName);
        courseNameEdt.setFilters(new InputFilter[]{new InputFilter.AllCaps()}); // Set characters typed to auto caps
        courseDescEdt = view.findViewById(R.id.rohEdtCourseDescription);
        addBtn = view.findViewById(R.id.rohBtnAdd);
        deleteBtn = view.findViewById(R.id.rohDelete);
        courseRV = view.findViewById(R.id.rohRVCourses);

        courseModalArrayList = new ArrayList<>();

        // calling method to build
        // recycler view.
        buildRecyclerView();

        // on click listener for adding data to array list.
        addBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String course_name = courseNameEdt.getText().toString();
                String course_desc = courseDescEdt.getText().toString();

                if (course_name.isEmpty()) {
                    courseNameEdt.setError("Please enter course name");
                } else if (!course_name.matches("^[A-Z]{4}-\\d{3}$")) {
                    courseNameEdt.setError("Invalid course name");
                }

                if (course_desc.isEmpty()) {
                    courseDescEdt.setError("Please enter course description");
                }


                if ((!course_name.isEmpty()) && (!course_desc.isEmpty()) && (course_name.matches("^[A-Z]{4}-\\d{3}$"))) {
                    // below line is use to add data to array list.
                    courseModalArrayList.add(new CourseModal(courseNameEdt.getText().toString(), courseDescEdt.getText().toString()));
                    // notifying adapter when new data added.
                    adapter.notifyItemInserted(courseModalArrayList.size());

                    CourseItem item = new CourseItem(course_name,course_desc);

                    DatabaseReference courseRef = FirebaseDatabase.getInstance()
                            .getReference("Courses");
                    courseRef.push().setValue(item);

                    courseNameEdt.setText("");
                    courseDescEdt.setText("");


                }
            }
        });
        // Read from the database

        DatabaseReference courseRef = FirebaseDatabase.getInstance()
                .getReference("Courses");


        courseRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                // This method is called once with the initial value and again
                // whenever data at this location is updated.
                courseModalArrayList.clear();
                for (DataSnapshot childSnapShot : dataSnapshot.getChildren()) {
                    CourseItem courseItem = childSnapShot.getValue(CourseItem.class);
                    if (courseItem != null) {
                        courseModalArrayList.add(new CourseModal(courseItem.courseName, courseItem.courseDesc));
                        adapter.notifyItemInserted(courseModalArrayList.size());
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(DatabaseError error) {
                // Failed to read value
                Toast.makeText(getContext(),"Failed to read",Toast.LENGTH_SHORT).show();
                Log.w(TAG, "Failed to read value.", error.toException());
            }
        });
        return view;
    }



    private void buildRecyclerView() {
        // initializing our adapter class.
        adapter = new CourseAdapter(courseModalArrayList, getContext());

        // adding layout manager to our recycler view.
        LinearLayoutManager manager = new LinearLayoutManager(getContext());
        courseRV.setHasFixedSize(true);

        // setting layout manager to our recycler view.
        courseRV.setLayoutManager(manager);

        // setting adapter to our recycler view.
        courseRV.setAdapter(adapter);
    }


}

