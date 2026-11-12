GRADLE := ./gradlew

.PHONY: build run clean

build:
	$(GRADLE) build

run:
	$(GRADLE) run --console=plain

clean:
	$(GRADLE) clean
