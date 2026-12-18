// Java_dev_pulsar_home_VrEngineNative_setPointerAngles @ 0x00139c1c

void Java_dev_pulsar_home_VrEngineNative_setPointerAngles(undefined4 param_1,undefined4 param_2)

{
  long lVar1;
  long lVar2;
  
  lVar1 = ph::gEngine;
  if (ph::gEngine == 0) {
    return;
  }
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2a50));
  lVar2 = ph::gEngine;
  *(undefined4 *)(ph::gEngine + 0x2d8c) = param_1;
  *(undefined4 *)(lVar2 + 0x2d90) = param_2;
  *(undefined4 *)(lVar2 + 0x2db0) = 0;
  std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2a50));
  return;
}


