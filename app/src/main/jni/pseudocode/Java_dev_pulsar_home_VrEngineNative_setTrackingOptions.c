// Java_dev_pulsar_home_VrEngineNative_setTrackingOptions @ 0x001463ec

void Java_dev_pulsar_home_VrEngineNative_setTrackingOptions
               (undefined8 param_1,undefined8 param_2,char param_3,char param_4)

{
  long lVar1;
  long lVar2;
  
  lVar1 = ph::gEngine;
  if (ph::gEngine == 0) {
    return;
  }
  std::__ndk1::mutex::lock((mutex *)(ph::gEngine + 0x2f10));
  lVar2 = ph::gEngine;
  *(bool *)(ph::gEngine + 0x32e1) = param_3 == '\x01';
  *(bool *)(lVar2 + 0x32e0) = param_4 == '\x01';
  std::__ndk1::mutex::unlock((mutex *)(lVar1 + 0x2f10));
  return;
}


