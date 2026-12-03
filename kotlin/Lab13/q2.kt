
// (1) Function with default parameters
fun displayDetails(name: String = "Nikita", age: Int = 20) {
    println("Name: $name")
    println("Age: $age")
}

// (3) Function with vararg
fun printNumbers(vararg numbers: Int) {
    println("Numbers:")
    for (num in numbers) {
        println(num)
    }
}

// (4) Higher-order function with lambda
fun calculate(numbers: List<Int>, operation: (Int) -> Int) {
    println("Result:")
    numbers.forEach {
        println(operation(it))
    }
}

fun main() {

    println("1. Default Parameters")

    // Calling with default values
    displayDetails()

    // Calling with provided values
    displayDetails("Rahul", 22)


    println("\n2. Named Arguments")

    // Passing arguments out of order
    displayDetails(age = 25, name = "Amit")


    println("\n3. Vararg Function")

    printNumbers(10, 20, 30, 40, 50)


    println("\n4. Higher-Order Function")

    val list = listOf(1, 2, 3, 4, 5)

    // Lambda doubles each number
    calculate(list) { it * 2 }
}
