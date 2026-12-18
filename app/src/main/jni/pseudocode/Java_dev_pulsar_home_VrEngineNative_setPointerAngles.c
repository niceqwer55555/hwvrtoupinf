// Java_dev_pulsar_home_VrEngineNative_setPointerAngles @ 0x00145434

void Java_dev_pulsar_home_VrEngineNative_setPointerAngles(undefined4 param_1,undefined4 param_2)

{
  long lVar1;
  long lVar2;
  
  lVar1 = ph::gEngine;
  if (ph::gEngine == 0) {
    return;
  }
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
  lVar2 = ph::gEngine;
  *(undefined4 *)(ph::gEngine + 0x32d8) = param_1;
  *(undefined4 *)(lVar2 + 0x32dc) = param_2;
  *(undefined8 *)(lVar2 + 0x32fc) = 0;
  std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2f10));
  return;
}


