
#r "nuget: MongoDB.Driver, 2.30.0"

open System
open MongoDB.Driver
open MongoDB.Bson

// ------------------------------------
// 1. DOMAIN MODEL - STUDENT RECORD
// ------------------------------------

[<CLIMutable>]
type Student = {
    [<MongoDB.Bson.Serialization.Attributes.BsonId>]
    Id: int
    Name: string
    Age: int
    Course: string
    Marks: float
}

// ------------------------------------
// 2. MONGODB CONNECTION
// ------------------------------------

let client = MongoClient("mongodb://localhost:27017")
let database = client.GetDatabase("FSharpStudentDB")
let collection = database.GetCollection<Student>("Students")

printfn "Connected to MongoDB!"

// ------------------------------------
// 3. INPUT FUNCTIONS
// ------------------------------------

let readInt message =
    printf "%s" message
    match Int32.TryParse(Console.ReadLine()) with
    | true, value -> value
    | _ -> 0

let readFloat message =
    printf "%s" message
    match Double.TryParse(Console.ReadLine()) with
    | true, value -> value
    | _ -> 0.0

let readString message =
    printf "%s" message
    Console.ReadLine()

// ------------------------------------
// 4. ASYNC CRUD OPERATIONS
// ------------------------------------

// CREATE - Add Student

let addStudent student = async {
    do! collection.InsertOneAsync(student) |> Async.AwaitTask
    printfn "Student added successfully!"
}

// READ - Display All Students

let getAllStudents () = async {
    let! students =
        collection.Find(Builders<Student>.Filter.Empty)
            .ToListAsync()
        |> Async.AwaitTask

    return students |> Seq.toList
}

// UPDATE - Update Student

let updateStudent id name age course marks = async {
    let filter =
        Builders<Student>.Filter.Eq("Id", id)

    let update =
        Builders<Student>.Update
            .Set("Name", name)
            .Set("Age", age)
            .Set("Course", course)
            .Set("Marks", marks)

    let! result =
        collection.UpdateOneAsync(filter, update)
        |> Async.AwaitTask

    if result.MatchedCount > 0L then
        printfn "Student updated successfully!"
    else
        printfn "Student not found!"
}

// DELETE - Remove Student

let deleteStudent id = async {
    let filter =
        Builders<Student>.Filter.Eq("Id", id)

    let! result =
        collection.DeleteOneAsync(filter)
        |> Async.AwaitTask

    if result.DeletedCount > 0L then
        printfn "Student deleted successfully!"
    else
        printfn "Student not found!"
}

// ------------------------------------
// 5. PATTERN MATCHING
// ------------------------------------

let getGrade marks =
    match marks with
    | m when m >= 75.0 -> "Distinction"
    | m when m >= 60.0 -> "First Class"
    | m when m >= 40.0 -> "Pass"
    | _ -> "Fail"

// ------------------------------------
// 6. HIGHER ORDER FUNCTIONS
// ------------------------------------

let processStudents () =
    let students =
        getAllStudents () |> Async.RunSynchronously

    // FILTER: Students with marks >= 60

    let selectedStudents =
        students
        |> List.filter (fun s -> s.Marks >= 60.0)

    // MAP: Convert students into formatted strings

    let studentDetails =
        selectedStudents
        |> List.map (fun s ->
            sprintf "%s - %s - %.2f"
                s.Name (getGrade s.Marks) s.Marks)

    printfn "\n--- STUDENTS WITH MARKS >= 60 ---"

    studentDetails
    |> List.iter (printfn "%s")

    // PATTERN MATCHING

    printfn "\n--- STUDENT GRADES ---"

    students
    |> List.iter (fun s ->
        printfn "%s : %s" s.Name (getGrade s.Marks)
    )

// ------------------------------------
// 7. DISPLAY ALL STUDENTS
// ------------------------------------

let displayStudents () =
    let students =
        getAllStudents () |> Async.RunSynchronously

    printfn "\n--- STUDENT RECORDS ---"

    if List.isEmpty students then
        printfn "No student records found."
    else
        students
        |> List.iter (fun s ->
            printfn "ID: %d | Name: %s | Age: %d | Course: %s | Marks: %.2f"
                s.Id s.Name s.Age s.Course s.Marks
        )

// ------------------------------------
// 8. MAIN MENU
// ------------------------------------

let mutable choice = 0

while choice <> 6 do

    printfn "\n========== STUDENT MANAGEMENT =========="
    printfn "1. Add Student"
    printfn "2. Display Students"
    printfn "3. Update Student"
    printfn "4. Delete Student"
    printfn "5. Process Students (Map, Filter, Pattern Matching)"
    printfn "6. Exit"

    choice <- readInt "Enter your choice: "

    match choice with

    | 1 ->
        let id = readInt "Enter Student ID: "
        let name = readString "Enter Student Name: "
        let age = readInt "Enter Age: "
        let course = readString "Enter Course: "
        let marks = readFloat "Enter Marks: "

        if id <= 0 || age <= 0 || marks < 0.0 || marks > 100.0
           || String.IsNullOrWhiteSpace(name)
           || String.IsNullOrWhiteSpace(course) then
            printfn "Invalid student details!"
        else
            let student = {
                Id = id
                Name = name
                Age = age
                Course = course
                Marks = marks
            }

            try
                addStudent student |> Async.RunSynchronously
            with ex ->
                printfn "Error: %s" ex.Message

    | 2 ->
        try
            displayStudents ()
        with ex ->
            printfn "Error: %s" ex.Message

    | 3 ->
        let id = readInt "Enter Student ID to update: "
        let name = readString "Enter New Name: "
        let age = readInt "Enter New Age: "
        let course = readString "Enter New Course: "
        let marks = readFloat "Enter New Marks: "

        if id <= 0 || age <= 0 || marks < 0.0 || marks > 100.0
           || String.IsNullOrWhiteSpace(name)
           || String.IsNullOrWhiteSpace(course) then
            printfn "Invalid student details!"
        else
            try
                updateStudent id name age course marks
                |> Async.RunSynchronously
            with ex ->
                printfn "Error: %s" ex.Message

    | 4 ->
        let id = readInt "Enter Student ID to delete: "

        try
            deleteStudent id |> Async.RunSynchronously
        with ex ->
            printfn "Error: %s" ex.Message

    | 5 ->
        try
            processStudents ()
        with ex ->
            printfn "Error: %s" ex.Message

    | 6 ->
        printfn "Exiting Student Management System!"

    | _ ->
        printfn "Invalid choice! Try again."
