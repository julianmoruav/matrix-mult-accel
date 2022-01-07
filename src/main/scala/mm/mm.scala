package matrixmultiplications

import chisel3._
import chisel3.util._

/* A module for matrix mutliplication
    Matrix1 one has dimension nxm.
    Matrix2 has dimensions mxp.
    Wires have width w.
    Output matrix has width: 2*w + log2Floor(m)
*/
class MatrixMultiplication (n: Int, m: Int, p: Int, w: Int) extends Module {
    // Interface:
    val io = IO(new Bundle {
        val mat1 = Input(Vec(n, Vec(m, UInt(w.W))))
        val mat2 = Input(Vec(m, Vec(p, UInt(w.W))))
        val out = Output(Vec(n, Vec(p, UInt((2*w + log2Floor(m)).W))))
    })

    // Transpose mat2 to simplify access to column vectors in the first dimension of the matrix:
    var transposed_mat2 = Wire(Vec(p, Vec(m, UInt(w.W))))
    for (row <- 0 until m) {
        for (col <- 0 until p) {
            transposed_mat2(col)(row) := io.mat2(row)(col)
        }
    }

    // Compute the dotproduct of the corresponding row and column vectors:
    for (row <- 0 until n){
        for (col <- 0 until p) {
            io.out(row)(col) := dotproduct(io.mat1(row), transposed_mat2(col))
        }
    }

    // Lightweight component to compute the dot product between two vectors:
    def dotproduct(vec1: Vec[UInt], vec2: Vec[UInt]) = {
        require(vec1.size == vec2.size)
        val res = vec1.zip(vec2).map { case (a, b) => a * b }.reduce(_ +& _) // +& operand expands width if needed.
        res // return
    }
}

/**
 * Main program to generate the Verilog code.
*/
object MatrixMultiplication extends App {
    // Get the args:
    val n = args(0).toInt
    val m = args(1).toInt
    val p = args(2).toInt
    val w = args(3).toInt

    // Generate verilog:
    val log = s"""Generating the MatrixMultiplication Verilog with the following parameters:
                | * n=$n
                | * m=$m
                | * p=$p
                | * w=$w""".stripMargin
    println(log)
    chisel3.Driver.execute(Array("--target-dir", "generated"), () => new MatrixMultiplication(n, m, p, w))
}
