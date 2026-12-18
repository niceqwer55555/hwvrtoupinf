// Java_dev_pulsar_home_VrEngineNative_resetWindowScales @ 0x001457c8

void Java_dev_pulsar_home_VrEngineNative_resetWindowScales(void)

{
  long lVar1;
  long lVar2;
  
  lVar1 = ph::gEngine;
  if (ph::gEngine == 0) {
    return;
  }
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
  lVar2 = ph::gEngine;
  *(undefined4 *)(ph::gEngine + 0x2f78) = 0x3f800000;
  *(undefined4 *)(lVar2 + 0x2ff0) = 0x3f800000;
  *(undefined4 *)(lVar2 + 0x3068) = 0x3f800000;
  *(undefined4 *)(lVar2 + 0x30e0) = 0x3f800000;
  *(undefined4 *)(lVar2 + 0x3158) = 0x3f800000;
  std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2f10));
  return;
}


