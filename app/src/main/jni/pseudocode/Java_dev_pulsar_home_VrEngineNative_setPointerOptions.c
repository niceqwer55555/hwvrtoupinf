// Java_dev_pulsar_home_VrEngineNative_setPointerOptions @ 0x00139c8c

void Java_dev_pulsar_home_VrEngineNative_setPointerOptions
               (undefined4 param_1,undefined8 param_2,undefined8 param_3,char param_4,char param_5,
               char param_6)

{
  long lVar1;
  long lVar2;
  
  lVar1 = ph::gEngine;
  if (ph::gEngine == 0) {
    return;
  }
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2a50));
  lVar2 = ph::gEngine;
  *(bool *)(ph::gEngine + 0x2d96) = param_4 == '\x01';
  *(bool *)(lVar2 + 0x2d97) = param_5 == '\x01';
  *(bool *)(lVar2 + 0x2d98) = param_6 == '\x01';
  *(undefined4 *)(lVar2 + 0x2d9c) = param_1;
  std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2a50));
  return;
}


