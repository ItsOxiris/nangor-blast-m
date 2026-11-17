.PHONY: build run clean

build:
	javac -d bin $(shell find src -name "*.java")

run: build
	java -cp bin NangorBlast

clean:
	rm -rf bin