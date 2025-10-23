package com.example.lab7

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.* // Dùng các thành phần Material 2 cũ như TopAppBar, TextField.
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lab7.ui.theme.Lab7Theme // Đã đổi package theme
import com.example.lab7.ui.theme.greenColor // Đã đổi package theme
import com.google.firebase.firestore.FirebaseFirestore

class UpdateCourse : ComponentActivity() {
    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Lab7Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Scaffold(
                        // Sử dụng Material 2 TopAppBar vì bạn import androidx.compose.material.*
                        topBar = {
                            TopAppBar(
                                backgroundColor = greenColor,
                                title = {
                                    Text(
                                        text = "Update Course Details", // Đổi tên cho dễ nhận biết
                                        modifier = Modifier.fillMaxWidth(),
                                        textAlign = TextAlign.Center,
                                        color = Color.White
                                    )
                                })
                        }
                    ) { innerPadding ->
                        // ⭐️ SỬA LỖI BỐ CỤC: Bao bọc nội dung trong Column và áp dụng innerPadding
                        Column(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
                            // Text này chỉ là tiêu đề, nên đặt ở trên cùng (có thể xóa nếu không cần)
                            Text(
                                modifier = Modifier.padding(16.dp),
                                text = "Cập nhật dữ liệu khóa học.",
                                color = Color.Gray
                            )
                            firebaseUI(
                                LocalContext.current,
                                intent.getStringExtra("courseName"),
                                intent.getStringExtra("courseDuration"),
                                intent.getStringExtra("courseDescription"),
                                intent.getStringExtra("courseID")
                            )
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun firebaseUI(
        context: Context,
        name: String?,
        duration: String?,
        description: String?,
        courseID: String?
    ) {
        // Khởi tạo State với giá trị nhận từ Intent
        val courseName = remember { mutableStateOf(name ?: "") }
        val courseDuration = remember { mutableStateOf(duration ?: "") }
        val courseDescription = remember { mutableStateOf(description ?: "") }

        Column(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth()
                .background(Color.White)
                .padding(16.dp), // Thêm padding chung
            verticalArrangement = Arrangement.Top, // Sửa thành Top để nội dung không bị đẩy vào giữa quá mức
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Sử dụng TextField của Material 2 (vì bạn import androidx.compose.material.*)
            TextField(
                value = courseName.value,
                onValueChange = { courseName.value = it },
                placeholder = { Text(text = "Enter your course name") },
                modifier = Modifier.padding(vertical = 8.dp).fillMaxWidth(),
                textStyle = TextStyle(color = Color.Black, fontSize = 15.sp),
                singleLine = true,
                label = { Text("Course Name") }
            )

            TextField(
                value = courseDuration.value,
                onValueChange = { courseDuration.value = it },
                placeholder = { Text(text = "Enter your course duration") },
                modifier = Modifier.padding(vertical = 8.dp).fillMaxWidth(),
                textStyle = TextStyle(color = Color.Black, fontSize = 15.sp),
                singleLine = true,
                label = { Text("Course Duration") }
            )

            TextField(
                value = courseDescription.value,
                onValueChange = { courseDescription.value = it },
                placeholder = { Text(text = "Enter your course description") },
                modifier = Modifier.padding(vertical = 8.dp).fillMaxWidth(),
                textStyle = TextStyle(color = Color.Black, fontSize = 15.sp),
                singleLine = true,
                label = { Text("Course Description") }
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Dùng Button của Material 3 để thống nhất
            Button(
                onClick = {
                    if (TextUtils.isEmpty(courseName.value)) {
                        Toast.makeText(context, "Please enter course name", Toast.LENGTH_SHORT).show()
                    } else if (TextUtils.isEmpty(courseDuration.value)) {
                        Toast.makeText(context, "Please enter course Duration", Toast.LENGTH_SHORT).show()
                    } else if (TextUtils.isEmpty(courseDescription.value)) {
                        Toast.makeText(context, "Please enter course description", Toast.LENGTH_SHORT).show()
                    } else {
                        updateDataToFirebase(
                            courseID,
                            courseName.value,
                            courseDuration.value,
                            courseDescription.value,
                            context
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text(text = "Update Data", modifier = Modifier.padding(8.dp))
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }

    private fun updateDataToFirebase(
        courseID: String?,
        name: String?,
        duration: String?,
        description: String?,
        context: Context
    ) {
        if (courseID.isNullOrEmpty()) {
            Toast.makeText(context, "Lỗi: Không tìm thấy Course ID để cập nhật.", Toast.LENGTH_LONG).show()
            return
        }

        // ⭐️ SỬA LỖI NGHIÊM TRỌNG: Tạo HashMap chứa các trường cần cập nhật
        val updatedData = hashMapOf(
            "courseName" to name,
            "courseDuration" to duration,
            "courseDescription" to description
        )

        val db = FirebaseFirestore.getInstance()

        // ⭐️ SỬA LỖI: Sử dụng .update() thay vì .set() để chỉ thay đổi các trường được chỉ định, tránh ghi đè sai dữ liệu.
        db.collection("Courses").document(courseID).update(updatedData as Map<String, Any>)
            .addOnSuccessListener {
                Toast.makeText(context, "Course Updated successfully!", Toast.LENGTH_SHORT).show()
                // Điều hướng về CourseDetailsActivity
                context.startActivity(Intent(context, CourseDetailsActivity::class.java))

            }.addOnFailureListener {
                Toast.makeText(context, "Fail to update course : " + it.message, Toast.LENGTH_SHORT)
                    .show()
            }
    }
}