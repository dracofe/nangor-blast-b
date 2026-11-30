MAIN     := nangorblast.Main
SRC_DIR  := src/main/java
OUT_DIR  := build/classes
SOURCES  := $(shell find $(SRC_DIR) -name "*.java" ! -name "JLineKeySource.java")

.PHONY: build run test clean

ifneq ($(wildcard ./gradlew),)

build:
	./gradlew build

run:
	./gradlew installDist -q --console=plain
	build/install/nangor-blast/bin/nangor-blast

test:
	./gradlew test

clean:
	./gradlew clean

else

build:
	@mkdir -p $(OUT_DIR)
	javac -d $(OUT_DIR) $(SOURCES)
	@echo "Build selesai -> $(OUT_DIR)"

run: build
	java -cp $(OUT_DIR) $(MAIN)

test:
	@echo "Test butuh Gradle + JUnit. Jalankan 'gradle wrapper' dulu."

clean:
	rm -rf build

endif
