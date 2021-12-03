package mmTest 

import chisel3._
import chisel3.iotesters.{ChiselFlatSpec, Driver, PeekPokeTester}
import org.scalatest._
import scala.util._
import mm._

class MMTester (dut: MatrixMultiplication, n: Int, m: Int, p: Int)extends PeekPokeTester (dut) {
    val randgen = Random
    for (col <- 0 until n) {
        for (row <- 0 until m) {
            poke(dut.io.mat1(row)(col), randgen.nextInt(10))
        }
    }
    for (col <- 0 until p) {
        for (row <- 0 until m) {
            poke(dut.io.mat2(row)(col), randgen.nextInt(10))
        }
    }
    step(5)

}

/**
 * Main program to generate .vcd file
*/
object MMWaves extends App {
  chisel3.iotesters.Driver.execute(Array("--generate-vcd-output", "on", "--target-dir", "generated"), () => new MatrixMultiplication(2, 2, 2, 8)){c => new MMTester(c, 2, 2, 2)}
}
