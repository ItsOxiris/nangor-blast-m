.PHONY: build run clean

build:
	./gradlew classes

run:
	./gradlew run

clean:
	./gradlew clean
	rm -rf bin bin-test
