// Java_dev_pulsar_home_VrEngineNative_notifyPointerActivity @ 0x00139d3c

void Java_dev_pulsar_home_VrEngineNative_notifyPointerActivity(void)

{
  long lVar1;
  
  lVar1 = ph::gEngine;
  if (ph::gEngine == 0) {
    return;
  }
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2a50));
  *(undefined4 *)(ph::gEngine + 0x2db0) = 0;
  std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2a50));
  return;
}


