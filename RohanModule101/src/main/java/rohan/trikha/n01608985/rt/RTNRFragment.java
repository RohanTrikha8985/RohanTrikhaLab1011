// Rohan Trikha N01608985
package rohan.trikha.n01608985.rt;

import android.content.SharedPreferences;
import android.os.Bundle;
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

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_r_t_n_r, container, false);

        // initializing our variables.
        courseNameEdt = view.findViewById(R.id.rohEdtCourseName);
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
                }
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

