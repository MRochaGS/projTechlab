# ==============================================================================
# MAKEFILE - TECHLAB INVENTORY & SERVICE DESK
# Uso (dentro da pasta Techlab):  make | make run | make run-csv | make clean
# ==============================================================================

JAVAC  = javac
JAVA   = java
OUT    = ../out
JAR    = db/sqlite-jdbc-3.53.4.0.jar
SRCS   = $(shell find . -name "*.java")

all: compile

compile:
	mkdir -p $(OUT)
	$(JAVAC) -encoding UTF-8 -cp $(JAR) -d $(OUT) $(SRCS)

run: compile
	$(JAVA) -cp $(OUT):$(JAR) Techlab.Main

run-csv: compile
	$(JAVA) -cp $(OUT):$(JAR) Techlab.Main csv

clean:
	rm -rf $(OUT) techlab.db ativos.csv

.PHONY: all compile run run-csv clean
