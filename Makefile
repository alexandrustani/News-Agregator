JAVAC := javac
JAVA  := java

ROOT_DIR := $(CURDIR)

SRC_DIRS := .

OUT_DIR := ../out/stani
LIB_DIR := lib

SOURCES := $(shell find $(SRC_DIRS) -name '*.java')

LIB_CP := $(LIB_DIR)/byte-buddy-1.14.9.jar:$(LIB_DIR)/jackson-annotations-2.17.0.jar:$(LIB_DIR)/jackson-core-2.17.0.jar:$(LIB_DIR)/jackson-databind-2.17.0.jar

.PHONY: all build run clean

all: run

build: $(OUT_DIR)/.compiled

$(OUT_DIR)/.compiled: $(SOURCES)
	@mkdir -p $(OUT_DIR)
	$(JAVAC) -cp "$(LIB_CP)" -d $(OUT_DIR) $(SOURCES)
	@touch $@

run: build
	$(JAVA) -cp "$(OUT_DIR):$(LIB_CP)" src.Main $(ARGS)

clean:
	rm -rf $(OUT_DIR)

