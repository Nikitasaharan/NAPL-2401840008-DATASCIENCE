
class Student(
    private var rollNo: Int,
    private var name: String,
    private var course: String,
    private var percentage: Double
) {

    // Function to accept/update student data
    fun acceptData() {
        println("\nEnter Student Details:")

        print("Enter Roll Number: ")
        rollNo = readln().toInt()

        print("Enter Name: ")
        name = readln()

        print("Enter Course: ")
        course = readln()

        print("Enter Percentage: ")
        percentage = readln().toDouble()
    }

    // Function to display student details
    fun displayDetails() {
        println("\n------ Student Details ------")
        println("Roll Number : $rollNo")
        println("Name        : $name")
        println("Course      : $course")
        println("Percentage  : $percentage%")
        println("-----------------------------")
    }
}

fun main() {

    // Creating two Student objects
    val student1 = Student(1, "Nikita", "Kotlin", 85.5)
    val student2 = Student(2, "Rahul", "Java", 90.0)

    // Accepting and displaying first student
    println("STUDENT 1")
    student1.acceptData()
    student1.displayDetails()

    // Accepting and displaying second student
    println("\nSTUDENT 2")
    student2.acceptData()
    student2.displayDetails()
}
