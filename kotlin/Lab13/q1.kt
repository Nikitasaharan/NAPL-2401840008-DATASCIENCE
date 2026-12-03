
fun main() {

    // (1) Print Hello Kotlin
    println("Hello Kotlin!!!")


    // (2) Employee Bonus Calculation
    print("\nEnter Department Code (IT/HR/FINANCE): ")
    val deptCode = readLine()!!.uppercase()

    print("Enter Years of Experience: ")
    val experience = readLine()!!.toInt()

    print("Enter Employee Salary: ")
    val salary = readLine()!!.toDouble()

    val bonusPercentage = when {
        deptCode == "IT" && experience > 5 -> 20
        deptCode == "HR" && experience > 3 -> 15
        deptCode == "FINANCE" && experience > 4 -> 18
        else -> 10
    }

    val bonusAmount = salary * bonusPercentage / 100

    println("Department: $deptCode")
    println("Bonus Percentage: $bonusPercentage%")
    println("Bonus Amount: Rs. $bonusAmount")


    // (3) Average of Individual Digits
    print("\nEnter an integer: ")
    val number = readLine()!!.toLong()

    var temp = kotlin.math.abs(number)
    var sum = 0
    var count = 0

    do {
        val digit = (temp % 10).toInt()
        sum += digit
        count++
        temp /= 10
    } while (temp > 0)

    val average = sum.toDouble() / count

    println("Sum of digits: $sum")
    println("Number of digits: $count")
    println("Average of digits: $average")
}
