package com.example.lab7
import com.google.firebase.firestore.Exclude



data class Course(
    @Exclude var courseID: String? = "",           // 🔹 ID tự động sinh trong Firestore
    var courseName: String? = "",         // 🔹 Tên khóa học
    var courseDuration: String? = "",     // 🔹 Thời lượng khóa học
    var courseDescription: String? = ""   // 🔹 Mô tả khóa học
)
