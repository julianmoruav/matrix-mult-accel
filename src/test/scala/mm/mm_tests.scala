package mmTest 

import breeze.linalg._
import breeze.numerics._
import chisel3._
import chisel3.iotesters.{ChiselFlatSpec, Driver, PeekPokeTester}
import org.scalatest._
import scala.math._
import scala.util._
import mm._

/*
 * PeekPokeTester for Matrix Multiplication of Integers.
 * It populates two matrices of dimensions nxm and mxp  with random integers.
 * Uses breeze's linear algebra library as a golden model for validation.
 */
class MMTester (dut: MatrixMultiplication, matA: DenseMatrix[Int], matB: DenseMatrix[Int], debug: Boolean=false) extends PeekPokeTester (dut) {
    // Confirm matrices dimensions are valid:
    require(matA.cols == matB.rows)

    // Poke the input signals:
    for (row <- 0 until matA.rows) {
        for (col <- 0 until matA.cols) {
            poke(dut.io.mat1(row)(col), matA(row, col))
        }
    }

    for (row <- 0 until matB.rows) {
        for (col <- 0 until matB.cols) {
            poke(dut.io.mat2(row)(col), matB(row, col))
        }
    }
    step(5)

    // Validate the result:
    val goldenModel = matA * matB
    var strMat = ""
    for (row <- 0 until matA.rows) {
        for (col <- 0 until matB.cols) {
            strMat = strMat + peek(dut.io.out(row)(col)) + "\t"
            expect(dut.io.out(row)(col), goldenModel(row, col))
        }
            strMat = strMat + "\n"
    }

    if (debug) {
        println(s"\nmatrixA:\n$matA")
        println(s"\nmatrixB:\n$matB")
        println(s"\nresult matrix:\n$strMat")
        println(s"\nexpected matrix:\n$goldenModel")
    }
}

/*
 * Scalatest wrapper for Matrix Multiplication Tests. This also generates the VCD file to visualize waveforms in GTKWave.
 */
class MMTests extends FlatSpec with Matchers {

    "Integer Square Matrices Multiplication" should "pass" in {
        var (n, m, p, w) = (2, 2, 2, 8)
        val matA = randomMatrix(n, m, w)
        val matB = randomMatrix(m, p, w)

        val testResult = chisel3.iotesters.Driver.execute(Array("--generate-vcd-output", "on", "--target-dir", "generated"), () => new MatrixMultiplication(n, m, p, w)){c => new MMTester(c, matA, matB)}
        assert(testResult)
    }

    // Helper function to generate matrices with random values. The max value is 2^w, where w is the width of the buses.
    def randomMatrix(rows: Int, cols: Int, w: Int) = {
        val randgen = Random
        val maxRand = math.pow(2, w)
        val mat = DenseMatrix.zeros[Int](rows, cols)
        for (i <- 0 until rows) {
            for (j <- 0 until cols) {
                mat(i, j) = randgen.nextInt(maxRand.toInt)
            }
        }
        mat // return
    }
}
