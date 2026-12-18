// Java_dev_pulsar_home_VrEngineNative_setPointerOptions @ 0x001454a8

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
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
  lVar2 = ph::gEngine;
  *(bool *)(ph::gEngine + 0x32e2) = param_4 == '\x01';
  *(bool *)(lVar2 + 0x32e3) = param_5 == '\x01';
  *(bool *)(lVar2 + 0x32e4) = param_6 == '\x01';
  *(undefined4 *)(lVar2 + 0x32e8) = param_1;
  std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2f10));
  return;
}


