package com.sundogsoftware.spark

import org.apache.spark._
import org.apache.log4j._
import scala.math.min

/** Find the minimum temperature by weather station */
object MinTemperatures {

  def parseLine(line: String): (String, String, Float) = {
    val fields = line.split(",")
    val stationID = fields(0)
    val entryType = fields(2)
    //    val temperature = fields(3).toFloat * 0.1f * (9.0f / 5.0f) + 32.0f // Convert to Fahrenheit
    val temperature = fields(3).toFloat * 0.1f // Temperature in Celsius
    (stationID, entryType, temperature)
  }

  /** Our main function where the action happens */
  def main(args: Array[String]) {

    // Set the log level to only print errors
    Logger.getLogger("org").setLevel(Level.ERROR)

    val sc = new SparkContext("local[*]", "MinTemperatures")
    val lines = sc.textFile("data/1800.csv")
    val parsedLines = lines.map(parseLine)
    val minTemperaturesByStation = parsedLines
      .filter { case (stationID, entryType, temperature) => entryType == "TMIN" }
      .map { case (stationID, entryType, temperature) => (stationID, temperature) }
      .reduceByKey { case (temp1, temp2) => min(temp1, temp2) } // RDD of (stationID, minTemperature)

    val results = minTemperaturesByStation.collect() // Scala Array of (stationID, minTemperature)
    println("StationID\tMin Temperature (Celsius)")

    for (result <- results.sorted) {
      val station = result._1
      val temp = result._2
      val formattedTemp = f"$temp%.2f C" // Format to 2 decimal places
      println(s"$station\t$formattedTemp")
    }
    val parsedLines2 = lines.map(parseLine)
  }
}