package com.sundogsoftware.spark

import org.apache.spark._
import org.apache.log4j._

/** Count up how many of each word appears in a book as simply as possible. */
object WordCount {

  /** Our main function where the action happens */
  def main(args: Array[String]) {

    // Set the log level to only print errors
    Logger.getLogger("org").setLevel(Level.ERROR)

    // Create a SparkContext using every core of the local machine
    val sc = new SparkContext("local[*]", "WordCount")

    // Read each line of my book into an RDD
    val input = sc.textFile("data/book.txt")

    // Split into words separated by a space character
    val words = input.flatMap(x => x.split("\\W+")) // Using a regular expression to split on non-word characters, i.e. bag of words keeping oinly words and remove things like !, ?, etc.


    // Count up the occurrences of each word
//    val wordCounts = words.countByValue() // Returns a Scala Map of (word, count), not recommended for large datasets as we are not calling the ditributed power of Spark here.

    // Let's make it better in a big data way next.
    val wordCountsRDD = words.map(x => (x.toLowerCase(), 1)) // RDD of (word, 1)
      .reduceByKey( (x,y) => x + y ) // RDD of
      // Sort by count descending
//      .sortBy( x => x._2, ascending = false )
    //Flip the RDD to (count, word) and sort by key (count)
    val sortedWordCountsRDD = wordCountsRDD.map( x => (x._2,
      x._1)).sortByKey( ascending = false )

//    val results = sortedWordCountsRDD.collect();// Trigger the execution and get the results as an Array of (count, word)
    val results = sortedWordCountsRDD.take(5)// Get only the top 5 results, recommended if the dataset is large. To avoid collecting everything to the driver, which may lead to Out Of Memory exception.
    results.foreach(println) // Print the results

    // Print the results.
//    wordCounts.foreach(println)
  }

}

