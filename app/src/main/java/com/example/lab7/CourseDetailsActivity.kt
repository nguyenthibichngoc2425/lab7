package com.example.lab7

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.Card
import androidx.compose.material3.*
import androidx.compose.material3.TopAppBarDefaults.topAppBarColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lab7.ui.theme.Lab7Theme
import com.example.lab7.ui.theme.greenColor // Giả sử greenColor được định nghĩa ở đây
import com.google.firebase.firestore.FirebaseFirestore
import androidx.compose.runtime.LaunchedEffect


class CourseDetailsActivity : ComponentActivity() {
    @SuppressLint("UnrememberedMutableState")
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Lab7Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val courseList = remember { mutableStateListOf<Course>() }

                    Scaffold(
                        topBar = {
                            TopAppBar(
                                title = {
                                    Text(
                                        text = "Course List",
                                        modifier = Modifier.fillMaxWidth(),
                                        textAlign = TextAlign.Center,
                                        color = Color.White
                                    )
                                },
                                colors = topAppBarColors(
                                    containerColor = greenColor // Sử dụng greenColor
                                )
                            )
                        }
                    ) { innerPadding ->
                        // ⭐️ SỬA LỖI CHÍNH: Bao bọc nội dung Composable trong một Container và áp dụng innerPadding
                        Column(modifier = Modifier
                            .padding(innerPadding)
                            .fillMaxSize()
                        ) {
                            Text(
                                modifier = Modifier.padding(16.dp),
                                text = "Danh sách khóa học (Nhấn để cập nhật).",
                                color = Color.Gray
                            )

                            // Load dữ liệu
                            LoadFirebaseData(context = LocalContext.current, courseList = courseList)

                            // Hiển thị UI
                            FirebaseUI(LocalContext.current, courseList)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LoadFirebaseData(context: Context, courseList: SnapshotStateList<Course>) {
    // Chạy khi Composable được gắn lần đầu tiên (hoặc khi context thay đổi, mặc dù context thường là LocalContext.current)
    LaunchedEffect(Unit) {
        val db: FirebaseFirestore = FirebaseFirestore.getInstance()
        courseList.clear() // Đảm bảo list trống trước khi fetch

        db.collection("Courses").get()
            .addOnSuccessListener { queryDocumentSnapshots ->
                if (!queryDocumentSnapshots.isEmpty) {
                    val list = queryDocumentSnapshots.documents
                    for (d in list) {
                        val c: Course? = d.toObject(Course::class.java)
                        c?.courseID = d.id // Gán ID của Document vào courseID
                        c?.let { courseList.add(it) } // Thêm vào list
                    }
                } else {
                    Toast.makeText(context, "No data found in Database", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener {
                Toast.makeText(context, "Fail to get the data: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FirebaseUI(context: Context, courseList: SnapshotStateList<Course>) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .fillMaxWidth()
            .background(Color.White),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LazyColumn(modifier = Modifier.fillMaxWidth()) {
            itemsIndexed(courseList) { _, item -> // Dùng item trực tiếp
                // Sử dụng Card của Material3
                Card(
                    modifier = Modifier
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .fillMaxWidth()
                        .clickable { // Mở màn hình UpdateCourse
                            val i = Intent(context, UpdateCourse::class.java).apply {
                                putExtra("courseName", item.courseName)
                                putExtra("courseDuration", item.courseDuration)
                                putExtra("courseDescription", item.courseDescription)
                                putExtra("courseID", item.courseID)
                            }
                            context.startActivity(i)
                        },
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(12.dp)
                            .fillMaxWidth()
                    ) {
                        Text(
                            text = item.courseName ?: "No Name",
                            color = greenColor,
                            style = TextStyle(
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.courseDuration ?: "No Duration",
                            color = Color.Black,
                            style = TextStyle(fontSize = 15.sp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.courseDescription ?: "No Description",
                            color = Color.DarkGray,
                            style = TextStyle(fontSize = 14.sp)
                        )
                    }
                }
            }
        }

        // Hiển thị thông báo nếu danh sách rỗng
        if (courseList.isEmpty()) {
            Text("Không tìm thấy khóa học nào. Hãy thêm khóa học mới.", modifier = Modifier.padding(20.dp), color = Color.Gray)
        }
    }
}