// Java_dev_pulsar_home_VrEngineNative_resetImuToForward @ 0x00139ba4

void Java_dev_pulsar_home_VrEngineNative_resetImuToForward(void)

{
  long lVar1;
  
  lVar1 = ph::gEngine;
  if (ph::gEngine == 0) {
    return;
  }
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0xc0));
  *(undefined8 *)(lVar1 + 0x130) = 0;
  *(undefined8 *)(lVar1 + 0x138) = 0;
  *(undefined1 *)(lVar1 + 0x148) = 0;
  *(undefined8 *)(lVar1 + 0x108) = 0;
  *(undefined8 *)(lVar1 + 0xf0) = 0x3f80000000000000;
  *(undefined8 *)(lVar1 + 0xe8) = 0;
  *(undefined8 *)(lVar1 + 0x100) = 0x3f80000000000000;
  *(undefined8 *)(lVar1 + 0xf8) = 0;
  *(undefined4 *)(lVar1 + 0x110) = 0;
  *(undefined8 *)(lVar1 + 0x140) = 0x3f80000000000000;
  *(undefined4 *)(lVar1 + 300) = 0;
  *(undefined1 *)(lVar1 + 0x168) = 0;
  *(undefined8 *)(lVar1 + 0x150) = 0;
  *(undefined8 *)(lVar1 + 0x158) = 0;
  *(undefined4 *)(lVar1 + 0x160) = 0;
  std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0xc0));
  return;
}


