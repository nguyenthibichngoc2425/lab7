package com.example.lab7

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.TopAppBar // Import cho TopAppBar cũ
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lab7.ui.theme.Lab7Theme // Thay thế FirebaseprojectTheme bằng Lab7Theme
import com.example.lab7.ui.theme.greenColor // Cần import greenColor nếu nó là một custom color
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {

    @SuppressLint("UnrememberedMutableState")
    override fun onCreate(savedInstanceState: Bundle?) { // Sửa: Hàm onCreate chuẩn
        super.onCreate(savedInstanceState)
        setContent {
            // Thay thế FirebaseprojectTheme bằng Lab7Theme (theo tệp code bạn đã cung cấp)
            Lab7Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Cần phải định nghĩa hoặc import 'greenColor'
                    // Tôi giả định nó được định nghĩa trong com.example.lab7.ui.theme.greenColor
                    Scaffold(
                        topBar = {
                            TopAppBar(
                                backgroundColor = greenColor, // Sử dụng greenColor
                                title = {
                                    Text(
                                        text = "Add Course", // Đổi tên TopBar cho phù hợp chức năng
                                        modifier = Modifier.fillMaxWidth(),
                                        textAlign = TextAlign.Center,
                                        color = Color.White
                                    )
                                }
                            )
                        }
                    ) { innerPadding ->
                        Column(modifier = Modifier.padding(innerPadding)) {
                            Text(
                                // Thay thế nội dung bằng một mô tả ngắn cho chức năng thêm
                                text = "Thêm dữ liệu khóa học mới.",
                                modifier = Modifier.padding(16.dp),
                                color = Color.Gray
                            )
                            FirebaseUI(LocalContext.current)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FirebaseUI(context: Context) {
    // Không cần courseID trong remember vì Firestore sẽ tự sinh ID khi dùng .add()
    val courseName = remember { mutableStateOf("") }
    val courseDuration = remember { mutableStateOf("") }
    val courseDescription = remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .fillMaxWidth()
            .background(Color.White)
            .padding(16.dp), // Thêm padding chung cho dễ nhìn
        verticalArrangement = Arrangement.Top, // Sửa thành Top hoặc Center tùy ý, nhưng Top hợp lý hơn
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        TextField(
            value = courseName.value,
            onValueChange = { courseName.value = it },
            placeholder = { Text(text = "Enter your course name") },
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            textStyle = TextStyle(color = Color.Black, fontSize = 15.sp),
            singleLine = true,
            label = { Text("Course Name") } // Thêm Label cho trực quan
        )

        TextField(
            value = courseDuration.value,
            onValueChange = { courseDuration.value = it },
            placeholder = { Text(text = "Enter your course duration") },
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            textStyle = TextStyle(color = Color.Black, fontSize = 15.sp),
            singleLine = true,
            label = { Text("Course Duration") }
        )

        TextField(
            value = courseDescription.value,
            onValueChange = { courseDescription.value = it },
            placeholder = { Text(text = "Enter your course description") },
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            textStyle = TextStyle(color = Color.Black, fontSize = 15.sp),
            singleLine = true,
            label = { Text("Course Description") }
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                if (TextUtils.isEmpty(courseName.value)) {
                    Toast.makeText(context, "Please enter course name", Toast.LENGTH_SHORT).show()
                } else if (TextUtils.isEmpty(courseDuration.value)) {
                    Toast.makeText(context, "Please enter course Duration", Toast.LENGTH_SHORT).show()
                } else if (TextUtils.isEmpty(courseDescription.value)) {
                    Toast.makeText(context, "Please enter course description", Toast.LENGTH_SHORT).show()
                } else {
                    // Gọi hàm thêm dữ liệu
                    addDataToFirebase(
                        courseName.value,
                        courseDuration.value,
                        courseDescription.value,
                        context
                    )
                    // Xóa nội dung sau khi thêm thành công (Optional)
                    courseName.value = ""
                    courseDuration.value = ""
                    courseDescription.value = ""
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text(text = "Add Data")
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = {
                // Mở CourseDetailsActivity để xem danh sách
                context.startActivity(Intent(context, CourseDetailsActivity::class.java))
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                containerColor = Color.DarkGray // Đổi màu để phân biệt chức năng
            )
        ) {
            Text(text = "View Courses")
        }
    }
}


fun addDataToFirebase(
    courseName: String,
    courseDuration: String,
    courseDescription: String,
    context: Context
) {
    val db: FirebaseFirestore = FirebaseFirestore.getInstance()
    val dbCourses: CollectionReference = db.collection("Courses")

    // Tạo đối tượng Course (courseID sẽ là "" và bị @Exclude)
    val courses = Course(
        courseID = "", // Set mặc định là "", sẽ không được lưu nhờ @Exclude
        courseName = courseName,
        courseDuration = courseDuration,
        courseDescription = courseDescription
    )

    // Sử dụng .add() để thêm document mới và để Firestore tự sinh ID
    dbCourses.add(courses)
        .addOnSuccessListener {
            // Hiển thị toast thành công
            Toast.makeText(
                context, "Your Course has been added to Firebase Firestore",
                Toast.LENGTH_SHORT
            ).show()
        }
        .addOnFailureListener { e ->
            // Hiển thị toast thất bại
            Toast.makeText(context, "Fail to add course: ${e.message}", Toast.LENGTH_SHORT).show()
        }
}