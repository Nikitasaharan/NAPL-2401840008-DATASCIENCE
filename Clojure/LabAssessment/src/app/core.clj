
(ns app.core
  (:require [ring.adapter.jetty :refer [run-jetty]]
            [ring.util.response :as response]
            [cheshire.core :as json])
  (:import [java.sql DriverManager]
           [java.time LocalDateTime]))

;; 1. DATABASE CONNECTION

(def db-url "jdbc:sqlite:students.db")

(defn get-connection []
  (DriverManager/getConnection db-url))

;; 2. CREATE DATABASE TABLE

(defn create-table! []
  (try
    (with-open [conn (get-connection)
                stmt (.createStatement conn)]
      (.executeUpdate
       stmt
       "CREATE TABLE IF NOT EXISTS students
        (id INTEGER PRIMARY KEY AUTOINCREMENT,
         name TEXT NOT NULL,
         marks INTEGER NOT NULL)")
      (println "Table created successfully"))
    (catch Exception e
      (println "Database Error:" (.getMessage e))
      (throw e))))

;; 3. INSERT STUDENT DATA

(defn insert-student! [name marks]
  (try
    (with-open [conn (get-connection)
                stmt (.prepareStatement conn
                                        "INSERT INTO students (name, marks) VALUES (?, ?)")]
      (.setString stmt 1 name)
      (.setInt stmt 2 marks)
      (.executeUpdate stmt)
      (println "Student inserted:" name))
    (catch Exception e
      (println "Insert Error:" (.getMessage e))
      (throw e))))

;; 4. FETCH STUDENTS

(defn fetch-students []
  (try
    (with-open [conn (get-connection)
                stmt (.createStatement conn)
                rs (.executeQuery stmt
                                  "SELECT id, name, marks FROM students")]
      (loop [students []]
        (if (.next rs)
          (recur
           (conj students
                 {:id (.getInt rs "id")
                  :name (.getString rs "name")
                  :marks (.getInt rs "marks")}))
          students)))
    (catch Exception e
      (println "Fetch Error:" (.getMessage e))
      (throw e))))

;; 5. INSERT SAMPLE DATA

(defn seed-data! []
  (when (empty? (fetch-students))
    (insert-student! "Nikita" 85)
    (insert-student! "Rahul" 45)
    (insert-student! "Sneha" 92)
    (insert-student! "Aman" 55)
    (insert-student! "Priya" 78)))

;; 6. PROCESS DATA USING MAP, FILTER AND REDUCE

(defn process-students [students]
  (let [processed
        (map (fn [student]
               (assoc student :result
                      (if (>= (:marks student) 60)
                        "Pass"
                        "Fail")))
             students)

        passed (filter #(= "Pass" (:result %)) processed)

        total (reduce + 0 (map :marks processed))]

    {:students (vec processed)
     :passed-students (vec passed)
     :total-students (count processed)
     :passed-count (count passed)
     :total-marks total
     :average-marks
     (if (seq processed)
       (/ total (count processed))
       0)}))

;; 7. JAVA INTEROP

(defn current-time []
  (.toString (LocalDateTime/now)))

;; 8. JSON RESPONSE

(defn json-response [data]
  (-> (response/response (json/generate-string data))
      (response/content-type "application/json")))

;; 9. RING HTTP HANDLER

(defn app-handler [request]
  (try
    (let [uri (:uri request)
          students (fetch-students)
          result (process-students students)]
      (cond
        (= uri "/")
        (response/response
         "Clojure Student Management Application is Running!")

        (= uri "/api/students")
        (json-response {:students (:students result)})

        (= uri "/api/summary")
        (json-response
         (assoc result :current-time (current-time)))

        :else
        (response/not-found "Endpoint not found")))

    (catch Exception e
      (println "HTTP Error:" (.getMessage e))
      (-> (json-response {:error "Internal Server Error"})
          (response/status 500)))))

;; 10. START APPLICATION

(defn -main []
  (try
    (println "Starting Clojure Application...")
    (create-table!)
    (seed-data!)
    (println "Current Time:" (current-time))
    (println "Server running at http://localhost:3000")
    (run-jetty app-handler {:port 3000 :join? true})

    (catch Exception e
      (println "Application Error:" (.getMessage e)))))
