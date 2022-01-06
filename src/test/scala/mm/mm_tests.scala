package mmTest 

import breeze.linalg._
import breeze.numerics._
import chisel3._
import chisel3.iotesters.{ChiselFlatSpec, Driver, PeekPokeTester}
import org.scalatest._
import scala.util._
import mm._

/*
 * PeekPokeTester for Matrix Multiplication of Integers.
 * It populates two matrices of dimensions nxm and mxp  with random integers.
 * Uses breeze's linear algebra library as a golden model for validation.
 */
class MMTester (dut: MatrixMultiplication, n: Int, m: Int, p: Int)extends PeekPokeTester (dut) {
    // Create matrices with random valuesand poke the input signals:
    val randgen = Random
    var value = 0
    val matA = DenseMatrix.zeros[Int](n, m)
    val matB = DenseMatrix.zeros[Int](m, p)

    for (col <- 0 until m) {
        for (row <- 0 until n) {
            value = randgen.nextInt(10)
            matA(row, col) = value
            poke(dut.io.mat1(row)(col), value)
        }
    }
    for (col <- 0 until p) {
        for (row <- 0 until m) {
            value = randgen.nextInt(10)
            matB(row, col) = value
            poke(dut.io.mat2(row)(col), value)
        }
    }
    step(5)

    // Validate the result:
    val goldenModel = matA * matB
    for (col <- 0 until p) {
        for (row <- 0 until n) {
            expect(dut.io.out(row)(col), goldenModel(row, col))
        }
    }

}

/*
 * Scalatest wrapper for Matrix Multiplication Tests. This also generates the VCD file to visualize waveforms in GTKWave.
 */
class MMTests extends FlatSpec with Matchers {
    "Integer Matrix multiplication" should "pass" in {
        val testResult = chisel3.iotesters.Driver.execute(Array("--generate-vcd-output", "on", "--target-dir", "generated"), () => new MatrixMultiplication(2, 2, 2, 8)){c => new MMTester(c, 2, 2, 2)}
        assert(testResult)
    }
}
