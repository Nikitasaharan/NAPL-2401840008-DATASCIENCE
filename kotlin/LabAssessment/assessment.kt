
// Integrated Kotlin Application: Course Registration System

// (1) Classes with Null-Safe Properties

data class Course(
    val courseId: Int,
    val courseName: String,
    val instructor: String?,
    val fee: Double,
    val capacity: Int
)

data class Student(
    val rollNo: Int,
    val name: String,
    val email: String?,
    val courseId: Int?,
    val marks: Int
)

data class Registration(
    val student: Student,
    val course: Course
)

// (2) Extension Function 1
fun Student.getResult(): String {
    return if (marks >= 40) "Pass" else "Fail"
}

// (2) Extension Function 2
fun Course.discountedFee(discount: Double): Double {
    return fee - (fee * discount / 100)
}

// (3) DSL for Report Generation
class Report {
    private val lines = mutableListOf<String>()

    fun title(text: String) {
        lines.add("\n========== $text ==========")
    }

    fun section(text: String) {
        lines.add("\n--- $text ---")
    }

    fun line(text: String) {
        lines.add(text)
    }

    fun show() {
        lines.forEach { println(it) }
    }
}

fun buildReport(block: Report.() -> Unit): Report {
    val report = Report()
    report.block()
    return report
}

// Main Function
fun main() {

    // Creating Courses
    val courses = listOf(
        Course(101, "Kotlin Programming", "Anita", 5000.0, 30),
        Course(102, "Java Programming", "Rahul", 4500.0, 25),
        Course(103, "Python Programming", null, 4000.0, 20)
    )

    // Creating Students
    val students = listOf(
        Student(1, "Nikita", "nikita@example.com", 101, 85),
        Student(2, "Aman", null, 102, 72),
        Student(3, "Priya", "priya@example.com", 101, 35),
        Student(4, "Rohan", "rohan@example.com", 103, 90),
        Student(5, "Neha", null, 102, 65)
    )

    // Creating Registrations using mapNotNull
    val registrations = students.mapNotNull { student ->
        val course = courses.find {
            it.courseId == student.courseId
        }

        if (course != null) {
            Registration(student, course)
        } else {
            null
        }
    }

    // Functional Operations

    // MAP: Get all student names
    val studentNames = students.map { it.name }

    // FILTER: Get passed students
    val passedStudents = students.filter { it.marks >= 40 }

    // REDUCE: Calculate total marks
    val totalMarks = students.map { it.marks }
        .reduce { a, b -> a + b }

    // GROUPBY: Group students by course ID
    val groupedStudents = students.groupBy { it.courseId }

    // Generate Report using DSL
    val report = buildReport {

        title("COURSE REGISTRATION SYSTEM")

        section("AVAILABLE COURSES")

        courses.forEach { course ->
            line("Course ID: ${course.courseId}")
            line("Course Name: ${course.courseName}")
            line("Instructor: ${course.instructor ?: "Not Assigned"}")
            line("Course Fee: Rs. ${course.fee}")
            line("Discounted Fee: Rs. ${course.discountedFee(10.0)}")
            line("")
        }

        section("STUDENT DETAILS")

        students.forEach { student ->
            line("Roll Number: ${student.rollNo}")
            line("Name: ${student.name}")
            line("Email: ${student.email ?: "Not Provided"}")
            line("Marks: ${student.marks}")
            line("Result: ${student.getResult()}")
            line("")
        }

        section("FUNCTIONAL OPERATIONS")

        line("Student Names: $studentNames")
        line("Passed Students: ${passedStudents.map { it.name }}")
        line("Total Marks: $totalMarks")
        line("Average Marks: ${totalMarks.toDouble() / students.size}")

        section("GROUP BY COURSE")

        groupedStudents.forEach { (courseId, studentList) ->

            val courseName = courses.find {
                it.courseId == courseId
            }?.courseName ?: "Not Assigned"

            line("$courseName: ${studentList.map { it.name }}")
        }

        section("REGISTRATION SUMMARY")

        line("Total Students: ${students.size}")
        line("Total Courses: ${courses.size}")
        line("Total Registrations: ${registrations.size}")
        line("Passed Students: ${passedStudents.size}")
        line("Failed Students: ${students.size - passedStudents.size}")
    }

    // Display Final Report
    report.show()
}
