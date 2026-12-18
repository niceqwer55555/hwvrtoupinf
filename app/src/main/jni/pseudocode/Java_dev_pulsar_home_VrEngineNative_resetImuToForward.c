// Java_dev_pulsar_home_VrEngineNative_resetImuToForward @ 0x001453b0

void Java_dev_pulsar_home_VrEngineNative_resetImuToForward(void)

{
  undefined8 *puVar1;
  long lVar2;
  
  lVar2 = ph::gEngine;
  if (ph::gEngine == 0) {
    return;
  }
  puVar1 = (undefined8 *)(ph::gEngine + 0x5a8);
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x580));
  *(undefined4 *)(lVar2 + 0x5fc) = 0;
  *(undefined1 *)(lVar2 + 0x608) = 0;
  *(undefined8 *)(lVar2 + 0x5c8) = 0;
  *(undefined8 *)(lVar2 + 0x5b0) = 0x3f80000000000000;
  *puVar1 = 0;
  *(undefined8 *)(lVar2 + 0x5c0) = 0x3f80000000000000;
  *(undefined8 *)(lVar2 + 0x5b8) = 0;
  *(undefined4 *)(lVar2 + 0x5d0) = 0;
  *(undefined8 *)(lVar2 + 0x600) = 0x3f80000000000000;
  *(undefined4 *)(lVar2 + 0x5f8) = 0;
  *(undefined8 *)(lVar2 + 0x5f0) = 0;
  *(undefined4 *)(lVar2 + 0x5ec) = 0;
  *(undefined1 *)(lVar2 + 0x628) = 0;
  *(undefined8 *)(lVar2 + 0x618) = 0;
  *(undefined8 *)(lVar2 + 0x610) = 0;
  *(undefined4 *)(lVar2 + 0x620) = 0;
  std::__ndk1::mutex::unlock((mutex *)(lVar2 + 0x580));
  return;
}


