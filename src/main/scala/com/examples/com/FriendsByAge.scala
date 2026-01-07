package com.examples.com

import org.apache.log4j.{Level, Logger}
import org.apache.spark.SparkContext

object FriendsByAge {

  Logger.getLogger("org").setLevel(Level.ERROR)

  def parseLine(line: String): (Int, Int) = {
    val fields = line.split(",")
    val age = fields(2).toInt
    val numOfFriends = fields(3).toInt
    (age, numOfFriends)
  }

  def main(args: Array[String]): Unit = {

    val sc = new SparkContext("local[*]", "FriendsByAge")

    val linesRDD = sc.textFile("data/fakefriends-noheader.csv") //

    val rdd = linesRDD.map(parseLine) // RDD of (age, numOfFriends)

    val totalsByAge = rdd.mapValues(x => (x, 1)).reduceByKey{case ((tot1, count1),(tot2, count2)) => (tot1 + tot2, count1 + count2)} // RDD of (age, (totalFriends, totalCount for age))

    val averageByAge = totalsByAge.mapValues{ case (totalFriends, totalCount) => totalFriends / totalCount } // RDD of (age, averageFriends)

    val results = averageByAge.collect() // Results of type Scala Array of (age, averageFriends)

    println("(Age, AverageNumberOfFriends), sorted by total number of friends:")
    results.sortBy(_._2).foreach(println) // Print sorted results
  }


}


