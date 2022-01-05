package mm

import chisel3._
import chisel3.util._

/* A module for matrix mutliplication
    Matrix1 one has dimension nxm
    Matrix2 has dimensions mxp. It is transposed to simplify column access
    The resulting matrix has dimensions nxp
*/
class MatrixMultiplication (n: Int, m: Int, p: Int, w: Int) extends Module {
    // Interface:
    val io = IO(new Bundle {
        val mat1 = Input(Vec(n, Vec(m, UInt(w.W))))
        val mat2 = Input(Vec(p, Vec(m, UInt(w.W))))
        val out = Output(Vec(n, Vec(p, UInt(w.W))))
    })

    // Implementation:
    for (row <- 0 until n){
        for (col <- 0 until p) {
            io.out(row)(col) := dotproduct(io.mat1(row), io.mat2(col))
        }
    }

    // Helper function
    def dotproduct(row: Vec[UInt], col: Vec[UInt]) = {
        require(row.size == col.size)
        val res = row.zip(col).map { case (a, b) => a * b }.reduce(_ + _)
        res // return
    }

}

/**
 * Main program to generate the Verilog code.
*/
object MatrixMultiplication extends App {
    println("Generating the MatrixMultiplication Verilog")
    (new chisel3.stage.ChiselStage).emitVerilog(
        gen = new MatrixMultiplication(2, 2, 2, 8),
        args = Array("--target-dir", "generated")
        )
}
