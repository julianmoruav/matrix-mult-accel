.PHONY: clean

MM_SRC=src/main/scala/mm/mm.scala
MM_TEST=src/test/scala/mm/mm_tests.scala

OUTDIR=generated
VCD_FILE=$(OUTDIR)/mmTest.MMTests*/MatrixMultiplication.vcd
VERILOG_FILE=$(OUTDIR)/MatrixMultiplication.v
WAVES_DIR=waves
WAVES_FILE=$(WAVES_DIR)/matrix_mul.gtkw

# Main rules for files
all: view

$(VERILOG_FILE): $(MM_SRC)
	sbt "runMain matrixmultiplications.MatrixMultiplication"

$(VCD_FILE): $(MM_SRC) $(MM_TEST)
	sbt "testOnly matrixmultiplications.MatrixMultiplicationTests"

# Useful rules for development
verilog: $(VERILOG_FILE)

tests: $(VCD_FILE)

view: $(VCD_FILE)
	cp $(VCD_FILE) $(WAVES_DIR)
	gtkwave $(WAVES_FILE)

clean: 
	@rm -rf generated
	@rm -rf $(WAVES_DIR)/*.vcd
