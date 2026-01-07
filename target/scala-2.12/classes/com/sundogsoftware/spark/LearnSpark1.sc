import org.apache.spark.SparkContext

//Movie ratings: Counting by rating
val sc = new SparkContext("local[*]", "RatingCounter")
val lines = sc.textFile("data/ml-100k/u.data")
val ratings = lines.map(x => x.split("\t")(2))
val results = ratings.countByValue()
val sortedResults = results.toSeq.sortBy(_._1)
sortedResults.foreach(println)