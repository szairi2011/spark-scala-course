package com.examples.com

import org.apache.log4j._
import org.apache.spark.sql._
//import org.apache.spark.sql.functions.{avg, round}
import org.apache.spark.sql.functions._

object MyFriendsSQLDataset {

  case class Person(id: Int, name: String, age: Int, friends: Int)

  def main(args: Array[String]): Unit = {
    // Log4j logger configuration
    Logger.getLogger("org").setLevel(Level.ERROR)

    // Create SparkSession
    val spark = SparkSession
      .builder()
      .appName("MyFriendsSQLDataset")
      .master("local[*]")
      .getOrCreate()

    // Import implicits for Dataset conversions
    import spark.implicits._

    // Load data into Dataset
    val peopleDS = spark.read
      .option("header", "true")
      .option("inferSchema", "true") // Infer schema automatically this works because we have import spark.implicits._ stated above. Everytime we need to implicitely infer a scehema at runtime we need to have that import statement
      .csv("data/fakefriends.csv") // Loading a DataFrame from a CSV file
      .as[Person] // Performing explicit schema binding -- Converting DataFrame to Dataset of Person case class - optional for compile-time type safety and optimizations

    // Define a people's view for SQL queries
    peopleDS.createOrReplaceTempView("people")

    val teenagers = spark.sql("SELECT * from people where age >= 13 AND age <= 19") // SQL query to select teenagers
    val results = teenagers.collect() // Collect results into an array
    println(peopleDS.printSchema()) // Print the schema of the Dataset
    results.foreach(println) // Print each result

    // Use functional select to group by age and count average friends for each age
    val friendsByAge = peopleDS
      .groupBy("age")
      .avg("friends") // Calculate average number of friends per age, i.e. (age, avg(friends))
      .orderBy("age")

    friendsByAge.show() // Show the results -- This is a spark action but returns only a truncated view of the data

    // Another way to do it by returning a 2 decimal points for average number of friends, and customize name for the average friends column
    // Off course using Spark and not Scala forùmatting -- Always assume we are handling big volume of data and processing a dataset in parllel is the first class citizen in Scala Spark
    println("Average number of friends by age with 2 decimal points:")

    // Using Spark SQL functions to round the average to 2 decimal places
    peopleDS.groupBy("age")
      .agg(round(avg("friends"), 2).alias("average_friends")) // Round the average to 2 decimal places and alias the column name
      .orderBy(desc("age")).show()
    // Sort by avg friends descending

    //    friendsByAgeFormatted.show() // Show the results -- This is a spark action but returns only a truncated view of the data

    // Using SQL statements to achieve the same result as above
    println("Average number of friends by age using SQL with 2 decimal points:")
    peopleDS.createOrReplaceTempView("people") // Recreate the view to ensure it's
    val friendsbyAgeUsingSQL = spark.sql(
      "SELECT age AS personAge, ROUND(AVG(friends), 1) AS average_num_friends_for_age " +
        "FROM people " +
        "GROUP BY age ORDER BY average_num_friends_for_age DESC")

    friendsbyAgeUsingSQL.show(10) // Show top 10 results

    spark.stop()
  }
}
