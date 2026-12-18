// Java_dev_pulsar_home_VrEngineNative_getTrackingState @ 0x0013a0a8

undefined4 Java_dev_pulsar_home_VrEngineNative_getTrackingState(void)

{
  long lVar1;
  undefined4 uVar2;
  
  lVar1 = ph::gEngine;
  if (ph::gEngine == 0) {
    uVar2 = 0;
  }
  else {
    std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2a50));
    uVar2 = *(undefined4 *)(ph::gEngine + 0x2e48);
    std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2a50));
  }
  return uVar2;
}


