# PULSAR Home - PC 桌面串流服务端 (PHPC) C 版 Makefile
#
# Linux : make            -> gcc -O2 -o pc_desktop_server pc_desktop_server.c -lpthread
# macOS : make            -> clang -O2 ... -lpthread
# Windows(mingw-w64): make  -> gcc -O2 -o pc_desktop_server.exe pc_desktop_server.c -lws2_32

CC      ?= cc
CFLAGS  ?= -O2 -Wall -Wextra

# 自动识别平台
ifeq ($(OS),Windows_NT)
  TARGET  := pc_desktop_server.exe
  LDLIBS  := -lws2_32
  RM      := del /Q
else
  UNAME_S := $(shell uname -s)
  TARGET  := pc_desktop_server
  LDLIBS  := -lpthread
  ifeq ($(UNAME_S),Darwin)
    CC := clang
  endif
  RM      := rm -f
endif

SRC := pc_desktop_server.c

.PHONY: all clean test

all: $(TARGET)

$(TARGET): $(SRC)
	$(CC) $(CFLAGS) -o $@ $< $(LDLIBS)

# 无显示器自测：编译后可用 ./pc_desktop_server --test-pattern --once 验证
test: $(TARGET)
	@echo "编译完成。运行自测: ./$(TARGET) --test-pattern --once --port 19090"

clean:
	$(RM) $(TARGET) pc_desktop_server.exe
