import breeze.linalg.sum
import com.sun.tools.doclint.Entity.not
// Flow control with if/else in Scala
val GrahamIsTheCaptain = false
val Graham = "Graham"
if (GrahamIsTheCaptain) {
  println("Graham is the captain!")
} else {
  println(f"$Graham is not the captain.")
}

// Match expression in Scala
val name = "Graham"

name match {
  case "John" => println("Hello, John!")
  case "Paul" => println("Hello, Paul!")
  case "George" => println("Hello, George!")
  case "Graham" => println("Hello, Graham!")
}

// Expression in Scala returns the result of the last statement by default
{val x = 20; x * x}

def fibonassi(n: Int): Int = {
  if (n==0) return 0
  else if (n==1) 1
  else fibonassi(n-1) + fibonassi(n-2)
}

fibonassi(3) // 0, 1, 1, 2, 3
fibonassi(1)

// Function definition and invocation in Scala
def cubeIt(x: Int): Int = {
  x * x * x
}
cubeIt(3) // 27

// Functional programming with anonymous functions (lambdas) in Scala
def transformInt(x: Int, g: Int => Int): Int = {
  g(x)
}

println(transformInt(4, cubeIt))

// Use map reduce on lists
// Initialize a list of integers from 1 to 20
val myList = List.range(1, 21)
val sum : Int = myList
  .filter(x => x % 3 == 0) // Filter numbers divisible by 3
  .map(x => x * x) // Square each number
  .reduce((x,y) => x+y) // Sum all the squared numbers

println("Sum of squares of numbers divisible by 3: " +
  myList
    .filter(x => x % 3 == 0)
    .map(x => x * x)
    .reduce((x,y) => x+y)
)